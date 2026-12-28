"""Build the 16 px block atlas sprites, models and survival data for Snowfield.

Run with Python 3.10+. Only the standard library is needed.
"""
from math import sin
from pathlib import Path
from random import Random
import zlib
import struct
import json

TOOLS = Path(__file__).resolve().parent
ROOT = TOOLS.parent / "src/main/resources"
ASSETS = ROOT / "assets/ice_world"
DATA = ROOT / "data/ice_world"
BLOCK = "ice_world:block/"
NAMES = {
    "windpack": ("风积雪", "Windpacked Snow"),
    "permafrost": ("冻土", "Permafrost"),
    "froststone": ("霜岩", "Froststone"),
    "frost_bricks": ("霜岩砖", "Froststone Bricks"),
    "cracked_frost_bricks": ("裂纹霜岩砖", "Cracked Froststone Bricks"),
    "inscribed_frost_bricks": ("铭文霜岩砖", "Inscribed Froststone Bricks"),
    "rune_pillar": ("卢恩石柱", "Runestone Pillar"),
    "night_marble": ("夜纹大理石", "Night Marble"),
    "night_bricks": ("夜纹石砖", "Night Marble Bricks"),
    "star_tile": ("星芒地砖", "Starburst Tile"),
    "glacier_ice": ("冰川蓝冰", "Glacier Ice"),
    "twilight_ice": ("暮光冰", "Twilight Ice"),
    "star_ice_ore": ("星辉冰矿", "Starlight Ore"),
    "star_ice": ("星辉冰晶", "Starlight Crystal"),
    "dawn_lantern": ("破晓灯", "Dawn Lantern"),
    "aurora_glass": ("极光玻璃", "Aurora Glass"),
    "rime_log": ("雾凇松原木", "Rime Pine Log"),
    "rime_planks": ("雾凇松木板", "Rime Pine Planks"),
    "rime_leaves": ("雾凇松树叶", "Rime Pine Leaves"),
    "rime_sapling": ("雾凇松树苗", "Rime Pine Sapling"),
    "aurora_bloom": ("极光花", "Aurora Bloom"),
    "hoarfrost_fern": ("白霜蕨", "Hoarfrost Fern"),
}
BIOMES = {"snowfield": ("雪原", "Snowfield"), "rime_grove": ("雾凇松林", "Rime Grove"),
          "prism_valley": ("棱晶谷", "Prism Valley")}


def write(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def png(name, frames, folder="block"):
    def chunk(tag, b):
        return struct.pack(">I", len(b)) + tag + b + struct.pack(">I", zlib.crc32(tag + b))
    path = ASSETS / "textures" / folder / (name + ".png")
    path.parent.mkdir(parents=True, exist_ok=True)
    header = struct.pack(">IIBBBBB", 16, 16 * len(frames), 8, 6, 0, 0, 0)
    stream = b"".join(b"\0" + b"".join(row) for frame in frames for row in frame)
    path.write_bytes(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header)
                     + chunk(b"IDAT", zlib.compress(stream, 9)) + chunk(b"IEND", b""))
    if len(frames) > 1:
        write(Path(str(path) + ".mcmeta"), dict(animation=dict(frametime=6, interpolate=True)))


def palette(colors):
    return [bytes.fromhex(c + "ff") for c in colors.split()]


frost = palette("405773 5e7791 7792a7 8cabbc a3c1ce bad6e1 daf0f5 eaf8ff")
dark = palette("131a32 1c2642 283452 364466 475875 566e8a 68869f 8bafc0")
pine = palette("172c3b 2a515d 36797d 58a3a1 7cc8b9 a5dcce caefe4 e8fffa")
spark = palette("1d3977 3667a9 3a9fcb 45d1de 62eedf 90ffed cafff6 f3ffff")
sun = palette("542e35 8e543e c48552 f2ad63 f9ce7f fce2a0 fff3be ffffec")
wood = palette("29263c 3a3549 4d465d 695c70 827485 968999 aea4ae bdb2b9")
clear = b"\0\0\0\0"


def grid(fn):
    return [[fn(x, y) for x in range(16)] for y in range(16)]


def sprite(name, colors, rows):
    image = grid(lambda x, y: clear)
    for y, row in enumerate(rows):
        for x, c in enumerate(row):
            if c != ".":
                image[y][x] = colors[int(c)]
    png(name, [image])


def generate():
    rng = Random(9042)
    pick = rng.choice
    for name, colors in (
            ("windpack", palette("a2c0df b5d1e7 c4dff1 d0e9f9 dbf1ff e8f7ff f4fbff ffffff")),
            ("froststone", frost), ("permafrost", palette("363344 474252 575363 655e68 786f73 8e8890 a5aab5 c3d1d7")),
            ("night_marble", dark)):
        base = grid(lambda x, y: pick([2, 3, 3, 3, 4]) if x % 2 == 0 and y % 2 == 0 else None)
        def rock(x, y):
            v = base[y // 2 * 2][x // 2 * 2] + pick([-1, 0, 0, 0, 1])
            if name == "windpack":
                v = pick([4, 5, 5, 5, 6]) if (y + round(sin(x * 0.39) * 1.8)) % 8 else pick([2, 3, 4])
            if name == "night_marble":
                v -= 1
                if (x + y - round(1.5 * sin(y * 0.785))) % 13 == 0:
                    v += pick([1, 2, 3])
            return colors[min(7, max(0, v))]
        frame = grid(rock)
        if name in ("permafrost", "froststone"):
            for _ in range(11):
                x, y = rng.randrange(15), rng.randrange(15)
                frame[y][x] = colors[1]
                frame[y][x+1] = colors[2]
                frame[y+1][x] = colors[pick([4, 5, 6])]
        png(name, [frame])
        if name == "froststone":
            for x, y, size in ((3, 4, 2), (11, 2, 1), (9, 8, 2), (13, 12, 1), (3, 12, 2)):
                for i in range(-size, size+1):
                    for j in range(-size, size+1):
                        if abs(i) + abs(j) <= size:
                            frame[y+j+1][x+i] = dark[1]
                            frame[y+j][x+i] = spark[max(0, min(7, 4 - i - j * 2))]
                frame[y][x] = spark[7]
            png("star_ice_ore", [frame])

    for name, colors in (("frost_bricks", frost), ("night_bricks", dark), ("rime_planks", wood)):
        def brick(x, y):
            plank = name == "rime_planks"
            dx = (x + (y // 4) % 2 * 5) % (16 if plank else 8)
            dy = y % 4
            v = pick([3, 4, 4, 5]) + (1 if plank else 0)
            if dy == 0 or dx == 0:
                v = pick([1, 1, 1, 2]) if not plank else 2
            elif dy == 1 or dx == 1:
                v = pick([5, 5, 6])
            elif dy == 3:
                v = pick([3, 3, 4])
            return colors[v]
        frame = grid(brick)
        png(name, [frame])
        if name == "frost_bricks":
            for x, y in ((3, 0), (3, 1), (4, 2), (4, 3), (6, 4), (8, 5), (9, 6), (9, 7),
                         (10, 8), (10, 9), (9, 10), (9, 11), (14, 13), (13, 14), (13, 15)):
                frame[y][x] = frost[0]
                frame[y][x-1] = frost[5]
            png("cracked_frost_bricks", [frame])

    for name, colors in (("rime_log", wood), ("rune_pillar", frost)):
        def pillar(x, y):
            if name == "rime_log":
                layer = (x + (1 if y > 10 and x < 8 else 0)) % 7
                return colors[(0, 2, 3, 2, 1, 3, 2)[layer] + pick([0, 0, 0, 1])]
            v = (2, 5, 6, 3, 4, 5, 2, 5)[min(x, 15-x)]
            if min(y, 15-y) < 3:
                v = (1, 6, 3)[min(y, 15-y)]
            return colors[v + pick([0, 0, 0, 1])]
        def end(x, y):
            edge = min(x, y, 15-x, 15-y)
            if name == "rime_log":
                return colors[(1, 2, 6, 5, 4, 5, 6, 3)[edge] + pick([0, 0, 0, 1])]
            return colors[(1, 5, 6, 3, 4, 5, 4, 3)[edge]]
        png(name, [grid(pillar)])
        png(name+"_top", [grid(end)])

    for name, colors in (("glacier_ice", palette("4e82ba 649cd0 72b2df 91cfee abdef5 c8eeff e0f7ff ffffff")),
                         ("twilight_ice", palette("272c68 373e89 5057b0 6971ce 798fe6 96b7ff b4caff ffffff"))):
        def faceted(x, y):
            stripe = (x - y + round(2 * sin(0.39 * y))) % 16
            v = (6, 3, 3, 3, 4, 4, 3, 3, 2, 2, 1, 4, 5, 4, 4, 4)[stripe]
            if (x+y*2) % 16 < 5:
                v -= 1
            if (x-y) % 16 in (5, 10):
                v += pick([0, 0, 1])
            return colors[v]
        png(name, [grid(faceted)])

    for name in ("star_tile", "inscribed_frost_bricks", "dawn_lantern", "aurora_glass", "star_ice"):
        def icon(x, y):
            u, v = min(x,15-x), min(y,15-y)
            e = min(u,v)
            d = abs(u-v)
            if name == "aurora_glass":
                if e == 0:
                    return spark[4 if d<6 else 2]
                if d == 0 and e <= 2:
                    return spark[6]
                if x+y in (8,11,21) and e > 2:
                    return spark[5] if (x+y == 8 or x % 3 == 0) else clear
                return clear
            if name == "dawn_lantern":
                if e == 0 or u+v < 5:
                    return dark[1+e]
                if e == 1 or u+v == 5:
                    return sun[2]
                if (v == 3 or u == 3) and u+v > 9:
                    return sun[3]
                return sun[min(7, 2 + (u+v)//3 + pick([0, 1]))]
            if name == "star_ice":
                if u+v < 6:
                    return spark[pick([0,1,2]) + e]
                if e == 0:
                    return spark[1]
                return spark[min(7, 2 + e // 2 + (d == 0) + (u+v == 6) + (x+y < 15))]
            color = dark if name == "star_tile" else frost
            if e <= 1:
                return color[1 if not e else 5]
            if name == "star_tile":
                if (d == 0 and e > 3) or (u+v >= 11) or max(u,v) == 7:
                    return spark[4 if d > 2 else 6]
                if u+v == 8:
                    return sun[3]
                return color[pick([2, 3])]
            if v == 3 and u < 5 or u == 3 and v < 5:
                return dark[2]
            if u+v == 11 or u == 7 and v < 5:
                return spark[5]
            if u+v == 10 or u+v == 12 or u == 6 and v < 5:
                return dark[2]
            return color[pick([3, 4, 4, 5])]
        image = grid(icon)
        if name == "star_ice":
            frames = []
            for step in range(12):
                def beam(x, y):
                    if abs(x+y - step*3) <= 1:
                        return spark[7]
                    if abs(x+y - step*3) <= 3:
                        return spark[5]
                    return image[y][x]
                frames.append(grid(beam))
            png(name, frames)
        else:
            png(name, [image])

    def needles(x, y):
        stripe = (y + (x % 4 if x < 8 else (15-x) % 4)) % 5
        if stripe == 4 and rng.random() < 0.6:
            return clear
        return pine[(4, 3, 2, 1, 0)[stripe] + pick([0, 1, 1, 2])]
    png("rime_leaves", [grid(needles)])
    sprite("rime_sapling", pine, [
        "................", ".......6........", "......563.......", ".....55433......",
        "....53.31.3.....", "......4543......", "....4655333.....", "...643231.21....",
        "......474.......", ".....66643......", "...66544332.....", "..653.321..32...",
        ".52....10...21..", ".......10.......", ".......10.......", "......2110......"])
    sprite("aurora_bloom", palette("184269 307489 5bcfc5 9bfeee 9762c8 e692f0 ffcfff ffffff"), [
        "................", "................", ".......6........", "....5..76.6.....",
        "....6576755.....", ".....56765......", "....6543546.....", "......423.......",
        ".......1...3....", "....3..1..32....", "....23.1.321....", ".....22121......",
        "......112...3...", "...322.11.221...", "....2211211.....", "......111......."])
    sprite("hoarfrost_fern", pine, [
        "................", "................", "................", "................",
        "................", "................", ".......6........", "....7..5..6.....",
        ".....6.3..5.....", "...7.555.6...6..", "....6443.3..5...", ".7...35333.54...",
        "..655.344.43....", "....4543332.....", "......3222......", "......2121......"])


def item(name):
    return "ice_world:" + name


def tag(path, values):
    write(ROOT / "data/minecraft/tags" / (path + ".json"), dict(replace=False, values=list(map(item, values))))


def assets():
    for i, lang in enumerate(("zh_cn", "en_us")):
        names = {"block.ice_world." + key: value[i] for key, value in NAMES.items()}
        names.update({"biome.ice_world." + key: value[i] for key, value in BIOMES.items()})
        names["dimension.ice_world.snowfield"] = BIOMES["snowfield"][i]
        write(TOOLS / ("blocks_" + lang + ".json"), names)
    plants = ("rime_sapling", "aurora_bloom", "hoarfrost_fern")
    for name in NAMES:
        path = BLOCK + name
        model = dict(parent="minecraft:block/cube_all", textures=dict(all=path))
        variants = {"": dict(model=path)}
        held = dict(parent=path)
        if name in ("rime_log", "rune_pillar"):
            model = dict(parent="minecraft:block/cube_column", textures=dict(end=path+"_top", side=path))
            variants = {"axis=x": dict(model=path, x=90, y=90), "axis=y": dict(model=path),
                        "axis=z": dict(model=path, x=90)}
        if name in plants:
            model = dict(parent="minecraft:block/cross", textures=dict(cross=path), render_type="minecraft:cutout")
            held = dict(loader="ice_world:pixel_item", parent="minecraft:item/generated", textures=dict(layer0=path))
        if name in ("rime_leaves", "aurora_glass"):
            model["render_type"] = "minecraft:cutout"
        write(ASSETS/"blockstates"/(name+".json"), dict(variants=variants))
        write(ASSETS/"models/block"/(name+".json"), model)
        write(ASSETS/"models/item"/(name+".json"), held)

        silk = dict(condition="minecraft:match_tool", predicate=dict(
            enchantments=[dict(enchantment="minecraft:silk_touch", levels=dict(min=1))]))
        survives = dict(condition="minecraft:survives_explosion")
        entry = dict(type="minecraft:item", name=item(name))
        if name == "star_ice_ore":
            entry["conditions"] = [silk]
            drops = dict(type="minecraft:item", name=item("star_ice"), functions=[
                dict(function="minecraft:apply_bonus", enchantment="minecraft:fortune", formula="minecraft:ore_drops"),
                dict(function="minecraft:explosion_decay")])
            entry = dict(type="minecraft:alternatives", children=[entry, drops])
        elif name == "rime_leaves":
            shears = dict(condition="minecraft:match_tool", predicate=dict(items=["minecraft:shears"]))
            entry["conditions"] = [dict(condition="minecraft:any_of", terms=[silk, shears])]
            chance = dict(condition="minecraft:table_bonus", enchantment="minecraft:fortune",
                          chances=[0.055, 0.075, 0.09, 0.12])
            drops = dict(type="minecraft:item", name=item("rime_sapling"), conditions=[survives, chance])
            entry = dict(type="minecraft:alternatives", children=[entry, drops])
        else:
            entry["conditions"] = [survives]
        pools = [dict(rolls=1, entries=[entry])]
        if name == "rime_leaves":
            # Cones drop independently of the occasional full sapling.
            pools.append(dict(rolls=1, conditions=[
                dict(condition="minecraft:inverted", term=entry["children"][0]["conditions"][0]),
                survives, dict(condition="minecraft:table_bonus", enchantment="minecraft:fortune",
                               chances=[0.035, 0.05, 0.065, 0.085])],
                entries=[dict(type="minecraft:item", name=item("rime_seeds"))]))
        write(DATA/"loot_tables/blocks"/(name+".json"), dict(type="minecraft:block", pools=pools))

    tag("blocks/mineable/shovel", ["windpack", "permafrost"])
    tag("blocks/mineable/pickaxe", [name for name in NAMES if not name.startswith("rime_")
                                   and name not in ("windpack", "permafrost", *plants)] + ["thawing_furnace"])
    tag("blocks/needs_stone_tool", ["star_ice_ore"])
    tag("blocks/mineable/axe", ["rime_log", "rime_planks"])
    tag("blocks/mineable/hoe", ["rime_leaves"])
    tag("blocks/snow", ["windpack"])
    tag("blocks/leaves", ["rime_leaves"])
    tag("items/leaves", ["rime_leaves"])
    for family, block in (("logs_that_burn", "rime_log"), ("planks", "rime_planks"),
                          ("saplings", "rime_sapling")):
        for kind in ("blocks", "items"):
            tag(kind + "/" + family, [block])


def recipes():
    def recipe(name, body):
        write(DATA/"recipes"/(name+".json"), body)

    def shaped(name, n, pattern, **keys):
        recipe(name, dict(type="minecraft:crafting_shaped", category="building",
                          key={k: dict(item=v) for k, v in keys.items()}, pattern=pattern,
                          result=dict(count=n, item=item(name))))

    recipe("rime_planks", dict(type="minecraft:crafting_shapeless", category="building", group="planks",
                               ingredients=[dict(tag=item("rime_logs"))], result=dict(count=4, item=item("rime_planks"))))
    shaped("frost_bricks", 4, ["AA", "AA"], A=item("froststone"))
    shaped("night_bricks", 4, ["AA", "AA"], A=item("night_marble"))
    shaped("rune_pillar", 2, ["A", "A"], A=item("frost_bricks"))
    shaped("star_tile", 8, ["AAA", "ASA", "AAA"], A=item("night_bricks"), S=item("star_ice"))
    shaped("inscribed_frost_bricks", 8, ["AAA", "ASA", "AAA"], A=item("frost_bricks"), S=item("star_ice"))
    shaped("aurora_glass", 8, ["AAA", "ASA", "AAA"], A="minecraft:glass", S=item("aurora_bloom"))
    shaped("dawn_lantern", 4, [" A ", "ASA", " A "], A=item("aurora_glass"), S="minecraft:glowstone")
    shaped("twilight_ice", 8, ["AAA", "ASA", "AAA"], A=item("glacier_ice"), S=item("aurora_bloom"))
    recipe("cracked_frost_bricks", dict(type="minecraft:smelting", category="blocks",
        ingredient=dict(item=item("frost_bricks")), result=item("cracked_frost_bricks"),
        cookingtime=200, experience=0.1))
    for a, b in (("froststone", "frost_bricks"), ("froststone", "rune_pillar"), ("night_marble", "night_bricks")):
        recipe(b + "_from_stonecutting", dict(type="minecraft:stonecutting", count=1,
                ingredient=dict(item=item(a)), result=item(b)))


if __name__ == "__main__":
    from flora import generate as nursery_and_wood
    generate()
    assets()
    recipes()
    nursery_and_wood()

