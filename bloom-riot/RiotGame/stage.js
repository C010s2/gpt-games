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
// Fog starts at the left edge of column six. Only the wispy fringe
// reaches farther left. Bake tileable noise and the feathered mask once.
const FOG_EDGE=xy(0,5)[0]-73
// Use battle seconds so pausing, wave changes and the speed control stay in sync.
const FOG_HOLD=5,FOG_FADE=2,FOG_CLEAR=3
const FOG_OPEN=FOG_HOLD+FOG_FADE,FOG_RETURN=FOG_OPEN+FOG_CLEAR,FOG_CYCLE=FOG_RETURN+FOG_FADE
const fogPhase=g=>Math.round(g.time*1000)%(FOG_CYCLE*1000)/1000
function fogDensity(g){
 if(g.mod!=='fog')return 0
 const phase=fogPhase(g)
 if(phase<=FOG_HOLD)return 1
 if(phase>=FOG_OPEN&&phase<=FOG_RETURN)return 0
 const u=phase<FOG_OPEN?(FOG_OPEN-phase)/FOG_FADE:(phase-FOG_RETURN)/FOG_FADE
 return u*u*(3-2*u)
}
function fogLabel(g){
 const phase=fogPhase(g)
 if(phase<FOG_HOLD)return '右侧三列浓雾  ·  '+ceil(FOG_HOLD-phase)+' 秒后开始散雾'
 if(phase<FOG_OPEN)return '浓雾渐散  ·  '+ceil(FOG_OPEN-phase)+' 秒后视野清晰'
 if(phase<FOG_RETURN)return '雾已散开  ·  '+ceil(FOG_RETURN-phase)+' 秒后起雾'
 return '雾气回涌  ·  '+ceil(FOG_CYCLE-phase)+' 秒后遮蔽右侧三列'
}
const inFog=(g,e)=>g.mod==='fog'&&e.x>=FOG_EDGE&&fogPhase(g)<=FOG_HOLD
let fogArt=null
function buildFog(){
 const layer=(w,h)=>{
  const c=document.createElement('canvas')
  c.width=w;c.height=h
  return c.getContext('2d')
 }
 const tile=layer(256,256),bank=layer(424,348),mask=layer(424,348)
 const noise=new Float32Array(256*256)
 const smooth=u=>u*u*(3-2*u)
 let seed=347
 for(let n=4;n<=128;n*=2){
  const grid=Float32Array.from({length:n*n},()=>((seed=Math.imul(1664525,seed)+1013904223>>>0)/4294967296)-.5)
  const weight=.67*(4/n)**.78
  for(let y=0;y<256;y++){
   const v=y*n/256,y0=floor(v)*n,y1=(floor(v)+1)%n*n,b=smooth(v%1)
   for(let x=0;x<256;x++){
    const u=x*n/256,x0=floor(u),x1=(x0+1)%n,a=smooth(u%1)
    const upper=grid[y0+x0]*(1-a)+grid[y0+x1]*a,lower=grid[y1+x0]*(1-a)+grid[y1+x1]*a
    noise[y*256+x]+=weight*(upper*(1-b)+lower*b)
   }
  }
 }
 const cloud=tile.createImageData(256,256)
 for(let i=0;i<noise.length;i++){
  const q=clamp(.56+noise[i]*1.72),k=i*4
  cloud.data[k]=73+164*q;cloud.data[k+1]=101+148*q;cloud.data[k+2]=142+113*q;cloud.data[k+3]=255
 }
 tile.putImageData(cloud,0,0)
 const alpha=mask.createImageData(bank.canvas.width,bank.canvas.height)
 for(let y=0;y<alpha.height;y++){
  const edge=12*sin(y*.062)+7*cos(y*.147)+5*sin(y*.41)
  const vertical=smooth(clamp(min(y/23,(alpha.height-y)/22)))
  for(let x=0;x<alpha.width;x++){
   // Only the fringe in column five is translucent, even at maximum drift.
   const dx=x*2-144,fringe=smooth(clamp((dx+87-edge)/51))
   alpha.data[(y*alpha.width+x)*4+3]=255*fringe*vertical
  }
 }
 mask.putImageData(alpha,0,0)
 return {bank,mask:mask.canvas,tile:tile.canvas,frame:-1}
}
function drawFog(pan=0,density=1){
 if(!density)return
 const art=fogArt??=buildFog(),{bank,mask,tile}=art,frame=floor(t*24)
 // Two drifting layers at half resolution. No per-pixel work in the frame loop.
 if(art.frame!==frame){
  art.frame=frame
  const drift=(w,h,dx,dy,alpha)=>{
   bank.globalAlpha=alpha
   for(let x=-(dx%w);x<mask.width;x+=w)for(let y=-(dy%h);y<mask.height;y+=h)
    bank.drawImage(tile,x,y,w,h)
  }
  bank.save()
  drift(352,205,floor(frame*.48),floor(frame*.13),1)
  drift(213,106,floor(frame*.95),floor(frame*.20),.38)
  bank.globalAlpha=1;bank.globalCompositeOperation='destination-in'
  bank.drawImage(mask,0,0)
  bank.restore()
 }
 const scale=1+pan*.33
 // The returning cloud drifts in from the road as it thickens.
 const x=FOG_EDGE-144*scale+5*sin(t*.66)+260*(1-density)
 ctx.save()
 ctx.globalAlpha*=density
 ctx.drawImage(bank.canvas,x,194,mask.width*2*scale,mask.height*2)
 ctx.restore()
}
function sceneEffects(ch){
 if(ch===2){
  path(()=>{for(let i=0;i<(heavyScene?38:91);i++){let y=(i*171+t*732)%984-60,x=(i*327-t*132+30000)%1750;ctx.moveTo(x,y);ctx.lineTo(x-7,y+31)}},null,'#e1ffff60',2)
 }else if(ch===3){
  path(()=>{for(let i=0;i<(heavyScene?36:87);i++){let x=(i*87+sin(i+t)*34)%1610,y=(i*159+t*(40+i%51))%950-25;ctx.moveTo(x+3.2,y);ctx.arc(x,y,3.2,0,T)}},'#ffffffb8')
 }else if(ch===4&&!heavyScene)seeds('#ffb959')
}

function upcoming(g){
 const entries=g.n===30?g.roundPlan.flat():g.next
 const ids=[...new Set(entries.map(soundId))]
 return g.n===30?[...ids.filter(isBoss),...ids.filter(k=>!isBoss(k))]:ids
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
const pressureText=s=>'敌方生命 ×'+s.hp.toFixed(2)+'    攻击 ×'+s.attack.toFixed(2)+'    植物伤害 ×'+s.plant.toFixed(2)
const lordOddsLabel=round=>lordLimit(round)>1?'魔王 '+(lordLimit(round)-1)+'～'+lordLimit(round)+' 位':'魔王降临概率 '+Math.round(lordChance(round)*100)+'%'
const finalBossCount=g=>g.roundPlan.at(-1).filter(a=>a.k===7&&!a.marching).length
function interlude(g){
 panel(141,88,1318,717)
 heading('第 '+g.round+' 轮守住了',799,113,580)
 tile('saveExit','返回首页',1206,123,185,51,home,false,mint,23)
 const h=habitats[g.region],next=endlessStats(g.wave+1)
 txt('第 '+next.round+' 轮   /   '+g.site,800,239,44,gold,5)
 txt(g.terminus?endDuration(g)+'    /    '+rules.terminus:h.detail+'    ·    '+habitatLine(g.region),800,293,22,cream,0,K,'center',700,1160)
 txt('首波   '+pressureText(g.terminus?{...next,hp:next.hp*.5,attack:next.attack*.1}:next)+'    ·    '+lordOddsLabel(next.round),800,341,24,mint,0,K,'center',700,1180)
 g.roundPlan.forEach((wave,i)=>{
  const x=219+i*235,b=wave.filter(a=>a.k===7),last=i===4
  const color=last?'#ff9070':b.length?'#ffd374':'#91e6ff'
  const elites=wave.filter(a=>a.elite).length
  rect(x,378,220,186,18,last?'#572938':'#15283e',color,2.6)
  txt('第 '+(i+1)+' 波',x+110,403,22,color)
  const ids=b.length?b.map(soundId):[...new Set(wave.filter(a=>a.elite).map(a=>a.k))].slice(0,3)
  if(!ids.length)ids.push(wave[0].k)
  ids.forEach((k,j)=>{
   let cx=x+110+(j-(ids.length-1)/2)*(ids.length===4?48:59)
   hostile(k,cx,486,ids.length>3?.336:.436)
  })
  txt(wave.length+' 敌   ·   '+elites+' 精英',x+110,511,20,cream)
  txt(last?finalBossCount(g)+' 首领'+(b.length>finalBossCount(g)?' + '+(b.length-finalBossCount(g))+' 先锋':''):b.length?b.length+' 首领先锋':'常规进攻',x+110,542,20,color)
 })
 txt(g.plants.length+' 株留场   ·   '+floor(g.energy)+' 能量   ·   '+g.hp+' 颗心   ·   植物等级、生命、冷却保留',800,610,24)
 btn('keepDeck','保留卡组',561,703,374,85,()=>{prepFromEndless(g);beginEntry(g)},'blue','play',31)
 btn('redraft','重新选卡',1039,703,374,85,()=>repack(g),'orange','book',33)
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
  if(g.terminus){
   rect(0,0,3200,900,0,'#340e1e');endBackdrop(g)
  }else{
  ctx.drawImage(backCache.get(region),0,0)
  // The road continues beyond the right boundary of the lawn.
  trans(()=>{ctx.translate(3199,0);ctx.scale(-1,1);ctx.drawImage(backCache.get(region),0,0)})
  sceneEffects(region)
  }
  for(let j=0;j<5;j++){
   for(let col=0;col<8;col++){
    if(g.crater(j,col))continue
    const [x,y]=xy(j,col)
    rect(x-71,y-94,142,111,12,(j+col)%2?'#18372721':'#e6ffdd18','#ffffff66',2)
    const p=g.plantAt(j,col)
    if(p&&p!==g.divine)gardenActor(p.k,x,y,.72+p.lv*.03,t+j*.4)
   }
  }
  if(g.divine)giantIris(g.divine)
  let bosses=g.n===30?g.roundPlan.at(-1).filter(a=>a.k===7&&!a.marching).map(soundId):e.ids.filter(isBoss).slice(0,1),ids=e.ids.filter(k=>!isBoss(k))
  if(!ids.length)ids=[0]
  if(g.mod==='fog')drawFog(pan)
  else trans(()=>{
   ctx.globalAlpha=pan
   for(let r=0;r<5;r++)for(let c=2;c>=0;c--){
    const k=ids[(r+5*c)%ids.length]
    const x=1470+115*c+(r%2)*50+128*(1-show)-q*88,y=326+105*r-(k===2||k===9||k===30?33:0)
    shadow(x,y,.74)
    monster(k,x,y,k===5?.68:.54,t*5.2+r+c*1.7)
   }
   bosses.forEach((id,i)=>titanic(bossIndex(id),1719,503+(i-(bosses.length-1)/2)*(bosses.length===2?260:185)+sin(t*5+i)*8,[0,.61,.37,.266][bosses.length]))
  })
 })
 const black=(1-ease((q-.76)/.22))
 rect(0,0,1600,108*black,0,'#0b1529')
 rect(0,900-94*black,1600,94*black,0,'#0b1529')
 trans(()=>{
  ctx.globalAlpha=clamp(show*(1-ease((q-.58)/.18)))
  ctx.translate(-135*(1-show)-520*returnHome,0)
  rect(69,272,720,327,28,'#0c1b34ee','#81e2bf',4)
  txt(g.n===30?'无尽回响   /   第 '+roundOf(g.wave+1)+' 轮   ·   5 波连战':'第 '+(g.ch+1)+' 章    /    第 '+(g.n+1)+' 关',116,330,29,mint,0,K,'left')
  txt(g.terminus||g.n===30?g.site:g.def[0],116,404,61,gold,6,K,'left')
  txt(g.terminus?endDuration(g):g.n===30?habitats[region].detail:chapters[region]+'   ·   '+rules[g.mod],118,484,27,cream,0,K,'left',800,616)
  txt(g.terminus?rules.terminus:habitatLine(region),117,546,21,'#a5ecff',0,K,'left',800,620)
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
