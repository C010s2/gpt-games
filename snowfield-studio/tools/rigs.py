"""Build skinned glTF 2.0 sources for EntityStudio. Python 3.11+, numpy."""
from pathlib import Path
import os,sys, tempfile, subprocess, struct, json
import numpy as np
from math import sin,cos,pi
ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/ice_world'
DST=ROOT/'studio/models'
DST.mkdir(parents=True,exist_ok=True)
NAMES=['elowen','aldric','brogarn','varkos','mortimer','rosalind','sybil','elowen_eclipse','aldric_bow']
HEIGHT=[1.95,2.3,30,7,10,4,6,1.95,2.3]
TEX=['regalia']*3+['cinder_wyrm','bell_warden','thorn_matron','prism_weaver']
def quat(x,y,z):
    a,b,c=sin(x/2),sin(y/2),sin(z/2)
    u,v,w=cos(x/2),cos(y/2),cos(z/2)
    return [a*v*w+u*b*c,u*b*w-a*v*c,u*v*c+a*b*w,u*v*w-a*b*c]
def rot(x,y,z):
    return np.array([[1,0,0],[0,cos(x),-sin(x)],[0,sin(x),cos(x)]])@np.array([[cos(y),0,sin(y)],[0,1,0],[-sin(y),0,cos(y)]])@np.array([[cos(z),-sin(z),0],[sin(z),cos(z),0],[0,0,1]])
def box(group,t,x,y,z,w,h,d,rx=0,ry=0,rz=0,glow=False):
    # oriented cube, all faces in outward winding
    mat=rot(rx,ry,rz)
    for i in range(3):
        for s in [-1,1]:
            n=np.eye(3)[i]*s; u=np.eye(3)[(i+1)%3];v=np.cross(n,u)
            points=np.array([n-u-v,n+u-v,n+u+v,n-u+v])*[w/2,h/2,d/2]@mat.T+[x,y,z]
            yield group,t,glow,mat@n,points
def original(k,alt):
    with (A/'models/rig'/(['goddess','emperor','troll'][k]+'.rig')).open('rb') as f:
        integer=lambda n:int.from_bytes(f.read(n),'big')
        for _ in range(integer(4)):
            name=f.read(integer(2)).decode()
            for i in range(integer(4)):
                t,g,nx,ny,nz,*v=struct.unpack('>BB15f',f.read(62))
                if name in (['staff','sword'] if alt else ['shard','bow','veil','wingL','wingR']):continue
                xyz=np.array(v).reshape(4,3)*[1,-1,-1]
                if name in ['staff','shard']:xyz[:,0]+=(-3.85-(-21.75 if name=='staff' else 21.75))
                yield name,t,g,np.array([nx,-ny,-nz]),xyz
    if k==0:
        # Inner star and a separate counter-rotating circlet, with eight chiselled pendants.
        for i in range(8):
            a=pi*i/4; x=9.25*sin(a); y=24.9+9.25*cos(a)
            yield from box('aureole',5,x,y,-8.12,1.1,1.1,.38,0,0,pi/4-a)
            yield from box('aureole',13,x,y,-7.91,.67,.67,.25,0,0,pi/4-a,True)
            for side in [-1,1]:
                b=a+side*.12
                yield from box('aureole',3,9.1*sin(b),24.9+9.1*cos(b),-8.1,.87,.22,.21,0,0,-b,True)
    if k==2:
        for s in [-1,1]:
            for i in range(3):
                yield from box('armL' if s==1 else 'armR',3,s*(8.5+2.0*i),23-i*.87,1,1.5,5.2-i*.65,1.8,0,0,-s*(.25+i*.18))
def wardens():
    source=(ROOT/'src/main/java/io/github/n1ming/iceworld/wardens/WardenRenderer.java').read_text(encoding='utf8')
    java='import static java.lang.Math.*;class Bake {int bone;int kind; public static void main(String[] args){new Bake().run();}void run(){dragon();kind++;bone=0;bell();kind++;bone=0;rose();kind++;bone=0;spider();} void b(int c,double... a){System.out.print(kind+" "+bone+" "+c);for(double v:a)System.out.print(" "+v);System.out.println();}'+source[source.index('void gem('):source.index('float age,walk')]+ '}'
    with tempfile.TemporaryDirectory() as tmp:
        p=Path(tmp)/'Bake.java';p.write_text(java,encoding='utf8')
        out=subprocess.check_output([str(Path(os.environ['JAVA_HOME'])/'bin/java'),'-Dfile.encoding=UTF-8',str(p)],text=True)
    groups=[[] for _ in range(4)]
    for l in out.splitlines():
        k,n,c,*a=map(float,l.split());x,y,z,w,h,d,rx,ry,rz=(a+[0]*3)[:9]
        groups[int(k)].extend(box('part'+str(int(n)),int(c),x,y,-z,w,h,d,*np.radians([rx,-ry,-rz]),c>=13))
    return groups
def joint(k,name):
    s=-1 if name.endswith('R') else 1
    if name=='root':return None,(0,0,0)
    if name=='body':return 'root',(0,15,0)
    if name.startswith('part'):
        n=int(name[4:]);s=1 if n%2 else -1
        pivot=[{1:(0,16,9),2:(0,15,15),3:(0,11,-12)},{1:(0,26,0),3:(0,20,0)},{1:(0,22,0),3:(0,16,0)},{1:(0,11,9)}][k-3].get(n,(0,14,0))
        if n>=20:pivot=[(6*s,18,6),(7*s,18,0),(5.6*s,20,0),(4*s,8,14)][k-3]
        elif n>=10:pivot=[(8*s,13,0),(3*s,10,0),(2.45*s,11,0),(6*s,12,8-5.36*((n-10)//2))][k-3]
        return ('part1' if k==3 and n==2 else 'body'),pivot
    side=name[-1]
    return dict(head=('body',(0,[24.8,22,19][k],0)),veil=('head',(0,24.8,0)),halo=('body',(0,24.9,-8.1)),aureole=('body',(0,24.9,-8.1)),wing=('body',(3*s,19,-4)),cape=('body',(0,22,-2)),arm=('body',([4.12,6.1,8.5][k]*s,[24.3,22.7,20.5][k],0)),fore=('arm'+side,(3.98*s,18.6,0)),hand=('fore'+side,(3.85*s,14.36,0)),leg=('root',([1.69,2.42,3.5][k]*s,[15.05,11.25,10][k],0)),shin=('leg'+side,([1.77,2.45,3.7][k]*s,[8.05,6.4,6.5][k],0)),foot=('shin'+side,(s*1.77,1.72,0)),tail=('body',(1.26*s,26.3,-2.92)),scarf=('body',(1.72*s,17.54,-1.64)),tip=('scarf'+side,(6.79*s,11.49,-3.49)),skirt=('root',(s*2.31,16,0)),staff=('handR',(-3.85,13.61,0)),shard=('handR',(-3.85,13.61,0)),bow=('armR',(-5.8,10.1,0)),sword=('armR',(-5.8,10.1,0)))[name[:-1] if side in 'LR' else name]
def motion(k,n,t,attack,alt):
    a=2*pi*t; q=sin(a); d=cos(a); f=sin(a/2)**4 if attack else 0
    strike=max(0,sin((t-.46)*pi/.36))**2 if attack and .46<t<.82 else 0
    s=-1 if n.endswith('R') else 1
    if n=='root':return (0,0,0)
    if n=='body':return (.026*d-.18*f+.34*strike,.05*q+.48*f-.85*strike,.022*q)
    if n=='head':return (.04*q+.12*f,-.09*q-.26*f,.035*d)
    if n.startswith('arm'):
        if k==0:return (-.19+.058*q-(.93 if s==1 else .32)*f-.37*strike,.08*s,s*(.39+.075*d+.56*f))
        if k==1 and alt:return (-.57-.78*f+.12*d,.27*s+.44*f,-.35 if s<0 else .28-.44*f)
        if k==1:return (-.26+.06*d-(1.4 if s<0 else .92)*f+.82*strike,.05*s,s*(.23+.23*f))
        return (-.24+.09*q-2.12*f+.54*strike,.09*s,s*(.15+.43*f))
    if n.startswith('fore'):return (-.69+.1*d-.28*f if s<0 else -.28+.09*d-.6*f,.03*s,-.1*s)
    if n=='staff':return (.82-.107*d+.49*f+.38*strike,.09,.49+.48*f)
    if n=='shard':return (1.64-.1*d+1.16*f-1.3*strike,.2+.74*f,.22)
    if n=='bow':return (.54+.85*f,.28,.24)
    if n=='sword':return (.56-.28*f-.63*strike,.17,.1)
    if n.startswith('leg'):return ((-.32 if s<0 else .13)+.05*q if k==0 else .09*s,0,s*.048)
    if n.startswith('shin'):return ((.56 if s<0 else .21)+.041*d if k==0 else -.055*s,0,0)
    if n.startswith('foot'):return (.23+.13*q,0,0)
    if n in ['halo','aureole']:return (0,0,a*(1 if n=='halo' else -1))
    if n.startswith('wing'):return (0,s*(.24+.23*d),s*(.13+.08*q+.27*f))
    if n.startswith(('skirt','tail','tip','scarf','cape')):return (.21+.12*sin(a+s)+.4*f,.09*d,.12*s+.076*sin(a+s))
    if n.startswith('part'):
        m=int(n[4:]);s=1 if m%2 else -1
        if k==3:
            if m==1:return (.08*q-.62*f+.75*strike,.13*d,0)
            if m==2:return (.18+.6*f,0,0)
            if m==3:return (0,.24*q+1.31*strike,0)
            if m>=20:return (0,0,s*(.29*q+.51*f))
        if k==4:
            if m==1:return (0,.13*q,.19*q+.52*f)
            if m==3:return (0,0,-.5*q-.61*f)
        if k==5:
            if m==1:return (.12*q,.23*d,0)
            if m==3:return (0,a,0)
        if k==6:
            if m==1:return (.1*q-.48*f,0,0)
            if m>=20:return (.14*d,0,s*(.17*q+.55*f))
            if m>=10:
                i=(m-10)//2;return (0,s*(-.55+.36*i+.08*sin(a+i*2.3)),s*(.09*cos(a+i*2.3)+.41*f))
        if m>=20:return (-.2+.074*q-1.32*f+.7*strike,0,s*(.31+.1*d+.86*f))
    return (0,0,0)
def animate(k,n,t,mode,alt):
    x,y,z=motion(k,n,t,mode=="attack",alt)
    a=t*pi*2; q=sin(a); d=cos(a); side=-1 if n.endswith('R') else 1
    if mode=='stride':
        if k in (0,5):
            if n=='body':x+=.24;z+=.056*q
            if n.startswith(('skirt','tail','scarf','tip','cape')):x+=.48+.13*q
            if n.startswith('wing'):z+=side*.19*d
            if n.startswith('leg'):x+=.21+.12*side*q
        else:
            if n=='body':x+=.12;y+=.13*q
            if n.startswith('leg'):x+=side*(.41 if k==2 else .66)*q
            if n.startswith('shin'):x+=.55*max(0,side*d)
            if n.startswith('arm'):x-=side*.36*q
            if n=='cape':x+=.34+.11*d
            if n.startswith('part'):
                m=int(n[4:]);s=1 if m%2 else -1
                if 10<=m<20:
                    if k==6:
                        phase=a+((m-10)//2)*pi+s*.8
                        y+=.19*sin(phase)*s;z+=.22*max(0,cos(phase))*s
                    else:x+=s*.43*q*(-1 if m>11 else 1)
                if m>=20 and k==3:z+=.24*s*q
    if mode=='ward':
        f=sin(pi*t)**2
        if n=='body':x-=.15*f
        if n.startswith('arm'):x-=.75*f;z+=side*.68*f
        if n.startswith('fore'):x-=.71*f
        if n=='head':x+=.34*f
        if n.startswith('wing'):z+=side*.66*f
        if n=='staff':x+=1.21*f
        if n in ('aureole','halo'):z+=a*(2 if n=='aureole' else -2)
    if mode=='whirl':
        f=sin(pi*t)**2
        if n=='body':y+=a;x+=.07*f
        if n.startswith('arm'):z+=side*.92*f
        if n.startswith(('skirt','tail','scarf','tip')):z+=side*.71*f
        if n=='shard':x-=.69*f
        if n=='head':x-=.17*f
    return (x,y,z)
def bake(index,others):
    k=index if index<7 else index-7;alt=index>=7; name=NAMES[index]
    scale=HEIGHT[index]/[31.35,33.05,30.08,30,30,30,30][k]
    faces=list(original(k,alt)) if k<3 else others[k-3]
    nodes=[]; buf=bytearray();views=[];acc=[];animations=[]
    def view(raw):
        while len(buf)%4:buf.append(0)
        views.append(dict(buffer=0,byteOffset=len(buf),byteLength=len(raw)));buf.extend(raw);return len(views)-1
    def data(v,typ,dt='f',bounds=False):
        m=np.asarray(v,dtype={'f':'<f4','H':'<u2','I':'<u4'}[dt])
        o=dict(bufferView=view(m.tobytes()),componentType={'f':5126,'H':5123,'I':5125}[dt],count=len(m),type=typ)
        if bounds:o.update(min=m.min(0).reshape(-1).tolist(),max=m.max(0).reshape(-1).tolist())
        acc.append(o);return len(acc)-1
    names=['root','body']+sorted(set(row[0] for row in faces)-{'body'})
    pivots={n:np.array(joint(k,n)[1])*scale for n in names}
    matrices=[]
    for n in names:
        par,_=joint(k,n)
        children=[i for i,m in enumerate(names) if joint(k,m)[0]==n]
        nodes.append(dict(name=n,translation=(pivots[n]-pivots.get(par,0)).tolist()))
        if children:nodes[-1].update(children=children)
        mat=np.eye(4);mat[3,:3]=-pivots[n];matrices.append(mat)
    pts=[];norm=[];uv=[];joints=[];indices=[]
    for n,c,glow,normal,vs in faces:
        off=len(pts);pts.extend(vs*scale);norm.extend([normal]*4)
        joints.extend([[names.index(n),0,0,0]]*4)
        winding=np.dot(np.cross(vs[1]-vs[0],vs[2]-vs[0]),normal)>0
        indices.extend(off+i for i in ([0,1,2,0,2,3] if winding else [2,1,0,3,2,0]))
        u,v,w,h=(c%8*16,c//8*16,16,16) if k<3 else (c%4*32+8,c//4*16+8,8,8)
        uv.extend([[(u+.5+x*(w-1))/128,(v+.5+y*(h-1))/64] for x,y in [(0,0),(1,0),(1,1),(0,1)]])
    attr=dict(POSITION=data(pts,'VEC3',bounds=True),NORMAL=data(norm,'VEC3'),TEXCOORD_0=data(uv,'VEC2'),JOINTS_0=data(joints,'VEC4','H'),WEIGHTS_0=data([[1,0,0,0]]*len(pts),'VEC4'))
    mesh=dict(name=name,primitives=[dict(attributes=attr,material=0,indices=data(indices,'SCALAR','I'))])
    skin=dict(name=name+'_rig',skeleton=0,joints=list(range(len(names))),inverseBindMatrices=data(matrices,'MAT4'))
    nodes.append(dict(name=name+'_mesh',mesh=0,skin=0))
    for mode in ['idle','attack','stride']+(['ward'] if k==0 else [])+(['whirl'] if k==0 and alt else []):
        attack=mode=='attack'
        moving=mode=='stride' 
        length=([2.56,1.48,2.73,2.4,3.7,2.84,1.87][k] if attack else [6.4,4.8,5.6,4,4.4,5.2,3.8][k])
        clip=['starfall','sabre','avalanche','eruption','requiem','bloom','snare'][k] if attack else 'idle'
        if attack and alt:clip=['crescent','volley'][k]
        if moving:clip='stride';length=[1.8,.88,1.8,1.16,1.7,1.68,.91][k]
        if mode in ['ward','whirl']:clip=mode;length=2.5 if mode=='ward' else 1.6
        sam=[];ch=[];times=np.linspace(0,1,49);inp=data(times*length,'SCALAR',bounds=True)
        def channel(i,path,values):
            ch.append(dict(sampler=len(sam),target=dict(node=i,path=path)))
            sam.append(dict(input=inp,output=data(values,'VEC3' if path=='translation' else 'VEC4'),interpolation='LINEAR'))
        for i,n in enumerate(names):
            angles=[animate(k,n,t,mode,alt) for t in times]
            if np.any(angles):channel(i,'rotation',[quat(*v) for v in angles])
        channel(0,'translation',[[0,scale*((1.9+.91*sin(t*2*pi)+(2.8*sin(t*pi)**4 if attack else 0)) if k in (0,5) else (.59*(1-cos(t*4*pi)) if moving else .15*(1-cos(t*2*pi)))),0] for t in times])
        animations.append(dict(name=clip,samplers=sam,channels=ch))
    tex=view((A/'textures/entity'/(TEX[k]+'.png')).read_bytes())
    doc=dict(asset=dict(version='2.0',generator='SnowfieldStudio'),scene=0,scenes=[dict(nodes=[0,len(names)])],nodes=nodes,meshes=[mesh],skins=[skin],animations=animations,bufferViews=views,accessors=acc,buffers=[dict(byteLength=len(buf))],samplers=[dict(magFilter=9728,minFilter=9728)],textures=[dict(source=0,sampler=0)],images=[dict(name=name+'_palette',mimeType='image/png',bufferView=tex)],materials=[dict(name=name+'_frost',doubleSided=False,pbrMetallicRoughness=dict(baseColorTexture=dict(index=0),metallicFactor=0,roughnessFactor=.83))])
    js=json.dumps(doc,separators=(',',':')).encode();js+=b' '*(-len(js)%4);buf+=bytes(-len(buf)%4)
    (DST/(name+'.glb')).write_bytes(struct.pack('<4sIIII',b'glTF',2,28+len(js)+len(buf),len(js),0x4E4F534A)+js+struct.pack('<II',len(buf),0x004E4942)+buf)
    print(name,len(names),len(faces),len(buf))
if __name__=='__main__':
    others=wardens()
    for i in range(len(NAMES)):bake(i,others)
