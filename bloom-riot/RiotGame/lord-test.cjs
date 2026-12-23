const assert=require('node:assert/strict')
const fs=require('node:fs')
const {Battle,LORD,monarchs,allies,xy,power,cycleSpeed,instant}=require('./battle')
const near=(a,b)=>assert(Math.abs(a-b)<1e-5,a+' != '+b)
const rng=s=>()=>((s=Math.imul(s,1664525)+1013904223>>>0)/4294967296)
const notes=[]
function log(s){console.log(s);notes.push(s)}
function game(){
 const g=new Battle(30,()=>{},false,undefined,[],rng(72),rng(19))
 g.launch();g.queue=[];g.mod='plain';g.region=-1
 return g
}
function plant(g,k=0,c=0,r=2){g.root(k,r,c);return g.plants.at(-1)}
function enter(g,lordId,x=1100){return g.spawn(LORD,2,x,false,{lordId})}
function kill(g,e,k=-1){g.hit(e,1e8,k)}
assert.equal(monarchs.length,12)
for(const key of ['name','law','color'])assert.equal(new Set(monarchs.map(m=>m[key])).size,12)
for(let n=0;n<30;n++)for(const elite of [false,true]){
 const g=new Battle(n,()=>{},elite)
 g.launch();assert(!g.omen&&!g.lordPlan&&!enter(g,0))
}
{
 const g=new Battle(30,()=>{},false,undefined,[],rng(12),rng(2))
 const seen=[],rows=new Set(),waves=new Set()
 for(let round=1;round<=120;round++){
  const plan=g.lordPlan
  assert(!g.omen&&!enter(g,7))
  g.prepare();assert.equal(g.lordPlan,plan)
  assert(!g.roundPlan.flat().some(e=>e.k===LORD))
  g.launch()
  for(let wave=1;wave<=5;wave++){
   assert.equal(g.waveInRound,wave)
   const entries=g.queue.filter(e=>e.k===LORD)
   assert.equal(entries.length,Number(g.wave===plan.wave))
   g.queue=entries
   if(entries.length){
    assert.equal(g.omen,plan)
    assert(wave>=(round===1?3:2)&&wave<=4)
    rows.add(plan.r);waves.add(wave)
    g.waveTime=plan.at-.01;g.tick(.02)
    const e=g.lord
    assert(e&&e.lordId===plan.lordId&&!g.omen&&!g.boss)
    assert.notEqual(e.lordId,seen.at(-1))
    seen.push(e.lordId)
    assert(!enter(g,0));kill(g,e);assert(!g.lord&&!enter(g,3))
   }
   g.rest=1.59;g.tick(.02)
  }
  assert(g.between&&!g.running);assert.equal(seen.length,round)
  if(round%12===0)assert.equal(new Set(seen.slice(-12)).size,12)
 }
 assert.equal(rows.size,5);assert.equal(waves.size,3)
 log('OK 60 campaign exclusions, 120 rounds, 600 waves, 10 shuffled cycles, no duplicate encounters')
}
const scenarios=[
 (g)=>{
  const a=plant(g),b=plant(g,27,1),p=plant(g,1,2),h=plant(g,3,3)
  const z=power(a),q=cycleSpeed(b)
  g.clean(h,5);g.lordRand=()=>.1
  const e=enter(g,0)
  near(power(a),z*.4);near(cycleSpeed(b),q*.4);assert(!p.fate&&!h.fate)
  g.lordRand=()=>.96;e.pulse=.01;g.move(e,.02);g.refreshLaw()
  near(power(a),z*1.6)
  g.clean(a,5);g.refreshLaw();near(power(a),z)
  kill(g,e);near(cycleSpeed(b),q);assert(!b.fate)
 },
 g=>{
  const e=enter(g,1)
  e.hp-=500
  const z=g.spawn(0,0);z.seal=3;kill(g,z);assert.equal(e.feast,0)
  kill(g,g.spawn(0,0));near(e.hp,e.max-500+.03*e.max)
  for(let j=0;j<10;j++)kill(g,g.spawn(0,0))
  assert.equal(e.feast,8)
  const x=e.x;g.move(e,.1);near(x-e.x,.148*e.v)
  const p=plant(g,2);p.hp=3000;e.x=p.x+63;g.move(e,.1);near(3000-p.hp,monarchs[1].atk*2.12)
 },
 g=>{
  const e=enter(g,2),z=g.spawn(0,1),m=g.spawn(0,0)
  g.hit(z,50,0);g.hit(m,50,0);near(z.max-z.hp,30);near(m.max-m.hp,50)
  const x=z.x;g.move(z,.1);near(x-z.x,z.v*.122)
  const p=plant(g);g.hurt(p,20,z);near(p.max-p.hp,35)
  g.expose(z);g.hit(z,10,0);near(z.max-z.hp,42.8)
  e.r=4;assert(!g.royalGuard(z))
 },
 g=>{
  const e=enter(g,3)
  e.hp=.3*e.max;g.pulseLaw(e);near(e.hp,.75*e.max)
  const hp=e.hp;e.seal=3;e.hp-=100;g.pulseLaw(e);near(e.hp,hp-100)
  e.seal=0;e.curse=5;e.hp-=50;g.pulseLaw(e);near(e.hp,hp-200)
  assert(!e.rewinds&&!e.pulse)
 },
 g=>{
  const e=enter(g,4)
  g.hit(e,100,0);near(e.max-e.hp,130)
  g.hit(e,100,0);near(e.max-e.hp,138)
  g.hit(e,100,18);near(e.max-e.hp,268)
  e.silence=3;g.hit(e,100,18);near(e.max-e.hp,368)
 },
 g=>{
  const e=enter(g,5),p=plant(g,2),start=g.energy
  g.gain(p,44);near(g.energy-start,22);near(e.shield,88)
  kill(g,g.spawn(0,2));assert(e.shield>88)
  g.gain(p,1e5);near(e.shield,.55*e.max)
  g.expose(e);assert.equal(g.levy(80),80);assert(!e.shield)
 },
 g=>{
  const e=enter(g,6),p=plant(g);e.hp-=200
  p.hp=80;g.heal(p,100);near(p.hp,40);near(e.hp,e.max-160)
  g.clean(p,2);g.heal(p,20);near(p.hp,60)
 },
 g=>{
  const a=plant(g,0,3),b=plant(g,0,0),c=plant(g,0,1),e=enter(g,7)
  g.tick(.1);near(a.timer,.15);near(b.timer,.05);near(c.timer,.15)
  g.clean(a,3);g.refreshLaw();assert(!a.suppressed&&c.suppressed)
  g.sell(b);g.refreshLaw();assert(!c.suppressed)
  plant(g,0,2);g.refreshLaw();kill(g,e);assert(g.plants.every(p=>!p.suppressed))
 },
 g=>{
  const a=plant(g,2,3,4),b=plant(g,0,3,0),e=enter(g,8)
  g.pulseLaw(e);assert.equal(a.r,0);assert.equal(b.r,1);assert.equal(b.y,xy(1,3)[1])
  g.clean(b,2);g.pulseLaw(e);assert.equal(a.r,0);assert.equal(b.r,1)
  kill(g,e);assert.equal(g.plantAt(0,3),a)
 },
 g=>{
  const e=enter(g,9),z=g.spawn(0,2)
  kill(g,z);near(z.hp,z.max*.45);assert.equal(g.kills,0)
  kill(g,z);assert(z.hp<=0&&g.kills===1)
  const sealed=g.spawn(0,2);sealed.seal=10;kill(g,sealed)
  const tiny=g.spawn(0,2,1234,true);kill(g,tiny)
  const judged=g.spawn(0,2);kill(g,judged,47)
  assert([sealed,tiny,judged].every(v=>v.hp<=0));kill(g,e);assert(!g.lord)
 },
 g=>{
  const e=enter(g,10),a=g.spawn(0,1),b=g.spawn(0,2)
  b.hp+=100;g.hit(e,100,0);near(e.max-e.hp,30);near(b.hp,b.max+30);near(a.hp,a.max)
  g.expose(e);g.hit(e,100,0);near(e.max-e.hp,158);near(b.hp,b.max+30)
 },
 g=>{
  const e=enter(g,11);g.rage=31;g.pulseLaw(e);near(g.rage,1);near(e.x,1100)
  g.pulseLaw(e);near(e.x,954)
  e.silence=3;g.pulseLaw(e);near(e.x,954)
  e.x=245;e.silence=0;e.pulse=.01;g.safe[2]=10;g.tick(.02)
  assert.equal(g.invader,11);assert.equal(g.hp,3);assert.equal(g.result,'lose')
 }
]
for(const m of monarchs){
 scenarios[m.id](game())
 const g=game(),p=plant(g,2),e=enter(g,m.id)
 e.slam=0;g.move(e,.01);assert.equal(e.aim.c,0)
 g.move(e,1.91);assert(p.hp<p.max&&!e.aim)
 const hp=p.hp;e.x=p.x+60;g.move(e,.02);assert(p.hp<hp)
 e.x=111;g.safe[2]=10;g.move(e,.1)
 assert.equal(g.result,'lose');assert.equal(g.invader,m.id);assert(!g.running&&g.hp===3)
 log('OK '+m.name+' / '+m.law+', cast, contact, fatal breach')
}
for(const m of monarchs)for(const k of allies.keys()){
 const g=game(),e=enter(g,m.id,374)
 g.spawn(0,2,490)
 if(instant(k))g.spell(k,2,1,...xy(2,1))
 else plant(g,k).timer=0
 for(let i=0;i<35;i++)g.tick(1/30)
 assert([e.hp,e.x,e.shield,g.energy,...g.plants.map(p=>p.hp)].every(Number.isFinite),m.name+' + '+k)
}
log('OK 12 laws, 1404 plant encounter smoke tests')
fs.writeFileSync('lord.log',notes.join('\n')+'\n')
