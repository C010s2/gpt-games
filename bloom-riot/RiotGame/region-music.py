"""Original map arrangements. Regeneration only: Python, NumPy and local FFmpeg."""
from pathlib import Path
import os, subprocess
from functools import lru_cache
import numpy as np
os.chdir(Path(__file__).resolve().parent)
rate=32000
pi=np.pi
# tempo, beats/bar, bass root, diatonic mode, chord progression, motif and reply
scores=[
 (125,4,36,[0,2,4,5,7,9,11],[0,4,5,3,0,2,3,4],
  [2,4,None,5,4,2,1,None,0,None,2,4,1,None,4,None],
  [7,None,6,4,5,None,4,2,3,2,1,None,0,None,None,1]),
 (112,4,33,[0,2,3,5,7,8,10],[0,0,5,4,0,2,3,4],
  [4,None,4,5,4,2,1,None,0,2,1,None,-1,None,0,None],
  [7,6,None,4,5,4,None,2,3,None,4,2,1,0,-1,None]),
 (158,4,38,[0,2,3,5,7,9,10],[0,5,2,6,0,3,5,6],
  [7,4,0,2,None,4,0,1,2,None,1,2,4,2,None,5],
  [9,None,7,6,7,4,2,4,6,None,5,4,None,3,4,None]),
 (96,3,35,[0,2,3,5,7,8,10],[0,5,2,6,3,0,1,4],
  [7,None,6,4,None,3,2,None,None,1,0,None],
  [4,5,None,7,None,6,4,None,2,3,4,None]),
 # The ruins. A Phrygian ostinato under long horns, half-time snare and rolling low toms.
 (108,4,34,[0,1,3,5,7,8,10],[0,1,0,5,3,1,5,0],
  [4,None,None,5,4,None,1,0,None,None,0,1,None,0,-1,None],
  [7,None,5,4,None,3,1,None,0,None,None,None,-1,0,None,None])
]
def render(index):
 bpm,beats,key,mode,roots,theme,reply=scores[index]
 rng=np.random.default_rng(3337+index)
 beat=60/bpm
 bars=48 if index==2 else 40
 n=round(rate*beat*beats*bars)
 mix=np.zeros((n,2),np.float32)
 def pitch(degree):
  return key+mode[degree%7]+12*(degree//7)
 @lru_cache(None)
 def sound(voice,note,length):
  freq=440*2**((note-69)/12)
  a=length*beat
  t=np.arange(round(rate*(a+.65)))/rate
  phase=2*pi*freq*t
  vib=.05*np.sin(2*pi*5.1*t)*np.minimum(1,t*3)
  noise=rng.normal(0,1,len(t))
  attack=.006;release=.12
  def tail(d):return np.exp(-t/d)
  def osc(v):return np.sin(v)
  if voice=='kick':
   wave=(osc(2*pi*(51*t+1.8*(1-tail(.023))+.32*(1-tail(.002))))+.18*noise*tail(.008))*tail(.115);attack=.0006
  elif voice=='snare':
   wave=(.61*np.diff(noise,prepend=0)*tail(.081)+osc(2*pi*(175*t+.48*(1-tail(.014))))*tail(.064));attack=.001
  elif voice=='hat':
   wave=np.diff(noise,prepend=0)*tail(.031);attack=.0005
  elif voice=='tom':
   wave=osc(phase+3.4*(1-tail(.03)))*tail(.18)+.14*noise*tail(.019)
  elif voice=='bass':
   wave=np.tanh(1.55*osc(phase)+.58*osc(2*phase)+.28*osc(3*phase)*tail(.09));release=.043
  elif voice=='bell':
   wave=(osc(phase+.82*osc(phase*2.01)*tail(.25))+.31*osc(2.003*phase)*tail(.69)+.16*osc(3.992*phase)*tail(.25))*tail(.68);release=.58
  elif voice=='wood':
   wave=(osc(phase)+.63*osc(phase*3.998)*tail(.065)+.36*osc(phase*2.012)*tail(.17))*tail(.19)
  elif voice=='horn':
   wave=sum(osc(phase*i+vib*i)*(.6/i**.79) for i in range(1,8));attack=.046
  elif voice=='reed':
   wave=(osc(phase+vib)+.25*osc(phase*3+vib*3)+.11*osc(phase*5+vib*5)+.036*noise)*(.8+.2*tail(.1));attack=.028
  elif voice=='spark':
   wave=osc(phase+vib+1.92*osc(phase*2)*tail(.13))+.25*osc(phase*1.005);release=.08
  elif voice=='strings':
   wave=sum((osc(phase*i*.997+vib)+osc(phase*i*1.003-vib))/(2*i**1.35) for i in range(1,6))
   attack=.18;release=.48
  else:
   wave=sum(osc(phase*h+.018*h*osc(23*t))*(tail(.75/h**.72)/h**.8) for h in range(1,8))
   wave+=.12*noise*tail(.012);attack=.003;release=.19
  env=np.minimum(1,t/attack)*np.maximum(0,1-np.maximum(0,t-a)/release)**2
  return np.asarray(env*wave,np.float32)
 def put(b,voice,note,length,vol,pan=0):
  start=round(b*rate*beat)%n
  mono=sound(voice,note,length)
  v=mono[:,None]*np.asarray([1-pan,1+pan],np.float32)**.5*vol
  sz=min(n-start,len(v))
  mix[start:start+sz]+=v[:sz]
  if len(v)>sz:mix[:len(v)-sz]+=v[sz:]
 for bar in range(bars):
  block=bar//8
  b=bar*beats
  root=roots[bar%8]
  if block==2:root=roots[(bar+2)%8]
  bass=pitch(root)
  if bass>43:bass-=12
  for j,d in enumerate([0,2,4,8]):
   put(b,'strings',pitch(root+d)+12,beats-.2,[.071,.1,.08,.112,.142][index],[-.6,.43,.58,-.37][j])
  if index==0:
   bassline=[0,1.5,2.5,3.5];kicks=[0,1.5,2];snares=[1,3]
   arp=[0,2,4,7,4,2,4,2]
  elif index==1:
   bassline=[0,1.5,2.75];kicks=[0,1.5,2.75];snares=[1,3]
   arp=[0,4,2,7,4,2,0,4]
   for off in [.75,2.25,3.5]:put(b+off,'tom',45+bar%3*3,.4,.24,.41)
  elif index==2:
   bassline=[0,.5,1,1.75,2,2.5,3,3.5];kicks=[0,.75,2.5,3.25];snares=[1,3]
   arp=[0,7,2,7,4,7,2,7]
  elif index==4:
   bassline=[0,.75,1.5,2.5,3];kicks=[0,1.5,2.75];snares=[2]
   arp=[0,7,1,7,4,7,1,0]
   for off in [.5,2.5,3.25,3.5]:put(b+off,'tom',36+bar%4*2,.55,.28,-.31)
  else:
   bassline=[0,2];kicks=[0];snares=[2]
   arp=[0,4,2,7,4,2]
  for j,off in enumerate(bassline):
   put(b+off,'bass',bass+(7 if j%4==3 else 0),.35 if index==2 else .8,.23 if index!=3 else .16)
  for j,degree in enumerate(arp):
   offset=j/2+(.07 if j%2 and index==0 else 0)
   put(b+offset,['wood','lute','spark','bell','bell'][index],pitch(root+degree)+12,.41,.148 if index!=3 else .094,.46*(-1)**j)
   if index==2 and block in (1,3,5):put(b+offset+.25,'spark',pitch(root+degree)+24,.19,.068,-.5)
  if block!=2 or bar%8>=4:
   for off in kicks:put(b+off,'kick',0,.54,.68 if index!=3 else .44)
   for off in snares:put(b+off,'snare',0,.5,.3 if index!=3 else .12)
   for j in range(beats*2):
    put(b+j*.5,'hat',0,.13,(.053 if j%2 else .032)*(.5 if index==3 else 1),-.36)
  if bar%8==7:
   for j in range(4):put(b+beats-1+j*.25,'tom',52-j*3,.3,.28,.42-j*.25)
  melody=theme if bar%4<2 else reply
  for j in range(beats*2):
   k=(bar%2)*beats*2+j
   degree=melody[k]
   if degree is None:continue
   if block==2 and j%2:continue
   if block in (1,3) and bar%8 in (4,5,6):degree+=2
   note=pitch(degree)+24
   length=.83 if k+1<len(melody) and melody[k+1] is None else .41
   v=['reed','horn','spark','bell','horn'][index]
   if block==2:v=['wood','lute','horn','strings','strings'][index]
   when=b+j*.5+(.065 if j%2 and index==0 else 0)
   put(when,v,note,length,.219,-.065)
   if block>=3:put(when,'reed' if index!=2 else 'horn',note-12,length,.094,.29)
   put(when+.75,v,note,length,.048,.6)
 for delay,gain in [(.043,.09),(.083,.07),(.163,.045),(.233,.035)]:
  mix+=np.roll(mix[:,::-1],round(delay*rate),axis=0)*gain
 mix=.94*np.tanh(mix*(.25/np.sqrt(np.mean(mix**2))))
 path='region'+str(index)+'.mp3'
 subprocess.run([os.environ.get('FFMPEG','ffmpeg'),'-v','error','-y','-f','f32le','-ar',str(rate),'-ac','2','-i','pipe:0','-c:a','libmp3lame','-b:a','112k',path],input=mix.astype('<f4').tobytes(),check=True)
 print(path,round(n/rate,2),'seconds',flush=True)
if __name__=='__main__':
 for i in range(5):render(i)
