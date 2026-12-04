"""Othnielia clutch textures, block models, blockstate, item models and loot tables: small, elongated, buff eggs with a
faintly speckled shell, laid in a loose spiral half-sunk in a sandy scrape strewn with conifer needles (the Morrison
floodplain's dry, sandy soil) - 16 x 16: the shell is the top-left quarter, the sand and needles fill the rest - plus
the three block models (fresh, slightly and very cracked), and the animal's own loot table (a bone now and then).
usage (from the repository root): python tools/item_art/othnielia_items.py"""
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
rng = np.random.default_rng(1877)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: pale, sandy soil with a few dark conifer needles lying across it
for y in range(16):
    for x in range(16):
        g = rng.random()
        soil = np.array([176, 148, 104]) * (0.78 + 0.3 * g)
        if rng.random() < 0.12:
            soil = np.array([138, 112, 78]) * (0.9 + 0.15 * g)           # a darker grain
        if (2 * x - y) % 9 == 0 and y > 8 or (x + 2 * y) % 11 == 0 and x > 9:
            soil = np.array([86, 70, 44]) * (0.85 + 0.25 * g)             # a fallen needle
        base[y, x] = soil
# the shell: warm buff, darker toward the narrow end, finely speckled, a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.04 - 0.03 * y + 0.02 * math.sin(x * 1.7)
        shell[y, x] = np.array([214, 196, 160]) * g
speck = rng.random((8, 8)) > 0.82
shell[speck] *= 0.78
shell[1, 1] = shell[2, 1] = np.array([238, 228, 204])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(2, 2), (3, 3), (4, 3), (5, 4)],
    '_very_cracked': [(2, 2), (3, 3), (4, 3), (5, 4), (6, 4), (1, 5), (2, 5), (3, 6), (4, 1), (5, 1), (6, 6)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([96, 80, 58])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'othnielia_egg{suffix}.png'))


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
elements = [box([2.5, 0, 2.5], [13.5, 0.5, 13.5], SOIL_SIDE, SOIL_TOP)]      # the sandy scrape
# a loose spiral of eight small eggs, tilted outward, half sunk in the sand (a low base box, the body, a small cap)
for i in range(8):
    a = i * 0.95 + 0.2
    r = 1.6 + 0.55 * i
    cx, cz = 8 + r * math.cos(a), 8 + r * math.sin(a)
    rot = [-22.5, 0, 22.5, -22.5, 0, 22.5, 0, -22.5][i]
    h = 3.5 if i % 3 else 4.0
    elements.append(box([cx - 0.9, 0.5, cz - 0.9], [cx + 0.9, 1.0 + h * 0.75, cz + 0.9], EGG_SIDE, EGG_TOP, rot))
    elements.append(box([cx - 0.6, 1.0 + h * 0.75, cz - 0.6], [cx + 0.6, 1.0 + h, cz + 0.6], EGG_SIDE, EGG_TIP, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('othnielia_egg', 'othnielia_egg'), ('othnielia_egg_hatch1', 'othnielia_egg_slightly_cracked'),
                  ('othnielia_egg_hatch2', 'othnielia_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'othnielia_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/othnielia_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/othnielia_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/othnielia_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'othnielia_egg.json'), {'parent': 'prehistoricreborn:block/othnielia_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'othnielia_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'othnielia_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:othnielia_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'entities', 'othnielia.json'), {
    'type': 'minecraft:entity',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone', 'functions': [
        {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]})
print('othnielia clutch textures, models, blockstate and loot tables written')
