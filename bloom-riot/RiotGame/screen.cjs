const {spawn}=require("node:child_process"),path=require("node:path"),fs=require("node:fs"),{pathToFileURL}=require("node:url")
const wait=ms=>new Promise(resolve=>setTimeout(resolve,ms))
let chrome=spawn(process.env.CHROME_PATH||'E:/Google/Google/Chrome/Application/chrome.exe',['--headless=new','--disable-background-networking','--disable-sync','--disable-extensions','--no-first-run','--no-default-browser-check','--user-data-dir='+path.resolve('test-collection-profile'),'--remote-debugging-port=0','--disable-component-update','--window-size=1280,720','about:blank'],{windowsHide:true,stdio:['ignore','ignore','pipe']})
let errors=[]
async function run(){
 let port=await new Promise(resolve=>{chrome.stderr.on('data',d=>{let m=/DevTools listening on ws:\/\/127.0.0.1:(\d+)/.exec(d.toString());if(m)resolve(m[1])})})
 let info=await (await fetch('http://127.0.0.1:'+port+'/json/list')).json()
 const ws=new WebSocket(info.find(x=>x.type==='page').webSocketDebuggerUrl)
 await new Promise(r=>ws.onopen=r)
 let n=0,pending=new Map()
 ws.onmessage=e=>{
 let v=JSON.parse(e.data)
 if(v.id)pending.get(v.id)(v.result)
 if(v.method==='Runtime.exceptionThrown'){console.log(v.params.exceptionDetails.exception?.description);errors.push(v.params.exceptionDetails)}
 }
 function cmd(method,params={}){return new Promise(r=>{pending.set(++n,r);ws.send(JSON.stringify({id:n,method,params}))})}
 async function ev(expression){let q=await cmd('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});if(q.exceptionDetails)throw Error(q.exceptionDetails.exception?.description);return q.result.value}
 async function shot(name){
  await wait(200)
  let data=await ev('canvas.toDataURL("image/jpeg",.92)')
  fs.writeFileSync(name+'.jpg',Buffer.from(data.split(',')[1],'base64'))
  if(['scout','cause','search','giants','union','zombies','roles','parents'].includes(name)){
   let r=await ev("(()=>{const a=canvas.getBoundingClientRect();return {x:a.left,y:a.top,width:a.width,height:a.height,scale:1600/a.width}})()")
   let shot=await cmd('Page.captureScreenshot',{format:'jpeg',quality:93,clip:r,captureBeyondViewport:true})
   fs.writeFileSync(name+'View.jpg',Buffer.from(shot.data,'base64'))
  }
 }
 async function click(x,y){
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return turned?[r.right-r.width*'+y+'/900,r.top+r.height*'+x+'/1600]:[r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  for(let type of ['mouseMoved','mousePressed','mouseReleased'])await cmd('Input.dispatchMouseEvent',{type,x:a,y:b,button:'left',clickCount:1})
  await wait(93)
 }
 async function touch(type,x,y){
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return turned?[r.right-r.width*'+y+'/900,r.top+r.height*'+x+'/1600]:[r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  await cmd('Input.dispatchTouchEvent',{type,touchPoints:type==='touchEnd'?[]:[{x:a,y:b,id:1}]})
  await wait(100)
 }
 await cmd('Runtime.enable')
 // Hold half the image decodes, then fail one. No changes to the actual game file.
 await cmd('Page.enable')
 const bootProbe=await cmd('Page.addScriptToEvaluateOnNewDocument',{source:`(()=>{
  const decode=Image.prototype.decode
  let n=0
  window.failLoad=null
  Image.prototype.decode=function(){
   if(++n<=25)return decode.call(this)
   return new Promise((_,reject)=>{window.failLoad=()=>reject(new Error('test image'))})
  }
 })()`})
 await cmd('Page.navigate',{url:pathToFileURL(path.resolve('../怒放前线.html')).href})
 for(let i=0;i<90;i++){
  await wait(80)
  if(await ev("window.failLoad&&document.querySelector('#bootStep')?.textContent.includes('25 /')"))break
 }
 const partial=await ev("Number(document.querySelector('#bootMeter')?.getAttribute('aria-valuenow'))")
 if(!(partial>0&&partial<100))throw Error('no partial loading progress '+partial)
 const snap=await cmd('Page.captureScreenshot',{format:'jpeg',quality:94})
 fs.writeFileSync('loading.jpg',Buffer.from(snap.data,'base64'))
 await ev('window.failLoad()');await wait(140)
 if(!await ev("!document.getElementById('bootHelp').hidden&&document.getElementById('bootTitle').textContent.includes('失败')"))throw Error('decode failure not reported')
 await cmd('Page.removeScriptToEvaluateOnNewDocument',{identifier:bootProbe.identifier})
 await ev("document.querySelector('#bootHelp button').click()")
 for(let i=0;i<60;i++){await wait(125);if(await ev('document.getElementById("loading")===null && document.getElementById("game")!==null'))break}
 await wait(641)
 if(!await ev("inCanvas&&!document.getElementById('loading')&&Object.values(atlas).every(a=>a[4].width>0)"))throw Error('retry did not finish')
 console.log('loading OK partial, failed image and successful retry',partial)
 await ev("localStorage.removeItem(saveKey);localStorage.removeItem(runKey);readRun();save={stars:Array(30).fill(0),best:0,sound:true,crowns:Array(30).fill(0)};home()")
 async function tap(id){
   await wait(114)
   let r=await ev('hot.find(x=>x.id==='+JSON.stringify(id)+')')
   if(!r)throw Error('No button '+id+' '+await ev('hot.map(a=>a.id).join()'))
   await click(r.x+r.w/2,r.y+r.h/2)
 }
 async function selectIssue(art){
  const index=await ev("bulletins.findIndex(b=>b.art==="+JSON.stringify(art)+")")
  if(index<0)throw Error('Missing bulletin '+art)
  const current=await ev("bulletinIndex")
  if(Math.floor(current/4)!==Math.floor(index/4)){
   for(let i=current;i<index;i++)await tap('nextNews')
   for(let i=current;i>index;i--)await tap('prevNews')
  }
  await tap('issue'+index)
 }
 async function reloadGame(){
  await cmd('Page.reload',{})
  await wait(360)
  for(let i=0;i<90;i++){
   if(await ev("typeof inCanvas==='boolean'&&inCanvas&&page==='home'&&hot.some(a=>a.id==='news')"))return
   await wait(100)
  }
  throw Error('reload timed out')
 }
 if(!process.argv.includes('--mobile')){
 await ev("localStorage.setItem(bulletinKey,'older');readBulletin='older'")
 await shot('newsHome')
 await tap('news');await shot('newsLatest')
 if(!await ev("page==='news'&&bulletinIndex===0&&localStorage.getItem(bulletinKey)===bulletins[0].id"))throw Error('latest bulletin')
 await tap('nextNews');await tap('nextNews');await shot('newsWaves')
 await selectIssue('union');await shot('newsChains')
 await tap('newsAction')
 if(!await ev("page==='draft'&&!packing&&picking===-2"))throw Error('union shortcut')
 await tap('closeDraft');await tap('news')
 await selectIssue('crown');await tap('newsAction')
 if(!await ev("page==='map'&&!resumeSlot"))throw Error('locked shortcut')
 await tap('home');await reloadGame()
 if(!await ev("readBulletin===bulletins[0].id"))throw Error('read marker after reload')
 await shot('newsRead')
 await tap('news');await tap('prevNews')
 if(!await ev("bulletinIndex===bulletins.length-1"))throw Error('previous bulletin')
 await tap('newsClose')
 console.log('bulletins OK navigation, read marker, map and union shortcuts')
 await tap('jukebox')
 const sources=new Set()
 for(let j=0;j<5;j++){
  await tap('song'+j);await wait(800)
  const state=await ev('[musicIndex,audio.paused,audio.currentTime,audio.error?.code,audio.src.length,musicPlayers.filter(p=>!p.paused).length]')
  if(state[0]!==j||state[1]||state[2]<=0||state[3]||state[5]!==1)throw Error('track '+JSON.stringify(state))
  sources.add(state[4])
 }
 await click(800,679);await shot('mapMusic')
 if(!await ev("musicPercent()>45&&musicPercent()<52&&save.fxLevel===undefined&&Math.abs(audio.volume-musicPercent()*.0046)<.001")||sources.size!==5)throw Error('score levels')
 await tap('closeMusic');await reloadGame()
 if(!await ev("musicPercent()>45&&musicPercent()<52"))throw Error('score setting lost')
 await tap('book');await tap('lordsMain');await tap('lord11');await shot('blackLords')
 if(!await ev("!save.lords&&lordPage===11&&lordShadows.size===12&&[...lordShadows.values()].every(s=>{const data=s.getContext('2d').getImageData(0,0,420,352).data;return data.every((v,i)=>i%4===3||v===0)&&data.some(v=>v>0)})"))throw Error('not black silhouettes')
 await tap('returnLaw');await tap('closeDraft')
 await ev("map(0)")
 for(let i=0;i<5;i++){
  if(i)await tap('next')
  await wait(180)
  if(!await ev('musicIndex===menuPage&&musicIndex==='+i))throw Error('map music mismatch')
 }
 await tap('home')
 console.log('music OK five playable tracks, saved volume, 12 hidden silhouettes')
 await click(802,516);await shot('draft')
 await tap('group0');await shot('roles');await tap('pgR')
 await tap('switchClass');await tap('group5');await tap('pick48');await shot('cause');await tap('pick48')
 await tap('group2');await tap('pick18');await tap('slot0')
 await tap('save');await tap('deploy');await wait(771);await shot('entry');await tap('skipEntry');await shot('newPrep')
 console.log('deck',await ev('[page,match?.deck,choose]'))
 await tap('card1');await tap('card0')
 for(let j=1;j<4;j++)await click(415,310+j*115)
 await tap('go');console.log('battle',await ev('[match?.plants.map(p=>p.k),match.running]'))
 await ev('for(let i=0;i<360;i++)match.tick(1/60)');await shot('newFight')
 await ev('for(let i=0;i<5000;i++)match.tick(1/60)');await wait(400)
 console.log('finish',await ev('[match.result,save.stars[0],modal]'))
 await ev('map(4)');await wait(300);await click(1394,400);await shot('scout')
 console.log('practice',await ev('[packing?.n,packing?.practice,draft]'))
 await tap('deploy');await tap('skipEntry')
 await ev('for(let r=0;r<5;r++)for(let k=0;k<5;k++){match.energy=999;match.place(match.deck[k],r,k)};match.energy=233;match.launch();match.wave=7;match.spawn(7,2,1370);for(let i=0;i<15;i++)match.spawn(i+22,i%5,842+i*34);match.rage=100;bannerT=0')
 await shot('clash');await tap('info');await shot('watch');await tap('continue')
 await ev('for(let i=0;i<600;i++)match.tick(1/60)');await shot('clash2')
 await ev("book()");await wait(310);await tap('mobs');await tap('group7');await shot('giants')
 await tap('group5');await tap('pick36');await shot('zombies')
 await tap('listen0');await tap('listen1');await tap('listen2');await tap('level0');await tap('level1')
 console.log('audio',await ev('[ac?.state,audio.paused,save.fxLevel,save.musicLevel,sampleBank.size, sampleBank.has("zSkill36"),sampleBank.has("zAttack36"),sampleBank.has("zEnter36")]'))
 await tap('answer74');console.log('linked',await ev('[inspecting,enemyList]'))
 await ev("searchBox.value='毒';searchBox.dispatchEvent(new Event('input'))");await shot("search")
 await ev('openCollection(1)');await tap('group-2');await tap('pick107');await shot('union')
 await tap('addParents');await shot('parents');await tap('deploy');await tap('skipEntry')
 await ev('match.energy=850;match.place(19,2,2);match.place(20,2,1);match.place(0,1,1);choose=-1')
 await click(398,413);await tap('sell');await shot('confirm');await tap('sellNow')
 console.log('sold',await ev('[match.energy,match.plants.length]'))
 await tap('go')
 await ev('match.wave=2;match.kills=5')
 await tap('fusion');await shot('evolution');await tap('evolve');await shot('evolved')
 console.log('fusion',await ev('[match.owned,save.hybrids,match.plants.map(p=>p.k),modal]'))
 await ev("match.rage=100;match.enemyCast(match.spawn(36,3,1100))");await shot('rageIce')
 await ev('book()');await tap('group-2');await tap('pick107');await tap('listen1');await shot('unionBook')
 console.log('plant audio',await ev('[sampleBank.has("perform107"),save.sound,ac?.state]'))
 await ev('pinned=false;taxonomy="family";browse(8)');await shot('healers')
 console.log('data',await ev('[replies.length,roster.length,allies.length,ownedList(),bloomCast.length,rotCast.length]'))
 await ev('openCollection(1)');await tap('group-2');await tap('pick107');await tap('slot1')
 console.log('unlocked',await ev('[draft.includes(107),JSON.parse(localStorage.getItem(saveKey)).hybrids]'))
 await ev("save.stars[5]=1;openCollection(30)");await shot('endDraft');await tap('deploy');await tap('skipEntry')
 await ev("match.place(0,2,0);match.upgrade(match.plants[0]);window.survivor=match.plants[0];match.launch();window.sweep=()=>{let g=match;const w=g.wave;g.queue=[];g.mobs=[];g.bosses=[];g.alerts=[];for(let i=0;i<120&&g.running&&g.wave===w;i++)g.tick(1/60)};for(let i=1;i<=4;i++){sweep();if(match.wave!==i+1||!match.running||modal)throw Error('wave '+i)};sweep()")
 await shot('between')
 if(!await ev('musicIndex===match.region&&musicIndex!==match.lastRegion'))throw Error('endless track did not follow map')
 console.log('intermission',await ev('[modal,match.region,match.lastRegion,wasmContacts!==null]'))
 await tap('redraft');await shot('swapDeck');await tap('group0');await tap('pick7');await tap('slot0');await tap('deploy');await tap('skipEntry')
 console.log('same plant',await ev('[match.plants[0]===window.survivor,match.plants[0].lv,match.deck,match.wave,match.between,match.running]'))
 await tap('go');console.log('round2',await ev('[match.wave,match.running]'))
 await ev("match.queue=[{at:999,k:0,r:2}];match.mobs=[];match.plants=[];match.deck=[7,4,48,57,23,6,3];match.energy=4000;match.running=false;for(let i=0;i<5;i++){match.place(match.deck[i],i,1);match.spawn(5,i,948)};match.fx=[];for(let p of match.plants)match.fire(p);for(let f of match.fx)f.t=f.kind==='strike'?.08:.056;bannerT=0")
 await shot('impact')
 console.log('paint',await ev('(()=>{for(let k=0;k<allies.length;k++){flight(k,850,418,0,t);trans(()=>impactArt({x:800,y:400,k,id:k,kind:"strike"},.3));exampleId=k;for(let z of [.21,.48,.67]){exampleStart=t-2.25*z;ctx.save();combatExample(k);ctx.restore()}}return signatures.length})()'))
 await ev('match.running=true;for(let i=0;i<5;i++)sweep()');await tap('keepDeck');await wait(2630)
 console.log('keep',await ev('[match.wave,match.plants.length,match.deck,match.running,modal]'))
 await ev("(()=>{const g=match;g.wave=39;g.prepare();g.launch();for(let i=0;i<193;i++)g.tick(1/60);bannerT=0;modal='pausedShot';if(g.bosses.length!==3||g.alerts.length!==3)throw Error('expected three bosses')})()")
 async function liveFrame(name){
  const uri=await ev('(()=>{board(match);hud(match);return canvas.toDataURL("image/jpeg",.96)})()')
  fs.writeFileSync(name+'.jpg',Buffer.from(uri.split(',')[1],'base64'))
 }
 await liveFrame('threeBoss')
 console.log('concurrent bosses',await ev('[match.round,match.waveInRound,match.bosses.map(b=>b.form),match.alerts.length]'))
 await ev("modal='';sweep()");await shot('lateRound')
 await tap('redraft');await shot('lateDraft');await tap('moreFoes');await shot('lateDraftMore')
 await tap('deploy');await tap('skipEntry')
 await ev("(()=>{const g=match;g.wave=49;g.prepare();g.launch();for(let a of g.queue.filter(a=>a.k===7))g.spawn(a.k,a.r,a.marching?1020:1440,false,a);g.queue=[];bannerT=0;modal='pausedShot'})()")
 await liveFrame('bossArmy')
 console.log('marching bosses',await ev('match.mobs.filter(e=>e.marching).length'))
 const gallery=await ev(`(()=>{
  rect(0,0,1600,900,0,grad(0,900,'#201734','#0f162c'))
  txt('怒 放 前 线     /     无 尽 魔 王',800,52,36,gold,4)
  monarchs.forEach(m=>{
   const x=m.id%6*260+150,y=100+floor(m.id/6)*393
   rect(x-121,y,242,374,21,'#16132b',m.dark,3)
   shine(x,y+146,132,m.color,.27)
   lordActor(m.id,x,y+274,m.id===4?.68:[7,8,11].includes(m.id)?.78:.87)
   txt(m.name,x,y+308,27,m.color,3)
   txt(m.law,x,y+348,21,cream)
  })
  return canvas.toDataURL("image/jpeg",.97)
 })()`)
 fs.writeFileSync('魔王图录.jpg',Buffer.from(gallery.split(',')[1],'base64'))
 await ev(`(()=>{
  const g=match;g.mobs=[];g.bosses=[];g.alerts=[];g.plants=[];g.fx=[];g.shots=[]
  g.running=false;g.wave=52;g.prepare();g.lordPlans=[{k:LORD,lordId:8,wave:53,r:2,at:6}]
  for(let r=0;r<5;r++)for(let c of [0,1,2,3])g.root([0,2,3,1][c],r,c)
  g.launch();g.hp=3;g.waveTime=2;g.queue=[g.omen];bannerT=0;choose=-1
  if(save.lords||!g.omen)throw Error('unseen lord leaked')
 })()`)
 await liveFrame('lordOmen')
 await ev(`(()=>{
  const g=match;g.waveTime=6;g.tick(1/60)
  if(!g.lord||!(JSON.parse(localStorage.getItem(saveKey)).lords&256))throw Error('discovery not saved')
  g.lord.x=1041;g.lord.columns=[1,2,3];g.lord.aim={cells:[0,1,2,3,4].map(r=>({r,c:3})),t:1.7}
  for(let r=0;r<5;r++)g.spawn(1+r,r,1190+r*43)
  bannerT=0;shake=0
 })()`)
 await liveFrame('lordBattle')
 await ev("modal='';speed=1")
 await tap('law');await shot('lordCodex')
 await tap('lord0');await shot('lockedLord');await tap('lord8')
 await tap('returnLaw');await tap('info');await tap('lordBook')
 console.log('lord codex',await ev('[modal,lordPage,save.lords]'))
 async function reloadRun(mode){
  const before=await ev("JSON.stringify(snapshotBattle(activeRun()))")
  await reloadGame()
  if(mode==='pause'){
   await shot('resumeHome')
   const raw=await ev("localStorage.getItem(runKey)")
   await tap('news')
   if(raw!==await ev("localStorage.getItem(runKey)"))throw Error('bulletin changed run save')
   await selectIssue('crown');await tap('newsAction')
  }else await tap('survival')
  await ev("if(!activeRun()){restoreBattle(resumeSlot.rows,notify);throw Error(page+toast)}")
  const after=await ev("JSON.stringify(snapshotBattle(activeRun()))")
  if(before!==after){let i=0;while(before[i]===after[i])i++;console.log(before.slice(i-30,i+80),after.slice(i-30,i+80))}
  if(before!==after||!await ev("modal==="+JSON.stringify(mode)))throw Error("snapshot mismatch "+mode)
 }
 // Force a final change after the most recent periodic save and reload the actual file.
 await ev("match.energy+=7;match.lord.aim={cells:[{r:2,c:2}],t:1.87};match.lord.pulse=3.14;match.lord.stun=.42")
 await reloadRun('pause');await shot('resumePause')
 await click(747,742)
 if(!await ev("musicPercent()<40&&musicPercent()>10&&musicIndex===match.region&&save.lords===256"))throw Error('pause music or lord unlock')
 await tap('return');await tap('book');await tap('lordsMain')
 if(!await ev("lordPage===8&&save.lords===256"))throw Error('gallery reveal')
 await shot('seenLord');await tap('returnLaw');await tap('closeDraft');await tap('map');await tap('endless')
 if(!await ev("match.lord===match.mobs.find(m=>m.k===LORD)&&match.lord.pulse===3.14&&match.lord.aim.t===1.87&&modal==='pause'"))throw Error('map resume')
 await tap('resume');await tap('pause')
 if(!await ev("match.lord.pulse<3.14&&modal==='pause'"))throw Error('did not resume time')
 console.log('reloaded live lord and resumed from map')
 console.log('monarchs drawn',await ev(`(()=>{
  const g=match,e=g.lord
  for(let m of monarchs){
   e.lordId=m.id;e.r=m.id%5;e.x=849;e.pulse=3;e.bite=.68;g.refreshLaw()
   board(g);hud(g);openLords(g);lordPanel(g)
  }
  e.lordId=8;e.r=2;e.x=110;e.aim=null;e.stun=0;g.safe[2]=7;g.hp=3;g.shots=[]
  g.tick(1/60);modal='pause'
  if(g.hp!==2||g.result||g.lord||g.invader!==null)throw Error('nonfatal breach')
  return monarchs.length
 })()`))
 await reloadRun('pause')
 if(!await ev("match.hp===2&&!match.lord&&match.running"))throw Error('breach resume')
 await ev(`(()=>{
  const g=match
  g.running=false;g.wave=101;g.prepare()
  g.lordPlans=[2,8,11].map((lordId,i)=>({k:LORD,lordId,r:i*2,wave:102,at:5+3*i}))
  g.mobs=[];g.plants=[];g.shots=[];g.alerts=[];g.fx=[];g.launch()
  for(let r=0;r<5;r++)for(let c=0;c<4;c++)g.root([0,2,3,1][c],r,c)
  g.queue=g.lordPlans.slice();g.waveTime=5;g.tick(1/60);g.lord.x=972
  bannerT=0;shake=0;modal='pausedShot'
 })()`)
 await liveFrame('lordGroupIncoming')
 await ev("match.waveTime=11;match.tick(1/60);match.lords[1].x=1111;match.lords[2].x=1273;bannerT=0;shake=0")
 await liveFrame('lordGroup')
 if(!await ev("match.lords.length===3&&[2,8,11].every(id=>match.law(id)&&(save.lords&(1<<id)))"))throw Error('group discovery')
 await ev("modal=''");await tap('law2')
 if(!await ev("modal==='lords'&&lordPage===11"))throw Error('wrong law selected')
 await shot('thirdLord')
 await reloadRun('pause')
 if(!await ev("match.lords.length===3&&match.lords.every(e=>match.mobs.includes(e))"))throw Error('group reload')
 await ev("match.lords[0].x=110;match.tick(1/60);modal=''")
 await shot('lordOneHeart')
 if(!await ev("match.hp===1&&match.lords.length===2&&!match.law(2)&&match.law(8)&&match.law(11)&&!match.result"))throw Error('survivor laws')
 await ev("match.lords[0].x=110")
 await shot('lordDefeat')
 console.log('lord breach',await ev(`(()=>{if(modal!=='end'||match.invader!==8||match.hp!==0)throw Error('final heart still alive');return [modal,match.hp,match.invader]})()`))
 console.log('group OK three lords, individual law panels, discovery, reload and one heart per breach')
 if(!await ev("!resumeSlot&&!localStorage.getItem(runKey)&&save.lords&&save.best>=53"))throw Error('breach did not end save')
 await tap('quit');await tap('endless')
 await tap('clear');await tap('group0');await tap('pick7')
 await reloadRun('')
 if(!await ev("page==='draft'&&draft.length===1&&draft[0]===7"))throw Error('draft not restored')
 await ev('draft=focusPlans[30].slice()')
 await tap('deploy');await tap('skipEntry')
 await ev('match.root(0,1,1)')
 await reloadRun('')
 await ev("match.wave=39;match.prepare();match.launch();for(let i=0;i<193;i++)match.tick(1/60);modal='pause'")
 await reloadRun('pause')
 if(!await ev("match.alerts.length===3&&match.alerts.every(a=>a.owner.alert===a&&match.bosses.includes(a.owner))"))throw Error('alerts lost')
 await ev("match.mobs=[];match.alerts=[];match.bosses=[];match.queue=[];match.tick(1/60)")
 await reloadRun('between')
 await tap('saveExit');await tap('survival');await tap('redraft')
 await reloadRun('')
 if(!await ev("packing.run.between&&packing.run.wave===40&&packing.run.plants.length"))throw Error('round boundary lost')
 await tap('deploy');await tap('skipEntry');await tap('go')
 await ev("match.hp=1;match.spawn(0,4,110)")
 await wait(230)
 if(!await ev("modal==='end'&&!resumeSlot&&!localStorage.getItem(runKey)&&save.best>=53&&save.lords"))throw Error('normal loss did not end save')
 console.log('resume OK draft, prep, active, multiple alerts, round end, redraft, both defeat paths')
 await ev('book();taxonomy="family";browse(5);pinned=true;inspecting=48;exampleStart=t;exampleId=48');await wait(350);await shot('demo')
 await ev('openCollection(29,false,true)');await tap('deploy');await wait(730);await shot('entryBoss');await tap('skipEntry')
 await ev('match.rocks=[];match.gold=[];match.deck=[7,4,48,57,23,6,3];match.wave=4;match.queue=[{at:9999,k:0,r:1}];match.energy=5000;for(let r=0;r<5;r++){for(let c=0;c<2;c++)match.place(match.deck[r],r,c);let e=match.spawn(5,r,935+r*26);e.hp=e.max=9000};match.fx=[];for(let p of match.plants)match.fire(p);for(let o of match.shots)match.updateShot(o,.58);for(let f of match.fx)f.t=f.kind==="strike"?.081:.058;choose=-1;match.running=true;modal="pausedShot"')
 const direct=await ev('(()=>{const g=match;g.wave=6;g.running=true;g.mod="plain";for(let f of g.fx)f.t=f.kind==="strike"?.112:.065;board(g);hud(g);return canvas.toDataURL("image/jpeg",.92)})()')
 fs.writeFileSync('hits.jpg',Buffer.from(direct.split(',')[1],'base64'))
 const leaves=await ev(`(()=>{
  let g=match;g.deck=[0,2,40,42,46,38,1];g.mobs=[];g.plants=[];g.fx=[];g.shots=[];g.mod="plain";g.wave=3;g.energy=315
  for(let r=0;r<5;r++){
   g.root(g.deck[2+r],r,4);let p=g.plants.at(-1)
   if(r===3)p.shield=200
   let m=g.spawn(r===3?15:0,r,p.x+(r===3?476:74))
   if(r===3)g.enemyCast(m);else g.move(m,1/60)
   p.hit=.21
   g.root([2,0,2,0,0][r],r,1)
  }
  for(let f of g.fx)f.t=.13
  board(g);hud(g);return canvas.toDataURL("image/jpeg",.96)
 })()`)
 fs.writeFileSync('defense.jpg',Buffer.from(leaves.split(',')[1],'base64'))
 console.log('range overlays',await ev('(()=>{for(let k=0;k<allies.length;k++)if(!instant(k))for(let x of [0,3,7])rangePreview(k,x%5,x,match);return true})()'))
 await ev('book();taxonomy="family";browse(4);pinned=true;inspecting=40;exampleStart=t;exampleId=40')
 await tap('demo1');await tap('listen1')
 console.log('preview bite',await ev('exampleHurt'))
 await tap('demo2')
 console.log('preview shot',await ev('exampleHurt'))
 await tap('demo0')
 const snaps=[[40,'bite','iceBite'],[2,'','income'],[15,'','slam'],[38,'shot','shieldHit'],[77,'','healBook'],[1,'','spikes'],[46,'bite','paperHit'],[93,'','mineScene'],[0,'','basicShot'],[48,'','debtOnly'],[52,'','contract']]
 for(let [id,mode,file] of snaps){
  const demo=await ev('(()=>{const k='+id+';taxonomy="family";browse(family(k));inspecting=k;pinned=true;exampleId=k;exampleHurt="'+mode+'";exampleStart=t-2.25*'+(id===0?.31:.53)+';planning();return canvas.toDataURL("image/jpeg",.94)})()')
  fs.writeFileSync(file+'.jpg',Buffer.from(demo.split(',')[1],'base64'))
 }
 console.log('all defenders drawn',await ev('(()=>{let count=0;for(let k=0;k<allies.length;k++){if(instant(k))continue;for(let view of ["bite","shot"]){exampleHurt=view;exampleId=k;for(let z of [.29,.52,.58]){exampleStart=t-2.25*z;trans(()=>combatExample(k))}}count++}return count})()'))
 }
 if(process.argv.includes('--atlas')){
  const n=await ev('window.sheetData=('+fs.readFileSync('cast-preview.js','utf8')+').split(",")[1];sheetData.length')
  let sheet=''
  for(let i=0;i<n;i+=320000)sheet+=await ev('sheetData.slice('+i+','+(i+320000)+')')
  await ev('delete window.sheetData')
  fs.writeFileSync('万象图鉴.jpg',Buffer.from(sheet,'base64'))
 }
 // Existing unlock progress, both gates, the cutscene and touch play on narrow screens.
 await ev("save.hybrids=unions.map(u=>u.k);save.lords=2047;delete save.recognized;storeSave();book();browse(-2);pinned=true")
 await shot('sealed')
 if(await ev("recognized()||findCards('弑神者').length||hot.some(a=>a.id==='listen1')"))throw Error('sealed card leaked')
 await ev("save.lords=4095;save.hybrids.pop();checkRecognition()")
 if(await ev('!!recognition'))throw Error('missing union')
 await ev("save.hybrids=unions.map(u=>u.k);save.lords=2047;openCollection(30);deploy();skipEntry();match.launch();match.spawn(LORD,2,1310,false,{lordId:11})")
 await wait(250)
 const frozen=await ev('match.time')
 if(!await ev('!!recognition&&!hot.length&&!recognized()'))throw Error('missing interruption')
 await ev('recognition.start=t-3.3')
 await shot('recognition')
 if(!await ev('recognized()&&match.owned.includes(SLAYER)&&match.time==='+frozen))throw Error('time advanced')
 await tap('recognized')
 await ev("book();browse(-2);pinned=true")
 await shot('slayer')
 await tap('form1');await shot('tyrant')
 const beforeFilm=await ev('JSON.stringify([localStorage.getItem(runKey),save.lords,save.hybrids,save.best])')
 await tap('form2');await shot('stellar')
 await tap('filmOpen');await tap('filmPause')
 if(!await ev("page==='divineFilm'&&divineFilm.paused&&divineFilm.g.forming"))throw Error('starfall preview opening')
 await click(192+1216*.16,802);await shot('filmCollapse')
 await click(192+1216*.408,802);await shot('filmGravity')
 if(!await ev("divineFilm.g.vortex.pulses>0&&divineFilm.g.mobs.some(e=>e.infall)"))throw Error('starfall preview gravity')
 await tap('filmRelease');await tap('filmPause')
 await click(192+1216*.46,802);await shot('filmShards')
 if(!await ev("divineFilm.glass.shards.length>10&&divineFilm.g.release.fired&&glassFrame===null"))throw Error('preview shards')
 await click(192+1216*.544,802);await shot('filmExplosion')
 await click(192+1216*.9,802);await shot('filmRuins')
 if(!await ev('!divineFilm.g.release&&divineFilm.g.crater(2,3)&&!divineFilm.g.mobs.length'))throw Error('preview crater')
 await tap('filmReplay')
 if(!await ev('divineFilm.age<1&&!divineFilm.paused&&!divineFilm.g.terminus'))throw Error('preview replay')
 await tap('filmBack')
 if(!await ev("page==='draft'&&inspecting===SLAYER&&match===null")||beforeFilm!==await ev('JSON.stringify([localStorage.getItem(runKey),save.lords,save.hybrids,save.best])'))throw Error('preview touched progress')
 await tap('form3');await shot('unsealedBook')
 if(!await ev("divineView===3"))throw Error('final form codex')
 await reloadGame()
 if(!await ev('recognized()&&!recognition'))throw Error('repeat recognition')
 await cmd('Emulation.setTouchEmulationEnabled',{enabled:true,maxTouchPoints:5})
 async function resizePhone(width,height){
  await cmd('Emulation.setDeviceMetricsOverride',{width,height,deviceScaleFactor:1,mobile:true,screenOrientation:width>height?{type:'landscapePrimary',angle:90}:{type:'portraitPrimary',angle:0}})
  await wait(340)
  if(!await ev('(()=>{const r=canvas.getBoundingClientRect();return r.left>=-1&&r.top>=-1&&r.right<=innerWidth+1&&r.bottom<=innerHeight+1})()'))throw Error('clipping')
 }
 async function phoneShot(name){
  await wait(150)
  const snap=await cmd('Page.captureScreenshot',{format:'jpeg',quality:96})
  fs.writeFileSync(name+'.jpg',Buffer.from(snap.data,'base64'))
 }
 async function finger(id,to=null){
  await wait(114)
  const point=typeof id==='string'?await ev('(()=>{let a=hot.find(x=>x.id==='+JSON.stringify(id)+');return a&&[a.x+a.w/2,a.y+a.h/2]})()'):id
  if(!point)throw Error('touch target '+id+' missing '+await ev('hot.map(a=>a.id).join()'))
  await touch('touchStart',...point)
  if(to)await touch('touchMove',...to)
  await touch('touchEnd',...(to||point))
 }
 // A player who met both conditions in a previous release sees the same ceremony.
 await ev('delete save.recognized;storeSave()')
 await cmd('Page.reload',{})
 for(let i=0;i<60;i++){
  await wait(120)
  if(await ev("typeof recognition==='object'&&!!recognition"))break
 }
 if(!await ev('!!recognition'))throw Error('legacy unlock')
 await ev("recognition.start=t-3.5");await wait(200);await tap('recognized')
 // Check the actual pixels of all five light streams and the four anchor cells.
 const visual=await ev(`(()=>{
  const old=ctx,now=t,tmp=document.createElement('canvas')
  tmp.width=1600;tmp.height=900;ctx=tmp.getContext('2d',{willReadFrequently:true})
  let minWidth=100,changed=0,anchors=0
  try{
   const [x,y]=xy(2,3),p={x,y,form:'watch',hit:0}
   t=1.3;giantIris(p)
   for(const i of [-1,1])for(const j of [-1,1]){
    const rgba=ctx.getImageData(x+i*(j>0?179:164)-12,y-39+j*116-12,24,24).data
    if(rgba.filter((v,k)=>k%4===3&&v>200).length>400)anchors++
   }
   const sample=time=>{
    ctx.clearRect(0,0,1600,900);t=time;p.form='beam';giantIris(p,true)
    return ctx.getImageData(1180,238,170,575).data
   }
   const a=sample(2),b=sample(2.08)
   for(let r=0;r<5;r++){
    let thick=0
    for(let k=0;k<115;k++){
     const i=((115*r+k)*170+45)*4
     if(a[i]>175&&a[i+3]>185)thick++
    }
    minWidth=Math.min(minWidth,thick)
   }
   for(let j=0;j<a.length;j+=4)if(Math.abs(a[j+2]-b[j+2])>44)changed++
   for(const row of [1,3])for(const col of [1,6]){
    const [x,y]=xy(row,col)
    giantIris({x,y,form:'beam'},true)
   }
   return {minWidth,changed,anchors}
  }finally{ctx=old;t=now}
 })()`)
 if(visual.anchors!==4||visual.minWidth<25||visual.changed<1500)throw Error('incomplete VFX '+JSON.stringify(visual))
 console.log('iris OK four chains, five animated beams',visual)
 await resizePhone(390,844)
 await phoneShot('portrait')
 const rotate=await ev('(()=>{let a=document.getElementById("rotate").getBoundingClientRect();return {x:a.left+a.width/2,y:a.top+a.height/2}})()')
 await cmd('Input.dispatchTouchEvent',{type:'touchStart',touchPoints:[rotate]})
 await cmd('Input.dispatchTouchEvent',{type:'touchEnd',touchPoints:[]})
 await wait(275)
 if(!await ev('turned'))throw Error('portrait switch')
 await finger('book');await finger('group-2');await finger('pick117')
 await phoneShot('rotated')
 if(!await ev('inspecting===SLAYER'))throw Error('rotated input')
 await resizePhone(667,375);await phoneShot('mobileBook')
 await finger('form2');await finger('filmOpen');await finger('filmRelease')
 await finger('filmPause');await finger([855,802]);await phoneShot('mobileExplosion')
 if(!await ev("divineFilm.paused&&divineFilm.g.release.fired"))throw Error('mobile preview seek')
 await finger('filmBack');await finger('form0')
 console.log('codex OK starfall, release, shards, crater, independent save, replay, mobile seek')
 await finger('pick109',[161,338])
 if(!await ev('searchPage===1'))throw Error('swipe')
 await resizePhone(844,390)
 await ev('openCollection(1)')
 await finger('group-2');await finger('pick117');await finger('slot1')
 await phoneShot('mobileDeck')
 if(!await ev("draft[1]===SLAYER"))throw Error('select failed')
 await finger('deploy');await finger('skipEntry')
 await ev("match.energy=5000;match.rocks=[]")
 await finger('card1');await finger([254,303])
 if(!await ev("!match.divine&&match.energy===5000"))throw Error('invalid footprint charged')
 await finger('card1',[545,507])
 if(!await ev("match.divine?.c===2&&match.divine.r===2"))throw Error('drag failed')
 await shot('chains');await finger([398,394])
 if(!await ev("match.energy===0&&focus===match.divine&&!hot.some(a=>a.id==='upgrade')"))throw Error('giant panel')
 await finger('holdFire');await phoneShot('holdFire')
 if(!await ev('match.divine.hold'))throw Error('hold toggle')
 await finger('close')
 await ev("for(let r=0;r<5;r++){match.root([0,14,3,10,16][r],r,0);if(r===0||r===4)match.root([4,7,1,21,22][r],r,1)};match.launch();match.queue=[{k:2,r:2,at:500}];[0,1,3,2,4,5,7].forEach((k,i)=>match.spawn(k,i%5,1000+(i*127)%367));bannerT=0;choose=-1")
 await wait(550);await shot('deathRay');await phoneShot('mobileView')
 await ev("match.hurt(match.divine,45,match.mobs[0])");await shot('wrath')
 await ev(`(()=>{
  const g=match
  if(g.divine?.form!=='wrath'||CHAIN_HP!==10000)throw Error('wrath or chain capacity')
  for(let r=0;r<5;r++)if(g.spawn([6,11,7,27,15][r],r).hp>0)throw Error('late arrival survived')
  if(bannerT>0&&banner.includes('来袭'))throw Error('stale boss alert')
 })()`)
 await shot('wrathReinforcements')
 console.log('wrath OK late arrivals and 10000 HP per chain')
 await ev("match.changeForm(match.divine,'sleep');for(let r=0;r<5;r++)match.spawn([6,11,27,15,4][r],r,1110+r*65);match.hurt(match.divine,1e7,match.mobs.at(-1))")
 await shot('chainReel')
 if(!await ev("match.forming&&!match.vortex.age"))throw Error('missing collapse')
 await wait(510);await shot('eyeStrain')
 await wait(410);await shot('folding')
 for(let j=0;j<90&&await ev('match.forming');j++)await wait(85)
 await wait(420);await shot('blackHole')
 if(!await ev('match.vortex?.age>0&&match.mobs.some(e=>e.infall)'))throw Error('missing spiral')
 const starfall=await ev(`(()=>{
  const g=new Battle(30,()=>{},false,[0,SLAYER,1,2,4,5,8],[SLAYER],()=>.2,()=>.2)
  g.rocks=[];g.energy=5000;g.launch();g.queue=[{at:800,k:2,r:1}];g.place(SLAYER,2,3)
  g.wave=102;g.changeForm(g.divine,'sleep')
  const l=g.spawn(LORD,3,1330,false,{lordId:11})
  const tick=n=>{for(let i=0;i<n;i++)g.tick(1/60)}
  g.hurt(g.divine,1e7,null,true)
  tick(144);if(g.forming||g.time||l.hp!==l.max)throw Error('intro clock')
  for(let i=0;i<64;i++)g.spawn(i%foes.length,i%5,750+i*11)
  tick(88);drawStage(g)
  const {x,y}=g.vortex
  const pixels=ctx.getImageData(x-160,y-160,320,320).data
  let red=0,dark=0
  for(let i=0;i<pixels.length;i+=4){
   if(pixels[i]>180&&pixels[i+1]<110&&pixels[i+2]<90)red++
   if(pixels[i]<20&&pixels[i+1]<18&&pixels[i+2]<25)dark++
  }
  if(red<6000||dark<5000)throw Error('missing red horizon '+[red,dark])
  tick(211);g.spawn(6,4);tick(1);drawStage(g)
  if(g.vortex||g.mobs.length!==1||abs(l.hp/l.max-.2)>1e-6||abs(l.x-1330+l.v*.05)>1e-6)throw Error('drain or slow')
  tick(90);drawStage(g)
  if(abs(gravitySpeed(l)-.505)>1e-6)throw Error('acceleration')
  tick(90);if(l.recovery)throw Error('recovery')
  return {red,dark,kills:g.kills}
 })()`)
 console.log('starfall OK 2.4s intro, 5s gravity, 80% drain, 1% speed, 3s recovery',starfall)
 console.log('divinity OK sealed / recognition / three forms, mobile portrait rotation + 667x375 & 844x390 swipe, draft and drag')
 await ev("openCollection(30);draft=[0,SLAYER,7,4,14,3,6];deploy();skipEntry();match.rocks=[];match.energy=12500;match.place(SLAYER,2,3);match.place(0,1,0);choose=-1")
 await finger([692,525]);await finger('lure');await phoneShot('termControls');await finger('dismissUnit')
 if(!await ev('match.divine.lure'))throw Error('lure button')
 await ev(`(()=>{
  const g=match;g.launch();g.queue=[{k:2,r:2,at:100}]
  for(let i=0;i<5;i++)g.spawn([0,1,11,27,29][i],i,1100+31*i)
  const l=g.spawn(LORD,2,1260,false,{lordId:1})
  for(let j=0;j<3;j++)g.hurt(g.divine,CHAIN_HP,l)
  g.hurt(g.divine,CHAIN_HP*.45,l)
 })()`)
 await shot('lastLink')
 await ev("match.hurt(match.divine,CHAIN_HP,match.lord);checkpoint()")
 if(!await ev('!!match.release'))throw Error('release missing')
 await wait(820);await shot('tentacles')
 await wait(1110);await shot('expansion')
 await wait(1360);await shot('shatter')
 await wait(550);await shot('blast')
 await wait(2400);await shot('terminus');await phoneShot('endMobile')
 if(!await ev("match.terminus&&match.crater(3,4)&&!match.lord&&!match.plants.length&&!match.mobs.length&&musicIndex===5&&!audio.error"))throw Error('end map')
 await ev("checkpoint()");await reloadGame();await ev("continueRun()")
 if(!await ev("match.terminus&&match.crater(2,3)&&modal==='pause'"))throw Error('end save')
 await ev("dismiss();match.cd[SLAYER]=0;match.energy=6000;bannerT=0")
 await finger('card1')
 if(!await ev("choose===-1&&toast.includes('弑神者暂时无法种植')"))throw Error('no seal message')
 await finger('card1',[1130,540]);await phoneShot('endSealed')
 await cmd('Input.dispatchKeyEvent',{type:'keyDown',key:'2',code:'Digit2'})
 await cmd('Input.dispatchKeyEvent',{type:'keyUp',key:'2',code:'Digit2'})
 if(!await ev("choose===-1&&!match.divine&&!match.cd[SLAYER]&&match.energy>=6000"))throw Error('seal bypass')
 await ev("match.spawn(7,2,1440);match.spawn(11,1,1220);match.place(7,3,0)")
 await shot('endPlay')
 await ev("match.spawn(LORD,3,1300,false,{lordId:8})") // blocked by the per-round limit
 if(await ev('!!match.lord'))throw Error('duplicate lord after detonation')
 await ev("match.wave=6;match.spawn(LORD,1,1300,false,{lordId:8});bannerT=0")
 await shot('endLord')
 if(!await ev("match.lord&&match.attackTempo===.3&&lordState(match.lord,match).includes(ceil(match.lord.pulse/.3)+'s')"))throw Error('end map cooldown')
 console.log('terminus OK release, lord erased, ruins, sixth score and reload')
 await ev("match.lords=[];match.mobs=[];match.alerts=[];match.bosses=[];match.wave=match.terminus.until-1;match.prepare();match.startWave();match.queue=[{at:100,k:1,r:2}];bannerT=0")
 await finger('card1',[692,540])
 if(!await ev("!match.terminus&&match.divine?.c===3&&match.divine.r===2&&match.energy<1500"))throw Error('Slayer still locked after expiry')
 console.log('Slayer seal OK after reload, tap, drag, keyboard and replant after expiry')
 // The real deploy and launch controls accept an empty lawn and a support-only deck.
 await ev("openCollection(7,false,true);draft=[1,2,38,41,43,44,45]")
 await finger('deploy');await finger('skipEntry');await finger('go')
 if(!await ev("match.running&&!match.plants.length&&!match.deck.some(canOpen)"))throw Error('empty lawn launch')
 await ev("match.queue=[{k:0,r:1,at:500}];match.mobs=[];bannerT=0")
 await finger('card1');await finger([1130,542])
 if(!await ev("match.plantAt(2,6)?.k===2"))throw Error('fog placement')
 // Keep the same positions while inspecting each phase on a phone.
 await ev("match.tick=()=>{};match.time=3;for(let r=0;r<5;r++)match.spawn([3,1,11,4,5][r],r,xy(r,[5,7,5,6,7][r])[0])")
 await phoneShot('fogMobile');await shot('fogColumns')
 for(const [seconds,name] of [[6,'fogLifting'],[8,'fogClear'],[11.25,'fogReturning']]){
  await ev("match.time="+seconds);await phoneShot(name)
 }
 const fogCheck=await ev(`(()=>{
  const prev=ctx,now=t,im=document.createElement('canvas')
  im.width=1600;im.height=900;ctx=im.getContext('2d',{willReadFrequently:true})
  let count=0
  try{
   for(const seconds of [0,2.4,7.1]){
    t=seconds;ctx.clearRect(0,0,1600,900);drawFog()
    const alpha=ctx.getImageData(911,258,689,574).data
    for(let i=3;i<alpha.length;i+=4)if(alpha[i]!==255)throw Error('fog leak '+alpha[i])
   }
   // Sample the rendered opacity on the road through two complete cycles.
   const timing=new Battle(7,()=>{})
   for(const base of [0,12]){
    const sample=s=>{
     timing.time=base+s;ctx.clearRect(0,0,1600,900);drawFog(0,fogDensity(timing))
     return ctx.getImageData(1460,540,1,1).data[3]
    }
    if([0,2,5,12].some(s=>sample(s)!==255)||[7,8.5,10].some(s=>sample(s)!==0))throw Error('fog duration')
    for(let i=1;i<=20;i++){
     const a=sample(5+i/10),b=sample(12-i/10)
     if(a!==b||a>=sample(5+(i-1)/10))throw Error('fog transition '+i)
    }
   }
   for(const n of [7,13,26])for(const elite of [false,true]){
    const g=new Battle(n,()=>{},elite)
    g.launch();g.queue=[{k:1,r:2,at:500}]
    const pixels=()=>{ctx.clearRect(0,0,1600,900);board(g);return ctx.getImageData(712,190,888,671).data}
    ctx.clearRect(0,0,1600,900);drawFog()
    const mist=ctx.getImageData(911,256,438,575).data
    const grid=()=>ctx.getImageData(911,256,438,575).data
    // Compare the bare lawn before adding animated actors.
    g.time=8;pixels()
    const lawn=grid()
    g.mod='plain';pixels()
    if(grid().some((v,i)=>v!==lawn[i]))throw Error('residual fog during clear phase')
    g.mod='fog';g.time=0
    const clear=pixels()
    g.root(2,2,6)
    for(let r=0;r<5;r++)for(const x of [911,984,1130,1276,1556]){
     const e=g.spawn([3,1,11,4,5][r],r,x);e.hp*=.5;e.elite=true;e.slow=2
    }
    if(pixels().some((v,i)=>v!==clear[i]))throw Error('visible under fog '+n)
    if(grid().some((v,i)=>v!==mist[i]))throw Error('grid or units over fog')
    count+=g.mobs.length
    g.time=8;pixels()
    const open=grid()
    if(!open.some((v,i)=>v!==lawn[i])||!open.some((v,i)=>v!==mist[i]))throw Error('units still concealed')
    g.time=12;pixels()
    if(grid().some((v,i)=>v!==mist[i]))throw Error('fog did not return')
    g.mobs[0].x=xy(0,4)[0]
    if(!pixels().some((v,i)=>v!==clear[i]))throw Error('enemy not revealed '+n)
   }
  }finally{ctx=prev;t=now}
  return count
 })()`)
 if(fogCheck!==150)throw Error('fog cases')
 console.log('fog cycle OK 5s opaque, 2s lifting, 3s clear, 2s returning, hidden grid and plants')
 await ev("openCollection(0,false,true);draft=[110,1,2,38,41,43,44];deploy();skipEntry();match.place(2,1,0);launch()")
 if(!await ev("match.running&&match.plants.length===1&&match.plants[0].k===2"))throw Error('support-only deployment')
 console.log('fog OK 150 hidden enemies, three opaque columns, empty launch, support deck and late placement')
 console.log('exceptions',errors.length)
 if(errors.length)throw Error('Browser exceptions')
 await cmd('Browser.close');ws.close()
}
run().catch(e=>{console.error(e);chrome.kill();process.exitCode=1})

