// Drawn from the feet up. The same articulated actors are used in combat and the codex.
function lordActor(id,x,y,s,stride=t*3,strike=0,hurt=0){
 const m=monarchs[id],c=m.color,d=m.dark,ink='#160e2c',bone='#fff2c4',a=t*2.3+id,b=sin(a),w=sin(stride)
 function mirror(fn){for(const side of [-1,1])trans(()=>{ctx.scale(side,1);fn(side)})}
 function at(u,v,r,fn){trans(()=>{ctx.translate(u,v);ctx.rotate(r);fn()})}
 function facet(u,v,r,col=c){
  poly([[u,v-r],[u+r*.72,v],[u,v+r],[u-r*.72,v]],col,ink,3)
  poly([[u,v-r*.78],[u,v+r*.48],[u-r*.51,v]],'#fffde7cc')
 }
 function eye(u,v,r,col=c,ang=0){
  at(u,v,ang,()=>{
   oval(0,0,r+5,r*.8+4,ink)
   oval(0,1,r,r*.73,col)
   oval(-r*.18,1,r*.22,r*.64,ink)
   oval(-r*.48,-r*.24,r*.23,r*.19,'white')
  })
 }
 function coin(u,v,r){
  oval(u,v,r,r,'#ed8d26',ink,4);oval(u,v-2,r*.8,r*.74,gold,bone,2)
  rect(u-r*.32,v-r*.38,r*.64,r*.64,1,d)
 }
 function fang(u,v,h){
  poly([[u-6,v],[u+6,v],[u-2,v+h]],bone,ink,2)
 }
 function crescent(u,v,r,col){
  path(()=>{ctx.moveTo(u+r*.54,v-r);ctx.bezierCurveTo(u-r*1.39,v-r*.45,u-r*.69,v+r*1.36,u+r*.85,v+r*.53);ctx.bezierCurveTo(u-r*.3,v+r*.51,u-r*.38,v-r*.29,u+r*.54,v-r)},col,ink,4)
 }
 function sigil(u,v,r){
  oval(u,v,r,r,ink,c,4);star(u,v,r*.84,c,null,4,.33);facet(u,v,r*.47,'#fffadd')
 }
 trans(()=>{
  ctx.translate(x,y);ctx.scale(s,s)
  const metal=grad(-164,116,'#666393','#383154','#191433'),cloth=grad(-181,159,c,d,'#221331'),skin=grad(-45,115,id===4?'#ffffff':bone,id===6?'#80e7b6':id===4?'#d2c7fc':'#a8c9b8','#66839d')
  // Orbital seal and trailing mantle.
  ctx.translate(-17*strike+5*hurt,4*b-7*strike)
  const halo=id===3||id===10?95:80
  at(0,-164,t*.29,()=>{
   oval(0,0,halo,halo,d+'74',c,3)
   oval(0,0,halo-7,halo-7,null,c+'96',1.7)
   for(let j=0;j<12;j++)at(0,0,j*PI/6,()=>{
    line(0,-halo+2,0,-halo+(id===3?17:7),id===3?bone:c,id===3?5:3)
    if(!(j%3))facet(0,-halo,9)
   })
  })
  if(id===3)at(0,-164,-t*1.3,()=>{line(-14,0,87,0,gold,6);line(0,9,0,-73,bone,5)})
  if(id===6)crescent(-38,-179,118,'#defcc4')
  if(id===10)at(0,-172,-.27,()=>oval(0,0,133,48,null,gold,4))
  mirror(side=>{
   let f=b*side
   if(id===2)at(44,-125,.29+f*.04,()=>{
    line(0,22,0,-137,ink,11);line(0,22,0,-137,gold,5)
    poly([[0,-125],[57,-125+f*6],[45,-104],[64,-70],[0,-80]],'#c02033',ink,5)
    star(25,-102,18,gold,ink,4,.29,2);facet(0,-136,16)
   })
   if(id===4)for(let j=0;j<3;j++)at(35,-122,.33+j*.56+.07*f,()=>{
    poly([[-12,0],[10,-90],[25,-140],[40,-50],[7,7]],'#7e63d2',ink,5)
    poly([[3,-27],[25,-129],[30,-61]],'#eaffff');line(32,-56,7,-8,c,4)
   })
   if(id===11)at(23,-97,.07*f,()=>{
    poly([[9,-25],[76,-137],[124,-162],[104,-102],[127,7],[97,-32],[76,-8],[57,-37],[3,-10]],d,ink,6)
    poly([[13,-42],[80,-125],[120,-145],[100,-90],[95,-44],[80,-108],[68,-31],[59,-84]],'#f85b29',ink,4)
    poly([[24,-64],[84,-149],[123,-160],[81,-120]],bone,ink,4)
   })
   if(id===8)for(let j=0;j<4;j++){
    const z=70+j*14,h=-238+j*40+sin(a+j)*7
    poly([[28,-135],[z,h],[z+15,h+9],[z+33-j*10,h+91],[z,h+32],[39,-99]],metal,ink,5)
    line(z+4,h+17,z+23-j*6,h+60,c,3);facet(z+4,h+11,12)
   }
   if(id===9||id===6)at(95+f*7,-156+f*30,.28*side,()=>{
    poly([[-17,2],[-17,-35],[-7,-22],[5,-65],[20,3],[1,38]],c,ink,3)
    oval(0,0,16,20,bone);oval(-6,-2,4,7,ink);oval(6,-2,4,7,ink)
   })
   if(id===7)for(let j=0;j<8;j++)at(44+j*10,-164+sin(j*.44)*56+f*6,j%2?.77:-.3,()=>{
    oval(0,0,7,12,null,ink,7);oval(0,0,7,12,null,'#ab9dc1',3)
   })
   poly([[0,-157],[62,-136],[88+f*8,-44],[73,-55],[91+f*13,-4],[33,-29],[9,-13]],cloth,ink,6)
   poly([[45,-133],[66+f*5,-59],[52,-74],[70+f*7,-26],[43,-55]],d)
   if([1,2,5,7,11].includes(id)){
    at(29+11*w*side,-32-6*max(0,w*side),-.06*w,()=>{
     rect(-19,-30,35,46,9,metal,ink,5);rect(-24,-11,43,30,9,d,ink,5)
     for(let j=0;j<3;j++)fang(-17+j*13,14,-14)
    })
   }
  })
  const bulk=[1,5,7].includes(id)?1.24:[0,3,4,6,9].includes(id)?.84:1
  trans(()=>{
   ctx.scale(bulk,1)
   poly([[-51,-154],[-61,-96],[-40,-68],[-52,-37],[0,-9],[52,-37],[40,-68],[61,-96],[51,-154]],metal,ink,6)
   for(let j=0;j<3;j++){
    let h=-98+23*j
    poly([[-44,h],[0,h+13],[44,h],[36,h+19],[0,h+37],[-36,h+19]],j===2?d:metal,ink,4)
    line(-32,h+9,0,h+20,c,3);line(0,h+20,32,h+9,c,3)
   }
   if(id===1||id===8){
    oval(0,-86,43,35,ink,d,6)
    for(let j=-2;j<=2;j++){fang(j*14,-111,22-abs(j)*3);fang(j*14,-61,-17)}
    if(id===1)oval(0,-73,19,6,'#ec3a5a')
   }else if(id===5){
    oval(0,-87,57,46,'#ad4426',ink,5)
    for(let j=-2;j<=2;j++)coin(j*21,-82-4*j*j,15)
    coin(0,-58,20)
   }else if(id===0){
    for(let j=-3;j<=3;j++){
     const u=j*19,v=-100-2*j*j
     poly([[u-24,v-21],[u+20,v-21],[u,v+23]],j%2?bone:d,ink,4)
     oval(u,v+23,5,5,gold,ink,2)
    }
    facet(0,-54,19,gold)
   }else if(id===4||id===6||id===9){
    mirror(()=>{
     poly([[0,-119],[64,-147],[40,-81],[51,-24],[8,-61],[0,-5]],cloth,ink,5)
     line(37,-118,12,-66,c,5)
    })
    if(id===6)crescent(5,-85,36,bone)
    else if(id===9){
     path(()=>{ctx.moveTo(-35,-98);ctx.quadraticCurveTo(34,-66,-13,-17);ctx.quadraticCurveTo(40,-34,32,-114);ctx.closePath()},c,ink,3)
     eye(0,-91,15,gold)
    }else facet(0,-85,41,'#b8fbff')
   }else if(id===7){
    for(let j=-3;j<=3;j++)for(let k of [-1,1])at(j*14,-78+10*j*k,j%2?.8:-.8,()=>{
     oval(0,0,11,6,ink,'#b29cbb',3)
    })
    rect(-21,-105,42,45,8,d,ink,5);oval(0,-89,8,9,gold);line(0,-88,0,-73,gold,5)
   }else if(id===11){
    for(let j=0;j<4;j++)poly([[-42+j*6,-126+j*21],[0,-110+j*21],[42-j*6,-126+j*21],[0,-76+j*21]],j%2?d:'#fb6b25',ink,4)
    facet(0,-97,22,gold)
   }else if(id===10)eye(0,-86,28,gold)
   else sigil(0,-105,23)
  })
  mirror(side=>{
   const dx=side<0?strike*29:0,dy=b*side*6-30*strike+([0,4,6,10].includes(id)?-13:0)
   if(id!==6&&id!==9&&id!==4)
   at(60,-133,side*w*.12,()=>{
    poly([[-24,-8],[15,-24],[39,-39],[33,2],[48,29],[-7,23]],metal,ink,5)
    poly([[-20,-4],[32,-28],[15,-2],[34,17],[-8,10]],cloth,ink,3)
    facet(9,1,13)
   })
   at(75+dx,-85+dy,side*.11*w,()=>{
    if([3,4,6,9,10].includes(id))ctx.scale(.86,.86)
    if(side<0&&[2,3,7,9].includes(id))at(10,0,.14+strike*.72,()=>{
     line(0,56,0,-130,ink,14);line(0,54,0,-130,id===7?'#9788bd':gold,6)
     if(id===2)poly([[-19,-107],[0,-186],[19,-107],[0,-120]],bone,ink,5)
     if(id===3){
      poly([[-23,-164],[23,-164],[-23,-108],[23,-108]],c,ink,5)
      line(-22,-166,22,-166,gold,9);line(-22,-106,22,-106,gold,9)
     }
     if(id===7)poly([[-24,-146],[55,-182],[39,-136],[54,-69],[-24,-102],[2,-123]],'#cebedb',ink,6)
     if(id===9)path(()=>{ctx.moveTo(-24,-115);ctx.quadraticCurveTo(40,-173,68,-62);ctx.quadraticCurveTo(28,-105,-24,-88);ctx.closePath()},bone,ink,5)
     facet(0,-129,15)
    })
    if(id===4&&side<0){line(6,0,6,-44,gold,8);oval(6,-69,26,39,'#b4ffff',ink,8);oval(6,-69,23,36,null,gold,5);star(3,-74,20,'white',null,4,.26)}
    if(id===10||id===5)at(15,-71,-.08*side,()=>{
     if(id===5)coin(0,0,25)
     else{
      line(0,-46,-24,8,gold);line(0,-46,24,8,gold)
      poly([[-28,8],[28,8],[14,25],[-14,25]],gold,ink,4);star(0,-6,16,cream,ink)
     }
    })
    oval(0,0,26,24,metal,ink,5)
    for(let j=0;j<3;j++)at(-17+15*j,10,.12*j,()=>{
     rect(-7,-8,15,25,6,id===11?d:skin,ink,3)
     if(![2,3,7,9].includes(id))fang(0,11,16)
    })
    if(id===0)at(13,-68+side*8,.24*side+.12*b,()=>{
     rect(-23,-23,46,46,8,side>0?gold:bone,ink,5)
     for(let [u,v] of (side>0?[[-10,-10],[10,10],[-10,10],[10,-10],[0,0]]:[[0,0],[-11,-11],[11,11]]))oval(u,v,5,5,d)
    })
   })
  })
  // The masks and crowns are individual silhouettes, including asymmetric faces.
  at(-4-9*strike,-182+3*b,(id===0?-.17:id===5?.12:0)+.036*w-.13*strike,()=>{
   if(id===11){
    mirror(side=>{
     poly([[18,-23],[36,-66],[70,-91],[58,-54],[47,-26],[88,-47],[69,1],[33,26]],bone,ink,5)
     poly([[13,-30],[38,-76],[40,-30],[78,-14],[37,10]],'#d23727',ink,4)
    })
    poly([[-57,-11],[-30,-52],[29,-45],[60,-17],[38,28],[10,54],[-50,59],[-79,26]],d,ink,7)
    poly([[-71,12],[-29,-8],[35,7],[17,55],[-48,61],[-82,29]],ink,ink)
    for(let j=0;j<5;j++){fang(-67+18*j,17-j,20);fang(-55+16*j,45,-14)}
    poly([[-76,26],[-27,13],[37,2],[11,-14],[-37,-23],[-79,1]],'#fa7a26',ink,4)
    oval(-64,5,6,4,ink);oval(-42,2,5,4,ink)
    eye(-35,-21,12,gold,.35);eye(6,-22,17,gold,-.37);facet(-16,-44,18)
    poly([[-35,49],[25,43],[53,24],[21,64],[-13,81]],'#ec5323',ink,4)
    return
   }
   mirror(side=>{
    if(id===0)path(()=>{ctx.moveTo(0,-41);ctx.quadraticCurveTo(70,-149,89,-28+side*19);ctx.quadraticCurveTo(60,-67,42,-12);ctx.closePath()},side>0?gold:d,ink,5)
    if(id===0)oval(88,-26+side*19,11,11,side<0?gold:c,ink,4)
    if([1,2,7].includes(id)){
     poly([[35,-9],[67,-14],[91,-44],[78,-92],[71,-50],[30,-34]],id===7?metal:bone,ink,6)
     line(62,-43,69,-18,d,4)
    }
    if(id===6){
     poly([[26,-22],[57,-59],[51,-100],[68,-77],[85,-89],[71,-51],[92,-62],[51,-14]],'#7bc786',ink,5)
     facet(61,-69,10)
    }
    if([3,9,6].includes(id))poly([[-2,-91],[52,-42],[76,35],[56,84],[40,24],[-3,47]],cloth,ink,6)
    if(id===4||id===8)poly([[15,5],[47,-50],[75,-69],[58,8],[80,48],[48,37],[37,84]],d,ink,5)
    if(id===5)for(let j=0;j<3;j++)coin(41+j*9,-12+j*21,17-j*2)
   })
   if(id===9){
    oval(0,1,45,51,ink,c,3)
    eye(-24,-4,9);eye(8,-8,16)
    for(let j=-2;j<=2;j++)line(-8+j*11,24,-10+j*9,43-abs(j)*4,bone,6)
    crescent(-1,-45,31,gold);return
   }
   if(id===1)ctx.scale(1.21,1.05)
   const jaw=id===1?49:id===4||id===6?21:32
   poly([[-51,-31],[-20,-52],[26,-48],[53,-22],[49,13],[jaw,25],[jaw-8,55],[-jaw+2,60],[-jaw-9,26],[-53,7]],id===7?metal:skin,ink,6)
   poly([[21,-37],[12,-24],[22,-18],[8,0],[16,-17],[5,-23]],'#45556b')
   if(id===7){
    rect(-44,13,79,35,7,ink,d,4)
    for(let i=0;i<5;i++)line(-40+i*16,21,-29+i*16,41,bone,4)
    eye(-6,-10,22,'#ff432f')
   }else if(id===10){
    eye(-2,0,33,'#92e2ff');star(-4,1,16,'white',null,4,.21)
    for(let j=-1;j<2;j++)facet(j*15,42+4*cos(j*2),9,gold)
   }else{
    const v=id===1||id===0
    if(id===1)eye(-5,-2,23,gold)
    else if(id===6){
     mirror(()=>{
      path(()=>{ctx.moveTo(3,-4);ctx.quadraticCurveTo(18,14,43,-11)},null,ink,7)
      poly([[13,4],[26,4],[22,30]],d)
     })
    }else if(id===8){
     for(let j=0;j<3;j++)for(let k of [-1,1])eye(-3+k*(13+j*10),-14+j*14,11-j*2,j?gold:c)
    }else if(id===0){
     star(-25,-3,21,d,ink,5,.54,4);eye(13,-2,17,gold,-.22)
    }else if(id===5){
     coin(16,-4,23);eye(-24,-1,12,c,.3);line(34,1,48,30,gold)
    }else{
     const h=id===3?16:id===4||id===6?10:14
     eye(-26,0,h-2,id===1?gold:d,id===6?-.27:.37);eye(14,-1,h+2,id===1?gold:c,id===6?.28:-.37)
     if(id===4)for(let side of [-1,1])line(-5+side*29,13,-5+side*28,29,d,5)
    }
    if(id!==8)poly([[-11,12],[-5,19],[-15,20]],ink)
    if(id===5)mirror(()=>poly([[-6,17],[21,18],[53,9],[41,32],[10,32]],bone,ink,3))
    if(id===2){
     poly([[-57,15],[-10,26],[54,11],[44,55],[-15,69],[-53,50]],'#d33033',ink,5)
     line(-47,28,3,39,'#fe8656',5);line(24,36,41,28,d,4)
    }else if(id===3){
     oval(14,-1,21,21,'#9cfffa33',gold,4)
     line(14,0,23,-10,ink,3);line(14,0,5,-4,ink,3)
     poly([[-42,16],[-23,25],[-3,15],[15,23],[36,12],[28,57],[43,72],[15,77],[-21,117],[-25,77],[-50,82],[-41,58]],'#c2f8fc',ink,5)
     line(-31,39,-19,68,'#4aadc6',5);line(10,43,-9,83,'#4aadc6',6)
    }else if(id===4||id===6){
     path(()=>{ctx.moveTo(-24,27);ctx.quadraticCurveTo(-5,id===4?43:21,11,25)},null,ink,5)
     facet(-5,45,9,d)
    }else if(id===8){
     mirror(()=>poly([[9,23],[34,10],[39,52],[4,70],[20,42]],bone,ink,4))
    }else{
    const r=id===5?17:v?34:20,h=id===5?35:24
    poly([[-r-6,h-5],[-6,h+4],[r-2,h-10],[r-8,43],[-12,50],[-r-3,40]],ink,ink,3)
    for(let j=-2;j<=2;j++)fang(-6+j*r*.35,h+3-2*abs(j),j===0?8:13)
    }
    if(id===1)mirror(()=>poly([[28,45],[50,44],[61,4],[42,24]],bone,ink,4))
   }
   if(id===2){
    poly([[-64,-15],[-39,-64],[33,-60],[65,-19],[9,-24],[-6,6],[-21,-25]],metal,ink,6)
    poly([[-21,-51],[-18,-99],[4,-78],[24,-119],[14,-48]],'#ed4538',ink,4)
   }else if(id===3){
    poly([[-63,-34],[-8,-99],[45,-82],[8,-70],[56,-27]],d,ink,5)
    rect(-71,-40,138,18,9,'#61ddff',ink,4)
   }else if(id!==0){
    const height=[0,25,0,0,56,29,35,48,47,0,62][id]
    poly([[-45,-31],[-62,-48-height*.57],[-27,-44],[-23,-56-height*.62],[-12,-52],[0,-49-height],[16,-47],[42,-61-height*.54],[43,-26],[-3,-20]],id===7||id===8?metal:id===4?'#ad95ff':gold,ink,5)
   }
   if(id===6)crescent(3,-54,24,bone)
   else if(id===10||id===3)eye(-5,-45,15,gold)
   else facet(-5,-36,18,id===0?gold:c)
  })
  for(let j=0;j<8;j++){
   let k=(t*.59+j*.37)%1
   star(sin(j*27+a*.24)*(91+23*k),-20-k*216,3+sin(j+a)*2,c,null,4,.25)
  }
 })
}

function drawLord(g){
 const e=g.lord||g.omen,id=e.lordId,{color:c,dark:d}=monarchs[id],y=xy(e.r,0)[1]
 if(!g.lord){
  const x=1446,cy=y-65
  shine(x,cy,104,c,.32)
  oval(x,cy,43+sin(t*6)*5,62,K,c,4)
  for(let j=0;j<12;j++){
   const a=t*2+PI*j/6
   star(x+sin(a)*55,cy+cos(a)*68,j%3?5:10,j%3?c:cream,null,4,.32)
  }
  txt('魔',x,cy-14,39,c);txt(ceil(e.at-g.waveTime)+'s',x,cy+22,23)
  return
 }
 const {x}=e
 if(e.cast>0){
  const f=1-e.cast/.54,rad=58+f*88
  trans(()=>{
   ctx.globalAlpha=1-f
   oval(x,y-56,rad,.66*rad,null,c,6)
   for(let j=0;j<8;j++){
    const a=j*PI/4+f
    star(x+cos(a)*rad,y-56+sin(a)*rad*.66,11,c,K,4,.33,2)
   }
  })
 }
 if(id===8&&e.column>=0&&!e.silence){
  const u=xy(0,e.column)[0],v=g.plants.some(p=>p.c===e.column&&p.clean)?mint:c
  rect(u-71,258,142,569,17,v+'25',v,4)
  for(let j=0;j<5;j++){
   const yy=xy(j,0)[1]-48+sin(t*6)*6
   poly([[u+40,yy],[u+52,yy+11],[u+64,yy],[u+52,yy+23]],v,K,2)
  }
  txt(v===mint?'净化保护':'下移 '+ceil(e.pulse)+'s',u,278,20,v,5)
 }
 if(id===2&&g.law(2))for(let z of g.mobs)if(g.royalGuard(z)){
  const h=xy(z.r,0)[1]
  poly([[z.x-13,h-8],[z.x,h-21],[z.x+13,h-8],[z.x,h-12]],c,K,2)
 }
 if(id===0||id===7)for(let p of g.plants)if(p.suppressed||p.edict&&p.edict!==1){
  const good=p.edict>1
  rect(p.x-34,p.y-105,68,26,10,K,good?gold:'#ff8296',2)
  txt(p.suppressed?'停摆':good?'×1.6':'×0.4',p.x,p.y-91,19,good?gold:'#ff9daa')
 }
 if(e.aim){
  const [u,v]=xy(e.aim.r,e.aim.c),h=v-48
  rect(u-69,h-54,138,108,20,'#ff315949','#ff5369',4)
  oval(u,h,41,41,null,cream,3)
  for(let j=0;j<4;j++){
   const a=j*PI/2+t
   line(u+cos(a)*29,h+sin(a)*29,u+cos(a)*52,h+sin(a)*52,'#ff4456',7)
  }
  txt(e.aim.t.toFixed(1),u,h,27,cream,6)
 }
 const strike=max(sin(PI*clamp(e.cast/.54)),sin(PI*clamp((e.bite-.48)/.4)))
 const s=e.r===0?.54:.704
 oval(x,y,83,18,d+'b0',c,3)
 for(let i=0;i<7;i++)star(x+sin(t*2+i)*81,y+cos(t*2+i)*16,6,c,null,4,.4)
 shine(x,y-122*s,148*s,c,.24+e.cast)
 lordActor(id,x,y+(e.r===0?11:0),s,e.walk,strike,e.hit*9)
 if(e.hit)shine(x,y-89,80,'#fff6d1',e.hit*5)
 if(e.shield>0)oval(x,y-131*s,80,147*s,'#6afaff29','#97fbff',4)
 if(e.silence||e.stun||e.slow)txt(e.silence?'封技':e.stun?'眩晕':'迟缓',x,y-28,19,'#a8ffff',5)
 meter(x-58,y-3,116,13,e.hp/e.max,c)
}
function lordState(e){
 if(e.silence)return '封技 '+e.silence.toFixed(1)+'s'
 if(e.lordId===1)return '吞噬 '+e.feast+'/8'
 if(e.lordId===3)return e.rewinds?'回溯 ×'+e.rewinds+'   '+ceil(e.pulse)+'s':'回溯耗尽'
 if(e.lordId===4&&e.mirror>=0)return '抵抗 '+allies[e.mirror][0]
 if(e.lordId===5)return '盾 '+ceil(e.shield)
 if(e.lordId===11)return '征怒 '+ceil(e.pulse)+'s'
 if(e.pulse>0)return '生效 '+ceil(e.pulse)+'s'
 return '第 '+(e.r+1)+' 路'
}
function lordHud(g){
 const e=g.lord||g.omen,m=monarchs[e.lordId],c=m.color
 const over=zone('law',497,179,781,56,()=>openLords(g))
 rect(497,179,781,56,16,over?m.dark:'#20132ff7',c,3)
 star(527,206,18,c,null,6,.48)
 txt('魔',527,207,18,K)
 txt(m.name,551,207,25,c,0,K,'left')
 txt(m.law,729,207,23,cream)
 if(g.lord){
  meter(796,193,246,28,e.hp/e.max,m.dark)
  txt(ceil(e.hp)+' / '+ceil(e.max),919,207,19,cream,4)
  txt(lordState(e),1131,207,21,c,0,K,'center',900,164)
 }else txt('第 '+(e.r+1)+' 路   ·   '+ceil(e.at-g.waveTime)+' 秒后降临',986,207,24,gold)
 oval(1244,206,19,19,c);txt('?',1244,207,25,K)
}
let lordPage=-1
function openLords(g){
 const known=monarchs.find(m=>save.lords&(1<<m.id))
 lordPage=(g.lord||g.omen)?.lordId??known?.id??-1
 modal='lords'
}
function lordPanel(g){
 const current=(g.lord||g.omen)?.lordId,m=monarchs[lordPage],count=monarchs.filter(m=>save.lords&(1<<m.id)).length
 panel(103,54,1394,786)
 txt('无尽  /  魔王图录',171,116,36,gold,4,K,'left')
 txt('已遭遇   '+count+' / 12',570,118,24,mint)
 tile('returnLaw','返回战场',1238,86,194,53,dismiss,true,gold,24)
 const c=m?.color||'#a694d9'
 rect(159,169,1282,452,24,'#130f2c',K,4)
 rect(162,172,1276,446,23,null,c+'75',2)
 shine(407,382,223,c,.32)
 oval(407,555,164,22,'#140c27',c,3);oval(407,555,146,16,null,c+'80',2)
 if(m)lordActor(lordPage,407,547,1.15)
 else txt('?',407,391,153,c,9)
 txt(!m?'尚未遭遇':current===m.id?g.omen?'即将降临':'正在交战':'已收录',407,591,21,c)
 line(644,214,644,579,'#4c4167',2)
 if(m){
  txt(m.name,694,232,43,c,0,K,'left')
  txt('法则   /   '+m.law,1386,233,29,cream,0,K,'right')
  lines(m.rule,695,302,24,684,cream,37)
  txt('应对方法',695,456,23,mint,0,K,'left')
  lines(m.tip,695,504,24,681,'#e2f9ff',36)
 }else{
  txt('十二位魔王',698,267,43,c,0,K,'left')
  lines('每轮有一位魔王降临。预兆出现时，点击战场上方的法则就能暂停查看。魔王进场后，图录会永久记录它的身份。',698,350,26,667,cream,45)
 }
 txt('魔王会锁定本路前排施法，贴身后连续攻击。即使还有星或处于保护期，魔王越线也会立刻结束本局。',800,658,22,'#ffbbac')
 monarchs.forEach((u,i)=>{
  const known=save.lords&(1<<i)||current===i,x=165+i*106,on=i===lordPage
  if(known){
   const over=zone('lord'+i,x,700,95,99,()=>lordPage=i)
   rect(x,700,95,99,14,on?u.dark:over?'#495771':'#171732',on?gold:u.color,3)
   txt(String(i+1).padStart(2,'0'),x+47,730,26,u.color,3)
   txt(u.name,x+47,772,19,cream,0,K,'center',900,89)
  }else{
   rect(x,700,95,99,14,'#1a2740','#495777',2)
   txt('?',x+47,749,32,'#677891')
  }
 })
}
