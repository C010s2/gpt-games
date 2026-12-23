// Additional character rigging and painted emblems.
function badgeShape(n,x,y,s,hue){
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 const ring=(r,c=cream)=>oval(0,0,r,r,null,c,4)
 switch(n%10){
 case 0:star(0,0,17,hue,K,5,.49,3);break
 case 1:poly([[3,-18],[-13,2],[-4,2],[-9,17],[14,-4],[4,-4]],hue,K,3);break
 case 2:for(let i=0;i<3;i++){ctx.rotate(PI/3);line(-13,0,13,0,hue,4)}oval(0,0,5,5,cream);break
 case 3:ring(12,hue);line(0,0,0,-8,cream,3);line(0,0,7,4,cream,3);break
 case 4:poly([[0,-16],[15,-10],[12,6],[0,17],[-12,6],[-15,-10]],hue,K,3);line(0,-8,0,8,cream,4);break
 case 5:for(let a of [-1,1])oval(a*7,0,8,10,null,hue,4);break
 case 6:poly([[-15,11],[0,-16],[15,11]],null,hue,4);oval(0,3,3,3,cream);break
 case 7:oval(0,0,14,14,hue,K,2);oval(0,0,7,7,null,'#c07036',3);break
 case 8:line(-11,0,11,0,hue,8);line(0,-11,0,11,hue,8);break
 case 9:for(let a of [-1,1]){line(-10*a,10,10*a,-10,hue,5);oval(-10*a,10,4,4,hue)}break
 }
 })
}
function shootLeaf(x,y,r,s,col,light){
 trans(()=>{
 ctx.translate(x,y);ctx.rotate(r);ctx.scale(s,s)
 path(()=>{ctx.moveTo(0,0);ctx.quadraticCurveTo(-37,-23,0,-58);ctx.bezierCurveTo(10,-32,33,-26,0,0)},col,K,4.2)
 path(()=>{ctx.moveTo(-7,-11);ctx.quadraticCurveTo(-22,-28,-1,-49);ctx.lineTo(-3,-23)},light)
 line(0,-5,1,-29,'#0c302f96',2)
 })
}
function newPlant(k,x,y,s,clock,hit){
 const f=family(k),a=(k-7)%10,h=(k*137.508+f*22)%360,shade=(n,v)=>'hsl('+((h+n+360)%360)+' 85% '+v+'%)'
 const mid=shade(0,55),lo=shade(-16,32),hi=shade(26,73),core=palettes[f]
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 const pace=[1.7,3.4,2.4,5.7,2.1,2.9,2.2,4.5,5,6.1,4.9,1.4,1.95,4.2,2,2.2,3.7][+bloomCast[k][0]]
 const w=sin(clock*pace+k+x*.04),wide=f===4||f===9,base=wide?-61:-80
 img('base'+(f===3||f===6?1:0),0,0,wide?1.13:1,wide?.82:1,.03*w)
 if(!wide){line(-1,-22,4*w,base,K,17);line(-1,-22,4*w,base,'#55cb59',9)}
 for(let i of [-1,1])shootLeaf(i*11,-11,i*(1.12+w*.12),.85,mid,hi)
 ctx.translate(w*4-13*hit,base+4*w+7*hit);ctx.rotate(.066*w-.11*hit)
 if(f===11){
  for(let j=0;j<9;j++){let u=j*T/9+clock*.44;shootLeaf(0,0,u,1.48,j%2?gold:lo,j%2?cream:hi)}
  oval(0,0,69,66,null,K,8);oval(0,0,68,66,null,gold,4)
  for(let i of [-1,1]){star(i*66,w*24*i,14,cream,K,4,.44,3);badgeShape(family(recipe(k).parents[i>0?0:1]),i*49,-42,.93,gold)}
 }
 if(f===1)for(let i=0;i<4;i++)shootLeaf(-15,-10,-1.53+.48*i,1.18+sin(i)*.19,core,cream)
 if(f===2||f===8)for(let i=0;i<7;i++)shootLeaf(0,0,i*T/7+w*.12,1.26+.09*cos(3*i),i%2?lo:core,hi)
 if(f===3||f===10){
  oval(0,-4,69,48,null,K,10);oval(0,-4,69,48,null,core,5)
  for(let i of [-1,1])star(i*64,sin(clock*3)*i*27,15,gold,K,4,.41,3)
 }
 if(f===4){
  if(a===0||a===3){star(0,3,79,a===0?'#945030':'#679cef',K,a===0?13:8,.67,4);star(0,3,71,a===0?gold:'#89ffff',null,a===0?13:8,.67)}
  if(a===1)for(let i=0;i<3;i++)oval(i*46-44,-24+sin(i*7)*39,25,26,'#63e5ffab',cream,3)
  if(a===2||a===7||a===9)for(let i=0;i<5;i++){
   let u=(i-2)*.705
   trans(()=>{ctx.rotate(u);rect(-18,-73,36,55,9,[2,7].includes(a)?'#55987e':'#fff4db',K,4)
   if(a===7)oval(0,-60,5,5,gold,K,2);if(a===2)poly([[-9,-65],[0,-84],[9,-65]],cream,K,3)})
  }
  if(a===5)for(let j=0;j<9;j++)oval(47*sin(j*.7),47*cos(j*.7),18,22,'#8ddb51',K,4)
  if(a===6)for(let i=0;i<3;i++)poly([[-69,33-i*24],[0,-23-i*24],[69,33-i*24]],i%2?'#60c578':'#0c775a',K,4)
  if(a===8)for(let j of [-1,1]){oval(j*47,-13,23,38,lo,K,4);oval(j*47,-13,13,27,gold,K,4)}
 }
 if(f===5){
  for(let i of [-1,1])trans(()=>{ctx.scale(i,1);ctx.rotate(.1*w)
   poly([[20,5],[65,-56],[72,-37],[60,-18],[79,-31],[64,10],[51,22],[29,23]],i>0?core:'#ffcd69',K,4)
   line(33,5,60,-24,cream,4)})
  if(a%2)oval(0,-60,40,11,null,gold,5)
 }
 if(f===9){
  for(let i of [-1,1])trans(()=>{ctx.scale(i,1);ctx.rotate(-.18*w);
   poly([[21,48],[60,22],[68,-21],[58,-43],[44,-23],[50,-16],[31,-6],[48,3],[34,13],[46,20],[16,26]],core,K,4)
   oval(56,18,6,6,cream,K,2)})
 }
 if(f===7){for(let i of [-1,0,1]){line(0,-13,i*38,-59+abs(i)*9,K,9);oval(i*38,-59+abs(i)*9,15,15,gold,K,4)}}
 if(f===6)for(let i of [-1,1]){
  line(i*36,0,i*55,-46,K,9);poly([[i*55,-62],[i*68,-47],[i*55,-32],[i*42,-47]],core,K,3)
 }
 // Each row of the collection has its own seed profile.
 const sh=(v,b,l=4)=>{
 switch(a){
 case 0:oval(0,0,54,48,v,b,l);break
 case 1:path(()=>{ctx.moveTo(0,-69);ctx.bezierCurveTo(60,-16,89,42,0,49);ctx.bezierCurveTo(-78,42,-61,-19,0,-69)},v,b,l);break
 case 2:rect(-50,-46,100,96,21,v,b,l);break
 case 3:poly([[-57,-18],[-35,-52],[21,-56],[55,-22],[46,27],[9,54],[-42,34]],v,b,l);break
 case 4:oval(0,8,44,45,v,b,l);break
 case 5:path(()=>{ctx.moveTo(0,-33);ctx.bezierCurveTo(-57,-81,-102,7,0,54);ctx.bezierCurveTo(109,2,47,-79,0,-33)},v,b,l);break
 case 6:oval(0,0,40,57,v,b,l);break
 case 7:poly([[-60,-53],[-21,-34],[0,-47],[20,-34],[55,-53],[47,21],[18,47],[-18,47],[-51,22]],v,b,l);break
 case 8:rect(-52,-42,104,90,43,v,b,l);break
 case 9:path(()=>{ctx.moveTo(-56,11);ctx.quadraticCurveTo(-56,-50,27,-59);ctx.lineTo(17,-36);ctx.bezierCurveTo(87,-37,58,51,0,51);ctx.quadraticCurveTo(-51,48,-56,11)},v,b,l);break
 }
 }
 sh(lo,K,5)
 trans(()=>{ctx.translate(0,-6);ctx.scale(.91,.83);sh(grad(-48,75,hi,mid),null)})
 if(f===10){star(0,-58,18+sin(clock*5)*6,cream,K,4,.32,3)}
 if(k===41){rect(-12,-74,24,30,6,gold,K,4);shine(0,-9,99,'#ff9e38',.72)}
 if(k===39||k===88){for(let i=0;i<4;i++){let x=-26+18*i;poly([[x,28],[x+11,28],[x+6,42]],cream,K,2)}}
 if(k===38||k===82)oval(0,0,64,64,'#62faff33','#c6faff',4)
 if(a===4){path(()=>{ctx.moveTo(-64,-15);ctx.bezierCurveTo(-56,-94,53,-77,65,-14);ctx.quadraticCurveTo(5,1,-64,-15)},core,K,5)
 for(let i of [-1,1])oval(33*i,-31,9,7,cream)}
 if(a===6||a===8)for(let i of [-1,1])shootLeaf(29*i,15,i*1.19,.72,mid,hi)
 if(a===0||a===2||a===8||a===9)for(let i of [-1,1])shootLeaf(-8,-33,i*.86,.74,'#69c73d','#d7ff61')
 plantFace(k,clock,w,mid,hi)
 if([17,18,19,20,21,22,23,24,25,26].includes(k)){
   let j=k-17
   for(let i=0;i<3;i++){
    let u=-58+55*i,v=-51+sin(i+clock*2.8)*7
    if(j===0||j===7||j===9)poly([[u-8,v],[u,v-24],[u+5,v],[u,v+9]],'#ff9a25',K,2)
    else if(j===1||j===6)oval(u,v,8,9,'#cbf933',K,2)
    else if(j===2||j===4)star(u,v,12,'#b6faff',K,6,.53,2)
    else if(j===3)img('bolt',u,v,.39)
    else sparkle(u,v,12)
   }
 }
 if(f===3||f===6)num(['↶','⇄','Ⅱ','Ω','✧','»','⇆','●','×','≈'][a],46,31,25,gold,5)
 sparkle(29,-21,6,.95)
 })
}
const ghoulLooks=['#8ceed6','#55bafa','#b698ff','#ffad32','#f675c0','#5dff88','#ff8852','#fc5652','#91dcff','#ffb451','#7bdeff','#8bed67']
function extraMonster(k,x,y,s,walk,hit,biting,shield){
 const j=k-8,h=ghoulLooks[j%12],b=({9:2,30:2,11:1,16:1,26:1,29:1,32:1,35:1,37:1}[k]??0)
 const z=s*(k===35?1.19:k===29?1.08:1)
 if([13,15,35,37].includes(k))oval(x+35*z,y-109*z,48*z,53*z,h,K,4*z)
 monster(b,x,y,z,walk,hit,biting,false,k)
 trans(()=>{
 ctx.translate(x+hit*6-biting*10,y);ctx.scale(z,z);ctx.translate(-24+3*sin(walk),-170-10*abs(sin(walk))-3*cos(walk*2));ctx.rotate(-.07+sin(walk)*.092)
 if([11,16,26,32,34].includes(k)){
  poly([[-75,56],[-28,38],[20,56],[10,126],[-28,162],[-70,133]],h,K,6)
  oval(-28,93,27,27,K);badgeShape(k===26?6:j,-28,93,1.25,h)
 }else if([12,13,19,23,25,31,33,36,39].includes(k)){
  line(-65,122,-91,6,K,12);line(-65,122,-91,6,h,5);star(-91,7,22,k===36?'#a5ffff':h,K,6,.58,4);oval(-91,7,9,9,cream)
 }else{
  ctx.translate(-44,79+sin(walk*2)*10);ctx.rotate(sin(walk)*.36);ctx.scale(1.31,1.31)
  prop(rotCast[k][1],h,sin(walk*2))
 }
 })
}
function titanic(form,x,y,s,punch=0){
 if(!form){boss(x,y,s,punch);return}
 const h=['','#ffc126','#32e4ff','#bfcaff','#ff3173','#bc66ff'][form]
 trans(()=>{
 ctx.translate(x,y);ctx.scale(s,s)
 if(form===1){
  for(let i of [-1,1]){
   img('wheel',i*119,185,.85,.85,t*i*.45)
   trans(()=>{ctx.scale(i,1);ctx.translate(91,0);ctx.rotate(.15*sin(t*2))
    for(let j=0;j<5;j++)shootLeaf(24,-59+j*45,.48+j*.18,3.28,'#ef6c26',gold)})
  }
  oval(0,0,212,230,'#af4424',K,12);oval(4,-36,186,201,'#ee9333',K,9)
 }else if(form===2){
  for(let a of [-1,1])for(let j=0;j<3;j++){
   let u=a*(269-38*j),v=92+73*j+sin(t*5+j)*14
   line(a*110,59,u,v,K,51);line(a*110,59,u,v,'#349fa6',27)
   oval(u,v,31,34,'#5ae4e3',K,9)
  }
  rect(-192,-201,384,383,76,'#386884',K,12);rect(-177,-182,352,150,41,'#4aa3ac',K,6)
 }else if(form===3){
  for(let i of [-1,1]){
   poly([[i*156,-131],[i*272,-211],[i*257,109],[i*140,292],[i*45,77]],'#658dff',K,9)
   poly([[i*222,-114],[i*235,91],[i*157,221]],'#a2fffc')
  }
  poly([[-185,-174],[17,-230],[182,-142],[179,185],[23,316],[-181,143]],'#516ccc',K,10)
  for(let i=0;i<12;i++){let a=i*T/12;line(184*cos(a),184*sin(a),205*cos(a),205*sin(a),'#eefeff',8)}
 }else if(form===4){
  poly([[-216,-192],[0,-302],[215,-188],[191,54],[245,247],[114,178],[26,312],[-97,179],[-236,258],[-164,37]],'#581f52',K,15)
  for(let a of [-1,1])poly([[0,-108],[a*222,-242],[a*136,73],[a*203,207],[0,97]],'#b32255',K,11)
  for(let i=0;i<3;i++){let u=(i-1)*83;star(u,211-Math.abs(u)*.62,37,gold,K,4,.59,6)}
 }else{
  for(let j=0;j<5;j++){
   let u=-188+97*j+25*sin(3*t+j)
   path(()=>{ctx.moveTo((j-2)*57,74);ctx.quadraticCurveTo(u+91,161,u,290+sin(t+j)*23)},null,K,53)
   path(()=>{ctx.moveTo((j-2)*57,74);ctx.quadraticCurveTo(u+91,161,u,290+sin(t+j)*23)},null,'#8f54cf',34)
  }
  oval(0,0,208,209,'#7c427e',K,12)
 }
 if(form===1||form===3)for(let i=0;i<9;i++){
  let an=PI*(i/8-.5)+.08*sin(t)
  let u=sin(an)*182,v=-cos(an)*168-101
  poly([[u-39,v+20],[u+sin(an)*91,v-cos(an)*118],[u+43,v+13]],h,K,8)
 }
 if(form===2||form===4)for(let i of [-1,1]){
  line(i*166,0,i*225,-261,K,24);line(i*166,0,i*225,-261,h,12)
  star(i*225,-260,62,h,K,form===4?3:5,.59,8)
 }
 zombieHead(39+form,-9,-242,.085*cos(4*t),t,1.53)
 img(form===4||form===1?'crown2':'wizard',-14,-278,1.76)
 if(form===5)for(let i=0;i<7;i++){
  let a=t+.9*i;oval(cos(a)*201,sin(a)*149-30,65,69,h,K,6);img('bad',cos(a)*201,sin(a)*149-30,.81)
 }
 trans(()=>{ctx.rotate(t*.53);star(0,0,174,h,K,8+form,.83,9)})
 oval(0,0,127,127,'#29213e',K,9);oval(0,0,110,110,null,h,11)
 if(form===4){
  for(let i=0;i<3;i++){let a=i*T/3+t*.66;oval(59*cos(a),59*sin(a),35,35,gold,K,7);sparkle(59*cos(a),59*sin(a),23)}
 }else badgeShape([0,7,1,3,6,5][form],0,0,5,h)
 shine(0,0,113,h,.44)
 if(form===1||form===2)img('claw',127-410*punch,115+16*sin(t*5),.89,.89,.2)
 else {
  let u=143-294*punch,v=112+sin(t*4)*21
  star(u,v,89,h,K,form===4?4:7,.55,9)
  oval(u,v,37,39,'#261c4a',K,5);sparkle(u,v,29)
 }
 })
}
function hostile(id,x,y,s){
 if(id===7||id>=foes.length)titanic(id===7?0:id-foes.length+1,x,y-72*s,s*.215)
 else monster(id,x+10*s,y,.562*s,t*2.21+id)
}

