"""Microceratus clutch textures, block models, blockstate, item models and loot table: four small, oval, cream eggs
speckled and blotched brown (like the eggs of its relatives the small ceratopsians - Protoceratops' were soft-shelled
and pale), half buried in a shallow scrape of sandy soil and dry grass (16 x 16; the shell is the top-left quarter, the
scrape fills the rest), plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/microceratus_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1953)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: sandy soil with a few wisps of dry grass
for y in range(16):
    for x in range(16):
        g = rng.random()
        soil = np.array([186, 156, 110]) * (0.8 + 0.3 * g)
        if (x + 3 * y) % 7 == 0 and rng.random() < 0.6:
            soil = np.array([196, 178, 104]) * (0.9 + 0.15 * g)          # dry grass
        if rng.random() < 0.08:
            soil = np.array([132, 108, 76]) * (0.85 + 0.2 * g)           # a pebble
        base[y, x] = soil
# the shell: cream, paler toward the top, speckled and blotched brown, with a highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.06 - 0.035 * y + 0.02 * np.sin(x * 2.1)
        shell[y, x] = np.array([226, 212, 182]) * g
spots = rng.random((8, 8)) > 0.8
shell[spots] = np.array([128, 92, 60])
blotch = rng.random((8, 8)) > 0.93
shell[blotch] = np.array([96, 66, 42])
shell[1, 1] = shell[1, 2] = np.array([248, 242, 228])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 2), (2, 3), (3, 3), (4, 4)],
    '_very_cracked': [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5), (2, 5), (3, 6), (5, 2), (6, 1), (1, 5)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([70, 54, 40])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'microceratus_egg{suffix}.png'))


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


SOIL_SIDE, SOIL_TOP = [8, 8, 16, 10], [8, 8, 16, 16]
EGG_SIDE, EGG_TOP = [0, 0, 3, 5], [0, 0, 3, 3]
elements = [
    box([3.5, 0, 3.5], [12.5, 0.5, 12.5], SOIL_SIDE, SOIL_TOP),       # the floor of the scrape
    box([3.5, 0.5, 3.5], [12.5, 1.25, 4.5], SOIL_SIDE, [8, 8, 16, 9]),   # its low rim of heaped sand
    box([3.5, 0.5, 11.5], [12.5, 1.25, 12.5], SOIL_SIDE, [8, 10, 16, 11]),
    box([3.5, 0.5, 4.5], [4.5, 1.25, 11.5], SOIL_SIDE, [8, 12, 9, 16]),
    box([11.5, 0.5, 4.5], [12.5, 1.25, 11.5], SOIL_SIDE, [10, 12, 11, 16]),
    # four small oval eggs, half buried, standing on end in a ring
    box([5, 0.25, 5], [7, 3.25, 7], EGG_SIDE, EGG_TOP, 22.5),
    box([9, 0.25, 5.25], [11, 3.25, 7.25], EGG_SIDE, EGG_TOP, -22.5),
    box([5.25, 0.25, 9], [7.25, 3.25, 11], EGG_SIDE, EGG_TOP, -22.5),
    box([8.75, 0.25, 8.75], [10.75, 3.25, 10.75], EGG_SIDE, EGG_TOP, 22.5),
]
for name, tex in (('microceratus_egg', 'microceratus_egg'), ('microceratus_egg_hatch1', 'microceratus_egg_slightly_cracked'),
                  ('microceratus_egg_hatch2', 'microceratus_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'microceratus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/microceratus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/microceratus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/microceratus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'microceratus_egg.json'), {'parent': 'prehistoricreborn:block/microceratus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'microceratus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'microceratus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:microceratus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('microceratus clutch textures, models, blockstate and loot table written')
