const assert=require('node:assert/strict')
const {Battle,allies,unions,instant,action,passive,canOpen,isBolt,stats}=require('./battle.js')
const {shells,shellsTint}=require('./combat-art.js')
const attacks=new Set([0,4,6,7,8,9,10,11,12,13,14,16,17,18,21,22,25,26,32,55,56,61,65,71,72,81,84,85,92,114,115])
const walls=new Set([1,37,40,41,42,43,44,45,46])
const utility=new Set([27,28,29,30,31,35,48,49,50,52,76,89,91,94,95,113])
const alliesOnly=new Set([2,38,54,67,68,69,70,73,74,75,77,78,79,80,82,83,86,108,109,112])
const reach={15:296,39:112,87:148,88:285,89:301,90:144,93:114,96:437}
function set(k){
 const log=[],g=new Battle(0,(...a)=>log.push(a),false,[k],unions.map(u=>u.k))
 g.wave=2;g.running=true;g.gold=[];g.rocks=[];g.mod='plain';g.region=-1;g.energy=5000;g.queue=[{at:900,k:0,r:1}]
 if(!instant(k))g.root(k,2,2)
 const p=g.plants[0],enemy=(dist=70,type=0,r=2)=>{
  const m=g.spawn(type,r,(p?.x??546)+dist);m.hp=m.max=3000;return m
 }
 return {g,p,enemy,log}
}
const hasBolt=g=>!!g.shots.length||g.fx.some(f=>f.kind==='ray')
const struck=(g,k,type)=>g.fx.some(f=>f.kind==='bruise'&&f.kindHit===type&&f.k===k)
let tested=0
for(const [k,[name]] of allies.entries()){
 const {g,p,enemy,log}=set(k)
 assert(action(k).label,name)
 assert.equal(isBolt(k),attacks.has(k),name)
 assert.equal(passive(k),walls.has(k),name)
 assert.equal(canOpen(k),!instant(k)&&!walls.has(k)&&!alliesOnly.has(k)&&!utility.has(k)&&k!==117,name)
 if(instant(k)){
  assert.equal(action(k).mode,'instant')
  enemy();g.place(k,2,2);assert.equal(hasBolt(g),false);assert.equal(g.plants.length,0);continue
 }
 const a=enemy(),b=enemy(126),c=enemy(94,0,1)
 g.fire(p)
 assert.equal(hasBolt(g),attacks.has(k),name)
 if(walls.has(k)||alliesOnly.has(k)||utility.has(k)){
  assert.equal(a.hp,a.max,name+' dealt unintended damage')
  if(k!==95)for(const m of [b,c])assert.equal(m.hp,m.max,name)
  if(walls.has(k))assert.equal(p.recoil,0,name)
 }
 assert(shellsTint[shells[k]],name)
 for(let event of ['bite','shot','block']){
  const {g,p,enemy,log}=set(k)
  if(k===117)g.changeForm(p,'sleep')
  const attacker=enemy(63)
  if(event==='bite')g.move(attacker,1/60)
  else if(event==='shot')g.enemyCast(enemy(550,15))
  else{p.shield=500;g.move(attacker,1/60)}
  assert(struck(g,k,event),name+' '+event)
  assert.equal(p.wound,event,name)
  assert.equal(p.hp===p.max,event==='block',name)
  assert(log.some(([s,id])=>s==='pHurt'&&id===k),name)
  if(event==='shot')assert.equal(attacker.hp,attacker.max)
  assert.equal(hasBolt(g),false,name)
 }
 tested++
}
assert.equal(tested,107)
for(const [id,r] of Object.entries(reach)){
 const k=Number(id)
 assert.equal(action(k).reach,r)
 const {g,p,enemy}=set(k)
 const m=enemy(r+1)
 g.fire(p);assert.equal(m.hp,m.max);assert(!m.stun&&p.recoil===0&&!hasBolt(g))
 m.x--;g.fire(p);assert(m.hp<m.max||m.stun,'range '+k);assert(!hasBolt(g))
 if(![88,89].includes(k)){
  const {g,p,enemy}=set(k),air=enemy(66,2)
  g.fire(p);assert.equal(air.hp,air.max,'aerial '+k)
 }
}
{
 const {g,p,enemy}=set(1)
 const a=enemy(),b=enemy(145),c=enemy(149),air=enemy(68,2),side=enemy(70,0,1)
 g.hurt(p,50,a)
 for(const m of [a,b])assert.equal(m.max-m.hp,stats[1][1])
 for(const m of [c,air,side])assert.equal(m.max,m.hp)
}
for(let k of [1,37,40,108]){
 const {g,p,enemy}=set(k),a=enemy()
 g.hurt(p,60,a,true)
 assert.equal(a.hp,a.max);assert.equal(a.slow,0);assert.equal(p.wound,'shot')
}
{
 const {g,p,enemy}=set(87),a=enemy(-82),b=enemy(-130),c=enemy(153)
 g.fire(p);assert.equal(a.max-a.hp,70);assert.equal(b.hp,b.max);assert.equal(c.hp,c.max)
}
{
 const {g,p}=set(42);p.poison=1
 for(let i=0;i<24;i++)g.tick(1/60)
 assert.equal(g.fx.filter(f=>f.kind==='bruise'&&f.kindHit==='poison').length,1)
}
console.log('OK 118 action profiles, 31 actual projectile users, 107 x 3 defender states, 8 distance boundaries, retaliation and poison')
