"""Camarasaurus egg block textures, recoloured from the Scorpios egg: a big, round, chalky buff-white shell finely
speckled with brown (the commonest sauropod of the Morrison Formation).
usage (from the repository root): python tools/item_art/camarasaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2015 + 12)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([232, 220, 196]) * (0.64 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # chalky buff-white
    dots = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(dots, np.array([138, 102, 70]) * (0.8 + 0.3 * (lum / 255.0)), shell)                    # brown speckles
    crack = lum < 32
    out = np.where(crack, np.array([56, 44, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'camarasaurus_egg{suffix}.png'))
print('Camarasaurus eggs written')
