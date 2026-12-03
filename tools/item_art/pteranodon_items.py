"""Pteranodon egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a pale, chalky off-white
shell (like a seabird's) with fine grey-brown speckles and a few darker spots at one end (laid on a sea cliff).
usage (from the repository root): python tools/item_art/pteranodon_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1876 + 3)
speckles = rng.random((16, 16))
spots = rng.random((16, 16))
rows = np.arange(16)[:, None, None] / 15.0                      # 0 at the top of the texture

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([232, 226, 210]) * (0.66 + 0.4 * (lum / 255.0))                    # chalky off-white
    speck = (speckles[..., None] > 0.9) & (lum > 40)
    out = np.where(speck, np.array([140, 124, 104]) * (0.85 + 0.2 * (lum / 255.0)), shell)  # fine grey-brown speckles
    spot = (spots[..., None] > 1.0 - 0.18 * (1.0 - rows)) & (lum > 40) & ~speck       # darker spots toward the top
    out = np.where(spot, np.array([96, 78, 62]) * (0.85 + 0.2 * (lum / 255.0)), out)
    crack = lum < 32
    out = np.where(crack, np.array([52, 44, 38]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'pteranodon_egg{suffix}.png'))
print('Pteranodon eggs written')
