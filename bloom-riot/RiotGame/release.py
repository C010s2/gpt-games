from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from tempfile import TemporaryDirectory
import os, subprocess, sys, wave
os.chdir(Path(__file__).resolve().parent)
files=['README.md','图鉴与配队.md','万象图鉴.jpg','音效试听.wav','build.py','loading.html','battle.js','play.js','garden.js','collection.js','personality.js','sound.js','atlas.json','music.mp3','art.py','sprites.py','music.py','timeline.py','test.cjs','strategy.cjs','measure.cjs','mono.cjs','guide.cjs','soundcheck.cjs','cast-preview.js','verify.log','solo.log','opening.log','audio.log','release.py','contact.wat','contact.wasm','wasm.py','stage.js','foley.js','combat-art.js','audit.cjs','audit.log','before.log','after.log','bench.cjs','screen.cjs','browser3.log','defense-test.cjs','defense.log','endless-test.cjs','endless.log','lord-art.js','lord-test.cjs','lord.log','endless-save.js','resume-test.cjs','resume.log','bulletins.js','region-music.py','region0.mp3','region1.mp3','region2.mp3','region3.mp3','region4.mp3','divinity.js','divine-test.cjs','divine.log','terminus.js','terminus-test.cjs','terminus.log']
dest=Path('../BloomRiot-Game-Source.zip')
html=Path('../怒放前线.html').read_bytes()
assert b'http://' not in html and b'https://' not in html
assert b'Passed 60 / 60' in Path('verify.log').read_bytes()
assert b'/*contact-binary*/' not in html
assert b'WebAssembly.Module' in html
browser=Path('browser3.log').read_bytes()
assert b'exceptions 0' in browser and b'concurrent bosses' in browser and b'marching bosses 2' in browser
assert b'music OK five playable tracks' in browser
assert b'group OK three lords' in browser
assert b'OK 220 lord trios' in Path('lord.log').read_bytes()
assert b'OK lord odds:' in Path('lord.log').read_bytes()
assert b'OK 12 rolling caps' in Path('lord.log').read_bytes()
assert b'OK divine gates, 3x3, 5000, no upgrades, five beams' in Path('divine.log').read_bytes()
assert b'divinity OK sealed / recognition / three forms' in browser
assert b'iris OK four chains, five animated beams' in browser
assert b'OK four damageable chains' in Path('terminus.log').read_bytes()
assert b'continuous wrath, summons and late lords' in Path('divine.log').read_bytes()
assert b'10000 chain HP and legacy ratios' in Path('terminus.log').read_bytes()
assert b'wrath OK late arrivals and 10000 HP per chain' in browser
assert b'2.4s formation, 5s starfall, 1% speed, 3s recovery, all arrivals, 12 lords x 40 pulses = 80%' in Path('divine.log').read_bytes()
assert b'starfall OK 2.4s intro, 5s gravity, 80% drain, 1% speed, 3s recovery' in browser
assert b'codex OK starfall, release, shards, crater, independent save, replay, mobile seek' in browser
assert b'terminus OK release' in browser
assert b'Slayer seal' in Path('terminus.log').read_bytes()
assert b'Slayer seal OK' in browser
assert b'fog OK 150 hidden enemies, three opaque columns, empty launch, support deck and late placement' in browser
assert b'fog cycle OK 5s opaque, 2s lifting, 3s clear, 2s returning, hidden grid and plants' in browser
assert b'loading OK partial, failed image and successful retry' in browser
assert b'bulletins OK navigation' in browser
assert b'monarchs drawn 12' in browser and b'lord breach' in browser and b'resume OK draft' in browser
assert b'OK 12 laws, 1416' in Path('lord.log').read_bytes()
assert b'OK resume:' in Path('resume.log').read_bytes()
assert b'OK 500 wave schedules' in Path('endless.log').read_bytes()
assert b'all defenders drawn 107' in Path('browser3.log').read_bytes()
assert b'OK 118 action profiles' in Path('defense.log').read_bytes()
audit=Path('audit.log').read_text(encoding='utf-8-sig').splitlines()
assert len(audit)==180 and all(x.endswith(' OK') for x in audit)
lines=Path('solo.log').read_text(encoding='utf-8-sig').splitlines()
assert len(lines)==25 and all(i.split()[1]=='-' for i in lines)
with wave.open('音效试听.wav') as sound:
    assert sound.getnframes()==15*sound.getframerate()
with TemporaryDirectory(dir=Path.cwd()) as tmp:
    z=Path(tmp)/'game.zip'
    with ZipFile(z,'w',ZIP_DEFLATED,compresslevel=7) as out:
        for f in files:out.write(f,'RiotGame/'+f)
    with ZipFile(z) as inp:
        assert inp.testzip() is None
        inp.extractall(tmp)
    subprocess.run([sys.executable,'-X','utf8','build.py'],cwd=Path(tmp)/'RiotGame',check=True)
    assert (Path(tmp)/'怒放前线.html').read_bytes()==html
    z.replace(dest)
print(f'Archive verified. Rebuilt identical game from {len(files)} files. {dest.stat().st_size:,} bytes.')
