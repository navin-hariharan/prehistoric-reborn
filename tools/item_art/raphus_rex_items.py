"""Raphus rex egg block textures, recoloured from the Scorpios egg: a big creamy-white shell (a dodo's egg) speckled
with brown, with a few flecks of rusted gold (the DodoRex's colours).
usage (from the repository root): python tools/item_art/raphus_rex_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2015 + 1681)        # (ARK's DodoRex, 2015; the dodo, last seen 1681)
speck = rng.random((16, 16))
tone = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([236, 228, 206]) * (0.64 + 0.42 * (lum / 255.0))                 # creamy white
    brown = np.array([112, 78, 50]) * (0.8 + 0.3 * (lum / 255.0))                      # brown speckles
    gold = np.array([196, 150, 64]) * (0.8 + 0.3 * (lum / 255.0))                      # a few rusted-gold flecks
    dot = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(dot, np.where(tone[..., None] > 0.72, gold, brown), shell)
    crack = lum < 32
    out = np.where(crack, np.array([58, 44, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'raphus_rex_egg{suffix}.png'))
print('Raphus rex eggs written')
