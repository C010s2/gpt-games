// Offline simulation and save migration for the hidden union.
const fs=require('node:fs'),vm=require('node:vm'),assert=require('node:assert/strict')
const {Battle,LORD,SLAYER:S,divineReady,unions,allies,foes,snapshotBattle,restoreBattle}=vm.runInNewContext(
 fs.readFileSync('battle.js','utf8').replace('/*contact-binary*/',[...fs.readFileSync('contact.wasm')].join(','))+
 '\n'+fs.readFileSync('endless-save.js','utf8')+
 '\n;({Battle,LORD,SLAYER,divineReady,unions,allies,foes,snapshotBattle,restoreBattle})')
const fused=unions.map(u=>u.k)
assert.equal(fused.length,10)
assert.equal(divineReady(fused,4095),true)
for(const k of fused)assert(!divineReady([...fused.filter(i=>i!==k),S,S],4095))
for(let j=0;j<12;j++)assert(!divineReady(fused,4095^(1<<j)))
assert(!new Battle(30,()=>{},false,[S],fused).deck.includes(S))
const rng=()=>.45
const game=()=>{
 const g=new Battle(30,()=>{},false,[S,0,1,2,3,4,5],[S,...fused],rng,rng)
 g.rocks=[];g.gold=[];g.launch();g.queue=[{at:999,k:0,r:2}];g.energy=15000;g.mod='plain'
 assert(g.place(S,2,2));assert.equal(g.energy,10000);assert.equal(g.cd[S],65)
 assert.equal(g.divine.chainMax,10000);assert.deepEqual([...g.divine.chains],[10000,10000,10000,10000])
 return g
}
const step=(g,n)=>{for(let i=0;i<n;i++)g.tick(1/60)}
const resume=g=>restoreBattle(JSON.parse(JSON.stringify(snapshotBattle(g))),()=>{},rng,rng)
const near=(a,b)=>assert(Math.abs(a-b)<1e-6,a+' != '+b)
{
 const g=game(),p=g.divine
 assert(!g.upgrade(p));near(p.lv,1);near(g.energy,10000)
 for(let r=0;r<5;r++)for(let c=0;c<8;c++){
  const covered=r>=1&&r<=3&&c>=1&&c<=3
  assert.equal(g.plantAt(r,c),covered?p:undefined)
  if(covered)assert(!g.place(0,r,c))
 }
 const h=resume(g)
 assert(h.plantAt(3,3)===h.divine&&h.plantAt(1,1)===h.divine)
 g.sell(p);g.cd[S]=0
 g.energy=4999;assert(!g.place(S,2,2));assert.equal(g.energy,4999);assert.equal(g.cd[S],0);g.energy++
 for(const [r,c] of [[0,1],[4,4],[1,7],[2,0]])assert(!g.place(S,r,c))
 g.rocks=[9];assert(!g.place(S,2,2));g.rocks=[]
 g.root(1,3,3);assert(!g.place(S,2,2));assert.equal(g.energy,5000)
 assert(g.place(S,3,6));assert.equal(g.energy,0)
 assert.equal(g.plantAt(4,7),g.divine)
}
{
 // Five lanes get one tick each, including the three covered by one large boss.
 const g=game(),p=g.divine
 const rows=[0,1,2,3,4].map(r=>g.spawn(11,r,1350))
 rows.push(g.spawn(7,2,1430));step(g,1)
 for(const e of rows)near(e.hp,e.max*.965)
 g.changeForm(p,'sleep')
 for(const r of [1,2,3]){
  const before=p.hp
  const b=g.spawn(0,r,p.x+219);g.move(b,1/60,0)
  if(r===2)assert(p.hp<before)
  else{near(p.hp,before);assert(p.chains[r===1?1:3]<p.chainMax)}
  near(b.x,p.x+219)
 }
 const lord=g.spawn(LORD,0,1250,false,{lordId:8})
 g.root(4,0,1);g.root(0,4,2);const middle=g.plantAt(2,2)
 lord.columns=[1,2,3];g.pulseLaw(lord)
 assert(g.plantAt(4,1)?.k===4&&g.plantAt(0,2)?.k===0)
 assert.equal(g.plantAt(1,1),middle);assert.equal(g.plantAt(3,3),middle)
}
{
 const g=game(),p=g.divine
 p.hold=true;g.cd[S]=0;assert(!g.place(S,1,6));g.root(0,0,0);g.root(1,0,1)
 const a=g.plants[1],wall=g.plants[2]
 const m=g.spawn(0,0,wall.x+67);m.v=0
 assert(g.terrified);step(g,60);near(m.hp,m.max);near(a.timer,.15)
 step(g,60);assert(!g.terrified);assert(m.hp<m.max||g.shots.length)
 const left=g.energy
 g.sell(p);assert(!g.vortex&&!g.divine);assert.equal(g.energy,left)
}
{
 const g=game(),p=g.divine
 p.hold=true;g.root(2,1,0)
 const a=g.spawn(11,2,1300),b=g.spawn(26,2,1095)
 a.v=b.v=0;a.shield=999999;step(g,114);assert(!g.terrified);near(a.hp,a.max);near(b.hp,b.max)
 const d=g.spawn(10,2,1280),c=g.spawn(0,4,1330);d.v=0;step(g,1)
 assert.equal(p.form,'beam')
 for(const m of [a,b,d])near(m.hp,m.max*.965)
 near(c.hp,c.max*.965);assert.equal(a.plates,6);assert.equal(a.shield,999999)
 const h=resume(g);assert(h.divine===h.plants[0]&&h.divine.hold)
 const timer=h.plants[1].timer
 step(h,598);assert(h.terrified);near(h.plants[1].timer,timer)
 step(h,1);assert.equal(h.divine.form,'sleep');assert(!h.terrified)
 step(h,599);assert.equal(h.divine.form,'sleep');step(h,1);assert.equal(h.divine.form,'watch')
}
{
 const g=game(),p=g.divine
 g.root(0,1,0);g.root(2,0,0)
 const m=g.spawn(7,1,1380);m.ward=99;g.bossTurn(m)
 g.spawn(6,2,825);g.spawn(27,4,861);g.spawn(7,4,1251,false,{marching:true})
 step(g,1);assert.equal(p.form,'beam');near(m.hp,m.max*.965)
 g.hurt(p,1e8,null,true)
 assert.equal(p.form,'wrath');assert.equal(g.plants.length,3)
 assert(!g.alerts.length&&!g.bosses.length&&g.mobs.every(e=>e.hp===0))
 step(g,600);assert(!g.terrified);assert.equal(p.form,'sleep')
 assert.equal(g.kills,5);assert.equal(g.plants.length,3)
}
{
 const g=game(),p=g.divine
 const e=g.spawn(LORD,2,1300,false,{lordId:0})
 e.pulse=100;e.slam=100
 const x=e.x;g.hurt(p,50,e)
 assert.equal(p.form,'wrath');assert.equal(e.crush,10)
 let old=e.hp
 for(let i=0;i<599;i++){
  step(g,1);assert(e.taken<=e.max*.060001);assert(old-e.hp<=e.max*.020001);old=e.hp
 }
 near(e.x,x-e.v*.01*599/60)
 assert(e.hp>=e.max*.3999&&e.hp<e.max*.6)
 const h=resume(g)
 h.sell(h.divine);step(h,730);near(h.lord.hp,h.lord.max*.01)
 assert.equal(h.lord.crush,0);assert.equal(h.lord.sentence,0)
}
{
 const g=game(),p=g.divine
 g.changeForm(p,'sleep');p.insured=2
 const m=g.spawn(7,1,1441);g.bossTurn(m);g.spawn(27,2,1010);g.spawn(6,0,900)
 const l=g.spawn(LORD,4,470,false,{lordId:0})
 l.pulse=99;l.slam=99
 g.hurt(p,1e8,l);assert(!g.vortex&&p.hp>0)
 g.hurt(p,1e8,l);assert(g.vortex&&!g.divine&&!g.terrified)
 step(g,30);assert(m.infall&&m.x<1441)
 const h=resume(g),late=h.spawn(0,1,1420)
 step(h,250)
 assert(!h.vortex&&h.mobs.length===2&&h.mobs.includes(late))
 assert.equal(h.kills,4);assert(!h.bosses.length&&!h.alerts.length)
 assert(h.lord.x>470);near(h.lord.hp,h.lord.max*.82)
}
{
 const g=game()
 g.sell(g.divine);delete g.vortex;delete g.divine;g.cd.pop()
 g.deck=g.deck.filter(k=>k!==S);g.owned=fused
 const h=resume(g)
 assert.equal(h.cd.length,allies.length);assert.equal(h.cd[S],0)
 assert.equal(h.divine,null);assert.equal(h.vortex,null)
 h.owned.push(S);h.deck.push(S);assert(h.place(S,1,1))
}
{
 // Every enemy type enters from the wave queue, including those that split or revive.
 const g=game()
 g.hurt(g.divine,1,null,true)
 g.queue.unshift(...foes.map((_,k)=>({at:1,k,r:k%5,elite:true})))
 step(g,70)
 assert.equal(g.kills,foes.length);assert(!g.mobs.length&&!g.bosses.length&&!g.alerts.length)
 const h=resume(g)
 step(h,529);assert.equal(h.divine.form,'wrath')
 assert.equal(h.spawn(7,4,1400,false,{marching:true}).hp,0)
 step(h,1);assert.equal(h.divine.form,'sleep')
 assert(h.spawn(0,1).hp>0);assert.equal(h.kills,foes.length+1)
}
{
 const g=game()
 g.hurt(g.divine,1,null,true);g.queue=[]
 step(g,260)
 assert(g.wave>=2&&g.kills>0&&!g.mobs.length&&g.divine.form==='wrath')
}
{
 // A new sovereign has its own timer. Neither a summon nor a reload renews it.
 const g=game();g.wave=102
 g.hurt(g.divine,1,null,true);step(g,20)
 const l=g.spawn(LORD,2,1400,false,{lordId:10})
 assert.equal(l.crush,10);near(l.sentence,l.max*.99);assert.equal(g.kills,2)
 l.pulse=.01;step(g,1)
 assert.equal(g.kills,4);assert.equal(g.mobs.length,1);near(l.hp,l.max*.98)
 step(g,60)
 const b=g.spawn(LORD,4,1430,false,{lordId:1})
 assert.equal(b.crush,10);near(b.sentence,b.max*.99)
 assert(l.crush<9&&l.sentence<l.max*.99)
 const h=resume(g)
 for(const [i,e] of [l,b].entries()){
  near(h.lords[i].crush,e.crush);near(h.lords[i].sentence,e.sentence);near(h.lords[i].due,e.due)
 }
 step(h,519);assert.equal(h.divine.form,'sleep')
 near(h.lords[0].crush,20/60);near(h.lords[1].crush,81/60)
}
const report='OK divine gates, 3x3, 5000, no upgrades, five beams, collision, column law, one per board, fear, hold, true damage, 10s phases, continuous wrath, summons and late lords, royal caps, death, sale, resume and legacy save'
console.log(report);fs.writeFileSync('divine.log',report+'\n')
