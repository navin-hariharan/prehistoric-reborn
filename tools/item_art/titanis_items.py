"""Titanis egg block textures, recoloured from the Scorpios egg: a big, round, thick-shelled bird's egg - cream-buff
with fine rust-brown speckles (a seriema's eggs are buff, finely spotted).
usage (from the repository root): python tools/item_art/titanis_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1963)       # (Brodkorb named Titanis walleri in 1963)
speck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 208, 172]) * (0.62 + 0.45 * (lum / 255.0))                 # cream-buff
    spot = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(spot, np.array([142, 88, 56]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # fine rust-brown speckles
    crack = lum < 32
    out = np.where(crack, np.array([46, 36, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'titanis_egg{suffix}.png'))
print('Titanis eggs written')
