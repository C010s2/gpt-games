"""Rebase the nine MCP exports into independent editable Snowfield resources."""
import sys,gzip,hashlib,json,shutil
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
SOURCE=Path(sys.argv[1])/'ldlib2/assets'
DEST=ROOT/'src/main/resources/snowfield_es'
META=json.loads((ROOT/'studio/imports.json').read_text())
if DEST.exists():shutil.rmtree(DEST)
index=[]
for name,(guid,attack) in META.items():
    old='es/cache/'+guid
    new='ice_world/sf20/'+name
    new+='_'+guid.replace('-','')[:len(old)-len(new)-1]
    assert len(old)==len(new)
    files={SOURCE/'mcp/prefabs/snowfield/reign'/(name+'.esprefab'):'ice_world/prefabs/reign/'+name+'.esprefab'}
    for p in (SOURCE/old).rglob('*'):
        if p.is_file() and p.name!='manifest.nbt':files[p]=new+'/'+p.relative_to(SOURCE/old).as_posix()
    assert any(p.name==attack+'.es_animation.nbt' for p in files)
    for p,rel in files.items():
        raw=p.read_bytes()
        compressed=raw.startswith(b'\x1f\x8b')
        data=gzip.decompress(raw) if compressed else raw
        if p.suffix!='.png':
            data=data.replace(old.encode(),new.encode())
            if p.suffix=='.esprefab':
                src=('/animation/'+attack+'.es_animation.nbt)').encode()
                dst=b'/animation/idle.es_animation.nbt)'
                loc=data.find(src)
                if loc>=0:
                    begin=data.rfind(b'file(',0,loc)
                    assert begin>2 and int.from_bytes(data[begin-2:begin],'big')==loc+len(src)-begin
                    data=data[:begin-2]+(loc+len(dst)-begin).to_bytes(2,'big')+data[begin:loc]+dst+data[loc+len(src):]
        dest=DEST/rel;dest.parent.mkdir(parents=True,exist_ok=True)
        dest.write_bytes(gzip.compress(data,mtime=0) if compressed else data)
        index.append(rel)
    print(name,new,len(files))
(DEST/'entries.txt').write_text('\n'.join(sorted(index))+'\n',encoding='utf8')
