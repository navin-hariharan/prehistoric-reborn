"""Ankylosaurus egg block textures, recoloured from the Scorpios egg: a round, thick, pebbly grey-brown shell flecked
with dark brown; and the Broken Bone effect icon (a cracked white bone).
usage (from the repository root): python tools/item_art/ankylosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2015 + 9)
mottle = rng.random((16, 16))
grain = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True)
    shell = np.array([176, 166, 148]) * (0.62 + 0.45 * (lum / 255.0)) * (0.9 + 0.16 * grain[..., None])   # pebbly grey-brown
    blot = (mottle[..., None] > 0.72) & (lum > 40)
    out = np.where(blot, np.array([96, 78, 60]) * (0.8 + 0.3 * (lum / 255.0)), shell)                     # dark brown flecks
    crack = lum < 32
    out = np.where(crack, np.array([44, 38, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'ankylosaurus_egg{suffix}.png'))

# the effect icon (18 x 18): a diagonal white bone with knobbed ends, snapped in the middle
icon = np.zeros((18, 18, 4), np.uint8)
yy, xx = np.mgrid[0:18, 0:18].astype(float)
u = (xx + yy - 17.0) / np.sqrt(2.0)          # across the bone
v = (xx - yy) / np.sqrt(2.0)                 # along it (bottom-left -9 .. top-right +9)
shaft = (np.abs(u) <= 1.9) & (np.abs(v) <= 7.5)
knobs = np.zeros_like(shaft)
for end in (-1, 1):
    for side in (-1, 1):
        knobs |= (u - side * 1.9) ** 2 + (v - end * 7.0) ** 2 <= 3.6
bone = (shaft | knobs) & ~((np.abs(v - 0.3 * u) < 0.7))         # the break: a jagged gap across the middle
shade = np.clip(0.75 + 0.12 * (-u), 0.6, 1.0)
for c, val in enumerate((236, 228, 210)):
    icon[..., c] = np.where(bone, (val * shade).astype(np.uint8), 0)
icon[..., 3] = np.where(bone, 255, 0)
edge = bone & ~(np.roll(bone, 1, 0) & np.roll(bone, -1, 0) & np.roll(bone, 1, 1) & np.roll(bone, -1, 1))
icon[edge] = (92, 80, 66, 255)
gap = (np.abs(v - 0.3 * u) < 0.7) & (np.abs(u) <= 2.2)
icon[gap] = (150, 30, 30, 255)                                   # a red line where it broke
os.makedirs(os.path.join(TEX, 'mob_effect'), exist_ok=True)
Image.fromarray(icon, 'RGBA').save(os.path.join(TEX, 'mob_effect', 'broken_bone.png'))
print('Ankylosaurus eggs and the Broken Bone icon written')
