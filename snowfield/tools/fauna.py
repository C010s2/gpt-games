"""Rebuild the 12 arctic animal textures, translations, spawn tables, eggs and drops."""
import json
import random
from pathlib import Path
from PIL import Image

tools=Path(__file__).resolve().parent
resources=tools.parent/"src/main/resources"
assets=resources/"assets/ice_world"
# Base / shade / cream / tip / marking / tint / deep / iris / pupil / pale /
# horn / trim / stalks / paw / nose / glint. See AnimalMeshes.java.
species={
    "snowshoe_hare":("雪靴兔","Snowshoe Hare",
        "e2edf9 b9c2da fafaff 635877 e9a3ae fbbbbe 544266 8b5090 201a34 d6e4fb a47c94 ffccd3 ced8f1 c4b8cd a76679 fffdfa",
        [("rabbit",0,1),("rabbit_hide",0,1)],(10,3,6),(6,2,3),(4,2,3)),
    "moon_fox":("月尾狐","Moon Fox",
        "96a2d7 62679b f7fcff fff1b1 515885 b0dbff 43486a f2b453 231b36 d9efff 635476 aab2dc c0cbf0 3b3656 252038 fcffed",
        [("rabbit_hide",0,1),("feather",0,1)],(4,1,2),(7,1,3),(3,1,2)),
    "crown_penguin":("冠羽企鹅","Crested Penguin",
        "283653 192339 f4f9ea ffbd3b e6753a fde076 202033 92dcff 18172c d0e2f1 ce632d f59628 415879 eb802a ad4b1d fffff6",
        [("feather",1,2),("cod",0,1)],(7,3,5),None,(8,3,5)),
    "snow_leopard":("雪纹豹","Snow Leopard",
        "c6d5e1 92a6b6 f5faf5 516781 475473 93ccef 34425e 5fe8ee 172733 e8f1f6 685057 8ea9bc aab8cc 8997af 393543 ffffff",
        [("leather",0,2),("bone",0,1)],(2,1,1),(3,1,1),(5,1,2)),
    "winter_wolf":("冬岭狼","Winter Wolf",
        "788ba2 556883 efece3 d9f9fc 41536e 87d9fd 344558 ffb967 151928 e1f7fd 6c536a 8cc1dc 8ca6b6 455572 21243a fffffc",
        [("bone",1,2),("leather",0,1)],(4,2,3),(6,2,4),None),
    "musk_ox":("寒原麝牛","Tundra Musk Ox",
        "654438 432732 b0795a fce7bb 86604a c4996e 392531 f8b263 210e24 d2b690 d2b58d bb7951 785649 301f26 291b29 fff2c6",
        [("beef",1,3),("leather",1,2),("brown_wool",0,1)],(5,2,3),(4,2,3),None),
    "cloud_ram":("云绒羊","Cloud Ram",
        "d7d9f5 a5a6d6 f9fbff 929cd0 797ab6 c2f8ff 665ea7 70c8ec 32263c e1efff c39568 fdeac5 b7c2ef 5c5774 78586d ffffff",
        [("mutton",1,2)],(6,2,4),(5,2,4),(4,2,3)),
    "dawn_bear":("晨曦熊","Dawn Bear",
        "f4e4d1 c59a85 fff4df f7ca7b e88b55 ffd694 7b453d f1ab53 291f30 f9dbb8 b76c49 d45b42 e3b791 645059 432938 fff9df",
        [("leather",1,3),("salmon",0,2)],(2,1,2),(3,1,1),None),
    "aurora_crane":("极光鹤","Aurora Crane",
        "e4f2ee b8dbdf fffffc 47d4ac 30978f 86eac9 194c64 f7cb56 0b213e dbfdf1 bd5c32 f7af43 488497 283859 27314d ffffff",
        [("feather",1,3),("glow_ink_sac",0,1)],(3,2,3),(3,1,2),(6,2,4)),
    "ice_seal":("流冰海豹","Drift Seal",
        "a6bfd4 7796b1 f1f5ef 4c799c 4d7292 b5ebff 375675 447796 172336 d7edf6 52556f bab7cd 879ebd 587792 354359 ffffff",
        [("salmon",0,2),("leather",0,1)],(5,2,4),None,(6,2,4)),
    "pine_marten":("松貂","Pine Marten",
        "623b35 382735 f2ac51 ffdd89 352136 fcdeab 43262e f6af4d 20162a f7c996 c98669 d18b4b 775145 302134 22132b fffff5",
        [("rabbit_hide",0,1),("sweet_berries",0,2)],None,(9,2,4),None),
    "quartz_ibex":("石英岩羊","Quartz Ibex",
        "917766 5a4953 e1cbb2 fff9f5 b993a1 fbbfe3 674356 98f3fb 2c233b f3e4e1 d99dde edbe91 a47c72 423344 40333e ffffff",
        [("mutton",1,2),("quartz",0,2)],(4,2,3),None,(8,2,4))
}

def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,indent=2,ensure_ascii=False)+"\n",encoding="utf8")

def make_texture(name,colors):
    rng=random.Random(name)
    image=Image.new("RGB",(384,192))
    pixels=image.load()
    for slot,c in enumerate(colors.split()):
        color=bytes.fromhex(c)
        # Each UV island stays inside its own material. Correlated pixels read as
        # guard hairs, alternating with broader contour bands on flight feathers.
        for row in range(48):
            for col in range(96):
                if slot in (7,8,14,15): shift=0
                elif name=="quartz_ibex" and slot in (3,5,10):
                    shift=(-9,-8,0,19,10,2,2,1)[(col+row//2)%8]
                elif name in ("crown_penguin","aurora_crane"):
                    shift=(-6,-3,0,2,5,10)[(row+col//2)%6]+rng.randint(-3,3)
                elif name=="cloud_ram" and slot in (0,1,2,9):
                    shift=(5,10,7,-6,-8,3)[(row+col//3*2)%6]+rng.randint(-4,4)
                else:
                    if col%2==0: base=rng.randint(-9,8)
                    shift=base+(-4,0,3,2)[(row+col//2)%4]+rng.randint(-3,3)
                pixels[slot%4*96+col,slot//4*48+row]=tuple(max(0,min(255,v+shift)) for v in color)
    path=assets/"textures/entity"/(name+".png")
    path.parent.mkdir(parents=True,exist_ok=True)
    image.save(path,optimize=True)

zh,en={},{}
spawns={k:{"creature":[]} for k in ("snowfield","rime_grove","prism_valley")}
for name,(cn,title,colors,loot,*placement) in species.items():
    assert len(colors.split())==16
    make_texture(name,colors)
    for key,prefix,suffix in [(name,"entity.",""),(name+"_spawn_egg","item.","刷怪蛋")]:
        key=prefix+"ice_world."+key
        zh[key]=cn+suffix
        en[key]=title+(" Spawn Egg" if suffix else "")
    for biome,values in zip(spawns,placement):
        if values:
            weight,low,high=values
            spawns[biome]["creature"].append({"type":"ice_world:"+name,"weight":weight,"minCount":low,"maxCount":high})
    pools=[]
    for drop,low,high in loot:
        pools.append({"rolls":1,"entries":[{"type":"minecraft:item","name":"minecraft:"+drop,
            "functions":[{"function":"minecraft:set_count","count":{"type":"minecraft:uniform","min":low,"max":high}}]}]})
    save(resources/"data/ice_world/loot_tables/entities"/(name+".json"),{"type":"minecraft:entity","pools":pools})
    save(assets/"models/item"/(name+"_spawn_egg.json"),{"parent":"minecraft:item/template_spawn_egg"})
save(tools/"fauna_zh_cn.json",zh)
save(tools/"fauna_en_us.json",en)
save(tools/"fauna_spawn.json",spawns)
print("Generated",len(species),"species")
