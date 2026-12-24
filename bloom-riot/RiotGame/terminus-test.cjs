const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict')
const {Battle,LORD,S,snapshotBattle,restoreBattle,CHAIN_HP,RELEASE_TIME,monarchs,foes,enemyBite}=vm.runInNewContext(
 fs.readFileSync('battle.js','utf8').replace('/*contact-binary*/',[...fs.readFileSync('contact.wasm')].join(','))+
 '\n'+fs.readFileSync('endless-save.js','utf8')+
 '\n;({Battle,LORD,S:SLAYER,snapshotBattle,restoreBattle,CHAIN_HP,RELEASE_TIME,monarchs,foes,enemyBite})')
const fixed=()=>.27
const near=(a,b)=>assert(Math.abs(a-b)<1e-6,a+' != '+b)
const step=(g,n)=>{for(let j=0;j<n;j++)g.tick(1/60)}
const restore=g=>restoreBattle(JSON.parse(JSON.stringify(snapshotBattle(g))),()=>{},fixed,fixed)
function start(n=30,elite=false){
 const g=new Battle(n,()=>{},elite,[0,S,2,3,4,5,6],[S],fixed,fixed)
 g.rocks=[];g.energy=20000;g.launch();g.queue=[{at:500,k:1,r:1}]
 assert(g.place(S,2,3));return g
}
function free(g){
 const p=g.divine
 for(const r of [1,3]){
  const e=g.spawn(0,r,p.x+218)
  for(let j=0;j<2;j++){
   const old=p.hp
   g.hurt(p,1e5,e);near(p.hp,old)
   if(r===1||j===0)assert(!g.release)
  }
 }
 assert(g.release&&p.chains.every(h=>!h))
}
{
 const g=start(),p=g.divine
 const top=g.spawn(0,1,p.x+211)
 g.move(top,1/60,0)
 assert(p.chains[1]<CHAIN_HP&&p.chains[0]===CHAIN_HP&&p.hp===p.max)
 const h=restore(g);near(h.divine.chains[1],p.chains[1])
 delete p.chains;assert(restore(g).divine.chains.every(hp=>hp===CHAIN_HP))
 h.divine.lure=true
 for(let i=0;i<4;i++)h.hurt(h.divine,1e6,h.spawn(0,2,777))
 assert(h.release)
}
{
 const g=start(),p=g.divine,e=g.spawn(0,1,1320)
 assert.equal(CHAIN_HP,10000)
 g.hurt(p,9999,e);near(p.chains[1],1)
 g.hurt(p,1,e);assert.deepEqual([...p.chains],[10000,0,10000,10000])
 assert(!g.release&&p.hp===p.max)
 p.chains=[400,0,200,1];delete p.chainMax
 const h=restore(g)
 assert.deepEqual([...h.divine.chains],[10000,0,5000,25])
 assert.deepEqual([...restore(h).divine.chains],[10000,0,5000,25])
}
{
 // Let the actual contact and bite timers break all four locks without scripted hits.
 const g=start(),p=g.divine
 p.lure=true
 const lord=g.spawn(LORD,2,p.x+216,false,{lordId:8})
 step(g,600);assert(!g.release&&p.chains.some(h=>h>0))
 for(let j=0;j<1800&&!g.release;j++)g.tick(1/60)
 assert(g.release&&lord.hp>0&&p.chains.every(h=>!h)&&p.hp===p.max)
 step(g,410);assert(!g.release&&g.terminus&&!g.lord&&!lord.hp&&!g.result)
}
{
 const g=start()
 g.place(2,4,0)
 const lord=g.spawn(LORD,2,113,false,{lordId:8})
 const boss=g.spawn(7,1,1400);g.bossTurn(boss)
 g.spawn(27,0);g.spawn(6,3)
 g.rocks=[0];g.gold=[13];g.safe[4]=12
 free(g);const count=g.mobs.length
 step(g,143);assert(!g.result&&lord.hp>0&&g.time===0)
 const h=restore(g);step(h,105)
 assert(h.terminus&&h.release.fired&&h.kills===count&&h.hp===3)
 for(const key of ['plants','mobs','fx','alerts','shots','bosses','rocks','gold','events'])assert.equal(h[key].length,0)
 assert(!h.divine&&!h.lord&&!h.vortex&&h.safe.every(a=>!a))
 const u=restore(h);step(u,160)
 assert(!u.release&&u.kills===count&&u.queue.length===1&&u.endWaves===25)
 assert(!u.place(0,2,2)&&!u.place(0,3,4)&&!u.divineSpace(1,1))
 assert(u.place(0,0,2))
 const queen=u.spawn(LORD,4,1500,false,{lordId:8})
 assert(!queen,'same round must not get another lord')
 u.wave=6
 const second=u.spawn(LORD,4,1500,false,{lordId:8})
 second.columns=[2];u.pulseLaw(second)
 assert(u.plantAt(4,2)&&!u.plantAt(2,2))
}
for(const k of [0,1,7,11,26,LORD]){
 const g=start(),base=start()
 free(g);step(g,Math.ceil(RELEASE_TIME*60)+2);base.sell(base.divine);g.rand=base.rand=fixed
 const opt={lordId:0,form:4}
 const e=g.spawn(k,1,1200,false,opt),a=base.spawn(k,1,1200,false,opt)
 near(e.max,a.max*.5);near(e.hp,e.max);near(e.v,a.v*.3)
 assert(!e.ward&&!e.plates&&!e.shield)
 g.hit(e,1,0);near(e.max-e.hp,g.scaling.plant)
 e.bite=1;e.ability=5
 const before=e.x
 g.move(e,.25)
 near(e.bite,.925);near(e.ability,4.925)
 if(k===LORD){near(e.slam,5.925);g.hit(e,1e8,0);assert(e.hp>e.max*.97)}
 if(k!==7)near(before-e.x,.25*e.v)
 g.root(0,1,0);const plant=g.plants[0]
 g.hurt(plant,100,e);near(plant.max-plant.hp,10*g.scaling.attack)
}
{
 // A released Slayer erases every live authority, even those at their damage cap.
 const g=start();g.wave=102
 const kings=[5,9,10].map((lordId,i)=>g.spawn(LORD,2*i,1220,false,{lordId}))
 for(const e of kings)g.judgment(e,e.max)
 free(g);step(g,85)
 const h=restore(g)
 assert.equal(h.lords.length,3)
 step(h,330)
 assert(!h.lord&&!h.mobs.length&&h.terminus&&h.hp===3)
 near(h.levy(50),50)
 assert(!h.spawn(LORD,0,1200,false,{lordId:1}))
}
// Pair each enemy with its ordinary spawn on the same wave and with the same RNG.
for(const [k,lordId] of [...foes.map((_,k)=>[k]),...monarchs.map((_,i)=>[LORD,i])]){
 const g=start(),base=start()
 if(k===LORD){
  const doomed=g.spawn(k,0,1200,false,{lordId})
  doomed.shield=doomed.max;doomed.ward=100
  free(g);step(g,410)
  assert(!doomed.hp&&!g.mobs.length&&!g.lord)
 }else{free(g);step(g,410)}
 base.sell(base.divine)
 base.wave=g.wave=6;g.rand=base.rand=fixed
 const e=g.spawn(k,0,1190,false,{lordId}),b=base.spawn(k,0,1190,false,{lordId})
 near(e.max,b.max*.5);near(e.v,b.v*.3)
 near(enemyBite(e)*g.attackScale,enemyBite(b)*base.attackScale*.1)
 near(g.attackTempo,.3)
 if(k===LORD){
  assert.equal(e.lordId,lordId)
  near(e.anchor,e.max)
  const h=restore(g)
  near(h.lord.max,e.max);near(h.lord.hp,e.max);near(h.lord.v,e.v)
  h.levy(1000);assert(!h.lord.shield)
  for(const z of h.mobs)assert(!z.plates&&!z.shield&&!z.ward)
 }
}
{
 let g=start();g.wave=3;g.prepare();free(g);step(g,405)
 // Let the regular cooldown run out while the map is still sealed.
 step(g,65*60);assert.equal(g.cd[S],0)
 for(let j=0;j<25;j++){
  assertSealed(g)
  assert.equal(g.endWaves,25-j);assert(g.crater(2,3))
  g.mobs=[];g.alerts=[];g.bosses=[];g.queue=[]
  if(g.waveInRound===5){
   g.intermission()
   assert(g.changeDeck([0,1,2,3,4,5,6]))
   g=restore(g)
   assert(g.changeDeck([0,S,2,3,4,5,6]))
   assertSealed(g)
   g.launch()
  }
  else g.startWave()
 }
 assert.equal(g.wave,28);assert(!g.terminus&&!g.crater(2,3))
 g.energy=5000;assert(g.place(S,2,3));near(g.energy,0)
 assert.equal(g.cd[S],65)
}
function assertSealed(g){
 const energy=g.energy
 assert(g.terminus&&!g.release&&!g.divine&&g.deck.includes(S)&&!g.cd[S]&&energy>=5000)
 // Centre (2,6) is entirely clear of the crater at (2,3).
 for(let r=1;r<=3;r++)for(let c=1;c<=6;c++){
  assert(!g.divineSpace(r,c))
  assert(!g.place(S,r,c)&&!g.root(S,r,c))
 }
 assert(!g.divine&&!g.cd[S]);near(g.energy,energy)
}
for(const elite of [false,true]){
 const g=start(2,elite)
 free(g);step(g,410);g.cd[S]=0
 assertSealed(g)
 assert(g.place(0,2,6))
 assert(g.terminus&&g.mod==='terminus')
 g.wave=g.def[4];g.queue=[];step(g,1);assert.equal(g.result,'win');assert(g.terminus)
}
const report='OK four damageable chains, 10000 chain HP and legacy ratios, routing, erasure including lord, crater, stat modifiers for all enemies and all 12 lords, caps, paused saves, 25 waves and campaign, Slayer seal across all centres, redraft, resume and expiry'
console.log(report);fs.writeFileSync('terminus.log',report+'\n')
