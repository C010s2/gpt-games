"""Check the packaged mod and optionally the two isolated integration logs."""
import hashlib,json,re,sys,zipfile,gzip
from pathlib import Path
base=Path(__file__).resolve().parents[1]
jar=base/'build/snowfield-studio-2.0.1-neoforge-1.21.1.jar'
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
    fight,world=(Path(p).read_text(encoding='utf8') for p in sys.argv[1:3])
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
if len(sys.argv)>3:
    behavior=Path(sys.argv[3]).read_text(encoding='utf8')
    assert 'PATROL FAIL' not in behavior
    assert 'PATROL finished failures=0 strides=7' in behavior
    for boss in ('frost_troll','ice_emperor','snow_goddess','cinder_wyrm','bell_warden','thorn_matron','prism_weaver'):
        distance=re.search(r'PATROL distance '+boss+r' ([\d.]+)',behavior)
        assert distance and float(distance[1])>2.5,boss
        strikes=[int(x) for x in re.findall(r'PATROL counter '+boss+r' tick=(\d+)',behavior)]
        assert any(281<=t<460 for t in strikes),boss
        assert any(580<=t<770 for t in strikes),boss
        if boss=='snow_goddess':assert any(1020<=t<1210 for t in strikes)
        if boss=='ice_emperor':assert any(1240<=t<1255 for t in strikes)
    print('Server patrol, counter damage, retargeting and seven client stride clips verified')
print(hashlib.sha256(jar.read_bytes()).hexdigest(),jar.name)
