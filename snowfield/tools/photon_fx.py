"""Build Snowfield's Photon 1.1.17 libraries, without the editor. Python 3.10+, Pillow."""
import gzip
import io
import struct
from math import sin, cos, pi, exp
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

BASE = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ice_world"
FX, MAT = BASE / "fx", BASE / "textures/photon"
for folder in FX, MAT:
    folder.mkdir(exist_ok=True, parents=True)


def string(s):
    raw = s.encode('ascii')
    return struct.pack('>H', len(raw)) + raw


def compound(fields):
    data = bytearray()
    for name, value in fields.items():
        tag = {bool: 1, int: 3, float: 5, str: 8, list: 9, dict: 10}[type(value)]
        data += bytes([tag]) + string(name)
        if tag == 10:
            data += compound(value)
        elif tag == 9:  # FXData is a TAG_List of TAG_Compound
            data += struct.pack('>Bi', 10, len(value))
            for obj in value:
                data += compound(obj)
        elif tag == 8:
            data += string(value)
        else:
            data += struct.pack({1: '>b', 3: '>i', 5: '>f'}[tag], value)
    return data + b'\0'


def emitter(name, tex, tail=0):
    mat = dict(_type="TextureMaterial", texture="ice_world:textures/photon/" + tex + ".png",
               discardThreshold=.006)
    settings = dict(duration=500, looping=True, material=dict(material=mat, cull=False,
                    depthMask=False, depthTest=True), lights=dict(enable=True))
    if tail:
        settings.update(time=tail, smoothInterpolation=False, minVertexDistance=.025)
    else:
        settings.update(maxParticles=48, parallelUpdate=False)
    return dict(_type="trail" if tail else "particle", _version=2, name=name, config=settings)


def program(symbol, strands, length):
    nodes = [emitter('seal', symbol), emitter('spark', 'spark'), emitter('flake', 'shard')]
    nodes.extend(emitter(f'arc{i}', 'silk', length - (i % 3)) for i in range(strands))
    return dict(fxObjects=nodes)


def save(name, graph, **sub):
    # FXHelper -> FX.deserializeNBT -> FXData -> IFXObject.deserializeWrapper
    data = b'\x0a\0\0' + compound(dict(_version=1, fx=dict(mainFX=graph, subFXs=sub)))
    out = io.BytesIO()
    with gzip.GzipFile(fileobj=out, mode='wb', mtime=0, filename='') as file:
        file.write(data)
    (FX / (name + '.fx')).write_bytes(out.getvalue())


def emblem(name, count, motif):
    n = 1024
    image = Image.new('L', (n, n))
    ink = ImageDraw.Draw(image)
    def pt(angle, radius, tangent=0):
        return (round(512 + cos(angle)*radius - sin(angle)*tangent),
                round(512 + sin(angle)*radius + cos(angle)*tangent))
    for j in range(count):
        a = j*2*pi/count - pi/2
        def line(*pts, width=7, light=255):
            ink.line([pt(a,*p) for p in pts], light, width, joint="curve")
        def ring(r, gap, width, light, offset=0):
            ink.line([pt(a+(offset+t/80*(1-2*gap)+gap)*2*pi/count,r)
                      for t in range(81)], light, width, joint='curve')
        ring(399,.045,6,235)
        ring(417,.18,11,220,.5)
        ring(300,.11,4,184,.5)
        ring(331,.32,7,255)
        for k in range(1,10):
            u = a + k*2*pi/count/10
            ink.line([pt(u,360),pt(u,383 if k%5==0 else 369)],235,6 if k%5==0 else 4)
        for sign in (1,-1):
            d = sign * (6/count)**.5
            line((333,0),(396,d*37),(481,0),width=8)
            line((410,d*65),(455,d*46),(438,d*89),width=5,light=210)
            if motif == 'ice':
                line((104,0),(226,d*22),(307,0),width=9)
                for r in (168,221):
                    line((r,0),(r+59,d*83),(r+70,d*82),width=8)
                line((260,d*58),(292,d*91),(235,d*103),width=6)
            elif motif == 'rose':
                line((98,0),(235,d*91),(284,d*72),(345,0),width=10)
                line((142,0),(243,d*45),(305,0),width=5)
            elif motif == 'crystal':
                line((135,0),(261,d*65),(328,0),width=11)
                line((188,0),(252,d*23),(288,0),width=7)
                line((207,d*41),(237,d*98),(300,d*86),width=5)
            elif motif == 'echo':
                for r in range(187,317,41):
                    line((r,0),(r-28,d*64),(r-26,d*99),width=7)
            else:
                line((138,0),(229,d*24),(198,d*63),(289,d*46),(325,0),width=11)
        ink.polygon([pt(a,363),pt(a,399,15),pt(a,452),pt(a,399,-15)],255)
    # Leave the central opening transparent so it never obscures the actor.
    alpha = Image.blend(image, image.filter(ImageFilter.GaussianBlur(14)), .22)
    result = Image.new('RGBA', image.size, 'white')
    result.putalpha(alpha)
    result.resize((256,256),Image.Resampling.LANCZOS).save(MAT / (name+'.png'))


def mask(name, w, h, shader):
    tex = Image.new("RGBA",(w,h),'white')
    alpha = Image.new("L",tex.size)
    alpha.putdata([max(0, min(255, round(shader((x+.5)/w,(y+.5)/h)*255)))
                   for y in range(h) for x in range(w)])
    tex.putalpha(alpha)
    tex.save(MAT / (name+'.png'))


def silk(u, v):
    d = abs(v-.5) / max(.003, sin(pi*u)**.58 * .42)
    return (.97*exp(-d*d*55) + .32*exp(-d*d*4) + .48*exp(-((d-.46)*14)**2)) * u**.64


def spark(u,v):
    x,y = (u-.5)*2,(v-.5)*2
    return .5*exp(-9*(x*x+y*y)) + exp(-550*x*x-5*y*y) + exp(-450*y*y-10*x*x)


def shard(u,v):
    x,y = (u-.5)*2, (v-.5)*2
    d = abs(x)*1.7 + abs(y)
    return exp(-6*d*d)*.32 + ((.98 if x<0 else .43) if d<.77 else .0) + .38*exp(-800*(d-.88)**2)


if __name__ == "__main__":
    mask('silk',128,32,silk)
    mask('spark',64,64,spark)
    mask('shard',64,64,shard)
    for key, sides, design in [('divine',6,'ice'),('frost',5,'tooth'),('royal',8,'crystal'),
                               ('wyrm',3,'tooth'),('bell',4,'echo'),('rose',7,'rose'),
                               ('prism',5,'crystal'),('armory',4,'crystal'),('bow',6,'echo')]:
        emblem(key, sides, design)
        save(key, program(key, 6 if key == 'divine' else 4, 14),
             cast=program(key, 3, 9), impact=program(key, 2, 7))
    print("9 Photon FX libraries, 27 tracks, 12 materials")
