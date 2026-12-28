"""Item pixels, recipes, boss loot and advancement tree."""
from pathlib import Path
import json,math
from PIL import Image,ImageDraw
root=Path(__file__).resolve().parents[1]
a=root/'src/main/resources/assets/ice_world'
d=root/'src/main/resources/data/ice_world'
def dump(path,obj):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def ice(id):return 'ice_world:'+id
music={'music.'+k:{'sounds':[{'name':ice('music/'+k),'stream':True}]} for k in ['polar_light','roam','hall','duel','crown','wyrm','knell','rose','silk','scepter']}
music['weather.gale']={'sounds':[{'name':ice('weather/gale')}]}
dump(a/'sounds.json',music)
translations={}
def t(key,cn,en):translations[key]=(cn,en)
t('tab.ice_world.snowfield','雪原','Snowfield')
t('effect.ice_world.frostbite','霜蚀','Frostbite')
t('effect.ice_world.rooted','冰缚','Icebound')
t('boss.ice_world.ascending','%s · 神格觉醒（无敌）','%s · Ascending (Invulnerable)')
t('boss.ice_world.divine','%s · 凛冬真身','%s · Winter Incarnate')
for key,cn,en in [
    ('wrong_realm','只有在雪原才能唤醒它。','The call only reaches the Snowfield.'),
    ('peaceful','和平难度下无法进行挑战。','Change from Peaceful to begin a challenge.'),
    ('busy','附近已有一位苏醒的首领。','A sovereign is already awake nearby.'),
    ('no_site','请清空宫殿中央的战斗场地。','Clear the center of the palace.'),
    ('route','%s  ·  坐标 %s / %s / %s','%s  ·  Coordinates %s / %s / %s'),
    ('missing_palace','附近找不到这座宫殿，请确认世界已开启生成结构。','No palace nearby. Check that structures are enabled.'),
    ('loading','宫殿仍在加载，稍后再试。','The palace is still loading. Try again shortly.'),
    ('passage','罗盘只连接主世界与雪原。','The compass links the Overworld and Snowfield.'),
    ('unsafe','未找到安全的落脚点，请换个位置。','No safe landing. Try from another location.'),
    ('blocked','无法穿越，请先下坐骑并确认维度已加载。','Dismount and check that the dimension is loaded.'),
    ('enter','雪原  ✦  寻找星辉冰晶与极光花','Snowfield  ✦  Seek star ice and aurora blooms'),
    ('home','已回到主世界','Back in the Overworld')
]:t('msg.ice_world.'+key,cn,en)
for key,cn,en in [('frost_troll','冰雪巨魔','Frost Troll'),('ice_emperor','冰雪帝王','Ice Emperor'),
                  ('snow_goddess','冰雪之神','Goddess of Snow'),('frost_orb','冰爆雪球','Frost Orb')]:
    t('entity.ice_world.'+key,cn,en)
    if key=='frost_orb':continue
    t('item.ice_world.'+key+'_spawn_egg',cn+' · 旧日信物',en+' Relic')
    dump(a/('models/item/'+key+'_spawn_egg.json'),{'parent':'minecraft:item/template_spawn_egg'})
for key,cn,en,info,hint in [
 ('snow_compass','雪原罗盘','Snow Compass','右键往返主世界与雪原，可重复使用','Use to travel between the Overworld and Snowfield'),
 ('troll_horn','霜骨号角','Rimebone Horn','右键前往獠牙石堡，潜行查看方位','Travel to Tusk Keep. Sneak to locate.'),
 ('troll_tusk','巨魔獠牙','Troll Tusk','',''),
 ('royal_decree','寒王诏书','Royal Decree','右键前往金顶王宫，潜行查看方位','Travel to the Golden Court. Sneak to locate.'),
 ('imperial_signet','帝王印玺','Imperial Signet','',''),
 ('millennial_ice_sword','千年冰剑','Millennial Ice Sword','命中使敌人遭受 3 秒霜蚀','Inflicts Frostbite for 3 seconds'),
 ('crystal_bow','冰晶弓','Crystal Bow','命中附加冰缚与霜蚀。满弦引爆 3.5 格星晶霜环，冻结并震伤周围敌怪。','Arrows inflict Icebound and Frostbite. Full draw shatters in a 3.5-block frost nova.'),
 ('divine_mirror','无冬之镜','Winterless Mirror','右键前往浮空神殿，潜行查看方位','Travel to the Sky Sanctum. Sneak to locate.'),
 ('heart_of_winter','凛冬之心','Heart of Winter','右键解除冰缚、霜蚀和缓慢，获得再生与抗性。冷却 45 秒','Use to cleanse cold and gain Regeneration and Resistance. 45s cooldown')
]:
    t('item.ice_world.'+key,cn,en)
    if info:t('item.ice_world.'+key+'.info',info,hint)
def item(key):
    o={'parent':'minecraft:item/handheld' if 'sword' in key else 'minecraft:item/generated','textures':{'layer0':ice('item/'+key)}}
    if 'bow' in key:o['parent']='minecraft:item/bow'
    if key=='crystal_bow':
        o['overrides']=[{'predicate':{'pulling':1,'pull':p},'model':ice('item/crystal_bow_'+str(i))} for i,p in enumerate([0,.65,.9])]
    dump(a/('models/item/'+key+'.json'),o)
    f=a/('textures/item/'+key+'.png')
    f.parent.mkdir(parents=True,exist_ok=True)
    im.save(f)
def blank():
    global im,draw
    im=Image.new('RGBA',(32,32))
    draw=ImageDraw.Draw(im)
N='#101934';B='#243963';J='#28638b';T='#25b8d2';I='#90f8ff';W='#f3ffff'
D='#763f35';G='#ef9c4d';Y='#ffe79a';P='#9b3754';L='#576eb5';F='#c8eeff'
def shape(c,*pts):draw.polygon(pts,fill=c)
def line(c,w,*pts):draw.line(pts,fill=c,width=w,joint='curve')
def orb(c,x,y,r):draw.ellipse((x-r,y-r,x+r,y+r),fill=c)
def gem(x,y,r):
    for size,col in [(r,N),(r-1,G),(r-2,I)]:
        if size>=1:shape(col,(x-size,y),(x,y-size),(x+size,y),(x,y+size))
    shape(T,(x,y-r+2),(x+r-2,y),(x,y+r-2))
    orb(W,x-1,y-1,1)
def star(x,y,r):
    line(W,1,(x-r,y),(x+r,y));line(W,1,(x,y-r),(x,y+r))
for key in ['snow_compass','divine_mirror','imperial_signet']:
    blank()
    if key=='imperial_signet':
        for r,c in [(10,N),(9,D),(8,Y),(6,G),(4,N),(3,'#00000000')]:orb(c,15,20,r)
        shape(N,(2,8),(8,2),(23,2),(29,8),(25,18),(6,18))
        shape(G,(4,9),(9,4),(22,4),(27,9),(23,16),(7,16))
        shape(P,(6,9),(10,5),(21,5),(25,9),(22,14),(8,14))
        gem(15,10,7)
    elif key=='snow_compass':
        for r,c in [(13,N),(12,D),(11,G),(10,Y),(9,B),(8,J),(7,N)]:orb(c,15,16,r)
        for k in range(8):
            x,y=round(15+10*math.cos(k*math.pi/4)),round(16+10*math.sin(k*math.pi/4))
            orb(B,x,y,1);orb(I,x,y,0)
        shape(T,(6,25),(12,13),(18,18));shape(W,(24,7),(12,13),(18,18));shape(I,(24,7),(15,16),(18,18))
        orb(D,15,16,3);orb(Y,15,16,2);orb(W,14,15,1)
    else:
        line(N,6,(16,16),(16,30));line(G,3,(16,16),(16,29))
        for r,c in [(11,N),(10,G),(9,Y),(8,L),(7,J),(6,I)]:orb(c,16,13,r)
        shape(F,(10,14),(17,7),(21,9),(12,18))
        for x in [5,27]:gem(x,13,5)
        gem(16,4,4);gem(16,23,5);star(15,12,4)
    item(key)
blank()
for c,w in [(N,5),(D,3),(G,1)]:line(c,w,(3,28),(13,18))
shape(N,(7,18),(23,2),(31,0),(29,9),(13,25))
shape(J,(9,18),(24,3),(29,2),(28,8),(13,23))
shape(I,(9,18),(24,3),(29,2),(12,21))
line(W,1,(10,18),(25,3),(29,2))
line(T,2,(14,20),(26,8))
line(N,5,(4,17),(6,17),(14,25),(14,28));line(G,3,(4,17),(6,17),(14,25),(14,28));line(Y,1,(4,16),(6,16),(15,25))
gem(10,21,5);orb(G,3,28,2);orb(Y,2,27,1);star(23,8,3)
item('millennial_ice_sword')
for idx in range(-1,3):
    blank()
    v=6-idx*2 if idx>=0 else 13
    line(F,1,(1,26),(v,31-v),(26,1))
    if idx>=0:
        line(D,3,(v,31-v),(24,7));line(Y,1,(v,31-v),(24,7));gem(25,6,4)
    arc=((1,26),(10,26),(21,21),(26,10),(26,1))
    for w,c in [(6,N),(4,J),(2,I)]:line(c,w,*arc)
    line(D,5,(17,23),(21,21),(23,17));line(G,2,(17,22),(21,20),(22,17))
    gem(10,26,4);gem(26,10,4);star(24,14,2)
    item('crystal_bow' if idx<0 else 'crystal_bow_'+str(idx))
for key in ['troll_tusk','troll_horn']:
    blank()
    shape(N,(1,29),(8,19),(10,13),(10,6),(18,2),(28,5),(30,11),(24,21),(15,27),(7,30))
    shape(G,(3,28),(10,18),(12,7),(18,4),(28,7),(28,10),(22,20),(15,25))
    shape(Y,(4,28),(10,18),(12,7),(18,4),(25,7),(17,20))
    line(W,2,(6,26),(12,16),(14,9))
    if key=='troll_horn':
        line(D,5,(9,17),(19,22));line(G,3,(9,17),(19,22))
        line(N,8,(11,5),(28,12));line(J,6,(11,5),(28,12));line(I,2,(11,4),(28,11))
        gem(20,10,5);gem(6,25,4)
    item(key)
blank()
for w,c in [(17,N),(15,G),(13,Y)]:line(c,w,(11,10),(20,22))
for i in range(3):line(D,1,(8+i*2,12+i*2),(15+i*2,7+i*2))
for x,y in [(11,9),(21,22)]:
    for w,c in [(6,N),(4,D),(2,G)]:line(c,w,(x-8,y+6),(x+8,y-6))
line(P,4,(9,20),(23,10));gem(16,15,5)
item('royal_decree')
blank()
for i in range(6):
    x,y=round(15+13*math.sin(math.pi*i/3)),round(15+13*math.cos(math.pi*i/3))
    for w,c in [(5,N),(3,T),(1,I)]:line(c,w,(15,15),(x,y))
    star(x,y,2)
gem(15,15,10);star(14,13,4);item('heart_of_winter')

seal=Image.new('RGBA',(256,256))
trace=ImageDraw.Draw(seal)
for rad,col,thick in [(123,'#affcff',2),(117,'#78c9f6',1),(88,'#ffdc96',2),(54,'#acdeff',2),(30,'#d7ffff',3)]:
    trace.ellipse((128-rad,128-rad,128+rad,128+rad),outline=col,width=thick)
def polar(r,i):
    a=math.pi*i/6
    return (round(128+math.sin(a)*r),round(128-math.cos(a)*r))
for i in range(12):
    diamond=[polar(120,i),polar(104,i+.26),polar(87,i),polar(104,i-.26),polar(120,i)]
    trace.line(diamond,'#b6f7ff',3)
    trace.line([polar(101,i),polar(109,i)],'#ffeecd',4)
    trace.line([polar(82,i),polar(52,i+.5),polar(82,i+1)],'#69dfff',2)
    if i%2==0:
        trace.line([polar(29,i),polar(102,i)],'#e7ffff',3)
        for s in [-1,1]:
            trace.line([polar(46,i),polar(75,i+s*.58),polar(89,i+s*.5)],'#c1fffd',3)
            trace.line([polar(64,i),polar(83,i+s*.34)],'#92cfff',2)
seal.save(a/'textures/entity/snow_seal.png')

def recipe(name,pattern,mapping):
    dump(d/('recipes/'+name+'.json'),{'type':'minecraft:crafting_shaped','pattern':pattern,
         'key':{k:{'item':v if ':' in v else 'minecraft:'+v} for k,v in mapping.items()},'result':{'item':ice(name)}})
recipe('snow_compass',[' S ','SCS',' S '],{'S':'snowball','C':'compass'})
recipe('troll_horn',[' BS','BS ','S  '],{'S':ice('star_ice'),'B':'bone'})
recipe('royal_decree',[' G ','PTP',' G '],{'G':'gold_ingot','T':ice('troll_tusk'),'P':'paper'})
recipe('divine_mirror',['ASA','SRS','ASA'],{'A':ice('aurora_bloom'),'S':ice('star_ice'),'R':ice('imperial_signet')})
for mob,items in [('frost_troll',['troll_tusk']),('ice_emperor',['imperial_signet','millennial_ice_sword','crystal_bow']),('snow_goddess',['heart_of_winter'])]:
    dump(d/('loot_tables/entities/'+mob+'.json'),{'type':'minecraft:entity','pools':[
        {'rolls':1,'entries':[{'type':'minecraft:item','name':ice(item)}]} for item in items]})
for need,give in [('minecraft:snowball',['snow_compass']), (ice('star_ice'),['troll_horn']), (ice('troll_tusk'),['royal_decree']), (ice('imperial_signet'),['divine_mirror'])]:
    dump(d/('advancements/recipes/'+give[0]+'.json'),{'criteria':{'has_material':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[need]}]}}},'rewards':{'recipes':[ice(x) for x in give]}})
prev=None
for obj,cn,en,desc,edesc in [
 ('snow_compass','指针向北','True North','用四个雪球围住指南针，制成雪原罗盘','Surround a compass with four snowballs'),
 ('star_ice','冻结的星光','Fallen Star','在雪原找到星辉冰晶，用骨头制作号角','Find star ice in the Snowfield and craft a horn with bones'),
 ('troll_tusk','撼地者','Earthshaker','夺取巨魔的獠牙，配合金锭与纸制成诏书','Win a tusk and pair it with gold and paper'),
 ('imperial_signet','王权旁落','Dethroned','取回印玺，收集极光花和星辉冰晶制作无冬之镜','Reclaim the signet and craft the mirror with star ice and aurora blooms'),
 ('heart_of_winter','冬尽','Winter’s End','见证真神降临，取得凛冬之心','Witness the ascension and claim the Heart of Winter')]:
    title='adv.ice_world.'+obj
    t(title,cn,en);t(title+'.desc',desc,edesc)
    objdata={'display':{'icon':{'item':ice(obj)},'title':{'translate':title},'description':{'translate':title+'.desc'},'frame':'challenge' if obj=='heart_of_winter' else 'task'},'criteria':{'obtain':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ice(obj)]}]}}}}
    if prev:objdata['parent']=ice('journey/'+prev)
    else:objdata['display']['background']=ice('textures/block/night_bricks.png')
    dump(d/('advancements/journey/'+obj+'.json'),objdata)
    prev=obj
t('item.ice_world.challenge','抵达内殿后依提示完成仪式，成功消耗一个信物。','Complete the rite in the inner court. Costs one relic on success.')
for k,cn,en in [
 ("ritual_troll_horn","持号角右键内殿战鼓三次，每次间隔不超过 6 秒","Sound the horn at the drum three times, within 6 s of each beat."),
 ("ritual_royal_decree","持剑右键西台、持弓右键东台，再向王座献上诏书","Use a sword on the west stand and a bow on the east. Present the decree at the throne."),
 ("ritual_divine_mirror","站在星盘 4 格内，仰望天顶，持镜按住右键 2 秒","Stand within 4 blocks of the astrolabe. Look straight up and hold Use for 2 s."),
 ("drum","持号角敲响正中的战鼓","Sound your horn at the drum."),
 ("beat","战鼓  %s / 3　  六秒内再次吹响号角","War drum  %s / 3    Sound the horn again within 6 s."),
 ("blade","持剑右键西侧剑台（面朝王座时在左侧）","Use a sword on the west stand, left as you face the throne."),
 ("archer","持弓右键东侧弓台（面朝王座时在右侧）","Use a bow on the east stand, right as you face the throne."),
 ("starlight","站在星盘四格内，仰望天顶，持镜按住右键两秒","Stay within 4 blocks of the astrolabe. Look straight up and hold the mirror for 2 s."),
 ("duel","西侧献剑意，东侧献弓意。持对应武器右键，无需消耗武器。","Use a sword in the west and a bow in the east. You keep both weapons.")
]:t("msg.ice_world."+k,cn,en)
for structure,cn,en,metal,armor,weapons in [
 ('tusk_keep','獠牙石堡','Tusk Keep','crag_ingot','crag',['seismic_maul','rime_cleaver']),
 ('golden_court','金顶王宫','Golden Court','sunsteel_ingot','sunsteel',['dawn_saber','corona_staff']),
 ('sky_sanctum','浮空神殿','Sky Sanctum','boreal_gem','boreal',['aurora_glaive','cloud_staff'])]:
    t('structure.ice_world.'+structure,cn,en)
    gear=weapons+[armor+'_'+part for part in ['helmet','chestplate','leggings','boots']]
    def entry(name,lo=None,hi=None):
        entry={'type':'minecraft:item','name':ice(name)}
        if lo:entry['functions']=[{'function':'minecraft:set_count','count':{'type':'minecraft:uniform','min':lo,'max':hi}}]
        return entry
    dump(d/('loot_tables/chests/'+structure+'.json'),{'type':'minecraft:chest','pools':[
        {'rolls':1,'entries':[entry(metal,3,6)]},
        {'rolls':2,'entries':[entry('star_ice',1,4),entry('aurora_bloom',1,3),entry('dawn_lantern',1,2),entry('star_tile',4,9)]},
        {'rolls':1,'conditions':[{'condition':'minecraft:random_chance','chance':.55}],'entries':[entry(s) for s in gear]}]})
for frag in ['fauna','fiends','ecology']:
    additions=json.loads((root/'tools'/(frag+'_spawn.json')).read_text(encoding='utf-8-sig'))
    for name,groups in additions.items():
        file=d/('worldgen/biome/'+name+'.json')
        biome=json.loads(file.read_text(encoding='utf8'))
        for group,entries in groups.items():
            replace={entry['type'] for entry in entries}
            biome['spawners'][group]=[entity for entity in biome['spawners'][group] if entity['type'] not in replace]+entries
        dump(file,biome)
t("block.ice_world.oath_altar","誓约祭坛","Oath Altar")
for k,cn,en in [
 ("gate","%s  ·  沿主道向北深入内殿，查看信物上的仪式说明","%s  ·  Follow the avenue north. Read the rite on your relic."),
 ("deep","%s  ·  内殿祭坛 %s / %s / %s","%s  ·  Inner altar %s / %s / %s."),
 ("false_altar","誓约只能在完整的内殿法阵中缔结","This shrine must stand in its original sanctuary."),
 ("stand_close","走近祭坛以缔结誓约","Move closer to the seal."),
 ("offering","请查看「%s」上的仪式说明。","Check the rite on %s."),
 ("half_seal","✧ 一道印记亮起。沿星尘前往另一侧。","One seal lit. Follow the motes to the other side."),
 ("paired","✦ 双印共鸣。回到中央祭坛献上信物。","Both seals resonate. Offer the relic at the center."),
 ("need_seals","请先持信物点亮左右两侧的印台。","Use the relic at both flanking seals first."),
 ("awake","✦  誓约已成  ·  %s 降临","Oath fulfilled  ·  %s awakens")
]: t("msg.ice_world."+k,cn,en)
for i,lang in enumerate(('zh_cn','en_us')):
    data={k:v[i] for k,v in translations.items()}
    for frag in ('wild','blocks','fauna','fiends','ecology','gear','divine','wardens','labyrinth','heraldry'):
        if not (root/'tools'/(frag+'_'+lang+'.json')).exists():continue
        data.update(json.loads((root/'tools'/(frag+'_'+lang+'.json')).read_text(encoding='utf-8-sig')))
    dump(a/('lang/'+lang+'.json'),data)
