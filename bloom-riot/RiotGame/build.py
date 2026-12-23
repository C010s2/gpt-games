from pathlib import Path
import base64,os
os.chdir(Path(__file__).resolve().parent)
def read(p):return Path(p).read_text(encoding='utf-8-sig')
tracks=[f'region{i}.mp3' for i in range(4)]+['music.mp3','region4.mp3']
music=','.join("'data:audio/mpeg;base64,"+base64.b64encode(Path(p).read_bytes()).decode()+"'" for p in tracks)
html="""<!doctype html>
<html lang="zh-CN">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1, maximum-scale=1,user-scalable=no,viewport-fit=cover">
<title>怒放前线 · BLOOM RIOT</title>
<style>
*{box-sizing:border-box;-webkit-tap-highlight-color:transparent}
html,body{overflow:hidden;margin:0;width:100%;height:100%;background:#101427;font-family:Microsoft YaHei,sans-serif;color:#fff7d5}
body{display:flex;align-items:center;justify-content:center;flex-direction:column;overscroll-behavior:none;user-select:none}
body{height:100vh;height:100dvh;padding:env(safe-area-inset-top) env(safe-area-inset-right) env(safe-area-inset-bottom) env(safe-area-inset-left);-webkit-user-select:none}
#frame{position:relative;width:100%;height:100%;display:grid;place-items:center;overflow:hidden}
#surface{position:absolute;touch-action:none;transform-origin:center}
canvas{width:100%;height:100%;display:block;outline:0;touch-action:none;background:#152341;-webkit-touch-callout:none}
#note{display:none;text-align:center;color:#c2d8ff;font-weight:bold}
#rotate{display:block;font:inherit;font-size:18px;letter-spacing:2px;padding:12px 32px;margin:16px auto;border:2px solid #ffdc70;border-radius:16px;background:linear-gradient(#ffde68,#ff9827);box-shadow:0 4px #8f451a;color:#39142a}
@media(orientation:portrait){#frame:not(.turned) #note{display:block;position:absolute;top:calc(50% + 28.125vw + 22px);font-size:15px}}
#search{-webkit-user-select:text;user-select:text;transform-origin:top left}
#loading{position:fixed;top:48%;font-size:21px;font-weight:bold;letter-spacing:3px}
#search{display:none;box-sizing:border-box;background:#0d213ee8;color:#fffada;border:2px solid #79a3bf;outline:none;font-weight:bold}#search::placeholder{color:#bfd4e9}#search:focus{border-color:#ffdf44}
</style></head>
<body><main id="frame"><div id="surface"><canvas id="game" width="1600" height="900" tabindex="0" aria-label="怒放前线 塔防游戏"></canvas>

<input id="search" type="search" placeholder="搜索名字或技能" aria-label="搜索名字或技能" maxlength="24" autocomplete="off"></div>
<div id="note">建议横握手机游玩<button type="button" id="rotate">切换横屏</button></div></main>
<div id="loading">花园集结中…</div><script>""" + read('battle.js').replace('/*contact-binary*/',','.join(map(str,Path('contact.wasm').read_bytes())))+"\nconst atlas="+read('atlas.json')+";\nconst musicData=["+music+"];\n"+read("personality.js")+"\n"+read("garden.js")+"\n"+read("combat-art.js")+"\n"+read("stage.js")+"\n"+read("foley.js")+"\n"+read("sound.js")+"\n"+read("collection.js")+"\n"+read("lord-art.js")+"\n"+read("endless-save.js")+"\n"+read("bulletins.js")+"\n"+read("divinity.js")+"\n"+read("terminus.js")+"\n"+read("play.js")+'\n</script></body></html>'
# Keep the downloadable build byte-identical on Windows, macOS and Linux.
with Path('../怒放前线.html').open('w',encoding='utf-8',newline='\r\n') as out:
    out.write(html)

