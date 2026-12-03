"""Indoraptor egg block textures (recoloured from the Scorpios egg: charcoal shell, gold flecks) and the Targeting
Laser item texture (16 x 16 pixel art). usage (from the repository root): python tools/item_art/indoraptor_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')

# ---------------------------------------------------------------- eggs
for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    sat = (rgb.max(2, keepdims=True) - rgb.min(2, keepdims=True))
    shell = np.clip(lum * 0.62 + 6, 0, 255) * np.array([0.96, 0.97, 1.04])          # charcoal, a cold sheen
    gold = np.array([214, 156, 52]) * (0.75 + 0.5 * (lum / 255.0))
    fleck = (sat > 30) & (lum > 50)
    out = np.where(fleck, gold, shell)
    crack = lum < 32
    out = np.where(crack, np.array([10, 9, 10]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'indoraptor_egg{suffix}.png'))

# ---------------------------------------------------------------- the Targeting Laser (a laser sight + signal unit)
K, D, G, L, R, W, Y = (16, 16, 18), (40, 42, 46), (78, 82, 88), (120, 124, 130), (230, 32, 28), (255, 190, 180), (214, 160, 52)
art = [
    "................",
    "................",
    "..........KK....",
    ".........KLLK...",
    "....KKKKKKGGKK..",
    "...KLLLLLLGGDRK.",
    "...KGGGGGGGDDRWK",
    "...KDDDDDDDDDRK.",
    "....KKKKKDKKKK..",
    ".......KDDK.....",
    "......KDGDK.....",
    "......KDDK......",
    ".....KDDYK......",
    ".....KDDK.......",
    "......KK........",
    "................",
]
pal = {'.': None, 'K': K, 'D': D, 'G': G, 'L': L, 'R': R, 'W': W, 'Y': Y}
img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
for y, row in enumerate(art):
    for x, ch in enumerate(row):
        if pal[ch] is not None:
            img.putpixel((x, y), pal[ch] + (255,))
os.makedirs(os.path.join(TEX, 'item'), exist_ok=True)
img.save(os.path.join(TEX, 'item', 'targeting_laser.png'))
print('written')
