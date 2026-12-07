"""Stenonychosaurus clutch textures, recoloured from the Troodon's (tools/item_art/troodon_items.py: the same paired
eggs standing on end in a dish-shaped mud nest - the Egg Mountain clutches): the shells cream-olive instead of
blue-grey, speckled dark brown; the nest the same. Run troodon_items.py first.
usage (from the repository root): python tools/item_art/stenonychosaurus_items.py"""
import os
import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
TEX = os.path.join(ROOT, 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures', 'block')

for suffix in ('', '_slightly_cracked', '_very_cracked'):
    img = np.asarray(Image.open(os.path.join(TEX, f'troodon_egg{suffix}.png')).convert('RGBA')).astype(float)
    out = img.copy()
    shell = img[:8, :8, :3]                                   # the shell: the top-left quarter
    lum = shell.mean(2, keepdims=True) / 255.0
    cream = np.array([214, 206, 160]) * (0.55 + 0.6 * lum)    # cream-olive
    dark = lum < 0.33
    out[:8, :8, :3] = np.where(dark, np.array([76, 58, 40]) * (0.7 + 0.6 * lum), cream)   # dark-brown speckles / cracks
    Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(TEX, f'stenonychosaurus_egg{suffix}.png'))
print('Stenonychosaurus eggs written')
