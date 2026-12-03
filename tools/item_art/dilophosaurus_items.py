"""Dilophosaurus egg block textures (recoloured from the Scorpios egg: a sandy cream shell with umber speckles) and the
venom effect icon (18 x 18). usage (from the repository root): python tools/item_art/dilophosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1993)
speck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([226, 206, 166]) * (0.62 + 0.5 * (lum / 255.0))                  # sandy cream
    dots = (speck[..., None] > 0.8) & (lum > 40)
    out = np.where(dots, np.array([112, 78, 46]) * (0.8 + 0.3 * (lum / 255.0)), shell)  # umber speckles
    crack = lum < 32
    out = np.where(crack, np.array([46, 32, 22]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'dilophosaurus_egg{suffix}.png'))

# ---------------------------------------------------------------- the effect icon: a black drop with an oily sheen
os.makedirs(os.path.join(TEX, 'mob_effect'), exist_ok=True)
art = [
    "..................",
    "........KK........",
    "........KK........",
    ".......KDDK.......",
    ".......KDDK.......",
    "......KDDDDK......",
    ".....KDDGDDDK.....",
    ".....KDGHDDDK.....",
    "....KDDGHDDDDK....",
    "....KDDGDDDDDK....",
    "...KDDDDDDDDDDK...",
    "...KDDDDDDDDDDK...",
    "...KDDDDDDDDDDK...",
    "....KDDDDDDDDK....",
    ".....KKDDDDKK.....",
    ".......KKKK.......",
    "..................",
    "..................",
]
col = {'K': (6, 6, 6, 255), 'D': (24, 28, 22, 255), 'G': (70, 86, 66, 255), 'H': (170, 186, 160, 255), '.': (0, 0, 0, 0)}
img = Image.new('RGBA', (18, 18))
for y, row in enumerate(art):
    for x, ch in enumerate(row):
        img.putpixel((x, y), col[ch])
img.save(os.path.join(TEX, 'mob_effect', 'dilophosaurus_venom.png'))
print('eggs and the effect icon written')
