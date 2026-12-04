"""Guanlong egg block textures, recoloured from the Scorpios egg: a pale, chalky shell with rust and slate blotches
(the multicoloured Wucaiwan rocks). usage (from the repository root): python tools/item_art/guanlong_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2006)       # (Xu Xing and colleagues named Guanlong in 2006)
blot = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([236, 228, 212]) * (0.62 + 0.45 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale, chalky
    rust = (blot[..., None] > 0.84) & (lum > 40)
    slate = (blot[..., None] < 0.1) & (lum > 40)
    out = np.where(rust, np.array([170, 84, 46]) * (0.8 + 0.3 * (lum / 255.0)), shell)                    # rust blotches
    out = np.where(slate, np.array([96, 104, 118]) * (0.8 + 0.3 * (lum / 255.0)), out)                    # slate blotches
    crack = lum < 32
    out = np.where(crack, np.array([48, 40, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'guanlong_egg{suffix}.png'))
print('Guanlong eggs written')
