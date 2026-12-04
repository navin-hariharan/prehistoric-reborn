"""Troodon clutch textures, block models, blockstate, item models and loot table: elongated, blue-grey eggs speckled
dark, standing on end in pairs (Troodon laid two at a time, the clutches of Egg Mountain, Montana) half sunk in a
dish-shaped nest of mud with a raised rim (16 x 16; the shell is the top-left quarter, the mud fills the rest), plus the
three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/troodon_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1856)       # (Leidy named Troodon in 1856)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: sandy soil, grainy, darker toward the hollow's middle
for y in range(16):
    for x in range(16):
        r = np.hypot(x - 11.5, y - 11.5) / 6.0
        g = rng.random()
        sand = np.array([126, 104, 82]) * (0.86 + 0.18 * g) * (0.82 + 0.18 * min(1.0, r))
        if rng.random() < 0.08:
            sand = np.array([112, 90, 64])                              # a pebble / a dark grain
        elif rng.random() < 0.07:
            sand = np.array([92, 74, 58])                               # a lump of dried mud
        base[y, x] = sand
# the shell: pale cream, a touch warmer toward the bottom, with fine brown speckles
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.05 - 0.035 * y + 0.025 * np.sin(x * 2.3)
        shell[y, x] = np.array([178, 190, 198]) * g
spots = rng.random((8, 8)) > 0.72
shell[spots] = np.array([70, 74, 86])                                   # dark speckles
shell[rng.random((8, 8)) > 0.9] = np.array([120, 104, 92])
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
        os.path.join(TEX, f'troodon_egg{suffix}.png'))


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
    box([2, 0, 2], [14, 0.5, 14], SOIL_SIDE, SOIL_TOP),               # the dish of mud
    box([2, 0.5, 2], [14, 1.5, 3], SOIL_SIDE, [8, 8, 16, 9]),          # its raised rim, all round
    box([2, 0.5, 13], [14, 1.5, 14], SOIL_SIDE, [8, 10, 16, 11]),
    box([2, 0.5, 3], [3, 1.5, 13], SOIL_SIDE, [8, 12, 16, 13]),
    box([13, 0.5, 3], [14, 1.5, 13], SOIL_SIDE, [8, 14, 16, 15]),
    # six elongated eggs in three pairs, half buried, standing nearly on end
    box([4.0, 0.25, 4.5], [6.0, 5.0, 6.5], EGG_SIDE_L, EGG_TOP, 22.5),
    box([6.25, 0.25, 4.25], [8.25, 4.75, 6.25], EGG_SIDE_L, EGG_TOP, 22.5),
    box([9.0, 0.25, 6.0], [11.0, 5.0, 8.0], EGG_SIDE_L, EGG_TOP, -22.5),
    box([10.0, 0.25, 8.5], [12.0, 4.75, 10.5], EGG_SIDE_L, EGG_TOP, -22.5),
    box([5.0, 0.25, 9.5], [7.0, 4.75, 11.5], EGG_SIDE_L, EGG_TOP, 0),
    box([7.25, 0.25, 10.25], [9.25, 5.0, 12.25], EGG_SIDE_L, EGG_TOP, 0),
]
for name, tex in (('troodon_egg', 'troodon_egg'), ('troodon_egg_hatch1', 'troodon_egg_slightly_cracked'),
                  ('troodon_egg_hatch2', 'troodon_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'troodon_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/troodon_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/troodon_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/troodon_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'troodon_egg.json'), {'parent': 'prehistoricreborn:block/troodon_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'troodon_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'troodon_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:troodon_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('troodon clutch textures, models, blockstate and loot table written')
