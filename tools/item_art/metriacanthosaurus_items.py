"""Metriacanthosaurus egg block textures, recoloured from the Scorpios egg: a pale buff shell blotched with rust-brown.
usage (from the repository root): python tools/item_art/metriacanthosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1964)             # (Alick Walker named Metriacanthosaurus in 1964)
speck = rng.random((16, 16))
blot = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 208, 176]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale buff
    blots = (blot[..., None] > 0.86) & (lum > 40)
    out = np.where(blots, np.array([150, 82, 50]) * (0.8 + 0.3 * (lum / 255.0)), shell)                    # rust blotches
    dots = (speck[..., None] > 0.9) & (lum > 40)
    out = np.where(dots, np.array([96, 58, 40]) * (0.8 + 0.3 * (lum / 255.0)), out)                        # dark specks
    crack = lum < 32
    out = np.where(crack, np.array([52, 38, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'metriacanthosaurus_egg{suffix}.png'))
print('Metriacanthosaurus eggs written')
