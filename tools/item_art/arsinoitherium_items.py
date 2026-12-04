"""Arsinoitherium EMBRYO POD block textures (a mammal: the lab's artificial womb, egg-shaped so it uses the egg model, as
the Smilodon's), made from the Scorpios egg's shading and cracks: a frosted, faintly blue glass shell with bright rim
highlights, the fluid inside a murky mangrove green, and the grey calf curled in the middle with the two pale stubs of
its horns; the cracks of the later stages show as dark lines (the pod splitting as the calf stirs).
usage (from the repository root): python tools/item_art/arsinoitherium_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1902)       # (Beadnell named Arsinoitherium in 1902)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the calf curled up in the middle of the pod (a soft grey blob), its horn buds, and the green fluid round it
calf = np.clip(1.0 - np.sqrt(((xx - 7.5) / 3.4) ** 2 + ((yy - 8.5) / 2.6) ** 2), 0, 1)
horns = ((yy == 5) & ((xx == 6) | (xx == 8))) | ((yy == 6) & ((xx == 6) | (xx == 8)))     # the two horn buds, side by side
fluid = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([196, 214, 222]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])
    murk = np.array([108, 132, 84]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * fluid[..., None]) + murk * 0.85 * fluid[..., None]
    out = out * (1 - 0.6 * calf[..., None]) + np.array([96, 90, 84]) * 0.6 * calf[..., None]
    out = np.where(horns[..., None] & (fluid[..., None] > 0.3), np.array([186, 176, 156]), out)   # the horn buds
    rim = (lum > 0.75)
    out = np.where(rim, np.array([236, 244, 248]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([48, 44, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'arsinoitherium_egg{suffix}.png'))
print('Arsinoitherium embryo pods written')
