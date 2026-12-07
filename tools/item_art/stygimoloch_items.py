"""Stygimoloch egg block textures, recoloured from the Scorpios egg: a small dome-head egg - a cream chalky shell
with grey-brown and deep red specks (its crown colours).
usage (from the repository root): python tools/item_art/stygimoloch_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1983)        # (Galton & Sues named Stygimoloch in 1983)
speck = rng.random((16, 16))
tone = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 212, 186]) * (0.6 + 0.5 * (lum / 255.0))                    # chalky cream
    blot = (speck[..., None] > 0.8) & (lum > 40)
    blot_col = np.where(tone[..., None] > 0.5, np.array([132, 52, 40]), np.array([104, 92, 78]))   # red / grey-brown
    out = np.where(blot, blot_col * (0.8 + 0.3 * (lum / 255.0)), shell)
    crack = lum < 32
    out = np.where(crack, np.array([34, 26, 22]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'stygimoloch_egg{suffix}.png'))
print('Stygimoloch eggs written')
