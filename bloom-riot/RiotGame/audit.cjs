const assert=require('node:assert/strict'),fs=require('node:fs')
const {Battle,allies,foes,xy,bossNames,instant,explosionRadii,contactEngine,affinity,unions,stats}=require('./battle')
const {signatures,materials}=require('./combat-art')
const wasm=contactEngine(fs.readFileSync('contact.wasm'))
assert(wasm)
const results=[],troubles=[]
function check(group,id,name,test){
 try {test();results.push([group,id,name,'OK'].join(' '))}
 catch(e){troubles.push(name+' '+e.message+' '+e.stack.split('\n').find(a=>a.includes('audit.cjs')));results.push(group+' '+id+' '+name+' FAIL')}
}
const ok=(v,n)=>assert.ok(v,n),eq=(a,b)=>assert(Math.abs(a-b)<.00001,a+' != '+b)
const unit=(k=0,n=15)=>{
 const g=new Battle(n,()=>{},false,[k,1,2,3,4,5,6],[...unions.map(u=>u.k)])
 g.mod='plain';g.region=-1;g.gold=[];g.rocks=[];g.wave=3;g.running=true;g.sim=false;g.energy=2000;g.queue=[{at:999,k:1,r:0}];g.contacts=wasm
 return g
}
function target(g,k=0,r=2,x=345,hp=5000){
 const m=g.spawn(k,r,x);m.hp=m.max=hp
 return m
}
function ally(g,k=0,r=2,c=0){
 g.root(k,r,c);return g.plants.at(-1)
}
function step(g,n){for(let j=0;j<n;j++)g.tick(1/60)}
function shoot(g,p){g.fire(p);for(let n=0;n<90&&g.shots.length;n++)g.shots=g.shots.filter(o=>g.updateShot(o,1/60))}
const dmg=m=>m.max-m.hp
for(let k=0;k<allies.length;k++)check('plant',k,allies[k][0],()=>{
 const g=unit(k),p=instant(k)?null:ally(g,k,2,k===117?1:0)
 let a=target(g),b=target(g,0,2,464),c=target(g,0,1,414),d=target(g,0,3,424)
 const f=()=>shoot(g,p),cast=()=>ok(g.place(k,2,1))
 const hp=()=>dmg(a)
 ok(signatures[k]&&materials[signatures[k][0]])
 switch(k){
 case 0:f();eq(hp(),39);break
 case 1:f();eq(hp(),0);g.hurt(p,42,a);eq(hp(),37);eq(dmg(b),0);ok(p.max>1000);break
 case 2:g.energy=0;f();eq(g.energy,32);break
 case 3:f();ok(hp()>0&&[b,c,d].filter(m=>dmg(m)>0).length===2);break
 case 4:f();ok(hp()>0&&a.slow>3);break
 case 5:cast();eq(hp(),480);eq(dmg(c),480);break
 case 6:f();ok(dmg(c)>0&&dmg(d)>0);break
 case 7:{let z=target(g,0,2,749),w=target(g,0,2,900);f();ok(hp()&&dmg(b)&&dmg(z)&&!dmg(w));break}
 case 8:c.k=2;f();eq(dmg(c),84);ok(c.ground);break
 case 9:f();ok(dmg(b)&&!hp());break
 case 10:a.shield=100;a.plates=5;f();ok(a.rust&&!a.shield&&!a.plates);break
 case 11:c.max=c.hp=10000;f();eq(dmg(c),220);break
 case 12:a.plates=6;f();eq(a.plates,2);break
 case 13:f();ok(!hp()&&dmg(c)&&dmg(d));break
 case 14:f();ok(hp()&&dmg(c)&&dmg(d));break
 case 15:a.k=8;p.x=838;p.c=4;a.x=997;ok(g.hidden(a));f();ok(a.x>997&&a.stun&&a.ground&&a.light);break
 case 16:a.x=1088;b.x=1234;f();ok(hp()>120);break
 case 17:a.venom=2;a.stacks=2;f();ok(a.burn&&!a.venom&&dmg(c));break
 case 18:f();f();f();f();eq(a.stacks,3);ok(a.venom);break
 case 19:f();ok(a.wet&&b.wet);break
 case 20:d.wet=5;a.wet=3;f();eq(hp(),174);ok(dmg(d));break
 case 21:a.wet=4;c.burn=3;f();ok(a.stun&&!c.burn&&dmg(c)>hp());break
 case 22:a.slow=2;f();ok(a.rust&&hp()>76);break
 case 23:f();ok(a.venom&&b.rust&&b.venom&&a.rust);break
 case 24:a.wet=2;f();ok(!a.wet&&c.burn&&hp()>dmg(c));break
 case 25:d.v=200;f();ok(dmg(d)&&!hp());break
 case 26:f();g.hit(a,9999,k);ok(c.burn&&dmg(c));break
 case 27:a.log=[1000];f();eq(a.x,1000);break
 case 28:ally(g,0,3);f();ok(a.r===3&&a.stun);break
 case 29:f();ok(a.stun&&b.stun&&!c.stun);break
 case 30:f();ok(c.r===a.r&&d.r===a.r);break
 case 31:c.k=10;c.x=1175;f();ok(c.light&&!g.hidden(c));break
 case 32:f();ok(a.x>345&&dmg(b));break
 case 33:b.hp=750;f();ok(a.x===464&&b.x===345&&hp()>127);break
 case 34:f();eq(c.x,a.x);ok(hp()&&dmg(c));break
 case 35:c.k=36;f();ok(c.silence);break
 case 36:f();p.muted=5;a.v=0;step(g,124);eq(hp(),92);break
 case 37:g.hurt(p,100,a);eq(hp(),74);break
 case 38:f();ok(p.shield);break
 case 39:a.hp=300;f();ok(a.hp<=0);break
 case 40:g.hurt(p,2000,a);ok(a.slow&&c.stun);break
 case 41:{let h=ally(g,2,2,1);g.enemyCast(target(g,15));ok(p.hp<p.max&&h.hp===h.max);break}
 case 42:g.energy=0;g.hurt(p,337);eq(g.energy,30);break
 case 43:{let x=ally(g,0,2,1);x.hp=10;g.hurt(p,2000);ok(x.hp>10&&a.stun);break}
 case 44:{let q=ally(g,0,1);g.hurt(q,100,null,true);eq(q.max-q.hp,40);break}
 case 45:ally(g,37,3);g.hurt(p,100);eq(p.max-p.hp,50);break
 case 46:g.hurt(p,900,a);ok(p.used&&p.hp===p.max&&a.x>345);break
 case 47:a.hp=951;f();ok(a.hp<=0);break
 case 48:a.v=0;f();g.hit(a,120,1);p.muted=7;step(g,245);eq(hp(),180);break
 case 49:f();g.mend(c,80);eq(dmg(c),80);break
 case 50:f();g.hit(a,9999,k);ok([b,c,d].filter(m=>dmg(m)).length===2);break
 case 51:g.rowLoss[2]=4;f();eq(hp(),44*2.4);break
 case 52:f();eq(hp(),0);eq(dmg(b),0);g.hit(a,91,0);eq(dmg(b),91*.45);break
 case 53:a.k=6;a.hp=3;f();ok(a.seal&&g.mobs.length===4);break
 case 54:{let x=ally(g,0,2,1);x.hp=15;f();g.hurt(x,901);eq(x.hp,x.max/2);break}
 case 55:f();eq(p.timer,.22);f();f();eq(p.timer,5.5);break
 case 56:a.k=14;f();g.enemyCast(a);eq(hp(),268);break
 case 57:a.wet=a.slow=2;f();eq(hp(),192);break
 case 58:b.shield=321;f();eq(dmg(b),398);break
 case 59:f();ok(hp()&&dmg(b));b.hp=0;f();eq(hp(),200);break
 case 60:g.mobs=[a];f();eq(hp(),122.5);break
 case 61:f();ok(!dmg(b));f();ok(dmg(b));break
 case 62:b.hp=300;f();ok(hp()>300);break
 case 63:f();eq(hp(),142);break
 case 64:d.x=225;f();ok(dmg(d)>dmg(a));break
 case 65:ally(g,1,3,0);ally(g,1,2,1);f();ok(dmg(c)&&dmg(d));break
 case 66:f();ok(a.silence);f();ok(!a.silence&&dmg(c));break
 case 67:g.rocks=[17,18];g.energy=0;f();eq(g.energy,52);break
 case 68:g.energy=101;f();eq(g.energy,101);g.energy=0;f();eq(g.energy,29);break
 case 69:g.energy=400;f();eq(g.energy,456);break
 case 70:g.hit(a,6000,1);g.energy=0;f();eq(g.energy,9);break
 case 71:a.hp=4;g.energy=0;f();ok(g.energy>foes[0][4]);break
 case 72:p.age=80;f();eq(hp(),23*2.75);break
 case 73:g.energy=0;f();f();eq(g.energy,22);g.wave++;f();eq(g.energy,44);break
 case 74:g.rageIce=6;f();ok(g.rage===8&&!g.rageIce);break
 case 75:g.loss=6;g.energy=0;f();eq(g.energy,53);break
 case 76:a.hp=500;f();ok(a.reward);break
 case 77:case 78:case 79:{
  const v=ally(g,0,k===78?0:2,1);v.hp=10;v.muted=v.poison=5;f()
  ok(v.hp>10);if(k===79)ok(!v.muted&&!v.poison&&v.clean);break}
 case 80:{let h=ally(g,1,2,1);f();ok(h.fast>0&&h.bonus===.24);break}
 case 81:p.c=1;p.x=400;ally(g,6,2,0);f();ok(dmg(b)>100);break
 case 82:{let q=ally(g,0,2,1);f();eq(q.shield,100);break}
 case 83:c.k=8;c.x=970;f();ok(c.light&&dmg(c)>0&&d.light);break
 case 84:ally(g,0,2,1);ally(g,1,2,2);f();ok(hp()>0&&dmg(b)>0);break
 case 85:{let h=ally(g,1,2,1);h.hp=7;p.shield=90;f();ok(h.hp>7&&p.hp===p.max-24&&p.shield===90&&hp()===94);break}
 case 86:{let h=ally(g,1,2,1);f();ok(h.shield&&c.light);break}
 case 87:b.x=142;f();eq(dmg(b),70);eq(hp(),35);break
 case 88:c.k=2;f();ok(c.ground&&c.r===2);break
 case 89:c.k=2;f();ok(c.ground&&a.stun&&d.stun);break
 case 90:f();ok(a.x>510&&a.stun);break
 case 91:c.k=15;f();ok(c.silence&&c.ability>5);break
 case 92:a.x=350;f();g.move(a,.01);a.x+=200;g.move(a,.01);ok(hp()>130);break
 case 93:{let flier=target(g,2,1,345);f();ok(dmg(c)&&dmg(d)&&!dmg(flier));break}
 case 94:a.k=2;a.haste=5;f();ok(!a.haste&&a.slow&&a.x>345);break
 case 95:f();ok(a.stun&&dmg(c));break
 case 96:a.k=3;f();eq(hp(),110);break
 case 97:cast();ok(a.stun&&c.stun);break
 case 98:a.shield=30;cast();ok(!a.shield&&a.silence&&c.seal);break
 case 99:cast();eq(a.r,3);break
 case 100:{let h=ally(g);h.hp=1;h.poison=2;g.rageIce=6;cast();ok(h.hp>100&&!h.poison&&!g.rageIce);break}
 case 101:a.burn=4;cast();ok(!a.burn&&hp()&&dmg(c));break
 case 102:{let h=ally(g);g.cd[4]=7;cast();ok(!h.timer&&h.fast);eq(g.cd[4],2);break}
 case 103:a.k=10;cast();ok(a.x>=780&&a.light);break
 case 104:a.wet=2;cast();ok(hp()>500&&dmg(c)>0);break
 case 105:a.k=6;cast();ok(a.seal&&g.safe[2]);break
 case 106:a.hp=4700;cast();eq(a.hp,4550);break
 case 107:f();ok(a.wet&&d.wet&&dmg(c)&&!b.wet);break
 case 108:g.hurt(p,100,a);f();ok(hp()>100&&p.hp===p.max);break
 case 109:f();ok(a.curse&&p.insured);break
 case 110:b.x=371;b.wet=b.burn=3;a.shield=5;f();ok(!a.shield&&dmg(b)>300);break
 case 111:f();ok(a.stun&&dmg(c));break
 case 112:g.energy=0;f();ok(g.rage===11&&g.energy===58);break
 case 113:a.log=[900];f();ok(a.x===900&&a.stun&&c.stun);break
 case 114:f();ok(a.venom&&a.rust);f();ok(a.burn&&dmg(c));break
 case 115:c.k=2;f();ok(c.ground&&c.light&&c.rust);break
 case 117:a.x=925;b.x=1145;c.x=815;d.x=825;step(g,1);ok(hp()>0&&dmg(b)>0&&dmg(c)>0&&g.terrified);g.hurt(p,1,a);ok(!c.hp&&!d.hp&&p.form==='wrath');break
 case 116:b.hp=b.max=6200;f();ok(a.debt&&b.seal&&a.share);break
 default:throw Error('Missing test')
 }
})
console.log('Plant scenarios',results.length,'issues',troubles)


for(let k=0;k<foes.length;k++)if(k!==7)check('zombie',k,foes[k][0],()=>{
 const g=unit(),p=ally(g,0),m=target(g,k,2,310),b=target(g,0,2,423)
 const bite=()=>g.move(m,.02),cast=()=>g.enemyCast(m),hit=(d=100,id=0)=>g.hit(m,d,id)
 switch(k){
 case 0:bite();eq(p.max-p.hp,48);break
 case 1:hit();eq(dmg(m),55);break
 case 2:bite();ok(p.hp===p.max&&m.x<310);break
 case 3:ok(m.v>75);bite();eq(p.max-p.hp,69);break
 case 4:b.hp-=100;cast();ok(dmg(b)<100);break
 case 5:bite();eq(p.max-p.hp,105);break
 case 6:hit(9000);ok(g.mobs.filter(x=>x.tiny).length===2);break
 case 8:case 10:m.x=1050;ok(g.hidden(m));m.light=4;ok(!g.hidden(m));break
 case 9:b.k=2;cast();ok(b.shield);break
 case 11:hit();eq(m.plates,5);ok(dmg(m)<10);break
 case 12:cast();ok(p.muted);break
 case 13:cast();ok(b.revive);break
 case 14:cast();ok(g.energy<2000&&m.shield);break
 case 15:cast();eq(p.max-p.hp,94);break
 case 16:hit();hit();hit();eq(p.max-p.hp,56);break
 case 17:cast();ok(b.x<m.x&&b.stun);break
 case 18:ally(g,1,1);cast();eq(m.r,3);break
 case 19:cast();ok(p.poison);break
 case 20:hit(9999);ok(p.hp<p.max);break
 case 21:b.k=21;hit();eq(dmg(m),57);eq(dmg(b),22);g.mend(m,30);eq(dmg(m),12);break
 case 22:g.hit(b,9999,3);ok(m.haste&&m.shield);break
 case 23:g.hit(b,9999,3);m.seal=3;cast();eq(g.mobs.length,2);m.seal=0;cast();eq(g.mobs.length,3);break
 case 24:g.rage=47;cast();eq(g.rage,31);ok(p.timer>1);break
 case 25:b.hp-=100;p.hp-=30;cast();ok(p.blockHeal&&dmg(b)<100);break
 case 26:hit();eq(dmg(m),0);hit(100,4);eq(dmg(m),35);hit(100,3);eq(dmg(m),135);break
 case 27:hit(9999);ok(m.hp>0&&!m.revive&&m.x>310);break
 case 28:{cast();ok(!p.muted);const p2=ally(g,0,0);cast();ok(p.muted&&p2.muted&&p.hp<p.max);break}
 case 29:cast();ok(m.x<230);break
 case 30:cast();ok(b.weak&&b.haste);break
 case 31:hit();cast();eq(p.timer,stats[0][0]);break
 case 32:g.hit(b,100,3);eq(dmg(b),13);break
 case 33:m.burn=b.wet=b.venom=4;cast();ok(!m.burn&&!b.wet&&!b.venom);break
 case 34:hit(100,6);eq(dmg(m),23);break
 case 35:m.hp=900;m.venom=m.burn=4;m.stacks=2;g.move(m,.52);ok(m.hp>900);break
 case 36:g.buff=2;cast();ok(g.rageIce&&!g.buff);break
 case 37:g.gain(p,56);eq(g.energy,2028);eq(m.shield,84);break
 case 38:{let h=ally(g,111,3);cast();ok(h.muted&&!p.muted);break}
 case 39:g.cd[1]=3;cast();eq(g.cd[1],7);break
 default:throw Error('untested enemy')
 }
})
for(let i=0;i<6;i++)check('boss',i,bossNames[i],()=>{
 const g=unit(0,i===5?30:i*6+5);g.wave=i===5?5:4
 const p=ally(g,1),q=ally(g,1,2,1),a=ally(g,1,1,0),boss=g.spawn(7,2,1556,false,i===5?{form:5}:{})
 eq(boss.form,i);g.bossTurn(boss);g.bossStrike()
 ok(p.hp<p.max||q.hp<q.max||a.hp<a.max)
 if(i===1)ok(boss.shield&&g.energy<2000)
 if(i===2||i===3)ok(p.muted&&((i===2&&a.muted)||(i===3&&q.muted)))
 if(i===4){
  boss.ward=0;g.hit(boss,200,3);eq(dmg(boss),0)
  g.hit(boss,75,4);g.hit(boss,boss.max*.63,2);ok(boss.phase)
  ally(g,0,4);g.bossTurn(boss);ok(boss.immune!=null)
 }
 if(i===5)ok(g.mobs.some(e=>e.k===6)&&[p,q,a].some(m=>m.poison))
})
for(let id of Object.keys(explosionRadii).map(Number))check('blast',id,allies[id][0],()=>{
 const g=unit(id),p=instant(id)?null:ally(g,id),x=id===90?654:400
 const main=target(g,0,2,id===90?360:365),side=target(g,0,1,x),next=target(g,0,3,x-12),far=target(g,0,0,1205)
 if(id===17||id===114){main.venom=3;main.stacks=2}
 if(id===101)main.burn=1
 if(id===66){p.hits=1;main.silence=3}
 if(id===104){for(let i=0;i<4;i++)target(g,0,2,858,7000);main.hp=9000}
 if(instant(id))g.place(id,2,1);else shoot(g,p)
 if(id===26)g.hit(main,1e5,0)
 if(id===34)ok(side.x===main.x)
 ok(dmg(side)>0&&dmg(next)>0&&dmg(far)===0,'must splash two adjacent lanes and spare a distant lane')
})
check('wasm',0,'碰撞边界和回退一致性',()=>{
 let plants=Array.from({length:40},(_,i)=>({r:Math.floor(i/8),c:i%8,x:xy(0,i%8)[0],hp:100}))
 for(let r=0;r<5;r++){
  let m=Array.from({length:1800},(_,x)=>({x:x-10,r})),out=wasm(plants,m)
  m.forEach((e,i)=>eq(out[i],1+plants.findIndex(p=>p.r===e.r&&e.x-p.x<=77&&e.x-p.x>=-32)))
 }
 let A=unit(),B=unit();B.contacts=null
 for(let h of [A,B]){
  for(let i=0;i<15;i++)ally(h,i%2,i%5,Math.floor(i/5))
  for(let i=0;i<39;i++)target(h,i===7?39:i,i%5,250+(i*57)%740)
  step(h,620)
 }
 assert.deepEqual(A.plants.map(p=>p.hp),B.plants.map(p=>p.hp))
 assert.deepEqual(A.mobs.map(e=>[e.x,e.hp,e.k]),B.mobs.map(e=>[e.x,e.hp,e.k]))
})
check('endless',30,'换图、换卡与留场',()=>{
 const g=new Battle(30,()=>{},false,[0,1,2,3,4,5,6])
 g.place(0,2,2);const p=g.plants[0];g.upgrade(p);p.hp=93
 let bag=[]
 for(let i=1;i<=50;i++){
  bag.push(g.region)
  if(bag.length===5){eq(new Set(bag).size,5);bag=[]}
  const old=g.region
  g.launch();eq(g.round,i)
  for(let j=1;j<=5;j++){
   eq(g.wave,(i-1)*5+j);eq(g.waveInRound,j);g.queue=[];g.cd[0]=3
   if(j<5){
    g.tick(1/60);ok(!g.between&&g.running&&g.region===old)
    ok(!g.changeDeck([0,1,2,3,4,5,6]))
    for(let t=0;t<100&&g.waveInRound===j;t++)g.tick(1/60)
   }else g.tick(1/60)
  }
  ok(g.between&&!g.running);ok(g.region!==old)
  ok(!g.changeDeck([0,1,1,1,2,4,5]))
  ok(g.changeDeck(i%2?[1,2,3,4,5,6,12]:[0,1,2,3,4,5,6]))
  ok(p===g.plants[0]&&p.hp===93&&p.lv===2&&g.cd[0]>0)
  ok(g.next.length>0)
 }
})
check('climate',3,'地图适应性',()=>{
 const g=unit(4,30),p=ally(g,4),m=target(g)
 g.setRegion(3);shoot(g,p);eq(dmg(m),42*1.25)
 g.setRegion(1);eq(p.climate,1)
 const h=ally(g,77,3);eq(h.climate,.85)
 g.setRegion(0);eq(h.climate,1.25)
})
fs.writeFileSync('audit.log',results.join('\n')+'\n')
console.log('Total scenarios',results.length,'issues',troubles)
assert.equal(troubles.length,0)

