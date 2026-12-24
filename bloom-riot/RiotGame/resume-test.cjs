// Exercise the same script order and Wasm contacts as the offline HTML.
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict')
const source=fs.readFileSync('battle.js','utf8').replace('/*contact-binary*/',[...fs.readFileSync('contact.wasm')].join(','))
const api=vm.runInNewContext(source+'\n'+fs.readFileSync('endless-save.js','utf8')+
 '\n;({Battle,LORD,monarchs,snapshotBattle,restoreBattle})')
const {Battle,LORD,monarchs,snapshotBattle,restoreBattle}=api
const fixed=()=>.37
const start=wave=>{
 const g=new Battle(30,()=>{},false,undefined,[],fixed,fixed)
 g.wave=wave-1;g.prepare()
 return g
}
const encode=g=>JSON.stringify(snapshotBattle(g))
function roundTrip(g){
 const saved=encode(g)
 const resumed=restoreBattle(JSON.parse(saved),()=>{},fixed,fixed)
 assert.equal(encode(resumed),saved)
 assert.equal(typeof resumed.contacts,'function')
 assert.equal(typeof resumed.rand,'function')
 assert.equal(typeof resumed.notice,'function')
 assert(!resumed.fx.length)
 return resumed
}
function compare(g,h,frames){
 for(let j=0;j<frames;j++){
  g.tick(1/60);h.tick(1/60)
  if(j%60===0||j===frames-1)assert(encode(g)===encode(h),'diverged after '+j+' frames')
 }
}
{
 const g=start(1)
 roundTrip(g);g.root(0,2,1);g.upgrade(g.plants[0]);roundTrip(g)
 g.launch();g.queue=[];g.tick(1.45)
 const h=roundTrip(g);compare(g,h,18)
 assert.equal(h.wave,2)
}
{
 const g=start(5)
 g.root(0,2,0);g.launch();g.queue=[];g.tick(1/60)
 const h=roundTrip(g)
 assert(h.between&&!h.running&&!g.lordPlans.length&&!h.lordPlans.length)
 g.launch();h.launch();compare(g,h,70)
}
// Reload a hit and a miss with a different RNG. Neither may be rerolled.
for(const wave of [26,31,36,41,46,51]){
 const g=start(wave),saved=encode(g)
 const h=restoreBattle(JSON.parse(saved),()=>{},fixed,()=>{throw Error('rerolled on resume')})
 assert.equal(!!h.lordPlans.length,wave>=31)
 h.prepare();h.launch()
 assert.equal(h.lordPlans[0]?.wave,g.lordPlans[0]?.wave)
}
for(const [wave,expect] of [[23,false],[28,false],[33,true],[48,true]]){
 const g=start(wave)
 const plan={k:LORD,lordId:5,r:2,at:5,wave}
 g.lordPlans=[plan];g.lordBag=[8,2,6]
 g.launch();g.queue=[plan,{k:0,r:0,at:99}]
 delete g.lastLordId
 const h=restoreBattle(JSON.parse(encode(g)),()=>{},fixed,fixed)
 assert.equal(!!h.omen,expect);assert.equal(h.queue.length,expect?2:1)
 assert.equal(h.lordBag.includes(5),!expect)
 const u=roundTrip(h)
 u.waveTime=4.95;u.tick(.1)
 assert.equal(!!u.lord,expect)
}
for(const m of monarchs){
 const g=start(48)
 g.lordPlans=[{k:LORD,lordId:m.id,r:2,at:5,wave:48}]
 for(const k of [0,36,52,23,2,1])g.root(k,2,g.plants.length)
 g.launch();g.queue=[g.omen];g.waveTime=4.95
 const pending=roundTrip(g)
 assert.equal(pending.omen,pending.queue[0])
 compare(g,pending,6)
 const e=g.lord,z=g.spawn(0,2,1565)
 for(const p of g.plants)g.fire(p)
 e.aim={cells:[{r:2,c:5}],t:1.11};e.slam=0
 g.hit(e,21,7)
 const h=roundTrip(g),boss=h.lord
 assert.equal(boss,h.mobs[0]);assert.equal(boss.lordId,m.id)
 assert.equal(boss.mark.get(7),g.time)
 assert.equal(h.shots[0].source,h.plants[0]);assert.equal(h.shots[0].e,boss)
 assert.equal(h.events[0].e,boss)
 assert.equal(h.events[0].source,h.plants[1])
 assert.equal(boss.partner,h.mobs.at(-1));assert.equal(boss.partner.partner,boss)
 assert.equal(h.mobs.at(-1).hp,z.hp)
 compare(g,h,490)
}
{
 const g=start(50)
 g.launch()
 for(let r=0;r<5;r++)for(let c=0;c<8;c++)g.root(c===7?1:0,r,c)
 for(const a of g.queue)g.spawn(a.k,a.r,1440,false,a)
 g.queue=[]
 for(const e of [...g.mobs])if(e.k===7)g.bossTurn(e)
 for(const p of g.plants)g.fire(p)
 const h=roundTrip(g)
 assert.equal(h.bosses.length,3);assert(h.alerts.length>=3)
 for(const a of h.alerts)assert(a.owner.alert===a&&h.mobs.includes(a.owner))
 assert(encode(h).length<256000)
 compare(g,h,167)
}
{
 const g=start(3);g.launch();g.queue=[]
 const e=g.spawn(LORD,1,1100,false,{lordId:8})
 for(let k=0;k<8;k++)g.hit(e,1e10,k)
 const h=roundTrip(g),hp=h.lord.hp
 h.hit(h.lord,1e10,5)
 assert.equal(h.lord.hp,hp)
 // A pre-armor save had one target, a single shifted column and lower maximum HP.
 const old=h.lord
 for(const key of ['wounds','taken','columns','strength','brace','resolve','cappedAt'])delete old[key]
 old.max=3200;old.hp=1600;old.anchor=3200;old.column=3
 old.aim={r:1,c:3,t:1.65}
 const migrated=restoreBattle(JSON.parse(encode(h)),()=>{},fixed,fixed)
 const live=migrated.lord
 assert(live.max>78000&&Math.abs(live.hp/live.max-.5)<1e-10&&live.columns[0]===3)
 assert(live.aim.cells[0].c===3&&live.aim.t===1.65&&live.wounds.length===0)
 compare(migrated,roundTrip(migrated),150)
}
{
 const g=start(102)
 g.lordPlans=[0,7,8].map((lordId,i)=>({k:LORD,lordId,r:2*i,wave:102,at:5+3*i}))
 g.launch();g.queue=g.lordPlans.slice()
 g.waveTime=5;g.tick(.01)
 const single=roundTrip(g)
 assert(single.law(0)&&single.omen===single.queue[0])
 single.waveTime=8;single.tick(.01)
 const pair=roundTrip(single)
 assert(pair.law(0)&&pair.law(7)&&pair.omen===pair.queue[0])
 pair.lordBreach(pair.lord);pair.tick(.01)
 const after=roundTrip(pair)
 assert(!after.law(0)&&after.law(7)&&after.hp===2&&after.omen===after.queue[0])
 after.waveTime=11;after.tick(.01)
 assert(after.law(7)&&after.law(8)&&!after.omen)
 assert(!after.spawn(LORD,0,1520,false,{lordId:0}))
 compare(after,roundTrip(after),120)
}
{
 // Single-lord saves had direct references instead of lists.
 const g=start(48)
 g.lordPlans=[{k:LORD,lordId:8,r:2,at:5,wave:48}];g.launch();g.queue=[g.omen]
 for(const live of [false,true]){
  if(live){g.waveTime=5;g.tick(.01)}
  const rows=JSON.parse(encode(g)),root=rows[0]
  root.lord=live?rows[root.lords[0]][0]:null
  root.lordPlan=rows[root.lordPlans[0]][0]
  for(const k of ['lordPlans','lords','roundLords','invaderRow'])delete root[k]
  const h=restoreBattle(rows,()=>{},fixed,fixed)
  if(live)assert(h.lord===h.mobs[0]&&h.law(8)&&!h.omen)
  else assert(!h.lord&&h.omen===h.queue[0])
  compare(h,roundTrip(h),60)
 }
}
const note='OK resume: group arrivals, heart loss, single-lord migration, preparation, wave gap, intermission, 12 omens, stable odds and old queue migration, active laws, links, shots, delayed hits, simultaneous alerts, rolling damage cap, legacy migration, deterministic continuation'
console.log(note);fs.writeFileSync('resume.log',note+'\n')
