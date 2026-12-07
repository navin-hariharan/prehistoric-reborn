"""A small procedural pixel-painting kit for the guidebook art (tools/guidebook/art.py).

Everything is painted at its final size (one texel = one GUI pixel of the 576 x 320 book), from fixed colour ramps,
with seeded noise, so the output is deterministic and entirely this mod's own. The look aimed at is the chunky
"pixel painting" of a hand-drawn field book: shapes shaded in 3-5 tones from a light at the top left, a darker
outline, a few highlight pixels, ordered dithering between tones.

Arrays are float32 RGBA in 0..1, shape (h, w, 4), straight (not premultiplied) alpha.
"""
import math
import random

import numpy as np
from PIL import Image
from scipy import ndimage

BAYER4 = np.array([[0, 8, 2, 10], [12, 4, 14, 6], [3, 11, 1, 9], [15, 7, 13, 5]], np.float32) / 16.0 - 0.47


def hexc(s, a=1.0):
    s = s.lstrip('#')
    return np.array([int(s[0:2], 16) / 255, int(s[2:4], 16) / 255, int(s[4:6], 16) / 255, a], np.float32)


def ramp(*hexes):
    return [hexc(h) for h in hexes]


def canvas(w, h, fill=None):
    a = np.zeros((h, w, 4), np.float32)
    if fill is not None:
        a[:] = fill
    return a


def over(dst, src, x=0, y=0, opacity=1.0):
    """Alpha-composite src onto dst at (x, y), clipped."""
    h, w = src.shape[:2]
    H, W = dst.shape[:2]
    x0, y0, x1, y1 = max(x, 0), max(y, 0), min(x + w, W), min(y + h, H)
    if x1 <= x0 or y1 <= y0:
        return dst
    s = src[y0 - y:y1 - y, x0 - x:x1 - x]
    d = dst[y0:y1, x0:x1]
    sa = s[..., 3:4] * opacity
    da = d[..., 3:4]
    oa = sa + da * (1 - sa)
    rgb = np.where(oa > 0, (s[..., :3] * sa + d[..., :3] * da * (1 - sa)) / np.maximum(oa, 1e-6), 0)
    d[..., :3] = rgb
    d[..., 3:4] = oa
    return dst


def to_image(a):
    return Image.fromarray((np.clip(a, 0, 1) * 255 + 0.5).astype(np.uint8), 'RGBA')


def from_image(im):
    return np.asarray(im.convert('RGBA'), np.float32) / 255.0


# ------------------------------------------------------------------------------------------------ noise

def value_noise(w, h, cell, seed, octaves=3, persistence=0.5):
    """Smooth fractal noise in 0..1 (bicubic-upsampled random grids)."""
    rng = np.random.RandomState(seed)
    out = np.zeros((h, w), np.float32)
    amp, tot = 1.0, 0.0
    for o in range(octaves):
        c = max(1.0, cell / (2 ** o))
        gh, gw = int(h / c) + 3, int(w / c) + 3
        g = rng.rand(gh, gw).astype(np.float32)
        z = ndimage.zoom(g, (c, c), order=3)[:h, :w]
        if z.shape != (h, w):
            z = np.pad(z, ((0, h - z.shape[0]), (0, w - z.shape[1])), mode='edge')
        out += z * amp
        tot += amp
        amp *= persistence
    out /= tot
    lo, hi = np.percentile(out, 1), np.percentile(out, 99)
    return np.clip((out - lo) / max(hi - lo, 1e-6), 0, 1)


def dither_levels(v, n, x0=0, y0=0):
    """Quantise v (0..1, any 2D shape) into n levels with 4x4 ordered dithering -> int array 0..n-1."""
    h, w = v.shape
    yy, xx = np.mgrid[0:h, 0:w]
    t = BAYER4[(yy + y0) % 4, (xx + x0) % 4]
    q = np.floor(v * (n - 1) + 0.5 + t * 0.9)
    return np.clip(q, 0, n - 1).astype(int)


def paint_levels(dst, mask, levels, rmp):
    """Fill dst where mask with rmp[levels]."""
    cols = np.stack(rmp)
    dst[mask] = cols[np.clip(levels[mask], 0, len(rmp) - 1)]
    return dst


# ------------------------------------------------------------------------------------------------ shapes

def blob(w, h, cx, cy, rx, ry, seed=0, rough=0.25, freq=3, angle=0.0):
    """A noisy ellipse mask."""
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    dx, dy = xx + 0.5 - cx, yy + 0.5 - cy
    ca, sa = math.cos(angle), math.sin(angle)
    u, v = dx * ca + dy * sa, -dx * sa + dy * ca
    r = np.sqrt((u / max(rx, 0.5)) ** 2 + (v / max(ry, 0.5)) ** 2)
    th = np.arctan2(v, u)
    rng = random.Random(seed)
    wob = np.zeros_like(r)
    for k in range(1, 4):
        wob += math.cos(0) * rng.uniform(-1, 1) * np.cos(th * (freq * k) + rng.uniform(0, 6.28)) / k
    return r < 1.0 + rough * wob * 0.5


def shade(mask, rmp, light=(-0.6, -0.8), outline=True, highlight=True, seed=0, soft=1.0, base=None):
    """Shade a mask as a rounded lump lit from the top left: returns an RGBA layer.
    rmp is dark->light; index 0 is the outline colour if outline."""
    h, w = mask.shape
    out = canvas(w, h)
    if not mask.any():
        return out
    dist = ndimage.distance_transform_edt(mask).astype(np.float32)
    height = np.sqrt(np.clip(dist / max(dist.max(), 1), 0, 1))
    gy, gx = np.gradient(ndimage.gaussian_filter(height, soft))
    lx, ly = light
    lit = -(gx * lx + gy * ly)
    lit = lit / (np.abs(lit[mask]).max() + 1e-6)
    v = np.clip(0.55 + 0.5 * lit + 0.15 * (height - 0.5), 0, 1)
    if base is not None:
        v = np.clip(v * 0.6 + base * 0.4, 0, 1)
    lo = 1 if outline else 0
    n = len(rmp) - lo
    lv = dither_levels(v, n) + lo
    paint_levels(out, mask, lv, rmp)
    if outline:
        edge = mask & ~ndimage.binary_erosion(mask)
        out[edge] = rmp[0]
    if highlight and len(rmp) > 2:
        rng = np.random.RandomState(seed)
        cand = mask & (v > 0.85) & ndimage.binary_erosion(mask, iterations=2)
        pick = cand & (rng.rand(h, w) < 0.18)
        out[pick] = rmp[-1]
    return out


def outline_mask(mask):
    return ndimage.binary_dilation(mask) & ~mask


def line_pts(x0, y0, x1, y1):
    n = int(max(abs(x1 - x0), abs(y1 - y0))) + 1
    return [(round(x0 + (x1 - x0) * t / max(n - 1, 1)), round(y0 + (y1 - y0) * t / max(n - 1, 1))) for t in range(n)]


def stroke(dst, pts, col, width=1):
    h, w = dst.shape[:2]
    for x, y in pts:
        for oy in range(-(width // 2), width - width // 2):
            for ox in range(-(width // 2), width - width // 2):
                if 0 <= x + ox < w and 0 <= y + oy < h:
                    dst[y + oy, x + ox] = col


def bezier(p0, p1, p2, n=40):
    out = []
    for i in range(n + 1):
        t = i / n
        x = (1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * p1[0] + t * t * p2[0]
        y = (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * p1[1] + t * t * p2[1]
        out.append((x, y))
    return out


def polyline(pts):
    out = []
    for (a, b), (c, d) in zip(pts, pts[1:]):
        for p in line_pts(a, b, c, d):
            if not out or out[-1] != p:
                out.append(p)
    return out


def mask_from_points(w, h, pts, r):
    m = np.zeros((h, w), bool)
    for x, y in pts:
        x0, x1, y0, y1 = int(x - r - 1), int(x + r + 2), int(y - r - 1), int(y + r + 2)
        for yy in range(max(y0, 0), min(y1, h)):
            for xx in range(max(x0, 0), min(x1, w)):
                if (xx + 0.5 - x) ** 2 + (yy + 0.5 - y) ** 2 <= r * r:
                    m[yy, xx] = True
    return m


def poly_mask(w, h, pts):
    from PIL import ImageDraw
    im = Image.new('L', (w, h), 0)
    ImageDraw.Draw(im).polygon([(float(x), float(y)) for x, y in pts], fill=255)
    return np.asarray(im) > 127


def outlined(layer, col, thick=1):
    """Adds an outline of colour col round the opaque pixels of layer (under it)."""
    m = layer[..., 3] > 0.5
    o = ndimage.binary_dilation(m, iterations=thick) & ~m
    out = layer.copy()
    out[o] = col
    return out


def white_outline(layer):
    """The hover outline of a sprite: white pixels just outside its opaque pixels (the sprite itself transparent)."""
    m = layer[..., 3] > 0.5
    o = ndimage.binary_dilation(m, structure=np.ones((3, 3), bool)) & ~m
    out = canvas(layer.shape[1], layer.shape[0])
    out[o] = (1, 1, 1, 1)
    return out
