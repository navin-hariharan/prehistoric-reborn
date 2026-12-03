"""The "Tools & Weapons" banner of the creative tab (banner_tools.png), in the same prehistoric style as the others:
built on the design's Lab-Made Hybrids banner (same frame, bevels and plate shading) in a warm flint-stone colour, with
a pixel-art icon - a stone axe and a flint-tipped spear, crossed and lashed with cord - and the same pair, larger and
faded into the plate, as the motif. The right end stays clear for the item count and the arrow drawn at runtime.

usage: python tools/creative_tab_art/banner_tools.py      (make_art.py calls it too)
"""
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFont

import make_art

STONE = (126, 122, 116)                  # the plate colour: flint grey (no other section is grey)
TITLE = 'Tools & Weapons'

# ---------------------------------------------------------------- the pixel-art icon (18 x 18)
WOOD, WOOD_D = (150, 102, 58), (102, 66, 36)
FLINT, FLINT_D, FLINT_L = (128, 134, 140), (78, 84, 92), (196, 202, 206)
CORD = (214, 186, 132)
OUTLINE = (34, 26, 20)


def icon():
    n = 18
    im = Image.new('RGBA', (n, n), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    # the spear: shaft bottom-left -> top-right, a leaf-shaped flint head, cord at the joint
    d.line([(3, 15), (11, 7)], fill=WOOD)
    d.line([(4, 15), (11, 8)], fill=WOOD_D)
    d.polygon([(11, 6), (13, 3), (16, 1), (15, 4), (12, 7)], fill=FLINT)
    for p in ((13, 4), (14, 3), (15, 2)):
        d.point(p, fill=FLINT_L)
    d.point((12, 6), fill=FLINT_D)
    d.point((10, 8), fill=CORD)
    d.point((11, 8), fill=CORD)
    # the stone axe: handle bottom-right -> top-left, a chipped flint head lashed on
    d.line([(15, 15), (6, 6)], fill=WOOD)
    d.line([(14, 15), (6, 7)], fill=WOOD_D)
    d.polygon([(2, 4), (5, 1), (8, 2), (9, 5), (6, 8), (2, 7)], fill=FLINT)
    for p in ((3, 4), (4, 3), (5, 2), (3, 5)):
        d.point(p, fill=FLINT_L)                                     # the knapped edge catching the light
    for p in ((7, 4), (8, 4), (6, 6), (7, 6), (5, 7)):
        d.point(p, fill=FLINT_D)                                     # chips
    for p in ((7, 7), (8, 8), (8, 7)):
        d.point(p, fill=CORD)                                        # the lashing
    # a dark outline round the whole thing (pixel art)
    a = np.asarray(im).copy()
    filled = a[..., 3] > 0
    grow = np.zeros_like(filled)
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            if dx or dy:
                grow |= np.roll(np.roll(filled, dy, 0), dx, 1)
    ring = grow & ~filled
    a[ring] = OUTLINE + (255,)
    return Image.fromarray(a, 'RGBA')


def pixel_up(img, scale):
    return img.resize((img.width * scale, img.height * scale), Image.NEAREST)


def make(out_dir=make_art.OUT):
    base = make_art.banner_crop('lab')                                 # 775 x 85 design px
    a = np.asarray(base).copy()
    for y in range(12, 73):                                            # clear the body (title, motif, count)
        a[y, 98:758] = np.median(a[y, 751:758], axis=0)
    box = a[12:73, 12:80].reshape(-1, 3)                               # clear the icon box
    bg = np.median(box[box.mean(1) < np.percentile(box.mean(1), 35)], 0)
    a[13:72, 13:79] = bg
    img = make_art.recolor(Image.fromarray(a), STONE).convert('RGBA')
    dark = tuple(int(v * 0.40) for v in STONE)
    ic = icon()
    # the icon, in its own colours (like the egg and the leaf), filling the box
    big = pixel_up(ic, 3)                                              # 54 x 54
    img.alpha_composite(big, (19, 15))
    # the motif: the same pair, larger, a pale stone tint faded into the plate (like the DNA / claws / nest)
    m = np.asarray(pixel_up(ic, 3)).astype(np.float32)                 # 54 x 54
    lum = (m[..., :3] @ np.array([0.3, 0.55, 0.15])) / 255.0
    tint_hi = np.array([min(255, v * 0.5 + 255 * 0.5) for v in STONE])
    tint_lo = np.array([v * 0.75 for v in STONE])
    rgb = tint_lo + (tint_hi - tint_lo) * np.clip(lum * 1.4, 0, 1)[..., None]
    alpha = (m[..., 3] > 0) * 0.42 * 255
    mot = Image.fromarray(np.dstack([rgb, alpha]).astype(np.uint8), 'RGBA')
    img.alpha_composite(mot, (488, 15))
    # the title, like the other added banners
    ss = 3
    bigimg = img.resize((img.width * ss, img.height * ss), Image.LANCZOS)
    d = ImageDraw.Draw(bigimg)
    font = ImageFont.truetype(make_art.TITLE_FONT, 44 * ss)
    bb = font.getbbox(TITLE)
    ty = (85 * ss - (bb[3] - bb[1])) / 2 - bb[1]
    d.text((104 * ss, ty), TITLE, font=font, fill=dark + (255,), stroke_width=int(1.5 * ss),
           stroke_fill=tuple(int(v * 0.6) for v in dark) + (255,))
    out = bigimg.resize(img.size, Image.LANCZOS).convert('RGB')
    make_art.to_banner_texture(out).save(os.path.join(out_dir, 'banner_tools.png'))
    return dark


if __name__ == '__main__':
    print('banner_tools.png written; lettering colour', make())
