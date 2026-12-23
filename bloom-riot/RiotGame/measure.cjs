const {trial}=require('./strategy.cjs')
const {focusPlans}=require('./battle')
for(let n=+process.argv[2]||0;n<30;n++){
 let ok=[false,true].map(e=>Array.from({length:8},(_,i)=>i).filter(i=>trial(n,e,focusPlans[n],i,220,60)[0]==='win').join('')||'-')
 console.log(n+1,...ok)
}
