const assert=require('node:assert/strict')
const {Battle,LORD,canOpen,endlessStats,endlessWave,roundOf,waveOf,foes,allies}=require('./battle')
const fs=require('node:fs')
const eq=(a,b)=>assert(Math.abs(a-b)<1e-6,a+' != '+b)
function at(w){
 const g=new Battle(30,()=>{},false,undefined,[],()=>.34)
 g.wave=w-1;g.prepare();g.launch();g.region=-1;g.mod="plain"
 return g
}
function add(g,k,r=2,c=0){
 g.root(k,r,c)
 return g.plants.at(-1)
}
{
 const g=new Battle(30),support=[1,2,38,41,43,44,45]
 assert(!support.some(canOpen))
 assert(!g.changeDeck(support.slice(1))&&!g.changeDeck([1,1,2,3,4,5,6]))
 assert(!g.changeDeck([1,2,38,41,43,44,117]))
 assert(g.changeDeck(support));g.launch()
 assert(g.running&&!g.plants.length&&!g.changeDeck(support))
 g.wave=5;g.intermission()
 assert(g.changeDeck([...support].reverse()));g.launch()
 assert(g.running&&g.wave===6&&!g.plants.length)
}
const report=[]
let lastShare=0,prev=null
for(let r=1;r<=100;r++){
 let count=0,elite=0,chiefs=0,raiders=0
 for(let j=1;j<=5;j++){
  let w=(r-1)*5+j
  const stats=endlessStats(w),list=endlessWave(w)
  assert.equal(roundOf(w),r);assert.equal(waveOf(w),j)
  if(prev){
   assert(stats.hp>prev.hp&&stats.attack>prev.attack&&stats.plant>prev.plant)
   assert(stats.hp-prev.hp>stats.attack-prev.attack&&stats.attack-prev.attack>2*(stats.plant-prev.plant))
  }
  prev=stats
  assert.equal(list.length,stats.count+stats.marching+stats.bosses)
  assert(list.every((a,i)=>a.r>=0&&a.r<=4&&foes[a.k]&&(!i||a.at>=list[i-1].at)))
  const full=list.filter(e=>e.k===7&&!e.marching)
  assert.equal(full.length,j===5?(r>=8?3:r>=4?2:1):0)
  assert.equal(new Set(full.map(e=>e.form)).size,full.length)
  assert(list.filter(a=>a.k===7).every(a=>Number.isInteger(a.form)&&a.form>=0&&a.form<6))
  const moving=list.filter(e=>e.marching)
  if(r<6)assert(!moving.length)
  if(r>=9)assert(moving.length)
  assert.equal(list.filter(e=>e.elite).length,Math.round(stats.count*stats.eliteRate))
  count+=stats.count;elite+=list.filter(e=>e.elite).length;chiefs+=full.length;raiders+=moving.length
 }
 assert(elite/count>=lastShare)
 lastShare=elite/count
 if([1,4,6,8,9,10,12,18,100].includes(r))report.push('Round '+r+' elite '+elite+'/'+count+' bosses '+chiefs+' marching '+raiders)
}
{
 const g=new Battle(30,()=>{},false,undefined,[],()=>.31)
 const p=add(g,0),geo=g.region
 p.lv=2;p.hp=89
 g.launch()
 const arrival=g.roundPlan.map(w=>w.map(e=>[e.k,e.form]))
 for(let j=1;j<=5;j++){
  assert.equal(g.wave,j)
  assert.deepEqual(g.queue.filter(e=>e.k!==LORD).map(e=>[e.k,e.form]),arrival[j-1])
  g.queue=[]
  const live=g.spawn(0,0);live.v=0
  for(let i=0;i<121;i++)g.tick(1/60)
  assert(g.running&&g.region===geo&&g.wave===j)
  g.hit(live,1e6,7);g.tick(1/60)
  if(j<5){
   assert(!g.between&&g.running&&!g.changeDeck(g.deck))
   for(let i=0;i<100&&g.wave===j;i++)g.tick(1/60)
  }
 }
 assert(!g.running&&g.between&&g.region!==geo)
 assert(g.changeDeck([7,1,2,3,4,5,6]))
 assert(!g.deck.includes(p.k)&&g.plants[0]===p&&p.lv===2&&p.hp===89)
 g.launch()
 assert.equal(g.wave,6);assert.equal(g.waveInRound,1);assert.equal(g.round,2)
 assert.equal(g.roundTime,0)
}
for(const w of [1,5,6,21,50,100]){
 const g=at(w),s=endlessStats(w)
 const p=add(g,1),a=g.spawn(0,2,p.x+60)
 eq(a.hp,Math.round(foes[0][1]*s.hp))
 g.move(a,1/60)
 eq(p.max-p.hp,48*s.attack)
 eq(a.max-a.hp,37*s.plant)
 const q=add(g,38,0),shooter=g.spawn(15,0)
 g.enemyCast(shooter)
 eq(q.max-q.hp,94*s.attack)
 const giant=g.spawn(5,3,700)
 g.hit(giant,100,3)
 eq(giant.max-giant.hp,100*s.plant)
 const doc=add(g,77,1);doc.hp=1;g.fire(doc);eq(doc.hp,72)
 const income=add(g,2,4),cash=g.energy;g.fire(income);eq(g.energy-cash,32)
 const b=g.spawn(5,3,715)
 giant.share=4;giant.partner=b;g.hit(giant,100,3)
 eq(b.max-b.hp,45*s.plant)
 giant.share=0;giant.debt=.01;giant.owed=0;const hp=giant.hp
 g.hit(giant,100,3);g.move(giant,.02);eq(hp-giant.hp,150*s.plant)
}
{
 const g=at(40),p=add(g,45)
 g.queue=g.queue.filter(a=>a.k===7)
 for(let i=0;i<190;i++)g.tick(1/60)
 const [a,b,c]=g.bosses
 assert.equal(g.alerts.length,3)
 assert.deepEqual(g.alerts.map(v=>v.owner.form),[1,2,3])
 b.ward=0;g.hit(b,b.max*.56/g.scaling.plant,3)
 assert(b.phase===1&&b.ward>0&&a.phase===0&&c.phase===0)
 g.hit(b,1e8,3)
 assert.equal(g.bosses.length,2);assert.equal(g.alerts.length,2)
 assert(!b.alert&&a.alert&&c.alert)
 g.bossStrike(c.alert);assert(!c.alert&&a.alert)
 eq(p.max-p.hp,115*g.scaling.attack)
 g.hit(a,1e8,4)
 assert(g.boss===c&&!g.alert&&!g.between&&g.running)
}
{
 const g=at(50),entry=g.queue.find(a=>a.marching)
 const p=add(g,0,1),wall=add(g,38,3)
 const m=g.spawn(7,3,640,false,{...entry,form:0})
 g.fire(p);assert(!g.shots.length)
 g.move(m,.2);assert(m.x<640)
 const x=m.x;g.stop(m,1);g.move(m,.2);assert.equal(m.x,x)
 m.stun=0;m.x=wall.x+70;m.ability=0;g.move(m,.02)
 eq(wall.max-wall.hp,118*g.scaling.attack)
 assert(m.alert&&!g.boss);g.hit(m,1e8,3)
 assert(!g.alert)
}
// A real run without extra resources, wave skips or unlocked unions.
{
 const deck=[4,7,18,10,8,2,53],rows=[2,1,3,0,4],cols=[1,0,2,3,4,5,6,7]
 let seed=234
 let crownSeed=7
 const g=new Battle(30,()=>{},false,deck,[],()=>((seed=Math.imul(seed,1664525)+1013904223>>>0)/4294967296),()=>((crownSeed=Math.imul(crownSeed,1664525)+1013904223>>>0)/4294967296))
 g.sim=true
 function invest(){
  for(let lv=1;lv<=3;lv++)for(let j=0;j<8;j++){
   const c=cols[j]
   for(const r of rows){
    const k=g.wave>=5?g.deck[(j===1?5:(r+j)%5)]:j===1?2:j===7?53:deck[(r+j)%5]
    const p=g.plantAt(r,c)
    if(!p){
     if(g.cd[k]>.001)continue
     return g.place(k,r,c)
    }
    if(p.lv<lv)return g.upgrade(p)
   }
  }
  return false
 }
 let multi=false,march=false
 for(let i=0;i<3000&&!g.result;i++){
  if(!g.running){if(g.wave>=5)g.changeDeck([3,6,19,23,53,2,7]);while(invest()){}g.launch()}
  if(g.lord&&g.lord.age>1||g.mobs.length>4&&!g.omen||g.boss&&!g.boss.ward)g.ult()
  invest()
  for(let j=0;j<15&&g.running;j++)g.tick(1/30)
  if(g.bosses.length>1)multi=true
  if(g.mobs.some(e=>e.marching))march=true
 }
 assert(multi&&march&&g.wave>=29)
 report.push('Seeds 234 and 7, opening deck '+deck.map(k=>allies[k][0]).join('/')+', then '+g.deck.map(k=>allies[k][0]).join('/')+', reached '+g.round+' / '+g.waveInRound+' in '+Math.round(g.time)+' seconds, '+g.kills+' kills')
}
report.push('OK 500 wave schedules, stats, 5-wave rounds, deck swap, independent bosses, actual run')
fs.writeFileSync('endless.log',report.join('\n')+'\n')
console.log(report.join('\n'))
