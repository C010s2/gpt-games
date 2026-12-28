"""Enemy palettes and generated per-species resources for the three courts."""
from pathlib import Path
import json
import random
from PIL import Image
here = Path(__file__).resolve().parent
assets = here.parent / 'src/main/resources/assets/ice_world'
loot = here.parent / 'src/main/resources/data/ice_world/loot_tables/entities'

# body, shadow, edge, metal, gold, jewel, light, void, cloth, lining, bone, eye
# Spawn weights correspond to open snow, pine forest, and crystal valley.
spec = {
    'basalt_keeper': ('岩垒守卫', 'Basalt Keeper',
        '434960 282e42 707d97 576583 a0acc5 22c5d6 94fff6 12172a 663345 ac5e4e e2f5ff 94fffb',
        (4,5,3), 'ice_world:froststone', 'iron_ingot'),
    'shale_maw': ('页岩大口兽', 'Shale Maw',
        '494357 292735 856c77 73606d c79772 db6445 ffaf73 110f1b 792f39 c93549 fbe2ba ff6833',
        (7,13,4), 'bone', 'leather'),
    'fissure_beetle': ('裂谷甲虫', 'Fissure Beetle',
        '357482 1b3849 438c90 358790 d2b865 90d655 e3ffb1 0b2330 68445f a67896 d2f5cb b7ff58',
        (5,10,6), 'slime_ball', 'spider_eye'),
    'slag_shaman': ('冷渣祭司', 'Slag Shaman',
        '6c587e 362b52 9781a9 776991 bb826e 27a7a4 64faff 151124 4f386b 7c74aa eacead 6bfff1',
        (3,7,4), 'bone', 'glowstone_dust'),
    'gilt_halberdier': ('甲胄戟卫', 'Gilt Halberdier',
        '40486a 212a42 7889aa a37345 ffcc72 28abc4 9ff8ff 111a35 83203f b84745 ffe9ab 61eefa',
        (8,3,3), 'gold_nugget', 'iron_ingot'),
    'vermilion_archer': ('朱翎弓手', 'Vermilion Archer',
        '9d3150 541838 db5560 704036 f3bd67 48c6cb 9bffff 231533 372557 7c5897 ffe5ac ffe89d',
        (10,5,4), 'arrow', 'feather'),
    'mirror_blade': ('镜刃', 'Mirror Blade',
        'bbdbed 497596 f0ffff 7a597d e4b572 3f9fce 98f8ff 25284b 885398 b675c4 ffffcb db68ec',
        (8,4,8), 'iron_nugget', 'amethyst_shard'),
    'clockwork_crab': ('机巧蟹', 'Clockwork Crab',
        '9d5e40 542e26 d4854f 916345 ffd673 38a8af 8df6ea 37272d 653536 b35338 ffe7a4 ffa849',
        (9,6,3), 'copper_ingot', 'redstone'),
    'seraph_guard': ('六翼神卫', 'Sixwing Sentinel',
        'aacce8 454f8e e3faff 83a8d9 f6d191 488ce0 7affff 253463 3c65b5 87b3f6 fff1d6 63f5fd',
        (3,2,6), 'feather', 'ice_world:star_ice'),
    'lunar_moth': ('月轮蛾', 'Lunar Moth',
        '8468ac 412b77 d4a5e3 777bd7 f9daa2 55b9d6 9affff 302455 563e9d bb93f1 fffbeb fff19f',
        (5,8,9), 'string', 'glowstone_dust'),
    'aurora_jelly': ('极光水母', 'Aurora Jelly',
        '3c91ac 304786 7cf0e3 7b72d7 b0a4ff eb8fe1 ffd1ff 232448 5454b2 ec71b5 dffff9 f8baf9',
        (3,4,10), 'glow_ink_sac', 'slime_ball'),
    'prism_oracle': ('棱镜先知', 'Prism Oracle',
        '5b509e 303573 a39dde 6591d6 f2c36b 44bec6 99fff6 201948 9149a8 e88fc9 fff1c2 7efbf8',
        (3,3,8), 'amethyst_shard', 'ice_world:twilight_ice')
}

def save(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')

def texture(name, palette):
    image = Image.new('RGB', (288, 192))
    rng = random.Random(name)
    for index, color in enumerate(palette.split()):
        rgb = bytes.fromhex(color)
        ox, oy = index % 3 * 96, index // 3 * 48
        for y in range(48):
            for x in range(96):
                slope = (x + y//2) % 15
                n = rng.randrange(-6, 7)
                if index in (6, 7, 11): n //= 2
                elif index in (3, 4, 5): n += (15 if slope in (2,3,11) else -9 if slope in (5,13) else 0)
                elif index in (8, 9): n += (0, -8, -2, 6, 2, 5)[x%6]
                elif index in (0, 1, 2):
                    if 'basalt' in name or 'shale' in name: n += 12 if (x+2*y)%17==1 else -9 if (x+2*y)%17==2 else 0
                    else: n += 11 if slope==6 else -4 if slope<5 else 0
                image.putpixel((ox+x,oy+y),tuple(max(0,min(255,v+n)) for v in rgb))
    image.save(assets / 'textures/entity' / (name + '.png'), optimize=True)

def drop(item, probability):
    item = item if ':' in item else 'minecraft:' + item
    pool = {'rolls':1,'entries':[{'type':'minecraft:item','name':item}]}
    if probability < 1.0:
        pool['conditions']=[{'condition':'minecraft:random_chance','chance':probability}]
    else:
        pool['entries'][0]['functions']=[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':1,'max':2}}]
    return pool

zh,en={},{}
spawns={biome:{'monster':[]} for biome in ('snowfield','rime_grove','prism_valley')}
for key,(cn,name,palette,weights,common,rare) in spec.items():
    zh['entity.ice_world.'+key]=cn
    en['entity.ice_world.'+key]=name
    zh['item.ice_world.'+key+'_spawn_egg']=cn+'刷怪蛋'
    en['item.ice_world.'+key+'_spawn_egg']=name+' Spawn Egg'
    for biome,weight in zip(spawns,weights):
        spawns[biome]['monster'].append({'type':'ice_world:'+key,'weight':weight,'minCount':1,'maxCount':2 if weight>=8 else 1})
    save(assets / ('models/item/'+key+'_spawn_egg.json'), {'parent':'minecraft:item/template_spawn_egg'})
    save(loot / (key+'.json'),{'type':'minecraft:entity','pools':[drop(common,1.0),drop(rare,.25)]})
    texture(key,palette)
save(here/'fiends_zh_cn.json',zh)
save(here/'fiends_en_us.json',en)
save(here/'fiends_spawn.json',spawns)
