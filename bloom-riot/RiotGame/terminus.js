// The arena is drawn once per crater layout. Heat and ash move on a separate pass.
let ashArena=null,ashKey=''
function endBackdrop(g){
 const key=g.terminus.holes.map(h=>h.r*8+h.c).join(',')
 if(!ashArena||ashKey!==key){
  const original=ctx,im=document.createElement('canvas')
  im.width=1600;im.height=900;ctx=im.getContext('2d',{alpha:false})
  try{
   rect(0,0,1600,900,0,grad(0,900,'#160f24','#ec4527','#471a2c','#190d20','#320e1b'))
   shine(842,193,420,'#ff5b1a',.8)
   oval(842,181,102,102,'#370e20','#ffcb65',7)
   for(let i=0;i<67;i++){
    const x=i*25,h=43+77*(.5+.5*sin(i*5.437))
    poly([[x-51,286],[x+4,281-h],[x+83,286]],i%2?'#2f1020':'#5b2030')
   }
   for(let s of [-1,1]){
    const x=s<0?0:1600
    for(let i=0;i<14;i++){
     const h=218+54*i,w=114+60*sin(i*5.3+s)
     poly([[x,h-61],[x-s*w,h-98],[x-s*(w+27),h+42],[x,h+89]],'#230f22','#773040',4)
     poly([[x,h],[x-s*w,h-98],[x-s*(w-31),h+14]],'#531326')
     line(x-s*w,h-98,x-s*(w-13),h-39,'#f44f26',4)
    }
   }
   rect(172,244,1186,598,24,'#170f1c','#ad4837',6)
   for(let i=0;i<40;i++){
    const [a,b]=xy(floor(i/8),i%8),x=a-71,y=b-94
    rect(x,y,142,109,12,grad(y,109,i%2?'#543749':'#58333b','#2c1e32','#331b28'),'#7c4741',2)
    for(let j=0;j<9;j++)oval(x+12+(j*41+i*17)%116,y+10+(j*17+i*11)%86,2+(i+j)%6,2,'#ff876218')
    if(i%3!==1)trans(()=>{
     ctx.translate(x+(i%2?0:142),y+9+(i*19)%70);ctx.scale(i%2?1:-1,i%4?1:-1)
     const crack=()=>{for(const v of [[0,0],[22,7],[34,1],[47,15],[77,5]])ctx.lineTo(...v)}
     path(crack,null,'#180b1b',6);path(crack,null,'#fa5d30a6',1.9)
    })
   }
   for(const h of g.terminus.holes)craterFloor(h)
  }finally{ctx=original}
  ashArena=im;ashKey=key
 }
 ctx.drawImage(ashArena,0,0)
 for(const h of g.terminus.holes){
  const [x,y]=xy(h.r,h.c)
  shine(x,y+12,90,'#f52b0d',.30+.11*sin(2.7*t))
  for(let j=0;j<18;j++){
   const a=t*.2+j*2.4
   const q=(j*.433+t*.4)%1
   sparkle(x+143*cos(a)*q,y-8+sin(a)*q*91-62*q,3+j%5,sin(PI*q),'#ff9c44')
  }
 }
 for(let j=0;j<(heavyScene?22:62);j++){
  const y=900-(j*141+t*(28+j%7*6))%739,x=(j*213+45*sin(j+t*.6)+1600)%1600
  line(x,y,x+2,y+2+j%5,j%4?'#ff875f8a':'#fff0b6',1+j%3)
 }
}
function craterFloor(h){
 const [x,y]=xy(h.r,h.c)
 trans(()=>{
  ctx.translate(x,y-38)
  const point=(i,r,dy=0)=>{
   const a=i*T/42,k=r*(.953+.052*cos(i*8*T/42)+.042*sin(i*15*T/42))
   return [205*k*cos(a),dy+153*k*sin(a)]
  }
  for(let i=0;i<42;i++){
   const a=point(i,1),b=point(i+1,1),c=point(i,.8,19),d=point(i+1,.8,19)
   const tip=point(i,1.16+.11*sin(i*4))
   poly([a,b,tip],['#281620','#ad3f29','#692832'][i%3],irisInk,2)
   line(...a,...tip,'#fe643a',1.6)
   poly([a,b,d,c],grad(-129,277,'#270b17','#a63429','#ed6331','#2f101b'),irisInk,3)
  }
  const ring=(r,v)=>Array.from({length:42},(_,i)=>point(i,r,v))
  poly(ring(.95,0),grad(-135,265,'#d43712','#310c1b','#130920','#701229'),'#fc7940',4)
  for(let j=0;j<42;j++){
   const a=point(j,.94),b=point(j+1,.94)
   poly([a,b,point(j+.5,.56,31)],j%2?'#3c1629':'#190c19')
   if(j%3===0)line(...a,...point(j,.68,31),'#ff4b1d',3)
  }
  poly(ring(.72,19),'#1b0815','#a1221a',5)
  poly(ring(.57,26),grad(-50,140,'#080416','#110316','#510a14'),'#060817',8)
  oval(0,53,60,16,'#b51e11','#ff5a1e',3)
  oval(0,56,36,7,'#ff9537')
  for(let j=0;j<17;j++){
   const a=j*2.4,u=cos(a)*173,v=sin(a)*130
   poly([[u-18,v+6],[u-9,v-17],[u+4,v-21],[u+16,v+6]],'#432131',irisInk,3)
   poly([[u-18,v+6],[u-9,v-17],[u+4,v-21]],'#ab4937')
  }
 })
}
function endDuration(g){
 return g.n===30?'终焉 · 剩余 '+g.endWaves+' 波':'终焉 · 至本关结束'
}
// Each tentacle is a tapered ribbon with a lit ridge. Proximal motion reaches
// the tip later, so the arms coil and unfurl rather than scaling with the eye.
function unboundFlower(age){
 const q=clamp(age/BLAST_AT),u=q*q,z=1+u*1.86-1.1*clamp((q-.914)/.086)
 const base=age*2.1
 shine(0,0,180+u*450,'#f01c13',.65)
 for(let j=0;j<22;j++){
  const a=T*j/22+.14*sin(base+j*2.4)
  const reach=clamp(age*1.65-j%5*.093)
  if(!reach)continue
  const len=(195+295*q+437*u)*(1+.21*sin(j*4.1))*reach
  const skin=[],ridge=[],back=[],nodes=[]
  let x=0,y=0
  for(let i=0;i<=27;i++){
   const k=i/27,r=(12+29*u)*(1-k**1.4)+1
   const w=a+(.31+k*.99)*sin(base*2.8-k*7+j*1.87)+k*k*1.85*sin(j+base)
   x+=cos(w)*len/28;y+=sin(w)*len/28
   const nx=-sin(w)*r,ny=cos(w)*r
   skin.push([x+nx,y+ny]);back.push([x-nx,y-ny])
   ridge.push([x+.51*nx,y+.51*ny])
   if(i%3===0&&i>6)nodes.push([x-.45*nx,y-.45*ny,r*.28])
  }
  const c=ctx.createLinearGradient(0,0,x,y)
  c.addColorStop(0,'#220914');c.addColorStop(.52,j%2?'#810a29':'#3a1028');c.addColorStop(1,'#ff3631')
  poly(skin.concat(back.reverse()),c,'#160616',3+u*3)
  poly(skin.concat(ridge.reverse()),j%2?'#eb2340':'#b4283f')
  for(const [x,y,r] of nodes)oval(x,y,r,r,'#ff9961','#61142a',2)
 }
 for(let i=0;i<40;i++){
  const a=i*2.4+.18*age,r=(1-(t*.9+i*.183)%1)*(213+u*395)
  sparkle(cos(a)*r,sin(a)*r,4+i%7,.86,i%2?'#ff965c':'#fff6ce')
 }
 trans(()=>{
  ctx.scale(z,z)
  const f=irisMotion({form:'wrath'})
  f.dx*=.41;f.dy+=23;f.tilt=.15*sin(age*14)
  irisPetals(f);captiveEye(f,0)
  shine(f.dx,f.dy,107,'#ff4314',u*.64)
  if(q>.73)shine(f.dx,f.dy,145,'#fff7cb',clamp((q-.73)*3.7))
 })
}
let glassFrame=null
function breakGlass(scene,x,y){
 const frame=document.createElement('canvas');frame.width=1600;frame.height=900
 frame.getContext('2d').drawImage(ctx.canvas,0,0,1600,900)
 const shards=[]
 const corner=(i,k)=>{
  const a=T*(i+.19*sin(i*5+k*19))/22,d=[0,169,410,790,2050][k]*(1+.16*sin(i*21+k*13))
  return [x+cos(a)*d,y+sin(a)*d*.81]
 }
 for(let j=0;j<22;j++)for(let k=0;k<4;k++){
  const i=(j+1)%22,a=corner(j,k),b=corner(j,k+1),c=corner(i,k+1),d=corner(i,k)
  const points=[a,b,c,d],cx=(a[0]+b[0]+c[0]+d[0])/4,cy=(a[1]+b[1]+c[1]+d[1])/4
  const rect=new Path2D()
  rect.moveTo(...a);for(const v of [b,c,d])rect.lineTo(...v)
  rect.closePath()
  const left=max(0,floor(min(...points.map(p=>p[0])))),top=max(0,floor(min(...points.map(p=>p[1]))))
  const w=min(1600,ceil(max(...points.map(p=>p[0]))))-left,h=min(900,ceil(max(...points.map(p=>p[1]))))-top
  if(w>0&&h>0)shards.push({cx,cy,rect,sx:left,sy:top,w,h,delay:k*.101+.09*cos(j*5),spin:sin(k*32+j*4.6)})
 }
 return {scene,frame,shards}
}
function flyShards(glass,x,y,b){
 const {shards,frame}=glass
 for(const piece of shards){
  const {cx,cy,rect,sx,sy,w,h,delay,spin}=piece
  const q=clamp((b-delay)*.91)
  if(q>=1)continue
  trans(()=>{
   const force=q*q*(2.3+.8*spin)
   ctx.translate(cx+(cx-x)*force,cy+(cy-y)*force+355*q*q)
   ctx.rotate(spin*q*1.7);ctx.scale(1+q*.3,cos(q*3.8*spin))
   ctx.translate(-cx,-cy)
   ctx.globalAlpha=1-q*q;ctx.clip(rect)
   ctx.drawImage(frame,sx,sy,w,h,sx,sy,w,h)
   ctx.fillStyle='rgba(239,18,19,'+(.14+q*.29)+')';ctx.fill(rect)
   ctx.strokeStyle='#ffb68b';ctx.lineWidth=2+5*q;ctx.stroke(rect)
  })
 }
}
function plasma(x,y,r,c){
 if(r<=.01)return
 trans(()=>{
  ctx.translate(x,y);ctx.scale(r/70,r/70)
  ironSprite('fire'+c,148,148,()=>{
   const h=ctx.createRadialGradient(-10,16,2,0,0,71)
   const colors=c?['#ffffd9','#ffcb50','#ff5525','#f20915','#8b001800']:['#ff843a','#ff1221','#9b0e1d','#590c1d','#2a001100']
   colors.forEach((s,j)=>h.addColorStop(j/4,s))
   oval(0,0,71,71,h)
   for(let i=0;i<27;i++){
    const a=i*2.4,rad=35+19*sin(i*17)
    const x=cos(a)*rad,y=sin(a)*rad,r=12+6*sin(i*8)
    const layer=ctx.createRadialGradient(x,y,2,x,y,r)
    layer.addColorStop(0,c?'#ffef945e':'#ff572e88')
    layer.addColorStop(1,'#ff2a1300')
    oval(x,y,r,r,layer)
   }
  })
 })
}
function redBlast(x,y,b){
 const q=clamp(b/1.57),rise=1-(1-q)**3
 // Follow the ascending cap upward as the camera pulls back from the impact site.
 const cx=x+(800-x)*rise*.64,top=y+(205-y)*rise,floorY=y+(734-y)*rise
 const scale=clamp(b*3.1),w=(91+rise*301)*scale
 trans(()=>{
  const d=clamp(b*1.31)
  ctx.translate(x,y)
  for(let i=0;i<48;i++){
   const a=i*2.4,width=8+i%9*2,r=(15+2110*d)*(1-.32*abs(sin(i)))
   const u=cos(a),v=sin(a)
   poly([[v*width,-u*width],[u*r,v*r],[-v*width,u*width]],i%2?'#ff461758':'#ffae4254')
  }
  for(let i=0;i<3;i++){
   const r=34+max(0,b-i*.16)*1610
   oval(0,0,r,.75*r,null,'#ff1320a3',56)
   oval(0,0,r,.75*r,null,i?'#ff9c5d':'#fffbd2',10)
  }
 })
 if(!scale)return
 shine(cx,floorY,510*scale,'#f41d13',.79)
 // A stem with a narrow incandescent waist between the dust and the cloud.
 for(let i=0;i<31;i++){
  const a=i*2.4
  plasma(cx+cos(a)*rise*636,floorY+sin(a)*51,(80+29*sin(37*i+b*3))*scale,i%4===0?1:0)
 }
 for(let j=0;j<25;j++){
  const k=j/24,r=(78+220*(k-.43)**2)*scale,v=floorY+(top-floorY)*k
  plasma(cx+sin(j*3+b*4)*39,v,r*1.26,0)
  plasma(cx+sin(j*3+b*4)*23,v,r*.85,1)
 }
 for(let i=0;i<42;i++){
  const h=(i*.69+b*.84)%1,dx=sin(i*5)*scale*(67+221*(h-.45)**2)
  line(cx+dx,floorY+(top-floorY)*h,cx+dx*.84,floorY+(top-floorY)*h+32,i%2?'#ffda8a':'#f33114',2+i%3)
 }
 for(let ring=0;ring<3;ring++){
  for(let i=0;i<34;i++){
   const a=T*i/34+.23*b+ring*.7
   const r=w*(1-ring*.29),v=top+sin(a)*w*.21+ring*17
   plasma(cx+r*cos(a),v,(104+23*sin(i*11+ring*2+b*3))*scale,ring===1||i%5===0?1:0)
  }
 }
 for(let i=0;i<29;i++){
  const u=cos(i*2.4)
  plasma(cx+u*w*.93,top-67*scale+sin(i*2.4)*49,(89+31*sin(i*4+b*6))*scale,i%4?1:0)
 }
 for(let j=0;j<2;j++){
  const r=(1.62-.43*j)*w,h=top+80-158*j
  oval(cx,h,r,w*.17,null,'#ff412d8e',21)
  oval(cx,h,r,w*.17,null,'#fff8c4',3.4)
 }
 shine(cx,top,355*scale,'#ffad61',.72)
 shine(cx,floorY-35,255*scale,'#ffa557',.8)
}
function releaseCinema(g,preview=null){
 const scene=g.release,[x,baseY]=xy(scene.r,scene.c),y=baseY-65,a=scene.time,b=a-BLAST_AT
 // Codex playback owns a separate frame of the arena for the glass shards.
 let glass=preview?preview.glass:glassFrame
 if(b>-.36&&b<1.94&&glass?.scene!==scene){
  glass=breakGlass(scene,x,y)
  if(preview)preview.glass=glass
  else glassFrame=glass
 }
 if(b<0){
  rect(0,0,1600,900,0,'rgba(30,0,17,'+clamp(a*.54,0,.81)+')')
  trans(()=>{
   const j=2+5*(a/BLAST_AT)**2
   ctx.translate(x+j*sin(a*89),y+j*cos(a*97));unboundFlower(a)
  })
  if(a<2.92){
   const w=clamp(a*2.4)*clamp((2.92-a)*3.3)
   trans(()=>{
    ctx.globalAlpha=w;shine(800,126,238,'#cb1326',.45)
    txt('弑神者·解',800,110,61,'#ffe6b0',10,'#4a041c')
    txt('四   链   尽   断',800,173,24,'#ff9275',4,'#310719')
   })
  }
  if(b>-.22)trans(()=>{ctx.globalAlpha=clamp(1+b/.22)*.79;rect(0,0,1600,900,0,'#ff3414')})
 }else{
  if(b<1.94){
   rect(0,0,1600,900,0,grad(0,900,'#4e0313','#fd1d12','#660313'))
   trans(()=>{
    const j=15*clamp(1-b/1.7)
    ctx.translate(sin(a*129)*j,cos(a*103)*j)
    if(b<1.64)flyShards(glass,x,y,b)
    redBlast(x,y,b)
   })
  }
  // One continuous fade to white, then reveal the crater. No strobe.
  if(b>1.31){
   const white=clamp((b-1.31)/.53)*clamp((2.89-b)/.83)
   trans(()=>{ctx.globalAlpha=white;rect(0,0,1600,900,0,'#fffbee')})
  }
 }
}
