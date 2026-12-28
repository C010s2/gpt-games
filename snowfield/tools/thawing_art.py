"""Hand-drawn 16-pixel cuts, frost glazing, furnace faces and container art."""
from PIL import Image, ImageDraw

# 0 through 5 are the cut surface and its bevel, 6 and 7 the fat,
# 8 and 9 the exposed bone ends. Transparent margins are centred below.
CUT = {
"chop": """
.......00000
......0999980
.....09889880
....00000880
..006777600
.0755444760
075432343460
074323543320
063324432210
032443321110
01233321110
.011111000
..00000
""",
"steak": """
.....000000
...007776660
..07554443560
.074433223460
07433234423760
07532346761360
0642343763210
063327643220
034467432110
01333332110
.012221110
..0111000
...000
""",
"loin": """
.......0000
.....0055430
....054434410
...0543233210
..0442373210
.05433632110
05432332210
0433232110
013332110
.0122110
..01100
...00
""",
"haunch": """
......0000
....0055540
...054434340
..0543243320
..0432453210
..0344632110
.0763332110
0763322110
063221100
0121100
.0110
..00
""",
"drumstick": """
......00000
.....0755440
....075434340
....063245430
....034533210
...0643322110
...076322110
..006221000
.0980110
0998800
089980
.0880
..00
""",
"rib": """
.........00
......000990
.....0990980
....00980420
...0754434540
..075342344210
.0743423443210
0753323453210
064323443210
03324443210
0123332110
.01121100
..01100
...00
""",
"fillet": """
..........000
........005440
......00547430
....0054743640
..005474364320
.054743643210
054743643210
04743643210
0636432110
034321100
0121100
.0100
..0
"""
}

# Red meat, game, marbled cuts, white meat, lean meat and aquatic meat.
RAMPS = {
"raw": [
    "421b2b 752535 a6353d d4474a f96b65 ffa196",
    "351823 662139 9c2a40 bf3845 e05566 f38289",
    "47222a 83343b b84446 db5c57 f78176 ffafa0",
    "502632 a54551 df6a6b f78d7e ffaf93 ffd5b0",
    "492032 8a3448 c4485e e45e70 ff8f97 ffbfb7",
    "442938 944658 c86c74 e79187 f7bca2 ffe1c1"],
"cooked": [
    "321619 592220 893623 b9562c e28543 ffbc67",
    "2c1720 49211f 743327 9c472a d16a37 f49e45",
    "3d2025 713327 9a4628 c16634 e38d4e ffc46c",
    "421e20 833722 ab5628 d37a32 f6a74a ffda85",
    "3b1c25 68232c 9c3933 c34e38 e47b44 ffaa66",
    "51272b 8e4535 b7663e db9452 f7bb74 ffda92"],
"frozen": [
    "1f2947 434368 774972 9d577f c87d92 e3a5ae",
    "202540 41416a 67456e 8c4c75 ae6c89 d48da8",
    "222f54 444778 794c73 ab657e d88b91 fbb4ab",
    "282b51 494a76 865779 b07a94 d79ea9 f2c6c5",
    "2b2c50 4d4073 83568e a96c91 d68caf efb3c6",
    "242f54 525487 886b95 ae94b0 d2b6bb f1d2c4"]
}
TRIM = {"raw": "efad92 ffe1bb a57d74 fff3d9",
        "cooked": "803526 f9ae51 a67357 f7d8a3",
        "frozen": "79c8e7 d5fcff 637eb0 eafaff"}


def sprite(shape, stage, palette):
    ramp = (RAMPS[stage][palette] + " " + TRIM[stage]).split()
    rows = CUT[shape].strip().splitlines()
    left, top = (16 - max(map(len, rows))) // 2, (16 - len(rows)) // 2
    image = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            color = ramp[int(ch)]
            if stage == "frozen":
                # Faceted ice rim on the cool side with two slanted glints.
                if ch == "0":
                    color = "375c95" if y < 4 or x + y < 7 else "1e3255"
                elif ch == "1":
                    color = "5ba0cd" if x + y < 14 else "476caa"
                elif ch in "345" and x + y in (6, 7, 13):
                    color = "ebffff" if x + y == 6 else "86e2f2"
                elif ch == "2" and x + y > 13:
                    color = "85cedf"
            elif stage == "cooked" and ch in "34" and x - y in (-3, 1, 5):
                color = ramp[1 if y > 4 else 2]
            image.putpixel((left + x, top + y), (*bytes.fromhex(color), 255))
    return image


def pixel_grid(script, colors):
    lines = script.strip().splitlines()
    assert len(lines) == 16 and all(len(row) == 16 for row in lines)
    palette = [tuple(bytes.fromhex(color)) for color in colors.split()]
    image = Image.new("RGB", (16, 16))
    image.putdata([palette[int(k, 16)] for row in lines for k in row])
    return image


SIDE = """
4455444554444544
4333323323233332
4387777676777782
4371111111111162
4261343334433172
4471334432332172
3361322223323172
4361111111111161
4371323324332171
4361344432332171
4361323223231161
4261111111111161
4376666666766671
4311111111111111
3333223323332322
2111121112111111
"""
TOP = """
4554444544554443
5433333323333322
4338776666778232
4327111111116232
4336134344316232
4326144443316222
4337131122317232
5237141111317232
4336131111316232
4336141111316232
4327133433317232
4336133333316252
4337666666666232
4321111111111222
4333332333233332
3322233332332221
"""
FRONT = """
4554445544454453
4387677667767832
4371111111111622
4361333cc3331632
33713c3cc3c31732
436133cbb c331632
436133cbbc331632
43713c3cc3c31732
4361333cc3331632
4376666666666722
4321000000001232
43100d0000d00132
4310ded00ded0132
431deeeff eeed132
4333222222223332
2111111111111111
""".replace(" ", "")


def panel(path):
    # Layout and progress bounds follow AbstractFurnaceMenu. The extra two
    # sprites at u=176 are clipped by current fuel and recipe progress.
    panel = Image.new("RGBA", (256, 256))
    d = ImageDraw.Draw(panel)
    d.rounded_rectangle((0, 0, 175, 165), radius=3, fill="#1d2530")
    d.rounded_rectangle((1, 1, 174, 164), radius=2, fill="#747e8a")
    d.rounded_rectangle((1, 1, 172, 162), radius=2, fill="#f8ffff")
    d.rectangle((3, 3, 172, 162), fill="#c2cbd2")

    def slot(x, y, size=16):
        d.rectangle((x - 1, y - 1, x + size, y + size), fill="#f2ffff")
        d.line([(x - 1, y + size - 1), (x - 1, y - 1), (x + size - 1, y - 1)], fill="#35404b")
        d.rectangle((x, y, x + size - 1, y + size - 1), fill="#818d98")

    for y in (84, 102, 120, 142):
        for x in range(8, 161, 18):
            slot(x, y)
    slot(56, 17)
    slot(56, 53)
    slot(112, 31, 24)
    d.line((8, 72, 167, 72), fill="#9caab6")
    d.line((8, 73, 167, 73), fill="#e1ebee")
    # Snow crystal and steam indicate input and output without labels.
    for x, y in [(43, 25)]:
        for dx, dy in [(5, 0), (0, 5), (4, 4), (-4, 4)]:
            d.line((x - dx, y - dy, x + dx, y + dy), fill="#458cb7")
        d.rectangle((x - 1, y - 1, x + 1, y + 1), fill="#ffffff")
    for x in (143, 147, 151):
        d.line([(x, 47), (x + 1, 44), (x - 1, 41), (x, 38)], fill="#62748a")
    for x, y, fill in ((79, 34, "#87939f"), (176, 14, "#edffff")):
        d.polygon([(x, y + 5), (x + 14, y + 5), (x + 14, y), (x + 23, y + 8),
                   (x + 14, y + 15), (x + 14, y + 10), (x, y + 10)], fill=fill)
    for x, y, fill in ((56, 36, "#87939f"), (176, 0, "#df5a23")):
        d.polygon([(x + 2, y + 12), (x + 1, y + 6), (x + 4, y + 8), (x + 5, y + 5),
                   (x + 5, y), (x + 9, y + 4), (x + 9, y + 7), (x + 12, y + 4),
                   (x + 12, y + 10), (x + 10, y + 13), (x + 4, y + 13)], fill=fill)
    d.polygon([(180, 12), (182, 6), (185, 11), (186, 9), (186, 12), (183, 13)], fill="#fff2a3")
    path.parent.mkdir(parents=True, exist_ok=True)
    panel.save(path, optimize=True)


def furnace_art(art):
    stone = "16181e 262b33 434a54 5b6771 79818a 939ba5 854538 c77148 ecac72 93ffff 67e4ec 4c92b0 a5e1e8 "
    for name, grid in (("top", TOP), ("side", SIDE), ("front", FRONT), ("front_on", FRONT)):
        fire = "be4120 ff9521 fff196" if name.endswith("_on") else "302834 503639 71463d"
        pixel_grid(grid, stone + fire).save(art / f"textures/block/thawing_furnace_{name}.png", optimize=True)
    panel(art / "textures/gui/thawing_furnace.png")
