// Newest first. Keep each published ID stable so the badge only returns for a new issue.
const bulletins=[
 {
  id:'20261224-fog',date:'2026.12.24',category:'战场调整',art:'fog',
  label:'自由开战与浓雾',title:'空场也能开战',lead:'选好七张卡，即可直接开战，随时部署。',
  notes:[
   ['自由布阵','普通、极限和无尽都可以空场开战，也可以只种防御、治疗或生产植物。','开战后仍会恢复能量，可以等敌人靠近再布阵。'],
   ['卡组不再限制攻击类型','七张卡可以全选辅助植物，也可以带上开局能量暂时买不起的植物。','无尽模式每轮换卡时也适用。'],
   ['浓雾周期','第 8、14、27 关右侧三列的格线、植物和敌人都会被浓雾遮住。','浓雾持续 5 秒，渐散 2 秒，视野清晰 3 秒，再用 2 秒回涌。雾中仍可种植和攻击。']
  ]
 },
 {
  id:'20261224-starfall',date:'2026.12.24',category:'联合体',art:'union',chains:true,starfall:true,
  label:'星坠与红色黑洞',title:'星坠吞没全场',lead:'锁链卷入神眼，花冠坍缩成持续 5 秒的红色黑洞。',
  notes:[
   ['五路敌军卷入黑洞','僵尸、先锋和首领沿着引力轨迹旋转、加速，最终被黑洞吞没。','黑洞消散前入场的援军和召唤物也会被捕获，无法复活或分裂。'],
   ['魔王全程损失 80% 最大生命','每 0.125 秒扣除 2% 最大生命，单独结算。中途入场只承受剩余次数。','魔王仍能进攻，移速降至 1%。黑洞消失后，移速在 3 秒内逐渐恢复。'],
   ['阵亡才会触发','变身时战场暂停 2.4 秒。免死或回收不会触发星坠，四链尽断仍会触发解放。','在弑神者图鉴选择「星坠」或「解」，点「放大演示」可暂停、重播或跳转。']
  ]
 },
 {
  id:'20261224-chain-hp',date:'2026.12.24',category:'联合体',art:'union',chains:true,
  label:'锁链强化与持续降维',title:'四链加固，降维持续',lead:'弑神者的四根锁链现在各有 '+CHAIN_HP+' 点生命。',
  notes:[
   ['每根锁链单独承伤','四根锁链各自结算伤害。一击最多打断一根，溢出的伤害不会传给本体。','点弑神者占据的任意一格，即可查看四个角各自剩余的生命值。'],
   ['降维持续 10 秒','降维期间，新登场的僵尸、首领和召唤物也会立即被压平。','新来的魔王同样减速并受到分期真伤。每位魔王独立限伤，入场不会延长降维。'],
   ['无尽存档自动更新','旧存档按原来的剩余生命比例换算。已经断裂的锁链不会恢复。','弑神者本体仍有 1880 生命，部署消耗 5000 体力。']
  ]
 },
 {
  id:'20261224-slayer-seal',date:'2026.12.24',category:'联合体',art:'union',chains:true,
  label:'弑神者与终焉封锁',title:'弑神者的再临条件',lead:'四链尽断后，弑神者要等终焉消散才能再次降临。',
  notes:[
   ['部署费用调整','弑神者现在需要 5000 体力。请留出完整的 3×3 空地，点击中心格种植。','冷却仍为 65 秒，全场限一株，无法升阶。'],
   ['终焉期间全图禁种弑神者','即使冷却结束、体力充足，深坑之外的空地也无法再种弑神者。','其他植物仍可种在深坑之外。普通和极限关卡的终焉会持续到本关结束。'],
   ['无尽模式的封锁持续 25 波','引爆当波计入时长。弑神者的卡牌会显示剩余波数，换卡和读档不会重置。','终焉消散后，深坑消失，弑神者恢复正常种植规则。']
  ]
 },
 {
  id:'20261223-lord-groups',date:'2026.12.23',category:'无尽挑战',art:'crown',
  label:'多位魔王同场作战',title:'魔王联手，庭院告急',lead:'从第 16 轮起，守住一条路后还得留意其他路线。',
  notes:[
   ['每位魔王越线扣一颗心','魔王攻入庭院时扣一颗心并离场。只要还有心，战斗就会继续。','安魂萤无法抵挡魔王。魔王离场后，它的权柄解除，其他魔王仍能施法。'],
   ['第 16 轮起可多位同场','第 16～20 轮随机出现 1～2 位，第 21 轮起每轮随机出现 2～3 位。','同一波中，每隔 3 秒从不同路线登场。点击任意魔王的血条可查看对应权柄。'],
   ['隐藏联合体的部署','获得认可后，留出完整的九格空地，将弑神者种在中心格。','全场限一株，冷却 65 秒，无法升阶。回收不会退还体力。']
  ]
 },
 {
  id:'20261223-lord-odds',date:'2026.12.23',category:'无尽挑战',art:'crown',
  label:'魔王降临概率调整',title:'魔王从第六轮登场',lead:'前五轮专心布防。第十轮起，每轮至少出现一位魔王。',
  notes:[
   ['按轮次提高概率','第 6 轮为 20%，第 7 轮为 40%，第 8 轮为 60%，第 9 轮为 80%。','从第 10 轮起固定为 100%。换图、重选卡组和继续游戏都不会重置。'],
   ['每轮只判定一次','每轮有 5 波。若本轮抽中魔王，它会在第 2 至第 4 波中随机选一波登场。','选卡和轮末备战时可以查看概率。进入对应波次后，战场才会出现预警。'],
   ['十二位魔王轮流登场','每遭遇 12 位魔王才重新洗牌，未抽中的轮次不消耗名额。','遇见即可点亮图录，无需击杀。每位魔王越线会扣一颗心。']
  ]
 },
 {
  id:'20261223-terminus',date:'2026.12.23',category:'联合体',art:'union',chains:true,
  label:'四链尽断与终焉地图',title:'终焉降临',lead:'当最后一根锁链断裂，整片战场都将为之改变。',
  notes:[
   ['守住本体，还是主动断链？','四角锁链各有 '+CHAIN_HP+' 生命，上下两路攻击优先打断同路锁链。','点九格打开「引击」，让剩余锁链也能替本体承受中路的直接攻击。'],
   ['四链尽断','触手将从中心破封而出。红色冲击波炸碎屏幕，抹去在场的所有植物和敌人。','魔王也无法幸免。白光过后，原地的九格深坑无法种植。'],
   ['终焉地图','新敌人的生命减半，护甲归零。移速和攻速降至 30%，攻击力降至 10%。','效果同样作用于魔王。本关持续到结束，无尽持续 5 轮，含引爆当波共 25 波。']
  ]
 },
 {
  id:'20261223-chains',date:'2026.12.23',category:'联合体',art:'union',chains:true,
  label:'四角封锁与五路光流',title:'锁链之下，五路齐鸣',lead:'九格中央的身影，正试图挣脱四角的束缚。',
  notes:[
   ['四角封锁','四根锁柱分别扎在九格的四角。中心的花瓣向外张开，锁链随挣扎绷紧。','神性沉睡时锁链垂落。星光坍缩时，断裂的链环也会被吸入黑洞。'],
   ['五路死线','五条光束同时贯穿战场。沿着旋转的光丝，可以看到亮脉冲汇入中心。','每 0.25 秒结算一次伤害。五路交汇处不会重复扣血，魔王仍受限伤保护。'],
   ['查看隐藏联合体','解锁其他十株联合体，遇见全部十二位魔王，即可获得认可。','已解锁的玩家可在图鉴右下角点「死线」「降维」「星坠」查看演示。']
  ]
 },
 {
  id:'20261223-recognition',date:'2026.12.23',category:'联合体',art:'union',
  label:'红光中的隐藏联合体',title:'谁在等你唤醒？',lead:'图鉴里，多了一张流淌着红光的卡片。',
  notes:[
   ['解锁十株联合体','在战斗中完成全部十种联合进化。演练模式不计入解锁。','打开「作战图鉴」的「联合体」页，可以查看两个条件的进度。'],
   ['见证十二位魔王','在无尽挑战中遇见全部魔王，无需击杀。旧存档中的记录同样有效。','当两个条件全部满足时，战斗会暂停，直到你看完专属演出。'],
   ['手机横屏与触控','横握手机就能放大画面。手机锁定了方向时，点「切换横屏」也能玩。','在卡片区左右滑动翻页。战斗中轻触卡片再点草格，或直接拖放。']
  ]
 },
 {
  id:'20261223-lord-armor-music',date:'2026.12.23',category:'无尽挑战',art:'crown',
  label:'魔王强化与地图原声',title:'魔王权柄全面强化',lead:'五路齐射，常驻王甲。用不同物种持续合击。',
  notes:[
   ['单次限伤 2%，连续一秒合计限伤 6%','王甲常驻减伤 96%。在 5 秒内用至少三种植物命中，触发穿甲合击。','四种、五种命中会进一步强化合击。封技可打断齐射，无法关闭权柄。'],
   ['作战图鉴新增魔王图录','未遭遇的魔王只有黑色剪影，名字和权柄均为未知。','亲眼见到魔王进场即可解锁图录，查看它的规则和应对方法。'],
   ['五张地图，五首配乐','点击首页右上角的音符试听。无尽换图时，配乐会随地图切换。','在原声界面或战斗暂停时拖动音量条，音乐与攻击音效可以分开调整。']
  ]
 },
 {
  id:'20261223-endless-lords',date:'2026.12.23',category:'无尽挑战',art:'crown',
  label:'续玩与十二魔王',title:'无尽续玩，魔王降临',lead:'无尽挑战中，魔王可以改写战场规则。',
  notes:[
   ['离开战场，进度自动保存','用原来的浏览器打开同一份游戏文件，点「继续无尽」回到战场。','离线时敌人不会前进。读档后，等你点击「继续战斗」才恢复计时。'],
   ['十二位隐藏魔王','第 16 轮起可多位同场。有的会改写植物威力，有的能让整列植物换位。','点战场上方的法则栏，暂停查看对策。遭遇过的魔王会记入图录。'],
   ['魔王越线扣一颗心','安魂萤无法拦截魔王。只有失去最后一颗心才会战败。','战败只清除本局进度。最高纪录、解锁内容和魔王图录都会保留。']
  ]
 },
 {
  id:'20261223-five-waves',date:'2026.12.23',category:'无尽挑战',art:'siege',
  label:'五波连战与首领',title:'五波连战，首领集结',lead:'阵地留到下一轮，地图和敌群都会变。',
  notes:[
   ['守住五波才算一轮','前四波清场后只有 1.6 秒喘息时间，尽量提前补好防线。','击退第五波的首领后，战斗暂停。你可以保留卡组或重选七张卡。'],
   ['换图时保留防线','植物会保留位置、等级和生命。把卡移出卡组也不会铲掉场上的植物。','看看新地图上哪些植物适生，再决定要在哪一路补充火力。'],
   ['首领也会跟着队伍前进','第 4 轮起，末波会出现多位首领。第 6 轮起，首领先锋也会沿路推进。','敌人的生命和攻击增长越来越快，植物伤害每波只增加初始值的 1%。']
  ]
 },
 {
  id:'20261223-unions',date:'2026.12.23',category:'植物图鉴',art:'union',
  label:'配队与联合进化',title:'让植物联合进化',lead:'从 117 张植物卡中选出七张，试试新组合。',
  notes:[
   ['先查配方，再选亲本','在「作战图鉴」里查看联合体配方。战前选卡时，点「亲本入队」。','战斗中按 U 打开进化面板，查看每条路线还缺哪些条件。'],
   ['试着培育雷潮王莲','把潮汐芋和雷公松种在同一路。累计击败 5 名敌人，留好 65 能量。','从第 2 波起就能让它们进化，王莲会出现在潮汐芋的位置。'],
   ['解锁后可以直接选用','正式战斗中成功进化一次，即使战败也能保留解锁。','下次选卡就能直接带上雷潮王莲。部署要 265 能量，冷却 17 秒。']
  ]
 }
]
const bulletinKey='riot.news.v1'
let bulletinIndex=0,readBulletin=''
try{readBulletin=localStorage.getItem(bulletinKey)}catch{}
window.addEventListener('storage',e=>{if(e.key===bulletinKey)readBulletin=e.newValue})
function openBulletins(){
 page='news';bulletinIndex=0;toastT=0
 readBulletin=bulletins[0].id
 try{localStorage.setItem(bulletinKey,readBulletin)}catch{}
}
function turnBulletin(step){
 bulletinIndex=(bulletinIndex+step+bulletins.length)%bulletins.length
}
function bulletinHorn(x,y,s){
 trans(()=>{
  ctx.translate(x,y);ctx.rotate(-.28);ctx.scale(s,s)
  poly([[-16,4],[-6,2],[1,24],[-10,24]],'#ff7854',K,4)
  rect(-27,-10,26,20,7,'#fa4645',K,4)
  poly([[-12,-10],[20,-23],[20,23],[-12,10]],grad(-21,42,cream,'#ffc134','#f58225'),K,4)
  oval(19,0,9,24,'#ffcc40',K,4);oval(20,0,5,17,'#993e42')
  line(-5,-8,8,-13,'#fffbd5',4)
  for(let j=-1;j<=1;j++)line(35,j*9,43-abs(j)*2,j*15,cream,4)
 })
}
function bulletinButton(){
 const latest=bulletins[0],unread=readBulletin!==latest.id
 const hover=zone('news',25,22,301,88,openBulletins)
 const y=65+(down?.id==='news'?3:hover?-2:0)
 rect(25,y-38,301,86,22,'#131933',K,4)
 rect(25,y-43,301,85,22,grad(y-43,85,hover?'#367ca0':'#315875','#172543'),K,4)
 rect(29,y-39,293,77,18,null,unread?gold:'#85a4b8',2)
 bulletinHorn(74,y,.9)
 txt('更新公告',123,y-14,27,gold,3,K,'left')
 txt(latest.label,123,y+17,20,cream,0,K,'left',700,172)
 if(unread){
  rect(262,y-32,49,32,13,'#ed3757',K,3)
  txt('新',286,y-16,20,'white')
  sparkle(305,y-30,9+2*sin(t*4))
 }else icon('right',300,y,.64)
}
// Hand-drawn cover art hints at the new enemies without revealing the hidden portraits.
function bulletinCover(b){
 const crown=b.art==='crown',siege=b.art==='siege'
 const [dark,bright,accent]=b.chains?['#29142e','#972340','#ff986e']:crown?['#301f51','#9940ac','#ffb8f7']:siege?['#512342','#d95334','#ffdc73']:['#113b49','#299f8f','#acffce']
 const x=517,y=168,w=944,h=206
 trans(()=>{
  path(()=>ctx.roundRect(x,y,w,h,23),grad(y,h,dark,bright));ctx.clip()
  const u=1283,v=283+sin(t*2)*4
  shine(u,v,240,accent,.66)
  trans(()=>{
   ctx.translate(u,v);ctx.rotate(t*.07)
   for(let j=0;j<16;j++){
    ctx.rotate(PI/8)
    poly([[0,0],[350,-24],[350,21]],'#ffefa419')
   }
  })
  if(b.art==='fog'){
   trans(()=>{ctx.translate(750,89);ctx.scale(.5,.5);drawFog()})
   plant(2,u-84,v+80,.88);plant(1,u+14,v+79,1.04)
  }else if(b.starfall)abyss(u,v-10,1.03,t)
  else if(b.chains){
   trans(()=>{
    ctx.translate(u,v-10);ctx.scale(.57,.57)
    if(recognized())giantIris({x:0,y:39,form:'watch'})
    else{
     const f=irisMotion({form:'watch'})
     for(const s of [-1,1])for(const n of [-1,1]){
      irisPier(s*168,n*111,.96,f)
      bindIris(s*168,n*111,s*43,n*38,n>0,f,s)
     }
     sealedIris(0,108,1.43)
    }
   })
  }else if(crown){
   const ink='#1b112f'
   oval(u,v,96,96,'#f07bd8','#ffc9ed',3)
   oval(u,v,86,86,'#672c87',cream,2)
   trans(()=>{
    ctx.translate(u,v);ctx.rotate(-.085)
    for(let side of [-1,1])trans(()=>{
     ctx.scale(side,1)
     poly([[36,-19],[113,-49],[138,-84],[128,-16],[98,8],[156,2],[98,35],[183,93],[0,130]],ink,'#cd75ed',4)
     poly([[84,35],[148,88],[102,80],[58,102]],'#562660')
     line(101,-21,116,-32,'#e996fa',4)
    })
    poly([[-61,-32],[-60,33],[-93,110],[95,110],[66,34],[57,-36]],ink)
    poly([[-61,-23],[-79,-79],[-37,-51],[-24,-86],[-9,-60],[4,-100],[25,-57],[70,-81],[55,-22],[-3,-7]],grad(-98,88,cream,gold,'#ee653e'),ink,6)
    star(1,-42,21,'#d83379',ink,4,.41,3)
    for(let side of [-1,1])trans(()=>{
     ctx.scale(side,1)
     poly([[5,18],[51,-1],[33,25],[14,25]],'#ff88cd')
     line(15,17,36,9,cream,5)
     poly([[2,78],[69,38],[47,75],[78,69],[26,109]],'#683389')
    })
    star(0,80,22,'#ff86e6',ink,4,.5)
   })
  }else if(siege){
   titanic(2,u+89,v+37,.235)
   titanic(1,u-54,v+26,.314)
  }else{
   plant(19,u-115,v+68,.87)
   plant(20,u+109,v+75,.87)
   plant(107,u-6,v+80,1.08)
  }
  for(let i=0;i<14;i++)sparkle(1052+i*29,190+(i*79)%164,4+i%5,.68+.31*sin(i+t*2),cream)
  const shade=ctx.createLinearGradient(810,0,1195,0)
  shade.addColorStop(0,dark);shade.addColorStop(1,dark+'00')
  rect(x,y,w,h,23,shade)
 })
 rect(x,y,w,h,23,null,accent,3)
 txt(b.category+'    /    '+b.date,558,211,22,accent,0,K,'left',800)
 txt(b.title,556,272,47,cream,5,K,'left',900,542)
 txt(b.lead,558,332,22,'#fffcf6',0,K,'left',700,539)
}
function bulletinScreen(){
 skyGarden();rect(0,0,1600,900,0,'#10162ecb')
 panel(87,45,1426,807,35)
 bulletinHorn(163,110,1.22)
 txt('更新公告',231,111,41,gold,5,K,'left')
 roundBtn('newsClose',1436,109,home,'x',32)
 const n=bulletins.length,b=bulletins[bulletinIndex],first=floor(bulletinIndex/4)*4
 const firstVisible=bulletins.slice(first,first+4),step=n<4?165:127,h=step-19
 rect(126,168,360,634,24,'#14253f','#4e6889',3)
 firstVisible.forEach((entry,j)=>{
  const i=first+j,y=191+step*j,on=i===bulletinIndex
  const hover=zone('issue'+i,143,y,326,h,()=>bulletinIndex=i)
  rect(143,y+5,326,h,18,K)
  rect(143,y,326,h,18,on?grad(y,h,'#ffe97a','#ffac37'):hover?'#3f678c':'#263f60',on?'#fff3c4':'#496584',3)
  const color=on?'#52243a':cream
  txt(i===0?'本期更新':entry.category,167,y+h/2-23,20,on?'#813c2d':mint,0,K,'left')
  txt(entry.label,166,y+h/2+21,28,color,0,K,'left',900,252)
  icon('right',440,y+h/2,.69,color)
 })
 if(n>1){
  line(158,696,453,696,'#3b5371',2)
  roundBtn('prevNews',198,748,()=>turnBulletin(-1),'left',29)
  roundBtn('nextNews',414,748,()=>turnBulletin(1),'right',29)
  txt((bulletinIndex+1)+'   /   '+n,306,749,24,cream)
 }
 bulletinCover(b)
 b.notes.forEach(([title,detail,extra],i)=>{
  const y=410+i*107
  star(542,y,13,gold,K,4,.56,2)
  txt(title,572,y,26,gold,0,K,'left')
  txt(detail,572,y+35,23,'#f1f8ff',0,K,'left',700,865)
  if(extra)txt(extra,572,y+65,23,'#f1f8ff',0,K,'left',700,865)
 })
 line(528,715,1453,715,'#53728d',2)
 if(b.art==='fog'){
  txt('浓雾关卡   ·   暮色来客、雾中法阵、血色迷雾',535,768,22,mint,0,K,'left',700,567)
  btn('newsAction','关卡地图',1291,767,302,65,()=>map(1),'orange','map',27)
  return
 }
 const guide=b.art==='union',ready=!!(resumeSlot||save.stars[5])
 const sub=guide?'在图鉴中选择「联合体」，查看全部配方。':resumeSlot?'当前进度    '+waveLabel(resumeSlot.wave):ready?'无尽挑战已解锁':'通关普通第 6 关后解锁无尽挑战'
 txt(sub,535,768,22,mint,0,K,'left',700,567)
 btn('newsAction',guide?'作战图鉴':resumeSlot?'继续无尽':ready?'无尽挑战':'关卡地图',1291,767,302,65,guide?()=>{book();browse(-2)}:ready?()=>start(30):()=>map(0),'orange',guide?'book':ready?'inf':'map',27)
}
