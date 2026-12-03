"""Velociraptor egg block textures, recoloured from the Scorpios egg: a pale grey-blue shell with dark brown mottling.
usage (from the repository root): python tools/item_art/velociraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1993 + 22)
mottle = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([206, 212, 214]) * (0.6 + 0.5 * (lum / 255.0))                   # pale grey-blue
    blot = (mottle[..., None] > 0.78) & (lum > 40)
    out = np.where(blot, np.array([96, 72, 52]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # dark brown mottling
    crack = lum < 32
    out = np.where(crack, np.array([40, 34, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'velociraptor_egg{suffix}.png'))
print('Velociraptor eggs written')
