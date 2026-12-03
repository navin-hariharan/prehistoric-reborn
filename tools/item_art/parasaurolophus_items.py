"""Parasaurolophus egg block textures, recoloured from the Scorpios egg: a smooth, slightly elongated sage-cream shell
speckled olive-brown (hadrosaur eggs - e.g. the Maiasaura nesting grounds - were round to oval and finely textured).
usage (from the repository root): python tools/item_art/parasaurolophus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1997 + 25)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 214, 182]) * (0.66 + 0.4 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # sage-cream
    dot = (speck[..., None] > 0.78) & (lum > 40)
    out = np.where(dot, np.array([104, 98, 60]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # olive specks
    crack = lum < 32
    out = np.where(crack, np.array([48, 44, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'parasaurolophus_egg{suffix}.png'))
print('Parasaurolophus eggs written')
