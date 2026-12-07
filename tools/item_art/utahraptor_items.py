"""Utahraptor egg block textures, recoloured from the Scorpios egg: a big, elongated dromaeosaur egg - a sandy-buff shell
(the Cedar Mountain badlands) with rust and umber blotches.
usage (from the repository root): python tools/item_art/utahraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1993)        # (Kirkland, Gaston & Burge named Utahraptor in 1993)
speck = rng.random((16, 16))
tone = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 182, 136]) * (0.6 + 0.5 * (lum / 255.0))                    # sandy buff
    blot = (speck[..., None] > 0.74) & (lum > 40)
    blot_col = np.where(tone[..., None] > 0.5, np.array([150, 82, 46]), np.array([86, 58, 40]))   # rust / umber
    out = np.where(blot, blot_col * (0.8 + 0.3 * (lum / 255.0)), shell)
    crack = lum < 32
    out = np.where(crack, np.array([34, 26, 22]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'utahraptor_egg{suffix}.png'))
print('Utahraptor eggs written')
