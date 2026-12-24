// Capture-only choreography. The game and all of its artwork come from the local build.
window.trailer=(()=>{
 const cuts=[0,8,16,24,40,56,64,80,96,104,112,128,144,156,168,184,192,204,216,228,236,256,276,288]
 const W=1920,H=1080,cyan='#63f8ff',coral='#ff385d',sun='#ffd245',paper='#fff4cb',ink='#110f25'
 const smooth=v=>{v=clamp(v);return v*v*(3-2*v)},pop=v=>1-(1-clamp(v))**4
 const frac=v=>v-floor(v),rnd=i=>frac(sin(i*78.233+4.14)*43758.55)
 let beat=0,local=0,progress=0,cut=-1,shot=null,step=0
 choose=-1;pointer={x:-1,y:-1};save.sound=false
 canvas.width=W;canvas.height=H
 function at(x,y,z,r,draw){
  trans(()=>{ctx.translate(x,y);ctx.rotate(r);ctx.scale(z,z);draw()})
 }
 function type(text,x,y,size,color=paper,align='center',edge=0,latin=false){
  ctx.font=(latin?'normal ':'900 ')+size+'px '+(latin?'Impact, sans-serif':'"Microsoft YaHei","SimHei",sans-serif')
  ctx.textAlign=align;ctx.textBaseline='middle';ctx.lineJoin='round'
  if(edge){ctx.strokeStyle=ink;ctx.lineWidth=edge;ctx.strokeText(text,x,y)}
  ctx.fillStyle=color;ctx.fillText(text,x,y)
 }
 function wash(col,a){
  trans(()=>{ctx.globalAlpha*=clamp(a);ctx.fillStyle=col;ctx.fillRect(-5,-5,1610,910)})
 }
 function sparkField(col,n=65,rate=1){
  trans(()=>{
   ctx.globalCompositeOperation='lighter'
   for(let i=1;i<=n;i++){
    const u=frac(rnd(i)+t*rate*(.055+.13*rnd(i+131))),x=rnd(i+280)*1850+u*135-180,y=996-u*1130
    ctx.globalAlpha=sin(u*PI)*(.28+.6*rnd(i+555))
    if(i%5)line(x,y,x+4,y-6-rnd(i+222)*11,col,1+3*rnd(i+12))
    else star(x,y,5+6*rnd(i+11),col,null,4,.25)
   }
  })
 }
 function sky(c='#af1436',x=830,y=430){
  rect(-5,-5,1610,910,0,grad(0,900,'#101429','#18112b','#080818'))
  shine(x,y,1000,c,.67)
  at(x,y,1,-t*.12,()=>{
   for(let i=0;i<25;i++){
    ctx.rotate(T/25)
    poly([[0,0],[1700,62],[1700,165+rnd(i)*115]],'#fff5cf09')
   }
  })
  for(let j=0;j<3;j++)at(x,y,1,(j%2?-1:1)*(.11+j*.08)*t,()=>{
   const r=222+j*141+7*sin(t*1.9+j)
   oval(0,0,r,r,null,'#ffffff24',2)
   for(let i=0;i<40;i++){ctx.rotate(T/40);line(r-6,0,r+(i%5?6:25),0,'#fff5c348',i%5?2:5)}
  })
 }
 function cutBox(x,y,w,h,slope){
  ctx.beginPath();ctx.moveTo(x+slope,y);ctx.lineTo(x+w+slope,y);ctx.lineTo(x+w-slope,y+h);ctx.lineTo(x-slope,y+h);ctx.closePath()
 }
 function label(title,sub,c=sun,entry=0){
  const q=pop((local-entry)/.95)
  if(!q)return
  at(63-690*(1-q),59,1,-.022,()=>{
   const w=max(365,title.length*49+99,sub.length*24+85)
   ctx.transform(1,0,-.16,1,0,0)
   rect(0,7,w,107,3,c);rect(0,0,w,107,3,'#10122af5')
   rect(0,0,10,107,2,c)
   for(let i=0;i<3;i++)rect(w+10+i*17,0,10,107,1,c)
   type(title,34,39,48,paper,'left')
   type(sub,34,84,23,c,'left')
  })
 }
 function bottom(str,color=paper){
  rect(0,660,1600,240,0,grad(660,240,'#08081900','#080819ce','#080819'))
  type(str,800,793,49,color,'center',8)
  line(725,846,875,846,sun,5)
 }
 function hero(final){
  sky('#c53816',800,405)
  const reveal=pop(local/1.55)
  for(const side of [-1,1]){
   const a=side<0
   at(800+side*(700-64*reveal+10*sin(t*1.6)),705,1,.135*side,()=>{
    if(a)plant(0,0,0,2.96,t,0,true)
    else lordActor(11,0,22,1.76)
   })
  }
  sparkField('#ff9946',105,1.55)
  at(800,422,1.73-.73*reveal+.025*progress,-.056,()=>{
   ctx.transform(1,0,-.12,1,0,0)
   poly([[-534,70],[-335,-109],[552,-67],[463,104],[-461,126]],'#8a1530')
   for(let j=0;j<7;j++)poly([[-524+79*j,80],[-675+90*j,141+35*sin(j)],[-418+80*j,104]],'#ff6c23')
   for(let i=0;i<4;i++)at(-345+i*230,5+9*sin(i*4),1,(i-1.5)*.033,()=>{
    const token='怒放前线'[i]
    type(token,0,18,228,'#51213a','center',39)
    type(token,0,4,228,'#ed541c','center',29)
    type(token,0,-6,228,grad(-113,195,'#ffffe5','#ffe047','#ff720e'),'center',17)
   })
   type('B L O O M    R I O T',0,148,52,paper,'center',11,true)
  })
  type('诸   王   降   临',800,184,48,sun,'center',9)
  line(460,184,605,184,sun,3);line(995,184,1140,184,sun,3)
  if(final)type('单文件离线游玩    /    电脑与手机横屏',800,777,37,paper,'center',9)
  else type('五路防线    ·    十二魔王',800,761,37,paper,'center',9)
 }
 function hand(){
  sky('#144b80')
  // The archive scrolls in opposite directions behind the seven chosen cards.
  for(let r=0;r<4;r++)for(let i=0;i<13;i++){
   const x=i*146-75+(r%2?-1:1)*((t*96)%146),y=162+r*174
   const id=(r*29+i+(r%2?1:-1)*floor(t*96/146)+107)%107
   rect(x-69,y-92,136,160,18,'#25355c','#647b95',3)
   plant(id,x,y+31,.75)
  }
  wash('#030921',.73)
  sparkField(cyan,50)
  at(800,154,1,-.04,()=>{
   type('118',-275,-4,126,sun,'center',14,true)
   type('张植物卡',5,0,80,paper,'center',14)
   type('选  7  张',342,0,50,cyan,'center',10)
  })
  const roster=[0,2,38,20,19,77,1]
  for(let i=0;i<7;i++){
   const k=roster[i],dx=i-3,q=pop((local-i*.82)/2.6),selected=local>7?Math.exp(-(((local-8-i)*2)**2)):0
   at(800+dx*205*q,1050-600*q+dx*dx*7-33*selected,1+.08*selected,dx*.059,()=>{
    const c=kinds[k]
    rect(-97,-146,194,310,18,'#040c1e',ink,10)
    rect(-97,-153,194,308,18,grad(-153,307,c,'#203354','#11182e'),paper,4)
    rect(-87,-144,174,289,13,null,'#ffffff55',2)
    type('0'+(i+1),-66,-113,29,paper,'center',6,true)
    shine(0,-21,91,c,.58);plant(k,0,54,1.04)
    type(allies[k][0],0,105,32,paper,'center',6)
   })
  }
  type('布阵，或空场开战',800,811,37,paper,'center',8)
 }
 function pair(){
  sky('#125289')
  const a=smooth((local-5.5)/2.5),b=pop((local-8)/1.6)
  if(local<8){
   for(const s of [-1,1]){
    const id=s<0?19:20,x=800+s*(370*(1-a)+65)
    shine(x,449,315,s<0?cyan:sun,.48)
    plant(id,x,608,2.42-a,.8*t)
    if(local<5.85)type(allies[id][0],x,715,54,paper,'center',9)
   }
   if(local<5.85)type('+',800,440,128,sun,'center',10,true)
   if(local>4)electric(465+300*a,458,1135-300*a,451,cyan)
   shine(800,460,418,cyan,a)
  }else{
   for(let i=0;i<9;i++){
    const u=i*T/9+t*.17
    electric(800,410,800+cos(u)*910,410+sin(u)*600,cyan)
   }
   shine(800,430,514,cyan,.69)
   plant(107,800,663,1.03+1.97*b)
   bottom('雷潮王莲',cyan)
   wash('#d7ffff',1-b)
  }
  label('联合进化','同路种植  /  达成条件后进化',cyan)
  sparkField(cyan)
 }
 function panorama(id){
  if(id===0){
   sky('#8a132b')
   at(800,535,4.5-2.49*pop(local/7),-.05+.01*local,()=>giantIris({x:0,y:39,form:'watch',hit:0}))
   bottom('四根锁链，封印着谁？')
  }else{
   sky('#9a1b2a')
   for(let j=0;j<5;j++){
    const i=[0,8,11,4,3][j]
    lordActor(i,800+(j-2)*(295+progress*55),714+abs(j-2)*9,j===2?2.3+progress*.24:1.29)
   }
   bottom('十二位魔王，改写战场规则。',sun)
  }
  sparkField('#ff8261',74)
 }

 function split(id){
  const royal=id===156,ids=royal?[0,4,11]:[26,36,38]
  const colors=royal?ids.map(k=>monarchs[k].color):[sun,cyan,'#fa74ae']
  wash(ink,1)
  for(let j=0;j<3;j++){
   const k=ids[j],q=pop((local-j*1.13)/1.48),x=253+j*546,c=colors[j]
   if(q===0)continue
   trans(()=>{
    ctx.translate(0,(j%2?-1:1)*1020*(1-q))
    cutBox(x-267,0,534,900,66);ctx.clip()
    rect(x-377,0,754,900,0,grad(0,900,ink,c,'#26112a'))
    shine(x,465,316,c,.43)
    for(let i=0;i<36;i++)line(x-457,1000*frac(t*.38+rnd(i)),x+396,1000*frac(t*.38+rnd(i))-274,'#fff7cb31',2+i%5)
    if(royal)lordActor(k,x,644,1.69+.16*progress,t*3,.53*max(0,sin(t*3+j)))
    else monster(k,x,627,1.51+.14*progress,t*5,0,max(0,sin(3*t+j)))
    rect(x-370,560,740,340,0,grad(560,340,'#100a2100',ink,ink))
    type(royal?monarchs[k].name:foes[k][0],x-45,696,56,paper,'center',8)
    type(royal?['重掷植物威力','同种连击无效','征收 60 怒气'][j]:['三种攻击破甲','封冻怒放','优先封锁联合体'][j],x-45,770,32,c,'center',4)
   })
  }
  label(royal?'一王一律':'他们会反制',royal?'无尽模式   /   魔王权柄':'特殊敌人   /   见招拆招',royal?coral:sun)
 }
 function bosses(){
  const id=local<4?1:4,c=id===1?sun:coral
  sky(id===1?'#962e0d':'#7b103a',970,478)
  const a=local%4
  at(1044,462,1.13+.21*pop(a/3),.045*sin(4*t),()=>titanic(id,0,0,1,Math.pow(max(0,sin(t*5)),3)))
  at(98,396,1,-.046,()=>{
   type('B O S S    /    0'+(id+1),0,-86,38,c,'left',6,true)
   type(bossNames[id],0,0,88,paper,'left',16)
   line(0,74,460,74,c,7)
  })
  sparkField(c,92,2)
 }
 function courts(){
  sky('#5c247a')
  for(let i=0;i<12;i++){
   const k=(i*5+3)%12,x=173+i%6*250,y=422+floor(i/6)*316,c=monarchs[k].color
   const q=smooth((local-1-i*.43)/1.16)
   at(x,y,.91+.09*q,0,()=>{
    rect(-115,-223,230,307,17,grad(-223,307,'#221934','#452451','#0b1022'),q?c:'#684667',4)
    if(q)shine(0,-84,136,c,.48*q)
    if(q<.28)lordSilhouette(k,0,16,.86)
    else lordActor(k,0,16,.86)
    type(q>.5?monarchs[k].name:'未知',0,53,28,q>.5?paper:'#b399be','center',5)
    if(q>0&&q<1)shine(0,-75,185,c,sin(PI*q)*.81)
   })
  }
  type('无 尽 专 属     /     十 二 魔 王',800,107,55,paper,'center',9)
 }
 function ritual(){
  sky('#8c152c')
  const q=smooth(local/9)
  for(let j=0;j<12;j++){
   const a=j*PI/6+t*.24,r=470-323*q
   at(800+cos(a)*r*1.46,466+sin(a)*r*.78,.68-.46*q,0,()=>lordActor(j,0,76,1))
  }
  shine(800,452,525,'#ff432f',.62)
  at(800,490,1.34+.49*q,0,()=>giantIris({x:0,y:39,form:local<5?'sleep':'watch',hit:0}))
  sparkField(sun)
  if(local>5)bottom('你已被弑神者认可！',sun)
 }
 // Each shot uses an independent battle and the production 60 Hz simulation.
 function setup(id){
  const fix=()=>.233
  if(id===236||id===256){
   divineView=id===236?2:3;startDivineFilm()
   return divineFilm.g
  }
  if(![40,56,80,112,128,168,184,204,216,228].includes(id))return null
  const n=id===40?7:id===56?11:id===80?13:id===128?29:30
  const g=new Battle(n,()=>{},false,[0,1,2,3,4,19,20],unions.map(u=>u.k).concat(SLAYER),fix,fix)
  g.launch();g.queue=[{k:0,r:0,at:200}];g.due=201;g.preview=[];g.energy=3200
  g.rocks=[];g.gold=[];g.lordPlans=[]
  if(id!==40)g.mod='plain'
  if(id===40)g.time=4.35
  if(n===30){g.wave=105;g.scaling=endlessStats(g.wave);g.setRegion(id===168?3:id===184?4:1)}
  if(id===80){g.wave=3;g.kills=7;g.region=2}
  if(id===204||id===216||id===228){
   g.root(SLAYER,2,3)
   for(let r=0;r<5;r++){
    g.root([0,1,2,4,3][r],r,0)
    if(id!==204)for(let i=0;i<3;i++)g.spawn([11,27,26,15,5][r],r,1050+i*182+r*16)
   }
   if(id===216)g.changeForm(g.divine,'beam')
   if(id===228){g.spawn(LORD,3,1300,false,{lordId:11});g.changeForm(g.divine,'watch')}
  }else{
   const deck=id===40?[2,0,1]:id===56?[4,3,0,1]:id===80?[2,4,19,20]:id===112?[2,8,3,38]:[2,113,7,3,1]
   for(let r=0;r<5;r++){
    for(let c=0;c<deck.length;c++){
     const k=id===40&&c===1&&r%2?4:deck[c]
     g.root(k,r,c)
     g.plants.at(-1).timer=.33+((r*17+c*5)%9)*.106
    }
    for(let j=0;j<(id===40?2:3);j++){
     g.spawn([11,5,0,1,26,3,15,12,4][(j*5+r)%9],r,(id===40?1150:982)+r*32+j*187)
    }
   }
   if(id===128)g.spawn(7,2,1256,false,{form:4})
   if(id===168||id===184){
    for(let j=0;j<3;j++)g.spawn(LORD,[0,2,4][j],1190+97*j,false,{lordId:[3,11,4][j]})
    if(id===184){g.rage=100;g.ult()}
   }
  }
  g.fx=[]
  return g
 }
 function combat(id){
  const g=shot
  const target=floor(local*25+.001)
  while(step<target){
   if(id===80&&step===27){for(let r=0;r<5;r+=2){g.cd[107]=0;g.fuse(107,r)}}
   if(id===128&&step===186){g.rage=100;g.ult()}
   if(id===228&&step===38)g.flatten(g.divine)
   if(g.release&&!divineFilm.glass&&g.release.time+1/60>=BLAST_AT){
    board(g)
    const [x,y]=xy(g.release.r,g.release.c)
    divineFilm.glass=breakGlass(g.release,x,y-65)
   }
   g.tick(1/60);step++
  }
  if(id===112)g.setRegion(min(4,floor(local/3.2)))
  const q=progress
  let scale=1,x=800,y=450,rot=0
  if(id===40){scale=1.03+.24*sin(q*PI);x=800+135*sin(q*PI);y=455+70*sin(q*PI)}
  if(id===56){scale=1.52+q*.15;x=579+365*q;y=529;rot=-.038}
  if(id===80){scale=1.65-.55*smooth(q*1.7);x=600+176*smooth(q*2);y=491;rot=.03-.055*q}
  if(id===112){scale=1.12;x=790;y=491}
  if(id===128){scale=1.12-.1*q;x=872-63*q;y=457}
  if(id===168){scale=1.28-.18*q;x=951-q*114;y=487-32*q}
  if(id===184){scale=1.3+q*.6;x=944;y=495;rot=.031-.077*q}
  if(id===204){scale=2.08-.88*q;x=692+78*q;y=532-46*q}
  if(id===216){scale=1.5-.49*pop(local/4);x=692+108*pop(local/4);y=505-55*pop(local/4)}
  if(id===228){scale=1.18+.37*smooth(q);x=772;y=494}
  at(800,450,scale,rot,()=>{
   ctx.translate(-x,-y);board(g)
   if(g.release)releaseCinema(g,divineFilm)
  })
  if(id===40)label(local<6?'浓雾渐散':'看准这三秒','右侧三列  /  视野交替',cyan)
  if(id===56)label('先减速，再连击','霜晶兰   ×   霆兰',cyan)
  if(id===80)label('先浸湿，再引雷','雷潮王莲  /  跨路传导',cyan)
  if(id===112)label('无尽模式','每轮五波  /  换图保留阵地')
  if(id===128)label(local<7?'万相裁决者':'全线怒放','第 30 关  /  终局对决',local<7?coral:sun)
  if(id===168)label('三王同场','无尽第 21 轮起有机会遭遇',coral)
  if(id===184)bottom('谁能打破魔王的规则？')
  if(id===204)label('弑神者','5000 体力  /  独占九格')
  if(id===216)label('五路死线','神眼汇聚  /  无视护甲',sun)
  if(id===228)label('降维打击','本体遇袭  /  全场镇压',coral)
  if(id===236)label('星坠',local<6?'锁链回卷  /  神眼坍缩':'黑洞吞噬  /  魔王失血',coral)
  if(id===256&&local>15)label('终焉降临','九格深坑  /  战场重写',coral,15)
 }

 function frame(i){
  beat=i/25
  const id=cuts.findLast(v=>v<=beat)
  const span=cuts[cuts.indexOf(id)+1]-id
  local=beat-id;progress=local/span;t=i/60+.21
  ctx.setTransform(W/1600,0,0,H/900,0,0)
  ctx.globalAlpha=1;ctx.globalCompositeOperation='source-over'
  if(cut!==id||step>Math.round(local*25)){
   cut=id;step=0;shot=setup(id)
  }
  ctx.save()
  wash(ink,1)
  if(shot)combat(id)
  else if(id<16)panorama(id)
  else if(id===16||id===276)hero(id===276)
  else if(id===24)hand()
  else if(id===64)pair()
  else if(id===96||id===156)split(id)
  else if(id===104)bosses()
  else if(id===144)courts()
  else if(id===192)ritual()
  const lens=ctx.createRadialGradient(800,436,408,800,436,1000)
  lens.addColorStop(0,'#0a061000');lens.addColorStop(1,'#0603189f');wash(lens,1)
  rect(0,0,1600,27,0,'#070715');rect(0,873,1600,27,0,'#070715')
  if(beat<1.18)wash('#080511',1-smooth(beat/1.18))
  if(beat>286)wash('#070514',smooth((beat-286)/2))
  if([8,16,64,80,128,144,192,216,228,236,256,276].includes(id)&&local<.74)wash(id===192?ink:paper,.58*(1-smooth(local/.74)))
  if([16,40,56,80,96,112,144,168,204,276].includes(cuts[cuts.indexOf(id)+1])&&span-local<.76){
   const u=(span-local)/.76
   ctx.beginPath();cutBox(1920*u-650,0,555,900,257);ctx.fillStyle=sun;ctx.fill()
   cutBox(1920*u-551,0,2500,900,257);ctx.fillStyle=ink;ctx.fill()
  }
  ctx.restore()
 }
 let encoder,err,chunks=[],frames=0
 const api={
  info:[W,H,allies.length,monarchs.length],
  still(i){frame(i);return canvas.toDataURL('image/jpeg',.94).split(',')[1]},
  async open(){
   const cfg={codec:'avc1.64002a',width:W,height:H,bitrate:24500000,framerate:60,latencyMode:'realtime',avc:{format:'annexb'}}
   if(!(await VideoEncoder.isConfigSupported(cfg)).supported)throw Error('H.264 required')
   encoder=new VideoEncoder({output(chunk){
    const data=new Uint8Array(chunk.byteLength);chunk.copyTo(data);chunks.push(data);frames++
   },error(e){err=e.message}})
   encoder.configure(cfg)
  },
  async render(from,count){
   chunks=[]
   for(let i=from;i<from+count;i++){
    frame(i)
    const f=new VideoFrame(canvas,{timestamp:Math.round(i*1e6/60),duration:16667})
    encoder.encode(f,{keyFrame:!frames&&i===from||cuts.includes(i/25)||i%120===0})
    f.close()
    if(encoder.encodeQueueSize>6)await new Promise(resolve=>encoder.addEventListener('dequeue',resolve,{once:true}))
    if(err)throw Error(err)
   }
   await encoder.flush()
   if(chunks.length!==count)throw Error('dropped frame '+from+' '+chunks.length)
   let data=''
   for(const chunk of chunks)for(let j=0;j<chunk.length;j+=24576)data+=String.fromCharCode(...chunk.subarray(j,j+24576))
   this.bytes=btoa(data)
   return this.bytes.length
  },
  close(){encoder.close();return frames}
 }
 return api
})()
void 0
