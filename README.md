# GPT Games

## 怒放前线 · Bloom Riot

从 118 张植物卡中选出 7 张，在五条路线上布置防线。让潮汐芋浸湿敌群，再用霆兰引雷，或用双契莲让两名敌人分担伤害。普通和极限模式各有 30 关，通关第 6 关后解锁无尽模式。每轮连战 5 波，轮末换图和重选卡组。后期多位首领会同时登场，首领先锋也会混在普通队伍里推进。

「联合体」里有一张边缘流动红光的隐藏卡。解锁其余 10 株联合体并遇见全部 12 位魔王，便能获得认可。魔王只需在无尽战场出现，图录点亮就算数。

首页左上角的「更新公告」收录本期变化和往期玩法。更新游戏后，有新内容时小喇叭旁会显示红色「新」标记。

**无尽可以中途退出。** 首页和关卡地图会显示「继续无尽」与上次的轮次、波次。恢复进行中的战斗时，点击「继续战斗」才会走表。战败会清掉本局进度，保留最高纪录、图录和解锁内容。

无尽每轮随机出现一位隐藏魔王。十二位魔王各有独立权柄，常驻减伤 96%。单次受伤上限为最大生命的 2%，连续一秒合计上限为 6%。在五秒内用至少三种植物集火能触发穿甲合击。魔王越线立即战败。首次遭遇后，「作战图鉴」里的对应黑色剪影会解锁。

五张地图各有配乐。点首页右上角的音符试听，或在战斗暂停时拖动音乐音量条。

**[下载《怒放前线》单文件版](https://github.com/C010s2/gpt-games/raw/refs/heads/main/bloom-riot/怒放前线.html)** · [玩法与操作](bloom-riot/RiotGame/README.md) · [图鉴与配队](bloom-riot/RiotGame/图鉴与配队.md) · [游戏源码](bloom-riot/RiotGame/)

用支持本地 HTML 的浏览器打开下载的文件即可离线游玩。手机建议横握，锁定竖屏时可点「切换横屏」。图像、音乐、音效和 WebAssembly 模块都已内嵌。画面包含闪光和震动。

进度保存在浏览器的本地存储中。更新前先关闭游戏，再用新版 HTML 覆盖原文件，尽量保持浏览器、用户配置和文件路径不变。仓库不包含玩家存档。

![怒放前线第 30 关的首领战](bloom-riot/preview.jpg)

### 开发与更新

在 `bloom-riot/RiotGame/` 修改游戏源码。构建只需 Python 3，以下测试使用 Node.js，均无需安装额外依赖。从仓库根目录运行以下命令。

```sh
cd bloom-riot/RiotGame
python -X utf8 build.py
node audit.cjs
node defense-test.cjs
node endless-test.cjs
node lord-test.cjs
node resume-test.cjs
node divine-test.cjs
node test.cjs
```

构建结果为 [bloom-riot/怒放前线.html](bloom-riot/怒放前线.html)。更新游戏时请同时提交源码和重新构建的 HTML。更多测试和资源生成步骤见[开发说明](bloom-riot/RiotGame/README.md#开发和验证)。
