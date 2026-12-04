"""Patagotitan egg block textures, recoloured from the Scorpios egg: a big round titanosaur egg, chalky cream-grey and
pitted, stained dark umber with the forest litter it was laid in, flecked with needles (the conifer floodplain).
usage (from the repository root): python tools/item_art/patagotitan_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2017 + 37)
pits = rng.random((16, 16))
grain = rng.random((16, 16))
yy = np.linspace(0.0, 1.0, 16)[:, None, None]                                  # 0 = top, 1 = bottom of the texture

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 214, 196]) * (0.62 + 0.42 * (lum / 255.0)) * (0.92 + 0.12 * grain[..., None])   # chalky cream-grey
    soil = np.array([96, 74, 52]) * (0.7 + 0.35 * (lum / 255.0))
    stain = np.clip((yy - 0.55) * 1.5, 0.0, 0.7) * (0.7 + 0.5 * grain[..., None])   # forest-litter stains up from the bottom
    out = shell * (1.0 - stain) + soil * stain
    dots = (pits[..., None] > 0.78) & (lum > 40)                                     # the rough, pitted shell
    out = np.where(dots, out * 0.78, out)
    needles = (grain[..., None] > 0.9) & (yy > 0.6) & (lum > 40)                     # dark conifer-needle flecks low down
    out = np.where(needles, np.array([58, 44, 30]), out)
    crack = lum < 32
    out = np.where(crack, np.array([52, 44, 36]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'patagotitan_egg{suffix}.png'))
print('Patagotitan eggs written')
