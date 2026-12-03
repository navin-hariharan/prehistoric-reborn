"""Lambeosaurus egg block textures, recoloured from the Scorpios egg: a big round, pale buff shell streaked dark brown
along its length (the lambeosaurine nesting grounds of the coastal plain).
usage (from the repository root): python tools/item_art/lambeosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1923)              # (Lambeosaurus: named by Parks, 1923)
grain = rng.random((16, 16))
# dark brown streaks running down the shell: noise smoothed along the columns only
streak = rng.random((16, 16))
for _ in range(3):
    streak = (streak + np.roll(streak, 1, 0) + np.roll(streak, -1, 0)) / 3.0
streak = (streak - streak.min()) / (streak.max() - streak.min())

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 204, 168]) * (0.66 + 0.4 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale buff
    dark = (streak[..., None] > 0.66) & (lum > 40)
    out = np.where(dark, np.array([104, 70, 44]) * (0.75 + 0.35 * (lum / 255.0)), shell)                  # brown streaks
    crack = lum < 32
    out = np.where(crack, np.array([52, 40, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'lambeosaurus_egg{suffix}.png'))
print('Lambeosaurus eggs written')
