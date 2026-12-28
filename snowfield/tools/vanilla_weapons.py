"""Original 16px arms and metals. Each mark below is one texel.
Draw the grip first, then the head, then a 1px outline in that metal's shadow.
Run directly or through item_art.py. No external textures are sampled.
"""
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/ice_world'
TEX = ROOT / 'textures/item'

# Pigments are categorical. In a silhouette only the base, a solid shadow
# and the cutting edge are visible. The two brightest values are specular.
METALS = {
    'ice':   '092640 175077 1687B0 4AD8EC 4AD8EC BCFFFF FFFFFF',
    'crag':  '14232C 2F4B55 507580 90B3BB 90B3BB E1F7F3 FFFFFF',
    'sun':   '562715 985014 DF8020 FFCA25 FFCA25 FFF589 FFFFF0',
    'aura':  '062E34 075C63 099C8F 39E3C4 39E3C4 A0FFF2 FFFFFF',
    'ember': '400F1D 841D25 BD301D FA6021 FA6021 FFBC36 FFF8AA',
    'moon':  '211237 422375 6B41AC A87AE9 A87AE9 E0C1FF FCFAFF',
}
INLAY = {
    # Grips, bindings, bronze and gold.
    'k':'251A10', 'd':'4A2D14', 'r':'855825', 'b':'AF793A', 'o':'d39960',
    'g':'af652c', 'y':'ebae48', 'h':'ffdf86', 'w':'fff2b1',
    # Cobalt, steel, cold silver, ice, ruby.
    'n':'242843', 'i':'444368', 's':'777ca0', 'a':'abbfd7', 'f':'e2f4ff',
    'p':'236490', 't':'2da7be', 'c':'7be6dc', 'j':'9b283e', 'v':'f3544c',
}


class Icon:
    def __init__(self, metal):
        self.palette = {**INLAY, **dict(zip('0123456', METALS[metal].split()))}
        self.grid = {}

    def put(self, x, y, mark):
        assert mark in self.palette and 0 <= x < 16 and 0 <= y < 16, (x,y,mark)
        self.grid[x,y] = mark

    def patch(self, left, top, mask):
        for y,row in enumerate(mask.strip().split()):
            for x,m in enumerate(row):
                if m != '.':
                    self.put(left+x, top+y, m)

    def grip(self, metal=False, end=10):
        # Leather over a narrow haft. The edge switches material near the blade.
        fore, edge = ('sis','ni') if metal else ('rbr','dd')
        for x in range(1,end+1):
            self.put(x,15-x,fore[(x+1)%3])
            self.put(x+1,15-x,edge[x%2])
        self.patch(1,13, '.b. rd.')

    def save(self, key):
        grid = dict(self.grid)
        for (x,y),m in self.grid.items():
            for xx,yy in [(x+1,y),(x-1,y),(x,y-1),(x,y+1)]:
                if 0 <= xx < 16 and 0 <= yy < 16:
                    grid.setdefault((xx,yy),'k' if m in 'drbo' else '0')
        img = Image.new('RGBA',(16,16))
        for pos,mark in grid.items():
            img.putpixel(pos, (*bytes.fromhex(self.palette[mark]),255))
        img.save(TEX/(key+'.png'))


def materials():
    # The top trapezoid and two walls meet on one long, flat ridge.
    for key, metal in [('crag_ingot','crag'),('sunsteel_ingot','sun'),('ember_ingot','ember')]:
        pic=Icon(metal)
        pic.patch(1,3,"""
            ........5555
            ......5544442
            ....564444442
            ..554444442221
            56444444222221
            55444422222221
            245522222221
            2444222221
            ..221111
            ....11
        """)
        pic.save(key)
    pic=Icon('aura')
    pic.patch(2,2,"""
        ...555555
        ..64444442
        .5425555222
        542654444212
        542544444212
        442544444212
        442444444212
        422444444212
        222244442211
        .2222222111
        ..22111111
        ...111111
    """)
    pic.save('boreal_gem')
    pic=Icon('moon')
    pic.patch(3,1,"""
        ......54
        .....6542
        ....54442
        ...544442
        ..5414442
        .54142442
        .54142442
        .4414242
        54414242
        5441222
        441222
        44222
        422
        2
    """)
    pic.save('lunar_prism')


def blades():
    # Frost runs down the central fuller to the bronze crosspiece.
    p=Icon('ice')
    p.grip(end=6)
    p.patch(5,1,"""
        .........5
        ........64
        .......642
        ......5422
        .....5422
        ....6422
        ...6422
        ..5422
        .5422
        .32
    """)
    # An asymmetric crown of ice around a warm bronze grip.
    p.patch(2,5,"""
        ...5
        5..4
        42.42
        .4h4
        .2y5c
        ..gc2y..5
        ....gy442
        ......2
    """)
    p.patch(1,13,'.y cg')
    p.save('millennial_ice_sword')

    # Convex edge, narrow point and a swept brass guard.
    p=Icon('sun')
    p.grip(end=6)
    p.patch(5,1,"""
        .........5
        ........54
        .......642
        ......6542
        ....65542
        ..655432
        .554332
        654321
        .432
    """)
    p.patch(2,7,"""
        .5
        641
        .54
        ..v2
        ..j44.5
        ...235
    """)
    p.patch(1,13,'.3 52')
    p.save('dawn_saber')

    p=Icon('ember')
    p.grip(metal=True,end=5)
    p.patch(5,1,"""
        .........6
        ........52
        .......53
        ......53
        .....63
        ....53
        ...52
        ..52
        .53
        42
    """)
    p.patch(1,8,"""
        ..5
        .42.4
        ..54
        ..31y4
        .s..25
        4d..3
        .233
    """)
    p.save('ember_rapier')

    p=Icon('moon')
    p.grip(metal=True,end=6)
    p.patch(5,2,"""
        ........5
        ......652
        ....64521
        ...53221
        ...4211
        ..44221
        .5c321
        .4321
        .1
    """)
    p.patch(2,7,"""
        .5
        .43
        .252
        ..3c1
        ...p53
        ....24
        .....5
    """)
    p.patch(1,13,'.3 51')
    p.save('eclipse_dagger')


def poles():
    p=Icon('aura')
    p.grip(end=11)
    p.patch(6,1,"""
        ........6
        .......54
        ..4...552
        ..34.5432
        ..245432
        ..25442
        .hy32.4
        .g14534
        ....42
        ....3
    """)
    p.patch(1,13,'.2 4d')
    p.save('aurora_glaive')

    p=Icon('ember')
    p.grip(end=11)
    p.patch(7,1,"""
        ......54
        .....542
        ....653
        ..56532
        ..4332
        53422
        .52.3
        ..2
    """)
    p.patch(4,7,"""
        .43.hy
        .23.y1
        3..o.32
        ..rd..2
        .....3
    """)
    p.patch(1,13,'.4 32')
    p.save('flare_lance')

    p=Icon('moon')
    p.grip(metal=True,end=11)
    p.patch(1,1,"""
        .....54432
        ...65443322
        ..6542213a52
        .5421...2f321
        .42......1242
        53.........12
        4...........3
    """)
    p.patch(1,13,'.3 51')
    p.save('moon_scythe')


def heavy():
    # Faces follow the haft. Iron-bound ends have independent light and shadow.
    p=Icon('crag')
    p.grip()
    p.patch(3,1,"""
        ...554
        ..65343
        .6542332
        5532334g2
        34232hy332
        .2223g23232
        ..1133232321
        ....13232321
        .....122321
        ......1121
        .......11
    """)
    p.patch(1,13,'.o bd')
    p.save('seismic_maul')

    p=Icon('moon')
    p.grip(metal=True,end=10)
    p.patch(3,1,"""
        ...a....4
        ..654..53
        .643245421
        .4325t3142
        5324c632341
        .3223t214541
        ..122124321
        ..41.13221
        ......221
        .......1
    """)
    p.patch(1,13,'.3 41')
    p.save('graviton_mace')

    p=Icon('crag')
    p.grip(end=12)
    p.patch(2,1,"""
        .....554
        ...655443
        ..6543332hy
        .65433321yg2
        55444422g122
        544444.11.1
        544422.2
        .442
        .22
    """)
    p.patch(1,13,'.g bd')
    p.save('rime_cleaver')

    p=Icon('ember')
    p.grip(end=12)
    face = ['...543', '..65432', '.654322', '.5432212', '54332..1', '431', '3']
    for y,row in enumerate(face,1):
        for x,c in enumerate(row,2):
            if c!='.':
                p.put(x,y,c)
                p.put(15-y,15-x,str(max(1,int(c)-1)))
    p.patch(7,3,'...y .hy1 y512 .g12')
    p.patch(1,13,'.2 31')
    p.save('magma_axe')


def staves():
    p=Icon('aura')
    p.grip(metal=True)
    p.patch(5,1,"""
        .....56f
        ....6f544
        ..56f4.25
        .5f64.243
        .4531243
        64232
        .32hy
        .1.g34
        .....3
    """)
    p.patch(1,13,'.4 32')
    p.save('cloud_staff')

    p=Icon('sun')
    p.grip()
    p.patch(6,1,"""
        ..5....6
        ..3...54
        544.65.3
        .4.6wv.54
        ..46vj..3
        ..33.254
        .hi343
        .32.12
        ....2
    """)
    p.patch(1,13,'.3 51')
    p.save('corona_staff')

    p=Icon('ember')
    p.grip()
    p.patch(5,1,"""
        ...5...4
        ...43..53
        .5.34.542
        .43325531
        ..4356431
        ..343542.4
        .y3212433
        .3...122
        ......3
    """)
    p.patch(1,13,'.4 31')
    p.save('phoenix_rod')

    p=Icon('moon')
    p.grip(metal=True)
    p.patch(6,1,"""
        ..5...c
        .54..6c
        .43.6c..5
        .32.4..54
        .1.c6.532
        ..32.421
        .a4321
        .2.3
    """)
    p.patch(1,13,'.5 31')
    p.save('arc_wand')

    p=Icon('moon')
    p.grip(metal=True)
    p.patch(5,1,"""
        .....aa
        ...45i.f
        ..a65443
        .65432231
        .541..221
        643.ac.2
        43..t2.5
        .2....4
        ..1223
    """)
    p.patch(1,13,'.5 21')
    p.save('winter_chime')

    p=Icon('ember')
    p.patch(1,1,"""
        .....5454
        ...56543332
        ..5543222341
        .5432....2541
        .542......431
        543........342
        432........352
        231........342
        132........432
        .143......342
        .1432....3421
        ..5322224311
        ...23454221
        .....1221
    """)
    for x,y,d in [(8,1,1),(14,8,1),(7,14,-1),(1,7,-1)]:
        p.put(x,y,'6')
        p.put(x+d,y,'5')
    p.save('solar_disc')


def generate():
    TEX.mkdir(parents=True,exist_ok=True)
    materials()
    blades()
    poles()
    heavy()
    staves()


if __name__ == '__main__':
    generate()
