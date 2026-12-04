"""Proceratosaurus egg block textures, recoloured from the Scorpios egg: a warm buff shell with fine dark-brown
streaks and a few rust blotches. usage (from the repository root): python tools/item_art/proceratosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1910)       # (Woodward described the skull in 1910)
speck = rng.random((16, 16))
grain = rng.random((16, 16))
streak = np.sin(np.arange(16)[:, None] * 0.9 + np.arange(16)[None, :] * 0.35 + rng.random((16, 16)) * 1.5)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 196, 156]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # warm buff
    lines = (streak[..., None] > 0.82) & (lum > 40)
    out = np.where(lines, np.array([96, 62, 40]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # dark streaks
    blot = (speck[..., None] > 0.9) & (lum > 40)
    out = np.where(blot, np.array([168, 84, 46]) * (0.8 + 0.3 * (lum / 255.0)), out)                       # rust blotches
    crack = lum < 32
    out = np.where(crack, np.array([48, 36, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'proceratosaurus_egg{suffix}.png'))
print('Proceratosaurus eggs written')
