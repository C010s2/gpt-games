# Procedurally inked artwork. All positions in stage units, y down.
from PIL import Image,ImageDraw,ImageFont,ImageColor
import math,random,re,pickle
import numpy as np
from math import sin,cos,radians,pi,sqrt
from functools import lru_cache
R=random.Random(991)
ink='19152e'; tea='16343a'; ivory='fff5c9'; W='ffffff'
assets={}
@lru_cache(None)
def col(c):return ImageColor.getrgb('#'+c) if c else None
def begin(name,x,y,w,h,s=4):
 global im,d,X,Y,S,N,box
 X,Y,S,N=x,y,s,name
 box=(x,y,w,h)
 im=Image.new('RGBA',(round(w*s),round(h*s)))
 d=ImageDraw.Draw(im)
def end():
 assets[N]=(im,box)
def pts(x,y):return (round((x-X)*S),round((y-Y)*S))
def line(a,c=ink,w=3,loop=False):
 a=[pts(*v) for v in a]
 if loop:a.append(a[0])
 d.line(a,col(c),max(1,round(w*S)),joint='curve')
 if not loop and w>1:
  r=w*S/2
  for x,y in [a[0],a[-1]]:d.ellipse((x-r,y-r,x+r,y+r),col(c))
def poly(a,c,b=ink,w=3):
 if c:d.polygon([pts(*v) for v in a],col(c))
 if b:line(a,b,w,True)
def P(st,c=0,b=ink,w=3):
 # x,y pairs, Q control end, C control control end
 a=[]; it=iter(st.split())
 def xy(s):return tuple(map(float,s.split(',')))
 for q in it:
  if q in ('Q','C'):
   x,y=a[-1];u,v=xy(next(it));m,n=xy(next(it))
   if q=='C':k,l=xy(next(it))
   for j in range(1,17):
    t=j/16;z=1-t
    if q=='Q':a.append((x*z*z+2*u*z*t+m*t*t,y*z*z+2*v*z*t+n*t*t))
    else:a.append((x*z**3+3*u*z*z*t+3*m*z*t*t+k*t**3,y*z**3+3*v*z*z*t+3*n*z*t*t+l*t**3))
  else:a.append(xy(q))
 if c:poly(a,c,b,w)
 else:line(a,b,w)
def ell(x,y,a,h,c,b=ink,w=3):
 d.ellipse((*pts(x-a,y-h),*pts(x+a,y+h)),col(c),col(b),max(1,round(w*S)))
def rect(x,y,x2,y2,c,b=ink,w=3,r=0):
 d.rounded_rectangle((*pts(x,y),*pts(x2,y2)),int(r*S),col(c),col(b),max(1,int(w*S)))
def star(x,y,a,n,c,b=None,w=2,small=.44,r=-pi/2,sy=1):
 poly([(x+cos(r+i*pi/n)*a*(small if i%2 else 1),y+sin(r+i*pi/n)*a*(small if i%2 else 1)*sy) for i in range(n*2)],c,b,w)
def rivet(x,y,r=3):
 ell(x,y,r,r,'8ba5ae',ink,1.6);ell(x-.6,y-1,r*.45,r*.35,ivory,None)
def leaf(x,y,dx,dy,hue=0):
 # pointed, folded leaf
 bd,low,mid,hi=[('102d34','0d7160','58c536','cbf144'),('0d243f','15659b','18d9ce','aaffea'),('271636','a42345','f44222','ffbd29'),('1a1735','503c9a','a15cde','fdabff'),('1a261a','50763c','92b839','e8f261')][hue]
 def A(u,v):return x+u*dx-v*dy,y+u*dy+v*dx
 a=[A(0,0),A(.05,-.22),A(.26,-.35),A(.55,-.32),A(.8,-.18),A(1.12,-.17),A(.92,.15),A(.68,.28),A(.36,.34),A(.13,.26)]
 poly(a,low,bd,3.4)
 poly([A(.02,.02),*a[1:6],A(.62,.015),A(.29,.08)],mid,None)
 poly([A(.15,-.19),A(.29,-.31),A(.53,-.28),A(.84,-.17),A(.42,-.19)],hi,None)
 line([A(.06,.08),A(.35,.01),A(.66,-.02)],bd,2)
 line(a,bd,3.4,True)
def plants():
 for i in range(3):
  begin('base'+str(i),-84,-91,168,111)
  for j,(u,v) in enumerate([(-23,-51),(15,-56),(41,-41),(-48,-28)]):leaf(0,-8,u,v,i if j%3 else 0)
  P('-12,-12 Q 4,-29 -18,-67 9,-73 Q 19,-33 8,-10','128056',tea,4)
  P('3,-18 Q 11,-43 -1,-61',0,'b9ed45',3)
  leaf(0,-7,-53,4,i);leaf(1,-7,52,7,i);leaf(-3,-7,-15,18,i)
  end()
 for j in range(2):
  begin('arm'+str(j),-12,-32,74,63)
  leaf(0,0,47,-6,j);leaf(3,1,31,13,j)
  end()
 # tiger lily
 begin('petals',-100,-89,183,175)
 for x,y in [(-62,9),(-38,56),(12,56),(46,31),(55,-19),(24,-58),(-18,-67),(-64,-48)]:
  leaf(0,0,x,y,2)
 P('-39,-6 Q -70,-9 -88,-38 Q -57,-27 -54,-49 Q -68,-55 -71,-69 Q -39,-67 -19,-47 Q -5,-74 -10,-83 Q 30,-68 22,-26 3,9','cd2038',ink,4)
 P('-35,-16 -67,-30 Q -38,-27 -50,-54 Q -22,-39 -21,-26 Q -6,-47 -3,-69 Q 16,-55 10,-26 1,2','ff4b1c',None)
 P('-17,-22 Q -3,-30 2,-51 Q 11,-39 8,-26 3,-15','ffcc22',None)
 for x,y in [(-31,-48),(-40,-39),(-44,-45),(13,-50)]:ell(x,y,2,3,'971635',None)
 end()
 for eye in [0,1,2]:
  begin('lily'+str(eye),-66,-65,135,128)
  P('-15,36 Q -42,31 -39,3 Q -51,1 -57,-13 Q -35,-12 -43,-36 Q -31,-30 -19,-28 Q -5,-32 0,-48 Q 9,-44 11,-35 Q 36,-40 47,-22 Q 62,-2 48,18 Q 38,43 -15,36','d43421',ink,4.5)
  P('-28,13 Q -41,-3 -32,-22 -18,-16 Q -9,-27 1,-39 5,-28 Q 28,-35 40,-21 Q 62,-2 44,19 Q 21,37 -11,27','ff9220',None)
  P('-15,17 Q -24,6 -17,-13 Q -1,-24 7,-15 Q 20,-29 35,-23 Q 49,-21 49,-3 Q 47,30 10,29 Q -11,29 -15,17','ffda3b',None)
  P('-22,-24 Q -7,-29 1,-39 -2,-29 -12,-20','fff48a',None)
  for x,y in [(-21,2),(-27,-6),(-27,6),(-20,-6)]:ell(x,y,2.8,2.4,'ab2032',None)
  P('-15,7 -3,10 -12,14 -17,13','f64c1a',None)
  P('43,7 50,4 46,11 41,12','f64c1a',None)
  if eye==1:
   P('-6,1 Q 4,6 13,4',0,ink,4);P('32,4 42,-1',0,ink,4)
  else:
   for x,a in [(5,8),(38,5.6)]:
    ell(x,0,a,11,ink,None)
    ell(x+2,-4,2.4,2.5,ivory,None)
    ell(x,-0+6,a*.6,2,'7e2842',None)
   if eye==0:
    P('-12,-16 Q -7,-10 17,-5 -6,-20',ink,ink,2)
    P('28,-5 Q 45,-9 48,-19 39,-14',ink,ink,1)
  if eye==2:
   P('10,12 Q 23,14 32,10 Q 26,30 10,12',ink,ink,2)
   P('17,17 27,16 24,19 20,19','ff6772',None)
  else:P('15,13 Q 19,9 27,12',0,ink,2.4)
  star(-33,19,13,4,'ffed62',ink,2.5,.49);star(-33,19,6,4,W)
  end()
 # electric orchid, expressive diamond face with floating crystal stamen
 begin('crown',-93,-92,181,172)
 for a,b in [(-45,36),(32,42),(-56,5),(53,2),(-59,-37),(46,-42),(-25,-69),(9,-62)]:
  leaf(0,0,a,b,1)
 end()
 begin('volt',-80,-85,160,155)
 P('-29,-19 -43,-49 -17,-39 -3,-77 12,-41 39,-57 31,-20','277dd9',ink,4)
 P('-28,-24 -36,-40 -11,-31 -4,-65 7,-24 31,-46 22,-20','6bffff',None)
 P('-4,-54 4,-27 -6,-20 -13,-29','ffffff',None)
 P('-43,-11 Q -28,-33 6,-29 Q 28,-32 48,-16 Q 55,10 29,30 14,41 -7,37 Q -41,31 -43,-11','3550ac',ink,4)
 P('-37,-8 Q -31,-26 1,-24 Q 37,-30 47,-13 35,21 11,30 Q -28,27 -37,-8','52ecf9',None)
 P('-25,-7 Q -18,-15 7,-12 Q 19,-16 42,-13 Q 50,-2 33,13 Q 17,23 -1,17 Q -15,13 -25,-7','212451',ink,2)
 P('-14,-5 9,0 8,9 -2,8','81ffff',None);P('24,-1 39,-9 33,5 25,8','70ffff',None)
 P('-31,-9 -61,-26 -53,-4 -68,-8 -52,12 -27,20 -21,7','3188cb',ink,3)
 P('-53,-17 -29,-6 -34,7 -45,1','79ffff',None)
 star(-29,4,13,4,'ff6997',ink,3,.54)
 star(-29,4,7,4,W)
 for x,y in [(-47,16),(-39,22),(-30,28)]:ell(x,y,4,4,'fff186',ink,1.5)
 end()
 begin('nut',-85,-155,170,170)
 for i in range(9):
  a=pi*(1+i/8);leaf(0,-56,cos(a)*61,sin(a)*64,4)
 P('-9,-102 C -55,-128 -67,-102 -64,-82 Q -42,-94 -29,-82','75b826',ink,3)
 leaf(-12,-100,-11,-40,0);leaf(-10,-103,34,-28,4)
 P('-54,-68 Q -39,-111 -3,-111 Q 39,-113 57,-74 54,-27 Q 31,1 0,-2 Q -43,-2 -58,-34','bc5420',ink,5)
 P('-49,-62 Q -35,-112 5,-104 Q 49,-103 52,-63 38,-22 -25,-26','ffc423',None)
 P('-31,-67 Q 0,-88 48,-71 51,-46 Q 23,-22 -13,-37','753037',ink,3)
 for x in [-3,35]:
  ell(x,-54,8,11,ivory,None);ell(x+3,-54,5,8,ink,None)
 P('-26,-78 10,-61 10,-53 -23,-64','fa8022',ink,3)
 P('23,-63 50,-79 49,-64 25,-56','fa8022',ink,3)
 for x,y in [(-43,-64),(-32,-86),(-8,-91),(17,-88),(40,-86)]:
  poly([(x-9,y+5),(x,y-13),(x+9,y+5),(x,y+9)],'ff8230',ink,2);poly([(x-7,y+3),(x,y-10),(x,y+5)],'fff991',None)
 P('-40,-17 -47,-47 -21,-32 28,-38 53,-57 49,-25 Q 25,0 -13,-6','ff9f21',ink,3)
 P('-21,-29 Q 2,-24 29,-35 22,-22 8,-18 -10,-19','71333c',ink,2)
 for s in [-1,1]:
  x=s*47
  ell(x,-31,25,26,'e47820',ink,4)
  ell(x,-36,21,16,'ffc930',None)
  for u,v in [(-11,-3),(6,-10),(10,6)]:
   poly([(x+u-7,-34+v),(x+u,-45+v),(x+u+9,-31+v),(x+u,-27+v)],ivory,ink,2.5)
 leaf(-10,-9,-45,8);leaf(9,-9,43,6)
 end()

def undead():
 # punk, demolitions crew, airborne gremlin
 for i,(skin,mid,sh,hi,cloth,deep) in enumerate([
  ('8ce1af','4eafa0','305878','c2f2bd','bd377d','49284d'),
  ('9db4dd','5d7cb7','3a386b','d4e8fa','fa6c20','752d40'),
  ('c1eb72','79bb73','237972','fdffab','1ea590','214569')]):
  begin('skull'+str(i),-74,-90,151,153)
  if i==0:
   P('-35,-27 Q -68,-64 -20,-59 -20,-82 8,-69 25,-83 29,-63 59,-70 51,-49 70,-39 43,-14','911450',ink,4)
   P('-36,-36 -46,-54 -17,-49 -15,-72 6,-58 22,-75 21,-55 52,-61 33,-30','f63465',None)
   P('-38,-46 -43,-52 -23,-48 -13,-42 -11,-68 0,-60 -6,-40','ff9b71',None)
  P('46,-19 Q 55,4 35,19 21,21 18,41 Q 1,52 -31,49 Q -53,47 -48,33 -46,20 Q -60,17 -55,4 Q -65,-27 -35,-40 Q 33,-62 46,-19',mid,ink,4.5)
  P('-45,38 Q -49,27 -39,23 -42,1 -54,0 Q -60,-36 -21,-41 Q 12,-48 31,-26 29,-5 11,13 11,35 -19,42',skin,None)
  P('-51,-21 Q -42,-38 -19,-39 -3,-36 -11,-31 -32,-30',hi,None)
  P('5,37 22,16 22,-4 39,3 28,18 15,21 15,40 -9,45',sh,None)
  P('32,-8 Q 59,-29 57,-6 Q 52,16 34,12',skin,ink,3.5)
  P('39,0 Q 52,-13 48,2 41,5',0,sh,3)
  ell(44,12,6,7,'ffb124',ink,2);ell(44,12,2,3,ink,None)
  for x,y,a in [(-45,-6,14),(-11,-6,20)]:
   ell(x+2,y+3,a+4,a,sh,None)
   ell(x,y,a,a,'ffeda2',ink,3.2)
   ell(x-3,y-3,a*.67,a*.62,'fff9d6',None)
   ell(x-a*.44,y+3,a*.39,a*.46,'a81849',ink,2)
   ell(x-a*.5,y+2,a*.19,a*.28,ink,None)
   ell(x-a*.28,y,2.4,2.4,W,None)
  P('-42,15 -37,7 -34,14',ink,None)
  P('-47,24 Q -27,27 7,12 Q 15,16 8,30 Q -1,44 -43,37 Q -51,35 -47,24','35142e',ink,3)
  P('-18,36 Q -8,27 4,30 -4,35','ea5170',None)
  for x,y in [(-45,25),(-35,24),(-14,21),(-4,17)]:
   poly([(x,y),(x+9,y-2),(x+8,y+6),(x+2,y+7)],ivory,ink,1.6)
  for x in [-30,-21]:
   poly([(x,38),(x,32),(x+6,31),(x+8,37)],ivory,ink,1)
  for x,y,r in [(14,-16,3),(21,-11,2),(17,-5,2),(9,-29,2),(21,5,3)]:ell(x,y,r,r,mid,None)
  P('1,-36 19,-23 34,-22',0,ink,2)
  for x,y in [(7,-31),(14,-26),(24,-23)]:line([(x-2,y+3),(x+3,y-4)],ink,2)
  if i==0:
   P('-34,-10 -14,-25 14,-33 -4,-19 -28,-6',ink,ink,1)
   P('-61,-24 -51,-24 -37,-11 -42,-10',ink,ink,2)
   P('33,-19 33,-38 47,-27 45,-9',deep,ink,3)
  if i==1:
   P('-56,-18 Q -63,-62 -13,-66 Q 38,-74 51,-31 49,-12 27,-18','dd4d1e',ink,4)
   P('-51,-24 Q -44,-61 -9,-62 Q 22,-64 35,-32','ffb72d',None)
   P('-13,-64 -4,-71 12,-70 17,-59 -1,-40 -11,-48','fff57b',ink,3)
   P('-69,-18 Q -32,-44 49,-33 48,-16 Q -6,-29 -59,-9','ff9422',ink,4)
   P('-47,-24 -18,-31 16,-32',0,'fff690',3)
   rect(-62,-19,23,11,'454568',ink,3,8)
   for x in [-58,-25]:
    rect(x,-16,x+30,7,'f32b38',ink,2,5)
    P(f'{x+3},-13 {x+14},-14 {x+6},4 {x+2},3','ff9c29',None)
    line([(x+6,-4),(x+26,-6)],'ffff89',3)
   rivet(14,-5,4)
  if i==2:
   P('-54,-20 Q -57,-62 -13,-61 Q 38,-66 51,-29 45,-12 25,2 12,-23 -30,-23','1c3651',ink,4)
   for x in [-39,2]:
    ell(x,-37,21,18,'ffa21a',ink,3);ell(x,-37,15,13,'15c6e3',ink,2)
    P(f'{x-10},-37 {x},-47 {x+8},-46 {x-6},-32','ceffff',None)
   P('38,-16 Q 55,-18 59,-29 61,-8 39,-4',cloth,ink,3)
  end()
  begin('jacket'+str(i),-60,-56,126,122)
  P('-33,-24 Q -2,-45 30,-23 43,29 55,51 28,46 24,58 0,46 -22,58 -25,41 -43,43',deep,ink,4)
  P('-29,-21 -12,-25 4,37 -31,37','22203b',ink,3)
  P('5,-18 27,-28 37,27 46,41 15,42 6,23',cloth,ink,3)
  P('0,-20 42,-42 32,-7 12,-5 25,2 8,21',deep,ink,3)
  P('-32,-24 -51,-35 -43,4 -33,3 -28,21 -22,-15',cloth,ink,3)
  star(-11,5,13,5,'ffe879',None,2,.47)
  P('-37,26 32,25 34,37 -35,40','353249',ink,3)
  rect(-22,25,1,40,'e69d34',ink,2,3)
  for x in (8,20,-30):rivet(x,32)
  if i==1:
   P('9,-15 32,-24 38,17 14,17','ffb828',ink,2)
   line([(17,-12),(35,-17)],ivory,4)
  end()
  begin('trouser'+str(i),-49,-20,84,102)
  P('-15,-12 13,-10 15,25 9,27 7,53 -12,56 -18,27','3b3353',ink,4)
  P('-11,13 11,8 13,18 -10,24','585280',None)
  P('-16,29 -10,24 3,30 10,25 8,47 -11,46',skin,ink,3)
  P('-10,43 18,37 25,58 19,70 -39,70 Q -48,56 -33,49 -19,50',deep,ink,4)
  P('-39,60 -17,61 14,55 23,57 22,69 -41,71','25243e',ink,3)
  line([(-35,56),(-26,53),(-19,54)],cloth,3)
  for x,y in [(-11,47),(-15,53)]:line([(x,y),(x+12,y+1)],'ffb652',2.6)
  end()
  begin('fist'+str(i),-108,-34,138,79)
  P('4,-11 -32,1 -59,-2 -73,-13 -96,-11 -98,-5 -77,-3 -84,3 -99,4 -101,11 -86,13 -94,19 -92,24 -73,20 -78,28 -70,32 -55,17 -27,25 12,12',mid,ink,3.8)
  P('-63,2 -73,-10 -91,-8 -74,-3 -77,7 -84,9 -63,10 -57,5 -29,10 -7,4 -31,3',skin,None)
  P('10,-21 Q -17,-29 -45,-4 -33,4 -40,14 -25,24 1,18 Q 30,4 10,-21',deep,ink,4)
  P('-34,-7 -15,-17 3,-16 12,-5 -7,-3 -25,5',cloth,None)
  P('-57,-4 -44,-3 -45,24 -57,22','31213e',ink,2)
  rivet(-51,9,4);rivet(3,5,4)
  end()
 begin('bat',-9,-77,122,113)
 P('0,-5 Q 31,-62 104,-66 Q 69,-50 88,-27 Q 53,-32 60,-3 Q 22,-16 23,20 5,18','371d53',ink,4)
 P('13,-4 Q 37,-46 89,-60 49,-36 61,-24 45,-30 44,-12 36,-23','c4468c',None)
 end()
 begin('shield',-66,-80,132,160)
 for r,b in [(59,'394060'),(52,'96a6b4'),(46,'372c4b'),(40,'fb7823'),(33,'fdc53b')]:ell(0,0,r*.78,r*1.18,b,ink,3.3)
 for i in range(8):
  a=i*pi/4;rivet(34*cos(a),55*sin(a),4.7)
 for y in [-20,1,22]:
  P(f'-21,{y+8} -3,{y-7} 21,{y+8} 21,{y+16} -3,{y+2} -21,{y+16}',ink,None)
 for y in [-32,32]:
  poly([(-30,y-9),(-57,y+6),(-29,y+10)],'e0f2f7',ink,3)
 end()

def mech():
 # rotary bass cannon
 begin('hull',-260,-405,550,645,2.3)
 for x in [-163,144]:
  rect(x-56,-274,x+59,118,'44416c',ink,9,12)
  for j in range(3):
   y=j*77-239
   rect(x-47,y-26,x+46,y+41,'262039',ink,6,5)
   for a,c in [(33,'655880'),(24,'1d192f'),(14,'ef3461')]:ell(x,y+6,a,a,c,ink,3)
 for x in [174,224]:
  rect(x-14,-368,x+14,-177,'515273',ink,6,7)
  for y in [-370,-336,-218]:rect(x-21,y,x+21,y+19,'fe7750',ink,5,6)
 P('-113,-170 -76,-281 Q -23,-313 62,-277 118,-157','24243f',ink,9)
 for y in [-255,-238,-221,-204]:rect(-63,y,66,y+12,'ff5f4b',ink,2,4)
 for s in [-1,1]:
  x=s*154
  P(f'{x},-104 {x+s*61},-79 {x+s*84},37 {x},182 {x-s*56},104','864354',ink,9)
  for y in [0,65,130]:rivet(x,y,12)
 P('-207,-71 -124,-183 -58,-216 85,-211 170,-155 218,-3 124,178 69,216 -127,206 -202,109','793957',ink,10)
 P('-202,-76 -117,-179 -56,-208 82,-205 158,-146 124,-52 -178,40','ee324c',None)
 P('-198,-76 -117,-179 -54,-205 57,-202 -99,-154 -167,-51','ff8760',None)
 P('-169,99 -147,163 -70,202 54,189 132,110 143,6 -151,21','322844',ink,8)
 for j in range(8):
  x=j*34-136
  P(f'{x},120 {x+16},183 {x+32},118','ffe792',ink,5)
 P('-159,-112 -78,-143 64,-138 160,-84 129,-45 5,-101 -108,-71','343654',ink,8)
 P('-134,-106 -72,-135 59,-130 133,-90 127,-76 46,-111 -62,-115','ffce33',None)
 # pilot throne
 rect(-108,-200,96,-136,'4e4a77',ink,8,12)
 for x in [-88,-64,58,82]:rivet(x,-172,8)
 for x,y in [(-151,-23),(148,-71),(170,38),(-175,76),(-117,144),(116,145)]:rivet(x,y,10)
 end()
 begin('speaker',-164,-164,328,328,2.6)
 for r,c in [(158,'1c1930'),(151,'667193'),(138,'24253f'),(110,'df2c60'),(97,'351d43'),(75,'632f5a'),(52,'201932'),(37,'ff3241'),(27,'ffda54'),(17,'fffedf')]:ell(0,0,r,r,c,ink,5 if r>40 else 1)
 for i in range(18):
  a=i*pi/9
  if i%3==0:rivet(123*cos(a),123*sin(a),9)
  else:poly([(r*cos(a+b),r*sin(a+b)) for r,b in [(114,-.13),(132,-.12),(132,.12),(114,.13)]],'ffb020',None)
 end()
 begin('claw',-169,-127,331,280,2.6)
 rect(-80,-105,145,95,'5a4567',ink,9,30)
 rect(45,-117,116,115,'ef314a',ink,9,16)
 for x in [52,92]:rect(x,-93,x+15,97,'ffb548',ink,3,5)
 for j in range(4):
  y=j*54-111;x=-108+abs(j-1)*11
  rect(x,y,x+152,y+63,'565781',ink,7,14)
  rect(x+5,y+6,x+130,y+47,'959fbe',None,0,12)
  rect(x+10,y+9,x+96,y+18,'e7fafa',None,0,5)
  poly([(x+14,y+11),(x-55,y+30),(x+20,y+54)],'ffcd56',ink,6)
  rivet(x+96,y+31,9)
 rect(-34,52,88,133,'454768',ink,8,24)
 rect(-24,61,70,103,'889ab7',None,0,14)
 end()
 begin('wheel',-150,-150,300,300,2)
 star(0,0,142,17,'2d2543',ink,10,.86)
 for r,c in [(110,'433859'),(88,'1f1a36'),(68,'887693'),(48,'ed4053'),(25,'373759')]:ell(0,0,r,r,c,ink,6)
 for i in range(10):rivet(81*cos(i*.628),81*sin(i*.628),7)
 end()
def daisy(x,y,s):
 c=R.choice(['fff3c4','fff5f5','ffada4','fff281'])
 for k in range(5):
  a=k*2*pi/5
  ell(x+s*cos(a),y+s*sin(a),s*.83,s*.86,c,None)
 ell(x,y,s*.85,s*.88,'ff9821',None)
def grad(x,y,w,h,a,b):
 aa=np.array(col(a));bb=np.array(col(b))
 tmp=Image.fromarray(np.linspace(aa,bb,int(h*S)).astype('uint8')[:,None,:])
 im.paste(tmp.resize((int(w*S),int(h*S))),pts(x,y))
def bush(x,y,r,light=0):
 a,b,c,e=[('156353','289d54','5cbf3c','c5f048'),('386990','448997','64b5a1','a9d59b'),('164440','167358','349953','83ce45')][light]
 ell(x,y,r,r*.85,a,None)
 ell(x-3,y-r*.29,r*.88,r*.6,b,None)
 for j in range(12):
  u=R.uniform(-.81,.81);v=R.uniform(-.82,-.11)
  if u*u+v*v<.8:ell(x+u*r,y+v*r,r*.18,r*.11,c if v>-.59 else e,None)
def garden():
 begin('sky',-200,-300,2000,950,1.25)
 grad(-200,-300,2000,650,'2699ee','fffdc1')
 for x,y,r in [(-50,26,120),(540,71,61),(998,-5,53),(1630,65,100),(1348,58,34)]:
  for a,b,s in [(-2,.25,.46),(-1.2,.1,.81),(-.34,0,1),(.74,.2,.6),(1.33,.27,.42)]:
   ell(x+a*r,y+b*r,r*s*1.21,r*s,'fffde3',None)
  rect(x-r*2.5,y+r*.41,x+r*1.91,y+r*.88,'fffde3',None,0,23)
 for i in range(8):
  x=R.randint(-160,1830)
  ell(x,280,R.randint(298,400),R.randint(138,230),'66c1be',None)
 for x in range(0,1821,132):
  for j in range(3):bush(x+R.randint(-50,50),R.randint(126,196),R.randint(48,103),1)
 end()
 begin('ground',-200,210,2020,890,1.75)
 grad(-200,210,2020,890,'6fb941','aacc4b')
 for i in range(7):
  y=i*115+256
  for j in range(-2,14):
   x=j*146+35
   cc=['94d346','8cce49','85c842','7cc441'][(j+i)%2+2*(i%2)]
   rect(x,y,x+146,y+115,cc,None)
   rect(x+1,y+1,x+146,y+5,'a5d94a' if i%2==0 else '94d24b',None)
   for k in range(34):
    u=x+R.randrange(146);v=y+R.randrange(115)
    c=R.choice(['a3de4e','abdc47','83c442','78bd3c'] if i%2==0 else ['72b73c','92ce42','91d149','75bd42'])
    ell(u,v,R.uniform(2,19),R.uniform(1,6),c,None)
   for k in range(5):
    u=x+R.randrange(146);v=y+R.randrange(115)
    for a in range(-1,2):
     poly([(u-2+a*4,v),(u+a*5,v-R.randint(3,10)),(u+3+a*3,v)],R.choice(['74b137','cbe952','65af38']),None)
   if R.random()<.57:
    u=x+R.randrange(146);v=y+R.randrange(115)
    for k in range(R.randint(1,3)):daisy(u+R.randint(-15,15),v+R.randint(-11,11),R.uniform(1.6,3.5))
 # paving stones
 for side in [0,1]:
  for j in range(13):
   y=218+j*72
   for k in range(4):
    x=-177+k*96+(j%2)*42 if side==0 else 1445+k*103+(j%2)*38
    if x>128 and x<1440:continue
    v=R.randint(0,7)
    rect(x,y+v,x+96,y+80,'918577','615969',3,13)
    rect(x+1,y+v,x+95,y+72,R.choice(['c9b49b','b9aaa0','d6c5a7']),'75686e',2.5,13)
    line([(x+12,y+8+v),(x+73,y+8+v)],'f5d9af',4)
    for z in range(6):ell(x+R.randint(8,86),y+R.randint(19,66),R.randint(1,7),3,'aa9584',None)
    if R.random()<.7:bush(x+16,y+72,R.randint(8,18))
 # garden wall
 end()
 begin('hedge',-190,-172,2000,500,1.75)
 for x in range(-160,1901,44):bush(x,202,R.randint(38,86))
 for y in [165,217]:rect(-180,y,1800,y+21,'ab724b','563d43',3)
 for j in range(-4,35):
  x=j*55;y=R.randrange(97,138)
  P(f'{x},251 {x+3},{y+22} {x+25},{y} {x+48},{y+21} {x+49},254','bf8655','684443',3)
  P(f'{x+4},209 {x+6},{y+23} {x+24},{y+6} {x+41},{y+21} {x+41},225','ffdc91',None)
  line([(x+11,y+33),(x+10,198)],'fffabb',4)
  for v in [168,211]:ell(x+25,v,4,4,'694349',None)
 for x in list(range(-150,1800,32)):
  bush(x,249,R.randint(20,47))
  if R.random()<.73:
   daisy(x,226+R.randint(-10,20),R.randint(4,7))
 for x in [303,758,1198,1651]:
  for j in range(5):bush(x+R.randint(-33,29),224-j*24,30-j*2)
  for j in range(11):daisy(x+R.randint(-31,32),R.randint(127,245),R.randint(3,6))
 # iron gate with skull lanterns
 for x in [1415,1640]:
  rect(x-31,72,x+31,270,'766480',ink,5)
  for k in range(5):
   y=k*39+70
   rect(x-32,y,x+34,y+40,'b1a1a4','383654',3,5)
   rect(x-29,y+5,x+6,y+32,'dfc7b1',None,0,5)
  rect(x-49,54,x+52,88,'b3b0b8','352b42',5,8)
  ell(x,34,27,31,'766078',ink,4)
  ell(x-6,30,17,23,'ffdb7b',ink,4)
 for x in range(1460,1618,26):
  rect(x,112,x+9,243,'474057',ink,3)
  star(x+5,111,14,4,'474057',ink,3,.45,-pi/2,1.7)
 for y in [143,201]:rect(1448,y,1613,y+14,'474057',ink,3)
 # cottage
 rect(-145,-10,148,285,'e69755','68383b',6,12)
 for y in range(4,280,34):rect(-144,y,147,y+32,'ffcb71','cb7747',3,3)
 rect(78,-112,132,10,'a8503a',ink,6)
 P('-188,62 -34,-151 226,64 201,98 -42,-39 -165,102','b63035','512b3a',7)
 P('-176,61 -34,-126 200,74 178,82 -43,-6 -167,100','ff803c','783734',5)
 for x in [-26,74]:
  ell(x,141,44,57,'b25a40','65343f',5);ell(x,140,34,47,'58cae0','633541',4)
  line([(x,98),(x,184)],'fff7bd',7)
  line([(x-31,135),(x+31,135)],'fff7bd',7)
 rect(-92,192,134,228,'ed7940','823541',5,7)
 for x in range(-50,141,34):bush(x,241,36,2);daisy(x,217,8)
 for x in range(-164,1811,47):
  for v in range(2):
   u=x+R.randint(-22,22);y=265+R.randrange(-11,13)
   leaf(u,y,R.randint(-20,20),-R.randint(10,28),4)
 end()
 begin('front',-200,750,2010,300,1.8)
 for x in range(-160,1841,31):
  y=938-91*min(1,abs(x-800)/810)**5
  bush(x,y+10,R.randint(37,68),2)
  if R.random()<.6:leaf(x,y-5,R.randint(-40,40),-R.randint(30,67),0)
  if R.random()<.48:daisy(x,y-29,R.randint(6,14))
 end()

def lettering(key,t,h,c=W,ft='msyhbd.ttc',slant=.13,heavy=0,edge=.08,shade=None,scale=2):
 # crop, italic shear and hand stacked outlines
 f=ImageFont.truetype('C:/Windows/Fonts/'+ft,round(h*scale))
 st=round(h*scale*heavy)
 x,y,x1,y1=f.getbbox(t,stroke_width=st)
 r=round(h*scale*edge);margin=r*3+5
 w=x1-x+margin*2;v=y1-y+margin*2+r
 img=Image.new('RGBA',(w,v))
 g=ImageDraw.Draw(img)
 def draw(offset,stroke,color):
  g.text((margin-x,margin-y+offset),t,col(color),font=f,stroke_width=stroke,stroke_fill=col(color))
 if r:
  draw(r,r+st+2,ink);draw(0,r+st+2,ink)
  if shade:draw(r//2,st,'bf2a29')
 if shade:
  mask=Image.new('L',(w,v));gg=ImageDraw.Draw(mask)
  gg.text((margin-x,margin-y),t,255,font=f,stroke_width=st,stroke_fill=255)

  ramp=np.interp(np.arange(v),[margin,v*.51,v-margin],[0,.18,1])[:,None,None]
  a=Image.fromarray((np.array(col(c))+(np.array(col(shade))-np.array(col(c)))*ramp).astype('uint8')).resize((w,v))
  img.paste(a,(0,0),mask)
 else:draw(0,st,c)
 img=img.transform((w+round(v*slant),v),Image.Transform.AFFINE,(1,slant,-v*slant,0,1,0),Image.Resampling.BICUBIC)
 img=img.crop(img.getbbox())
 w,v=[j/scale for j in img.size]
 assets[key]=(img,(-w/2,-v/2,w,v))
def fx():
 begin('square',-.5,-.5,1,1,8);rect(-1,-1,1,1,W,None);end()
 begin('circle',-1,-1,2,2,100);ell(0,0,1,1,W,None);end()
 begin('ring',-1,-1,2,2,160);ell(0,0,1,1,None,W,.048);end()
 begin('shine',-1,-1,2,2,100);star(0,0,1,4,W,None,1,.21);end()
 begin('spark',-1,-1,2,2,48);star(0,0,1,4,W,None,1,.55);end()
 begin('glow',-1,-1,2,2,131)
 a=np.linspace(-1,1,262)
 m=np.clip(1-np.sqrt(a**2+a[:,None]**2),0,1)**2.35
 im.paste((255,255,255,255),(0,0,im.width,im.height));im.putalpha(Image.fromarray((m*255).astype('uint8')));end()
 begin('shade',-1,-1,2,2,100)
 a=np.linspace(-1,1,200)
 im.paste((255,255,255,255),(0,0,im.width,im.height));im.putalpha(Image.fromarray((np.clip((1-a*a-a[:,None]**2)*2,0,1)**.5*255).astype('uint8')));end()
 for k in range(3):
  begin('burst'+str(k),-1,-1,2,2,150)
  poly([(cos(i*pi/16)*r,sin(i*pi/16)*r) for i in range(32) for r in [R.uniform(.63,1) if i%2 else R.uniform(.21,.48)]],W,None);end()
 begin('flame',-126,-26,156,52)
 P('22,0 Q 8,-35 -38,-15 -25,-10 -93,-12 -75,-2 -125,3 -46,10 -65,15 Q 5,30 22,0','ee212d',None)
 P('20,0 Q 5,-25 -18,-15 -11,-9 -64,-7 -41,-3 -88,3 -30,5 -40,12 Q 5,20 20,0','ff9d15',None)
 P('-54,0 -5,-5 4,-12 21,0 3,13 -3,7','fffdb9',None)
 star(2,0,12,4,W,None,2,.65);end()
 begin('chip',-15,-11,35,27)
 P('-11,-7 2,-9 14,-2 4,11 -8,8','dc9042','642e39',2)
 P('-8,-6 0,-7 11,-2 3,1','ffc958',None);end()
 begin('petal',-24,-18,48,36)
 P('-22,3 Q -6,-18 23,-6 Q 18,10 -22,3',W,None);end()
 begin('bad',-64,-64,128,128,3)
 P('-44,18 Q -72,-40 -9,-53 Q 58,-59 53,5 38,23 31,26 26,45 -27,45 -28,28',ivory,ink,6)
 for s in [-1,1]:ell(s*22,0,15,18,ink,None);line([(s*9,35),(s*9,50)],ink,5)
 star(0,19,8,3,ink,None,2,.65);end()
 begin('slash',-500,-108,1000,216,1.5)
 P('-490,42 -389,-72 -271,-69 -287,-103 493,-82 427,-25 493,-18 388,79 -123,92 -102,69 -498,91 -434,42',W,None);end()
 begin('rays',-1100,-1100,2200,2200,1)
 for j in range(104):
  a=R.random()*6.283;b=R.uniform(.009,.065);v=R.uniform(.22,.67)
  poly([(1100*r*cos(t),1100*r*sin(t)) for t,r in [(a,v),(a+b,1),(a,1)]],W,None)
 end()
 begin('dots',-800,-450,1600,900,1)
 for y in range(-450,451,14):
  for x in range(-800,800,14):
   r=min(6,(x*x+y*y)/120000)
   ell(x+y%28*.5,y,r,r,W,None)
 end()
 begin('bolt',-24,-32,48,64)
 P('1,-28 19,-28 5,-6 20,-6 -10,31 -4,6 -21,6','fff462',ink,2.8);end()
 for k in range(10):lettering(str(k),str(k),50,W,'impact.ttf',.13,.006,.053)
 for key,t,h,c,s in [('title','怒放前线',163,'fffccd','ffad14'),('surge','雷霆连锁',112,'ecffff','27edf3'),('wall','重拳反击',112,'fffcbb','ff983b'),('boss','重低音暴君',105,'fff3bc','ff434a'),('final','全线怒放',122,'fffbd4','ff9727'),('win','守住了！',143,'fffbc8','ffd325'),('wave','尸潮来袭',109,'fff9d9','ff5154')]:
  lettering(key,t,h,c,'msyhbd.ttc',.21,.024,.073,s,3)
 for key,t in [('en','B L O O M    R I O T'),('warn','!   W A R N I N G   !'),('com','C O M B O'),('round0','WAVE   01'),('round1','WAVE   02'),('round2','WAVE   03'),('round3','B O S S'),('round4','F I N A L'),('done','S T A G E    C L E A R'),('amp','B A S S    B R E A K E R'),('th','C H A I N    V O L T'),('slam','S P I K E    C R A S H'),('all','O V E R D R I V E')]:
  lettering(key,t,47,'fffada','impact.ttf',.15,.005,.083)
 for key,t in [('pow','BAM!'),('zap','ZAP!'),('hit','K.O.!')]:lettering(key,t,99,'fffec8','impact.ttf',.23,.013,.084,'ffb413')
def build():
 plants();undead();mech();garden();fx()
 # mipmapped premultiplied sprite atlas
 A=Image.new('RGBA',(8192,8192));data={};x=y=h=0
 for n,(m,(a,b,c,e)) in sorted(assets.items(),key=lambda i:-i[1][0].height):
  if x+m.width+12>8192:y+=h;h=x=0
  h=max(h,m.height+12)
  assert y+h<=8192,(y,h,n)
  data[n]=(a,b,c,e,(x+6)/8192,(y+6)/8192,m.width/8192,m.height/8192)
  A.paste(Image.frombytes('RGBA',m.size,m.convert('RGBa').tobytes()),(x+6,y+6));x+=m.width+12
 print('Sprites',len(data),'atlas rows',y+h)
 with open('atlas.bin','wb') as f:pickle.dump(data,f);f.write(A.tobytes())
if __name__=='__main__':build()

