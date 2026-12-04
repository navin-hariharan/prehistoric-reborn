"""Achillobator egg block textures, recoloured from the Scorpios egg: an elongated dromaeosaur egg - a warm rust-brown
shell (the Rebirth colouring) with dark brown-black blotches like its mantle.
usage (from the repository root): python tools/item_art/achillobator_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1999 + 4)
speck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([186, 128, 92]) * (0.6 + 0.5 * (lum / 255.0))                   # warm rust-brown
    blot = (speck[..., None] > 0.72) & (lum > 40)
    out = np.where(blot, np.array([58, 40, 34]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # dark blotches
    crack = lum < 32
    out = np.where(crack, np.array([30, 24, 22]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'achillobator_egg{suffix}.png'))
print('Achillobator eggs written')
