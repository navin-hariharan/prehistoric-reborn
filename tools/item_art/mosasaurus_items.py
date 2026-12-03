"""Mosasaurus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a soft, leathery shell
like a sea turtle's - blue-grey, faintly dimpled, with pale speckles (the lab's egg; it can lie under water).
usage (from the repository root): python tools/item_art/mosasaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1868 + 14)
dimples = rng.random((16, 16))
speckles = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([150, 166, 172]) * (0.66 + 0.42 * (lum / 255.0)) * (0.93 + 0.1 * dimples[..., None])  # leathery blue-grey
    speck = (speckles[..., None] > 0.82) & (lum > 40)
    out = np.where(speck, np.array([226, 230, 222]) * (0.85 + 0.2 * (lum / 255.0)), shell)                 # pale speckles
    crack = lum < 32
    out = np.where(crack, np.array([34, 42, 48]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'mosasaurus_egg{suffix}.png'))
print('Mosasaurus eggs written')
