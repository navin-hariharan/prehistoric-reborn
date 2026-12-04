"""Majungasaurus egg block textures, recoloured from the Scorpios egg: a chalky pale-grey shell speckled with brown and
blotched rust-red. usage (from the repository root): python tools/item_art/majungasaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1955)       # (Lavocat named Majungasaurus in 1955)
speck = rng.random((16, 16))
blot = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 210, 198]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # chalky pale grey
    blotches = (blot[..., None] > 0.86) & (lum > 40)
    out = np.where(blotches, np.array([158, 70, 46]) * (0.8 + 0.3 * (lum / 255.0)), shell)                  # rust-red blotches
    marks = (speck[..., None] > 0.78) & (lum > 40) & ~blotches
    out = np.where(marks, np.array([96, 74, 56]) * (0.8 + 0.3 * (lum / 255.0)), out)                       # brown specks
    crack = lum < 32
    out = np.where(crack, np.array([44, 36, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'majungasaurus_egg{suffix}.png'))
print('Majungasaurus eggs written')
