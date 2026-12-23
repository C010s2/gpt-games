// Collection, scouting and seven-card loadouts
const searchBox=document.getElementById('search')
let pinned=false,draft=[],picking=0,inspecting=0,packing=null,replaceWith=null,searchPage=0,bank=0,enemyList=false
const bossId=i=>i===0?7:foes.length+i-1
const isBoss=id=>id===7||id>=foes.length
const bossIndex=id=>id===7?0:id-foes.length+1
const mobName=id=>isBoss(id)?bossNames[bossIndex(id)]:foes[id][0]
const mobDesc=id=>isBoss(id)?bossTips[bossIndex(id)]:foes[id][5]
const roster=Array.from({length:foes.length+5},(_,i)=>i).sort((a,b)=>+isBoss(a)-+isBoss(b))
function forecast(n,elite){
 if(n===30)return upcoming(new Battle(30))
 const ids=new Set()
 const g=new Battle(n,()=>{},elite)
 for(let w=0;w<g.def[4];w++){g.startWave();g.queue.forEach(a=>ids.add(a.k===7?bossId(g.ch):a.k))}
 if(waveBoss(n)){ids.add([0,14,12,29,27][g.ch]);if(g.ch>=2){ids.add(2);ids.add(3);ids.add(11)}}
 return [...ids].sort((a,b)=>+isBoss(b)-+isBoss(a)||(b===26)-(a===26)||b-a)
}
const deckValid=d=>Array.isArray(d)&&d.length===7&&new Set(d).size===7&&d.every(i=>Number.isInteger(i)&&available(i))
const sets=()=>save.teams||(save.teams=[null,null,null])
function openCollection(n=-1,elite=false,practice=false,cards=null,run=null){
 pinned=false;taxonomy='role';page='draft';modal='';match=null;fadeIn=.13;toastT=0;replaceWith=null
 if(n===30&&!run)run=new Battle(30,notify,false,focusPlans[30],ownedList())
 packing=n>=0?{n,elite,practice,enemies:run?upcoming(run):forecast(n,elite),offset:0,run}:null
 const last=save.lineups?.[n+(elite?'e':'')]
 draft=n<0?[]:[...(cards||(deckValid(last)?last:focusPlans[n]))]
 inspecting=draft[0]??0;picking=packing&&deckValid(draft)?-1:0
 searchBox.value='';searchPage=0;enemyList=false
}
function deploy(){
 if(draft.length!==7){hint('还需选择 '+(7-draft.length)+' 株植物');return}
 if(!deckValid(draft))return hint("请先解锁联合体或更换卡片")
 const run=packing.run,hasGuard=run?.plants.some(p=>canOpen(p.k))
 if(!hasGuard&&!draft.some(canOpen)){hint('至少带一株可主动攻击的常驻植物');return}
 if(!hasGuard&&!run?.between&&!draft.some(k=>canOpen(k)&&allies[k][2]<=startingEnergy(packing.n,packing.elite))){hint('初始能量不足，请带上便宜的攻击植物');return}
 if(replaceWith!==null){hint('先点击下方卡位完成替换，或再次点选取消');return}
 const {n,elite,practice}=packing
 if(!practice){
  if(!save.lineups)save.lineups={}
  save.lineups[n+(elite?'e':'')]=draft.slice();storeSave()
 }
 if(run&&!run.changeDeck(draft))return hint('该卡组无法出战')
 match=run||new Battle(n,notify,elite,draft,ownedList());match.practice=practice
 page='battle';modal='';choose=run?.between?-1:(draft.find(canOpen)??-1);focus=null;toastT=bannerT=0;shake=0;carry=0;fadeIn=.14;speed=1
 searchBox.blur();searchBox.style.display='none'
 beginEntry(match)
}
function selectDraft(k){
 pinned=!packing||k>=unionStart;inspecting=k
 if(!packing)return
 if(!available(k)){replaceWith=null;hint(k===SLAYER?'尚未获得认可 · 查看右侧的两个条件':'尚未解锁 · 可点右侧「亲本入队」备战');return}
 if(replaceWith===k){replaceWith=null;return}
 if(draft.includes(k)){
  const slot=draft.indexOf(k)
  if(replaceWith!==null){
   draft[slot]=replaceWith;inspecting=replaceWith;replaceWith=null
   sfx('up')
  }else draft.splice(slot,1)
 }else if(draft.length<7){draft.push(k);sfx('plant')}
 else replaceWith=k
}
function lines(text,x,y,size,width,color=cream,lineHeight=size*1.48){
 let s=''
 ctx.font='700 '+size+'px "Microsoft YaHei",sans-serif'
 for(let a of text){
  if(ctx.measureText(s+a).width>width||a==='\n'){
   txt(s,x,y,size,color,0,K,'left',700,width);s='';y+=lineHeight
  }
  if(a!=='\n')s+=a
 }
 if(s)txt(s,x,y,size,color,0,K,'left',700,width)
}
function tile(id,label,x,y,w,h,action,on=false,color=gold,size=23){
 let over=zone(id,x,y,w,h,action)
 rect(x,y+4,w,h,13,K)
 rect(x,y,w,h,13,on?color:over?'#467394':'#2b4967',K,3)
 rect(x+3,y+3,w-6,h-6,11,null,over?'#ffffce':'#ffffff33',2)
 txt(label,x+w/2,y+h/2+1,size,on?K:cream,0,K,'center',900,w-9)
}
function inspectMob(id){inspecting=-id-1}
function infoBox(id){
 if(id===SLAYER)return divineInfo()
 const mob=id<0,k=mob?-id-1:id,art=mob?'#fc9475':kinds[k]
 let title=mob?mobName(k):allies[k][0],name=mob?(isBoss(k)?'首领 · 阶段技能':'僵尸 · '+foes[k][1]+' 基础生命'):families[family(k)]+'  /  '+allies[k][1]
 if(mob)name=enemyRole(k)+'型  /  '+(isBoss(k)?'阶段技能':foes[k][1]+' 基础生命')
 else name=roleOf(k)+'  /  '+(recipe(k)?(available(k)?'联合体 · 已解锁':'联合体 · 待进化'):families[family(k)]+' · '+action(k).label)
 let text=mob?mobDesc(k):allies[k][6]
 panel(1104,132,465,packing?316:535)
 if(!packing)txt('「'+(mob?rotCast:bloomCast)[k][2]+'」',1338,176,23,'#ffcf79',0,K,'center',800,408)
 let yy=packing?recipe(k)&&!mob?184:201:266
 oval(1190,yy+5,packing&&recipe(k)?47:64,packing&&recipe(k)?45:61,'#162b44',art,4)
 if(mob)hostile(k,1190,yy+55,.76)
 else plant(k,1190,yy+(packing&&recipe(k)?39:54),packing&&recipe(k)?.48:.685,t+1)
 txt(title,1275,yy-15,36,art,4,K,'left',900,268)
 txt(name,1275,yy+31,22,cream,0,K,'left',700,269)
 if(!mob&&recipe(k))return unionDetails(k)
 lines(text,1134,yy+96,packing?20:23,404,'#fff5de',packing?25:31)
 if(!mob){
  const habitat=packing?siteHint(k,packing.run?.terminus?-1:packing.run?.region??chapter(packing.n)):affinityTag(k)
  if(habitat)txt(habitat,1133,packing?382:502,20,gold,0,K,'left',800,407)
  let a=allies[k],s=stats[k]
  let memo=passive(k)?'生命 '+a[4]+'   ·   被动生效':k===73?'每波结算一次':instant(k)?'一次性奇术   ·   可投在已种植格':('生命 '+a[4]+'   ·   间隔 '+s[0]+' 秒')
  if(!packing)memo+='   ·   '+a[2]+' 能量';else memo+='   ·   冷却 '+a[3]+' 秒'
  txt(memo,1133,packing?419:542,20,'#8cf5d9',0,K,'left',700,408)
  if(!packing){txt(action(k).label+(utility.has(k)?' · 无直接攻击':'')+'   ·   部署冷却 '+a[3].toFixed(1)+' 秒',1133,581,22,cream,0,K,'left',800,407);txt(markedTargets(k),1133,622,21,gold,0,K,'left',700,396)}
 }else{
  if(packing)txt('应对',1134,411,21,gold,0,K,'left')
  else txt('推荐克制  ·  点植物名查看',1134,567,21,gold,0,K,'left')
  replies[k].forEach((i,j)=>tile('answer'+i,allies[i][0],(packing?1190:1133)+j*(packing?119:137),packing?389:594,packing?110:130,39,()=>linkTo(i),false,gold,20))
 }
 if(mob&&!packing&&!isBoss(k)){
  let d=foes[k]
  txt('移动 '+d[2]+'   ·   撕咬 '+d[3]+'   ·   基础赏金 '+d[4],1133,517,22,mint,0,K,'left')
 }
}
function cardGrid(k,x,y,mob){
 const a=allies[k],i=draft.indexOf(k),selected=!mob&&i>=0,name=mob?mobName(k):a[0]
 const h=zone('pick'+k,x,y,192,215,()=>mob?(pinned=true,inspectMob(k)):selectDraft(k))
 if(!pinned&&h&&replaceWith===null&&pointer.x>0)inspecting=mob?-k-1:k
 const important=mob?isBoss(k):replaceWith===k,accent=mob?(important?'#fd9167':'#bb97f4'):kinds[k]
 let y0=y+(h?-4:0)
 if(!mob&&k===SLAYER)return divineCard(x,y0,selected?i+1:0,important,h)
 const edge=important?'#ff9360':selected?gold:h?cream:K
 rect(x,y0+6,192,215,19,'#0b142d',K,3)
 rect(x,y0,192,215,19,grad(y0,210,'#375a74','#1b304b'),edge,important||selected?5:3)
 rect(x+7,y0+7,178,138,15,grad(y0,140,accent+'c2','#182243'))
 oval(x+96,y0+116,56,10,'#0d172783')
 if(mob)hostile(k,x+95,y0+127,.881)
 else{
  plant(k,x+97,y0+125,.77,t+k)
  rect(x+7,y0+6,68,34,11,K)
  img('bolt',x+23,y0+23,.43)
  num(a[2],x+49,y0+23,22,gold)
 }
 if(!mob&&packing){
  const bonus=affinity(packing.run?.terminus?-1:packing.run?.region??chapter(packing.n),k)
  if(bonus!==1){
   rect(x+8,y0+113,65,29,10,'#102031eb')
   txt(bonus>1?'+25%':'−15%',x+40,y0+128,18,bonus>1?mint:'#ff9a76')
  }
 }
 if(selected||important&&!mob){
  oval(x+169,y0+23,18,18,important?'#ff9256':gold,K,3)
  txt(selected?i+1:'↔',x+169,y0+23,21,K)
 }
 txt(name,x+96,y0+163,26,cream,3,K,'center',900,177)
 if(!mob&&!available(k)){oval(x+168,y0+23,19,19,K);icon('lock',x+168,y0+23,.64,gold)}
 txt(mob?enemyRole(k)+(important?' · 阶段战':' · '+foes[k][1]+' HP'):recipe(k)&&!available(k)?'待进化 · '+roleOf(k):roleOf(k)+' · '+a[1],x+96,y0+194,19,accent,0,K,'center',800,177)
}
let taxonomy='role'
const normalOwned=()=>unions.filter(u=>Array.isArray(save.hybrids)&&save.hybrids.includes(u.k)).map(u=>u.k)
function recognized(){return !!save.recognized&&divineReady(normalOwned(),save.lords)}
function ownedList(){
 const ids=normalOwned()
 if(save.recognized&&divineReady(ids,save.lords))ids.push(SLAYER)
 return ids
}
const available=k=>k<unionStart?!!allies[k]:unlock(-1,k,ownedList())
function categoryList(f){
 if(enemyList)return byThreat[f]||[]
 if(f===-1){
  const team=focusPlans[packing.n]
  return [...team,...[0,4,17,23,31,53,79,98,105].filter(i=>!team.includes(i)).slice(0,3)]
 }
 if(f===-2)return [SLAYER,...unions.map(u=>u.k)]
 if(taxonomy==='role')return byRole[f]||[]
 return allies.map((_,i)=>i).filter(k=>family(k)===f)
}
function browse(f){
 pinned=false
 searchBox.value='';searchPage=0;picking=f
 const k=categoryList(f)[0]??0
 inspecting=enemyList?-k-1:k
}
function chooseRecipe(k){
 const u=recipe(k)
 if(!packing||!u)return
 let keep=draft.filter(i=>!u.parents.includes(i))
 let removed=keep.slice(7-u.parents.length)
 draft=[...keep.slice(0,7-u.parents.length),...u.parents]
 replaceWith=null
 hint(removed.length?'亲本入队，替换了'+removed.map(i=>allies[i][0]).join('、'):'进化所需亲本已经入队')
}
function turnGrid(sign,maxPage,list){
 searchPage=(searchPage+maxPage+1+sign)%(maxPage+1);pinned=false
 const k=list[searchPage*10]
 if(k!=null)inspecting=enemyList?-k-1:k
}
function categoryBar(ready,filter){
 let opts=enemyList?enemyRoles.map((v,i)=>[i,v]):
  [...(ready?[[-1,'推荐']]:[]),...(taxonomy==='role'?plantRoles:families.slice(0,11)).map((v,i)=>[i,v]),[-2,'联合体']]
 let x=33
 if(!enemyList){
  tile('switchClass',taxonomy==='role'?'切换流派':'切换职能',x,137,106,53,()=>{taxonomy=taxonomy==='role'?'family':'role';browse(0)},false,gold,21)
  x+=113
 }
 for(let [i,v] of opts){
  const w=i===-2?102:Math.floor((1077-(enemyList?33:254))/(opts.length-(enemyList?0:1)))-6
  tile('group'+i,v,x,137,w,53,()=>browse(i),picking===i&&!filter,i===-2?gold:enemyList?'#ff8a6b':i<0?gold:palettes[i%11],22)
  x+=w+6
 }
}
function findCards(filter){
 const list=enemyList?roster:allies.map((_,i)=>i)
 if(!filter)return categoryList(picking)
 return list.filter(i=>(i!==SLAYER||recognized())&&(enemyList?mobName(i)+mobDesc(i)+enemyRole(i)+'型':allies[i][0]+allies[i][1]+allies[i][6]+action(i).label+({bolt:'远程弹道',melee:'近战',wall:'被动防御',counter:'被动反击',trap:'陷阱',snare:'捕捉',support:'辅助',supply:'生产',arc:'闪电',wave:'扩散',cast:'法术',sonar:'侦测',instant:'即时'})[action(i).mode]+roleOf(i)+'型'+families[family(i)]+(recipe(i)?recipeNames(recipe(i)):'')).toLowerCase().includes(filter))
}

function unionDetails(k){
 const u=recipe(k),a=allies[k],ready=!!packing
 const top=ready?253:363
 if(!ready&&affinityTag(k))txt(affinityTag(k),1133,437,19,gold,0,K,'left',800,407)
 lines(a[6],1133,top,ready?19:22,408,cream,ready?23:31)
 const y=ready?324:471
 txt('同路  '+recipeNames(u),1133,y,21,gold,0,K,'left',800,411)
 txt(recipeGoal(u)+'  ·  '+u.fee+' 能量',1133,y+34,20,'#90ffe2',0,K,'left',700,405)
 if(ready){
  tile('addParents',u.parents.every(i=>draft.includes(i))?'亲本已就位':'亲本入队',1132,384,172,43,()=>chooseRecipe(k),true,mint,21)
  txt('冷却 '+a[3]+' 秒',1425,406,21,'#bfeeff')
 }else{
  txt('直接部署 '+a[2]+' 能量   ·   冷却 '+a[3]+' 秒',1133,555,22,mint,0,K,'left')
  txt('生命 '+a[4]+'   ·   技能间隔 '+stats[k][0]+' 秒',1133,597,21,cream,0,K,'left')
  txt('战斗中按 U，消耗同路亲本完成联合进化',1133,632,20,gold,0,K,'left',800,405)
 }
}
function planning(){
 heavyScene=false
 let n=packing?.n,ready=!!packing
 landscape(2);rect(0,0,1600,900,0,'#0b1634cc')
 roundBtn('closeDraft',63,62,exitDraft,'left',32)
 txt(ready?(packing.practice?'自由演练':packing.elite?'极限挑战':'战前选卡'):'作战图鉴',126,48,37,cream,5,K,'left')
 txt(ready?(n===30?'第 '+roundOf(packing.run.wave+1)+' 轮 · '+packing.run.site:('第 '+(n+1)+' 关 · '+stages[n][0])):'118 株植物  /  57 种敌人',128,92,21,gold,0,K,'left')
 if(ready){
  txt(packing.run?.between?'持有':'初始',423,45,22,'#cceaff');img('bolt',480,44,.58)
  num(packing.run?floor(packing.run.energy):startingEnergy(n,packing.elite),542,46,36,gold,5)
  txt(packing.run?.terminus?'终焉期间轮末仍可重选卡组':packing.run?'连续 5 波 · 末波 '+finalBossCount(packing.run)+' 首领 · 轮末换图':n===28?'碎石周期封技 · 清掉或净化':n===29?'同种过多会受诅咒 · 分散火力':rules[rule(n)],401,91,21,cream,0,K,'left',700,386)
  tile('bank','阵容  '+(bank+1),1049,35,125,51,()=>bank=(bank+1)%3,true,'#a8eeb9')
  tile('save','保存',1188,35,92,51,()=>{if(!deckValid(draft))return hint('先选齐 7 张卡');sets()[bank]=[...draft];storeSave();hint('已保存到阵容 '+(bank+1))})
  tile('load','读取',1292,35,92,51,()=>{if(!deckValid(sets()[bank]))return hint('该阵容还没有保存');draft=[...sets()[bank]];replaceWith=null;hint('已读取阵容 '+(bank+1))})
 }else{
  tile('plants','植物',386,34,111,56,()=>{enemyList=false;taxonomy='role';browse(0)},!enemyList)
  tile('mobs','敌人',506,34,111,56,()=>{enemyList=true;browse(0)},enemyList)
  tile('lordsMain','魔王图录',626,34,156,56,()=>openLords(),true,'#e6b3ff')
  tile('help','玩法说明',1118,34,196,56,()=>{page='book';bookPage=2;searchBox.blur()})
 }
 roundBtn('audio',1444,62,mute);roundBtn('screen',1530,62,fullscreen)
 let filter=searchBox.value.trim().toLowerCase()
 categoryBar(ready,filter)
 let list=findCards(filter)
 if(list.length===0)txt('没有匹配的卡片，试试「护盾」「毒」或「显形」',548,415,27)
 let maxPage=Math.max(0,ceil(list.length/10)-1)
 searchPage=Math.min(maxPage,searchPage)
 list.slice(searchPage*10,searchPage*10+10).forEach((k,i)=>cardGrid(k,35+i%5*211,216+floor(i/5)*234,enemyList))
 
 if(!ready){
  if(enemyList)txt('按能力筛选敌人，点推荐克制可查看对应植物',551,809,23,cream)
  else{
   const line1='已解锁联合体  '+ownedList().length+' / 11'
   txt(line1,243,787,25,gold)
   txt('战斗中按 U，消耗同路亲本进化',243,834,21,cream)
   if(inspecting>=0&&list.length)combatExample(inspecting)
  }
 }
 if(maxPage||filter){
  let y=ready?698:721
  tile('pgL','‹',41,y-23,63,43,()=>turnGrid(-1,maxPage,list))
  txt((searchPage+1)+' / '+(maxPage+1),176,y,22)
  tile('pgR','›',245,y-23,63,43,()=>turnGrid(1,maxPage,list))
  if(filter)tile('resetSearch','清除搜索',321,y-23,135,43,()=>browse(picking),false,gold,20)
 }
 if(ready){
  if(!filter&&!maxPage)txt('出战队伍   '+draft.length+' / 7',34,699,27,gold,3,K,'left')
  if(!filter)tile('suggest','推荐阵容',maxPage?318:265,677,maxPage?139:155,44,()=>{draft=focusPlans[n].slice();replaceWith=null;browse(-1)},false,gold,21)
  tile('clear','清空',474,677,88,44,()=>{draft=[];replaceWith=null},false,gold,21)
  txt(replaceWith===null?'点击卡片加减，满队时点新卡再选替换位':'用「'+allies[replaceWith][0]+'」替换下方哪一张？',809,702,22,replaceWith===null?cream:gold,0,K,'center',800,468)
  for(let i=0;i<7;i++){
   const x=33+i*151,y=742,k=draft[i]
   let on=zone('slot'+i,x,y,137,126,()=>{if(k!==undefined)selectDraft(k)})
   rect(x,y,137,126,17,on?'#3f6280':'#132540',replaceWith!==null?gold:on?cream:'#4f728f',3)
   if(k!==undefined){
    if(!pinned&&on&&replaceWith===null)inspecting=k
    plant(k,x+68,y+84,.545,t+i)
    txt(allies[k][0],x+68,y+103,21,cream,3)
    num(i+1,x+17,y+19,20,kinds[k])
   }else txt('+',x+69,y+62,51,'#7b9bb4')
  }
  panel(1104,463,465,270,23)
  txt(n===30?'本轮来敌 · 留场 '+packing.run.plants.length+' 株':'敌方情报',1128,494,24,'#ffa67a',3,K,'left')
  const ids=packing.enemies
  if(ids.length>12)tile('moreFoes','换页',1455,478,89,34,()=>packing.offset=packing.offset+12<ids.length?packing.offset+12:0,false,gold,18)
  ids.slice(packing.offset,packing.offset+12).forEach((id,j)=>{
   const x=1154+j%6*73,y=558+floor(j/6)*75
   let h=zone('mob'+id,x-33,y-33,66,66,()=>{pinned=true;inspectMob(id)})
   if(!pinned&&h)inspectMob(id)
   oval(x,y,33,33,'#16233b',h?gold:isBoss(id)?'#ff7856':id===26?'#ec97ff':'#7690a6',3)
   hostile(id,x,y+27,.405)
  })
  let warning=packing.run?.terminus?endDuration(packing.run)+' · 九格深坑禁种':packing.run?pressureText(endlessStats(packing.run.wave+1)):n>=5&&draft.filter(canOpen).length<3?'注意 · 建议至少携带三种攻击植物':n>=5?'三相甲 · 6 秒内三种攻击破防':'点头像查能力 · 左边是本关推荐组合'
  txt(warning,1337,698,21,n>=5?gold:cream,0,K,'center',800,423)
  btn('deploy','完成选卡',1336,809,430,97,deploy,draft.length===7?'orange':'gray','play',40)
 }
 infoBox(inspecting)
 if(!ready&&(inspecting!==SLAYER||recognized()))soundPanel(inspecting)
}
let lastSearchPos=''
function positionSearch(){
 const show=page==='draft'&&!recognition
 if(!show){lastSearchPos='';if(searchBox.style.display!=='none')searchBox.style.display='none';return}
 const z=surface.clientWidth/1600,scale=min(1,22*z/16)
 if(lastSearchPos===z&&searchBox.style.display==='block')return
 lastSearchPos=z
 searchBox.style.cssText='display:block;position:absolute;left:49.875%;top:3.556%;width:'+226*z/scale+'px;height:'+58*z/scale+'px;font-size:'+22*z/scale+'px;border-radius:'+z*18/scale+'px;padding:0 '+z*16/scale+'px;transform:scale('+scale+')'
}
searchBox.addEventListener('input',()=>{pinned=false;searchPage=0;let k=findCards(searchBox.value.trim().toLowerCase())[0];if(k!=null)inspecting=enemyList?-k-1:k})
searchBox.addEventListener('keydown',e=>{e.stopPropagation();if(e.key==='Escape'||e.key==='Enter'){if(e.key==='Escape')searchBox.value='';searchBox.blur()}})


// Suggested counters open a family directly; follow-up selection is always explicit.
function linkTo(id){
 enemyList=false;taxonomy='family';browse(family(id));inspecting=id;replaceWith=null
}
function markedTargets(k){
 let keys=replies.map((a,i)=>a.includes(k)?mobName(i):null).filter(Boolean).slice(0,3)
 return keys.length?'对策目标  ·  '+keys.join('、'):('战术定位  ·  '+allies[k][1])
}
function watchPanel(g){
 panel(157,117,1286,672)
 heading('战场情报',800,134,501)
 if(g.n===30)tile('lordBook','魔王图录',1148,146,215,49,()=>openLords(g),true,'#edb3ff')
 const enemies=[...new Set([...g.mobs.filter(e=>e.k!==LORD).map(soundId),...g.queue.filter(e=>e.k!==LORD).map(soundId),...packing.enemies])]
 if(!enemies.includes(watchId))watchId=enemies[0]
 txt(g.n===30?pressureText(g.running?g.scaling:endlessStats(g.wave+1)):'当前敌人优先显示   ·   点击头像查看反制手段',222,225,23,mint,0,K,'left',800,630)
 if(g.n===30)txt('金色菱形标记精英。首领先锋沿路推进，可被控制。各路都能攻击轮末首领。',800,771,20,gold)
 enemies.slice(0,24).forEach((id,j)=>{
  let x=257+j%6*101,y=310+104*floor(j/6)
  let on=zone('watch'+j,x-47,y-46,94,92,()=>watchId=id)
  oval(x,y,45,45,'#0e243f',on||watchId===id?gold:'#5a849d',4)
  hostile(id,x,y+34,.49)
 })
 rect(879,218,499,431,25,'#172944',K,4)
 txt(enemyRole(watchId)+' · '+mobName(watchId),1128,279,36,gold,5)
 lines(mobDesc(watchId),917,349,25,420,cream,37)
 txt('推荐克制',1128,492,23,mint)
 replies[watchId].forEach((id,i)=>{
  let x=980+i*144;plant(id,x,580,.48)
  txt(allies[id][0],x,610,22,g.deck.includes(id)?gold:cream)
 })
 btn('guide','操作说明',517,710,284,65,()=>modal='guide','blue','book',26)
 btn('continue','返回战场',1034,710,321,65,dismiss,'green','play',27)
}
let watchId=0


let activeRecipe=0,activeRow=0
function rowsFor(g,u){return Array.from({length:5},(_,r)=>g.fusionStatus(u.k,r))}
function pickFusion(g,i){
 activeRecipe=i
 const rows=rowsFor(g,unions[i])
 const index=rows.findIndex(s=>!s.reason)
 activeRow=index>=0?index:rows.indexOf(best(rows,s=>-s.missing.length+(s.parts[0]?.lv||0)*.1))
}
function openFusion(g){
 let scores=unions.map((u,i)=>{
  const rows=rowsFor(g,u)
  return {i,score:(rows.some(s=>!s.reason)?100:0)+u.parents.filter(k=>g.deck.includes(k)).length/u.parents.length*10+(available(u.k)?0:1)}
 })
 pickFusion(g,best(scores,a=>a.score).i);modal='fusion';toastT=0
}
function doFusion(g,u){
 const check=g.fusionStatus(u.k,activeRow)
 if(check.reason)return hint(check.reason)
 let unlocked=!available(u.k)
 if(!g.fuse(u.k,activeRow))return
 if(!g.practice){save.hybrids=[...new Set([...normalOwned(),...g.owned.filter(k=>recipe(k))])];storeSave();checkRecognition()}
 dismiss();choose=-1;shake=.29;sfx('super')
 callout((g.practice?'演练进化':unlocked?'永久解锁':'进化完成')+' · '+allies[u.k][0],1.72)
 hint(g.practice?'演练不保存解锁进度':dbOK?'可在后续关卡的「联合体」页直接选用':'无法写入存档，本次打开页面期间有效')
}
function fusionPanel(g){
 panel(85,63,1430,772)
 heading('联合进化',800,91,472)
 roundBtn('dismiss',1454,122,dismiss,'x',32)
 txt('已解锁  '+ownedList().length+' / 11',144,130,27,gold,0,K,'left')
 img('bolt',1206,123,.68);num(floor(g.energy),1284,126,39,gold,4)
 const u=unions[activeRecipe],k=u.k,a=allies[k],rows=rowsFor(g,u),state=rows[activeRow]
 unions.forEach((v,i)=>{
  let x=132+298*(i%2),y=200+115*floor(i/2),sel=i===activeRecipe
  let on=zone('recipe'+i,x,y,283,103,()=>pickFusion(g,i))
  const ready=rowsFor(g,v).some(s=>!s.reason)
  rect(x,y,283,103,20,sel?'#415f86':'#182d45',sel?gold:on?cream:K,sel?5:3)
  plant(v.k,x+53,y+87,.49,t+i)
  txt(allies[v.k][0],x+107,y+33,26,cream,3,K,'left')
  txt(ready?'可进化':available(v.k)?'已解锁':v.parents.filter(k=>g.deck.includes(k)).length+' / '+v.parents.length+' 亲本入队',x+107,y+72,20,ready?mint:gold,0,K,'left')
 })
 rect(738,198,730,568,23,'#10223b',K,4)
 plant(k,839,357,.89)
 txt(a[0]+'   ·   '+a[1],946,242,31,gold,4,K,'left')
 lines(a[6],946,294,21,492,cream,30)
 txt('消耗同路亲本     '+recipeNames(u),781,406,25,'#ffe38a',0,K,'left',900,642)
 txt(recipeGoal(u)+'     ·     当前击杀 '+g.kills,781,456,22,cream,0,K,'left')
 rows.forEach((s,i)=>tile('row'+i,'第 '+(i+1)+' 路'+(!s.reason?' ✓':''),779+133*i,495,121,53,()=>activeRow=i,activeRow===i,s.reason?gold:mint,21))
 txt(state.reason||'将出现在'+allies[u.parents[0]][0]+'的位置，初始为 1 阶',1105,593,23,state.reason?'#ffac96':mint,0,K,'center',800,669)
 txt('共用冷却 '+a[3]+' 秒',790,677,22,cream,0,K,'left')
 btn('evolve','进化   '+u.fee,1247,679,347,84,()=>doFusion(g,u),state.reason?'gray':'orange','bolt',34)
 txt(g.practice?'演练中可试用进化，结束后不会解锁':'进化会消耗所列亲本。首次成功即解锁，后续可在战前直接选用。',800,797,22,g.practice?'#ffac96':cream)
}

