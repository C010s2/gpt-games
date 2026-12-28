"""Regenerate all carried equipment, worn armor, relics and bow poses.

Run python tools/item_art.py from a source checkout with Pillow installed.
No game files or network access required.
"""
from pathlib import Path
import json

from PIL import Image
from inlays import detail
import crystal_bow
import vanilla_armor
import vanilla_relics
import vanilla_weapons


ROOT = Path(__file__).resolve().parents[1] / 'src/main/resources/assets/ice_world'
TEXTURES = ROOT / 'textures/item'
MODELS = ROOT / 'models/item'

ART = set("""
    arc_wand aurora_glaive bell_clapper boreal_boots boreal_chestplate
    boreal_gem boreal_helmet boreal_leggings cinder_fang cinder_scale
    cloud_staff corona_staff crag_boots crag_chestplate crag_helmet
    crag_ingot crag_leggings crystal_bow crystal_bow_0 crystal_bow_1
    crystal_bow_2 dawn_saber divine_mirror eclipse_dagger ember_boots
    ember_chestplate ember_helmet ember_ingot ember_leggings ember_rapier
    flare_lance graviton_mace heart_of_winter imperial_signet lunar_boots
    lunar_chestplate lunar_helmet lunar_leggings lunar_prism magma_axe
    millennial_ice_sword moon_scythe phoenix_rod prism_lens rime_cleaver
    rose_diadem royal_decree seismic_maul snow_compass solar_disc
    sunsteel_boots sunsteel_chestplate sunsteel_helmet sunsteel_ingot sunsteel_leggings
    thorn_bud toll_bell troll_horn troll_tusk weaver_eye
    winter_chime
""".split())

HANDHELD = set("""
    arc_wand aurora_glaive bell_clapper cloud_staff corona_staff dawn_saber
    divine_mirror eclipse_dagger ember_rapier flare_lance graviton_mace magma_axe
    millennial_ice_sword moon_scythe phoenix_rod rime_cleaver seismic_maul winter_chime
""".split())
# These three historic registry IDs hold travel relics. Real eggs and placed
# blocks already use the game's native model and tint lookup.
LEGACY = {
    'frost_troll_spawn_egg': 'troll_horn',
    'ice_emperor_spawn_egg': 'royal_decree',
    'snow_goddess_spawn_egg': 'divine_mirror',
}


def model(name, data):
    (MODELS / (name + '.json')).write_text(json.dumps(data, indent=2) + '\n', encoding='utf8')


def generate():
    TEXTURES.mkdir(parents=True, exist_ok=True)
    MODELS.mkdir(parents=True, exist_ok=True)
    vanilla_weapons.generate()
    vanilla_relics.generate()
    vanilla_armor.generate()
    crystal_bow.generate()
    seen = set()
    sprites = ART
    assert HANDHELD <= sprites and set(LEGACY.values()) <= sprites
    for name in sorted(sprites):
        with Image.open(TEXTURES / (name + '.png')) as img:
            rgba = img.convert('RGBA')
            assert rgba.size == (16, 16), name
            assert set(rgba.getchannel('A').tobytes()) == {0, 255}, name
            assert rgba.tobytes() not in seen, name
            seen.add(rgba.tobytes())
        if name.startswith('crystal_bow'):
            continue
        parent = 'handheld' if name in HANDHELD else 'generated'
        model(name, {**detail(name), 'loader': 'ice_world:pixel_item', 'parent': 'minecraft:item/' + parent,
                     'textures': {'layer0': 'ice_world:item/' + name}})
    for alias, target in LEGACY.items():
        model(alias, {'loader': 'ice_world:pixel_item', 'parent': 'ice_world:item/' + target})
    assert len(sprites) == 61, sorted(sprites)
    print('Verified 58 inventory sprites and 3 additional draw poses.')


if __name__ == '__main__':
    generate()
