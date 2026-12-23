const {Battle,foes,allies,stats,stages,focusPlans,instant,canOpen}=require('./battle')
function trial(n,elite=false,deck=focusPlans[n],plan=0,cap=270,fps=30){
 const g=new Battle(n,()=>{},elite,deck,deck.filter(k=>k>=107));g.sim=true
 let rows=[...new Set([...g.def[3]].map(Number))],ord=[...rows],mid=[1,3].filter(i=>rows.includes(i)),actions=[],lastCast=0
 if(plan%5===4)ord.sort((a,b)=>a-b)
 const put=(k,c,list=ord,lv=1)=>{if(g.deck.includes(k))list.forEach(r=>{actions.push([k,r,c,lv])})}
 const combat=deck.filter(k=>canOpen(k))
 let main=combat[0]??deck[0],mono=deck.length===1
 let sun=deck.find(k=>[2,67,68,69,70,73].includes(k)),mortar=deck.includes(6)?6:deck.includes(20)?20:combat[1]??main
 let chain=deck.includes(3)?3:combat[2]??main
 const alt=deck.find(k=>![main,chain,mortar].includes(k)&&canOpen(k)&&![1,37,41].includes(k))
 const v=plan%8
 if(mono){
  for(let j=0;j<8;j++)put(main,[1,0,2,3,4,5,6,7][j],ord,v===1?3:v===2?2:1)
 }else{
  if(v===3||v===6)put(mortar,2,mid)
  put(main,1)
  if(v===2)put(chain,3,mid)
  if(v===5)put(alt,4,mid)
  if(v===7)put(mortar,2,mid)
  put(sun,0,ord.slice(0,[3,2,2,1,3,1,0,3][v]))
  if(deck.includes(83))put(83,7,[2])
  put(mortar,2,mid)
  put(chain,3,mid)
  if(v===7)put(mortar,2,mid,2)
  put(alt,4,[0,2,4].filter(i=>ord.includes(i)))
  put(chain,3,ord)
  put(mortar,2,mid,2)
  put(alt,4,mid)
  if(!elite)put(mortar,2,ord)
  if(deck.includes(1))put(1,6)
  for(let j of [3,2])for(let c of [2,3,4,1])put(c===3?chain:c===2?mortar:c===1?main:alt,c,ord,j)
 }
 let placed=0
 function next(){
  if(!mono&&g.running&&g.buff<=0&&g.rage>=100&&g.lockout<=0&&(!g.boss||!g.boss.ward)&&(g.mobs.length>=5||g.boss))g.ult()
  if(mono&&g.mobs.length>=5&&g.rage>=100)g.ult()
  if(g.running&&deck.includes(5)&&g.cd[5]<=0&&g.energy>=allies[5][2]){
   let e=g.mobs.filter(e=>e.k!==7&&e.x<(v===6?670:760)).sort((a,b)=>a.x-b.x)[0]
   if(e){let c=Math.max(0,Math.round((e.x-180)/146));if(g.place(5,e.r,c))placed++}
  }
  if(g.running&&!mono&&g.energy>=125){
   for(let r of rows)if(!g.plants.some(p=>p.r===r&&p.c<=4&&canOpen(p.k))&&g.mobs.some(e=>e.r===r&&e.x<1210)){
    if(g.place(main,r,1)){placed++;return}
   }
  }
  while(actions.length){
   const [k,r,c,lv]=actions[0],p=g.plantAt(r,c)
   if(p&&p.lv>=lv){actions.shift();continue}
   if(!p&&g.plants.length>=g.limit){actions.shift();continue}
   if(g.rocks.includes(r*8+c)){if(g.clear(r*8+c))placed++;return}
   if(p?g.upgrade(p):g.place(k,r,c)){placed++;if(!p&&lv>1)continue;if(!p||p.lv>=lv)actions.shift()}
   return
  }
  let p=g.plants.filter(p=>canOpen(p.k)&&p.lv<3).sort((a,b)=>a.lv-b.lv)[0]
  if(p){if(g.upgrade(p))placed++}
  else if(g.plants.length<g.limit)for(let r of rows)for(let c of [1,2,3,4,0,5,6,7])if(!g.plantAt(r,c)&&g.place(combat[(r+c)%combat.length],r,c)){placed++;return}
 }
 for(let i=0;i<20;i++)next()
 g.launch()
 while(!g.result&&g.time<cap){
  for(let j=0;j<fps/2;j++)g.tick(1/fps)
  if(!g.result)next()
 }
 return [g.result||'timeout',g.hp,g.wave,g.kills,Math.round(g.time),g.loss,placed,Math.round(g.energy)]
}
module.exports={trial}
if(require.main===module){
 for(let i=+process.argv[2]||0;i<30;i++){
  const log=[]
  for(let elite of [false,true]){
   let hits=[],best=[null,0,0]
   for(let j=0;j<8;j++){
    let a=trial(i,elite,focusPlans[i],j)
    if(a[0]==='win')hits.push(j)
    if(a[1]>best[1]||a[1]==best[1]&&a[2]>=best[2])best=a
   }
   log.push((hits.join('')||'FAIL')+' '+best.slice(1,6).join('.'))
  }
  console.log(i+1,log.join(' | '))
 }
}
