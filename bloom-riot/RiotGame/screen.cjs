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
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return [r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  for(let type of ['mouseMoved','mousePressed','mouseReleased'])await cmd('Input.dispatchMouseEvent',{type,x:a,y:b,button:'left',clickCount:1})
  await wait(93)
 }
 async function touch(type,x,y){
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return [r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  await cmd('Input.dispatchTouchEvent',{type,touchPoints:type==='touchEnd'?[]:[{x:a,y:b,id:1}]})
  await wait(100)
 }
 await cmd('Runtime.enable')
 await cmd('Page.navigate',{url:pathToFileURL(path.resolve('../怒放前线.html')).href})
 for(let i=0;i<60;i++){await wait(125);if(await ev('document.getElementById("loading")===null && document.getElementById("game")!==null'))break}
 await wait(641)
 await ev("localStorage.removeItem(saveKey);localStorage.removeItem(runKey);readRun();save={stars:Array(30).fill(0),best:0,sound:true,crowns:Array(30).fill(0)};home()")
 async function tap(id){
   await wait(114)
   let r=await ev('hot.find(x=>x.id==='+JSON.stringify(id)+')')
   if(!r)throw Error('No button '+id+' '+await ev('hot.map(a=>a.id).join()'))
   await click(r.x+r.w/2,r.y+r.h/2)
 }
 await ev("localStorage.setItem(bulletinKey,'older');readBulletin='older'")
 await shot('newsHome')
 await tap('news');await shot('newsLatest')
 if(!await ev("page==='news'&&bulletinIndex===0&&localStorage.getItem(bulletinKey)===bulletins[0].id"))throw Error('latest bulletin')
 await tap('nextNews');await tap('nextNews');await shot('newsWaves')
 await tap('issue3');await shot('newsFusions')
 await tap('newsAction')
 if(!await ev("page==='draft'&&!packing&&picking===-2"))throw Error('union shortcut')
 await tap('closeDraft');await tap('news');await tap('newsAction')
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
 console.log('paint',await ev('(()=>{for(let k=0;k<117;k++){flight(k,850,418,0,t);trans(()=>impactArt({x:800,y:400,k,id:k,kind:"strike"},.3));exampleId=k;for(let z of [.21,.48,.67]){exampleStart=t-2.25*z;ctx.save();combatExample(k);ctx.restore()}}return signatures.length})()'))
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
  g.running=false;g.wave=52;g.prepare();g.lordPlan={k:LORD,lordId:8,wave:53,r:2,at:6}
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
 async function reloadGame(){
  await cmd('Page.reload',{})
  await wait(360)
  for(let i=0;i<90;i++){
   if(await ev("typeof inCanvas==='boolean'&&inCanvas&&page==='home'&&hot.some(a=>a.id==='news')"))return
   await wait(100)
  }
  throw Error('reload timed out')
 }
 async function reloadRun(mode){
  const before=await ev("JSON.stringify(snapshotBattle(activeRun()))")
  await reloadGame()
  if(mode==='pause'){
   await shot('resumeHome')
   const raw=await ev("localStorage.getItem(runKey)")
   await tap('news')
   if(raw!==await ev("localStorage.getItem(runKey)"))throw Error('bulletin changed run save')
   await tap('newsAction')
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
  e.lordId=8;e.r=2;e.x=110;e.aim=null;g.safe[2]=7;g.hp=3;modal='';g.shots=[]
  return monarchs.length
 })()`))
 await shot('lordDefeat')
 console.log('lord breach',await ev(`(()=>{if(modal!=='end'||match.invader!==8||match.hp!==3)throw Error('lord did not end the run');return [modal,match.hp,match.invader]})()`))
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
 console.log('range overlays',await ev('(()=>{for(let k=0;k<117;k++)if(!instant(k))for(let x of [0,3,7])rangePreview(k,x%5,x,match);return true})()'))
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
 console.log('all defenders drawn',await ev('(()=>{let count=0;for(let k=0;k<117;k++){if(instant(k))continue;for(let view of ["bite","shot"]){exampleHurt=view;exampleId=k;for(let z of [.29,.52,.58]){exampleStart=t-2.25*z;trans(()=>combatExample(k))}}count++}return count})()'))
 console.log('exceptions',errors.length)
 await cmd('Browser.close');ws.close()
}
run().catch(e=>{console.error(e);chrome.kill();process.exitCode=1})

