"""Build the three sovereign citadels. +Z faces the gates, y=0 is the ceremonial floor.
All coordinates are local to the saved start. The Java structure places the occupants,
treasure and ritual objects, and clips columns to the current chunk.
Run with Python 3.10+ from any directory. No dependencies.
"""
import json,math,struct
from collections import defaultdict,deque
from pathlib import Path
home = Path(__file__).resolve().parents[1]/'src/main/resources/data/ice_world'
names=['tusk_keep','golden_court','sky_sanctum']
blocks=['frost_bricks','cracked_frost_bricks','inscribed_frost_bricks','rune_pillar','night_marble','night_bricks','star_tile',
        'glacier_ice','twilight_ice','star_ice','dawn_lantern','aurora_glass','rime_log','rime_planks']
palette=['ice_world:'+b for b in blocks]+['minecraft:'+b for b in ('calcite','snow_block','polished_blackstone_bricks','chiseled_polished_blackstone',
        'bone_block','gilded_blackstone','cut_copper','red_nether_bricks','nether_wart_block','warped_planks','waxed_oxidized_cut_copper',
        'prismarine_bricks','dark_prismarine','polished_diorite','light_blue_stained_glass','blue_stained_glass','purple_stained_glass',
        'smooth_quartz','sea_lantern','chiseled_quartz_block','amethyst_block','chest','waxed_cut_copper','yellow_terracotta','gold_block','packed_ice')]
(F,CR,RU,P,M,N,S,I,T,C,L,G,LOG,WOOD,CA,SN,BLACK,CH,BONE,GILT,COPPER,RED,WINE,TEAL,OX,PR,DARK,DIOR,AQUA,BLUE,VIO,Q,SEA,CHQ,AM,CHEST,BRASS,YEL,GOLD,PACKED)=range(len(palette))
interiors=('bookshelf','smithing_table','crafting_table','cartography_table','dark_oak_stairs',
           'red_nether_brick_stairs','quartz_stairs','loom','hay_block','red_wool','white_wool',
           'dark_oak_planks','magma_block','smoker','cyan_wool','target','pumpkin','blue_wool',
           'polished_blackstone_brick_wall','ochre_froglight','pearlescent_froglight','light_blue_wool')
(BOOK,SMITH,CRAFT,MAP,OAK_STEP,RED_STEP,MOON_STEP,LOOM,HAY,RUG,PILLOW,OAK,MAGMA,SMOKER,
 JADE,TARGET,GOURD,LAPIS,POST,EMBER,PEARL,ICE_RUG)=range(len(palette),len(palette)+len(interiors))
palette+=['minecraft:'+b for b in interiors]
data=defaultdict(dict)
BOSS_Z=-53
SIDES=(-1,1)
TOUR=(70,32)
def pt(x,y,z,b):data[int(x),int(z)][int(y)]=b
def box(x1,y1,z1,x2,y2,z2,b):
    for x in range(x1,x2+1):
        for z in range(z1,z2+1):
            for y in range(y1,y2+1):pt(x,y,z,b)
def disc(x,y,z,r,b,thick=99):
    for dx in range(-r,r+1):
        for dz in range(-r,r+1):
            if r-thick+.35<=math.hypot(dx,dz)<r+.45:pt(x+dx,y,z+dz,b)
def rod(x,z,y,h,r,b):
    box(x-r,y,z-r,x+r,h,z+r,b)
def gem(x,y,z,r,b,edge):
    for dx in range(-r,r+1):
        for dy in range(-r,r+1):
            t=abs(dx)+abs(dy)
            if t<=r:pt(x+dx,y+dy,z,b if t<r else edge)
def arc(x,y,z,r,h,width,b,depth=1):
    # Stone courses over the open doorway, with stepped haunches
    for dx in range(-r,r+1):
        c=h-round((h-2)*(abs(dx)/r)**2.5)
        box(x+dx,y+c,z-depth+1,x+dx,y+h+width,z+depth-1,b)
def column(x,z,h,base,mid,cap,r=1,sy=1):
    rod(x,z,sy,h,r,mid)
    for y in (sy,h-2):
        rod(x,z,y,y+1,r+1,base)
        rod(x,z,y+2,y+2,r+1 if y==sy else r,cap)
    for a,b in ((0,1),(0,-1),(1,0),(-1,0)):
        box(x+a*r,sy+3,z+b*r,x+a*r,h-3,z+b*r,P if mid!=P else Q)
        pt(x+a*(r+1),h-1,z+b*(r+1),L)
def spire(x,z,base,r,h,surface,edge):
    for step in range(h):
        rad=round(r*(1-step/h)**1.5)
        disc(x,base+step,z,rad,edge if step in (0,2,h-2) else surface,2)
        if rad>1:
            for dx,dz in ((1,0),(-1,0),(0,1),(0,-1)):pt(x+dx*rad,base+step,z+dz*rad,edge)
    rod(x,z,base+h,base+h+2,0,C)
    pt(x,base+h+3,z,L)
def brazier(x,y,z):
    rod(x,z,y,y+1,1,CH)
    rod(x,z,y+2,y+2,2,BLACK)
    rod(x,z,y+3,y+3,1,L)
    for s in [-1,1]:
        for t in [-1,1]:pt(x+s,y+4,z+t,C)
    pt(x,y+4,z,SEA);pt(x,y+5,z,C)
def throne(y,z,r,stone,rim,cushion):
    for i in range(3):
        box(-r-4+i,y+i,z-r-2+i,r+4-i,y+i,z+r+4-i,stone if i!=1 else rim)
    y+=3
    box(-r,y,z-r,r,y+r//2,z+r,cushion)
    h=r*3+3
    box(-r,y,z-r,r,y+h,z-r+1,stone)
    for i in range(-r,r+1):
        box(i,y+1,z-r+2,i,y+h-abs(i),z-r+2,cushion)
        pt(i,y+h-abs(i)+1,z-r+2,rim)
    gem(0,y+h-r-1,z-r+3,r,L,rim)
    for s in [-1,1]:
        box(s*r-1,y,z-r,s*r+1,y+r,z+r,rim)
        rod(s*r,z-r,y+1,y+h+1,0,rim)
        pt(s*r,y+h+2,z-r,C)
        pt(s*r,y+r+1,z+r,L)
def line(a,b,block):
    n=max(abs(v-u) for u,v in zip(a,b)) or 1
    for i in range(n+1):
        pt(*(round(u+(v-u)*i/n) for u,v in zip(a,b)),block)

def polar(angle,r,cx=0,cz=BOSS_Z):
    return cx+round(r*math.sin(angle)),cz+round(r*math.cos(angle))

def pad(x,z,outer,inner):
    disc(x,0,z,4,outer)
    disc(x,0,z,3,inner)
    disc(x,0,z,2,outer)
    for dx,dz in ((0,3),(0,-3),(3,0),(-3,0)):pt(x+dx,0,z+dz,L)
    pt(x,0,z,L)

def ritual(n,outer,inner,center):
    if n==8:
        # A broken stone ring with cracks leading to the impact site. Only the
        # inlays reject snow. Open spaces between them keep the fresh powder.
        for r in (37,43,47):disc(0,0,BOSS_Z,r,M if r!=43 else S,1)
        for i in range(16):
            a=math.tau*i/16
            u,v=polar(a,43)
            disc(u,0,v,2,M);pt(u,0,v,L)
            u,v=polar(a,37)
            for j in range(5):
                x,z=polar(a+(-1)**j*.065,33-j*4)
                line((u,0,v),(x,0,z),S if i%2 else M)
                if j==2:
                    m,k=polar(a+.14,24)
                    line((x,0,z),(m,0,k),M)
                u,v=x,z
        for side in SIDES:
            # Draw the whole silhouette first, then expand the edge by one
            # block, including at the sharply curving tips of both tusks.
            ivory={}
            for j in range(62):
                t=j/61
                x=round(side*(11+13*math.sin(math.pi*t)-9*t*t))
                z=BOSS_Z+27-j
                width=round(6*(1-t)**.78)
                for k in range(-width,width+1):
                    ivory[x+side*k,z]=M if j in (1,6,12) else S if j in (2,7,11) or k==width and j<44 else P
                if j in (2,7,11):ivory[x,z]=L
            for x,z in ivory:
                for dx,dz in ((-1,0),(1,0),(0,-1),(0,1)):pt(x+dx,0,z+dz,M)
            for (x,z),tile in ivory.items():pt(x,0,z,tile)
            for j in range(3):
                line((side*(4+j*3),0,-56),(side*(1+j*2),0,-44),M)
            for k in range(6):
                line((side*(4+k),0,-26-k),(side*(4+k),0,-22+k),M if k%3!=1 else S)
        disc(0,0,-24,6,M)
        disc(0,0,-24,5,P,1)
        pad(0,-24,M,S)
        return
    if n==16:
        # An eclipsed moon, a scatter of stars and a single falling constellation.
        for r,b in ((47,S),(46,T),(39,P)):disc(0,0,BOSS_Z,r,b,1)
        for x in range(-31,32):
            for v in range(-31,32):
                d=math.hypot(x,v)
                shadow=math.hypot(x-9,v+8)
                if d<31 and shadow>26:
                    pt(x,0,BOSS_Z+v,C if d>29 or shadow<28 else P if d>28 or shadow<29 else T)
        for i in range(24):
            u,v=polar(i*math.tau/24,42)
            for j in range(-2,3):
                pt(u+j,0,v,C);pt(u,0,v+j,C)
            pt(u,0,v,L)
        trail=[(9,-78),(24,-66),(12,-57),(1,-65),(-9,-53),(2,-42),(15,-40),(0,-24)]
        for (x,z),(a,b) in zip(trail,trail[1:]):
            line((x,0,z),(a,0,b),M)
        for x,z in trail:
            disc(x,0,z,3,M)
            disc(x,0,z,2,S)
            for j in range(-3,4):pt(x+j,0,z,C);pt(x,0,z+j,C)
            pt(x,0,z,L)
        disc(0,0,-24,6,M)
        disc(0,0,-24,5,C,1)
        pad(0,-24,M,T)
        for k in range(8):
            x,z=polar(math.tau*k/8,6,0,-24)
            u,v=polar(math.tau*k/8,10 if k%2==0 else 8,0,-24)
            line((x,0,z),(u,0,v),S)
            pt(u,0,v,C)
        return
    raise ValueError(n)

def banner(x,y,z,base,trim,wide=2):
    box(x-wide-1,y,z,x+wide+1,y,z,trim)
    for i in range(-wide,wide+1):
        box(x+i,y-12+abs(i),z,x+i,y-1,z,trim if abs(i)==wide else base)
    gem(x,y-6,z+1,wide,L,trim)
    pt(x,y+1,z,L)

def steps(block,edge):
    for i in range(17):
        z=103+i
        box(-9,-i,z,9,-i,z,block)
        for s in SIDES:
            box(s*9,-i,z,s*9,1-i,z,edge)
            if i%4==0:pt(s*9,2-i,z,L)

def apron(base,edge):
    # A clipped plinth. The supports below each column are terrain-aware in Java.
    for x in range(-81,82):
        for z in range(-118,104):
            if abs(x)+max(0,z-91,-z-100)>89:continue
            tile=edge if max(abs(x),z-21,-z-38)>78 else base
            if tile==base and base==F and (x*977+z*6763+x*z*491)%37==1:tile=CR
            pt(x,0,z,tile)
    steps(base,edge)

def avenues(trim,road,edge):
    for z in TOUR:
        box(-74,0,z-6,74,0,z+6,road)
        for s in SIDES:
            for r in (5,7):box(-74,0,z+s*r,74,0,z+s*r,trim if r==5 else edge)
            for k in range(-72,73,9):pt(k,0,z+s*5,L)
    for z in range(-6,104):
        for x in range(-8,9):
            a=abs(x)
            pt(x,0,z,edge if a==8 else trim if a in (4,6) else road)
            if a==6 and z%6==0:pt(x,0,z,L)
    for z in TOUR:
        for x in (0,32,-32,60,-60):pad(x,z,edge,trim)
    for z in (12,42,60,77,96):
        for k in range(4):
            for s in SIDES:pt(s*k,0,z+k,S if k>0 else L)

def tusk(x,z,y,s,h):
    for i in range(h):
        t=i/h
        off=round(h*(.19*t-.62*t*t))
        r=round(2.6*(1-t))
        disc(x+s*off,y+i,z,r,BRASS if i<3 or i==6 else BONE)

def battlement(a,b,base=0,h=12):
    x,z=a;u,v=b
    length=max(abs(u-x),abs(v-z))
    for i in range(length+1):
        xx=x+round(i*(u-x)/length);zz=z+round(i*(v-z)/length)
        for y in range(base+1,base+h+1):
            pt(xx,y,zz,BRASS if y==base+h-1 else RU if y==base+2 else N)
        if i%5<3:rod(xx,zz,base+h+1,base+h+2,0,CH)
        if i%12==0:
            rod(xx,zz,base+1,base+h+3,1,BLACK)
            rod(xx,zz,base+h-2,base+h-1,1,BRASS)
            pt(xx,base+h+4,zz,L)

def watch(x,z,h,r):
    # Hollow bosses' towers with two offset crowns of teeth.
    for y in range(1,h+1):
        rad=r+(y in (1,2,h//2,h-3,h-2,h))
        disc(x,y,z,rad,BRASS if y in (2,h//2,h-2) else N if y%6 else M,1)
    for i in range(8):
        a=i*math.pi/4
        u,v=polar(a,r,x,z)
        for yy in (h//3,2*h//3):
            rod(u,v,yy,yy+3,0,C)
            pt(u,yy+1,v,L)
        rod(u,v,h+1,h+4,1,CH)
        if i%2==0:spire(u,v,h+5,2,6,I,C)
        else:pt(u,h+5,v,L)
    disc(x,h,z,r,BLACK)
    spire(x,z,h+1,r-1,10+r,I,RU)

def timber_hall(x,z,r,d,wall):
    # Pitch roofs, visible rafters and a split ridge.
    for s in SIDES:
        for i in range(r+3):
            h=wall+r-i
            box(x+s*i,h,z-d-2,x+s*i,h,z+d+2,PACKED if i%4 else LOG)
            for t in SIDES:
                if i<r:box(x+s*i,wall-1,z+t*d,x+s*i,h-1,z+t*d,WOOD)
                pt(x+s*i,h+1,z+t*(d+2),BONE)
        for dz in (-d,d):column(x+s*(r-1),z+dz,wall,BLACK,LOG,BRASS)
        for dz in (-d,d):
            for i in range(7 if z>0 else 2):
                pt(x,wall+r+i//2,z+dz+(i+1)*(1 if dz>0 else -1),BRASS if i<4 else BONE)
        for i in range(1,d):
            h=wall/2
            if i%4==1 and i>4:
                rod(x+s*(r-1),z+i,1,wall,0,LOG)
                rod(x+s*(r-1),z-i,1,wall,0,LOG)
    box(x,wall+r+1,z-d,x,wall+r+1,z+d,BRASS)
    gem(x,wall+r//2-1,z+d+1,max(2,r//3),L,BRASS)

def skull(x,y,z,r):
    for k in range(-r,r+1):
        w=round(r*min(.93,1.3-abs(k/r),.78+.48*k/r))
        for i in range(-w,w+1):
            eye=-.16<k/r<.20 and .22<abs(i)/r<.68 and k<abs(i)*.4
            tooth=k<-.53*r and i%3==0
            if tooth:continue
            pt(x+i,y+k,z,BLACK if eye else CH if abs(i)<r*.19 and -.5*r<k<-.21*r else BONE)
    for s in SIDES:
        gem(x+s*round(r*.48),y,z+1,1,L,RED)
        tusk(x+s*round(r*.74),z+1,y-r,s,round(r*1.4))

def fang_gate(z,h):
    for s in SIDES:
        column(s*12,z,h,N,LOG,BRASS,2)
        tusk(s*14,z+4,1,s,h)
        brazier(s*12,h+1,z)
        banner(s*20,h-1,z+2,RED,BRASS)
    arc(0,h-12,z,11,10,2,BLACK,2)
    box(-24,h,z-2,24,h+1,z+2,RU)
    skull(0,h+3,z+3,7)

def sword_monument(x,z,h,side):
    # The blade is planted point first. Light runs along the fuller between
    # bright cutting edges. The hooked guard is visible over the red pennants.
    for y in range(1,6):
        disc(x,y,z,7-y,BRASS if y in (2,5) else N)
    for y in range(6,h):
        r=1+min(2,(y-6)//4)
        box(x-r,y,z-1,x+r,y,z+1,CA)
        box(x-r+1,y,z+1,x+r-1,y,z+1,BLUE)
        pt(x,y,z+1,L if y%5==0 else C)
        for s in SIDES:pt(x+s*r,y,z+1,S)
    for i in range(-8,9):
        y=h-abs(i)//3
        box(x+i,y,z-2,x+i,y+1,z+2,BRASS)
        pt(x+i,y+1,z+2,GOLD if abs(i) in (0,8) else YEL)
    gem(x,h,z+3,3,WINE,BRASS);gem(x,h,z+4,1,L,YEL)
    rod(x,z,h+2,h+10,1,RED)
    for y in range(h+2,h+11,3):rod(x,z,y,y,1,BRASS)
    gem(x,h+12,z,3,RED,BRASS)
    gem(x,h+12,z+1,2,L,GOLD)
    # A split silk streamer issuing from the pommel.
    for j in range(15):
        u=x+side*(j+1)
        level=h+10+round(1.35*math.sin(j*.49))
        offset=z+round(1.8*math.sin(j*.32))
        box(u,level-3,offset,u,level,offset+1,WINE if j%6 else RED)
        pt(u,level,offset+1,YEL)
        if j>10:pt(u,level-2,offset+1,BRASS)
        if j>12:data[u,offset].pop(level-2,None)

def emperor_dais():
    # Five rows of treads run up to the throne. The axes extending from it
    # form a rectangular tiled audience court where the four corners are open.
    for level in range(1,6):
        r=25-level
        box(-r,level,-114,r,level,-101-level,N if level%2 else RED)
        for x in range(-r,r+1):
            pt(x,level,-101-level,BRASS if abs(x)>=6 else RED_STEP)
            if abs(x)==6:pt(x,level,-101-level,L)
    throne(6,-110,4,N,BRASS,RED)
    for side in SIDES:
        sword_monument(side*44,-31,20,side)
        for k in (0,1):
            x=side*(11+14*k)
            z=-104+k*3
            y=33-4*k
            # Crimson and black floor-length banners with a gold diamond sigil.
            for i in range(-5,6):
                low=y-22+abs(i)
                box(x+i,low,z,x+i,y,z,BRASS if abs(i)==5 else WINE if abs(i)==4 else RED)
                pt(x+i,low,z,YEL)
            box(x-6,y,z,x+6,y,z+1,BRASS)
            gem(x,y-8,z+1,4,N,BRASS)
            gem(x,y-8,z+2,2,RED,YEL)
            line((x,y-4,z+3),(x,y-13,z+3),L)
            brazier(x,6 if not k else 1,z-3)

def frozen_planet(x,y,z,r,shell,core,tilt):
    # A light, hollow planet with an inclined three-dimensional ring.
    for dx in range(-r,r+1):
        for dy in range(-r,r+1):
            for dz in range(-r,r+1):
                d=dx*dx+dy*dy+dz*dz
                if (r-1)**2<=d<=(r+.32)**2:
                    band=round((dy+dx*.38)*1.3)%8
                    pt(x+dx,y+dy,z+dz,core if band<3 else PEARL if band==4 else shell)
    for layer in (1.54,1.97):
        for k in range(200):
            a=k*math.tau/200
            u=math.cos(a)*r*layer
            v=math.sin(a)*r*layer*.48
            pt(x+round(u*math.cos(tilt)),y+round(u*math.sin(tilt)+v*.36),z+round(v),
               L if k%23==0 else C if layer<1.8 else G)

def keep():
    apron(F,N);avenues(T,F,M)
    ritual(8,M,T,S)
    # The main bailey ends in a landslide. Only one curtain of the gatehouse
    # survives. The fire trench and animal pens follow the old side galleries.
    for s in SIDES:
        battlement((17*s,89),(73*s,89),0,10)
        watch(27*s,89,19 if s<0 else 28,6)
        watch(s*72,89,17,7)
        battlement((s*73,89),(s*73,0))
        for z in TOUR:
            timber_hall(s*48,z,16,12,13 if z==70 else 17)
            for sign in SIDES:
                brazier(s*24,1,z+sign*10);brazier(s*61,1,z+sign*8)
                tusk(s*14,z+sign*9,1,s,12)
                for x in (32,60):
                    rod(s*x,z+sign*5,1,5,1,BLACK)
                    rod(s*x,z+sign*5,6,6,1,BRASS)
                    pt(s*x,7,z+sign*5,L)
    fang_gate(89,18)
    for s in SIDES:
        for z,x,h in ((54,24,13),(48,18,19),(11,22,24),(3,18,31)):
            tusk(s*x,z,1,s,h)
        brazier(s*14,1,48);brazier(s*13,1,10)
    for x in range(-70,-22,4):
        box(x,1,51,x+2,4,53,LOG)
        box(x,5,51,x+2,5,53,BRASS)
        pt(x+1,6,52,EMBER)
    for x in (23,39,55,68):
        box(x-1,1,51,x+1,12,53,LOG)
        banner(x,13,54,JADE,BRASS)
    box(22,13,51,69,14,53,LOG)
    for dz in (18,41,58,73,86):
        for i in range(-6,7):
            pt(i,0,dz+(abs(i)//3),LOG if i%4 else BRASS)
    # Carve the gorge from a skewed width profile. Fill the exposed skin
    # rather than hundreds of thousands of buried blocks. West is a cliff of
    # blue ice, east is iron-rich rock. A frozen waterfall cuts the far face.
    heights={}
    for x,z in list(data):
        if z>12:continue
        d=z-BOSS_Z
        width=42+4*math.sin(d*.087)+3*math.sin(z*.22)
        inset=abs(x-4*math.sin(z*.067))-width
        margin=max(inset, -d-48 +4*math.sin(x*.24))
        if d>32:margin=max(margin,abs(x)-max(12,51-(d-32)*1.72))
        if margin<0 or x*x+d*d<37**2:continue
        high=41+8*math.sin(x*.16+z*.107)+4*math.cos(z*.37-x*.29)+8*(x<0)
        weight=min(1,(13-z)/21,margin/12,(83-abs(x))/17,(z+122)/13)
        h=max(0,round(high*weight))
        if h:heights[x,z]=h
    for (x,z),h in heights.items():
        bottom=min(heights.get((x+a,z+b),0) for a,b in ((0,1),(1,0),(0,-1),(-1,0)))
        strand=round(3*math.sin(z*.16+x*.13))
        for y in range(max(1,min(h-3,bottom-1)),h+1):
            if y==h:tile=SN
            elif y>h-3:tile=PACKED
            elif x<0 and z>-95:tile=T if (z+y//12)%11<2 else I if (x+z+strand)%6<3 else PACKED
            else:tile=CR if (y+strand)%9<2 else M if (y+strand)%17==1 else N
            if -81<z<-65 and x>15 and (x+z)%8<5:tile=C if y%16==0 else T
            pt(x,y,z,tile)
    # Fossilised skull in relief. The muzzle projects towards the arena.
    for u in range(-30,31):
        for h in range(-23,26):
            x=u-6
            y=h+29+round(u*.135)
            width=29*math.sqrt(max(0,1-(h/26)**2))
            if h<0:width=min(width,29+.87*h)
            if abs(u)>width:continue
            profile=math.sqrt(max(0,1-(u/31)**2-(h/26)**2))
            z=-105+round(7*profile+max(0,-h*.29))
            eye=((abs(u)-12)/8)**2+((h-4-.22*(abs(u)-12))/6)**2
            nose=abs(u)<(1-h*.34) and -13<h<-1
            if eye<1 or nose:
                for k in range(-4,1):
                    pt(x,y,z+k,BLACK if k<0 else M)
                if eye<.39:pt(x,y,z+1,EMBER if eye<.13 else RED)
                continue
            if h< -17 and (u+2)%4==0:continue
            for k in range(-4,1):
                pt(x,y,z+k,BONE if k<0 or h<-15 else CA if eye>1.4 else DIOR)
    for s in SIDES:
        for i in range(41):
            f=i/40
            # One horn is shattered, exposing a glowing splintered end.
            if i<24 or s<0:
                x=-6+s*(22+round(i*.88-9*f**3))
                y=41+round(i*.27+23*f*f)+3*s
                z=-100-round(8*math.sin(f*math.pi))
                r=round(5*(1-f))
                for j in range(-r,r+1):disc(x,y+j,z,r-abs(j)//2,BRASS if i in (6,14) else BONE)
            x=-6+s*(10+round(9*math.sin(f*2.1)))
            y=16+round(19*f*f)-4*s
            z=-97+round(10*f)
            r=round(3.5*(1-f))
            for j in range(-r,r+1):disc(x,y+j,z,r-abs(j)//2,BRASS if i in (6,15) else BONE)
    # The broken rib cage tilts in from different heights. Keep the whole
    # walking and striking volume clear even at the far end of the leash.
    for s in SIDES:
        for i,(dz,h) in enumerate(((-31,49),(-15,64),(2,57),(18,52),(31,36),(44,27))):
            if s>0 and i==3:continue
            h=h+(i%3-1)*s*5
            for y in range(1,h+1):
                f=y/h
                z=BOSS_Z+dz+3*s+round(f*(4+s))
                width=round(4*(1-f)**.64)
                clearance=36 if y<45 else 0
                x=s*round(max(width+math.sqrt(max(0,clearance**2-(max(0,abs(z-BOSS_Z)-width))**2))+1,
                              38-abs(dz)*.29+8*math.sin(f*math.pi)-22*f**5))
                disc(x,y,z,width,BLACK if y<4 else BRASS if y in (5,6,13) else BONE if y>h*.65 else CA)
                if y==7:pt(x-s*width,y,z,EMBER)
                if y==h//2:
                    for j in range(-2,3):
                        box(x-s*(width-1),y-6-(j+2)%3,z+j,x-s*(width-1),y,z+j,PACKED)
    for j in range(-25,26):
        x=round(j*1.1)
        z=-91+round(j*.1)
        # Low rings of carved teeth support the exposed jawbone.
        if abs(j)%4!=2 and abs(j)>5:
            box(x,1,z,x,5+abs(j)%5,z+2,CA)
            pt(x,6+abs(j)%5,z+1,EMBER)
    for s in SIDES:
        brazier(s*8,1,-90)


def dome(x,z,y,r,h):
    for k in range(h):
        rad=round(r*math.sqrt(max(.01,1-(k/h)**2))*(1+.16*math.sin(k*math.pi/h)))
        disc(x,y+k,z,rad,BRASS if k%6==0 else YEL,1)
        for j in range(12):
            a=j*math.pi/6
            u,v=polar(a,rad,x,z)
            pt(u,y+k,v,BRASS if k%6 else GOLD)
    disc(x,y+h-1,z,round(r*.5),BRASS)
    rod(x,z,y+h,y+h+1,1,YEL)
    rod(x,z,y+h+2,y+h+5,0,BRASS)
    pt(x,y+h+6,z,GOLD);pt(x,y+h+7,z,L)

def eaves(x,z,y,rx,rz):
    # Glazed ceramic hip roof with a lifted corner on all four eaves.
    m=min(rx,rz)
    for dx in range(-rx,rx+1):
        for dz in range(-rz,rz+1):
            vx,vz=rx-abs(dx),rz-abs(dz)
            j=min(vx,vz)
            ridge=vx==vz or j==m
            h=y+round((j/m)**1.38*m*.75)+max(0,4-vx-vz)
            block=BRASS if ridge or j==0 else DARK if j==2 else OX if j%5 else PR
            pt(x+dx,h,z+dz,block)
            if j==0 or ridge:pt(x+dx,h-1,z+dz,BRASS if ridge else TEAL)
    for s in SIDES:
        for t in SIDES:
            pt(x+s*rx,y+5,z+t*rz,GOLD)
            pt(x+s*rx,y+6,z+t*rz,L)
            for i in range(4):pt(x+s*(rx-1),y+1-i,z+t*(rz-1),L if i>0 else BRASS)

def imperial_tower(x,z,r,h,main=False):
    for level in range(h):
        y=1+level
        rad=r+1 if level in (0,h//2,h-2,h-1) else r
        disc(x,y,z,rad,BRASS if rad>r else Q,1)
        for i in range(8):
            a=i*math.pi/4
            u,v=polar(a,rad,x,z)
            if 3<=level<h-3 and abs(level-h//2)>1:
                pt(u,y,v,L if level%6==0 else BLUE)
    disc(x,h,z,r,N);disc(x,h+1,z,r+1,BRASS)
    if main:
        eaves(x,z,h//2,r+4,r+4)
        eaves(x,z,h,r+3,r+3)
        dome(x,z,h+5,r-1,r+2)
    else:dome(x,z,h+2,r+1,r+1)

def palace_gate(z,h):
    for s in SIDES:
        for n in (10,18,29,40,50,61,70):
            column(s*n,z,h,BRASS,Q,N,1)
        for n in (14,24,35,45,56,66):
            x=s*n
            box(x-4,1,z,x+4,h-3,z,Q)
            box(x-2,4,z+1,x+2,h-5,z+1,WINE)
            gem(x,h//2,z+2,2,L,BRASS)
        box(9*s-1,1,z-2,9*s+1,h,z+2,RED)
        banner(s*18,h-1,z+4,RED,BRASS)
        eaves(s*42,z,h+1,25,6)
        imperial_tower(71*s,z,6,h+7)
        spire(15*s,z,h+9,3,10,TEAL,BRASS)
    arc(0,h-10,z,9,8,2,BRASS,2)
    box(-70,h-1,z-2,70,h,z+2,RED)
    eaves(0,z,h+1,19,8)
    box(-12,h+5,z-3,12,h+9,z+3,Q)
    for x in range(-10,11,5):box(x-1,h+5,z+4,x+1,h+8,z+4,BLUE)
    eaves(0,z,h+10,16,7)
    gem(0,h+4,z+8,4,RED,BRASS);gem(0,h+4,z+9,2,L,YEL)

def side_pav(x,z,h):
    for s in SIDES:
        for u in (x-10,x,x+10):column(u,z+s*9,h,BRASS,Q,RED)
        for dx in (-5,5):arc(x+dx,h-8,z+s*9,5,6,1,BRASS)
        for u in (x-10,x+10):
            rod(u,z+5*s,1,2,0,CHQ);pt(u,3,z+5*s,L)
            banner(u,h,z+s*9+3,RED,BRASS,1)
    eaves(x,z,h+1,13,12)
    if z==70:dome(x,z,h+8,6,7)
    else:
        for s in SIDES:
            for t in SIDES:rod(x+s*5,z+t*4,h+5,h+14,1,RED)
        eaves(x,z,h+15,8,8)
        rod(x,z,h+21,h+24,0,BRASS)
        pt(x,h+25,z,L)
    for dz in (-3,3):
        rod(x,z+dz,1,3,0,BRASS)
        pt(x,4,z+dz,L)

def palace():
    apron(DIOR,N);avenues(P,RED,S)
    for z,h in [(90,15),(52,18)]:palace_gate(z,h)
    for s in SIDES:
        for z in TOUR:
            for x in (32,60):side_pav(s*x,z,12 if x==60 else 15)
            for dz in (-10,10):
                x=16*s
                rod(x,z+dz,1,3,1,RED)
                rod(x,z+dz,4,4,1,BRASS)
                rod(x,z+dz,5,8,0,L)
                pt(x,9,z+dz,C)
        for z in range(9,84,9):column(s*74,z,18,BRASS,RED,N)
        eaves(s*75,46,18,5,39)
        box(77*s,1,-105,77*s,9,92,Q)
        box(77*s,10,-105,77*s,10,92,BRASS)
        for z in (-104,0):imperial_tower(s*70,z,8,39 if z==0 else 51,True)
    # An enclosed throne hall. The long hip roof sits on a deep coffered
    # ceiling. Lacquered rafters carry hanging lanterns and a gilt canopy.
    eaves(0,-55,40,66,62)
    box(-62,40,-115,62,40,4,DARK)
    for x in range(-60,61):
        for z in range(-114,5):
            a,b=x%12,(z+53)%12
            if a<2 or b<2:pt(x,39,z,RED)
            elif a in (2,11) or b in (2,11):pt(x,39,z,BRASS)
            elif a in (6,7) and b in (6,7):pt(x,39,z,EMBER)
            if a==0 and b==0:pt(x,38,z,GOLD)
    for s in SIDES:
        box(s*61,1,-114,s*61,39,4,Q)
        for i,z in enumerate(range(-100,1,14)):
            x=s*46
            column(x,z,37,N,RED,BRASS,2)
            for y in (5,15,26,35):rod(x,z,y,y,2,BRASS)
            for level in range(4):
                rod(x,z,34+level,34+level,3+level,RED if level%2==0 else BRASS)
            box(x-4,38,-110,x+4,38,1,RED)
            if i%2==1:banner(x,27,z+4,WINE,BRASS)
            # The west wing carries three levels of the imperial archives.
            # The east opens into ascending terraces of red spectator seats.
            if s<0:
                for y in (1,10,19):
                    box(-60,y,z-5,-59,y+6,z+5,BOOK)
                    box(-58,y,z-5,-58,y+6,z-5,OAK)
                    box(-58,y,z+5,-58,y+6,z+5,OAK)
                    box(-60,y+7,z-6,-49,y+7,z+6,OAK)
                    box(-49,y+7,z-6,-49,y+8,z+6,BRASS)
                    for j in (-5,5):pt(-49,y+9,z+j,EMBER)
                    box(-55,y,z-3,-55,y+4,z+3,BOOK)
                    box(-54,y,z-3,-54,y+4,z-3,BRASS)
                # Golden table lamps among the reading desks.
                box(-52,1,z-3,-52,1,z+3,OAK)
                pt(-52,2,z,EMBER)
                for dz in (-2,2):pt(-51,1,z+dz,RED_STEP)
            else:
                for j in range(7):
                    x2=48+2*j
                    for k in range(-7,7):
                        box(x2,j+1,z+k,x2+1,j+1,z+k,N)
                        if abs(k)<6:
                            pt(x2+1,j+2,z+k,WINE)
                            pt(x2+1,j+3,z+k,BRASS if k%4==0 else RED)
                box(60,10,z-5,60,27,z+5,BLUE)
                gem(59,19,z,3,BRASS,RED)
                pt(58,19,z,EMBER)
    box(-61,1,-114,61,39,-114,Q)
    for x in range(-56,57,8):
        box(x-2,4,-113,x+2,37,-113,WINE if x%16 else DARK)
        gem(x,31,-112,3,EMBER,YEL)
    for s in SIDES:
        box(9 if s>0 else -61,1,2,61 if s>0 else -9,39,3,RED)
        for i in range(12,59,11):
            column(i*s,0,36,BRASS,Q,N,1)
            banner(i*s,27,7,WINE,BRASS)
        box(s*9-1,1,-1,s*9+1,35,6,BRASS)
        # Stilted golden fish beneath the roof corners.
        for z in (-110,0):
            for n in range(15):
                rod(s*(61-n),z,43+n//2,45+n//2,1,YEL if n%4 else GOLD)
    box(-8,18,2,8,39,3,RED)
    arc(0,9,1,8,9,2,BRASS,2)
    eaves(0,6,23,22,8)
    gem(0,25,8,5,YEL,BRASS);gem(0,25,9,3,EMBER,WINE)
    # State lanterns at three stations, hung from individual chains.
    for z in (-86,-54,-22):
        for x in (-33,-17,0,17,33):
            y=28 if x==0 else 30 if abs(x)==17 else 27
            rod(x,z,y+5,39,0,BRASS)
            for dy in range(6):
                disc(x,y+dy,z,3 if dy in (1,4) else 2,BRASS if dy in (1,4) else EMBER)
            for s in SIDES:
                for t in SIDES:rod(x+2*s,z+2*t,y+1,y+4,0,WINE)
    # A square, continuous brocade carpet, no round arena border.
    for x in range(-42,43):
        for z in range(-102,2):
            a=abs(x)
            mat=DIOR if a>10 else RUG
            if a in (9,36) or z in (-101,-6):mat=BRASS
            elif a in (10,12,34,37,42):mat=N
            elif a<9:
                n=abs((z+59)%12-6)
                if a+n==5:mat=WINE
                if a+n==1:mat=BRASS
            elif 13<=a<34:
                u=(a-13)%7;v=(z+97)%7
                if u==0 or v==0:mat=CHQ
                if u==3 and v==3:mat=YEL
            pt(x,0,z,mat)
    # Light the sealed court from the floor. The middle of a span receives
    # overlapping light even when no skylight enters the procession doors.
    for z in range(-107,2,7):
        for x in range(-42,43,7):
            if abs(x)<=7:
                pt(x,0,z,EMBER)
                for u in (-1,1):pt(x+u,0,z,BRASS)
            else:
                pt(x,0,z,L)
                for u in (-1,1):pt(x,0,z+u,CHQ)
    # Usable stairs connect the west archive balconies. Keep each landing
    # clear through the next three blocks for jump-free traversal.
    for tier in range(3):
        for k in range(1,10):
            z=-16-tier*24-k
            h=tier*9+k-(1 if k==9 else 0)
            if k==9:continue
            for x in (-51,-50):
                for y in range(h+1,h+5):data[x,z].pop(y,None)
                pt(x,h,z,OAK_STEP)
                pt(x,h-1,z,BRASS if k==4 else OAK)
        for x in (-51,-50):
            z=-25-tier*24
            pt(x,tier*9+8,z,OAK)
            for y in range(tier*9+9,tier*9+13):data[x,z].pop(y,None)
    for x,z in SHRINES:
        for dx in range(-4,5):
            for dz in range(-4,5):
                d=abs(dx)+abs(dz)
                if d<=5:pt(x+dx,0,z+dz,BRASS if d==5 else N if d>1 else EMBER)
    for z in (-101,-9):
        for x in (-48,48):brazier(x,1,z)
    emperor_dais()
    # The central coronation crown stands behind the throne.
    for x in range(-10,11):
        high=34-abs(x)%5
        box(x,26,-109,x,high,-109,GOLD if abs(x)%5==0 else BRASS)
        if x%5==0:pt(x,high+1,-109,EMBER)
    gem(0,28,-108,4,RED,BRASS);gem(0,28,-107,2,EMBER,GOLD)
    for s in SIDES:
        sword_monument(s*33,-90,19,s)
    dome(0,-55,83,11,10)


def wing(x,y,z,s,length,tilt):
    # Raked, forked feathers behind the gates of the sky-city.
    for i in range(length):
        t=i/length
        u=x+s*i
        v=y+round(tilt*t*t)+i//3
        depth=round(2+4*math.sin(math.pi*t))
        box(u,v-depth,z,u,v,z,AQUA)
        pt(u,v,z,OX)
        pt(u,v-depth,z,T)
        if i%5==2:
            pt(u,v+1,z,L)
            n=5+int(11*(1-t))
            for k in range(n):
                w=u+s*round(k*.54)
                pt(w,v-depth-k,z,T if k<n-2 else C)
                pt(w+s,v-depth-k,z,AQUA)
                if k==n-1:pt(w,v-depth-k,z,L)

def ring(x,y,z,r,outer,inner,count):
    # A round, backlit zodiac clock. Negative space between spokes frames the sky.
    for dx in range(-r,r+1):
        for dy in range(-r,r+1):
            rad=math.hypot(dx,dy)
            if r-2<rad<=r+.35:pt(x+dx,y+dy,z,outer)
            elif r-5<rad<=r-3.5:pt(x+dx,y+dy,z,inner)
    for n in range(count):
        a=n*math.tau/count
        u,v=polar(a,r-1,x,y)
        gem(u,v,z+1,3,SEA,C)
        for s in SIDES:
            w,t=polar(a+s*math.pi/count,r*.6,x,y)
            line((u,v,z),(w,t,z),inner)
            line((x,y,z),(w,t,z),AQUA)
    gem(x,y,z+2,max(2,r//6),L,AM)

def island(x,z,r,d,step):
    # A snowflake-shaped shelf with dark edges, inverted crystalline cones and a lit keel.
    disc(x,0,z,r,Q)
    disc(x,0,z,r,T,2)
    disc(x,-1,z,r,PR,3)
    for k in range(2,d):
        rad=max(0,round((r-1)*(1-k/d)**1.9))
        disc(x,-k,z,rad,I if k%6 else T,1 if k%5 else 2)
    pt(x,-d,z,C)
    for i in range(step):
        u,v=polar(i*math.tau/step,r-3,x,z)
        h=round(d*(.35+.07*(i%4)))
        for k in range(h):
            disc(u,-1-k,v,round(2.5*(1-k/h)),T if k<h//3 else PACKED)
        pt(u,-h-1,v,L)

def bridge(x1,z1,x2,z2,width):
    length=max(abs(x1-x2),abs(z1-z2))
    for i in range(length+1):
        x=x1+round((x2-x1)*i/length)
        z=z1+round((z2-z1)*i/length)
        dx,dz=(1,0) if x1==x2 else (0,1)
        for j in range(-width,width+1):
            u,v=x+j*dx,z+j*dz
            if 0 not in data[u,v] or abs(j)==width-2:
                pt(u,0,v,S if abs(j)==width-2 else PR if abs(j)==width else Q)
            if abs(j)==width:
                pt(u,-1,v,T)
                if i%9==0:pt(u,-2,v,L)
            if j==0 and i%6==0:pt(u,0,v,L)
            if abs(j)==width and i%12==0 and x1==x2:
                pt(u,1,v,PR);pt(u,2,v,L)

def lotus(x,z,h):
    # An open chapel of six arched lancets.
    for k in range(6):
        a=k*math.pi/3
        u,v=polar(a,10,x,z)
        column(u,v,h,PR,Q,T)
        spire(u,v,h+1,2,7,I,C)
        for j in range(h//2+1):
            xx,zz=polar(a,round(10*(1-j/(h//2))**.7),x,z)
            disc(xx,h+j,zz,1,PR if j%5 else T)
        if k%2==0:
            u,v=polar(a,6,x,z)
            rod(u,v,1,1,0,CHQ);pt(u,2,v,L)
    spire(x,z,h+h//2,4,15,T,C)
    ring(x,h+3,z-4,8,T,C,6)

def sanctum():
    # Unbroken 48-block core, jagged floes, exposed crystalline roots.
    island(0,BOSS_Z,50,49,18)
    for x in range(-66,67):
        for v in range(-62,61):
            a=math.atan2(v,x)
            edge=55+3*math.sin(5*a)+2*math.cos(9*a)+4*math.sin(7*a)**4
            r=math.hypot(x,v)
            if 49<=r<=edge:
                z=BOSS_Z+v
                pt(x,0,z,C if r>edge-1 else T if r>edge-3 else Q)
                pt(x,-1,z,I if r>edge-2 else BLUE)
                if r>edge-1:pt(x,-2,z,SEA)
                if (x*13+v*31)%41==2:
                    box(x,-4-(x*v)%10,z,x,-2,z,T)
    # A waning moon hangs free of the snow shelf, its hollow facing east.
    # Two surfaces form a bevel, keeping the moon readable from either bank.
    for u in range(-38,39):
        for v in range(-38,39):
            outer=math.hypot(u,v)
            cut=math.hypot(u-14,v-9)
            if outer>37.6 or cut<32:continue
            rim=min(37.6-outer,cut-32)
            x,y,z=u+5,45+v,-109+round(u*.14)
            thick=min(4,1+round(rim*.42))
            for k in range(-thick,thick+1):
                pt(x,y,z+k,PEARL if rim<2 else SEA if rim<4 else Q if rim>6 else AQUA)
    for x,y,z,r in [(13,50,-106,6),(26,63,-109,2),(3,36,-104,2),(26,46,-102,3),(-39,67,-105,3)]:
        gem(x,y,z,r,SEA,PEARL)
        line((x,y-r*2,z),(x,y+r*2,z),L)
        line((x-r-2,y,z),(x+r+2,y,z),C)
    # Two aurora curtains in the open sky. Each starts high above the outer
    # islands; their offset crests leave the entire summoning axis unobstructed.
    for s in SIDES:
        for i in range(107):
            x=s*round(43+18*math.sin(i*.025)+10*math.sin(i*.117)+i*.22)
            z=-110+i
            y=49+round(14*math.sin(i*.071+s)+.09*i+3*math.cos(i*.27))
            h=14+round(6*math.sin(i*.18)+4*math.cos(i*.41))
            for dx in (0,1):
                u=x+dx
                for n in range(h):
                    if n>h*.68 and i%3==1:continue
                    pt(u,y+n,z,VIO if n>h*.54 else BLUE if n>h*.23 else AQUA if n>1 else C if i%6==1 else G)
        frozen_planet(66*s,27-11*s,-75,9,AM if s<0 else T,VIO if s<0 else C,-s*.44)
        frozen_planet(80*s,44+9*s,-16,6,T,BLUE,s*.65)
        for i in range(8):
            gem(s*(31+6*i),69+round(7*math.sin(i*.84+s)), -93+3*i,1+i%2,L,G)
    # Faceted spires rise from little islands beyond the broken edge.
    for i,(x,d,h) in enumerate([(-44,-38,35),(-56,-26,23),(-66,7,48),(-50,38,22),
                                  (48,-40,18),(59,-16,31),(64,12,24),(51,37,41),(40,42,21)]):
        z=BOSS_Z+d
        island(x,z,7,18,4)
        for k in range(-5,h):
            t=max(k,0)/h
            u=x+round((1 if x>0 else -1)*t*h*.39)
            radius=round((1-t)*5.3)
            disc(u,k,z,radius,BLUE if i%3==1 else T)
            pt(u,k,z+radius,L if k%7==1 else C)
            pt(u-radius,k,z,AM if i%2 else PEARL)
        pt(u,h,z,L)
    # Preserve the open bridge network to the two upper observatories.
    # Axial bridge crosses two archipelagos. Their discrete silhouettes read against the snow.
    for row in TOUR:
        island(0,row,19,27,8)
        for s in SIDES:
            island(s*32,row,14,24,8)
            island(s*60,row,17,26,8)
            bridge(0,row,s*66,row,6)
            lotus(s*32,row,14 if row==70 else 18)
            lotus(s*60,row,23 if row==70 else 16)
            pad(s*32,row,S,T);pad(s*60,row,S,T)
            # Orbit globes suspended high beyond the reach of the bridge.
            x=s*90
            island(x,row,13,18,6)
            column(x,row,15,PR,Q,C,2)
            ring(x,26,row,12,T,AM,8)
            gem(x,26,row+3,4,SEA,G)
            line((s*72,3,row),(x,-3,row),OX)
            line((s*72,8,row),(x,1,row),C)
    island(0,98,17,20,12)
    bridge(0,-1,0,102,9)
    for s in SIDES:
        bridge(s*60,32,s*60,70,4)
        for row in TOUR:
            for t in SIDES:
                for u in (21,45):
                    x=s*u
                    rod(x,row+t*6,1,2,0,PR)
                    pt(x,3,row+t*6,L)
        for z in (88,51,4):
            island(s*12,z,5,10,4)
            column(s*12,z,26,PR,Q,T,2)
            spire(s*12,z,27,4,15,T,SEA)
            wing(s*12,19,z,s,27 if z!=51 else 21,10)
    for z in (88,51,4):
        arc(0,12,z,12,10,1,PR,2)
        ring(0,32,z,11,T,C,8)
        gem(0,19,z+2,3,SEA,C)
    # The snowflake seal is the full diameter of the arena. Every block above it remains clear.
    ritual(16,T,S,P)
    for x,z in list(data):
        if 0 in data[x,z] and any((x+dx,z+dz) not in data or 0 not in data[x+dx,z+dz] for dx,dz in ((0,-1),(-1,0),(0,1),(1,0))):
            if -2 in data[x,z] or -1 in data[x,z]:
                if 1 not in data[x,z]:pt(x,1,z,PR)
                if (x+z)%6==0:pt(x,2,z,L)

# Mirrored east and west wings. Routes, switches, loot and patrols share one
# source of truth with the server, including the elevation of each landing.
layout={}
def w(x,y,z,b):
    for s in SIDES:pt(s*x,y,z,b)
def fill(x,y,z,u,v,t,b):
    box(x,y,z,u,v,t,b)
    box(-u,y,z,-x,v,t,b)
def clear(x,y,z,u,v,t):
    for s in SIDES:
        for i in range(x,u+1):
            for j in range(z,t+1):
                col=data.get((s*i,j),{})
                for k in range(y,v+1):col.pop(k,None)
def flight(x,start,base,height,step,edge,railing):
    # All three vanilla stair variants ascend north in their default state.
    for i in range(height):
        y=base+i+1
        z=start-i
        clear(x-1,y,z,x+1,y+4,z)
        fill(x-1,y,z,x+1,y,z,step)
        if y>base+1:fill(x-1,y-1,z,x+1,y-1,z,edge)
        for u in (x-2,x+2):
            fill(u,y-1,z,u,y+1,z,edge)
            w(u,y+1,z,railing if i%4 else L)
    clear(x-1,base+1,start+1,x+1,base+4,start+3)
    clear(x-1,base+height+1,start-height-2,x+1,base+height+4,start-height)
    fill(x-1,base+height,start-height-2,x+1,base+height,start-height,edge)
def vault(name,x,y,z,wall,frame,rune,keys,stores):
    # Solid bookcase, ashlar or prism facade. The seam is three blocks wide.
    clear(x-6,y,z-7,x+6,y+5,z+2)
    fill(x-6,y-1,z-7,x+6,y-1,z,frame)
    fill(x-6,y+5,z-7,x+6,y+5,z,wall)
    for k in (-6,6):fill(x+k,y,z-7,x+k,y+4,z,wall)
    for j in (z-7,z):fill(x-6,y,j,x+6,y+4,j,wall)
    for s in SIDES:
        u=x+s*5
        fill(u,y,z-6,u,y+2,z-2,stores)
        fill(u,y+3,z-6,u,y+3,z-2,frame)
        for v in (z-6,z-2):w(u,y+4,v,L)
        fill(x+s*6,y,z,x+s*6,y+4,z,frame)
        fill(x+s*2,y-1,z-6,x+s*2,y-1,z-1,C)
    fill(x-6,y+4,z,x+6,y+4,z,frame)
    for i,k in enumerate(keys):
        w(x+k,y+1,z,rune)
        fill(x+k,y+2,z,x+k,y+2+i,z,PEARL)
        w(x+k,y,z,frame)
    for i in range(-2,3):
        fill(x+i,y+1,z-7,x+i,y+3-abs(i),z-7,PEARL)
    for s in SIDES:
        layout[name]['vaults'].append(dict(door=[s*x,y,z],wall=palette[wall],rune=palette[rune],
                                          switches=[[s*(x+k),y+1,z] for k in keys]))
def assign(name,chests,guards):
    def mirror(seq):return [[s*x,y,z] for s in SIDES for x,y,z in seq]
    layout[name]=dict(chests=mirror(chests),guards=mirror(guards),vaults=[])
def longhouses(name):
    assign(name,[(48,8,62),(54,8,78),(50,1,24),(49,15,24)],
                [(54,1,70),(39,8,65),(53,1,25),(47,15,24)])
    for z in TOUR:
        # Two level galleries overlooking a fire trench. Inner timbers carry
        # both the mezzanine and the steep roof of the longhouse.
        for y in ([7,14] if z==32 else [7]):
            lo,hi=(35,61) if y==7 else (37,60)
            fill(lo,y,z-11,hi,y,z+11,WOOD)
            clear(43,y,z-5,53,y,z+5)
            for x in (42,54):
                fill(x,y,z-6,x,y+1,z+6,LOG)
                for j in (-6,0,6):w(x,y+1,z+j,EMBER)
            for j in (-6,6):fill(43,y,z+j,53,y+1,z+j,OAK)
            for j in (-11,11):
                fill(lo,y,z+j,hi,y+1,z+j,LOG)
                for x in range(lo,hi+1,4):w(x,y+2,z+j,EMBER)
            for x in (lo,hi):fill(x,y,z-10,x,y+1,z+10,LOG)
        for x in (42,54):
            for j in (-6,6):
                fill(x,1,z+j,x,17 if z==32 else 12,z+j,LOG)
                for y in (2,6,9):w(x,y,z+j,BRASS)
        flight(39,z+7,0,7,OAK_STEP,LOG,BRASS)
        if z==32:
            flight(57,z+7,7,7,OAK_STEP,LOG,BRASS)
            for x in (40,44,54,58):
                for j in (-9,8):
                    fill(x,15,z+j,x+1,16,z+j,HAY)
                    w(x,17,z+j,CRAFT)
        # Bunk rolls and linen chests in the loft, loom, maps and workbenches.
        for x in (44,48,52):
            fill(x,8,z+8,x+1,8,z+10,RUG if z==70 else JADE)
            fill(x,8,z+10,x+1,8,z+10,PILLOW)
            fill(x,9,z+10,x+1,9,z+10,OAK)
            w(x-1,8,z+10,LOOM if x==44 else CRAFT)
        for x in (43,53):
            fill(x,8,z-10,x+2,9,z-10,BOOK if z==32 else HAY)
            w(x+1,10,z-10,EMBER)
            w(x,8,z-9,MAP if x==43 else CRAFT)
        # Two feasting benches, a butcher's block and a copper fireplace.
        for k in (3,7):
            fill(44,1,z+k,52,1,z+k,OAK)
            for x in range(44,53,2):
                w(x,2,z+k,EMBER if x==48 else GOURD if z==70 else SMITH)
                w(x,1,z+k+1,OAK_STEP)
        fill(56,1,z+3,57,3,z+9,BLACK)
        for j in (4,6,8):
            w(56,2,z+j,SMOKER if z==70 else MAGMA)
            w(56,3,z+j,BRASS)
        fill(56,4,z+5,57,6,z+7,CH)
        if z==70:
            fill(45,1,z-9,52,4,z-8,N)
            for x in range(46,52):
                w(x,2,z-8,EMBER);w(x,3,z-8,POST)
                w(x,1,z-7,SMOKER)
            for x in (44,53):fill(x,1,z-10,x,3,z-8,HAY)
        for x in (37,58):
            for j in (-8,9):
                fill(x,4,z+j,x,6,z+j,POST);w(x,4,z+j,EMBER)
    vault(name,50,1,28,N,BRASS,RU,[-3],GILT)
def galleries(name):
    assign(name,[(32,8,65),(60,8,74),(32,8,25),(61,8,27)],
                [(38,8,70),(55,8,70),(35,8,26),(55,8,32)])
    for z in TOUR:
        # Enclosed calligraphy rooms, reading balconies and an imperial
        # guardhouse. Bridges link the pavilions above the transverse road.
        fill(23,7,z-8,69,7,z+8,OAK)
        for j in (-8,8):
            fill(23,7,z+j,69,8,z+j,RED)
            for x in range(24,69,4):w(x,9,z+j,L)
        for x in (23,69):fill(x,8,z-8,x,8,z+8,BRASS)
        for x in (32,60):
            for j in (-5,5):
                for i in (-7,7):
                    u=x+i
                    fill(u,1,z+j,u,12,z+j,RED)
                    for y in (2,6,8,11):w(u,y,z+j,BRASS)
                for i in (-4,4):
                    u=x+i
                    fill(u-1,1,z+j,u+1,1,z+j,WOOD)
                    w(u,2,z+j,MAP if x==32 else CRAFT)
                    w(u,1,z+j+(-1 if j>0 else 1),RED_STEP)
            for i in (-6,6):
                u=x+i
                if x==32:
                    for j in (-7,7):
                        fill(u-1,1,z+j,u+1,4,z+j,BOOK)
                        fill(u-1,5,z+j,u+1,5,z+j,BRASS)
                        w(u,4,z+j,L)
                else:
                    for j in (-7,7):
                        fill(u-1,1,z+j,u+1,4,z+j,OAK)
                        w(u,3,z+j,TARGET)
            for j in (-6,6):
                fill(x-5,7,z+j,x+5,7,z+j,BRASS)
            for j in (-3,3):
                fill(x-6,7,z+j,x+6,7,z+j,JADE if x==32 else RUG)
            for i in (-4,4):
                u=x+i
                fill(u,8,z+5,u,9,z+6,BOOK if x==32 else OAK)
                w(u,10,z+5,EMBER)
                w(u,8,z+4,LOOM if x==32 else SMITH)
                for j in (-5,5):
                    fill(u,11,z+j,u,12,z+j,BRASS)
                    w(u,11,z+j,L)
        # A runner and twin gilded pillars frame the north-rising main stair.
        for i in (43,49):
            fill(i,1,z-5,i,10,z-5,RED)
            fill(i,1,z+6,i,10,z+6,RED)
            for j in (-5,6):
                w(i,6,z+j,BRASS);w(i,10,z+j,L)
        flight(46,z+6,0,7,RED_STEP,RED,BRASS)
        for x in (26,34,58,64):
            fill(x,1,z+11,x+2,1,z+13,CHQ)
            w(x+1,2,z+12,CHQ);w(x+1,3,z+12,L)
        for x in (26,38,54,66):
            for j in (11,13):
                fill(x,1,z-j,x+1,1,z-j,RED_STEP)
            fill(x,1,z-12,x+1,1,z-12,BRASS)
            w(x,2,z-12,PEARL)
    vault(name,32,8,29,BOOK,OAK,CHQ,[4,-4],BOOK)
def observatories(name):
    assign(name,[(84,10,68),(96,10,74),(90,10,33),(81,10,38)],
                [(78,10,70),(96,10,68),(93,10,34),(79,10,32)])
    for z in TOUR:
        # The stairs rise along the east and west lips of the lower islands.
        # A clear glass causeway extends out to the second tier of orreries.
        for x in (32,60):
            for j in (-5,5):
                fill(x-2,1,z+j,x+2,1,z+j,CHQ)
                for i in (-2,2):
                    w(x+i,2,z+j,AM);w(x+i,3,z+j,PEARL)
                w(x,2,z+j,MAP)
                for i in (-1,1):w(x+i,1,z+j+1,MOON_STEP)
            for j in (-3,3):
                for i in (-3,3):
                    fill(x+i,5,z+j,x+i,9,z+j,G)
                    w(x+i,4,z+j,PEARL)
        for j in range(-10,11):
            r=round(math.sqrt(121-j*j))
            fill(90-r,9,z+j,90+r,9,z+j,Q)
            for s in SIDES:
                u=90+s*r
                w(u,9,z+j,T);w(u,10,z+j,PR)
                if j%4==0:w(u,11,z+j,L)
        for j in (-6,6):
            fill(69,9,z+j,80,10,z+j,PR)
            for x in range(69,81,3):w(x,11,z+j,L)
        fill(68,9,z-5,82,9,z+5,G)
        for j in (-4,4):fill(68,9,z+j,82,9,z+j,S)
        clear(72,10,z-4,82,13,z+4)
        for j in (-4,4):
            for x in (84,96):
                fill(x,1,z+j,x,8,z+j,PR)
                fill(x,3,z+j,x,7,z+j,C)
            for x in (74,78):
                fill(x,6,z+j,x,8,z+j,AM)
                w(x,5,z+j,L)
        flight(69,z+7,0,9,MOON_STEP,PR,C)
        if z==70:
            for x in (84,96):
                for j in (-6,6):
                    fill(x-1,10,z+j,x+1,10,z+j,PR)
                    w(x,11,z+j,MAP);w(x+1,11,z+j,PEARL)
    fill(78,9,33,84,9,68,G)
    for x in (78,84):
        fill(x,9,42,x,10,60,DARK)
        for j in range(43,60,4):
            w(x,11,j,L)
            fill(x,6,j,x,8,j,C)
            w(x,5,j,AM)
    clear(79,10,35,83,13,66)
    vault(name,90,10,37,PR,T,AM,[-4,3,5],AM)

def check_rooms(name):
    entries=layout[name]
    # Check a jumper cannot bypass the door. For normal routes, model
    # occupied chest cells, allow height changes only along the stairs.
    chests={(x,1,z) for x,z in CHESTS} | set(map(tuple,entries['chests']))
    stairs=(OAK_STEP,RED_STEP,MOON_STEP)
    def routes(jump=False):
        start=(0,1,98)
        todo=deque([start]); visited={start}
        while todo:
            x,y,z=todo.popleft()
            for a,b in ((x+1,z),(x-1,z),(x,z-1),(x,z+1)):
                col=data.get((a,b),{})
                for h in (y,y-1,y+1):
                    pos=(a,h,b)
                    if h<1 or h>16 or pos in visited or h-1 not in col or h in col or h+1 in col:continue
                    if not jump:
                        if pos in chests:continue
                        if h>y and (col[h-1] not in stairs or b!=z-1):continue
                        if h<y and (data[x,z][y-1] not in stairs or b!=z+1):continue
                    if h>y and y+2 in data[x,z] or h<y and h+2 in col:continue
                    visited.add(pos);todo.append(pos)
        return visited
    closed=routes()
    jumpers=routes(True)
    removed={}
    for vaultdata in entries['vaults']:
        for x,y,z in vaultdata['switches']:
            assert (x,y-1,z+1) in closed,('switch',name,x,y,z)
        x,y,z=vaultdata['door']
        assert (x,y,z-2) not in jumpers,('leak',name,x,y,z)
        for u in range(x-1,x+2):
            for v in range(y,y+3):
                tile=data[u,z].pop(v)
                removed[u,v,z]=tile
                assert palette[tile]==vaultdata['wall']
    opened=routes()
    for x,y,z in chests:
        assert y-1 in data[x,z] and y not in data[x,z] and y+1 not in data[x,z],('chest',name,x,y,z)
        assert any(n in opened for n in ((x+1,y,z),(x-1,y,z),(x,y,z+1),(x,y,z-1))),('chest access',name,x,y,z)
    for x,y,z in entries['guards']:
        assert (x,y,z) in opened,('blocked',name,x,y,z,data[x,z])
        for u in range(x-1,x+2):
            for v in range(z-1,z+2):
                assert not any(j in data[u,v] for j in range(y,y+4)),('guard',name,x,y,z,u,v,data[u,v])
                assert (u,y,v) not in chests and y-1 in data[u,v],('guard feet',name,x,y,z,u,v)
    for (x,y,z),block in removed.items():pt(x,y,z,block)
    print('  rooms:',len(closed),'accessible tiles,',len(opened)-len(closed),'extra through hidden doors')

# Measured in blocks from each hall's binding point. A full movement
# radius plus collision box and extra safety margin for the relevant boss.
CLEARANCE={'tusk_keep':(35,44),'golden_court':(41,26),'sky_sanctum':(48,68)}

# Conventions shared with Palace.Hall in the mod. Fail the bake on accidental obstructions.
GATES=[(0,98)]
SHRINES=[(-15,-31),(15,-31),(0,-24)]
CHESTS=[(s*x,z) for s in SIDES for x in (32,60) for z in TOUR]
GUARDS=[(s*x,z) for s in SIDES for x,z in ((6,82),(6,49),(6,6),(20,70),(20,32),(45,32))]

def check(name):
    # SnowLayerBlock.canSurvive checks this vanilla tag even during the
    # freeze_top_layer feature, before light from the braziers propagates.
    uncovered=json.loads((home.parent/'minecraft/tags/blocks/snow_layer_cannot_survive_on.json')
                         .read_text(encoding='utf-8'))['values']
    background={'tusk_keep':{F,CR},'sky_sanctum':{Q}}.get(name)
    width,height=CLEARANCE[name]
    inlays=0
    for x in range(-48,49):
        for dz in range(-48,49):
            if x*x+dz*dz>width*width:continue
            col=data[x,dz+BOSS_Z]
            assert 0 in col and not any(0<y<=height for y in col), ('arena',name,x,dz+BOSS_Z,[(y,palette[b]) for y,b in col.items() if y>0][:3])
            if background and col[0] not in background:
                assert palette[col[0]] in uncovered,('snow over inlay',name,x,dz,palette[col[0]])
                inlays+=1
    if background:
        assert 900<inlays<4000,('unbalanced arena',name,inlays)
        print('  arena:',inlays,'snow-free inlays')
    if name=='sky_sanctum':
        # The starlight rite requires a completely open sky around the mirror.
        for x in range(-4,5):
            for z in range(-28,-19):assert not any(y>0 for y in data[x,z])
    if name=='golden_court':
        for x in range(-38,39):
            for z in range(-100,-8):assert 40 in data[x,z]
    free=lambda p,h:0 in data.get(p,{}) and all(y not in data[p] for y in range(1,h+1))
    for p in GATES+SHRINES+CHESTS+GUARDS:
        for x in range(p[0]-1,p[0]+2):
            for z in range(p[1]-1,p[1]+2):
                assert free((x,z),4),('spawn',name,p,(x,z),data[x,z])
    for x in range(-4,5):
        for z in range(BOSS_Z,99):
            assert free((x,z),6),('processional axis',name,(x,z),data[x,z])
    # Connectivity flood fill models an explorer walking to each chest without placing blocks.
    route=set(GATES)
    q=deque(GATES)
    while q:
        x,z=q.popleft()
        for p in ((x+1,z),(x-1,z),(x,z-1),(x,z+1)):
            if p in route or not free(p,2):continue
            route.add(p)
            q.append(p)
    for p in SHRINES+CHESTS+GUARDS:
        assert p in route,('unreachable',name,p)
    for (x,z),col in data.items():
        assert abs(x)<=108 and abs(z)<=119,('outside footprint',name,x,z)
        assert min(col)>=-62 and max(col)<=100,('outside vertical bounds',name,x,z,min(col),max(col))
    print(name,len(data),'columns',sum(map(len,data.values())),'blocks',len(route),'walkable tiles',
          'height range',min(map(min,data.values())),max(map(max,data.values())))

def bake():
    dest=home/'palaces'
    dest.mkdir(parents=True,exist_ok=True)
    for name,fn,interior in zip(names,[keep,palace,sanctum],[longhouses,galleries,observatories]):
        data.clear()
        fn()
        interior(name)
        width,height=CLEARANCE[name]
        # Keep overhanging ribs and roof soffits above the safe movement volume.
        for (x,z),col in list(data.items()):
            if x*x+(z-BOSS_Z)**2<=width**2:
                for y in list(col):
                    if 0<y<=height:del col[y]
            if not col:del data[x,z]
        check(name)
        check_rooms(name)
        with (dest/(name+'.plan')).open('wb') as out:
            out.write(struct.pack('>B',len(palette)))
            for block in palette:
                out.write(struct.pack('>H',len(block))+block.encode('ascii'))
            out.write(struct.pack('>H',len(data)))
            for (x,z),col in sorted(data.items()):
                out.write(struct.pack('>bbB',x,z,len(col)))
                for y,block in sorted(col.items()):out.write(struct.pack('>bB',y,block))
    for path in (dest/'rooms.json',Path(__file__).with_name('citadel_layout.json')):
        raw=json.dumps(layout,indent=2)+'\n'
        if not path.exists() or path.read_text(encoding='utf-8')!=raw:path.write_text(raw,encoding='utf-8')

if __name__=='__main__':bake()

