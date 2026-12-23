// Attack signature: material / moving head / residual mark. Card IDs are stable.
const signatures=(`
flame/comet/炎 thorn/saw/刺 light/bell/蜜 arc/bolt/雷 frost/ice/霜 flame/bomb/爆 star/star/星
pierce/arrow/穿 wing/wing/落 flame/slug/狙 steel/hammer/碎 pierce/harpoon/鲸 pierce/burst/雨 pierce/twins/合 prism/prism/折 steel/mallet/震 pierce/scope/远
flame/candle/烛 venom/fang/毒 water/drop/潮 arc/storm/电 frost/snow/冻 frost/prism/盐 venom/flask/蚀 flame/kettle/沸 wing/fan/风 flame/coal/烬
time/rewind/回 wing/sign/迁 time/hourglass/停 void/magnet/引 light/lamp/明 wing/moon/退 time/swap/换 void/orbit/聚 void/eclipse/默 sound/echo/响
thorn/thorns/刺 water/bubble/盾 fang/jaw/噬 frost/ice/寒 light/bell/诱 water/sponge/吸 thorn/grave/根 steel/helmet/御 steel/twins/守 paper/paper/替
seal/gavel/判 paper/ledger/债 seal/flip/逆 paper/scroll/遗 sound/drum/怨 chain/chain/契 steel/scissor/断 time/chess/悔 light/future/预 pierce/oath/誓
logic/and/∧ logic/not/¬ logic/xor/⊕ logic/zero/∅ logic/prime/7 logic/balance/= prism/mirror/镜 logic/bound/界 logic/tri/△ logic/switch/±
steel/pick/矿 light/coin/益 light/bank/利 paper/bag/拾 steel/saw/锯 thorn/ring/轮 light/wheat/穗 flame/flame/怒 thorn/sprout/生 seal/poster/赏
water/rain/愈 light/nurse/救 water/drop/净 sound/headset/速 thorn/clip/接 prism/shield/护 sound/radar/显 swarm/bee/蜂 seal/heart/血 light/beacon/望
steel/dagger/刃 fang/net/落 thorn/web/缚 wing/spring/弹 sound/sack/禁 chain/hook/钩 flame/mine/雷 wing/fan/散 void/mask/反 pierce/spear/拒
time/clock/停 void/erase/零 wing/sign/转 light/nurse/春 flame/fuse/燃 time/rewind/新 wing/out/逐 arc/storm/罚 void/ghost/安 prism/mirror/返
arc/storm/潮 thorn/thorns/棘 seal/heart/命 logic/tri/证 frost/moon/星 light/sun/昼 time/clock/溯 venom/flask/焚 pierce/harpoon/破 chain/chain/冥
`).trim().split(/\s+/).map(v=>v.split('/'))
signatures.push(['light','judgment','裁'])
const materials={
 flame:'#ff8333',thorn:'#96df59',light:'#f6f683',arc:'#8df8ff',frost:'#88dcff',star:'#ffaeeb',pierce:'#effe91',wing:'#c7ffe2',
 steel:'#ffc266',prism:'#ffa8fc',venom:'#a1ff48',water:'#58cfff',time:'#ffe08a',void:'#bb92ff',sound:'#61fff5',fang:'#ff9771',
 paper:'#ffd88f',seal:'#ff688f',chain:'#e7acff',logic:'#6ef4ff',swarm:'#ffd242'
}
const sigOf=k=>signatures[k]||['light','star','✦']
function flight(k,x,y,angle,spin,progress=0){
 if(!isBolt(k))return
 const [mat,head,word]=sigOf(k),c=materials[mat],u=heavyScene?.86:1,large=k>=107?1.2:1
 ctx.save();ctx.translate(x,y);ctx.rotate(angle);ctx.scale(u*large,u*large)
 if(mat==='arc'){
  for(let n of [-1,1])path(()=>{ctx.moveTo(-50,0);ctx.lineTo(-30,8*n);ctx.lineTo(-22,-5*n);ctx.lineTo(0,0)},null,c,3)
 }else if(mat==='pierce'||mat==='steel'){
  for(let i of (head==='burst'?[-1,0,1]:[0])){
   const j=i*9-i*sin(spin*5)*3
   line(-44,j,0,j,'#252037',5);line(-36,j,0,j,c,3)
   poly([[14,j],[-4,j-6],[-1,j],[-4,j+6]],cream,K,1.4)
   if(head==='arrow'||head==='spear')poly([[-22,j],[-37,j-9],[-29,j],[-37,j+8]],'#5fb346',K,1.5)
  }
 }else if(mat==='flame'||mat==='star'||mat==='frost'){
  poly([[-61-11*sin(spin*9),0],[0,-11],[5,1],[0,10]],c+'a8')
  poly([[-39,0],[0,-5],[5,0],[0,6]],cream)
 }else{
  for(let j=1;j<=3;j++){let v=sin(spin*4-j)*6;oval(-13*j,v,5-j,5-j,j===1?cream:c)}
 }
 if(head==='comet'||head==='coal'||head==='slug'){
  oval(0,0,head==='slug'?15:12,9,head==='coal'?K:'#ff5f29',K,1.5)
  oval(3,0,7,4,gold);sparkle(5,-3,6)
 }else if(head==='snow'||head==='ice'){
  poly([[19,0],[-5,-12],[-14,0],[-5,10]],c,K,2)
  poly([[17,0],[-6,-7],[-8,0]],cream)
  if(head==='snow')badgeShape(2,-1,0,.64,cream)
 }else if(head==='star'){
  ctx.rotate(spin*4);star(0,0,24,gold,'#823948',5,.54,3);star(0,0,11,cream,null)
 }else if(mat==='logic'){
  ctx.rotate(-angle);poly([[0,-18],[18,0],[0,18],[-18,0]],K,c,2.7);txt(word,0,0,21,c)
 }else if(head==='bee'){
  for(let j of [-1,1])oval(-6,j*(7+3*sin(spin*16)),9,5,cream,K,1.5)
  oval(1,0,13,8,gold,K,2);line(-3,-6,-3,6,K,4);oval(8,-2,2,2,K)
 }else if(head!=='arrow'&&head!=='burst'&&head!=='spear'){
  ctx.rotate(['hammer','saw','gavel','scissor','spring','fan','prism','dagger','thorns'].includes(head)?spin*4:-angle+.21*sin(spin*4))
  ctx.scale(.57,.57);prop(head,c,sin(spin))
 }
 ctx.restore()
}
function traceArt(f,q){
 if(!isBolt(f.k))return
 const [mat,head]=sigOf(f.k),c=materials[mat],dx=f.ex-f.x,dy=f.ey-f.y
 const a=Math.atan2(dy,dx),u=Math.min(1,q*1.96)
 if(mat==='arc'||f.k===35){
  if(!heavyScene)electric(f.x,f.y,f.ex,f.ey,c)
  else{line(f.x,f.y,f.ex,f.ey,c,5);line(f.x,f.y,f.ex,f.ey,cream,2)}
 }
 if(mat==='chain'&&!heavyScene){
  ctx.setLineDash([8,9]);line(f.x,f.y,f.ex,f.ey,c,4);ctx.setLineDash([])
 }
 if(u>=1)return
 const offset=({star:65,paper:27,water:21,venom:16,swarm:29,flame:8})[mat]||0
 const x=f.x+dx*u,y=f.y+dy*u-offset*sin(u*PI)
 if(!heavyScene&&head==='twins')flight(f.k,x,y-19*sin(u*PI),a,t*4+q+1)
 flight(f.k,x,y,a,t*3+f.id*.63+u,u)
}
function statusArt(f,q){
 const k=f.k,c=materials[sigOf(k)[0]],alive=f.victim?.hp>0
 const x=alive?f.victim.x:f.x,y=alive?foeY(f.victim):f.y
 ctx.translate(x,y-25-17*q)
 const w=16+5*sin(PI*q)
 if([27,29,113].includes(k)){
  oval(0,0,w,w,'#11233ada',c,3)
  ctx.rotate(-q*T);line(0,0,0,-14,cream,3);line(0,0,10,0,c,3)
 }else{
  poly([[-w-3,0],[0,-w-4],[w+3,0],[0,w+4]],'#11233ae6',c,2)
  txt(sigOf(k)[2],0,0,20,cream,2)
 }
}
function impactArt(f,q){
 if(f.kind==='fade')return
 const [mat,head,label]=sigOf(f.k),c=materials[mat],r=1-q
 const alive=f.victim?.hp>0,xx=alive?f.victim.x:f.x,yy=alive?foeY(f.victim):f.y
 ctx.translate(xx,yy)
 if(f.kind==='sigil'){
  oval(0,0,99*(.45+q),49*(.45+q),null,c,6*r)
  txt(label,0,-37*q,45,c,5)
  return
 }
 const block=f.kindHit==='block'
 ctx.scale(f.kindHit==='heavy'?1.27:1,f.kindHit==='heavy'?1.27:1)
 if(block){
  path(()=>ctx.arc(4,0,22+24*q,1.88,4.47),null,'#bda6fd',10*r+1)
  path(()=>ctx.arc(4,0,23+24*q,1.9,4.5),null,cream,3*r+.1)
  return
 }
 if(q<.52)star(-10,0,(1-1.9*q)*27,cream,null,6,.29)
 if(mat==='seal'||mat==='paper'||mat==='logic'){
  ctx.translate(-18,-9-30*q);ctx.rotate(-.28+.22*q)
  if(mat==='paper'){
   rect(-16,-21,32,40,4,'#fff2cc',K,3)
   for(let j=0;j<3;j++)line(-10,-16+j*4,10-j*4,-16+j*4,'#755947',1.7)
   rect(-4,-2,25,25,3,null,'#d53f3e',2.5);txt(label,9,11,19,'#c6322e')
  }else{
   if(mat==='logic')poly([[0,-28],[27,0],[0,28],[-27,0]],'#112342d4',c,2)
   else rect(-22,-22,43,43,6,'#681635d6',c,3)
   txt(label,0,0,mat==='logic'?30:28,cream,2)
  }
  return
 }
 if(mat==='frost'||mat==='prism'){
  for(let i=-1;i<=1;i++){
   const x=i*19,b=26+q*7,h=31-abs(i)*16+q*14
   poly([[x-11,b],[x+8*i,-h],[x+12,b]],i===0?c:c+'cd','#eaffff',2)
   poly([[x-8,b],[x+8*i,-h],[x+1,b-10]],'#ffffffad')
  }
 }else if(mat==='arc'){
  for(let i=0;i<3;i++){
   ctx.rotate(T/3);const j=sin(f.id+i+t*51)*10
   path(()=>{ctx.moveTo(0,0);ctx.lineTo(17,j);ctx.lineTo(23,-j);ctx.lineTo(44+q*24,7)},null,c,5*r+.6)
  }
 }else if(mat==='time'||mat==='void'||mat==='sound'||mat==='water'){
  for(let i=0;i<2;i++)oval(0,0,14+q*45+i*12,(mat==='water'?.5:1)*(14+q*45+i*12),null,i?c:cream,r*4+.1)
  if(mat==='time'){ctx.rotate(-q*9);line(0,0,0,-24,c,5);line(0,0,14,0,cream,4)}
  if(mat==='void'){ctx.rotate(q*7);star(0,0,29*r,'#312056',c,4,.27,3)}
 }else if(mat==='chain'||mat==='thorn'){
  for(let i=0;i<3;i++){ctx.rotate(1.1);oval(0,0,38,q*9+6,null,c,3)}
 }else if(mat==='fang'){
  for(let j of [-1,1])for(let a of [-1,0,1]){
   const y=j*(37-q*32)
   poly([[a*17-8,y],[a*17+8,y],[a*17,y-j*20]],cream,K,2)
  }
 }else if(mat==='steel'||mat==='pierce'||mat==='swarm'){
  ctx.rotate(-.7+(f.k%5)*.35)
  poly([[-24,-2],[4,-5],[55*q+16,0],[7,6]],c,K,1)
  if(!heavyScene)line(-27,0,37*q,0,cream,3)
 }else if(mat==='flame'){
  for(let i=-1;i<=1;i++)img('flame',i*16,12-q*(30+9*i),.45*r,.55*r+.21,PI+.37*i)
 }else if(mat==='venom'){
  for(let j=0;j<4;j++)oval(-14+10*j,13-51*q+sin(f.id+j)*13,5+j,7+j,c,'#337030',2)
 }else{
  ctx.rotate(q*5);star(0,0,34*r,c,null,mat==='star'?5:8,.38)
 }
 if(!heavyScene)for(let j=0;j<4;j++){
  let a=f.id+j*1.57,d=23+45*q
  oval(d*cos(a),d*sin(a)+31*q*q,4*r,6*r,j%2?cream:c)
 }
}
// Each defender has a body material independent of the weapon it uses.
// Impacts only animate the sprite and particles. All damage is decided by Battle.
const shells=(`
ember quill nectar bolt shard ember star
bark feather ember steel bark leaf feather shard steel vine
ember acid splash bolt shard shard acid ember feather coal
time vine time steel glow feather time void void pulse
quill bubble jaw shard glow sponge bark bark steel paper
seal paper seal paper vine chain steel time glow bark
rune rune rune void bark rind shard rune bark moss
stone pod coin petal steel bark husk ember husk bark
splash medic bubble pulse vine resin pulse honey petal glow
steel jaw thread spring pulse steel coal feather void bark
time petal rind bark ember time bark bolt glow shard
bolt quill petal rune shard nectar time acid bark chain
`).trim().split(/\s+/)
shells.push('glow')
const shellsTint={ember:'#ff7234',quill:'#b6dc52',nectar:'#ffcf48',bolt:'#54ebff',shard:'#9befff',star:'#ffb9fa',
 bark:'#d49b61',feather:'#cdfff2',steel:'#ffc583',leaf:'#91ef67',vine:'#60cf95',acid:'#d0ff4c',splash:'#4bd0ff',
 coal:'#ff5944',time:'#ffdd83',glow:'#fff580',void:'#bb8dff',pulse:'#98ffff',bubble:'#6befff',jaw:'#ffe3aa',
 sponge:'#f2e978',paper:'#ffeac5',seal:'#ff7790',chain:'#c5b7ff',rune:'#80f9ff',rind:'#e1ff9d',moss:'#b6e062',
 stone:'#ffcf83',pod:'#b7ef79',coin:'#ffda4e',petal:'#ff98b9',husk:'#ffd961',medic:'#b5ffda',resin:'#ffb046',
 honey:'#ffbe37',thread:'#daf4ff',spring:'#e7abff'}
const tough=new Set(['bark','steel','resin','stone','shard','quill','coal'])
const soft=new Set(['sponge','splash','bubble','spring','rind','pod','moss','nectar','honey'])
function plantPose(k,x,y,s,clock,recoil,hit,dir=1,shock=1){
 if(!hit&&!recoil){gardenActor(k,x,y,s,clock);return}
 const body=shells[k],rigid=tough.has(body),squash=soft.has(body),mode=action(k).mode
 const h=clamp(hit/.34),u=1-h,wince=sin(u*PI*1.66)*h*shock,shake=h*sin(u*(21+k%7))
 const act=sin(PI*clamp(recoil/(mode==='support'||mode==='supply'?.14:.22)))
 const jab=mode==='melee'||mode==='snare',aim=mode==='bolt'
 const tilt=-(rigid?.075:squash?.14:.25)*(1+k%4*.08)*wince*dir+(jab?.24:aim?-.092:0)*act
 const compress=(rigid?.075:squash?.43:body==='paper'?.46:.2)*wince+act*(jab?.09:aim?-.05:mode==='trap'?.26:-.096)
 trans(()=>{
  ctx.translate(x+dir*(shake*(rigid?4:1.9)-wince*7)+(jab?11:aim?-7:0)*act,y-(rigid?1:6)*abs(wince))
  ctx.rotate(tilt);ctx.scale(1+compress*.52,1-compress)
  gardenActor(k,0,0,s,clock)
 })
}
function bruiseArt(f,q){
 const {k,kindHit:why}=f,body=shells[k],c=shellsTint[body],flip=f.dir||1
 const r=1-q,dx=24+4*sin(k*13),dy=-10+7*cos(k*17),n=heavyScene?4:6+k%3
 ctx.translate(f.x,f.y);ctx.scale(flip,1)
 if(why==='block'){
  for(let j=0;j<2;j++)path(()=>ctx.arc(0,0,42+j*9+q*9,-1.28,1.19),null,j?'#78dfff':cream,2+5*r)
  for(let j=-1;j<=1;j++)sparkle(45+q*26,j*(16+22*q),10*r,1,c)
  return
 }
 if(why==='poison'){
  for(let j=0;j<3;j++)oval(sin(j*8+k)*26,24-j*16-36*q,5+3*r,7,'#982da7','#efadff',2)
  return
 }
 ctx.translate(dx,dy)
 if(q<.51){
  const a=1-q/.51
  if(why==='bite'){
   // Two closing rows of tooth impressions, kept on the wounded side.
   for(let j of [-1,1])for(let i=-1;i<=1;i++){
    const x=i*11,y=j*(6+12*a)+i*3
    poly([[x-6,y],[x+6,y+2],[x-3,y-j*10]],cream,'#803e3b',1.8)
   }
  }else{
   star(0,0,35*a,cream,'#ff6745',7,.38,3)
   for(let i=-1;i<=1;i++)line(0,0,-a*(46-i*6),i*22*a,c,4*a)
  }
 }
 if(['pulse','time','void','glow','spring'].includes(body)){
  for(let i=0;i<2;i++)oval(-dx,-dy,42+q*23-i*9,(body==='spring'?.42:1)*(39+q*27-i*9),null,c,3*r+.5)
  if(body==='time')trans(()=>{ctx.translate(-dx,-dy);ctx.rotate(-q*12);line(0,0,0,-28,cream,4);line(0,0,17,0,c,4)})
 }
 if(body==='thread'||body==='chain'){
  for(let j=-1;j<=1;j++)path(()=>{ctx.moveTo(-44,27*j);ctx.quadraticCurveTo(-10-42*q,35*j,24+16*q,j*25)},null,c,3*r)
 }
 if(body==='quill'){
  for(let j=-1;j<=1;j++)poly([[-1,j*19-6],[19*r+10,j*27],[-4,j*19+7]],c,K,2)
 }
 const force=f.force||1
 for(let j=0;j<n;j++){
  const a=(k*1.117+j*2.4),far=(17+q*(38+17*cos(k+j)))*(.78+force*.26)
  const x=cos(a)*far-17*q,y=sin(a)*far-q*33+q*q*(body==='ember'?2:47)
  ctx.save();ctx.translate(x,y);ctx.rotate(a+q*(j%2?4:-5))
  const z=(.59+.47*r)*(.84+(k+3*j)%5*.083);ctx.scale(z,z)
  switch(body){
   case 'shard':case 'stone':case 'resin':case 'jaw':
    poly([[-7,6],[0,-12],[6,1],[2,8]],c,'#fffdd9',1.5);poly([[0,-12],[6,1],[2,8]],'#ffffff8a');break
   case 'bark':case 'quill':case 'husk':case 'coal':
    poly([[-4,-9],[4,-6],[3,2],[-1,12],[-5,4]],j%2?c:body==='coal'?K:'#925a32',K,1.4)
    line(-2,-6,0,4,cream,1.4);break
   case 'bolt':case 'steel':
    if(body==='bolt')poly([[-1,-15],[6,0],[1,0],[4,13],[-5,-1],[0,-1]],c,cream,1.6)
    else{line(-11,0,13,0,c,4);line(-1,0,13,0,cream,2);if(j===0)sparkle(0,0,13)}
    break
   case 'ember':case 'star':case 'glow':case 'pulse':case 'void':
    star(0,0,10,j%2?c:cream,null,body==='star'?5:4,.29);break
   case 'bubble':case 'splash':case 'acid':case 'sponge':case 'honey':case 'nectar':case 'coin':case 'pod':
    oval(0,0,5+j%3,body==='sponge'?5:8,body==='bubble'?'#6bddfe50':c,body==='coin'?'#bf7921':cream,1.6)
    oval(-2,-3,2,2.4,cream);break
   case 'paper':case 'seal':
    poly([[-8,-7],[5,-6],[8,6],[1,4],[-5,9]],cream,'#ad683f',1)
    line(-5,-3,3,-2,'#bd5248',1.8);break
   case 'rune':case 'time':case 'chain':case 'thread':
    if(!heavyScene&&j<3){ctx.rotate(-a-q*(j%2?4:-5));txt(sigOf(k)[2],0,0,18,c,3)}
    else poly([[0,-8],[6,0],[0,8],[-6,0]],null,c,2);break
   case 'medic':line(-6,0,6,0,c,4);line(0,-6,0,6,c,4);break
   default:
    path(()=>{ctx.moveTo(-10,0);ctx.quadraticCurveTo(1,-12,10,-1);ctx.quadraticCurveTo(0,10,-10,0)},c,'#23432b',1)
    line(-8,0,5,0,cream,1.2)
  }
  ctx.restore()
 }
}
function swingArt(f,q){
 const {k,x,y,dx}=f,r=1-q,s=sin(PI*q),c=materials[sigOf(k)[0]]
 ctx.translate(x,y)
 if(k===96){
  const end=25+dx*(1-(1-s)**4)
  for(let j of [-1,0,1]){
   const h=j*14,d=end*(1-abs(j)*.25)
   line(10,h,d,h,K,7);line(10,h,d,h,'#91df67',4)
   poly([[d+10,h],[d-18,h-7],[d-15,h],[d-18,h+7]],cream,K,2)
  }
 }else if(k===15){
  const a=clamp(q*3)
  ctx.translate(6,42);ctx.rotate(-1.1*(1-a))
  line(0,0,dx*.65,0,K,14);line(0,-2,dx*.65,-2,'#e9b66d',7)
  rect(dx*.61,-40,51,58,9,'#404459',K,4);rect(dx*.61+5,-34,40,14,5,c)
  if(q>.27){oval(dx*.5,0,dx*.47*a,16*a,null,c,5*r);for(let j=0;j<4;j++)poly([[56*j+60,0],[56*j+87,-29*r],[56*j+80,0]],cream)}
 }else if(k===87){
  for(const j of [-1,1])trans(()=>{ctx.scale(j,1);path(()=>{ctx.moveTo(16,30);ctx.quadraticCurveTo(118,18,145,-45);ctx.quadraticCurveTo(107,42,16,30)},cream,c,2)})
 }else if(k===39){
  for(let j of [-1,1])for(let i=0;i<4;i++){
   const y=j*(42-28*s)
   poly([[24+21*i,y],[43+21*i,y],[33+21*i,y-j*22]],cream,'#734132',2)
  }
 }else if(k===1){
  for(let j=-2;j<=2;j++)poly([[30,j*9-6],[40+dx*.65*s-abs(j)*12,j*19],[30,j*9+7]],gold,K,2)
 }else if(k===90){
  for(let i=0;i<4;i++)oval(57,36-i*s*22,30,7,null,i%2?c:cream,4)
 }else if(k===93){
  oval(37,42,80*s,15*s,null,gold,5*r)
  for(let i=0;i<5;i++)line(32,39,32+42*cos(i*4)*s,36-(31+i*12)*s,cream,4*r)
 }
}
function ritualArt(f,q){
 const k=f.k,mode=action(k).mode,c=materials[sigOf(k)[0]],a=1-q
 ctx.translate(f.x,f.y)
 if(f.kind==='snare'){
  let dx=f.ex-f.x,dy=f.ey-f.y
  for(let j of [-1,1])path(()=>{ctx.moveTo(0,0);ctx.quadraticCurveTo(dx*.5,dy*.5+(k===88?34:19)*j*a,dx,dy)},null,j===1?cream:c,3*a+1)
  ctx.translate(dx,dy)
  for(let i=0;i<3;i++){ctx.rotate(PI/3);oval(0,0,32+10*a,10+6*a,null,c,2.5)}
 }else if(mode==='wave'||mode==='sonar'){
  for(let j=0;j<3;j++)path(()=>ctx.arc(0,0,17+q*(mode==='sonar'?143:98)+15*j,mode==='sonar'?0:-.88,mode==='sonar'?T:.88),null,c,4*a+.3)
 }else if(mode==='support'){
  oval(0,26,40+19*q,14+4*q,null,c,4*a+.1)
  for(let j of [-1,1])sparkle(j*38,23-68*q,11*a,1,c)
 }else{
  oval(0,41,48+21*q,14+9*q,null,c,3*a+.1)
  if(!heavyScene)txt(sigOf(k)[2],0,-47-21*q,24,c,4)
 }
}
if(typeof module!=='undefined')module.exports={signatures,materials,shells,shellsTint}

let exampleStart=0,exampleId=-1,exampleHurt=''
function combatExample(k){
 if(k===SLAYER)return divineExample()
 if(exampleId!==k){exampleId=k;exampleStart=t}
 const {mode,label,reach}=action(k),kind=instant(k)?'':exampleHurt
 const receive=!!kind||passive(k),shot=kind==='shot'||(!kind&&[41,44].includes(k))
 const duel=receive&&!shot,contact=mode==='melee'||mode==='trap'||mode==='snare'
 const supply=!receive&&mode==='supply',aid=!receive&&(mode==='support'||[100,102].includes(k))
 const self=aid&&k===38,block=k===38&&receive
 const phase=((t-exampleStart)%2.25)/2.25,u=clamp((phase-.12)/.35),q=clamp((phase-.47)*2.25/.4)
 const hit=q>0&&q<1,hurt=receive&&hit?max(0,.34-.4*q):0,animated=phase>.47
 const control=utility.has(k)||k===113
 const strike=!receive&&!aid&&!supply&&!control&&![97,98,99,103,105].includes(k)
 const reflect=duel&&[1,37,108].includes(k)
 const theme=sigOf(k),color=materials[theme[0]],y=838
 let px=supply||self?772:duel?698:contact?650:573
 let tx=duel?px+73+(1-u)*175:contact?px+(k===96?259:k===15?161:k===89?169:85)+135*(1-u):951
 if(!receive&&k===90&&animated)tx+=172*clamp((phase-.47)*4)
 if(!kind&&k===46&&animated)tx+=111*clamp((phase-.47)*4)
 if(!kind&&[43,45].includes(k)){shadow(px-119,y,.55);plant(k===45?37:0,px-119,y,.55,t)}
 if(!kind&&k===43&&phase>.51)hpbar(px-119,y+4,.78)
 const input=kind==='bite'?'撕咬受击':kind==='shot'?'远袭受击':label
 rect(473,692,603,173,20,'#0b1f38',K,4)
 rect(477,696,595,165,18,grad(705,143,color+'21','#0c1f38'),color+'7f',2)
 txt(input,500,719,21,receive&&kind?'#ffa993':color,0,K,'left')
 txt(allies[k][0]+'  /  '+allies[k][1],1048,719,20,cream,0,K,'right')
 line(509,y+1,1040,y+1,'#7396a74a',2)
 const fx=(draw,o,p=q)=>trans(()=>{ctx.globalAlpha=1-p*p;draw({k,id:k,...o},p)})
 const selfFX=(draw,o={},p=q)=>fx(draw,{x:px,y:y-45,...o},p)
 const recoil=receive||instant(k)?0:isBolt(k)?max(0,.22-abs(phase-.155)*3):hit?max(0,.22-q*.36):0
 shadow(px,y,.67);plantPose(k,px,y,.638,t,recoil,hurt,1,block?.32:1.19)
 if(receive){
  const bite=duel?sin(PI*clamp((phase-.38)*4.5)):0
  shadow(tx,y,.56);monster(shot?15:0,tx+8*sin(q*PI)*(reflect?1:0),y,.431,t*2,0,bite,false)
  if(shot&&u>0&&u<1)electric(tx-20,y-53,tx-20+(px-tx+47)*u,y-53,'#ff7165')
  if(block)oval(px,y-45,46,50,'#76ebff18','#7de4ff',3)
  if(hit){
   selfFX(bruiseArt,{kindHit:block?'block':shot?'shot':'bite',dir:1})
   if(reflect)fx(impactArt,{x:tx,y:y-50,kind:'strike'})
   if(k===1&&!shot)selfFX(swingArt,{dx:100})
   if(k===40&&!shot)oval(tx,y-9,36,7,null,'#8cdfff',4)
  }
  let note=block?'护盾吸收':reflect?'反击':k===40&&!shot?'减速':k===42?'蓄能':!kind&&k===46?'复生':!kind&&k===45?'联防':!kind&&k===43?'遗志治疗':k===44&&shot?'减伤':k===41&&shot?'吸引火力':''
  if(!kind&&k===46&&hit)oval(px,y-10,44*q,12*q,null,mint,4)
  if(phase>.47&&phase<.85&&note)txt(note,duel?976:763,790,23,reflect?gold:mint,4)
 }else if(supply){
  if(phase>.22&&phase<.85){
   const lift=clamp((phase-.22)/.63)
   for(let i=-1;i<=1;i++)sparkle(px+82+14*i,y-8-66*lift+10*sin(i*4),11*(1-lift),1,gold)
   txt(k===74?'怒气 ↑':k===112?'怒气 +11':'能量 ↑',px+132,y-35-27*lift,24,gold,4)
  }
 }else if(aid){
  if(self)tx=px
  else{shadow(tx,y,.64);plant(1,tx,y,.64,t)}
  const shield=[38,82,86].includes(k),boost=[80,102].includes(k)
  if(!self&&!shield&&!boost)hpbar(tx,y+4,animated?.69:.3)
  if(phase>.47&&phase<.89){
   if(shield)oval(tx,y-43,46,48,'#7effff23','#80efff',3)
   else for(let j of [-1,1]){
    const x=tx+44*j,v=y-28-36*clamp((phase-.47)*3)
    if(boost)poly([[x-7,v],[x,v-10],[x+7,v]],null,gold,4)
    else{line(x-7,v,x+7,v,mint,5);line(x,v-7,x,v+7,mint,5)}
   }
   if(!self)txt(boost?'加速':shield?'护盾':k===54?'免死':'治疗',761,792,23,mint,3)
  }
  if(hit)selfFX(ritualArt)
 }else{
  const lift=k===90&&animated?41*sin(PI*clamp((phase-.47)*4)):0
  if(k===103&&animated)tx+=47*q
  if(k===27||k===113)tx-=animated?0:130
  if(k===52||k===95){
   shadow(813,y,.56);monster(0,813,y,.4,t*2,0,0,false)
   if(hit&&k===52){line(813,y-47,tx,y-47,color,3);fx(statusArt,{x:813,y:y-38})}
   if(hit&&k===95)fx(impactArt,{x:813,y:y-45,kind:'strike'})
  }
  const enemy=k===83||k===31?10:k===88||k===94?2:k===35||k===91?15:0
  shadow(tx,y,.63);monster(enemy,tx+(strike?8*sin(q*PI):0),y-lift,.418,t*2,0,0,false)
  if(isBolt(k)&&u>0&&u<1)flight(k,px+38+(tx-px-38)*u,y-49-sin(u*PI)*(k===6||k===21?46:12),0,u*2,u)
  if(mode==='arc'&&u>.73&&!animated)electric(k===3?px+32:tx-22,k===3?y-46:y-103,tx,y-43,color)
  if(hit){
   if(contact&&mode!=='snare')selfFX(swingArt,{dx:k===96?270:k===15?207:reach})
   if(mode==='snare')selfFX(ritualArt,{kind:'snare',ex:tx,ey:y-46})
   if(['wave','cast','sonar'].includes(mode))selfFX(ritualArt)
   if([5,6,21,24,34,90,93,101,104,111].includes(k)){
    oval(tx,y-36,81*q,41*q,null,color,6*(1-q));star(tx,y-42,42*(1-q),gold,null,9,.36)
   }
   if(strike)fx(impactArt,{x:tx,y:y-46-lift,kind:'strike'})
   else if(control&&k!==89)fx(statusArt,{x:tx,y:y-38})
   else if(![89,99,103].includes(k))fx(impactArt,{x:tx-20,y:y-38,kind:'sigil'})
  }
 }
 const insideDemo=zone('demo',473,692,603,173,()=>{exampleStart=t;cue(receive?'pHurt':'perform',k,800,true)})
 if(insideDemo)txt('重播',505,839,16,mint,2,K,'left')
}
