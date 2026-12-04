"""Zhenyuanopterus clutch textures, block models, blockstate, item models and loot table: two soft, leathery pterosaur
eggs (pliable shells, as the Hamipterus and Darwinopterus eggs show: pale buff, dimpled and a little wrinkled) lying on
their sides in a scrape of lake-shore sand and pale pebbles (the Yixian lake beds) - 16 x 16: the shell is the top-left
quarter, the sand fills the rest - plus the three block models (fresh, slightly and very cracked).
usage (from the repository root): python tools/item_art/zhenyuanopterus_items.py"""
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
rng = np.random.default_rng(2010)          # (Lu Junchang named Zhenyuanopterus in 2010)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# the scrape: damp lake-shore sand, a few pale pebbles and dark grains of volcanic ash
for y in range(16):
    for x in range(16):
        g = rng.random()
        grit = np.array([170, 156, 124]) * (0.75 + 0.3 * g)
        r = rng.random()
        if r < 0.1:
            grit = np.array([210, 204, 188]) * (0.9 + 0.12 * g)           # a pale pebble
        elif r < 0.18:
            grit = np.array([86, 82, 76]) * (0.9 + 0.2 * g)               # ash grains
        base[y, x] = grit
# the shell: pale grey-cream, soft and leathery - dimpled, with faint wrinkles, a soft highlight
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.03 - 0.03 * y + 0.03 * math.sin(x * 1.7 + y * 0.9)
        shell[y, x] = np.array([230, 218, 186]) * g
dimples = rng.random((8, 8)) > 0.78
shell[dimples] *= 0.88
for x in range(8):                                                    # a faint wrinkle across it
    shell[3 + (x // 3) % 2, x] *= 0.93
shell[1, 1] = shell[1, 2] = np.array([246, 238, 214])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(2, 3), (3, 3), (3, 4), (4, 5)],
    '_very_cracked': [(2, 3), (3, 3), (3, 4), (4, 5), (5, 5), (5, 6), (1, 5), (2, 6), (4, 1), (5, 2), (6, 2)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([120, 104, 80])                         # (a leathery shell splits rather than shatters)
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'zhenyuanopterus_egg{suffix}.png'))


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
elements = [box([3.5, 0, 3.5], [12.5, 0.5, 12.5], GRIT_SIDE, GRIT_TOP)]        # the scrape
# two eggs lying on their sides, side by side (a long middle box, rounded off by two shorter, slimmer ones)
for cx, cz, rot in ((6.4, 7.2, 22.5), (9.6, 9.0, -22.5)):
    elements.append(box([cx - 1.25, 0.5, cz - 2.1], [cx + 1.25, 3.0, cz + 2.1], EGG_SIDE, EGG_TOP, rot))
    elements.append(box([cx - 0.9, 0.75, cz - 2.75], [cx + 0.9, 2.75, cz - 2.1], EGG_END, EGG_END, rot))
    elements.append(box([cx - 0.9, 0.75, cz + 2.1], [cx + 0.9, 2.75, cz + 2.75], EGG_END, EGG_END, rot))
    elements.append(box([cx - 0.9, 3.0, cz - 1.6], [cx + 0.9, 3.4, cz + 1.6], EGG_END, EGG_END, rot))
for e in elements:                                                    # (rounded to quarter pixels)
    e['from'] = [round(v * 4) / 4 for v in e['from']]
    e['to'] = [round(v * 4) / 4 for v in e['to']]
    if 'rotation' in e:
        e['rotation']['origin'] = [round(v * 4) / 4 for v in e['rotation']['origin']]
for name, tex in (('zhenyuanopterus_egg', 'zhenyuanopterus_egg'), ('zhenyuanopterus_egg_hatch1', 'zhenyuanopterus_egg_slightly_cracked'),
                  ('zhenyuanopterus_egg_hatch2', 'zhenyuanopterus_egg_very_cracked')):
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


w(os.path.join(ASSETS, 'blockstates', 'zhenyuanopterus_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/zhenyuanopterus_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/zhenyuanopterus_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/zhenyuanopterus_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'zhenyuanopterus_egg.json'), {'parent': 'prehistoricreborn:block/zhenyuanopterus_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'zhenyuanopterus_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'zhenyuanopterus_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:zhenyuanopterus_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
print('zhenyuanopterus clutch textures, models, blockstate and loot table written')
