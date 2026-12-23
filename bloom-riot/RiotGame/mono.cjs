const {trial}=require('./strategy.cjs')
const {canOpen,allies}=require('./battle')
let deck=allies.map((_,i)=>i).filter(canOpen)
for(let n=5;n<30;n++){
 let win=[],high=0,which
 for(let k of deck){
  for(let i of [0,1,2]){
   let a=trial(n,false,[k],i,210,30)
   if(a[0]==='win'){win.push(k);break}
   if(a[3]>high){high=a[3];which=k}
  }
 }
 console.log(n+1,win.join(',')||'-','best',which,high)
}
