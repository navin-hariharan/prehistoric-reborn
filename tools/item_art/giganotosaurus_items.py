"""Giganotosaurus egg block textures, recoloured from the Scorpios egg: a big, rough off-white shell blotched with
grey-green and rust; and the Laceration effect icon (a blood drop under three claw-like slashes).
usage (from the repository root): python tools/item_art/giganotosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2022 + 6)
mottle = rng.random((16, 16))
tone = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([222, 214, 196]) * (0.62 + 0.45 * (lum / 255.0))                 # rough off-white
    green = np.array([104, 112, 92]) * (0.8 + 0.3 * (lum / 255.0))                     # grey-green blotches
    rust = np.array([150, 84, 52]) * (0.8 + 0.3 * (lum / 255.0))                       # and a few rust ones
    blot = (mottle[..., None] > 0.74) & (lum > 40)
    out = np.where(blot, np.where(tone[..., None] > 0.7, rust, green), shell)
    crack = lum < 32
    out = np.where(crack, np.array([46, 38, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'giganotosaurus_egg{suffix}.png'))

# the effect icon (18 x 18): a dark-red blood drop with three diagonal slashes above it
icon = np.zeros((18, 18, 4), np.uint8)
yy, xx = np.mgrid[0:18, 0:18]
# the drop: a circle at the bottom, narrowing to a point at the top
cy, cx, r = 12.0, 9.0, 4.2
body = (xx - cx) ** 2 + (yy - cy) ** 2 <= r * r
tip = (yy >= 4) & (yy < cy) & (np.abs(xx - cx) <= (yy - 4) / (cy - 4) * r)
drop = body | tip
shade = np.clip(1.0 - ((xx - cx + 1.5) ** 2 + (yy - cy + 1.5) ** 2) / 40.0, 0.55, 1.0)
for c, v in enumerate((168, 20, 24)):
    icon[..., c] = np.where(drop, (v * shade).astype(np.uint8), 0)
icon[..., 3] = np.where(drop, 255, 0)
edge = drop & ~(np.roll(drop, 1, 0) & np.roll(drop, -1, 0) & np.roll(drop, 1, 1) & np.roll(drop, -1, 1))
icon[edge] = (70, 6, 10, 255)
icon[10, 7] = icon[11, 7] = (236, 120, 120, 255)                               # highlight
for k in range(3):                                                             # the slashes
    for t in range(5):
        x, y = 2 + 5 * k + t // 2 + 1, 1 + t
        if 0 <= x < 18 and not drop[y, x]:
            icon[y, x] = (214, 206, 196, 255)
            if x + 1 < 18 and not drop[y, x + 1]:
                icon[y, x + 1] = (120, 110, 104, 255)
os.makedirs(os.path.join(TEX, 'mob_effect'), exist_ok=True)
Image.fromarray(icon, 'RGBA').save(os.path.join(TEX, 'mob_effect', 'laceration.png'))
print('Giganotosaurus eggs and the Laceration icon written')
