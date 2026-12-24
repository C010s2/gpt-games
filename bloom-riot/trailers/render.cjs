// Offline trailer renderer. Node 22+, local Chromium, and the single-file build.
const fs=require('node:fs'),path=require('node:path'),{pathToFileURL}=require('node:url')
const {spawn}=require('node:child_process')
const [mode='proof',dir='renders',...args]=process.argv.slice(2)
const out=path.resolve(dir),first=Number(args[0]||0),end=Number(args[1]||288)
fs.mkdirSync(out,{recursive:true})
const chrome=spawn(process.env.CHROME_PATH||'chrome',['--headless=new','--mute-audio','--no-first-run','--disable-sync','--disable-background-networking','--disable-extensions','--disable-component-update','--user-data-dir='+path.join(out,'profile-'+mode+'-'+first),'--remote-debugging-port=0','--window-size=1920,1080','about:blank'],{windowsHide:true,stdio:['ignore','ignore','pipe']})
const wait=ms=>new Promise(r=>setTimeout(r,ms))
async function main(){
 const port=await new Promise((resolve,reject)=>{
  chrome.on('error',reject)
  chrome.stderr.on('data',s=>{const m=/DevTools listening on ws:\/\/127.0.0.1:(\d+)/.exec(s.toString());if(m)resolve(m[1])})
 })
 const tabs=await (await fetch('http://127.0.0.1:'+port+'/json/list')).json()
 const ws=new WebSocket(tabs.find(v=>v.type==='page').webSocketDebuggerUrl)
 await new Promise(resolve=>ws.onopen=resolve)
 let n=0
 const pending=new Map()
 ws.onmessage=e=>{
  const msg=JSON.parse(e.data)
  if(msg.id){const {resolve,reject}=pending.get(msg.id);pending.delete(msg.id);msg.error?reject(new Error(msg.error.message)):resolve(msg.result)}
  if(msg.method==='Runtime.exceptionThrown')console.error(msg.params.exceptionDetails)
 }
 const send=(method,params={})=>new Promise((resolve,reject)=>{pending.set(++n,{resolve,reject});ws.send(JSON.stringify({id:n,method,params}))})
 const ev=async expression=>{
  const q=await send('Runtime.evaluate',{expression,returnByValue:true,awaitPromise:true})
  if(q.exceptionDetails)throw Error(q.exceptionDetails.exception?.description||q.exceptionDetails.text)
  return q.result.value
 }
 await send('Runtime.enable')
 await send('Page.addScriptToEvaluateOnNewDocument',{source:'window.requestAnimationFrame=()=>0'})
 await send('Page.navigate',{url:pathToFileURL(path.resolve(__dirname,'..','怒放前线.html')).href})
 for(let i=0;i<140;i++){await wait(90);if(await ev("typeof atlas==='object'&&!document.querySelector('#loading')"))break}
 await ev(fs.readFileSync(path.join(__dirname,'film.js'),'utf8'))
 console.log('Ready',mode,await ev("trailer.info"))
 if(mode==='proof'){
  for(const b of args.length?args.map(Number):[3,12,20,29,38,44,51,60,66,75,85,93,102,109,120,133,141,152,158,161,166,171,181,190,199,211,221,231,240,249,259,266,273,283]){
   const u=await ev('trailer.still('+Math.round(b*25)+')')
   fs.writeFileSync(path.join(out,'beat'+b+'.jpg'),Buffer.from(u,'base64'));process.stdout.write(b+' ')
  }
 }else{
  const fd=fs.openSync(path.join(out,'roll-'+first+'.264'),'w')
  try{
   await ev('trailer.open()')
   const time=Date.now()
   for(let i=first*25;i<end*25;i+=20){
    const k=Math.min(20,end*25-i)
    const size=await ev('trailer.render('+i+','+k+')')
    for(let j=0;j<size;j+=192000){
     const b=await ev('trailer.bytes.slice('+j+','+(j+192000)+')')
     fs.writeSync(fd,Buffer.from(b,'base64'))
    }
    if((i-first*25)%400===0)console.log('beat',i/25,'time',((Date.now()-time)/1000).toFixed(1))
   }
   console.log('frames',await ev('trailer.close()'))
  }finally{fs.closeSync(fd)}
 }
 await send('Browser.close');ws.close()
}
main().catch(e=>{console.error(e);chrome.kill();process.exitCode=1})
