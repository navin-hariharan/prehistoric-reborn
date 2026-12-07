"""Atrociraptor egg block textures, recoloured from the Scorpios egg: a dull ochre-buff shell, finely speckled and
streaked with dark rust (no Atrociraptor egg is known; drawn like the Velociraptor's, a warmer, darker shell).
usage (from the repository root): python tools/item_art/atrociraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2004 + 70)
mottle = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([204, 176, 128]) * (0.62 + 0.44 * (lum / 255.0)) * (0.9 + 0.14 * grain[..., None])   # ochre-buff
    blot = (mottle[..., None] > 0.82) & (lum > 40)
    out = np.where(blot, np.array([110, 50, 32]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # rust speckles
    crack = lum < 32
    out = np.where(crack, np.array([46, 32, 26]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'atrociraptor_egg{suffix}.png'))
print('Atrociraptor eggs written')
