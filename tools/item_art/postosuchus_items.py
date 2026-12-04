"""Postosuchus egg block textures, recoloured from the Scorpios egg: a leathery, oblong shell of a croc-line archosaur -
dull ochre, blotched with brown. usage (from the repository root): python tools/item_art/postosuchus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1985)       # (Sankar Chatterjee named Postosuchus in 1985)
blot = rng.random((16, 16))
grain = rng.random((16, 16))
# blotches: blurred noise, so the brown marks are a few pixels across rather than single specks
k = np.ones((3, 3)) / 9.0
pad = np.pad(blot, 1, mode='wrap')
blot = sum(pad[i:i + 16, j:j + 16] * k[i, j] for i in range(3) for j in range(3))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([206, 170, 112]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])     # dull ochre
    marks = (blot[..., None] > 0.56) & (lum > 40)
    out = np.where(marks, np.array([118, 84, 52]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # brown blotches
    crack = lum < 32
    out = np.where(crack, np.array([52, 38, 26]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'postosuchus_egg{suffix}.png'))
print('Postosuchus eggs written')
