"""Convert Sculta glTF nodes (instanced boxes) into animated vertex groups and a pixel atlas."""
from pathlib import Path
import json,struct,math,random,sys
import numpy as np
from PIL import Image
from sculpt import root,palette
assets=root.parent/'src/main/resources/assets/ice_world'
out=assets/'models/rig'
out.mkdir(parents=True,exist_ok=True)
image=Image.new('RGB',(128,64))
rng=random.Random(745)
for slot,(name,c) in enumerate(palette.items()):
    for v in range(16):
        for u in range(16):
            light=rng.randrange(-9,8)
            if v in (0,15) or u in (0,15): light-=13
            if v==1 or u==1: light+=7
            if name in ('ice','armor','jewel','silver','gold','steel','silk') and (u+v)%14 in (3,4,7): light+=14
            if name in ('hair','fur','hide','muscle','deep','cloak','red'): light+=int(6*math.sin(2*u+v//6))
            image.putpixel((slot%8*16+u,slot//8*16+v),tuple(min(255,max(0,t+light)) for t in bytes.fromhex(c)))
(assets/'textures/entity').mkdir(parents=True,exist_ok=True)
if '--goddess-only' not in sys.argv: image.save(assets/'textures/entity/regalia.png')
for name in ('troll','emperor','goddess'):
    if '--goddess-only' in sys.argv and name!='goddess':continue
    with open(root/(name+'.glb'),'rb') as f:
        f.seek(12); d=json.loads(f.read(struct.unpack('<II',f.read(8))[0]))
        data=f.read(struct.unpack('<II',f.read(8))[0])
    def buf(a):
        o=d['accessors'][a]
        v=d['bufferViews'][o['bufferView']]
        return np.frombuffer(data,dtype={5126:'<f4',5123:'<u2',5125:'<u4'}[o['componentType']],
            offset=v.get('byteOffset',0)+o.get('byteOffset',0),count=o['count']*(3 if o['type']=='VEC3' else 1)).reshape(o['count'],-1)
    groups={}
    for node in d['nodes']:
        if 'mesh' not in node: continue
        group=node['name'].split('_')[1]
        assert node['extras']['sculta']['watertight']
        prim=d['meshes'][node['mesh']]['primitives'][0]
        mat=d['materials'][prim['material']]['name']
        slot=list(palette).index(mat)
        x,y,z,w=node.get('rotation',[0,0,0,1])
        r=np.array([[1-2*(y*y+z*z),2*(x*y-w*z),2*(x*z+w*y)],
                    [2*(x*y+w*z),1-2*(x*x+z*z),2*(y*z-w*x)],
                    [2*(x*z-w*y),2*(y*z+w*x),1-2*(x*x+y*y)]])
        verts=buf(prim['attributes']['POSITION'])
        p=(verts*node.get('scale',[1,1,1])@r.T+node.get('translation',[0,0,0]))*[1,-1,-1]
        assert np.allclose(np.ptp(p,axis=0),np.array(node['extras']['sculta']['size'])[[0,2,1]],atol=.002),node['name']
        quads=groups.setdefault(group,[])
        for a,b,c,d0,e,f in buf(prim['indices']).reshape(-1,6):
            # Omit the shared diagonal of each pair of triangles
            edges=[(a,b),(b,c),(c,a),(d0,e),(e,f),(f,d0)]
            edges=dict((i,j) for i,j in edges if (j,i) not in edges)
            q=p[[a,edges[a],edges[edges[a]],edges[edges[edges[a]]]]]
            normal=np.cross(q[1]-q[0],q[2]-q[0])
            normal=normal/np.linalg.norm(normal)
            assert normal@(q.mean(0)-p.mean(0))>0
            quads.append(struct.pack('>BB15f',slot,int(mat in ['light','star','eye']),*normal,*q.flatten()))
    with open(out/(name+'.rig'),'wb') as f:
        f.write(struct.pack('>I',len(groups)))
        for group,quads in groups.items():
            f.write(struct.pack('>H',len(group))+group.encode()+struct.pack('>I',len(quads)))
            f.writelines(quads)
        print(name,groups.keys(),f.tell())
