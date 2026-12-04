"""Deinotherium EMBRYO POD block textures (a mammal: the lab's artificial womb, egg-shaped so it uses the egg model), made
from the Scorpios egg's shading and cracks, like the Smilodon's pod: a frosted, faintly blue glass shell with bright rim
highlights, murky grey-brown fluid inside and the dark curl of the calf - with the pale stubs of its tusks - showing
through the middle; the cracks of the later stages show as dark lines (the pod splitting as the calf stirs).
usage (from the repository root): python tools/item_art/deinotherium_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1829)       # (Kaup named Deinotherium in 1829)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the calf curled up in the middle of the pod (a soft dark blob), the murky fluid round it, two pale tusk stubs
calf = np.clip(1.0 - np.sqrt(((xx - 7.5) / 3.4) ** 2 + ((yy - 8.0) / 2.8) ** 2), 0, 1)
fluid = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)
tusks = ((xx == 6) | (xx == 8)) & (yy >= 9) & (yy <= 10)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([196, 212, 222]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])
    murk = np.array([150, 138, 116]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * fluid[..., None]) + murk * 0.85 * fluid[..., None]
    out = out * (1 - 0.6 * calf[..., None]) + np.array([78, 72, 68]) * 0.6 * calf[..., None]
    out = np.where(tusks[..., None], np.array([226, 216, 190]), out)
    rim = (lum > 0.75)
    out = np.where(rim, np.array([236, 244, 248]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([56, 50, 44]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'deinotherium_egg{suffix}.png'))
print('Deinotherium embryo pods written')
