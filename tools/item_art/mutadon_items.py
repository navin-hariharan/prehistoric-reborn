"""Mutadon egg block textures (recoloured from the Scorpios egg: a storm-grey shell flecked with lightning yellow).
usage (from the repository root): python tools/item_art/mutadon_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2207)
speck = rng.random((16, 16))
for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([170, 174, 182]) * (0.6 + 0.5 * (lum / 255.0))                   # storm grey
    dots = (speck[..., None] > 0.86) & (lum > 40)
    out = np.where(dots, np.array([236, 196, 52]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # yellow flecks
    out = np.where(lum < 32, np.array([30, 30, 34]), out)
    Image.fromarray(np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, 'block', f'mutadon_egg{suffix}.png'))
print('Mutadon eggs written')
