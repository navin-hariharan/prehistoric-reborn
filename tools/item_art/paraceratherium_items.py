"""Paraceratherium EMBRYO POD block textures (a mammal: the lab's artificial womb, egg-shaped so it uses the egg model, as
the Smilodon's), made from the Scorpios egg's shading and cracks: a frosted glass shell faintly dusted sand-colour, with
bright rim highlights, warm amber fluid inside and the long, grey curl of the calf - the long neck folded back along its
body - showing through it; the cracks of the later stages show as dark lines (the pod splitting as the calf stirs).
usage (from the repository root): python tools/item_art/paraceratherium_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(1911)       # (Forster-Cooper named Paraceratherium in 1911)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the calf: a grey body curled low in the pod, the neck folded up and back over it (a second, slimmer blob)
calf = np.clip(1.0 - np.sqrt(((xx - 7.0) / 3.6) ** 2 + ((yy - 9.0) / 2.3) ** 2), 0, 1)
neck = np.clip(1.0 - np.sqrt(((xx - 9.5) / 1.6) ** 2 + ((yy - 6.0) / 2.4) ** 2), 0, 1)
calf = np.maximum(calf, neck * 0.9)
fluid = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([214, 210, 196]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])     # frosted, sand-dusted
    amber = np.array([206, 146, 64]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * fluid[..., None]) + amber * 0.85 * fluid[..., None]
    out = out * (1 - 0.6 * calf[..., None]) + np.array([96, 92, 88]) * 0.6 * calf[..., None]     # the grey calf
    rim = (lum > 0.75)
    out = np.where(rim, np.array([240, 240, 232]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([58, 46, 34]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'paraceratherium_egg{suffix}.png'))
print('Paraceratherium embryo pods written')
