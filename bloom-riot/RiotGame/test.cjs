const assert=require('node:assert/strict')
const {Battle,foes,allies,stats,family,stages,focusPlans,instant,canOpen,bossNames,unions,byRole,byThreat}=require('./battle')
const {trial}=require('./strategy.cjs')
function sandbox(deck,n=24){
 const g=new Battle(n,()=>{},false,deck,[...unions.map(u=>u.k),117])
 g.energy=20000;g.rocks=[];g.gold=[];g.mod='plain';g.region=-1
 g.running=true;g.wave=3;g.queue=[{k:1,r:2,at:300}]
 return g
}
function time(g,sec){
 for(let i=0;i<Math.round(sec*60);i++)g.tick(1/60)
 for(let o of [...g.plants,...g.mobs,...g.shots,g]){
  for(let [k,v] of Object.entries(o))if(typeof v==='number'&&k!=='due')assert(Number.isFinite(v),k)
 }
}
assert.equal(allies.length,118)
assert.equal(new Set(allies.map(x=>x[0])).size,118)
assert.equal(foes.length-1,39)
assert.equal(bossNames.length,6)
for(let k=0;k<118;k++){
 const g=sandbox([k,1,0])
 assert.equal(g.place(92===k?91:92,1,4),false)
 g.running=false;g.place(1,1,k===117?0:3);g.place(0,3,k===117?0:2);g.running=true
 let foes2=[0,2,5,3,12,10,26,31,32,27,34,35,11,19]
 for(let i=0;i<foes2.length;i++){
  let e=g.spawn(foes2[i],[2,2,1,3][i%4],597+i*53)
  e.hp*=.76;e.wet=e.venom=e.burn=3;e.stacks=2
 }
 assert.equal(g.place(k,2,2),true,allies[k][0])
 if(!instant(k)){
  let p=g.plantAt(2,2)
  p.timer=0
  g.fire(p);g.upgrade(p)
  g.hurt(p,77,g.mobs[0])
  assert.equal(p.lv,k===117?1:2)
 }
 assert(!g.place(k,1,1))
 time(g,15)
}
console.log('118 cards dispatched, cooldowns and finite states OK')
for(let k=0;k<foes.length;k++){
 const g=sandbox([0,1,3])
 g.running=false;for(let i=0;i<5;i++)g.place(i===2?0:1,i,1);g.running=true
 const e=g.spawn(k,2,869);g.spawn(0,2,936);g.spawn(2,3,910)
 if(k!==7)g.enemyCast(e)
 time(g,10)
}
for(let i=0;i<6;i++){
 const g=sandbox([0,1],i<5?i*6+5:30)
 g.place(0,1,2);g.wave=i===5?5:4
 const e=g.spawn(7,2,1556,false,i===5?{form:5}:{});assert.equal(e.form,i)
 g.bossTurn(e);assert.equal(g.alert.f,i);g.bossStrike()
 e.ward=0;g.hit(e,1,3);g.hit(e,1,6);g.hit(e,e.max*.61,0)
 assert.equal(e.phase,1)
}
console.log('39 non-boss enemies and six boss encounters OK')
{
 const g=sandbox([0,3,4])
 let e=g.spawn(26,1),h=e.hp
 g.hit(e,500,0);assert.equal(e.hp,h)
 g.hit(e,100,3);assert.equal(e.hp,h-35)
 g.hit(e,100,4);assert.equal(e.hp,h-135)
 time(g,6.1);h=e.hp;g.hit(e,100,4);assert.equal(e.hp,h)
}
function probe(k,hp=4000){
 const g=sandbox([k,0]);let e=g.spawn(0,2,742);e.hp=e.max=hp
 g.place(k,2,1);let p=g.plants[0]
 return {g,e,p,attack:()=>g.fire(p)}
}
{
 let {g,e,p,attack}=probe(48)
 attack();const h=e.hp;g.hit(e,120,0);p.muted=6;time(g,4.2);assert.equal(e.hp,h-180)
}
{
 let {g,e,p,attack}=probe(49);attack();let h=e.hp;g.mend(e,125);assert.equal(e.hp,h-125)
}
{
 let {g,e,p,attack}=probe(57);e.slow=e.burn=2;attack();assert.equal(e.max-e.hp,192)
}
{
 let {g,e,p,attack}=probe(52);let b=g.spawn(1,2,960);attack();assert.equal(b.hp,b.max);g.hit(e,91,0);assert.equal(b.hp,b.max-91*.45)
}
{
 let {g,e,p,attack}=probe(23);attack();e.k=26;let h=e.hp;time(g,1.3);assert.equal(e.mark.size,1)
}
{
 let {g,e,p,attack}=probe(27);time(g,4);let x=e.x;attack();assert(e.x>x+64)
}
{
 let {g,e,p,attack}=probe(53,70);e.k=6;attack();assert.equal(g.mobs.length,1)
}
{
 let {g,e,p,attack}=probe(20);e.wet=2;attack();assert.equal(e.max-e.hp,174)
}
{
 let {g,e,p,attack}=probe(59);attack();assert.equal(e.max-e.hp,150)
 let b=g.spawn(3,2,955);attack();assert.equal(b.max-b.hp,50)
}
{
 let {g,e,p,attack}=probe(12);e.plates=6;attack();assert.equal(e.plates,2)
}
console.log('Interactions: three-source armor and expiration, delayed debt, inversion, AND gate, damage sharing, poison attribution, rewind, last words, wet lightning, parity, multi-hit OK')

for(let [groups,n] of [[byRole,118],[byThreat,45]]){
 assert.deepEqual(groups.flat().sort((a,b)=>a-b),Array.from({length:n},(_,i)=>i))
}
assert.equal(unions.length,10)
for(let u of unions){
 const locked=new Battle(0,()=>{},false,[u.k])
 assert(!locked.deck.includes(u.k))
 for(let practice of [true,false]){
  const g=new Battle(11,()=>{},false,u.parents)
  g.energy=9999;g.practice=practice
  u.parents.forEach((k,i)=>assert(g.place(k,3,i)))
  assert(!g.fuse(u.k,3))
  g.launch();g.wave=u.wave-1;g.kills=u.kills
  assert(!g.fuse(u.k,3))
  g.wave=u.wave
  if(u.level>1){assert(!g.fuse(u.k,3));g.upgrade(g.plants[0])}
  if(u.kills){g.kills--;assert(!g.fuse(u.k,3));g.kills++}
  assert(!g.fuse(u.k,1))
  g.energy=u.fee-1;assert(!g.fuse(u.k,3))
  assert.equal(g.plants.length,u.parents.length)
  g.energy=u.fee;assert(g.fuse(u.k,3))
  assert.equal(g.energy,0);assert.equal(g.plants.length,1)
  assert.equal(g.plantAt(3,0).k,u.k);assert.equal(g.owned.includes(u.k),!practice)
  const cd=allies[u.k][3];assert.equal(g.cd[u.k],cd)
  g.tick(1/60);assert(g.cd[u.k]<cd)
  const follow=new Battle(0,()=>{},false,[u.k],g.owned)
  follow.energy=999
  assert.equal(follow.place(u.k,0,0),!practice)
 }
}
{
 let g=new Battle(0)
 for(let r of [1,2]){
  if(r===2)g.launch()
  g.energy=1000;g.place(0,r,1)
  const p=g.plants[0];g.upgrade(p)
  const v=g.energy;g.sell(p);assert.equal(g.energy,v);assert(!g.plants.length)
 }
}
{
 const g=sandbox([74,100,102,0])
 g.rage=100;assert(g.ult());assert.equal(g.buff,3)
 const witch=g.spawn(36,1,1300)
 g.enemyCast(witch);assert.equal(g.buff,0);assert.equal(g.rageIce,6)
 g.hit(g.spawn(0,1),5000,0);assert.equal(g.rage,0)
 g.rage=100;g.lockout=0;assert(!g.ult())
 assert(g.place(100,0,0));assert(g.ult())
 g.enemyCast(witch);g.place(74,2,1);g.fire(g.plants[0]);assert.equal(g.rageIce,0)
 const g2=sandbox([0,5,102])
 g2.place(5,0,0);let wait=g2.cd[5]
 g2.enemyCast(g2.spawn(39,1));assert.equal(g2.cd[5],wait+4)
 g2.place(102,1,2);assert.equal(g2.cd[5],wait-1)
}
{
 const g=sandbox([68,2,107,41,79]);g.place(2,1,1)
 let m=g.spawn(37,1),v=g.energy;g.fire(g.plants[0]);assert.equal(g.energy-v,16);assert.equal(m.shield,48)
 g.place(68,3,3);g.energy=0;g.fire(g.plants[1]);assert.equal(g.energy,29)
 g.energy=2000;g.place(107,1,3);let e=g.spawn(38,2)
 g.enemyCast(e);assert(g.plants[2].muted)
 g.place(79,1,4);g.fire(g.plants[3]);assert(!g.plants[2].muted)
}
console.log('Role coverage, all ten recipes, failed requirements, evolution persistence, zero sale refund and four counter mechanics OK')

let passed=0
for(let n=0;n<30;n++){
 const d=focusPlans[n];assert.equal(new Set(d).size,7);assert.equal(d.length,7)
 const victories=[]
 for(let elite of [false,true]){
  const result=[]
  for(let i=0;i<8;i++){
   const a=trial(n,elite,d,i,240,60)
   if(a[0]==='win'){result.push([i,...a]);break}
  }
  if(result.length)passed++
  victories.push(result.length?result[0].join('/'): 'FAIL')
 }
 let idle=new Battle(n);idle.sim=true;idle.launch();time(idle,110);assert.equal(idle.result,'lose')
 console.log(n+1,stages[n][0],...victories)
}
console.log('Passed',passed,'/ 60')
assert.equal(passed,60)

