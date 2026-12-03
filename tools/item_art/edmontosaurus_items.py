"""Edmontosaurus egg block textures, recoloured from the Scorpios egg: a big, round, pebbly shell, olive-grey finely
speckled dark brown (hadrosaur eggs from the nesting grounds of Alberta and Montana were round, with a bumpy surface).
usage (from the repository root): python tools/item_art/edmontosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1892 + 4)          # (Edmontosaurus annectens: Marsh, 1892)
grain = rng.random((16, 16))
speck = rng.random((16, 16)) > 0.8              # fine dark speckles

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([176, 174, 150]) * (0.66 + 0.4 * (lum / 255.0)) * (0.92 + 0.14 * grain[..., None])  # olive-grey, pebbly
    dots = speck[..., None] & (lum > 40)
    out = np.where(dots, np.array([92, 70, 48]) * (0.8 + 0.3 * (lum / 255.0)), shell)                      # brown specks
    crack = lum < 32
    out = np.where(crack, np.array([50, 42, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'edmontosaurus_egg{suffix}.png'))
print('Edmontosaurus eggs written')
