"""Maiasaura egg block textures, recoloured from the Scorpios egg: an oval shell the size of an ostrich egg, pale
grey-buff and finely pitted, flecked with the earth of the nest mound (the eggs and eggshell of Egg Mountain).
usage (from the repository root): python tools/item_art/maiasaura_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1979)              # (Maiasaura: named by Horner & Makela, 1979)
grain = rng.random((16, 16))
pits = rng.random((16, 16)) > 0.86             # the fine pitting of the shell
earth = rng.random((16, 16))
for _ in range(2):
    earth = (earth + np.roll(earth, 1, 0) + np.roll(earth, 1, 1)) / 3.0
earth = (earth - earth.min()) / (earth.max() - earth.min())

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([214, 206, 186]) * (0.66 + 0.4 * (lum / 255.0)) * (0.95 + 0.08 * grain[..., None])   # pale grey-buff
    shell = np.where(pits[..., None] & (lum > 40), shell * 0.82, shell)
    dirt = (earth[..., None] > 0.78) & (lum > 40)
    out = np.where(dirt, np.array([120, 96, 70]) * (0.75 + 0.35 * (lum / 255.0)), shell)                # earth of the mound
    crack = lum < 32
    out = np.where(crack, np.array([56, 44, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'maiasaura_egg{suffix}.png'))
print('Maiasaura eggs written')
