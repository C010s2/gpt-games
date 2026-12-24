// A floating iris inside a split, gilded lotus. The same geometry casts the sealed shadow.
function slayerActor(x,y,s=1,mode='watch',clock=t,hit=0,ink=false){
 const wrath=mode==='wrath',sleep=mode==='sleep',ray=mode==='beam'
 const rim=wrath?'#ff732a':sleep?'#afa8ff':'#ffd66b',white=wrath?'#ffe55c':'#ffffeb'
 const dark=wrath?'#170d20':'#20132e',red=wrath?'#ff441c':'#fb2353'
 const glint=wrath?'#ff260d':sleep?'#8471f6':'#ffce55'
 trans(()=>{
  ctx.translate(x,y);ctx.scale(s,s)
  if(!ink){
   shine(0,-80,117,glint,wrath?.89:sleep?.16:.52)
   oval(0,-3,56,10,'#26153368',rim,2)
   oval(0,-3,42,6,null,white,1.6)
  }
  ctx.translate(0,-71+sin(clock*2.8)*4+(sleep?18:0))
  if(sleep)ctx.scale(.95,.79)
  if(wrath)for(let j=-5;j<=5;j++){
   const a=j*12,h=52+38*(.5+.5*sin(clock*11+j*6.8))+25*(1-abs(j)/5)
   path(()=>{ctx.moveTo(a-15,15);ctx.quadraticCurveTo(a-12,-40,a+12*sin(t*6+j),-h)
    ctx.quadraticCurveTo(a+21,-42,a+13,25)},grad(-h,h,'#ff191000','#ff4a16','#ffe75d'))
  }
  // The crown is suspended above the unfolded petals.
  oval(0,-60,46,10,null,dark,8);oval(0,-60,46,10,null,rim,5);oval(0,-61,46,10,null,white,1.8)
  for(let i=0;i<6;i++){
   const a=i*PI/3+clock*.87
   star(46*cos(a),-60+10*sin(a),i%2?4:7,white,rim,4,.32,1.4)
  }
  star(0,-68,18,white,rim,4,.28,2)
  oval(0,0,53,53,dark,rim,3.2);oval(0,0,47,47,null,rim,1.7)
  for(let j=0;j<12;j++){
   const a=clock*.31+j*PI/6
   line(47*cos(a),47*sin(a),52*cos(a),52*sin(a),white,2)
  }
  for(const dir of [-1,1])trans(()=>{
   ctx.scale(dir,1)
   const pale=grad(-55,96,...(wrath?['#490924','#b01425','#240c26']:['#ffffed','#ffe08f','#e15c46']))
   const garnet=grad(-20,83,red,'#9c133c','#341132')
   // Three folded blades with dark veins, then a split calyx.
   for(let j=0;j<3;j++)trans(()=>{
    ctx.rotate(j*.43-.085+.05*sin(clock*3+j))
    path(()=>{ctx.moveTo(13,32);ctx.bezierCurveTo(42,24,39,-30,67,-53)
     ctx.lineTo(67,-26);ctx.quadraticCurveTo(77,5,46,19);ctx.lineTo(21,34);ctx.closePath()},j===1?garnet:pale,dark,4.5)
    poly([[26,24],[64,-38],[53,1]],j===1?rim:wrath?'#f03719':'#b2373e')
    line(37,15,60,-26,white,1.8)
   })
   path(()=>{ctx.moveTo(0,58);ctx.quadraticCurveTo(7,29,59,32);ctx.quadraticCurveTo(42,59,0,58)},garnet,dark,4)
   line(4,54,48,37,rim,2)
   poly([[0,48],[0,-54],[24,-30],[39,3],[27,30]],garnet,dark,4)
   poly([[1,-46],[23,-19],[7,-24]],rim)
   poly([[0,42],[47,13],[31,41],[5,54]],pale,dark,3)
   poly([[35,-28],[45,-53],[50,-12],[37,8]],garnet,dark,3)
  })
  poly([[0,66],[-11,41],[0,29],[11,41]],red,rim,3)
  oval(0,-1,34,32,dark,rim,3)
  if(sleep){
   path(()=>{ctx.moveTo(-22,-3);ctx.quadraticCurveTo(0,15,22,-3)},null,white,4)
   for(let j=-1;j<=1;j++)line(j*11,5-j*j*3,j*14,12-j*j*3,rim,2)
  }else{
   path(()=>{ctx.moveTo(-31,wrath?-14:1);ctx.quadraticCurveTo(0,wrath?6:-37,31,wrath?-14:1)
    ctx.quadraticCurveTo(0,wrath?46:37,-31,wrath?-14:1)},white,rim,2)
   const u=ray?10:0
   oval(u,1,13,wrath?13:17,red,dark,2)
   star(u,1,14,dark,null,4,.41);sparkle(u-3,-5,5)
   if(ray)shine(u,1,23,'#ff4027',.9)
  }
  star(0,-35,10,white,rim,4,.43,2)
  if(!ink){
   for(let j=0;j<8;j++){
    const h=(j*.37+clock*(wrath?1.05:.36))%1
    sparkle(61*sin(4.5*j+clock*.48),54-h*125,4+j%4,sin(h*PI),white)
   }
   if(hit>0)shine(0,-2,63,'#ff6282',hit)
  }
 })
}
let slayerMask
function sealedIris(x,y,s){
 if(!slayerMask){
  const old=ctx,c=document.createElement('canvas')
  c.width=400;c.height=360;ctx=c.getContext('2d')
  try{
   slayerActor(200,334,2,'watch',0,0,true)
   ctx.globalCompositeOperation='source-in';ctx.fillStyle='#000';ctx.fillRect(0,0,400,360)
   slayerMask=c
  }finally{ctx=old}
 }
 ctx.drawImage(slayerMask,x-100*s,y-167*s,200*s,180*s)
}
function bloodTrail(x,y){
 trans(()=>{
  const w=192,h=215,r=19,d=(w+h-4*r+PI*r)
  const edge=new Path2D()
  edge.roundRect(x,y,w,h,r)
  ctx.shadowBlur=13;ctx.shadowColor='#ff1635';ctx.lineCap='round'
  ctx.strokeStyle='#e92943';ctx.lineWidth=3;ctx.stroke(edge)
  // Two comets travel opposite arcs of the same rounded perimeter.
  for(let j=0;j<=9;j++){
   const len=156*(1-j/10)
   ctx.globalAlpha=.24+j*.07;ctx.lineWidth=6-j*.27
   ctx.strokeStyle=j===9?'#fff7da':j>6?'#ffba87':'#ff122a'
   ctx.setLineDash([len,d-len]);ctx.lineDashOffset=-t*212+len
   ctx.stroke(edge)
  }
 })
}
function divineCard(x,y,slot,swap,hover){
 const known=recognized()
 rect(x,y+6,192,215,19,'#090d20')
 rect(x,y,192,215,19,grad(y,215,'#4c112e','#210f27','#330e20'))
 rect(x+7,y+7,178,138,15,grad(y,145,'#40113c','#c12e46','#44102b'))
 shine(x+97,y+71,84,'#ffae70',hover?.9:.68)
 if(known){
  slayerActor(x+96,y+135,.78)
  rect(x+7,y+7,85,32,11,K);img('bolt',x+22,y+23,.39);num(allies[SLAYER][2],x+58,y+23,21,gold)
 }else sealedIris(x+96,y+136,.8)
 if(!known||slot||swap){
  oval(x+167,y+24,18,18,known?gold:K,K,3)
  if(known)txt(slot||'↔',x+167,y+24,23,K)
  else icon('lock',x+167,y+24,.65,gold)
 }
 txt(known?'弑神者':'未知',x+96,y+164,27,cream,3)
 txt(!known?'？？？':packing?.run?.terminus?'终焉期间禁种':'奇术 · 三相神裁',x+96,y+194,19,'#ff9e89')
 bloodTrail(x,y)
}
let divineView=0
function divineInfo(){
 const known=recognized(),short=!!packing,h=short?316:535
 rect(1104,132,465,h,26,grad(132,h,'#391833','#19172f','#251529'),'#ac6377',3)
 const x=1336
 if(!known){
  shine(x,short?205:284,short?80:146,'#fc3358',.67)
  sealedIris(x,short?250:355,short?.61:1.04)
  txt('未知  ·  ？？？',x,short?272:392,short?25:30,cream)
  txt('满足两个条件，获得认可',x,short?307:448,short?21:24,'#ffb68f')
  const counts=[normalOwned().length,monarchs.filter((_,i)=>save.lords&(1<<i)).length]
  for(let i=0;i<2;i++){
   const y=(short?350:508)+i*(short?52:75),total=i?monarchs.length:unions.length
   txt(i?'遇见全部魔王，无需击杀':'解锁其他全部联合体',1135,y,22,cream,0,K,'left')
   txt(counts[i]+' / '+total,1536,y,22,counts[i]===total?mint:gold,0,K,'right')
   meter(1135,y+16,401,10,counts[i]/total,i?'#fb668c':gold)
  }
  return
 }
 const mode=['beam','wrath','void','released'][divineView]
 if(mode==='void'&&!short)abyss(1186,228,.45,t)
 else slayerActor(1186,short?259:287,short?.68:.84,short?'watch':mode)
 txt('弑神者',1269,short?185:193,35,gold,4,K,'left')
 txt('联合体   /   全场唯一',1269,short?226:244,22,cream,0,K,'left')
 txt(allies[SLAYER][2]+' 体力  ·  3×3 格  ·  不可升阶',x,short?282:317,22,'#ffcf97')
 if(mode==='released'&&!short){
  const rows=['弑神者·解    /    四条锁链全部破坏','上下路优先攻击锁链，每条 '+CHAIN_HP+' 生命。','开启引击，可让锁链替本体承受攻击。','爆炸抹杀敌我双方，包括魔王。','九格化为深坑，终焉期间无法再种。','持续至关底，无尽含引爆当波共 25 波。','敌方移速与攻速 30%，攻击 10%，','生命 50%，护甲归零。魔王同样生效。']
  rows.forEach((a,i)=>txt(a,1133,357+i*38,21,i%3===0?gold:cream,0,K,'left',800,408))
  return
 }
 const data=short?[
  '五路激光汇聚，受击降维，阵亡引爆黑洞。','友军在神威下停手，沉睡 10 秒时恢复。',packing?.run?.terminus?endDuration(packing.run)+'，消散后才能种植。':'点击本体开启引击，四链尽断时解放。'
 ]:[
  '死线激光    /    五路汇聚',
  '持续 10 秒，每秒造成 14% 最大生命真伤。点本体可切换蓄势。',
  '降维打击  /  清醒时遇袭 · 持续 10 秒',
  '压平全场及后续援军。魔王移速降至 1%\n持续 10 秒，99% 真伤受限分期结算。',
  '星坠  /  阵亡时 · 5 秒吞没敌军',
  '魔王每秒损失 16% 最大生命，共 80%。\n移速降至 1%，结束后用 3 秒恢复。'
 ]
 if(short)data.forEach((a,i)=>txt(a,1133,324+i*41,21,cream,0,K,'left',750,408))
 else data.forEach((a,i)=>{
  const y=360+floor(i/2)*100
  if(i%2)lines(a,1134,y+30,20,406,cream,24)
  else txt(a,1134,y,22,i===divineView*2?gold:'#ffa483',0,K,'left')
 })
}
function divineExample(){
 rect(475,692,591,167,21,grad(690,170,'#23162f','#3b1429'),'#a05572',2)
 if(!recognized()){
  txt('能力未知',770,753,28,'#ffac93')
  txt('获得认可后显现',770,801,22,cream);return
 }
 if(divineView>=2){
  const film=renderDivineFilm(false)
  const over=zone('filmOpen',475,692,591,167,()=>{
   pinned=true;page='divineFilm';searchBox.blur();startDivineFilm()
  })
  trans(()=>{
   ctx.beginPath();ctx.roundRect(483,699,272,153,15);ctx.clip()
   ctx.drawImage(filmCanvas,483,699,272,153)
   rect(483,847,272*film.age/film.duration,5,1,'#ffaf70')
  })
  txt(divineView===2?'星坠':'弑神者·解',910,724,27,gold,3)
  txt(divineCaption(film),910,767,22,cream,0,K,'center',800,285)
  rect(812,799,196,43,13,over?'#ffdc95':'#ef9e76')
  poly([[833,810],[833,831],[849,820]],K)
  txt('放大演示',926,821,22,K)
 }else{
  if(divineView===0)deathRay(582,757,582,1040,.31,[708,726,744,762,780])
  trans(()=>{ctx.translate(582,774);ctx.scale(.45,.45);giantIris({x:0,y:39,form:divineView?'wrath':'beam'})})
  txt(divineView?'全场降维':'五路真伤',840,804,25,gold,3)
  txt('施法全军停手，沉睡 10 秒时解除',857,838,19,cream)
 }
 ;['死线','降维','星坠','解'].forEach((name,j)=>tile('form'+j,name,1128+j*106,824,99,46,()=>switchDivineFilm(j),j===divineView,'#ff997e',23))
}

// An isolated battle drives both sizes of the codex preview. It never sends
// notices, grants codex entries or touches the active match or its save.
let divineFilm=null,filmCanvas=null
function switchDivineFilm(index){
 divineView=index
 divineFilm=null
}
function startDivineFilm(age=0,paused=false){
 const fixed=()=>.2
 const g=new Battle(30,()=>{},false,[SLAYER,0,1,2,4,5,8],[SLAYER],fixed,fixed)
 g.rocks=[];g.energy=5000;g.setRegion(1);g.launch()
 g.queue=[{at:99,k:0,r:1}]
 g.place(SLAYER,2,3)
 for(let r=0;r<5;r++){
  g.root(r%2?1:2,r,0)
  g.spawn([6,11,27,15,7][r],r,1040+47*r,false,{marching:true,form:3})
 }
 g.spawn(3,4,498);g.spawn(4,0,525);g.spawn(0,1,420)
 g.spawn(LORD,3,1350,false,{lordId:11})
 const p=g.divine
 if(divineView===3){
  p.lure=true
  for(let i=0;i<4;i++)g.hurt(p,1e7,null,true)
 }else{
  g.queue.unshift({at:1.4,k:26,r:4},{at:2.7,k:5,r:0},{at:3.9,k:11,r:2})
  g.changeForm(p,'sleep')
  g.hurt(p,1e7,null,true)
 }
 g.plants=g.plants.filter(p=>p.hp>0)
 g.fx=[]
 const duration=divineView===3?RELEASE_TIME+1.65:STARFALL_INTRO+STARFALL_TIME+STARFALL_RECOVERY
 divineFilm={mode:divineView,g,paused,duration,age,start:t-age,frame:0,drawn:-1}
}
function closeDivineFilm(){
 page='draft';pinned=true;inspecting=SLAYER
 if(divineFilm){divineFilm.paused=false;divineFilm.start=t-divineFilm.age}
}
function toggleDivineFilm(){
 if(!divineFilm)return
 divineFilm.paused=!divineFilm.paused
 divineFilm.start=t-divineFilm.age
}
function renderDivineFilm(large){
 if(!divineFilm||divineFilm.mode!==divineView||
    !divineFilm.paused&&t-divineFilm.start>=divineFilm.duration)startDivineFilm()
 const film=divineFilm,{g}=film
 if(!film.paused)film.age=t-film.start
 const target=floor(film.age*60)
 if(!filmCanvas)filmCanvas=document.createElement('canvas')
 const width=large?1280:640
 if(filmCanvas.width!==width){filmCanvas.width=width;filmCanvas.height=width*9/16;film.drawn=-1}
 if(film.drawn===target)return film
 const previous=ctx,budget=paintBudget,heavy=heavyScene
 try{
  ctx=filmCanvas.getContext('2d',{alpha:false})
  ctx.setTransform(width/1600,0,0,width/1600,0,0)
  while(film.frame<target){
   // Seeking past impact still needs the original, unscorched board for shards.
   if(g.release&&!film.glass&&g.release.time+1/60>=BLAST_AT){
    board(g)
    const {r,c}=g.release,[x,y]=xy(r,c)
    film.glass=breakGlass(g.release,x,y-65)
   }
   g.tick(1/60);film.frame++
  }
  board(g)
  if(g.release)releaseCinema(g,film)
  film.drawn=target
 }finally{ctx=previous;paintBudget=budget;heavyScene=heavy}
 return film
}
function divineCaption(film){
 const a=film.age
 if(film.mode===3)return a<1.5?'四链尽断':a<BLAST_AT?'触手展开 · 膨胀':a<BLAST_AT+.75?'冲击波 · 屏幕碎裂':a<BLAST_AT+1.9?'红色爆心':'九格深坑 · 终焉降临'
 return a<1.15?'锁链回卷':a<STARFALL_INTRO?'神眼坍缩':a<STARFALL_INTRO+STARFALL_TIME?'黑洞吞噬 · 魔王失血':'引力消散 · 移速恢复'
}
function divineTheatre(){
 const film=renderDivineFilm(true),ratio=film.age/film.duration
 rect(0,0,1600,900,0,grad(0,900,'#2f1028','#120c1e','#241127'))
 shine(800,439,840,'#8f1434',.45)
 roundBtn('filmBack',66,52,closeDivineFilm,'left',31)
 txt('弑神者  /  形态演示',130,52,31,'#ffe2ac',3,K,'left')
 tile('filmStar','星坠',633,22,155,56,()=>switchDivineFilm(2),divineView===2,'#ffae7f',26)
 tile('filmRelease','弑神者·解',800,22,173,56,()=>switchDivineFilm(3),divineView===3,'#ffae7f',26)
 roundBtn('filmScreen',1530,52,fullscreen,'screen',31)
 const x=192,y=96,w=1216,h=684
 rect(x-4,y-4,w+8,h+8,24,'#210b23','#af5260',3)
 trans(()=>{
  ctx.beginPath();ctx.roundRect(x,y,w,h,20);ctx.clip()
  ctx.drawImage(filmCanvas,x,y,w,h)
 })
 zone('filmCanvas',x,y,w,h,toggleDivineFilm)
 zone('filmSeek',x,783,w,39,()=>startDivineFilm(clamp((pointer.x-x)/w,0,.999)*film.duration,film.paused))
 rect(x,797,w,10,5,'#634054')
 rect(x,797,max(1,ratio*w),10,5,'#ff795d')
 oval(x+w*ratio,802,10,10,'#ffedc9','#dc4c40',3)
 txt(divineCaption(film),x,852,28,'#ffd685',0,K,'left')
 txt(film.age.toFixed(1)+' / '+film.duration.toFixed(1)+' 秒',800,852,23,cream)
 tile('filmReplay','重播',1117,826,132,52,()=>startDivineFilm(),false,gold,23)
 tile('filmPause',film.paused?'继续':'暂停',1261,826,147,52,toggleDivineFilm,true,'#ffbf7f',23)
}

// Four shackles stay fixed in the corner cells. The captive is suspended over the middle one.
const irisInk='#160e26'
function irisMotion(p,clock=t){
 const rage=p.form==='wrath',fire=p.form==='beam',asleep=p.form==='sleep'
 const hot=rage||fire
 const tau=clock*(rage?1.62:1)
 // A quick lunge and a spring back load opposite pairs of chains.
 const beat=tau%3.16
 const kick=asleep?0:Math.sin(beat*15)*Math.exp(-beat*3.1)
 const pull=asleep?0:Math.pow(max(0,sin(tau*4.32)),6)
 const jolt=kick*(rage?24:17)
 const dx=asleep?0:sin(tau*2.15)*4+jolt+sin(41*tau)*pull*2
 const dy=(asleep?7:-28)+sin(tau*3.03)*(asleep?2:7)-pull*9-abs(jolt)*.65
 const tilt=asleep?.05:.075*sin(tau*2.4)+.22*kick
 return {tau,rage,fire,hot,asleep,dx,dy,tilt,pull,tension:clamp(abs(kick)+pull*.63+(hot?.4:0)),
  gold:asleep?'#acafff':rage?'#ff942f':'#ffdb75',red:asleep?'#8b69ff':rage?'#ff5012':'#fe1746',
  flame:asleep?'#9571ff':rage?'#ff4715':'#ff2551'}
}
function irisFloor(f){
 const {gold,red,flame,asleep,hot,tau}=f
 // Foreshortened rings and the moving shadow locate the real centre on the lawn.
 trans(()=>{
  ctx.translate(0,10);ctx.scale(1,.61)
  const g=ctx.createRadialGradient(0,0,18,0,0,217)
  g.addColorStop(0,'#100b24fa');g.addColorStop(.54,'#250c28d9');g.addColorStop(.81,'#55152d83');g.addColorStop(1,'#290a2200')
  oval(0,0,217,217,g)
  for(let j=0;j<2;j++){
   const q=(j/2+tau*(hot?.72:.38))%1
   const alpha=ctx.globalAlpha;ctx.globalAlpha=alpha*(1-q)
   oval(0,0,43+165*q,43+165*q,null,red,5*(1-q)+1)
   ctx.globalAlpha=alpha
  }
  for(const d of [90,147,153])oval(0,0,d,d,null,d===147?gold:flame,d===147?2.6:3)
  ctx.rotate(tau*.19)
  for(let i=0;i<16;i++){
   ctx.rotate(PI/8)
   poly([[0,-179],[9,-151],[0,-133],[-9,-151]],irisInk,gold,1.8)
   poly([[0,-169],[4,-151],[0,-141],[-4,-151]],i%2?red:gold)
   line(0,-125,0,-100,gold,2)
  }
 })
 oval(f.dx*.54,25,87,36,'#0c0624a1')
 for(let j=0;j<15;j++){
  const a=j*2.4,q=(j*.618+tau*(asleep?.19:.51))%1
  const d=54+140*q
  sparkle(cos(a)*d,sin(a)*d*.67+6,2+6*q,sin(PI*q),j%2?gold:'#fff6d8')
 }
}
// The four basalt piers and two link orientations are vector sprites shared by all poses.
const ironwork=new Map()
function ironSprite(key,w,h,draw){
 let im=ironwork.get(key)
 if(!im){
  im=document.createElement('canvas');im.width=w*2;im.height=h*2
  const old=ctx;ctx=im.getContext('2d')
  try{ctx.scale(2,2);ctx.translate(w/2,h/2);draw();ironwork.set(key,im)}finally{ctx=old}
 }
 ctx.drawImage(im,-w/2,-h/2,w,h)
}
function irisPier(x,y,s,f){
 trans(()=>{
  ctx.translate(x,y);ctx.scale(s,s)
  ironSprite('pier',88,112,()=>{
   oval(0,32,36,13,'#170c2a69')
   // Each plinth has a lit bevel and a shadowed side.
   for(const [v,w,h] of [[18,31,13],[5,23,15],[-17,28,9]]){
    poly([[-w,v],[-w*.55,v+8],[w*.55,v+8],[w,v],[w,v+h],[w*.55,v+h+8],[-w*.55,v+h+8],[-w,v+h]],grad(v,h+8,'#89566a','#3e2a4a','#1a152c'),irisInk,3)
    poly([[-w,v],[-w*.55,v+8],[-w*.55,v+h+8],[-w,v+h]],'#b08676')
    poly([[w,v],[w*.55,v+8],[w*.55,v+h+8],[w,v+h]],'#241332')
    poly([[-w,v],[-w*.55,v-9],[w*.55,v-9],[w,v],[w*.55,v+8],[-w*.55,v+8]],grad(v-9,17,'#70495f','#ffcf72'),irisInk,2.6)
    line(-w*.53,v+8,w*.53,v+8,'#ffe290',2)
   }
   rect(-19,-16,38,37,5,grad(-16,40,'#4c2549','#211630','#6f3944'),irisInk,3)
   for(const i of [-1,1]){
    poly([[i*12,-7],[i*26,-32],[i*22,6],[i*11,17]],'#ffb445',irisInk,3)
    poly([[i*13,-7],[i*23,-25],[i*15,2]],'#fff3a2')
    line(i*15,10,i*15,18,'#ee9846',3)
   }
   poly([[0,-40],[-13,-21],[0,0],[13,-21]],'#a81035',irisInk,4)
   poly([[0,-38],[-10,-21],[0,-13],[9,-23]],'#ff5074')
   poly([[0,-35],[-8,-21],[0,-17]],'#ffeb92')
   oval(0,0,14,14,'#251633',irisInk,5)
   oval(0,0,12,12,null,'#ffa927',5)
   path(()=>ctx.arc(0,0,12,PI,1.9*PI),null,'#fff7c2',3)
  })
  shine(0,-24,25,f.flame,.5+f.tension*.42)
  sparkle(0,-24,6+f.tension*7,.94,'#ffedbe')
 })
}
function ironLink(edge){
 ironSprite(edge?'edge':'ring',34,26,()=>{
  const h=edge?2.9:7.8
  const rim=new Path2D();rim.roundRect(-12,-h,24,2*h,h)
  for(const [w,c] of [[8,irisInk],[5.2,grad(-h-2,h*2+4,'#fff7dc','#b7b1c6','#675174','#ffbd58')]]){
   ctx.strokeStyle=c;ctx.lineWidth=w;ctx.stroke(rim)
  }
  line(-7,-h-1.1,3,-h-1.1,'#fffdea',1.95)
  if(edge)line(-10,0,10,0,'#443451',2.5)
 })
}
function bindIris(ax,ay,bx,by,front,f,side){
 const {tau,tension,asleep}=f
 const size=front?1.1:.97,n=8
 const sag=(front?26:17)*(1-.86*tension)+(asleep?11:0)
 const midY=(ay+by)/2+sag
 path(()=>{ctx.moveTo(ax,ay+13);ctx.quadraticCurveTo((ax+bx)*.5,midY+26,bx,by+21)},null,'#14091c54',11*size)
 const twist=(asleep?1:3+5*tension),a=tau*9+side*1.6
 const x=i=>ax+(bx-ax)*i/n
 const y=i=>ay+(by-ay)*i/n+sin(i*PI/n)*(sag+twist*sin(a-i*1.26))
 const pitch=Math.hypot(bx-ax,by-ay)/n
 for(let i=0;i<=n;i++){
  const u=x(i),v=y(i),angle=Math.atan2(y(i+.2)-y(i-.2),x(i+.2)-x(i-.2))
  trans(()=>{
   ctx.translate(u,v);ctx.rotate(angle)
   ctx.scale(pitch/17.1,size*(1+sin(i*1.7+tau*3)*.085))
   ironLink(i%2===1)
  })
 }
 const z=(tau*(f.hot?1.5:.84)+(side===1?.19:0)+(front?.45:0))%1*n
 if(!asleep){
  shine(x(z),y(z),16,f.flame,.91)
  sparkle(x(z),y(z),5+f.tension*4,.93,'#fff2b1')
 }
 // The moving ring is riveted to the calyx, not the lawn.
 oval(bx,by,10*size,10*size,'#30152d',irisInk,4)
 oval(bx,by,8*size,8*size,null,f.gold,3)
 oval(bx,by,4*size,4*size,f.red)
}
// Project the blade meshes in a tilted view. Depth controls size, lighting and painter order.
function irisPetals(f){
 const {tau,asleep,rage,pull,dx,dy,tilt}=f
 const project=(x,z,h)=>{
  const k=780/(780-.81*z-.58*h)
  return [x*k,(.58*z-.81*h)*k]
 }
 const leaves=[]
 for(let j=0;j<16;j++){
  const inner=j%2,a=j*PI/8+tilt*.39+.052*sin(tau*2+j*.4)
  const vx=cos(a),vz=sin(a),stretch=asleep?.68:1+.055*sin(tau*4+j)+.087*pull
  const len=(inner?121:146)*stretch
  const rise=(inner?88:31)+(vz<0?-vz*(inner?2:49):vz*(inner?-51:-8))+(asleep?-19:15*sin(3*tau+j))
  const width=inner?23:29,twist=13*sin(j*2.41+tau*1.8)
  function point(d,w,h){
   const side=twist*d*d+width*w
   const pt=project(dx*(1-.5*d)+vx*len*d-vz*side,vz*len*d+vx*side,h+.5*(1-d)*(-dy))
   if(!f.fold)return pt
   // The base of each blade buckles first, the outer tip follows in depth.
   const u=clamp(f.fold*1.68-.56*d-.095*inner),a=u*u*1.42
   const px=pt[0]-dx,py=pt[1]-dy
   return [dx+(px*cos(a)-py*sin(a))*(1-u*u),dy+(py*cos(a)+px*sin(a))*(1-u)]
  }
  const base=point(.12,0,4),A=point(.44,-.9,3),B=point(.55,.88,5)
  const C=point(.8,-.61,rise*.34),D=point(.83,.48,rise*.54)
  const ridge=point(.63,-.12,rise*.4+9),tip=point(1,0,rise)
  leaves.push({z:vz*len,inner,j,base,A,B,C,D,ridge,tip,light:cos(a-.74)})
 }
 leaves.sort((a,b)=>a.z-b.z)
 for(const {inner,j,base,A,B,C,D,ridge,tip,light} of leaves){
  const ruby=inner||j%4===2
  const bright=asleep?'#9f91ef':rage?'#ff6a17':ruby?'#ff4564':'#fff9d1'
  const shade=asleep?'#4f367e':rage?'#820c27':ruby?'#b3133b':'#d78840'
  const dark=asleep?'#251e4c':rage?'#310e26':ruby?'#601339':'#883239'
  const sheen=ctx.createLinearGradient(...tip,...base)
  sheen.addColorStop(0,'#fff5c6');sheen.addColorStop(.22,bright)
  sheen.addColorStop(.53,shade);sheen.addColorStop(1,irisInk)
  poly([base,A,C,tip,D,B],dark,irisInk,5)
  poly([base,A,C,ridge],light>0?shade:dark)
  poly([A,C,tip,ridge],light>-.35?sheen:shade)
  poly([ridge,tip,D,B],light<-.35?sheen:shade)
  poly([base,B,ridge],dark)
  line(...ridge,...tip,f.gold,1.7)
  line(...base,...ridge,inner?'#ff8244':'#ffcd63',1.5)
 }
}
function captiveEye(f,hit){
 const {tau,dx,dy,tilt,fire,asleep,rage,red,gold,flame,tension}=f
 trans(()=>{
  ctx.translate(dx,dy);ctx.rotate(tilt)
  // A tilted halo, with its crest in front and its far rim behind the crown.
  const cy=-86+3*sin(tau*3),w=66+5*tension,h=13+4*sin(tau*2)
  shine(0,cy,73,flame,.4)
  oval(0,cy,w,h,null,irisInk,10)
  oval(0,cy,w,h,null,gold,6)
  oval(0,cy-2,w,h,null,'#fffbd1',2)
  for(let j=0;j<8;j++){
   const a=tau*1.2+j*PI/4
   star(w*cos(a),cy+h*sin(a),5+2*sin(a),'#fff6c3',gold,4,.3,1)
  }
  star(0,cy-9,16,'#fffce4',gold,4,.22,2)
  if(rage)for(let j=-4;j<=4;j++){
   const x=j*17,w=24,h=109+sin(tau*9+j*3.4)*34
   path(()=>{ctx.moveTo(x-w,36);ctx.bezierCurveTo(x-44,-38,x+16,-44,x+9*sin(tau*8+j),-h)
    ctx.quadraticCurveTo(x+22,-28,x+w,28)},grad(-h,h+38,'#ff461500','#ff4615','#ffcf41'))
  }
  for(const s of [-1,1])trans(()=>{
   ctx.scale(s,1)
   const lift=8*sin(tau*3.6)+tension*9
   // The angled horns move independently of the central sphere.
   path(()=>{ctx.moveTo(20,9);ctx.lineTo(41,-34);ctx.quadraticCurveTo(76,-42,81,-75-lift)
    ctx.quadraticCurveTo(97,-27,58,15);ctx.lineTo(45,38);ctx.closePath()},
    grad(-75,114,rage?'#ff7626':'#fff2bf','#e49b47','#73143b'),irisInk,5)
   poly([[46,9],[80,-59-lift],[70,-14]],'#661636',irisInk,2)
   poly([[37,-26],[49,-56],[52,-32],[24,-4]],red,irisInk,3)
   poly([[18,48],[74,18],[56,53],[9,73]],grad(19,54,gold,'#ad1c3d','#430f31'),irisInk,5)
   line(28,59,63,32,gold,2)
  })
  const sphere=ctx.createRadialGradient(-20,-27,4,0,0,63)
  for(const [v,c] of [[0,'#ffe7b0'],[.25,red],[.69,'#650d32'],[.94,irisInk],[1,gold]])sphere.addColorStop(v,c)
  oval(0,0,63,63,sphere,irisInk,5)
  oval(0,0,57,57,null,gold,2.7)
  for(let i=0;i<14;i++){
   const a=tau*(fire?1.28:.45)+i*T/14
   line(51*cos(a),51*sin(a),57*cos(a),57*sin(a),gold,2)
  }
  for(const s of [-1,1])trans(()=>{
   ctx.scale(s,1)
   poly([[0,-71],[14,-45],[35,-36],[28,-25],[0,-31]],gold,irisInk,3)
   poly([[0,-68],[9,-42],[0,-35]],red)
   poly([[0,70],[26,43],[49,27],[33,57]],red,irisInk,4)
   line(3,62,28,49,gold,2)
  })
  star(0,-43,10,'#fffbda',irisInk,4,.4,2)
  if(f.pain)strainedIris(f)
  else if(asleep){
   path(()=>{ctx.moveTo(-41,-6);ctx.quadraticCurveTo(0,30,41,-6)},null,gold,6)
   for(const j of [-1,0,1])line(21*j,11-j*j*4,27*j,24-j*j*5,gold,4)
  }else{
   const squint=rage?-18:-8-5*tension
   ctx.beginPath();ctx.moveTo(-54,squint)
   ctx.quadraticCurveTo(0,rage?-7:-44,54,squint)
   ctx.bezierCurveTo(23,41,-23,41,-54,squint);ctx.closePath()
   ctx.fillStyle=grad(-28,64,'#7d4a79',rage?'#ffb52f':'#fff9df','#fff6ac','#9f3842')
   ctx.fill();ctx.lineWidth=6;ctx.strokeStyle=irisInk;ctx.stroke()
   trans(()=>{
    ctx.clip()
    const gaze=fire?0:Math.tanh(sin(tau*6+sin(tau*3.9))*4)
    ctx.translate(gaze*(rage?19:13),fire?0:sin(tau*5)*4+3)
    const eye=ctx.createRadialGradient(-6,-6,2,0,0,25)
    eye.addColorStop(0,'#ffef88');eye.addColorStop(.49,red);eye.addColorStop(.89,'#92092f');eye.addColorStop(1,'#1d0920')
    oval(0,0,25,25,eye,irisInk,2)
    for(let j=0;j<18;j++){
     const a=T*j/18+tau
     line(17*cos(a),17*sin(a),21*cos(a),21*sin(a),'#ffcf6799',1.4)
    }
    poly([[-10,0],[0,-25],[10,0],[0,25]],'#10091d')
    sparkle(-8,-8,8)
    if(fire){oval(0,0,15,15,null,gold,2.6);sparkle(0,0,21)}
   })
  }
  if(hit>0)shine(0,0,67,'#ff6d52',hit)
 })
}
// All five lanes share the same travelling light. Path distance runs toward the eye.
function deathRay(x,y,left,right,s,rows){
 trans(()=>{
  const beams=new Path2D(),threadA=new Path2D(),threadB=new Path2D(),sparks=new Path2D()
  const surges=[],compact=s<1,step=(heavyScene?19:12)*s
  const flow=t*675*s
  for(let i=0;i<5;i++)for(const side of [-1,1]){
   const b=rows[i],span=side>0?right-x:x-left
   if(span<=12*s)continue
   const bend=min(span,(229+abs(i-2)*54)*s),dy=b-y
   const n=ceil(span/step)
   let d=0,px=x+side*span,py=b
   const phase=i*1.35+side*.8,seed=60*i+side*31
   beams.moveTo(px,py)
   const spacing=247*s
   let next=((flow+seed*s)%spacing+spacing)%spacing
   for(let j=0;j<=n;j++){
    const h=span*(1-j/n),q=1-min(1,h/bend)
    const cx=x+side*h,cy=b-dy*q*q
    const slope=side*2*dy*q/bend,sec=Math.sqrt(1+slope*slope),nx=-slope/sec,ny=1/sec
    if(j){
     d+=Math.hypot(cx-px,cy-py)
     beams.lineTo(cx,cy)
    }
    const angle=(d-flow)*.039/s+phase
    const braid=(13+2.7*sin(d*.021/s-t*9))*s*sin(angle)
    const f=braid*min(1,h/(60*s))
    if(!j){
     threadA.moveTo(cx+nx*f,cy+ny*f);threadB.moveTo(cx-nx*f,cy-ny*f)
    }else{
     threadA.lineTo(cx+nx*f,cy+ny*f);threadB.lineTo(cx-nx*f,cy-ny*f)
    }
    if(d>=next&&j>0){
     // Interpolate between samples so the bright fronts move smoothly even at low detail.
     const lag=(d-next)/sec
     if(h>35*s)surges.push([cx+side*lag,cy+side*lag*slope,Math.atan(slope),side])
     next+=spacing
    }
    if(!compact&&j>0&&h>60&&sin(phase+j*2.4)>0){
     const z=17+9*cos(angle*3+phase),off=sin(j*4.3+phase)>.1?z:-z
     sparks.moveTo(cx+nx*off,cy+ny*off)
     sparks.lineTo(cx+nx*off+side*step*.68,cy+ny*off+side*step*.68*slope)
    }
    px=cx;py=cy
   }
  }
  ctx.lineJoin='round';ctx.lineCap='round'
  const stroke=(path,c,w)=>{ctx.lineWidth=w*s;ctx.strokeStyle=c;ctx.stroke(path)}
  const pulse=sin(t*12)*1.8
  // A dark red skirt keeps the white-hot core legible on both lawn and snow.
  stroke(beams,'#f500372e',65+pulse)
  stroke(beams,'#ec003b55',49+pulse)
  stroke(beams,'#a40336ba',35+pulse)
  stroke(beams,'#ff163c',30+pulse)
  stroke(beams,'#ff6933',23+pulse)
  stroke(beams,'#ffdb68',14+pulse)
  stroke(beams,'#fffbe1',8+pulse*.7)
  stroke(threadA,'#fff4ab',3.8);stroke(threadB,'#ffdb62',2.6)
  ctx.setLineDash([62*s,96*s,16*s,73*s])
  ctx.lineDashOffset=-flow
  stroke(threadA,'#ffffff',5.8);stroke(threadB,'#fff9de',4)
  stroke(beams,'#ffffffcb',14)
  if(!compact)stroke(sparks,'#ffed8f',2.6)
  ctx.setLineDash([])
  for(const [u,v,a,side] of surges)trans(()=>{
   ctx.translate(u,v);ctx.rotate(a);ctx.scale(s*side,s)
   ironSprite('surge',134,64,()=>{
    for(const dir of [-1,1]){
     poly([[-28,0],[8,dir*22],[50,dir*21],[18,dir*14],[63,dir*7]],'#ffae4480')
     poly([[-24,0],[7,dir*18],[34,dir*17],[8,dir*11],[62,dir*3]],'#fffece')
    }
    oval(0,0,6,21,null,'#fffbd9',2.4)
    sparkle(0,0,24,1,'#ffffff')
   })
  })
 })
}
function irisStorm(f){
 if(f.asleep)return
 const {tau,flame,tension,hot,dx,dy}=f
 for(const s of [-1,1]){
  // Curved wisps follow the heave of the body before springing clear of the collar.
  for(let j=0;j<4;j++){
   const q=(.25*j+tau*(hot?.96:.58))%1,r=70+79*q
   const x=dx+s*r,y=dy+23-q*81
   const width=(16+11*tension)*sin(q*PI)
   const u=s*(12+12*sin(tau*4+j))
   path(()=>{ctx.moveTo(x-width,y+21);ctx.quadraticCurveTo(x+u,y,x+u*.65,y-25-width)
    ctx.quadraticCurveTo(x+u,y-4,x+width,y+21)},grad(y-35,56,flame+'00',flame+'cc','#ffce7800'))
  }
  if(tension>.46){
   const a=side=>[s*(side?179:164),side?116:-116]
   const bolt=[]
   for(let i=0;i<15;i++){
    const q=i/14,x=128+47*sin(PI*q)+11*sin(31*i+floor(t*21))
    bolt.push(i===0?a(false):i===14?a(true):[x*s,232*q-116+10*cos(i*13+t*4)])
   }
   const arc=()=>{for(const q of bolt)ctx.lineTo(...q)}
   path(arc,null,flame+'95',7);path(arc,null,'#ffebbf',1.7)
  }
 }
 for(let j=0;j<21;j++){
  const q=(j*.57+tau*.91)%1
  const x=dx+(67+q*121)*sin(j*1.61+tau*.54),y=dy+64-162*q
  line(x,y,x+3*sin(j),y+4+q*7,j%2?'#ffb137':'#fff4c0',2.4)
 }
}
function giantIris(p,beams=false){
 const {x,y}=p,f=irisMotion(p)
 trans(()=>{
  ctx.translate(x,y-39)
  irisFloor(f)
  if(beams)deathRay(f.dx,f.dy,181-x,1585-x,1,[0,1,2,3,4].map(r=>xy(r,0)[1]-y-18))
  // Far chains pass behind the petals. The near two cross over the calyx.
  const chain=(s,front)=>{
   const id=(front?2:0)+(s>0?1:0)
   const ax=s*(front?179:164),ay=front?116:-116
   if(p.chains&&p.chains[id]<=0){
    oval(ax,ay+14,28,10,'#210e20c9',irisInk,2)
    for(let j=-1;j<=1;j++)poly([[ax+j*15-8,ay+14],[ax+14*j,ay-j*6],[ax+j*15+6,ay+14]],'#644454',irisInk,2)
    return
   }
   const bx=f.dx+s*(front?42:48),by=f.dy+(front?44:-31)+s*f.tilt*43
   irisPier(ax,ay,front?1.06:.85,f)
   bindIris(ax,ay,bx,by,front,f,s)
  }
  for(const s of [-1,1])chain(s,false)
  irisStorm(f)
  irisPetals(f)
  captiveEye(f,p.hit)
  for(const s of [-1,1])chain(s,true)
  if(beams){
   shine(f.dx,f.dy,59,'#ff824a',.79)
   sparkle(f.dx,f.dy,24+4*sin(t*16),1,'#fffde2')
  }
  if(p.chains)p.chains.forEach((hp,id)=>{
   if(hp<=0)return
   const ax=(id%2?1:-1)*(id<2?164:179),ay=id<2?-160:65
   meter(ax-35,ay,70,12,hp/CHAIN_HP,hp<CHAIN_HP*.35?'#ff485e':'#ffcd4e')
  })
  if(p.shield||p.insured)oval(0,0,197,164,'#4eeeff17',p.insured?'#fde856':'#87f6ff',3)
 })
}
function divinePreview(g,r,c){
 const ok=g.divineSpace(r,c),[x,y]=xy(r,c)
 for(let i=0;i<5;i++)rect(181,xy(i,0)[1]-60,1168,27,9,'#ff604268')
 for(let a=max(0,r-1);a<=min(4,r+1);a++)for(let b=max(0,c-1);b<=min(7,c+1);b++){
  const [u,v]=xy(a,b),blocked=g.crater(a,b)||g.plantAt(a,b)||g.rocks.includes(8*a+b)
  rect(u-69,v-92,138,107,13,blocked?'#fa284594':ok?'#fffaca77':'#c036443f',ok?cream:'#ff4a5b',4)
 }
 if(ok)trans(()=>{ctx.globalAlpha=.68;giantIris({x,y,form:'watch',hit:0})})
}
// The rear disk, lensed arcs and front disk orbit at different speeds.
// Draw the horizon between the two disk halves so it occludes their far side.
function abyss(x,y,s,clock){
 if(s<=0)return
 trans(()=>{
  ctx.translate(x,y);ctx.scale(s,s);ctx.rotate(-.195+.025*sin(clock*1.5))
  const arc=(r,h,from,to,color,w)=>path(()=>ctx.ellipse(0,0,r,h,0,from,to),null,color,w)
  const corona=ctx.createRadialGradient(0,0,43,0,0,169)
  ;['#ffedb4','#ff4d17ec','#fa090ab3','#c1001047','#74000a00'].forEach((c,i)=>corona.addColorStop([0,.13,.22,.49,1][i],c))
  oval(0,0,169,169,corona)
  trans(()=>{
   ctx.scale(2.5,.32)
   shine(0,0,111,'#ff1606',.89)
  })
  const disk=front=>{
   const start=front?0:PI
   for(const [r,width,col] of [[139,27,'#e100172e'],[125,16,'#fb0c0d6e'],[111,9,'#ff3917c9'],[103,4.2,'#ff9762'],[98,1.55,'#fff3cf']])
    arc(r,r*.193,start,start+PI,col,width)
   for(let j=0;j<42;j++){
    const r=78+(j*31)%114,z=(clock*(.32+2.1*(192-r)/114)+j*.681)%1
    const a=start+z*PI
    const color=j%5?'#ff50259e':'#ffc990'
    arc(r,r*(.17+(j%5)*.012),a,min(a+.15+.085*(j%11),start+PI),color,j%3?.74:1.65)
   }
   arc(119,22,start,start+PI,'#fff3c1',1.3)
  }
  disk(false)
  // The light from the rear edge bends into a crown above the shadow.
  for(let j=0;j<23;j++){
   const w=59+j*1.28,h=56+j*.96
   arc(w,h,PI-.12,T+.12,j<4?'#fff0b7':j<11?'#ff651cba':'#fd251281',j<5?2.5:1)
   const a=PI+((clock*1.2+j*.603)%1)*PI
   arc(w+2,h+2,a,min(T,a+.13+.05*(j%6)),j%3?'#ff5e34':'#fff3ca',.95)
  }
  for(let j=0;j<17;j++){
   const angle=j*2.39996+clock*(j%2?1.25:1.7),r=61+1.6*j
   arc(r,r,angle,angle+.08+.12*(j%4),j%2?'#ffb061ab':'#ff250eff',1)
  }
  oval(0,0,56,56,'#2c0005','#ff280a',9)
  oval(0,0,54,54,'#040006','#ffb465',5)
  oval(0,0,53,53,'#030004','#fff9e3',2)
  arc(50,50,.7,4.95,'#b9140d',1.7)
  disk(true)
  for(const side of [-1,1]){
   const u=side*(98+12*sin(clock*3+side))
   shine(u,0,32,'#ff4121',.78)
   sparkle(u,0,7+2*cos(clock*15+side),1,'#fff5d0')
  }
 })
}
function bowPlant(p,flat){
 const wobble=sin(t*29+p.id),x=p.x+2*wobble,y=p.y
 trans(()=>{
  ctx.translate(x,y);ctx.scale(1.04,flat?.18:.56);ctx.rotate(flat?0:.49+.04*wobble)
  plantPose(p.k,0,0,.75,t*.26+p.id,0,p.hit,p.hurtDir,p.shock)
 })
 if(flat){line(x-43,y-4,x+44,y-4,'#ff785b',2);return}
 const u=x+18,v=y-22
 for(const dir of [-1,1]){
  oval(u+dir*8,v,8,9,'#f8fbff',K,2)
  oval(u+dir*8,v+3,2.6,3.7,K)
 }
 oval(u,v+11,4,4,K)
 oval(u+24,v-6,4,7,'#82eaff',K,1.6)
 for(let i=0;i<3;i++)line(u+i*6-14,v-19,u+i*6-13,v-12,'#534ca6',2)
}
function drawDivinity(g){
 const p=g.divine
 if(p){
  const {x,y,form}=p
  if(form==='beam'){
   giantIris(p,true)
   for(const e of g.mobs)if(e.hit&&e.hp>0&&!inFog(g,e))sparkle(e.x,foeY(e),19)
  }
  if(form==='wrath'){
   const q=clamp((10-p.remaining)*1.7)
   trans(()=>{
    ctx.globalAlpha=.4*(1-q)
    rect(0,244,1600,591,0,'#ff3814')
    for(let i=0;i<5;i++){
     const b=xy(i,0)[1]-95+q*91
     line(141,b,1600,b,'#ffcb5b',14)
    }
   })
   for(let j=0;j<29;j++){
    const a=(t*.7+j*.235)%1
    sparkle(x+87*cos(j*5+a),y-176*a,3+j%6,sin(a*PI),'#ffac36')
   }
  }
  if(p.hp<p.max)meter(x-83,y+119,166,10,p.hp/p.max,mint)
  if(form==='watch'&&p.hold){rect(x-35,y+87,70,29,12,K,gold,2);txt('蓄势',x,y+102,19,gold)}
  if(form!=='watch'){
   const col=form==='sleep'?'#cac3ff':form==='beam'?gold:'#ff9560'
   rect(x-54,y+87,108,29,12,'#110c28ed',col,1.5)
   txt(({sleep:'沉睡',beam:'死线',wrath:'降维'})[form]+' '+ceil(p.remaining)+'s',x,y+102,19,col)
  }
 }
 for(const l of g.lords)if(l.sentence>0){
  const y=foeY(l)+29
  rect(l.x-69,y,138,32,12,'#240c26ee','#ff775a',2)
  txt(l.crush>0?'移速 1% · '+ceil(l.crush)+'s':'神裁结算中',l.x,y+16,18,'#ffd18c')
 }
}
// World-space trails use the same orbit and the same simulation time as combat.
function fallingActor(v,a,e,q){
 const pt=infallPoint(v,a,q),tail=infallPoint(v,a,max(0,q-.12))
 const angle=Math.atan2(pt.y-tail.y,pt.x-tail.x),pull=sin(PI*q)
 if(q>.025){
  const sweep=()=>{
   for(let i=0;i<=8;i++){
    const b=infallPoint(v,a,max(0,q-.024*i))
    ctx.lineTo(b.x,b.y)
   }
  }
  path(sweep,null,'#ff170945',15+pull*13)
  path(sweep,null,'#ff622fa6',5)
  path(sweep,null,'#ffdfa6',1.5)
 }
 trans(()=>{
  const scale=1-q*q*.94,stretch=1+pull*.58
  ctx.translate(pt.x,pt.y)
  ctx.rotate(angle);ctx.scale(scale*stretch,scale/stretch);ctx.rotate(5*q*q-angle)
  if(e.k===7)titanic(e.form,0,0,e.marching?.173:e.group===3?.236:e.group===2?.316:.697)
  else mobActor(e,0,64,mobSize(e))
 })
}
function starfallSky(v,fade,clock=v.age+STARFALL_INTRO){
 trans(()=>{
  ctx.globalAlpha*=fade
  ctx.translate(v.x,v.y)
  const tint=ctx.createRadialGradient(0,0,30,0,0,1220)
  tint.addColorStop(0,'#19000df5');tint.addColorStop(.27,'#24000ecf')
  tint.addColorStop(.67,'#0d0018bb');tint.addColorStop(1,'#23000be7')
  ctx.fillStyle=tint;ctx.fillRect(-v.x,-v.y,1600,900)
  // Swept dust lanes and individual embers accelerate into the red rim.
  const arms=heavyScene?16:29
  for(let i=0;i<arms;i++){
   const angle=2.39996*i+clock*(.32+.033*(i%6)),bend=1.21+.17*(i%5)
   const sweep=()=>{
    for(let j=0;j<=36;j++){
     const d=j/36,theta=angle+bend*(1-d)*(1-d),r=94+1470*d*d
     ctx.lineTo(r*cos(theta),r*.79*sin(theta))
    }
   }
   path(sweep,null,i%2?'#ff100a0d':'#ff391609',24+i%4*10)
   path(sweep,null,i%3?'#ff6d452d':'#ff30304d',i%3?1:2)
  }
  for(let j=0;j<(heavyScene?110:228);j++){
   const q=(j*.618034+clock*(.29+j%11*.023))%1
   const a=j*1.945+q*q*1.52+clock*.21,r=82+(1-q*q)*(322+(j*137)%1030)
   const x=r*cos(a),y=r*.79*sin(a),h=5+q*q*(36+j%5*9),b=a-.0026*h
   const color=j%5?'#ff6536':'#ffe5b2'
   ctx.globalAlpha=fade*min(1,5*q,6*(1-q))
   line((r+h)*cos(b),(r+h)*.79*sin(b),x,y,j%2?'#ff241ab5':'#ff826b7a',j%4?1.2:2.4)
   if(j%9===0)sparkle(x,y,3+j%6,.9,color)
   else{ctx.fillStyle=color;ctx.fillRect(x-1,y-1,2.6,2.6)}
  }
 })
}
function starfallPhase(a,start,end){
 const u=clamp((a-start)/(end-start))
 return u*u*(3-2*u)
}
function strainedIris(f){
 const {tau,pain,fold}=f,flinch=sin(15*tau)**8
 const open=(1-.73*flinch)*(1-.8*fold)*pain
 const lid=12-21*open
 // The lids pull up at the nose and squeeze almost shut under tension.
 path(()=>{
  ctx.moveTo(-45,-3);ctx.quadraticCurveTo(0,lid-45*open,45,-3)
  ctx.quadraticCurveTo(0,lid+55*open,-45,-3);ctx.closePath()
 },grad(-29,55,'#fb2749','#fffada','#ffab7b'),irisInk,5)
 trans(()=>{
  ctx.clip()
  ctx.translate(3*sin(tau*58)*pain,-3+4*cos(tau*36))
  oval(0,0,13+4*open,24,'#ec1730',irisInk,3)
  oval(0,0,5,17,'#18021d','#ffdb84',2)
  sparkle(-6,-5,4)
 })
 for(const s of [-1,1])trans(()=>{
  ctx.scale(s,1)
  path(()=>{ctx.moveTo(7,-21-9*open);ctx.quadraticCurveTo(22,-24,46,-8)},null,irisInk,8)
  path(()=>{ctx.moveTo(9,-22-9*open);ctx.quadraticCurveTo(22,-25,44,-10)},null,'#ffce81',3)
  line(30,13,43,5,'#510a28',4)
  line(34,17,48,11,'#ff9562',2)
  const drop=(tau*1.7+(s+1)*.25)%1
  oval(38-6*drop,5+32*drop,3*open,7*open,'#fff9d8','#ff714a',1.4)
  for(let j=0;j<2;j++){
   const a=j*2+sin(j*7+tau)*.07-1
   trans(()=>{
    ctx.rotate(a)
    const d=23+pain*34
    path(()=>{ctx.moveTo(19,1);ctx.lineTo(.58*d,-3);ctx.lineTo(.64*d,2);ctx.lineTo(d,-4)},null,'#ffdb9a',1.1+flinch)
   })
  }
 })
}
// Shorten from the eye end first. Each link follows the next through the socket.
function retractChain(f,s,front){
 const id=(front?2:0)+(s>0?1:0),ax=s*(front?179:164),ay=front?116:-116
 const d=f.tau-[0,.096,.16,.045][id],intact=f.chains[id]
 const pier=starfallPhase(d,.54,1.2)
 if(pier<1)trans(()=>{
  const u=1-pier
  ctx.translate(ax*u+f.dx*pier,ay*u+f.dy*pier-41*sin(pier*PI))
  ctx.rotate(s*pier*2.7);ctx.scale(u,u)
  if(intact)irisPier(0,0,front?1.06:.85,f)
  else for(let j=-1;j<=1;j++)poly([[j*15-8,14],[14*j,-j*6],[j*15+6,14]],'#644454',irisInk,2)
 })
 if(!intact||d>=1.15)return
 const reel=clamp((d-.045)/1.02)**1.36
 const bx=f.dx+s*(front?42:48),by=f.dy+(front?44:-31)+s*f.tilt*43
 const points=[]
 for(let j=0;j<=8;j++){
  const z=j/8,u=clamp(reel/(.36+.64*z)),angle=(front?1:-1)*s*u*u*.95
  const x=bx+(ax-bx)*z-f.dx,y=by+(ay-by)*z-f.dy+sin(z*PI)*(1-reel)*22
  const mul=1-u*u
  points.push([f.dx+(x*cos(angle)-y*sin(angle))*mul,f.dy+(y*cos(angle)+x*sin(angle))*mul,mul])
 }
 path(()=>{for(const [x,y] of points)ctx.lineTo(x,y)},null,'#ff3e20a8',5)
 for(let j=8;j>=0;j--){
  const [x,y,mul]=points[j]
  if(mul<.01)continue
  const [px,py]=j?points[j-1]:[f.dx,f.dy]
  trans(()=>{
   ctx.translate(x,y);ctx.rotate(Math.atan2(y-py,x-px))
   ctx.scale(min(1.24,mul*2),min(1,mul*2));ironLink(j%2)
  })
  if(mul<.65)sparkle(x,y,10*(1-mul),1,'#fff0a2')
 }
}
function formStarfall(v){
 const scene=v.formation,a=scene.time,phase=(x,y)=>starfallPhase(a,x,y)
 const pain=phase(.045,.52),fold=phase(.86,2.14),core=phase(1.06,1.98),bloom=phase(1.87,STARFALL_INTRO)
 const f=irisMotion({form:scene.form},a)
 f.tau=a;f.chains=scene.chains;f.pain=pain;f.fold=fold
 f.dx=(1-fold)*(f.dx+pain*(sin(a*69)*4+3*sin(a*39)))
 f.dy=f.dy*(1-pain)-pain*(26+sin(a*35)*5*(1-fold))
 f.tension=pain;f.tilt+=sin(a*27)*.12*pain;f.pull=pain*(1-fold)
 f.flame='#ff2516'
 const warm=phase(.12,.76)
 if(f.asleep){
  f.red='rgb('+floor(139+116*warm)+','+floor(105-72*warm)+','+floor(255-238*warm)+')'
  f.gold='rgb('+floor(172+83*warm)+','+floor(175+27*warm)+','+floor(255-151*warm)+')'
  if(warm>.48)f.asleep=false
 }
 const fill=phase(.58,2.29)
 starfallSky(v,fill,a)
 // The pressure front spreads from the eye to the far edge of the field.
 if(a>.35&&a<STARFALL_INTRO)trans(()=>{
  const radius=60+1450*phase(.35,2.38)
  ctx.globalAlpha*=phase(.35,1.28)*(1-bloom)
  const wash=ctx.createRadialGradient(v.x,v.y,0,v.x,v.y,radius)
  wash.addColorStop(0,'#ff060206');wash.addColorStop(.52,'#de00002b')
  wash.addColorStop(.87,'#ff001954');wash.addColorStop(1,'#ff250500')
  ctx.fillStyle=wash;ctx.fillRect(0,0,1600,900)
 })
 trans(()=>{
  ctx.translate(v.x,v.y+26)
  if(fold<1)trans(()=>{
   ctx.globalAlpha*=1-fold;ctx.scale(1-fold*.85,1-fold*.78)
   irisFloor(f)
  })
  for(const s of [-1,1])retractChain(f,s,false)
  if(fold<1)trans(()=>{
   ctx.globalAlpha*=1-phase(1.82,2.13)
   irisPetals(f)
  })
  if(core<1)trans(()=>{
   ctx.translate(f.dx,f.dy)
   const squeeze=sin(core*PI)
   ctx.scale((1-core)*(1+.3*squeeze),(1-core)*(1-.58*squeeze))
   ctx.translate(-f.dx,-f.dy)
   captiveEye(f,0)
  })
  for(const s of [-1,1])retractChain(f,s,true)
  if(a<1.35)shine(f.dx,f.dy,45,'#ff8c48',pain*(.16+.26*sin(a*27)**2))
 })
 if(a>.64)trans(()=>{
  ctx.translate(v.x,v.y)
  ctx.globalAlpha*=phase(.64,1.62)*(1-bloom)
  for(let j=0;j<32;j++){
   const angle=j*2.4+a*.34,r=(1-(a*.94+j*.618)%1)*(162+200*fold)
   const x=r*cos(angle),y=r*sin(angle)*.69
   line(x,y,x*1.27,y*1.27,j%3?'#ff544a9c':'#ffe6a9c2',1+j%3)
   sparkle(x,y,2+j%6,.85,j%3?'#ffb34a':'#fffad8')
  }
  const flare=sin(core*PI)
  if(flare>0){
   shine(0,0,140*flare,'#ff3c14',.93)
   sparkle(0,0,52*flare,1,'#ffeccf')
  }
 })
 // The swallowing point becomes the same live horizon used by the active field.
 if(bloom>0)abyss(v.x,v.y,bloom*(2.09+.24*sin(bloom*PI)),a)
}
function drawStarfall(g,v){
 if(v.formation){formStarfall(v);return}
 const fade=clamp((STARFALL_TIME-v.age)*3.6)
 const open=clamp((STARFALL_TIME-v.age)*3.3)
 const size=(2.09+.064*sin(v.age*12))*(1-(1-open)**3)
 starfallSky(v,fade)
 // A sovereign retains its own position. Only the crimson motes are pulled in.
 for(const l of g.lords){
  const dx=l.x-v.x,dy=foeY(l)-v.y
  for(let j=0;j<13;j++){
   const u=(v.age*1.1+j/13)%1,w=sin(u*PI),bend=w*(.28+.04*sin(v.age*3+j*.4))
   const x=v.x+dx*(1-u)-dy*bend,y=v.y+dy*(1-u)+dx*bend*.55
   sparkle(x,y,5+j%5,fade*w,j%3?'#ff2416':'#ffca88')
  }
 }
 // Nearby attackers start in front of the horizon and visibly shrink into it.
 for(const front of [false,true]){
  if(front)abyss(v.x,v.y,size,v.age+STARFALL_INTRO)
  for(const e of g.mobs)if(e.infall?.front===front&&e.hp>0&&!inFog(g,e)){
   const a=e.infall,q=clamp((v.age-a.start)/max(MIN_FALL,a.span))
   fallingActor(v,a,e,q)
  }
 }
 if(v.age<.55||v.age>STARFALL_TIME-.38){
  const q=v.age<.55?v.age/.55:(STARFALL_TIME-v.age)/.38
  trans(()=>{
   ctx.globalAlpha*=sin(PI*q)
   oval(v.x,v.y,100+830*q,100+536*q,null,'#ff694079',4)
   oval(v.x,v.y,100+796*q,100+510*q,null,'#ff2e2759',19)
  })
 }
}
// Recognition interrupts the current screen. No game time passes while it is open.
let recognition=null
function checkRecognition(){
 if(save.recognized||recognition||!divineReady(normalOwned(),save.lords))return
 recognition={start:t};carry=0;drag=false;down=null;hot=[]
 searchBox.blur()
 beep(120,30,1.4,'triangle',.21)
}
function acceptRecognition(){
 if(!recognition?.revealed)return
 recognition=null;canvas.style.translate='';checkpoint()
}
function drawRecognition(){
 const a=t-recognition.start,q=clamp((a-.7)/1.2),r=clamp((a-2.1)/.7)
 const shakeBy=16*clamp(1-a*1.6)+9*clamp(1-abs(a-1.94)*4)
 canvas.style.translate=shakeBy?sin(t*152)*shakeBy+'px '+cos(t*121)*shakeBy*.61+'px':''
 hot=[]
 trans(()=>{
  ctx.globalAlpha=clamp(a*2.4)
  rect(0,0,1600,900,0,grad(0,900,'#090920','#290b23','#0a071a'))
  const y=386-54*r
  shine(800,y,526,'#b1123d',.79)
  for(let i=0;i<86;i++){
   const angle=i*2.4,dist=(1-(i*.738+a*.25)%1)*860,b=angle+.12*t
   sparkle(800+cos(b)*dist,y+sin(b)*dist,3+i%7,.32+.65*sin(dist/860*PI),i%2?cream:'#ff585a')
  }
  trans(()=>{
   ctx.translate(800,y);ctx.rotate(.14*t)
   for(let i=0;i<24;i++){
    ctx.rotate(PI/12)
    const d=253+8*sin(a*3+i)
    poly([[-6,d],[0,d+(i%3?31:202)*q],[6,d],[0,d-16]],i%3?'#ffb962':'#ffa0466e')
   }
   for(const j of [226,239,268])oval(0,0,j,j,null,j===239?gold:'#ff815d9e',j===239?3:1.3)
  })
  const size=1.55+q*.94
  if(q<1)sealedIris(800,y+size*80,size)
  else trans(()=>{
   const settle=clamp((a-1.9)/.78)
   const s=1.66+.28*(1-settle)*sin(settle*PI*2)
   ctx.translate(800,y);ctx.scale(s,s)
   giantIris({x:0,y:39,form:'watch'})
  })
  if(a>1.9&&!recognition.chord){
   recognition.chord=true
   for(const [i,f] of [146.83,220,293.66,440,587.33,880].entries())beep(f*.997,f,1.48,'sine',.12-i*.01,i*.083)
  }
  if(a<2.8){
   const k=clamp(1-abs(a-1.94)*2.75)
   if(k>0)trans(()=>{ctx.globalAlpha=k;rect(0,0,1600,900,0,'#fff4cc')})
  }else{
   if(!recognition.revealed){
    recognition.revealed=true;save.recognized=true;storeSave()
    for(const g of [match,packing?.run])if(g&&!g.owned.includes(SLAYER))g.owned.push(SLAYER)
    checkpoint()
   }
   ctx.globalAlpha=clamp((a-2.8)*3)
   txt('你已被弑神者认可！',800,647,62,'#ffecae',8,'#57162c')
   txt('联合体图鉴已显现   ·   下次选卡时可直接出战',800,719,27,cream,3)
   btn('recognized','继续',800,805,295,73,acceptRecognition,'orange','',32)
  }
 })
}
