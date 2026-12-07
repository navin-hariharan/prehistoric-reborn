"""Pachyrhinosaurus egg block textures, recoloured from the Scorpios egg: a round, chalky, pale grey-blue shell mottled slate
(laid on the river flats of Pipestone Creek and the North Slope).
usage (from the repository root): python tools/item_art/pachyrhinosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1950)
blot = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([196, 204, 210]) * (0.64 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale grey-blue
    spots = (blot[..., None] > 0.72) & (lum > 40)
    out = np.where(spots, np.array([92, 98, 108]) * (0.8 + 0.3 * (lum / 255.0)), shell)                   # slate mottling
    crack = lum < 32
    out = np.where(crack, np.array([60, 40, 30]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'pachyrhinosaurus_egg{suffix}.png'))
print('Pachyrhinosaurus eggs written')
