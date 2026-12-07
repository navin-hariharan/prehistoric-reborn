"""Titanosaurus egg block textures, recoloured from the Scorpios egg: a big round titanosaur egg, rough grey-brown, dusted
with dark volcanic grit (the Lameta beds: thousands of titanosaur eggs in clutches, buried in warm volcanic soil).
usage (from the repository root): python tools/item_art/titanosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1877)
pits = rng.random((16, 16))
grain = rng.random((16, 16))
yy = np.linspace(0.0, 1.0, 16)[:, None, None]                                  # 0 = top, 1 = bottom of the texture

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([170, 156, 138]) * (0.62 + 0.42 * (lum / 255.0)) * (0.92 + 0.12 * grain[..., None])   # rough grey-brown
    soil = np.array([62, 58, 56]) * (0.7 + 0.35 * (lum / 255.0))                                       # dark volcanic grit
    stain = np.clip((yy - 0.45) * 1.4, 0.0, 0.75) * (0.7 + 0.5 * grain[..., None])
    out = shell * (1.0 - stain) + soil * stain
    dots = (pits[..., None] > 0.75) & (lum > 40)                                     # the rough, pitted shell
    out = np.where(dots, out * 0.76, out)
    crack = lum < 32
    out = np.where(crack, np.array([52, 44, 36]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'titanosaurus_egg{suffix}.png'))
print('Titanosaurus eggs written')
