// Development-only rendered character sheet. Call in an isolated copy of the game.
(()=>{
 const w=2250,h=4270
 canvas.width=w;canvas.height=h
 rect(0,0,w,h,0,grad(0,h,'#172e4c','#161530','#30203f'))
 for(let y=0;y<h;y+=102)for(let x=0;x<w;x+=103)star(x+y%13,y,8,'#ffffff0b',null,4,.27)
 const block=(y,label,n,tag,color)=>{
  rect(64,y,2117,84,24,'#0d162a')
  rect(86,y+16,10,52,5,color)
  txt(label,126,y+42,40,color,0,K,'left')
  txt(n,508,y+44,28,cream,0,K,'left')
  txt(tag,2144,y+44,26,'#bfd2e3',0,K,'right')
 }
 img('title',343,95,.82,.82,-.04)
 txt('万  象  图  鉴',697,88,70,cream,8,K,'left')
 txt('B L O O M   R I O T   /   118 株植物   +   45 种敌人',2161,95,34,gold,0,K,'right')
 block(192,'植物图鉴','107 株常规植物   ·   10 株联合体   ·   1 株隐藏联合体','战前选择 7 张卡片，战斗中按 U 联合进化',mint)
 function cell(k,i,z=false){
  const x=(w-10*211)/2+i%10*211+101,y=(z?3080:314)+Math.floor(i/10)*209
  let boss=z&&isBoss(k),collab=!z&&recipe(k),color=z?boss?gold:'#ff9582':kinds[k]
  rect(x-96,y,192,192,20,grad(y,188,color+'65','#122440'),collab||boss?gold:'#0e1430',collab||boss?4:3)
  oval(x,y+119,56,9,'#142133a2')
  if(!z&&k===SLAYER){
   rect(x-96,y,192,192,20,grad(y,188,'#93223f','#1d1630'),'#fa3b47',4)
   sealedIris(x,y+125,.72)
   txt('未知',x,y+145,26,cream,3)
   txt('隐藏联合体',x,y+175,20,'#ff9c7c')
   return
  }
  if(z)hostile(k,x,y+122,boss?.78:.84)
  else plant(k,x,y+122,.75,2+k*.47)
  txt(z?mobName(k):allies[k][0],x,y+145,26,cream,3,K,'center',900,182)
  txt(z?enemyRole(k)+(boss?' · 阶段战':' · '+foes[k][1]+' HP'):roleOf(k)+' · '+allies[k][1],x,y+175,20,color,0,K,'center',800,179)
 }
 allies.forEach((a,i)=>cell(i,i))
 rect(1762,2620,392,182,21,'#181e35',gold,3)
 txt('联 合 进 化',1957,2670,34,gold)
 txt('同路亲本   +   波次条件   +   能量',1957,2721,24)
 txt('正式进化后，可直接带卡出战',1957,2760,23,mint)
 block(2945,'僵尸图鉴','39 种普通与特殊僵尸   ·   6 位首领','图鉴中点击敌方头像，查看技能与应对方式','#ffac86')
 roster.forEach((k,i)=>cell(k,i,true))
 rect(1136,3925,1022,184,21,'#181e35','#ffac86',3)
 txt('三相哨卫与万相裁决者',1647,3985,32,'#ffac86')
 txt('让三种攻击在 6 秒内命中同一目标，击穿三相甲。',1647,4050,27)
 txt('怒放前线     /     万象图鉴                                      BLOOM  RIOT                                     联合进化篇',w/2,4199,30,'#85a3bb')
 const data=canvas.toDataURL('image/jpeg',.96);canvas.width=1600;canvas.height=900;return data
})()
