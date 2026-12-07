"""Pyroraptor egg block textures, recoloured from the Scorpios egg: a cream shell washed rose-pink, freckled red-brown
(no Pyroraptor egg is known; drawn like the Velociraptor's, speckled like a bird of prey's).
usage (from the repository root): python tools/item_art/pyroraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2000 + 70)
mottle = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([232, 206, 190]) * (0.62 + 0.44 * (lum / 255.0)) * (0.9 + 0.14 * grain[..., None])   # cream, rose-washed
    blot = (mottle[..., None] > 0.82) & (lum > 40)
    out = np.where(blot, np.array([136, 62, 44]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # red-brown freckles
    crack = lum < 32
    out = np.where(crack, np.array([46, 32, 26]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'pyroraptor_egg{suffix}.png'))
print('Pyroraptor eggs written')
