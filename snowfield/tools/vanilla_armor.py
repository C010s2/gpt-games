"""Snowfield equipment art. Run directly from any working directory."""
from pathlib import Path
from struct import pack
from zlib import compress, crc32

TEXTURES = Path(__file__).resolve().parents[1] / "src/main/resources/assets/ice_world/textures"

# Each ramp runs shadow to light. 0 is ink, 1-6 metal, 7-9 edging,
# A-C the set's inset stone and D-F the softer cloth, fur or plumes.
SWATCHES = {
    'crag': """
        0B1F29 244250 41616D 72929C 91B6BD D1EAE6 F8FFFF
        704022 B97131 F7AD4B 064651 0BBEA7 B1FFF7 904C22 D09358 FFE0A1""",
    'sunsteel': """
        4B2412 96410E C7770F F3A700 FFCE29 FFF487 FFFFF4
        312039 664152 C48152 781127 EF2E20 FF9958 760929 C62E2D FF7138""",
    'boreal': """
        0D2243 1C376A 326B9F 558EBA 7DC8EA DCFFFF FFFFFF
        146684 3AE5D7 E7FFFF 075367 25CCB1 AEFFF9 388B9D 9BEEE4 F4FFFF""",
    'ember': """
        430C20 771022 A72720 E13F12 FA5C22 FFA12D FFF0A5
        93200B F88700 FFE441 B12B14 FF7C04 FFFF87 620E24 DF331D FFA82E""",
    'lunar': """
        1F1033 36206A 543294 7753AB A883ED E2C6FF FCFAFF
        453776 8EA4CE CDE8FF 42206D 9453C5 FFFFFF 2B266C 5A4FB4 8E8CFF""",
}

# Large continuous plate faces read clearly at 1x. One glint per plane.
# These use the same material names and equipment slots as the wearable atlas.
PLATES = {
'crag': (
"""
..0..........0..
.0F0.000000.0F0.
.0ED05544440DE0.
..0D6544444320..
...05444444320..
...04499994420..
...04200002420..
...0420..02420..
...0220..02220..
....00....000...
""",
"""
..0000....0000..
.0FFE500005EEF0.
0655544444444420
0544444444444420
0442444CB4442420
.002444BB444200.
...0544444420...
...0444444420...
...0444444420...
...0244442220...
...0788888870...
....00000000....
"""),
'sunsteel': (
"""
..0....00....0..
..050.0660.050..
..054044440440..
..054444444420..
..064444444420..
..054427B24420..
..044422224420..
..042200002420..
..0420....0420..
..0420....0420..
...00......00...
""",
"""
..0000....0000..
.065540..054440.
0544444004444420
0544444444444420
0442444AB4442420
0222444774442220
.00454444444400.
...0544444420...
...0444444420...
...0444444220...
...0777887770...
...0244444220...
....00000000....
"""),
'boreal': (
"""
0..............0
050..000000..050
0540055544400450
.05465444444540.
..054444444420..
..07444BC44470..
..044422224420..
..054200002420..
..0420....0420..
..0420....0420..
...00......00...
""",
"""
.0000......0000.
065540....054440
0544440000444420
0544444444444420
0422444CC4442240
.002444BB444200.
...0544444420...
...0444444420...
...0444444420...
...0244444220...
...0777887770...
....00000000....
"""),
'ember': (
"""
..00...00...00..
.0590.0990.0950.
.05400544000420.
..054444444420..
..064444444420..
..054449944420..
..044478874420..
..042200002420..
..0420....0420..
..020......020..
...0........0...
""",
"""
..0000....0000..
.065540..054440.
0544444004444420
0544444444444420
0477244994427740
.00744488444700.
...0544444420...
...0544444420...
...0444444220...
...0244444220...
...0788998870...
....00000000....
"""),
'lunar': (
"""
..00........00..
.050........050.
.05400000000420.
.04455544444420.
..056444444420..
..05444BC44420..
..04444AA44420..
..042200002420..
..0420....0420..
..0220....0220..
...00......00...
""",
"""
...000....000...
..06540..05440..
.05444400444420.
0544444444444420
0422444CC4442220
.002444AA444200.
...0544444420...
...0444444420...
...0444444420...
...0244444220...
...0777887770...
....00000000....
""")
}
LEGS = """
.0000000000.
055444444420
054444444420
044477887720
044444444420
044420002420
05420..04420
05420..04420
04420..04420
04420..04420
04220..04220
02220..02220
.000....000.
"""
BOOTS = """
.00000..00000.
.05440..05440.
.04420..04420.
.04420..04420.
.04420..04420.
054420..044420
064420..044420
044220..024420
022220..022220
.0000....0000.
"""


def inventory(name):
    helmet, chest = PLATES[name]
    belt, cuff = {
        'crag':     ('8879988787', 'EED'),
        'sunsteel': ('444AA44442', '444'),
        'boreal':   ('778BB87777', '588'),
        'ember':    ('8789987878', '899'),
        'lunar':    ('778CC87777', '557')
    }[name]
    pants = LEGS.replace('044477887720', '0'+belt+'0')
    shoes = BOOTS.replace('.05440..05440.', '.0'+cuff+'0..0'+cuff+'0.')
    return helmet, chest, pants, shoes


def palette(name):
    return {key: bytes.fromhex(value) + b'\xff'
            for key, value in zip('0123456789ABCDEF', SWATCHES[name].split(), strict=True)}


def write_png(path, rows, inks, width, height):
    """Portable, unfiltered RGBA8 frames. No resampling or blended edges."""
    assert len(rows) == height and all(len(row) == width for row in rows), path

    def chunk(kind, data):
        return pack('>I', len(data)) + kind + data + pack('>I', crc32(kind + data))

    lookup = dict(inks)
    lookup['.'] = bytes(4)
    raw = b''.join(b'\0' + b''.join(lookup[p] for p in row) for row in rows)
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(b'\x89PNG\r\n\x1a\n' +
                     chunk(b'IHDR', pack('>IIBBBBB', width, height, 8, 6, 0, 0, 0)) +
                     chunk(b'IDAT', compress(raw, 9)) + chunk(b'IEND', b''))


def sprite(pattern):
    rows = pattern.strip().splitlines()
    width = len(rows[0])
    assert all(len(row) == width for row in rows), rows
    top = (17 - len(rows)) // 2
    return ['.'*16]*top + [row.center(16, '.') for row in rows] + ['.'*16]*(16-top-len(rows))


# RegaliaModel samples ten 48x20 material panels in a 256x64 atlas,
# including sub-pixel settings for gems. The hand-plotted highlights below
# line up with the box UV islands rather than crossing the whole atlas.
RAMPS = {
    # Base plate, mail, polished steel, trim, glint, bright edging,
    # fur, leather, glass, lining. Each value is a five-stop shade ramp.
    'crag':     '12345 01122 23456 77889 9CC66 7889F DDEEF 0177D AABBC 11233',
    'sunsteel': '12345 07788 23456 23345 59CC6 34556 34456 07788 AABBC AADDE',
    'boreal':   '12345 01223 23456 47889 59966 78896 7DEEF 11233 AABBC 12234',
    'ember':    '12345 01122 23456 37789 89CCC 78899 7899C 01122 AAB89 DDEEF',
    'lunar':    '12345 01122 23456 47789 89966 78899 78899 01122 AABBC 1DDEF',
}


def atlas(name, layer):
    rows = [['0']*256 for _ in range(64)]
    ramps = RAMPS[name].split()
    assert len(ramps) == 10 and all(len(r) == 5 for r in ramps)

    def patch(tile, x, y, *lines):
        assert all(len(line) == len(lines[0]) for line in lines)
        assert x + len(lines[0]) <= 48 and y + len(lines) <= 20
        for j, line in enumerate(lines):
            for i, shade in enumerate(line):
                rows[20*(tile//5)+y+j][48*(tile%5)+x+i] = ramps[tile][int(shade)]

    for tile in range(10):
        patch(tile, 0, 0, *(['2'*48]*20))

    # The small front plates, shoulder caps and greaves overlap portions
    # of the helmet UVs. Keep the changes in value broad in this panel.
    patch(0, 0, 0,
          '12333332111222222211',
          '12443221102333333211',
          '11332111101223332111',
          '12432101101123321101',
          '12321101210012211001',
          '11211002333321111111',
          '11100124443211012111',
          '12211123332110123211',
          '22221112232111233211',
          '12321101222233322101',
          '11211001123443221111',
          '00110001123321221110',
          '01111101122211111110',
          '01112101100100000100',
          '00001000000000000000')
    patch(0, 20, 9,
          '11112221112233332211',
          '11122321112343222211',
          '00112211011221211110',
          '00011110000111110000')
    # Back plate and boots.
    patch(0, 20, 5,
          '1234321',
          '1223221',
          '0122211',
          '0112110')

    # Deep mail in the gaps of the cuirass and below the pauldrons.
    patch(1, 0, 4,
          '2222222222222222',
          '1333213444322342',
          '1122111222211221',
          '0011000111100110',
          '1222112333211232',
          '0111001222100121',
          '0222102333211232',
          '1122111222211221',
          '0011000111100110',
          '0222102333211232',
          '1111111122211121',
          '0011000111100110',
          '0000000000000000',
          '0000000000000000')
    # Toe guards and breastplate ridges share the top left of the panel.
    patch(2, 0, 0,
          '2333222222',
          '2343221321',
          '1234322211',
          '1122111110',
          '0121000000',
          '0210111110',
          '0110123433',
          '0010012211')
    patch(2, 10, 6, '21012233211233321', '11001122110122210')

    # Bright ridges on the brow, belt clasps and cuffs.
    patch(3, 0, 0,
          '33212223211',
          '24333223221',
          '13321321111',
          '12211211011',
          '01101110001')
    patch(3, 0, 5,
          '22211134432122211122333221',
          '21111223432112211112232211',
          '11111112221111100001121110')
    patch(4, 0, 0, '4432', '4431', '3321', '2221')
    patch(5, 0, 0, '333223', '343322', '231111', '121012', '110111')

    # Short irregular tufts where the fur and feather panels wrap.
    patch(6, 0, 0,
          '343343223443232334',
          '242342223342133243',
          '132231123331022132',
          '121120122230112111',
          '110120110221022110',
          '010110010110001100',
          '133343443434433432',
          '132123432322313222',
          '111022120211202112')
    patch(7, 0, 5,
          '111112333233322211122211123331',
          '232222344233322223222222322332',
          '001101122111121111101111211111',
          '000000000000000000000000000000')
    # Facets and narrow reflected strips on crystals, plumes and sashes.
    patch(8, 0, 0,
          '43113312', '32112212', '21011101', '13211321',
          '12311221', '12311221', '12211211', '01201111',
          '01201111', '01101101', '01100101', '00100100')
    patch(9, 0, 0,
          '1321123312', '2432134322', '2332124322', '1231122212',
          '1231122112', '1231122112', '1221122112', '1221122112',
          '1221122112', '1211121112', '1211121112', '0110011001',
          '0110011001', '0100001001', '0100001001')

    if layer == 2:
        # Distinct knee guard, belt fastening and articulated thigh segments.
        patch(0, 0, 5,
              '12321343211123321', '12321332111123221', '11211221100112211',
              '01101111000111110', '11111222111122211', '00110000000000000')
        patch(1, 0, 4,
              '122113332112222112221', '233214332212332122321',
              '122113322112222112211', '011112211111211111211',
              '001001100000110000110', '122112322112222112211',
              '111111221111121111211', '011001110000111000110',
              '001000010000010000010')
        patch(2, 0, 0, '12333211', '13432211', '12321101', '01111001', '00000000')
    return rows


def generate():
    for name in PLATES:
        suit = inventory(name)
        inks = palette(name)
        for slot, design in zip(('helmet', 'chestplate', 'leggings', 'boots'), suit, strict=True):
            write_png(TEXTURES / 'item' / f'{name}_{slot}.png', sprite(design), inks, 16, 16)
        for layer in (1, 2):
            path = TEXTURES / 'models/armor' / f'{name}_layer_{layer}.png'
            write_png(path, atlas(name, layer), inks, 256, 64)


if __name__ == '__main__':
    generate()
