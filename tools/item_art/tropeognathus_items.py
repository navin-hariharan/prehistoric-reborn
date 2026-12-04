"""Tropeognathus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a pliable, leathery
pterosaur egg (like a lizard's, not a bird's hard shell) laid on a sea cliff - pale sea-grey, speckled with sandy
flecks, a faint sheen of creases where the soft shell gives.
usage (from the repository root): python tools/item_art/tropeognathus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1987)                                 # (the year Tropeognathus was named)
speck = rng.random((16, 16))
crease = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 214, 204]) * (0.72 + 0.34 * (lum / 255.0))                    # pale sea-grey
    dots = (speck[..., None] > 0.78) & (lum > 40)
    out = np.where(dots, np.array([190, 166, 118]) * (0.85 + 0.2 * (lum / 255.0)), shell)    # sandy flecks
    fold = (crease[..., None] > 0.94) & (lum > 40) & ~dots
    out = np.where(fold, np.array([236, 236, 230]), out)                               # the sheen of a crease
    crack = lum < 32
    out = np.where(crack, np.array([62, 60, 56]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'tropeognathus_egg{suffix}.png'))
print('Tropeognathus eggs written')
