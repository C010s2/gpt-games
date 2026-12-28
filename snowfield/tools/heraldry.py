"""Pixel-forged banners. Static frame + separate health/hit layers for each encounter."""
from pathlib import Path
from PIL import Image,ImageDraw
import math,random
out=Path(__file__).resolve().parents[1]/'src/main/resources/assets/ice_world/textures/gui'
out.mkdir(exist_ok=True,parents=True)
crests={
 'frost_troll':('9ee6de','366780','42e2db','ffc982'),
 'ice_emperor':('ffe18f','914528','ef473d','fff4a1'),
 'snow_goddess':('a9faff','5456ac','9a74f9','fdfcff'),
 'cinder_wyrm':('ffcd75','972c28','fb571e','fff171'),
 'bell_warden':('d6b089','57414b','efbf51','fff8b6'),
 'thorn_matron':('ffb1c3','573255','e33a6a','96ffa6'),
 'prism_weaver':('ead8ff','474d91','3ae5bb','fb98fc')}
def rgb(c):return tuple(bytes.fromhex(c))
def mix(a,b,u):return tuple(round(x+(y-x)*u) for x,y in zip(a,b))
def mirror(pts):return [(639-x,y) for x,y in pts]
for kind,(name,c) in enumerate(crests.items()):
    edge,dark,fill,fire=map(rgb,c)
    ink=(10,11,28)
    paper=(233,254,255)
    rng=random.Random(kind)
    img=Image.new('RGBA',(640,128))
    d=ImageDraw.Draw(img)
    def poly(p,col,outline=ink):
        d.polygon(p,col,outline=outline,width=2)
    def facet(p,q=dark):
        poly(p,q)
        d.line(p[:3],edge,2)
    def gem(x,y,r,h,tint=fill):
        poly([(x-r-3,y),(x,y-h-4),(x+r+3,y),(x,y+h+4)],edge)
        poly([(x-r,y),(x,y-h),(x+r,y),(x,y+h)],tint)
        d.polygon([(x-r+2,y),(x,y-h+2),(x+2,y),(x,y+h-2)],mix(ink,tint,.65))
        d.line((x-1,y-h+3,x+r-3,y),paper,2)
    # The fill is clipped horizontally at runtime. Its strip occupies x=84..555.
    poly([(56,46),(81,28),(180,28),(194,11),(445,11),(459,28),(558,28),(583,46),(560,61),(79,61)],ink)
    for i in range(3):
        d.line([(68,36+i),(571,36+i)],(dark,edge,ink)[i])
        d.line([(68,57+i),(571,57+i)],(ink,edge,dark)[i])
    for x in range(84,556):
        for y in range(16):
            t=.24+.6*math.sin((y+3)*math.pi/19)+.06*math.sin(x*.075)+.025*rng.random()
            color=mix(ink,fill,min(t,1))
            if y==2:color=mix(fire,paper,.4)
            elif (x+y*2)%48<4 or y==4:color=mix(color,fire,.24)
            d.point((x,88+y),color)
            d.point((x,104+y),mix(ink,fill,.23))
    for side in range(2):
        def p(u):return mirror(u) if side else u
        def art(u,col=dark):facet(p(u),col)
        def g(x,y,r,h,tint=fill):gem(639-x if side else x,y,r,h,tint)
        art([(68,38),(110,30),(184,29),(200,10),(241,10),(210,19),(196,32),(165,35),(133,37)])
        d.line(p([(199,11),(264,10),(302,10)]),edge,2)
        d.line(p([(99,63),(160,62),(205,65),(119,66)]),dark,2)
        for j in range(4):
            a=112+j*21
            d.line(p([(a,33),(a+11,27)]),fire,2)
        for k in range(1,4):
            a=84+k*59
            d.line(p([(a,56),(a,50)]),edge,2)
        if kind==0:
            art([(87,47),(36,40),(13,24),(18,46),(43,61),(93,59)])
            for k in range(3):
                a=27+18*k
                art([(a,49),(a-10,25-k*6),(a+3,30),(a+13,44)],(115,165,192))
            art([(88,46),(72,66),(47,73),(68,56),(68,38)],(237,214,171))
            g(68,43,12,16,fire)
        if kind==1:
            for k in range(3):
                a=19+k*14
                art([(a+24,49),(a,16+k*3),(a+21,30),(a+34,33)],fill)
            art([(79,48),(29,66),(63,60),(73,73),(83,58),(110,57)])
            art([(59,46),(64,11),(70,20),(77,6),(81,29),(99,19),(86,49)],edge)
            g(74,42,12,13)
        if kind==2:
            for k in range(5):
                a=11+8*k
                art([(83,45),(a,6+k*15),(a+17,11+k*11),(75,33+k*4)],mix(fill,edge,k/7))
            for x,y in [(54,45),(69,27),(73,62),(98,36),(113,58)]:g(x,y,3,5,fire)
            g(78,45,12,19)
            for x,y in [(108,20),(145,17),(225,6)]:
                d.line(p([(x-3,y),(x+3,y)]),edge,2)
                d.line(p([(x,y-4),(x,y+4)]),paper,2)
        if kind==3:
            art([(8,33),(36,17),(26,32),(71,13),(63,33),(95,20),(83,44),(44,56),(23,49)],fill)
            art([(21,48),(58,37),(86,49),(99,69),(61,57),(33,63)])
            g(61,39,16,8,fire)
            d.line(p([(61,32),(61,46)]),ink,4)
        if kind==4:
            for k in range(5):
                x=20+10*k;y=45+int(math.cos(k)*8)
                art([(x-7,y),(x,y-7),(x+7,y),(x,y+7)])
            art([(53,56),(59,47),(60,24),(72,15),(82,24),(85,47),(92,56)],edge)
            d.line(p([(51,57),(91,57)]),fire,4)
            g(72,39,6,12);g(72,63,5,5)
        if kind==5:
            for k in range(4):
                x=10+k*13
                art([(x,22+k*6),(x+28,28+k*5),(82,46),(x+13,50+k*4)],(37,115,96))
            for k in range(6):
                a=k*math.pi/3
                g(70+round(14*math.cos(a)),44+round(14*math.sin(a)),8,9)
            g(70,44,7,10,fire)
        if kind==6:
            for k in range(4):
                y=8+k*18
                art([(12,y),(43,y+5),(77,39),(45,y+14)],mix(edge,fill,k*.17))
            g(67,45,16,20,fire);g(67,45,6,12)
        g(102,60,3,4)
    img.save(out/(name+'.png'))
    print(name)
