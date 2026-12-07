"""Plesiosaurus egg block textures, recoloured from the Scorpios egg: a soft, leathery shell - olive-grey green, faintly
dimpled, with cream speckles (the lab's egg; it can lie under water).
usage (from the repository root): python tools/item_art/plesiosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1823)
dimples = rng.random((16, 16))
speckles = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([130, 146, 126]) * (0.66 + 0.42 * (lum / 255.0)) * (0.93 + 0.1 * dimples[..., None])  
    speck = (speckles[..., None] > 0.84) & (lum > 40)
    out = np.where(speck, np.array([226, 222, 196]) * (0.85 + 0.2 * (lum / 255.0)), shell)                 
    crack = lum < 32
    out = np.where(crack, np.array([36, 44, 36]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'plesiosaurus_egg{suffix}.png'))
print('plesiosaurus eggs written')
