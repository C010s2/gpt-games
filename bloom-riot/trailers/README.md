# 《怒放前线》宣传片

[诸王降临](sovereigns.mp4) 和 [初版](original.mp4) 都是两分钟的 H.264 视频，包含立体声 AAC 音轨。两份 WebP 是仓库首页的循环预览。游戏本身不读取此目录。

## 新版制作

新版以原片的节拍与声音为基础，用当前游戏里的角色、地图、战斗逻辑和技能演出重新编排镜头。展示阵容、敌人位置和资源数量由分镜脚本预设。脚本只在独立浏览器配置中运行，不改动玩家存档。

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
ffmpeg -r 60 -f h264 -i "concat:renders/roll-0.264|renders/roll-144.264" -i original.mp4 -map 0:v -map 1:a:0 -c copy -bsf:v "setts=pts=N:dts=N:duration=1:time_base=1/60,h264_metadata=colour_primaries=1:transfer_characteristics=1:matrix_coefficients=1" -video_track_timescale 60000 -movflags +faststart renders/master.mp4
```

发布时使用原片母版的音轨。上述命令使用仓库中初版视频的同一段混音。制作两份网页下载版时均缩至 1280×720、30 帧每秒，使用两遍 H.264 编码，视频目标码率 2880 kbps，音频码率 160 kbps。
