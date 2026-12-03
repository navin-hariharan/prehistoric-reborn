"""Protoceratops clutch textures, block models, blockstate, item models and loot table: a ring of elongated,
SOFT-SHELLED eggs (Norell et al. 2020: Protoceratops' eggs had a thin, leathery, unmineralised shell, like a turtle's or a
lizard's - buried in the sand to keep from drying out) half buried in a low mound of pale Gobi sand (16 x 16; the
leathery shell is the top-left quarter, the sand fills the rest), plus the three block models (fresh, slightly and
very cracked - a soft shell splits and tears rather than cracking).
usage (from the repository root): python tools/item_art/protoceratops_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1922)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the mound: pale Gobi sand, grainy, with a few darker and rusty grains
for y in range(16):
    for x in range(16):
        g = rng.random()
        sand = np.array([222, 200, 152]) * (0.86 + 0.18 * g)
        if rng.random() < 0.1:
            sand = np.array([176, 128, 86]) * (0.9 + 0.15 * g)           # a rusty grain
        if rng.random() < 0.06:
            sand = np.array([150, 138, 112]) * (0.9 + 0.1 * g)           # a grey grit
        base[y, x] = sand
# the shell: leathery, dull off-white with a grey-green cast (no gloss: it is soft), faintly wrinkled
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.0 - 0.03 * y + 0.04 * np.sin(x * 1.7 + y * 2.9)
        shell[y, x] = np.array([214, 210, 190]) * g
wr = rng.random((8, 8)) > 0.8
shell[wr] = shell[wr] * 0.9                                               # wrinkles in the soft shell
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 3), (2, 3), (3, 4), (4, 4)],
    '_very_cracked': [(1, 3), (2, 3), (3, 4), (4, 4), (5, 4), (6, 3), (2, 5), (3, 6), (4, 2), (5, 1), (1, 5)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([96, 88, 70])                                # a split in the leathery shell
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'protoceratops_egg{suffix}.png'))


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


SAND_SIDE, SAND_TOP = [8, 8, 16, 10], [8, 8, 16, 16]
EGG_SIDE, EGG_TOP = [0, 0, 3, 6], [0, 0, 3, 3]
elements = [
    box([2, 0, 2], [14, 1.0, 14], SAND_SIDE, SAND_TOP),                # the low mound of sand
    box([4, 1.0, 4], [12, 1.75, 12], SAND_SIDE, [8, 8, 16, 16]),       # its crown
    # a ring of elongated eggs standing on end, half buried, round the centre of the mound
    box([4.5, 1.0, 7], [6.5, 4.75, 9], EGG_SIDE, EGG_TOP),
    box([9.5, 1.0, 7], [11.5, 4.75, 9], EGG_SIDE, EGG_TOP),
    box([7, 1.0, 4.5], [9, 4.75, 6.5], EGG_SIDE, EGG_TOP),
    box([7, 1.0, 9.5], [9, 4.75, 11.5], EGG_SIDE, EGG_TOP),
    box([5.5, 1.0, 5.25], [7.25, 4.25, 7.0], EGG_SIDE, EGG_TOP, 22.5),
    box([8.75, 1.0, 9.0], [10.5, 4.25, 10.75], EGG_SIDE, EGG_TOP, 22.5),
]
for name, tex in (('protoceratops_egg', 'protoceratops_egg'), ('protoceratops_egg_hatch1', 'protoceratops_egg_slightly_cracked'),
                  ('protoceratops_egg_hatch2', 'protoceratops_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'protoceratops_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/protoceratops_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/protoceratops_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/protoceratops_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'protoceratops_egg.json'), {'parent': 'prehistoricreborn:block/protoceratops_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'protoceratops_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'protoceratops_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:protoceratops_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('protoceratops clutch textures, models, blockstate and loot table written')
