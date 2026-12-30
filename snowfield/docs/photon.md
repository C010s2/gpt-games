# 雪原 1.9.0 的战斗特效

## 安装

Minecraft Java 1.20.1、Forge 47.4.10、Java 17。把雪原和 [Photon Forge 1.1.17](https://modrinth.com/mod/photon-editor/version/a7chTVuf) 同时放在客户端和服务端的 `mods` 目录。两端必须使用相同版本。Photon 原包通过 JarJar 提供 LDLib 1.0.42 和 MixinExtras 0.5.0。请检查整合包里有无另一份 LDLib，特别是被其他模组要求升级到不同版本的情况。

本次采用 [Photon 的 1.20.1 分支](https://github.com/Low-Drag-MC/Photon/tree/1.20.1) 和正式包附带的 Java 源码。该版本的 [FXHelper](https://github.com/Low-Drag-MC/Photon/blob/1.20.1/common/src/main/java/com/lowdragmc/photon/client/fx/FXHelper.java) 从资源包读入压缩 NBT。[FXRuntime](https://github.com/Low-Drag-MC/Photon/blob/1.20.1/common/src/main/java/com/lowdragmc/photon/client/fx/FXRuntime.java) 用 `emmit(IEffect)` 发射，用 `destroy(true)` 立即回收。Photon 2 的文档对应另一代 API。

独立服务端启动时，LDLib 的注解扫描可能记录 Photon 的 `gui.editor.FXEditor` 仅在客户端可用，日志会包含 `invalid dist DEDICATED_SERVER`。在本项目的测试中，该编辑器类被跳过，服务端正常完成全部 14 项测试。如出现其他类名、缺失依赖或启动停止，请按具体报错排查。

## 画面与节奏

| 事件 | 时间轴上的变化 |
| --- | --- |
| 冰晶弓 | 双环在准星外旋转，蓄力时半径缩小。松弦后沿箭的实际三维速度旋转，撞击点产生碎冰。取消拉弓会撤掉法印。 |
| 千年冰剑、长枪、法器 | 剑锋划弧、枪尖螺旋前冲、法器向内卷吸或向外扩散。冰棱和凤凰的实体造型与光带共用同一次施放的时钟。 |
| 巨魔、帝王 | 巨魔的冰纹沿躯干升降，帝王的利刃在身前交错。冰块接触方块或实体后才播放撞击效果。 |
| 四座迷宫 | 龙形的双曲线、钟楼的上下脉动、蔷薇花瓣和棱晶的交叉轨道分别对应四位守卫。 |
| 冰雪之神降临 | 180 刻。祭坛成功召唤后，供物的光沿弧线升向王座。冷色门户逐渐打开，六条光带接住降下的雪神。 |
| 神格觉醒 | 220 刻。法杖解体，光带逐层内收，冰茧破裂后外扩。剑雨、神盾、分身和瞬移各自追踪技能状态。 |
| 陨落 | 440 刻。神核收缩，碎晶与光带向外迸发，最后回收到雪晶并落下。镜头、音效和天气使用同一段首领状态。 |

![冰雪之神在神殿降临](guide/photon-arrival.png)

![法阵随法杖抬升](guide/photon-staff.png)

![陨落末段的雪晶](guide/photon-finale.png)

## 修改和复现

* 在工程根目录运行 `python tools/photon_fx.py` 重建 9 份 `.fx` 和 12 张材质。需要 Python 3.10+ 及 Pillow。资源已提交，常规构建无需生成。
* `gradle/photon.gradle` 用 SHA-512 校验官方包。网络不便时，可手动放入 `.gradle/photon/photon-forge-1.20.1-1.1.17.jar`。准备好 ForgeGradle 及其他依赖缓存后可执行 `gradlew.bat --offline build`。雪原 JAR 不包含 Photon 或 LDLib。
* `assets/ice_world/fx` 的每份库有主时间轴和 `cast`、`impact` 两个子效果。生成器写入材质、节点类型、寿命和队列大小。运行时由 `client/PhotonStage` 建立实际的 TrailEmitter 和 ParticleEmitter，在有限的 TileParticle 集合中插值。运动曲线在 `client/PhotonScore` 中编排，单独用编辑器打开资源只能看到发射器配置。
* `client/PhotonBossCues` 从同步的技能、投射物和仪式状态取样。`client/PhotonTimeline` 按实体 UUID 和动作区分实例，切换维度、卸载资源、实体移除、时间回退和大幅瞬移时清理旧实例。屏幕上最多同时保留 44 段特效，优先保留首领仪式。
* 可用 `gradlew.bat runGameTestServer` 回归战斗与生存玩法。视觉复测时先取消一次拉弓，再正常射箭。观察命中点，检查雪神护盾、觉醒和陨落。最后在重播时切换维度，检查旧轨迹和天气是否消失。
