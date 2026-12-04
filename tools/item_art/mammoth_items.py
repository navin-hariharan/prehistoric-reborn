"""Woolly Mammoth EMBRYO POD block textures (a mammal: the lab's artificial womb, egg-shaped so it uses the egg model,
as the Smilodon's), made from the Scorpios egg's shading and cracks: a frosted, faintly blue glass shell with bright rim
highlights, warm amber fluid inside and the dark, shaggy curl of the calf showing through - bigger than the cat's, with
a pale fleck of milk tusk; the cracks of the later stages show as dark lines (the pod splitting as the calf stirs).
usage (from the repository root): python tools/item_art/mammoth_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1799)       # (Blumenbach named Mammuthus primigenius in 1799)
grain = rng.random((16, 16))
hair = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the calf curled up in the middle of the pod (a big, shaggy dark blob), and the amber fluid round it
calf = np.clip(1.15 - np.sqrt(((xx - 7.5) / 3.8) ** 2 + ((yy - 8.3) / 3.1) ** 2), 0, 1)
fluid = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)
tusk = (np.abs(xx - 5) <= 0) & (yy >= 9) & (yy <= 10)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([200, 216, 226]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])
    amber = np.array([210, 146, 64]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * fluid[..., None]) + amber * 0.85 * fluid[..., None]
    coat = np.array([84, 50, 30]) * (0.8 + 0.4 * hair[..., None])
    out = out * (1 - 0.7 * calf[..., None]) + coat * 0.7 * calf[..., None]
    out = np.where(tusk[..., None] & (calf[..., None] > 0.2), np.array([226, 214, 186]), out)
    rim = (lum > 0.75)
    out = np.where(rim, np.array([236, 244, 248]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([60, 40, 28]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'mammoth_egg{suffix}.png'))
print('Mammoth embryo pods written')
