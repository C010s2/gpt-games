"""Generate data-driven terrain and biome settings for Minecraft 1.20.1."""
import json
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "src/main/resources/data/ice_world"


def dump(path, data):
    out = OUT / f"{path}.json"
    out.parent.mkdir(parents=True, exist_ok=True)
    out.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def vanilla(kind, **kwargs):
    return dict(type="minecraft:" + kind, **kwargs)


def noise(name, octave, gains, y=0):
    dump("worldgen/noise/" + name, dict(firstOctave=octave, amplitudes=gains))
    return vanilla("noise", noise="ice_world:" + name, xz_scale=1.0, y_scale=y)


def mult(amount, expr):
    return vanilla("mul", argument1=amount, argument2=expr)


def add(a, b):
    return vanilla("add", argument1=a, argument2=b)


def block(name):
    return vanilla("block", result_state={"Name": name})


def when(test, result):
    return vanilla("condition", if_true=test, then_run=result)


def depth(offset):
    return vanilla("stone_depth", offset=offset, add_surface_depth=False,
                   secondary_depth_range=0, surface_type="floor")


def sequence(*rules):
    return vanilla("sequence", sequence=rules)


def gradient(key, lo, hi):
    return vanilla("vertical_gradient", random_name="ice_world:" + key,
                   true_at_and_below={"absolute": lo}, false_at_and_above={"absolute": hi})


def threshold(name, lo):
    return vanilla("noise_threshold", noise="ice_world:" + name,
                   min_threshold=lo, max_threshold=50.0)


# One layer of long undulating valleys, narrow ridges and a shorter wavelength of snow dunes.
relief = noise("relief", -8, [1.0, 0.65, 0.3, 0.2])
ridge = noise("ridge", -7, [1.0, 0.6, 0.5])
dunes = noise("dunes", -5, [1.0, 0.6, 0.3, 0.25])
climate = noise("snow_belts", -8, [1.0, 0.5, 0.5])
noise("drift", -4, [1.0, 0.5, 0.2])
ridges = vanilla("clamp", input=add(0.45, mult(-1.5, vanilla("abs", argument=ridge))), min=0.0, max=0.45)
topography = add(mult(0.47, relief), add(mult(0.98, ridges), mult(0.103, dunes)))
# Base altitude y=80. One unit of density corresponds to 64 blocks of elevation.
raw = add(vanilla("y_clamped_gradient", from_y=-64, to_y=320, from_value=2.25, to_value=-3.75),
          vanilla("cache_2d", argument=topography))
dump("worldgen/density_function/snowbed", raw)
density = "ice_world:snowbed"
router = dict(barrier=0.0, fluid_level_floodedness=0.0, fluid_level_spread=0.0, lava=0.0,
              temperature=climate, vegetation=0.0, continents=relief, erosion=0.0, depth=0.0,
              ridges=ridge, initial_density_without_jaggedness=density,
              final_density=vanilla("interpolated", argument=density),
              vein_toggle=0.0, vein_ridged=0.0, vein_gap=0.0)
surface = sequence(
    when(gradient("floor", -64, -59), block("minecraft:bedrock")),
    when(vanilla("above_preliminary_surface"), sequence(
        when(depth(0), sequence(
            when(threshold("drift", 0.18), block("minecraft:snow_block")),
            block("ice_world:windpack"))),
        when(depth(3), sequence(
            when(threshold("dunes", 0.31), block("ice_world:glacier_ice")),
            block("ice_world:permafrost"))),
        when(depth(7), block("ice_world:froststone")))),
    when(gradient("roots", 0, 8), block("minecraft:deepslate")))
dump("worldgen/noise_settings/snowfield", dict(
    aquifers_enabled=False, default_block={"Name": "minecraft:stone"},
    default_fluid={"Name": "minecraft:water", "Properties": {"level": "0"}},
    disable_mob_generation=False, legacy_random_source=False,
    noise=dict(height=384, min_y=-64, size_horizontal=1, size_vertical=2),
    noise_router=router, ore_veins_enabled=False, sea_level=62, spawn_target=[],
    surface_rule=surface))
dump("dimension_type/snowfield", dict(
    ambient_light=0.115, bed_works=True, coordinate_scale=1.0, effects="minecraft:overworld",
    has_ceiling=False, has_raids=False, has_skylight=True, height=384,
    infiniburn="#minecraft:infiniburn_overworld", logical_height=384, min_y=-64,
    monster_spawn_block_light_limit=0,
    monster_spawn_light_level=vanilla("uniform", value=dict(max_inclusive=7, min_inclusive=0)),
    natural=True, piglin_safe=False, respawn_anchor_works=False, ultrawarm=False))

biomes = [
    ("snowfield", 0.0, 0x87C7F6, 0xC7E4FD, 0x3086BC),
    ("rime_grove", -0.42, 0x71CDD9, 0xA6D3DC, 0x25798D),
    ("prism_valley", 0.48, 0xaba9e8, 0xc8c6f0, 0x4e6dad),
]
params = [dict(biome="ice_world:" + name,
               parameters=dict(continentalness=0.0, depth=0.0, erosion=0.0, humidity=0.0,
                               offset=0.0, temperature=temp, weirdness=0.0))
          for name, temp, *_ in biomes]
dump("dimension/snowfield", dict(type="ice_world:snowfield", generator=vanilla(
    "noise", settings="ice_world:snowfield", biome_source=vanilla("multi_noise", biomes=params))))


def ore(name, size, count, bottom, top, targets):
    settings = [dict(state={"Name": "ice_world:" + name},
                     target=dict(predicate_type="minecraft:block_match", block=target))
                for target in targets]
    dump("worldgen/configured_feature/" + name,
         vanilla("ore", config=dict(discard_chance_on_air_exposure=0.0, size=size, targets=settings)))
    dump("worldgen/placed_feature/" + name, dict(feature="ice_world:" + name, placement=[
        vanilla("count", count=count), vanilla("in_square"),
        vanilla("height_range", height=vanilla("uniform", min_inclusive={"absolute": bottom},
                                              max_inclusive={"absolute": top})),
        vanilla("biome")]))


ore("star_ice_ore", 8, 11, 4, 97, ["minecraft:stone", "ice_world:froststone"])
ore("night_marble", 38, 5, -48, 72, ["minecraft:stone", "minecraft:deepslate"])
ore("froststone", 36, 5, 12, 90, ["minecraft:stone"])
dump("worldgen/configured_feature/landmarks", dict(type="ice_world:snowfield_landmarks", config={}))
dump("worldgen/placed_feature/landmarks", dict(feature="ice_world:landmarks", placement=[]))


def spawn(name, weight, minimum, maximum):
    return dict(type="ice_world:" + name, weight=weight, minCount=minimum, maxCount=maximum)


ore_list = ["minecraft:ore_" + name for name in (
    "gravel", "coal_upper", "coal_lower", "iron_upper", "iron_middle", "iron_small",
    "gold", "gold_lower", "redstone", "redstone_lower", "diamond", "diamond_large", "diamond_buried",
    "lapis", "lapis_buried", "copper")]
ore_list.extend(["ice_world:star_ice_ore", "ice_world:night_marble", "ice_world:froststone"])
for name, temp, sky, fog, water in biomes:
    dump("worldgen/biome/" + name, dict(
        carvers=dict(air=["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]),
        creature_spawn_probability=0.15, downfall=1.0,
        effects=dict(fog_color=fog, sky_color=sky, water_color=water, water_fog_color=0x103D64,
                     foliage_color=0x7EB8C2, grass_color=0x97BAC2),
        features=[[], [], [], [], [], [], ore_list, [], [], ["ice_world:landmarks"],
                  ["minecraft:freeze_top_layer"]],
        has_precipitation=True, spawn_costs={},
        spawners=dict(ambient=[], axolotls=[], misc=[], underground_water_creature=[],
                      water_ambient=[], water_creature=[],
                      creature=[spawn("rime_stag", 11, 2, 4), spawn("amber_marmot", 14, 2, 4),
                                spawn("lantern_owl", 8, 1, 2), spawn("glacier_yak", 8, 2, 3)],
                      monster=[spawn("shard_hound", 30, 2, 3), spawn("drift_wraith", 21, 1, 2)]),
        temperature=-0.9))

