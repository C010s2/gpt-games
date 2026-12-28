"""Rebuild food, the thawing furnace and all 54 wildlife drop tables.

Run python tools/thawing.py. The four creature generators also call write_drops
so a partial rebuild cannot put an unrelated animal's meat back into the game.
"""
import json
import re
from pathlib import Path

HERE = Path(__file__).resolve().parent
SRC = HERE.parent / "src/main"
RES = SRC / "resources"
DATA = RES / "data/ice_world"
ART = RES / "assets/ice_world"
OVEN = "thawing_furnace"

# Cut, quantity range, other drops (item, minimum, maximum). A single number
# after a byproduct is its drop chance. Only * marks a cold-adapted species.
SPECIES = {
    "rime_stag": ("*venison", 1, 3, ("leather", 0, 2)),
    "amber_marmot": ("marmot", 1, 1, ("sweet_berries", 1, 2)),
    "lantern_owl": ("wildfowl", 1, 1, ("feather", 1, 3), ("glowstone_dust", 0, 1)),
    "glacier_yak": ("*yak", 1, 3, ("leather", 1, 3)),
    "shard_hound": (None, 0, 0, ("bone", 1, 2), ("ice_world:glacier_ice", 0, 1)),
    "drift_wraith": (None, 0, 0, ("glowstone_dust", 1, 2), ("ice_world:twilight_ice", 0, 1)),
    "snowshoe_hare": ("*rabbit", 1, 1, ("rabbit_hide", 0, 1)),
    "moon_fox": ("fox", 1, 2, ("leather", 0, 1)),
    "crown_penguin": ("*wildfowl", 1, 2, ("feather", 1, 2)),
    "snow_leopard": ("*leopard", 1, 2, ("leather", 0, 2), ("bone", 0, 1)),
    "winter_wolf": ("*wolf", 1, 2, ("bone", 1, 2), ("leather", 0, 1)),
    "musk_ox": ("*musk_ox", 1, 3, ("leather", 1, 2), ("brown_wool", 0, 1)),
    "cloud_ram": ("*mutton", 1, 2, ("white_wool", 0, 1)),
    "dawn_bear": ("bear", 2, 3, ("leather", 1, 3)),
    "aurora_crane": ("wildfowl", 1, 2, ("feather", 1, 3), ("glow_ink_sac", 0, 1)),
    "ice_seal": ("*seal", 1, 2, ("leather", 0, 1)),
    "pine_marten": ("marten", 1, 1, ("sweet_berries", 0, 2)),
    "quartz_ibex": ("ibex", 1, 2, ("quartz", 0, 2)),
    "amber_bee": (None, 0, 0, ("honeycomb", 1, 2)),
    "crystal_hummingbird": (None, 0, 0, ("feather", 1, 2)),
    "aurora_squirrel": ("squirrel", 1, 1, ("sweet_berries", 1, 2)),
    "plum_finch": ("wildfowl", 1, 1, ("feather", 1, 2)),
    "candle_mole": ("mole", 1, 1, ("coal", 1, 2)),
    "snow_manta": ("*ray", 1, 2, ("prismarine_crystals", 1, 2)),
    "lantern_toad": ("toad_leg", 1, 2, ("slime_ball", 1, 2)),
    "frost_alpaca": ("*alpaca", 1, 2, ("light_blue_wool", 1, 2)),
    "frost_mammoth": ("*mammoth", 3, 5, ("leather", 1, 3)),
    "rime_boar": ("boar", 1, 3, ("leather", 0, 1)),
    "crystal_tortoise": ("tortoise", 1, 2, ("amethyst_shard", 1, 2)),
    "ember_lynx": ("lynx", 1, 2, ("leather", 0, 1)),
    "glacier_rhino": ("*rhino", 2, 4, ("packed_ice", 1, 3)),
    "sentinel_elk": ("venison", 1, 3, ("leather", 1, 2)),
    "polar_walrus": ("*walrus", 2, 3, ("leather", 1, 2)),
    "snow_yeti": (None, 0, 0, ("white_wool", 1, 3)),
    "rift_wyvern": ("*wyvern", 1, 3, ("phantom_membrane", 1, 2)),
    "shard_spider": (None, 0, 0, ("string", 1, 2)),
    "frost_reaper": (None, 0, 0, ("bone", 1, 2)),
    "hail_scorpion": (None, 0, 0, ("bone_meal", 1, 2)),
    "blind_worm": (None, 0, 0, ("flint", 1, 2)),
    "polar_witch": (None, 0, 0, ("glowstone_dust", 1, 2)),
    "crown_mimic": (None, 0, 0, ("gold_nugget", 1, 3)),
    "void_ray": ("ray", 1, 2, ("ink_sac", 1, 2)),
    "basalt_keeper": (None, 0, 0, ("ice_world:froststone", 1, 2), ("iron_ingot", .25)),
    "shale_maw": ("shale_maw", 1, 2, ("bone", 1, 2), ("leather", .25)),
    "fissure_beetle": (None, 0, 0, ("slime_ball", 1, 2), ("flint", .25)),
    "slag_shaman": (None, 0, 0, ("bone", 1, 2), ("glowstone_dust", .25)),
    "gilt_halberdier": (None, 0, 0, ("gold_nugget", 1, 2), ("iron_ingot", .25)),
    "vermilion_archer": (None, 0, 0, ("arrow", 1, 2), ("feather", .25)),
    "mirror_blade": (None, 0, 0, ("iron_nugget", 1, 2), ("amethyst_shard", .25)),
    "clockwork_crab": (None, 0, 0, ("copper_ingot", 1, 2), ("redstone", .25)),
    "seraph_guard": (None, 0, 0, ("feather", 1, 2), ("ice_world:star_ice", .25)),
    "lunar_moth": (None, 0, 0, ("string", 1, 2), ("glowstone_dust", .25)),
    "aurora_jelly": (None, 0, 0, ("glow_ink_sac", 1, 2), ("slime_ball", .25)),
    "prism_oracle": (None, 0, 0, ("amethyst_shard", 1, 2), ("ice_world:twilight_ice", .25)),
}

# Name, English cut, sprite and material palette. Reuse the vanilla drops,
# recipes and nutrition for sheep and rabbits after thawing.
CUTS = {
    "marmot": ("旱獭肉", "Marmot", "haunch", 1),
    "squirrel": ("松鼠肉", "Squirrel", "drumstick", 4),
    "mole": ("鼹鼠肉", "Mole", "loin", 0),
    "toad_leg": ("灯笼蟾腿", "Toad Leg", "drumstick", 5),
    "marten": ("松貂肉", "Marten", "loin", 1),
    "wildfowl": ("野禽肉", "Wildfowl", "drumstick", 3),
    "fox": ("狐狸肉", "Fox", "haunch", 2),
    "tortoise": ("陆龟肉", "Tortoise", "loin", 5),
    "ray": ("鳐鱼排", "Ray Fillet", "fillet", 5),
    "lynx": ("猞猁肉", "Lynx", "haunch", 0),
    "wolf": ("狼肉", "Wolf", "loin", 2),
    "leopard": ("雪豹肉", "Snow Leopard", "haunch", 3),
    "ibex": ("岩羊肉", "Ibex", "chop", 1),
    "alpaca": ("羊驼肉", "Alpaca", "chop", 4),
    "seal": ("海豹肉", "Seal", "fillet", 0),
    "shale_maw": ("大口兽肉", "Shale Maw", "rib", 0),
    "venison": ("鹿肉", "Venison", "chop", 0),
    "bear": ("熊肉", "Bear", "steak", 0),
    "walrus": ("海象肉", "Walrus", "fillet", 2),
    "wyvern": ("翼龙肉", "Wyvern", "rib", 1),
    "yak": ("牦牛肉", "Yak", "steak", 1),
    "musk_ox": ("麝牛肉", "Musk Ox", "steak", 2),
    "boar": ("野猪排", "Boar Chop", "chop", 3),
    "mammoth": ("猛犸肉", "Mammoth", "rib", 2),
    "rhino": ("犀牛肉", "Rhino", "steak", 3),
    "mutton": ("羊肉", "Mutton", "chop", 2),
    "rabbit": ("兔肉", "Rabbit", "drumstick", 4),
}
VANILLA = {"rabbit", "mutton"}
FROZEN = {cut[1:] for cut, *_ in SPECIES.values() if cut and cut.startswith("*")}


def save(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf8")


def raw(cut):
    return "minecraft:" + cut if cut in VANILLA else "ice_world:raw_" + cut


def cooked(cut):
    return ("minecraft:" if cut in VANILLA else "ice_world:") + "cooked_" + cut


def frozen(cut):
    return "ice_world:frozen_" + cut


def uniform(low, high):
    return {"type": "minecraft:uniform", "min": low, "max": high}


def write_drops(name):
    cut, low, high, *drops = SPECIES[name]
    pools = []
    for item, *count in drops:
        entry = {"type": "minecraft:item", "name": item if ":" in item else "minecraft:" + item}
        pool = {"rolls": 1, "entries": [entry]}
        if len(count) == 1:
            pool["conditions"] = [{"condition": "minecraft:random_chance", "chance": count[0]}]
        else:
            entry["functions"] = [{"function": "minecraft:set_count", "count": uniform(*count)}]
        pools.append(pool)
    if cut:
        meat = cut.lstrip("*")
        entry = {"type": "minecraft:item", "name": raw(meat)}
        if cut.startswith("*"):
            cold = {"type": "minecraft:item", "name": frozen(meat), "conditions": [
                {"condition": "minecraft:location_check", "predicate": {"dimension": "ice_world:snowfield"}}
            ]}
            entry = {"type": "minecraft:alternatives", "children": [cold, entry]}
        pools.append({"rolls": 1, "entries": [entry],
                      "conditions": [{"condition": "minecraft:entity_properties", "entity": "this",
                                      "predicate": {"flags": {"is_baby": False}}}],
                      "functions": [{"function": "minecraft:set_count", "count": uniform(low, high)},
                                    {"function": "minecraft:looting_enchant", "count": uniform(0, 1)}]})
    save(DATA / f"loot_tables/entities/{name}.json", {"type": "minecraft:entity", "pools": pools})
    return "、".join([item for item, *_ in drops] +
                    ([frozen(cut[1:]) if cut.startswith("*") else raw(cut)] if cut else []))


def unlock(material, name, recipes):
    save(DATA / f"advancements/recipes/food/{name}.json", {
        "criteria": {"ingredient": {"trigger": "minecraft:inventory_changed",
                                     "conditions": {"items": [{"items": [material]}]}}},
        "rewards": {"recipes": ["ice_world:" + recipe for recipe in recipes]}})


def tag(path, values):
    save(RES / f"data/{path}.json", {"replace": False, "values": values})


def food():
    from thawing_art import sprite
    zh = {"block.ice_world.thawing_furnace": "解冻炉",
          "tip.ice_world.frozen": "直接食用会获得缓慢和虚弱（1:00）",
          "tip.ice_world.thaw": "用解冻炉，或副手持火焰附加武器，潜行使用"}
    en = {"block.ice_world.thawing_furnace": "Thawing Furnace",
          "tip.ice_world.frozen": "Eating this causes Slowness and Weakness (1:00)",
          "tip.ice_world.thaw": "Thaw in a furnace or sneak-use with Fire Aspect in the off hand"}
    seen = set()
    for cut, (cn, title, shape, palette) in CUTS.items():
        stages = []
        if cut in FROZEN:
            stages.append(("frozen", "冻", "Frozen"))
            save(DATA / f"recipes/thawing/{cut}.json", {
                "type": "ice_world:thawing", "category": "food", "ingredient": {"item": frozen(cut)},
                "result": raw(cut), "experience": 0.1, "cookingtime": 80})
        if cut not in VANILLA:
            stages.extend([("raw", "生", "Raw"), ("cooked", "烤", "Cooked")])
            book = []
            for process, ticks in (("smelting", 200), ("smoking", 100), ("campfire_cooking", 600)):
                key = f"food/{cut}_from_{process}"
                save(DATA / f"recipes/{key}.json", {
                    "type": "minecraft:" + process, "category": "food", "ingredient": {"item": raw(cut)},
                    "result": cooked(cut), "experience": 0.35, "cookingtime": ticks})
                if process != "campfire_cooking":
                    book.append(key)
            unlock(raw(cut), cut, book)
        for stage, cn_part, en_part in stages:
            key = stage + "_" + cut
            zh["item.ice_world." + key] = cn_part + cn
            en["item.ice_world." + key] = en_part + " " + title
            save(ART / f"models/item/{key}.json", {"loader": "ice_world:pixel_item",
                 "parent": "minecraft:item/generated", "textures": {"layer0": "ice_world:item/" + key}})
            image = sprite(shape, stage, palette)
            assert image.tobytes() not in seen, key
            seen.add(image.tobytes())
            image.save(ART / f"textures/item/{key}.png", optimize=True)
    assert len(seen) == len(FROZEN) + 2 * len(CUTS.keys() - VANILLA)
    from vanilla_weapons import Icon
    stew = Icon("sun")
    stew.patch(1,4,"""
        ....co4..55
        ..53t444fc4g
        .h5g5vrh2t34h
        hgbr5vg34yggyb
        rdhobbbyhbbbrd
        .rrddrrrrrrdd
        .drrrbbrrrddd
        ..rdddrrdddd
        ...drrrrddd
        ....ddddd
    """)
    stew.save("frostroot_stew")
    save(ART/"models/item/frostroot_stew.json", {"parent":"minecraft:item/generated",
        "loader":"ice_world:pixel_item","textures":{"layer0":"ice_world:item/frostroot_stew"}})
    save(DATA/"recipes/food/frostroot_stew.json", {"type":"minecraft:crafting_shapeless","category":"food",
        "ingredients":[{"item":"minecraft:bowl"},{"item":"ice_world:frostroot"},{"tag":"ice_world:cooked_meat"}],
        "result":{"item":"ice_world:frostroot_stew"}})
    unlock("ice_world:frostroot", "frostroot_stew", ["food/frostroot_stew"])
    zh["item.ice_world.frostroot_stew"] = "霜根炖肉"
    en["item.ice_world.frostroot_stew"] = "Frostroot Stew"
    for lang, content in [("zh_cn", zh), ("en_us", en)]:
        save(HERE / f"thawing_{lang}.json", content)
    tag("ice_world/tags/items/frozen_meat", sorted(map(frozen, FROZEN)))
    for stage, fun in [("raw", raw), ("cooked", cooked)]:
        tag("ice_world/tags/items/" + stage + "_meat", sorted(map(fun, CUTS)))
        tag("forge/tags/items/foods/" + stage + "_meat", sorted(map(fun, CUTS.keys() - VANILLA)))


def furnace():
    from thawing_art import furnace_art
    furnace_art(ART)
    tag("ice_world/tags/blocks/heat_sources", [
        "#minecraft:fire", "#minecraft:campfires", "minecraft:magma_block", "minecraft:lava",
        "minecraft:furnace", "minecraft:smoker", "minecraft:blast_furnace", "ice_world:thawing_furnace"])
    save(DATA / f"recipes/{OVEN}.json", {"type": "minecraft:crafting_shaped", "category": "misc",
         "pattern": [" C ", "CFC", "SSS"],
         "key": {ch: {"item": "minecraft:" + material} for ch, material in
                 [("C", "copper_ingot"), ("F", "furnace"), ("S", "stone")]},
         "result": {"item": "ice_world:" + OVEN}})
    unlock("minecraft:furnace", OVEN, [OVEN])
    save(DATA / f"loot_tables/blocks/{OVEN}.json", {"type": "minecraft:block", "pools": [{
        "rolls": 1, "entries": [{"type": "minecraft:item", "name": "ice_world:" + OVEN,
                                "functions": [{"function": "minecraft:copy_name", "source": "block_entity"}]}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    base = "ice_world:block/" + OVEN
    save(ART / f"models/item/{OVEN}.json", {"parent": base})
    variants = {}
    for active in [False, True]:
        suffix = "_on" if active else ""
        save(ART / f"models/block/{OVEN}{suffix}.json", {"parent": "minecraft:block/orientable",
             "textures": {"front": base + "_front" + suffix, "top": base + "_top", "side": base + "_side"}})
        for i, direction in enumerate(("north", "east", "south", "west")):
            variants[f"facing={direction},lit={str(active).lower()}"] = {"model": base + suffix, "y": i * 90}
    save(ART / f"blockstates/{OVEN}.json", {"variants": variants})


def generate():
    java = (SRC / "java/io/github/n1ming/iceworld/food/Thawing.java").read_text(encoding="utf8")
    strings = lambda s: set(re.findall(r'"([a-z_]+)"', s))
    assert strings("".join(re.findall(r"cuts\(\d, \d, (.+?)\);", java))) == CUTS.keys() - VANILLA
    assert strings(java.split("for (String cut : List.of(")[1].split("))")[0]) == FROZEN
    assert {cut.lstrip("*") for cut, *_ in SPECIES.values() if cut} == CUTS.keys()
    assert len(SPECIES) == 54
    for name in SPECIES:
        write_drops(name)
    food()
    furnace()
    print(f"{len(SPECIES)} wildlife tables, {len(CUTS)} meat types, {len(FROZEN)} frozen cuts")


if __name__ == "__main__":
    generate()
