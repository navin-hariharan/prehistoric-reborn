"""Suchomimus egg block textures, recoloured from the Scorpios egg: a pale sandy shell blotched with olive-brown, like a
pebble from a river bank (and a few rusty-orange flecks, after the Chaos Theory animal).
usage (from the repository root): python tools/item_art/suchomimus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1998)       # (Sereno and colleagues named Suchomimus in 1998)
speck = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 198, 160]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale sand
    blotch = (speck[..., None] > 0.72) & (lum > 40)
    out = np.where(blotch, np.array([116, 110, 70]) * (0.8 + 0.3 * (lum / 255.0)), shell)                  # olive-brown
    rust = (speck[..., None] < 0.06) & (lum > 40)
    out = np.where(rust, np.array([196, 104, 48]) * (0.8 + 0.3 * (lum / 255.0)), out)                       # rusty flecks
    crack = lum < 32
    out = np.where(crack, np.array([44, 38, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'suchomimus_egg{suffix}.png'))
print('Suchomimus eggs written')
