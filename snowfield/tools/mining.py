"""Snowfield mining data for Forge 1.20.1. Run after snow_blocks.py to merge harvest tags."""
import json
from collections import defaultdict
from dataclasses import dataclass
from pathlib import Path

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parent / 'src/main/resources'
ASSETS = ROOT / 'assets/ice_world'
DATA = ROOT / 'data/ice_world'
MOD = 'ice_world:'


@dataclass(frozen=True)
class Mineral:
    name: str
    zh: str
    en: str
    material: str
    tier: str
    xp: float
    size: int
    tries: int
    bottom: int
    top: int

    @property
    def metal(self):
        return self.material.endswith('_ingot')

    @property
    def raw(self):
        return 'raw_' + self.name if self.metal else self.material

    @property
    def ore(self):
        return self.name + '_ore'

    @property
    def deep(self):
        return 'deepslate_' + self.ore


# Only the deep extension is new for starlight. SnowWorld owns the existing shallow deposit.
MINERALS = (
    Mineral('crag', '玄霜', 'Crag', 'crag_ingot', 'stone', .7, 8, 10, -16, 88),
    Mineral('sunsteel', '曜金', 'Sunsteel', 'sunsteel_ingot', 'iron', 1., 7, 6, -28, 52),
    Mineral('boreal', '极光', 'Boreal', 'boreal_gem', 'iron', 1., 5, 5, -44, 28),
    Mineral('lunar', '月影', 'Lunar', 'lunar_prism', 'diamond', 1., 5, 4, -56, 10),
    Mineral('ember', '赤烬', 'Ember', 'ember_ingot', 'diamond', 1.2, 5, 2, -58, 14),
    Mineral('star_ice', '星辉冰', 'Starlight', 'star_ice', 'stone', .4, 6, 4, -46, -2),
)


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf8')


def data(path, value):
    write(DATA / (path + '.json'), value)


def models(blocks, items):
    for key in blocks:
        model = MOD + 'block/' + key
        write(ASSETS / 'blockstates' / (key + '.json'), {'variants': {'': {'model': model}}})
        write(ASSETS / 'models/block' / (key + '.json'),
              {'parent': 'minecraft:block/cube_all', 'textures': {'all': model}})
        write(ASSETS / 'models/item' / (key + '.json'), {'parent': model})
    for key in items:
        write(ASSETS / 'models/item' / (key + '.json'),
              {'loader': MOD + 'pixel_item', 'parent': 'minecraft:item/generated',
               'textures': {'layer0': MOD + 'item/' + key}})


def assets():
    blocks, items = {}, {}
    for m in MINERALS:
        if m.name != 'star_ice':
            blocks[m.ore] = (m.zh + '矿石', m.en + ' Ore')
        blocks[m.deep] = ('深层' + m.zh + '矿石', 'Deepslate ' + m.en + ' Ore')
        blocks[m.name + '_block'] = (m.zh + '块', 'Block of ' + m.en)
        if m.metal:
            items[m.raw] = ('粗' + m.zh, 'Raw ' + m.en)
            blocks[m.raw + '_block'] = ('粗' + m.zh + '块', 'Block of Raw ' + m.en)
    blocks['star_ice_block'] = ('星辉冰晶块', 'Block of Starlight Crystals')
    blocks['deepslate_star_ice_ore'] = ('深层星辉冰矿', 'Deepslate Starlight Ore')
    models(blocks, items)
    for i, lang in enumerate(('zh_cn', 'en_us')):
        names = {'block.ice_world.' + k: v[i] for k, v in blocks.items()}
        names.update({'item.ice_world.' + k: v[i] for k, v in items.items()})
        write(TOOLS / ('mining_' + lang + '.json'), names)


def ore_loot(key, drop):
    silk = {'condition': 'minecraft:match_tool', 'predicate': {'enchantments': [
        {'enchantment': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}
    bonus = {'function': 'minecraft:apply_bonus', 'enchantment': 'minecraft:fortune',
             'formula': 'minecraft:ore_drops'}
    entries = [{'type': 'minecraft:item', 'name': MOD + key, 'conditions': [silk]},
               {'type': 'minecraft:item', 'name': MOD + drop,
                'functions': [bonus, {'function': 'minecraft:explosion_decay'}]}]
    data('loot_tables/blocks/' + key, {'type': 'minecraft:block', 'pools': [{
        'rolls': 1, 'entries': [{'type': 'minecraft:alternatives', 'children': entries}]}]})


def recipes():
    learned = defaultdict(list)

    def recipe(input_key, name, **body):
        data('recipes/mining/' + name, body)
        learned[input_key].append(MOD + 'mining/' + name)

    def storage(key, item):
        data('loot_tables/blocks/' + key, {'type': 'minecraft:block', 'pools': [{
            'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': MOD + key}],
            'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
        recipe(item, key, type='minecraft:crafting_shaped', category='building',
               pattern=['###'] * 3, key={'#': {'item': MOD + item}}, result={'item': MOD + key})
        recipe(key, item + '_from_block', type='minecraft:crafting_shapeless', category='misc',
               ingredients=[{'item': MOD + key}], result={'item': MOD + item, 'count': 9})

    for m in MINERALS:
        ores = [m.ore, m.deep]
        for key in ores:
            if key != 'star_ice_ore':
                ore_loot(key, m.raw)
        storage(m.name + '_block', m.material)
        if m.metal:
            storage(m.raw + '_block', m.raw)
        for input_key in ores + ([m.raw] if m.metal else []):
            for method, ticks in [('smelting', 200), ('blasting', 100)]:
                recipe(input_key, input_key + '_' + method, type='minecraft:' + method, category='blocks',
                       ingredient={'item': MOD + input_key}, result=MOD + m.material,
                       group=MOD + m.material, cookingtime=ticks, experience=m.xp)
    for item, known in learned.items():
        data('advancements/recipes/mining/' + item, {
            'criteria': {'found': {'trigger': 'minecraft:inventory_changed',
                                   'conditions': {'items': [{'items': [MOD + item]}]}}},
            'rewards': {'recipes': known}})


def tags():
    vanilla = defaultdict(list)
    forge = defaultdict(list)
    for m in MINERALS:
        ore = [MOD + m.ore, MOD + m.deep]
        new = [key for key in ore if key != MOD + 'star_ice_ore']
        storage = [m.name] + ([m.raw] if m.metal else [])
        new.extend(MOD + key + '_block' for key in storage)
        vanilla['mineable/pickaxe'].extend(new)
        vanilla['needs_' + m.tier + '_tool'].extend(new)
        forge['ores'].append('#forge:ores/' + m.name)
        forge['ores/' + m.name] = ore
        forge['ore_rates/singular'].extend(ore)
        forge['ores_in_ground/stone'].append(ore[0])
        forge['ores_in_ground/deepslate'].append(ore[1])
        for key in storage:
            forge['storage_blocks'].append('#forge:storage_blocks/' + key)
            forge['storage_blocks/' + key] = [MOD + key + '_block']

    # Merge only the vanilla harvest tags. snow_blocks.py also writes pickaxe and needs_stone_tool.
    for key, entries in vanilla.items():
        path = ROOT / 'data/minecraft/tags/blocks' / (key + '.json')
        existing = json.loads(path.read_text(encoding='utf8')) if path.exists() else {'replace': False, 'values': []}
        existing['values'] = list(dict.fromkeys(existing['values'] + entries))
        write(path, existing)
    for kind in ('blocks', 'items'):
        if kind == 'items':
            for m in MINERALS:
                materials = [('gems', m.material)] if not m.metal else [
                    ('ingots', m.material), ('raw_materials', m.raw)]
                for tag, item in materials:
                    child = tag + '/' + m.name
                    forge[tag].append('#forge:' + child)
                    forge[child] = [MOD + item]
        for key, entries in forge.items():
            write(ROOT / 'data/forge/tags' / kind / (key + '.json'), {'replace': False, 'values': entries})


def veins():
    features = []

    def place(key, feature, tries, bottom, top):
        features.append(MOD + key)
        data('worldgen/placed_feature/' + key, {
            'feature': feature, 'placement': [
                {'type': 'minecraft:count', 'count': tries}, {'type': 'minecraft:in_square'},
                {'type': 'minecraft:height_range', 'height': {
                    'type': 'minecraft:trapezoid', 'min_inclusive': {'absolute': bottom},
                    'max_inclusive': {'absolute': top}, 'plateau': 0}},
                {'type': 'minecraft:biome'}]})

    for m in MINERALS:
        name = m.ore if m.name != 'star_ice' else m.deep
        hosts = [('minecraft:deepslate_ore_replaceables', 'night_marble', m.deep)]
        if m.name != 'star_ice':
            hosts.append(('minecraft:stone_ore_replaceables', 'froststone', m.ore))
        targets = []
        for tag, rock, output in hosts:
            for rule in [{'predicate_type': 'minecraft:tag_match', 'tag': tag},
                         {'predicate_type': 'minecraft:block_match', 'block': MOD + rock}]:
                targets.append({'state': {'Name': MOD + output}, 'target': rule})
        data('worldgen/configured_feature/' + name, {'type': 'minecraft:ore', 'config': {
            'size': m.size, 'discard_chance_on_air_exposure': 0.0, 'targets': targets}})
        place(name, MOD + name, m.tries, m.bottom, m.top)
    place('ember_ore_lower', MOD + 'ember_ore', 2, -58, -34)
    # The biomes already include all common Overworld minerals except mountain emeralds.
    place('snowfield_emerald', 'minecraft:ore_emerald', 2, 52, 96)
    data('forge/biome_modifier/snowfield_mining', {
        'type': 'forge:add_features', 'step': 'underground_ores', 'features': features,
        'biomes': [MOD + b for b in ('snowfield', 'rime_grove', 'prism_valley')]})


def generate():
    from mining_art import sprites
    assets()
    recipes()
    tags()
    veins()
    sprites()


if __name__ == '__main__':
    generate()
