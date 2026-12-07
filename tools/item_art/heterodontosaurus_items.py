"""Heterodontosaurus clutch textures, block models, blockstate, item models and loot table: elongated, buff eggs speckled brown,
finely pitted, set upright in a tight ring with the narrow end down in a scrape of the red Elliot earth
(the way small ornithopods of its family laid their clutches) - 16 x 16: the shell is the top-left quarter, the
earth and ferns fill the rest - plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/heterodontosaurus_items.py"""
import json
import math
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'shared', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1962)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: dark, crumbly earth with a few green fern pinnae pressed into it
for y in range(16):
    for x in range(16):
        g = rng.random()
        soil = np.array([150, 82, 56]) * (0.72 + 0.4 * g)
        if rng.random() < 0.1:
            soil = np.array([136, 108, 76]) * (0.9 + 0.15 * g)           # a lighter crumb
        if (x - y) % 6 == 0 and y > 8 or (x + y) % 7 == 0 and x > 9:
            soil = np.array([74, 118, 58]) * (0.85 + 0.25 * g)            # fern pinnae
        base[y, x] = soil
# the shell: pale cream, a little darker at the narrow lower end, finely pitted, a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.04 - 0.035 * y + 0.02 * math.sin(x * 2.1)
        shell[y, x] = np.array([222, 200, 170]) * g
pits = rng.random((8, 8)) > 0.8
shell[pits] *= 0.72
shell[1, 1] = shell[2, 1] = np.array([246, 240, 224])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 3), (2, 3), (3, 4), (4, 4)],
    '_very_cracked': [(1, 3), (2, 3), (3, 4), (4, 4), (5, 5), (6, 5), (2, 6), (3, 6), (4, 2), (5, 1), (1, 6)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([92, 78, 60])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'heterodontosaurus_egg{suffix}.png'))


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
EGG_SIDE, EGG_TOP = [0, 0, 3, 7], [0, 0, 3, 3]
EGG_TIP = [0, 6, 2, 8]
elements = [box([3, 0, 3], [13, 0.5, 13], SOIL_SIDE, SOIL_TOP)]      # the scrape
# a ring of six eggs standing upright, narrow end down (a slimmer base box, then the body)
for i in range(6):
    a = i * math.pi / 3 + 0.3
    cx, cz = 8 + 3.1 * math.cos(a), 8 + 3.1 * math.sin(a)
    rot = [-22.5, 0, 22.5, 0, -22.5, 22.5][i]
    elements.append(box([cx - 0.75, 0.5, cz - 0.75], [cx + 0.75, 1.5, cz + 0.75], EGG_SIDE, EGG_TIP, rot))
    elements.append(box([cx - 1.1, 1.5, cz - 1.1], [cx + 1.1, 5.5, cz + 1.1], EGG_SIDE, EGG_TOP, rot))
    elements.append(box([cx - 0.8, 5.5, cz - 0.8], [cx + 0.8, 6.0, cz + 0.8], EGG_SIDE, EGG_TIP, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('heterodontosaurus_egg', 'heterodontosaurus_egg'), ('heterodontosaurus_egg_hatch1', 'heterodontosaurus_egg_slightly_cracked'),
                  ('heterodontosaurus_egg_hatch2', 'heterodontosaurus_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'heterodontosaurus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/heterodontosaurus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/heterodontosaurus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/heterodontosaurus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'heterodontosaurus_egg.json'), {'parent': 'prehistoricreborn:block/heterodontosaurus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'heterodontosaurus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'heterodontosaurus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:heterodontosaurus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('heterodontosaurus clutch textures, models, blockstate and loot table written')
