"""Clockwork crystal recurve. Model local -X faces the target, +X points to the archer."""
from pathlib import Path
import json,math
from PIL import Image, ImageDraw
root=Path(__file__).resolve().parents[1]/'src/main/resources/assets/ice_world'
tex=root/'textures/item'
palette=['#101532','#294884','#4671a5','#ebaa45','#ffea99','#173973','#258cd0','#67f3ff',
         '#efffff','#6136b8','#b28bff','#6a3859','#13264b','#53bde7','#b2fbff','#df7230']
atlas=Image.new('RGB',(64,64))
paint=ImageDraw.Draw(atlas)
for n,c in enumerate(palette):
    x=(n%4)*16;y=(n//4)*16
    rgb=tuple(bytes.fromhex(c[1:]))
    for i in range(16):
        for j in range(16):
            light=(.85+.2*(1-j/16)+.07*((i+2*j)%11<3))*(.78 if i==0 or j==15 else 1)
            atlas.putpixel((x+i,y+j),tuple(min(255,round(a*light)) for a in rgb))
atlas.save(tex/'crystal_frame.png')
def display(a,b,c,d=1):
    return dict(rotation=a,translation=b,scale=[c,c,c*d])
for stage in range(4):
    key='crystal_bow'+('' if not stage else '_'+str(stage-1))
    elements=[]
    def box(x,y,z,w,h,d,k,a=0):
        u=(k%4)*4;v=(k//4)*4
        position=[8+x,8+y,8+z]
        size=[w,h,d]
        face=dict(uv=[u+.05,v+.05,u+3.95,v+3.95],texture='#skin')
        element={'from':[round(p-s/2,4) for p,s in zip(position,size)],
                 'to':[round(p+s/2,4) for p,s in zip(position,size)],
                 'faces':{q:face for q in ['up','down','north','south','west','east']}}
        if a:element['rotation']=dict(origin=position,axis='z',angle=a)
        if k in (7,8,10,14):
            element['shade']=False
            element['forge_data']={'block_light':15,'sky_light':15}
        elements.append(element)
    # Leather grip, rings and paired frost gems
    box(0,0,0,1.03,3.86,.89,0)
    for y in [-1,-.5,0,.5,1]:box(0,y,0,1.09,.24,.94,11,-22.5)
    flex=[0,.16,.37,.57][stage]
    tip=4.4+flex
    high=(tip-.82)+3.88+1.18
    nock=tip+[0,1.0,2.65,4.55][stage]
    for s in [-1,1]:
        box(0,s*1.55,0,1.47,.52,1.22,3)
        box(0,s*1.82,0,1.39,.16,1.25,4)
        box(.15,s*2.69,0,1.75,1.72,1.47,0,45)
        box(.15,s*2.69,0,1.51,1.51,1.59,3,45)
        box(.15,s*2.69,0,1.18,1.18,1.69,5,45)
        box(.15,s*2.69,0,.78,.78,1.74,10 if stage<3 else 7,45)
        box(.15,s*2.69,0,.34,.34,1.78,8,45)
        box(.48,s*3.99,0,1.28,2.15,1.16,1,-22.5*s)
        box(.48,s*3.99,0,.67,2.16,1.21,6,-22.5*s)
        box(.36,s*4.01,0,.24,2.17,1.24,7,-22.5*s)
        # Fanned, split ice blades on the leading edge
        for i in [0,1]:
            x=-.81+i*.85; y=3.76+i*1.8
            box(x,s*y,0,.64,2.65,.83,5,22.5*s)
            box(x,s*y,0,.44,2.66,.89,13,22.5*s)
            box(x-.44,s*(y+1.08),0,.22,1.54,.62,7,22.5*s)
        h=tip-.82
        box((.82+tip)/2,s*(4.65+h/2),0,1.04,1.415*h+.39,.98,0,-45*s)
        box((.82+tip)/2,s*(4.65+h/2),0,.72,1.415*h+.35,1.04,6,-45*s)
        box((.82+tip)/2-.12,s*(4.77+h/2),0,.27,1.415*h+.19,1.09,7,-45*s)
        box(tip-.21,s*(high-.74),0,.64,1.8,.82,2,-22.5*s)
        box(tip,s*high,0,.78,.78,.91,3,45)
        box(tip,s*high,0,.43,.43,.96,7,45)
        box(tip-.17,s*(high+.9),0,.32,1.29,.43,14,22.5*s)
        # The string is divided only when the exact bend is not representable
        # by Minecraft's 22.5 degree model rotations.
        count=[1,6,11,1][stage]
        if stage==3:nock=tip+high*math.tan(math.pi/8)
        for i in range(count):
            k=(i+.5)/count
            box(nock+(tip-nock)*k,s*high*k,.39,.15,high/count*(1.085 if stage==3 else 1)+.028,.15,7 if stage else 10,22.5*s if stage==3 else 0)
    if stage:
        end=-7.4+1.35*stage
        box((end+nock)/2,0,.57,nock-end,.22,.23,7)
        box(nock,0,.49,.18,.26,.34,14)
        box(end,0,.57,.93,.93,.53,6,45)
        box(end-.1,0,.57,.58,.58,.64,8,45)
        for s in (-1,1):
            box(end+.45,s*.37,.57,1.27,.17,.26,14,s*22.5)
            box(nock-.74,s*.18,.57,1.02,.19,.34,10,s*22.5)
    data={'textures':{'skin':'ice_world:item/crystal_frame','particle':'ice_world:item/crystal_frame'},
          'ambientocclusion':False,'gui_light':'front','elements':elements,
          'display':{'gui':display([0,0,-43],[-1.6,1.6,0],.82),'ground':display([0,0,-40],[-1.1,2,0],.49),
                     'fixed':display([0,180,-43],[1.5,1.5,0],.83)}}
    for hand,sign in [('righthand',1),('lefthand',-1)]:
        data['display']['firstperson_'+hand]=display([0,-90*sign+11,-18*sign],[.28,3.0,-1.5],.55)
        data['display']['thirdperson_'+hand]=display([-80,260 if sign>0 else -280,-85*sign],[0,0,.5],.94)
    if stage==0:
        data['overrides']=[{'predicate':{'pulling':1,'pull':t},'model':'ice_world:item/crystal_bow_'+str(i)}
                          for i,t in enumerate([0,.65,.9])]
    (root/'models/item'/f'{key}.json').write_text(json.dumps(data,separators=(',',':')))
    print(key,len(elements))
    # Companion hand-book icon, projected onto the same diagonal as inventory.
    art=Image.new('RGBA',(64,64));pen=ImageDraw.Draw(art)
    for e in sorted(elements,key=lambda f:f['to'][2]):
        a=e['from'];b=e['to'];uv=e['faces']['up']['uv'];k=int(uv[0]/4)+4*int(uv[1]/4)
        center=complex((a[0]+b[0])/2-8,(a[1]+b[1])/2-8)
        angle=math.radians(e.get('rotation',{}).get('angle',0))
        poly=[]
        for i,j in [(-1,-1),(1,-1),(1,1),(-1,1)]:
            t=center+complex((b[0]-a[0])*i/2,(b[1]-a[1])*j/2)*complex(math.cos(angle),math.sin(angle))
            t=(t-2.5)*complex(.707,-.707)*3.46
            poly.append((round(32+t.real),round(32-t.imag)))
        pen.polygon(poly,fill=palette[k])
    art.save(tex/(key+'.png'))
