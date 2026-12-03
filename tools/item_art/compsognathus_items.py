"""Compsognathus clutch textures, block models, blockstate, item models and loot table: three small, pale cream eggs
finely speckled with brown, half sunk in a shallow scrape of sandy soil (16 x 16; the shell is the top-left quarter,
the scrape fills the rest), plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/compsognathus_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(150)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: sandy soil, grainy, darker toward the hollow's middle
for y in range(16):
    for x in range(16):
        r = np.hypot(x - 11.5, y - 11.5) / 6.0
        g = rng.random()
        sand = np.array([176, 152, 112]) * (0.86 + 0.18 * g) * (0.82 + 0.18 * min(1.0, r))
        if rng.random() < 0.08:
            sand = np.array([120, 98, 70])                              # a pebble / a dark grain
        base[y, x] = sand
# the shell: pale cream, a touch warmer toward the bottom, with fine brown speckles
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.05 - 0.035 * y + 0.025 * np.sin(x * 2.3)
        shell[y, x] = np.array([232, 222, 196]) * g
spots = rng.random((8, 8)) > 0.78
shell[spots] = np.array([138, 104, 72])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 2), (2, 3), (3, 3), (4, 4)],
    '_very_cracked': [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5), (2, 5), (3, 6), (5, 2), (6, 1), (1, 5)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([60, 44, 32])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'compsognathus_egg{suffix}.png'))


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
EGG_SIDE, EGG_TOP = [0, 0, 3, 5], [0, 0, 3, 3]
elements = [
    box([3, 0, 3], [13, 0.5, 13], SOIL_SIDE, SOIL_TOP),               # the scrape
    box([3, 0.5, 3], [13, 1, 4], SOIL_SIDE, [8, 8, 16, 9]),            # its low rim of kicked-up soil
    box([3, 0.5, 12], [13, 1, 13], SOIL_SIDE, [8, 10, 16, 11]),
    # three small eggs, half buried, leaning together
    box([5, 0.25, 5], [7.25, 3.5, 7.25], EGG_SIDE, EGG_TOP, 22.5),
    box([8.5, 0.25, 5.5], [10.75, 3.5, 7.75], EGG_SIDE, EGG_TOP, -22.5),
    box([6.75, 0.25, 8.5], [9, 3.5, 10.75], EGG_SIDE, EGG_TOP),
]
for name, tex in (('compsognathus_egg', 'compsognathus_egg'), ('compsognathus_egg_hatch1', 'compsognathus_egg_slightly_cracked'),
                  ('compsognathus_egg_hatch2', 'compsognathus_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'compsognathus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/compsognathus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/compsognathus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/compsognathus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'compsognathus_egg.json'), {'parent': 'prehistoricreborn:block/compsognathus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'compsognathus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'compsognathus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:compsognathus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('compsognathus clutch textures, models, blockstate and loot table written')
