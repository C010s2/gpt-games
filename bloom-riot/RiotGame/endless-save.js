// A game contains shared objects and cycles (boss <-> alert, linked targets, shots).
// Each object has one row. A one-element array INSIDE a row points to another row.
// Static rules, callbacks, the Wasm binding and purely cosmetic particles are recreated.
const runKey='riot.endless.v1'
function snapshotBattle(g){
 const {def,contacts,notice,rand,geoRand,lordRand,fx,...state}=g
 const seen=new Map(),objects=[],rows=[]
 function ref(value){
  if(!value||typeof value!=='object')return value
  if(!seen.has(value)){seen.set(value,objects.length);objects.push(value)}
  return [seen.get(value)]
 }
 ref(state)
 for(const o of objects){
  if(o instanceof Map)rows.push({marks:[...o]})
  else if(Array.isArray(o))rows.push(o.map(ref))
  else{
   const row={}
   for(const k of Object.keys(o))row[k]=ref(o[k])
   rows.push(row)
  }
 }
 return rows
}
function restoreBattle(rows,notify,geoRand,lordRand){
 const refs=rows.map(row=>Array.isArray(row)?[]:Array.isArray(row.marks)?new Map(row.marks):{})
 for(let i=0;i<rows.length;i++){
  const o=refs[i]
  if(o instanceof Map)continue
  for(const k of Object.keys(rows[i])){
   if(k==='__proto__'||k==='constructor'||k==='prototype')throw Error('Invalid save key')
   const v=rows[i][k]
   if(Array.isArray(v)&&(!Number.isInteger(v[0])||!refs[v[0]]))throw Error('Missing battle object')
   o[k]=Array.isArray(v)?refs[v[0]]:v
  }
 }
 const state=refs[0]
 // Older builds saved a single scheduled and a single live sovereign. Keep
 // their references to the spawn queue and mob list, even mid-attack.
 if(!Object.hasOwn(state,'lordPlans')){
  state.lordPlans=state.lordPlan?[state.lordPlan]:[]
  state.lords=state.lord?[state.lord]:[]
  const id=state.lord?.lordId??state.lastLordId??state.lordPlan?.lordId
  state.roundLords=state.lastLordRound===roundOf(state.roundStart)&&id!=null?[id]:[]
  delete state.lord;delete state.lordPlan
 }
 if(state.n!==30||state.result||state.hp<=0||state.practice||state.sim||
    !Number.isInteger(state.wave)||state.wave<0||!habitats[state.region]||
    state.roundPlan.length!==ROUND_SIZE||!state.deck.every(k=>allies[k])||
    !state.mobs.every(e=>e.mark instanceof Map&&(foes[e.k]||e.k===LORD&&monarchs[e.lordId]))||
    !state.plants.every(p=>allies[p.k])||!Array.isArray(state.roundLords)||
    !state.lords.every(e=>e.k===LORD&&state.mobs.includes(e))||
    !state.lordPlans.every(p=>p.k===LORD&&monarchs[p.lordId])||
    !state.alerts.every(a=>a.owner.alert===a))throw Error('Invalid endless save')
 const g=new Battle(30,notify,false,state.deck,state.owned,geoRand,lordRand)
 for(const k of Object.keys(state)){
  if(!Object.hasOwn(g,k)&&!['practice','firing','lastRegion'].includes(k))throw Error('Unknown battle field '+k)
  if(['contacts','notice','rand','geoRand','lordRand','def','fx'].includes(k))throw Error('Invalid runtime field')
  g[k]=state[k]
 }
 // Older runs had one guaranteed plan every round. Keep fights already in
 // progress, but apply the new odds once to any encounter that is still pending.
 if(!Object.hasOwn(state,'lastLordId')){
  const plan=g.lordPlans[0]
  const round=roundOf(g.roundStart)
  if(g.lastLordRound===round)g.lastLordId=g.lord?.lordId??plan?.lordId??null
  else if(plan&&!rollEncounter(g,round)){
   g.lordBag.push(plan.lordId)
   g.lordPlans=[]
   g.queue=g.queue.filter(entry=>entry.k!==LORD)
  }
 }
 while(g.cd.length<allies.length)g.cd.push(0)
 if(g.divine){
  // Saves from the original four-chain release used 400 HP and no maximum.
  const p=g.divine,previous=p.chainMax??400
  if(!p.chains)p.chains=Array(4).fill(CHAIN_HP)
  else if(previous!==CHAIN_HP)p.chains=p.chains.map(hp=>hp*(CHAIN_HP/previous))
  p.chainMax=CHAIN_HP
 }
 for(const e of g.lords)if(!e.wounds){
  empowerLord(e,g.wave)
  if(e.lordId===0)for(const p of g.plants)if(p.fate)p.fate=p.fate>1?2:.2
  g.refreshLaw()
 }
 // Legacy black holes moved lords and queued a one-off 18% sentence.
 // Continue from the saved clock without replaying prior pulses.
 if(g.vortex&&g.vortex.pulses==null){
  g.vortex.pulses=Math.floor(g.vortex.age/STARFALL_STEP)
  for(const e of g.mobs){
   if(e.k===LORD){
    e.infall=null
    if(e.sentence<=e.max*.18&&e.crush<=2){e.sentence=0;e.crush=0}
   }else g.capture(e)
  }
 }
 // A save from the single-hit version may still contain late arrivals.
 // Existing lord installments must retain their remaining damage and timer.
 if(g.divine?.form==='wrath')for(const e of g.mobs)if(!e.sentence)g.wrathHit(e)
 return g
}
let resumeSlot=null,runStored=true,nextWrite=0,lastWritten=null
function activeRun(){
 const g=page==='draft'?packing?.run:page==='battle'?match:null
 return g?.n===30&&!g.practice&&!g.result?g:null
}
function readRun(){
 try{
  lastWritten=localStorage.getItem(runKey)
  resumeSlot=lastWritten?JSON.parse(lastWritten):null
 }catch(err){runStored=false}
}
function writeRun(){
 try{
  // A newer tab may have continued or finished this same run.
  if(localStorage.getItem(runKey)!==lastWritten){
   readRun()
   if(activeRun()){page='home';match=null;modal='';hint('其他页面已更新无尽进度，请从首页继续')}
   return false
  }
  const next=resumeSlot?JSON.stringify(resumeSlot):null
  if(next!==lastWritten){
   if(next)localStorage.setItem(runKey,next)
   else localStorage.removeItem(runKey)
   lastWritten=next
  }
  runStored=true
 }catch(err){
  if(runStored)hint('浏览器未能保存无尽进度，请勿关闭页面')
  runStored=false
 }
 return runStored
}
function checkpoint(){
 const g=activeRun()
 if(!g)return
 const phase=page==='draft'?'draft':modal==='between'?'between':g.running?'fight':'prep'
 resumeSlot={version:1,phase,wave:g.wave+(g.running?0:1),speed,deck:phase==='draft'?draft.slice():null,rows:snapshotBattle(g)}
 nextWrite=t+2
 writeRun()
}
function endRun(){
 resumeSlot=null;writeRun()
}
function continueRun(){
 const snap=resumeSlot
 if(!snap)return false
 try{
  if(snap.version!==1)throw Error('Unknown save version')
  const migrated=!Object.hasOwn(snap.rows[0],'lordPlans')
  const g=restoreBattle(snap.rows,notify)
  g.owned=[...new Set([...g.owned,...ownedList()])]
  shake=carry=0;drag=pausedAuto=false
  speed=[1,2,3].includes(snap.speed)?snap.speed:1
  if(snap.phase==='draft')openCollection(30,false,false,snap.deck,g)
  else{
   prepFromEndless(g)
   warmScore(g,packing.enemies);preloadActors(g,packing.enemies)
   if(snap.phase==='between')modal='between'
   else if(g.running)modal='pause'
  }
  if(migrated)checkpoint()
  nextWrite=t+2
 }catch(err){
  hint('无尽存档无法读取，已保留原存档')
 }
 return true
}
if(typeof window!=='undefined'){
 readRun()
 window.addEventListener('pagehide',checkpoint)
 window.addEventListener('pageshow',e=>{if(e.persisted&&!activeRun())readRun()})
 window.addEventListener('storage',e=>{
  if(e.key!==runKey||e.newValue===lastWritten)return
  if(activeRun()){
   page='home';match=null;modal=''
   hint('其他页面已更新无尽进度，请从首页继续')
  }
  readRun()
 })
}
