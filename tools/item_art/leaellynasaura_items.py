"""Leaellynasaura clutch textures, block models, blockstate, item models and loot table: small, elongated eggs, a
bluish chalk-white speckled grey, set upright in a tight ring with the narrow end down in a scrape of dark earth with
moss and a dusting of frost (a polar spring nest; the way small ornithopods laid their clutches) - 16 x 16: the shell is the top-left quarter, the
earth and ferns fill the rest - plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/leaellynasaura_items.py"""
import json
import math
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1989)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: dark, crumbly earth with a few green fern pinnae pressed into it
for y in range(16):
    for x in range(16):
        g = rng.random()
        soil = np.array([104, 78, 54]) * (0.72 + 0.4 * g)
        if rng.random() < 0.1:
            soil = np.array([136, 108, 76]) * (0.9 + 0.15 * g)           # a lighter crumb
        if (x - y) % 6 == 0 and y > 8 or (x + y) % 7 == 0 and x > 9:
            soil = np.array([96, 118, 70]) * (0.85 + 0.25 * g)            # moss
        if rng.random() < 0.08:
            soil = np.array([220, 226, 232]) * (0.92 + 0.08 * g)          # frost
        base[y, x] = soil
# the shell: pale cream, a little darker at the narrow lower end, finely pitted, a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.04 - 0.035 * y + 0.02 * math.sin(x * 2.1)
        shell[y, x] = np.array([224, 226, 222]) * g
pits = rng.random((8, 8)) > 0.8
shell[pits] *= np.array([0.78, 0.8, 0.84])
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
        os.path.join(TEX, f'leaellynasaura_egg{suffix}.png'))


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
elements = [box([4, 0, 4], [12, 0.5, 12], SOIL_SIDE, SOIL_TOP)]      # the scrape
# a ring of six eggs standing upright, narrow end down (a slimmer base box, then the body)
for i in range(6):
    a = i * math.pi / 3 + 0.3
    cx, cz = 8 + 2.6 * math.cos(a), 8 + 2.6 * math.sin(a)
    rot = [-22.5, 0, 22.5, 0, -22.5, 22.5][i]
    elements.append(box([cx - 0.6, 0.5, cz - 0.6], [cx + 0.6, 1.5, cz + 0.6], EGG_SIDE, EGG_TIP, rot))
    elements.append(box([cx - 0.9, 1.5, cz - 0.9], [cx + 0.9, 4.75, cz + 0.9], EGG_SIDE, EGG_TOP, rot))
    elements.append(box([cx - 0.6, 4.75, cz - 0.6], [cx + 0.6, 5.25, cz + 0.6], EGG_SIDE, EGG_TIP, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('leaellynasaura_egg', 'leaellynasaura_egg'), ('leaellynasaura_egg_hatch1', 'leaellynasaura_egg_slightly_cracked'),
                  ('leaellynasaura_egg_hatch2', 'leaellynasaura_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'leaellynasaura_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/leaellynasaura_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/leaellynasaura_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/leaellynasaura_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'leaellynasaura_egg.json'), {'parent': 'prehistoricreborn:block/leaellynasaura_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'leaellynasaura_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'leaellynasaura_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:leaellynasaura_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('leaellynasaura clutch textures, models, blockstate and loot table written')
