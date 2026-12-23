"""BLOOM RIOT - 144 bpm, D minor. All instruments and foley are synthesized."""
from pathlib import Path
import os,math
os.chdir(Path(__file__).resolve().parent)
import numpy as np
from scipy import signal,ndimage
from scipy.io.wavfile import write
from functools import lru_cache
from timeline import enemies,cuts
R=np.random.default_rng(338)
sr=48000;B=60/144;unit=20000
N=unit*288
def track():return np.zeros((2,N),np.float32)
drums=track();low=track();guit=track();harm=track();main=track();fx=track()
def filt(x,fr,btype='low',o=2):
 return signal.sosfilt(signal.butter(o,fr,btype,fs=sr,output='sos'),x).astype(np.float32)
def axis(d):return np.arange(round(d*sr),dtype=np.float64)/sr
def white(t):return R.normal(size=t.size)
def snd(b,y,a,x,pan=0):
 i=round(b*unit)
 if i>=N or i+len(y)<=0:return
 p=max(i,0);r=min(N,i+len(y));v=y[p-i:r-i]*a
 x[0,p:r]+=v*math.sqrt(1-pan)
 x[1,p:r]+=v*math.sqrt(1+pan)
def env(t,at,rel,dur=None):
 if dur==None:dur=t[-1]-rel
 return np.minimum(1,t/at)*np.minimum(1,np.maximum(0,(dur+rel-t)/rel))**1.7
def hz(n):return 440*2**((n-69)/12)
def osc(t):return np.sin(2*np.pi*t)
def phase(f):return np.cumsum(f)/sr
def decay(t,d):return np.exp(-t/d)
def saw(t):return (t%1)*2-1
def flat(y):return y/(np.max(abs(y))+1e-8)
def noise(t,a,b):return filt(white(t),[a,b],'band')
t=axis(.43)
ko=osc(46*t+1.64*(1-decay(t,.022))+1.1*(1-decay(t,.004))+.27*(1-decay(t,.00034)))
kick=flat(np.tanh(1.85*ko*decay(t,.101)+.39*white(t)*decay(t,.006))*env(t,.00012,.19))
t=axis(.4)
snare=flat(np.tanh(1.22*osc(t*188+.81*(1-decay(t,.015)))*decay(t,.064)+
 .57*osc(t*335+.33*(1-decay(t,.011)))*decay(t,.047)+
 1.48*noise(t,850,11200)*(.87*decay(t,.098)+.48*decay(t,.023)))*env(t,.0002,.153))
clap=flat(filt(white(t),[990,7500],'band')*(decay(t,.077)+sum((t>i)*np.exp(-np.maximum(t-i,0)/.009) for i in [.011,.019,.03]))*env(t,.001,.13))
def metal(t):
 return sum(np.sign(osc(t*f)) for f in [2737,3590,4769,6329,7346,8876])*.16+white(t)
def cymbal(d,p):
 t=axis(d)
 return flat(filt(metal(t),p,'high',3)*(.4+decay(t,.024))*decay(t,d*.41)*env(t,.00045,d*.47))
hat=cymbal(.104,8040);opened=cymbal(.34,6390)
t=axis(2.74)
crash=flat((noise(t,4200,15400)*1.53+.54*noise(t,2100,5500)+filt(metal(t),7800,'high'))*decay(t,.88)*env(t,.003,.8))
def kicks(b,v=1):snd(b,kick,v*.56,drums);kc.append((b,v))
def snaps(b,v=1):
 snd(b,snare,.49*v,drums)
 snd(b+.011,clap,.46*v,drums,-.36)
 snd(b+.024,clap,.41*v,drums,.48)
def bright(b,v=1):
 snd(b,crash,.41*v,drums,-.56)
 snd(b+.03,crash,.29*v,drums,.63)
def tom(b,n,v):
 t=axis(.48)
 f=hz(n)
 snd(b,flat(np.tanh(osc(t*f+.57*env(t,.017,.05))*1.3*decay(t,.14)+.22*white(t)*decay(t,.024))*env(t,.00038,.18)),v*.50,drums,(n-47)*.052)
kc=[]
# orchestration library
@lru_cache(512)
def bass(note,length,shape):
 d=B*length;t=axis(d+.041);p=t*hz(note)+.096*(1-decay(t,.018))
 if shape==2:
  # FM sub hits and harmonics
  y=.77*osc(p+.23*osc(p*2)*(.52+.47*osc(t*4.8)))+.47*osc(p)
  y=np.tanh(y*1.5)
 else:
  y=.74*osc(p)+.38*np.tanh(1.84*osc(2*p)+.54*osc(3*p))
  y+=.32*filt(saw(2*p+.38)+saw(p*2.01+.476),485)
 return flat(y*env(t,.006,.04)*(.87+.13*decay(t,.23)))
@lru_cache(424)
def axe(note,length,side):
 # slightly mismatched double track into a nonlinear amp, then a cabinet filter
 d=B*length;t=axis(d+.047)
 hz0=hz(note)*(1+.0019*side)
 p=hz0*t+.14*(1-decay(t,.033))+.007*osc(5*t)
 v=0.
 for n in [1,1.498+side*.0014,2.001]:
  z=p*n
  q=saw(z)+.44*saw(z*2+.1)+.34*osc(z)
  v=v+q*(1 if n==1 else .66)
 pick=filt(white(t),2340)*decay(t,.026)
 v=np.tanh(filt(v,115,'high')*(2.1+1.7*decay(t,.13))+pick*1.9)
 v=filt(v,3900 if d>.153 else 2750,'low',4)
 v=filt(v,136,'high')+.65*filt(v,[1010,2050],'band',1)
 return flat(v*env(t,.0024,.041)*(.59+.48*decay(t,.22)))
@lru_cache(512)
def key(note,length,voice,side=0):
 d=length*B
 rel={'pad':.45,'hook':.097,'bell':.66,'pluck':.122,'brass':.192,'arp':.157}[voice]
 t=axis(d+rel)
 f=hz(note)*(1+.0018*side)
 p=f*t
 if voice=='hook':
  p+=phase(f*(.0041*osc(t*5.68)*np.clip(t*6-.33,0,1)+.022*decay(t,.019)))
  y=.54*osc(p)+.76*np.tanh(osc(p)*2.5)+.46*saw(p+.16)
  y+=sum(.36*saw(p*det+.1*i) for i,det in enumerate([.988,1.006,.996,1.014]))
  y=filt(y,4370)+.16*osc(p*2)
  y=np.tanh(y*.88)*env(t,.006,rel)*(.73+.27*decay(t,.143))
 elif voice=='pad':
  y=sum(saw(p*j+R.random()) for j in [.988,.997,1.001,1.006,1.017])
  y=(filt(y,2000)+.4*osc(p))*env(t,.087,rel)
 elif voice=='brass':
  y=sum(.46*saw(p*i+.2) for i in [1,.991,1.006,2.004,.503])
  y=np.tanh(filt(y,1430)*1.38)*env(t,.031,rel)*(.4+.6*decay(t,.35))
 elif voice=='bell':
  y=(osc(p+.27*decay(t,.156)*osc(2.003*p))+.35*osc(p*3.004)*decay(t,.27)+.26*osc(p*.998))*env(t,.002,rel)*decay(t,.43)
 elif voice=='arp':
  y=(.37*filt(saw(p)+saw(1.01*p+.21),3710)+.73*osc(p)+.21*osc(p*2))*env(t,.004,rel)*decay(t,.107)
 else:
  y=(osc(p)+.41*osc(2.002*p)+.33*osc(3.002*p)*decay(t,.053)+.21*filt(saw(p),2910))*env(t,.003,rel)*decay(t,.17)
 return flat(y).astype(np.float32)
def gtr(b,root,d,v):
 for s in [-1,1]:snd(b+.009*s,axe(root,d,s),v*.221,guit,s*.77)
def pad(b,ns,d,v,voice='pad'):
 for i,n in enumerate(ns):
  for s in [-1,1]:
   snd(b+s*.012+i*.008,key(n,d,voice,s),v*(.092 if voice=='pad' else .103),harm,s*.76)
def lead(b,n,d,v=1,pan=.11,voice='hook'):
 snd(b,key(n,d,voice),.246*v,main,pan)
 if voice=='hook':
  snd(b+.018,key(n,d,voice,-1),.081*v,main,-.62)
  snd(b+.015,key(n,d,voice,1),.073*v,main,.65)
# Scale voicings
ch={'D':(26,[53,57,62,65]),'B':(22,[53,58,62,65]),'F':(29,[53,57,60,65]),
 'C':(24,[52,55,60,64]),'A':(21,[52,57,61,64]),'G':(31,[55,58,62,67]),'E':(27,[51,55,58,63])}
sequence=['DDBA','DBCA','DBFC','DBCA','DB','DBFC','DB','DBFC','DB','GBCA','DD','DEDA','DB','GB','DBFC','GBCA','DBC','A','DBFC','GBCA','BGCA','DBFC','DB','DA','DD']
# Explicit harmonic rhythm, one symbol per bar
progress='DDDA'+'DBCA'+'DBFCDBCA'+'DB'+'DBFCDB'+'GA'+'DBFCDB'+'DB'+'GBCA'+'DA'+'DEDA'+'DEDA'+'DBGA'+'GBCA'+'DBFCDBCA'+'GBA'+'D'+'DBCD'
assert len(progress)==72,len(progress)
power={4,5,8,12,16,18,20,24,26,30,32,34,36,39,40,42,44,46,52,54,56,60,64,66,67,68,70}
for bar in range(72):
 b=bar*4;root,notes=ch[progress[bar]]
 mode=('opening' if bar<4 else 'start' if bar<8 else 'race' if bar<16 else 'tech' if bar<24 else 'lift' if bar<26 else 'metal' if bar<39 else 'mech' if bar<48 else 'break' if bar<52 else 'lift' if bar<56 else 'peak' if bar<67 else 'crash' if bar==67 else 'win')
 # kick drum patterns, fills and backbeats
 if bar in power:bright(b,.89 if bar!=52 else .56)
 if mode in ('opening','mech'):
  for j in ([0,1.5,3] if bar in [0,1,39] else [0,.75,1.5,2.75,3.5]):
   if bar==3 and j>0:continue
   kicks(b+j,1.04)
   if j in [0,1.5,3]:tom(b+j,40,.73)
  if bar>0 and bar!=3:snaps(b+2,1.17)
  if mode=='mech':
   for j in range(16):snd(b+j/4,opened if j%6==2 else hat,.11+(.065 if j%2==0 else .011),drums,.46)
 elif mode in ('start','race','tech','metal','peak','win'):
  if bar==71:arr=[0]
  elif mode=='metal':arr=([0,.5,1.5,2,2.25,2.75,3.5] if bar%2==0 else [0,.75,1.5,2,2.5,3.25,3.5])
  elif mode=='tech':arr=[0,.75,1.5,2.5,3.5]
  else:arr=[0,1,2,3]+([2.75] if bar%4==3 else [])
  for x in arr:kicks(b+x,1 if x%1==0 else .8)
  if bar!=71:
   for j in (1,3):snaps(b+j,1 if bar>=8 else .82)
   for j in range(8 if bar<8 or mode=='win' else 16):
    step=.5 if bar<8 or mode=='win' else .25
    h=j*step
    snd(b+h+.009,opened if h%1==.5 else hat,.24 if h%1==.5 else .161 if h%1==0 else .096,drums,.31 if j%2 else -.36)
   if mode=='peak':snd(b+2,crash,.195,drums,.75)
 elif mode=='lift':
  for j in (0,1,2,3):
   if bar not in (25,55) or j==0:kicks(b+j,.83)
  for j in range(8 if bar in [24,52,53] else 16 if bar==54 else 32):
   d=(.5 if bar in [24,52,53] else .25 if bar==54 else .125)
   if d==.125 and j*d>=3.5:continue
   snd(b+j*d,snare,.16+.21*j*d/4,drums,.12*math.cos(j*1.31))
 elif mode=='crash':kicks(b)
 if bar in [7,11,15,17,23,29,31,35,38,43,47,59,63,65,66]:
  for j,n in enumerate([56,53,51,47,44,40]):
   tom(b+2.5+j*.25,n,.55+j*.061)
  snaps(b+3.5,.74);snaps(b+3.75,.81)
 # harmony, rhythm guitars and bass
 if mode!='break':
  v=.7 if mode in ('lift','start','mech') else 1
  if mode not in ('mech','opening','crash'):
   pad(b,notes,3.79,1.03*v)
  if mode in ('opening','mech','crash'):
   pattern=([0,1.5,3] if bar in [0,1] else [0,1.5,2.75] if bar not in [3,67] else [0])
   for j in pattern:
    mult=1.3 if j==0 else .76
    snd(b+j,bass(root,.98,2),.41*mult,low)
    gtr(b+j,root+12,.91,mult*1.18)
    pad(b+j,[o-12 for o in notes[:3]],.77,1.12*mult,'brass')
  else:
   if bar==71:
    snd(b,bass(26,2.51,0),.44,low);gtr(b,38,2.21,.95)
   else:
    for j in range(8):
     n=root+(12 if j in [3,6] and mode in ('tech','race','peak') else 0)
     snd(b+.5*j,bass(n,.48,1),.395 if j%2 else .338,low)
   if mode in ('race','metal','peak','start','win') and bar<71:
    rhythm=[(0,.68),(.75,.23),(1,.44),(1.5,.44),(2,.71),(2.75,.21),(3,.46),(3.5,.37)] if mode=='metal' else [(0,1.4),(1.5,.45),(2,1.18),(3.5,.42)]
    if bar%4==3:rhythm=[(0,.72),(.75,.58),(1.5,1.33),(3,.31),(3.5,.33)]
    for j,d in rhythm:gtr(b+j,root+12,d,(1.24 if mode=='metal' else .83 if mode=='peak' else .69)*v)
   if mode in ('tech','metal','peak','lift','race','start') and bar not in (25,55):
    for j in range(16):
     n=notes[[0,1,2,3,1,2,3,2][j%8]]+12
     snd(b+j*.25,key(n,.22,'arp'),.118 if j%4==0 else .082,harm,.51*math.sin(j*1.24))
   if mode=='peak':
    for j in (0,1.5,3):pad(b+j,notes[:3],.47,.61,'brass')
 else:
  pad(b,notes,3.8,.49)
  for j,n in enumerate(notes):lead(b+[0,.75,1.5,2.5][j],n+12,.77,.67,.1,'bell')
print('Rhythm and harmony',flush=True)

# Numbers are MIDI note and duration in sixteenth notes. A four-bar call and answer.
theme=[
 [(74,3),(69,1),(69,2),(72,2),(74,3),(77,3),(76,2)],
 [(74,4),(70,2),(69,2),(65,3),(69,1),(70,2),(72,2)],
 [(69,3),(72,1),(77,4),(81,3),(79,1),(77,2),(76,2)],
 [(76,4),(72,2),(67,2),(79,3),(77,1),(76,2),(72,2)],
 [(74,2),(69,2),(74,3),(76,1),(77,2),(76,1),(74,1),(81,4)],
 [(82,4),(81,2),(77,2),(74,3),(70,1),(74,2),(77,2)],
 [(79,3),(76,1),(72,4),(76,2),(79,2),(84,2),(81,2)],
 [(81,3),(76,1),(73,2),(69,2),(73,3),(76,1),(81,3),(0,1)]]
bridge=[
 [(67,3),(70,1),(74,4),(79,3),(77,1),(74,2),(70,2)],
 [(70,3),(74,1),(77,2),(81,2),(82,4),(81,2),(77,2)],
 [(79,3),(76,1),(72,2),(76,2),(79,4),(81,2),(79,2)],
 [(76,3),(73,1),(69,2),(73,2),(76,2),(81,2),(85,2),(81,2)]]
def play(start,seq,v=1,voice='hook',dual=False):
 for bar,row in enumerate(seq):
  i=0
  for n,q in row:
   pos=(start+bar)*4+i*.25
   if n:
    lead(pos,n,q*.25*.91,v,.045,voice)
    if dual:
     lead(pos,n-12,q*.24,.37*v,-.37,'hook')
     if q>=3:lead(pos,n+12,q*.23,.29*v,.44,'bell')
   i+=q
  assert i==16,i
play(4,[theme[j] for j in [0,1,6,7]],.87,'pluck')
play(8,theme,.84)
play(16,theme[:2],.88,'bell')
play(18,theme[:6],.81,'pluck')
play(24,[bridge[0],bridge[3]],.82)
play(26,theme[:6],.89)
play(32,theme[4:6],.73,'pluck')
play(34,bridge,.86,'hook',True)
play(38,[theme[4],theme[7]],.84)
play(48,[theme[0],theme[1],bridge[0],bridge[3]],.48,'bell')
play(52,bridge,.78,'pluck')
play(56,theme,.94,'hook',True)
play(64,[bridge[0],bridge[1],bridge[3]],.97,'hook',True)
play(68,[theme[0],theme[1],theme[6]],.85)
for n in [62,69,74,77,81,86]:
 lead(284+(n-62)*.02,n,1.35,.61,.06,'bell')
pad(284,[50,57,62,65],2.64,.93,'brass')
# Cinematic sound cues
def thud(b,v=1):
 t=axis(1.66)
 y=osc(t*41+3.76*(1-decay(t,.043)))*decay(t,.45)+.71*noise(t,48,246)*decay(t,.62)+.4*noise(t,720,4500)*decay(t,.108)
 snd(b,flat(np.tanh(y)*env(t,.001,.626)),v*.67,fx)
def sweep(b,lenb,v,sign=1):
 t=axis(lenb*B);q=t/(lenb*B)
 for side in [-1,1]:
  z=q if sign>0 else 1-q
  y=noise(t,285,8690)*.61+noise(t,230,1520)+osc(phase(175*2**(z*2+side*.013)))*.22
  snd(b,flat(y*z**1.71*env(t,.034,.033)),v*.46,fx,side*.73)
def whizz(b,d,v,pan=0):
 t=axis(d*B);q=t/(d*B)
 y=noise(t,312,5000)+osc(phase(860*decay(t,d*.13)+148))*.72
 snd(b,flat(y*np.sin(q*np.pi)**1.7),v*.4,fx,pan)
def siren(b,v):
 t=axis(1.37*B)
 z=phase(481+199*np.minimum(t*3.5,1))
 snd(b,flat((osc(z)+.29*osc(3*z))*env(t,.029,.15)),v*.18,fx,.22)
def rise(b,beats,v):
 t=axis(beats*B);q=t/(beats*B)
 for s in [-1,1]:
  p=phase((130+s*.8)*2**(3*q))
  y=(.69*saw(p)+.4*saw(p*2)+osc(p*1.01)+.5*noise(t,1100,5300))*q**1.6*env(t,.1,.067)
  snd(b,flat(y),v*.21,fx,.72*s)
def zap(b,v,pan=.11):
 t=axis(.25)
 z=phase(1540*decay(t,.053)+103+133*osc(t*29))
 y=np.tanh(saw(z)*1.66+noise(t,722,5900))*decay(t,.079)*env(t,.001,.087)
 snd(b,y,v*.147,fx,pan)
for b in cuts[1:-1]:
 if b not in (192,196,200,204,268):whizz(b-.6,.89,.24 if b%8!=0 else .49,R.uniform(-.45,.45))
for b in [0,3,6,12,15.5,16,24,32,64,72,96,104,128,132,136,156,160,164,168,172,176,178,180,182,184,186,188,190,192,208,216,220,224,232,240,248,256,260,264,268,280,284]:
 thud(b,.88 if b in [0,12,16,64,96,128,160,192,224,268] else .54)
for b,n in [(9,3),(13,3),(21,3),(29,3),(58,6),(69,3),(90,6),(100,4),(124,4),(133,3),(153,3),(165,3),(173,3),(206,10),(218,5.5),(251,5),(263,5),(277,3)]:
 sweep(b,n,.63 if n>3 else .47)
for b,n in [(8,4),(28,4),(60,4),(100,3.75),(155,5),(207,9),(216,7.6),(248,8),(260,8)]:
 rise(b,n,.74)
for b in [96,98,100]:siren(b,.74)
for b in [12,12.5,13,13.5,14,14.5]:
 whizz(b,.92,.63,(b-13.25)*.62)
for i,es in enumerate(enemies):
 for e in es:
  b=e[1];k=e[2]
  if 192<=b<224 or 64<=b<72 or 96<=b<104 or 128<=b<136:continue
  pan=.54-i*.127
  if k==2:zap(b-.17,.46,pan)
  else:
   t=axis(.129)
   y=(osc(169*t+.41*(1-decay(t,.01)))+.93*noise(t,530,5700))*decay(t,.034)*env(t,.0004,.022)
   snd(b,flat(y),.122,fx,pan)
for b in [64,66,68,69.5,72,74,76,78,85,86,89,111,114,118,121,124,137,142,145,152,157,161.4,165.5,178,182,186,190,222,224,226,230,233,240,244,247,249,251,253,256,260,264]:
 zap(b,1)
for b in [178,182,186,190,256,260,264]:
 t=axis(1.46*B)
 p=phase(91+162*decay(t,.12)+27*osc(t*8))
 snd(b,flat((np.tanh(osc(p)*2)+.62*noise(t,215,1600))*env(t,.004,.21)),.15,fx,.39)
for b in [192,194,196,198,200,202,204,206]:
 for d in [0,.36]:
  t=axis(.28)
  snd(b+d,osc((66-d*34)*t+.34*(1-decay(t,.019)))*decay(t,.081)*env(t,.013,.078),.54 if not d else .32,fx)
for b in (268,268.46,269.22):
 sweep(b,3.3,.72,-1);thud(b,.58)
# Controlled sidechain, tempo echo and two different early-reflection rooms
duck=np.ones(N,np.float32)
for b,v in kc:
 i=max(0,round(b*unit));l=min(N-i,15976)
 u=np.arange(l)/sr
 duck[i:i+l]=np.minimum(duck[i:i+l],1-.64*v*np.exp(-u/.085))
guit*=duck**.42;low*=duck;harm*=duck**.56;main*=duck**.27
def echo(x,t,amount):
 for i in range(1,4):
  j=round(t*unit*i)
  x[:,j:]+=x[::(-1 if i%2 else 1),:-j].copy()*(amount**i)*.86
echo(main,.75,.235)
echo(harm,.75,.117)
def space(x,length,mix):
 t=axis(length)
 for i in range(2):
  ir=filt(white(t),[350,8000],'band')*decay(t,length*.227)*env(t,.038,length*.25)
  ir[:698]=0
  ir/=np.sqrt(np.sum(ir*ir))
  x[i]+=signal.oaconvolve(x[i],ir)[:N]*mix
space(main,1.81,.217);space(harm,1.88,.20);space(drums,.69,.088);space(fx,1.8,.17)
for label,x in zip(['drums','bass','guitars','keys','lead','hits'],[drums,low,guit,harm,main,fx]):
 print(label,round(float(np.mean(x*x)**.5),4),round(float(np.abs(x).max()),3),flush=True)
out=drums*.95+low*.87+guit*1.32+harm*1.12+main*1.056+fx*0
out=filt(out,27,'high')
# lookahead limiter, soft clip, then fade to zero at the tail
peak=ndimage.maximum_filter1d(np.max(np.abs(out),axis=0),size=2781)
gain=1/np.maximum(1,peak*.79)
gain=signal.fftconvolve(gain,np.ones(736,np.float32)/736,mode='same')
out=np.tanh(out*gain*.965)*.89
out[:,-36500:]*=np.linspace(1,0,36500)
print('RMS',float(np.sqrt(np.mean(out**2))),flush=True)
write('music.wav',sr,np.round(out.T*32767).astype('<i2'))

