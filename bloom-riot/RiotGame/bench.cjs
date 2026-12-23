const {spawn}=require("node:child_process"),path=require("node:path"),fs=require("node:fs"),{pathToFileURL}=require("node:url")
const wait=ms=>new Promise(resolve=>setTimeout(resolve,ms))
let chrome=spawn(process.env.CHROME_PATH||'E:/Google/Google/Chrome/Application/chrome.exe',['--headless=new','--disable-gpu','--disable-background-networking','--disable-sync','--disable-extensions','--no-first-run','--no-default-browser-check','--user-data-dir='+path.resolve('test-bench-profile'),'--remote-debugging-port=0','--disable-component-update','--window-size=1280,720','about:blank'],{windowsHide:true,stdio:['ignore','ignore','pipe']})
let errors=[]
async function run(){
 let port=await new Promise(resolve=>{chrome.stderr.on('data',d=>{let m=/DevTools listening on ws:\/\/127.0.0.1:(\d+)/.exec(d.toString());if(m)resolve(m[1])})})
 let info=await (await fetch('http://127.0.0.1:'+port+'/json/list')).json()
 const ws=new WebSocket(info.find(x=>x.type==='page').webSocketDebuggerUrl)
 await new Promise(r=>ws.onopen=r)
 let n=0,pending=new Map()
 ws.onmessage=e=>{
 let v=JSON.parse(e.data)
 if(v.id)pending.get(v.id)(v.result)
 if(v.method==='Runtime.exceptionThrown'){console.log(v.params.exceptionDetails.exception?.description);errors.push(v.params.exceptionDetails)}
 }
 function cmd(method,params={}){return new Promise(r=>{pending.set(++n,r);ws.send(JSON.stringify({id:n,method,params}))})}
 async function ev(expression){let q=await cmd('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true});if(q.exceptionDetails)throw Error(q.exceptionDetails.exception?.description);return q.result.value}
 async function shot(name){
  await wait(200)
  let data=await ev('canvas.toDataURL("image/jpeg",.92)')
  fs.writeFileSync(name+'.jpg',Buffer.from(data.split(',')[1],'base64'))
  if(['scout','cause','search','giants','union','zombies','roles','parents'].includes(name)){
   let r=await ev("(()=>{const a=canvas.getBoundingClientRect();return {x:a.left,y:a.top,width:a.width,height:a.height,scale:1600/a.width}})()")
   let shot=await cmd('Page.captureScreenshot',{format:'jpeg',quality:93,clip:r,captureBeyondViewport:true})
   fs.writeFileSync(name+'View.jpg',Buffer.from(shot.data,'base64'))
  }
 }
 async function click(x,y){
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return [r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  for(let type of ['mouseMoved','mousePressed','mouseReleased'])await cmd('Input.dispatchMouseEvent',{type,x:a,y:b,button:'left',clickCount:1})
  await wait(93)
 }
 async function touch(type,x,y){
  let [a,b]=await ev('(()=>{let r=canvas.getBoundingClientRect();return [r.left+r.width*'+x+'/1600,r.top+r.height*'+y+'/900]})()')
  await cmd('Input.dispatchTouchEvent',{type,touchPoints:type==='touchEnd'?[]:[{x:a,y:b,id:1}]})
  await wait(100)
 }
 await cmd('Runtime.enable')
 await cmd('Page.navigate',{url:pathToFileURL(path.resolve(process.argv[2]||'../怒放前线.html')).href})
 for(let i=0;i<60;i++){await wait(125);if(await ev('document.getElementById("loading")===null && document.getElementById("game")!==null'))break}
 await wait(641)
 console.log('running benchmark');let out=await ev(`(()=>{
 let g=new Battle(26)
 window.testGame=g;match=g
 g.rocks=[];g.gold=[];g.deck=[0,3,4,6,23,57,84]
 for(let i=0;i<40;i++){g.energy=1000;g.place(g.deck[i%7],Math.floor(i/8),i%8)}
 g.launch()
 for(let i=0;i<80;i++){
   let e=g.spawn(8+i%32,i%5,610+(i*87)%915)
   e.hp=e.max=16000
   if(i%4===0)e.hp-=50
   if(i%5===0)e.hit=0
 }
 g.fx=[];for(let i=0;i<50;i++)g.effect(i%3===0?'explode':'ray',593+i*17,319+(i%5)*111,'#ff826c',.57,{s:50,k:7,ex:1072,ey:343+i*7})
 function batch(N){
  let start=performance.now()
  for(let i=0;i<N;i++){t+=1/60;for(let e of g.mobs)e.walk+=.09;if(typeof drawStage==="function")drawStage(g);else board(g);hot=[];hud(g)
   if(i%5===4)ctx.getImageData(0,0,1,1)}
  return (performance.now()-start)/N
 }
 const cold=batch(5);batch(60)
 const draws=[batch(20),batch(20),batch(20)]
 let begin=performance.now()
 for(let j=0;j<450;j++)g.tick(1/60)
 return {cold,draws,simMs:(performance.now()-begin)/450,remaining:[g.mobs.length,g.plants.length]}
 })()`)
 console.log(JSON.stringify(out))
 await cmd('Browser.close');ws.close()
}
run().catch(e=>{console.error(e);chrome.kill();process.exitCode=1})