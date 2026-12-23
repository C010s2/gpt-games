// The cast sheets also drive expressions, accessories and movement.
const castRows=s=>s.trim().split(/\s+/).map(item=>item.split('/'))
const bloomCast=castRows(`
3/fire/急性子，见敌就开火 4/shield/嘴硬的守门员 1/bell/准点报账的小管家 6/bolt/雷厉风行的队长 12/ice/怕热的冰美人 9/bomb/一点就炸的暴脾气 7/star/爱追流星的梦想家
6/arrow/直来直去的神箭手 2/wing/紧盯天空的猎人 5/scope/爱找队尾算账 3/hammer/热衷敲碎盔甲 0/harpoon/只爱挑战大块头 9/tube/兴奋得停不下来 10/twins/凡事都要成双 14/prism/总有第二手准备 4/mallet/一言不合就跺脚 8/scope/远视眼的瞭望员
3/candle/心急的点火师 13/fang/爱恶作剧的毒师 1/wave/乐天派小水手 4/bolt/听到雨声就兴奋 11/ice/冰火之间的和事佬 2/prism/挑剔的结晶工匠 6/flask/埋头调配蚀甲剂 9/kettle/沸点极低的厨师 10/wing/爱追风的滑翔员 5/fire/记仇的炭火匠
12/rewind/总想回到上一刻 10/sign/爱指错路的向导 11/hourglass/慢吞吞的司时官 0/magnet/黏人的引力怪 7/lamp/熬夜巡逻的灯手 3/moon/爱推人的大力士 5/swap/沉迷调座的班长 14/orbit/什么都想藏进口袋 6/eclipse/讨厌喧哗的隐士 1/echo/说什么都要再说一遍
4/thorns/拒绝拥抱的刺头 8/bubble/怕疼的胆小鬼 13/jaw/永远吃不饱 12/ice/外冷内热的小骑士 9/lamp/抢着当靶子的显眼包 1/sponge/越挨打越高兴 15/grave/守到最后一刻 2/helmet/谨慎的工地队长 0/twins/和同伴形影不离 8/paper/惜命的折纸师
6/gavel/冷面的判官 5/ledger/一笔都不肯抹零 14/flip/唱反调的药师 15/scroll/执笔的送葬人 3/drum/为同伴鸣不平 10/chain/喜欢给人牵红线 2/scissor/专剪后患的园丁 8/chess/怕输的棋手 9/future/明天的力气今天用 4/oath/不容毁约的武士
0/and/凑齐条件才动手 5/not/专找破绽的辩手 10/xor/非奇即偶的赌徒 15/zero/孤独的决斗家 6/prime/爱数质数的天才 2/balance/见不得贫富差距 7/mirror/最在意左右对称 3/bound/底线寸步不让 4/tri/痴迷几何的建筑师 14/switch/永远交替值班
4/pick/见石头就眼睛发亮 8/coin/专救穷人的好邻居 5/bank/精打细算的银行家 13/bag/什么都舍不得丢 3/saw/拿人头换奖金 12/ring/耐心的慢性子 1/wheat/只盼丰收的一刻 9/flame/点燃全队斗志 15/sprout/把失去化作新生 6/poster/专盯残血的赏金客
12/rain/照顾全排的老大姐 8/nurse/心急的急诊医生 1/drop/有洁癖的药师 10/headset/停不下的指挥家 5/clip/喜欢模仿邻居 4/shield/总护着身前的朋友 0/radar/风吹草动都能听见 7/bee/朋友越多越开心 15/heart/甘愿献出心血 11/beacon/打着瞌睡守夜
6/dagger/脑后也长着眼睛 13/net/执着收集飞虫 5/web/爱布陷阱的小蜘蛛 9/spring/爱把客人弹出去 16/sack/憋足气堵住咒语 3/hook/倒钩从来不松手 11/mine/趴地打盹的地雷兵 10/fan/顶风而行的飞行员 14/mask/擅长挑拨的戏子 4/spear/严守阵线的长枪兵
12/clock/只想让世界安静 2/erase/凡事都要清零 10/sign/爱搬家的路政员 1/nurse/随叫随到的急救员 9/fuse/天生的爆破狂 11/rewind/健忘的发条匠 3/out/脾气火爆的门卫 4/storm/嫉恶如仇的雷神 15/ghost/送别亡灵的引路人 14/mirror/有债必讨的镜灵
4/storm/呼风唤雨的海王 12/thorns/带刺的慈母 15/heart/逆转生死的医圣 0/tri/精通诡辩的贤者 7/moon/爱在星河滑冰 1/sun/从不打烊的太阳 11/clock/向时间讨债的旅客 13/flask/烈性毒火的炼金师 3/harpoon/撕裂长空的龙骑士 6/chain/只认契约的冥河使者`)
bloomCast.push(['14','sun','我只向星辰低头。'])
const rotCast=castRows(`
9/drum/冲在最前的鼓手 4/shield/缩在盾后的胆小鬼 10/wing/嘲笑地面守军 3/bolt/刹不住车的飙车党 13/flask/偏袒同伴的药师 4/spike/不屑躲闪的拳王 7/twins/拖家带口的捣蛋鬼 9/headset/陶醉于轰鸣的暴君
0/pick/爱走地下捷径 1/umbrella/在空中也要撑伞 6/dagger/悄无声息的窃贼 2/helmet/只信六层钢板 5/mute/讨厌高音的乐师 12/nurse/把复活当作手术 13/flame/专偷火种的惯犯 6/scope/阴险的后排猎人 14/mirror/受不了第三次挑衅 9/box/把队友当包裹 10/sign/总找最空的舞台 13/skull/热爱毒雾的医生
3/bomb/倒下也要拉垫背 8/chain/离不开彼此的双生子 4/drum/把悲伤敲成战鼓 11/grave/总在墓地招兵 0/clock/贪吃时间的怪客 5/flip/只许自己人回血 6/tri/只认三重通行证 8/paper/把替身留在最后 14/mask/容不下重复面孔 3/spear/无视路障的骑士 1/echo/为同伴唱加速曲 2/ledger/最后一击也会记账
4/jar/不怕打雷的陶匠 12/drop/洗掉一切的修士 6/hook/只肯正面决斗 9/mushroom/把毒火当大餐 11/ice/专浇灭热血的冰巫 5/bank/雁过拔毛的房东 3/scissor/专剪高级枝芽 0/hourglass/拖延症晚期
13/coin/连能源都不放过 6/bolt/痴迷整齐的列队 11/clock/想把整排时间冻住 0/tri/拒绝重复的裁判官 7/twins/以亡魂喂养幼崽`)

// Facial acting, shared at different proportions by the two casts.
function expression(m,clock,ink,skin,monster=false){
 const dark=ink===cream, eye=monster?'#fff2a9':ink, shade=monster?'#311a3e':dark?'#27203f':cream
 const bounce=sin(clock*4),slash=(x,y,a,b,w=4)=>line(x,y,a,b,ink,w)
 if(m===0){
  oval(0,-4,19,18,cream,K,3);oval(3+bounce*4,-3,10,12,'#fc7836',K,3);oval(6,-6,4,4,cream)
  for(let j of [-1,1])slash(21*j,-4,27*j,-10,3)
 }else for(let i of [-1,1]){
  let u=i*15,v=-5+(m===9||m===8?i*3:0)
  if(m===1||m===12||m===10&&i===1||((clock%5)<.109&&m!==6)){
   path(()=>ctx.arc(u,v+(m===12?-5:4),7,m===12?.2:PI+.2,m===12?PI-.2:T-.2),null,ink,4)
   if(m===12)slash(u+5*i,v,u+10*i,v-5,2.6)
  }else if(m===7)star(u,v,11,gold,K,4,.52,2.5)
  else if(m===14){poly([[u-9,v],[u,v-10],[u+9,v],[u,v+10]],'#6ffafa',K,2.8);oval(u+2,v,2.6,6,K)}
  else if(m===6||m===4){poly([[u-11*i,v-2],[u+11*i,v-8],[u+8*i,v+4],[u,v+7]],m===6?'#74faff':eye,K,2);if(monster||m===4)oval(u+3,v,2.5,4,K)}
  else if(m===11){slash(u-8,v,u+8,v+1);line(u-4,v+6,u+4,v+6,ink,2)}
  else{
   let w=m===9||m===8?10:m===2||m===5?8:6.6,h=m===13?8:m===16?6:10
   if(monster||m===8||m===9||m===13){oval(u,v,w+1,h+1,eye===K?cream:eye,K,2.5);oval(u+2,v,3.7,m===13?8:5,K)}
   else{oval(u,v,w,h,eye);oval(u+2,v-3,2.8,3,shade)}
   if(m===3||m===13)slash(u-9*i,v-4,u+10*i,v-14,5)
   if(m===15||m===8)slash(u-6*i,v-13,u+9*i,v-9,3.4)
   if(m===5){oval(u,v,12,12,'#7bd7d743',K,3);line(u-6,v-6,u-1,v-8,cream,2.7)}
  }
  if([1,8,12,16,10].includes(m))oval(i*23,7,6,m===16?7:3,'#ff7e83')
 }
 if(m===5)line(-4,-6,4,-6,K,3)
 if(m===2){line(-29,-16,23,2,K,4);oval(-14,-5,12,12,'#233448',K,3);line(-19,-9,-10,-3,cream,2)}
 if(m===8||m===16||m===0)oval(0,15,m===16?5:4.5,m===8?6:3.7,K,ink,2)
 else if([9,3,13,7,10].includes(m)||monster){
  path(()=>{ctx.moveTo(-16,10);ctx.quadraticCurveTo(0,14,16,m===10?6:10);ctx.quadraticCurveTo(1,31+bounce*3,-16,10)},'#5a2540',K,3)
  if(m===13||monster)for(let i of [-1,1])poly([[i*5,12],[i*12,11],[i*8,20]],cream)
  else line(-9,13,8,13,cream,4)
 }else{
  path(()=>{ctx.moveTo(-9,13);ctx.quadraticCurveTo(0,[15,4,6].includes(m)?6:m===11?14:22,10,m===5?8:13)},null,ink,3.8)
 }
 if(m===15)oval(-20,7+2*bounce,3.6,6.6,'#6acfff',K,1.6)
 if(m===11)oval(26,14,6+2*bounce,6+2*bounce,'#8bd5ffb3',cream,1.8)
}
// Each prop is drawn in its owner's hand or attached to its cap.
function prop(name,c,q=0){
 let red='#ff5b55',blue='#8af6fc',wood='#b8663e',paper='#fff4c8',steel='#bccce7'
 const staff=()=>{line(-8,29,7,-26,K,11);line(-8,29,7,-26,wood,5)}
 const token=(txt1,color=gold)=>{oval(0,0,22,K,color,3);txt(txt1,0,1,28,color,0,K,'center',900,39)}
 const book=(color=paper)=>{rect(-19,-23,38,47,4,color,K,4);line(-11,-22,-11,22,K,3);for(let j=-1;j<=1;j++)line(-6,j*9,12,j*9,K,2.5)}
 switch(name){
 case 'arrow':case 'harpoon':case 'dagger':case 'spear':case 'oath':
  staff();poly([[12,-39],[-9,-13],[6,-19],[20,-8]],name==='oath'?gold:steel,K,4)
  if(name==='dagger'||name==='oath')line(-20,8,16,16,gold,8)
  if(name==='arrow')poly([[-8,16],[-21,21],[-24,35],[-12,30],[-5,37]],red,K,3)
  if(name==='harpoon')for(let i of [-1,1])line(4,-10,10+i*20,-25,steel,6)
  break
 case 'wing':for(let i=0;i<3;i++)shootLeaf(i*7-6,15-i*5,-1.2+.51*i,.68,cream,blue);break
 case 'scope':case 'tube':
  for(let j=0;j<(name==='tube'?2:1);j++){let y=j*24-6
   rect(-30,y-11,52,21,6,steel,K,4);rect(-27,y-10,13,20,1,gold,K,3);oval(20,y,10,15,blue,K,4);oval(24,y,4,6,K)}
  break
 case 'pick':case 'hammer':case 'mallet':case 'gavel':
  staff()
  if(name==='pick')path(()=>{ctx.moveTo(-24,-5);ctx.quadraticCurveTo(9,-49,32,-2);ctx.quadraticCurveTo(6,-23,-24,-5)},steel,K,4)
  else{rect(-19,-29,46,27,4,name==='gavel'?wood:steel,K,4);rect(-8,-29,12,27,2,gold,K,3)}
  break
 case 'twins':case 'chain':for(let j of [-1,1]){oval(j*12,0,15,17,null,K,11);oval(j*12,0,15,17,null,j>0?steel:gold,6)}break
 case 'prism':case 'ice':
  poly([[0,-32],[21,-4],[2,28],[-21,-3]],blue,K,4);poly([[0,-30],[-4,-3],[20,-3]],cream);poly([[2,24],[-3,-3],[18,-2]],'#4993eb')
  if(name==='ice')badgeShape(2,0,0,1.4,cream);break
 case 'fire':case 'candle':case 'flame':case 'fuse':
  if(name==='candle')rect(-12,-5,24,36,4,paper,K,4)
  if(name==='fuse')path(()=>ctx.arc(-13,15,18,3.2,6.3),null,K,9)
  img('flame',1,-11+q*3,.51,.58+q*.045,PI);break
 case 'fang':case 'jaw':case 'thorns':case 'saw':case 'spike':
  star(0,0,27,name==='saw'?steel:paper,K,name==='jaw'?7:10,.65,4)
  oval(0,0,14,14,name==='thorns'?red:c,K,3);oval(0,0,5,5,K);break
 case 'wave':case 'rain':case 'drop':case 'flip':
  path(()=>{ctx.moveTo(0,-32);ctx.bezierCurveTo(-61,41,57,36,0,-32)},name==='flip'?red:blue,K,4);oval(-6,2,5,8,cream)
  if(name==='flip'||name==='rain')badgeShape(8,2,6,.74,K);break
 case 'skull':case 'flask':case 'kettle':case 'jar':
  rect(-10,-28,20,23,4,paper,K,3);oval(0,6,22,20,name==='jar'?wood:name==='kettle'?red:'#a2ec3b',K,4)
  rect(-15,-29,30,9,3,wood,K,3);oval(-8,1,6,4,cream)
  for(let i=0;i<2;i++)oval(i*16+1,-33+i*4+q*4,4,4,'#bffd64')
  if(name==='skull')txt('×',0,5,32,K);break
 case 'rewind':case 'clock':case 'future':case 'ring':
  oval(0,0,24,24,gold,K,4);oval(0,0,18,18,paper,K,2.5)
  if(name==='future'||name==='rewind')txt(name==='future'?'»':'«',0,-2,33,K)
  else if(name==='ring'){oval(0,0,12,12,null,wood,3);oval(-2,0,6,6,null,wood,3)}
  else{line(0,0,0,-14,K,4);line(0,0,13,3+q*6,K,4)}break
 case 'sign':case 'swap':case 'bound':case 'out':
  staff();poly([[-27,-22],[8,-22],[8,-32],[30,-12],[8,8],[8,-2],[-27,-2]],red,K,4);line(-19,-12,13,-12,cream,4)
  if(name==='swap')poly([[19,8],[-9,8],[-9,2],[-29,16],[-9,30],[-9,23],[19,23]],blue,K,3);break
 case 'hourglass':
  poly([[-19,-22],[19,-22],[-17,21],[17,21]],blue,K,4)
  for(let i of [-1,1])rect(-23,i*24-4,46,8,3,gold,K,3)
  poly([[-10,18],[10,18],[0,6]],gold);break
 case 'magnet':case 'headset':case 'hook':
  for(let [w,h] of [[20,K],[12,name==='magnet'?red:steel]])path(()=>ctx.arc(0,0,19,-.26,PI+.33),null,h,w)
  for(let i of [-1,1])rect(i*19-8,-16,16,16,2,cream,K,3);break
 case 'beacon':case 'lamp':case 'bell':
  oval(0,-20,10,11,null,K,6);rect(-18,-17,36,38,12,gold,K,4);oval(0,0,9,14,cream)
  for(let j of [-1,1])rect(-20,17*j-4,40,8,3,wood,K,3);break
 case 'moon':case 'orbit':case 'eclipse':case 'bubble':case 'mirror':case 'zero':
  oval(0,0,22,22,['eclipse','zero'].includes(name)?K:blue,K,4);oval(-8,-9,6,4,cream)
  if(name==='moon')oval(9,-6,17,16,K)
  if(name==='mirror'){line(0,24,0,36,K,7);line(-9,11,11,-12,cream,5)}
  if(name==='orbit'||name==='eclipse')oval(0,0,32,9,null,gold,5)
  if(name==='bubble')for(let i of [-1,1])oval(i*19,12*i,10,10,'#b1faffb3',cream,3)
  break


 case 'sponge':case 'cheese':
  rect(-22,-18,44,37,9,gold,K,4);for(let i=0;i<5;i++)oval(cos(i*4)*13,sin(i*4)*11,4,4,wood);break
 case 'grave':case 'ghost':
  rect(-20,-25,40,48,14,steel,K,4)
  if(name==='ghost'){for(let i of [-1,1])oval(i*9,-6,4,6,K);oval(0,8,5,7,K)}
  else{badgeShape(8,0,-3,1,K);line(-24,22,25,22,K,6)}break
 case 'paper':case 'poster':case 'ledger':case 'scroll':book(name==='ledger'?'#f6ac65':paper)
  if(name==='ledger'){rect(3,-4,23,26,3,'#883d39',K,3);txt('¥',14,9,20,gold)}
  if(name==='poster')star(2,-1,14,red,K,5,.6,2);break
 case 'drum':case 'box':case 'bank':
  rect(-24,-15,48,36,7,red,K,4);oval(0,-15,24,9,paper,K,4)
  if(name==='drum'){line(-16,-26,16,12,gold,5);line(18,-19,-13,13,cream,5)}
  else{rect(-10,-7,20,26,4,gold,K,3);oval(0,5,4,6,K)}break
 case 'scissor':case 'clip':
  for(let i of [-1,1]){oval(i*12,17,9,10,null,red,7);poly([[i*9,10],[-i*20,-28],[i*3,3]],steel,K,3)}break
 case 'balance':
  line(0,27,0,-30,K,7);line(-26,-12,26,-12,gold,6);for(let i of [-1,1])poly([[i*21,-11],[i*21-11,13],[i*21+11,13]],gold,K,3);break
 case 'bag':case 'sack':
  oval(0,5,24,22,name==='bag'?wood:paper,K,4);poly([[-12,-13],[-19,-27],[15,-25],[9,-15]],wood,K,3)
  line(-13,-14,12,-14,red,5);if(name==='bag')txt('¥',1,6,27,gold);break
 case 'wheat':case 'sprout':
  line(0,23,0,-26,K,6);for(let i=0;i<(name==='wheat'?8:2);i++)shootLeaf(0,9-4*i,i%2?1:-1,.5,name==='wheat'?gold:'#8cda40',cream)
  break
 case 'heart':
  path(()=>{ctx.moveTo(0,-9);ctx.bezierCurveTo(36,-42,39,5,0,27);ctx.bezierCurveTo(-39,5,-36,-42,0,-9)},red,K,4);sparkle(-13,-7,7);break
 case 'nurse':rect(-22,-17,44,38,6,cream,K,4);badgeShape(8,0,0,1.3,red);break
 case 'bee':
  for(let i of [-1,1])oval(i*11,-11,10,15,cream,K,3)
  oval(0,5,24,16,gold,K,4);for(let i of [-1,1])line(i*7,-8,i*7,18,K,6);oval(16,2,3,4,K);break
 case 'net':case 'web':case 'radar':
  if(name==='net')line(0,16,-15,36,K,7)
  oval(0,0,23,23,'#7cf4ff6b',K,4);oval(0,0,12,12,null,cream,2)
  for(let i=0;i<6;i++)line(0,0,cos(i*T/6)*23,sin(i*T/6)*23,cream,2)
  if(name==='radar')line(0,0,cos(q*3)*21,sin(q*3)*21,gold,6);break
 case 'spring':for(let i=0;i<4;i++)oval(0,-18+i*(12+q*2),20,8,null,steel,6);break
 case 'fan':for(let i=0;i<4;i++)shootLeaf(0,0,i*PI*.5+2*q,.52,blue,cream);oval(0,0,7,7,gold,K);break
 case 'mask':poly([[-25,-24],[0,-14],[24,-24],[20,13],[0,27],[-20,12]],paper,K,3);for(let i of [-1,1])line(i*15,-6,i*5,2,red,6);break
 case 'mine':case 'bomb':
  oval(0,3,23,23,K,steel,3);line(0,-19,11,-28,wood,6);star(14,-29,12+q*4,red,null);oval(-8,-6,6,4,steel);break
 case 'storm':case 'bolt':img('bolt',0,0,1.06);break
 case 'umbrella':case 'mushroom':case 'helmet':
  rect(-8,0,16,27,3,paper,K,3);path(()=>ctx.arc(0,6,29,PI,T),name==='mushroom'?red:gold,K,4);line(-30,5,30,5,K,5);oval(-8,-7,6,6,cream);break
 case 'sun':case 'star':star(0,0,28,gold,K,name==='sun'?10:5,.63,3);sparkle(0,0,17);break
 case 'tri':badgeShape(6,0,0,1.65,gold);break
 default:token(({echo:'♪',chess:'♟',and:'∧',not:'¬',xor:'⊕',prime:'7',switch:'±',coin:'¥',erase:'0',mute:'×'})[name]||'✦',gold)
 }
}
function plantFace(k,clock,w,mid,hi){
 const [mode,item]=bloomCast[k],m=+mode,night=[0,6,7,14].includes(m)
 const bg=night?'#242240':m===3?'#ffbc78':m===12?'#ffe2ed':'#ffedcb'
 trans(()=>{
 ctx.translate(7,5)
 if([6,2,4].includes(m))rect(-38,-22,76,51,13,bg,K,4)
 else if([7,13,10].includes(m))poly([[-40,-28],[-14,-19],[12,-20],[36,-31],[39,6],[23,26],[-24,26],[-38,7]],bg,K,3)
 else oval(0,1,m===16?43:37,m===8?32:28,bg,K,3.7)
 expression(m,clock+k*.93,night?cream:K,bg)
 if(m===5||m===2){rect(-29,-31,56,10,4,K);rect(-15,-45,31,19,5,'#392650',K,4);line(-13,-34,14,-34,gold,4)}
 if(m===3||m===4){line(-31,-20,28,-26,'#a61c3b',10);poly([[-24,-20],[-62,-11+w*6],[-48,-35]],'#ff555b',K,3)}
 if([1,12,15].includes(m))for(let i=0;i<4;i++)oval(-19+sin(i*1.57)*8,-23+cos(i*1.57)*8,6,6,hi,K,2)
 if(m===13)for(let i of [-1,1])poly([[i*20,-21],[i*23,-43],[i*10,-25]],cream,K,3)
 if(m===11)txt('z',31,-29+6*w,22,cream,3)
 if(m===0||m===14)star(0,-29,13,mid,K,4,.58,3)
 })
 if(item==='headset'){for(let i of [-1,1])rect(i*40-4,-12,17,35,8,mid,K,5);path(()=>ctx.arc(4,0,42,3.3,T-.1),null,K,7)}
 trans(()=>{
 let side=['arrow','scope','harpoon','spear','tube','mallet','dagger','hammer','gavel'].includes(item)?1:-1
 let cap=['nurse','helmet','sun','candle','rain','ghost','wheat','lamp','clock','storm','ice','rewind'].includes(item)
 if(cap){ctx.translate(8,-54);ctx.scale(.82,.82)}
 else{ctx.translate(side*49,21+5*w);ctx.rotate(w*.15);ctx.scale(.89,.89)}
 prop(item,mid,sin(clock*3))
 })
}
function zombieHead(k,x,y,rot,walk,scale=1){
 const [mode,item]=rotCast[k],m=+mode,sk=['#9be6a8','#82e3d8','#cba7eb','#93cabc','#b8dc91','#f4a983'][k%6],h=k===36?'#76f7ff':ghoulLooks[(k+3)%12]
 trans(()=>{
 ctx.translate(x,y);ctx.rotate(rot);ctx.scale(-scale,scale)
 const jawW=[4,9,13,3].includes(m)?48:39
 for(let i of [-1,1])poly([[i*40,-24],[i*76,-37],[i*53,6],[i*36,9]],sk,K,6)
 if([2,4,6].includes(m))rect(-55,-61,110,95,18,sk,K,7)
 else oval(0,-16,[3,10,14].includes(m)?49:57,[0,11,15].includes(m)?61:52,sk,K,7)
 rect(10-jawW,-13,jawW*2,56,20,sk,K,6)
 oval(-36,-29,7,5,'#38375a50');oval(-43,-15,4,4,'#38375a50')
 trans(()=>{ctx.translate(9,-7);ctx.scale(1.51,1.47);expression(m,walk+.21*k,K,sk,true)})
 if([2,8,10,14,18,29,34].includes(k))poly([[-42,-52],[-22,-91],[29,-45],[63,-39],[-9,-33]],h,K,5)
 if([11,16,26,32,37].includes(k)){rect(-62,-71,126,41,15,h,K,6);line(-67,-36,68,-36,K,9)}
 if([4,13,19,23,25,33,36,39].includes(k))poly([[-66,-38],[-28,-71],[-42,-109],[28,-79],[53,-34]],h,K,6)
 if([12,19,31,35,38].includes(k)){rect(-26,5,78,37,11,'#344068',K,5);for(let i=0;i<3;i++)line(-9+i*20,13,-9+i*20,32,h,5)}
 if([0,3,5,20,22,28].includes(k))for(let i=0;i<3;i++)shootLeaf(-30+22*i,-48,-.91+i*.26,.84,h,cream)
 if(k===30||k===35||k===9){path(()=>ctx.arc(0,-36,67,PI,T),h,K,7);line(-75,-37,75,-37,K,9);for(let i=-1;i<2;i++)oval(i*35,-65,8,10,cream)}
 trans(()=>{
 ctx.scale(-1,1);ctx.translate(-45,-55+sin(walk*2)*4);ctx.scale(.94,.94);prop(item,h,sin(walk))
 })
 })
}


// Undead silhouettes. The cloak hem and pack move independently of the feet.
function uniform(k,y,u,walk){
 const h=['#9363ce','#3b7b8b','#922261','#c04438','#53824c','#484865','#95355d','#674a7d','#ae6029','#39779c','#423480','#50849d','#a1388d','#2a8e7c','#b55038','#2d4469','#6f78a5','#bb772a','#c53e9f','#517832','#c45030','#ae2955','#9e5c46','#422556','#1b5564','#8e425e','#414681','#a96a50','#a60045','#b33542','#5969c4','#895029','#cf743b','#26867e','#4f4c79','#8c4f2b','#428ccc','#6f5047','#276858','#634182'][k]
 if([4,12,13,19,23,25,31,33,36,39].includes(k)){
  poly([[-27,y-37],[36,y-31],[63+u*15,-12],[28,-29],[-6,-9],[-57,-28]],h,K,6)
  poly([[-35,y-29],[42,y-35],[7,y+25]],'#131933',K,4)
  line(4,y+12,-2,-21,gold,5)
  if(k===36)for(let i=-1;i<=1;i++)star(i*32,-33-abs(i)*6,15,cream,K,4,.45,2)
  if(k===13||k===33)badgeShape(8,-14,y+12,1.45,cream)
 }else if([1,5,11,16,26,29,32].includes(k)){
  for(let j=0;j<3;j++)rect(-50+j*5,y-32+j*21,106-j*9,33,11,j%2?'#7c92b4':h,K,5)
  for(let i of [-1,1]){oval(i*43,y-23,25,22,h,K,5);oval(i*43,y-23,8,8,gold,K,3)}
 }else if([35,37].includes(k)){
  oval(5,y+22,70,59,h,K,6)
  oval(-8,y+33,47,37,k===35?'#ffd181':'#9cc974',K,4)
  if(k===35)for(let i=0;i<4;i++)propSpore(54+cos(i*2)*16,y-28+i*17)
  else{oval(61,y-12,54,56,'#e89628',K,6);for(let i=0;i<3;i++)oval(59,y-12,10+12*i,10+12*i,null,K,5)}
 }else if(k===30){
  for(let j=-2;j<=2;j++){
   let v=j*19+14*sin(walk+j)
   path(()=>{ctx.moveTo(j*17,y);ctx.bezierCurveTo(v+20,y+36,v-30,-43,v,-20)},null,'#7cf6ff',9)
   oval(v,-20,7,7,cream,K,2)
  }
  oval(0,y,48,28,h,K,4)
 }else{
  rect(-37,y-43,80,77,14,h,K,5)
  if([8,14,17,20,22,31].includes(k)){
   line(-14,y-26,-20,y+23,gold,10);line(25,y-33,20,y+17,gold,10)
   rect(-37,y+8,77,28,6,woodTone,K,4)
  }else if([3,10,18,28,34,38].includes(k)){
   poly([[-35,y-28],[42,y-36],[101,y-15+u*15],[71,y-5],[84,y+5],[27,y-7],[-27,y-10]],'#fa5a36',K,4)
  }else{
   poly([[-35,y-36],[-1,y+7],[35,y-35]],cream,K,4)
   poly([[-12,y-15],[6,y-16],[2,y+25],[-14,y+18]],gold,K,3)
  }
 }
}
const woodTone='#b8663e'
function propSpore(x,y){oval(x,y,18,15,'#c3d544',K,4);oval(x+4,y-4,5,5,cream)}
function personalPack(k,y,w){
 switch(k){
 case 15:rect(21,y-61,72,77,11,'#576686',K,6);oval(54,y-64,35,13,K,'#9ca9c4',5);break
 case 19:case 20:case 4:
  rect(21,y-84,50,102,19,k===20?'#eb6040':'#a4de40',K,6)
  for(let j of [0,1])rect(21,y-59+j*37,50,12,4,'#4b5365',K,3);break
 case 17:for(let i=0;i<2;i++){rect(28,y-37-i*52,68,55,4,'#d79450',K,4);line(32,y-31-i*52,90,y+14-i*52,woodTone,7)}break
 case 21:case 6:zombieHead(k,48,y-33,.3,w,.65);break
 case 8:case 38:case 34:
  line(10,y+14,75,y-115,woodTone,10)
  poly([[51,y-68],[81,y-143],[102,y-114],[90,y-59]],'#9dc6da',K,5);break
 case 22:case 12:img('speaker',50,y-5,.52,.52,.15);break
 }
}


const replies=[
 [0,7,72],[10,23,37],[8,88,89],[4,15,96],[49,9,35],[11,22,47],[53,98,105],[41,44,54],
 [31,83,15],[8,88,58],[31,83,103],[12,10,98],[79,35,91],[53,98,105],[58,91,69],[41,44,9],
 [10,23,35],[29,91,64],[35,89,63],[79,100,77],[53,105,9],[28,34,6],[9,58,35],[53,35,91],
 [91,35,74],[49,79,98],[7,13,3],[47,53,105],[35,79,91],[96,4,89],[8,88,94],[91,35,102],
 [10,17,18],[35,91,98],[7,12,9],[49,12,10],[74,100,35],[68,58,35],[41,79,91],[102,35,91],[58,41,10],[79,44,100],[79,102,97],[23,53,3],[49,35,98]]

if(typeof module!=='undefined')module.exports={replies,bloomCast,rotCast}
