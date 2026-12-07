"""Nothosaurus egg block textures, recoloured from the Scorpios egg: a leathery, sandy-brown shell speckled dark (laid in a
nest dug in the sand of the shore).
usage (from the repository root): python tools/item_art/nothosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2203)
dimples = rng.random((16, 16))
speckles = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([186, 160, 120]) * (0.66 + 0.42 * (lum / 255.0)) * (0.93 + 0.1 * dimples[..., None])  
    speck = (speckles[..., None] > 0.8) & (lum > 40)
    out = np.where(speck, np.array([96, 74, 52]) * (0.85 + 0.2 * (lum / 255.0)), shell)                 
    crack = lum < 32
    out = np.where(crack, np.array([52, 40, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'nothosaurus_egg{suffix}.png'))
print('nothosaurus eggs written')
