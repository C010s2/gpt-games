"""Ornament placement on our own 16px sprites. Index 2 is raised metal,
index 3 adds a self-lit crystal. Models with no list stay at vanilla depth.
"""
from pathlib import Path
from PIL import Image

ITEMS = Path(__file__).resolve().parents[1]/'src/main/resources/assets/ice_world/textures/item'

# Socket or decorated edge, then light pigments within that region.
ACCENTS = {
    'millennial_ice_sword': ((2,5,10,12),'C8FFFF BCFFFF FFFFFF 7BE6DC'),
    'dawn_saber': ((2,7,8,12),'F3544C FFFFF0'),
    'ember_rapier': ((1,8,7,14),'FFBC36'),
    'eclipse_dagger': ((4,7,9,11),'7BE6DC'),
    'flare_lance': ((7,3,12,8),'FFF8AA FFBC36'),
    'aurora_glaive': ((7,3,12,9),'A0FFF2'),
    'moon_scythe': ((7,2,12,6),'E2F4FF ABBFD7'),
    'seismic_maul': ((5,2,11,9),'FFDF86'),
    'graviton_mace': ((6,2,11,8),'7BE6DC BCFDFC FCFAFF'),
    'rime_cleaver': ((8,2,13,6),'FFDF86'),
    'magma_axe': ((6,3,12,9),'FFBC36 FFF8AA'),
    'arc_wand': ((8,1,13,8),'7BE6DC FCFAFF'),
    'cloud_staff': ((7,1,14,8),'E2F4FF FFFFFF'),
    'winter_chime': ((7,2,12,9),'7BE6DC E2F4FF'),
    'corona_staff': ((8,2,13,7),'F3544C FFF2B1 FFFFF0'),
    'phoenix_rod': ((7,2,13,8),'FFF8AA FFBC36'),
    'solar_disc': ((0,0,15,15),'FFF8AA'),
}
BRASS = {'AF652C','EBAE48','FFDF86','E3A54F','FFE494','9B283E','F3544C'}
STEEL = {'507580','A0FFF2','6B41AC','FFBC36','FFF589','4AD8EC'}


def detail(name):
    bow = name.startswith('crystal_bow')
    if bow:
        box, lit = (0,0,15,15), 'EBFFFF F3FFFF'
    elif name in ACCENTS:
        box, lit = ACCENTS[name]
    else:
        return {}
    x0,y0,x1,y1=box
    out=[]
    with Image.open(ITEMS/(name+'.png')) as source:
        for y in range(y0,y1+1):
            for x in range(x0,x1+1):
                r,g,b,a=source.getpixel((x,y))
                if a==0:continue
                color=f'{r:02X}{g:02X}{b:02X}'
                if color in lit.split():
                    out.append((x,y,3))
                elif color in BRASS or (not bow and color in STEEL):
                    out.append((x,y,2))
    assert any(p[2]==3 for p in out),name
    return {'inlay':out}
