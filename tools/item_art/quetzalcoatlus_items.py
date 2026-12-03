"""Quetzalcoatlus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a big, pliable,
leathery pterosaur egg (like a lizard's, not a bird's hard shell) - a warm parchment colour, softly mottled with
greyish-buff blotches, a faint sheen of creases where the soft shell gives.
usage (from the repository root): python tools/item_art/quetzalcoatlus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1971)                                 # (the year the first Quetzalcoatlus wing was found)
blotch = rng.random((16, 16))
blotch = (blotch + np.roll(blotch, 1, 0) + np.roll(blotch, 1, 1) + np.roll(blotch, (1, 1), (0, 1))) / 4.0   # soft blotches
crease = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 212, 182]) * (0.7 + 0.36 * (lum / 255.0))                    # warm parchment
    mott = (blotch[..., None] > 0.62) & (lum > 40)
    out = np.where(mott, np.array([176, 160, 132]) * (0.85 + 0.2 * (lum / 255.0)), shell)    # greyish-buff blotches
    fold = (crease[..., None] > 0.93) & (lum > 40) & ~mott
    out = np.where(fold, np.array([240, 232, 214]), out)                               # the sheen of a crease
    crack = lum < 32
    out = np.where(crack, np.array([70, 58, 44]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'quetzalcoatlus_egg{suffix}.png'))
print('Quetzalcoatlus eggs written')
