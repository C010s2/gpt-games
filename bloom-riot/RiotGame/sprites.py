from art import *
import io,base64,json
from pathlib import Path
# Four new garden allies
def friends():
 begin('honey',-85,-94,170,172,3)
 for x,y in [(-51,-32),(35,-48),(-6,-56)]:leaf(0,-20,x,y,0)
 for x,y in [(-41,-32),(0,-56),(44,-31)]:
  ell(x,y,15,15,'f59b23',ink,3);ell(x-2,y-3,10,9,'fff167',None)
 P('-59,-1 Q -56,-39 -25,-34 -6,-48 26,-33 Q 65,-27 60,13 52,18 62,31 Q 33,56 0,48 Q -50,53 -68,30 -56,19','c27621',ink,4)
 P('-55,11 Q -54,-39 -25,-28 -4,-41 23,-30 Q 53,-26 56,11 L'.replace(' L','')+' 47,19 54,28 Q 15,48 -58,28','f9c329',None)
 ell(8,3,41,30,'fff179',None)
 for x in [-9,26]:
  ell(x,3,6.5,11,ink,None);ell(x+1,0,2,3,W,None)
 P('1,13 Q 8,23 16,13',0,ink,3)
 for x in (-25,41):ell(x,13,8,4,'fd9254',None)
 star(-31,-19,13,4,W);ell(-42,-10,4,4,W,None)
 ell(0,46,14,14,'ff8c23',ink,3);ell(-4,42,6,5,'ffff85',None)
 end()
 begin('snow',-80,-100,160,177,3)
 for i in range(8):
  a=i*pi/4
  leaf(0,-7,cos(a)*61,sin(a)*61,3)
 P('-50,-2 -24,-40 10,-75 41,-28 56,-6 34,34 2,48 -35,35','6662e6',ink,4)
 P('-43,-3 10,-69 51,-5 24,32 -19,31','9aefff',None)
 P('-43,-3 10,-69 0,-27 18,-11 -8,0 -3,31 -24,25','efffff',None)
 P('-10,-2 24,-20 49,-5 35,24 10,33','5987de',None)
 P('-26,4 -16,-14 20,-27 46,-14 47,-3 33,15 -1,22','2c2860',ink,2)
 for x in [-6,30]:
  ell(x,-2,6,11,'65faff',None);ell(x,-6,4,6,W,None)
 for a in [0,pi/3,2*pi/3]:
  line([(-32+19*cos(a),5+19*sin(a)),(-32-19*cos(a),5-19*sin(a))],W,5)
 star(10,-55,15,4,W)
 end()
 begin('bomb',-87,-95,174,175,3)
 P('-4,-30 Q 34,-78 52,-66',0,ink,7)
 star(53,-65,21,7,'fb8622',ink,2,.56);star(53,-65,10,4,'fffb70')
 for x,y in [(-28,-54),(14,-52),(-42,-28)]:leaf(0,-18,x,y,0)
 ell(0,5,61,55,'a91a56',ink,5);ell(-4,-5,53,42,'fa3864',None)
 P('-27,-15 -51,-29 -46,-14 -12,1 0,0','ff91b0',None)
 for x in [-32,25]:
  line([(x,-9),(x+19,9)],ink,8);line([(x+19,-9),(x,9)],ink,8)
 P('-10,19 -2,16 6,22 15,17 21,21',0,ink,4)
 for i in [-1,1]:
  leaf(i*36,38,i*29,-25,0)
 star(-28,-28,13,4,'ffe6a1')
 end()
 begin('meteor',-88,-96,176,180,3)
 for i in range(9):
  a=i*pi*2/9
  leaf(0,-4,cos(a)*67,sin(a)*66,3)
 ell(0,0,55,50,'65339a',ink,4);ell(5,-7,46,39,'db78ff',None)
 P('-36,2 Q -28,-27 -6,-10 Q 27,-32 46,-14 48,7 Q 30,32 -6,26 Q -37,23 -36,2','241d50',ink,3)
 for x in [-10,28]:star(x,4,13,4,'ffe24c',None,2,.47);star(x,4,6,4,W)
 star(-3,-45,32,5,'ffa722',ink,4,.56)
 star(-3,-47,22,5,'ffff96',None,4,.57)
 end()
 begin('wizard',-88,-122,186,145,3)
 P('-67,-16 -34,-39 -4,-101 59,-112 33,-84 61,-37 89,-22 Q 52,-10 -21,-7','502877',ink,5)
 P('-32,-42 1,-96 49,-108 19,-85 36,-49','a340c9',None)
 P('-42,-36 52,-51 58,-34 -47,-22','e68428',ink,3)
 star(0,-38,18,5,'ffeb4f',ink,3)
 end()
 begin('crown2',-82,-88,168,116,3)
 P('-58,-8 -69,-66 -26,-40 -2,-80 29,-40 69,-69 56,-11','e97d23',ink,5)
 P('-51,-18 -60,-53 -25,-28 -2,-65 29,-32 61,-57 49,-20','ffda35',None)
 star(-2,-33,18,4,'ff4761',ink,3,.64)
 for x in [-43,40]:ell(x,-26,7,7,'41faff',ink,2)
 end()
def generate():
 plants();undead();mech();garden();fx();friends()
 out={}
 for name,(img,box) in assets.items():
  if name not in 'base0 base1 base2 arm0 arm1 lily0 lily1 lily2 petals nut crown volt bat shield hull speaker claw wheel sky hedge front ground glow burst0 flame bad dots bolt title en rays slash honey snow bomb meteor wizard crown2'.split() and not name.startswith(('skull','trouser','jacket','fist')):continue
  f=io.BytesIO()
  if name in ('sky','ground','front','hedge'):
   img=img.resize((round(box[2]*1.25),round(box[3]*1.25)),Image.Resampling.LANCZOS)
  elif name not in ('petals','title','lily0','lily1','lily2','en'):
   img.thumbnail((790,790),Image.Resampling.LANCZOS)
  img.save(f,'WEBP',quality=93,method=4)
  out[name]=[*box,base64.b64encode(f.getvalue()).decode()]
 Path('atlas.json').write_text(json.dumps(out))
if __name__=='__main__':generate()
