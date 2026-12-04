"""Dodo nest textures, block models, blockstate, item models and loot tables: a single big white egg (Francois Cauche,
1651: the dodo "lays one white egg, the size of a halfpenny roll") in a shallow ground nest of dry grass and palm-leaf
strips - 16 x 16: the shell is the top-left quarter, the grass and leaf strips fill the rest - plus the three block
models (fresh, slightly and very cracked), and the animal's own loot table (feathers, a chicken-like drumstick, a bone
now and then). usage (from the repository root): python tools/item_art/dodo_items.py"""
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
rng = np.random.default_rng(1662)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the nest: dry, straw-coloured grass with darker strips of palm leaf
for y in range(16):
    for x in range(16):
        g = rng.random()
        straw = np.array([184, 160, 102]) * (0.75 + 0.32 * g)
        if (x + 2 * y) % 5 == 0:
            straw = np.array([132, 116, 70]) * (0.85 + 0.25 * g)         # a darker blade
        if (3 * x - y) % 13 == 0 and y > 8:
            straw = np.array([96, 104, 58]) * (0.85 + 0.25 * g)          # a strip of palm leaf
        base[y, x] = straw
# the shell: chalky white, faintly creamy, a few pale buff flecks, a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.02 - 0.02 * y + 0.015 * math.sin(x * 1.3)
        shell[y, x] = np.array([236, 232, 220]) * g
speck = rng.random((8, 8)) > 0.88
shell[speck] = shell[speck] * np.array([0.95, 0.9, 0.82])
shell[1, 1] = shell[2, 1] = np.array([252, 250, 244])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(2, 2), (3, 3), (4, 3), (5, 4)],
    '_very_cracked': [(2, 2), (3, 3), (4, 3), (5, 4), (6, 4), (1, 5), (2, 5), (3, 6), (4, 1), (5, 1), (6, 6)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([120, 112, 96])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'dodo_egg{suffix}.png'))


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


NEST_SIDE, NEST_TOP = [8, 8, 16, 10], [8, 8, 16, 16]
EGG_SIDE, EGG_TOP = [0, 0, 6, 7], [0, 0, 6, 6]
EGG_TIP = [1, 1, 5, 5]
elements = [box([2, 0, 2], [14, 0.5, 14], NEST_SIDE, NEST_TOP)]              # the floor of the nest
# the rim: a ring of grass bundles and leaf strips, a little higher at the back
for i in range(10):
    a = i * 2 * math.pi / 10
    cx, cz = 8 + 5.0 * math.cos(a), 8 + 5.0 * math.sin(a)
    h = 2.0 + 0.5 * (i % 3)
    elements.append(box([cx - 1.25, 0.5, cz - 1.25], [cx + 1.25, h, cz + 1.25], NEST_SIDE, NEST_TOP, [-22.5, 0, 22.5, 0, -22.5][i % 5]))
# the one big egg, lying a little on its side in the middle: a broad body, a narrower cap
elements.append(box([5.5, 0.5, 5.75], [10.5, 5.0, 10.25], EGG_SIDE, EGG_TOP, 22.5))
elements.append(box([6.25, 5.0, 6.5], [9.75, 6.5, 9.5], EGG_SIDE, EGG_TIP, 22.5))
elements.append(box([6.0, 0.25, 6.25], [10.0, 0.5, 9.75], EGG_SIDE, EGG_TIP, 22.5))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('dodo_egg', 'dodo_egg'), ('dodo_egg_hatch1', 'dodo_egg_slightly_cracked'),
                  ('dodo_egg_hatch2', 'dodo_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'dodo_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/dodo_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/dodo_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/dodo_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'dodo_egg.json'), {'parent': 'prehistoricreborn:block/dodo_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'dodo_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'dodo_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:dodo_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'entities', 'dodo.json'), {
    'type': 'minecraft:entity',
    'pools': [
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:feather', 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]},
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:chicken', 'functions': [
            {'function': 'minecraft:furnace_smelt', 'conditions': [{'condition': 'minecraft:entity_properties', 'entity': 'this',
                                                                  'predicate': {'flags': {'is_on_fire': True}}}]}]}]},
        {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone', 'functions': [
            {'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]})
print('dodo nest textures, models, blockstate and loot tables written')
