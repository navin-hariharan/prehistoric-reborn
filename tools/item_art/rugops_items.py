"""Rugops egg block textures, recoloured from the Scorpios egg: a mid-sized, rough sandy shell speckled with dark rust
(the colours of the Echkar riverbanks) and a few darker pits (its pitted face).
usage (from the repository root): python tools/item_art/rugops_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2004 + 95)          # (described 2004; ~95 million years old)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 184, 140]) * (0.62 + 0.45 * (lum / 255.0)) * (0.92 + 0.12 * grain[..., None])   # rough sandy shell
    dot = (speck[..., None] > 0.78) & (lum > 40)
    pit = (speck[..., None] > 0.95) & (lum > 40)
    out = np.where(dot, np.array([132, 62, 40]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # dark rust specks
    out = np.where(pit, np.array([70, 38, 28]), out)
    crack = lum < 32
    out = np.where(crack, np.array([46, 30, 24]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'rugops_egg{suffix}.png'))
print('Rugops eggs written')
