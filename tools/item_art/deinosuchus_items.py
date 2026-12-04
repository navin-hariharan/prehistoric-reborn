"""Deinosuchus egg block textures, recoloured from the Scorpios egg: a crocodilian's hard, chalky white shell, stained
brown and green by the rotting plants of the nest mound (a band of staining round the middle, as on alligator eggs).
usage (from the repository root): python tools/item_art/deinosuchus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1909)       # (W. J. Holland named Deinosuchus in 1909)
blot = rng.random((16, 16))
grain = rng.random((16, 16))
k = np.ones((3, 3)) / 9.0
pad = np.pad(blot, 1, mode='wrap')
blot = sum(pad[i:i + 16, j:j + 16] * k[i, j] for i in range(3) for j in range(3))
rows = np.arange(16)[:, None] * np.ones((1, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([232, 226, 206]) * (0.66 + 0.4 * (lum / 255.0)) * (0.95 + 0.07 * grain[..., None])     # chalky white
    band = (np.abs(rows - 8.5) < 3.0)[..., None] & (blot[..., None] > 0.42)                                  # the stained band
    out = np.where(band & (lum > 40), np.array([150, 132, 92]) * (0.8 + 0.3 * (lum / 255.0)), shell)
    moss = (blot[..., None] > 0.62) & (lum > 40)
    out = np.where(moss, np.array([110, 112, 70]) * (0.8 + 0.3 * (lum / 255.0)), out)                       # green-brown stains
    crack = lum < 32
    out = np.where(crack, np.array([60, 52, 40]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'deinosuchus_egg{suffix}.png'))
print('Deinosuchus eggs written')
