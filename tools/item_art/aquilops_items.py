"""Aquilops egg block textures (the clutch), recoloured from the Protoceratops clutch: a small, long, soft leathery shell, pale olive-cream speckled brown
(laid in a scrape in the Cloverly sands).
usage (from the repository root): python tools/item_art/aquilops_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2014)
blot = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'protoceratops_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 214, 180]) * (0.64 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale olive-cream
    spots = (blot[..., None] > 0.8) & (lum > 40)
    out = np.where(spots, np.array([118, 92, 60]) * (0.8 + 0.3 * (lum / 255.0)), shell)                   # brown speckles
    crack = lum < 32
    out = np.where(crack, np.array([60, 40, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'aquilops_egg{suffix}.png'))
print('Aquilops eggs written')
