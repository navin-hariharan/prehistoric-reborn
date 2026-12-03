"""Brachiosaurus egg block textures, recoloured from the Scorpios egg: a big, round, rough cream shell speckled with ochre (a sauropod egg).
usage (from the repository root): python tools/item_art/brachiosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1993 + 7)
mottle = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([236, 222, 192]) * (0.64 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # chalky off-white
    blot = (mottle[..., None] > 0.74) & (lum > 40)
    out = np.where(blot, np.array([168, 128, 76]) * (0.8 + 0.3 * (lum / 255.0)), shell)                    # grey-brown mottling
    crack = lum < 32
    out = np.where(crack, np.array([52, 44, 36]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'brachiosaurus_egg{suffix}.png'))
print('Brachiosaurus eggs written')
