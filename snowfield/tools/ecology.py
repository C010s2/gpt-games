"""Build independent ecology translation, spawn and field-guide fragments, skins and loot."""
from pathlib import Path
from PIL import Image, ImageDraw
import random, re, json

TOOLS=Path(__file__).resolve().parent
SRC=TOOLS.parent/'src/main'
ART=SRC/'resources/assets/ice_world'
DATA=SRC/'resources/data/ice_world'
records = """amber_bee 琥珀蜜蜂 184 honeycomb 喂虞美人可获蜜脾。
crystal_hummingbird 晶喉蜂鸟 028 feather 喂糖获得20秒速度Ⅱ。
aurora_squirrel 极光松鼠 492 sweet_berries 喂南瓜种子，返还甜浆果或发光浆果。
plum_finch 梅羽雀 581 feather 喂西瓜种子，为6格内玩家恢复生命。
candle_mole 烛芯鼹鼠 352 coal 喂棕色蘑菇，获得煤和25秒急迫。
snow_manta 云雪鳐 414 prismarine_crystals 喂热带鱼获得60秒缓降。
lantern_toad 灯笼蟾 036 slime_ball 喂黏液球可解毒，获得30秒跳跃提升Ⅱ。
frost_alpaca 霜绒羊驼 642 light_blue_wool 喂干草捆可获两块淡蓝色羊毛。
frost_mammoth 北境猛犸 310 leather 吃胡萝卜，遇袭用巨牙远距离击退。
rime_boar 雾凇野猪 362 porkchop 吃马铃薯，遇袭跃起冲撞，挑飞敌人。
crystal_tortoise 晶甲陆龟 017 amethyst_shard 吃海草，弹射物伤害降低约三分之二，反咬施加挖掘疲劳。
ember_lynx 烬爪猞猁 153 rabbit_hide 吃生鸡肉，遇袭飞扑并点燃对手3秒。
glacier_rhino 冰川犀 302 packed_ice 吃小麦，遇袭冲锋，击退并施加虚弱。
sentinel_elk 守林麋鹿 451 leather 吃苹果，反击时自身获得抗性并标记攻击者。
polar_walrus 极地海象 513 cod 吃生鳕鱼，反击时施加缓慢Ⅱ。
snow_yeti 雪岭野人 231 white_wool 吃生兔肉，遭到攻击会抡臂上勾拳。
rift_wyvern 裂隙翼龙 213 phantom_membrane 空中俯射一对减速冰箭。
shard_spider 碎晶蛛 365 string 跃扑并用晶丝短暂缠足。
frost_reaper 霜魂收割者 241 bone 近身挥镰命中后吸取生命。
hail_scorpion 冰雹蝎 215 spider_eye 毒刺使对手持续中毒。
blind_worm 盲渊蠕虫 434 flint 近身爆发声浪震起对手。
polar_witch 极夜巫女 123 glowstone_dust 在脚下布置冰环，迅速离开可躲避爆发。
crown_mimic 王冠拟态怪 132 gold_nugget 蛰伏原地，玩家靠近才张口追咬，施加虚弱。
void_ray 虚空猎鳐 114 ink_sac 暗影射线将目标拉近并致盲。""".splitlines()

def save(path,values):
    path.parent.mkdir(exist_ok=True,parents=True)
    path.write_text(json.dumps(values,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')

def rgb(s):
    return tuple(bytes.fromhex(s))
def mix(a,b,x):
    return tuple(round(i*(1-x)+j*x) for i,j in zip(a,b))
def tint(a,k):
    return tuple(max(0,min(255,i+k)) for i in a)
def skin(name,base,accent,index):
    # Each 96 x 48 cell carries its own shaded material. UVs cover cuboids up to 24 x 24 x 24.
    rng=random.Random(name)
    ivory=rgb('fff6dc')
    ink=rgb('13162c')
    palette=[base,mix(base,ink,.39),mix(base,ivory,.33),accent,mix(accent,ink,.37),mix(accent,ivory,.53),
             ink,ivory,rgb('ffca56'),rgb('b1ecff'),rgb('f1838a'),rgb('724e45'),mix(base,accent,.3),
             rgb('ecfcff'),rgb('9de9dc'),rgb('6b2a47')]
    im=Image.new("RGB",(384,192))
    d=ImageDraw.Draw(im)
    for m,c in enumerate(palette):
        x,y=m%4*96,m//4*48
        d.rectangle((x,y,x+95,y+47),c)
        for _ in range(850):
            i,j=x+rng.randrange(94),y+rng.randrange(46)
            d.rectangle((i,j,i+rng.randrange(3),j+rng.randrange(2)),tint(c,rng.randrange(-11,12)))
        if m in (0,1,2,3,12):
            for u in range(1,90,6+index%4):
                for v in range(1,42,6+index%3):
                    i,j=x+u+rng.randrange(3),y+v+rng.randrange(3)
                    if index%4==0: p=[(i,j),(i+2,j+2),(i+4,j)]
                    elif index%4==1:p=[(i,j+2),(i+2,j),(i+2,j+1)]
                    elif index%4==2:p=[(i,j),(i,j+2),(i+1,j+3)]
                    else:p=[(i,j+1),(i+1,j),(i+2,j+1),(i+1,j+2),(i,j+1)]
                    d.line(p,tint(c,rng.choice([-22,20,24])))
    out=ART/f'textures/entity/{name}.png'
    out.parent.mkdir(exist_ok=True,parents=True)
    im.save(out,optimize=True)

def build():
    source=(SRC/'java/io/github/n1ming/iceworld/ecology/Ecology.java').read_text(encoding='utf8')
    biome={n:{'creature':[],'monster':[]} for n in ['snowfield','rime_grove','prism_valley']}
    zh,en,book={},{},[]
    guide=['# 雪原新增生物','', '用表内食物引诱、繁殖同种成年动物。友好生物在进入繁殖状态时给予馈赠，中立生物会恢复生命。幼体跟随同类成体。怪物在暗处自然生成。','','|生物|性情|习性|常见区域|掉落物 ID|','|---|---|---|---|---|']
    for i,row in enumerate(records):
        name,cname,weights,loot,tip=row.split()
        ename=name.replace('_',' ').title()
        group=['友好','中立','敌对'][i//8]
        book.append([name,group,tip])
        place=['雪原','雾凇松林','棱晶谷'][weights.index(max(weights))]
        guide.append(f'|{cname}|{group}|{tip}|{place}|{loot}|')
        zh[f'entity.ice_world.{name}']=cname
        en[f'entity.ice_world.{name}']=ename
        zh[f'item.ice_world.{name}_spawn_egg']=cname+'刷怪蛋'
        en[f'item.ice_world.{name}_spawn_egg']=ename+' Spawn Egg'
        for data,weight in zip(biome.values(),map(int,weights)):
            if weight:
                category='creature' if i<16 else 'monster'
                data[category].append(dict(type='ice_world:'+name,weight=weight,minCount=1,maxCount=3 if i<8 else 1 if i in (8,12,15,16,21,22,23) else 2))
        save(ART/f'models/item/{name}_spawn_egg.json',{'parent':'minecraft:item/template_spawn_egg'})
        entry=dict(type='minecraft:item',name='minecraft:'+loot,functions=[dict(function='minecraft:set_count',count={'type':'minecraft:uniform','min':1,'max':3 if i in (8,12,15,22) else 2})])
        save(DATA/f'loot_tables/entities/{name}.json',dict(type='minecraft:entity',pools=[dict(rolls=1,entries=[entry])]))
        colors=re.search(r'\b'+name.upper()+r'\(.*?0x(\w{6}),0x(\w{6})',source).groups()
        skin(name,*map(rgb,colors),i)
    for tag,data in [('book',book),('zh_cn',zh),('en_us',en),('spawn',biome)]:
        save(TOOLS/f'ecology_{tag}.json',data)
    (TOOLS/'ecology.md').write_text('\n'.join(guide)+'\n',encoding='utf8')
if __name__=='__main__':
    build()
