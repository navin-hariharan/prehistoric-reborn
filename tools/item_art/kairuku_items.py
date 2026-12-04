"""Kairuku egg block: textures (recoloured from the Scorpios egg, whose cracks show clearly) and its block models - a single
big, pear-shaped, chalky white penguin egg (faintly stained, as a sitting bird's egg gets) lying in a low ring of grey
pebbles (the nest on a rocky outcrop: Kairuku bred on the rock stacks of the Oligocene archipelago). Hatch stages 1 and 2
use the cracked textures. The block has no collision (KairukuEggBlock): a brooding parent stands right over it.
usage (from the repository root): python tools/item_art/kairuku_items.py"""
import json, os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn')
TEX = os.path.join(ASSETS, 'textures')
rng = np.random.default_rng(2012)                                 # (the year K. grebneffi was reconstructed)
stain = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([238, 236, 226]) * (0.68 + 0.38 * (lum / 255.0)) * (0.95 + 0.07 * grain[..., None])   # chalky white
    blot = (stain[..., None] > 0.86) & (lum > 40)
    out = np.where(blot, np.array([196, 184, 156]) * (0.85 + 0.25 * (lum / 255.0)), shell)                 # faint brown stains
    crack = lum < 32
    out = np.where(crack, np.array([60, 56, 50]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'kairuku_egg{suffix}.png'))


def box(frm, to, tex, uv=None):
    faces = {}
    for f in ('north', 'south', 'east', 'west', 'up', 'down'):
        if f in ('north', 'south'):
            u = [frm[0], 16 - to[1], to[0], 16 - frm[1]]
        elif f in ('east', 'west'):
            u = [frm[2], 16 - to[1], to[2], 16 - frm[1]]
        else:
            u = [frm[0], frm[2], to[0], to[2]]
        faces[f] = {'uv': uv or u, 'texture': tex}
    return {'from': frm, 'to': to, 'faces': faces}


# the egg: pear-shaped, lying with its long axis upright-ish (5 wide, 7 tall: a ~12 cm egg at the bird's true scale is
# smaller still - kept readable as a block, like the mod's other eggs)
EGG = [box([5.5, 0.5, 5.5], [10.5, 5.0, 10.5], '#egg'),
       box([6.0, 5.0, 6.0], [10.0, 6.75, 10.0], '#egg'),
       box([6.75, 6.75, 6.75], [9.25, 7.5, 9.25], '#egg'),
       box([5.0, 1.0, 6.0], [11.0, 4.0, 10.0], '#egg'),
       box([6.0, 1.0, 5.0], [10.0, 4.0, 11.0], '#egg')]
# the pebble ring
PEBBLES = []
r = np.random.default_rng(7)
for k in range(11):
    ang = k / 11 * 2 * np.pi + r.uniform(-0.15, 0.15)
    cx, cz = 8 + 5.25 * np.cos(ang), 8 + 5.25 * np.sin(ang)
    w, h, d = r.choice([1.5, 2.0, 2.5]), r.choice([0.75, 1.0, 1.25]), r.choice([1.5, 2.0])
    PEBBLES.append(box([round(cx - w / 2, 2), 0.0, round(cz - d / 2, 2)], [round(cx + w / 2, 2), h, round(cz + d / 2, 2)], '#pebble',
                       uv=[k % 8 * 2, 2, k % 8 * 2 + 2, 4]))

for stage, suffix in ((0, ''), (1, '_slightly_cracked'), (2, '_very_cracked')):
    model = {'parent': 'minecraft:block/block',
             'textures': {'particle': f'prehistoricreborn:block/kairuku_egg{suffix}', 'egg': f'prehistoricreborn:block/kairuku_egg{suffix}',
                          'pebble': 'minecraft:block/gravel'},
             'elements': EGG + PEBBLES}
    name = 'kairuku_egg' + ('' if stage == 0 else f'_hatch{stage}')
    with open(os.path.join(ASSETS, 'models', 'block', name + '.json'), 'w') as fh:
        json.dump(model, fh, indent=2)
with open(os.path.join(ASSETS, 'blockstates', 'kairuku_egg.json'), 'w') as fh:
    json.dump({'variants': {f'hatch={i}': {'model': 'prehistoricreborn:block/kairuku_egg' + ('' if i == 0 else f'_hatch{i}')}
                            for i in range(3)}}, fh, indent=2)
with open(os.path.join(ASSETS, 'models', 'item', 'kairuku_egg.json'), 'w') as fh:
    json.dump({'parent': 'prehistoricreborn:block/kairuku_egg'}, fh, indent=2)
with open(os.path.join(ASSETS, 'models', 'item', 'kairuku_spawn_egg.json'), 'w') as fh:
    json.dump({'parent': 'minecraft:item/template_spawn_egg'}, fh, indent=2)
print('Kairuku egg written')
