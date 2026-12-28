"""Generate bespoke pixel materials, icons, loot tables and language fragments."""
from pathlib import Path
import random, json
from PIL import Image, ImageDraw
tools=Path(__file__).resolve().parent
res=tools.parent/'src/main/resources'
assets=res/'assets/ice_world'
def dump(p,obj):
    p.parent.mkdir(exist_ok=True,parents=True)
    p.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
lang=[{},{}]
def title(key,zh,en):
    lang[0][key]=zh;lang[1][key]=en
rows=[
('cinder_wyrm','烬脊地龙','Cinderback Wyrm','cinder_fang','焚岩龙牙','Volcanic Fang',
 '前方 8 格扇形喷火，造成 12 点伤害并点燃 5 秒，冷却 7 秒','Scorch an 8-block cone for 12 damage and 5 s of burning. Cooldown 7 s.',
 '熔息 扇形地裂 灰烬尾扫 火山花','Magma Breath|Split Fault|Ashen Sweep|Caldera',
 '181419 321f25 522432 812c2f a7432d 70222b a25c39 5e433b b17b60 ffd8b6 d68132 f3b54c dd3020 ff6727 ffd535 fff9b4'),
('bell_warden','丧钟守望者','Keeper of the Knell','toll_bell','长鸣铜钟','Everchime',
 '击退 8 格内敌人并获得 5 秒抗性提升 II，冷却 16 秒','Repel nearby foes within 8 blocks. Resistance II for 5 s. Cooldown 16 s.',
 '断魂钟摆 震荡丧钟 引魂曲 处决十字','Pendulum|Death Knell|Soul Canticle|Cross of Judgment',
 '091428 10293d 234655 886340 327573 4c4062 60504a 715334 b47939 fde28b e9ad48 fdd381 db6221 3be6c7 ffbd40 fff9d4'),
('thorn_matron','荆棘女爵','Baroness of Briars','rose_diadem','蔷薇荆冠','Briar Diadem',
 '为自己和 8 格内同队玩家解毒、解除霜蚀并获得再生 II，冷却 22 秒','Cure poison and frostbite for yourself and teammates within 8 blocks. Regeneration II. Cooldown 22 s.',
 '毒蔷薇 缠枝吮影 汲血花环 双生荆棘','Blight Rose|Bramble Fan|Blood Wreath|Twin Thorns',
 '20112e 3d1a3a 532442 831543 c11f55 8f0c3b f9d5c5 175941 479257 a6d966 ffbe63 fce499 81ce76 ff6294 9ef265 fff4ea'),
('prism_weaver','镜晶织母','Prism Weaver','weaver_eye','蛛母之瞳','Weaver’s Eye',
 '束缚 12 格内敌人 2.75 秒并标记 8 秒，冷却 13 秒','Root foes within 12 blocks for 2.75 s. Reveal them for 8 s. Cooldown 13 s.',
 '镜茧 纵横晶网 八方牵丝 折跃伏击','Crystal Cocoon|Prismatic Grid|Eight Threads|Mirror Ambush',
 '101228 241842 382547 53347e 9470de 4646a6 6c87ad 535aac 94b1ce c7edff ceb1f4 f888dd cb728e 5bfbff e266ff fbffff')]
rng=random.Random(9902)
for k,(mob,zh,en,item,cn,english,hint,info,spells,skills,colors) in enumerate(rows):
    title('entity.ice_world.'+mob,zh,en)
    title('item.ice_world.'+item,cn,english)
    title('item.ice_world.'+item+'.info',hint,info)
    for n,(z,e) in enumerate(zip(spells.split(),skills.split('|'))):title('skill.ice_world.'+mob+'_'+str(n),z,e)
    dump(res/f'data/ice_world/loot_tables/entities/{mob}.json',{'type':'minecraft:entity','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'ice_world:'+item}]}]})
    dump(assets/f'models/item/{item}.json',{'parent':'minecraft:item/generated','textures':{'layer0':'ice_world:item/'+item}})
    palette=colors.split()
    tex=Image.new('RGB',(128,64))
    for idx,c in enumerate(palette):
        for x in range(32):
            for y in range(16):
                v=rng.randint(-9,10)
                if x%8 in (0,7) or y%8 in (0,7):v-=16
                if y%8==1:v+=12
                if idx in (3,4,8,9,10,11,13,14) and (x+y)%8 in (2,3):v+=20
                if idx in (1,2,5,6,7) and k==0 and (x%4+y%4)%4==0:v+=12
                tex.putpixel((idx%4*32+x,idx//4*16+y),tuple(max(0,min(255,b+v)) for b in bytes.fromhex(c)))
    tex.save(assets/f'textures/entity/{mob}.png')
    icon=Image.new('RGBA',(32,32)); d=ImageDraw.Draw(icon)
    def poly(m,*points):d.polygon(points,fill='#'+palette[m],outline='#'+palette[0])
    def jewel(x,y,r,m):poly(m,(x,y-r),(x+r,y),(x,y+r),(x-r,y));d.line((x-1,y-1,x-1,y+1),fill='white')
    if k==0:
        poly(9,(3,29),(9,19),(12,6),(16,2),(27,7),(27,13),(21,20),(12,27))
        poly(10,(3,29),(14,22),(22,11),(26,13),(20,22),(10,28))
        poly(3,(10,8),(16,1),(29,6),(27,16),(23,17),(11,13))
        jewel(19,10,6,13);jewel(19,10,4,14)
    if k==1:
        jewel(16,5,5,10);jewel(16,26,4,11)
        poly(10,(2,26),(7,20),(9,10),(14,6),(18,6),(23,10),(25,20),(30,26))
        poly(3,(6,22),(10,13),(22,13),(26,22));jewel(16,17,5,13)
        d.line((12,10,20,10),fill='#fffedc')
    if k==2:
        poly(7,(2,6),(12,15),(16,3),(20,15),(29,6),(26,25),(16,28),(6,25))
        poly(10,(3,13),(16,20),(28,13),(25,23),(16,26),(6,23))
        for x,y,r in [(7,14,5),(25,14,5),(16,15,8)]:
            jewel(x,y,r,4);jewel(x,y,r-2,13)
    if k==3:
        for i in range(4):
            y=3+i*7
            poly(4,(16,16),(4,y+6),(1,y),(16,12),(30,y),(27,y+6))
        poly(2,(2,16),(10,7),(21,7),(29,16),(21,25),(10,25))
        jewel(16,16,10,13);jewel(16,16,7,14);jewel(16,16,4,0)
    icon.save(assets/f'textures/item/{item}.png')
for i,name in enumerate(('zh_cn','en_us')):dump(tools/('wardens_'+name+'.json'),lang[i])
