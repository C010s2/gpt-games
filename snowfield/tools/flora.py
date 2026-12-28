"""Generate the rime pine building set, nursery stages and hand-pixelled inventory sprites."""
from itertools import product
import json

from snow_blocks import ASSETS, BLOCK, DATA, ROOT, TOOLS, clear, grid, item, palette, pine, png, wood, write

WOOD = {
    "stripped_rime_log": ("去皮雾凇松原木", "Stripped Rime Pine Log"),
    "rime_wood": ("雾凇松木", "Rime Pine Wood"),
    "stripped_rime_wood": ("去皮雾凇松木", "Stripped Rime Pine Wood"),
    "rime_stairs": ("雾凇松木楼梯", "Rime Pine Stairs"),
    "rime_slab": ("雾凇松木台阶", "Rime Pine Slab"),
    "rime_fence": ("雾凇松木栅栏", "Rime Pine Fence"),
    "rime_fence_gate": ("雾凇松木栅栏门", "Rime Pine Fence Gate"),
    "rime_door": ("雾凇松木门", "Rime Pine Door"),
    "rime_trapdoor": ("雾凇松木活板门", "Rime Pine Trapdoor"),
    "rime_button": ("雾凇松木按钮", "Rime Pine Button"),
    "rime_pressure_plate": ("雾凇松木压力板", "Rime Pine Pressure Plate"),
}
SEEDS = {
    "rime_seeds": ("雾凇松果", "Rime Pine Cone", "雾凇松幼芽", "Rime Pine Sprout", "rime_sapling"),
    "aurora_seeds": ("极光花种子", "Aurora Bloom Seeds", "极光花幼芽", "Aurora Bloom Sprout", "aurora_bloom"),
    "hoarfrost_seeds": ("白霜蕨孢子", "Hoarfrost Fern Spores", "白霜蕨幼芽", "Hoarfrost Fern Sprout", "hoarfrost_fern"),
    "frostroot_seeds": ("霜根种子", "Frostroot Seeds", "霜根植株", "Frostroot Plant", "frostroot"),
}


def languages():
    for index, lang in enumerate(("zh_cn", "en_us")):
        entries = {"block.ice_world." + name: labels[index] for name, labels in WOOD.items()}
        for name, labels in SEEDS.items():
            entries["block.ice_world." + name] = labels[index + 2]
            entries["item.ice_world." + name] = labels[index]
        entries["item.ice_world.frostroot"] = ("霜根", "Frostroot")[index]
        write(TOOLS / ("flora_" + lang + ".json"), entries)


def model(name, parent, cutout=False, **textures):
    doc = dict(parent="minecraft:block/" + parent, textures=textures)
    if cutout:
        doc["render_type"] = "minecraft:cutout"
    write(ASSETS / "models/block" / (name + ".json"), doc)


def state(name, variants):
    write(ASSETS / "blockstates" / (name + ".json"), dict(variants=variants))


def facing(name, y=0, x=0, lock=False):
    doc = dict(model=BLOCK + name)
    if x:
        doc["x"] = x
    if y % 360:
        doc["y"] = y % 360
    if lock:
        doc["uvlock"] = True
    return doc


def inventory():
    for name in WOOD:
        if name == "rime_door":
            continue
        suffix = {"rime_button": "_inventory", "rime_fence": "_inventory", "rime_trapdoor": "_bottom"}
        write(ASSETS / "models/item" / (name + ".json"), dict(parent=BLOCK + name + suffix.get(name, "")))
    for name in (*SEEDS, "rime_door", "frostroot"):
        write(ASSETS / "models/item" / (name + ".json"),
              dict(parent="minecraft:item/generated", loader=item("pixel_item"), textures=dict(layer0=item("item/" + name))))


def models():
    directions = dict(north=0, east=90, south=180, west=270)
    flags = ("false", "true")
    plank = BLOCK + "rime_planks"
    for name in ("stripped_rime_log", "rime_wood", "stripped_rime_wood"):
        side = BLOCK + name.replace("_wood", "_log")
        model(name, "cube_column", side=side, end=side + "_top" if name.endswith("_log") else side)
        state(name, {"axis=x": facing(name, 90, 90), "axis=y": facing(name), "axis=z": facing(name, x=90)})

    for shape in ("stairs", "inner_stairs", "outer_stairs", "slab", "slab_top"):
        key = "rime_stairs_" + shape.split("_")[0] if shape.endswith("_stairs") else "rime_" + shape
        model(key, shape, side=plank, bottom=plank, top=plank)
    state("rime_slab", {"type=bottom": facing("rime_slab"), "type=top": facing("rime_slab_top"),
                         "type=double": facing("rime_planks")})
    stairs = {}
    for side, half, form in product(directions, ("bottom", "top"),
                                    ("straight", "inner_left", "inner_right", "outer_left", "outer_right")):
        rotation = directions[side] - 90
        suffix = ""
        if form != "straight":
            suffix = "_" + form.split("_")[0]
            rotation += (90 if half == "top" else 0) - (90 if form.endswith("left") else 0)
        stairs[f"facing={side},half={half},shape={form}"] = facing(
            "rime_stairs" + suffix, rotation, 180 if half == "top" else 0, bool(rotation % 360 or half == "top"))
    state("rime_stairs", stairs)

    for part in ("post", "side", "inventory"):
        model("rime_fence_" + part, "fence_" + part, texture=plank)
    parts = [dict(apply=facing("rime_fence_post"))]
    parts.extend(dict(when={side: "true"}, apply=facing("rime_fence_side", angle, lock=True))
                 for side, angle in directions.items())
    write(ASSETS / "blockstates/rime_fence.json", dict(multipart=parts))
    gates = {}
    for wall, opened in product(flags, flags):
        key = "fence_gate" + ("_wall" if wall == "true" else "") + ("_open" if opened == "true" else "")
        model("rime_" + key, "template_" + key, texture=plank)
        for side, angle in directions.items():
            gates[f"facing={side},in_wall={wall},open={opened}"] = facing("rime_" + key, angle + 180, lock=True)
    state("rime_fence_gate", gates)

    for part in ("button", "button_pressed", "button_inventory"):
        model("rime_" + part, part, texture=plank)
    buttons = {}
    for side, face, power in product(directions, ("floor", "wall", "ceiling"), flags):
        name = "rime_button_pressed" if power == "true" else "rime_button"
        buttons[f"face={face},facing={side},powered={power}"] = facing(
            name, directions[side] + (180 if face == "ceiling" else 0),
            {"floor": 0, "wall": 90, "ceiling": 180}[face], face == "wall")
    state("rime_button", buttons)
    model("rime_pressure_plate", "pressure_plate_up", texture=plank)
    model("rime_pressure_plate_down", "pressure_plate_down", texture=plank)
    state("rime_pressure_plate", {"powered=false": facing("rime_pressure_plate"),
                                   "powered=true": facing("rime_pressure_plate_down")})

    doors = {}
    for half, hinge, opened in product(("lower", "upper"), ("left", "right"), flags):
        key = "door_" + ("bottom" if half == "lower" else "top") + "_" + hinge
        extra = 0
        if opened == "true":
            key += "_open"
            extra = 90 if hinge == "left" else -90
        model("rime_" + key, key, True, bottom=BLOCK + "rime_door_bottom", top=BLOCK + "rime_door_top")
        for side, angle in directions.items():
            doors[f"facing={side},half={half},hinge={hinge},open={opened}"] = facing("rime_" + key, angle - 90 + extra)
    state("rime_door", doors)
    trapdoors = {}
    for part in ("bottom", "top", "open"):
        model("rime_trapdoor_" + part, "template_orientable_trapdoor_" + part, True, texture=BLOCK + "rime_trapdoor")
    for side, half, opened in product(directions, ("bottom", "top"), flags):
        part = "open" if opened == "true" else half
        tilt = 180 if half == "top" and opened == "true" else 0
        trapdoors[f"facing={side},half={half},open={opened}"] = facing("rime_trapdoor_" + part, directions[side] + tilt, tilt)
    state("rime_trapdoor", trapdoors)
    for name in SEEDS:
        stages = {}
        for age in range(3):
            key = f"{name}_stage{age}"
            model(key, "cross", True, cross=BLOCK + key)
            stages["age=" + str(age)] = facing(key)
        state(name, stages)
    inventory()


def tag(path, values, namespace="minecraft"):
    file = ROOT / "data" / namespace / "tags" / (path + ".json")
    data = json.loads(file.read_text(encoding="utf-8-sig")) if file.exists() else dict(replace=False, values=[])
    for key in values:
        if item(key) not in data["values"]:
            data["values"].append(item(key))
    write(file, data)


def tags():
    logs = ["rime_log", "stripped_rime_log", "rime_wood", "stripped_rime_wood"]
    tag("blocks/mineable/axe", ["rime_log", "rime_planks", *WOOD])
    tag("blocks/crops", SEEDS)
    tag("blocks/maintains_farmland", SEEDS)
    tag("items/seeds", SEEDS, "forge")
    tag("items/crops", ["frostroot"], "forge")
    for kind in ("blocks/", "items/"):
        tag(kind + "rime_logs", logs, "ice_world")
        tag(kind + "logs_that_burn", logs)
        tag(kind + "small_flowers", ["aurora_bloom"])
        for key, family in (("stairs", "stairs"), ("slab", "slabs"), ("fence", "fences"), ("door", "doors"),
                            ("trapdoor", "trapdoors"), ("button", "buttons"), ("pressure_plate", "pressure_plates")):
            tag(kind + "wooden_" + family, ["rime_" + key])
        tag(kind + "fence_gates", ["rime_fence_gate"])
        tag(kind + "fences/wooden", ["rime_fence"], "forge")
        tag(kind + "fence_gates/wooden", ["rime_fence_gate"], "forge")


def loot():
    def has(name, **props):
        return dict(condition="minecraft:block_state_property", block=item(name), properties=props)

    for name in (*WOOD, *SEEDS):
        drop = dict(type="minecraft:item", name=item(name))
        if name == "rime_slab":
            drop["functions"] = [dict(function="minecraft:set_count", count=2, conditions=[has(name, type="double")]),
                                 dict(function="minecraft:explosion_decay")]
        else:
            drop["conditions"] = [dict(condition="minecraft:survives_explosion")]
        if name == "rime_door":
            drop["conditions"].append(has(name, half="lower"))
        pools = [dict(rolls=1, entries=[drop])]
        if name == "frostroot_seeds":
            roots = dict(type="minecraft:item", name=item("frostroot"), functions=[
                dict(function="minecraft:set_count", count=dict(type="minecraft:uniform", min=1, max=3)),
                dict(function="minecraft:explosion_decay")])
            pools.append(dict(rolls=1, conditions=[has(name, age="2")], entries=[roots]))
        write(DATA / "loot_tables/blocks" / (name + ".json"), dict(type="minecraft:block", pools=pools))


def recipes():
    def recipe(name, count, category="building", group=None, **data):
        if group:
            data["group"] = group
        data.update(category=category, result=dict(item=item(name), count=count))
        write(DATA / "recipes" / (name + ".json"), data)

    def shaped(name, count, rows, group, material="rime_planks", category="building"):
        keys = {"P": dict(item=item(material))}
        if "S" in "".join(rows):
            keys["S"] = dict(tag="forge:rods/wooden")
        recipe(name, count, category, group, type="minecraft:crafting_shaped", pattern=rows, key=keys)

    def unlock(material, *results):
        criterion = dict(trigger="minecraft:inventory_changed",
                         conditions=dict(items=[dict(items=[item(material)])]))
        write(DATA / "advancements/recipes/flora" / (material + ".json"),
              dict(criteria=dict(material=criterion), rewards=dict(recipes=list(map(item, results)))))

    shaped("rime_wood", 3, ["PP", "PP"], "bark", "rime_log")
    shaped("stripped_rime_wood", 3, ["PP", "PP"], "bark", "stripped_rime_log")
    shaped("rime_stairs", 4, ["P  ", "PP ", "PPP"], "wooden_stairs")
    shaped("rime_slab", 6, ["PPP"], "wooden_slab")
    shaped("rime_fence", 3, ["PSP", "PSP"], "wooden_fence", category="misc")
    shaped("rime_fence_gate", 1, ["SPS", "SPS"], "wooden_fence_gate", category="redstone")
    shaped("rime_door", 3, ["PP", "PP", "PP"], "wooden_door", category="redstone")
    shaped("rime_trapdoor", 2, ["PPP", "PPP"], "wooden_trapdoor", category="redstone")
    shaped("rime_pressure_plate", 1, ["PP"], "wooden_pressure_plate", category="redstone")
    recipe("rime_button", 1, "redstone", "wooden_button", type="minecraft:crafting_shapeless",
           ingredients=[dict(item=item("rime_planks"))])
    unlock("rime_log", "rime_wood", "rime_planks")
    unlock("stripped_rime_log", "stripped_rime_wood", "rime_planks")
    unlock("rime_wood", "rime_planks")
    unlock("stripped_rime_wood", "rime_planks")
    unlock("rime_planks", "rime_stairs", "rime_slab", "rime_fence", "rime_fence_gate",
           "rime_door", "rime_trapdoor", "rime_pressure_plate", "rime_button")
    for name, labels in SEEDS.items():
        recipe(name, 2, "misc", type="minecraft:crafting_shapeless", ingredients=[dict(item=item(labels[-1]))])
        unlock(labels[-1], name)


def paint(name, colors, rows, folder="block"):
    """Sprites are drawn from the soil up by bottom-aligning short row sets."""
    lines = rows.split()
    assert len(lines) <= 16 and all(len(row) <= 16 for row in lines), (name, lines)
    pixels = grid(lambda x, y: clear)
    for y, row in enumerate(lines, start=16 - len(lines)):
        for x, code in enumerate(row.center(16, ".")):
            if code != ".":
                pixels[y][x] = colors[int(code, 16)]
    png(name, [pixels], folder)


def timber():
    grain = palette("605267 716176 7d6d82 87798d 918398 9f90a0 ad9eaa b9aab2")
    paint("stripped_rime_log", grain, """
        3534433445653544
        3544543445553554
        3554544345543453
        3554534355444453
        4543334355435453
        4543434354435453
        4543434354435443
        4435444354345443
        3435445354344554
        3435455454354554
        3435455454354554
        3545454444354554
        3554445444354554
        3554435445454544
        3554434445454544
        3554433445553544
    """)
    paint("stripped_rime_log_top", grain, """
        4444333445444433
        4555556655555553
        4566667776666553
        4564433444444654
        4564555455554654
        5564566666653654
        5564563334653654
        4564563223653653
        4564563243654653
        4564565553654653
        4564556666654554
        4564555555544554
        4564444333444554
        4556666555566654
        3455555555555544
        3334444444333443
    """)
    # Iron fittings and a small frosted inlay frame a diamond-shaped opening.
    panels = wood + palette("27354a 41647a 729bad acccda def4fb")
    paint("rime_door_top", panels, """
        3333333333333331
        3776666656666651
        3622222222222251
        3654444334443251
        3655452ba2454251
        365552b88a245251
        36452b8..8925251
        3642b8....892251
        3652a8....892251
        3645298..8a25251
        365542988b255251
        36554529b2454251
        3644554224554251
        3622222222222251
        3766666667666651
        3544454545444451
    """)
    paint("rime_door_bottom", panels, """
        3554544454454451
        3622222222228851
        365665246542bc81
        3654452454529981
        3645452455428251
        3655442454522251
        3655442454425251
        3654542445425251
        3645542455425251
        3655442454525251
        3654452454425251
        3643342433425251
        3622222222222251
        3766666665666651
        3554554445545441
        2222222222222221
    """)
    paint("rime_trapdoor", panels, """
        3333333333333331
        376aa96666aa9651
        3658893333889251
        3645542ba2454251
        365542b88a245251
        36542b8..8a25251
        3642b8....8a2251
        362b8......8a251
        362a8......89251
        365298....8a2451
        3645298..8b24551
        365442988b245451
        36454529a2455451
        3622222222222251
        3766566665666651
        2222222222222221
    """)
    paint("rime_door", panels, """
        0000000000
        0766656650
        06332b2350
        0652b89240
        0648...840
        06529.9240
        06452a2350
        0766666650
        0633323880
        0656524cb0
        0654524980
        0645524540
        0654424540
        0622222250
        0655655540
        0000000000
    """, "item")


def seeds():
    cone = palette("382835 644041 975c4e c98559 e6aa72 f2d3a4 235358 52a298 98e4d3 e6fffa")
    paint("rime_seeds", cone, """
        ...........66..
        .........66786.
        ........687766.
        .......00666...
        ......0332010..
        ....043114320..
        ...0424431120..
        ...0122213320..
        ..0543114310...
        ..0214421110...
        .04311224310...
        .0244311210....
        .011224110.....
        ..0321100......
        ...0000........
        ...............
    """, "item")
    bloom = palette("36214f 713b93 ab62d1 e28ae9 ffcdf8 fff5fd 235473 42a9ad 91f6df")
    paint("aurora_seeds", bloom, """
        ...............
        ..........00...
        .........0420..
        ....00...0320..
        ...0430..010...
        ..04310..66....
        ..0210.....000.
        ...06.....04320
        ......00.04310.
        .000.04206600..
        043200320......
        031060106..00..
        .00...06..0430.
        ..........010..
        ...............
        ...............
    """, "item")
    spores = palette("163742 245763 36857b 67bfa0 9ce2b5 d7f6c7 f8ffd9")
    paint("hoarfrost_seeds", spores, """
        ...............
        .......00......
        ....0.0540.....
        ...040030.00...
        ...03000.0540..
        ...012100430...
        ..0.0231000.00.
        .040.01210.0530
        .030..00210000.
        ..00....020....
        .....00..01.00.
        .00.0530..00530
        0430.00....000.
        .00............
        ...............
        ...............
    """, "item")
    root = palette("243452 385588 568ec0 79bedb a5e4f0 ccf4f7 f3fffa 164551 237369 3ba585 70c979 c0ef87")
    paint("frostroot_seeds", root, """
        ...............
        ..........00...
        .........0430..
        ....00..05420..
        ...0520.0210...
        ...0410..00....
        ...020......00.
        ....0..000.0530
        ..00..054200210
        .0430.0310..00.
        05420..00......
        0210......00...
        .00..00..0530..
        ....04200210...
        .....00..00....
        ...............
    """, "item")
    paint("frostroot", root, """
        .........77....
        ........7ba7...
        .......7a997.77
        .......7a87.7a7
        ........78.7a87
        .....000078997.
        ....0566407a997
        ...056664307777
        ...06665420....
        ..056554310....
        ..04543210.....
        ..0332110......
        ...01000.......
        ..010..........
        .00............
        ...............
    """, "item")


def sprouts():
    bloom = palette("184269 307489 5bcfc5 9bfeee 9762c8 e692f0 ffcfff ffffff")
    root = palette("1e4c60 2d7664 4da877 93d481 d4f096 759ac3 a0dcea d7f8f8")
    stages = {
        "rime_seeds": (pine, (
            "....6.. .5.43.. .341... ...1...",
            "....6.... ...453... ..4.12... ...53.... ..4323... .3.11.2.. ...10....",
            ".....6..... ....543.... ...4.1.2... ....43..... ...5442.... ..3.12.2... ....54..... ...4322.... ..32.1.2... ....10.....")),
        "aurora_seeds": (bloom, (
            ".3.... .22.3. ..12.. ..1...",
            ".....6... ....454.. .....1... ..3..1... ..22.2.3. ...1222.. ....11...",
            ".....6..... ...5656.... ....454.... .....2...3. ..3..1..32. ..22.1.21.. ...22111... .....1..3.. ...32122... ....111....")),
        "hoarfrost_seeds": (pine, (
            "...6.. .6.4.. .432.. ..21..",
            "....6.... .6..5..5. ..4.3.4.. ..3423... ...323.5. ..43223.. ...121...",
            ".....6..... ..6..4...6. ..5..3..54. ...454.3... .6.33343... ..54323.5.. ..4332443.. ...32221... ....211....")),
        "frostroot_seeds": (root, (
            ".4...3. .32.32. ..211.. ...0...",
            "....4.... ..4.32... ..321.4.. ...2132.. .32.12... ..211.... ...050...",
            "......4..... .....43..4.. ..4..32.43.. ..33221.32.. ...221.21... .42..112.23. ..32111221.. ....7766.... ...767665... ...656655...")),
    }
    for name, (colors, rows) in stages.items():
        for age, art in enumerate(rows):
            paint(f"{name}_stage{age}", colors, art)


def generate():
    languages()
    models()
    timber()
    seeds()
    sprouts()
    tags()
    loot()
    recipes()


if __name__ == "__main__":
    generate()
