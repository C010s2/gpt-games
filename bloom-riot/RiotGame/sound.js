// Instrument, note in semitones above A2, rhythmic pattern. One score per cast member.
// Each instrument uses a different oscillator/noise/excitation model, not recorded samples.
const parseScore=s=>s.trim().split(/\s+/).map(a=>{let [tone,key,beat]=a.split('/');return [tone,+key,+beat]})
const bloomScore=parseScore(`
ember/23/0 wood/8/2 honey/27/1 arc/28/4 ice/30/6 blast/1/2 star/26/5
reed/24/0 wing/33/7 slug/13/8 clang/19/2 rope/9/0 reed/22/3 pluck/26/9 glass/28/7 thud/2/2 sonar/27/8
ember/19/4 hiss/28/1 wave/21/1 arc/19/3 ice/24/7 glass/33/2 acid/16/4 steam/15/3 wing/29/4 ember/8/2
reverse/25/5 warp/21/9 clock/29/2 magnet/16/5 chime/32/8 wood/12/7 warp/23/7 void/9/4 hush/22/8 echo/30/9
thorn/15/3 drop/20/1 jaw/4/2 ice/16/2 honey/20/4 drop/15/2 chime/15/6 drum/3/3 clang/11/9 paper/27/4
judge/12/2 paper/24/2 reverse/28/8 chime/23/5 drum/9/4 harp/24/9 shear/26/7 clock/24/8 pulse/31/3 clang/20/6
logic/25/9 logic/31/8 logic/28/3 void/23/0 logic/29/5 gong/14/9 glass/26/9 pulse/19/2 pluck/23/5 logic/20/4
clang/15/4 coin/29/0 coin/25/5 paper/23/3 saw/16/4 wood/19/6 harp/29/1 ember/20/5 chime/24/6 coin/31/2
wave/26/6 heal/32/1 drop/31/5 drum/21/3 rope/26/9 glass/22/6 sonar/25/2 swarm/26/4 heal/21/8 hush/20/5
shear/22/9 jaw/12/4 pluck/29/3 spring/21/1 hush/28/4 rope/16/7 blast/7/0 wing/18/3 warp/17/6 thorn/11/2
clock/26/5 void/17/8 warp/30/9 heal/26/5 hiss/13/3 reverse/31/5 wing/22/0 arc/14/4 chime/26/8 echo/22/7
arc/21/5 thorn/19/5 heal/28/7 logic/23/6 star/28/6 honey/26/5 reverse/22/6 acid/22/5 reed/29/4 gong/20/8`)
bloomScore.push(['divine',7,5])
const rotScore=parseScore(`
drum/5/2 clang/2/0 wing/18/3 motor/11/4 chant/12/5 thud/-5/2 jaw/7/9 bass/-6/3
stone/5/3 wing/21/7 hush/12/8 clang/8/3 saw/17/8 chant/16/6 coin/18/7 slug/3/0 glass/13/2 rope/6/1 warp/12/9 acid/8/4
blast/-3/2 growl/7/9 drum/0/3 bone/10/4 reverse/12/5 chant/5/8 gong/8/5 paper/15/7 echo/14/4 motor/4/2 swarm/13/6 clock/10/3
stone/10/2 wave/11/6 shear/9/4 growl/-3/1 ice/17/8 coin/10/4 shear/3/9 clock/5/8
gong/-2/4 arc/6/3 clock/1/6 void/4/5 growl/2/7`)
const lordScore=parseScore(`
glass/7/3 jaw/-4/2 drum/-7/4 clock/13/7 reverse/8/5 coin/6/9
chant/0/8 clang/-6/1 swarm/4/3 void/8/7 gong/5/6 growl/-7/2`)
const motifs=[
 [[0,0,1]],[[0,0,1],[.066,7,.78]],[[0,0,1],[.049,-9,.69]],
 [[0,0,1],[.043,0,.82],[.086,2,.66],[.129,0,.59]],
 [[0,0,1],[.047,7,.71],[.104,-5,.6]],
 [[0,0,.86],[.07,4,.91],[.14,7,.75]],
 [[0,0,1],[.12,12,.43]],[[0,0,1],[.084,-5,.73],[.162,0,.53]],
 [[0,0,.88],[.117,-12,.82]],[[0,0,.78],[.016,7,.71]]]
// Duration, end/start pitch ratio, resonator brightness, noise and low-frequency weight.
const patches={
 divine:[.54,1.005,6.4,.04,.55],
 ember:[.165,.37,2.6,.69,.22],wood:[.13,.73,2,.13,.43],honey:[.28,1.06,1.5,.025,.09],arc:[.19,.18,6,.31,.08],
 ice:[.35,.97,4.1,.1,.04],blast:[.38,.25,3.7,.91,.82],star:[.32,1.45,4.5,.09,.1],
 reed:[.14,.71,2.1,.13,.19],wing:[.23,1.42,1.9,.82,.12],slug:[.19,.22,5,.44,.8],clang:[.27,.78,5.3,.22,.35],
 rope:[.17,1.8,1.8,.26,.22],pluck:[.21,.94,2.4,.06,.18],glass:[.296,1,3.7,.05,.09],thud:[.26,.35,2,.28,.93],
 sonar:[.25,.98,1,.025,.04],hiss:[.245,.67,3,.88,.04],wave:[.31,1.28,1.5,.52,.13],acid:[.22,.51,2.4,.63,.1],
 steam:[.24,.62,2,.76,.27],reverse:[.27,1.72,1.8,.12,.11],warp:[.189,.58,3.6,.07,.26],clock:[.16,.94,5.5,.21,.11],
 magnet:[.27,2.4,2.3,.12,.36],chime:[.41,1,4.05,.025,.04],void:[.36,.42,1.7,.06,.51],
 hush:[.32,.7,1.8,.68,.06],echo:[.31,1.02,2,.02,.11],thorn:[.127,.57,4,.57,.39],drop:[.21,2.37,1,.1,.14],
 jaw:[.163,.43,3,.7,.63],drum:[.181,.48,2.3,.23,.7],paper:[.13,.7,2.8,.84,.02],judge:[.19,.56,3.4,.26,.55],
 harp:[.34,.99,2,.021,.14],shear:[.17,.69,5.7,.62,.08],pulse:[.17,1.49,1.7,.05,.28],logic:[.146,.97,2,.03,.11],
 gong:[.47,.93,3.2,.086,.54],coin:[.228,1,3.9,.04,.06],saw:[.176,.63,5,.28,.1],heal:[.375,1.02,1.5,.015,.04],
 swarm:[.31,1.14,5.1,.16,.07],spring:[.28,1.92,2.5,.12,.23],motor:[.3,1.55,4.3,.37,.28],
 chant:[.397,.84,3.1,.085,.16],bass:[.46,.43,3.5,.13,.85],stone:[.189,.8,4.6,.53,.37],
 bone:[.164,.71,2.7,.29,.19],growl:[.468,.57,3,.23,.21]
}
const soundRate=24000
function renderCue(event,id){
 const enemy=event[0]==='z',boss=enemy&&(id===7||id>=40)
 const [theme,key,rhythm]=enemy&&id>=45?lordScore[id-45]:(enemy?rotScore:bloomScore)[id]
 const joined=!enemy&&id>=107
 const mix=new Float32Array(Math.floor(soundRate*(boss?1.43:joined?1.12:.91)))
 let seed=((id+11)*198491317+event.charCodeAt(1)*97)|0
 function soundPart(tone,note,offset,level,stretch=1,reverse=false){
  const [decay,slide,edge,noise,sub]=patches[tone]
  const dur=decay*stretch,first=Math.round(offset*soundRate),len=Math.floor(dur*soundRate),f=110*2**(note/12)
  const {sin,cos,PI}=Math
  let phase=0,low=0,rumble=0,inc=2*PI*f/soundRate,delta=slide**(1/len)
  for(let j=0;j<len&&j+first<mix.length;j++){
   let x=j/len,s=j/soundRate
   seed=(Math.imul(seed,1664525)+1013904223)|0
   let white=seed/2147483648
   low+=.31*(white-low);rumble+=.04*(white-rumble)
   phase+=inc;inc*=delta
   let a=phase,wind=low*1.8,body=sin(a),env=Math.min(j/Math.min(98,len*.05),1)*(1-x)**2.7
   switch(tone){
   case 'arc':body=Math.tanh(2.4*sin(a+2.8*sin(a*1.52)))*(.58+.42*cos(x*53));break
   case 'logic':case 'pulse':body=Math.tanh(2*sin(a+(x>.34?1.7:0)))+.2*sin(a*3);break
   case 'saw':case 'motor':case 'swarm':body=Math.tanh(2*sin(a+.69*sin(2*a)+.67*cos(s*77)))*(.6+.4*cos(54*s));break
   case 'growl':{
    const glottis=a+.33*sin(53*s)+.16*sin(.48*a)+.081*low
    body=.47*Math.tanh(1.71*sin(glottis))+.29*sin(2.03*glottis)+.34*sin(3.01*glottis+sin(glottis))+.16*sin(5.09*glottis)
    body*=(.76+.24*cos(33*s))*(.79+.21*cos(111*s));wind=(low-rumble)*2.1
    env=sin(PI*x)**.68*(1-x)*1.36
    break}
   case 'jaw':
    wind=low*1.33+.58*white;body=sin(a+sin(a*.93)*.8)
    env*=.43+.57*Math.max(0,cos(49*x));break
   case 'chant':case 'bass':
    body=.68*sin(a+2.6*sin(.45*a))+.26*sin(a*3.07)+.36*sin(1.03*a)
    body*=.72+.28*sin(s*148);wind=rumble*3.8;break
   case 'hiss':case 'paper':case 'steam':case 'shear':case 'thorn':
    wind=(white-low)*(.55+.43*cos(a*.24));body=sin(a*1.4+1.3*sin(a));break
   case 'wing':case 'hush':case 'wave':
    wind=2.6*(low-rumble);env=sin(x*PI)*(1-x)**1.85;body=.42*cos(a);break
   case 'coin':case 'chime':case 'clang':case 'gong':case 'ice':case 'glass':case 'clock':
    body=.77*sin(a)+.48*cos(a*edge)+.23*cos(a*2.03)+.17*sin(a*3.2)
    if(tone==='ice'||tone==='clang')body*=.8+.2*cos(a*.07)
    break
   case 'ember':case 'slug':case 'blast':case 'thud':
    body=sin(a+1.4*sin(1.5*a));wind=3*(rumble*1.3+low*.54);break
   case 'heal':case 'harp':case 'honey':case 'star':
    body=.72*sin(a)+.31*sin(2*a)+.2*sin(a*1.501)+.13*sin(a*3);env*=Math.min(1,x*13);break
   case 'reverse':case 'warp':case 'magnet':case 'spring':case 'acid':
    body=sin(a+sin(a*.51)*2.8*(1-x)+.49*sin(67*s));break
   default:body=sin(a+.78*sin(a*edge)*(1-x))+.28*sin(a*edge);break
   }
   let b=sin(2*PI*(54+f*.16)*s*(1-.38*x))
   let idx=reverse?first+len-j-1:first+j
   if(idx<mix.length)mix[idx]+=level*env*(body*(1-noise)+wind*noise+sub*b)
  }
 }
 const motif=(delay,shift,scale,gain)=>motifs[rhythm].forEach(([at,dn,amp])=>soundPart(theme,key+shift+dn,delay+at*scale,amp*gain,scale,theme==='reverse'))
 switch(event){
 case 'pHurt':case 'impact':break
 case 'plant':
  soundPart('wood',11+id%9,0,.6,.8)
  motif(.022,4,1.14,.83)
  if(joined)soundPart('star',key+7,.147,.6,1.8)
  break
 case 'perform':
  motif(0,0,joined?1.29:.96,.96)
  if(joined){soundPart('gong',key-17,0,.41,1.2);soundPart('chime',key+7,.088,.37,1.22)}
  break
 case 'zEnter':
  soundPart(boss?'bass':'growl',key-8,0,.76,boss?1.55:.86+id%4*.076)
  motif(.047,-2,boss?1.68:1,.82)
  if(boss)soundPart('gong',key+4,.33,.7,1.45)
  break
 case 'zAttack':
  if(boss)soundPart('blast',key-3,0,.8,1.37)
  else if([1,5,11,16,26,29,32,34].includes(id)){
   soundPart('clang',key+11,0,.87,.92)
   soundPart(id===5?'bass':'thud',key-1,.055,.91,.93)
  }else if([0,3,6,8,17,20,21,22,35,37].includes(id)){
   soundPart('growl',key+1,0,.81,.64)
   soundPart('jaw',key+6,.067,.64,.96)
   soundPart('bone',key+9,.098,.45,.77)
  }else if([2,9,10,14,18,28,30,38].includes(id)){
   soundPart('wing',key+6,0,.81,.62)
   soundPart('shear',key+1,.037,.66,.89)
  }else if(id===15)soundPart('blast',key-1,.018,.97,.84)
  else soundPart('chant',key+1,0,.67,.73)
  motif(.036,4,boss?1.43:.89,1.05)
  if(boss)soundPart('bass',key-4,.11,.9,1.65)
  break
 case 'zSkill':
  soundPart(id===36?'ice':'reverse',key+14,0,.8,boss?1.32:.7,true)
  motif(boss?.29:.127,7,1.23,1)
  if(id===36)soundPart('glass',31,.205,.93,1.3)
  break
 case 'zDown':
  soundPart('bone',key+2,0,.47,.74)
  soundPart(theme,key-4,.014,.64,.84)
  break
 default:throw Error('Unknown cue '+event)
 }
 const layer=typeof foleyLayer==='function'?foleyLayer:require('./foley.js')
 layer(mix,event,id,theme,(id*29141+371*event.charCodeAt(1)+7123)|0)
 let maxV=0,end=mix.length
 while(end>2&&Math.abs(mix[end-1])<.00008)end--
 for(let i=0;i<end;i++)maxV=Math.max(maxV,Math.abs(mix[i]))
 const gain=.84/Math.max(.01,maxV)
 for(let j=0;j<end;j++)mix[j]*=gain*Math.min(1,j/30,(end-j)/30)
 return mix.subarray(0,end)
}

let soundBus=null,auditions=null,sampleBank=new Map(),voices=[],lastTrigger=new Map()
const fxScale=()=>[0,.49,1,1.45][save.fxLevel??2]??1
const trackNames=['朝露跳板','琥珀疾行','霆光脉冲','雪夜回旋','赤月怒放']
const musicPlayers=[]
let musicIndex=4,musicPreview=0,audio,tailAudio=null,fadeMusic=1,musicStarted=false
const musicPercent=()=>save.musicPercent??[0,30,63,100][save.musicLevel??2]??63
function playerFor(i){
 if(!musicPlayers[i]){
  const player=new Audio(musicData[i])
  player.loop=true;player.volume=0
  musicPlayers[i]=player
 }
 return musicPlayers[i]
}
function syncMix(){
 const level=musicPercent()*.0046
 audio.volume=level*fadeMusic
 if(tailAudio)tailAudio.volume=level*(1-fadeMusic)
 if(soundBus)soundBus.gain.setTargetAtTime(fxScale(),ac.currentTime,.018)
}
function pauseScore(){
 audio.pause()
 if(tailAudio){tailAudio.pause();tailAudio=null}
 fadeMusic=1;syncMix()
}
function mapMusic(dt){
 const endTheme=(page==='battle'?match:page==='draft'?packing?.run:null)?.terminus
 const region=endTheme?5:page==='battle'?match.region:page==='map'?menuPage:page==='listening'?musicPreview:
  page==='draft'&&packing?(packing.run?.region??chapter(packing.n)):4
 if(region!==musicIndex){
  if(tailAudio)tailAudio.pause()
  tailAudio=audio.paused?null:audio
  audio=playerFor(region);musicIndex=region;fadeMusic=tailAudio?0:1
  syncMix()
  if(musicStarted&&save.sound&&!document.hidden)audio.play().catch(()=>{})
 }
 if(tailAudio){
  fadeMusic=min(1,fadeMusic+dt*1.4)
  syncMix()
  if(fadeMusic===1){tailAudio.pause();tailAudio=null}
 }
}
function adjustScore(px,zone){
 save.musicPercent=Math.round(100*clamp((px-zone.x)/zone.w))
 save.musicLevel=save.musicPercent===0?0:save.musicPercent<48?1:save.musicPercent<82?2:3
 syncMix();storeSave()
}
function musicBar(cx,y,w){
 const pct=musicPercent(),x=cx-w/2+117,width=w-201
 txt('音乐音量',cx-w/2,y,23,cream,0,K,'left')
 rect(x,y-8,width,16,8,'#142239',K,3)
 if(pct>0)rect(x,y-8,max(4,width*pct/100),16,8,gold)
 oval(x+width*pct/100,y,14,14,cream,K,4)
 txt(pct+'%',cx+w/2,y,24,gold,0,K,'right')
 zone('musicBar',x,y-25,width,50,()=>{})
}
function listeningRoom(){
 skyGarden();rect(0,0,1600,900,0,'#0c132bcb')
 panel(334,66,932,766)
 txt('地图原声',800,140,43,gold,6)
 roundBtn('closeMusic',1199,132,home,'x',29)
 for(let i=0;i<5;i++){
  const y=204+85*i,c=['#abd768','#ffa368','#6ae9fa','#b6cdff','#ff7580'][i],on=musicPreview===i
  const over=zone('song'+i,410,y,780,69,()=>{musicPreview=i;if(!save.sound)mute()})
  rect(410,y,780,69,15,on?'#162341':over?'#426379':'#223958',on?c:'#516b86',3)
  num('0'+(i+1),464,y+35,31,c)
  txt(chapters[i],520,y+35,26,cream,0,K,'left')
  txt(trackNames[i],804,y+35,25,c,0,K,'left')
  if(on&&save.sound&&musicPercent()){
   for(let j=0;j<6;j++){let h=20+15*sin(8*t+2*j);rect(1095+j*10,y+34-h/2,6,h,3,c)}
  }else icon('play',1125,y+34,.72,c)
 }
 musicBar(800,679,740)
 tile('musicMute',save.sound?'总音量已开':'总音量已关',431,733,219,53,mute,save.sound,mint,23)
 txt('点击曲目试听   ·   入场后自动切换配乐',1168,760,22,cream,0,K,'right')
}
function volumeStep(which){
 if(which==='musicLevel')delete save.musicPercent
 save[which]=((save[which]??2)+1)%4
 syncMix();storeSave()
 if(page==='battle')hint((which==='fxLevel'?'音效':'音乐')+'音量 · '+['关','低','中','高'][save[which]])
}
function ensureBus(){
 if(soundBus)return
 let limiter=ac.createDynamicsCompressor()
 limiter.threshold.value=-13;limiter.knee.value=13;limiter.ratio.value=5
 limiter.attack.value=.004;limiter.release.value=.13
 soundBus=ac.createGain();soundBus.connect(limiter).connect(ac.destination)
 syncMix()
}
function paintSound(event,id){
 const key=event+id
 if(sampleBank.has(key))return sampleBank.get(key)
 const data=renderCue(event,id)
 const buf=ac.createBuffer(1,data.length,soundRate);buf.getChannelData(0).set(data)
 sampleBank.set(key,buf)
 return buf
}
let pendingCues=[]
function warmScore(g,ids){
 if(!ac||!save.sound)return
 pendingCues=[]
 for(let k of g.deck)for(let e of ['perform','impact','pHurt'])pendingCues.push([e,k])
 for(let k of ids)for(let e of ['zEnter','zAttack','zSkill','zDown'])pendingCues.push([e,k])
}
function warmOne(){
 if(ac&&save.sound&&pendingCues.length)paintSound(...pendingCues.shift())
}
function cue(event,id,x=800,preview=false){
 if(!save.sound||!fxScale()||!ac||document.hidden)return
 const now=ac.currentTime,key=event+id,z=event[0]==='z'
 const big=z&&(id===7||id>=40),urgent=event!=='impact'&&event!=='pHurt'&&(big||event==='zSkill'||!z&&(id>=97||id===5||event==='plant'))
 voices=voices.filter(a=>a.until>now)
 if(!preview){
  if((lastTrigger.get(key)||0)>now||voices.length>=(urgent?18:11))return
  if(event==='pHurt'&&((lastTrigger.get('hurt')||0)>now||voices.length>=9))return
  if(event==='pHurt')lastTrigger.set('hurt',now+.064)
  if(event==='impact'&&((lastTrigger.get('hit')||0)>now||voices.length>=7))return
  if(event==='impact')lastTrigger.set('hit',now+.058)
  // Reserve voices for the opposing side and for interruptible spells.
  if(!urgent&&voices.filter(a=>a.z===z&&!a.urgent).length>=(z?4:7))return
  lastTrigger.set(key,now+(event==='zDown'?.25:event==='zEnter'?.33:urgent?.081:.109))
 }
 ensureBus()
 const buf=paintSound(event,id)
 const src=ac.createBufferSource(),amp=ac.createGain()
 src.buffer=buf
 if(!preview)src.playbackRate.value=.945+Math.random()*.106
 const levels={plant:.27,perform:.192,zEnter:.19,zAttack:.266,zSkill:.295,zDown:.105,impact:.13,pHurt:.168}
 amp.gain.value=preview?.48:big?.395:event==='zSkill'&&id===36?.4:!z&&id>=107&&event!=='pHurt'?.25:levels[event]
 src.connect(amp)
 if(ac.createStereoPanner){
  let pan=ac.createStereoPanner();pan.pan.value=clamp((x-800)/1390,-.51,.51)
  amp.connect(pan).connect(soundBus)
 }else amp.connect(soundBus)
 if(preview){
  if(auditions){auditions.amp.gain.setTargetAtTime(0,now,.009);auditions.src.stop(now+.04)}
  auditions={amp,src}
 }else voices.push({until:now+buf.duration,z,urgent})
 src.onended=()=>{src.disconnect();amp.disconnect();if(auditions?.src===src)auditions=null}
 src.start()
}
function soundPanel(id){
 const z=id<0,k=z?-id-1:id
 const options=z?[['出场','zEnter'],['攻击','zAttack']]:[['种植','plant'],['发动','perform']]
 if(z&&(isBoss(k)||special({k})&&![15,29,38].includes(k)))options.push(['施法','zSkill'])
 if(!z&&!instant(k)){
  if(passive(k))options.pop()
  options.push(['受击','pHurt'])
  if(k!==SLAYER)for(let [i,view,title] of [[0,'','能力'],[1,'bite','撕咬'],[2,'shot','远袭']]){
   tile('demo'+i,title,1129+i*140,824,132,45,()=>{
    exampleHurt=view;exampleStart=t;exampleId=k
   },exampleHurt===view,mint,21)
  }
 }
 if(!z&&instant(k))options.splice(0,2,['使用','perform'])
 const w=420/options.length
 options.forEach(([label,event],i)=>tile('listen'+i,'♪ '+label,1129+w*i,690,w-8,53,()=>{
  if(!save.sound){hint('当前已静音，按 M 或点扬声器开启声音');return}
  if(!fxScale()){hint('音效已关闭，按 V 调整音量');return}
  wake();cue(event,k,800,true)
 },false,mint,23))
 for(let j=0;j<2;j++){
  let a=j?'musicLevel':'fxLevel',v=save[a]??2
  tile('level'+j,(j?'音乐 N':'音效 V')+'  ·  '+['关','低','中','高'][v],1129+210*j,765,202,46,()=>volumeStep(a),false,gold,20)
 }
}
if(typeof module!=='undefined')module.exports={bloomScore,rotScore,lordScore,soundRate,renderCue,patches}

