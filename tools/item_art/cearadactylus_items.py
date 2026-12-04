"""Cearadactylus clutch textures, block models, blockstate, item models and loot table: two pliable, leathery pterosaur
eggs (pale cream with a faint buff speckling, dimpled) lying on their sides on a rough platform of twigs, reed stems and
sandy grit - a nest on a treetop or a cliff ledge by the lagoon - 16 x 16: the shell is the top-left quarter, the nest
fills the rest - plus the three block models (fresh, slightly and very cracked). Bigger eggs than the Cearadactylus's.
usage (from the repository root): python tools/item_art/cearadactylus_items.py"""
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
rng = np.random.default_rng(1985)          # (Cearadactylus atrox was named in 1985)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the nest: sandy grit with twigs and reed stems laid across it (dark brown sticks, pale dry reeds)
for y in range(16):
    for x in range(16):
        g = rng.random()
        nest = np.array([182, 160, 120]) * (0.72 + 0.3 * g)                # sandy grit
        if (x + 2 * y) % 7 == 0 or (2 * x - y) % 9 == 0:
            nest = np.array([92, 66, 42]) * (0.85 + 0.25 * g)             # a twig
        elif (x - y) % 11 == 0:
            nest = np.array([206, 192, 140]) * (0.9 + 0.15 * g)           # a dry reed stem
        base[y, x] = nest
# the shell: pale cream, soft and leathery - dimpled, with a faint buff speckling and a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.03 - 0.03 * y + 0.03 * math.sin(x * 1.5 + y * 1.1)
        shell[y, x] = np.array([232, 224, 200]) * g
dimples = rng.random((8, 8)) > 0.8
shell[dimples] *= 0.9
speck = rng.random((8, 8)) > 0.85
shell[speck] = shell[speck] * 0.6 + np.array([170, 134, 92]) * 0.4
shell[1, 1] = shell[1, 2] = np.array([246, 242, 228])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(2, 3), (3, 3), (3, 4), (4, 5)],
    '_very_cracked': [(2, 3), (3, 3), (3, 4), (4, 5), (5, 5), (5, 6), (1, 5), (2, 6), (4, 1), (5, 2), (6, 2)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([118, 98, 74])                         # (a leathery shell splits rather than shatters)
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'cearadactylus_egg{suffix}.png'))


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


GRIT_SIDE, GRIT_TOP = [8, 8, 16, 10], [8, 8, 16, 16]
EGG_SIDE, EGG_TOP = [0, 0, 6, 3], [0, 0, 6, 4]
EGG_END = [0, 4, 3, 7]
elements = [box([2.5, 0, 2.5], [13.5, 0.75, 13.5], GRIT_SIDE, GRIT_TOP)]        # the nest platform
# two eggs lying on their sides, side by side (a long middle box, rounded off by two shorter, slimmer ones)
for cx, cz, rot in ((6.1, 7.0, 22.5), (9.9, 9.2, -22.5)):
    elements.append(box([cx - 1.6, 0.75, cz - 2.6], [cx + 1.6, 3.9, cz + 2.6], EGG_SIDE, EGG_TOP, rot))
    elements.append(box([cx - 1.15, 1.1, cz - 3.4], [cx + 1.15, 3.55, cz - 2.6], EGG_END, EGG_END, rot))
    elements.append(box([cx - 1.15, 1.1, cz + 2.6], [cx + 1.15, 3.55, cz + 3.4], EGG_END, EGG_END, rot))
    elements.append(box([cx - 1.15, 3.9, cz - 2.0], [cx + 1.15, 4.4, cz + 2.0], EGG_END, EGG_END, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('cearadactylus_egg', 'cearadactylus_egg'), ('cearadactylus_egg_hatch1', 'cearadactylus_egg_slightly_cracked'),
                  ('cearadactylus_egg_hatch2', 'cearadactylus_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'cearadactylus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/cearadactylus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/cearadactylus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/cearadactylus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'cearadactylus_egg.json'), {'parent': 'prehistoricreborn:block/cearadactylus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'cearadactylus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'cearadactylus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:cearadactylus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('cearadactylus clutch textures, models, blockstate and loot table written')
