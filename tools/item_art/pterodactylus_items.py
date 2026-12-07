"""Pterodactylus clutch textures, recoloured from the Dimorphodon's (the same soft, leathery pterosaur eggs on a gritty
scrape): pale bluish-white shells, finely flecked grey (the shell: the top-left quarter); the scrape as it is.
Run after the Dimorphodon's egg art exists.
usage (from the repository root): python tools/item_art/pterodactylus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures', 'block')
rng = np.random.default_rng(1809)
fleck = rng.random((16, 16))

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    img = np.asarray(Image.open(os.path.join(TEX, f'dimorphodon_egg{suffix}.png')).convert('RGBA')).astype(float)
    rgb, a = img[..., :3], img[..., 3:]
    lum = rgb.mean(2, keepdims=True) / 255.0
    pale = np.array([226, 232, 236]) * (0.55 + 0.55 * lum)                       # bluish-white
    out = np.where((fleck[..., None] > 0.88) & (lum > 0.3), np.array([140, 146, 152]) * (0.7 + 0.4 * lum), pale)
    out = np.where(lum < 0.18, rgb * 0.9, out)                                    # the cracks stay dark
    shell = np.zeros((16, 16, 1), bool)
    shell[:8, :8] = True
    out = np.where(shell, out, rgb)                                               # the scrape keeps its grit
    Image.fromarray(np.concatenate([np.clip(out, 0, 255), a], 2).astype(np.uint8), 'RGBA').save(
        os.path.join(TEX, f'pterodactylus_egg{suffix}.png'))
print('Pterodactylus eggs written')
