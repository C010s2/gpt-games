# 《怒放前线》宣传片

[在仓库首页观看《诸王降临》](../../README.md#诸王降临) · [有声版 MP4](sovereigns.mp4)

全片 2 分钟。影片包含快速闪光和镜头震动。游戏运行时无需读取本目录。

## 镜头设计

分镜脚本调用游戏的角色、地图、战斗逻辑和技能演出，预先设置阵容、敌人位置和资源数量。渲染时使用独立浏览器配置，不改动玩家存档。

| 时间 | 镜头 |
| --- | --- |
| 00:00 | 四角锁链、魔王和片名 |
| 00:10 | 七张卡组、浓雾散开和减速连击 |
| 00:26 | 雷潮王莲的联合进化和跨路传导 |
| 00:40 | 特殊僵尸、无尽换图和首领战 |
| 01:00 | 十二魔王、权柄和三王同场 |
| 01:20 | 弑神者的认可、死线与降维 |
| 01:38 | 星坠坍缩和黑洞引力 |
| 01:46 | 四链尽断、碎屏和终焉地图 |

## 离线重渲染

需要 Node.js 22 或更高版本、支持 WebCodecs H.264 编码的 Chrome、FFmpeg 和微软雅黑字体。在本目录运行。将 CHROME_PATH 指向本机浏览器可执行文件。输出目录可换到任意有写入权限的临时位置。每拍 25 帧，每秒 60 帧，共 288 拍。

```powershell
$env:CHROME_PATH = "C:\Program Files\Google\Chrome\Application\chrome.exe"
node render.cjs proof renders 20 38 75 152 221 249 266
node render.cjs record renders 0 144
node render.cjs record renders 144 288
ffmpeg -r 60 -f h264 -i "concat:renders/roll-0.264|renders/roll-144.264" -i sovereigns.mp4 -map 0:v -map 1:a:0 -c copy -bsf:v "setts=pts=N:dts=N:duration=1:time_base=1/60,h264_metadata=colour_primaries=1:transfer_characteristics=1:matrix_coefficients=1" -video_track_timescale 60000 -movflags +faststart renders/master.mp4
```

上述命令从本目录的 `sovereigns.mp4` 复用配乐和战斗音效，生成 1080p60 母版。仓库中的有声版为 1280×720、每秒 30 帧的 H.264 视频，包含立体声 AAC 音轨。
