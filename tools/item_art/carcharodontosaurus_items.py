"""Carcharodontosaurus egg block textures, recoloured from the Scorpios egg: a big, warm sand-coloured shell (the Kem
Kem's sandbanks) speckled and streaked with rust-brown, a few dark flecks.
usage (from the repository root): python tools/item_art/carcharodontosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1996 + 7)
speck = rng.random((16, 16))
streak = np.repeat(rng.random((16, 1)), 16, 1) * 0.6 + rng.random((16, 16)) * 0.4      # streaks run round the shell

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 204, 160]) * (0.62 + 0.45 * (lum / 255.0))                  # warm sand
    rust = ((speck[..., None] > 0.78) | (streak[..., None] > 0.82)) & (lum > 40)
    out = np.where(rust, np.array([156, 82, 46]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # rust-brown speckles and streaks
    dark = (speck[..., None] < 0.05) & (lum > 40)
    out = np.where(dark, np.array([70, 46, 32]) * (0.8 + 0.3 * (lum / 255.0)), out)    # a few dark flecks
    crack = lum < 32
    out = np.where(crack, np.array([48, 34, 26]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'carcharodontosaurus_egg{suffix}.png'))
print('Carcharodontosaurus eggs written')
