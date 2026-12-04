"""Moganopterus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a pliable, leathery
pterosaur egg (like a lizard's, not a bird's hard shell) - pale buff, speckled with fine grey-brown flecks like a
lakeside bird's egg, a faint sheen of creases where the soft shell gives.
usage (from the repository root): python tools/item_art/moganopterus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2012)                                 # (the year Moganopterus was named)
fleck = rng.random((16, 16))
crease = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 214, 190]) * (0.7 + 0.36 * (lum / 255.0))                    # pale buff
    spot = (fleck[..., None] > 0.82) & (lum > 40)
    out = np.where(spot, np.array([120, 108, 96]) * (0.85 + 0.2 * (lum / 255.0)), shell)    # grey-brown flecks
    fold = (crease[..., None] > 0.93) & (lum > 40) & ~spot
    out = np.where(fold, np.array([238, 234, 220]), out)                               # the sheen of a crease
    crack = lum < 32
    out = np.where(crack, np.array([66, 58, 48]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'moganopterus_egg{suffix}.png'))
print('Moganopterus eggs written')
