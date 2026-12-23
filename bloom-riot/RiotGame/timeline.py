from math import *
import random
def sat(x):return max(0.,min(1.,x))
def sm(x,lo=0,hi=1):
 q=sat((x-lo)/(hi-lo));return q*q*(3-2*q)
def ease(x,a=0,b=1):return 1-(1-sat((x-a)/(b-a)))**3
def lerp(x,y,k):return x+(y-x)*k
def env(x,lo,hi,w=.5):return sm(x,lo,lo+w)*sm(x,hi,hi-w)
def pulse(b,start,rate=5):return exp(-rate*(b-start)) if start<=b<start+10 else 0.
def bump(x):return sin(pi*sat(x))
def row(i):return 351+115*i
def size(i):return .87+.048*i
def front(u):
 if u<64:return 1070
 if u<96:return 1040
 if u<136:return 849
 if u<160:return 1120
 if u<210:return 715
 return 908
randoms=random.Random(555)
enemies=[[] for _ in range(5)]
plants=[[] for _ in range(5)]
def plant(i,x,style,born,dead,idx):
 plants[i].append((x,style,born,dead,idx))
for i in range(5):
 j=[3,1,0,2,4][i]
 plant(i,448,0,24+j*1.23,194 if i==2 else 186+j,0)
 plant(i,274,1,70+j*.61,188+j,1)
 plant(i,615,0,79+j*1.6,184+j,2)
 plant(i,781,2,135+j*.51,182+j,3)
 for k,(x,n) in enumerate([(240,1),(401,0),(555,1),(711,0)]):
  plant(i,x,n,220+j*.78+k*.57,400,4+k)
plant(2,448,0,194,220,0)
def enemy(i,at,die,kind,x0,x1,seed):
 enemies[i].append((at,die,kind,x0,x1,seed))
idx=0
for i in range(5):
 j=[3,1,0,2,4][i]
 for d in range(4):
  die=37+j*1.5+d*5.3
  enemy(i,22+j+d*5.4,die,0,1670,1010+randoms.randrange(-74,126),idx);idx+=1
 for d in range(6):
  die=73+j*.72+d*3.9
  k=(d+i)%3
  enemy(i,die-16,die,k,1770,974+randoms.randrange(-52,124),idx);idx+=1
 for d in range(9):
  die=110+j*.75+d*3.1
  k=1 if d==0 else (i+d)%3
  enemy(i,die-17,die,k,1780,778+randoms.randrange(-40,150),idx);idx+=1
 for d in range(5):
  die=138+j*.66+d*3.68
  enemy(i,die-13,die,(d+i)%3,1800,919+randoms.randrange(-24,150),idx);idx+=1
 for d in range(4):
  die=181+j*.81+d*4
  enemy(i,die-14,die,(d+i)%3,1610,842+randoms.randrange(-50,155),idx);idx+=1
 for d in range(9):
  die=221+j*.51+d*4
  enemy(i,die-14 if d else 196,die,(d+i)%3,1690 if d else 1370,882+randoms.randrange(-27,100) if d else 672,idx);idx+=1
 enemies[i].sort(key=lambda v:v[1],reverse=True)
def ex(e,b):
 at,die,k,x0,x1,n=e
 t=sat((b-at)/(die-at))
 return lerp(x0,x1,t)+4*sin(5*b+n)+max(0,b-die)*93
def ey(e,b,i):
 return row(i)-(62+17*sin(b*4.4+e[5]) if e[2]==2 else 0)
def esc(e,i):return [.77,.88,.62][e[2]]*size(i)
def target(i,b):
 for e in reversed(enemies[i]):
  if e[0]<=b<e[1]+.04:return (ex(e,b)-30,ey(e,b,i)-esc(e,i)*119)
 if 166<b<269:return bossx(b)-120,470
 return (1740,row(i)-90)
def bossx(b):
 return 1380+565*(1-ease(b,157,166))-188*sm(b,175,190)+260*sm(b,247,269)+18*sin(b*1.24)
def bossy(b):return 476+14*cos(b*pi*.5)
def flashbeats(b):
 return sum(pulse(b,a,6) for a in [0,6,12,15.5,16,24,32,48,64,72,80,96,104,112,128,136,144,156,160,164,168,176,180,184,188,192,208,216,224,232,240,248,256,260,264,268,272,280])
def phase(b):
 if b<64:return 0
 if b<96:return 1
 if b<160:return 2
 if b<216:return 3
 return 4
def rate(k,b):
 if k==1:return 2 if b<224 else 1.5
 if b<64:return 1.65
 if b<104:return 1.28
 if b<224:return 1.19
 return .86
def shooting(b):
 return (31<b<62 or 72<b<96 or 103<b<128 or 136<b<156 or 176<b<192 or 224<b<256 or 272<b<272)
def timing(b,i,m,k):
 r=rate(k,b); t=b-(i*.269+m*.414)
 return t%r
cuts=[0,3,6,9,12,15.5,16,24,27,32,40,44,48,56,60,64,72,80,84,88,96,104,112,116,120,124,128,136,140,148,152,156,160,164,168,176,180,184,188,192,196,200,204,208,212,216,224,232,236,240,248,252,256,260,264,268,272,276,280,288]

