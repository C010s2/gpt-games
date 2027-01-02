# 雪原 · Snowfield Studio 2.0.1

Minecraft Java 1.21.1 · NeoForge 21.1.228 · JDK 21 · 单人测试版

[下载 JAR](https://github.com/C010s2/gpt-games/releases/download/snowfield-studio-v2.0.1/snowfield-studio-2.0.1-neoforge-1.21.1.jar)　[测试记录](tests/README.md)　[原 Forge 1.20.1 工程](../snowfield)

![雪原七位首领的实机合照](docs/court.png)

这张合照在隔离测试场中拍摄。正常游玩时，七位首领分别由各自宫殿深处的仪式唤醒。

## 2.0.1 · 领地巡游与反击

出场动画结束后，即使附近只有创造或旁观模式玩家，七位首领也会在已加载的领地内活动。巨魔缓步巡场，帝王转身巡视，冰神沿弧线悬浮，四位宫殿守卫各有自己的巡游速度和停留节奏。出场、变身和施法时优先完成当前动作。

生物攻击首领后，首领会优先锁定最近出手的攻击者。箭矢按射手追踪，冰神一阶段仍免疫弹射物。范围技能可以命中已参与战斗的生物，路过的动物不会因为站在攻击者身旁就被选作反击对象。攻击者死亡、离开有效范围、持续隐蔽或仇恨到期后，首领会重新寻敌或恢复巡游。原有的生存模式玩家主动索敌保留。

从 2.0.0 更新时，退出游戏并替换原雪原 JAR。前置版本不变，同一个实例只保留一个启用的雪原版本。

## 安装

为 1.21.1 新建游戏实例，将本模组和下列三个前置放进同一实例的 `mods`。启动时会将原生预制体及其资源安装到 `ldlib2/assets/ice_world/`，已有同名文件会保留。游玩无需运行 MCP 服务。

| 依赖 | 实测版本 |
| --- | --- |
| [EntityStudio](https://www.curseforge.com/minecraft/mc-mods/entitystudio/files/10819352) | 21.0.0.6.beta |
| [LDLib2](https://modrinth.com/mod/ldlib/version/vmgQPkbL) | 2.2.54.a |
| [Photon](https://modrinth.com/mod/photon-editor/version/kLkkOliC) | 3.0.0 |

各文件名与校验值见 [dependencies.json](dependencies.json)。本版沿用注册名 `ice_world`，不要与旧版雪原同时安装。请使用新存档，尚未验证跨版本存档迁移或独立服务器。

## 进入雪原

把指南针放在工作台正中，四个雪球分别放在上、下、左、右，制成雪原罗盘。手持罗盘右键往返主世界与雪原。开启命令后也可用 `/give @s ice_world:snow_compass`。

| 首领 | 宫殿 | EntityStudio 形态 |
| --- | --- | --- |
| 冰雪巨魔 · 布罗加恩 | `tusk_keep` | Brogarn |
| 冰雪帝王 · 奥尔德里克 | `golden_court` | Aldric，持剑或张弓 |
| 冰雪之神 · 埃洛温 | `sky_sanctum` | Elowen，法杖与月蚀剑 |
| 烬脊地龙 · 瓦尔科斯 | `cinder_bastion` | Varkos |
| 丧钟守望者 · 莫蒂默 | `bell_abbey` | Mortimer |
| 荆棘女爵 · 罗莎琳德 | `thorn_manor` | Rosalind |
| 镜晶织母 · 西比尔 | `prism_nest` | Sybil |

在雪原中可用 `/locate structure ice_world:sky_sanctum` 定位冰神领地。沿宫殿深入并遵循召唤道具提示。直接用命令召唤会绕过宫殿仪式和王座绑定，无法验证整个维度的天气机制。

![冰神变身后的横向风雪与视野](docs/blizzard.png)

## 实现与可编辑资源

- 七位首领使用九套 EntityStudio 原生预制体和 30 段骨骼动画。战斗时通过 `ESMount` 接管模型，保留服务端命中判定与移动逻辑。出场、升阶、分身与死亡演出保留逐骨骼程序动画，避免失去碎裂与消散过程。
- Photon 3 从代码构建粒子发射器和轨迹。客户端根据同步技能时钟驱动法印、碎冰和拖尾。冰神的风雪使用世界空间的原版雪花粒子、雾、天色和风声。王座在死亡演出结束时释放。
- 54 种普通生物、宫殿、矿物、植物、武器、音乐和配方从原工程迁移。普通生物沿用各自的 Java 模型。
- 在 EntityStudio 中打开 `ice_world:reign/elowen` 或 `ice_world:reign/elowen_eclipse` 编辑两种形态。原始 GLB 在 [studio/models](studio/models)。生成流程使用 [rigs.py](tools/rigs.py) 与 EntityStudio MCP 的原生导入工具。
- 重新烘焙时使用 `height=0`、`scale=1`、`rotate_y_180=false`、`root_motion=false`、`loop=true` 和 `combine=NONE`。在包含 animation 组件的子对象上设置 Y 轴 180°，将副本另存到 `mcp:snowfield/reign/`。更新 [资源标识](studio/imports.json) 后执行 `python tools/package_studio.py <实例目录>`。只重新编译时不需要这些步骤。

## 构建

在 Windows 安装 Python 3.12、JDK 21 和上述游戏环境。设置 `JAVA_HOME`。将 `ES_PROFILE` 指向含版本 JSON 和 mods 文件夹的实例目录。如果 libraries 不在 versions 的上一级，用 `MC_LIBRARIES` 指定其绝对路径。构建脚本使用已安装的 NeoForge 和游戏依赖，校验三个前置的 SHA-256，只将模组类与自身资源打包。

```powershell
$env:ES_PROFILE = "D:\Minecraft\versions\EntityStudio-MCP-1.21.1"
python build.py
python tools/verify.py
```

产物在 `build/snowfield-studio-2.0.1-neoforge-1.21.1.jar`。重新生成 GLB 另需 NumPy。

![冰神陨落演出的尾声](docs/finale.png)
