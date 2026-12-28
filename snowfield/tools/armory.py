"""Generate the palette atlases, inventory sprites and recipe book for the five palace sets."""
from pathlib import Path
from PIL import Image,ImageDraw
import json, random, math
base=Path(__file__).resolve().parents[1]
a=base/'src/main/resources/assets/ice_world'
d=base/'src/main/resources/data/ice_world'
def save(path,data):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def ice(name):return 'ice_world:'+name
defs={
 'ember':('ember_ingot','赤烬锭','Ember Ingot','赤烬','Ember','93353a 401f3c cf5050 ff991f fffbde ffd874 ffe4a8 572c3a ff682f 991327'),
 'lunar':('lunar_prism','月影棱晶','Lunar Prism','月影','Lunar','454ba0 202350 8675cf 96bfee f7f6ff dbfaff a4dbff 352462 bc7dfd 30378f'),
 'crag':('crag_ingot','玄霜锭','Crag Ingot','岩卫','Crag','3b6776 1d3345 77939c d48b51 99f9fa f1b771 ffe5af 5b3f35 26afbf 802b34'),
 'sunsteel':('sunsteel_ingot','曜金锭','Sunsteel Ingot','曜金','Sunsteel','43518b 212744 6778ab e99933 fffbd6 ffe18f faefca 5c3444 e63a51 9e2245'),
 'boreal':('boreal_gem','极光宝石','Boreal Gem','天穹','Boreal','6369bb 2c295c 99a4e6 d1ebfa dbfff8 ffffff b2ebff 4e3680 2ccbb1 5371b6')}
mat_recipes={
 'ember':([ice('sunsteel_ingot'),'minecraft:diamond','minecraft:blaze_powder'],2),
 'lunar':([ice('boreal_gem'),'minecraft:gold_ingot','minecraft:amethyst_shard'],1),
 'crag':(['minecraft:iron_ingot',ice('star_ice'),ice('froststone')],1),
 'sunsteel':(['minecraft:gold_ingot',ice('star_ice'),'minecraft:blaze_powder'],1),
 'boreal':(['minecraft:diamond',ice('star_ice'),'minecraft:amethyst_shard',ice('aurora_bloom')],2)}
types={
 'helmet':('盔','Helm',['XXX','X X']),
 'chestplate':('胸甲','Chestplate',['X X','XXX','XXX']),
 'leggings':('护腿','Leggings',['XXX','X X','X X']),
 'boots':('靴','Boots',['X X','X X'])}
sets={
 'ember':('赤烬四件套 · 抗火与急迫 I','Ember set · Fire Resistance and Haste I'),
 'lunar':('月影四件套 · 水下呼吸，低于半血时每 3 秒回复 1 点生命','Lunar set · Water Breathing, heal 1 HP every 3s below half health'),
 'crag':('岩卫四件套 · 抗性提升 I','Crag set · Resistance I'),
 'sunsteel':('曜金四件套 · 力量 I','Sunsteel set · Strength I'),
 'boreal':('天穹四件套 · 速度 I 与缓降','Boreal set · Speed I and Slow Falling')}
weapons={
 'ember_rapier':('ember','烬火刺剑','Ember Rapier','右键直刺 8 格，贯穿并点燃 5 秒。冷却 4 秒','Pierce a line of foes up to 8 blocks away, igniting them for 5s. 4s cooldown',['  X',' X ','P  ']),
 'magma_axe':('ember','熔脉斧','Magma Axe','右键喷发熔柱，震飞 5 格内的敌人。冷却 9 秒','Erupt beneath enemies within 5 blocks, launching them upward. 9s cooldown',['XX','XP',' P']),
 'solar_disc':('ember','炽阳轮','Solar Disc','右键放出 7 格日轮，施加发光和虚弱 II 共 5 秒。冷却 8 秒','Illuminate and weaken nearby enemies for 5s within 7 blocks. 8s cooldown',[' X ','XLX',' X ']),
 'phoenix_rod':('ember','凤羽杖','Phoenix Rod','右键灭火并恢复 7 点生命，获得 6 秒抗火。冷却 22 秒','Extinguish yourself, heal 7 HP and resist fire for 6s. 22s cooldown',['FXF',' P ',' P ']),
 'flare_lance':('ember','熔星矛','Flare Lance','右键引爆瞄准点周围 3.5 格，点燃 3 秒。射程 24 格，冷却 7 秒','Blast a 3.5-block area up to 24 blocks away, igniting foes for 3s. 7s cooldown',['  X',' PL','P  ']),
 'moon_scythe':('lunar','暗月镰','Moon Scythe','右键收割前方 5 格，每命中一个敌人回复 2 点生命，上限 6 点。冷却 10 秒','Reap a 5-block semicircle. Recover 2 HP per enemy hit, up to 6 HP. 10s cooldown',['XXX','  P','  P']),
 'graviton_mace':('lunar','潮汐锤','Tidal Mace','右键将 8 格内的敌人拉向自己。冷却 10 秒','Pull enemies within 8 blocks toward you. 10s cooldown',['XXX','XPX',' P ']),
 'eclipse_dagger':('lunar','蚀影匕','Eclipse Dagger','右键获得 5 秒隐身与速度 III。冷却 16 秒','Gain Invisibility and Speed III for 5s. 16s cooldown',[' X','P ']),
 'winter_chime':('lunar','仲冬铃','Midwinter Chime','右键束缚 6 格内的敌人 2.5 秒。冷却 12 秒','Root enemies within 6 blocks for 2.5s. 12s cooldown',[' X ','XLX',' F ']),
 'arc_wand':('lunar','星链杖','Arc Wand','右键发射连锁星电，最多命中 5 个目标。射程 24 格，冷却 6 秒','Chain lightning through up to 5 targets. 24-block range, 6s cooldown',['X X',' L ',' P ']),
 'seismic_maul':('crag','裂岳战锤','Seismic Maul','右键震退半径 5 格内的敌怪，冷却 8 秒。也可采矿','Use for a 5-block shockwave. Mines as a pickaxe. 8s cooldown',['XXX','XPX',' P ']),
 'rime_cleaver':('crag','霜牙战斧','Rime Cleaver','命中施加 3 秒缓慢 II。右键劈出 5 格冰锋，冷却 6 秒。可伐木去皮','Hits slow foes for 3s. Use for a 5-block ice fan. 6s cooldown. Strips logs',['XX','XP',' P']),
 'dawn_saber':('sunsteel','拂晓军刀','Dawn Saber','右键向前突进，冷却 5 秒','Use to dash forward. 5s cooldown',['  X',' X ','P  ']),
 'corona_staff':('sunsteel','日冕权杖','Corona Staff','右键发射 22 格光束，命中敌怪使其发光。冷却 2 秒','Use to mark a hostile target with a 22-block solar ray. 2s cooldown',[' X ','XLX',' P ']),
 'aurora_glaive':('boreal','流光长戟','Aurora Glaive','右键向前扫出 8 格寒流，施加缓慢与虚弱。冷却 7 秒','Use for an 8-block slowing, weakening frost sweep. 7s cooldown',[' XX',' PX','P  ']),
 'cloud_staff':('boreal','踏云法杖','Cloud Staff','右键跃向高空并获得 7 秒缓降，冷却 14 秒','Use to launch upward with 7s of Slow Falling. 14s cooldown',['XFX',' P ',' P '])}
lang={'skill.ice_world.glacier':('右键斩出 7 格冰棱扇面，施加 4 秒冻伤。冷却 5 秒','Sweep a 7-block arc of crystals, inflicting Frostbite for 4s. 5s cooldown')}
def named(key,cn,en):lang['item.ice_world.'+key]=(cn,en)
def unlock(item,results):
    save(d/('advancements/recipes/'+results[0]+'.json'),{'criteria':{'material':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ice(item)]}]}}},'rewards':{'recipes':list(map(ice,results))}})
def shaped(key,rows,letter):
    chars=set(''.join(rows)) - {' '}
    ref={'X':ice(letter),'P':ice('rime_planks'),'L':ice('dawn_lantern'),'F':'minecraft:feather'}
    save(d/('recipes/'+key+'.json'),{'type':'minecraft:crafting_shaped','category':'equipment','pattern':rows,
             'key':{k:{'item':ref[k]} for k in sorted(chars)},'result':{'item':ice(key)}})
def tint(col,amt):
    return tuple(max(0,min(255,k+amt)) for k in bytes.fromhex(col[1:]))
N='#11152c'
def canvas():
    global im,draw
    im=Image.new('RGBA',(32,32))
    draw=ImageDraw.Draw(im)
def line(c,w,*pts):draw.line(pts,fill=c,width=w,joint='curve')
def poly(c,*pts):draw.polygon(pts,fill=c)
def box(c,x,y,u,v):draw.rectangle((x,y,u,v),fill=c)
def stone(x,y,r):
    for rr,c in [(r,N),(r-1,G),(r-2,J)]:
        poly(c,(x-rr,y),(x,y-rr),(x+rr,y),(x,y+rr))
    poly(L,(x-r+2,y),(x,y-r+2),(x,y))
    line(E,1,(x,y-r+1),(x+r-1,y))
def export(key,held=False):
    path=a/('textures/item/'+key+'.png')
    path.parent.mkdir(parents=True,exist_ok=True)
    im.save(path)
    save(a/('models/item/'+key+'.json'),{'parent':'minecraft:item/'+('handheld' if held else 'generated'),
         'textures':{'layer0':ice('item/'+key)}})
def shaft(end=(24,7)):
    for c,w in [(N,5),(K,3),(E,1)]:line(c,w,(3,28),end)
    for i in [5,9,16]:
        line(G,3,(i-1,30-i),(i+1,32-i))
    box(G,1,28,3,30);box(E,1,28,2,29)
def atlas(key,colors):
    rng=random.Random(key)
    for layer in [1,2]:
        texture=Image.new('RGB',(256,64),N)
        for i,c in enumerate(colors):
            for y in range(20):
                for x in range(48):
                    light=rng.randint(-9,9)-min(15,y)+6
                    if i in (0,2,3,5,8) and (x+y//2)%11 in (2,3):light+=12
                    if i in (1,7,9) and (x+y)%3==0:light-=9
                    if i==6:light+=int(math.sin(x*3.3+y//4)*13)
                    texture.putpixel((i%5*48+x,i//5*20+y),tint(c,light))
        path=a/f'textures/models/armor/{key}_layer_{layer}.png'
        path.parent.mkdir(parents=True,exist_ok=True);texture.save(path)
for name,(item,cn,en,zh,eng,hexes) in defs.items():
    colors=['#'+h for h in hexes.split()]
    B,D,S,G,L,E,F,K,J,R=colors
    atlas(name,colors)
    lang['armor.ice_world.'+name]=sets[name]
    named(item,cn,en)
    ingredients,quantity=mat_recipes[name]
    save(d/('recipes/'+item+'.json'),{'type':'minecraft:crafting_shapeless','category':'misc',
        'ingredients':[{'item':i} for i in ingredients],'result':{'item':ice(item),'count':quantity}})
    canvas()
    if name=='lunar':
        for r,c in [(14,N),(12,G),(10,B)]:
            poly(c,(16,15-r),(16+r*.75,15),(16,15+r),(16-r*.75,15))
        poly(J,(16,5),(16,25),(23,15));line(E,2,(9,15),(16,5),(19,9))
        stone(16,15,5)
    elif name=='boreal':
        poly(N,(2,12),(9,4),(22,4),(29,12),(16,28))
        poly(B,(4,12),(10,6),(21,6),(27,12),(16,26))
        poly(J,(5,12),(10,6),(21,6),(26,12),(16,21));poly(L,(10,6),(21,6),(16,12),(4,12))
        poly(S,(16,12),(26,12),(16,25));poly(F,(16,12),(11,12),(16,22))
        line(E,1,(21,11),(25,11));line(E,1,(23,9),(23,13))
    else:
        M,H=(S,J) if name=='crag' else (B,J) if name=='ember' else (G,E)
        poly(N,(1,17),(15,6),(27,6),(31,14),(17,25),(4,25))
        poly(D,(3,17),(16,8),(26,8),(29,14),(16,23),(5,23))
        poly(M,(3,17),(16,8),(26,8),(28,14),(15,23),(6,23))
        poly(H,(3,17),(16,8),(26,8),(13,17));poly(K,(13,17),(26,8),(28,14),(15,23))
        line(F,1,(5,17),(16,9),(24,9));line(H,1,(15,21),(27,12));line(E,1,(19,16),(23,13))
    if name=='ember':
        line(G,2,(8,16),(13,15),(17,11),(21,12),(25,9));line(E,1,(10,16),(15,14),(17,12))
        stone(17,13,4)
    export(item)
    unlock(item,[name+'_'+kind for kind in types]+[key for key,arg in weapons.items() if arg[0]==name])
    for kind,(suffix,term,pattern) in types.items():
        key=name+'_'+kind
        named(key,zh+suffix,eng+' '+term)
        shaped(key,pattern,item)
        canvas()
        if kind=='helmet':
            poly(N,(4,29),(4,12),(9,7),(22,7),(27,12),(27,29),(22,29),(19,20),(12,20),(9,29))
            poly(B,(6,27),(6,12),(10,9),(21,9),(25,12),(25,27),(22,26),(19,18),(12,18),(9,26))
            poly(S,(6,13),(10,9),(20,9),(15,13))
            line(G,2,(5,13),(15,16),(26,13))
            line(E,1,(6,12),(15,15),(25,12))
            box(D,11,18,20,20);line(S,2,(23,17),(24,24));line(S,2,(8,17),(7,24))
            for side in [-1,1]:
                x=16+side*10
                if name=='crag':
                    points=((x-side*3,12),(x+2*side,9),(x+3*side,3))
                    line(N,6,*points);line(F,4,*points);line(G,1,*points)
                    line(G,2,(x-side*3,24),(x-side*6,27))
                elif name=='lunar':
                    pts=((x-side*2,11),(x+2*side,6),(x-side,1))
                    line(N,5,*pts);line(G,3,*pts);line(E,1,*pts)
                    stone(x,19,3)
                elif name=='ember':
                    for z in range(3):
                        pts=((15+side*(z*2+2),13),(15+side*(4+z*4),z*2+2))
                        line(N,5,*pts);line(G if z==0 else J,3,*pts);line(L,1,*pts)
                elif name=='sunsteel':
                    for off,h in [(9,3),(4,6),(0,2)]:
                        xx=16+off*side
                        poly(N,(xx-3,12),(xx+side,h-1),(xx+2,12))
                        poly(G,(xx-2,12),(xx+side,h),(xx+1,12))
                        line(E,1,(xx,12),(xx+side,h))
                else:
                    for i in range(3):
                        pts=((x-side*3,14),(x+side*(1+i),4+i*3))
                        line(N,4,*pts);line(J if i==1 else E,2,*pts)
            stone(15,14,5)
        elif kind=='chestplate':
            poly(N,(1,8),(9,3),(12,3),(14,7),(17,7),(19,3),(22,3),(30,8),(30,17),(25,18),(25,28),(6,28),(6,18),(1,17))
            box(B,8,9,23,26);box(D,8,19,23,26)
            for pos in [17,20]:
                line(S,2,(9,pos),(15,pos+2),(22,pos))
            box(K,7,23,24,25);box(G,13,23,18,26);box(E,14,23,16,24)
            for side in [-1,1]:
                x=15+side*10
                poly(B,(x-3,7),(x+3,7),(x+3,15),(x-3,15))
                line(S,3,(x-side*5,5),(x+side*3,9))
                line(G,2,(x-3,14),(x+3,14))
                line(F if name=='crag' else E,2,(x,6),(15,13))
                if name!='sunsteel':
                    line(N,4,(x,8),(x+side*3,3));line(F,2,(x,8),(x+side*3,3))
                else:line(R,3,(x,8),(15,14))
            stone(15,13,5)
        elif kind=='leggings':
            box(N,5,4,26,14);box(N,5,13,14,28);box(N,17,13,26,28)
            box(B,7,6,24,12);box(D,7,6,13,26);box(D,18,6,24,26);box(K,6,6,25,9)
            line(G,1,(6,5),(25,5))
            for x in [7,18]:
                box(B,x,11,x+6,17);box(S,x,11,x+6,12);box(G,x,15,x+6,16)
                box(S,x,19,x+6,23);box(J,x+2,20,x+4,22);box(G,x,25,x+6,26)
            stone(15,8,4)
        else:
            for x,s in [(9,-1),(22,1)]:
                box(N,x-5,6,x+5,24)
                a0=x+3*s
                box(N,a0-5,19,a0+5,27)
                box(B,x-3,8,x+3,23);box(S,a0-4,21,a0+4,24)
                box(F if name=='crag' else G,x-5,7,x+5,10)
                box(G,x-4,18,x+4,20);box(E,a0-3,21,a0+3,21)
                stone(x,14,4)
        export(key)
    for key,(owner,cn2,en2,h1,h2,pattern) in weapons.items():
        if owner!=name:continue
        named(key,cn2,en2);named(key+'.info',h1,h2);shaped(key,pattern,item)
        canvas();shaft()
        if key=='ember_rapier':
            line(N,6,(10,21),(26,5));line(G,4,(10,21),(26,5))
            poly(E,(10,20),(30,0),(25,9),(12,22))
            line(L,1,(11,20),(29,2))
            for w,c in [(5,N),(3,J),(1,E)]:line(c,w,(4,14),(16,26),(9,29),(5,24))
            stone(10,21,4)
        elif key=='magma_axe':
            for coords in [[(1,8),(7,1),(15,6),(24,4),(17,16),(8,14)],[(15,15),(27,10),(25,18),(31,24),(24,30),(18,24)]]:
                poly(N,*coords);line(E,2,*coords[:3])
            poly(B,(4,8),(8,3),(14,8),(19,7),(14,14),(9,12))
            poly(B,(17,17),(25,13),(23,18),(29,23),(23,27),(20,23))
            line(J,2,(7,6),(14,11),(15,9),(21,17),(21,21),(26,23));stone(19,12,6)
        elif key=='solar_disc':
            canvas()
            for i in range(8):
                t=math.pi*i/4
                pt=lambda r,b:(15+r*math.cos(t+b),15+r*math.sin(t+b))
                poly(N,pt(10,0),pt(16,.18),pt(10,.87),pt(7,.5))
                poly(G,pt(10,.16),pt(14,.21),pt(10,.78));line(E,1,pt(10,.16),pt(14,.21))
            for r,c in [(11,N),(10,J),(8,E),(7,N),(6,(0,0,0,0))]:draw.ellipse((15-r,15-r,15+r,15+r),fill=c)
            stone(15,15,5)
        elif key=='phoenix_rod':
            for i in range(4):
                for pts in [[(17,14),(8-i,11-i*2),(4+i*4,2)],[(18,15),(21+i*2,23+i),(29,26-i*4)]]:
                    line(N,5,*pts);line(J if i%2 else G,3,*pts);line(E,1,*pts)
            stone(20,11,6);stone(27,4,4)
        elif key=='flare_lance':
            for pts in [[(10,11),(19,8),(30,1),(23,15),(20,21),(17,15)],[(11,17),(16,9),(29,2),(21,15),(14,20)]]:
                poly(N,*pts)
            poly(J,(12,12),(21,8),(28,3),(20,19),(19,14))
            line(E,2,(14,17),(28,3));line(G,2,(10,14),(17,21));stone(15,16,4)
        elif key=='moon_scythe':
            poly(N,(0,19),(3,8),(10,3),(20,1),(26,7),(30,16),(24,13),(18,8),(9,10))
            poly(G,(2,15),(5,8),(11,4),(19,2),(25,7),(28,14),(17,6),(8,9))
            line(J,2,(4,10),(11,5),(18,4),(24,8));line(L,1,(3,11),(9,5),(19,2));stone(22,8,5)
        elif key=='graviton_mace':
            for r,c in [(11,N),(10,B),(7,G),(5,D)]:draw.ellipse((20-r,11-r,20+r,11+r),fill=c)
            for b in [0,3]:
                line(N,4,(7,11+b),(15,18+b),(28,14+b),(30,8+b))
                line(E if b==0 else J,2,(7,11+b),(15,18+b),(28,14+b),(30,8+b))
            stone(20,10,6)
        elif key=='eclipse_dagger':
            canvas();shaft((16,15))
            poly(N,(9,15),(19,10),(26,4),(25,14),(16,23))
            poly(G,(11,15),(19,12),(24,7),(23,13),(16,21))
            line(J,2,(13,17),(22,12),(24,7));line(E,2,(7,12),(11,20),(19,24));stone(12,19,5)
        elif key=='winter_chime':
            canvas()
            for w,c in [(5,N),(3,G),(1,E)]:line(c,w,(11,10),(11,4),(19,4),(19,10))
            stone(15,25,5)
            poly(N,(2,23),(7,17),(8,10),(15,6),(22,10),(23,17),(29,23),(28,25),(3,25))
            poly(B,(5,23),(9,17),(10,11),(15,9),(20,11),(21,17),(26,23))
            line(G,2,(6,21),(24,21));stone(15,15,5)
            line(E,2,(10,16),(11,11),(15,9))
        elif key=='arc_wand':
            for w,c in [(5,N),(3,G),(1,L)]:
                line(c,w,(8,5),(12,14),(17,14),(17,19),(26,23))
                line(c,w,(12,14),(17,10),(21,10),(25,4))
            for x,y in [(8,5),(17,14),(26,23),(26,4)]:stone(x,y,4)
        elif key=='seismic_maul':
            for w,c in [(15,N),(12,B),(8,S)]:
                line(c,w,(12,6),(25,19))
            for x in [10,24]:
                line(N,5,(x-4,x-2),(x+4,x-10));line(G,3,(x-4,x-2),(x+4,x-10))
            line(F,1,(14,3),(26,15));stone(18,12,5)
        elif key=='rime_cleaver':
            poly(N,(3,4),(10,6),(17,4),(23,10),(22,19),(27,25),(18,24),(7,15))
            poly(S,(5,6),(12,8),(17,6),(21,10),(20,18),(24,23),(19,22),(9,14))
            poly(B,(7,7),(16,7),(20,11),(19,17),(13,14))
            line(E,2,(6,8),(9,14),(19,22),(23,22))
            line(G,2,(13,9),(21,17));stone(20,11,4)
        elif key=='dawn_saber':
            poly(N,(8,19),(17,14),(25,7),(30,0),(29,8),(25,15),(13,23))
            poly(G,(9,19),(18,15),(27,6),(28,9),(23,15),(12,22))
            line(E,1,(11,20),(22,14),(28,6))
            line(N,5,(5,15),(16,26),(18,25));line(G,3,(5,15),(16,26),(18,25))
            line(R,2,(3,27),(9,28),(13,31));stone(11,21,4)
        elif key=='corona_staff':
            for i in range(8):
                dx=math.sin(i*math.pi/4);dy=math.cos(i*math.pi/4)
                points=((21+6*dx,10+6*dy),(21+10*dx,10+10*dy))
                line(N,4,*points);line(E,2,*points)
            for r,c in [(8,N),(7,G),(6,D)]:draw.ellipse((21-r,10-r,21+r,10+r),fill=c)
            stone(21,10,6)
        elif key=='aurora_glaive':
            poly(N,(10,15),(15,6),(30,1),(26,14),(21,21),(19,16))
            poly(S,(12,14),(16,7),(28,3),(25,13),(21,19),(20,14))
            poly(J,(14,13),(16,7),(28,3),(21,12))
            line(E,1,(14,12),(17,8),(28,3),(24,13))
            line(G,3,(10,12),(19,21));stone(16,15,4)
        elif key=='cloud_staff':
            for i in range(3):
                for pts in [((16,13),(10+i*3,3-i)),((18,15),(28+i,21-i*3))]:
                    line(N,5,*pts);line(F if i!=1 else J,3,*pts)
            stone(21,10,7);line(E,1,(25,3),(29,3));line(E,1,(27,1),(27,5))
        export(key,True)
unlock('star_ice',[v[0] for v in defs.values()])
for idx,key in enumerate(['zh_cn','en_us']):
    save(base/('tools/gear_'+key+'.json'),{k:v[idx] for k,v in lang.items()})
print('Armory resources generated:',len(lang),'language keys')
