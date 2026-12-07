"""Becklespinax egg block textures, recoloured from the Scorpios egg: a big, ochre shell streaked with dark brown (the
Wealden mud).
usage (from the repository root): python tools/item_art/becklespinax_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1991)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
streak = (np.sin(xx * 0.9 + yy * 0.35 + rng.random() * 6.0) > 0.72) & (rng.random((16, 16)) > 0.25)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([206, 160, 98]) * (0.62 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # ochre
    out = np.where((streak[..., None]) & (lum > 40), np.array([84, 58, 36]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # dark streaks
    crack = lum < 32
    out = np.where(crack, np.array([40, 36, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'becklespinax_egg{suffix}.png'))
print('Becklespinax eggs written')
