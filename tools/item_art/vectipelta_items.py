"""Vectipelta egg block textures, recoloured from the Scorpios egg: a small, round, thick shell, dull ochre-buff (the
Wessex Formation's colours) finely speckled with rust-brown.
usage (from the repository root): python tools/item_art/vectipelta_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2023 + 125)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([200, 178, 132]) * (0.62 + 0.45 * (lum / 255.0)) * (0.92 + 0.14 * grain[..., None])   # dull ochre-buff
    dots = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(dots, np.array([138, 76, 44]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # rust-brown speckles
    crack = lum < 32
    out = np.where(crack, np.array([52, 40, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'vectipelta_egg{suffix}.png'))
print('Vectipelta eggs written')
