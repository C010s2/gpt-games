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
 txt(known?'奇术 · 三相神裁':'？？？',x+96,y+194,19,'#ff9e89')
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
 const mode=['beam','wrath','void'][divineView]
 if(mode==='void'&&!short)abyss(1186,228,.57,t)
 else slayerActor(1186,short?259:287,short?.68:.84,short?'watch':mode)
 txt('弑神者',1269,short?185:193,35,gold,4,K,'left')
 txt('联合体   /   全场唯一',1269,short?226:244,22,cream,0,K,'left')
 txt('10000 体力  ·  3×3 格  ·  不可升阶',x,short?282:317,22,'#ffcf97')
 const data=short?[
  '五路激光汇聚，受击降维，阵亡引爆黑洞。','友军在神威下停手，沉睡 10 秒时恢复。','1880 生命，65 秒冷却。点本体可蓄势。'
 ]:[
  '死线激光    /    五路汇聚',
  '持续 10 秒，每秒造成 14% 最大生命真伤。点本体可切换蓄势。',
  '降维打击    /    清醒时遭袭',
  '消灭非魔王敌人。魔王移速降至 1% 持续 10 秒，99% 真伤受限分期结算。',
  '星坠    /    阵亡时',
  '吞没敌人，牵引魔王并分期造成 18% 真伤。回收无效。'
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
 const state=['beam','wrath','void'][divineView]
 if(state==='void')abyss(575,772,.66,t)
 else{
  slayerActor(574,839,.86,state)
  if(divineView===0)deathRay(584,777,581,1034,.46,[709,727,745,763,781])
 }
 txt(['五路真伤','全场降维','星坠黑洞'][divineView],840,804,25,gold,3)
 txt('施法全军停手，沉睡 10 秒时解除',857,838,19,cream)
 ;['死线','降维','星坠'].forEach((name,j)=>tile('form'+j,name,1128+j*141,824,133,46,()=>divineView=j,j===divineView,'#ff997e',23))
}

// Five parallel death lines meet at the pupil, with sparks travelling inward.
function deathRay(x,y,left,right,s,rows){
 for(const b of rows){
  const u=max(left,x-199*s),v=min(right,x+224*s)
  const ps=[[left,b],[u,b],[x,y],[v,b],[right,b]]
  const pulse=sin(t*23+b)
  for(const [w,c] of [[34,'#ff13222b'],[21,'#e40c263e'],[13,'#af0a22'],[10,'#ff561b'],[6,'#fff7ae'],[3,'#ffffff']]){
   path(()=>{for(const point of ps)ctx.lineTo(...point)},null,c,(w+pulse)*s)
  }
  for(let j=0;j<10;j++){
   const q=(.1*j+t*1.34)%1
   const from=j%2?left:right,knee=j%2?u:v
   const h=abs(knee-from),len=Math.hypot(x-knee,y-b),dist=(len+h)*q
   const a=dist<h?from+Math.sign(knee-from)*dist:knee+(x-knee)*(dist-h)/len
   const c=dist<h?b:b+(y-b)*(dist-h)/len
   sparkle(a,c+sin(j*7+t*4)*7*s,6*s+j%4)
  }
 }
 shine(x,y,61*s,'#ffd764',.89);star(x,y,34*s,'#ffffef',null,4,.2)
}
function giantIris(p){
 const {x,y}=p
 const rim=p.form==='wrath'?'#ff582b':p.form==='sleep'?'#b6b6ff':gold
 rect(x-216,y-207,432,337,22,'#490b353b',rim,3)
 for(const i of [-1,1])for(const j of [-1,1])star(x+195*i,y-39+148*j,15,cream,rim,4,.45,2)
 oval(x,y+98,191,31,'#370e3a88',rim,3)
 oval(x,y+98,166,23,null,'#ffffcca3',2)
 trans(()=>{ctx.translate(x,y);ctx.scale(1.17,1);slayerActor(0,106,1.92,p.form,t,p.hit)})
 if(p.shield||p.insured)oval(x,y-38,197,164,'#4eeeff17',p.insured?'#fde856':'#87f6ff',3)
}
function divinePreview(g,r,c){
 const ok=g.divineSpace(r,c),[x,y]=xy(r,c)
 for(let i=0;i<5;i++)rect(181,xy(i,0)[1]-60,1168,27,9,'#ff604268')
 for(let a=max(0,r-1);a<=min(4,r+1);a++)for(let b=max(0,c-1);b<=min(7,c+1);b++){
  const [u,v]=xy(a,b),blocked=g.plantAt(a,b)||g.rocks.includes(8*a+b)
  rect(u-69,v-92,138,107,13,blocked?'#fa284594':ok?'#fffaca77':'#c036443f',ok?cream:'#ff4a5b',4)
 }
 if(ok)trans(()=>{ctx.globalAlpha=.68;giantIris({x,y,form:'watch',hit:0})})
}
function abyss(x,y,s,clock){
 trans(()=>{
  ctx.translate(x,y);ctx.scale(s,s)
  shine(0,0,167,'#bd52ff',.65)
  for(let j=0;j<25;j++){
   const a=j*2.4+clock*2.6,q=(j*.14+clock*.75)%1,r=147-109*q
   line(r*cos(a),.82*r*sin(a),(r+9)*cos(a-.18),.82*(r+9)*sin(a-.18),j%2?'#ffcbe3':'#ba9af5',1.5)
   sparkle(r*cos(a),.82*r*sin(a),3+j%5,sin(q*PI))
  }
  for(const front of [false,true]){
   trans(()=>{
    ctx.rotate(-.28)
    for(let j=0;j<7;j++){
     const a=(front?0:PI),r=60+j*10
     path(()=>ctx.ellipse(0,0,r,r*.27,0,a,a+PI),null,['#ffffff','#ffe2fc','#ffcb91','#ff8d4b','#f72457','#dc2afe','#8e76ff'][j],j===4?6:3)
    }
   })
   if(!front){
    oval(0,0,58,58,'#080214','#fa75ba',6);oval(0,0,54,54,'#060315','#fffbe0',3)
   }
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
 const p=g.divine,v=g.vortex,l=g.lord
 if(p){
  const {x,y,form}=p
  if(form==='beam'){
   deathRay(x+22,y+106+(-70+sin(t*2.8)*4)*1.92,181,1585,1,[0,1,2,3,4].map(i=>xy(i,0)[1]-57))
   for(const e of g.mobs)if(e.hit&&e.hp>0)sparkle(e.x,foeY(e),19)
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
 if(l?.sentence>0){
  const y=foeY(l)+29
  rect(l.x-69,y,138,32,12,'#240c26ee','#ff775a',2)
  txt(l.crush>0?'移速 1% · '+ceil(l.crush)+'s':'神裁结算中',l.x,y+16,18,'#ffd18c')
 }
 if(!v)return
 const q=clamp(v.age/1.4)
 for(const e of g.mobs)if(e.infall&&e.k!==LORD){
  const u=1-q*q
  trans(()=>{
   ctx.translate(e.x,v.y+(e.infall.y-v.y)*u+sin(q*PI)*sin(e.id+t*6)*55)
   ctx.rotate(q*q*T);ctx.globalAlpha=u
   hostile(soundId(e),0,52*u,.97*u)
  })
 }
 if(v.age<1.16)for(let j=0;j<38;j++){
  const a=j*2.4+v.age*5,r=(1-v.age/1.16)*(48+49*sin(v.age*PI)+j%6*10)
  sparkle(v.x+r*cos(a),v.y+r*sin(a),4+j%9,1-v.age*.65,j%3?cream:'#ffcb56')
 }
 abyss(v.x,v.y,1.25*min(1,.04+v.age*3,(2.25-v.age)*1.6),t)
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
  else slayerActor(800,y+size*80,size,'watch',a)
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
