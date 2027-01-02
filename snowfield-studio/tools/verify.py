"""Check the packaged mod and optionally the two isolated integration logs."""
import hashlib,json,re,sys,zipfile,gzip
from pathlib import Path
base=Path(__file__).resolve().parents[1]
jar,=(base/'build').glob('snowfield-studio-*.jar')
with zipfile.ZipFile(jar) as z:
    keys=set(z.namelist())
    assert len(keys)==len(z.namelist()) and z.testzip() is None
    assert all(not k.endswith('.jar') for k in keys)
    for k in keys:
        if k.endswith('.json'):json.loads(z.read(k))
    packed={k.removeprefix('snowfield_es/') for k in keys if k.startswith('snowfield_es/ice_world/')}
    assert packed==set(z.read('snowfield_es/entries.txt').decode().splitlines())
    native=json.loads((base/'studio/live-bindings.json').read_text())
    assert len(native)==9 and sum(map(len,native.values()))==30
    for name,clips in native.items():
        prefab=f'ice_world/prefabs/reign/{name}.esprefab'
        assert prefab in packed
        data=z.read('snowfield_es/'+prefab)
        assert b'/animation/idle.es_animation.nbt)' in data
        for clip,tracks,ok in clips:
            assert tracks>0 and ok
            assert data.split(b'/animation/idle.es_animation.nbt)')[0].split(b'file(./ldlib2/assets/')[-1].decode()+'/animation/'+clip+'.es_animation.nbt' in packed
    for path in packed:
        raw=z.read('snowfield_es/'+path)
        if raw.startswith(b'\x1f\x8b'):raw=gzip.decompress(raw)
        assert b'assets/es/cache/' not in raw
        for file in re.findall(rb'file\(\./ldlib2/assets/([^)]+)\)',raw):assert file.decode() in packed
    assert sum(k.startswith('data/ice_world/recipe/') for k in keys)==244
    assert sum(k.startswith('data/ice_world/worldgen/structure/') for k in keys)==7
print('Verified 9 prefabs, 30 clips, 7 structures and 244 recipes')
if len(sys.argv)>1:
    fight,world=(Path(p).read_text(encoding='utf8') for p in sys.argv[1:])
    for log in fight,world:
        assert not re.search('/(ERROR|FATAL)]',log)
        assert 'SNOW_TEST Done' in log
    assert 'recipes=244' in fight and 'frame=40 photon=7' in fight
    assert 'frame=1080 photon=1 thunder=1.0' in fight and 'frame=1160 photon=0 thunder=0.0' in fight
    for anim in ['volley','sabre','starfall','eruption','avalanche','requiem','bloom','snare','ward']:
        assert re.search('/'+anim+r'\.es_animation\.nbt\) bound=[1-9]',fight),anim
    assert world.count('SNOW_TEST Structure ')==7
    assert 'Thawed -> ice_world:raw_alpaca' in world and 'Registered living types: 61' in world
    print('Both isolated runs passed')
print(hashlib.sha256(jar.read_bytes()).hexdigest(),jar.name)
