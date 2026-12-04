"""Leptictidium EMBRYO PODS (a mammal: like the Smilodon's, the lab grows the young in artificial wombs - small,
egg-shaped pods of frosted glass with warm amber fluid inside and the curled-up pup, its long tail wrapped round it,
showing through): three small pods nestled in a bed of Messel leaf litter (brown and olive dead leaves, a little moss);
16 x 16: the pod is the top-left quarter, the litter fills the rest - plus the three block models (fresh, slightly and
very cracked: the pods crazing as the pups stir), the blockstate, the item models and the block loot table.
usage (from the repository root): python tools/item_art/leptictidium_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1985)       # (L. nasutum: Storch & Lister, 1985)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
for y in range(16):                       # the leaf litter: dead leaves, browns and olives, a little moss
    for x in range(16):
        g = rng.random()
        leaf = [np.array([120, 84, 48]), np.array([146, 104, 56]), np.array([98, 92, 52]), np.array([84, 60, 38])][(x * 3 + y * 5 + int(g * 3)) % 4]
        c = leaf * (0.78 + 0.35 * g)
        if rng.random() < 0.08:
            c = np.array([92, 116, 60]) * (0.85 + 0.25 * g)          # moss
        base[y, x] = c
# the pod: frosted glass, the amber fluid, the curled pup (a dark comma with its tail round it)
yy, xx = np.mgrid[0:8, 0:8]
fluid = np.clip(1.0 - np.sqrt(((xx - 3.5) / 3.6) ** 2 + ((yy - 3.6) / 3.9) ** 2), 0, 1)
pup = np.clip(1.0 - np.sqrt(((xx - 3.3) / 1.7) ** 2 + ((yy - 3.8) / 1.5) ** 2), 0, 1)
ring = np.abs(np.sqrt(((xx - 3.5) / 2.4) ** 2 + ((yy - 3.8) / 2.2) ** 2) - 1.0) < 0.25
glass = np.array([200, 216, 222]) * (0.92 + 0.1 * rng.random((8, 8)))[..., None]
amber = np.array([212, 150, 70])
shell = glass * (1 - 0.8 * fluid[..., None]) + amber * 0.8 * fluid[..., None]
shell = shell * (1 - 0.6 * pup[..., None]) + np.array([104, 70, 44]) * 0.6 * pup[..., None]
shell[ring & (yy > 3)] = shell[ring & (yy > 3)] * 0.7 + np.array([90, 60, 38]) * 0.3     # the tail wrapped round
shell[1, 1] = shell[1, 2] = shell[2, 1] = np.array([240, 246, 250])                    # the glassy highlight
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 4), (2, 4), (3, 5), (4, 5)],
    '_very_cracked': [(1, 4), (2, 4), (3, 5), (4, 5), (5, 6), (6, 6), (2, 1), (3, 2), (4, 2), (5, 1), (6, 3)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([70, 52, 36])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'leptictidium_egg{suffix}.png'))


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


LITTER_SIDE, LITTER_TOP = [8, 8, 16, 10], [8, 8, 16, 16]
POD_SIDE, POD_TOP = [0, 0, 7, 7], [1, 1, 6, 6]
POD_END = [2, 2, 5, 5]
elements = [box([3.5, 0, 3.5], [12.5, 0.75, 12.5], LITTER_SIDE, LITTER_TOP)]       # the bed of leaf litter
# three small pods lying in it, slightly tipped (a narrower collar each end, the body between)
for i, (cx, cz, rot) in enumerate(((6.0, 6.25, 22.5), (10.0, 7.0, -22.5), (7.75, 10.25, 0))):
    elements.append(box([cx - 1.25, 0.75, cz - 1.0], [cx + 1.25, 3.5, cz + 1.0], POD_SIDE, POD_TOP, rot))
    elements.append(box([cx - 0.75, 3.5, cz - 0.6], [cx + 0.75, 4.0, cz + 0.6], POD_SIDE, POD_END, rot))
    elements.append(box([cx - 1.75, 1.25, cz - 0.75], [cx + 1.75, 3.0, cz + 0.75], POD_SIDE, POD_END, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('leptictidium_egg', 'leptictidium_egg'), ('leptictidium_egg_hatch1', 'leptictidium_egg_slightly_cracked'),
                  ('leptictidium_egg_hatch2', 'leptictidium_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'leptictidium_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/leptictidium_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/leptictidium_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/leptictidium_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'leptictidium_egg.json'), {'parent': 'prehistoricreborn:block/leptictidium_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'leptictidium_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'leptictidium_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:leptictidium_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
# what a dead one leaves: now and then a little bone, and a rabbit hide's worth of fur, rarely
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'entities', 'leptictidium.json'), {
    'type': 'minecraft:entity',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone_meal',
                                        'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]},
              {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:rabbit_hide'}],
               'conditions': [{'condition': 'minecraft:random_chance', 'chance': 0.25}]}]})
print('leptictidium embryo pods: textures, models, blockstate, item models and loot tables written')
