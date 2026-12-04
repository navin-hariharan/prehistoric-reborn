"""Beelzebufo SPAWN (a frog lays no shelled eggs: a low clutch of big jelly-coated eggs, laid in the water): the block
textures - a clear, faintly green jelly with the dark eggs in it, each with its pale vegetal half and a ring of clear
jelly round it; as it "cracks" (develops) the eggs lengthen into curled embryos and then into wriggling tadpoles with
tails, the jelly swelling and clearing - the three block models (a flat, lumpy jelly mass, the eggs bulging from its top
and sides; swollen in the later stages), the blockstate, the item models and the loot tables.
usage (from the repository root): python tools/item_art/beelzebufo_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
RES = os.path.join(ROOT, 'src', 'main', 'resources')
ASSETS = os.path.join(RES, 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(2008)       # (B. ampinga: Evans, Jones & Krause, 2008)

yy, xx = np.mgrid[0:16, 0:16]
grain = rng.random((16, 16))
# the eggs on a jittered 4 px grid (one per cell)
EGGS = []
for cy in range(2, 16, 4):
    for cx in range(2 + (cy // 4) % 2, 16, 4):
        EGGS.append((cy + rng.uniform(-0.6, 0.6), cx + rng.uniform(-0.6, 0.6), rng.uniform(0, 2 * np.pi)))


def stage(k):
    """k 0 fresh eggs .. 1 curled embryos .. 2 tadpoles with tails."""
    jelly = np.array([168, 196, 168]) * (0.86 + 0.16 * grain[..., None]) + 18 * k     # it clears as it swells
    img = jelly.copy()
    for (cy, cx, a) in EGGS:
        d = np.hypot(yy + 0.5 - cy, xx + 0.5 - cx)
        img[(d < 1.9) & (d >= 1.2)] = img[(d < 1.9) & (d >= 1.2)] * 0.92 + 14       # the clear capsule round each egg
        if k == 0:
            egg = d < 1.2
            img[egg] = np.array([40, 38, 34])
            pale = egg & (yy + 0.5 > cy + 0.2)
            img[pale] = np.array([150, 142, 112])                                    # the pale vegetal half
        else:
            # an elongated embryo (k 1) / a tadpole with its tail (k 2) along direction a
            ux, uy = np.cos(a), np.sin(a)
            along = (xx + 0.5 - cx) * ux + (yy + 0.5 - cy) * uy
            across = -(xx + 0.5 - cx) * uy + (yy + 0.5 - cy) * ux
            head = np.hypot(along + 0.4, across) < (0.95 if k == 1 else 1.1)
            tail = (along > 0.0) & (along < (1.2 if k == 1 else 2.4)) & (np.abs(across - 0.35 * np.sin(along * 2.2)) < 0.45)
            img[head | tail] = np.array([34, 32, 28])
    shine = (grain > 0.9)
    img[shine] = img[shine] * 0.6 + np.array([250, 252, 246]) * 0.4                   # wet highlights
    return np.clip(img, 0, 255)


for k, suffix in enumerate(('', '_slightly_cracked', '_very_cracked')):
    img = stage(k)
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([img, a], 2).astype(np.uint8), 'RGBA').save(os.path.join(TEX, f'beelzebufo_egg{suffix}.png'))


# ---------------------------------------------------------------- models
def box(frm, to, uv_side, uv_top):
    faces = {d: {'uv': uv_side, 'texture': '#egg'} for d in ('north', 'south', 'east', 'west')}
    faces['up'] = {'uv': uv_top, 'texture': '#egg'}
    faces['down'] = {'uv': uv_top, 'texture': '#egg'}
    return {'from': [round(v * 4) / 4 for v in frm], 'to': [round(v * 4) / 4 for v in to], 'faces': faces}


def clutch(swell):
    """The flat jelly mass (2 px), the eggs bulging out of its top in lumps; swollen as they develop."""
    s = swell
    els = [box([1.5, 0, 1.5], [14.5, 1.5 + s, 14.5], [1, 0, 15, 2], [1, 1, 15, 15]),
           box([3, 1.5 + s, 3], [13, 2.5 + s, 13], [2, 4, 14, 5], [3, 3, 13, 13])]
    for i, (cx, cz) in enumerate(((4.5, 5), (8, 4), (11.5, 5.5), (5, 9), (9, 8.5), (12, 10), (6.5, 12), (10, 12.25))):
        r = 1.5 + 0.25 * (i % 2) + 0.25 * s
        h = 1.5 + 0.5 * ((i * 7) % 3) / 2 + s
        els.append(box([cx - r, 1.5, cz - r], [cx + r, 1.5 + h + 1.0, cz + r], [cx - r, 6, cx + r, 8], [cx - r, cz - r, cx + r, cz + r]))
    return els


for name, tex, swell in (('beelzebufo_egg', 'beelzebufo_egg', 0.0), ('beelzebufo_egg_hatch1', 'beelzebufo_egg_slightly_cracked', 0.5),
                         ('beelzebufo_egg_hatch2', 'beelzebufo_egg_very_cracked', 1.0)):
    model = {'parent': 'minecraft:block/block', 'ambientocclusion': False,
             'textures': {'particle': f'prehistoricreborn:block/{tex}', 'egg': f'prehistoricreborn:block/{tex}'},
             'elements': clutch(swell)}
    with open(os.path.join(MODELS, name + '.json'), 'w') as f:
        json.dump(model, f, indent=2)
        f.write('\n')


def w(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(data, f, indent=2)
        f.write('\n')


w(os.path.join(ASSETS, 'blockstates', 'beelzebufo_egg.json'), {'variants': {
    'hatch=0': {'model': 'prehistoricreborn:block/beelzebufo_egg'},
    'hatch=1': {'model': 'prehistoricreborn:block/beelzebufo_egg_hatch1'},
    'hatch=2': {'model': 'prehistoricreborn:block/beelzebufo_egg_hatch2'}}})
w(os.path.join(ASSETS, 'models', 'item', 'beelzebufo_egg.json'), {'parent': 'prehistoricreborn:block/beelzebufo_egg'})
w(os.path.join(ASSETS, 'models', 'item', 'beelzebufo_spawn_egg.json'), {'parent': 'minecraft:item/template_spawn_egg'})
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'blocks', 'beelzebufo_egg.json'), {
    'type': 'minecraft:block',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'prehistoricreborn:beelzebufo_egg'}],
               'conditions': [{'condition': 'minecraft:match_tool', 'predicate': {'predicates': {'minecraft:enchantments': [
                   {'enchantments': 'minecraft:silk_touch', 'levels': {'min': 1}}]}}}]}]})
# what a dead one leaves: its slime (the mucus of its skin), now and then a little bone
w(os.path.join(RES, 'data', 'prehistoricreborn', 'loot_table', 'entities', 'beelzebufo.json'), {
    'type': 'minecraft:entity',
    'pools': [{'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:slime_ball',
                                        'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 2}}]}]},
              {'rolls': 1, 'entries': [{'type': 'minecraft:item', 'name': 'minecraft:bone_meal',
                                        'functions': [{'function': 'minecraft:set_count', 'count': {'type': 'minecraft:uniform', 'min': 0, 'max': 1}}]}]}]})
print('beelzebufo spawn: textures, models, blockstate, item models and loot tables written')
