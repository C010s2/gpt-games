// Grain and modal synthesis. Bark snaps, bowstring twangs, water, ice chips and
// scrapes use separate excitations, envelopes, resonances and early reflections.
function foleyLayer(out,event,id,theme,seed){
 let sr=24000,rnd=()=>{seed=(Math.imul(seed,1664525)+1013904223)|0;return seed/2147483648}
 const nz=(at,len,hz,width,amp,shape=0,sweep=0)=>{
  const offset=Math.floor(at*sr),n=Math.min(Math.ceil(len*sr),out.length-offset)
  let low=0,band=0,damp=Math.min(1.12,width/hz),a=Math.min(.86,2*Math.sin(Math.PI*hz/sr)),s=sweep/n
  for(let i=0;i<n;i++){
   const t=i/n
   low+=a*band
   const high=rnd()-low-damp*band
   band+=a*high
   const env=shape===1?4*t*(1-t):shape===2?Math.min(1,i/31)*(1-t)**5:Math.min(1,i/23)*(1-t)**2
   out[offset+i]+=band*env*amp
   a=Math.min(.91,Math.max(.001,a+s))
  }
 }
 const mode=(at,hz,len,amp,fall=1)=>{
  let offset=Math.round(sr*at),n=Math.min(Math.ceil(sr*len),out.length-offset),phase=0
  let delta=Math.PI*2*hz/sr,change=fall**(1/n),level=amp,decay=.004**(1/n)
  for(let i=0;i<n;i++){
   phase+=delta;delta*=change
   out[offset+i]+=Math.sin(phase)*level*Math.min(1,i/24);level*=decay
  }
 }
 function body(at,f,v){
  mode(at,f*1.7,.173,v,.32);mode(at+.005,f,.245,v*.84,.55)
  nz(at,.083,450,365,.52*v,2,-.077)
 }
 function ticks(at,num,span,center,amp){
  for(let i=0;i<num;i++){
   let p=(1+rnd())*.5
   nz(at+p*span,.009+.023*(1+rnd()),center*(1+.39*rnd()),center*.61,amp*(1-p*.71),2)
  }
 }
 function ring(at,hz,v,metal=false){
  let over=metal?[1,1.51,2.23,2.82,3.12,4.16]:[1,2.69,4.77,6.44]
  over.forEach((r,j)=>mode(at+.0008*j,r*hz*(1+rnd()*.007),(metal?.51:.21)/(1+j*.26),v/(1+.26*j),.992+rnd()*.018))
 }
 function twang(at,hz,v){
  let n=Math.round(sr/hz),tab=new Float32Array(n)
  for(let i=0;i<n;i++)tab[i]=rnd()
  let offset=Math.round(at*sr),dur=Math.round(sr*.36)
  for(let j=0;j<dur&&j+offset<out.length;j++){
   let a=j%n
   tab[a]=.491*(tab[a]+tab[(a+1)%n]);out[j+offset]+=tab[a]*v*(1-j/dur)**2
  }
 }
 function puddle(t,v){
  nz(t,.137,1180,1260,.35*v,0,-.15);ticks(t,17,.123,2500,.197*v)
  for(let i=0;i<7;i++){let u=(rnd()+1)*.5;mode(t+u*.161,255+u*995,.064,.42*v,1.95)}
 }
 function glass(t,v){
  ring(t,995+id*4,.295*v,true)
  for(let j=0;j<8;j++){
   const u=(1+rnd())*.5;mode(t+.124*u,1700+1300*rnd(),.16+u*.198,(1-u*.73)*v*.29,.985)
  }
  ticks(t,11,.117,3515,.23*v)
 }
 function breath(t,len,f,gain){
  let phase=0,pitch=f,lo=0,drift=0,form=[0,0,0],prev=[0,0,0],offset=Math.floor(sr*t)
  const coef=[376+id*2.3,838+id*4,1720-id*8].map(h=>1.928*Math.cos(h*Math.PI*2/sr))
  for(let i=0;i<len*sr&&offset+i<out.length;i++){
   let u=i/(len*sr)
   drift=.998*drift+.016*rnd()
   pitch=f*(1.27-.61*u+.065*Math.sin(i*.0013)+drift)
   phase+=pitch/sr;phase-=Math.floor(phase)
   let x=Math.max(0,1-phase*3.3)**2+.083*rnd()
   lo+=(x-lo)*.08;x-=lo
   let y=0
   for(let j=0;j<3;j++){let v=x+coef[j]*form[j]-.933*prev[j];prev[j]=form[j];form[j]=v;y+=v*(1+.19*j)}
   out[offset+i]+=gain*Math.tanh(y*.13)*Math.sin(Math.PI*u)**.8
  }
 }
 const z=event[0]==='z',contact=event==='impact',boss=z&&(id===7||id>=40)
 const mat=z?'':(typeof signatures!=='undefined'?signatures:require('./combat-art.js').signatures)[id][0]
 let amount=z?.2:contact?0:event==='plant'?.095:({logic:.38,arc:.29,time:.33,star:.29,void:.27,light:.26,sound:.25})[mat]||.102
 if(z&&event==='zSkill')amount=.43
 for(let i=0;i<out.length;i++)out[i]*=amount
 const tone=95+(id*29)%78
 if(event==='pHurt'){
  const shell=(typeof shells!=='undefined'?shells:require('./combat-art.js').shells)[id]
  const start=.009+id%5*.003
  body(0,tone,.54)
  if(['bubble','acid','splash','sponge','nectar','honey','pod'].includes(shell)){
   puddle(start,.73);mode(start*2,200+tone,.135,.385,2.1)
  }else if(['steel','coin','chain','stone'].includes(shell)){
   ring(start,tone*3.07,.33,true);nz(.003,.067,1540,922,.45,2)
  }else if(['shard','resin'].includes(shell)){
   glass(start,.76);ticks(.003,13,.071,3100,.43)
  }else if(['paper','seal','leaf','petal','feather','husk'].includes(shell)){
   nz(.002,.119,2770,2140,.44,1,-.32);ticks(start,17,.096,2390,.36)
  }else if(['ember','bolt','coal','star'].includes(shell)){
   ticks(start,22,.123,1870,.33);nz(.003,.108,796,533,.51,2,-.08)
  }else if(['time','rune','pulse','glow','void'].includes(shell)){
   ring(.007,tone*4,.21);mode(start*2,tone*6,.117,.28,.42)
  }else{
   ticks(.004,12,.053,1630,.42);body(start*2,tone*1.83,.36)
   if(shell==='quill'||shell==='thread')twang(.012,2*tone,.38)
  }
 }else if(event==='plant'){
  body(.006,tone,.31);ticks(.012,14,.101,1260,.39);nz(.011,.173,2190,2180,.32,1,-.32)
  ring(.057,240+(id*67)%502,.095)
 }else if(z){
  const armor=[1,5,11,16,26,29,32,34].includes(id)
  if(event==='zEnter'){
   nz(0,.36,390,317,.195,1,.062)
   breath(.04,boss?.71:.29+(id%5)*.037,(boss?39:57)+(id*5)%33,.72)
   if(armor)ring(.014,tone*2,.165,true)
   if(boss)body(0,59,.77)
  }else if(event==='zDown'){
   body(.01,tone,.32);ticks(.016,12,.15,1235,.4)
   if(armor)ring(.083,tone*2,.21,true)
   else nz(.035,.163,620,488,.29,1,-.125)
  }else if(event==='zAttack'){
   if(boss||id===15||id===20){body(.034,61,1.07);nz(.025,.561,330,321,1.3,0,-.061);ticks(.068,23,.213,1810,.55)}
   else if(armor){body(.03,91,.68);ring(.024,tone*2.45,.46,true);ticks(.036,6,.093,3920,.32)}
   else if([0,3,6,8,17,21,22,35,37].includes(id)){
    breath(0,.24,78,.48);ticks(.051,17,.055,1600,.63);puddle(.069,.53);body(.051,tone,.38)
   }else{nz(0,.115,1700,1364,.46,1,-.28);ticks(.046,8,.069,2650,.48);body(.058,tone,.6)}
  }else{
   if(id===36||id===42)glass(.127,1.25)
   else if([19,25,33,37,44].includes(id))puddle(.069,.89)
   else if(id===39||id===24||id===31){ring(.044,447,.25);ring(.207,668,.28)}
   else{breath(.038,.311,88+id,.48);nz(.07,.272,421,284,.242,1,.16)}
  }
 }else if(contact){
  body(0,tone,.63)
  if(mat==='frost'||mat==='prism')glass(.004,.86)
  else if(mat==='steel'||mat==='chain')ring(.012,412,.24,true)
  else if(mat==='venom'||mat==='water')puddle(.011,.88)
  else if(mat==='paper'||mat==='seal'){ring(.011,314,.27);ticks(.007,10,.05,2714,.35)}
  else if(mat==='flame'||mat==='arc')ticks(.009,14,.108,2110,.55)
  else ticks(.01,6,.061,965,.43)
 }else if([5,6,93,101,104,111].includes(id)){
  nz(0,.138,1880,1270,.56,1,-.32);body(.042,77,1.3)
  nz(.039,.44,415,320,.98,0,-.08);ticks(.09,21,.29,1570,.44)
  if(id===111)glass(.113,1.3)
  if(id===6)ring(.064,580,.19,true)
 }else switch(mat){
 case 'pierce':case 'thorn':
  twang(.002,130+(id*53)%290,.62);nz(.019,.125,2510,2200,.34,1,-.49)
  ring(0,tone*2,.16)
  if(id===12||id===13)for(let j=1;j<=(id===12?3:1);j++){twang(j*.048,225+j*36,.41);ring(.048*j,tone*3,.156)}
  break
 case 'steel':case 'chain':
  nz(0,.085,1270,989,.36,1,.26);ring(.044,tone*2.77,.33,true);body(.05,tone,.47)
  if(mat==='chain')for(let i=1;i<=4;i++)ring(.041+i*.034,tone*(3.24+i*.29),.135,true)
  break
 case 'water':case 'venom':puddle(.013,.95);if(mat==='venom'){nz(.027,.247,3920,2400,.29);mode(.042,318,.22,.21,.49)}break
 case 'frost':case 'prism':glass(.012,.91);nz(0,.168,3381,2823,.26,1,-.6);break
 case 'arc':
  for(let i=0;i<5;i++){let j=.032*i;mode(j,tone*4,.064,.25,.17);nz(j,.041,2740,2535,.73,2,-.61)}
  body(.019,91,.39);break
 case 'flame':
  nz(0,.174,721,620,.87,1,-.153);ticks(.016,28,.16,2210,.36);body(.021,tone,.44);break
 case 'wing':case 'sound':case 'void':
  nz(0,.243,725,510,.4,1,.36);nz(.072,.249,1980,940,.26,1,-.43)
  if(mat==='sound')ring(.089,tone*3,.214,true)
  if(mat==='void')mode(.04,98,.34,.38,.37)
  break
 case 'paper':case 'seal':
  ticks(.002,21,.108,3280,.319);nz(0,.103,2405,2110,.253,1,-.21)
  body(.092,142,.45);ring(.096,tone*2.42,.27);break
 case 'time':case 'logic':
  ring(0,tone*5,.135);ring(.089,tone*4,.17)
  if(mat==='time')nz(.07,.252,2190,1812,.16,1,-.38)
  break
 case 'swarm':for(let j=0;j<3;j++){mode(.026*j,219+j*51,.34,.173,1.25);nz(j*.057,.182,630,395,.32,1,.2)}break
 default:twang(.006,tone*3,.24);ring(.018,tone*3,.14);ticks(.009,5,.163,1510,.094)
 }
 // Short, unequal early reflections fix the sound to the same scene.
 for(let i=913;i<out.length;i++)out[i]+=.117*out[i-418]-.084*out[i-913]
}
if(typeof module!=='undefined')module.exports=foleyLayer
