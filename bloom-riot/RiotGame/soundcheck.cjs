const assert=require('node:assert/strict'),fs=require('node:fs')
const {bloomScore,rotScore,lordScore,soundRate,renderCue,patches}=require('./sound.js')
const {Battle,bossNames,allies,foes,instant}=require('./battle.js')
assert.equal(bloomScore.length,allies.length);assert.equal(rotScore.length,foes.length+bossNames.length-1)
assert.equal(lordScore.length,12)
const record=new Map()
for(let [list,events] of [[bloomScore,['plant','perform','impact','pHurt']],[rotScore.concat(lordScore),['zEnter','zSkill','zAttack','zDown']]]){
 for(let event of events){
  let floor=Infinity,peak=0,n=0
  const unique=new Set()
  for(let [i,p] of list.entries()){
   if((event==='plant'||event==='pHurt')&&instant(i))continue
   assert(patches[p[0]])
   const s=renderCue(event,i)
   let energy=0
   for(let x of s){assert(Number.isFinite(x));energy+=x*x;peak=Math.max(peak,Math.abs(x))}
   const rms=Math.sqrt(energy/s.length);floor=Math.min(floor,rms)
   assert(rms>.018&&peak<=.85)
   const str=Buffer.from(s.buffer,0,s.byteLength).toString('base64')
   assert(!unique.has(str),'duplicate '+event+i);unique.add(str)
   n++;record.set(event+i,s)
  }
  console.log(event,n,'unique','quietest RMS',floor.toFixed(3),'peak',peak.toFixed(3))
 }
}
const fired=[]
const g=new Battle(0,(...a)=>fired.push(a),false,[0,36,6,5])
g.energy=5000;g.place(0,1,2);g.launch()
const enemy=g.spawn(0,1,g.plants[0].x+63);g.move(enemy,.01);g.fire(g.plants[0]);g.place(5,1,2)
g.enemyCast(g.spawn(36,3));g.spawn(7,2);g.bossTurn(g.boss);g.bossStrike()
for(let [name,id] of [['plant',0],['pHurt',0],['perform',0],['perform',5],['zEnter',0],['zAttack',0],['zSkill',36],['zSkill',7],['zAttack',7]]){
 assert(fired.some(a=>a[0]===name&&a[1]===id),name+id)
}
const demo=['perform0','perform12','perform3','perform4','perform27','perform48','perform57','perform78','perform89','perform107','perform116','pHurt40','pHurt46','pHurt42','zEnter0','zAttack0','zAttack1','zAttack15','zSkill36','zSkill42','zAttack43']
let pcm=Buffer.alloc(soundRate*2*15)
let t=.24
for(let key of demo){
 let seq=record.get(key)
 for(let i=0;i<seq.length;i++){
  let at=(Math.floor(t*soundRate)+i)*2
  if(at<pcm.length-2)pcm.writeInt16LE(Math.min(31000,Math.max(-31000,pcm.readInt16LE(at)+Math.round(28100*seq[i]))),at)
 }
 t+=.68
}
const h=Buffer.alloc(44);h.write('RIFF');h.writeUInt32LE(36+pcm.length,4);h.write('WAVEfmt ',8)
h.writeUInt32LE(16,16);h.writeUInt16LE(1,20);h.writeUInt16LE(1,22);h.writeUInt32LE(soundRate,24)
h.writeUInt32LE(soundRate*2,28);h.writeUInt16LE(2,32);h.writeUInt16LE(16,34);h.write('data',36)
h.writeUInt32LE(pcm.length,40);fs.writeFileSync('音效试听.wav',Buffer.concat([h,pcm]))
console.log('combat events, skill cues and preview OK')
