"""Corythosaurus egg block textures, recoloured from the Scorpios egg: a round, pale stone-grey shell blotched rusty
brown (lambeosaurine eggs from Alberta's Dinosaur Park Formation nesting sites were round and finely ridged).
usage (from the repository root): python tools/item_art/corythosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1914 + 3)          # (Corythosaurus casuarius: Barnum Brown, 1914)
grain = rng.random((16, 16))
# soft rusty blotches: smoothed noise, a few patches per face
blot = rng.random((16, 16))
for _ in range(2):
    blot = (blot + np.roll(blot, 1, 0) + np.roll(blot, -1, 0) + np.roll(blot, 1, 1) + np.roll(blot, -1, 1)) / 5.0
blot = (blot - blot.min()) / (blot.max() - blot.min())

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([206, 202, 192]) * (0.66 + 0.4 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # stone-grey
    rust = (blot[..., None] > 0.62) & (lum > 40)
    out = np.where(rust, np.array([150, 92, 58]) * (0.75 + 0.35 * (lum / 255.0)), shell)                   # rusty blotches
    crack = lum < 32
    out = np.where(crack, np.array([52, 40, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'corythosaurus_egg{suffix}.png'))
print('Corythosaurus eggs written')
