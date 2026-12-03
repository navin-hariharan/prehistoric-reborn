"""Oviraptor clutch textures and block models: long blue-green eggs with dark speckles lying in a ring in a low nest
of twigs (16 x 16; the shell is the top-left quarter, the twigs fill the rest) - plus the three block models (fresh,
slightly and very cracked). usage (from the repository root): python tools/item_art/oviraptor_items.py"""
import json
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures', 'block')
MODELS = os.path.join(ASSETS, 'models', 'block')
rng = np.random.default_rng(1796)

# ---------------------------------------------------------------- texture
base = np.zeros((16, 16, 3))
# twigs: streaks of brown in two directions over a dark straw ground
for y in range(16):
    for x in range(16):
        t = 0.5 + 0.5 * np.sin(x * 1.7 + y * 0.6 + rng.random() * 0.8)
        u = 0.5 + 0.5 * np.sin(y * 1.9 - x * 0.7 + rng.random() * 0.8)
        v = max(t, u) ** 3
        dark = np.array([58, 42, 26])
        twig = np.array([138, 104, 64]) if (x + 2 * y) % 5 else np.array([166, 136, 88])
        base[y, x] = dark + (twig - dark) * v
# the shell: pale blue-green, lighter at the top, with dark brown speckles
shell = np.zeros((8, 8, 3))
for y in range(8):
    for x in range(8):
        g = 1.08 - 0.05 * y + 0.03 * np.sin(x * 2.1)
        shell[y, x] = np.array([128, 176, 160]) * g
spots = rng.random((8, 8)) > 0.8
shell[spots] = np.array([62, 66, 52])
base[0:8, 0:8] = shell

CRACKS = {
    '': [],
    '_slightly_cracked': [(1, 3), (2, 4), (3, 4), (4, 5)],
    '_very_cracked': [(1, 3), (2, 4), (3, 4), (4, 5), (5, 5), (6, 6), (2, 2), (3, 1), (5, 4), (6, 3), (1, 6)],
}
for suffix, cracks in CRACKS.items():
    img = base.copy()
    for (y, x) in cracks:
        img[y, x] = np.array([26, 30, 26])
    a = np.full((16, 16, 1), 255.0)
    Image.fromarray(np.concatenate([np.clip(img, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'oviraptor_egg{suffix}.png'))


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


TWIG_SIDE, TWIG_TOP = [8, 0, 16, 2], [0, 8, 16, 16]
EGG_SIDE, EGG_TOP = [0, 0, 3, 7], [0, 0, 3, 3]
elements = [
    box([1, 0, 1], [15, 1, 15], TWIG_SIDE, TWIG_TOP),                 # the nest floor
    box([1, 1, 1], [15, 3, 3], TWIG_SIDE, [8, 0, 16, 2]),             # the rim
    box([1, 1, 13], [15, 3, 15], TWIG_SIDE, [8, 2, 16, 4]),
    box([1, 1, 3], [3, 3, 13], TWIG_SIDE, [8, 4, 10, 14]),
    box([13, 1, 3], [15, 3, 13], TWIG_SIDE, [12, 4, 14, 14]),
    # the clutch: long eggs lying in a ring, pointing in, and one more in the middle
    box([4, 1, 3.5], [6.5, 3.5, 8.5], EGG_SIDE, EGG_TOP, 22.5),
    box([9.5, 1, 3.5], [12, 3.5, 8.5], EGG_SIDE, EGG_TOP, -22.5),
    box([3.5, 1, 8.5], [6, 3.5, 13], EGG_SIDE, EGG_TOP, -22.5),
    box([10, 1, 8.5], [12.5, 3.5, 13], EGG_SIDE, EGG_TOP, 22.5),
    box([6.75, 1, 6.5], [9.25, 3.75, 11], EGG_SIDE, EGG_TOP),
]
for name, tex in (('oviraptor_egg', 'oviraptor_egg'), ('oviraptor_egg_hatch1', 'oviraptor_egg_slightly_cracked'),
                  ('oviraptor_egg_hatch2', 'oviraptor_egg_very_cracked')):
    model = {'parent': 'minecraft:block/block', 'ambientocclusion': False,
             'textures': {'particle': f'prehistoricreborn:block/{tex}', 'egg': f'prehistoricreborn:block/{tex}'},
             'elements': elements}
    with open(os.path.join(MODELS, name + '.json'), 'w') as f:
        json.dump(model, f, indent=2)
        f.write('\n')
print('oviraptor clutch textures and models written')
