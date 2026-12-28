"""Original ore clusters and storage faces, 16 px. Reuse the workshop palettes."""
from random import Random
from PIL import Image
from vanilla_weapons import Icon, METALS, ROOT

METAL = {'crag': 'crag', 'sunsteel': 'sun', 'ember': 'ember', 'boreal': 'aura',
         'lunar': 'moon', 'star_ice': 'ice'}

# Different silhouettes for the raw metals. n/i/s/a are unrefined inclusions.
NUGGETS = {
    'crag': """
        .......554
        ....5554422
        ...64444442
        ..5444444221
        .54224422112
        .42111115442
        5411444544421
        422544444421
        21i44444221
        .112222221
        ...111111
    """,
    'sunsteel': """
        .......554
        ..44..6532
        .564425432
        .4332143321
        .321i2221543
        442is1556432
        531i25434321
        42i35432221
        .1254321i1
        ..2322111
        ...111
    """,
    'ember': """
        ........54
        ...54..543
        ..54321532
        ..43214321i
        .i3214321is1
        .i214321i432
        5432321i4321
        33221154321
        .111244321
        ..i122211
        ....111
    """,
}

# Each pocket has a bright north-west lip, a core and a fractured shaded edge.
# The crystals use longer striations than the metal-bearing deposits.
POCKETS = {
    'crag': [(1, 1, '.53 642 32'), (7, 2, '43 2'), (12, 0, '5 32'),
             (10, 5, '.54 543 321'), (4, 6, '54 32'), (1, 10, '54 3'),
             (6, 10, '.54 642 322'), (12, 12, '43 .32'), (3, 14, '42')],
    'sunsteel': [(2, 2, '54 32'), (7, 1, '54 642 .2'), (12, 3, '5 42'),
                 (0, 7, '.53 42'), (5, 6, '.54 653 43'), (10, 8, '53 42 2'),
                 (3, 12, '54 432'), (13, 12, '53 42'), (8, 14, '42')],
    'boreal': [(0, 3, '5 42'), (5, 1, '..5 .53 42'), (11, 2, '.5 53 42'),
               (2, 6, '.53 53 2'), (7, 7, '6 42'), (12, 8, '.54 43 2'),
               (1, 12, '54 3'), (6, 11, '..6 .53 43 2'), (11, 14, '42')],
    'lunar': [(1, 1, '.5 63 43 2'), (8, 1, '.5 43'), (13, 2, '5 4 2'),
              (6, 5, '.6 53 43 2'), (11, 8, '.5 43 2'), (2, 9, '5 43'),
              (4, 13, '.5 43'), (9, 12, '.6 53 2'), (14, 14, '4')],
    'ember': [(2, 1, '6 54 .32'), (8, 0, '53 .4'), (11, 3, '54 .42'),
              (4, 6, '5 53 .42'), (8, 6, '54 .32 ..3'), (1, 9, '43 .2'),
              (12, 10, '5 43 .3'), (5, 12, '53 .43 ..2'), (10, 14, '52')],
    'star_ice': [(3, 1, '.5 564 .3'), (9, 2, '54 3'), (13, 1, '4'),
                 (0, 7, '54 3'), (7, 5, '.6 653 .2'), (12, 8, '.5 564 .3'),
                 (4, 9, '53 .2'), (1, 12, '.5 653 .3'), (8, 12, '64 3')],
}


def write(name, pixel):
    image = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            image.putpixel((x, y), (*bytes.fromhex(pixel(x, y)), 255))
    image.save(ROOT / 'textures/block' / (name + '.png'))


def ore(name, colors, deep):
    # Broad stone flecks vs compressed, horizontally layered deep rock.
    rng = Random('snowfield-rock-' + name)
    rock = ('313239 3c3c42 45454c 505057 595962 63636a' if deep else
            '57595b 696a6c 747678 7d7f80 87898a 929495').split()
    base = {}
    for y in range(16):
        for x in range(16):
            if deep:
                row = (y + (1 if 4 <= x <= 9 else 0)) % 16
                grade = (1, 4, 3, 2, 3, 1, 4, 3, 2, 1, 4, 3, 1, 4, 3, 2)[row]
                if x and rng.random() < .5:
                    grade = base[x - 1, y]
            else:
                grade = rng.choice((2, 2, 3, 3, 3, 4))
                if x and rng.random() < .4:
                    grade = base[x - 1, y]
                elif y and rng.random() < .4:
                    grade = base[x, y - 1]
            base[x, y] = max(1, min(5, grade + rng.choice((-1, 0, 0, 0, 0, 1))))
    # Keep the lit rim, body and deep breaks on separate levels.
    rock[0] = '191C26' if deep else '3B3E42'
    rock[1] = '272934' if deep else '555659'
    veins = {}
    for left, top, pocket in POCKETS[name]:
        for y, row in enumerate(pocket.split(), top):
            for x, mark in enumerate(row, left):
                if mark != '.':
                    veins[x, y] = colors[(0, 1, 2, 3, 3, 5, 6)[int(mark)]]
                    base[x, (y + 1) % 16] = rng.choice((0, 1))
                    base[(x + 1) % 16, y] = 1
    prefix = 'deepslate_' if deep else ''
    write(prefix + name + '_ore', lambda x, y: veins.get((x, y), rock[base[x, y]]))


def raw_block(name, colors):
    # Stratified, interlocking nodules continue through adjacent faces.
    rng = Random('geode-' + name)
    sites = [(4 * x + rng.randrange(3), 4 * y + rng.randrange(3), rng.choice((0, 0, 1)))
             for y in range(4) for x in range(4)]

    def closest(x, y):
        def distance(site):
            dx = (x - site[0] + 8) % 16 - 8
            dy = (y - site[1] + 8) % 16 - 8
            return dx * dx + 1.3 * dy * dy
        return min(sites, key=distance)

    def sample(x, y):
        center = closest(x, y)
        lit = (closest(x - 1, y) != center) + (closest(x, y - 1) != center)
        shade = closest(x + 1, y) != center or closest(x, y + 1) != center
        if shade:
            return colors[rng.choice((1, 1, 2)) if lit == 0 else 2]
        return colors[min(6, 3 + center[2] + lit)]
    write('raw_' + name + '_block', sample)


def solid(name, colors):
    def face(x, y):
        edge = min(x, y, 15 - x, 15 - y)
        band = (x + y) % 16
        if edge == 0:
            return colors[1 if name == 'ember' else 2]
        if edge == 1:
            return colors[(6 if band < 6 else 5) if min(x, y) == 1 else 3]
        if name in NUGGETS:
            # Brushed steel, glossy gold, and dark forge scale.
            if name == 'crag':
                mark = 3 if y in (5, 11) and x in (2, 3, 4, 10, 11, 12) else 4
                if x + y < 9:
                    mark = 5
            elif name == 'sunsteel':
                mark = 5 if band in (6, 7, 9, 10, 11, 12) else 4
            else:
                mark = 4 if band in (6, 8, 9) else 3
                if min(x, 15 - x) + min(y, 15 - y) < 6:
                    mark = 5
            if x + y > 22:
                mark -= 1
        else:
            # Cut crystals with reflections across opposing facets.
            dx, dy = min(x, 15 - x), min(y, 15 - y)
            if name == 'boreal':
                mark = (5 if x + y < 15 else 3) if dx == dy or edge == 2 else 4
                if edge > 4:
                    mark = 3 if x + y < 14 else 5
            elif name == 'lunar':
                mark = 3 if dx > dy else 4
                if dx + dy in (9, 10):
                    mark = 5 if x + y < 15 else 2
                elif dx + dy > 10:
                    mark = 4 if x < 8 else 3
            else:
                mark = 4 if band in (3, 4, 6, 7, 8) else 3
                if dx == 7 or dy == 7 or (dx == dy and dx >= 4):
                    mark = 5 if dx + dy < 13 else 6
        return colors[mark]
    write(name + '_block', face)


def sprites():
    (ROOT / 'textures/block').mkdir(parents=True, exist_ok=True)
    (ROOT / 'textures/item').mkdir(parents=True, exist_ok=True)
    for name, key in METAL.items():
        palette = METALS[key].split()
        if name != 'star_ice':
            ore(name, palette, False)
        ore(name, palette, True)
        solid(name, palette)
        if name in NUGGETS:
            item = Icon(key)
            item.patch(2, 2, NUGGETS[name])
            item.save('raw_' + name)
            raw_block(name, palette)


if __name__ == '__main__':
    sprites()
