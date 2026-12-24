const assert=require('node:assert/strict')
const fs=require('node:fs')
const {Battle,LORD,monarchs,lordStats,lordChance,allies,xy,power,cycleSpeed,instant}=require('./battle')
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
function kill(g,e,k=-1){
 if(e.k!==LORD)return g.hit(e,1e8,k)
 for(let j=0;j<65&&e.hp>0;j++){g.time+=.35;g.hit(e,1e12,j%3)}
 assert(e.hp<=0)
}
assert.equal(monarchs.length,12)
for(const key of ['name','law','color'])assert.equal(new Set(monarchs.map(m=>m[key])).size,12)
for(let n=0;n<30;n++)for(const elite of [false,true]){
 const g=new Battle(n,()=>{},elite)
 g.launch();assert(!g.omen&&!g.lordPlans.length&&!enter(g,0))
}
{
 // Sweep fixed percentiles, including the exact cutoff. Starting a new round
 // or changing a deck cannot draw again for a round already prepared.
 for(const [round,pct] of [[1,0],[2,0],[3,0],[4,0],[5,0],[6,20],[7,40],[8,60],[9,80],[10,100],[11,100],[15,100],[16,100],[20,100],[21,100],[101,100]]){
  assert.equal(lordChance(round),pct/100)
  let hits=0
  for(let i=0;i<100;i++){
   let draws=0
   const g=new Battle(30,()=>{},false,undefined,[],rng(1),()=>{draws++;return i/100})
   g.wave=(round-1)*5;g.prepare()
   const plans=g.lordPlans,plan=plans[0],before=draws
   assert.equal(!!plan,i<pct)
   if(plan)hits++
   else assert.equal(g.lordBag.length,0)
   if(round<16)assert.equal(draws,plan?14+Number(pct<100):Number(pct>0))
   else assert.equal(plans.length,(round<=20?1:2)+Number(i>=50))
   assert(g.changeDeck([0,1,2,3,4,5,6]))
   g.prepare();g.prepare()
   assert.equal(g.lordPlans,plans);assert.equal(draws,before)
  }
  assert.equal(hits,pct)
 }
 log('OK lord odds: 0% through round 5, 20/40/60/80%, 100% from round 10, no reset, no rerolls')
}
{
 const g=new Battle(30,()=>{},false,undefined,[],rng(12),rng(2))
 const seen=[],rows=new Set(),waves=new Set()
 let expected=0
 for(let round=1;round<=120;round++){
  const plans=g.lordPlans
  if(round<=5)assert(!plans.length)
  if(round>=10)assert(plans.length)
  if(round<=15)assert(plans.length<=1)
  else if(round<=20)assert([1,2].includes(plans.length))
  else assert([2,3].includes(plans.length))
  assert.equal(new Set(plans.map(p=>p.lordId)).size,plans.length)
  assert.equal(new Set(plans.map(p=>p.r)).size,plans.length)
  expected+=plans.length
  assert(!g.omen&&!enter(g,7))
  g.prepare();assert.equal(g.lordPlans,plans)
  assert(!g.roundPlan.flat().some(e=>e.k===LORD))
  g.launch()
  for(let wave=1;wave<=5;wave++){
   assert.equal(g.waveInRound,wave)
   const entries=g.queue.filter(e=>e.k===LORD)
   assert.deepEqual(entries,plans.filter(p=>g.wave===p.wave))
   assert.equal(g.omen,entries[0]??null)
   g.queue=entries.slice()
   for(const [i,plan] of entries.entries()){
    assert.equal(g.omen,plan)
    assert(wave>=2&&wave<=4)
    if(i)assert(plan.at-entries[i-1].at>=3)
    rows.add(plan.r);waves.add(wave)
    g.waveTime=plan.at-.01;g.tick(.02)
    const e=g.lords[i]
    assert(e&&e.lordId===plan.lordId&&!g.boss)
    assert.notEqual(e.lordId,seen.at(-1))
    seen.push(e.lordId)
    if(seen.length%12===0)assert.equal(new Set(seen.slice(-12)).size,12)
    assert(!enter(g,e.lordId))
   }
   assert(!g.omen)
   for(const e of [...g.lords]){
    kill(g,e)
    assert(!g.law(e.lordId)&&!enter(g,e.lordId))
   }
   assert(!g.lord)
   g.mobs=[];g.rest=1.59;g.tick(.02)
  }
  assert(g.between&&!g.running);assert.equal(seen.length,expected)
 }
 assert.equal(rows.size,5);assert.equal(waves.size,3)
 log('OK 60 campaign exclusions, 120 rounds, 600 waves, shuffled groups, no duplicate encounters')
}
// Exercise every unordered party. The middle lord exits first, so the
// remaining two must keep their powers, their damage budgets and their aim.
{
 let groups=0
 for(let a=0;a<10;a++)for(let b=a+1;b<11;b++)for(let c=b+1;c<12;c++){
  const g=game();g.wave=102
  const p=plant(g,0,0),q=plant(g,0,1)
  const group=[a,b,c].map((id,i)=>g.spawn(LORD,2*i,1400,false,{lordId:id}))
  const [left,mid,right]=group
  assert(!enter(g,8)&&g.lords.length===3)
  for(const e of group){
   assert(g.law(e.lordId));e.slam=0;g.move(e,.01)
   assert(e.aim)
   near(g.judgment(e,e.max),e.max*.02)
  }
  const kills=g.kills,energy=g.energy
  mid.x=110;g.move(mid,.02)
  assert(!mid.hp&&!mid.aim&&!g.law(b)&&g.law(a)&&g.law(c))
  assert.equal(g.hp,2);assert.equal(g.kills,kills);assert.equal(g.energy,energy)
  assert(left.aim&&right.aim&&g.lords.length===2&&!enter(g,b))
  assert.equal(!!q.suppressed,g.law(7));assert.equal(!!p.fate,g.law(0))
  for(const e of [left,right]){
   near(e.taken,e.max*.02)
   assert.equal(g.holder(e.lordId),e)
   e.x=110
  }
  g.tick(.02)
  assert(g.hp===0&&g.invader===c&&g.invaderRow===4&&!g.lord&&g.result==='lose')
  groups++
 }
 assert.equal(groups,220)
 log('OK 220 lord trios, independent caps, aim, laws, same-frame breaches and last heart')
}
{
 const g=game();g.wave=102
 const carrier=enter(g,2),debt=enter(g,5),mother=enter(g,6)
 const p=plant(g,2);p.hp-=50;mother.hp-=1000
 const hp=mother.hp
 near(g.levy(100),20);near(debt.shield,4800);near(carrier.shield,0)
 g.heal(p,20);near(mother.hp-hp,320);near(carrier.max,carrier.hp)
 g.lordBreach(debt);near(g.levy(100),100)
 assert(g.law(2)&&g.law(6))
}
{
 const g=game();g.wave=102
 const first=enter(g,2),feast=enter(g,1),scale=enter(g,10)
 g.devour(0,0);assert.equal(feast.feast,1);assert.equal(first.feast,0)
 g.hit(first,100,0);near(first.max-first.hp,4)
 g.hit(scale,100,0);near(scale.max-scale.hp,.2)
 kill(g,first);assert(!g.law(2)&&g.law(1)&&g.law(10))
}
// Compare the entire roster against the strongest individual boss at the end of the same round.
for(let round=1;round<=100;round++){
 const g=game();g.running=false;g.wave=round*5-1;g.prepare();g.launch()
 const boss=g.spawn(7,2)
 for(const m of monarchs){
  const rank=lordStats(m.id,g.wave-2)
  assert(rank.hp>=3*boss.max&&rank.hp>=3*26047)
  assert(rank.atk*.9>3*213*g.scaling.attack&&rank.v>28*1.37)
 }
}
log('OK 1200 rank comparisons, 100 rounds')
for(const m of monarchs){
 const g=game(),e=enter(g,m.id)
 if(m.id===10)g.expose(e)
 const hit=(k,d=1e12)=>{const hp=e.hp;g.hit(e,d,k);return (hp-e.hp)/e.max}
 near(hit(0),.02);near(hit(4),.02)
 g.time=.82;near(hit(3),.02);near(hit(53),0)
 g.time=.999;near(hit(19),0)
 g.time=1.001;near(hit(47),.02);near(hit(5),.02);near(hit(-1),0)
 g.time=1.79;near(hit(6),0)
 g.time=1.83;near(hit(8),.02)
 const history=[]
 for(let j=0;j<960;j++){
  g.time=2+j/60
  const fraction=hit(j%3)
  assert(fraction>=0&&fraction<=.020000001)
  history.push({time:g.time,fraction})
  while(g.time-history[0].time>=1)history.shift()
  assert(history.reduce((sum,h)=>sum+h.fraction,0)<.06000001)
 }
}
{
 const g=game(),e=enter(g,2)
 for(let i=0;i<960;i++){
  g.time=i/60
  for(let k=0;k<5;k++)g.hit(e,1e9,k)
  assert(e.hp>0)
 }
 const hp=e.hp
 e.venom=4;e.stacks=1e9;e.venomSource=18;e.dots=.49;e.debt=.001;e.owed=1e10
 g.move(e,.02);g.burst(5,e.x,e.r,1e9);near(e.hp,hp)
}
log('OK 12 rolling caps, 2% per strike and 6% per rolling second, including simultaneous poison, debt and explosions')
{
 const g=game(),e=enter(g,2)
 const loss=(k)=>{const before=e.hp;g.hit(e,10,k);return before-e.hp}
 near(loss(0),.4);near(loss(0),.4);near(loss(18),.4)
 near(loss(19),80.4);near(loss(23),160.4);near(loss(7),240.4)
 g.time=5.01;near(loss(7),.4)
 const p=plant(g,2)
 e.slam=0;g.move(e,.01);assert(e.aim)
 e.silence=7;g.move(e,.1)
 assert(!e.aim&&g.law(2)&&e.resolve>0)
 g.move(e,4.01);assert(e.aim)
 g.move(e,1.91);assert(!e.aim&&p.hp<=0)
}
log('OK multi-species bonus, expiry, interrupt resistance and permanent law')
const scenarios=[
 g=>{
  for(let i=0;i<14;i++)plant(g,i===1?27:0,i%7,i%2)
  const a=g.plants[0],b=g.plants[1],p=plant(g,1,7),h=plant(g,3,1,4)
  const z=power(a),q=cycleSpeed(b)
  g.clean(h,5);g.lordRand=()=>.1
  const e=enter(g,0)
  near(power(a),z*.2);near(cycleSpeed(b),q*.2);assert(!p.fate&&!h.fate)
  assert.equal(g.plants.filter(p=>p.fate).length,14)
  g.lordRand=()=>.96;e.pulse=.01;g.move(e,.02)
  near(power(a),z*2)
  g.clean(a,5);g.refreshLaw();near(power(a),z)
  kill(g,e);near(cycleSpeed(b),q);assert(!b.fate)
 },
 g=>{
  const e=enter(g,1)
  e.hp-=e.max*.4
  const z=g.spawn(0,0);z.seal=3;kill(g,z);assert.equal(e.feast,0)
  kill(g,g.spawn(0,0));near(e.hp,e.max*.65)
  g.hurt(plant(g,2,6,4),500);assert.equal(e.feast,2)
  for(let j=0;j<10;j++)kill(g,g.spawn(0,0))
  assert.equal(e.feast,10)
  const x=e.x;g.move(e,.1);near(x-e.x,.18*e.v)
  const p=plant(g,2);p.hp=9000;e.x=p.x+63;g.move(e,.1)
  near(9000-p.hp,lordStats(1,g.wave).atk*3.5)
 },
 g=>{
  const e=enter(g,2),z=g.spawn(0,1),m=g.spawn(0,0)
  g.hit(z,50,0);g.hit(m,50,0);near(z.max-z.hp,12.5);near(m.max-m.hp,12.5)
  const x=z.x;g.move(z,.1);near(x-z.x,z.v*.15)
  const p=plant(g);g.hurt(p,20,z);near(p.max-p.hp,60)
  g.expose(z);g.hit(z,10,0);near(z.max-z.hp,25.3)
  e.r=4;e.silence=5;assert(g.royalGuard(m))
 },
 g=>{
  const e=enter(g,3),z=g.spawn(0,0)
  z.hp=.1*z.max;e.hp=.3*e.max;g.pulseLaw(e)
  near(e.hp,.55*e.max);near(z.hp,.7*z.max)
  const hp=e.hp;e.seal=3;e.hp-=100;g.pulseLaw(e);near(e.hp,hp-100)
  e.seal=0;e.curse=5;e.hp-=50;g.pulseLaw(e);near(e.hp,hp-152)
  assert(!e.rewinds&&!e.pulse)
 },
 g=>{
  const e=enter(g,4)
  g.hit(e,100,0);near(e.max-e.hp,4)
  g.hit(e,100,0);near(e.max-e.hp,4)
  g.hit(e,100,18);near(e.max-e.hp,8)
  e.silence=3;g.hit(e,100,18);near(e.max-e.hp,8)
  const z=g.spawn(0,0);g.hit(z,10,0);g.hit(z,10,0);near(z.max-z.hp,10)
 },
 g=>{
  const e=enter(g,5),p=plant(g,2),start=g.energy
  g.gain(p,40);near(g.energy-start,8);near(e.shield,1920)
  kill(g,g.spawn(0,2));assert(e.shield>1920)
  g.gain(p,1e5);near(e.shield,.75*e.max)
  g.expose(e);assert.equal(g.levy(80),80);assert(!e.shield)
 },
 g=>{
  const e=enter(g,6),p=plant(g);e.hp-=2000
  p.hp=80;g.heal(p,100);near(p.hp,16);near(e.hp,e.max-1488)
  g.clean(p,2);g.heal(p,20);near(p.hp,36)
  const z=plant(g,2,1,0);g.pulseLaw(e);near(z.hp,.85*z.max);near(p.hp,36)
 },
 g=>{
  const a=plant(g,0,3),b=plant(g,0,0),c=plant(g,0,1),e=enter(g,7)
  g.tick(.1);near(a.timer,.15);near(b.timer,.05);near(c.timer,.15)
  g.clean(a,3);g.refreshLaw();assert(!a.suppressed&&c.suppressed)
  g.sell(b);g.refreshLaw();assert(!c.suppressed)
  plant(g,0,2);g.refreshLaw();kill(g,e);assert(g.plants.every(p=>!p.suppressed))
 },
 g=>{
  const a=plant(g,2,3,4),b=plant(g,0,3,0),c=plant(g,0,2,0),d=plant(g,0,5,1),e=enter(g,8)
  g.clean(d,2);g.pulseLaw(e)
  assert.equal(a.r,1);assert.equal(b.r,2);assert.equal(b.y,xy(2,3)[1]);assert.equal(c.r,2);assert.equal(d.r,1)
  g.clean(b,2);g.pulseLaw(e);assert.equal(a.r,1);assert.equal(b.r,2)
  kill(g,e);assert.equal(g.plantAt(1,3),a)
 },
 g=>{
  const e=enter(g,9),z=g.spawn(0,2)
  kill(g,z);near(z.hp,z.max*.9);assert.equal(g.kills,0)
  kill(g,z);near(z.hp,z.max*.6)
  kill(g,z);assert(z.hp<=0&&g.kills===1)
  const sealed=g.spawn(0,2);sealed.seal=10;kill(g,sealed)
  const tiny=g.spawn(0,2,1234,true);kill(g,tiny)
  const judged=g.spawn(0,2);kill(g,judged,47)
  assert([sealed,tiny,judged].every(v=>v.hp<=0));kill(g,e);assert(!g.lord)
 },
 g=>{
  const e=enter(g,10),a=g.mobs[1],b=g.mobs[2]
  b.plates=0;b.hp+=100;g.hit(e,100,0);near(e.max-e.hp,.2);near(b.hp,b.max+5);near(a.hp,a.max)
  g.expose(e);g.hit(e,100,0);near(e.max-e.hp,5.32);near(b.hp,b.max+5)
 },
 g=>{
  const e=enter(g,11),p=plant(g)
  g.rage=61;g.pulseLaw(e);near(g.rage,1);near(e.x,1100)
  g.pulseLaw(e);near(e.x,954);near(p.timer,2.15)
  e.silence=3;g.pulseLaw(e);near(e.x,808)
  e.x=245;e.pulse=.01;g.safe[2]=10;g.tick(.02)
  assert.equal(g.invader,null);assert.equal(g.hp,2);assert(!g.result&&!g.lord&&!g.law(11))
 }
]
for(const m of monarchs){
 scenarios[m.id](game())
 const g=game()
 for(let r=0;r<5;r++)plant(g,2,0,r).hp=1e5
 const e=enter(g,m.id)
 e.slam=0;g.move(e,.01);assert.equal(e.aim.cells.length,5)
 g.move(e,1.91);assert(g.plants.every(p=>p.hp<1e5)&&!e.aim)
 const p=g.plants[2],hp=p.hp;e.x=p.x+60;g.move(e,.02);assert(p.hp<hp)
 e.x=111;g.safe[2]=10;g.move(e,.1)
 assert(!g.result&&!g.lord&&g.running&&g.hp===2&&e.hp===0)
 g.move(e,.1);assert.equal(g.hp,2)
 const last=game();last.hp=1
 const final=enter(last,m.id,110);last.tick(.02)
 assert.equal(last.result,'lose');assert.equal(last.invader,m.id)
 assert.equal(last.invaderRow,final.r);assert(!last.running&&!last.hp)
 log('OK '+m.name+' / '+m.law+', five-lane cast, contact, one-heart breach and final defeat')
}
for(const m of monarchs)for(const k of allies.keys()){
 const g=game(),e=enter(g,m.id,374)
 g.spawn(0,2,490)
 if(instant(k))g.spell(k,2,1,...xy(2,1))
 else plant(g,k,k===117?1:0).timer=0
 for(let i=0;i<35;i++)g.tick(1/30)
 assert([e.hp,e.x,e.shield,g.energy,...g.plants.map(p=>p.hp)].every(Number.isFinite),m.name+' + '+k)
}
log('OK 12 laws, 1416 plant encounter smoke tests')
fs.writeFileSync('lord.log',notes.join('\n')+'\n')
