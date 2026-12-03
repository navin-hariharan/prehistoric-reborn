"""Spinoraptor egg block textures, recoloured from the Scorpios egg: a cool slate-grey shell (the lab's hybrid eggs are
darker than a Velociraptor's) with burnt-orange speckles like its sail and a few cyan flecks (the Lux skin's glow).
usage (from the repository root): python tools/item_art/spinoraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2018 + 6)
speck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([150, 156, 158]) * (0.6 + 0.5 * (lum / 255.0))                   # cool slate grey
    rust = (speck[..., None] > 0.76) & (lum > 40)
    out = np.where(rust, np.array([186, 92, 44]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # burnt-orange speckles
    lux = (speck[..., None] < 0.04) & (lum > 40)
    out = np.where(lux, np.array([80, 210, 226]) * (0.8 + 0.3 * (lum / 255.0)), out)  # a few cyan flecks
    crack = lum < 32
    out = np.where(crack, np.array([30, 32, 36]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'spinoraptor_egg{suffix}.png'))
print('Spinoraptor eggs written')
