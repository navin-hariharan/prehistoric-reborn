"""Livyatan EMBRYO POD block textures (a whale is a mammal: the lab's artificial womb, egg-shaped so it uses the egg
model, like the Smilodon's - and an aquatic one: it can lie under water), made from the Scorpios egg's shading and
cracks: a sea-green frosted glass shell with bright rim highlights, clear blue-green seawater inside and the dark
curled shape of the calf showing through the middle, its pale lower jaw a faint line; the cracks of the later stages
show as dark lines (the pod splitting as the calf stirs).
usage (from the repository root): python tools/item_art/livyatan_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
rng = np.random.default_rng(2010)       # (Lambert et al. named Livyatan in 2010)
grain = rng.random((16, 16))
yy, xx = np.mgrid[0:16, 0:16]
# the calf curled in the middle of the pod (a long dark blob, head to the left), and the seawater round it
calf = np.clip(1.0 - np.sqrt(((xx - 7.5) / 4.2) ** 2 + ((yy - 8.5) / 2.2) ** 2), 0, 1)
jaw = (np.abs(yy - 9.5) < 0.6) & (xx > 3) & (xx < 7)
water = np.clip(1.0 - np.sqrt(((xx - 7.5) / 6.0) ** 2 + ((yy - 7.5) / 6.5) ** 2), 0, 1)

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    src = np.asarray(Image.open(os.path.join(TEX, 'block', f'scorpios_rex_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = src[..., :3], src[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    glass = np.array([186, 218, 212]) * (0.7 + 0.45 * lum) * (0.96 + 0.06 * grain[..., None])
    sea = np.array([60, 140, 150]) * (0.75 + 0.35 * lum)
    out = glass * (1 - 0.85 * water[..., None]) + sea * 0.85 * water[..., None]
    out = out * (1 - 0.6 * calf[..., None]) + np.array([46, 48, 54]) * 0.6 * calf[..., None]
    out = np.where(jaw[..., None] & (calf[..., None] > 0.2), np.array([150, 160, 160]), out)     # the calf's pale lip line
    rim = (lum > 0.75)
    out = np.where(rim, np.array([236, 248, 246]), out)                       # the glassy highlights
    crack = lum < 0.13
    out = np.where(crack, np.array([24, 44, 48]), out)
    img = np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(TEX, 'block', f'livyatan_egg{suffix}.png'))
print('Livyatan embryo pods written')
