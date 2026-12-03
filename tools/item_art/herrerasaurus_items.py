"""Herrerasaurus egg block textures, recoloured from the Scorpios egg: a creamy shell freckled with small rust-brown
specks. usage (from the repository root): python tools/item_art/herrerasaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1963)       # (Osvaldo Reig named Herrerasaurus in 1963)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([232, 218, 186]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # creamy
    marks = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(marks, np.array([150, 76, 42]) * (0.8 + 0.3 * (lum / 255.0)), shell)                    # rust specks
    crack = lum < 32
    out = np.where(crack, np.array([48, 36, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'herrerasaurus_egg{suffix}.png'))
print('Herrerasaurus eggs written')
