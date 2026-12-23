const fs=require('node:fs')
const {endlessStats,endlessWave,allies,foes,stats,instant,action,passive,family,families,unions,recipeGoal,recipeNames,byRole,byThreat,plantRoles,enemyRoles,bossNames,bossTips,stages,startingEnergy,chapters,habitats,explosionRadii}=require('./battle.js')
const {bloomCast,rotCast,replies}=require('./personality.js')
const table=(head,rows)=>['| '+head.join(' | ')+' |','|'+head.map(()=>' --- ').join('|')+'|',...rows.map(a=>'| '+a.join(' | ')+' |'),''].join('\n')
let result=['# 怒放前线 · 联合进化与作战图鉴','游戏中的战前选卡可以按职能、流派和关键词找植物。点敌人头像，再点克制名单里的名字，即可查看对应植物。战斗中按 U 查看进化条件，点右上角问号查看敌情。',
'## 出手与受击',
'在作战图鉴中点选一株常驻植物，右下角可在「能力」「撕咬」「远袭」之间切换。音符按钮可单独试听受击声。按「近战」「被动」「陷阱」「远程弹道」也可以搜索。',
'仅会射击、投射或派蜂的 31 张卡有飞行物。叩门槌扫前两格，鳄口兰近身吞噬，夹击草打前后一格，拒马竹刺穿前三格，均只打地面。伏雷薯在地面敌人进入触发距离时引爆，跳板菌在落点造成伤害。酸浆笼对空可以伸至远处，地面只抓同路近敌。',
'榴莲卫士被咬才反击一格内的地面敌人，针甲栗与棘心圣树按照实际损血反伤。远袭不会触发刺甲，已有护盾先吸收伤害。纯控制和标记不附带额外伤害，欠条草要先有其他伤害才追债，双契莲也需要两名敌人。它们升阶后每阶施法速度提高 15%。',
'## 无尽远征与地图习性',
'通关第 6 关开启无尽。每轮连续 5 波，前 4 波清场后间隔 1.6 秒自动接战。第 5 波清场后换图并暂停备战。五张地图每五轮洗牌，连续两轮不会遇到相同地图。保留场上存活植物、当前生命、阶级、能量与卡片冷却，可继续使用原卡组或改选七张卡。按 U 联合进化时，也能使用前几波留下的亲本。',
'第 4 轮起末波有两位首领，第 8 轮起有三位。它们有各自的护盾、二阶段与攻击预警。击杀其中一位只能解除它自己的预警。第 6 轮第 4 波开始出现沿路推进的首领先锋，第 9 轮起每波都能遇到，每波最多四名。先锋可以定身、击退和沉默，经过防线也会扣心。',
'下表的倍率取每轮第 5 波。精英以金色菱形标记，占比按整轮常规编队计算，排除首领、先锋和临时召唤物。先锋数量为整轮合计。植物伤害每过一波增加初始值的 1%，不提高治疗、控制或产能。敌方生命与攻击会加速增长。',
table(['轮次','敌人生命','敌人攻击','植物伤害','精英占比','末波首领','整轮先锋'],[1,2,4,6,8,9,10,12,18].map(r=>{
 const s=endlessStats(5*r),army=Array.from({length:5},(_,j)=>endlessWave(r*5-4+j)).flat()
 const ratio=army.filter(e=>e.elite).length/army.filter(e=>e.k!==7).length
 return [r,...[s.hp,s.attack,s.plant].map(v=>'×'+v.toFixed(2)),Math.round(100*ratio)+'%',s.bosses,army.filter(e=>e.marching).length]
})),
'所有模式都应用所在地图的植物习性。适生时基础威力提高 25%，受限时降低 15%，会作用于攻击、治疗、生产等对应基础数值。纯控制与标记改为影响施法速度，霜壳桃影响受咬减速时长，双生盾影响联防减伤。冰雪地图的适生植物免疫冰风冻列。无尽每轮的环境见下表，冒险和极限另有各关独立规则。',
table(['地区','无尽环境','适生植物','受限植物'],habitats.map((h,i)=>[chapters[i],h.detail,h.bonus.map(k=>allies[k][0]).join('、'),h.weak.map(k=>allies[k][0]).join('、')])),
'## 爆炸与溅射',
'爆炸作用于中心路和上下相邻路，边界处只覆盖场内路线。下表的水平范围以一格为单位。毒爆、余烬和封技引爆需要满足相应条件。地雷仅会打到地面目标。',
table(['植物','水平半径约','触发方式'],Object.entries(explosionRadii).map(([k,r])=>[allies[k][0],(r/146).toFixed(2),allies[k][6]])),
'## 十种联合体',
'在选卡界面点「联合体」，选中目标后点「亲本入队」。队满时，这个按钮会替换最后几个非亲本卡位。把配方中的植物种在同一路，符合条件后按 U 选择进化。材料会被消耗，第一株所在格生成一阶联合体。若同路有相同亲本，优先消耗高阶者，同阶取最左边的那株。',
'首次在正式战斗进化会永久解锁，后续可占用一个卡位直接带上。自由演练可以试配。所有击杀数均指本局全场累计。直接部署和进化共用该物种的部署冷却。费用单位为能量，时间单位为秒。',
table(['联合体','同路亲本','额外条件','进化费','直种费','冷却','特性'],unions.map(u=>[allies[u.k][0],recipeNames(u),recipeGoal(u),u.fee,allies[u.k][2],allies[u.k][3],allies[u.k][6]])),
'## 六种实用组合',
'- **潮汐芋、霆兰、雷公松**。先铺湿身再导电。遇到绝缘陶卫，先用碎甲梨或锈蚀蕨拆甲。进化王莲后记得补一种攻击源。',
'- **锈蚀蕨、且门花、日蚀兰**。腐蚀和毒构成两个异常，够且门花触发四倍伤害。日蚀兰封住静水修士的净化。',
'- **青蛇莓、烛心葵、倒因果**。毒爆清群，逆疗处理吸收毒火的孢囊巨腹。兽群密集时再用引线花引爆。',
'- **针甲栗、春雨柳、抗震根**。先挡近战再保后排。升到二阶的针甲栗能和春雨柳联合。合成后去掉了行治疗，注意分散的队友。',
'- **欠条草、双契莲、截命杉**。集火叠欠条，双契让同伴分担伤害，截命封锁复生。遇到三相甲，先留住三种独立攻击，别急着合体。',
'- **怒芽椒、捕风袋、回春笋**。捕风袋拖延冰巫施法。被冻后可等怒芽椒触发，危险时直接用回春笋。解冻不会恢复已经被打断的怒放。',
'## 敌人和反制',
'生命为基础值。实战会随关卡、波次和难度变化。首领在半血时重启护盾。']
for(let [i,group] of byThreat.entries()){
 result.push('### '+enemyRoles[i]+' · '+group.length+' 种',table(['角色','个性','基础生命','能力','克制选择'],group.map(k=>{
  let b=k===7?0:k>=foes.length?k-foes.length+1:-1
  return [b<0?foes[k][0]:bossNames[b],rotCast[k][2],b<0?foes[k][1]:'随关卡',b<0?foes[k][5]:bossTips[b],replies[k].map(a=>allies[a][0]).join('、')]
 })))
}
result.push('## 植物与数值','表中为一阶数值。冷却是开战后再次部署同一张卡前的等待时间。间隔是场上植物两次发动能力之间的基础时间。')
for(let [i,group] of byRole.entries()){
 result.push('### '+plantRoles[i]+' · '+group.length+' 株',table(['植物','流派','生效方式','个性','费用','冷却','间隔','生命','能力'],group.map(k=>{
  let a=allies[k]
  return [a[0],families[family(k)],action(k).label,bloomCast[k][2],a[2],a[3],instant(k)?'即时':passive(k)?'被动':k===73?'每波':stats[k][0],instant(k)?'—':a[4],a[6]]
 })))
}
result.push('## 冒险关卡',table(['编号','关名','波次','普通起始能量','极限起始能量','首领'],stages.slice(0,30).map((a,i)=>[i+1,a[0],a[4],startingEnergy(i),startingEnergy(i,true),i%6===5?bossNames[Math.floor(i/6)]:'—'])))
fs.writeFileSync('图鉴与配队.md',result.join('\n\n')+'\n')

