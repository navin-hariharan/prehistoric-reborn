"""Baryonyx egg block textures, recoloured from the Scorpios egg: a dull olive-grey shell with dark grey-green speckles
(and a few turquoise flecks, like the Fallen Kingdom animal's back).
usage (from the repository root): python tools/item_art/baryonyx_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1986 + 11)
speck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([176, 180, 158]) * (0.6 + 0.5 * (lum / 255.0))                   # dull olive-grey
    dark = (speck[..., None] > 0.74) & (lum > 40)
    out = np.where(dark, np.array([70, 78, 66]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # dark grey-green speckles
    teal = (speck[..., None] < 0.05) & (lum > 40)
    out = np.where(teal, np.array([70, 160, 160]) * (0.8 + 0.3 * (lum / 255.0)), out)  # a few turquoise flecks
    crack = lum < 32
    out = np.where(crack, np.array([36, 36, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'baryonyx_egg{suffix}.png'))
print('Baryonyx eggs written')
