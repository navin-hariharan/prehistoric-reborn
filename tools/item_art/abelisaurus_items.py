"""Abelisaurus egg block textures, recoloured from the Scorpios egg: a big, rough, dun shell crusted with darker pits
(the Patagonian scrub).
usage (from the repository root): python tools/item_art/abelisaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1985)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
streak = (np.sin(xx * 0.9 + yy * 0.35 + rng.random() * 6.0) > 0.9) | (rng.random((16, 16)) > 0.86)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([196, 170, 128]) * (0.62 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # dun
    out = np.where((streak[..., None]) & (lum > 40), np.array([112, 84, 58]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # dark pits
    crack = lum < 32
    out = np.where(crack, np.array([44, 42, 40]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'abelisaurus_egg{suffix}.png'))
print('Abelisaurus eggs written')
