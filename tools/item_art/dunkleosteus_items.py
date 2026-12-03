"""Dunkleosteus egg block textures, recoloured from the Scorpios egg (its cracks show clearly): a clutch of big fish
eggs - a pale amber jelly with darker yolk spots showing through, a glossy highlight (it lies on the bottom, under water).
usage (from the repository root): python tools/item_art/dunkleosteus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(3720 + 17)
mottle = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the yolks: a few round spots spread over the faces (4 px grid, jittered)
yolk = np.zeros((16, 16))
for cy in range(1, 16, 4):
    for cx in range(1 + (cy // 4) % 2 * 2, 16, 4):
        d = np.hypot(yy - cy - 0.5 - rng.integers(0, 2), xx - cx - 0.5 - rng.integers(0, 2))
        yolk = np.maximum(yolk, (d < 1.0).astype(float))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    jelly = np.array([214, 190, 126]) * (0.7 + 0.38 * (lum / 255.0)) * (0.94 + 0.09 * mottle[..., None])    # amber jelly
    out = np.where(yolk[..., None] > 0, np.array([176, 108, 44]) * (0.8 + 0.3 * (lum / 255.0)), jelly)       # yolks
    shine = (mottle[..., None] > 0.93) & (lum > 120)
    out = np.where(shine, np.array([246, 240, 214]), out)                                                    # wet gloss
    crack = lum < 32
    out = np.where(crack, np.array([70, 48, 24]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'dunkleosteus_egg{suffix}.png'))
print('Dunkleosteus eggs written')
