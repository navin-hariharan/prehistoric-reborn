"""Spinosaurus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a big, rough sandy-ochre shell with rust-brown
blotches and a few darker speckles (laid in a sandy river bank).
usage (from the repository root): python tools/item_art/spinosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1997 + 95)
blotches = rng.random((16, 16))
speckles = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 184, 132]) * (0.62 + 0.45 * (lum / 255.0))                   # sandy ochre
    blot = (blotches[..., None] > 0.8) & (lum > 40)
    out = np.where(blot, np.array([150, 82, 46]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # rust-brown blotches
    speck = (speckles[..., None] > 0.9) & (lum > 40) & ~blot
    out = np.where(speck, np.array([86, 60, 40]) * (0.85 + 0.2 * (lum / 255.0)), out)  # dark speckles
    crack = lum < 32
    out = np.where(crack, np.array([44, 32, 24]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'spinosaurus_egg{suffix}.png'))
print('Spinosaurus eggs written')
