"""Microraptor clutch textures, block models, blockstate, item models and loot table: three small, glossy blue-green eggs
(the colour found in the eggshell of its cousins the oviraptorids - Wiemann et al. 2018), faintly flecked, in a little
cup of twigs and moss (16 x 16; the shell is the top-left quarter, the twig cup fills the rest), plus the three block
models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/microraptor_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(4120)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the cup: twigs (brown streaks, criss-crossed) with a little green moss
for y in range(16):
    for x in range(16):
        g = rng.random()
        twig = np.array([112, 82, 54]) * (0.75 + 0.35 * g)
        if (x + 2 * y) % 5 == 0 or (2 * x - y) % 7 == 0:
            twig = np.array([150, 116, 78]) * (0.9 + 0.15 * g)          # a lighter twig
        if rng.random() < 0.12:
            twig = np.array([86, 112, 60]) * (0.85 + 0.2 * g)            # moss
        base[y, x] = twig
# the shell: glossy blue-green, paler toward the top, with a few faint dark flecks and a highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.08 - 0.04 * y + 0.025 * np.sin(x * 2.3)
        shell[y, x] = np.array([128, 186, 176]) * g
spots = rng.random((8, 8)) > 0.88
shell[spots] = np.array([84, 118, 110])
shell[1, 1] = shell[1, 2] = np.array([214, 240, 232])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 2), (2, 3), (3, 3), (4, 4)],
    '_very_cracked': [(1, 2), (2, 3), (3, 3), (4, 4), (5, 4), (6, 5), (2, 5), (3, 6), (5, 2), (6, 1), (1, 5)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([40, 58, 54])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'microraptor_egg{suffix}.png'))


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
    box([4, 0, 4], [12, 0.5, 12], SOIL_SIDE, SOIL_TOP),               # the floor of the cup
    box([4, 0.5, 4], [12, 1.75, 5], SOIL_SIDE, [8, 8, 16, 9]),         # its woven rim of twigs
    box([4, 0.5, 11], [12, 1.75, 12], SOIL_SIDE, [8, 10, 16, 11]),
    box([4, 0.5, 5], [5, 1.75, 11], SOIL_SIDE, [8, 12, 9, 16]),
    box([11, 0.5, 5], [12, 1.75, 11], SOIL_SIDE, [10, 12, 11, 16]),
    # three small eggs leaning together in the cup
    box([5.5, 0.5, 5.5], [7.5, 3.5, 7.5], EGG_SIDE, EGG_TOP, 22.5),
    box([8.5, 0.5, 5.75], [10.5, 3.5, 7.75], EGG_SIDE, EGG_TOP, -22.5),
    box([7, 0.5, 8.5], [9, 3.5, 10.5], EGG_SIDE, EGG_TOP),
]
for name, tex in (('microraptor_egg', 'microraptor_egg'), ('microraptor_egg_hatch1', 'microraptor_egg_slightly_cracked'),
                  ('microraptor_egg_hatch2', 'microraptor_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'microraptor_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/microraptor_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/microraptor_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/microraptor_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'microraptor_egg.json'), {'parent': 'prehistoricreborn:block/microraptor_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'microraptor_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'microraptor_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:microraptor_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('microraptor clutch textures, models, blockstate and loot table written')
