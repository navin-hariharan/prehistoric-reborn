"""Ankylodocus egg block textures, recoloured from the Scorpios egg: a big, round, thick sauropod shell from the lab,
dull grey-olive, knobbed all over with little pale bony bumps (an ankylosaur's osteoderms in the making) and a few dark
blotches.
usage (from the repository root): python tools/item_art/ankylodocus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2015 + 28)
mottle = rng.random((16, 16))
grain = rng.random((16, 16))
bumps = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([170, 172, 148]) * (0.62 + 0.42 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # grey-olive
    blot = (mottle[..., None] > 0.78) & (lum > 40)
    out = np.where(blot, np.array([84, 76, 60]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # dark blotches
    knob = (bumps[..., None] > 0.86) & (lum > 40) & ~blot
    out = np.where(knob, np.array([222, 212, 182]) * (0.85 + 0.2 * (lum / 255.0)), out)                    # pale bony knobs
    crack = lum < 32
    out = np.where(crack, np.array([46, 42, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'ankylodocus_egg{suffix}.png'))
print('Ankylodocus eggs written')
