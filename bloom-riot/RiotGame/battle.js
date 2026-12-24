'use strict'
const clamp=(x,a=0,b=1)=>Math.max(a,Math.min(b,x)),pick=(arr,rand)=>arr[Math.floor(rand()*arr.length)],xy=(r,c)=>[254+146*c,353+115*r]
const allies=[
 ['火百合','直线速射',80,1.4,215,1,'向本路开火，能击中空中敌人。适合放在后排。'],
 ['榴莲卫士','防御反伤',65,4.5,1150,1,'只在被咬时反击，刺伤身前一格内所有地面敌人。'],
 ['蜜铃花','持续补给',60,4,165,2,'开战后每 8 秒产出 32 能量，升阶可增加产量。'],
 ['霆兰','连锁闪电',145,3.8,215,4,'击中本路目标后，向附近两名敌人传导闪电。'],
 ['霜晶兰','冻结减速',105,2.6,200,7,'冰晶命中后使敌人减速 48%，持续约 3 秒。'],
 ['爆裂果','范围爆破',110,10,1,10,'放下后立即引爆，重创周围三路的敌人。'],
 ['星愿菊','跨路轰炸',175,4.5,185,13,'锁定本路或相邻路线最靠前的敌人，造成范围伤害。']
]
const foes=[
 ['鼓点小鬼',166,39,48,15,'基础步兵，成群推进时很危险。'],
 ['重盾工兵',485,29,68,25,'持盾时抵挡部分直射，闪电和反伤可穿透。'],
 ['夜翼飞贼',125,69,0,18,'飞越所有阻挡。火百合、霆兰和霜晶兰都能对空。'],
 ['闪电暴走族',192,82,69,18,'冲刺速度很快，用卫士拦住或用霜晶兰减速。'],
 ['孢子巫师',235,34,44,25,'每隔数秒为附近的同伴恢复生命。优先轰炸。'],
 ['装甲巨汉',920,24,105,38,'耐久极高，重拳威胁前排。先减速再集中火力。'],
 ['裂变头目',354,40,55,27,'倒下时分裂成两个小鬼。小心它身后的队伍。'],
 ['重低音暴君',3400,0,0,100,'蓄力后重击横向三格。半血时刷新护盾，召来援军。']
]
const chapters=['晨光庭院','落日长街','雷雨花园','霜雪围城','赤月终章']
const STARFALL_INTRO=2.4,STARFALL_TIME=5,STARFALL_RECOVERY=3,STARFALL_STEP=.125,STARFALL_DAMAGE=.02,MIN_FALL=.5
function gravitySpeed(e){
 const q=clamp(1-e.recovery/STARFALL_RECOVERY)
 return .01+.99*q*q*(3-2*q)
}
const CHAIN_HP=10000,BLAST_AT=3.55,RELEASE_TIME=6.65
const rules={
 terminus:'移速与攻速 30%  ·  攻击 10%  ·  生命 50%  ·  护甲 0',
 plain:'守住左侧庭院',rich:'能量回复加快',rush:'密集短波次',fog:'暮雾隐藏远处的敌人',gold:'金格提升攻击和产能 50%',rock:'清理石块需要 35 能量',
 wind:'强风周期性加速敌人',ice:'冰风周期性冻结一列',storm:'每 12 秒雷击前排敌人',dry:'能量回复减慢 30%',air:'飞行敌人集群来袭',
 split:'双线突袭',rage:'半血敌人加速 40%',boss:'最后一波有首领',end:'每轮 5 波，第 5 波迎战首领，轮末换图换卡'
}
// 每关指定威胁、主攻路线、波数、环境和布阵资源
const stages=[
 ['花园初战','plain','0','213',3,265],
 ['蜜糖工坊','rich','00','13204',3,280],
 ['重盾压境','gold','001','20314',4,300],
 ['电光反击','rush','0001','21304',4,345],
 ['双翼包抄','split','001','0413',4,340],
 ['响彻庭院','boss','001','21304',4,395],
 ['疾驰长街','wind','003','21304',4,355],
 ['暮色来客','fog','0013','40213',4,365],
 ['空中警报','air','0021','13042',4,360],
 ['爆裂节拍','rush','01032','04213',5,400],
 ['碎石小径','rock','01203','40231',5,365],
 ['日落重锤','boss','01230','13042',5,420],
 ['星雨坠落','storm','01034','23104',5,395],
 ['雾中法阵','fog','00412','40213',5,400],
 ['逆风飞行','wind','02132','13024',5,420],
 ['巨汉出巡','gold','50014','21340',5,415],
 ['雷云夹击','split','133042','0314',5,435],
 ['风暴之眼','boss','012345','21304',5,460],
 ['霜冻前哨','ice','031204','31204',5,440],
 ['贫瘠冰原','dry','10025','04132',5,455],
 ['冰河裂变','rock','61034','13402',5,440],
 ['雪夜空袭','air','23106','40213',6,445],
 ['冻土重围','ice','015246','13204',6,465],
 ['极寒音爆','boss','5106234','40132',6,500],
 ['狂热蔓延','rage','036214','21304',6,460],
 ['赤月旱季','dry','501264','43210',6,500],
 ['血色迷雾','fog','1523460','01234',6,495],
 ['狂飙终曲','rush','31325604','40213',7,530],
 ['碎星防线','rock','516342','21304',7,535],
 ['终焉强音','boss','5126340','23140',7,560],
 ['无尽回响','end','0001','21304',Infinity,400]
]
function rule(n){return stages[n][1]}
function chapter(n){return n===30?4:Math.floor(n/6)}
const kinds=['#ff7451','#ffcd32','#9ae84a','#45e2f5','#b8b0ff','#ff6795','#dd85fb']

// The stable card IDs also identify a damage source in combat and in saved decks.
const families=['初始','破阵','元素','时空','壁垒','因果','逻辑','生长','共生','机关','奇术','联合体']
const palettes=['#ffae45','#ff834e','#4edbe6','#998aff','#9fdd47','#ff769d','#64cafa','#ffcf40','#5ae3a1','#dc99fa','#f5714e','#ffe272']
const family=k=>k<7?0:Math.min(11,1+Math.floor((k-7)/10)),instant=k=>k===5||k>=97&&k<=106
const stats=[[1.08,39],[1.2,37],[8,32],[1.63,66],[1.69,42],[0,480],[2.53,116]]
function card(name,tag,cost,period,power,hp,desc,cd=0){
 let id=allies.length
 allies.push([name,tag,cost,cd||(hp>=600?4.8:cost/45+1),hp,1,desc])
 stats.push([period,power]);kinds.push(palettes[family(id)])
}
card('穿云竹','穿透',110,1.66,55,184,'同路贯穿前三个目标，适合盾后藏着巫师的队伍。')
card('猎隼草','制空',90,1.18,28,160,'跨相邻路优先打飞行者，空中目标承受三倍伤害并被击落。')
card('落日椒','后排狙击',120,2.35,120,190,'优先射杀同路最后一个敌人。克制躲在队尾的辅助。')
card('碎甲梨','破甲',95,1.52,49,240,'剥除本路目标的甲板与护盾，破甲后 6 秒内承伤提高。')
card('斩鲸芦','猎巨',155,2.1,55,190,'横跨三路狙击生命上限最高者，附加其最大生命的 7%，首领封顶 165。')
card('疾雨葱','多段',100,1.22,13,205,'每次四连发，快速剥除按次数抵挡攻击的甲板。')
card('合欢弩','双线',125,1.34,46,195,'只向上下两条相邻路线同时攻击。中间列阵，交叉掩护。')
card('折光莲','弹射',145,1.85,78,180,'跳向相邻两路各一名敌人；若无处反弹，原目标再受一击。')
card('叩门槌','震地',105,1.68,105,550,'扫击身前两格内所有地面敌人，打断冲锋并震退。')
card('望远藤','长距',135,2.05,72,160,'命中越远威力越高，距离每增加一格增伤 20%。')
// Elements
card('烛心葵','灼烧',95,1.32,38,215,'点燃目标 5 秒。若已中毒则引爆毒素，波及三路。')
card('青蛇莓','毒素',85,1.38,24,200,'注入持续毒素，叠至三层。配合烛心葵触发毒爆。')
card('潮汐芋','浸湿',90,1.92,38,290,'冲湿同路前四名敌人。湿身承受双倍雷击，遇霜会定身。')
card('雷公松','雷暴',155,2.08,87,185,'三路索敌，闪电同时劈向主目标和所有湿身敌人。')
card('雪融铃','冰爆',110,1.82,52,180,'冰爆波及三路，湿身者冻结，其余减速。燃烧者熄火并受三倍伤害。')
card('盐晶草','结晶',90,1.55,38,180,'命中减速或定身者伤害翻倍并剥甲。')
card('锈蚀蕨','腐蚀',115,2.63,44,180,'腐蚀同路前五名敌人的护甲，造成中毒并使其在 4 秒内易伤。')
card('沼火藻','沸腾',125,1.79,56,180,'烧灼一小片区域；遇湿身者改为蒸发水汽并造成额外伤害。')
card('流岚兰','风眼',95,1.61,46,175,'集火三路最快目标，若目标在空中或正刮强风，伤害翻倍。')
card('黑炭果','余烬',100,1.81,59,235,'给敌人埋入炭种；8 秒内阵亡便将火焰传给附近敌群。')
// Space and time
card('倒带菊','回溯',145,5.7,74,190,'将最靠近庭院的非首领敌人送回约 3 秒前的位置。全场索敌。')
card('折径萝','换道',120,4.1,93,205,'把本路前锋送往火力最密集的相邻路线，短暂眩晕。')
card('沙漏花','时停',115,4.82,68,180,'每隔数秒暂停本路前方所有敌人 1.65 秒。')
card('磁心芥','聚怪',105,3.63,56,225,'把相邻路附近的地面敌人吸到主目标所在行，方便范围攻击。')
card('航标桐','照明',75,2.55,34,225,'透视三路的潜行与遁地敌人，揭露范围内所有敌人并使其易伤。')
card('落月蕉','逐退',95,2.13,54,240,'击退同路目标；若撞上后面的敌人，双方额外受伤。')
card('换位豆','首尾互换',140,6.1,127,220,'同路首尾敌人交换位置；若队尾更脆，前锋也要付出生命差额。')
card('引力梅','黑洞',160,4.7,94,155,'拉拢三路局部敌群，随后在中心爆炸。')
card('日蚀兰','消失',115,4.65,67,175,'压制三路技能型敌人 4 秒，优先沉默祭司和远程单位。')
card('回声草','延时复击',105,1.75,46,195,'2 秒后重复本次攻击，若目标已死则追踪同路下一名敌人。')
// Walls
card('针甲栗','刺甲',85,1.8,19,1250,'每次被撕咬都反弹伤害，反伤不会被沉默。适合拦截近战。')
card('泡盾藕','气囊',80,6,145,670,'反复为自己补充一层护盾。适合抵挡低频重击。')
card('鳄口兰','吞噬',145,5.25,136,780,'直接吞掉近身的低生命地面敌人；巨敌只受撕咬。')
card('霜壳桃','寒甲',95,2,32,980,'冰冷外壳使攻击者减速，碎裂时冻结三路近敌。')
card('灯笼柿','诱饵',60,3.2,42,595,'主动吸引首领轰炸和敌方狙击，为同路分摊炮火。')
card('海绵苔','吸收',90,2.6,37,880,'受到的伤害每累计 150 点返还 15 能量。')
card('守墓柏','遗志',100,2.65,68,1030,'倒下时短暂定住本路敌人，并为本路其他植物恢复生命。')
card('抗震根','抗爆',110,1.65,52,1020,'为周围九格减免 60% 的远程与轰炸伤害。')
card('双生盾','结对',80,2.5,43,850,'本列相邻格有壁垒植物时减伤 50%，冰雪地图提高至 62.5%。')
card('纸墙藤','替身',45,1.5,15,420,'第一次被击倒时原地复生，攻击者被推回一格。')
// Cause & effect
card('判词花','死刑',125,2.34,64,165,'若命中时目标生命低于 35%，直接收割。对首领改为三倍伤害。')
card('欠条草','伤害借贷',100,2.5,34,185,'写下 4 秒欠条。期间承伤的一半在到期时追加，最多 320。')
card('倒因果','逆疗',110,2.22,68,185,'三路诅咒，5 秒内目标受到的治疗变为伤害。优先锁定治疗者。')
card('遗嘱兰','连坐',120,2.1,59,190,'被标记者在 6 秒内阵亡，附近两名敌人各承受其最大生命的 24%。')
card('鸣冤藤','复仇',110,1.51,44,215,'所在路每损失一株植物便永久加伤 35%，最多叠四次。')
card('双契莲','共命',130,2.8,91,225,'连接本路前两名敌人 4 秒，任意一方承伤，另一方分担等量的 45%。')
card('截命杉','截断',125,2.28,82,195,'三路打击并阻断分裂、复生与死亡遗言，优先锁定此类敌人。')
card('悔棋桃','纠错',135,9,80,270,'为三路生命最低的植物投保。7 秒内致死伤害改为恢复半血。')
card('预支葵','未来开火',90,5.5,95,180,'每波开始预存三次极速攻击，打完后需要长时间充能。')
card('破誓竹','违约',135,1.82,64,196,'命中目标后立约 5 秒；目标每次发动主动技能时受到惩罚。')
// Logic
card('且门花','交集',115,1.75,48,195,'若前锋同时带有两种不同负面效果，威力变为四倍。')
card('非门蕨','反制',120,2.4,77,180,'优先选有护盾的敌人。移除护盾并将其剩余值转为伤害。')
card('异或菇','奇偶',120,1.88,50,220,'本路敌人数为奇数就集中三倍火力，为偶数就攻击整路。')
card('空集兰','孤立',105,1.46,49,170,'目标附近三路没有其他敌人时伤害提高 150%，适合单挑首领。')
card('质数松','计数',105,1.18,29,195,'每第 2、3、5、7 次攻击时贯穿全路，七次后重置。')
card('等分瓜','均衡',125,3.48,98,205,'同路最强者与最弱者的生命差额越大，对强者打击越重。')
card('镜像花','对称',130,1.95,71,184,'同时打击关于中路对称的两条路线；种在中路时改为双击。')
card('边界草','阈值',80,1.23,27,210,'全场防守最后三列。敌人越接近左侧房屋伤害越高。')
card('三角槐','几何',105,1.49,42,196,'同路和同列各有至少一株其他植物时，额外散射两路。')
card('轮值苔','交替',120,1.63,52,190,'奇数次封技，偶数次引爆封技，主目标受三倍伤害，周围敌人也受伤。')

// Supply and symbiosis
card('金矿薯','采矿',65,7,24,212,'同排每有一块石头，产能增加 14；不急着清走障碍。')
card('薄利豆','低保',45,5.5,29,160,'能量低于 100 才产出，并会在富余时暂缓结算。')
card('存钱松','复利',95,9.5,18,236,'除基础收入外，按当前能量的 12% 分红，额外最多 38。')
card('拾荒菊','回收',75,5,9,220,'每五秒清点同路击杀，按数量兑换能量，单次至多计六个。')
card('锯齿葵','战养',95,1.6,36,215,'每次亲手击杀多收 13 能量，适合配合前排削血。')
card('年轮木','成长',65,1.68,23,235,'每存活 15 秒，伤害永久增加 35%，最多五次。')
card('秋收穗','波次结算',75,11,22,170,'每波结算一次产能，短波次收益更高。')
card('怒芽椒','聚怒',90,6,8,189,'每次发动先解冻怒气槽，再积攒怒气。可反制封怒冰巫。')
card('再生稻','残阵收成',55,7.5,18,170,'本局每损失一株植物本次多产 7 能量，至多增加 35。')
card('赏金槲','悬赏',95,2.48,60,155,'悬赏三路血量最低的目标，5 秒内被击杀则额外获得 21 能量。')
card('春雨柳','行治疗',85,3.6,71,235,'定期恢复同路全部受伤植物的生命。')
card('巡诊兰','急救',90,2.4,110,225,'跨全场急救生命比例最低的同伴，优先保住残血前排。')
card('净水蒲','净化',80,3.8,42,235,'解除周围九格的沉默与中毒，提供短暂免控和治疗。')
card('节拍菇','加速',115,4,24,200,'提升九格内其他植物的攻速，持续 4 秒。相同效果取最高值。')
card('嫁接藤','借力',105,2.05,32,215,'模仿正后方一格植物的基础威力，额外附加 85%，上限 104。')
card('琥珀松','护盾',115,5.5,100,196,'为前方同路至多三株植物附加护盾。')
card('声呐芦','全场扫描',105,4.6,31,193,'全场显形 4 秒，同时打击所有遁地和隐身单位。')
card('养蜂梅','蜂群',140,2.3,51,180,'同路每有一种不同的其他植物就派出一只蜂，最多四只，分头索敌。')
card('借火莲','献血',95,1.7,47,335,'若生命过半则献出 24 生命，为相邻友军回血并打出双倍伤害。')
card('守夜灯','守望',125,4.9,72,250,'为全场最靠前的同伴加护盾，并持续压制三路潜行。')
// Interceptors
card('夹击草','背刺',85,1.27,35,411,'扫击前后各一格内最近的地面敌人，背后伤害翻倍。')
card('酸浆笼','捕蝇',95,1.46,61,405,'把邻路飞行单位拖到本行并落地。没有飞行单位时攻击近敌。')
card('蛛网藤','布网',90,3.7,49,380,'对两格内的地面和飞行敌人布网，群体定身并击落。')
card('跳板菌','跳板',80,4.8,52,512,'把近身敌人抛向后面两格，并在落点砸伤敌人。')
card('捕风袋','截法',105,3.25,69,363,'沉默三路中最即将施法的敌人，并推迟其技能冷却。')
card('棘轮果','碎步',105,2.41,36,382,'打入倒钩，移动得越远承受的伤害越大。适合搭配击退。')
card('伏雷薯','地雷',65,5.5,262,130,'等待敌人靠近才触发范围爆炸；爆炸后重新布雷，无法对空。')
card('涡轮叶','风墙',125,3.02,53,496,'击退同路空军并清除全路敌人的加速，短暂减慢行军。')
card('离魂菇','倒戈',165,6.7,87,208,'使本路最强普通敌人袭击身边的同伴，并陷入短暂眩晕。')
card('拒马竹','长矛',100,1.5,55,539,'刺穿前三格的敌阵，对冲刺者和突进者造成双倍伤害。')
// One-off spells. All can be cast over an occupied square.
card('停摆莲','时停术',95,0,0,1,'冻结所选三路所有普通敌人 4.5 秒，拖延冲锋或关键施法。',16)
card('归零梅','清算术',115,0,0,1,'所选三路敌人失去护盾与甲板，禁疗、禁复生并沉默 7 秒。',12)
card('换轨瓜','改道术',65,0,0,1,'把目标行非首领全部迁往下一行，最下行迁到最上行。',10)
card('回春笋','急救术',70,0,0,1,'立即解冻怒气槽，三路友军回半血，驱散异常并免控 5 秒。',12)
card('引线花','引爆术',95,0,0,1,'引爆全场灼烧、毒和欠条，每个引爆点都会波及周围三路。',8)
card('忘忧草','重置术',85,0,0,1,'九格友军立刻发动并加速 4 秒。其他卡部署冷却减少 5 秒。',13)
card('逐客松','放逐术',105,0,0,1,'把本路普通敌人推回三格，破除其隐身。',11)
card('雷暴葫','天罚术',140,0,0,1,'雷击全场生命最高的五敌，每次溅射三路，湿身者承受双倍雷击。',16)
card('安魂萤','止战术',65,0,0,1,'所选行敌人遗言失效，11 秒内此行任一位置有一层防漏保险。',16)
card('因果镜','反演术',140,0,0,1,'三路敌人按已损生命的一半再受伤，单次上限 650。仅适合收尾。',14)
for(let a of allies)a[5]=1

// Role tells the player what a card does. Family describes how it works.
const plantRoles=['进攻','防御','混合','治疗','辅助','控制','经济','奇术']
const enemyRoles=['进攻','防御','突袭','治疗','辅助','干扰','混合','首领']
const byRole=[
 [0,3,6,7,8,9,11,12,13,14,16,17,18,20,22,24,25,26,36,47,50,51,55,57,59,60,61,62,63,64,65,72,81,84,87,93,96,107,110,114],
 [1,37,38,40,41,44,45,46,82,108],
 [10,15,21,23,39,42,43,49,53,56,58,66,71,76,85,88,92,111,115,116],
 [54,77,78,79,100,109],
 [19,31,48,52,74,80,83,86,102,112],
 [4,27,28,29,30,32,33,34,35,89,90,91,94,95,97,99,103,113],
 [2,67,68,69,70,73,75],
 [5,98,101,104,105,106]]
const byThreat=[[0,5,15,20],[1,11,16,26,27,32,34],[2,3,8,10,18,29],[4,13,23,25],[9,17,30,33],[12,14,19,24,28,31,36,38,39],[6,21,22,35,37],[7,40,41,42,43,44]]
const roleOf=k=>plantRoles[byRole.findIndex(a=>a.includes(k))]
const enemyRole=k=>enemyRoles[byThreat.findIndex(a=>a.includes(k))]
// More expensive permanent cards have longer deployment delays. Spells also pay for immediate impact.
const reprice={
 5:125,10:105,13:135,14:150,17:105,19:100,20:170,21:125,23:140,24:140,27:155,29:150,31:90,33:155,34:170,35:140,36:120,
 39:155,44:125,47:150,49:125,52:145,53:135,54:160,56:155,57:135,58:135,59:150,62:145,63:145,66:140,79:105,80:135,82:125,83:120,84:155,89:110,91:120,93:95,95:175,
 97:155,98:160,99:90,100:115,101:140,102:135,103:120,104:185,105:110,106:195}
for(let [i,c] of Object.entries(reprice))allies[i][2]=c
for(let [k,a] of allies.entries()){
 const c=a[2]
 a[3]=instant(k)?Math.max(a[3],Math.round(c/8.7)):
  Math.round(10*(.9+c*.013+Math.max(0,c-90)*.027+([1,37,38,39,40,41,42,43,44,45,46,93].includes(k)?1.55:0)))/10
}
const unionStart=allies.length
const unions=[]
function union(name,tag,cost,cd,period,damage,hp,parents,wave,kills,fee,desc,level=1){
 const k=allies.length
 card(name,tag,cost,period,damage,hp,desc,cd)
 unions.push({k,parents,wave,kills,fee,level})
}
union('雷潮王莲','季风雷场',265,17,2.28,95,355,[19,20],2,5,65,'浸湿三路前锋后雷击，再传导至全场至多三名湿身敌人。绝缘陶卫会减伤。')
union('棘心圣树','反伤再生',290,19,3.2,105,1830,[37,77],2,0,80,'受咬时反弹伤害。周期性治疗周围九格，生命过半时还会为邻居加盾。',2)
union('逆命青莲','逆疗续命',325,21,3.9,130,365,[49,54],3,20,110,'逆转三路敌人的治疗，同时救治全场生命比例最低者，使其 6 秒内免死一次。')
union('归谬之花','逻辑裁决',420,30,2.5,131,322,[57,58,59],3,25,155,'裁决三路前三敌。有盾则反转护盾，有两种异常则三倍伤害，否则施加易伤。')
union('星轨铃','霜星坠落',295,19.5,2.64,157,310,[6,4],2,8,85,'锁定三路前锋，陨星冻结范围内普通敌人 1 秒，已减速者承受额外伤害。')
union('永昼葵','昼夜更替',260,16,8,58,385,[2,74],2,0,75,'每次发动解冻并增加 11 怒气。能量低于 350 时产生能量，否则为周围九格加速。',2)
union('截时昙','时序断层',335,22,5.8,116,322,[27,29],3,18,110,'全场前三名普通敌人回到约 3 秒前的位置，并定身 1.4 秒。只剩首领时改为重击。')
union('万毒蔷薇','焚毒爆破',385,27,2.38,98,332,[17,18,23],4,32,135,'贯穿同路四敌。无毒则叠两层毒并腐蚀，有毒则引爆毒素波及三路并点燃。')
union('破界龙竹','破空显形',300,20,1.93,106,370,[10,8],2,10,90,'优先击落三路空军。最多揭露并碎甲三个目标，飞行者承受双倍伤害。')
union('冥河契兰','生死公约',445,32,3.17,148,395,[48,52,53],4,48,170,'三路最强两敌共担伤害，封锁死亡技能并签下欠条。4 秒后追加期间一半伤害。')
const SLAYER=allies.length
card('弑神者','三相神裁',5000,20,0,1880,'占 3×3 格，全场唯一。点空地中心种植，五路死线汇聚神眼。不可升阶。',65)
byRole[7].push(SLAYER)
function divineReady(owned,seen){return unions.every(u=>owned.includes(u.k))&&(seen&4095)===4095}
const recipe=k=>unions[k-unionStart]
const recipeNames=u=>u.parents.map(i=>allies[i][0]).join(' + ')
const recipeGoal=u=>'第 '+u.wave+' 波起  ·  '+(u.level>1?allies[u.parents[0]][0]+' 达到 2 阶':'累计击杀 '+u.kills+' 名')
function unlock(n,k,owned=[]){return !!allies[k]&&(k<unionStart||owned.includes(k))}

// The same profiles drive targeting, animation, deck validation and the field guide.
// General damage, triggered defenses and conditional utility are separate on purpose.
const moves=Array(allies.length)
function defineMove(mode,label,ids,reach=0){
 for(const k of ids){
  if(moves[k])throw Error('Overlapping actions '+k)
  moves[k]={mode,label,reach}
 }
}
defineMove('bolt','远程射击',[0,4,7,8,9,10,11,12,13,14,16,17,18,22,25,26,32,55,56,61,65,71,72,81,85,92,114,115])
defineMove('bolt','抛射爆破',[6,21])
defineMove('bolt','蜂群出击',[84])
defineMove('arc','雷电传导',[3,20,107])
defineMove('wave','沿路扩散',[19,23,29,94])
defineMove('cast','三相神裁',[SLAYER])
defineMove('cast','空间操控',[27,28,30,33,34,113])
defineMove('cast','范围施法',[24,31,35,36,91,95,111])
defineMove('cast','因果术式',[47,48,49,50,51,52,53,76,116])
defineMove('cast','条件判定',[57,58,59,60,62,63,64,66,110])
defineMove('counter','受咬反击',[1],148)
defineMove('counter','受咬反伤',[37])
defineMove('wall','受咬减速',[40])
defineMove('wall','吸引火力',[41])
defineMove('wall','受伤充能',[42])
defineMove('wall','阵亡守护',[43])
defineMove('wall','邻格减伤',[44])
defineMove('wall','相邻联防',[45])
defineMove('wall','破壁复生',[46])
defineMove('supply','产能',[2,67,68,69,70,73,75])
defineMove('supply','积攒怒气',[74])
defineMove('supply','产能与增益',[112])
defineMove('support','自身护盾',[38])
defineMove('support','治疗守护',[54,77,78,79,109])
defineMove('support','治疗与反伤',[108])
defineMove('support','邻格加速',[80])
defineMove('support','友军护盾',[82,86])
defineMove('sonar','侦测脉冲',[83])
defineMove('melee','两格重击',[15],296)
defineMove('melee','近身吞噬',[39],112)
defineMove('melee','前后夹击',[87],148)
defineMove('melee','三格突刺',[96],437)
defineMove('snare','捕空与近咬',[88],285)
defineMove('snare','两格布网',[89],301)
defineMove('trap','近身弹射',[90],144)
defineMove('trap','触发地雷',[93],114)
defineMove('instant','即时爆破',[5,101,104])
defineMove('instant','即时施法',[97,98,99,100,102,103,105,106])
const action=k=>moves[k],isBolt=k=>moves[k]?.mode==='bolt'
const passive=k=>['wall','counter'].includes(action(k).mode)
const noAttack=new Set(allies.map((_,i)=>i).filter(k=>passive(k)||['support','supply','sonar'].includes(action(k).mode)))
// These cards apply displacement, status or a contract. The condition itself
// resolves later via mend, death, shared damage, debt, or a hostile's own attack.
const utility=new Set([27,28,29,30,31,35,48,49,50,52,76,89,91,94,95])
const canOpen=k=>!instant(k)&&!noAttack.has(k)&&!utility.has(k)&&k!==113&&k!==SLAYER
const cycleSpeed=p=>utility.has(p.k)?(1+.15*(p.lv-1))*(p.climate??1)*(p.edict??1):1
const tripleAim=new Set([6,8,11,20,25,31,35,49,53,76,88,89,91,107,110,111,115,116])
const waveBoss=n=>n!==30&&n%6===5
const bossNames=['重低音暴君','日蚀吞金兽','雷网指挥官','寒潮钟匠','万相裁决者','深渊育母']
const bossTips=[
 '预警后轰炸横向三格。半血重启护盾。用替身引走重拳。',
 '周期性抽取能量化作护盾，专打生产者。用非门蕨反转护盾。',
 '锁定最密集的一列，轰炸并封技整列。错开部署，用净水蒲解封。',
 '击中整排并冻结攻击时钟。每次施法让敌军跃进，免控能阻止冻结。',
 '只记住最近六秒的不同攻击源。三种齐备击穿裁决甲。半血后轮流免疫一种主力。',
 '寄生后排，孵化复制体并吸取同伴的死亡能量恢复生命。逆疗能反制。']
const monsterData=[
 ['矿井掘客',270,46,59,17,'遁地至第四列，越过防线。显形或震地可提前拦截。'],
 ['伞翼信使',278,48,0,18,'给附近空军套盾，飞越壁垒。落地后失去授盾能力。'],
 ['蜃影刺客',220,60,80,18,'隐身时避开普通索敌，到左侧三列才暴露。用灯光照破。'],
 ['镀层铁卫',355,36,65,22,'六层甲板，每层抵挡一次命中。多段速射或破甲效果克制。'],
 ['噤声乐手',282,39,49,20,'周期封锁输出最高的同路植物。用净化或沉默抢先打断。'],
 ['孵化医师',306,34,41,23,'给同伴一次复活机会。截断遗言、群体封印均可破解。'],
 ['盗火贼',237,52,54,17,'偷走能量给自己充盾，及时破盾或压制技能。'],
 ['巡游炮手',314,31,51,20,'隔空点杀同路后排。诱饵、护盾和抗震根都能保护后排。'],
 ['镜甲反射者',388,38,57,24,'每三次受击反伤最后的攻击者。破甲、沉默可打断反射。'],
 ['搬运工',461,34,72,24,'周期性把身后一个同伴抛到自己前方。注意后方的空军和巨汉。'],
 ['换轨舞者',279,56,48,21,'周期性转去相邻防守最薄弱的路线。定身或眩晕可拖住。'],
 ['疫雾使',314,34,48,20,'对最密集的小片植物施毒。解毒、分散和抢杀后排有效。'],
 ['爆芯矿工',286,52,61,17,'死亡时炸伤附近植物。远距离收割或封住遗言。'],
 ['血契双子',433,42,69,21,'身旁有同族时分担伤害，治疗效果增强 50%。把它们分开或范围打击。'],
 ['复仇鼓手',305,38,47,22,'同路同伴倒下时为自己积累护盾并加速。优先狙杀。'],
 ['白骨术士',334,33,44,23,'周期性复活附近倒下的一名小鬼，用封技或截断压制。'],
 ['噬时者',396,40,54,25,'延后同路攻击进度，吞掉怒气。特殊技能即将发动时拦截。'],
 ['禁疗祭司',344,32,50,22,'给三路友军群体补血，给受伤植物施加禁疗。逆疗能反伤。'],
 ['三相哨卫',610,33,75,27,'记忆 6 秒内的攻击种类。连续单一攻击被吸收，三种攻击才能完全破防。'],
 ['纸替戏师',403,42,51,21,'首次致命命中会后跳并复活。封印或斩杀可免除第二条命。'],
 ['复制伯爵',374,39,54,22,'惩罚重复种植，封住场上最多的同类植物并吸取生命。'],
 ['破阵骑士',544,44,94,26,'周期冲刺穿过第一道阻挡。定身、减速、沉默均可拦截。'],
 ['共振水母',258,56,0,22,'空中唱歌给周围敌人加速并削弱远程火力。击落解除光环。'],
 ['灾厄档案员',407,38,67,24,'记录最后击中它的物种，施法时清空该物种的攻击进度。']
]
monsterData.push(
 ['绝缘陶卫',367,36,59,19,'吸收雷击并封住周围的导电效果。先破甲或用毒火。'],
 ['静水修士',330,34,58,22,'为周围同伴驱散元素附着。被沉默后无法净化。'],
 ['掠影镰刀',298,45,51,21,'折射跨路与范围伤害，怕本路的穿透与多段攻击。'],
 ['孢囊巨腹',610,32,68,29,'每次中毒或灼烧时转化其持续伤害为治疗。用逆疗反制。'])
monsterData.push(
 ['封怒冰巫',366,34,48,27,'施法打断怒放并冻结怒气槽 6 秒，期间不能积攒或释放。怒芽椒或回春笋可解冻。'],
 ['收租蛞蝓',474,28,57,24,'截走植物产能的一半化作护盾，同场只收一次。薄利豆免税，非门蕨能用护盾反杀。'],
 ['拆枝猎手',395,41,65,26,'优先封锁联合体，其次追杀高阶植物，连续造成伤害。诱饵可转移攻击，净化可解封。'],
 ['迟滞巫',385,32,46,23,'把剩余冷却最长的卡再延后 4 秒。忘忧草能削减全卡冷却，沉默可阻止施法。'])
foes.push(...monsterData)
const aerial=e=>[2,9,30].includes(e.k)&&!e.ground
const special=e=>!!e.marching||[4,9,12,13,14,15,17,18,19,23,24,25,28,29,30,31,33,36,37,38,39].includes(e.k)
const lastWords=e=>[6,20,23,27].includes(e.k)||e.revive
// Reinforcement rosters by stage. Threats move from a single trick to overlapping counters.
const threats=[
 [],[3],[11],[9,11],[8,9],[11,8],
 [18,8],[10,12],[9,30],[20,11],[14,15],[14,16,9],
 [13,12],[10,23,20],[9,30,18],[16,11,17],[19,25,21],[12,15,19,26],
 [24,29,16],[14,22,26],[13,27,23,20],[30,10,9,26],[26,19,15,24],[29,24,12,26,30],
 [28,18,22,26,16],[14,24,25,26,29],[10,8,13,23,26,31],[17,20,29,28,26,30],[11,21,16,27,26,31],[26,28,25,13,31,30,24],[]]
for(let [n,ids] of [[12,[32]],[15,[33]],[16,[34]],[17,[32]],[18,[35]],[19,[32]],[20,[33]],[21,[34]],[22,[35]],[23,[32,33]],[24,[35,34]],[25,[32,33]],[26,[35]],[27,[34]],[28,[32,33]],[29,[32,34]]])threats[n].push(...ids)
const disruptors={9:[37],11:[39],13:[38],14:[36],16:[37],17:[39],18:[36],19:[37],20:[38],21:[39],22:[36,38],23:[36,39],24:[38,37],25:[37,36],26:[39,38],27:[36,39],28:[37,38,39],29:[36,38,39]}
// One-heart rulesets have an independent opening budget to accommodate the 16-unit cap.
const chapterBudget=[0,12,45,122,195]
const openingBudgets={13:495,16:530,17:605,18:477,19:757,20:567,21:717,23:652,24:755,25:915,26:760,27:955,28:860,29:810}
const eliteBudgets={13:495,16:530,17:650,18:612,19:972,20:612,21:772,23:857,24:890,25:1140,26:795,27:1000,28:1175,29:1010}
const startingEnergy=(n,elite=false)=>n===30?445:((elite?eliteBudgets:openingBudgets)[n]??(stages[n][5]+chapterBudget[chapter(n)]))
const focusPlans=[
 [0,1,2,3,4,5,6],
 [0,1,2,4,15,5,37],
 [0,12,2,10,3,1,5],
 [0,8,2,12,13,5,3],
 [0,8,2,31,6,1,5],
 [0,12,2,31,6,5,3],
 [0,72,2,4,15,96,5],
 [0,83,2,4,6,35,100],
 [0,2,8,6,88,3,104],
 [0,2,12,6,53,37,5],
 [7,67,10,6,58,41,5],
 [0,2,58,6,10,8,5],
 [7,2,53,6,37,35,98],
 [17,2,83,6,23,3,101],
 [0,2,8,6,25,3,104],
 [7,2,10,6,11,3,98],
 [7,2,53,6,49,3,5],
 [23,2,8,6,53,3,5],
 [14,2,79,6,53,3,103],
 [59,2,58,6,10,3,104],
 [23,67,53,6,17,3,101],
 [23,2,83,6,8,3,5],
 [19,2,79,20,10,3,98],
 [23,2,53,6,4,3,5],
 [23,2,53,6,10,3,5],
 [19,2,49,20,10,3,5],
 [17,2,83,6,23,3,5],
 [19,2,31,20,10,3,5],
 [23,67,58,6,53,3,98],
 [23,2,49,6,53,3,5],
 [0,2,83,6,53,3,5]
]
// Hidden endless-only encounters have their own identity space, outside the regular roster.
const LORD=99
const monarchs=[
 ['千面骰王','命运重掷','全场威力与发动速度被改写','降临时及每 4 秒重掷全场主动植物。红骰把威力压到 20%，金骰提升至 200%。纯控制和标记类改写发动速度。','净化可保护关键植物。金骰出现时用怒放抢攻。','#ff88d7','#96176d',3.2,53,815],
 ['猩宴饕皇','万骨归宴','全场死亡为饕皇献祭','每阵亡一株植物或一名未封印的敌军，恢复 5% 生命，攻击增加 25%，移速增加 8%。最多吞噬 10 次。','用截命杉封住敌人。用倒因果逆转治疗。','#ff6146','#9c1426',3.6,49,785],
 ['烬旗征王','血色远征','全场敌军获得征王加护','五路普通僵尸与首领先锋获得 75% 减伤，移速提升 50%，近战伤害变为 3 倍。新抵达的部队同样受益。','用锈蚀蕨破除受击目标的减伤，用控制拖住先锋。','#ffc957','#bf3919',3.7,52,895],
 ['逆钟巫皇','昨日不死','全军回溯生命','每 8 秒回溯魔王本周期损失的生命，最多回满上限的 25%。全场其他敌军恢复 60% 最大生命。共 3 次。','用截命杉禁疗，或在回溯前施加逆疗。','#71edff','#2257b7',3.1,51,808],
 ['镜渊女皇','同声相斥','全军免疫同种连续攻击','每个敌人各自记忆上次命中的植物种类。相同物种的后续伤害全部无效，直到另一种植物命中它。','交替使用多种攻击。毒和灼烧也能改写记忆。','#d8acff','#6334ba',3.45,54,840],
 ['鎏金债主','万物有价','征收全场 80% 能量收入','自然回复、击杀赏金和植物产能都被征收 80%。每点转化为 60 点护盾，护盾上限为最大生命的 75%。','用非门蕨反转护盾。破甲可暂停征税。','#ffe06b','#ba6f12',3.35,51,805],
 ['枯月圣母','回春禁令','逆转治疗并汲取全场生命','实际治疗变为双倍损血，单次最多损失当前生命的 80%。每 5 秒吸走全场植物 15% 当前生命。圣母收到流失量 8 倍的治疗。','净化可抵御两种汲取。先用净水蒲或回春笋。','#90ff9a','#137454',3.3,52,850],
 ['缄默刑王','一族一席','全场同种植物只许一株行动','每个物种只允许最靠左的一株主动植物发动，其余全部停摆。同列时保留先种的那株。净化保护与被动防御除外。','让最强的一株站在左侧，用净化唤醒其他同类。','#ff9582','#9c304d',3,50,900],
 ['织界蛛后','经纬错位','同时错移三列植物','每 5 秒，紫框内最多三列植物连同空位循环下移两路。最下两路绕回顶部，移位后保留新位置。','每列中有一株受到净化保护，就能稳住该列。','#f092ff','#632898',3.5,52,830],
 ['幽渡冥君','黄泉赦令','普通僵尸与先锋可返生两次','五路普通僵尸及首领先锋可返生两次，依次恢复 90% 和 60% 生命。分裂体、轮末首领和魔王除外。','用判词花处决，或用归零梅、截命杉禁止复生。','#66ffea','#126a85',3.65,49,875],
 ['星秤狱主','众生代偿','全场替身承担 95% 伤害','每 6 秒召来两名重甲护卫。场上生命最高的普通僵尸或先锋替魔王承担 95% 直接伤害。没有替身时失效。','破甲可切断代偿。也能先用范围攻击清理替身。','#9cbdff','#263688',3.45,50,865],
 ['终焉龙帝','怒火买路','征收 60 怒气或越过防线','每 8 秒强征 60 怒气。怒气不足时，龙帝越过一格，无视沿途阻挡，同时将全场未净化植物的发动推迟 2 秒。','用怒芽椒供怒并解冻，保留至少 60 怒气。','#ff9e38','#ab2022',3.9,55,965]
].map(([name,law,brief,rule,tip,color,dark,factor,v,atk],id)=>({id,name,law,brief,rule,tip,color,dark,factor,v,atk}))
const royalArmor=.96,royalHitCap=.02,royalSecondCap=.06
const lawPeriod=[4,0,0,8,0,0,5,0,5,0,6,8]
const endlessBossBase=round=>3600+Math.min(10,round-1)*280
const campaignBossHP=[3400,5450,7480,10200,15100]
const peakBossHP=Math.round(campaignBossHP.at(-1)*1.5*1.15)
function lordStats(id,w){
 const round=roundOf(w),final=endlessStats(round*ROUND_SIZE),m=monarchs[id]
 const hp=Math.round((peakBossHP+Math.round(endlessBossBase(round)*final.hp))*m.factor)
 return {hp,v:m.v,atk:Math.ceil(m.atk*final.attack)}
}
const enemyBite=e=>e.k===LORD?e.strength*(1+.25*e.feast):e.marching?118:foes[e.k][3]
const ordinary=e=>e.k!==LORD&&e.k!==7
const legion=e=>ordinary(e)||e.marching
const lordSound=id=>45+id
const lordTypes=(e,now)=>{
 let n=0
 for(const at of e.mark.values())if(now-at<=5)n++
 return n
}
// Only damage already paid by the crown occupies its rolling budget. No deferred overflow.
function limitLordHit(e,damage,now){
 const q=e.wounds
 while(q.length&&now-q[0].at>=1){e.taken-=q[0].value;q.shift()}
 if(!q.length)e.taken=0
 const paid=Math.min(damage,e.max*royalHitCap,Math.max(0,e.max*royalSecondCap-e.taken))
 if(paid<damage)e.cappedAt=now
 if(paid>0){
  if(q.at(-1)?.at===now)q.at(-1).value+=paid
  else q.push({at:now,value:paid})
  e.taken+=paid
 }
 return paid
}
// Older offline saves retain position, damage fraction, attack targets and spell timers.
function empowerLord(e,w){
 const {hp,v,atk}=lordStats(e.lordId,w)
 const ratio=hp/e.max
 e.hp*=ratio;e.anchor*=ratio;e.max=hp;e.v=v
 e.strength=atk/endlessStats(w).attack
 e.wounds=[];e.taken=0;e.cappedAt=-1;e.resolve=0;e.brace=0
 e.columns=e.column>=0?[e.column]:[]
 if(e.lordId===6||e.lordId===10)e.pulse=lawPeriod[e.lordId]
 if(e.aim&&!e.aim.cells)e.aim.cells=[{r:e.aim.r,c:e.aim.c}]
}
// Odds follow the lifetime round of this run, independent of the map shuffle.
const FIRST_LORD_ROUND=6
const lordChance=round=>Math.min(5,Math.max(0,round-FIRST_LORD_ROUND+1))/5
function rollEncounter(g,round){
 const chance=lordChance(round)
 return chance===1||chance>0&&g.lordRand()<chance
}
const lordLimit=round=>round>=21?3:round>=16?2:1
function drawMonarchs(g,round){
 // The whole group is fixed before the player sees the new round.
 if(!rollEncounter(g,round))return []
 const roll=n=>Math.floor(g.lordRand()*n)
 const limit=lordLimit(round),count=limit===1?1:limit-1+roll(2)
 const wave=(round-1)*ROUND_SIZE+2+roll(3)
 const plans=[]
 const lanes=count===3?[0,2,4]:[0,1,2,3,4]
 const first=5+roll(3)
 for(let i=0;i<count;i++){
  if(!g.lordBag.length){
   const bag=monarchs.map(m=>m.id)
   for(let j=bag.length-1;j>0;j--){const k=roll(j+1);[bag[k],bag[j]]=[bag[j],bag[k]]}
   g.lordBag=bag
  }
  // When a party spans two shuffles, skip a repeat without discarding it.
  let index=g.lordBag.length-1
  while(plans.some(p=>p.lordId===g.lordBag[index])||(!i&&g.lordBag[index]===g.lastLordId))index--
  const lordId=g.lordBag.splice(index,1)[0]
  const r=lanes.splice(roll(lanes.length),1)[0]
  if(count===2&&!i)for(let j=lanes.length-1;j>=0;j--)if(Math.abs(lanes[j]-r)<2)lanes.splice(j,1)
  plans.push({k:LORD,lordId,wave,r,at:first+3*i})
 }
 return plans
}

// Wave numbers stay cumulative for saves, evolution requirements and per-wave skills.
const ROUND_SIZE=5
const roundOf=w=>Math.ceil(Math.max(1,w)/ROUND_SIZE)
const waveOf=w=>(Math.max(1,w)-1)%ROUND_SIZE+1
const waveLabel=w=>'第 '+roundOf(w)+' 轮 · 第 '+waveOf(w)+' 波'
function endlessStats(w){
 const n=Math.max(0,w-1),round=roundOf(w),wave=waveOf(w)
 const hp=1+.04*n+.001*n*n,attack=1+.025*n+.0003*n*n,plant=1+.01*n
 const count=Math.min(38,4+Math.floor(n*.84+Math.sqrt(n)))
 const eliteRate=Math.min(.92,.10+.08*(round-1)+.012*(wave-1))
 const bosses=wave<ROUND_SIZE?0:round>=8?3:round>=4?2:1
 // Regular formations eventually include mobile bosses, including in the finale.
 const advance=round>=9||(round>=6&&wave>=10-round&&wave<ROUND_SIZE)
 const marching=advance?Math.min(4,1+Math.floor((round-6)/4)):0
 return {round,wave,hp,attack,plant,count,eliteRate,bosses,marching}
}
const bossFormAt=w=>(roundOf(w)-1)%bossNames.length
const mainBoss=e=>e.k===7&&!e.marching
function endlessWave(w){
 const {round,wave,count,eliteRate,bosses,marching}=endlessStats(w)
 const base=w<=2?[0,0,0,3]:w<=5?[0,0,3,2,4,6]:[0,2,3,4,6,9,14,18,22]
 // Rotate groups of enemies that complement one another, keeping each round scoutable.
 const squads=[
  [1,11,12,5,15,8,16,19], [29,17,30,12,8,15,5,20], [26,25,13,23,27,17,11,5],
  [30,29,32,34,36,15,24,26], [28,38,31,16,33,35,25,26], [37,16,39,36,32,5,29,26],
  [21,21,25,35,13,27,33,38], [10,8,30,36,31,34,29,26]
 ]
 const pool=round<=3?squads[round-1]:squads[3+(round-4)%5]
 const strong=round===1?pool.slice(0,Math.min(8,wave*2)):pool
 // Independent randomness keeps the five-wave preview identical to the actual lineup.
 let seed=(w*7907+631)>>>0
 const rand=()=>((seed=(Math.imul(seed,1664525)+1013904223)>>>0)/4294967296)
 const list=[],lanes=[2,1,3,0,4],quota=Math.round(count*eliteRate)
 let t=0,j=0
 for(let i=0;i<count;i++){
  const r=i<5?lanes[(i+2*(w-1))%5]:Math.floor(rand()*5)
  const elite=Math.floor((i+1)*quota/count)>Math.floor(i*quota/count)
  const k=elite?strong[(j+wave-1)%strong.length]:pick(base,rand)
  if(elite)j++
  if(i)t+=Math.max(.48,Math.min(2.35,11/count))*(.82+.36*rand())
  list.push({r,k,at:t,elite})
 }
 for(let i=0;i<bosses;i++){
  const r=([[],[2],[1,3],[0,2,4]])[bosses][i]
  list.push({k:7,r,at:i*.67,form:(bossFormAt(w)+i)%6,group:bosses})
 }
 for(let i=0;i<marching;i++){
  list.push({k:7,r:lanes[(w+i*2)%5],form:(bossFormAt(w)+wave+i)%6,marching:true,at:t*(i+1)/(marching+1)})
 }
 return list.sort((a,b)=>a.at-b.at)
}

// Keep the impact and reward inside the right edge, clear of the rage button.
const flattenX=e=>Math.min(e.x,e.r===4&&!mainBoss(e)?1360:1480)
const foeY=e=>e.k===LORD?xy(e.r,0)[1]-89:mainBoss(e)?(e.group===3?342+e.r*84:e.group===2?401+(e.r-1)*114:507):xy(e.r,0)[1]-(aerial(e)?115:67)
// A shallow approach accelerates into a tight spiral. Limit the transverse
// displacement of distant lanes so even corner casts stay on the board.
function infallPoint(v,a,q){
 const phi=5.15*q*q*q,along=Math.cos(phi),across=Math.sin(phi)*a.bend
 const radius=(1-q)*(.78*q+1)*(1+a.lift*Math.sin(q*Math.PI))
 return {x:v.x+radius*(a.dx*along-a.dy*across),y:v.y+radius*(a.dy*along+a.dx*across)}
}
const distance=(a,b)=>Math.hypot(a.x-b.x,(a.r-b.r)*134)
const totalBad=e=>['slow','burn','venom','wet','stun','silence','rust','debt','light','curse'].filter(k=>e[k]>0).length
const occupiesRow=(p,r)=>p.r===r||p.k===SLAYER&&Math.abs(p.r-r)<=1
const statusKeys=['slow','burn','venom','wet','stun','silence','rust','light','curse','ground','seal','haste','fuse','will','oath','share','reward','barb','weak']
const best=(arr,fn)=>arr.reduce((a,b)=>a==null||fn(a)<fn(b)?b:a,null)
// Biome bonuses modify the base power, not the deployment cost or attack interval.
const habitats=[
 {bonus:[67,68,69,70,72,73,75,77,78,79,85,109],weak:[18,26,95],names:'生长、医护',averse:'毒莓、余烬与倒戈',rule:'rich',detail:'能量加速回复，医护与部分生产者增效'},
 {bonus:[9,17,24,26,51,55,74,96,114],weak:[19,21,40,77],names:'炎系与冲锋反制',averse:'潮汐、霜壳与春雨',rule:'wind',detail:'阵风加速敌军，炎系植物更强'},
 {bonus:[3,19,20,21,24,31,83,107],weak:[17,26,74],names:'雷电、潮汐与侦察',averse:'烛心、余烬与怒芽',rule:'storm',detail:'每 12 秒落雷，雷系与潮汐植物更强'},
 {bonus:[4,21,22,40,45,54,89,111],weak:[2,72,73,84],names:'冰霜与结晶',averse:'蜜铃、年轮、秋收与蜂群',rule:'ice',detail:'冰风周期冻结一列，耐寒植物免冻'},
 {bonus:[47,48,49,50,51,52,54,56,57,58,59,66,95,110,116],weak:[67,69,70,77,78],names:'因果与逻辑',averse:'部分生产者与医护',rule:'rage',detail:'敌人半血加速，因果与逻辑植物更强'}
]
function affinity(b,k){
 const h=habitats[b]
 return h?.bonus.includes(k)?1.25:h?.weak.includes(k)?.85:1
}
function bloomPower(p){return [0,1,1.68,2.57][p.lv]*p.boost*(p.climate??1)*(utility.has(p.k)?1:p.edict??1)}
const explosionRadii={5:219,6:164,17:203,21:153,24:152,26:207,34:153,66:148,90:152,93:154,101:167,104:146,111:202,114:147}
const power=bloomPower

const soundId=e=>e.k===LORD?lordSound(e.lordId):e.k===7&&e.form?foes.length+e.form-1:e.k
function contactEngine(binary){
 try{
  const api=new WebAssembly.Instance(new WebAssembly.Module(binary)).exports
  const grid=new Int32Array(api.ram.buffer,0,40),pairs=new Float64Array(api.ram.buffer,256,4096),result=new Int32Array(api.ram.buffer,33280,2048)
  return (plants,mobs)=>{
   const n=mobs.length
   if(n>2048)return null
   grid.fill(0)
   for(let i=0;i<plants.length;i++){
    const p=plants[i]
    if(p.hp>0)grid[p.r*8+p.c]=i+1
   }
   for(let i=0;i<n;i++){pairs[2*i]=mobs[i].x;pairs[2*i+1]=mobs[i].r}
   api.contacts(n)
   return result
  }
 }catch(_){return null}
}
const wasmContacts=contactEngine(new Uint8Array([/*contact-binary*/]))
class Battle {
 constructor(n,notify=()=>{},elite=false,deck=focusPlans[n],owned=[],geoRand=Math.random,lordRand=Math.random){
  this.divine=null;this.vortex=null;this.release=null;this.terminus=null
  this.contacts=wasmContacts;this.owned=owned.slice()
  this.deck=[...new Set(deck)].filter(k=>Number.isInteger(k)&&unlock(n,k,this.owned)).slice(0,7);this.lockout=0;this.rowLoss=[0,0,0,0,0];this.safe=[0,0,0,0,0];this.events=[];this.graves=[];this.sim=false;this.pulseTime=n===28?14:48;this.curseCells=[]
  this.elite=elite&&n<30;this.limit=this.elite?16:40;this.bosses=[];this.alerts=[];this.scaling=endlessStats(1)
  this.n=n;this.def=stages[n];this.mod=rule(n);this.ch=chapter(n);this.notice=notify
  this.seed=331+(n+1)*973;this.rand=()=>((this.seed=Math.imul(this.seed,1664525)+1013904223>>>0)/4294967296)
  this.uid=0;this.plants=[];this.mobs=[];this.shots=[];this.fx=[];this.rocks=[];this.gold=[]
  this.cd=Array(allies.length).fill(0);this.energy=startingEnergy(n,this.elite);this.hp=this.elite?1:3;this.time=0;this.running=false;this.result='';this.wave=0;this.kills=0
  this.rageIce=0;this.rage=0;this.buff=0;this.storm=12;this.freeze=-1;this.howling=false
  this.rest=0;this.last=0;this.due=0;this.queue=[];this.loss=0;this.waveTime=0;this.roundTime=0
  if(this.mod==='rock'||n===29)for(let r=0;r<5;r++)this.rocks.push(8*r+Math.floor(this.rand()*4)+(n===28?3:1))
  if(this.mod==='gold'||n===29)for(let r=0;r<5;r++)this.gold.push(8*r+(r*3+n)%4)
  this.lordRand=lordRand;this.lordBag=[];this.lordPlans=[];this.lords=[];this.roundLords=[]
  this.lastLordRound=0;this.lastLordId=null;this.invader=null;this.invaderRow=null
  this.region=this.ch;this.between=false;this.regionBag=[];this.geoRand=geoRand
  if(n===30){this.region=-1;this.rotateRegion()}
  this.prepare()
 }

 get lord(){return this.lords[0]??null}
 isOmen(plan){
  return this.running&&plan.wave===this.wave&&lordChance(this.round)>0&&
   (this.lastLordRound!==this.round||!this.roundLords.includes(plan.lordId))
 }
 get omen(){return this.lordPlans.find(p=>this.isOmen(p))??null}
 holder(id){
  for(let i=0;i<this.lords.length;i++){
   const e=this.lords[i]
   if(e.lordId===id&&e.hp>0)return e
  }
  return null
 }
 law(id){return !!this.holder(id)}
 enthrone(e,id){
  if(this.lastLordRound!==this.round)this.roundLords=[]
  this.lastLordRound=this.round;this.lastLordId=id
  this.roundLords.push(id);this.lords.push(e)
  Object.assign(e,{lordId:id,feast:0,rewinds:3,anchor:e.hp,pulse:lawPeriod[id],mirror:-1,column:-1,cast:0,slam:6,aim:null})
  empowerLord(e,this.wave)
  if(id===0)this.rollFate(e)
  if(id===8)this.markColumn(e)
  if(id===10)this.summonVassals(e)
  this.refreshLaw()
  this.notice('lordEnter',id)
 }
 summonVassals(e){
  for(const offset of [1,4])this.spawn(11,(e.r+offset)%5,Math.min(1556,e.x+100))
 }
 markColumn(e){
  const pool=[...new Set(this.plants.filter(p=>p.hp>0).map(p=>p.c))]
  e.columns=[]
  while(pool.length&&e.columns.length<3)e.columns.push(pool.splice(Math.floor(this.lordRand()*pool.length),1)[0])
 }
 rollFate(e){
  for(const p of this.plants){
   p.fate=0
   if(p.hp<=0||passive(p.k)||p.clean)continue
   p.fate=this.lordRand()<.78?.2:2
   if(p.fate>1)this.word(p.x,p.y-54,'金骰 ×2','#ffe371')
  }
 }
 refreshLaw(){
  if(this.law(0))for(const p of this.plants)p.edict=p.clean?1:p.fate||1
  if(!this.law(7))return
  const first=new Map()
  for(const p of this.plants)if(p.hp>0&&!passive(p.k)){
   if(!first.has(p.k)||first.get(p.k).x>p.x)first.set(p.k,p)
  }
  for(const p of this.plants)p.suppressed=!p.clean&&first.has(p.k)&&first.get(p.k)!==p
 }
 endLaw(e){
  const index=this.lords.indexOf(e)
  if(index<0)return
  this.lords.splice(index,1)
  e.aim=null
  if(e.lordId===0)for(const p of this.plants){p.edict=1;p.fate=0}
  if(e.lordId===7)for(const p of this.plants)p.suppressed=false
  if(e.lordId===4)for(const m of this.mobs)m.mirror=-1
 }
 lordBreach(e){
  if(e.hp<=0||this.result)return
  // Crossing spends one heart. No kill, drops, death effects or extra attack.
  e.hp=0
  this.endLaw(e)
  this.hp=Math.max(0,this.hp-1)
  if(this.hp===0){
   this.invader=e.lordId;this.invaderRow=e.r
   this.result='lose';this.running=false
  }
  this.effect('explode',121,xy(e.r,0)[1]-65,monarchs[e.lordId].color,.63,{s:132})
  this.notice('lordBreach',e.lordId)
 }
 devour(x,y){
  const e=this.holder(1)
  if(!e||e.feast>=10)return
  e.feast++;this.mend(e,e.max*.05)
  this.effect('zap',x,y,'#ff6d58',.33,{ex:e.x,ey:foeY(e)})
 }
 levy(amount,continuous=false){
  const e=this.holder(5)
  if(!e||e.rust)return amount
  const fee=continuous?amount*.8:Math.floor(amount*.8)
  if(!this.terminus)e.shield=Math.min(e.max*.75,e.shield+fee*60)
  return amount-fee
 }
 royalGuard(e){return this.law(2)&&legion(e)}
 pulseLaw(e){
  const id=e.lordId
  if(id===0){this.rollFate(e);this.refreshLaw()}
  if(id===3&&e.rewinds>0){
   const lost=Math.min(e.max*.25,e.anchor-e.hp)
   if(lost>0)this.mend(e,lost)
   for(const z of this.mobs)if(z.hp>0&&legion(z))this.mend(z,z.max*.6)
   e.anchor=e.hp;e.rewinds--
  }
  if(id===6){
   let drained=0
   for(const p of this.plants)if(p.hp>0&&!p.clean){
    const loss=p.hp*(this.terminus?.015:.15);drained+=loss;p.hp-=loss
    this.effect('pop',p.x,p.y-55,'#8cf994')
   }
   this.mend(e,drained*8)
  }
  if(id===8){
   for(const c of e.columns){
    // The nine occupied cells stay anchored. Rotate only the remaining rows.
    const free=[0,1,2,3,4].filter(r=>!this.crater(r,c)&&!(this.divine&&Math.abs(this.divine.c-c)<=1&&occupiesRow(this.divine,r)))
    const col=this.plants.filter(p=>p!==this.divine&&p.c===c&&p.hp>0)
    if(!col.some(p=>p.clean))for(const p of col){
     this.effect('pop',p.x,p.y-45,'#fc95ff')
     p.r=free[(free.indexOf(p.r)+(free.length===5?2:1))%free.length];p.y=xy(p.r,p.c)[1]
     this.effect('up',p.x,p.y-42,'#fb97ff')
    }
   }
   this.markColumn(e)
  }
  if(id===10)this.summonVassals(e)
  if(id===11){
   if(this.rage>=60){this.rage-=60;this.word(e.x,foeY(e),'怒气 −60','#ffad4b')}
   else{
    for(const p of this.plants)if(!p.clean&&!passive(p.k))p.timer+=2
    e.x-=146
    this.effect('explode',e.x,foeY(e),'#ff6829',.45,{s:94})
    if(e.x<111){this.lordBreach(e);return}
   }
  }
  if(e.hp>0){e.cast=.54;this.notice('zSkill',soundId(e),e.x)}
  e.pulse=id===3&&!e.rewinds?0:lawPeriod[id]
 }
 lordTick(e,dt){
  e.cast=Math.max(0,e.cast-dt)
  e.brace=Math.max(0,e.brace-dt);e.resolve=Math.max(0,e.resolve-dt)
  if(e.pulse>0&&(e.pulse-=dt)<=0)this.pulseLaw(e)
  if(e.hp<=0||this.result)return
  // An interruption cancels one volley. None of the twelve laws depend on casting.
  if(e.silence&&e.aim&&!e.resolve){
   e.aim=null;e.slam=4;e.resolve=10
   this.word(e.x,foeY(e),'打断','#a8ffff')
   return
  }
  if(e.aim){
   if((e.aim.t-=dt)>0)return
   const cells=e.aim.cells
   e.aim=null;e.cast=.49;e.slam=6
   for(const {r,c} of cells){
    const p=this.plantAt(r,c),[x,y]=xy(r,c)
    if(p)this.hurt(p,enemyBite(e)*.9,e,true,{r,c})
    this.effect('zap',e.x,foeY(e),monarchs[e.lordId].color,.3,{ex:x,ey:y-50})
    this.effect('explode',x,y-48,monarchs[e.lordId].color,.48,{s:80})
    if(e.hp<=0||this.release)break
   }
   this.notice('zAttack',soundId(e),e.x)
  }else if((e.slam-=dt)<=0){
   const cells=[]
   for(let r=0;r<5;r++){
    const p=best(this.plants.filter(p=>p.hp>0&&occupiesRow(p,r)),p=>p.x)
    if(p)cells.push({r,c:p.c+(p===this.divine?1:0)})
   }
   if(cells.length)e.aim={cells,t:1.9}
   else e.slam=.6
  }
 }
 get boss(){return this.bosses[0]}
 get alert(){return this.alerts[0]}
 get round(){return roundOf(this.wave)}
 get waveInRound(){return waveOf(this.wave)}
 setRegion(b){
  this.region=b
  if(this.n===30)this.mod=habitats[b].rule
  this.storm=12;this.freeze=-1;this.howling=false
  for(let p of this.plants)p.climate=affinity(b,p.k)
 }
 rotateRegion(){
  if(!this.regionBag.length){
   const bag=[0,1,2,3,4]
   for(let i=4;i>0;i--){const j=Math.floor(this.geoRand()*(i+1));[bag[i],bag[j]]=[bag[j],bag[i]]}
   if(bag[4]===this.region)[bag[4],bag[0]]=[bag[0],bag[4]]
   this.regionBag=bag
  }
  this.setRegion(this.regionBag.pop())
 }
 intermission(){
  this.running=false;this.between=true;this.lastRegion=this.region
  this.rest=0
  this.shots.length=this.events.length=this.fx.length=0
  this.graves=[];this.buff=0;this.rageIce=0;this.alerts.length=0
  if(!this.terminus)this.rotateRegion()
  else this.expireEndMap(this.wave+1)
  this.prepare()
  this.notice('between')
 }
 changeDeck(d){
  if(this.n!==30||this.running||!Array.isArray(d)||d.length!==7||new Set(d).size!==7||
    d.some(k=>!Number.isInteger(k)||!unlock(30,k,this.owned)))return false
  if(!this.plants.some(p=>canOpen(p.k))&&!d.some(canOpen))return false
  this.deck=d.slice()
  return true
 }
 prepare(){
  const n=this.n,w=this.wave+1,mod=this.mod
  if(n===30){
   const first=w-waveOf(w)+1
   if(this.roundStart!==first){
    this.lordPlans=drawMonarchs(this,roundOf(first))
    this.roundStart=first
    this.roundPlan=Array.from({length:ROUND_SIZE},(_,j)=>endlessWave(first+j))
   }
   this.next=this.roundPlan[waveOf(w)-1].slice()
   this.preview=[...new Set(this.next.slice(0,5).map(a=>a.r))]
   return
  }
  const d=n,pool=this.def[2]
  const rows=[...this.def[3]].map(Number)
  let count=Math.floor(2.6+d*.32+w*(.97+d*.014))
  if(n===0)count=w+1
  if(mod==='rush')count=Math.ceil(count*.88)
  const list=[]
  let delay=0
  for(let i=0;i<count;i++){
   let r=rows[(i+(w-1)*2)%rows.length]
   if(i>=rows.length)r=pick(rows,this.rand)
   if(mod==='split')r=(w%2?[0,4]:[1,3])[i%2]
   if(n===0&&w===1)r=2
   let k=Number(pick(pool,this.rand))
   if(i===0&&w===1)k=({2:1,6:3,8:2,12:4,15:5,20:6})[n]??0
   if(mod==='air'&&i%2===1)k=2
   if(w===1&&i<4&&i>0&&k===5)k=0
   if(n===0&&w===3)r=[1,3,2,1][i]
   if(n===28&&w<=2&&k===5)k=1
   if(n===28&&w<=2&&k===4&&i%2===0)k=0
   if(n===29&&w===1&&k===5)k=1
   if(n>2&&n<13&&w===this.def[4]&&i%4===2)k=1
   if(i>0)delay+=mod==='split'&&i%2===1?.16:mod==='rush'?.84:Math.max(.54,Math.min(2.7,10/count))*(.78+.46*this.rand())
   list.push({r,k,at:delay})
  }
  if(this.elite&&n<18){
   let surprise=rows[(n+w*3)%rows.length]
   delay+=.71;list.push({r:surprise,k:w>1?3:0,at:delay})
   if(w===this.def[4]){delay+=.76;list.push({r:surprise,k:n<3?0:1,at:delay})}
  }
  if(mod==='boss'&&w===this.def[4])list.unshift({r:2,k:7,at:0,form:this.ch})
  const idx=n
  const extra=threats[idx]
  if(extra.length){
   const density=idx<6?.18:idx<12?.28:idx<18?.38:idx<24?.45:.54
   let num=Math.max(1,Math.round(density*count))
   let batch=extra.filter(k=>!(w===1&&idx>10&&[26,28,30,31].includes(k)))
   if(!batch.length)batch=extra
   for(let i=0;i<num;i++){
    let pos=Math.floor((i+1)*count/(num+1))
    let slot=list[pos+(list[0].k===7?1:0)]
    slot.k=batch[(w-1+i)%batch.length]
   }
   if(idx>=11&&w>1){
    const r=pick(rows,this.rand)
    const bonus=1+Math.floor((idx-11)/7)+(this.elite?1:0)
    for(let j=0;j<bonus;j++){
     let k=j===0&&idx>=17?26:pick(batch,this.rand)
     list.push({r:(r+(j%2))%5,k,at:delay*.6+j*.47})
    }
    if(idx>=24&&w>=3)list.push({k:26,at:delay*.83,r:(r+3)%5})
   }
  }
  if(idx>=16){
   for(let q of list)q.at*=w===1?1.38:w===2?1.18:1
   if(w===1&&idx>=23)for(let q of list)if(q.k===25&&q.at<6)q.k=4
  }
  // A three-lane formation of resonant guards closes the last wave.
  if(idx>=5&&idx<17&&w===this.def[4]){
   for(let j=0;j<3;j++)list.push({r:rows[j],k:26,at:delay+1.2+j*1.18})
  }
  // Final act: coordinated flanking squads rather than independent spawns.
  if(idx>=18&&w>=3&&(idx!==29||w>=4)){
   let squad=[[29,18],[14,22],[27,6],[30,2],[19,15],[12,29],[28,16,3],[14,24,4],[10,8,23],[34,17,29],[11,21,32,16],[31,28,24]][idx-18]
   const lane=rows[(w*3+idx)%rows.length]
   squad.forEach((k,j)=>list.push({r:j%2?lane:(lane+4)%5,k,at:delay*.37+.64*j}))
  }
  if(idx===27||idx===28){
   const teams=idx===27?[30,18,3,34,32]:[26,16,34,32,35]
   if(w>=2)teams.forEach((k,j)=>list.push({r:(j%2+w)%5,k,at:1.8+j*.76}))
  }
  if(idx>=28&&w>=(idx===29?4:2)){
   let x=idx===28?[35,25,19]:[28,24,12]
   list.push({r:rows[w%5],k:x[(w+1)%3],at:2.8},{r:rows[(w+2)%5],k:x[w%3],at:delay*.4})
  }
  if(idx>=24&&w>=3){
   const rear=[28,14,10,17,35,31][idx-24]
   list.push({k:rear,r:rows[(idx+w)%rows.length],at:delay*.87})
  }
  const ambush=disruptors[idx]
  if(ambush&&w>=2){
   let i=(w-2)%ambush.length
   list.push({k:ambush[i],r:rows[(w+idx)%rows.length],at:delay*.57})
  }
  list.sort((a,b)=>a.at-b.at)
  this.next=list;this.preview=[...new Set(list.slice(0,5).map(a=>a.r))]
 }
 plantAt(r,c){
  const p=this.divine
  if(p&&Math.abs(p.r-r)<=1&&Math.abs(p.c-c)<=1)return p
  return this.plants.find(a=>a.r===r&&a.c===c)
 }
 divineSpace(r,c){
  // Terminus seals the entire board for the Slayer, even outside the crater.
  if(this.terminus||this.divine||!Number.isInteger(r)||!Number.isInteger(c)||r<1||r>3||c<1||c>6)return false
  for(let i=r-1;i<=r+1;i++)for(let j=c-1;j<=c+1;j++)
   if(this.rocks.includes(i*8+j)||this.plantAt(i,j))return false
  return true
 }
 effect(kind,x,y,color,life=.48,extra={}){
  if(this.sim)return
  if(this.fx.length>=176){
   if(kind==='up'||kind==='dead'||kind==='pop'||kind==='text')return
   this.fx.splice(0,16)
  }
  this.fx.push({kind,x,y,color,life,t:0,id:this.uid++,...extra})
 }
 word(x,y,str,color='#fffbd3'){this.effect('text',x,y,color,.92,{str})}
 // Parent order selects the destination. Find an eligible set before consuming anything.
 fusionStatus(k,r){
  const u=recipe(k)
  if(!u)return {reason:'没有这份配方'}
  const parts=u.parents.map(id=>this.plants.filter(p=>p.hp>0&&p.r===r&&p.k===id).sort((a,b)=>b.lv-a.lv||a.c-b.c)[0])
  const missing=u.parents.filter((_,j)=>!parts[j])
  const reason=this.release?'解放中':!this.running?'开战后可进化':this.result?'战斗已结束':missing.length?'本行缺少'+missing.map(i=>allies[i][0]).join('、'):
   parts[0].lv<u.level?'将'+allies[u.parents[0]][0]+'升至 2 阶':this.wave<u.wave?'等待第 '+u.wave+' 波':
   this.kills<u.kills?'还需击杀 '+(u.kills-this.kills)+' 名':this.cd[k]>0?'冷却剩余 '+Math.ceil(this.cd[k])+' 秒':this.energy<u.fee?'还需 '+Math.ceil(u.fee-this.energy)+' 能量':''
  return {parts,reason,missing}
 }
 fuse(k,r){
  const {reason,parts}=this.fusionStatus(k,r)
  if(reason)return false
  const u=recipe(k),p=parts[0]
  this.energy-=u.fee
  this.plants=this.plants.filter(a=>!parts.includes(a))
  this.root(k,p.r,p.c)
  if(!this.practice&&!this.owned.includes(k))this.owned.push(k)
  this.cd[k]=allies[k][3]
  this.effect('explode',p.x,p.y-52,'#fff58a',.86,{s:212})
  this.word(p.x,p.y-105,'联合进化！','#fff090')
  return true
 }
 get attackTempo(){return this.terminus?.3:1}
 get attackScale(){return this.scaling.attack*(this.terminus?.1:1)}
 get site(){return this.terminus?'终焉':chapters[this.region]}
 get endWaves(){return this.n===30&&this.terminus?this.terminus.until-this.wave-(this.running?0:1):0}
 crater(r,c){
  return !!this.terminus&&this.terminus.holes.some(h=>Math.abs(r-h.r)<=1&&Math.abs(c-h.c)<=1)
 }
 // Index order follows the four corner cells in reading order. A broken front
 // lock exposes the rear one on that lane. The middle lane still hits the eye.
 strikeLock(p,damage,r,c){
  if(!p.chains)return false
  const near=(r>p.r?2:0)+(c>=p.c?1:0)
  const order=[near,near^1,near^2,near^3]
  const i=order.find(id=>p.chains[id]>0&&(p.lure||Math.abs(r-p.r)===1&&(id>>1)===(near>>1)))
  if(i===undefined)return false
  p.chains[i]=Math.max(0,p.chains[i]-damage)
  const x=p.x+(i%2?1:-1)*(i<2?164:179),y=p.y-39+(i<2?-116:116)
  this.effect('pop',x,y,'#ffe391',.21)
  if(p.chains[i]===0){
   this.word(x,y-32,'锁链崩断','#ffc784')
   this.notice('lockBreak')
   if(!p.chains.some(Boolean)){
    p.form='released';p.remaining=0
    this.release={r:p.r,c:p.c,time:0,fired:false}
    this.notice('unchained')
   }
  }else this.notice('pHurt',SLAYER,x)
  return true
 }
 // The cutscene owns the simulation clock. Holding the normal queue in place
 // prevents a lethal breach or a new wave during the white-out.
 releaseTick(dt){
  const scene=this.release
  scene.time+=dt
  if(scene.time>=BLAST_AT&&!scene.fired){
   scene.fired=true
   for(const e of this.mobs)if(e.hp>0){e.hp=0;this.kills++}
   for(const p of this.plants)if(p.hp>0){p.hp=0;this.loss++;this.rowLoss[p.r]++}
   // Erasure skips revives, splits, reflected damage, armour and all death casts.
   for(const key of ['plants','mobs','shots','fx','alerts','bosses','graves','events','rocks','gold','curseCells'])this[key]=[]
   this.safe.fill(0);this.lords=[];this.divine=this.vortex=this.firing=null
   this.rageIce=this.buff=0;this.howling=false;this.freeze=-1
   const holes=this.terminus?.holes||[]
   holes.push({r:scene.r,c:scene.c})
   this.terminus={holes,until:this.n===30?this.wave+5*ROUND_SIZE:0}
   this.mod='terminus'
   this.notice('annihilation')
  }
  if(scene.time>=RELEASE_TIME){this.release=null;this.notice('endMap')}
 }
 expireEndMap(nextWave){
  if(this.terminus&&this.n===30&&nextWave>=this.terminus.until){
   this.terminus=null;this.rotateRegion();this.notice('mapRestored')
   return true
  }
  return false
 }
 get terrified(){
  const p=this.divine
  return !!p&&(p.form==='beam'||p.form==='wrath'||p.form==='watch'&&p.age<1.5)
 }
 changeForm(p,form){
  p.form=form;p.remaining=form==='watch'?0:10;p.beat=0
  if(form==='beam'||form==='wrath')this.notice('perform',SLAYER,p.x)
 }
 // Divine damage goes straight to life. Only the sovereign's shared damage budget survives.
 judgment(e,amount){
  if(e.hp<=0)return 0
  return this.divineLoss(e,e.k===LORD?limitLordHit(e,amount,this.time):amount)
 }
 divineLoss(e,paid){
  if(e.hp<=0||paid<=0)return 0
  e.hp-=paid;e.hit=.106
  if(e.hp<=.000001){e.hp=0;e.seal=1;e.will=e.fuse=0;this.die(e,SLAYER)}
  else this.bossThreshold(e)
  return paid
 }
 flatten(p){
  this.changeForm(p,'wrath')
  this.notice('blastShake')
  for(const m of this.mobs)this.wrathHit(m)
 }
 // Apply once on cast or entry. Reapplying on every tick would restart
 // a lord's damage installments and slow indefinitely.
 wrathHit(m){
  if(m.hp<=0||m.infall)return
  if(m.k===LORD){
   m.crush=10;m.sentence=m.max*.99;m.due=0
   return
  }
  this.effect('flatten',flattenX(m),foeY(m),'#ff5736',.74,{k:soundId(m)})
  this.judgment(m,m.hp)
 }
 get forming(){return !!this.vortex?.formation}
 collapse(p){
  this.divine=null
  const formation={time:0,form:p.form,chains:p.chains.map(hp=>hp>0)}
  this.vortex={x:p.x,y:p.y-65,age:0,pulses:0,formation}
  this.notice('blastShake');this.notice('perform',SLAYER,p.x)
  for(const e of this.mobs)this.capture(e)
 }
 capture(e){
  if(e.hp<=0||e.k===LORD)return
  if(e.alert)this.clearAlert(e.alert)
  const v=this.vortex,dx=e.x-v.x,dy=foeY(e)-v.y,d=Math.hypot(dx,dy)
  // Each arrival starts where it actually entered, even late in the cast.
  const span=Math.min(STARFALL_TIME-v.age,1.5+Math.min(d,1200)*.0016+e.id%7*.16)
  e.infall={dx,dy,start:v.age,span,front:d<165,bend:Math.min(1,310/Math.max(1,d)),lift:Math.max(0,180/Math.max(20,d)-1)}
 }
 starfallTick(dt){
  const v=this.vortex
  v.age+=dt
  const done=v.age>=STARFALL_TIME-1e-7
  if(done)v.age=STARFALL_TIME
  // Starfall drains 40 x 2% over five seconds. Keep the per-hit cap,
  // but leave the one-second budget for normal attacks untouched.
  while((v.pulses+1)*STARFALL_STEP<=v.age+1e-7){
   v.pulses++
   for(const l of [...this.lords]){
    const paid=this.divineLoss(l,l.max*Math.min(STARFALL_DAMAGE,royalHitCap))
    if(paid>0)l.drainAt=v.age
   }
  }
  for(const e of this.mobs)if(e.infall&&e.hp>0){
   const a=e.infall,q=clamp((v.age-a.start)/a.span)
   if(done||q>=1-1e-7){
    // An arrival in the last half-second leaves a short visual trail only.
    // All captures still resolve by the fifth second.
    if(a.span<MIN_FALL)this.effect('infall',v.x,v.y,'#ff341d',MIN_FALL,{actor:e,orbit:a,t:v.age-a.start-dt})
    e.x=v.x;e.infall=null
    this.judgment(e,e.hp)
   }else e.x=infallPoint(v,a,q).x
  }
 }
 divineTick(dt){
  const p=this.divine
  if(this.vortex&&!this.forming)this.starfallTick(dt)
  if(!p)return
  if(p.form==='watch'){
   let needed=p.hold?3:1
   for(const e of this.mobs)if(e.hp>0&&(e.x-p.x>223||!occupiesRow(p,e.r)||mainBoss(e))){
    if(e.k===7||e.k===LORD){needed=0;break}
    if(--needed===0)break
   }
   if(needed>0)return
   this.changeForm(p,'beam')
  }
  if(p.form==='beam'){
   p.beat-=dt
   if(p.beat<=-1e-7){
    p.beat+=.25
    for(const m of this.mobs)if(m.hp>0&&!m.infall)this.judgment(m,m.max*.035)
   }
  }
  p.remaining-=dt
  if(p.remaining<1e-7)this.changeForm(p,p.form==='sleep'?'watch':'sleep')
 }
 place(k,r,c){
  if(this.release||this.crater(r,c)&&!instant(k))return false
  if(k===SLAYER&&(!this.owned.includes(k)||!this.divineSpace(r,c)))return false
  if(this.result||r<0||r>4||c<0||c>7||!allies[k]||!this.deck.includes(k))return false
  const D=allies[k],bomb=instant(k)
  if(this.energy<D[2]||this.cd[k]>.001||this.rocks.includes(r*8+c)||this.plantAt(r,c)&&!bomb)return false
  if(bomb&&!this.running||!bomb&&this.plants.length>=this.limit)return false
  this.energy-=D[2];this.cd[k]=this.running||k===SLAYER?D[3]:0
  let [x,y]=xy(r,c)
  if(bomb){this.spell(k,r,c,x,y);return true}
  return this.root(k,r,c)
 }
 root(k,r,c){
  if(this.crater(r,c)||this.release)return false
  if(k===SLAYER&&!this.divineSpace(r,c))return false
  if(this.divine&&this.plantAt(r,c)===this.divine)return false
  const [x,y]=xy(r,c),D=allies[k]
  const boost=this.gold.includes(r*8+c)?1.5:1
  this.plants.push({k,c,r,x,y,id:this.uid++,hits:0,shield:0,muted:0,poison:0,clean:0,insured:0,fast:0,blockHeal:0,absorbed:0,charges:3,hp:D[4],max:D[4],lv:1,timer:[2,67,68,69,70,74,75,112].includes(k)?stats[k][0]*.82:.15,age:0,hit:0,recoil:0,boost,climate:this.terminus?1:affinity(this.region,k),spent:D[2]})
  if(k===SLAYER){
   this.divine=this.plants.at(-1)
   this.divine.chainMax=CHAIN_HP;this.divine.chains=Array(4).fill(CHAIN_HP)
   this.changeForm(this.divine,'watch')
   this.notice('blastShake')
  }
  this.effect('pop',x,y-26,kinds[k]);this.notice('plant',k,x);return true
 }
 price(p){if(p.k===SLAYER)return Infinity;return Math.round(allies[p.k][2]*(p.lv===1?.85:1.25)/5)*5}
 upgrade(p){
  if(this.release||p.k===SLAYER||!this.plants.includes(p)||p.lv>=3||this.energy<this.price(p))return false
  let cost=this.price(p);this.energy-=cost;p.spent+=cost;p.lv++;p.max=Math.floor(p.max*1.55);p.hp=p.max;p.timer*=.6
  this.effect('up',p.x,p.y-66,'#ffeb43',.75);this.notice('up');return true
 }
 refund(){return 0}
 sell(p){if(!this.release&&this.plants.includes(p)){if(p===this.divine)this.divine=null;this.plants.splice(this.plants.indexOf(p),1);this.notice('plant')}}
 clear(index){if(this.rocks.includes(index)&&this.energy>=35){this.energy-=35;this.rocks.splice(this.rocks.indexOf(index),1);this.curseCells=this.curseCells.filter(i=>i!==index);this.notice('boom');return true}return false}
 ult(){
  if(this.release||!this.running||this.rageIce>0||this.lockout>0||this.rage<100||this.result)return false
  this.rage=0;this.buff=3;this.lockout=16
  for(let p of this.plants){this.heal(p,p.max*.24);p.timer=0}
  for(let e of [...this.mobs])this.hit(e,79,-1)
  this.notice('super');return true
 }
 launch(){
  if(this.result||this.running)return
  this.running=true;this.between=false;this.startWave()
 }
 startWave(){
  this.expireEndMap(this.wave+1)
  this.wave++;this.queue=this.next;this.waveTime=0
  if(this.omen)this.queue=this.queue.concat(this.lordPlans.filter(p=>this.isOmen(p))).sort((a,b)=>a.at-b.at)
  this.last=this.queue.at(-1).at
  this.due=this.last+(this.wave<=2&&this.n>=16?3:0)+(this.mod==='rush'?5:8)
  if(this.n===30){
   this.scaling=endlessStats(this.wave)
   if(this.waveInRound===1)this.roundTime=0
   this.rest=0
  }
  if(this.n===30?this.waveInRound<ROUND_SIZE:this.wave<this.def[4])this.prepare()
  else this.preview=[]
  for(let p of this.plants){if(p.k===55){p.charges=3;p.timer=0}if(p.k===73)p.timer=0}
  this.notice('wave')
 }
 spawn(k,r,x=1556,tiny=false,entry={}){
  const wave=this.wave,n=this.n,level=n===30?Math.min(55,wave*1.24):n
  const royal=k===LORD
  if(royal){
   if(n!==30||!this.running||!monarchs[entry.lordId]||this.law(entry.lordId))return null
   if(this.lastLordRound===this.round&&(this.roundLords.length>=lordLimit(this.round)||this.roundLords.includes(entry.lordId)))return null
  }
  const marching=k===7&&!!entry.marching
  let hp
  if(n===30){
   const base=royal?0:k!==7?foes[k][1]:marching?1320:endlessBossBase(this.round)
   hp=royal?lordStats(entry.lordId,wave).hp:Math.round(base*this.scaling.hp*(tiny?.43:1))
  }else{
   hp=k===7?campaignBossHP[this.ch]:Math.round(foes[k][1]*(1+.022*level+.038*(wave-1))*(tiny?.43:1)*(this.elite?1.15:1))
   const pressure=1+(n===28?.11:0)+([18,19,20,23,24,27,28].includes(n)?.071:0)+([17,20,21,26,29].includes(n)?0:Math.min(.049,Math.max(0,n-14)*.007))+Math.max(0,n-4)*.006+Math.max(0,n-20)*.012
   if(k===26&&n<17)hp=n<11?295:466
   hp=Math.round(hp*(k===7?1+.125*this.ch:pressure)*(this.elite&&k===7?1.15:1))
  }
  let v=(royal?monarchs[entry.lordId].v:marching?28:foes[k][2])*(.94+this.rand()*.1+.006*level)*(tiny?1.45:1)
  let e={k,x,r,hp,shield:0,rust:0,ground:0,plates:k===11?6:0,revive:k===27,log:[],mark:new Map(),dots:0,stacks:0,debt:0,owed:0,max:hp,v,hit:0,slow:0,walk:this.rand()*12,age:0,bite:0,ability:4.6,tiny,id:this.uid++,punch:0}
  for(let field of statusKeys)e[field]=0
  e.elite=!!entry.elite
  this.mobs.push(e)
  if(royal)this.enthrone(e,entry.lordId)
  if(k===7){
   e.form=entry.form??(n===30?bossFormAt(wave):this.ch)
   e.marching=marching;e.group=entry.group||1;e.phase=0;e.ward=marching?0:3.8
   e.ability=marching?6.2:1.25
   if(!marching){this.bosses.push(e);this.notice('boss')}
  }
  if(this.terminus){
   e.hp=e.max=e.max*.5;e.v*=.3;e.ward=e.shield=e.plates=0
   if(royal)e.anchor=e.max
  }
  this.notice('zEnter',soundId(e),e.x)
  // A summon cast after the final pulse must not be attached to an expired field.
  if(this.vortex&&this.vortex.age<STARFALL_TIME)this.capture(e)
  if(this.divine?.form==='wrath')this.wrathHit(e)
  return e
 }
 close(e,r,x,rad,rows=0){return e.hp>0&&Math.abs(e.x-x)<=rad&&(mainBoss(e)||Math.abs(e.r-r)<=rows)}
 area(x,r,dx=207,dr=1){return this.mobs.filter(e=>this.close(e,r,x,dx,dr))}
 gain(p,a){
  if(a<=0)return
  const tax=p.k!==68&&this.mobs.find(e=>e.k===37&&e.hp>0&&!e.silence)
  if(tax){this.notice('zSkill',37,tax.x);let take=Math.floor(a/2);a-=take;if(!this.terminus)tax.shield+=3*take;this.word(tax.x,foeY(tax),'抽成 +'+take)}
  a=this.levy(a)
  this.energy+=Math.floor(a);this.word(p.x,p.y-68,'+'+Math.floor(a),'#ffdf57');this.notice('money')
 }
 heal(p,amt){
  if(!p||p.hp<=0||p.blockHeal>0)return
  const mother=this.holder(6)
  if(mother&&!p.clean){
   const loss=Math.min(2*Math.min(amt,p.max-p.hp),p.hp*.8)
   if(loss>0){p.hp-=loss;this.mend(mother,loss*8);this.word(p.x,p.y-60,'逆愈','#ff8fb6')}
   return
  }
  p.hp=Math.min(p.max,p.hp+amt)
  this.effect('up',p.x,p.y-58,'#85ffae')
 }
 mend(e,amt){
  if(e.hp<=0||e.seal)return
  if(e.curse>0)this.hit(e,amt,e.curseSource??49)
  else if(e.hp<e.max){
   if(e.k===21&&!e.silence&&this.mobs.some(v=>v!==e&&v.hp>0&&v.k===21&&distance(v,e)<328))amt*=1.5
   e.hp=Math.min(e.max,e.hp+amt);this.effect('up',e.x,foeY(e),'#66ff86')}
 }
 expose(e,t=5){e.rust=t;e.plates=0;e.shield=0}
 rewind(e){
  const x=Math.min(1556,e.log[0]??e.x)
  if(e.k===LORD)this.push(e,x-e.x)
  else e.x=x
 }
 stop(e,d){
  if(mainBoss(e))return
  if(e.k===LORD){
   if(e.brace)return
   e.brace=3;d*=.15
  }
  e.stun=Math.max(e.stun,d)
 }
 push(e,dx){if(!mainBoss(e)&&e.k!==5)e.x=clamp(e.x+dx*(e.k===LORD?.15:1),115,1560)}
 clean(p,d){p.muted=p.poison=p.blockHeal=0;p.clean=d}
 disable(p,d){if(p&&p.clean<=0){p.muted=d;this.word(p.x,p.y-56,'封技','#e4b3ff')}}
 hit(e,d,k,echo=false,origin=this.firing,scaled=echo){
  if(!e||e.hp<=0||d<=0||e.infall&&e.k!==LORD)return
  // Shared hits and settled debt already include the original plant's scaling.
  if(!scaled&&k>=0)d*=this.scaling.plant
  let before=d
  if(k>=0&&k<allies.length){
   if(this.law(4)&&e.mirror===k){
    this.effect('pop',e.x,foeY(e),'#cc94ff')
    return
   }
   if(this.law(4))e.mirror=k
   e.last=k;e.mark.set(k,this.time)
   if(e.mark.size>7)for(let [i,at] of e.mark)if(this.time-at>6)e.mark.delete(i)
  }
  if(!this.terminus&&(e.k===26||e.k===7&&e.form===4)){
   let n=0
   for(let u of e.mark.values())if(this.time-u<=6)n++
   e.types=n
   if(n<3)d*=n<2?0:.35
   if(e.form===4&&e.phase&&k===e.immune)d=0
  }
  if(!this.terminus&&this.royalGuard(e)&&!e.rust)d*=.25
  if(e.lordId===10&&!echo&&!e.rust){
   const other=best(this.mobs.filter(m=>legion(m)&&m.hp>0),m=>m.hp)
   if(other){
    this.effect('zap',e.x,foeY(e),'#a6c3ff',.21,{ex:other.x,ey:foeY(other)})
    this.hit(other,d*.95,k,true,origin)
    if(e.hp<=0)return
    d*=.05
   }
  }
  if(!this.terminus){
  if(e.k===7&&e.ward>0)d*=.13
  if(e.plates>0&&k!==10&&k!==98){e.plates--;d*=.065}
  if(e.k===1&&e.hp>.35*e.max&&!e.rust&&[0,7,8,9,12,16,47,55,61,71,72,84].includes(k))d*=.55
  if(e.k===34&&!e.rust&&[3,5,6,13,14,20,23,24,29,34,59,61,63,93,104,107,110,111,114,116].includes(k))d*=.23
  if([3,20,104,107].includes(k)&&!e.rust&&this.mobs.some(a=>a.k===32&&!a.rust&&!a.silence&&a.hp>0&&distance(a,e)<252))d*=.13
  }
  if(e.rust)d*=1.28
  if(e.light)d*=1.15
  if(e.wet&&(k===3||k===20||k===104||k===107))d*=2
  if(e.weak&&k>=0&&!instant(k))d*=.7
  if(!echo&&e.k===21&&!e.silence){
   const sibling=this.mobs.find(v=>v!==e&&v.hp>0&&v.k===21&&distance(v,e)<328)
   if(sibling){this.hit(sibling,d*.22,k,true);d*=.57}
  }
  if(e.k===LORD){
   // Only cross-species attacks add a piercing component. Final limits apply to both.
   const types=k>=0&&!echo?lordTypes(e,this.time):0
   d*=(this.terminus?1:1-royalArmor)+Math.min(3,Math.max(0,types-2))*8
  }
  if(this.terminus)e.shield=0
  if(e.shield){let a=Math.min(d,e.shield);e.shield-=a;d-=a}
  if(e.k===LORD&&d>0)d=limitLordHit(e,d,this.time)
  if(e.debt>0&&k!==(e.debtSource??48))e.owed=Math.min(320,e.owed+d*.5)
  if(!this.sim&&k>=0&&k<allies.length&&(e.impactKey!==k||this.time-(e.impactAt??-10)>.085)){
   const src=origin&&origin.k===k?origin:null
   e.impactAt=this.time;e.impactKey=k;e.reaction=d<=0||d<before*.2?'block':d>=145?'heavy':'light'
   const lag=src&&isBolt(k)&&![0,4,6].includes(k)?.085:0
   this.effect('strike',e.x,foeY(e),kinds[k],.31,{k,t:-lag,victim:e,kindHit:e.reaction})
   if(d>0&&d>=50)this.notice('impact',k,e.x)
  }
  e.hp-=d;e.hit=.107
  if(e.hp<=0){
   const ferried=this.law(9)&&legion(e)&&!e.tiny&&(!e.returned||e.returned===1)
   if((e.revive||ferried)&&!e.seal&&k!==47){
    e.returned=(e.returned||0)+1;e.hp=(ferried?(e.returned===1?.9:.6):.49)*e.max;e.revive=false;this.push(e,158);this.word(e.x,foeY(e),'再生','#90ffbf');return
   }
   this.die(e,k)
  }else this.bossThreshold(e)
  if(!echo&&e.share>0&&e.partner?.hp>0)this.hit(e.partner,d*.45,e.shareSource??52,true)
  if(e.k===16&&e.hp>0&&!e.rust&&!e.silence&&(!((e.reflect=(e.reflect||0)+1)%3))){
   const p=origin?.k===k?(origin.hp>0&&this.plants.includes(origin)?origin:null):this.plants.find(p=>p.k===k&&p.hp>0)
   if(p)this.hurt(p,56,null,true)
  }
 }
 bossThreshold(e){
  if(mainBoss(e)&&e.hp<=e.max*.5&&!e.phase){
   e.phase=1;e.ward=this.terminus?0:2.6;e.ability=.3
   for(let i=0;i<(this.n===30?2:2+Math.floor(this.ch*.6));i++)this.spawn([0,14,12,29,26,27][e.form],(i*2+this.wave)%5)
   this.notice('phase')
  }
 }
 die(e,k){
  let y=foeY(e)
  if(e.k===LORD){this.endLaw(e);this.notice('lordFallen',e.lordId)}
  if(legion(e)&&!e.seal)this.devour(e.x,y)
  if(e.k===7){
   this.removeBoss(e)
   if(!e.marching)this.notice('bossDown')
  }
  const drop=e.k===LORD?175:this.levy(Math.round((e.tiny?4:foes[e.k][4])*(1-.103*this.ch))+(k===71?13:0)+(e.reward?21:0))
  this.energy+=drop;this.kills++;this.graves[e.r]={at:this.time,x:e.x}
  if(!this.rageIce)this.rage=clamp(this.rage+(e.tiny?2:Math.max(4,10-this.ch*1.45)),0,100)
  if(k!==SLAYER||!this.vortex&&this.divine?.form!=='wrath')this.effect(e.k===7?'explode':'fade',e.x,y,kinds[k]||'#ffcc5a',mainBoss(e)?1.16:.31,{s:mainBoss(e)?269:e.marching?102:58})
  if(e.k===LORD)this.effect('explode',e.x,y,monarchs[e.lordId].color,.69,{s:154})
  else if(k!==SLAYER)this.effect('dead',e.x,y,'#ffaf23',.49,{k:e.k,tiny:e.tiny})
  if(k!==SLAYER||!this.vortex){
   const x=k===SLAYER&&this.divine?.form==='wrath'?flattenX(e):e.x
   this.word(x,y-33,'+'+drop,'#fff162')
  }
  if(!e.seal){
   if(e.k===6)for(let j=0;j<2;j++)this.spawn(0,e.r,e.x+42*j,true)
   if(e.k===20)for(let p of this.plants)if(distance(p,e)<240)this.hurt(p,174,null,true)
  }
  if(e.fuse||e.will){
   let z=this.area(e.x,e.r)
   if(e.fuse)this.burst(26,e.x,e.r,106,null,null,1,a=>{a.burn=4;a.burnSource=26})
   if(e.will)z.slice(0,2).forEach(a=>this.hit(a,Math.min(440,e.max*.24),50))
  }
  for(let m of this.mobs)if(m.hp>0&&m.r===e.r&&m.k===22&&!m.silence){if(!this.terminus)m.shield+=45;m.haste=3}
  for(let p of this.plants)if(p.k===70&&p.r===e.r)p.harvest=Math.min(6,(p.harvest||0)+1)
  for(const boss of this.bosses)if(boss.form===5)this.mend(boss,129)
  this.notice(e.k===20&&!e.seal?'zAttack':'zDown',soundId(e),e.x)
 }
 hurt(p,d,e=null,remote=false,cell=null){
  if(!p||p.hp<=0||this.release)return
  d*=this.attackScale
  if(e&&!remote&&this.royalGuard(e))d*=3
  if(p===this.divine&&(e||remote)&&d>0){
   if(this.strikeLock(p,d,cell?.r??e?.r??p.r,cell?.c??(e?.x<p.x?p.c-1:p.c+1)))return
   if(p.form==='watch'||p.form==='beam')this.flatten(p)
   if(p.form==='wrath')return
  }
  if(remote&&this.plants.some(q=>q.hp>0&&q.k===44&&Math.abs(q.c-p.c)<=1&&Math.abs(q.r-p.r)<=1))d*=.4
  if(p.k===45&&this.plants.some(q=>q.hp>0&&family(q.k)===4&&q.c===p.c&&Math.abs(q.r-p.r)===1))d*=1-.5*p.climate
  if(p.shield>0){let h=Math.min(d,p.shield);d-=h;p.shield-=h}
  p.hp-=d
  const bite=e&&!remote,poison=!e&&!remote&&p.poison>0
  if(!this.sim&&(!poison||this.time-(p.dripAt??-1)>.5)){
   if(poison)p.dripAt=this.time
   p.hit=.34;p.hurtDir=e&&e.x<p.x?-1:1
   p.wound=d<=0?'block':poison?'poison':bite?'bite':remote?'shot':'crush'
   p.shock=d<=0?.32:Math.min(1.4,.58+2*d/p.max)
   this.effect('bruise',p.x,p.y-57,kinds[p.k],.4,{k:p.k,kindHit:p.wound,dir:p.hurtDir,force:p.shock})
   if(!poison)this.notice('pHurt',p.k,p.x)
  }
  if(bite&&!this.terrified&&p.k===1){
   this.notice('perform',1,p.x)
   this.effect('swing',p.x,p.y-52,kinds[1],.245,{k:1,dx:148})
   const powerHit=stats[1][1]*power(p)
   for(const m of this.mobs)if(m.hp>0&&m.r===p.r&&!aerial(m)&&!this.hidden(m)&&m.x>=p.x-41&&m.x<=p.x+action(1).reach)this.hit(m,powerHit,1,false,p)
  }
  if(bite&&!this.terrified&&d>0&&(p.k===108||p.k===37)){
   this.notice('perform',p.k,p.x)
   this.hit(e,d*(p.k===108?1.44:.74)*power(p),p.k,false,p)
  }
  if(p.k===40&&bite)e.slow=Math.max(e.slow,3*p.climate)
  if(p.k===42&&(p.absorbed+=d)>=150){this.gain(p,15*Math.floor(p.absorbed/150));p.absorbed%=150}
  if(p.hp>0)return
  if(p.insured>0){p.insured=0;p.hp=p.max*.5;this.word(p.x,p.y-75,'免死');return}
  if(p.k===46&&!p.used){p.used=true;p.hp=p.max;if(e&&!remote)this.push(e,146);return}
  if(p===this.divine)this.collapse(p)
  this.devour(p.x,p.y-50)
  this.effect('pop',p.x,p.y-52,'#fe5867');this.loss++;this.rowLoss[p.r]++;this.notice('lost')
  if(p.k===40)for(let m of this.area(p.x,p.r))this.stop(m,3.2)
  if(p.k===43){for(let m of this.mobs)if(m.r===p.r)this.stop(m,2.2)
   for(let a of this.plants)if(a.r===p.r)this.heal(a,a.max*.37)}
 }
 burst(k,x,r,amount,source=this.firing,center=null,falloff=1,onTarget=null){
  const radius=explosionRadii[k]
  if(!radius)throw Error('Unknown explosion '+k)
  if(source&&k===21)this.effect('ray',source.x,source.y-65,kinds[k],.19,{k,ex:x,ey:xy(r,0)[1]-66})
  const targets=this.area(x,r,radius,1)
  for(const m of targets){
   if(m.hp<=0||k===93&&aerial(m))continue
   const base=typeof amount==='function'?amount(m):amount
   if(onTarget)onTarget(m)
   this.hit(m,base*(center&&center!==m?falloff:1),k,false,source)
  }
  this.effect('explode',x,xy(r,0)[1]-58,kinds[k],.435,{s:radius*.84,k,t:source&&k===21?-.085:0})
  return targets.length
 }
 spell(k,r,c,x,y){
  const zone=this.mobs.filter(e=>e.hp>0&&(mainBoss(e)||Math.abs(e.r-r)<=1))
  const row=zone.filter(e=>e.r===r&&!mainBoss(e))
  const friends=this.plants.filter(p=>Math.abs(p.r-r)<=1)
  switch(k){
   case 5:this.burst(5,x,r,480);break
   case 97:zone.forEach(e=>this.stop(e,4.5));break
   case 98:for(let e of zone){this.expose(e,7);e.seal=e.silence=7};break
   case 99:row.forEach(e=>{e.r=(r+1)%5;this.stop(e,.52)});break
   case 100:this.rageIce=0;friends.forEach(p=>{this.clean(p,5);this.heal(p,p.max*.5)});break
   case 101:{
    const blasts=[]
    for(let e of this.mobs){
     const amount=(e.burn?185:0)+(e.venom?e.stacks*146:0)+(e.debt?155+e.owed/this.scaling.plant:0)
     if(e.hp>0&&amount>0)blasts.push({x:e.x,r:e.r,e,amount})
     e.burn=e.venom=e.debt=e.owed=e.stacks=0
    }
    for(const b of blasts)this.burst(k,b.x,b.r,b.amount,null,b.e,.37)
    break}
   case 102:for(let id of this.deck)if(id!==k)this.cd[id]=Math.max(0,this.cd[id]-5);friends.filter(p=>Math.abs(p.c-c)<=1).forEach(p=>{p.timer=0;p.fast=4;p.bonus=.66});break
   case 103:row.forEach(e=>{this.push(e,438);e.light=6});break
   case 104:for(let e of this.mobs.slice().sort((a,b)=>b.hp-a.hp).slice(0,5)){this.effect('zap',e.x-62,184,'#7ef9ff',.42,{ex:e.x,ey:foeY(e)});this.burst(104,e.x,e.r,254,null,e,.22)}break
   case 105:row.forEach(e=>e.seal=11);this.safe[r]=11;break
   case 106:zone.forEach(e=>this.hit(e,Math.min(650,(e.max-e.hp)*.5),k));break
  }
  if(!explosionRadii[k])this.effect('sigil',x,y-60,kinds[k],.68,{s:116,k});this.notice('perform',k,x);if(explosionRadii[k])this.notice('blastShake')
 }
 hidden(e){return !e.light&&((e.k===10&&e.x>548)||(e.k===8&&e.x>739&&!e.ground))}
 fire(p){
  if(p.k===SLAYER||this.terrified)return
  if(passive(p.k)||instant(p.k))return
  this.firing=p;this.act(p);this.firing=null
  if(p.timer<=.2){p.recoil=0;return}
  if(!this.sim&&p.recoil){
   const k=p.k,mode=action(k).mode
   if(mode==='melee'||mode==='trap')this.effect('swing',p.x,p.y-52,kinds[k],.32,{k,dx:action(k).reach})
   else if(['wave','support','sonar','cast'].includes(mode))this.effect('ritual',p.x,p.y-52,kinds[k],.38,{k})
  }
  if(p.timer>.2&&!(p.k===68&&p.timer===.31)&&!(p.k===54&&p.timer===.4))this.notice('perform',p.k,p.x)
 }
 act(p){
  if(passive(p.k)||instant(p.k))return
  const {k,r,x,y}=p,[rate,base]=stats[k],z=power(p),d=base*z
  const reach=m=>m.hp>0&&!m.infall&&m.x<1620&&(!this.hidden(m)||[15,31,83,86,93,115].includes(k))
  const all=this.mobs.filter(reach).sort((a,b)=>a.x-b.x)
  const crossfire=m=>mainBoss(m)||m.k===LORD&&['arc','bolt','cast','wave'].includes(action(k).mode)
  const same=(m,lane=r)=>crossfire(m)||m.r===lane
  const front=all.filter(m=>m.x>=x-41),lane=front.filter(m=>same(m)),near=front.filter(m=>crossfire(m)||Math.abs(m.r-r)<=1)
  const friendly=this.plants.filter(a=>a.hp>0),box=friendly.filter(a=>Math.abs(a.r-r)<=1&&Math.abs(a.c-p.c)<=1)
  const deal=(m,a=d,visible=true)=>{
   if(!m||m.hp<=0)return
   if(visible&&isBolt(k))this.effect('ray',x,y-65,kinds[k],.215,{ex:m.x,ey:foeY(m),k})
   this.hit(m,a,k)
  }
  const mark=m=>{if(m&&!this.sim)this.effect('mark',m.x,foeY(m),kinds[k],.49,{k,victim:m})}
  let e=lane[0],b=lane[1]
  const nearCells=dist=>lane.filter(m=>!aerial(m)&&m.x-x<=dist)
  const aoe=(m,amount)=>this.burst(k,m.x,m.r,amount,p)
  const supply=a=>{if(a>0)this.gain(p,a)}
  const haste=(a,pct)=>{a.bonus=Math.max(a.fast?a.bonus:0,pct);a.fast=4}
  const pair=(a,b)=>{if(a&&b){a.share=b.share=4;a.shareSource=b.shareSource=k;a.partner=b;b.partner=a}}
  p.timer=rate
  if(k>=unionStart){
   let pickTargets=near.slice(0,3)
   if(![108,109,112,113].includes(k)&&!near.length){p.timer=.16;return}
   switch(k){
    case 107:{
     for(let m of pickTargets)m.wet=4
     let targets=pickTargets.concat(all.filter(m=>!pickTargets.includes(m)&&m.wet).slice(0,3))
     for(let m of targets){this.effect('zap',m.x+45,178,'#91ffff',.3,{ex:m.x,ey:foeY(m)});deal(m,d,false)}
     break}
    case 108:
     for(let a of box){if(a.hp<a.max)this.heal(a,d);if(p.hp>p.max*.5&&a!==p)a.shield=Math.max(a.shield,d*.82)}
     break
    case 109:{
     for(let m of near){m.curse=5;m.curseSource=k}
     let a=best(friendly,m=>-m.hp/m.max)
     if(a){this.heal(a,d);a.insured=6}
     break}
    case 110:
     for(let m of pickTargets){
      if(m.shield){let shield=m.shield;m.shield=0;deal(m,d+shield)}
      else if(totalBad(m)>=2)deal(m,3*d)
      else{m.light=3;deal(m)}
     }
     break
    case 111:
     this.burst(k,near[0].x,near[0].r,m=>m.slow?d*1.65:d,p,null,1,m=>{this.stop(m,1);m.slow=2.8})
     break
    case 112:
     this.rageIce=0;this.rage=Math.min(100,this.rage+11);if(this.energy<350)supply(d);else box.forEach(a=>{if(a!==p)haste(a,.57)})
     break
    case 113:{
     let rewind=all.filter(m=>!mainBoss(m)).slice(0,3)
     if(!rewind.length){if(all[0])deal(all[0],d*3);else p.timer=.15}
     for(let m of rewind){this.rewind(m);this.stop(m,1.4);mark(m)}
     break}
    case 114:
     if(!lane.length){p.timer=.14;return}
     for(let m of lane.slice(0,4))if(m.hp>0){
      if(m.venom){let blast=m.stacks;m.venom=m.stacks=0;m.burn=4;m.burnSource=k;aoe(m,d*.68*blast)}
      else{this.expose(m,3);m.venom=5;m.stacks=2;m.venomSource=k}
      deal(m)
     }break
    case 115:
     for(let m of near.slice().sort((a,b)=>+aerial(b)-+aerial(a)).slice(0,3)){
      let air=aerial(m);this.expose(m,3);m.light=m.ground=4;deal(m,air?2*d:d)
     }break
    case 116:{
     let heavy=near.slice().sort((a,b)=>b.hp-a.hp).slice(0,2)
     pair(...heavy)
     for(let m of heavy){m.seal=5;if(!m.debt){m.debt=4;m.debtSource=k;m.owed=0}deal(m)}
     break}
   }
   p.recoil=.22;return
  }
  if(noAttack.has(k)){
   switch(k){
    case 2:supply(d);break
    case 73:if(p.paid!==this.wave){supply(d);p.paid=this.wave}p.timer=99999;break
    case 38:p.shield=Math.max(p.shield,d);break
    case 54:{const a=best(friendly.filter(a=>a!==p&&Math.abs(a.r-r)<=1),a=>-a.hp/a.max)
     if(a){a.insured=7;this.heal(a,d)}else p.timer=.4;break}
    case 67:supply(d+this.rocks.filter(i=>Math.floor(i/8)===r).length*14);break
    case 68:if(this.energy<100)supply(d);else p.timer=.31;break
    case 69:supply(d+Math.min(38,this.energy*.12));break
    case 70:supply((p.harvest||0)*d);p.harvest=0;break
    case 74:this.rageIce=0;this.rage=Math.min(100,this.rage+d);this.word(x,y-60,'怒气 +'+Math.round(d));break
    case 75:supply(d+Math.min(35,this.loss*7));break
    case 77:friendly.filter(a=>a.r===r&&a.hp<a.max).forEach(a=>this.heal(a,d));break
    case 78:this.heal(best(friendly,a=>-a.hp/a.max),d);break
    case 79:box.forEach(a=>{this.clean(a,2.8);this.heal(a,d)});break
    case 80:box.filter(a=>a!==p).forEach(a=>haste(a,d/100));break
    case 82:friendly.filter(a=>a.r===r&&a.c>p.c).sort((a,b)=>a.c-b.c).slice(0,3).forEach(a=>a.shield=Math.max(d,a.shield));break
    case 83:for(let m of all){m.light=4;if([8,10].includes(m.k))deal(m)}break
    case 86:{const a=best(friendly,a=>a.x);if(a)a.shield=Math.max(d,a.shield);for(let m of near)m.light=5.1;break}
   }
   p.recoil=.14;return
  }
  if(tripleAim.has(k))e=near[0]
  if([13,63].includes(k))e=front.find(m=>crossfire(m)||(k===13?Math.abs(m.r-r)===1:m.r===r||m.r===4-r))
  if(k===27)e=all.find(m=>!mainBoss(m))
  if(k===64)e=all.find(m=>m.x<621)
  if(k===87){
   const close=all.filter(m=>m.r===r&&!aerial(m)&&Math.abs(m.x-x)<=action(k).reach)
   const ahead=close.find(m=>m.x>=x-41),behind=close.filter(m=>m.x<x-41).at(-1)
   if(!ahead&&!behind){p.timer=.095;return}
   deal(ahead);deal(behind,2*d);p.recoil=.22;return
  }
  if(!e){p.timer=.118;return}
  if(['melee','trap'].includes(action(k).mode)){
   let list=nearCells(action(k).reach)
   if(!list.length){p.timer=.095;return}
   e=list[0]
   if(k===39){deal(e,ordinary(e)&&e.hp<410*z?e.hp*4:d)}
   else if(k===90){this.push(e,294);aoe(e,d);this.stop(e,1.18)}
   else if(k===93)aoe(e,d)
   else for(let a of list){if(k===15){a.ground=4;a.light=4;this.push(a,35);this.stop(a,.27)}
    deal(a,k===96&&[3,29].includes(a.k)?2*d:d)}
   p.recoil=.22;return
  }
  p.hits++;p.recoil=.205
  switch(k){
   case 0:case 4:case 6:
    this.shots.push({x:x+20,y:y-63,k,r,e,sx:x+20,sy:y-63,source:p,t:0,endx:e.x,endy:foeY(e),dmg:d})
    break
   case 3:{
    let chain=[],px=x+30,py=y-60
    for(let i=0;i<3&&e;i++){
     let ex=e.x,ey=foeY(e)
     this.effect('zap',px,py,'#63faff',.22,{ex,ey});chain.push(e)
     deal(e,(66-i*10)*z,false);px=ex;py=ey
     e=all.find(m=>m.hp>0&&!chain.includes(m)&&distance(m,e)<296)
    }break}
   case 7:lane.slice(0,3).forEach(m=>deal(m));break
   case 8:e=near.find(aerial)||e;{let air=aerial(e);if(air)e.ground=4;deal(e,[2,9,30].includes(e.k)?3*d:d)}break
   case 9:deal(lane.at(-1));break
   case 10:this.expose(e,6);deal(e);break
   case 11:e=best(near,m=>m.max);deal(e,d+Math.min(165,e.max*.07));break
   case 12:for(let i=0;i<4;i++)deal(e,d,!i);break
   case 13:for(let j of [r-1,r+1])if(j>=0&&j<5)deal(front.find(m=>same(m,j)));break
   case 14:{let extras=[r-1,r+1].map(j=>front.find(m=>m.r===j&&m!==e)).filter(Boolean)
    deal(e,extras.length?d:d*2);extras.forEach(m=>deal(m));break}
   case 16:deal(e,d*(1+Math.floor((e.x-x)/146)*.2));break
   case 17:if(e.venom){aoe(e,89*e.stacks);e.venom=e.stacks=0}e.burn=5;e.burnSource=k;deal(e);break
   case 18:e.venom=6;e.venomSource=k;e.stacks=Math.min(3,e.stacks+1);deal(e);break
   case 19:lane.slice(0,4).forEach(m=>{m.wet=5;deal(m)});break
   case 20:for(const m of all)if(m===e||m.wet){
    this.effect('zap',m.x+45,178,kinds[k],.23,{ex:m.x,ey:foeY(m)});deal(m,m===e?d:d*.71)
   }break
   case 21:
    this.burst(21,e.x,e.r,m=>m.burn?d*3:d,p,e,.52,m=>{if(m.wet)this.stop(m,1.36);else m.slow=3.4;m.burn=0});break
   case 22:if(e.slow||e.stun){this.expose(e);deal(e,d*2)}else deal(e);break
   case 23:lane.slice(0,5).forEach(m=>{this.expose(m,4);m.venom=4;m.venomSource=k;m.stacks=Math.max(1,m.stacks);deal(m)});break
   case 24:this.burst(k,e.x,e.r,m=>m.wet?2.3*d:d,p,null,1,m=>{if(!m.wet){m.burn=3;m.burnSource=k}m.wet=0});break
   case 25:e=best(near,m=>m.v);deal(e,d*(aerial(e)||this.howling?2:1));break
   case 26:e.fuse=8;deal(e);break
   case 27:this.rewind(e);mark(e);break
   case 28:{let rows=[r-1,r+1].filter(a=>a>=0&&a<5)
    if(!mainBoss(e))e.r=best(rows,a=>friendly.filter(m=>m.r===a&&canOpen(m.k)).length)
    this.stop(e,1.25);mark(e);break}
   case 29:lane.forEach(m=>{this.stop(m,1.65);mark(m)});break
   case 30:for(let m of this.area(e.x,e.r,225))if(!mainBoss(m)&&!aerial(m)){m.r=e.r;this.push(m,(e.x-m.x)*.77)}mark(e);break
   case 31:near.forEach(m=>m.light=4);mark(e);break
   case 32:this.push(e,80);if(b&&b.x-e.x<74){deal(b,d);deal(e,d*2)}else deal(e);break
   case 33:{let back=lane.filter(m=>!mainBoss(m)).at(-1)
    if(ordinary(e)&&back&&back!==e&&back.k!==LORD){[back.x,e.x]=[e.x,back.x];deal(e,d+Math.min(305,Math.max(0,e.hp-back.hp)*.35))}
    else deal(e);break}
   case 34:for(let m of this.area(e.x,e.r,294))this.push(m,e.x-m.x);aoe(e,d);break
   case 35:e=near.find(a=>[4,13,15,23,25,36,38,39].includes(a.k))||near.find(special)||e;e.silence=4;mark(e);break
   case 36:deal(e);this.events.push({at:this.time+2,e,d,r,x,y,source:p});break
   case 47:deal(e,e.hp<e.max*.35?(!ordinary(e)?3*d:Math.max(d,e.hp*8)):d);break
   case 48:if(!e.debt){e.debtSource=k;e.debt=4;e.owed=0;mark(e)}else p.timer=.19;break
   case 49:e=near.find(m=>[25,4].includes(m.k))||e;this.area(e.x,e.r,341).forEach(m=>{m.curse=5;m.curseSource=k});mark(e);break
   case 50:e.will=6;mark(e);break
   case 51:deal(e,d*(1+Math.min(4,this.rowLoss[r])*.35));break
   case 52:if(b){pair(e,b);mark(e);mark(b)}else p.timer=.17;break
   case 53:e=near.find(lastWords)||e;e.seal=9;deal(e);break
   case 55:if(--p.charges>0)p.timer=.22;deal(e);break
   case 56:e.oath=5;deal(e);break
   case 57:deal(e,totalBad(e)>=2?4*d:d);break
   case 58:e=lane.find(m=>m.shield>0)||e;{let a=e.shield;e.shield=0;deal(e,d+a)}break
   case 59:if(lane.length%2)deal(e,3*d);else lane.forEach(m=>deal(m));break
   case 60:deal(e,d*(this.area(e.x,e.r,226).length===1?2.5:1));break
   case 61:if([2,3,5,0].includes(p.hits%7))lane.forEach(m=>deal(m));else deal(e);break
   case 62:e=best(lane,m=>m.hp);deal(e,d+Math.min(288,(e.hp-best(lane,m=>-m.hp).hp)*.25));break
   case 63:deal(front.find(m=>same(m)));deal(front.find(m=>same(m,4-r)));break
   case 64:deal(e,d*(1+(621-e.x)/193));break
   case 65:deal(e);if(friendly.some(m=>m!==p&&m.r===r)&&friendly.some(m=>m!==p&&m.c===p.c))for(let i of [r-1,r+1])deal(front.find(m=>m.r===i));break
   case 66:if(p.hits%2){e.silence=3;deal(e)}else if(e.silence){e.silence=0;this.burst(66,e.x,e.r,3*d,p,e,.55)}else deal(e);break
   case 71:deal(e);break
   case 72:deal(e,d*(1+Math.min(5,Math.floor(p.age/15))*.35));break
   case 76:e=best(near,m=>-m.hp);e.reward=5;mark(e);break
   case 81:{let a=this.plantAt(r,p.c-1);deal(e,d+(a?Math.min(104,stats[a.k][1]*.85):0));break}
   case 84:{let n=Math.min(4,new Set(friendly.filter(m=>m.r===r&&m.k!==84).map(m=>m.k)).size)
    for(let j=0;j<Math.max(n,1);j++)deal(lane[j%lane.length]);break}
   case 85:if(p.hp>p.max/2){p.hp-=24;box.filter(m=>m!==p).forEach(m=>this.heal(m,18));deal(e,2*d)}else deal(e);break
   case 88:e=near.find(aerial)||lane.find(m=>m.x-x<=action(k).reach);if(e){this.effect('snare',x,y-62,kinds[k],.32,{k,ex:e.x,ey:foeY(e)});if(aerial(e)){e.ground=5;e.r=r}deal(e)}else p.timer=.15;break
   case 89:if(e.x-x<=action(k).reach)near.filter(m=>m.x-x<=action(k).reach).forEach(m=>{this.effect('snare',x,y-62,kinds[k],.36,{k,ex:m.x,ey:foeY(m)});this.stop(m,1.74);m.ground=4});else p.timer=.13;break
   case 91:e=best(near.filter(special),m=>-m.ability)||e;e.silence=2.6;e.ability+=1.45;mark(e);break
   case 92:e.barb=4;deal(e);break
   case 94:lane.forEach(m=>{if(aerial(m))this.push(m,121);m.haste=0;m.slow=1.5;mark(m)});break
   case 95:e=best(lane.filter(m=>!mainBoss(m)),m=>m.hp);if(!e){p.timer=.16;break}this.stop(e,2.46);mark(e)
    this.area(e.x,e.r,208).filter(m=>m!==e).forEach(m=>deal(m,enemyBite(e)*1.9));break
   default:throw Error('Missing ability '+k)
  }
 }

 updateShot(o,dt){
  let e=o.e
  if(o.k===6){
   o.t+=dt*1.44
   if(e.hp>0){o.endx=e.x;o.endy=foeY(e)}
   let t=Math.min(o.t,1);o.x=o.sx+(o.endx-o.sx)*t;o.y=o.sy+(o.endy-o.sy)*t-Math.sin(Math.PI*t)*155
   if(t>=1){
    this.burst(6,o.endx,e.r,o.dmg,o.source);this.notice('punch');return false
   }
  }else{
   if(e.hp<=0||!mainBoss(e)&&e.k!==LORD&&e.r!==o.r){e=this.mobs.filter(m=>m.hp>0&&!this.hidden(m)&&(m.r===o.r||mainBoss(m)||m.k===LORD)&&m.x>=o.x-24).sort((a,b)=>a.x-b.x)[0];o.e=e||{hp:0}}
   o.x+=dt*672
   if(e&&e.hp>0){
    let ey=e.k===LORD?foeY(e):mainBoss(e)?(e.group>1?foeY(e):clamp(o.y,340,691)):xy(e.r,0)[1]-(aerial(e)?122:67)
    o.y+=(ey-o.y)*clamp(dt*755/Math.max(1,e.x-o.x))
    if(o.x>=e.x-42){
     if(o.k===4){if(e.wet)this.stop(e,1.12);e.slow=3.24}
     this.hit(e,o.dmg,o.k,false,o.source);this.effect('pop',o.x,o.y,kinds[o.k],.24);return false
    }
   }
  }
  return o.x<1680
 }
 enemyCast(e){
  const {k,r,x}=e,group=this.area(x,r,266).filter(m=>m!==e&&ordinary(m))
  const plants=this.plants.filter(p=>p.hp>0)
  const row=plants.filter(a=>occupiesRow(a,r)),decoy=plants.find(p=>p.k===41)
  const attack=(p,amount)=>{if(p){this.effect('zap',x,foeY(e),'#ff6767',.26,{ex:p.x,ey:p.y-64});this.hurt(p,amount,e,true,{r,c:p.c+1})}}
  e.ability=5.6
  if(e.oath){this.hit(e,204,56);if(e.hp<=0)return}
  if(k!==37)this.notice([15,29,38].includes(k)?'zAttack':'zSkill',soundId(e),x)
  switch(k){
   case 36:
    this.rageIce=6;this.buff=0;e.ability=11;this.word(x,foeY(e),'冻结怒放','#8af9ff');this.notice('iceRage');break
   case 38:{
    let victim=decoy||best(plants,p=>(p.k>=unionStart?10:0)+p.lv)
    if(victim){this.disable(victim,3.6);attack(victim,66)}
    break}
   case 39:{
    let key=best(this.deck,k=>this.cd[k])
    if(key!=null&&this.cd[key]>0){this.cd[key]=Math.min(allies[key][3]+4,this.cd[key]+4);this.word(x,foeY(e),allies[key][0]+' +4秒')}
    break}
   case 4:for(let m of group)this.mend(m,Math.min(86,.135*m.max));break
   case 9:if(!this.terminus&&aerial(e))for(let m of group.filter(aerial))m.shield=Math.max(89,m.shield);break
   case 12:this.disable(best(row.filter(p=>canOpen(p.k)),p=>stats[p.k][1]*power(p)/stats[p.k][0]),3.8);break
   case 13:{const a=best(group.filter(m=>!m.revive&&!m.raised&&!m.seal),m=>m.hp);if(a){a.revive=a.raised=true;this.word(a.x,foeY(a),'复生印')}break}
   case 14:{let a=Math.min(this.energy,32);this.energy-=a;if(!this.terminus)e.shield+=a*3;this.word(x,foeY(e),'偷取 '+Math.floor(a),'#ffad85');break}
   case 15:attack(decoy||best(row,p=>-p.x),94);break
   case 17:{let a=group.find(m=>m.x>x&&!aerial(m));if(a){a.x=Math.max(124,x-158);this.stop(a,.41)}break}
   case 18:{let choices=[r-1,r+1].filter(i=>i>=0&&i<5)
    e.r=best(choices,i=>-plants.filter(p=>occupiesRow(p,i)).length);break}
   case 19:{const a=best(plants,p=>plants.filter(m=>distance(m,p)<205).length)
    if(a)for(let p of plants)if(distance(p,a)<205&&!p.clean){p.poison=4.7;this.effect('pop',p.x,p.y-39,'#99ff4a')}break}
   case 23:{let h=this.graves[r];if(!e.seal&&h&&this.time-h.at<14){this.spawn(0,r,Math.max(530,h.x),true);this.graves[r]=null}break}
   case 24:this.rage=Math.max(0,this.rage-16);row.forEach(a=>a.timer+=1.4);this.word(x,foeY(e),'吞怒');break
   case 25:this.mobs.filter(a=>a!==e&&a.hp>0&&a.k!==7&&Math.abs(a.r-r)<=1).forEach(a=>this.mend(a,85));plants.filter(p=>!p.clean&&p.hp<p.max).forEach(a=>a.blockHeal=6);break
   case 28:{
    const counts=new Map()
    for(const p of plants)counts.set(p.k,1+(counts.get(p.k)||0))
    let a=best(plants,p=>counts.get(p.k))
    if(!a||counts.get(a.k)<2)break
    for(let p of plants)if(p.k===a.k){this.disable(p,2.8);this.hurt(p,28,null,true);this.mend(e,31)}break}
   case 29:if(!e.slow){e.x=Math.max(116,x-155);this.effect('pop',x,foeY(e),'#ffa333')}break
   case 30:if(aerial(e))group.forEach(m=>{m.haste=3.7;m.weak=3.7});break
   case 33:for(let a of [...group,e]){a.venom=a.burn=a.wet=a.slow=a.stacks=0}e.ability=1.82;break
   case 31:for(let p of plants)if(p.k===e.last){p.timer=Math.max(stats[p.k][0],p.timer);this.word(p.x,p.y-50,'重置')}break
  }
 }
 removeBoss(e){
  if(e.alert)this.clearAlert(e.alert)
  if(!e.marching)this.bosses=this.bosses.filter(b=>b!==e)
 }
 clearAlert(a){
  a.owner.alert=null
  const i=this.alerts.indexOf(a)
  if(i>=0)this.alerts.splice(i,1)
 }
 bossTurn(e){
  if(e.alert||e.hp<=0)return
  const f=e.form,field=this.plants.filter(p=>p.hp>0)
  const bait=field.find(p=>p.k===41)
  let a=bait||pick(field,this.rand)
  e.ability=e.marching?10.5:8.4-.56*this.ch-1.1*e.phase
  if(!a){if(!e.marching){this.hp--;this.notice('breach')}return}
  if(f===1){
   let tax=Math.min(e.marching?26:71,this.energy);this.energy-=tax;if(!this.terminus)e.shield+=tax*7
   a=bait||field.find(p=>[2,67,68,69,70,73,75].includes(p.k))||a
  }
  if(f===2)a=bait||best(field,p=>field.filter(q=>q.c===p.c).length)
  if(f===3)a=bait||best(field,p=>field.filter(q=>q.r===p.r).length)
  if(f===4){
   a=bait||best(field,p=>p.lv*stats[p.k][1])
   if(e.phase){
    e.immune=best(field.filter(p=>canOpen(p.k)&&p.k!==e.immune),p=>field.filter(m=>m.k===p.k).length)?.k
    if(e.immune!==undefined)this.word(1225,394,'免疫 '+allies[e.immune][0])
   }
  }
  if(f===5)a=bait||best(field,p=>-p.x)
  e.alert={x:a.x,r:a.r,t:2.35,f,owner:e}
  this.alerts.push(e.alert)
  const ads=[0,14,12,29,27,6]
  for(let i=0;i<(e.marching?0:this.n===30?1:1+Math.floor(this.ch/2));i++)this.spawn(i===0?ads[f]:pick([2,3,11],this.rand),Math.floor(this.rand()*5))
  this.notice('zSkill',soundId(e),e.x)
 }
 bossStrike(a=this.alert){
  if(!a||a.owner.alert!==a)return
  const {x,r,f,owner:e}=a
  this.clearAlert(a)
  if(e.hp<=0)return
  this.notice('zAttack',soundId(e),e.x)
  e.punch=.47
  for(let p of this.plants){
   const extra=p===this.divine?146:0
   if(f===2?Math.abs(p.x-x)>extra:!occupiesRow(p,r)||f!==3&&Math.abs(p.x-x)>180+extra)continue
   if(this.release)return
   if(f===2)this.disable(p,3.5)
   if(f===3)this.disable(p,4.2)
   if(f===5&&!p.clean)p.poison=6
   this.hurt(p,[151,172,116,115,213,128][f]*(e.marching?.45:1),e,true,{r,c:Math.round((x-254)/146)})
   this.effect('explode',p.x,p.y-60,'#ff246a',.53,{s:86})
  }
  if(this.release)return
  if(f===3)for(let a of this.mobs)if(a.k!==7)a.x=Math.max(114,a.x-88)
  if(f===5)this.spawn(6,r,Math.max(430,x+152))
  this.effect('explode',x,xy(r,0)[1]-61,'#fd2865',.69,{s:182,owner:e});this.notice('boom')
 }
 move(e,dt,blocker=-1){
  if(e.hp<=0)return
  if(e.infall&&e.k!==LORD)return
  if(e.recovery&&!e.crush&&!this.vortex){
   if(e.recovery<=dt+1e-7)delete e.recovery
   else e.recovery-=dt
  }
  if(e.crush>0)e.crush=e.crush<=dt+1e-7?0:e.crush-dt
  if(e.sentence>0&&(e.due-=dt)<=0){
   e.due+=.2
   e.sentence-=this.judgment(e,Math.min(e.sentence,e.max*royalHitCap))
   if(e.sentence<1e-7)e.sentence=0
   if(e.hp<=0)return
  }
  const oldX=e.x,oldR=e.r
  const attackDt=dt*this.attackTempo
  e.age+=dt;e.hit=Math.max(0,e.hit-dt);e.bite-=attackDt;e.punch=Math.max(0,e.punch-dt)
  for(let a of statusKeys)if(e[a])e[a]=Math.max(0,e[a]-dt)
  if(!e.venom)e.stacks=0
  if(e.debt>0&&(e.debt=Math.max(0,e.debt-dt))===0)this.hit(e,e.owed,e.debtSource??48,false,null,true)
  if(e.barb&&e.prevX!==undefined)this.hit(e,Math.abs(e.x-e.prevX)*.68,92)
  e.prevX=e.x
  if(e.age>=e.log.length*.3+(e.logStep||0)){
   e.log.push(e.x);if(e.log.length>10){e.log.shift();e.logStep=(e.logStep||0)+.3}
  }
  if((e.dots+=dt)>=.5){
   e.dots-=.5
   if(e.burn)e.k===35?this.mend(e,30):this.hit(e,10,e.burnSource??17)
   if(e.venom)e.k===35?this.mend(e,24*e.stacks):this.hit(e,9*e.stacks,e.venomSource??18)
   if(e.k===26||e.k===7&&e.form===4){
    e.types=0
    for(let a of e.mark.values())if(this.time-a<=6)e.types++
    if(e.k===26&&e.types<2)this.mend(e,11)
   }
  }
  if(e.k===LORD&&e.hp>0)this.lordTick(e,attackDt)
  if(this.release||this.result||e.hp<=0||e.stun>0)return
  e.ability-=attackDt
  if(e.k===7){
   e.ward=Math.max(0,e.ward-dt)
   if(!e.marching)e.x=Math.max(e.group>1?1440:1370,e.x-100*attackDt)
   if(e.ability<=0&&!e.alert&&(!e.marching||!e.silence))this.bossTurn(e)
   if(!e.marching)return
  }
  if(e.k!==7&&special(e)&&e.ability<=0&&!e.silence)this.enemyCast(e)
  if(this.release||e.hp<=0)return
  let p=null
  if(!aerial(e)&&!this.hidden(e)){
   // The Wasm sweep indexes single-cell centres. Resolve the other eight cells here.
   const giant=this.divine
   if(giant&&occupiesRow(giant,e.r)&&e.x-giant.x<=223&&e.x-giant.x>=-178)p=giant
   else if(blocker===-1||e.x!==oldX||e.r!==oldR)p=this.plants.find(a=>a.hp>0&&a.r===e.r&&e.x-a.x<=77&&e.x-a.x>=-32)
   else if(blocker&&this.plants[blocker-1]?.hp>0)p=this.plants[blocker-1]
  }
  if(p){
   if(e.bite<=0){e.bite=e.k===LORD?.56:.88;this.hurt(p,enemyBite(e)*(e.tiny?.61:1),e);this.notice('zAttack',soundId(e),e.x)}
  }else{
   let speed=e.v*(e.slow>0?.52:1)*(this.howling?1.43:1)*(e.haste?1.42:1)*(this.mod==='rage'&&e.hp<e.max*.5?1.4:1)
   if(e.k===LORD)speed*=(1+.08*e.feast)*(e.slow?.85/.52:1)
   if(this.royalGuard(e))speed*=1.5
   if(e.crush>0||e.k===LORD&&this.vortex&&!this.forming)speed=e.v*.01
   else if(e.recovery)speed*=gravitySpeed(e)
   e.x-=speed*dt;e.walk+=speed*dt*.16
   if(e.x<111){
    if(e.k===LORD){this.lordBreach(e);return}
    if(e.marching)this.removeBoss(e)
    e.hp=0
    if(this.safe[e.r]>0){this.safe[e.r]=0;this.word(178,xy(e.r,0)[1]-50,'安魂挡下！')}
    else{this.hp--;this.notice('zAttack',soundId(e),125);this.effect('explode',121,xy(e.r,0)[1]-65,'#ff2c5d',.63,{s:112});this.notice('breach')}
   }
  }
 }
 tick(dt){
  if(this.result||!this.running)return
  if(this.release){this.releaseTick(dt);return}
  // Choreography precedes the five-second field. Freeze the wave and its
  // hazards until the eye has collapsed, including across a saved game.
  if(this.forming){
   const f=this.vortex.formation
   f.time+=dt
   if(f.time>=STARFALL_INTRO-1e-7){
    this.vortex.formation=null
    this.notice('blastShake')
   }
   return
  }
  this.time+=dt;this.waveTime+=dt;this.roundTime+=dt;this.buff=Math.max(0,this.buff-dt)
  this.lockout=Math.max(0,this.lockout-dt)
  if(!this.terminus&&(this.n===28||this.n===29)){
   this.pulseTime-=dt
   if(this.pulseTime<3&&this.pulseTime>0&&!this.curseCells.length){
    if(this.n===28)this.curseCells=this.rocks.slice()
    else{
     const heavy=best(this.plants.filter(p=>canOpen(p.k)),p=>this.plants.filter(a=>a.k===p.k).length)
     if(heavy)this.curseCells=this.plants.filter(p=>p.k===heavy.k).map(p=>p.r*8+p.c)
    }
   }
   if(this.pulseTime<=0){
    if(this.n===28){
     for(let i of this.rocks){
      for(let p of this.plants)if(p.r===Math.floor(i/8)&&Math.abs(p.c-i%8)<=2)this.disable(p,4)
      this.effect('explode',...xy(Math.floor(i/8),i%8),'#b345fa',.54,{s:130})
     }
    }else{
     for(let p of this.plants)if(this.curseCells.includes(p.r*8+p.c)){
      this.disable(p,3.25);if(!p.clean)this.hurt(p,58,null,true)
     }
    }
    this.notice('alarm');this.curseCells=[];this.pulseTime=this.n===28?14:18
   }
  }
  this.rageIce=Math.max(0,this.rageIce-dt)
  this.energy+=this.levy(dt*(this.mod==='rich'?17:this.mod==='dry'?7.45:10.5),true)
  for(let i=0;i<this.cd.length;i++)if(this.cd[i]>0)this.cd[i]=Math.max(0,this.cd[i]-dt)
  for(let i=0;i<5;i++)if(this.safe[i]>0)this.safe[i]-=dt
  this.howling=this.mod==='wind'&&(this.n===30?this.roundTime:this.time)%14>9
  this.freeze=this.mod==='ice'&&(this.n===30?this.roundTime:this.time)%12>8?Math.floor((this.n===30?this.roundTime:this.time)/12)%8:-1
  if(this.mod==='storm'&&(this.storm-=dt)<=0){
   this.storm=12
   for(let e of this.mobs.filter(e=>e.hp>0).sort((a,b)=>a.x-b.x).slice(0,4)){
    this.effect('zap',e.x-81,130,'#6afaff',.38,{ex:e.x,ey:foeY(e)});this.hit(e,186,-1)
   }
   this.notice('zap')
  }
  while(this.queue.length&&this.queue[0].at<=this.waveTime){
   const a=this.queue.shift()
   if(a.k!==LORD||a===this.omen)this.spawn(a.k,a.r,1556,false,a)
  }
  while(this.events.length&&this.events[0].at<=this.time){
   let o=this.events.shift(),e=o.e.hp>0?o.e:best(this.mobs.filter(a=>a.hp>0&&a.r===o.r),a=>-a.x)
   if(e){this.hit(e,o.d,36,false,o.source)}
  }
  if(this.lord)this.refreshLaw()
  if(this.release)return
  if(this.divine||this.vortex)this.divineTick(dt)
  const afraid=this.terrified
  for(let p of this.plants){
   for(let a of ['hit','recoil','clean','muted','poison','insured','fast','blockHeal'])if(p[a])p[a]=Math.max(0,p[a]-dt)
   p.age+=dt
   if(p.poison)this.hurt(p,dt*17)
   if(p===this.divine||afraid||p.hp<=0||p.suppressed||passive(p.k)||p.muted>0||p.c===this.freeze&&this.buff<=0&&!p.clean&&!(this.region===3&&p.climate>1))continue
   p.timer-=dt*cycleSpeed(p)*(this.buff>0&&!noAttack.has(p.k)?1.9:1)*(p.fast?1+p.bonus:1)
   if(p.timer<=0){this.fire(p);if(p.timer<=0)p.timer=.12}
  }
  this.shots=this.shots.filter(o=>this.updateShot(o,dt))
  if(this.release)return
  // A column rotation during enemy movement invalidates this frame's cached lane contacts.
  const shifting=this.holder(8)?.pulse<=dt
  const count=this.mobs.length,ids=!shifting&&count>=6&&this.contacts?this.contacts(this.plants,this.mobs):null
  for(let j=0;j<this.mobs.length;j++){
   this.move(this.mobs[j],dt,ids&&j<count?ids[j]:-1)
   if(this.result||this.release)return
  }
  for(let i=0;i<this.alerts.length;){
   const a=this.alerts[i]
   if((a.t-=dt*this.attackTempo)<=0)this.bossStrike(a)
   else i++
   if(this.release)return
  }
  // The last movement step is still inside the field.
  if(this.vortex?.age>=STARFALL_TIME){
   for(const l of this.lords){delete l.drainAt;l.recovery=STARFALL_RECOVERY}
   this.vortex=null
  }
  this.plants=this.plants.filter(p=>p.hp>0);this.mobs=this.mobs.filter(e=>e.hp>0)
  this.fx=this.fx.filter(f=>(f.t+=dt)<f.life)
  if(this.hp<=0){this.hp=0;this.result='lose';return}
  if(!this.queue.length){
   if(this.n===30){
    if(!this.mobs.length){
     if(this.waveInRound===ROUND_SIZE){
      if(!this.vortex)this.intermission()
     }else if((this.rest+=dt)>=1.6)this.startWave()
    }
    return
   }
   if(!this.mobs.length&&this.wave===this.def[4]&&!this.vortex){this.result='win';return}
   if(this.wave<this.def[4]&&!this.boss&&(this.waveTime>=this.due||(!this.mobs.length&&this.waveTime>=this.last+3)))this.startWave()
  }
 }
}
if(typeof module!=='undefined')module.exports={Battle,CHAIN_HP,BLAST_AT,RELEASE_TIME,SLAYER,divineReady,LORD,monarchs,lordStats,lordTypes,royalArmor,royalHitCap,royalSecondCap,ROUND_SIZE,FIRST_LORD_ROUND,lordChance,lordLimit,roundOf,waveOf,waveLabel,endlessStats,endlessWave,stages,allies,foes,unlock,xy,stats,family,focusPlans,canOpen,instant,threats,bossNames,bossTips,power,unions,unionStart,recipe,recipeGoal,recipeNames,byRole,byThreat,roleOf,enemyRole,families,plantRoles,enemyRoles,startingEnergy,chapters,habitats,affinity,explosionRadii,contactEngine,action,isBolt,passive,utility,cycleSpeed}

