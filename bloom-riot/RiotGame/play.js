const canvas=document.getElementById('game'),PI=Math.PI,T=2*PI
let ctx=canvas.getContext('2d',{alpha:false})
const {sin,cos,abs,floor,ceil,max,min}=Math,K='#201934',cream='#fff5cf',gold='#ffdb42',navy='#213557',mint='#8fecaa'
let t=0,page='home',menuPage=0,bookPage=0,match=null,choose=0,modal='',focus=null,toast='',toastT=0,banner='',bannerT=0,speed=1,shake=0,ended=0,epoch=0
let hot=[],pointer={x:-50,y:-50},down=null,inCanvas=false,drag=false,fadeIn=.4,pausedAuto=false,dbOK=true
const saveKey='riot.campaign.v1'
let eliteMap=false
let save={stars:Array(30).fill(0),best:0,sound:true,crowns:Array(30).fill(0)}
try{let s=JSON.parse(localStorage.getItem(saveKey));if(s&&s.stars?.length===30)Object.assign(save,s)}catch(e){dbOK=false}
function storeSave(){try{localStorage.setItem(saveKey,JSON.stringify(save))}catch(e){dbOK=false}}
const topStage=()=>{let n=save.stars.indexOf(0);return n<0?29:n}
const totalStars=()=>save.stars.reduce((a,b)=>a+b,0)
audio=playerFor(musicIndex);syncMix()
let ac,tones={}
function wake(){
 if(!save.sound||document.hidden)return
 try{
 if(!ac)ac=new AudioContext()
 if(ac.state==='suspended')ac.resume()
 musicStarted=true
 if(audio.paused)audio.play().catch(()=>{})
 }catch(e){}
}
function beep(f,end,d=.18,type='sine',v=.06,wait=0){
 if(!ac||!save.sound)return
 let a=ac.currentTime+wait,o=ac.createOscillator(),g=ac.createGain()
 ensureBus();o.type=type;o.frequency.setValueAtTime(f,a);o.frequency.exponentialRampToValueAtTime(end,a+d)
 g.gain.setValueAtTime(.0001,a);g.gain.exponentialRampToValueAtTime(v,a+.008);g.gain.exponentialRampToValueAtTime(.0001,a+d)
 o.connect(g).connect(soundBus);o.start(a);o.stop(a+d+.015)
}
function sfx(id){
 if(!save.sound||tones[id]>t)return
 tones[id]=t+.076
 if(id==='tap'){beep(235,140,.065,'triangle',.068);beep(684,585,.052,'sine',.02,.009)}
 else if(id==='bite'||id==='punch')beep(183,35,.14,'sawtooth',.023)
 else if(id==='zap'){beep(1180,89,.24,'sawtooth',.033);beep(1357,402,.16,'triangle',.037,.07)}
 else if(['boss','boom','bossDown','breach','lost'].includes(id)){beep(144,28,.53,'triangle',.22);beep(119,48,.28,'sawtooth',.073)}
 else if(id==='plant'){beep(216,657,.16,'triangle',.146);beep(485,893,.13,'sine',.06,.08)}
 else if(id==='kill')beep(181,47,.16,'triangle',.083)
 else if(id==='money')beep(930,1290,.14,'sine',.036)
 else if(id==='alarm'||id==='wave'){beep(203,175,.31,'triangle',.087);beep(311,295,.26,'sine',.07,.155)}
 else if(id==='up'||id==='super'||id==='win')[392,493.88,587.33,783.99,987.77].forEach((n,i)=>beep(n,n*1.006,.37,'triangle',.13,.1*i))
 else if(id==='lose')[330,293,261,196].forEach((n,i)=>beep(n,n*.93,.65,'triangle',.145,.24*i))
 else beep(630,914,.096,'sine',.068)
}
function notify(id,who,x){
 if(id==='lockBreak'){shake=.18;beep(1390,213,.26,'triangle',.16);beep(2156,1221,.4,'sine',.06,.04);return}
 if(id==='unchained'){
  glassFrame=null;down=null;drag=false;choose=-1;toastT=bannerT=0;carry=0
  beep(44,202,3.55,'triangle',.22);beep(83,694,3.5,'sine',.12);cue('perform',SLAYER)
  return
 }
 if(id==='annihilation'){
  cue('perform',5);beep(159,24,2.45,'triangle',.36);beep(65,24,2.87,'sine',.28,.15);return
 }
 if(id==='endMap'||id==='mapRestored'){
  glassFrame=null;callout(id==='endMap'?'终焉降临':'终焉消散',1.32);return
 }
 if(id==='lordEnter'){
  const id=who
  save.lords=(save.lords||0)|(1<<id);storeSave();checkRecognition()
  shake=.29;callout('魔王降临  ·  '+monarchs[id].name,1.18);return
 }
 if(id==='lordFallen'){shake=.21;callout(monarchs[who].name+'陨落  ·  '+monarchs[who].law+'解除',1.32);sfx('bossDown');return}
 if(id==='lordBreach'){shake=.3;sfx('breach');callout(monarchs[who].name+'突破  ·  −1 颗心',1.2);return}
 if(id==='blastShake'){shake=.18;return}
 if(id==='between'){modal='between';bannerT=toastT=0;choose=-1;carry=0;focus=null;packing.enemies=upcoming(match);sfx('up');return}
 if(who!==undefined){cue(id,who,x);return}
 if(!['iceRage','boss','money'].includes(id))sfx(id)
 if(['boom','breach','super','bossDown','boss'].includes(id))shake=.22
 if(id==='iceRage')hint('怒放被冻结！回春笋或怒芽椒可以解冻')
 if(id==='phase')callout('第二阶段 · 护盾重启',1.16)
 if(id==='boss'&&!match.vortex&&match.divine?.form!=='wrath')callout(match.bosses.length>1?match.bosses.length+' 大首领同时来袭！':bossNames[match.boss.form]+' 来袭！',1.6)
 if(id==='super')callout('全线怒放！',1.12)
 if(id==='breach')callout('防线被突破  −1',1.2)
 if(id==='wave'&&match.n===30&&match.wave>save.best){save.best=match.wave;storeSave()}
 if(id==='wave'&&match.wave>1)callout(match.n===30?waveLabel(match.wave):match.wave===match.def[4]?'最后一波！':'第 '+match.wave+' 波',.97)
}
function callout(msg,d=1.6){banner=msg;bannerT=d}
function hint(msg){toast=msg;toastT=1.95}
function trans(f){ctx.save();f();ctx.restore()}
function img(id,x,y,s=1,h=s,r=0,a=1){
 const [u,v,w,b,i]=atlas[id]
 ctx.save();ctx.translate(x,y);if(r)ctx.rotate(r);ctx.scale(s,h);ctx.globalAlpha*=clamp(a)
 ctx.drawImage(i,u,v,w,b);ctx.restore()
}
function path(f,fill,stroke,w=3){
 ctx.beginPath();f()
 if(fill){ctx.fillStyle=fill;ctx.fill()}
 if(stroke){ctx.strokeStyle=stroke;ctx.lineJoin='round';ctx.lineCap='round';ctx.lineWidth=w;ctx.stroke()}
}
function rect(x,y,w,h,r,col,b=null,l=3){path(()=>ctx.roundRect(x,y,w,h,r),col,b,l)}
function oval(x,y,w,h,col,b,l=3){path(()=>ctx.ellipse(x,y,w,h,0,0,T),col,b,l)}
function line(x,y,u,v,c,l=3){path(()=>{ctx.moveTo(x,y);ctx.lineTo(u,v)},null,c,l)}
function poly(ps,c,b,l){path(()=>{ps.forEach(([x,y])=>ctx.lineTo(x,y));ctx.closePath()},c,b,l)}
function star(x,y,r,c='#ffdb3b',b=K,n=5,q=.53,l=3){
 poly(Array.from({length:2*n},(_,i)=>[x+sin(i*PI/n)*r*(i%2?q:1),y-cos(i*PI/n)*r*(i%2?q:1)]),c,b,l)
}
function grad(y,h,...colors){let g=ctx.createLinearGradient(0,y,0,y+h);colors.forEach((c,i)=>g.addColorStop(i/(colors.length-1),c));return g}
function txt(m,x,y,size=27,c=cream,stroke=0,b=K,align='center',weight=900,cap=1560){
 ctx.font=weight+' '+size+'px "Microsoft YaHei","PingFang SC","Noto Sans CJK SC",sans-serif'
 ctx.lineJoin='round';ctx.textAlign=align;ctx.textBaseline='middle'
 if(stroke){ctx.strokeStyle=b;ctx.lineWidth=stroke;ctx.strokeText(m,x,y,cap)}
 ctx.fillStyle=c;ctx.fillText(m,x,y,cap)
}
function num(m,x,y,size=36,c=cream,stroke=0){
 ctx.font='italic '+size+'px Impact, "Arial Black",sans-serif';ctx.textAlign='center';ctx.textBaseline='middle';ctx.lineJoin='round'
 if(stroke){ctx.lineWidth=stroke;ctx.strokeStyle=K;ctx.strokeText(m,x,y)}
 ctx.fillStyle=c;ctx.fillText(m,x,y)
}
function shine(x,y,r,col='#fff4a2',a=1){
 let g=ctx.createRadialGradient(x,y,0,x,y,r);g.addColorStop(0,col);g.addColorStop(1,col+'00')
 trans(()=>{ctx.globalCompositeOperation='lighter';ctx.globalAlpha*=clamp(a);oval(x,y,r,r,g)})
}
function heart(x,y,on,s=1){
 trans(()=>{ctx.translate(x,y);ctx.scale(s,s)
 path(()=>{ctx.moveTo(0,17);ctx.bezierCurveTo(-40,-9,-12,-27,0,-11);ctx.bezierCurveTo(13,-27,39,-9,0,17)},on?'#fb5073':'#526081',K,3)
 if(on)oval(-9,-7,4,3,'#ffebce')
 })
}
function icon(id,x,y,s=1,c=cream){
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 if(id==='lock'){
 path(()=>{ctx.arc(0,-5,10,PI,0)},null,c,6);rect(-15,-5,30,22,5,c);oval(0,4,4,4,K);line(0,4,0,10,K,3)
 }else if(id==='map'){
 poly([[-19,-12],[-6,-18],[6,-11],[19,-17],[19,12],[6,18],[-6,11],[-19,17]],c,K,2)
 for(let a of [-6,6])line(a,-12,a,11,K,2.6)
 }else if(id==='book'){
 for(let a of [-1,1])poly([[a*2,-12],[a*18,-16],[a*18,12],[a*2,16]],c)
 }else if(id==='home'){poly([[0,-20],[-22,-1],[-15,-1],[-15,15],[-5,15],[-5,4],[5,4],[5,15],[15,15],[15,-1],[22,-1]],c)}
 else if(id==='audio'){
 poly([[-18,-7],[-10,-7],[1,-17],[1,17],[-10,7],[-18,7]],c)
 if(save.sound)for(let i of [10,18])path(()=>ctx.arc(0,0,i,-1,1),null,c,4)
 else for(let a of [-1,1])line(7,7*a,19,-7*a,c,4)
 }else if(id==='screen'){for(let a of [1,-1])for(let b of [1,-1]){line(a*16,b*6,a*16,b*16,c,5);line(a*16,b*16,a*6,b*16,c,5)}}
 else if(id==='pause'){rect(-14,-16,10,32,3,c);rect(4,-16,10,32,3,c)}
 else if(id==='left'||id==='right'){let a=id==='right'?1:-1;line(-7*a,-14,8*a,0,c,7);line(8*a,0,-7*a,14,c,7)}
 else if(id==='play')poly([[-12,-18],[17,0],[-12,18]],c,K,2.5)
 else if(id==='x'){line(-12,-12,12,12,c,6);line(-12,12,12,-12,c,6)}
 else if(id==='bolt')img('bolt',0,0,.76)
 else if(id==='inf')txt('∞',0,-3,51,c,2)
 })
}
function plant(k,x,y,s=1,clock=t,hit=0,smile=false){
 if(k===SLAYER)return slayerActor(x,y,s,'watch',clock)
 if(k>=7)return newPlant(k,x,y,s,clock,hit)
 let p=sin(clock*3.7+x*.03+y*.02),q=hit
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 if(k===1){img('nut',q*20,-abs(p)*3,1-.023*p,1+.039*p,.04*p+.12*q);return}
 let family=k===3||k===4?1:0
 img('base'+family,0,0,1+.06*p,1-.039*p,.03*p)
 img('arm'+family,12,-33,.83,.8,-.65+.23*p)
 let u=4*p-13*q,v=-83-4*cos(clock*3.7+y*.03)+9*q,r=.058*p-.15*q
 if(k===0){
 img('petals',u-6,v-4,1-.064*p,1+.046*p,r+.054*cos(clock*6))
 img('lily'+(smile?2:((clock+x*.013)%5<.128?1:0)),u,v,1-.12*q,1+.12*q,r*.8)
 }else if(k===3){
 img('crown',u-3,v-2,1,1,r+sin(clock*2)*.14)
 img('volt',u,v,1,1,r*.7)
 }else img(['','','honey','','snow','bomb','meteor'][k],u,v,1-.09*q,1+.08*q,r)
 img('arm'+family,-4,-33,-.95,.78,.41+.18*p+.32*q)
 })
}
function monster(k,x,y,s,walk,hit=0,biting=0,shield=true,identity=k){
 if(k>=8)return extraMonster(k,x,y,s,walk,hit,biting,shield)
 const b=[0,1,2,0,2,1,2][k],u=sin(walk),flap=sin(walk*1.35)
 trans(()=>{
 ctx.translate(x+hit*6-biting*10,y);ctx.scale(s,s)
 let top=-96-10*abs(u),head=top-74-3*cos(walk*2)
 personalPack(identity,top,walk)
 if(k===2&&[2,9].includes(identity)){
 img('bat',12,top-42,1.33,1.23,.7*flap)
 img('bat',-13,top-41,-1.24,1.38,-.66*flap)
 }
 img('fist'+b,-23,top+4,.96,.96,.33*u+.14-.68*hit)
 if(![30,37].includes(identity))for(let j of [-1,1])img('trouser'+b,j*13,-62-abs(u)*7-9*max(0,j*cos(walk)),1,1,k===2?-.54+j*.28+.13*u:u*.51*j-.1)
 if(identity===37)oval(12,-24,96,26+3*u,'#81b96d',K,7)
 uniform(identity,top,u,walk)
 let rot=-.07+u*.092+.2*hit-.24*biting
 zombieHead(identity,-24+3*u,head,rot,walk)
 if(identity===4)img('wizard',-24,head-14,1,1,rot)
 if(identity===6)img('crown2',-24,head-28,.9,.9,rot)
 if(k===3){img('bolt',-16,head-47,.89,.89,.25);img('flame',52,top,.65,.58,PI)}
 img('fist'+b,26,top+1,1,1,-.34*u-.48+.3*(b===1)+hit*.73+biting*.5)
 if(k===1&&shield)img('shield',-72+u*6,top+22,1,1,.065*u+.18*hit)
 if(k===5)img('claw',-62,top+14,.46,.46,-.24*u)
 })
}
function boss(x,y,s,punch=0){
 let w=sin(t*3.4),z=(1+sin(t*12))*.5
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 for(let i of [-1,1])img('wheel',100*i,178+z*11,1,1,-.2*w)
 img('claw',-183,-45+34*w,.72,.72,.22*w)
 img('hull',0,-8*z);zombieHead(7,-29,-267-13*z,w*.12,t,1.53)
 img('speaker',-48,11,1+z*.09,1+z*.09,-t*.74)
 shine(-48,9,126+z*77,'#ff2159',.4+z*.59)
 img('claw',112-381*punch,92+47*w,.92+punch*.28,.92+punch*.28,w*.13+.31)
 })
}
function shadow(x,y,s=1){oval(x,y,66*s,15*s,'#15374564');if(!heavyScene)oval(x-3,y,44*s,10*s,'#13222a4a')}
function sparkle(x,y,s,a=1,col=cream){trans(()=>{ctx.globalAlpha*=clamp(a);star(x,y,s,col,null,4,.22)})}
function seeds(tint='#ffe684'){
 for(let j=1;j<=42;j++){
  let u=(j*171.59-t*(14+j%5*6)+16000)%1670-30,v=(j*53.18-t*(11+j%7)+14000)%944-19
  sparkle(u,v,3+j%5,.56+.4*sin(j+t*1.6),tint)
 }
}
const backCache=new Map()
function weatherDetail(c,ch){
 // Chapter details stay outside the playable grid and are cached with the garden.
 if(!ch)return
 c.save();c.lineJoin='round';c.lineCap='round'
 function patch(a,b,rx,ry,colour,rotation=0){c.fillStyle=colour;c.beginPath();c.ellipse(a,b,rx,ry,rotation,0,T);c.fill()}
 function vine(p,color,width){c.beginPath();for(let [x,y] of p)c.lineTo(x,y);c.strokeStyle=color;c.lineWidth=width;c.stroke()}
 for(let j=0;j<98;j++){
  let x=(j*173.11)%1590,y=248+(j*49.7)%40
  if(j%3===1){x=(j%2===1?0:1380)+((j*73)%158);y=(j*163)%836}
  const s=7+j%14
  if(ch===1){
   patch(x,y,s,s*.38,['#ec752a','#ffc456','#dd4b27'][j%3],sin(j)*1.54)
   vine([[x,y],[x+cos(sin(j)*1.54)*s,y+sin(sin(j)*1.54)*s]],'#994528',1.6)
  }else if(ch===2){
   patch(x,y,s*1.4,s*.32,'#5784be5f')
   patch(x+2,y-2,s*.7,1.66,'#beddfc86')
  }else if(ch===3){
   patch(x,y,s*1.74,s*.57,'#91bdd9')
   patch(x,y-5,s*1.7,s*.58,'#ebfcff')
   patch(x+s*.44,y-8,s*.86,s*.29,'#ffffff')
  }else{
   patch(x,y,s,s*.4,'#6d3251',sin(j)*1.55)
   patch(x,y,4,4,'#ff9655')
  }
 }
 for(let x of [90,1516]){
  if(ch===4){
   for(let j=0;j<5;j++){
    let y=342+j*112
    let k=j%2?1:-1
    let points=[[x+79*k,y-68],[x+20*k,y-42],[x+39*k,y-23],[x-31*k,y],[x-21*k,y+25],[x-63*k,y+42]]
    vine(points,'#411b42',12);vine(points,'#c6373c',7);vine(points,'#ffab52',3)
   }
  }else if(ch===3){
   for(let y of [328,479,625,791])for(let a of [-1,0,1]){
    let u=x+a*24,v=y+Math.abs(a)*17
    let points=[[u-17,v],[u+6*a,v-70+abs(a)*21],[u+15,v-5],[u,v+9]]
    c.beginPath();points.forEach(([X,Y])=>c.lineTo(X,Y));c.closePath();c.fillStyle='#6cb2f1';c.fill();c.strokeStyle='#3a5fa4';c.lineWidth=3;c.stroke()
    vine([[u-11,v-7],[u+5*a,v-53+abs(a)*16]],'#e4ffff',4)
   }
  }
 }
 c.restore()
}
function landscape(ch=0){
 if(!backCache.has(ch)){
 let map=document.createElement('canvas');map.width=1600;map.height=900
 let c=map.getContext('2d')
 for(let id of ['sky','ground','hedge','front']){
 let [x,y,w,h,im]=atlas[id]
 c.drawImage(im,x,y,w,h)
 }
 if(ch>0){
 c.globalCompositeOperation='multiply';c.fillStyle=['','#ffc098','#8a9ecf','#b6eeff','#f08eaf'][ch];c.fillRect(0,0,1600,900)
 c.globalCompositeOperation='source-over';c.fillStyle=['','#ee583825','#1122574f','#c9efff50','#4d133e5b'][ch];c.fillRect(0,0,1600,900)
 }
 weatherDetail(c,ch);backCache.set(ch,map)
 }
 ctx.drawImage(backCache.get(ch),0,0)
 sceneEffects(ch)
}


// Buttons share the same geometry for pointer, keyboard and touch input.
function inside(x,y,w,h,p=pointer){return p.x>=x&&p.x<x+w&&p.y>=y&&p.y<y+h}
function zone(id,x,y,w,h,fn){hot.push({id,x,y,w,h,fn});return inside(x,y,w,h)}
function target(p){return hot.findLast(a=>inside(a.x,a.y,a.w,a.h,p))}
function btn(id,label,x,y,w,h,fn,style='blue',symbol='',font=31){
 let on=zone(id,x-w/2,y-h/2,w,h,fn),press=down?.id===id
 y+=press?4:on?-3:0
 let c={orange:['#fff270','#ffa728','#f17519','#ad4223'],blue:['#499ea9','#226780','#204564','#152747'],green:['#b8f04e','#74cf37','#36ab50','#147151'],gray:['#8591a6','#5c6d8f','#4f5671','#273453'],pink:['#ffae75','#fa5753','#d53362','#922347']}[style],r=min(24,h*.32)
 rect(x-w/2,y-h/2+7,w,h,r,c[3],K,6)
 rect(x-w/2,y-h/2,w,h,r,grad(y-h/2,h,...c.slice(0,3)),K,5)
 rect(x-w/2+5,y-h/2+5,w-10,h-11,r-4,null,on?'#fffec2':'#ffffff4a',3)
 if(symbol)icon(symbol,x-w/2+min(48,h*.52),y,h/65,cream)
 txt(label,x+(symbol?19:0),y+1,font,cream,style==='orange'?8:5,style==='orange'?'#6b2b22':K,'center',900,w-(symbol?70:22))
}
function roundBtn(id,x,y,fn,sym=id,r=33){
 let h=zone(id,x-r,y-r,2*r,2*r,fn)
 y+=down?.id===id?3:h?-2:0
 oval(x,y+4,r,r,'#13182d',K,4)
 oval(x,y,r,r,grad(y-r,2*r,h?'#77d9d4':'#458fac','#1e354e'),K,5)
 oval(x,y,r-5,r-5,null,'#fffffb49',2)
 if(typeof sym==='function')sym(x,y)
 else icon(sym,x,y,r/34)
}
function mute(){save.sound=!save.sound;storeSave();if(!save.sound){pauseScore();ac?.suspend()}else wake()}
function fullscreen(){
 if(document.fullscreenElement)document.exitFullscreen().catch(()=>{})
 else if(document.documentElement.requestFullscreen)document.documentElement.requestFullscreen().catch(()=>hint('浏览器未开启全屏'))
 else hint('请使用浏览器的全屏功能')
}
function nav(left=true){
 if(left)roundBtn('home',65,62,home)
 roundBtn('audio',1444,62,mute)
 roundBtn('screen',1530,62,fullscreen)
}
function home(){checkpoint();eliteMap=false;page='home';modal='';match=null;fadeIn=.22;bannerT=toastT=0}
function map(ch=chapter(topStage())){checkpoint();page='map';menuPage=ch;modal='';match=null;fadeIn=.14;toastT=0}
function book(){openCollection()}
function feature(x,y,r,c,kind='bolt'){
 oval(x,y,r,r,c,K,4);oval(x,y,r-5,r-5,null,'#ffffff69',2)
 icon(kind,x,y,r/28)
}
function skyGarden(){
 img('sky',0,125,1.1,1.9)
 img('ground',0,239,1.14,1.14)
 img('hedge',-111,230,1.22,1.18)
 ctx.fillStyle=grad(0,890,'#41cfff49','#fff9b300','#1b51358c');ctx.fillRect(0,0,1600,900)
 shine(774,359,866,'#fff8a7',.74)
 trans(()=>{ctx.globalCompositeOperation='screen';img('rays',800,330,1.33,1.33,t*.018,.38)})
}
function titleScreen(){
 skyGarden()
 let v=sin(t*2.2)
 shadow(1180,657,1.55);monster(1,1233+5*v,665,1.46,t*1.4)
 shadow(1447,819,2.62);monster(0,1465,821+8*v,2.3,t*1.83)
 monster(2,1397+17*cos(1.7*t),334+17*v,1.02,t*6.2)
 shadow(386,686,1.86);plant(3,396,686,1.92,t+.66)
 shadow(188,821,3.27);plant(0,204,827,2.96,t)
 shadow(449,823,1.47);plant(1,462,825,1.23,t+.86)
 img('front',-147,-91,1.21,1.1)
 seeds()
 let y=239+8*v
 trans(()=>{
 ctx.translate(800,y);ctx.rotate(-.058)
 img('slash',-12,44,1.017,1.05,0,.99)
 for(let a of [-1,1]){
 img('bolt',a*440,-20,1.46*a,1.55,a*.18)
 star(382*a,-117,23,gold,K,4,.4,4)
 }
 img('title',-10,-12,1.18)
 rect(-213,99,426,64,15,'#211831')
 img('en',0,130,1.03)
 for(let a of [-1,1])star(185*a,130,13,gold,null,4,.47)
 sparkle(-255,-100,27,.56+.41*sin(t*3));sparkle(246,39,21,.54+.4*cos(t*3.6))
 })
 btn('start',totalStars()?'继续冒险':'开始冒险',800,519,422,104,()=>start(topStage()),'orange','play',53)
 btn('map','关卡地图',682,652,214,74,()=>map(),'blue','map',30)
 btn('book','作战图鉴',918,652,214,74,book,'blue','book',30)
 bulletinButton()
 if(resumeSlot)btn('survival','继续无尽   ·   '+waveLabel(resumeSlot.wave),800,760,477,70,()=>start(30),'pink','inf',25)
 else if(save.stars[5])btn('survival','无尽挑战',800,754,270,62,()=>start(30),'pink','inf',26)
 else{
 rect(647,725,306,49,24,'#132737b8')
 star(680,750,16,gold,K,5,.53,2)
 txt(totalStars()+' / 90    ·    118 株植物',813,750,22,cream,0)
 }
 roundBtn('jukebox',1357,62,()=>{musicPreview=musicIndex;page='listening'},(x,y)=>txt('♫',x,y-1,38,gold,3))
 nav(false)
}
function heading(label,x,y,w=440){
 img('slash',x,y,w/917,.575,-.02)
 txt(label,x,y-2,45,cream,7,K)
}
const zones=[[187,510],[439,374],[659,542],[935,417],[1158,570],[1396,389]]
function mapScreen(){
 let m=menuPage;landscape(m)
 rect(0,0,1600,900,0,'#08172c3f')
 nav();heading(eliteMap?'极限挑战':'关卡地图',800,65)
 btn('eliteToggle',eliteMap?'切回普通模式':'极限挑战',1227,60,283,64,()=>{eliteMap=!eliteMap;hint(eliteMap?'通关普通关后可挑战 · 仅 1 颗心 · 至多 16 株':'普通模式 · 生命越多星数越高')},eliteMap?'green':'pink','',27)
 rect(126,34,180,57,27,'#1e223cde',K,3);if(eliteMap){img('crown2',161,73,.249);num(save.crowns.filter(Boolean).length+' / 30',225,62,30)}else{star(159,62,20,gold);num(totalStars()+' / 90',225,62,30)}
 for(let k=0;k<5;k++)btn('ch'+k,chapters[k],244+k*278,179,249,69,()=>menuPage=k,k===m?'orange':'blue','',30)
 for(let l=0;l<2;l++)path(()=>{
 ctx.moveTo(...zones[0])
 for(let i=1;i<6;i++){
 let [x,y]=zones[i],[a,b]=zones[i-1];ctx.bezierCurveTo(a+115,b,x-125,y,x,y)
 }
 },null,l?'#f2ce8d':'#734437',l?49:63)
 trans(()=>{
 ctx.setLineDash([8,21]);path(()=>{ctx.moveTo(...zones[0]);for(let i=1;i<6;i++){let [x,y]=zones[i],[a,b]=zones[i-1];ctx.bezierCurveTo(a+115,b,x-125,y,x,y)}},null,'#a66f4c',7)
 })
 for(let i=0;i<6;i++){
 let [x,y]=zones[i],n=i+m*6,on=eliteMap?!!save.stars[n]:n<=topStage(),active=eliteMap?on&&!save.crowns[n]:n===topStage()
 let hover=zone('level'+n,x-106,y-89,212,213,()=>{if(on)start(n,eliteMap);else if(eliteMap)hint('先通过普通模式第 '+(n+1)+' 关');else openCollection(n,false,true)})
 if(active){shine(x,y,164,gold,.89);y+=sin(t*3)*5}
 if(hover)y-=6
 if(i===5){titanic(m,x+28,y-78,.26);y+=24}
 oval(x,y+11,73,67,'#30203c',K,4);oval(x,y,72,65,grad(y-65,136,...(active?['#fff279','#ff922c']:on?['#c6f951','#47b950']:['#8292ab','#354059'])),K,6)
 oval(x,y,63,56,null,'#ffe9af77',4)
 if(on)num(n+1,x,y+1,61,cream,7)
 else{icon('lock',x,y-8,1.13,'#e7e6df');num(n+1,x,y+32,23)}
 if(eliteMap){if(save.crowns[n])img('crown2',x,y-48,.6);else if(on)img('bolt',x,y-62,.77)}else if(i!==5)for(let j=-1;j<=1;j++)star(x+j*41,y-64+abs(j)*12,22,save.stars[n]>=j+2?gold:'#485474',K,5,.52,3)
 else if(save.stars[n])for(let j=-1;j<=1;j++)star(x+j*36,y-57+abs(j)*8,20,save.stars[n]>=j+2?gold:'#485474',K,5,.52,3)
 rect(x-98,y+67,196,48,18,K);txt(stages[n][0],x,y+91,25,on?cream:'#dde0ec')
 }
 if(!eliteMap)txt('点击未解锁的关卡可直接演练，演练不计星',800,715,23,cream,5)
 if(eliteMap)txt('1 颗心  ·  最多同时部署 16 株  ·  通关收集皇冠',800,735,25,gold,5)
 btn('prev','上一章',208,797,212,64,()=>menuPage=(m+4)%5,'blue','left',25)
 btn('next','下一章',1392,797,212,64,()=>menuPage=(m+1)%5,'blue','right',25)
 btn('endless',resumeSlot?'继续无尽   ·   '+waveLabel(resumeSlot.wave):save.stars[5]?(save.best?'无尽  ·  最高 '+roundOf(save.best)+' 轮 '+waveOf(save.best)+' 波':'无尽挑战  ·  每轮 5 波'):'通关第 6 关解锁无尽挑战',800,797,470,70,()=>resumeSlot||save.stars[5]?start(30):hint('击败第一章的重低音暴君即可解锁'),save.stars[5]?'pink':'gray',save.stars[5]?'inf':'lock',27)
}
function bookScreen(){
 landscape(2);rect(0,0,1600,900,0,'#081224a8')
 nav();heading('作战图鉴',800,68)
 roundBtn('returnBook',155,61,book,'left',30)
  if(bookPage===2){
 panel(162,244,1276,576)
 const data=[
 ['01  布防','点植物卡，再点草格。也可拖动放置。可以先布阵，也可以直接点「开战」。'],
 ['02  守线','敌人从右边进攻，每漏过一个就失去一颗心。消灭最后一波即可通关。'],
 ['03  能量','战斗中自动回复能量，击败敌人也会获得能量。蜜铃花能持续补给。'],
 ['04  进化','点植物升阶或回收，回收不返能量。同路部署指定亲本，开战后按 U 进化。'],
 ['05  怒放','消灭敌人积攒怒气。充满后按右下角按钮或空格，全体加速、治疗并震伤敌人。'],
 ['06  记录','普通关按剩余生命评星。关卡地图可直接演练锁定关，演练不记星。第 6 关后解锁无尽。'],
 ['07  无尽','每轮 5 波，轮末可换卡。第 6 轮起可能出现魔王，第 16 轮起可多位同场。'],
 ['08  操作','数字 1–7 选卡，回车开战，右键取消，P 暂停，F 全屏，M 切换音效与音乐。']]
 data.forEach(([a,b],i)=>{txt(a,221,287+i*65,27,gold,0,K,'left');txt(b,406,288+i*65,24,cream,0,K,'left',700,973)})
 return
 }
}
function panel(x,y,w,h,r=27){
 rect(x,y+7,w,h,r,'#11142bd9',K,5)
 rect(x,y,w,h,r,grad(y,h,'#385571','#213353'),K,5)
 rect(x+6,y+6,w-12,h-12,r-5,null,'#6486a0',2)
}

function start(n,elite=false){
 if(n===30&&continueRun())return
 if(n<0||n>30||n===30&&!save.stars[5]||n<30&&n>topStage())return
 if(elite&&!save.stars[n])return
 openCollection(n,elite)
}
function finish(){
 if(modal==='end')return
 const g=match
 modal='end';ended=t;choose=-1;toastT=bannerT=0
 sfx(g.result)
 if(g.practice)return
 if(g.n===30)endRun()
 if(g.elite&&g.result==='win')save.crowns[g.n]=1
 else if(g.n===30)save.best=max(save.best,g.wave)
 else if(g.result==='win')save.stars[g.n]=max(save.stars[g.n],g.hp)
 storeSave()
}
function launch(){
 if(match.running)return
 match.launch();choose=-1;callout(match.n===30?waveLabel(match.wave):'第 '+match.wave+' 波',.8)
}
function selectCard(k){
 let g=match,d=allies[k]
 if(!d)return
 if(!g.deck.includes(k))return
 if(instant(k)&&!g.running){hint('开战后可使用一次性技能');return}
 if(k===SLAYER&&g.terminus){choose=-1;hint(endDuration(g)+'  ·  弑神者暂时无法种植');return}
 if(k===SLAYER&&g.divine){hint('弑神者只能同时存在一株');return}
 if(g.cd[k]>0){hint('冷却中，还需 '+ceil(g.cd[k])+' 秒');return}
 if(d[2]>g.energy){hint('还差 '+ceil(d[2]-g.energy)+(k===SLAYER?' 体力':' 能量'));return}
 choose=choose===k?-1:k
}
function fieldCell(point=pointer){
 let r=floor((point.y-256)/115),c=floor((point.x-181)/146)
 return r>=0&&r<5&&c>=0&&c<8?[r,c]:null
}
function fieldClick(r,c){
 let g=match,p=g.plantAt(r,c),i=r*8+c
 if(g.release||g.forming)return
 if(g.crater(r,c)&&!instant(choose)){hint('终焉深坑 · 此处无法种植');return}
 if(choose===SLAYER&&!g.divineSpace(r,c)){hint('弑神者需要完整的 3×3 空地，请点九格正中心');return}
 if(g.rocks.includes(i)){focus=i;modal='rock';return}
 if(p&&!instant(choose)){focus=p;modal='unit';return}
 if(choose<0){hint('先点上方植物卡，再点草格');return}
 if(g.elite&&!instant(choose)&&g.plants.length>=g.limit){hint('极限模式最多部署 16 株，请升阶或回收');return}
 if(g.place(choose,r,c)){
  if(choose===SLAYER)toastT=0
  if(choose===SLAYER||g.running||g.energy<allies[choose][2])choose=-1
 }else if(g.energy<allies[choose][2])hint('能量不足，等一等再种')
 else hint('暂时无法部署')
}
function ult(){if(match.rageIce)return hint("怒放已冻结，等待解冻或使用回春笋");if(!match.ult())hint(match.lockout>0?'怒放恢复中，还需 '+ceil(match.lockout)+' 秒':'击败敌人积攒怒气，满 100 后发动')}
function meter(x,y,w,h,n,c){
 rect(x,y,w,h,h/2,'#111b36','#18152c',3)
 if(n>0){rect(x+2,y+2,max(h-4,(w-4)*clamp(n)),h-4,(h-4)/2,c)
 rect(x+4,y+3,max(2,(w-8)*clamp(n)),max(1,(h-6)*.31),h/4,'#ffffff68')}
}
function hpbar(x,y,frac,isMob=false){meter(x-39,y,78,11,frac,isMob?'#fe6375':'#83f455')}
function electric(x,y,X,Y,col){
 let len=Math.hypot(X-x,Y-y),steps=max(4,ceil(len/34)),p=[[x,y]]
 for(let i=1;i<steps;i++)p.push([x+(X-x)*i/steps+sin(i*32+floor(33*t))*12,y+(Y-y)*i/steps+cos(i*8+floor(31*t))*18])
 p.push([X,Y])
 for(let [w,c] of [[18,col+'50'],[8,col],[3,'white']])path(()=>p.forEach(([a,b])=>ctx.lineTo(a,b)),null,c,w)
}
function effects(g){
 let count=0
 for(let f of g.fx){
 if(f.t<0||f.kind==='fade'||heavyScene&&count>48&&!['strike','sigil','explode','ray','bruise','swing','snare','infall'].includes(f.kind))continue
 if(heavyScene&&f.kind==='ray'&&f.t/f.life>.54)continue
 count++
 const {x,y,color:c,kind}=f,q=f.t/f.life
 trans(()=>{
 ctx.globalAlpha=1-q*q
 if(kind==='explode'&&f.owner?.punch>0)electric(f.owner.x,foeY(f.owner),f.x,f.y,'#ff637a')
 if(kind==='infall'){fallingActor(f,f.orbit,f.actor,q);return}
 if(kind==='flatten'){
  ctx.translate(x,y+49);ctx.scale(1+q*.43,max(.035,1-q*3))
  hostile(f.k,0,0,1);return
 }
 if(kind==='mark'){statusArt(f,q);return}
 if(kind==='bruise'){bruiseArt(f,q);return}
 if(kind==='ritual'||kind==='snare'){ritualArt(f,q);return}
 if(kind==='swing'){swingArt(f,q);return}
 if(kind==='strike'||kind==='sigil'){impactArt(f,q);return}
 if(kind==='text')txt(f.str,x,y-60*q,27,c,6)
 else if(kind==='zap')electric(x,y,f.ex,f.ey,c)
 else if(kind==='ray')traceArt(f,q)
 else if(kind==='dead'){
  if(f.k!==7)img('skull'+([0,1,2,0,2,1,2][f.k]??f.k%3),x+q*92,y-q*154+q*q*156,(f.tiny?.27:.53)*(1-q),undefined,6*q)
 }else if(kind==='up')for(let j=0;j<6;j++)sparkle(x+48*sin(j*5),y+36*cos(j*9)-q*82,16*(1-q),.93,c)
 else{
 let s=f.s||46,sz=s*(1-(1-q)**3)
 oval(x,y,sz,sz*(kind==='pop'?.51:1),null,c,5*(1-q))
 if(kind==='explode'){if(!heavyScene||s>149)shine(x,y,s*1.4,c,.84*(1-q));star(x,y,s*(1-q),c,null,11,.38);star(x,y,s*(1-q)*.78,cream,null,8,.34)}
 for(let i=0;i<(heavyScene?3:8);i++)sparkle(x+sz*cos(i*6.29/8+f.id),y+sz*sin(i*6.29/8+f.id),11*(1-q),1,i%2?c:cream)
 }
 })
 }
}
function rangePreview(k,r,c,g){
 const {mode,reach}=action(k),[x,y]=xy(r,c)
 const ally='#66ffb12e',enemy='#fff8a332'
 function band(row,from,to,color=enemy){
  const lo=max(181,from),hi=min(1349,to)
  if(row<0||row>=5||hi<=lo)return
  rect(lo,xy(row,0)[1]-94,hi-lo,111,11,color,color.slice(0,7)+'8c',2)
 }
 const box=()=>{for(let n=r-1;n<=r+1;n++)band(n,x-218,x+218,ally)}
 if(k===SLAYER)return divinePreview(g,r,c)
 if([44,79,80,108,112].includes(k))return box()
 if(k===45){for(let n of [r-1,r+1])band(n,x-71,x+71,ally);return}
 if(k===43||k===77)return band(r,181,1349,ally)
 if(k===82)return band(r,x+74,1349,ally)
 if(k===54){for(let n=r-1;n<=r+1;n++)band(n,181,1349,ally);return}
 if([27,78,83,113,64].includes(k)){
  for(let j=0;j<5;j++)band(j,181,k===64?621:1349,k===78?ally:enemy)
  return
 }
 if(reach){
  const wide=mode==='snare'?1:0
  for(let n=r-wide;n<=r+wide;n++){
   if(k===88)band(n,x,1349,'#80f1ff1b')
   if(n===r||k!==88)band(n,k===87?x-reach:x-41,x+reach)
  }
  return
 }
 if(noAttack.has(k)&&![86,109].includes(k))return
 if(k!==13)band(r,x-41,1349)
 if(k===63&&r!==2)band(4-r,x-41,1349)
 if(tripleAim.has(k)||[13,14,86,109].includes(k)||k===65&&g.plants.some(a=>a.r===r)&&g.plants.some(a=>a.c===c)){
  band(r-1,x-41,1349);band(r+1,x-41,1349)
 }
}
function mobSize(e){
 return ([.565,.62,.472,.53,.552,.78,.598][e.k]??(aerial(e)?.468:.56))*(e.tiny?.68:1)
}
function waveMarker(g,row){
 let y=xy(row,0)[1]-41
 if(!g.running||!g.queue.length&&g.due-g.waveTime<4){
  if(g.preview.includes(row)){
   let xx=1431+sin(t*5)*9
   oval(xx,y,41,41,'#80263fd6',K,4);img('bad',xx,y,.53)
   for(let p=0;p<2;p++)icon('left',xx-57-p*17,y,.71,gold)
  }
 }
}
function placementPreview(g){
 let spot=g===match?fieldCell():null
 if(!modal&&spot){
  let [r,c]=spot,[x,y]=xy(r,c)
  let ok=!g.rocks.includes(r*8+c)&&!g.crater(r,c)
  if(instant(choose)){
   let full=[101,104].includes(choose),one=[99,103,105].includes(choose),small=[5,102].includes(choose)
   let u=small?max(181,x-216):181,v=full?256:max(256,y-(one?96:207))
   rect(u,v,small?min(1349,x+216)-u:1168,full?575:min(831,y+(one?16:130))-v,15,'#ff596f4a','#fff47a',5)
  }else if(choose>=0){
   rangePreview(choose,r,c,g)
  }
  if(choose!==SLAYER)rect(x-69,y-92,138,107,14,'#fdfdd73f',ok?'#fffad7':'#ff6b4a',5)
  if(choose!==SLAYER&&choose>=0&&ok&&!g.plantAt(r,c))trans(()=>{ctx.globalAlpha=.62;plant(choose,x,y,.74)})
 }
}
function boardPlant(g,p){
 let {x,y,k}=p
 if(g.buff>0)shine(x,y-53,112,'#ffe851',.43)
 if(p===g.divine){if(!g.release&&p.form!=='beam')giantIris(p);return}
 if(g.terrified)bowPlant(p,g.divine.form==='wrath')
 else plantPose(k,x,y,.706+p.lv*.039,p.c===g.freeze&&p.climate<=1?0:t+p.x*.06,p.recoil,p.hit,p.hurtDir,p.shock)
 if(p.shield||p.insured)oval(x,y-52,55,57,'#4eeeff17',p.insured?'#fde856':'#87f6ff',3)
 if(p.muted||p.poison||p.fast||p.blockHeal){
  let mark=p.muted?'封':p.poison?'毒':p.fast?'速':'禁'
  oval(x+37,y-89,16,16,K);txt(mark,x+37,y-89,19,p.muted?'#f2a1ff':mint)
 }
 if(p.hp<p.max)hpbar(x,y+5,p.hp/p.max)
 if(p.lv>1)for(let j=1;j<p.lv;j++)star(x-45+19*(j-1),y-14,12,gold,K,5,.55,2)
}
function board(g){
 const fog=g.mod==='fog'
 paintBudget=8;heavyScene=g.mobs.length+g.plants.length>40||g.fx.length>77;if(g.terminus)endBackdrop(g);else landscape(g.region)
 for(let row=0;row<5;row++){
  for(let col=0;col<8;col++){
   const [x,y]=xy(row,col),idx=row*8+col
   if(g.crater(row,col))continue
   let nice=g.gold.includes(idx)
   rect(x-71,y-94,142,111,13,nice?'#ffe02970':((row+col)%2?'#225b2716':'#fcff7717'),nice?'#fff663':'#ffffbc55',nice?5:2)
   if(nice)star(x,y-39,29,'#ffdf3590','#fff997',5,.6)
   if(col===g.freeze){
    rect(x-70,y-92,140,107,13,'#82def59e','#e1ffff',4)
    sparkle(x+42,y-65,19)
   }
   if(g.rocks.includes(idx)){
    shadow(x,y-11,.86)
    poly([[x-53,y-14],[x-46,y-58],[x-23,y-77],[x+26,y-71],[x+47,y-41],[x+52,y-11],[x+18,y],[x-25,y-1]],'#6d7580',K,5)
    poly([[x-40,y-54],[x-21,y-73],[x+22,y-67],[x+34,y-48],[x-10,y-37]],'#b7bcb6')
    txt('35',x,y-24,25,cream,5)
   }
  }
  if(!fog)waveMarker(g,row)
 }
 if(!g.running&&g.n===0&&choose===0&&g.energy>=80){
  for(let r=1;r<4;r++){
   if(g.plants.some(p=>p.r===r&&p.k===0))continue
   let [x,y]=xy(r,1)
   rect(x-68,y-90,136,102,15,'#fff77955','#fff7a1',4+2*sin(t*5))
   let u=y-39+sin(3*t)*4
   line(x-15,u,x+15,u,'#fffbd2',7);line(x,u-15,x,u+15,'#fffbd2',7)
  }
 }
 if(!fog)placementPreview(g)
 if(g.curseCells.length){
  for(let i of g.curseCells){
   let [x,y]=xy(floor(i/8),i%8),w=g.n===28?363:69,u=max(181,x-w)
   rect(u,y-93,min(1350,x+w)-u,109,13,'#c936ae69','#ffc1eb',4)
   txt(ceil(g.pulseTime),x+42,y-69,25,cream,5)
  }
 }
 for(const a of g.alerts){
  let y=xy(a.r,0)[1]-38
  if(a.f===2)rect(a.x-72,252,144,578,13,'#ee234967','#ff3755',5)
  else rect(a.f===3?182:a.x-217,y-55,a.f===3?1168:434,110,13,'#ee234967','#ff3755',5)
 }
 for(let p of g.plants)if(p!==g.divine&&(!fog||p.c<FOG_COL))shadow(p.x,p.y,.82)
 for(let e of g.mobs)if(!inFog(g,e)&&(!e.infall||g.forming))shadow(e.x,mainBoss(e)&&e.group>1?foeY(e)+79:xy(e.r,0)[1],e.k===7?(e.marching?1:e.group>1?1.45:2.6):e.k===5?1.2:.72)
 for(let r=0;r<5;r++){
  for(let p of g.plants)if(p.r===r&&(!fog||p.c<FOG_COL))boardPlant(g,p)
  if(g.safe[r]>0)feature(119,xy(r,0)[1]-52,29,'#377bd3')
  for(let e of g.mobs)if(e.r===r){
   let y=xy(r,0)[1],{x,k}=e
   if(k===LORD||inFog(g,e)||e.infall&&!g.forming)continue
   if(k===7){
    const small=e.marching,body=small?.173:e.group===3?.236:e.group===2?.316:.697
    const cx=x+(small?0:e.group>1?4:48),cy=(small?y-53:foeY(e)+6)+sin(t*2+e.id)*(small?4:8)
    titanic(e.form,cx,cy,body,sin(e.punch/.47*PI))
    if(e.ward>0){
     oval(cx,cy,280*body,344*body,'#6ad9ff2a','#b3faff',5)
     oval(cx,cy,265*body,325*body,null,'#4fbafaac',3)
    }
    if(e.hit>0)shine(cx,cy,body*140,'#ff9942',.44)
    if(small){
     hpbar(x,y+1,e.hp/e.max,true)
     txt(e.stun?'定身':e.silence?'封技':e.form===4?'先锋 '+(e.types||0)+'/3':'先锋',x,y-105,17,gold,4)
     if(e.shield>0)oval(x,cy,52,55,'#63eeff33','#68f5ff',3)
    }
    continue
   }
   if(aerial(e))y-=44+8*sin(t*6+e.id)
   let s=mobSize(e)
   trans(()=>{
    if(g.hidden(e))ctx.globalAlpha=.32
    mobActor(e,x,y,s)
   })
   if(k===26||e.plates||g.hidden(e)||e.silence||e.revive||e.venom||e.wet||e.burn||e.stun||e.debt||e.seal||e.curse||e.light){
    let a=k===26?(e.types||0)+'/3':e.plates?'甲'+e.plates:g.hidden(e)?'隐':e.stun?'停':e.seal?'断':e.silence?'封':e.revive?'生':e.debt?'债':e.venom?'毒'+e.stacks:e.wet?'湿':e.burn?'燃':e.curse?'逆':'明'
    rect(x-26,y-113,52,27,13,'#151737ed');txt(a,x,y-100,19,k===26&&e.types<3?'#ff7eb9':'#9ffff6')
   }
   if([36,38,39].includes(k)&&!e.silence&&!e.stun&&e.ability/g.attackTempo<2.5){
    rect(x-39,y-38,79,28,9,'#1b2449',k===36?'#95edff':'#ffc074',2)
    txt(({36:'封怒',38:'猎杀',39:'迟滞'})[k]+' '+ceil(e.ability/g.attackTempo),x,y-24,18,cream)
   }
   if(e.slow>0)for(let j=0;j<3;j++)sparkle(x+sin(t*3+j*2)*36,y-45+j*13,10,.95,'#a6faff')
   if(e.shield>0)oval(x,y-65,48,68,'#63eeff33','#68f5ff',3)
   if(e.hp<e.max)hpbar(x,y-s*230,e.hp/e.max,true)
   if(e.elite)poly([[x+32,y-58],[x+41,y-48],[x+32,y-38],[x+23,y-48]],gold,K,2.5)
  }
 }
 if(!g.vortex&&!fog){
  if(g.lord||g.omen)drawLord(g)
  if(!g.release&&(g.divine||g.lords.some(e=>e.sentence>0)))drawDivinity(g)
 }
 for(let o of g.shots){
  const angle=o.k===6?Math.atan2(o.endy-o.sy-485*cos(o.t*PI),o.endx-o.sx):Math.atan2(o.y-o.sy,o.x-o.sx)
  if(!heavyScene)shine(o.x,o.y,42,materials[sigOf(o.k)[0]],.84)
  flight(o.k,o.x,o.y,angle,t*3+o.x/144)
 }
 if(!g.release)effects(g)
 if(fog){
  // Keep targeting and the player's pieces legible on top of the enemy veil.
  drawFog()
  for(let row=0;row<5;row++)waveMarker(g,row)
  placementPreview(g)
  for(const p of g.plants)if(p.c>=FOG_COL){
   if(p!==g.divine)shadow(p.x,p.y,.82)
   boardPlant(g,p)
  }
  if(!g.release&&!g.vortex&&g.divine)drawDivinity(g)
 }
 if(g.vortex){
  drawStarfall(g,g.vortex)
  if(g.lord||g.omen)drawLord(g)
  if(g.divine||g.lords.some(e=>e.sentence>0))drawDivinity(g)
 }
 for(let i=0;i<g.alerts.length;i++){
  const a=g.alerts[i],y=xy(a.r,0)[1]-43
  let same=0
  for(let j=0;j<i;j++)if(g.alerts[j].x===a.x&&g.alerts[j].r===a.r)same++
  const x=a.x+43-(same%3)*48,cy=y-19+43*floor(same/3)
  oval(x,cy,24+sin(t*16)*2,21+sin(t*16)*2,'#b90d29e8','#fff6bb',3)
  txt((a.t/g.attackTempo).toFixed(1),x,cy,21,cream,3,'#671322')
 }
 if(g.howling)for(let i=0;i<24;i++){let y=281+i*23,x=1560-((t*632+i*323)%1680);line(x,y,x+103,y-10,'#fffacf66',3)}
}
function cards(g){
 panel(16,16,196,143,21)
 img('bolt',58,61,.94);num(Math.floor(g.energy),136,62,min(51,195/String(floor(g.energy)).length),gold,5)
 if(g.elite){heart(58,119,true);txt(g.plants.length+'/16 株',137,119,22,gold)}else for(let j=0;j<3;j++)heart(66+j*48,119,j<g.hp,1.02)
 for(let slot=0;slot<7;slot++){
  let k=g.deck[slot],x=227+slot*131,y=15,d=allies[k],sel=choose===k
  const locked=!unlock(g.n,k,g.owned),can=g.cd[k]<=0&&g.energy>=d[2]&&!(k===SLAYER&&(g.terminus||g.divine))&&(!instant(k)||g.running)
  const hover=zone('card'+slot,x,y,122,153,()=>selectCard(k))
  y+=sel?-5:hover?-3:0
  rect(x,y+6,122,144,18,'#111e39',K,5)
  rect(x,y,122,144,18,grad(y,144,...locked?['#637891','#293c5a']:[kinds[k], '#263651']),sel?'#fff476':K,sel?7:5)
  rect(x+5,y+5,112,134,14,null,hover?'#fff':'#fffad65a',2)
  if(locked){
   icon('lock',x+61,y+57,1.36,'#a4bed6')
   txt('待进化',x+61,y+115,22,'#dbeaff')
  }else{
   oval(x+60,y+51,44,40,'#131e354c')
   gardenActor(k,x+62,y+88,.514,t+.28*k)
   txt(d[0],x+61,y+94,22,cream,5)
   rect(x+18,y+108,86,32,12,'#172139');img('bolt',x+39,y+124,.39)
   num(d[2],x+73,y+125,k===SLAYER?20:25,can?cream:'#ff9379')
   if(!can)rect(x+2,y+2,118,140,16,'#10102357')
   if(k===SLAYER&&g.terminus){
    rect(x+6,y+29,110,52,11,'#350e20f5','#ff785d',2)
    txt('终焉封锁',x+61,y+45,22,'#ffc681',3)
    txt(g.n===30?'剩余 '+g.endWaves+' 波':'至本关结束',x+61,y+67,17,cream)
   }else if(k===SLAYER&&g.divine){
    rect(x+9,y+43,104,40,12,'#28102de5');txt('已降临',x+61,y+63,23,gold,3)
   }else if(g.cd[k]>0){
    let h=clamp(g.cd[k]/d[3])*119
    rect(x+3,y+140-h,116,h,11,'#1418329e')
    num(ceil(g.cd[k]),x+61,y+63,45,'white',6)
   }
   oval(x+18,y+18,15,15,K);num(slot+1,x+18,y+18,19)
  }
 }
 panel(1148,16,433,141,21)
 for(let [id,x,fn,sym] of [
  ['speed',1199,()=>speed=speed%3+1,(x,y)=>num(speed+'×',x,y,26)],
  ['audio',1276,mute,'audio'],['screen',1353,fullscreen,'screen'],['pause',1532,()=>{modal='pause'},'pause'],
  ['info',1430,()=>{watchId=-1;modal='watch'},(x,y)=>num('?',x,y,34)]])roundBtn(id,x,61,fn,sym,29)
 const w=g.wave+(g.running||g.result?0:1)
 if(g.n===30){
  const part=waveOf(w)
  txt('第 '+roundOf(w)+' 轮',1215,118,24,gold,0,K,'center',900,113)
  for(let j=1;j<=5;j++){
   const x=1272+36*(j-1)
   rect(x,106,30,22,6,j<part?'#9cdb47':j===part?(j===5?'#ff526b':gold):'#132237',j===part?cream:K,2)
   if(j===5)star(x+15,117,9,j===part?cream:'#ff7182',null,5,.48)
  }
  txt(part+' / 5 波',1511,118,22)
 }else{
  txt('第 '+(g.n+1)+' 关',1216,118,24,cream)
  meter(1281,106,169,21,((w-1)+clamp(g.waveTime/max(.01,g.due)))/g.def[4],g.boss?'#ff5361':'#9cdb47')
  txt(w+' / '+g.def[4]+' 波',1511,118,21)
 }
}
function hud(g){
 cards(g)
 let prep=!g.running&&!g.result
 rect(25,179,453,55,20,'#17223aeb',K,3)
 txt((g.elite?'极限':g.n===30?'∞':String(g.n+1).padStart(2,'0'))+'   '+(g.terminus||g.n===30?g.site:g.def[0]),50,207,26,gold,0,K,'left')
 if(prep)tile('repack','重选卡组',305,185,156,40,()=>repack(g),false,gold,21)
 else txt(g.practice?'演练 · '+g.kills:('击破  '+g.kills),447,207,23,cream,0,K,'right')
 if(prep)btn('go','开 战',1431,204,240,67,launch,'orange','play',34)
 else tile('fusion','联合进化  U',1312,180,241,54,()=>openFusion(g),unions.some(u=>u.parents.every(k=>g.deck.includes(k))&&rowsFor(g,u).some(s=>!s.reason)),gold,24)
 if(g.lord||g.omen)lordHud(g)
 else if(g.boss){
  const n=g.bosses.length
  g.bosses.forEach((boss,i)=>{
   const w=780/n,x=497+i*w,active=boss.ward>0
   rect(x,179,w-5,56,15,K)
   let name=bossNames[boss.form]+(boss.form===4?' '+(boss.types||0)+'/3':'')
   if(active)name+='  盾 '+ceil(boss.ward)+'s'
   txt(name,x+(n===1?121:(w-5)*.5),n===1?207:196,n===1?23:19,active?'#a3efff':cream,0,K,'center',900,n===1?223:w-16)
   meter(x+(n===1?244:13),n===1?194:210,n===1?505:w-30,n===1?27:14,boss.hp/boss.max,active?'#56d4ff':'#fd3670')
  })
 }else if(choose>=0){
  let d=allies[choose]
  rect(497,179,782,55,18,'#171a32e8')
  txt((siteHint(choose,g.terminus?-1:g.region)||d[1])+'  ·  '+d[6],888,206,23,cream,0,K,'center',700,745)
 }else{
  rect(497,179,782,55,18,'#171a32df')
  txt(g.terminus?'九格深坑无法种植  ·  '+(g.n===30?'剩余 '+g.endWaves+' 波':'终焉持续至本关结束'):g.n===30?pressureText(prep?endlessStats(g.wave+1):g.scaling):rules[g.mod]+(prep?'   ·   红色骷髅标记首批来敌':'   ·   点击植物升阶或回收'),888,206,24,cream,0,K,'center',800,749)
 }
 let m=prep?(g.n===0?'可直接开战，也可先在中间三路种火百合':'可直接开战，也可先布阵  ·  回收植物不返还能量'):(g.buff>0?'全线怒放中  ·  '+ceil(g.buff)+' 秒':g.mod==='ice'&&g.freeze>=0?'冰风来袭！第 '+(g.freeze+1)+' 列已被冻结':g.howling?'强风来袭！敌人正在加速':g.alert?'重拳警报！红色区域即将遭到轰炸':(g.rage>=100&&g.lockout<=0?'怒气已满！点击怒放或按空格发动':'数字选卡   ·   右键取消   ·   点击植物升阶   ·   空格怒放'))
 if(g.n===0&&prep&&choose!==0)m='点右上角「开战」即可开始  ·  红色骷髅标出首批来敌'
 if(g.n!==0&&prep&&choose>=0)m=rules[g.mod]+(g.n>=5?'   ·   用三种植物在 6 秒内交叉命中三相甲':'    ·    回收植物不返还能量')
 if(g.elite&&prep)m='极限挑战   ·   敌人强化，最多同时部署 16 株，不能漏过任何敌人'
 if(!prep&&g.mod!=='end'&&g.mobs.some(e=>!inFog(g,e)&&e.k===26&&(e.types||0)<3)){
   m='三相甲记忆 6 秒  ·  单一攻击无效，两种造成 35%，三种完全破甲'
 }
 for(const boss of g.bosses)if(boss.immune!==undefined)m='万相裁决者当前免疫「'+allies[boss.immune][0]+'」   ·   轮换火力'
 if(prep&&g.n===28)m='碎星脉冲 · 石块每 14 秒封锁左右各两格，花 35 能量清理'
 if(prep&&g.n===29)m='同源诅咒 · 48 秒后，数量最多的攻击植物会被周期性封技，提前净化可抵挡'
 if(g.curseCells.length)m=(g.n===28?'石块封锁 · 清除石块可解除威胁':'同源诅咒 · 紫色格即将受伤并被封技')+'   ·   '+g.pulseTime.toFixed(1)+' 秒'
 if(g.n===30&&g.running&&g.rest>0)m='下一波将在 '+(1.6-g.rest).toFixed(1)+' 秒后到达  ·  '+(g.waveInRound===4?'末波首领来袭':'本轮第 '+(g.waveInRound+1)+' 波')
 if(g.alert)m=(g.alerts.length>1?g.alerts.length+' 处预警   ·   ':'')+['横向重击','吞金冲击','整列封技','冻结整路','裁决重击','孢子寄生'][g.alert.f]+'   ·   '+(g.alert.t/g.attackTempo).toFixed(1)+' 秒后命中红色区域'
 if(g.rageIce)m='怒放冻结 '+g.rageIce.toFixed(1)+' 秒   ·   回春笋立刻解冻，怒芽椒周期解冻'
 if(prep&&g.n===30)m=habitatLine(g.region)+'   ·   第 5 波迎战 '+finalBossCount(g)+' 位首领'
 if(g.omen)m='未知魔王将至   ·   5 秒内用至少三种植物集火   ·   魔王越线扣一颗心'
 if(g.lord)m=monarchs[g.lord.lordId].brief+'   ·   近 5 秒命中 '+lordTypes(g.lord,g.time)+' 种   ·   每击上限 2%  /  每秒 6%   ·   越线扣一颗心'
 if(g.lords.length>1)m=g.lords.length+' 位魔王同场  ·  点击各自血条查看权柄  ·  每位越线扣一颗心'
 if(!prep&&g.divine&&!g.release&&g.divine.form!=='watch'){
  const p=g.divine
  m=({beam:'死线激光  ·  全军恐惧',wrath:'降维打击  ·  敌军入场即受击',sleep:'神明沉睡  ·  友军恢复行动'})[p.form]+'  '+ceil(p.remaining)+' 秒'+(g.lord?'    /    魔王越线扣一颗心':'')
 }
 if(navigator.maxTouchPoints&&m.startsWith('数字选卡'))m='轻触卡片后点草格种植，也可以拖放卡片   ·   再点卡片取消'
 if(g.vortex)m='星坠  ·  '+(g.lord?'魔王移速 1%  ·  每秒流失 16% 最大生命':'全场引力  ·  敌军入场即被捕获')+'  '+(ceil((STARFALL_TIME-g.vortex.age)*10)/10).toFixed(1)+' 秒'
 if(g.forming)m='星坠  ·  '+(g.vortex.formation.time<1.15?'锁链回卷':'神眼坍缩')
 if(g.release)m='弑神者·解  ·  四链尽断'
 if(g.terminus)m=endDuration(g)+'    /    '+(g.lord?'魔王护甲归零，限伤仍有效，越线扣一颗心':rules.terminus)
 if(choose===SLAYER)m='点击 3×3 空地的中心  ·  消耗 '+allies[SLAYER][2]+' 体力  ·  全场唯一，不可升阶'
 if(toastT>0)m=toast
 rect(271,839,1058,51,24,'#101e34db')
 txt(m,800,865,23,toastT>0?gold:'#fffad8',0,K,'center',700,1026)
 if(!prep){
  let a=!g.rageIce&&g.rage>=100&&g.lockout<=0,xx=1503,yy=810
  zone('ult',1412,734,180,160,ult)
  if(a)shine(xx,yy,149,'#ffad35',.83)
  oval(xx,yy,73,73,a?'#fc7225':'#1f3554',K,6)
  oval(xx,yy,63,63,null,'#687ba0',10)
  path(()=>ctx.arc(xx,yy,63,-PI/2,T*g.rage/100-PI/2),null,g.rageIce?"#6cecff":gold,10)
  txt(g.rageIce?'冰封':'怒放',xx,yy-13,28,g.rageIce?'#76ecff':cream,5)
  num(g.rageIce?ceil(g.rageIce)+'s':g.lockout>0?ceil(g.lockout)+'s':a?'GO!':Math.floor(g.rage)+'%',xx,yy+21,28,gold)
 }
 if(bannerT>0){
  trans(()=>{ctx.globalAlpha=clamp(bannerT*4);img('slash',800,380,.59,.57,-.051,.92);txt(banner,800,377,47,cream,7,K)})
 }
}

function dismiss(){modal='';focus=null;pausedAuto=false}
function overlay(g){
 hot=[]
 const exit=()=>map(chapter(g.n)),retry=()=>openCollection(g.n,g.elite,g.practice,g.deck)
 rect(0,0,1600,900,0,'#08122bb5')
 if(modal==='intro'){entrance(g);return}
 if(modal==='between'){interlude(g);return}
 if(modal==='fusion'){fusionPanel(g);return}
 if(modal==='lords'){lordPanel(g);return}
 if(modal==='watch'){watchPanel(g);return}
 if(modal==='end'){
  let ok=g.result==='win',n=g.n,q=t-ended
  if(ok){shine(800,425,700,'#facc51',.44);img('rays',800,450,1.21,1.21,t*.12,.19);seeds()}
  panel(382,151,836,603)
  heading(ok&&g.elite?'极限通关！':ok?(n===29?'全线告捷！':'守住了！'):g.invader!==null?'魔王攻入庭院':n===30?'无尽战报':'防线失守',800,168,686)
  if(ok&&g.elite){img('crown2',800,375,1.76);sparkle(878,285,32)}else if(ok){
   for(let j=0;j<3;j++){
    let x=800+145*(j-1),y=325+(j===1?-20:8),on=j<g.hp&&q>.16*j
    star(x,y,on?69:61,on?gold:'#485774',K,5,.54,7)
    if(on)sparkle(x-16,y-21,18)
   }
  }else if(n!==30)img('bad',800,323,1.1)
  else if(g.invader!==null){
   const m=monarchs[g.invader]
   lordActor(m.id,554,409,.66)
   txt(m.name+' 突破第 '+(g.invaderRow+1)+' 路',893,301,39,m.color,5)
   txt(waveLabel(g.wave)+'   ·   失去最后一颗心',893,372,25,cream)
  }
  else txt(waveLabel(g.wave),800,317,60,gold,6,K,'center',900,710)
  txt(g.def[0]+'   ·   击破 '+g.kills+'   ·   '+Math.round(g.time)+' 秒',800,447,32)
  let nxt=allies.find(d=>d[5]===n+2)
  let m=n===30?'无尽最高纪录   '+waveLabel(save.best)+'  /  累计 '+save.best+' 波':!ok?'试着在前排放卫士，再强化后排火力':n===29?'30 关通关！共收集 '+totalStars()+' / 90 星':n===5?'解锁无尽挑战！可从主菜单进入':nxt?'下关解锁  ·  '+nxt[0]+'  /  '+nxt[1]:'剩余 '+g.hp+' 颗心，获得 '+g.hp+' 星'
  if(g.elite)m=ok?'获得极限皇冠  ·  已收集 '+save.crowns.filter(Boolean).length+' / 30':'先升级后排输出，给爆裂果留好能量'
  if(g.practice)m='自由演练  ·  本局不记录星数'
  if(!ok&&!g.practice&&g.n>=5&&g.n<30)m='建议让三种火力交叉覆盖，并为特殊敌人预留反制位'
  txt(m,800,517,27,gold)
  if(!dbOK)txt('浏览器禁止存储，本次进度仅在关闭前有效',800,564,20,'#ffbaa4')
  btn('quit','关卡地图',608,646,278,75,exit,'blue','map')
  btn('forward',ok&&(g.elite||g.practice)?'再次挑战':ok&&n!==29?'下一关':ok?'返回首页':'重新挑战',972,646,326,75,ok&&!g.elite&&!g.practice?(n===29?home:()=>start(n+1)):retry,'orange','play')
  return
 }
 if(modal==='unit'){
  let p=focus,d=allies[p.k],ready=p.lv<3&&g.energy>=g.price(p)
  panel(353,199,894,493)
  roundBtn('close',1195,250,dismiss,'x',29)
  if(p===g.divine){
   trans(()=>{ctx.translate(531,365);ctx.scale(.65,.65);giantIris({...p,x:0,y:39})})
   p.chains.forEach((hp,i)=>{
    const x=531+(i%2?1:-1)*(i<2?107:116)
    txt(hp>0?ceil(hp):'已断',x,i<2?244:469,20,hp>p.chainMax*.35?cream:'#ff8975',4)
   })
  }
  else plant(p.k,527,480,1.32,t,0,true)
  if(p===g.divine)txt('弑神者  /  锁链 '+p.chains.filter(Boolean).length+'  ·  '+ceil(p.hp)+' 生命',699,246,29,gold,4,K,'left')
  else txt(d[0]+'   '+p.lv+' 阶',710,295,39,kinds[p.k],5,K,'left')
  if(p!==g.divine)txt('生命   '+ceil(p.hp)+' / '+p.max,710,353,26,cream,0,K,'left')
  let stat=action(p.k).label+(passive(p.k)?'  ·  被动':p.k===73?'  ·  每波结算':'  ·  间隔 '+Math.round(100*stats[p.k][0]/cycleSpeed(p))/100+' 秒')+(p.boost>1?'   ·   金格加成':'')+'  '+siteHint(p.k,g.terminus?-1:g.region)
  if(p===g.divine)stat='蓄势等敌群，开启引击让锁链替本体受袭。'
  else if(g.terrified)stat='恐惧中  ·  攻速为 0'
  txt(stat,710,403,24,gold,0,K,'left',800,502)
  txt(p.lv<3?p===g.divine?'每根锁链 '+CHAIN_HP+' 生命，全部断裂触发「弑神者·解」。':utility.has(p.k)?'升阶提高生命与施法速度':passive(p.k)?'升阶提高生命上限并回满生命':'升阶回满生命，提升基础数值':'已达到最高阶',710,455,p===g.divine?21:24,mint,0,K,'left',800,500)
  if(p===g.divine){
   tile('holdFire',p.hold?'蓄势 · 已开':'蓄势 · 已关',709,297,212,65,()=>{p.hold=!p.hold},!!p.hold,gold,24)
   tile('lure',p.lure?'引击 · 已开':'引击 · 已关',948,297,212,65,()=>{p.lure=!p.lure},!!p.lure,'#ffa176',24)
   txt('爆炸抹杀敌我全体与魔王，九格化为深坑。全场唯一，不可升阶。',800,505,22,'#ffbd8e',0,K,'center',800,832)
  }else txt(d[6],800,505,22,cream,0,K,'center',700,832)
  btn('sell','回收 · 不返能量',599,577,332,89,()=>{modal='confirmSale'},'blue','',28)
  if(p===g.divine)btn('dismissUnit','返回战场',996,577,332,89,dismiss,'green')
  else btn('upgrade',p.lv===3?'已满阶':'升阶  '+g.price(p),996,577,332,89,()=>{if(g.upgrade(p))dismiss();else if(p.lv<3)hint('能量不足')},ready?'green':'gray',p.lv<3?'bolt':'')
 }else if(modal==='confirmSale'){
  panel(437,242,726,401);heading('确认回收',800,264)
  txt('移除「'+allies[focus.k][0]+'」并腾出'+(focus===g.divine?'这九格':'这一格')+'？',800,380,29)
  txt(focus===g.divine?'回收不返还体力，也不会触发黑洞。':'回收不会返还任何能量，升阶费用也会损失。',800,445,24,'#ffb393')
  btn('cancelSell','保留',644,544,242,72,dismiss,'green')
  btn('sellNow','确认移除',948,544,255,72,()=>{g.sell(focus);dismiss()},'pink')
 }else if(modal==='rock'){
  panel(440,253,720,376);heading('清理障碍',800,272)
  txt('花费 35 能量移开石块，腾出一格阵地。',800,390,29)
  btn('dismiss','取消',644,513,210,70,dismiss)
  btn('clear','清理  35',942,513,257,70,()=>{if(g.clear(focus))dismiss();else hint('能量不足')},'orange','bolt')
 }else if(modal==='guide'){
  panel(199,106,1202,683);heading('战术手册',800,136)
  let a=[['本关','「'+g.def[0]+'」  '+rules[g.mod]],['防守',g.n===30?'魔王越线扣一颗心，安魂萤无法拦截。第 16 轮起可同时出现多位魔王。':'敌人从右侧进攻，漏过一个扣一颗心。三相哨卫需 6 秒内用三种植物命中。'],['部署','点卡再点地面，或拖放植物。开战后每秒回复能量，击败敌人也有奖励。'],['强化','点场上植物可升阶并回满生命。回收不返能量，同路亲本可按 U 进化。'],['怒放','击杀积攒怒气。按空格发动全屏伤害，瞬间恢复生命，加速 3 秒。冰巫可打断。'],['操作','1–7 选卡，右键取消，回车开战，P 暂停，F 全屏，M 静音。']]
  a.forEach(([title,v],j)=>{txt(title,307,230+j*70,27,gold);txt(v,386,230+j*70,25,cream,0,K,'left',700,944)})
  btn('back','返回战场',800,693,320,77,dismiss,'green','play')
 }else{
  panel(488,121,624,660);heading('战斗暂停',800,155,536)
  txt(g.def[0]+'   ·   '+(g.n===30?waveLabel(g.wave+(g.running?0:1)):g.running?'第 '+g.wave+' 波':'准备中'),800,259,29)
  btn('resume','继续战斗',800,357,390,79,dismiss,'orange','play')
  if(g.n===30){
   txt(runStored?'进度已自动保存，退出后可从首页继续':'浏览器存储不可用，关闭页面会丢失进度',800,459,25,runStored?mint:'#ff9d85')
   txt('魔王越线扣一颗心，战败后本局存档清除',800,500,20,cream)
  }else btn('retry','本关重来',800,464,390,74,retry)
  btn('quit','关卡地图',800,566,390,74,exit,'blue','map')
  btn('return',g.n===30&&runStored?'保存并返回首页':'返回首页',800,664,390,70,home,'blue','home')
  musicBar(800,742,510)
 }
}
function pause(){
 if(page!=='battle'||modal==='end'||modal==='between')return
 if(modal)dismiss();else modal='pause'
}
// A rotated surface also works in browsers without the fullscreen / orientation APIs.
const frame=document.getElementById('frame'),surface=document.getElementById('surface')
let turned=false
function fitSurface(){
 const w=frame.clientWidth,h=frame.clientHeight
 if(w>=h)turned=false
 const z=turned?min(h/1600,w/900):min(w/1600,h/900)
 frame.classList.toggle('turned',turned)
 surface.style.cssText='width:'+z*1600+'px;height:'+z*900+'px;transform:'+(turned?'rotate(90deg)':'none')
 down=null;drag=false;pointer={x:-1,y:-1}
}
document.getElementById('rotate').onclick=()=>{turned=true;fitSurface();wake()}
new ResizeObserver(fitSurface).observe(frame)
fitSurface()
function touchTarget(point){
 const direct=target(point)
 if(direct)return direct
 const margin=min(29,7*1600/surface.clientWidth)
 let best=margin,near=null
 for(const a of hot){
  if(a.id==='lawn')continue
  const d=Math.hypot(max(0,a.x-point.x,point.x-a.x-a.w),max(0,a.y-point.y,point.y-a.y-a.h))
  if(d<best){near=a;best=d}
 }
 return near
}
function coords(e){
 let r=canvas.getBoundingClientRect()
 if(turned)return {x:(e.clientY-r.top)*1600/r.height,y:(r.right-e.clientX)*900/r.width}
 return {x:(e.clientX-r.left)*1600/r.width,y:(e.clientY-r.top)*900/r.height}
}
function press(e){
 if(e.button!==0||!inCanvas||e.isPrimary===false)return
 e.preventDefault();canvas.focus();wake()
 pointer=coords(e);drag=false
 down=e.pointerType==='touch'?touchTarget(pointer):target(pointer)
 if(!down)return
 down.pos=pointer;down.view=page;down.modal=modal
 if(down.id==='musicBar')adjustScore(pointer.x,down)
 try{canvas.setPointerCapture(e.pointerId)}catch{}
}
canvas.addEventListener('pointerdown',press)
canvas.onpointermove=e=>{
 if(e.isPrimary===false)return
 pointer=coords(e)
 if(down?.id==='musicBar'&&down.modal===modal&&down.view===page)adjustScore(pointer.x,down)
 if(down?.id.startsWith('card')&&Math.hypot(pointer.x-down.pos.x,pointer.y-down.pos.y)>(e.pointerType==='touch'?32:12)&&!drag){
  let k=Number(down.id.slice(4));drag=true;choose=-1;selectCard(match.deck[k])
 }
}
canvas.onpointerup=e=>{
 if(e.isPrimary===false)return
 pointer=coords(e)
 let a=down;down=null
 if(!a||a.view!==page||a.modal!==modal)return
 if(drag){let cell=fieldCell();if(cell&&choose>=0)fieldClick(...cell);drag=false}
 else if(e.pointerType==='touch'&&page==='draft'&&a.id.startsWith('pick')&&abs(pointer.x-a.pos.x)>128&&abs(pointer.x-a.pos.x)>abs(pointer.y-a.pos.y)){
  hot.find(b=>b.id===(pointer.x<a.pos.x?'pgR':'pgL'))?.fn()
 }else if(inside(a.x,a.y,a.w,a.h)||e.pointerType==='touch'&&touchTarget(pointer)?.id===a.id){
  if(!a.id.startsWith('listen'))sfx('tap');a.fn()
 }
 checkpoint()
 if(e.pointerType!=='mouse')pointer={x:-99,y:-99}
}
canvas.onpointercancel=()=>{down=null;drag=false}
canvas.onpointerleave=()=>{pointer={x:-99,y:-99}}
canvas.oncontextmenu=e=>{e.preventDefault();if(recognition)return;if(!modal)choose=-1;else if(modal==='intro')skipEntry();else if(modal!=='end'&&modal!=='between')dismiss()}
window.onkeydown=e=>{
 if(recognition){if((e.key==='Enter'||e.key===' ')&&!e.repeat)acceptRecognition();return}
 if(!inCanvas||e.repeat||e.ctrlKey||e.altKey||e.metaKey)return
 wake()
 let k=e.key.toLowerCase()
 if(k==='m')mute()
 else if(k==='n')volumeStep('musicLevel')
 else if(k==='v')volumeStep('fxLevel')
 else if(k==='f')fullscreen()
 else if(page==='lordBook'){
  if(k==='escape')page='draft'
  if(k==='arrowleft'||k==='arrowright')lordPage=(lordPage+(k==='arrowleft'?11:1))%12
 }
 else if(page==='news'){
  if(k==='escape')home()
  if(k==='arrowleft'||k==='arrowright'){e.preventDefault();turnBulletin(k==='arrowleft'?-1:1)}
 }
 else if(page==='divineFilm'){
  if(k==='escape')closeDivineFilm()
  if(k===' '){e.preventDefault();toggleDivineFilm()}
  if(k==='arrowleft'||k==='arrowright'){e.preventDefault();switchDivineFilm(divineView===2?3:2)}
 }
 else if(page==='draft'){
  if(k==='escape'){if(replaceWith!==null)replaceWith=null;else exitDraft()}
  if(k==='enter'&&packing)deploy()
 }else if(page==='battle'){
  if(modal==='intro'){if(['escape','enter',' '].includes(k)){e.preventDefault();skipEntry()}return}
  if(modal==='between'){if(k==='enter')repack(match);return}
  if((match.release||match.forming)&&!modal){if(k==='escape'||k==='p')pause();return}
  if(k==='u'&&(!modal||modal==='fusion')){if(modal)dismiss();else openFusion(match)}
  else if(k==='escape'||k==='p'){
   if(k==='escape'&&!modal&&choose!==-1)choose=-1
   else pause()
  }else if(!modal){
   if(k>='1'&&k<='7')selectCard(match.deck[+k-1])
   if(k==='enter')launch()
   if(k===' '){e.preventDefault();ult()}
  }else if(k==='enter'&&modal==='end'){
   let g=match
   if(g.result!=='win'||g.elite||g.practice)openCollection(g.n,g.elite,g.practice,g.deck)
   else if(g.n===29)home()
   else start(g.n+1)
  }
 }else if(k==='escape')home()
 else if(page==='home'&&k==='enter')start(topStage())
}
window.addEventListener('keydown',e=>{
 if(!e.repeat&&['enter',' ','escape','p','P'].includes(e.key))checkpoint()
})
document.addEventListener('visibilitychange',()=>{
 if(document.hidden){
  checkpoint();pauseScore();ac?.suspend()
  if(page==='battle'&&match.running&&!modal){modal='pause';pausedAuto=true}
 }else if(ac&&save.sound)wake()
})
let last=0,carry=0
function loop(ms){
 const dt=clamp((ms-last)/1000,0,.09)
 last=ms;t+=dt;hot=[];toastT=max(0,toastT-dt);fadeIn=max(0,fadeIn-dt)
 mapMusic(dt)
 positionSearch()
 if(page==='battle'&&!match.running&&!match.result){warmOne();warmPoses()}
 if(page==='home')titleScreen()
 else if(page==='listening')listeningRoom()
 else if(page==='lordBook')lordPanel()
 else if(page==='news')bulletinScreen()
 else if(page==='draft')planning()
 else if(page==='divineFilm')divineTheatre()
 else if(page==='map')mapScreen()
 else if(page==='book')bookScreen()
 else{
  const g=match
  if(!modal&&!recognition){
   shake=max(0,shake-dt);bannerT=max(0,bannerT-dt)
   if(g.running){
    carry+=dt*(g.release||g.forming?1:speed)
    while(carry>=1/60&&g.running&&!recognition){carry-=1/60;g.tick(1/60)}
    if(g.result)finish()
    else if(g.n===30&&(!g.running||t>=nextWrite||resumeSlot?.wave!==g.wave))checkpoint()
   }else g.fx=g.fx.filter(f=>(f.t+=dt)<f.life)
  }
  zone('lawn',181,256,1168,575,()=>{let p=fieldCell();if(p)fieldClick(...p)})
  trans(()=>{if(shake>0)ctx.translate(sin(110*t)*shake*33,cos(94*t)*shake*24);drawStage(g)})
  hud(g)
  if(g.forming)hot=hot.filter(x=>['pause','audio','screen'].includes(x.id))
  if(g.release){hot=[];releaseCinema(g)}
  if(modal)overlay(g)
 }
 if(toastT>0&&(page!=='battle'||modal)){
  if(page==='draft')ctx.translate(0,-125)
  let w=max(325,toast.length*27+60)
  rect(800-w/2,817,w,62,21,'#161930ed',K,4)
  txt(toast,800,849,25,gold)
  if(page==='draft')ctx.translate(0,125)
 }
 if(!runStored&&activeRun()){
  rect(521,844,558,51,17,'#731f3b',K,3)
  txt('保存失败  ·  关闭页面可能丢失进度',800,869,24,cream)
 }
 if(fadeIn>0)rect(0,0,1600,900,0,'rgba(12,17,38,'+clamp(fadeIn*3)+')')
 if(recognition)drawRecognition()
 canvas.style.cursor=target(pointer)?'pointer':'default'
 requestAnimationFrame(loop)
}
Promise.all(Object.values(atlas).map(async a=>{
 let im=new Image();im.src='data:image/webp;base64,'+a[4];await im.decode();a[4]=im
})).then(()=>{
 const sl=atlas.slash,mask=document.createElement('canvas')
 mask.width=sl[4].naturalWidth;mask.height=sl[4].naturalHeight
 const m=mask.getContext('2d');m.drawImage(sl[4],0,0);m.globalCompositeOperation='source-in';m.fillStyle=K;m.fillRect(0,0,mask.width,mask.height);sl[4]=mask
 document.getElementById('loading').remove()
 inCanvas=true;checkRecognition()
 requestAnimationFrame(loop)
}).catch(err=>{document.getElementById('loading').innerText='无法载入图像，请使用新版浏览器。';console.error(err)})

