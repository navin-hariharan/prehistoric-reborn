"""In-game branding, in the same style as the docs:

 - textures/item/logo.png: the main logo (docs/branding/icon_32.png, from assets.py), the icon of the creative tab
 - textures/gui/creative/frame.png: the title plate of the creative tab, repainted with the block-letter wordmark
   (one line: PREHISTORIC in pale stone, REBORN in amber-gold) and a pixel-art fossil skull, in crisp 1-GUI-pixel cells

    python tools/branding/ingame.py
"""
import os
import numpy as np
from PIL import Image

import wordmark as WM

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures')
OUTLINE = np.array((18, 13, 10, 255))


SPRITE = [   # the 16x16 tab icon, drawn by hand: the fossil T. rex skull from the title, jaws open
    "................",
    "................",
    "...OOOOO........",
    "..OBBBBBOOOO....",
    ".OBHHBBBBBBBOO..",
    ".OBHHBHHBBBBBBO.",
    ".ObbBBBBBBBBBdO.",
    ".ObHbbbbbbbbddO.",
    ".OdHbOOOOOOOOO..",
    "..ObO.T.T.T.T...",
    "..OdO..T.T.T.T..",
    "..OdbOOOOOOOO...",
    "...OddddddddO...",
    "....OOOOOOOO....",
    "................",
    "................",
]
SPRITE_PAL = {'O': (52, 34, 20), 'B': (246, 230, 196), 'b': (222, 200, 158), 'd': (178, 150, 106), 'H': (40, 26, 18),
              'T': (252, 244, 222)}


def sprite():
    img = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(SPRITE):
        for x, ch in enumerate(row):
            if ch != '.':
                img[y, x] = (*SPRITE_PAL[ch], 255)
    return Image.fromarray(img, 'RGBA')


def title_strip(cell=3):
    """PREHISTORIC REBORN in one line of block letters, one cell = one GUI pixel."""
    words = [('PREHISTORIC', WM.STONE), ('REBORN', WM.GOLD)]
    grids = [WM.word_grid(w) for w, _ in words]
    gap = 5
    h = 10; w = sum(g.shape[1] for g in grids) + gap * (len(grids) - 1)
    mask = np.zeros((h, w), bool); face = np.zeros((h, w, 3))
    x = 0
    rng = np.random.default_rng(2)
    for (word, ramp), g in zip(words, grids):
        gw = g.shape[1]
        mask[:, x:x + gw] = g
        t = np.linspace(0.05, 0.95, h)[:, None] * np.ones((1, gw))
        c = WM.ramp(ramp, t) * (1 + rng.normal(0, 0.03, (h, gw, 1)))
        face[:, x:x + gw] = c
        x += gw + gap
    # bevel per cell: lighter where the cell above is empty, darker where the cell below is empty
    above = np.vstack([np.zeros((1, w), bool), mask[:-1]]); below = np.vstack([mask[1:], np.zeros((1, w), bool)])
    face = np.where((mask & ~above)[..., None], np.clip(face * 1.15 + 0.05, 0, 1), face)
    face = np.where((mask & ~below)[..., None], face * 0.72, face)
    # one-cell drop shadow (down) and an outline ring
    H, W = h + 3, w + 3
    out = np.zeros((H, W, 4))
    m = np.zeros((H, W), bool); m[1:1 + h, 1:1 + w] = mask
    drop = np.roll(m, 1, 0) & ~m
    ring = np.zeros_like(m)
    for dy, dx in ((1, 0), (-1, 0), (0, 1), (0, -1), (1, 1), (1, -1), (-1, 1), (-1, -1)):
        ring |= np.roll(np.roll(m | drop, dy, 0), dx, 1)
    ring &= ~(m | drop)
    out[ring] = (*(OUTLINE[:3] / 255), 0.85)
    out[drop] = (0.06, 0.05, 0.04, 1)
    out[1:1 + h, 1:1 + w][mask, :3] = face[mask]; out[1:1 + h, 1:1 + w][mask, 3] = 1
    img = Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8), 'RGBA')
    return img.resize((W * cell, H * cell), Image.NEAREST)


def repaint_frame():
    path = os.path.join(ASSETS, 'gui', 'creative', 'frame.png')
    fr = np.asarray(Image.open(path).convert('RGBA')).copy()
    # wipe the old title: refill the plate with a clean stretch of it (the plate is plain left of the text)
    y0, y1 = 10, 53
    clean = fr[y0:y1, 80:110]
    for x in range(110, 690, 30):                 # (wide enough that running this again starts from a clean plate)
        w = min(30, 690 - x); fr[y0:y1, x:x + w] = clean[:, :w]
    img = Image.fromarray(fr, 'RGBA')
    strip = title_strip(3)
    em = sprite().crop((1, 2, 15, 14)).resize((42, 36), Image.NEAREST)
    total = em.width + 9 + strip.width
    x = (img.width - total) // 2
    cy = 31
    img.alpha_composite(em, (x, cy - em.height // 2))
    img.alpha_composite(strip, (x + em.width + 9, cy - strip.height // 2 + 1))
    img.save(path, optimize=True)


if __name__ == '__main__':
    Image.open(os.path.join(ROOT, 'docs', 'branding', 'icon_32.png')).save(os.path.join(ASSETS, 'item', 'logo.png'), optimize=True)
    repaint_frame()
    print('in-game art done')
