"""Compile from an installed Mojang-mapped NeoForge client. No dependency JARs are redistributed."""
import sys, os, shutil, subprocess, zipfile, json, hashlib
from pathlib import Path

root = Path(__file__).resolve().parent
os.chdir(root)
if 'ES_PROFILE' not in os.environ:
    raise SystemExit('Set ES_PROFILE to the installed NeoForge 21.1.228 instance directory containing mods and the version JSON.')
g = Path(os.environ['ES_PROFILE']).resolve()
lib = Path(os.environ.get('MC_LIBRARIES',g.parents[1]/'libraries'))
meta = json.loads((g/(g.name+'.json')).read_text(encoding='utf-8-sig'))
game_args = meta['arguments']['game']
neo = game_args[game_args.index('--fml.neoForgeVersion')+1]
if neo!='21.1.228':
    raise SystemExit('Expected NeoForge 21.1.228')
base = lib/'net/neoforged/neoforge'/neo
game = [base/f'neoforge-{neo}-{side}.jar' for side in ('client','universal')]
game.append(lib/'net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar')
for file in game:
    if not file.is_file():raise FileNotFoundError(file)
libs = []
for entry in meta['libraries']:
    path = entry.get('downloads',{}).get('artifact',{}).get('path')
    if path and (lib/path).is_file() and (lib/path) not in libs:
        libs.append(lib/path)
out = root/'build'
out.mkdir(exist_ok=True)
cp = [*game,*libs]
for name,checksum in json.loads((root/'dependencies.json').read_text()).items():
    jar=g/'mods'/name
    if hashlib.sha256(jar.read_bytes()).hexdigest()!=checksum:raise ValueError(f'Unexpected dependency {jar.name}')
    cp.append(jar)
    with zipfile.ZipFile(jar) as z:
        for entry in z.namelist():
            if entry.startswith('META-INF/jarjar/') and entry.endswith('.jar'):
                item=out/Path(entry).name
                item.write_bytes(z.read(entry))
                cp.append(item)
args=out/'cp.args';args.write_text('-cp "'+os.pathsep.join(x.as_posix() for x in cp)+'"\n',encoding='utf8')
java=Path(os.environ['JAVA_HOME'])/'bin'
def build():
    classes=out/'classes'
    if classes.exists():shutil.rmtree(classes)
    classes.mkdir()
    (out/'files.args').write_text('\n'.join(p.as_posix() for p in Path('src/main/java').rglob('*.java')))
    result=subprocess.run([java/'javac','-J-Duser.language=en','-J-Dfile.encoding=UTF-8','--release','21','-encoding','UTF-8','-proc:none','-Xmaxerrs','3000','-Xdiags:compact','@build/cp.args','-d','build/classes','@build/files.args'],stdout=subprocess.PIPE,stderr=subprocess.STDOUT)
    (out/'compile.log').write_bytes(result.stdout)
    if result.returncode:
        print(result.stdout.decode('utf8','replace')[-300:]);sys.exit(result.returncode)
    jar=out/'snowfield-studio-2.0.0-neoforge-1.21.1.jar'
    with zipfile.ZipFile(jar,'w',compression=zipfile.ZIP_DEFLATED) as z:
        for tree in [classes,Path('src/main/resources')]:
            for p in sorted(tree.rglob('*')):
                if p.is_file():
                    info=zipfile.ZipInfo(p.relative_to(tree).as_posix(),date_time=(2026,1,1,0,0,0))
                    info.compress_type=zipfile.ZIP_DEFLATED
                    z.writestr(info,p.read_bytes())
    print(jar)
if __name__=='__main__':build()
