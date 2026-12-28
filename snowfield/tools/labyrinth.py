"""Bake four two-storey mazes, validate full-block routes and emit gameplay assets."""
from pathlib import Path
from collections import defaultdict,deque
import random,json,math,struct,sys
from PIL import Image,ImageDraw
tools=Path(__file__).resolve().parent
root=tools.parent/'src/main/resources'
d=root/'data/ice_world'
a=root/'assets/ice_world'
def dump(p,data):
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
def mc(k):return k if ':' in k else 'minecraft:'+k
def ice(k):return 'ice_world:'+k
local=[{},{}]
def tr(k,cn,en):
    local[0][k]=cn;local[1][k]=en
themes=[
('cinder_bastion','熔脉龙堡','Cinder Bastion','cinder_scale','熔心龙鳞','Molten Scale',
'副手拿打火石，主手持龙鳞右键焰台','Hold flint and steel offhand. Touch the fire altar with the scale.',
'polished_blackstone_bricks nether_bricks waxed_cut_copper red_nether_bricks shroomlight orange_stained_glass polished_blackstone_brick_stairs chiseled_polished_blackstone blackstone gilded_blackstone',
'blaze_powder','crag_ingot','slag_shaman','#ff7533'),
('bell_abbey','沉钟修院','Abbey of Bells','bell_clapper','回响钟槌','Echo Clapper',
'持钟槌按西、东、中的顺序敲响三座钟台','Chime the west, east and center plinths in that order.',
'deepslate_bricks smooth_stone gold_block polished_deepslate ochre_froglight yellow_stained_glass deepslate_brick_stairs chiseled_deepslate dark_oak_planks bookshelf',
'gold_ingot','sunsteel_ingot','vermilion_archer','#ffc441'),
('thorn_manor','荆庭冬苑','Thorn Manor','thorn_bud','荆棘花苞','Thorn Bud',
'副手奉上一朵虞美人，主手持花苞右键花台','Offer a poppy offhand. Use the bud on the flower altar.',
'dark_prismarine mossy_stone_bricks cherry_planks stripped_dark_oak_log pearlescent_froglight pink_stained_glass dark_prismarine_stairs flowering_azalea_leaves moss_block moss_block',
ice('aurora_bloom'),'boreal_gem','shard_hound','#ff89a4'),
('prism_nest','镜丝迷巢','Prism Nest','prism_lens','折光透镜','Refraction Lens',
'站在棱镜台正南第三格紫水晶上，持透镜右键棱镜台','Stand on the amethyst three blocks south of the altar. Use the lens on it.',
'purpur_block quartz_bricks amethyst_block polished_blackstone sea_lantern magenta_stained_glass purpur_stairs chiseled_quartz_block polished_diorite tinted_glass',
'amethyst_shard','lunar_prism','shard_spider','#c78aff')]
def draw_key(key,color):
    im=Image.new('RGBA',(32,32));dr=ImageDraw.Draw(im)
    def shape(pts,c):
        dr.polygon(pts,fill=c,outline='#191529',width=1)
    dark='#834b42';white='#fffbd9'
    if t==0:
        shape([(2,18),(6,6),(12,2),(14,8),(26,2),(29,17),(21,27),(14,31),(7,27)],dark)
        shape([(4,19),(8,9),(14,13),(24,5),(26,16),(19,24),(14,28)],color)
        shape([(7,18),(12,11),(14,17),(20,9),(21,15),(15,25)],'#ffd25f')
    elif t==1:
        shape([(3,26),(19,10),(22,14),(7,30)],dark)
        shape([(10,9),(16,3),(24,3),(29,9),(26,18),(20,20)],color)
        shape([(11,7),(14,4),(28,15),(25,19)],white)
        dr.line((6,26,16,16),color,2)
    elif t==2:
        shape([(5,28),(14,19),(14,28),(24,20),(30,20),(22,29),(7,30)],'#29ac83')
        shape([(5,5),(13,10),(17,1),(22,10),(28,5),(26,17),(19,23),(11,22),(5,14)],color)
        shape([(12,16),(18,8),(21,16),(17,20)],'#fee263')
    else:
        for r,c in [(14,'#191529'),(13,'#ffba55'),(11,'#291948'),(9,color),(7,'#3e52a2')]:
            dr.regular_polygon((16,16,r),8,fill=c)
        dr.polygon([(10,18),(16,8),(21,14),(16,24)],fill='#67eaff')
    dr.line((15,10,15,16),white);dr.line((12,13,18,13),white)
    im.save(a/'textures/item'/f'{key}.png')
    dump(a/'models/item'/f'{key}.json',{'parent':'minecraft:item/generated','textures':{'layer0':ice('item/'+key)}})
def assets():
    name,cn,en,key,cnkey,enkey,how,hint,_,mat,loot,guard,color=themes[t]
    tr('item.ice_world.'+key,cnkey,enkey)
    tr('item.ice_world.'+key+'.info',how,hint)
    tr('structure.ice_world.'+name,cn,en)
    draw_key(key,color)
    dump(d/f'recipes/{key}.json',dict(type='minecraft:crafting_shaped',pattern=[' S ','MBM',' S '],key={x:{'item':mc(v)} for x,v in zip('SMB',[ice('star_ice'),mat,'iron_ingot'])},result={'item':ice(key)}))
    dump(d/f'advancements/recipes/{key}.json',{'criteria':{'gem':{'trigger':'minecraft:inventory_changed','conditions':{'items':[{'items':[ice('star_ice')]}]}}},'rewards':{'recipes':[ice(key)]}})
    template=json.loads((d/'worldgen/structure/tusk_keep.json').read_text())
    template.update(type=ice('labyrinth'),style=name)
    dump(d/f'worldgen/structure/{name}.json',template)
    def item(k,count):return {'type':'minecraft:item','name':mc(k),'functions':[{'function':'minecraft:set_count','count':count}]}
    supply=['flint_and_steel','gold_ingot','poppy','amethyst_shard'][t]
    dump(d/f'loot_tables/chests/{name}.json',{'type':'minecraft:chest','pools':[{'rolls':1,'entries':[item(ice(loot),2)]},{'rolls':1,'entries':[item(supply,1)]},{'rolls':3,'entries':[item(ice('star_ice'),2),item('golden_carrot',2),item('iron_ingot',3),item('arrow',8),item(ice('aurora_bloom'),1),item('amethyst_shard',3)]}]})
def put(x,y,z,b):data[x,z][y]=b
def box(x,y,z,r,h,q,b):
    for i in range(x,r+1):
        for k in range(z,q+1):
            col=data[i,k]
            for v in range(y,h+1):
                if b:col[v]=b
                else:col.pop(v,None)
def rod(x,z,base,h,r,b):box(x-r,base,z-r,x+r,h,z+r,b)
def line(x,z,u,v,y,b):
    n=max(abs(x-u),abs(z-v)) or 1
    for i in range(n+1):put(round(x+(u-x)*i/n),y,round(z+(v-z)*i/n),b)
def ring(x,y,z,r,b,thick=1):
    for i in range(-r,r+1):
        for k in range(-r,r+1):
            if r-thick+.5<=math.hypot(i,k)<r+.5:put(x+i,y,z+k,b)
def graph(f):
    cells={(x,z) for x in range(-72,73,12) for z in range(8,81,12) if (x,z) not in stairs}
    link={c:c for c in cells}
    def group(c):
        while link[c]!=c:c=link[c]
        return c
    edges=[(c,(c[0]+dx,c[1]+dz)) for c in sorted(cells) for dx,dz in ((12,0),(0,12)) if (c[0]+dx,c[1]+dz) in cells]
    rng.shuffle(edges);openings=set()
    if t==0:edges.sort(key=lambda e: (e[0][1]!=e[1][1])*.46+rng.random())
    if t==1:edges.sort(key=lambda e: (e[0][0]!=e[1][0])*.52+rng.random())
    if t==3:edges.sort(key=lambda e: (abs(e[0][0])//12+e[0][1]//12)%2*.67+rng.random())
    for p,q in edges:
        if group(p)!=group(q) or rng.random()<.14:
            link[group(p)]=group(q)
            openings.add(((p[0]+q[0])//2,(p[1]+q[1])//2))
    for x,z in stairs:openings.add((x,z+(6 if f==0 else -6)))
    openings.add((0,86 if f==0 else 2))
    return openings
def transit(f,y,links):
    # Each floor has its own navigable footprint. Only the door locations are
    # constrained by the two maps and the old save's landing/chest positions.
    floor={}
    for x in range(-72,73,12):
        for z in range(8,81,12):
            if (x,z) in stairs:
                for i in range(-5,6):
                    for k in range(-5,6):floor[x+i,z+k]=alt
                continue
            rad=3.7+(x*23+z*17+f*5)%13/9.
            for i in range(-5,6):
                for k in range(-5,6):
                    if t==3:
                        d=max(abs(i),abs(k),.71*(abs(i)+abs(k)))
                        if d<=4:floor[x+i,z+k]=light if i==0 and k==0 else trim if d>=3.8 else 'tinted_glass'
                    elif t==2:
                        if math.hypot(i,k)<=rad:floor[x+i,z+k]=roof if f else 'rooted_dirt'
                    elif math.hypot(i,k)<rad:floor[x+i,z+k]=base
    for i,k in sorted(links):
        vertical=(i%12==0)
        bend=(1 if (i*7+k+f*11)%9<4 else -1) if t==2 else 0
        for length in range(-6,7):
            for w in range(-2,3):
                shift=w+round(bend*math.sin(length*math.pi/5))
                u,v=(i+shift,k+length) if vertical else (i+length,k+shift)
                if not 2<=v<=86:continue
                if t==0:b='polished_basalt' if abs(w)!=1 else trim
                elif t==2:b=base if abs(w)<=1 else roof
                else:b=trim if abs(w)==2 else 'light_blue_stained_glass'
                floor[u,v]=light if length==0 and abs(w)==2 else b
    for x in range(-78,79):
        for z in range(2,87):
            path=floor.get((x,z))
            close=any((x+i,z+k) in floor for i,k in [(1,0),(-1,0),(0,1),(0,-1)])
            if path:
                put(x,y,z,path)
                if t==0:
                    put(x,y+9,z,'basalt')
                    if x%12==0 and z%12==8:rod(x,z,y+7,y+9,0,light)
                    if abs(x)%12==6 or (z-2)%12==0:
                        put(x,y+6,z,alt)
                        if path==light:rod(x,z,y+1,y+5,0,trim)
                if t==2 and not f:
                    put(x,y+9,z,'mossy_cobblestone' if (x+z)%3 else 'rooted_dirt')
                    if x%6==0 and z%6==2:put(x,y+8,z,light)
            elif t==0:
                rod(x,z,y,y+9,0,'blackstone' if (x*5+z)%7 else 'basalt')
                if close:
                    h=1+(x*3+z*11)%3
                    rod(x,z,y+1,y+h,0,'polished_basalt')
                    if (x*z+z*7+x)%9==1:put(x,y+h,z,'gilded_blackstone' if x%2 else light)
            elif t==2:
                put(x,y,z,roof)
                h=(4+round(math.sin(x*.38+z*.52))) if f else 9
                rod(x,z,y+1,y+h,0,'azalea_leaves' if f else 'mossy_stone_bricks' if close else 'rooted_dirt')
                put(x,y+h,z,'flowering_azalea_leaves' if f else alt)
                if close and (x*17+z*27)%13==0:put(x,y+h-1,z,light)
            elif close or (x%12==0 and (z-2)%12==0) or (x%12==6 and z%12==8):
                rod(x,z,y,y+2,0,alt if f else decor)
                put(x,y+2,z,light if (x+z)%5==0 else glass)
    if t==0:box(-78,y+10,2,78,y+10,86,wall)
    if t==3:
        # Two-storey pylons at bridge joints suspend the upper decks.
        for x in range(-72,73,12):
            for z in range(8,81,12):
                if (x,z) in stairs:continue
                for sign in (-1,1):
                    rod(x+sign*3,z+sign*3,y, y+(9 if not f else 4),0,alt)
                    put(x+sign*3,y+(7 if not f else 5),z+sign*3,light)

def galleries():
    if t==1:
        for y in (0,10,20):box(-78,y,2,78,y,86,base if y<20 else roof)
    for f in (0,1):
        y=f*10
        openings=graph(f)
        if t!=1:
            transit(f,y,openings)
        else:
            for x in range(-78,79,12):
                for z in range(2,87,12):
                    rod(x,z,y+1,y+9,1,alt)
                    for k in (y+2,y+8):rod(x,z,k,k,1,trim)
                    for dx,dz in [(1,0),(0,1)]:
                        if x+12*dx>78 or z+12*dz>86:continue
                        u,v=x+6*dx,z+6*dz
                        box(x+2*dx,y+1,z+2*dz,x+10*dx,y+9,z+10*dz,wall)
                        for j in (3,9):
                            box(x+j*dx,y+3,z+j*dz,x+j*dx,y+7,z+j*dz,alt)
                            put(x+j*dx,y+5,z+j*dz,light)
                        if (u,v) in openings:
                            for w,h in ((2,5),(1,6),(0,7)):
                                box(u-w*dx,y+1,v-w*dz,u+w*dx,y+h,v+w*dz,None)
                            put(u,y+8,v,light)
                        else:
                            box(u-2*dx,y+3,v-2*dz,u+2*dx,y+6,v+2*dz,glass if (u+v+f)%4 else decor)
                            box(u,y+2,v,u,y+7,v,trim)
                        box(u-4*dx,y+9,v-4*dz,u+4*dx,y+9,v+4*dz,trim)
            for x in range(-72,73,12):
                for z in range(8,81,12):
                    if (x,z) in stairs:continue
                    k=rng.randrange(4)
                    for side in (-1,1):
                        for s in (-1,1):
                            put(x+side*4,y,z+s*4,light)
                            if k==0:rod(x+side*3,z+s*3,y+1,y+3,0,decor)
                            if k==1:put(x+side*4,y+1,z+s*4,'bookshelf')
                            if k==2:put(x+side*3,y+1,z+s*3,trim)
                            if k==3:rod(x+side*3,z+s*3,y+6,y+8,0,glass)
                    ring(x,y,z,k+1,trim)
                    put(x,y+9,z,light)
                    if k==3:rod(x,z,y+7,y+8,0,light)
        for side in (-1,1):
            for x,z in [(24,20),(72,56),(48,68),(12,44)]:
                chests.append((side*x,y+1,z))
            for x,z in [(60,20),(24,56),(48,32),(36,80),(72,68)]:
                guards.append((side*x,y+1,z))
    for x,z in stairs:
        box(x-2,1,z-4,x+2,18,z+5,None)
        for i in range(10):
            for a in range(x-2,x+3):
                box(a,1,z+5-i,a,i,z+5-i,wall)
                put(a,i+1,z+5-i,step)
            for a in (x-3,x+3):
                rod(a,z+5-i,1,i+2,0,trim if i%2 else light)

# Each scene uses its own span, flooring and supports. The 47-block combat disk,
# stairs and ritual pads stay at the same coordinates for saves and guide maps.
def disc(u,y,v,r,b):
    for i in range(-r,r+1):
        for k in range(-r,r+1):
            if i*i+k*k<=(r+.4)**2:put(u+i,y,v+k,b)
def beam(p,q,b,width=0):
    n=max(abs(q[i]-p[i]) for i in range(3)) or 1
    for k in range(n+1):
        x,y,z=(round(p[i]+(q[i]-p[i])*k/n) for i in range(3))
        rod(x,z,y,y,width,b)
def polar(a,r):return round(math.sin(a)*r),round(math.cos(a)*r)-52
def chain(x,z,y,end):
    rod(x,z,y,end,0,'chain')
    rod(x,z,y-1,y,1,light)
    put(x,y-2,z,trim)
def gateway():
    for x in range(-9,10):
        for z in range(86,99):
            put(x,0,z,trim if abs(x)==7 or z in (90,98) else base)
    # Don't overwrite the maze's front doors.
    for sign in (-1,1):
        for z in (89,94,98):
            rod(sign*8,z,1,3,0,alt)
            put(sign*8,4,z,light)
def seal():
    for x in (-8,0,8) if t==1 else (0,):
        ring(x,10,-23,3,trim)
        ring(x,10,-23,2,light)
        put(x,11,-23,altar)
        if t==1:
            for k in range({-8:1,8:2,0:3}[x]):put(x+k,10,-24,light)
    if t==3:put(0,10,-20,'amethyst_block')
def fire():
    # A bridge of iron ribs. A lit furnace mouth connects to the upper maze.
    for z in range(-28,2):
        for x in range(-8,9):
            box(x,10,z,x,22,z,None)
            put(x,10,z,base if abs(x)<6 else trim)
            if abs(x)==8:
                rod(x,z,11,22,0,alt if z%4 else trim)
                if z%4==0:rod(x,z,13,17,0,light)
            put(x,22,z,roof)
            if z%6==0:
                h=22-max(0,abs(x)-3)
                put(x,h,z,light if x%5==0 else trim)
                if abs(x)>5:rod(x,z,h,21,0,trim)
    # Entry hall carved into the lower strata. Fangs flank the passage.
    for z in range(87,99):
        for x in range(-18,19):
            put(x,0,z,wall if abs(x)>8 else base)
            put(x,18,z,'blackstone')
            if abs(x)>15 or z==98 and abs(x)>2:rod(x,z,1,18,0,alt)
            if abs(x) in (7,14):put(x,0,z,light)
            if z==98 and abs(x)<=2:rod(x,z,8,18,0,wall)
    for s in (-1,1):
        for x in (6,11,15):
            for y in range(1,10+x//3):
                u=s*(x-y//5)
                rod(u,89,y,y,max(0,2-y//4),'bone_block' if y%6 else trim)
        for x in (5,9,13):
            rod(s*x,89,14,17,0,light)
        rod(s*8,94,1,15,1,wall)
        rod(s*8,94,10,12,1,light)
    # Light at the roof and in the continuous forge stacks.
    for x in (-72,-48,-24,0,24,48,72):
        for z in (8,32,56,80):
            line(x-4,z,x+4,z,20,light)
    # Seal the columns at both doorways where gallery pillars extend beyond walls.
    for x in range(-5,6):
        for z in (86,87):
            box(x,1,z,x,7,z,None)
            put(x,8,z,trim if abs(x)>2 else light)
def bell(x,z,r,y):
    for k in range(2*r+1):
        width=max(1,round(r*(.44+.56*(1-k/(r*2))**2)))
        ring(x,y+k,z,width,trim if k%5 else 'waxed_cut_copper',2)
    rod(x,z,y-3,y+2*r+1,0,alt);rod(x,z,y-4,y-2,1,light)
def belfry(x,z,r,start,top):
    # Square, open bell chamber above a stone clock face.
    for sx in (-1,1):
        for sz in (-1,1):
            u,v=x+sx*r,z+sz*r
            rod(u,v,start,top,1,alt)
            for y in range(start+5,top-6,10):rod(u,v,y,y,1,light)
            rod(u,v,top-3,top-2,2,trim)
            rod(u,v,top,top+5,0,trim)
    for y in (start,top-2*r-7,top):
        box(x-r-1,y,z-r-1,x+r+1,y,z+r+1,trim)
        box(x-r,y+1,z-r,x+r,y+1,z+r,wall)
    if start+2 < top-2*r-9:
        for y in range(start+1,top-2*r-7):
            for s in (-1,1):
                z1=z+r*s
                for k in range(-r+2,r-1):
                    b=glass if abs(k)<=1 and y%12 in range(3,10) else wall
                    put(x+k,y,z1,b);put(x+r*s,y,z+k,b)
        mid=top-2*r-r-10
        for s in (-1,1):
            for i in range(-r+1,r):
                for k in range(-r+1,r):
                    rad=math.hypot(i,k)
                    if rad<=r-1:
                        c=trim if rad>r-2 or (i==0 and k>=0) or (i>0 and k==-i) else light
                        put(x+i,mid+k,z+s*(r+1),c)
    bell(x,z,r-1,top-2*r)
    for h in range(r+4):
        size=max(0,r+2-h)
        box(x-size,top+2+h,z-size,x+size,top+2+h,z+size,roof if h%4 else trim)
    rod(x,z,top+r+6,top+r+9,0,light)
def abbey():
    # Cross nave with four projecting side chapels. The barrel vault and
    # pitched roofs follow two perpendicular ridgelines rather than a dome.
    for x in range(-72,73):
        for dz in range(-40,54):
            z=dz-52
            a,b=abs(x),abs(dz)
            cross=(a<=70 and b<=12) or (a<=12 and -39<=dz<=53)
            if max(a,b)>30 and not cross:continue
            put(x,10,z,base if (a+b)%7 else 'polished_diorite')
            exterior=(not cross and (a>=29 or b>=29)) or (max(a,b)>30 and
                    (b==12 or a==12 or b==39 and dz<0 or a==70))
            if exterior:
                rod(x,z,0,8,0,wall if (x+z)%5 else alt)
                put(x,9,z,trim)
            if a<=4 or b<=4:
                put(x,10,z,'red_wool' if min(a,b)<4 else trim)
            if a in (8,16,24) or b in (8,16,24):
                put(x,10,z,trim if max(a,b)<=26 else alt)
            if (a%9,b%9)==(5,5):put(x,10,z,light)
            if max(a,b)<=30:
                h=58-max(0,min(a,b)-2)*2//3
            else:h=47-min(a,b)
            put(x,h,z,trim if min(a,b)%8==0 else roof)
            if a==0 or b==0:put(x,h+1,z,light)
            if exterior:
                i=min(a,b)
                for y in range(11,h):
                    c=alt if y%8 else trim
                    if 16<=y<35 and i%8 in range(1,7):
                        c=light if y in (17,33) or i%8==4 else glass
                    put(x,y,z,c)
    # Deep pointed arches with stone piers and colored clerestory panels.
    for s in (-1,1):
        for pole in (12,26):
            for u in (-26,26):
                for x,dz in [(u,pole*s),(pole*s,u)]:
                    z=dz-52
                    rod(x,z,11,44,1,wall)
                    for y in (12,18,32,40):rod(x,z,y,y+1,2,trim)
                    rod(x,z,16,29,0,light)
        for k in (-26,-12,12,26):
            for i in range(-27,28):
                h=54-math.ceil(abs(i)*.83)
                rod(i,k-52,h,h+2,0,trim)
                rod(k,i-52,h,h+2,0,trim)
                if i%9==0:
                    put(i,h-1,k-52,light);put(k,h-1,i-52,light)
        belfry(s*54,-52,9,11,64)
    # Brass and ruby inlays beneath the bell striker.
    for r in (3,6):
        ring(0,10,-52,r,trim)
        for i in range(8):
            x,z=polar(math.tau*i/8,r)
            put(x,10,z,light)
    bell(0,-52,8,38)
    for s in (-1,1):
        for k in (-22,22):
            chain(k,-52+s*22,31,44)
    # Three tall pitched transepts over the maze interlock a longitudinal aisle.
    for x in range(-78,79):
        for z in range(2,87):
            edge=min(abs(x),abs(abs(x)-48),abs(z-24),abs(z-64))
            if edge<12:
                y=35-edge
                put(x,y,z,roof if edge not in (0,10) else trim)
                if abs(x)==78 or z in (2,86):rod(x,z,21,y-1,0,glass)
            elif (x%12,z%12)==(0,8):rod(x,z,21,23,0,light)
    for s in (-1,1):
        belfry(s*48,64,9,21,70)
        belfry(s*22,24,6,21,46)
    belfry(0,24,8,21,72)
    for s in (-1,1):
        rod(s*10,92,0,19,1,alt)
        rod(s*10,92,4,6,1,light)
    for x in range(-11,12):
        h=22-abs(x)
        rod(x,92,h,h+3,1,trim)
    bell(0,92,4,11)
def tree(x,z,y,h,seed):
    bark='stripped_dark_oak_log';leaf='flowering_azalea_leaves'
    end=y+h
    for k in range(h):
        rod(x+round(math.sin(.2*k+seed)),z,y+k,y+k,max(1,(h-k)//10),bark)
    for j in range(5):
        a=1.257*j+seed
        u,v=x+round(6*math.sin(a)),z+round(6*math.cos(a))
        level=end-(j*7)%6
        beam((x,end-10,z),(u,level,v),bark,1)
        for k in range(-3,5):
            r=round(5.6-.23*k*k)
            disc(u,level+k,v,r,leaf if (j+seed)%2 else 'cherry_leaves')
        for sign in (-1,1):
            rod(u+sign*3,v,level-9+j%5,level-2,0,'azalea_leaves')
            put(u+sign*3,level-10+j%5,v,light)
def garden():
    # Cut the ceiling away and turn the upper partitions into clipped hedges.
    for (x,z),c in list(data.items()):
        if z<1 or z>87:continue
        h=14+round(math.cos(x*.38+z*.27))
        for y,b in list(c.items()):
            if y>max(17,h) or y>h and b!=alt:del c[y]
            elif 11<=y<=h and b in (wall,glass,decor):c[y]='flowering_azalea_leaves' if y==h else 'azalea_leaves'
            elif y in (15,16,17) and b==alt:c[y]='cherry_leaves'
            elif y==10 and b==base:c[y]=roof if (x+3*z)%7 else 'rooted_dirt'
    for x in (-66,-42,-18,18,42,66):
        for z in (14,38,62):
            tree(x,z,11,18+(x+z)%5,(x+z)%19)
    # Two living arches and an open-air trellis, with no walls between the trees.
    for z in range(-23,2):
        for x in range(-7,8):
            put(x,10,z,base if abs(x)<5 else trim)
            if abs(x)==7:rod(x,z,11,12,0,'flowering_azalea_leaves')
    for z in (-12,-2):
        for s in (-1,1):rod(s*6,z,11,20,0,alt)
        for x in range(-7,8):
            h=23-abs(x)//2
            rod(x,z,h,h+1,1,'cherry_leaves');put(x,h-1,z,light if x%4==0 else trim)
    # A blossom-shaped terrace encircled by branching cherry trees.
    for x in range(-39,40):
        for dz in range(-39,40):
            z=dz-52
            r=math.hypot(x,dz);a=math.atan2(x,dz)
            edge=34+3*math.cos(8*a)
            if r>edge:continue
            petal=12+9*math.cos(5*a)**2
            put(x,10,z,roof if r>25 else 'calcite' if r<petal else base)
            if abs(r-petal)<.8:put(x,10,z,trim)
            if abs(r-petal*.74)<.9:put(x,10,z,'pink_concrete')
            if r>edge-2 and (abs(x)>7 or dz<0):
                rod(x,z,11,12+(x+z)%2,0,'flowering_azalea_leaves')
            if r>25 and (abs(x)>8 or dz<0):
                rod(x,z,0,9,0,alt if (x+z)%9==1 else wall)
                if (x*1733+z*5)%31==0:put(x,11,z,'pink_tulip' if x%2 else 'poppy')
    for r in (5,24):ring(0,10,-52,r,trim)
    for i in range(10):
        for j,r in enumerate((4,9,15,21)):
            x,z=polar((i+.06*j)*math.tau/10,r)
            put(x,10,z,light)
    for r in (1,2):ring(0,10,-52,r,'pink_concrete')
    for i in range(8):
        a=i*math.tau/8
        x,z=polar(a,21)
        put(x,10,z,light)
        if not i:continue
        x,z=polar(a,33)
        tree(x,z,10,33+(i*3)%9,i)
        for k in range(27):
            h=10+round(math.sin(k*math.pi/26)*8)
            u,v=polar(a+(k-13)*.03,28)
            put(u,h,v,trim if k%3 else light)
            put(u,h+1,v,'azalea_leaves')
    # The queen's throne is an enormous open rose on the northern trunk.
    for k in range(8):
        a=math.tau*k/8
        for j in range(14):
            dx=round(math.cos(a)*j)
            dy=round(math.sin(a)*j)
            rod(dx,-82+(j//4),28+dy,28+dy+1,max(0,4-abs(j-8)//2),
                'pink_stained_glass' if k%2 else 'cherry_leaves')
    rod(0,-79,25,31,2,light)
    for s in (-1,1):
        tree(16*s,93,0,21,3+s)
    for i in range(-13,14):
        h=round(14*math.sqrt(1-(i/13)**2))+2
        rod(i,92,h,h+2,1,'cherry_leaves')
        put(i,h-1,92,light if i%4==0 else 'flowering_azalea_leaves')
def shard(x,z,y,height,slope,salt):
    for k in range(height):
        r=max(0,round(min(4,(height-k)*.23)))
        u=x+round(k*slope)
        for i in range(-r,r+1):
            for j in range(-r,r+1):
                if abs(i)+abs(j)>r:continue
                b=light if k%8==0 else (glass if i+j>=0 else trim)
                put(u+i,y+k,z+j,b if (i+k+salt)%5 else 'purple_stained_glass')
def undercroft(x,z,r,y,depth,seed):
    # Faceted island underside, tapered toward a hanging crystal.
    for dx in range(-r,r+1):
        for dz in range(-r,r+1):
            rr=math.hypot(dx,dz)/r
            if rr>1:continue
            length=max(1,int((1-rr)**1.35*depth+2*math.cos(dx*.9+dz*.4+seed)))
            v=data[x+dx,z+dz]
            for k in range(length):
                b=alt if k<length/3 else 'purpur_block' if (dx+dz)%5 else 'amethyst_block'
                if k==length-1 and (dx*5+dz+seed)%19==0:b=light
                v.setdefault(y-k,b)
    rod(x,z,y-depth-4,y-depth,0,light)
def nest():
    for x in range(-60,61,24):
        for z in (8,32,56,80):undercroft(x,z,5,-1,12+(x+z)%8,x)
    for i,x in enumerate((-66,-42,-18,18,42,66)):
        for z in (14,50,74):
            h=17+(z+i)%14
            shard(x,z,21,h,math.copysign(.21,x),i)
            if x<66:
                u=x+(36 if x==-18 else 24)
                for k in range(x,u+1):
                    fy=round(30+8*math.cos(math.tau*(k-x)/(u-x)))
                    put(k,fy,z,'light_blue_stained_glass' if k%6 else light)
    # Narrow sky bridge with rails. No full footprint beneath the open void.
    for z in range(-25,2):
        for x in range(-6,7):
            put(x,10,z,trim if abs(x)>=5 else 'light_blue_stained_glass')
            if abs(x)==6:rod(x,z,11,12,0,light if z%5==0 else alt)
    # The battle floor is an octagonal glass web, suspended from crystal pylons.
    for x in range(-33,34):
        for dz in range(-33,34):
            z=dz-52
            metric=max(abs(x),abs(dz),(.706*(abs(x)+abs(dz))))
            if metric>32:continue
            m=round(metric)
            put(x,10,z,trim if m in (4,11,19,25,31,32) else glass if m%3==0 else 'light_blue_stained_glass')
            if m>=31 and (abs(x)>6 or dz<0):
                rod(x,z,11,12,0,trim if m==32 else 'tinted_glass')
    undercroft(0,-52,12,9,18,0)
    for j in range(12):
        a=j*math.pi/6
        line(*polar(a,0),*polar(a,32),10,base)
        for r in (4,11,19,25,31):
            x,z=polar(a,r);put(x,10,z,light)
        if j==0:continue
        x,z=polar(a,32)
        undercroft(x,z,6,9,18+j%4*3,j)
        shard(x,z,10,41-3*(j%4),math.sin(a)*.16,j)
        u,v=polar(a,9)
        beam((x,42,z),(u,53,v),'light_blue_stained_glass')
        beam((x,36,z),(u,42,v),trim if j%2 else light)
    # Four scalloped concentric silk nets and a suspended amethyst cocoon.
    for r in (8,15,22,29):
        for i in range(181):
            a=math.tau*i/180
            x,z=polar(a,r)
            y=round(55-r*.43-3*(1-math.cos(12*a)))
            put(x,y,z,light if i%5==0 else 'light_blue_stained_glass')
    for i in range(22):
        ring(0,35+i,-52,round(8*math.sin(i/21*math.pi)),light if i%4==0 else glass,2)
    # Detached crystal satellites with pointed keels and silk tethers.
    for s in (-1,1):
        for dz in (-76,-42,-15):
            x=58*s
            undercroft(x,dz,13,13,29,2)
            shard(x,dz,14,24,s*.3,dz)
            beam((x,dz%13+19,dz),(s*27,25,-52),'light_blue_stained_glass')
    for s in (-1,1):
        shard(13*s,93,0,24,-s*.38,s)
    undercroft(0,92,9,-1,14,0)
    for dx in range(-9,10):
        rod(dx,99,0,2,0,trim if dx%3 else light)
    for s in (-1,1):
        for z in range(87,99):
            rod(s*9,z,1,2,0,trim if z%3 else light)
        rod(s*9,98,1,4,0,light)

def dragon_chasm():
    # Basalt fissure, lava below a glass deck. Curved white ribs rise from
    # both sides of the fossil spine. No cuts above the subterranean ceiling.
    for z in range(-98,-24):
        dz=z+52
        extent=round(37+4*math.sin(z*.31)+2*math.cos(z*.7))
        for x in range(-extent,extent+1):
            a=abs(x)
            if a>=extent-2 or z<=-97:
                rod(x,z,5,43,0,'basalt')
                continue
            if dz>=24 and a<=8:continue
            y=47-round(6*a/extent)+round(2*math.sin(.7*x+z))
            put(x,y,z,'basalt')
            if z<=-79 and abs(x)<25 and x%6==0:rod(x,z,y-4,y-1,0,light)
            river=abs(x-round(2*math.sin(z*.4)))
            put(x,5,z,light if (z*13+x)%9 else 'magma_block')
            put(x,6,z,glass)
            if river<=8:
                put(x,10,z,'polished_basalt' if river>1 else 'bone_block')
                if z%4==0:put(x,10,z,trim if river<5 else alt)
            elif a<=24:
                put(x,10,z,'orange_stained_glass' if (x+dz)%13 else 'black_stained_glass')
            if a==24 or z==-96:rod(x,z,10,11,0,trim)
            if z==-25 and a>8:rod(x,z,6,y,0,'basalt')
            if z==-78 and a<=24:rod(x,z,10,11,0,trim)
    for s in (-1,1):
        for n,z in enumerate(range(-76,-29,8)):
            peak=38+(n%3)*2
            path=[(s*25,8,z),(s*29,24,z-3),(s*25,33,z-4),(s*15,peak,z-6),(s*7,peak+1,z-8)]
            for j in range(4):beam(path[j],path[j+1],'bone_block',1 if j<3 else 0)
            beam((s*5,10,z),(s*21,10,z+2),'bone_block',1)
            for x in range(7,23):put(s*x,10,z+3,trim)
        for x in (8,13,18):
            beam((s*x,22,-81),(s*(x+5),37,-91),'bone_block',1)
    # Fossilised skull staring down the causeway, fire in the eye sockets.
    for z in range(-91,-76):
        for y in range(12,34):
            for x in range(-19,20):
                a=abs(x)
                if (a/17)**2+((y-23)/11)**2+((z+86)/10)**2>1:continue
                eye=(a-8)**2+(y-24-round(a*.28-2))**2
                b='bone_block'
                if y<19 and a<12:b=alt
                if eye<20:b=light if eye<8 else 'blackstone'
                if abs(a-2)<2 and 20<=y<=22:b='blackstone'
                put(x,y,z,b)
    for x in range(-12,13,3):
        rod(x,-77,16-(x%5),19,0,'bone_block')
    for s in (-1,1):
        for z in (-29,-38,-50,-65,-78):
            chain(s*20,z,37,42)

def organ():
    # Concert nave: the entire apse is a playable-looking pipe facade.
    for x in range(-23,24):
        a=abs(x)
        z=-79-a//10
        rod(x,z-2,11,41,0,'dark_oak_planks')
        if x%2==0:
            top=24+round(14*abs(math.cos(x*.217)))+(4 if a==0 else 0)
            rod(x,z,15,top,0,'iron_block')
            for h in (15,19,top-1):put(x,h,z,trim)
            put(x,18,z,'black_concrete')
            put(x,top,z,light)
        for i in range(3):
            rod(x,z+1+i,11,14-i,0,'dark_oak_planks')
            put(x,15-i,z+1+i,'quartz_block' if x%7 in (1,3) or i==2 else 'black_concrete')
    for s in (-1,1):
        for z in range(-74,-30,6):
            for j in (0,1,2):
                rod(s*(25+j),z,11,12,0,'dark_oak_planks')
                put(s*(25+j),12,z+1,'red_wool')
        for z in (-70,-52,-34):
            for k in range(-5,6):
                for y in range(17,36-abs(k)):
                    put(s*28,y,z+k,['blue_stained_glass','red_stained_glass','orange_stained_glass',light][(abs(k)+y//5)%4])
    for x in range(-22,23):
        for z in range(-74,-29):
            a=abs(x)
            if a<6:put(x,10,z,trim if a==5 else 'red_wool')
            elif a%6:put(x,10,z,'dark_oak_planks' if z%6 else 'spruce_planks')
            else:put(x,10,z,light if z%6==0 else alt)

def valley():
    # Meandering frozen stream, stone stepping slabs and an asymmetric icefall.
    for z in range(-76,-27):
        mid=round(6*math.sin((z+52)*.15))
        for x in range(-24,25):
            a=abs(x-mid)
            b=roof if a>5 else 'packed_ice' if a<5 else 'calcite'
            if z in (-69,-68,-51,-52,-53,-35,-34) and a<=7:b=trim
            if a<=4 and (x+z*5)%11==0:b=light
            if a>6 and (x*x+z*13)%19==0:b='flowering_azalea_leaves'
            put(x,10,z,b)
    for x in range(-41,43):
        z=-80-round(2*math.cos(x*.34))
        h=round(25+7*math.sin(x*.29)+7*math.cos(x*.11))
        for i in range(6):
            u=z-i
            rod(x,u,0,h+i,0,'mossy_cobblestone' if i==0 else wall)
            rod(x,u,h+i,h+i+2,0,'moss_block')
        if -14<x<-5 or 2<x<6:
            for y in range(11,h+4):
                put(x,y,z+1,light if y%6==0 else 'blue_ice')
                put(x,y,z+2,'light_blue_stained_glass' if x%3 else 'packed_ice')
            rod(x,z+3,11,13+(x%4),0,'snow_block')
    for x,z in [(-41,-52),(-33,-73),(29,-69),(42,-44)]:
        tree(x,z,10,35+abs(x)%8,x)
    for s in (-1,1):
        for z in range(-74,-30):
            for a in range(25,32):
                h=round(12+abs(26-a)*1.7+1.4*math.sin(.56*z))
                rod(s*a,z,9,h,0,'moss_block')
                put(s*a,h+1,z,'cherry_leaves' if z%3 else light)

def spider():
    # Eight crystalline legs grip the sides of the hanging islands.
    for s in (-1,1):
        for j in range(4):
            x=s*(11+j*5)
            z=-72+4*j
            path=[(s*7,32,-83),(x,45+3*j,z-8),(s*(22+4*j),31+j*3,z),(s*(24+j*3),11,z+7)]
            for n in range(3):
                beam(path[n],path[n+1],alt,1)
                beam(tuple(a+b for a,b in zip(path[n],(0,0,2))),tuple(a+b for a,b in zip(path[n+1],(0,0,2))),light if n==1 else trim)
            rod(x,z-8,path[1][1]-1,path[1][1]+2,2,glass)
        beam((s*6,27,-80),(s*4,16,-77),trim,1)
    for z in range(-97,-76):
        for x in range(-14,15):
            for y in range(19,46):
                rr=(x/12)**2+((z+87)/10)**2+((y-32)/12)**2
                if rr<1:put(x,y,z,alt if rr<.8 or (x+y)%7 else trim)
    for s in (-1,1):
        for j in range(3):
            x=s*(3+j*3)
            h=30+j*3
            rod(x,-76,h,h+2,1,'magenta_stained_glass')
            rod(x,-75,h,h+1,0,light)
    for s in (-1,1):
        for x in (26,40):
            undercroft(s*x,-80,10,10,26,x)
            shard(s*x,-80,11,30,s*.19,x)

def validate():
    # Traverse the baked blocks, including all furniture, stair clearances and chest obstructions.
    for p in chests:
        x,y,z=p
        assert y not in data[x,z] and y+1 not in data[x,z],p
        put(x,y,z,'chest')
    assert len(chests)==16 and len(guards)==20
    for x in range(-4,5):
        assert all(k not in data[x,96] for k in (1,2,3))
    def valid(x,y,z):
        c=data.get((x,z),{})
        return y in c and y+1 not in c and y+2 not in c and c[y]!='chest'
    start=(0,0,96)
    q=deque([start]);seen={start};dist={start:0}
    while q:
        x,y,z=p=q.popleft()
        for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):
            for dy in (0,1,-1):
                m=(x+dx,y+dy,z+dz)
                if m in seen or not valid(*m):continue
                if dy and data[x,z][y]!=step and data[m[0],m[2]][m[1]]!=step:continue
                q.append(m);seen.add(m);dist[m]=dist[p]+1
    for x,y,z in chests:
        assert any((x+dx,y-1,z+dz) in seen for dx,dz in ((1,0),(-1,0),(0,1),(0,-1))), (name,'chest',x,y,z)
    for x,y,z in guards:
        assert (x,y-1,z) in seen and all(v not in data[x,z] for v in range(y,y+4)),(name,'guard',x,y,z)
    for x in range(-23,24):
        for z in range(-75,-28):
            if math.hypot(x,z+52)>23:continue
            c=data[x,z]
            assert 10 in c and not any(10<k<34 for k in c),(name,x,z,list(c.items()))
    # Same upper and lower cells seen by the map reader in fieldguide.py.
    for f in range(2):
        y=10*f+2
        cells=[(0,8 if f else 80)]
        for x,z in cells:
            for dx,dz in ((0,-6),(6,0),(0,6),(-6,0)):
                nxt=(x+dx*2,z+dz*2)
                if nxt in cells or y in data[x+dx,z+dz]:continue
                if -72<=nxt[0]<=72 and 8<=nxt[1]<=80:cells.append(nxt)
        assert len(cells)==91 and all(stair in cells for stair in stairs)
    if t==0:
        assert (0,0,98) in seen and all(y not in data[0,98] for y in range(1,5))
        assert max(max(c) for c in data.values() if c)<=50
    for p in [(0,10,-20),(0,10,-52),(-60,10,32),(60,10,32)]:
        assert p in seen,(name,p)
    for x in (-8,8) if t==1 else ():
        assert (x,10,-21) in seen,(name,x,'altar')
    print(name,len(seen),'walkable',dist[0,10,-20],'steps to altar',sum(len(c) for c in data.values()),'blocks')
def bake():
    cols=sorted((pos,c) for pos,c in data.items() if c)
    palette=sorted({b for pos,c in cols for b in c.values()})
    dest=d/'labyrinth'/f'{name}.lab'
    dest.parent.mkdir(exist_ok=True)
    with dest.open('wb') as fp:
        def write(fmt,*args):fp.write(struct.pack('>'+fmt,*args))
        write('B',len(palette))
        for b in palette:
            v=mc(b).encode();write('H',len(v));fp.write(v)
        write('H',len(cols))
        for (x,z),c in cols:
            assert abs(x)<=87 and abs(z)<=105 and min(c.values()) and min(c)>=-63 and max(c)<90
            write('bbB',x,z,len(c))
            for y,b in sorted(c.items()):write('bB',y,palette.index(b))
        write('B',len(guards))
        for p in guards:write('bbb',*p)
stairs={(-60,44),(60,44)}
for t,theme in enumerate(themes):
    name=theme[0];rng=random.Random(1470+t)
    wall,base,trim,alt,light,glass,step,altar,roof,decor=theme[8].split()
    if t==2:altar='chiseled_sandstone'
    data=defaultdict(dict);chests=[];guards=[]
    galleries()
    gateway()
    [fire,abbey,garden,nest][t]()
    [dragon_chasm,organ,valley,spider][t]()
    seal()
    validate()
    bake()
    if '--plans' not in sys.argv:assets()
if '--plans' in sys.argv:raise SystemExit(0)
p=d/'worldgen/structure_set/palaces.json'
sets=json.loads(p.read_text())
sets['structures']=[{'structure':ice(n),'weight':1} for n in ['tusk_keep','golden_court','sky_sanctum']+[v[0] for v in themes]]
dump(p,sets)
tr('msg.ice_world.lab_way','右键前往外门，潜行右键定位。找东西两端的亮阶登上二层，向北穿过迷宫。','Use to travel, sneak to locate. Climb the lit east or west stairs, then head north.')
tr('msg.ice_world.lab_goal','%s · 阶梯 x=%s 或 %s，z=%s · 二层祭台 %s / %s / %s','%s · stairs x=%s or %s, z=%s · upper altar %s / %s / %s')
tr('msg.ice_world.lab_order','钟声错乱。依次敲响西台、东台、中央台。','Wrong chord. Chime west, east, then center.')
tr('msg.ice_world.lab_note','回响 %s / 3','Echo %s / 3')
for n,lang in enumerate(['zh_cn','en_us']):dump(tools/f'labyrinth_{lang}.json',local[n])
