"""Paints the guidebook's art (textures/gui/guidebook/): the open book, the corner flourishes of each tab's pages,
the sprite sheet (ribbons, frames, cards, icons, tabs, buttons) and the torn-paper popup sheet.

    python3 tools/guidebook/art.py            # writes everything (deterministic)

All of it is painted procedurally here (paint.py) - this mod's own art in a hand-painted field-book style: a
green leather cover with brass corners, parchment pages stitched down the spine, amber, ferns, fossils and DNA.
The sprite positions are written to assets/prehistoricreborn/guidebook/sprites.json, which the screen and the
offline preview (preview.py) read.
"""
import json
import math
import os
import random
import sys

import numpy as np
from scipy import ndimage

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from paint import (BAYER4, bezier, blob, canvas, dither_levels, hexc, line_pts, mask_from_points, outline_mask, over,  # noqa: E402
                   paint_levels, poly_mask, polyline, ramp, shade, stroke, to_image, value_noise, white_outline)

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn')
OUT = os.path.join(ASSETS, 'textures/gui/guidebook')
W, H = 576, 320

# ------------------------------------------------------------------------------------------------ palettes (dark -> light)
LEATHER = ramp('#0f1f1a', '#173027', '#1f3f33', '#2a5242', '#386552', '#4b7d66')
BRASS = ramp('#3a240c', '#6a4516', '#9a6a24', '#c4923a', '#e6bd62', '#fbe39a')
PARCH = ramp('#8f7146', '#a98a5b', '#c0a171', '#d2b787', '#e0c89a', '#ead7ad', '#f3e5c3')
PAGE_EDGE = ramp('#7c6440', '#a48a60', '#c9b088', '#e2cfa8', '#f0e2c2')
INK = hexc('#3b2a17')
INK_MID = hexc('#6e5233')
INK_LIGHT = hexc('#9a7c55')
THREAD = ramp('#4a1a12', '#7c2a1a', '#a8442a', '#cf6a3e')
AMBER = ramp('#4a2306', '#7a3f0a', '#b06414', '#de8f22', '#f5b840', '#ffe08a')
FERN = ramp('#14261a', '#1f3b24', '#2f5530', '#44723a', '#62924a', '#8cb45e')
FERN_WARM = ramp('#1e2a12', '#33451a', '#4c6222', '#6b822c', '#90a43a', '#b8c45a')
BONE = ramp('#4b3a26', '#7d6744', '#a89270', '#cbb994', '#e6dbbf', '#f7f1de')
STONE = ramp('#2a2a2e', '#44454b', '#5f6168', '#7f8189', '#a2a4ab', '#c6c8cc')
CLOUD = ramp('#7d8fa3', '#9fb2c4', '#c3d2de', '#e1eaf0', '#f6fafc')
WATER = ramp('#10263c', '#18405e', '#235f80', '#2f80a0', '#4da3bd', '#7fc6d6')
CORAL = ramp('#4a1626', '#7a2638', '#ad3c4a', '#d86458', '#f0946c')
GLASS = ramp('#1d3a3a', '#2f5d5a', '#4f8f86', '#86c2b4', '#c4ebdf', '#f2fff9')
GLOW = ramp('#1d4d2a', '#2f7a3c', '#4fb04c', '#8ee06a', '#d6ff9e')
RED = ramp('#3a0d0a', '#6a1912', '#9a2a1c', '#c4432a', '#e2683e')
VIOLET = ramp('#1f1030', '#3a2058', '#5a3584', '#7d55ad', '#a684d2')

GROUP_COLOURS = {   # the ribbon / tab colour of each tab of the book: (dark, mid, light)
    'guide': ('#6a3f10', '#b0741e', '#e0a648'),
    'small': ('#2f4a17', '#5a8a2c', '#8cbc4e'),
    'hunters': ('#4e120c', '#9a2a1c', '#d0553a'),
    'hybrids': ('#2a1446', '#5a3584', '#8f6cc0'),
    'fliers': ('#163650', '#2f6c9c', '#62a2d0'),
    'horned': ('#5a2a0c', '#b0581e', '#e08a48'),
    'duckbills': ('#0f3f3a', '#237a70', '#4fb0a2'),
    'sauropods': ('#3a4210', '#6e7c22', '#a4b248'),
    'sea': ('#0f2448', '#1f4a8a', '#4a7ec0'),
    'lab': ('#0f3a2a', '#21765a', '#4cb08a'),
    'stamps': ('#5a3a08', '#b8861a', '#eec04c'),
    'search': ('#2a2048', '#4f4590', '#8478c8'),
}


def jitter(seed):
    return random.Random(seed)


# ================================================================================================ the book

def page_mask():
    """The two pages (True) - slightly irregular outer edges, a dip at the spine."""
    m = np.zeros((H, W), bool)
    rng = jitter(5)
    for x in range(40, 537):
        top = 9 + (1 if rng.random() < 0.15 else 0)
        if 276 <= x <= 300:
            top = 11
        bot = 290 if not (282 <= x <= 294) else 292
        m[top:bot, x] = True
    return m


def parchment(mask, seed, warm=0.0):
    """Parchment: big soft stains in a few tones, darker towards the edges and the spine, a few fibres."""
    out = canvas(W, H)
    n1 = value_noise(W, H, 90, seed, 3, 0.45)
    n2 = value_noise(W, H, 26, seed + 1, 2)
    n3 = value_noise(W, H, 4, seed + 2, 1)
    edge = ndimage.distance_transform_edt(mask).astype(np.float32)
    xx = np.arange(W, dtype=np.float32)[None, :].repeat(H, 0)
    spine = np.exp(-((xx - 288) / 12.0) ** 2)          # the gutter shadow
    curl = np.exp(-((xx - 288) / 60.0) ** 2) * 0.10      # the pages curve down into the spine
    v = 0.80 + 0.20 * (n1 - 0.5) + 0.07 * (n2 - 0.5)
    v -= 0.36 * spine + curl
    v -= np.clip(1 - edge / 7.0, 0, 1) ** 2 * 0.30           # browned edges
    rng = np.random.RandomState(seed)
    yy, xg = np.mgrid[0:H, 0:W].astype(np.float32)
    for _ in range(4):                                     # tea-stain rings
        cx, cy, r = rng.uniform(70, 510), rng.uniform(30, 270), rng.uniform(12, 24)
        if abs(cx - 288) < 50:
            continue
        d = np.sqrt((xg - cx) ** 2 + (yy - cy) ** 2)
        v -= 0.07 * np.exp(-((d - r) / 1.6) ** 2) + 0.03 * (d < r)
    v = np.clip(v + warm, 0, 1)
    lv = np.clip(np.floor(v * len(PARCH) + (n3 - 0.5) * 0.35), 0, len(PARCH) - 1).astype(int)
    paint_levels(out, mask, lv, PARCH)
    # fibres and specks
    for _ in range(220):
        x, y = rng.randint(46, 530), rng.randint(14, 284)
        if not mask[y, x] or abs(x - 288) < 10:
            continue
        k = lv[y, x]
        col = PARCH[max(0, k - 1)] if rng.rand() < 0.7 else PARCH[min(len(PARCH) - 1, k + 1)]
        ln = rng.randint(1, 4)
        horiz = rng.rand() < 0.6
        for i in range(ln):
            xx_, yy_ = (x + i, y) if horiz else (x, y + i)
            if mask[yy_, xx_]:
                out[yy_, xx_] = col
    return out


def leather(x0, y0, x1, y1, r=6, seed=3):
    w, h = x1 - x0, y1 - y0
    m = np.ones((h, w), bool)
    for (cx, cy) in ((r, r), (w - r - 1, r), (r, h - r - 1), (w - r - 1, h - r - 1)):
        yy, xx = np.mgrid[0:h, 0:w]
        corner = ((xx < r) if cx == r else (xx > w - r - 1)) & ((yy < r) if cy == r else (yy > h - r - 1))
        m &= ~(corner & ((xx - cx) ** 2 + (yy - cy) ** 2 > r * r))
    n = value_noise(w, h, 9, seed, 3)
    grain = value_noise(w, h, 2, seed + 7, 1)
    v = 0.45 + 0.35 * (n - 0.5) + 0.25 * (grain - 0.5)
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    v += 0.10 * (1 - yy / h) - 0.06
    out = canvas(w, h)
    lv = dither_levels(np.clip(v, 0, 1), len(LEATHER) - 1) + 1
    paint_levels(out, m, lv, LEATHER)
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = LEATHER[0]
    inner = m & ~ndimage.binary_erosion(m, iterations=2) & ~edge
    out[inner & (yy < h / 2)] = LEATHER[5]
    # stitching, 4 px in
    ring = ndimage.binary_erosion(m, iterations=4) & ~ndimage.binary_erosion(m, iterations=5)
    stitch = ring & (((xx.astype(int) + yy.astype(int)) // 3) % 2 == 0)
    out[stitch] = hexc('#c99a3e')
    sh = ndimage.binary_erosion(m, iterations=5) & ~ndimage.binary_erosion(m, iterations=6) & stitch.__invert__()
    return out, m


def brass_corner(flipx, flipy, seed):
    s = 30
    m = np.zeros((s, s), bool)
    for y in range(s):
        for x in range(s):
            # an L-shaped cap with a scalloped inner edge
            if (x < 11 or y < 11) and x + y < 46:
                m[y, x] = True
            if x < 20 and y < 20 and (x - 20) ** 2 + (y - 20) ** 2 > 81 and x + y < 46:
                m[y, x] = True
    m[:2, :2] = False
    m[0, 2] = m[2, 0] = False
    layer = shade(m, BRASS, seed=seed)
    # rivets
    for (rx, ry) in ((5, 5), (5, 22), (22, 5)):
        rm = blob(s, s, rx + 0.5, ry + 0.5, 2.2, 2.2, seed=seed, rough=0)
        over(layer, shade(rm, BRASS, seed=seed + 1), 0, 0)
        layer[ry - 1, rx - 1] = BRASS[5]
    # engraved fern curl
    for i, (x, y) in enumerate(polyline([(9, 13), (11, 10), (14, 9), (16, 10)])):
        layer[y, x] = BRASS[1]
    if flipx:
        layer = layer[:, ::-1]
    if flipy:
        layer = layer[::-1, :]
    return layer


def amber_clasp():
    """The clasp at the foot of the spine: a brass mount holding a drop of amber with an insect in it."""
    w, h = 44, 26
    out = canvas(w, h)
    mount = poly_mask(w, h, [(2, 0), (41, 0), (42, 8), (36, 18), (22, 25), (8, 18), (2, 8)])
    over(out, shade(mount, BRASS, seed=11))
    gem = blob(w, h, 22, 10.5, 10, 7.5, seed=4, rough=0.05)
    g = shade(gem, AMBER, seed=12, light=(-0.4, -0.9))
    # the insect: a little dark silhouette (body, wings, legs)
    for (x, y) in [(20, 10), (21, 10), (22, 10), (23, 10), (24, 11), (19, 9), (18, 9), (21, 9), (22, 9), (21, 11), (20, 12), (23, 12),
                   (19, 11), (24, 9), (25, 12)]:
        g[y, x] = AMBER[1] if (x + y) % 3 else AMBER[0]
    g[7, 16] = g[7, 17] = g[8, 16] = AMBER[5]
    over(out, g)
    return out


def book():
    img = canvas(W, H)
    cov, _ = leather(26, 4, 550, 318)
    over(img, cov, 26, 4)
    # the cover's spine band at the foot (behind the pages)
    for (fx, fy, x, y) in ((0, 0, 26, 4), (1, 0, 520, 4), (0, 1, 26, 288), (1, 1, 520, 288)):
        over(img, brass_corner(fx, fy, seed=x + y), x, y)
    # the page block: edges of the stacked pages at the bottom and the outer sides
    blk = canvas(W, H)
    for i, y in enumerate(range(288, 302)):
        x0 = 36 + (i // 3)
        x1 = 540 - (i // 3)
        col = PAGE_EDGE[(i % 3) + (1 if i < 8 else 0)] if i < 12 else PAGE_EDGE[0]
        blk[y, x0:x1] = col
        # the dip at the spine
        for x in range(278, 299):
            d = abs(x - 288)
            if y < 290 + (10 - d) // 2:
                blk[y, x] = PAGE_EDGE[0] if d < 9 else blk[y, x]
    for x0, x1 in ((34, 40), (536, 542)):
        for y in range(12, 300):
            for x in range(x0, x1):
                blk[y, x] = PAGE_EDGE[(x + (y // 2)) % 3 + 1] if (x - x0) % 2 == 0 else PAGE_EDGE[1]
    over(img, blk)
    m = page_mask()
    over(img, parchment(m, 21))
    # the spine: a dark crease with the binding thread (a twisted, helix-like stitch)
    sp = canvas(W, H)
    for y in range(12, 291):
        sp[y, 287] = PARCH[0]
        sp[y, 288] = hexc('#7a5e38')
        sp[y, 289] = PARCH[0]
    for y in range(16, 286, 10):
        for k in range(8):
            t = k / 7.0
            x = 288 + round(math.sin(t * math.pi) * 3) * (1 if (y // 10) % 2 else -1)
            sp[y + k, x] = THREAD[1 + (k % 3)]
            sp[y + k, 288 + 288 - x] = THREAD[0] if k in (0, 7) else THREAD[2 + (k % 2)]
        sp[y + 3, 288] = THREAD[3]
    over(img, sp)
    over(img, amber_clasp(), 266, 294)
    return img


# ================================================================================================ flourishes

def fern_frond(w, h, base, tip, curl, leaflets, rmp, seed, side_len=7, droop=0.35):
    """A fern frond from base to tip along a curve: a stem with pairs of leaflets that shrink towards the tip."""
    xs = [base[0], tip[0]]
    ys = [base[1], tip[1]]
    pad = int(side_len) + 6
    ox, oy = int(min(xs) - abs(curl[0]) - pad), int(min(ys) - abs(curl[1]) - pad)
    lw, lh = int(max(xs) + abs(curl[0]) + pad) - ox, int(max(ys) + abs(curl[1]) + pad) - oy
    b = (base[0] - ox, base[1] - oy)
    t_ = (tip[0] - ox, tip[1] - oy)
    loc = canvas(lw, lh)
    ctrl = ((b[0] + t_[0]) / 2 + curl[0], (b[1] + t_[1]) / 2 + curl[1])
    pts = bezier(b, ctrl, t_, 60)
    stroke(loc, polyline([(round(x), round(y)) for x, y in pts]), rmp[1])
    rng = jitter(seed)
    for i in range(1, leaflets + 1):
        t = i / (leaflets + 1)
        k = int(t * 60)
        (x, y), (x2, y2) = pts[k], pts[min(k + 1, 60)]
        dx, dy = x2 - x, y2 - y
        ln = math.hypot(dx, dy) or 1
        along = math.atan2(dy, dx)
        L = side_len * (1.0 - 0.6 * t) + rng.uniform(-0.6, 0.6)
        for sgn in (1, -1):
            ang = along + sgn * (1.15 - droop * 0.5)
            cxl, cyl = x + math.cos(ang) * L * 0.5, y + math.sin(ang) * L * 0.5
            over(loc, leaf(lw, lh, cxl, cyl, max(3.0, L), ang, rmp, seed + i * 2 + (sgn > 0), width=0.3))
    over(loc, leaf(lw, lh, t_[0], t_[1], max(3.0, side_len * 0.5), math.atan2(t_[1] - pts[55][1], t_[0] - pts[55][0]), rmp, seed + 99, width=0.3))
    lay = canvas(w, h)
    over(lay, loc, ox, oy)
    return lay


def leaf_cluster(w, h, cx, cy, n, size, rmp, seed, spread=1.0):
    lay = canvas(w, h)
    rng = jitter(seed)
    for i in range(n):
        a = rng.uniform(0, 2 * math.pi)
        d = rng.uniform(0, size * spread)
        x, y = cx + math.cos(a) * d, cy + math.sin(a) * d * 0.7
        r = size * rng.uniform(0.45, 0.8)
        m = blob(w, h, x, y, r, r * 0.8, seed=seed + i, rough=0.35, freq=4, angle=rng.uniform(0, 3))
        over(lay, shade(m, rmp, seed=seed + i))
    return lay


def ammonite(w, h, cx, cy, r, rmp, seed):
    lay = canvas(w, h)
    m = blob(w, h, cx, cy, r, r, seed=seed, rough=0.02)
    over(lay, shade(m, rmp, seed=seed))
    # the spiral suture and ribs
    pts = []
    for i in range(160):
        t = i / 159.0
        ang = t * 3.2 * math.pi
        rr = r * (1 - t) * 0.92
        pts.append((cx + math.cos(ang) * rr, cy + math.sin(ang) * rr))
    stroke(lay, polyline(pts), rmp[1])
    for i in range(0, 160, 9):
        t = i / 159.0
        ang = t * 3.2 * math.pi
        rr = r * (1 - t) * 0.92
        rr2 = r * (1 - t - 0.17) * 0.92
        if rr2 > 1:
            stroke(lay, line_pts(cx + math.cos(ang) * rr, cy + math.sin(ang) * rr, cx + math.cos(ang) * rr2, cy + math.sin(ang) * rr2), rmp[2])
    return lay


def bone(w, h, x0, y0, x1, y1, thick, rmp, seed):
    lay = canvas(w, h)
    pts = polyline([(x0, y0), (x1, y1)])
    m = mask_from_points(w, h, pts, thick)
    for (x, y) in ((x0, y0), (x1, y1)):
        dx, dy = (x1 - x0), (y1 - y0)
        ln = math.hypot(dx, dy) or 1
        nx, ny = -dy / ln, dx / ln
        for s in (1, -1):
            m |= blob(w, h, x + nx * thick * s * 0.9, y + ny * thick * s * 0.9, thick * 1.15, thick * 1.15, seed=seed, rough=0.1)
    over(lay, shade(m, rmp, seed=seed))
    return lay


def tooth(w, h, x, y, length, rmp, seed, angle=0.0):
    pts = [(x - length * 0.28, y), (x + length * 0.28, y), (x + length * 0.05, y - length), (x - length * 0.05, y - length * 0.85)]
    ca, sa = math.cos(angle), math.sin(angle)
    pts = [(x + (px - x) * ca - (py - y) * sa, y + (px - x) * sa + (py - y) * ca) for px, py in pts]
    return shade(poly_mask(w, h, pts), rmp, seed=seed)


def helix(w, h, x0, y0, x1, y1, amp, turns, rmp_a, rmp_b, seed):
    """A DNA double helix between two points: two shaded strands and rungs."""
    lay = canvas(w, h)
    L = math.hypot(x1 - x0, y1 - y0)
    ux, uy = (x1 - x0) / L, (y1 - y0) / L
    nx, ny = -uy, ux
    n = int(L * 2)
    strands = [[], []]
    for i in range(n + 1):
        t = i / n
        ph = t * turns * 2 * math.pi
        for k in (0, 1):
            off = amp * math.sin(ph + k * math.pi)
            strands[k].append((x0 + ux * t * L + nx * off, y0 + uy * t * L + ny * off, math.cos(ph + k * math.pi)))
    for i in range(0, n + 1, 7):
        a, b = strands[0][i], strands[1][i]
        stroke(lay, line_pts(a[0], a[1], b[0], b[1]), rmp_b[2] if i % 14 else rmp_a[3])
    for k, rmp in ((0, rmp_a), (1, rmp_b)):
        for (x, y, depth) in strands[k]:
            xi, yi = round(x), round(y)
            col = rmp[3] if depth > 0.3 else (rmp[2] if depth > -0.4 else rmp[1])
            for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
                if 0 <= xi + dx < w and 0 <= yi + dy < h:
                    lay[yi + dy, xi + dx] = col
    return lay


def feather(w, h, x0, y0, x1, y1, width, rmp, seed):
    lay = canvas(w, h)
    pts = bezier((x0, y0), ((x0 + x1) / 2 + width, (y0 + y1) / 2), (x1, y1), 40)
    m = np.zeros((h, w), bool)
    for i, (x, y) in enumerate(pts):
        t = i / 40
        r = width * math.sin(math.pi * min(1, t * 1.1)) * 0.9 + 0.5
        m |= mask_from_points(w, h, [(x, y)], r)
    over(lay, shade(m, rmp, seed=seed))
    stroke(lay, polyline([(round(x), round(y)) for x, y in pts]), rmp[1])
    # barb notches
    rng = jitter(seed)
    for i in range(6, 36, 5):
        x, y = pts[i]
        lay[min(h - 1, int(y) + 1), min(w - 1, int(x) + int(width * 0.6))] = canvas(1, 1)[0, 0]
    return lay


def cloud(w, h, cx, cy, size, seed):
    lay = canvas(w, h)
    rng = jitter(seed)
    m = np.zeros((h, w), bool)
    for i in range(6):
        x = cx + rng.uniform(-size, size) * 1.3
        y = cy + rng.uniform(-size * 0.3, size * 0.2)
        r = size * rng.uniform(0.45, 0.8)
        m |= blob(w, h, x, y, r, r * 0.75, seed=seed + i, rough=0.1)
    m &= np.mgrid[0:h, 0:w][0] < cy + size * 0.45
    over(lay, shade(m, CLOUD, seed=seed, light=(-0.3, -0.95)))
    return lay


def flask(w, h, x, y, s, liquid, seed):
    """An Erlenmeyer flask with a liquid (x, y: the bottom left)."""
    lay = canvas(w, h)
    pts = [(x + s * 0.38, y - s), (x + s * 0.62, y - s), (x + s * 0.62, y - s * 0.62), (x + s, y), (x, y), (x + s * 0.38, y - s * 0.62)]
    m = poly_mask(w, h, pts)
    over(lay, shade(m, GLASS, seed=seed))
    liq = m & (np.mgrid[0:h, 0:w][0] > y - s * 0.38) & ndimage.binary_erosion(m)
    over(lay, shade(liq, liquid, seed=seed + 1, outline=False))
    return lay


def test_tube(w, h, x, y, ln, liquid, seed, angle=0.0):
    lay = canvas(w, h)
    pts = [(x + math.sin(angle) * t, y - math.cos(angle) * t) for t in np.linspace(0, ln, 20)]
    m = mask_from_points(w, h, pts, 2.6)
    over(lay, shade(m, GLASS, seed=seed))
    liq = mask_from_points(w, h, pts[:9], 1.6)
    over(lay, shade(liq, liquid, seed=seed, outline=False))
    return lay


def cycad(w, h, x, y, size, rmp, seed):
    """A cycad / tree-fern: a short trunk and a crown of fronds."""
    lay = canvas(w, h)
    trunk = blob(w, h, x, y - size * 0.25, size * 0.16, size * 0.3, seed=seed, rough=0.1)
    over(lay, shade(trunk, ramp('#2e1c0e', '#4a2e16', '#6a4422', '#8a5a2e', '#a87444'), seed=seed))
    rng = jitter(seed)
    for i in range(7):
        a = -math.pi / 2 + (i - 3) * 0.42 + rng.uniform(-0.1, 0.1)
        tip = (x + math.cos(a) * size, y - size * 0.55 + math.sin(a) * size * 0.75)
        over(lay, fern_frond(w, h, (x, y - size * 0.55), tip, (math.cos(a + 1.5) * size * 0.15, size * 0.18), 7, rmp, seed + i, side_len=size * 0.18))
    return lay


def reeds(w, h, x, y, n, height, rmp, seed):
    lay = canvas(w, h)
    rng = jitter(seed)
    for i in range(n):
        bx = x + rng.uniform(-n * 2, n * 2)
        hh = height * rng.uniform(0.6, 1.0)
        lean = rng.uniform(-6, 6)
        pts = polyline([(bx, y), (bx + lean * 0.4, y - hh * 0.5), (bx + lean, y - hh)])
        m = mask_from_points(w, h, pts, 1.1)
        over(lay, shade(m, rmp, seed=seed + i, outline=False))
        # horsetail joints
        for k in range(3, len(pts) - 2, 5):
            px, py = pts[k]
            if 0 <= py < h and 0 <= px + 1 < w:
                lay[py, px] = rmp[0]
                lay[py, px + 1] = rmp[0]
        if rng.random() < 0.5:
            tx, ty = pts[-1]
            over(lay, shade(blob(w, h, tx + 0.5, ty + 2, 1.6, 3.2, seed=seed + i, rough=0), ramp('#3a2410', '#5a3a1a', '#7c5426', '#9c6e34'), seed=seed))
    return lay


def waves(w, h, x0, x1, y, rmp, seed):
    lay = canvas(w, h)
    for row in range(4):
        yy = y + row * 4
        pts = [(x, yy + round(1.5 * math.sin((x + row * 5) / 4.0))) for x in range(x0, x1)]
        stroke(lay, pts, rmp[2 + row % 3])
    return lay


def seaweed(w, h, x, y, height, rmp, seed):
    lay = canvas(w, h)
    pts = [(x + 3 * math.sin(t / 7.0 + seed), y - t) for t in range(int(height))]
    m = mask_from_points(w, h, pts, 1.7)
    rng = jitter(seed)
    for k in range(4, int(height) - 4, 6):
        px, py = pts[k]
        s = 1 if (k // 6) % 2 else -1
        m |= blob(w, h, px + s * 3, py, 3, 1.6, seed=seed + k, rough=0.2, angle=0.5 * s)
    over(lay, shade(m, rmp, seed=seed))
    return lay


def shell(w, h, cx, cy, r, rmp, seed):
    """A scallop shell (a fan with ribs)."""
    lay = canvas(w, h)
    pts = [(cx, cy + r * 0.35)]
    for i in range(13):
        a = math.pi + i * math.pi / 12
        pts.append((cx + math.cos(a) * r, cy + math.sin(a) * r * 0.9))
    m = poly_mask(w, h, pts)
    over(lay, shade(m, rmp, seed=seed))
    for i in range(1, 12, 2):
        a = math.pi + i * math.pi / 12
        stroke(lay, line_pts(cx, cy + r * 0.3, cx + math.cos(a) * r * 0.85, cy + math.sin(a) * r * 0.8), rmp[2])
    return lay


def amber_drop(w, h, cx, cy, r, seed):
    m = blob(w, h, cx, cy, r, r * 1.15, seed=seed, rough=0.12)
    lay = shade(m, AMBER, seed=seed, light=(-0.4, -0.9))
    return lay


def footprint(w, h, cx, cy, s, col):
    """A three-toed theropod footprint (an ink stamp)."""
    lay = canvas(w, h)
    m = blob(w, h, cx, cy + s * 0.3, s * 0.32, s * 0.28, seed=1, rough=0.05)
    for a in (-0.55, 0.0, 0.55):
        pts = [(cx + math.sin(a) * s * t, cy - math.cos(a) * s * t) for t in np.linspace(0.1, 0.95, 10)]
        m |= mask_from_points(w, h, pts, max(1.0, s * 0.11))
    lay[m] = col
    return lay


def leaf(w, h, x, y, length, angle, rmp, seed, width=0.36):
    """One leaf: a broad pointed oval shaded from the top left, a soft inner outline and a midrib."""
    r = int(length / 2) + 3
    ox, oy = int(x) - r, int(y) - r
    lx, ly = x - ox, y - oy
    m = blob(2 * r, 2 * r, lx, ly, length / 2, max(1.5, length * width), seed=seed, rough=0.08, angle=angle)
    inner = [rmp[1]] + list(rmp[1:])
    loc = shade(m, inner, seed=seed, soft=0.7)
    ca, sa = math.cos(angle), math.sin(angle)
    stroke(loc, line_pts(lx - ca * length * 0.25, ly - sa * length * 0.25, lx + ca * length * 0.25, ly + sa * length * 0.25), rmp[2])
    lay = canvas(w, h)
    over(lay, loc, ox, oy)
    return lay


def bush(w, h, cx, cy, rx, ry, n, rmp, seed, size=(7, 12), accents=None):
    """A lush clump of leaves: back leaves darker, front ones lighter, one dark outline round the whole clump;
    a few berries / flowers if accents."""
    pad = int(size[1]) + 4
    lw, lh = int(2 * rx) + 2 * pad, int(2 * ry) + 2 * pad
    ox, oy = int(cx - rx) - pad, int(cy - ry) - pad
    local = _bush(lw, lh, cx - ox, cy - oy, rx, ry, n, rmp, seed, size, accents)
    lay = canvas(w, h)
    over(lay, local, ox, oy)
    return lay


def _bush(w, h, cx, cy, rx, ry, n, rmp, seed, size, accents):
    lay = canvas(w, h)
    rng = jitter(seed)
    leaves = []
    for i in range(n):
        a = rng.uniform(0, 2 * math.pi)
        d = rng.uniform(0, 1) ** 0.6
        x, y = cx + math.cos(a) * rx * d, cy + math.sin(a) * ry * d
        ang = math.atan2(y - cy + ry * 0.3, x - cx) + rng.uniform(-0.6, 0.6)
        leaves.append((y, x, ang, rng.uniform(*size), i))
    leaves.sort()
    dark = [rmp[0], rmp[1], rmp[1], rmp[2], rmp[3]]
    for y, x, ang, ln, i in leaves:
        depth = (y - (cy - ry)) / (2 * ry + 1e-6)
        rm = dark if depth < 0.3 else rmp
        over(lay, leaf(w, h, x, y, ln, ang, rm, seed + i))
    m = lay[..., 3] > 0.5
    lay[m & ~ndimage.binary_erosion(m)] = rmp[0]
    if accents is not None:
        for i in range(max(2, n // 8)):
            a = rng.uniform(0, 2 * math.pi)
            d = math.sqrt(rng.uniform(0, 0.7))
            x, y = int(cx + math.cos(a) * rx * d), int(cy + math.sin(a) * ry * d)
            for (dx, dy, k) in ((0, 0, 2), (1, 0, 3), (0, 1, 1), (1, 1, 2), (-1, 0, 1), (0, -1, 2)):
                if 0 <= y + dy < h and 0 <= x + dx < w:
                    lay[y + dy, x + dx] = accents[min(k, len(accents) - 1)]
    return lay


BERRY = ramp('#5a1a08', '#a83a12', '#e0662a', '#ffb070')
SPORE = ramp('#6a5a2a', '#b0a050', '#e6dc8a', '#fffbd0')
LILAC = ramp('#3a1a4a', '#6a3a8a', '#a070c0', '#e0c0f0')
SHELLC = ramp('#4a2a1a', '#8a5a3a', '#c49070', '#ecc4a4', '#fae6d4')
HELIX_A = ramp('#20103a', '#3a2058', '#6a46a0', '#a684d2')
HELIX_B = ramp('#0f3020', '#1d5a3a', '#3f9a6a', '#8ee0a8')
HELIX_AMBER = ramp('#3a1a06', '#7a3f0a', '#de8f22', '#ffe08a')


def deco(group):
    """The corner flourishes over the pages of a tab (transparent elsewhere): lush clumps at the four corners and the
    foot of the spine, each tab with its own plants and finds."""
    L = canvas(W, H)
    s = sum(map(ord, group))

    def add(layer):
        over(L, layer)

    def corners(leaves, accents, big=1.0):
        # (kept clear of the text columns: x 58..274 and 302..518, y 18..280, and of the ribbons at the foot)
        add(fern_frond(W, H, (34, 298), (120, 284), (8, -6), 10, leaves, s, side_len=8))
        add(fern_frond(W, H, (34, 292), (40, 222), (-8, 4), 8, leaves, s + 1, side_len=7))
        add(bush(W, H, 50, 290, 34 * big, 18 * big, int(64 * big), leaves, s + 2, accents=accents))
        add(fern_frond(W, H, (546, 18), (526, 96), (10, 0), 8, leaves, s + 4, side_len=7))
        add(bush(W, H, 532, 18, 22 * big, 12 * big, int(40 * big), leaves, s + 5, accents=accents))
        add(bush(W, H, 288, 297, 30, 10, 40, leaves, s + 6, size=(6, 10), accents=accents))
        add(bush(W, H, 532, 292, 24, 12, 34, leaves, s + 7, size=(6, 10)))
        add(bush(W, H, 42, 16, 14, 9, 16, leaves, s + 8, size=(6, 9)))

    if group in ('guide', 'search', 'stamps'):
        corners(FERN, AMBER[2:6])
        add(amber_drop(W, H, 92, 284, 4, s + 20))
        add(amber_drop(W, H, 104, 290, 3, s + 21))
        add(ammonite(W, H, 500, 289, 8, BONE, s + 22))
        add(amber_drop(W, H, 524, 44, 4, s + 23))
    elif group == 'small':
        corners(FERN_WARM, BERRY)
        for (x, y) in ((96, 288), (114, 280), (132, 290)):
            add(footprint(W, H, x, y, 7, hexc('#7d6340', 0.55)))
        add(cycad(W, H, 500, 302, 16, FERN, s + 20))
    elif group == 'hunters':
        corners(FERN, None)
        add(bone(W, H, 210, 298, 256, 292, 2.2, BONE, s + 20))
        add(tooth(W, H, 262, 298, 12, BONE, s + 21, angle=0.5))
        add(tooth(W, H, 228, 299, 8, BONE, s + 22, angle=0.9))
        add(bone(W, H, 480, 292, 520, 298, 2.2, BONE, s + 23))
        
    elif group == 'hybrids':
        dark = ramp('#0a1a14', '#12301f', '#1d4a30', '#2c6640', '#3f8456', '#5aa070')
        corners(dark, GLOW[1:5])
        add(helix(W, H, 64, 298, 150, 288, 4, 3.0, HELIX_A, HELIX_B, s + 20))
        add(flask(W, H, 112, 300, 16, GLOW, s + 21))
        add(helix(W, H, 524, 30, 524, 112, 4, 2.6, HELIX_A, HELIX_B, s + 22))
        add(test_tube(W, H, 496, 300, 18, VIOLET, s + 23, angle=-0.3))
    elif group == 'fliers':
        corners(FERN_WARM, None, big=0.8)
        add(cloud(W, H, 38, 70, 12, s + 20))
        add(cloud(W, H, 400, 8, 8, s + 21))
        add(feather(W, H, 66, 298, 150, 286, 4, ramp('#3a2a1a', '#6a5034', '#9a7a52', '#c4a676', '#e6d0a4'), s + 22))
        add(feather(W, H, 510, 300, 452, 288, 3.5, ramp('#1a2a3a', '#2a4a6a', '#4a7aa0', '#7aaacc', '#b4d4ea'), s + 23))
    elif group == 'horned':
        corners(FERN_WARM, BERRY)
        add(cycad(W, H, 108, 302, 16, FERN, s + 20))
        add(tooth(W, H, 500, 299, 15, BONE, s + 21, angle=-0.6))
        add(tooth(W, H, 514, 298, 11, BONE, s + 22, angle=-0.3))
        stones = canvas(W, H)
        for i, (x, y, r) in enumerate(((470, 298, 8), (452, 300, 5))):
            over(stones, shade(blob(W, H, x, y, r, r * 0.7, seed=s + i, rough=0.2), STONE, seed=s + i))
        add(stones)
    elif group == 'duckbills':
        corners(FERN, LILAC)
        add(reeds(W, H, 96, 300, 7, 22, FERN_WARM, s + 20))
        add(waves(W, H, 60, 150, 292, WATER, s + 21))
        add(reeds(W, H, 486, 300, 6, 20, FERN_WARM, s + 22))
    elif group == 'sauropods':
        corners(FERN, None, big=1.1)
        add(cycad(W, H, 112, 302, 16, FERN_WARM, s + 22))
    elif group == 'sea':
        sea_leaves = ramp('#0a2a24', '#124038', '#1d5a4c', '#2c7662', '#40927a', '#5aae92')
        corners(sea_leaves, CORAL[1:5], big=0.9)
        add(seaweed(W, H, 96, 300, 22, FERN, s + 20))
        add(shell(W, H, 120, 296, 8, SHELLC, s + 21))
        add(ammonite(W, H, 140, 292, 8, BONE, s + 22))
        add(waves(W, H, 420, 500, 292, WATER, s + 23))
        cor = canvas(W, H)
        for i in range(5):
            br = polyline([(486, 300), (486 + (i - 2) * 5, 290 - i % 2 * 3), (484 + (i - 2) * 7, 280 - (i % 3) * 3)])
            over(cor, shade(mask_from_points(W, H, br, 1.8), CORAL, seed=s + i))
        add(cor)
    elif group == 'lab':
        corners(FERN, GLOW[1:5], big=0.85)
        add(flask(W, H, 84, 300, 18, GLOW, s + 20))
        add(test_tube(W, H, 118, 300, 16, AMBER, s + 21, angle=0.3))
        add(test_tube(W, H, 128, 300, 14, RED, s + 22, angle=0.5))
        add(helix(W, H, 524, 30, 524, 112, 4, 2.6, HELIX_AMBER, HELIX_B, s + 23))
        add(flask(W, H, 486, 300, 16, AMBER, s + 24))
    return L


# ================================================================================================ the sprite sheet

class Sheet:
    """A packed sprite sheet: add(name, layer, outline=True) also adds '<name>_hover' (the white hover outline)."""

    def __init__(self, w=512, h=512):
        self.w, self.h = w, h
        self.img = canvas(w, h)
        self.x = self.y = self.row = 0
        self.sprites = {}

    def add(self, name, layer, hover=False):
        h, w = layer.shape[:2]
        if hover:
            layer_pad = canvas(w + 2, h + 2)
            over(layer_pad, layer, 1, 1)
            self.add(name + '_hover', white_outline(layer_pad))
        if self.x + w > self.w:
            self.x, self.y, self.row = 0, self.y + self.row + 1, 0
        if self.y + h > self.h:
            raise SystemExit(f'sprite sheet full at {name}')
        over(self.img, layer, self.x, self.y)
        self.sprites[name] = [self.x, self.y, w, h]
        self.x += w + 1
        self.row = max(self.row, h)


def ribbon(w, h, cols, notch=True, seed=0):
    """A cloth banner with forked tails and a fold shadow."""
    dark, mid, light = hexc(cols[0]), hexc(cols[1]), hexc(cols[2])
    rm = [dark, (dark + mid) / 2, mid, (mid + light) / 2, light]
    m = np.zeros((h, w), bool)
    m[:, 8:w - 8] = True
    for y in range(h):
        d = abs(y - (h - 1) / 2) / ((h - 1) / 2)
        cut = int(round((1 - d) * 5)) if notch else 0
        m[y, cut:8] = True
        m[y, w - 8:w - cut] = True
    out = canvas(w, h)
    n = value_noise(w, h, 6, seed, 2)
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    v = 0.55 + 0.25 * (n - 0.5) + 0.25 * (1 - yy / h) - 0.1 * (yy > h - 3)
    lv = dither_levels(np.clip(v, 0, 1), 4) + 1
    paint_levels(out, m, lv, rm)
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = rm[0]
    # the folds behind the ends
    for x in (8, w - 9):
        out[1:h - 1, x] = rm[1]
    # a stitched hem
    for x in range(10, w - 10, 3):
        out[2, x] = rm[4]
        out[h - 3, x] = rm[1]
    return out


def frame_card(w, h, seed, paper=None, shadow=True, torn_bottom=False):
    """A cream photo-card (polaroid) with a soft shadow."""
    out = canvas(w + 2, h + 2)
    if shadow:
        sh = np.zeros((h + 2, w + 2), bool)
        sh[2:h + 2, 2:w + 2] = True
        out[sh] = hexc('#6e5233', 0.35)
    m = np.zeros((h + 2, w + 2), bool)
    m[0:h, 0:w] = True
    paper = paper or ramp('#bfae8c', '#d8caa8', '#ebe1c6', '#f6efdd', '#fffaf0')
    n = value_noise(w + 2, h + 2, 5, seed, 2)
    lv = dither_levels(np.clip(0.6 + 0.3 * (n - 0.5), 0, 1), 3) + 2
    paint_levels(out, m, lv, paper)
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = paper[0]
    return out


def icon16(draw, size=16):
    c = canvas(size, size)
    draw(c)
    return c


def px(c, pts, col):
    for x, y in pts:
        if 0 <= y < c.shape[0] and 0 <= x < c.shape[1]:
            c[y, x] = col


def from_rows(rows, pal):
    """A small sprite from strings: each char an index into pal ('.' transparent)."""
    h, w = len(rows), max(len(r) for r in rows)
    c = canvas(w, h)
    for y, r in enumerate(rows):
        for x, ch in enumerate(r):
            if ch != '.' and ch != ' ':
                c[y, x] = pal[ch]
    return c


HEART = ['.##.##.', '#ab#bb#', '#aabbb#', '#abbbb#', '.#bbb#.', '..#b#..', '...#...']
SWORD = ['......##', '.....#c#', '....#c#.', '.#.#c#..', '..#c#...', '.#d#....', '#d#.#...', '##......']
SHIELD = ['#######', '#aaabb#', '#aabbb#', '#abbbb#', '.#bbb#.', '..#b#..', '...#...']
BOOT = ['..###..', '..#a#..', '..#a#..', '..#ab#.', '.#abbb#', '#aabbb#', '#######']
WING = ['......#', '....##a', '..##aa#', '.#aaa#.', '#aaa#..', '#a##...', '##.....']


def stat_icons(sheet):
    pal_heart = {'#': hexc('#4a1410'), 'a': hexc('#ff9a8a'), 'b': hexc('#c8302a')}
    pal_heart_empty = {'#': hexc('#7d6340'), 'a': hexc('#d9c49c'), 'b': hexc('#cbb58a')}
    pal_sword = {'#': hexc('#3b2a17'), 'c': hexc('#d8dde2'), 'd': hexc('#8a5a2e')}
    pal_sword_e = {'#': hexc('#9a7c55'), 'c': hexc('#d9c49c'), 'd': hexc('#c0a171')}
    pal_shield = {'#': hexc('#2a3440'), 'a': hexc('#a8c0d8'), 'b': hexc('#5a7a9c')}
    pal_shield_e = {'#': hexc('#9a7c55'), 'a': hexc('#e0cfa8'), 'b': hexc('#cbb58a')}
    pal_boot = {'#': hexc('#3a2410'), 'a': hexc('#c08a50'), 'b': hexc('#8a5a2e')}
    pal_boot_e = {'#': hexc('#9a7c55'), 'a': hexc('#e0cfa8'), 'b': hexc('#cbb58a')}
    pal_wing = {'#': hexc('#1d3a50'), 'a': hexc('#7ab0d4')}
    pal_wing_e = {'#': hexc('#9a7c55'), 'a': hexc('#e0cfa8')}
    sheet.add('heart', from_rows(HEART, pal_heart))
    sheet.add('heart_empty', from_rows(HEART, pal_heart_empty))
    half = from_rows(HEART, pal_heart)
    half[:, 4:] = from_rows(HEART, pal_heart_empty)[:, 4:]
    sheet.add('heart_half', half)
    sheet.add('sword', from_rows(SWORD, pal_sword))
    sheet.add('sword_empty', from_rows(SWORD, pal_sword_e))
    sheet.add('shield', from_rows(SHIELD, pal_shield))
    sheet.add('shield_empty', from_rows(SHIELD, pal_shield_e))
    sheet.add('boot', from_rows(BOOT, pal_boot))
    sheet.add('boot_empty', from_rows(BOOT, pal_boot_e))
    sheet.add('wing', from_rows(WING, pal_wing))
    sheet.add('wing_empty', from_rows(WING, pal_wing_e))


def ink_icon(rows, col='#4a3520', hl='#8a6a44'):
    return from_rows(rows, {'#': hexc(col), 'o': hexc(hl), 'r': hexc('#9a2a1c'), 'g': hexc('#3f7a3a'), 'b': hexc('#2f6c9c'), 'y': hexc('#c4923a'), 'w': hexc('#f3e5c3')})


# small ink glyphs for labels (10 x 10)
GLYPHS = {
    'diet_carnivore': ['....##....', '...#oo#...', '..#oooo#..', '.#oooooo#.', '.#ooorroo#', '.#oorrro#.', '..#ooo##..', '...###....', '....#.....', '...###....'],
    'diet_herbivore': ['.......##.', '.....##g#.', '....#gg#..', '...#ggg#..', '..#ggg#...', '.#ggg#....', '.#gg#.....', '#.##......', '#.........', '..........'],
    'diet_piscivore': ['..........', '...####...', '..#bbbb#.#', '.#bbwbbb##', '#bbbbbbbb#', '.#bbbbbb##', '..#bbbb#.#', '...####...', '..........', '..........'],
    'diet_omnivore': ['....##....', '...#oo#.##', '..#ooo##g#', '.#ooo#gg#.', '.#oo#gg#..', '.#oo#g#...', '..#ooo#...', '...###....', '..........', '..........'],
    'era': ['..........', '#########.', '#oooooooo#', '##########', '#yyyyyyyy#', '##########', '#oooooooo#', '##########', '#yyyyyyyy#', '##########'],
    'drops': ['...####...', '..#oooo#..', '.#oooooo#.', '##########', '#yyyyyyyy#', '#yy####yy#', '#yy#yy#yy#', '#yy####yy#', '#yyyyyyyy#', '##########'],
    'lab': ['...####...', '....##....', '....##....', '...#oo#...', '..#oooo#..', '.#oggggo#.', '#oggggggo#', '#ggggggggo', '#ggggggggo', '.########.'],
}


def ability_icons():
    """The 16 x 16 ink-and-wash icons of the abilities page (one per kind of behaviour)."""
    I = {}
    I['bite'] = ['................', '...##########...', '..#oooooooooo#..', '.#o#.#.#.#.#oo#.', '.#o..........#..', '.#oo#.#.#.#.##..', '..#ooooooooo#...', '...#########....', '................', '..#..#..#..#....', '...#..#..#..#...', '................', '................', '................', '................', '................']
    I['claw'] = ['.#......#.......', '.#o.....#o......', '..#o.....#o.....', '..#o.....#o.....', '...#o.....#o....', '...#o.....#o....', '....#o.....#o...', '....#o.....#o...', '.....#o.....#o..', '.....#o.....#o..', '......#o.....#o.', '......#o.....#o.', '.......#......#.', '................', '................', '................']
    I['charge'] = ['................', '......#.........', '.....#o#........', '....#ooo#.......', '...#ooooo#......', '..#ooooooo#.....', '...#ooooo#......', '....#ooo#.......', '.....#o#..##....', '......#..#oo#...', '........#oooo#..', '.......#oooooo#.', '........#oooo#..', '.........#oo#...', '..........##....', '................']
    I['pack'] = ['................', '..##.......##...', '.#oo#.....#oo#..', '.#oo#.....#oo#..', '..##.......##...', '.#oo#.....#oo#..', '#oooo#...#oooo#.', '................', '......##........', '.....#oo#.......', '.....#oo#.......', '......##........', '.....#oo#.......', '....#oooo#......', '................', '................']
    I['herd'] = I['pack']
    I['swim'] = ['................', '................', '.....##.........', '....#oo#........', '...#oooo#.......', '..#oooooo##.....', '.#oooooooo#.#...', '#ooooooooooo#...', '.#oooooooo#.#...', '..#######.......', '................', '.##..##..##..##.', '#..##..##..##..#', '................', '.##..##..##..##.', '#..##..##..##..#']
    I['fly'] = ['................', '................', '#..............#', '##............##', '#o#..........#o#', '#oo#...##...#oo#', '.#oo#.#oo#.#oo#.', '..#oo#oooo#oo#..', '...#oooooooo#...', '....##oooo##....', '......#oo#......', '.......##.......', '................', '................', '................', '................']
    I['camouflage'] = ['................', '...##....##.....', '..#oo#..#gg#....', '..#oo####gg#....', '...#oogggg#.....', '....#ggoo#......', '...#ggoooo#.....', '..#gg#oo#gg#....', '..#g#.##.#g#....', '...#......#.....', '................', '.#.#.#.#.#.#.#..', '................', '................', '................', '................']
    I['venom'] = ['.......##.......', '......#gg#......', '.....#gggg#.....', '....#gggggg#....', '....#ggwggg#....', '...#gggggggg#...', '...#gggggggg#...', '...#gggggggg#...', '....#gggggg#....', '.....######.....', '................', '.......#........', '......#g#.......', '.......#........', '................', '................']
    I['roar'] = ['................', '.##.......#.....', '#oo#.......#....', '#ooo#...#...#...', '#oooo#...#...#..', '#ooooo#...#..#..', '#oooooo#..#..#..', '#ooooo#...#..#..', '#oooo#...#...#..', '#ooo#...#...#...', '#oo#.......#....', '.##.......#.....', '................', '................', '................', '................']
    I['display'] = ['................', '....#.#.#.#.....', '...#r#r#r#r#....', '..#rrrrrrrrr#...', '..#rrrrrrrrr#...', '...#rrrrrrr#....', '....#ooooo#.....', '....#ooooo#.....', '.....#ooo#......', '......###.......', '................', '................', '................', '................', '................', '................']
    I['tail'] = ['................', '..........###...', '.........#ooo#..', '........#ooooo#.', '........#ooooo#.', '.......#oo###...', '......#oo#......', '.....#oo#.......', '....#oo#........', '...#oo#.........', '..#oo#..........', '.#oo#...........', '#oo#............', '##..............', '................', '................']
    I['stomp'] = ['................', '....######......', '....#oooo#......', '....#oooo#......', '....#oooo#......', '...#oooooo#.....', '...########.....', '................', '.#..#....#..#...', '#..#......#..#..', '................', '################', '#yyyyyyyyyyyyyy#', '################', '................', '................']
    I['night'] = ['................', '......####......', '....##oooo#.....', '...#ooo####.....', '..#ooo#.........', '..#oo#....#.....', '.#ooo#...###....', '.#ooo#....#.....', '.#ooo#..........', '..#ooo#......#..', '..#oooo#....###.', '...#ooooo####.#.', '....##ooooo#....', '......#####.....', '................', '................']
    I['egg'] = ['................', '......####......', '.....#oooo#.....', '....#oooooo#....', '...#oooooooo#...', '...#ooyoooyo#...', '..#oooooooooo#..', '..#ooyoooooyo#..', '..#oooooyooooo#.', '..#oooooooooo#..', '...#oooooooo#...', '....##oooo##....', '......####......', '................', '................', '................']
    I['fish'] = ['................', '................', '................', '....######......', '...#bbbbbb#...#.', '..#bwbbbbbb#.##.', '.#bbbbbbbbbb##..', '#bbbbbbbbbbbb#..', '.#bbbbbbbbbb##..', '..#bbbbbbbb#.##.', '...#bbbbbb#...#.', '....######......', '................', '................', '................', '................']
    I['dig'] = ['................', '.........##.....', '........#oo#....', '.......#oo#.....', '......#oo#......', '.....#oo#.......', '....#oo#........', '...#oo#.........', '..#oo#..........', '.###............', '#yyy#...........', '#yyyy#..........', '.#yyy#..........', '..###...........', '................', '................']
    I['climb'] = ['..#..........#..', '..##........##..', '..#o#......#o#..', '..#oo######oo#..', '..#oooooooooo#..', '..#o#......#o#..', '..##........##..', '..#..........#..', '..##........##..', '..#o#......#o#..', '..#oo######oo#..', '..#oooooooooo#..', '..#o#......#o#..', '..##........##..', '..#..........#..', '................']
    I['ride'] = ['................', '................', '....########....', '...#yyyyyyyy#...', '..#yyyyyyyyyy#..', '.#yyy#####yyyy#.', '.#yy#.....#yyy#.', '..##.......##...', '...#.......#....', '...#.......#....', '..###.....###...', '..#o#.....#o#...', '..###.....###...', '................', '................', '................']
    I['tame'] = ['................', '..##......##....', '.#rr#....#rr#...', '#rrrr#..#rrrr#..', '#rrrrr##rrrrr#..', '#rrrrrrrrrrrr#..', '.#rrrrrrrrrr#...', '..#rrrrrrrr#....', '...#rrrrrr#.....', '....#rrrr#......', '.....#rr#.......', '......##........', '................', '................', '................', '................']
    I['heal'] = ['................', '......####......', '......#gg#......', '......#gg#......', '......#gg#......', '..#####gg#####..', '..#gggggggggg#..', '..#gggggggggg#..', '..#####gg#####..', '......#gg#......', '......#gg#......', '......#gg#......', '......####......', '................', '................', '................']
    I['scent'] = ['................', '.....#..#..#....', '....#..#..#.....', '.....#..#..#....', '......#..#..#...', '.....#..#..#....', '................', '...#######......', '..#ooooooo##....', '.#ooooooooo##...', '.#oo#ooooooo#...', '..##.#oooooo#...', '......######....', '................', '................', '................']
    I['steal'] = ['................', '....#####.......', '...#yyyyy#......', '..#yyyyyyy#.....', '..#yywyyyy#.....', '..#yyyyyyy#.....', '...#yyyyy#......', '....#####.......', '........#.......', '.........#......', '..........#.....', '......#....#....', '.......#####....', '................', '................', '................']
    I['door'] = ['................', '...##########...', '...#oooooooo#...', '...#o##oo##o#...', '...#o##oo##o#...', '...#oooooooo#...', '...#oooooo#o#...', '...#oooooo#o#...', '...#o##oo##o#...', '...#o##oo##o#...', '...#oooooooo#...', '...#oooooooo#...', '...##########...', '................', '................', '................']
    I['armor'] = ['................', '..############..', '..#oooooooooo#..', '..#o##o##o##o#..', '..#oooooooooo#..', '..#oo##o##o#o#..', '..#oooooooooo#..', '...#o##o##oo#...', '...#oooooooo#...', '....#oo##oo#....', '.....#oooo#.....', '......#oo#......', '.......##.......', '................', '................', '................']
    I['leap'] = ['................', '.........##.....', '........#oo#....', '.....#..#oo#....', '....#.#..##.....', '...#...#oo#.....', '..#....#ooo#....', '.#....#oo#oo#...', '#....#oo#..##...', '....#oo#.....#..', '...#oo#.........', '..###...........', '................', '................', '................', '................']
    I['cold'] = ['.......#........', '.....#.#.#......', '......###.......', '..#....#....#...', '...#...#...#....', '#..##..#..##..#.', '.###########....', '#..##..#..##..#.', '...#...#...#....', '..#....#....#...', '......###.......', '.....#.#.#......', '.......#........', '................', '................', '................']
    I['heat'] = ['.......#........', '...#...#...#....', '....#.....#.....', '......###.......', '.....#yyy#......', '##..#yyyyy#..##.', '....#yyyyy#.....', '.....#yyy#......', '......###.......', '....#.....#.....', '...#...#...#....', '.......#........', '................', '................', '................', '................']
    I['sense'] = ['................', '................', '.....######.....', '...##oooooo##...', '..#oo##ww##oo#..', '.#oo#..ww..#oo#.', '#oo#..####..#oo#', '.#oo#..ww..#oo#.', '..#oo##ww##oo#..', '...##oooooo##...', '.....######.....', '................', '................', '................', '................', '................']
    I['call'] = I['roar']
    I['pet'] = I['tame']
    I['grab'] = ['................', '.#..#..#........', '.#o.#o.#o.......', '.#o.#o.#o.......', '.#oo#oo#o..#....', '.#oooooooo#o....', '.#oooooooooo....', '..#oooooooo#....', '...#oooooo#.....', '....######......', '................', '................', '................', '................', '................', '................']
    I['spines'] = ['................', '..#...#...#...#.', '..#o..#o..#o..#o', '.#oo.#oo.#oo.#oo', '.#oo.#oo.#oo.#oo', '#ooo#ooo#ooo#ooo', '################', '#oooooooooooooo#', '#oooooooooooooo#', '################', '................', '................', '................', '................', '................', '................']
    I['bleed'] = ['................', '.......#........', '......#r#.......', '.....#rrr#......', '....#rrrrr#.....', '...#rrrrrrr#....', '...#rrwrrrr#....', '...#rrrrrrr#....', '....#rrrrr#.....', '.....#####......', '.........#......', '........#r#.....', '.........#......', '................', '................', '................']
    I['eat'] = ['................', '.......####.....', '......#oooo#....', '.....#oooooo#...', '....#oo#####....', '...#oo#.........', '...#o#..........', '...#o#..........', '..#oo#..........', '.#oo#...........', '#oo#............', '###.............', '................', '................', '................', '................']
    I['baby'] = I['egg']
    I['star'] = ['.......#........', '.......#........', '......#y#.......', '......#y#.......', '#######y#######.', '.#yyyyyyyyyyy#..', '..#yyyyyyyyy#...', '...#yyyyyyy#....', '...#yyy#yyy#....', '..#yy#...#yy#...', '..#y#.....#y#...', '.##.........##..', '................', '................', '................', '................']
    return {k: ink_icon(v) for k, v in I.items()}


ABILITY_ICON_NAMES = ['bite', 'claw', 'charge', 'pack', 'herd', 'swim', 'fly', 'camouflage', 'venom', 'roar', 'display', 'tail', 'stomp',
                      'night', 'egg', 'fish', 'dig', 'climb', 'ride', 'tame', 'heal', 'scent', 'steal', 'door', 'armor', 'leap', 'cold',
                      'heat', 'sense', 'call', 'pet', 'grab', 'spines', 'bleed', 'eat', 'baby', 'star']


def era_scene(kind, w=58, h=40):
    """The little painted landscape on the era card."""
    c = canvas(w, h)
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    skies = {'triassic': ('#e8b070', '#f4d6a0'), 'jurassic': ('#8cc0c8', '#d8ecdc'), 'cretaceous': ('#a0b8d8', '#e8dcc0'),
             'cenozoic': ('#9cc4e0', '#e4eef0'), 'ice': ('#a8c4d8', '#eef4f8'), 'paleozoic': ('#2f6a80', '#6aa8b8'),
             'lab': ('#1f3a34', '#3a6a5c'), 'sea_mesozoic': ('#3a80a8', '#8cc8d8')}
    top, bot = skies[kind]
    t = yy / h
    sky = hexc(top) * (1 - t[..., None]) + hexc(bot) * t[..., None]
    lv = dither_levels(t, 4)
    c[:] = sky
    # posterise the gradient a little
    for k in range(4):
        sel = lv == k
        c[sel] = hexc(top) * (1 - k / 3) + hexc(bot) * (k / 3)
    s = sum(map(ord, kind))
    if kind == 'triassic':
        over(c, shade(blob(w, h, 40, 30, 22, 12, seed=s, rough=0.3), ramp('#5a2a14', '#8a4422', '#b0602e', '#cc7c3e', '#e09a56'), seed=s))
        over(c, shade(blob(w, h, 10, 34, 16, 9, seed=s + 1, rough=0.3), ramp('#4a2412', '#7a3c1e', '#a05428', '#c06c34'), seed=s))
        ground = yy > 33
        c[ground] = hexc('#c08a50')
        c[(yy > 36)] = hexc('#a06c3a')
        over(c, cycad(w, h, 46, 36, 9, FERN_WARM, s))
    elif kind == 'jurassic':
        over(c, shade(blob(w, h, 18, 30, 26, 14, seed=s, rough=0.2), ramp('#1a3a2a', '#2a5a3a', '#3a7a48', '#5a9a5a'), seed=s))
        c[yy > 32] = hexc('#4a7a3a')
        c[yy > 36] = hexc('#3a5a2a')
        over(c, fern_frond(w, h, (8, 40), (20, 24), (-4, 0), 6, FERN, s, side_len=5))
        over(c, fern_frond(w, h, (52, 40), (40, 22), (4, 0), 6, FERN_WARM, s + 1, side_len=5))
        # a conifer
        tr = poly_mask(w, h, [(34, 6), (42, 30), (26, 30)])
        over(c, shade(tr, FERN, seed=s))
    elif kind == 'cretaceous':
        over(c, shade(poly_mask(w, h, [(4, 32), (22, 8), (32, 18), (40, 10), (56, 32)]), ramp('#3a3a4a', '#5a5a6a', '#7a7a8a', '#9a9aa8', '#c0c0cc'), seed=s))
        c[2:6, 20:24] = hexc('#e4dccc')
        c[yy > 31] = hexc('#6a8a3a')
        c[yy > 35] = hexc('#4a6a2a')
        over(c, leaf_cluster(w, h, 12, 34, 5, 4, FERN_WARM, s))
        for (fx, fy) in ((8, 33), (16, 35), (48, 34)):
            c[fy, fx] = hexc('#e06a8a')
    elif kind == 'cenozoic':
        c[yy > 28] = hexc('#a8a850')
        c[yy > 32] = hexc('#8a8a3a')
        c[yy > 36] = hexc('#6a6a2a')
        tree = blob(w, h, 40, 18, 12, 5, seed=s, rough=0.2)
        over(c, shade(tree, FERN_WARM, seed=s))
        c[22:30, 40] = hexc('#4a3020')
        for x in range(2, w, 3):
            c[27 + (x % 2), x] = hexc('#c0c060')
    elif kind == 'ice':
        over(c, shade(poly_mask(w, h, [(0, 30), (16, 10), (30, 30)]), ramp('#6a7a8a', '#8a9aa8', '#b0c0cc', '#d8e4ec', '#f4f8fc'), seed=s))
        over(c, shade(poly_mask(w, h, [(24, 30), (42, 6), (58, 30)]), ramp('#6a7a8a', '#8a9aa8', '#b0c0cc', '#d8e4ec', '#f4f8fc'), seed=s + 1))
        c[yy > 30] = hexc('#e8f0f4')
        c[yy > 35] = hexc('#c8d8e0')
        for x in range(3, w, 7):
            c[24 + x % 5, x] = hexc('#ffffff')
    elif kind in ('paleozoic', 'sea_mesozoic'):
        c[yy > 34] = hexc('#c8b080')
        c[yy > 37] = hexc('#a89060')
        for x in (6, 14, 48):
            over(c, seaweed(w, h, x, 38, 16 + x % 7, FERN, s + x))
        for i in range(5):
            c[6 + i * 5, 30 + (i % 2) * 6] = hexc('#e8f8ff', 0.8)
        over(c, ammonite(w, h, 36, 32, 4, BONE, s))
    elif kind == 'lab':
        c[yy > 30] = hexc('#2a2e30')
        c[yy > 31] = hexc('#3a4044')
        for x0 in (6, 22, 38):
            c[8:28, x0:x0 + 12] = hexc('#4a7a6a')
            c[9:27, x0 + 1:x0 + 11] = hexc('#8ee0b0', 0.55)
            c[8:28, x0] = hexc('#1a2a26')
            c[8:28, x0 + 11] = hexc('#1a2a26')
            c[8, x0:x0 + 12] = hexc('#1a2a26')
            c[27, x0:x0 + 12] = hexc('#1a2a26')
        over(c, helix(w, h, 28, 4, 28, 30, 3, 1.5, ramp('#20103a', '#3a2058', '#6a46a0', '#a684d2'), ramp('#0f3020', '#1d5a3a', '#3f9a6a', '#8ee0a8'), s))
    return c


def stamp(kind, inked, cols):
    """A round ink stamp: hatched (an egg cracking) / tamed (a heart); inked = coloured, else a faint dashed ring."""
    s = 18
    c = canvas(s, s)
    yy, xx = np.mgrid[0:s, 0:s].astype(np.float32)
    d = np.sqrt((xx + 0.5 - s / 2) ** 2 + (yy + 0.5 - s / 2) ** 2)
    ring = (d < 8.6) & (d > 7.2)
    disc = d < 7.2
    if inked:
        col = hexc(cols[1])
        c[ring] = col
        c[disc] = hexc(cols[2], 0.35)
        # a speckled ink texture
        n = np.random.RandomState(len(kind)).rand(s, s)
        c[ring & (n < 0.15)] = hexc(cols[2])
    else:
        dash = ring & (((np.arctan2(yy - s / 2, xx - s / 2) * 6 / math.pi) % 2) < 1)
        c[dash] = hexc('#b49a70')
    glyph = {'hatched': ['..##..', '.#oo#.', '#o#o##', '#oo#o#', '#oooo#', '.####.'],
             'tamed': ['.#..#.', '#o##o#', '#oooo#', '.#oo#.', '..##..', '......']}[kind]
    gcol = hexc(cols[0]) if inked else hexc('#c4ae86')
    for y, r in enumerate(glyph):
        for x, ch in enumerate(r):
            if ch != '.':
                c[6 + y, 6 + x] = gcol if ch == '#' else (hexc(cols[2]) if inked else hexc('#e0d0ac'))
    return c


def tab_right(cols, state):
    """A bookmark tab sticking out to the right of the book: an arrow-ended strip (state: off / on)."""
    w, h = 46, 23
    dark, mid, light = hexc(cols[0]), hexc(cols[1]), hexc(cols[2])
    rm = [dark, (dark + mid) / 2, mid, (mid + light) / 2, light]
    m = np.zeros((h, w), bool)
    for y in range(h):
        d = abs(y - (h - 1) / 2)
        m[y, 0:w - 8 + int(8 - d * 8 / ((h - 1) / 2))] = True
    out = canvas(w, h)
    n = value_noise(w, h, 5, len(cols[0]), 2)
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    v = 0.5 + 0.25 * (n - 0.5) + 0.25 * (1 - yy / h) + (0.12 if state == 'on' else -0.08)
    lv = dither_levels(np.clip(v, 0, 1), 4) + 1
    paint_levels(out, m, lv, rm)
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = rm[0]
    out[1, 1:w - 9] = rm[4]
    for x in range(3, w - 12, 3):
        out[h - 3, x] = rm[1]
    out[:, 0:2][m[:, 0:2]] = rm[0]
    return out


def tab_left(cols, state):
    t = tab_right(cols, state)
    return t[:, ::-1].copy()


def bookmark_ribbon(cols, state):
    """A ribbon bookmark hanging from the foot of the book (a swallow-tail end)."""
    w, h = 22, 30
    dark, mid, light = hexc(cols[0]), hexc(cols[1]), hexc(cols[2])
    rm = [dark, (dark + mid) / 2, mid, (mid + light) / 2, light]
    m = np.zeros((h, w), bool)
    m[:, :] = True
    for y in range(h - 6, h):
        k = y - (h - 6)
        m[y, w // 2 - k:w // 2 + k] = False
    out = canvas(w, h)
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    v = 0.5 + 0.3 * (1 - xx / w) * 0.6 + (0.12 if state == 'on' else -0.05)
    lv = dither_levels(np.clip(v, 0, 1), 4) + 1
    paint_levels(out, m, lv, rm)
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = rm[0]
    out[0:2, :] = rm[0]
    return out


def arrow_button(direction, state):
    """The page-turn buttons: a parchment tag with an inked arrow."""
    w, h = 26, 16
    m = np.ones((h, w), bool)
    m[0, 0] = m[0, -1] = m[-1, 0] = m[-1, -1] = False
    out = canvas(w, h)
    pap = ramp('#8f7146', '#c0a171', '#e0c89a', '#f3e5c3')
    out[m] = pap[2] if state == 'off' else pap[3]
    edge = m & ~ndimage.binary_erosion(m)
    out[edge] = pap[0]
    out[h - 2, 1:w - 1] = pap[1]
    shape = ['......#.......', '.....##.......', '....#o#########', '...#ooooooooooo#', '....#o#########', '.....##.......', '......#.......']
    a = ink_icon(shape, col='#4a3520' if state == 'off' else '#7a2a14', hl='#9a7c55' if state == 'off' else '#c4432a')
    if direction == 'next':
        a = a[:, ::-1]
    over(out, a, (w - a.shape[1]) // 2, (h - a.shape[0]) // 2)
    return out


def close_button(state):
    s = 16
    out = canvas(s, s)
    m = np.ones((s, s), bool)
    m[0, 0] = m[0, -1] = m[-1, 0] = m[-1, -1] = False
    pap = ramp('#8f7146', '#c0a171', '#e0c89a', '#f3e5c3')
    out[m] = pap[2] if state == 'off' else pap[3]
    out[m & ~ndimage.binary_erosion(m)] = pap[0]
    col = hexc('#7a2a14') if state == 'on' else hexc('#4a3520')
    for i in range(4, 12):
        out[i, i] = col
        out[i, 15 - i] = col
        out[i, i + 1 if i < 11 else i] = col
        out[i, 14 - i] = col
    return out


def divider(w=150):
    """The dashed rule with a little sauropod glyph in the middle."""
    h = 9
    c = canvas(w, h)
    col = hexc('#9a7c55')
    for x in range(0, w):
        if (x // 3) % 2 == 0 and abs(x - w / 2) > 14:
            c[4, x] = col
    for x in (w // 2 - 18, w // 2 + 17):
        c[3:6, x] = col
    sauro = ['.........##..', '........#..#.', '........#....', '.......#.....', '..#####......', '.#######.....', '#########....', '.#.#..#.#....']
    g = ink_icon(sauro, col='#7d6340')
    over(c, g, w // 2 - 6, 1)
    return c


def paperclip():
    rows = ['..####..', '.#....#.', '#..##..#', '#.#..#.#', '#.#..#.#', '#.#..#.#', '#.#..#.#', '#.#..#.#', '#.#.#..#', '#.#....#', '#..####.', '.#......']
    pal = {'#': hexc('#8a6a2a')}
    c = from_rows(rows, pal)
    out = canvas(9, 13)
    over(out, c, 1, 0)
    for y in range(12):
        for x in range(9):
            if out[y, x, 3] > 0 and x > 0 and out[y, x - 1, 3] == 0:
                out[y, x] = hexc('#e6bd62')
    return out


def temper_badge(kind):
    """A round sticker on the photo's corner: a face for the animal's temper."""
    s = 13
    cols = {'hostile': ('#6a1912', '#c4432a', '#e2683e'), 'wary': ('#6a4516', '#c4923a', '#e6bd62'),
            'peaceful': ('#1f4a24', '#4f8a3a', '#86bc5e'), 'skittish': ('#163650', '#2f6c9c', '#62a2d0')}[kind]
    m = blob(s, s, 6.5, 6.5, 6, 6, seed=1, rough=0)
    out = shade(m, ramp(cols[0], cols[1], cols[1], cols[2], cols[2]), seed=2, highlight=False)
    face = {'hostile': ['#...#', '.#.#.', '.....', '.###.', '#...#'],
            'wary': ['#...#', '.....', '.....', '#####', '.....'],
            'peaceful': ['.#.#.', '.....', '#...#', '.###.', '.....'],
            'skittish': ['.#.#.', '.....', '.###.', '#...#', '.###.']}[kind]
    for y, r in enumerate(face):
        for x, ch in enumerate(r):
            if ch == '#':
                out[4 + y, 4 + x] = hexc(cols[0])
    return out


def tier_stamp(tier):
    s = 40
    c = canvas(s, s)
    yy, xx = np.mgrid[0:s, 0:s].astype(np.float32)
    d = np.sqrt((xx + 0.5 - s / 2) ** 2 + (yy + 0.5 - s / 2) ** 2)
    col = {'STAGE_1': hexc('#3f7a3a', 0.85), 'STAGE_2': hexc('#2f6c9c', 0.85), 'HYBRID': hexc('#9a2a1c', 0.85)}[tier]
    rng = np.random.RandomState(len(tier))
    ink = ((d < 19) & (d > 17)) | ((d < 15) & (d > 14))
    ink &= rng.rand(s, s) > 0.12
    c[ink] = col
    return c


def popup_sheet():
    """The big torn-paper sheet the popup pictures are drawn on (576 x 320, the rest transparent)."""
    img = canvas(W, H)
    rng = jitter(77)
    m = np.zeros((H, W), bool)
    x0, x1, y0, y1 = 70, 506, 22, 298
    m[y0:y1, x0:x1] = True
    # tear the edges
    for x in range(x0, x1):
        for y in range(y0, y0 + 6):
            if rng.random() < 0.25 + 0.6 * (1 - (y - y0) / 6) * (0.5 + 0.5 * math.sin(x / 5.0 + rng.random())):
                m[y, x] = False
        for y in range(y1 - 6, y1):
            if rng.random() < 0.25 + 0.6 * ((y - (y1 - 6)) / 6) * (0.5 + 0.5 * math.sin(x / 4.0)):
                m[y, x] = False
    for y in range(y0, y1):
        for x in range(x0, x0 + 6):
            if rng.random() < 0.6 * (1 - (x - x0) / 6) * (0.5 + 0.5 * math.cos(y / 4.0)):
                m[y, x] = False
        for x in range(x1 - 6, x1):
            if rng.random() < 0.6 * ((x - (x1 - 6)) / 6) * (0.5 + 0.5 * math.sin(y / 3.0)):
                m[y, x] = False
    m = ndimage.binary_opening(m)
    sh = ndimage.shift(m.astype(float), (3, 3), order=0) > 0.5
    img[sh & ~m] = hexc('#000000', 0.35)
    par = parchment(np.ones((H, W), bool), 88, warm=0.08)
    edge_d = ndimage.distance_transform_edt(m)
    out = par.copy()
    out[~m] = 0
    burn = m & (edge_d < 3)
    out[burn] = PARCH[1]
    out[m & (edge_d < 1.5)] = PARCH[0]
    over(img, out)
    # a strip of tape at the top
    tape = canvas(60, 14)
    tape[:] = hexc('#e8dcb0', 0.75)
    tape[:, 0:2] = hexc('#d8c890', 0.75)
    over(img, tape, 258, 14)
    return img


def build_sheet():
    sh = Sheet(1024, 512)
    for g, cols in GROUP_COLOURS.items():
        sh.add(f'ribbon_{g}', ribbon(196, 24, cols, seed=len(g)))
    for g, cols in GROUP_COLOURS.items():
        sh.add(f'banner_{g}', ribbon(120, 16, cols, seed=len(g) + 5))
    for g, cols in GROUP_COLOURS.items():
        sh.add(f'tab_{g}', tab_right(cols, 'off'), hover=True)
        sh.add(f'tab_{g}_on', tab_right(cols, 'on'))
    side = ('#4e120c', '#9a2a1c', '#d0553a')
    for st in ('off', 'on'):
        sh.add(f'lefttab_{st}', tab_left(side, st), hover=(st == 'off'))
    for g in ('stamps', 'search'):
        sh.add(f'bookmark_{g}', bookmark_ribbon(GROUP_COLOURS[g], 'off'), hover=True)
        sh.add(f'bookmark_{g}_on', bookmark_ribbon(GROUP_COLOURS[g], 'on'))
    for d in ('prev', 'next'):
        sh.add(f'arrow_{d}', arrow_button(d, 'off'), hover=True)
        sh.add(f'arrow_{d}_on', arrow_button(d, 'on'))
    sh.add('close', close_button('off'), hover=True)
    sh.add('close_on', close_button('on'))
    sh.add('polaroid', frame_card(122, 92, 3), hover=True)
    sh.add('era_card', frame_card(72, 62, 4), hover=False)
    sh.add('drops_card', frame_card(72, 44, 5, paper=ramp('#a8946c', '#cbb88e', '#ddcca6', '#ece0c2', '#f6eedc')))
    sh.add('thumb_frame', frame_card(58, 54, 6), hover=True)
    sh.add('variant_frame', frame_card(50, 38, 7), hover=True)
    sh.add('stamp_frame', frame_card(36, 28, 8))
    sh.add('mini_frame', frame_card(40, 34, 9), hover=True)
    sh.add('search_box', frame_card(150, 18, 10, paper=ramp('#8f7146', '#e0d0ac', '#f0e4c8', '#f8f0dc', '#fffaf0')))
    sh.add('note_card', frame_card(98, 26, 11), hover=True)
    sh.add('formula_slot', frame_card(20, 20, 12, paper=ramp('#7d6340', '#c8b48c', '#dccaa2', '#ece0c2', '#f6eedc')))
    sh.add('divider', divider(150))
    sh.add('paperclip', paperclip())
    for k in ('hostile', 'wary', 'peaceful', 'skittish'):
        sh.add(f'temper_{k}', temper_badge(k))
    stat_icons(sh)
    for k, rows in GLYPHS.items():
        sh.add(f'glyph_{k}', ink_icon(rows))
    icons = ability_icons()
    for k in ABILITY_ICON_NAMES:
        ic = icons[k]
        disc = canvas(20, 20)
        m = blob(20, 20, 10, 10, 9.5, 9.5, seed=len(k), rough=0.08)
        disc[m] = hexc('#d2b787', 0.9)
        disc[m & ~ndimage.binary_erosion(m)] = hexc('#a98a5b')
        over(disc, ic, 2, 2)
        sh.add(f'ability_{k}', disc)
    for k in ('triassic', 'jurassic', 'cretaceous', 'cenozoic', 'ice', 'paleozoic', 'sea_mesozoic', 'lab'):
        sh.add(f'era_{k}', era_scene(k))
    for t in ('STAGE_1', 'STAGE_2', 'HYBRID'):
        sh.add(f'tier_{t.lower()}', tier_stamp(t))
    cols = GROUP_COLOURS['stamps']
    for k in ('hatched', 'tamed'):
        sh.add(f'stamp_{k}', stamp(k, True, ('#5a2a08', '#b0581e', '#e6a050') if k == 'hatched' else ('#4e120c', '#9a2a1c', '#d0553a')))
        sh.add(f'stamp_{k}_blank', stamp(k, False, cols))
    sh.add('sex', ink_icon(['.##....##.', '#oo#..#oo#', '#oo#..#oo#', '.##....##.', '..#....#..', '.###..###.', '..#....#..', '..........'], col='#4a3520'))
    sh.add('plus', ink_icon(['..#..', '..#..', '#####', '..#..', '..#..']))
    sh.add('arrow_right', ink_icon(['..#....', '..##...', '######.', '#######', '######.', '..##...', '..#....']))
    sh.add('bullet', ink_icon(['.#...', '..#..', '#####', '..#..', '.#...'], col='#7d6340'))
    sh.add('magnifier', ink_icon(['..####....', '.#oooo#...', '#oowwoo#..', '#owwooo#..', '#oooooo#..', '.#oooo#...', '..#####...', '......###.', '.......###', '........##'], col='#f3e5c3', hl='#c0a171'))
    sh.add('trophy', ink_icon(['#.######.#', '##yyyyyy##', '#.yyyyyy.#', '.#yyyyyy#.', '..#yyyy#..', '...#yy#...', '....##....', '...####...', '..######..'], col='#f3e5c3'))
    return sh


ICON_OF_TAB = {   # the glyph on a bookmark ribbon (the tabs use item icons)
    'stamps': 'trophy', 'search': 'magnifier'}


def main():
    os.makedirs(os.path.join(OUT, 'deco'), exist_ok=True)
    to_image(book()).save(os.path.join(OUT, 'book.png'), optimize=True)
    for g in ['guide', 'small', 'hunters', 'hybrids', 'fliers', 'horned', 'duckbills', 'sauropods', 'sea', 'lab', 'stamps', 'search']:
        to_image(deco(g)).save(os.path.join(OUT, 'deco', f'{g}.png'), optimize=True)
    to_image(popup_sheet()).save(os.path.join(OUT, 'popup.png'), optimize=True)
    sh = build_sheet()
    to_image(sh.img).save(os.path.join(OUT, 'sprites.png'), optimize=True)
    os.makedirs(os.path.join(ASSETS, 'guidebook'), exist_ok=True)
    with open(os.path.join(ASSETS, 'guidebook', 'sprites.json'), 'w') as f:
        json.dump({'size': [sh.w, sh.h], 'sprites': sh.sprites}, f, indent=0, sort_keys=True)
        f.write('\n')
    print('guidebook art written:', len(sh.sprites), 'sprites')


if __name__ == '__main__':
    main()
