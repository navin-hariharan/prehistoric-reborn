"""Hyaenodon EMBRYO POD block textures (a mammal, like the Smilodon: the lab's artificial womb, egg-shaped so it uses the
egg model), made from the Scorpios egg's shading and cracks the same way as the Smilodon's pod (smilodon_items.py) but
in its own colours: a frosted, faintly green-grey glass shell with bright rim highlights, a darker, smoky amber fluid
inside and the grey-brown curl of the pup showing through the middle; the cracks of the later stages show as dark
lines (the pod splitting as the pup stirs). usage (from the repository root): python tools/item_art/hyaenodon_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1838)       # (Laizer & Parieu named Hyaenodon in 1838)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the pup curled up in the middle of the pod (a long dark blob: the long head tucked in), and the fluid round it
pup = np.clip(1.0 - np.sqrt(((xx - 7.5) / 3.6) ** 2 + ((yy - 8.0) / 2.3) ** 2), 0, 1)
fluid = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([190, 204, 196]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])
    amber = np.array([170, 120, 64]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * fluid[..., None]) + amber * 0.85 * fluid[..., None]
    out = out * (1 - 0.6 * pup[..., None]) + np.array([76, 64, 54]) * 0.6 * pup[..., None]
    rim = (lum > 0.75)
    out = np.where(rim, np.array([232, 240, 236]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([50, 40, 32]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'hyaenodon_egg{suffix}.png'))
print('Hyaenodon embryo pods written')
