"""Segisaurus clutch textures, block models, blockstate, item models and loot table: four small, elongated, pale
sand-cream eggs with faint rusty speckles, laid in pairs (as small theropods laid them, two at a time) half buried in
a scrape of fine, wind-rippled dune sand (the Navajo Sandstone's orange-tan; 16 x 16; the shell is the top-left
quarter, the sand fills the rest), plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/segisaurus_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1936)       # (Camp named Segisaurus in 1936)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: fine orange-tan dune sand, wind ripples, darker toward the hollow's middle
for y in range(16):
    for x in range(16):
        r = np.hypot(x - 11.5, y - 11.5) / 6.0
        g = rng.random()
        ripple = 0.94 + 0.06 * np.sin((x + 0.6 * y) * 1.4)
        sand = np.array([212, 160, 108]) * (0.9 + 0.12 * g) * ripple * (0.84 + 0.16 * min(1.0, r))
        if rng.random() < 0.06:
            sand = np.array([170, 110, 70])                             # a darker, iron-stained grain
        base[y, x] = sand
# the shell: pale cream, a touch warmer toward the bottom, with fine brown speckles
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.05 - 0.035 * y + 0.025 * np.sin(x * 2.3)
        shell[y, x] = np.array([236, 222, 196]) * g
spots = rng.random((8, 8)) > 0.78
shell[spots] = np.array([176, 120, 82])                                 # faint rusty speckles
shell[rng.random((8, 8)) > 0.93] = np.array([140, 96, 66])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 2), (2, 3), (3, 3), (4, 4)],
    '_very_cracked': [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5), (2, 5), (3, 6), (5, 2), (6, 1), (1, 5)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([72, 50, 34])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'segisaurus_egg{suffix}.png'))


# ---------------------------------------------------------------- models
def box(frm, to, uv_side, uv_top, rot=None):
    faces = {d: {'uv': uv_side, 'texture': '#egg'} for d in ('north', 'south', 'east', 'west')}
    faces['up'] = {'uv': uv_top, 'texture': '#egg'}
    faces['down'] = {'uv': uv_top, 'texture': '#egg'}
    e = {'from': frm, 'to': to, 'faces': faces}
    if rot is not None:
        c = [(frm[i] + to[i]) / 2 for i in range(3)]
        e['rotation'] = {'angle': rot, 'axis': 'y', 'origin': c}
    return e


SOIL_SIDE, SOIL_TOP = [8, 8, 16, 9], [8, 8, 16, 16]
EGG_SIDE_L, EGG_TOP = [0, 0, 3, 7], [0, 0, 3, 3]
elements = [
    box([3, 0, 3], [13, 0.5, 13], SOIL_SIDE, SOIL_TOP),               # the scrape
    box([3, 0.5, 3], [13, 1, 4], SOIL_SIDE, [8, 8, 16, 9]),            # its low rim of kicked-up soil
    box([3, 0.5, 12], [13, 1, 13], SOIL_SIDE, [8, 10, 16, 11]),
    # four small elongated eggs in two pairs, deep in the sand (only the tops show: buried against the heat)
    box([4.75, 0.25, 5.0], [6.5, 3.5, 6.75], EGG_SIDE_L, EGG_TOP, 22.5),
    box([7.0, 0.25, 4.75], [8.75, 3.25, 6.5], EGG_SIDE_L, EGG_TOP, 22.5),
    box([7.75, 0.25, 9.25], [9.5, 3.5, 11.0], EGG_SIDE_L, EGG_TOP, -22.5),
    box([10.0, 0.25, 8.75], [11.75, 3.25, 10.5], EGG_SIDE_L, EGG_TOP, -22.5),
]
for name, tex in (('segisaurus_egg', 'segisaurus_egg'), ('segisaurus_egg_hatch1', 'segisaurus_egg_slightly_cracked'),
                  ('segisaurus_egg_hatch2', 'segisaurus_egg_very_cracked')):
    model = {'parent': 'minecraft:block/block', 'ambientocclusion': False,
             'textures': {'particle': f'prehistoricreborn:block/{tex}', 'egg': f'prehistoricreborn:block/{tex}'},
             'elements': elements}
    with open(os.path.join(MODELS, name + '.json'), 'w') as f:
        json.dump(model, f, indent=2)
        f.write('\n')


def w(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


w(os.path.join(ASSETS, 'blockstates', 'segisaurus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/segisaurus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/segisaurus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/segisaurus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'segisaurus_egg.json'), {'parent': 'prehistoricreborn:block/segisaurus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'segisaurus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'segisaurus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:segisaurus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('segisaurus clutch textures, models, blockstate and loot table written')
