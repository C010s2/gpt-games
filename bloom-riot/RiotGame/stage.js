// Fixed-size sheets store painted poses. Motion, recoil, jaw thrust and damage marks
// remain continuous. Only the combat view uses the sheets.
const poses=new Map(),sheets=[]
const poseW=182,poseH=178,poseCap=576
let nextPose=0,heavyScene=false,paintBudget=4
function spritePose(key,paint,x,y,width,height){
 let slot=poses.get(key)
 if(!slot&&width&&heavyScene&&paintBudget<=0){
  const base=key-key%10,phase=key%10
  for(const n of [7,1,6,2,5,3,4]){
   slot=poses.get(base+(phase+n)%8)
   if(slot)break
  }
 }
 if(!slot){
  if(width)paintBudget--
  const i=nextPose++%poseCap,page=floor(i/36)
  if(!sheets[page]){
   const tex=document.createElement('canvas')
   tex.width=poseW*6;tex.height=poseH*6
   sheets[page]={tex,pen:tex.getContext('2d'),keys:[]}
  }
  const a=sheets[page],sx=i%6*poseW,sy=floor(i%36/6)*poseH
  if(a.keys[i%36]!==undefined)poses.delete(a.keys[i%36])
  a.keys[i%36]=key
  const original=ctx
  try{
   ctx=a.pen;ctx.save()
   ctx.clearRect(sx,sy,poseW,poseH)
   ctx.beginPath();ctx.rect(sx+1,sy+1,poseW-2,poseH-2);ctx.clip()
   ctx.translate(sx+poseW/2,sy+poseH-17);paint()
  }finally{ctx.restore();ctx=original}
  slot={tex:a.tex,sx,sy};poses.set(key,slot)
 }
 if(!width)return
 ctx.drawImage(slot.tex,slot.sx,slot.sy,poseW,poseH,x-width/2,y-height*(poseH-17)/poseH,width,height)
}
function gardenActor(k,x,y,s,clock,shot=0){
 const phase=floor(clock*5.3)%8,base=.84
 let w=s/base
 spritePose(k*10+phase,()=>plant(k,0,0,base,phase*.195),x-shot*9,y,w*poseW*(1-.046*shot),w*poseH*(1+.016*sin(clock*4)+.04*shot))

}
function mobActor(e,x,y,s){
 const phase=floor((e.walk%T)*8/T),jaw=max(0,e.bite-.56)*3,shield=e.k===1&&e.hp>e.max*.35
 const key=2000+e.k*20+phase+(shield?10:0),w=s/.55
 const hit=e.hit>0?sin(PI*e.hit/.107):0
 const shove=(e.k===5?3:e.reaction==='heavy'?13:e.reaction==='block'?2:7)*hit
 const jump=(e.k===30?5:2.4)*abs(sin(e.walk))
 spritePose(key,()=>monster(e.k,0,0,.55,T*phase/8,0,0,shield),x+shove-11*jaw,y-jump,w*poseW*(1+.053*jaw+.04*hit),w*poseH*(1-.045*jaw-.06*hit))
}
function sceneEffects(ch){
 if(ch===2){
  path(()=>{for(let i=0;i<(heavyScene?38:91);i++){let y=(i*171+t*732)%984-60,x=(i*327-t*132+30000)%1750;ctx.moveTo(x,y);ctx.lineTo(x-7,y+31)}},null,'#e1ffff60',2)
 }else if(ch===3){
  path(()=>{for(let i=0;i<(heavyScene?36:87);i++){let x=(i*87+sin(i+t)*34)%1610,y=(i*159+t*(40+i%51))%950-25;ctx.moveTo(x+3.2,y);ctx.arc(x,y,3.2,0,T)}},'#ffffffb8')
 }else if(ch===4&&!heavyScene)seeds('#ffb959')
}

function upcoming(g){
 const ids=[]
 for(let a of g.next||[]){
  const k=a.k===7?bossId(g.n===30?(floor((g.wave+1)/5)+4)%6:g.ch):a.k
  if(!ids.includes(k))ids.push(k)
 }
 return ids
}
function prepFromEndless(g){
 packing={n:30,elite:false,practice:false,offset:0,enemies:upcoming(g),run:g}
 page='battle';modal='';choose=-1;focus=null;match=g;carry=0;fadeIn=.13;toastT=bannerT=0
 searchBox.blur();searchBox.style.display='none'
}
function repack(g){
 if(g.n===30)return openCollection(30,false,false,g.deck,g)
 openCollection(g.n,g.elite,g.practice,g.deck)
}
function exitDraft(){
 if(packing?.run?.between){
  const g=packing.run
  prepFromEndless(g);modal='between'
 }else if(packing)map(chapter(packing.n))
 else home()
}
const habitatLine=(b)=>'适生 +25%  '+habitats[b].names+'     ·     受限 −15%  '+habitats[b].averse
function siteHint(k,b){
 const a=affinity(b,k)
 return a===1?'':a>1?(b===3?'耐寒 +25% · 免冻':'适生 +25%'):'受限 −15%'
}
function affinityTag(k){
 const h=habitats.map((a,i)=>affinity(i,k))
 const prefer=h.map((v,i)=>v>1?chapters[i].slice(0,2):'').filter(Boolean)
 const avoid=h.map((v,i)=>v<1?chapters[i].slice(0,2):'').filter(Boolean)
 return [prefer.length?'适生 '+prefer.join('、')+' +25%':'',avoid.length?'受限 '+avoid.join('、')+' −15%':''].filter(Boolean).join('  /  ')
}
function interlude(g){
 panel(141,103,1318,690)
 heading('第 '+g.wave+' 波守住了',799,133,580)
 const ids=upcoming(g),h=habitats[g.region]
 txt('第 '+(g.wave+1)+' 波将前往',807,238,24,mint)
 txt(chapters[g.lastRegion]+'   →   '+chapters[g.region],803,304,49,gold,6)
 txt(h.detail,800,365,26,cream)
 txt(habitatLine(g.region),800,406,23,'#9afde2',0,K,'center',700,1140)
 rect(230,446,1140,118,21,'#15283e',K,3)
 txt('来袭',305,504,23,cream)
 ids.slice(0,12).forEach((k,j)=>{
  const x=412+j*81
  oval(x,505,37,37,'#32445c',isBoss(k)?gold:'#748faf',3)
  hostile(k,x,534,.44)
 })
 if(ids.length>12)txt('+'+(ids.length-12),1344,507,22,gold)
 txt(g.plants.length+' 株留场   ·   '+floor(g.energy)+' 能量   ·   '+g.hp+' 颗心   ·   植物等级、生命、冷却保留',800,608,25)
 btn('keepDeck','保留卡组',561,699,374,85,()=>{prepFromEndless(g);beginEntry(g)},'blue','play',31)
 btn('redraft','重新选卡',1039,699,374,85,()=>repack(g),'orange','book',33)
}
let intro=null
function beginEntry(g){
 const ids=g.n===30?upcoming(g):[...new Set([...packing.enemies.filter(isBoss),...upcoming(g),...packing.enemies])]
 warmScore(g,ids);preloadActors(g,ids)
 intro={start:t,length:g.wave>0?2.35:3.34,ids,phase:0}
 modal='intro';shake=0;carry=0;bannerT=toastT=0
}
function skipEntry(){modal='';intro=null;carry=0;fadeIn=0}
function entrance(g){
 const e=intro
 if(!e){skipEntry();return}
 const q=clamp((t-e.start)/e.length),ease=x=>{x=clamp(x);return x*x*(3-2*x)}
 if(q>=1){skipEntry();return}
 hot=[];zone('skipEntry',0,0,1600,900,skipEntry)
 const returnHome=ease((q-.52)/.39),pan=1-returnHome,show=ease(q*6)
 const xShift=365*pan
 const region=g.region
 if(e.phase===0&&q>.08){e.phase++;cue('zEnter',e.ids[0]??0,1350)}
 if(e.phase===1&&q>.63){e.phase++;cue('plant',g.deck[0],290)}
 trans(()=>{
  const scale=1+.175*pan
  ctx.translate(800-xShift,450)
  ctx.scale(scale,scale);ctx.translate(-800,-450)
  ctx.drawImage(backCache.get(region),0,0)
  // The road continues beyond the right boundary of the lawn.
  trans(()=>{ctx.translate(3199,0);ctx.scale(-1,1);ctx.drawImage(backCache.get(region),0,0)})
  sceneEffects(region)
  for(let j=0;j<5;j++){
   for(let col=0;col<8;col++){
    const [x,y]=xy(j,col)
    rect(x-71,y-94,142,111,12,(j+col)%2?'#18372721':'#e6ffdd18','#ffffff66',2)
    const p=g.plantAt(j,col)
    if(p)gardenActor(p.k,x,y,.72+p.lv*.03,t+j*.4)
   }
  }
  let boss=e.ids.find(isBoss),ids=e.ids.filter(k=>!isBoss(k))
  if(!ids.length)ids=[0]
  trans(()=>{
   ctx.globalAlpha=pan
   for(let r=0;r<5;r++)for(let c=2;c>=0;c--){
    const k=ids[(r+5*c)%ids.length]
    const x=1470+115*c+(r%2)*50+128*(1-show)-q*88,y=326+105*r-(k===2||k===9||k===30?33:0)
    shadow(x,y,.74)
    monster(k,x,y,k===5?.68:.54,t*5.2+r+c*1.7)
   }
   if(boss!==undefined)titanic(bossIndex(boss),1719,503+sin(t*5)*9,.61)
  })
 })
 const black=(1-ease((q-.76)/.22))
 rect(0,0,1600,108*black,0,'#0b1529')
 rect(0,900-94*black,1600,94*black,0,'#0b1529')
 trans(()=>{
  ctx.globalAlpha=clamp(show*(1-ease((q-.58)/.18)))
  ctx.translate(-135*(1-show)-520*returnHome,0)
  rect(69,272,720,327,28,'#0c1b34ee','#81e2bf',4)
  txt(g.n===30?'无尽回响   /   第 '+(g.wave+1)+' 波':'第 '+(g.ch+1)+' 章    /    第 '+(g.n+1)+' 关',116,330,29,mint,0,K,'left')
  txt(g.n===30?chapters[region]:g.def[0],116,404,61,gold,6,K,'left')
  txt(g.n===30?habitats[region].detail:chapters[region]+'   ·   '+rules[g.mod],118,484,27,cream,0,K,'left',800,616)
  txt(habitatLine(region),117,546,21,'#a5ecff',0,K,'left',800,620)
 })
 if(q>.6){
  trans(()=>{ctx.globalAlpha=returnHome
   cards(g)
   hot.length=1
   txt('准备布防',800,429,68,gold,10)
   for(let i=0;i<7;i++){
    const k=g.deck[i],a=ease((q-.6-i*.028)/.17)
    if(a>0&&a<1)plant(k,291+131*i,100+280*(1-a),.47+.34*(1-a),t+i)
   }
  })
 }
 rect(1310,33,245,55,19,'#132940dc','#ffffff6e',2)
 txt('点击跳过   ››',1432,61,24)
 rect(0,894,1600*q,6,0,gold)
}


let poseQueue=[]
function preloadActors(g,ids){
 poseQueue=[]
 const alliesInUse=[...new Set([...g.plants.map(p=>p.k),...g.deck])]
 const mobs=[...new Set([...ids,...(g.next||[]).map(a=>a.k)])].filter(k=>!isBoss(k))
 for(let phase=0;phase<8;phase++){
  for(const k of alliesInUse)if(!instant(k))poseQueue.push([k,phase,false])
  for(const k of mobs)poseQueue.push([k,phase,true])
 }
}
function warmPoses(){
 for(let j=0;j<3&&poseQueue.length;j++){
  const [k,phase,hostile]=poseQueue.shift()
  if(hostile){
   const shield=k===1
   spritePose(2000+k*20+phase+(shield?10:0),()=>monster(k,0,0,.55,T*phase/8,0,0,shield),0,0,0,0)
  }else spritePose(k*10+phase,()=>plant(k,0,0,.84,phase*.195),0,0,0,0)
 }
}
let battleLayer
function drawStage(g){
 const useLayer=g.mobs.length+g.plants.length>=59||g.fx.length>113
 if(useLayer){
  if(!battleLayer){
   const frame=document.createElement('canvas');frame.width=1280;frame.height=720
   battleLayer=frame.getContext('2d',{alpha:false})
  }
  const base=ctx
  ctx=battleLayer;ctx.setTransform(.8,0,0,.8,0,0)
  try{board(g)}finally{ctx=base}
  ctx.drawImage(battleLayer.canvas,0,0,1600,900)
 }else board(g)
}
