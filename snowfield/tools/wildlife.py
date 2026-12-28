"""Rebuild the six wildlife atlases, egg models, loot tables and translation fragments."""
from pathlib import Path
from thawing import write_drops
import json
import random

from PIL import Image

HERE = Path(__file__).resolve().parent
RESOURCES = HERE.parent / "src/main/resources"
ASSETS = RESOURCES / "assets/ice_world"

# One row per material group of WildMeshes.java.
SPECIES = {
    "rime_stag": (
        "霜角鹿", "Rime Stag",
        "a87958 684e4a edd4ae f2e3ca 6bcee0 d5fff6 3e839e fac06a "
        "2b2231 e6f4ef 74564c c28165 96745d 3e3642 362d38 fffff6"
    ),
    "amber_marmot": (
        "琥珀旱獭", "Amber Marmot",
        "c87833 89462d fbe1b4 ffb865 6dd9ed bcfdf8 47769c ffca74 "
        "301d22 fcfff7 bc5237 f7a683 d48f40 593437 46212a ffffff"
    ),
    "lantern_owl": (
        "灯羽鸮", "Lantern Owl",
        "435471 253055 e4d5bc e29444 55d5eb 9fe3ff 161833 ffb128 "
        "241a32 fff4d6 d77c2b ffc044 707fa3 75493c 361f32 fffff2"
    ),
    "glacier_yak": (
        "冰川牦牛", "Glacier Yak",
        "584954 342f42 9fa7b0 dbe6eb 83bbc5 d6faf8 416188 ffca72 "
        "231e2d c4cbd0 8a848a b28c6e 74616b 251e26 9f7775 ffffff"
    ),
    "shard_hound": (
        "裂晶猎犬", "Shard Hound",
        "344565 20273e 819ec6 caeadf 48c9ea bdfeff 326996 ff7148 "
        "120e1d e1f4f8 375787 815e66 425887 796c76 14192c fffdea"
    ),
    "drift_wraith": (
        "雪幕幽魂", "Drift Wraith",
        "6069a7 332e5f a2afdb ddebff 58cfec b5fff8 21234a 65ffe4 "
        "151333 d9eef5 7e81bd d6b883 818ac4 3b4963 353b4c ffffff"
    ),
}


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


def atlas(name, colors):
    """Coherent tufts of wool, slanted refraction bands on ice, smooth eyes."""
    rng = random.Random(name)
    art = Image.new("RGB", (384, 192))
    pixels = art.load()
    for tile, color in enumerate(colors.split()):
        rgb = bytes.fromhex(color)
        x0, y0 = tile % 4 * 96, tile // 4 * 48
        highlight = tile in (7, 8, 14, 15)
        crystal = tile in (4, 5, 6)
        tuft = [[rng.choice([-11, -5, -3, 0, 2, 5, 9]) for _ in range(48)] for _ in range(18)]
        for y in range(48):
            for x in range(96):
                if highlight:
                    v = rng.choice([-2, 0, 0, 0, 3])
                elif crystal:
                    v = (3, 3, -8, -8, -5, 0, 4, 17, 0, -4)[(x + y // 2) % 10]
                else:
                    v = tuft[(y + x % 3) // 3][x // 2] + rng.choice([-4, 0, 0, 0, 3])
                    if rng.random() < .036:
                        v += 12
                pixels[x0 + x, y0 + y] = tuple(max(0, min(c + v, 255)) for c in rgb)
    destination = ASSETS / "textures/entity" / (name + ".png")
    destination.parent.mkdir(parents=True, exist_ok=True)
    art.save(destination, optimize=True)


zh, en = {}, {}
for key, (name, title, palette) in SPECIES.items():
    atlas(key, palette)
    entity = "entity.ice_world." + key
    egg = "item.ice_world." + key + "_spawn_egg"
    zh[entity], en[entity] = name, title
    zh[egg], en[egg] = name + "刷怪蛋", title + " Spawn Egg"
    write(ASSETS / "models/item" / (key + "_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
    write_drops(key)
write(HERE / "wild_zh_cn.json", zh)
write(HERE / "wild_en_us.json", en)
