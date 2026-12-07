"""Painting helpers for the marketplace gallery (make.py): skies, voxel landscapes, light, fog, the creatures' lighting
and text. Everything is numpy + Pillow; the creatures come from the real models (tools/docs_images/render.py --shot)."""
import math
import os

import numpy as np
from PIL import Image, ImageDraw, ImageFilter, ImageFont

W, H = 1920, 1080
FONTS = '/usr/share/fonts/truetype/google-fonts/ofl'
_FONT_FILES = {'head': [f'{FONTS}/anton/Anton-Regular.ttf'], 'black': [f'{FONTS}/archivoblack/ArchivoBlack-Regular.ttf'],
               'bold': [f'{FONTS}/firasans/FiraSans-Bold.ttf'], 'medium': [f'{FONTS}/firasans/FiraSans-Medium.ttf'],
               'regular': [f'{FONTS}/firasans/FiraSans-Regular.ttf']}


def font(kind, size):
    for f in _FONT_FILES[kind]:
        if os.path.exists(f):
            return ImageFont.truetype(f, size)
    return ImageFont.load_default(size)


def rgb(c):
    return np.array(c, np.float32) / 255.0


def lerp(a, b, t):
    return a + (b - a) * t


def smooth(t):
    t = np.clip(t, 0, 1)
    return t * t * (3 - 2 * t)


# ------------------------------------------------------------------ noise
def noise1d(n, octaves=5, seed=0, base=6):
    r = np.random.default_rng(seed)
    out = np.zeros(n, np.float32)
    amp, tot = 1.0, 0.0
    for o in range(octaves):
        k = base * 2 ** o
        pts = r.random(k + 2)
        x = np.linspace(0, k, n)
        i = np.floor(x).astype(int)
        f = smooth(x - i)
        out += amp * lerp(pts[i], pts[i + 1], f)
        tot += amp
        amp *= 0.5
    return out / tot


def noise2d(h, w, scale=200, octaves=5, seed=0):
    r = np.random.default_rng(seed)
    out = np.zeros((h, w), np.float32)
    amp, tot = 1.0, 0.0
    for o in range(octaves):
        s = max(2, int(scale / 2 ** o))
        gh, gw = h // s + 2, w // s + 2
        g = Image.fromarray((r.random((gh, gw)) * 255).astype(np.uint8))
        g = g.resize((gw * s, gh * s), Image.BICUBIC).crop((0, 0, w, h))
        out += amp * np.asarray(g, np.float32) / 255
        tot += amp
        amp *= 0.5
    return out / tot


# ------------------------------------------------------------------ the canvas
class Canvas:
    def __init__(self, w=W, h=H):
        self.w, self.h = w, h
        self.a = np.zeros((h, w, 3), np.float32)

    def sky(self, top, mid, horizon, horizon_y=0.62):
        y = np.linspace(0, 1, self.h)[:, None]
        top, mid, horizon = rgb(top), rgb(mid), rgb(horizon)
        k = np.clip(y / horizon_y, 0, 1)
        c = np.where(k < 0.5, lerp(top, mid, smooth(k / 0.5)), lerp(mid, horizon, smooth((k - 0.5) / 0.5)))
        self.a[:] = c[:, None, :]
        return self

    def glow(self, cx, cy, radius, color, strength=1.0, power=2.0):
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        d = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2) / radius
        g = np.clip(1 - d, 0, 1) ** power * strength
        self.a += g[..., None] * rgb(color)
        return self

    def sun(self, cx, cy, r, color=(255, 236, 190)):
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        d = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
        disc = smooth((r - d) / 3.0)
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), disc[..., None])
        return self

    def clouds(self, y0, y1, color, alpha=0.5, seed=1, scale=260, cover=0.5):
        n = noise2d(self.h, self.w, scale, 6, seed)
        y = np.linspace(0, 1, self.h)[:, None]
        band = smooth((y * self.h - y0) / 60) * smooth((y1 - y * self.h) / 120)
        m = smooth((n - cover) / 0.18) * band * alpha
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), m[..., None])
        return self

    def ridge(self, base_y, amp, color, seed, block=0, octaves=5, freq=4, haze=None, haze_amt=0.0, top_color=None):
        """A landscape layer: everything below a noisy skyline; block > 0 makes it voxel-stepped (Minecraft)."""
        h = noise1d(self.w, octaves, seed, freq)
        top = base_y - h * amp
        if block:
            xs = np.arange(self.w)
            q = (xs // block) * block
            top = top[np.clip(q, 0, self.w - 1)]
            top = np.round(top / block) * block
        y = np.arange(self.h)[:, None]
        mask = (y >= top[None, :]).astype(np.float32)
        col = rgb(color)
        if top_color is not None:
            depth = np.clip((y - top[None, :]) / 40.0, 0, 1)
            colmap = lerp(rgb(top_color), col, depth[..., None])
        else:
            colmap = np.broadcast_to(col, (self.h, self.w, 3))
        if haze is not None:
            colmap = lerp(colmap, np.broadcast_to(rgb(haze), colmap.shape), haze_amt)
        self.a = lerp(self.a, colmap, mask[..., None])
        return top

    def trees(self, ground, color, seed, block=10, count=40, hmin=60, hmax=180, crown=(3, 7), trunk=None, haze=None, haze_amt=0.0,
              xs=None):
        """Blocky jungle trees: a trunk and a crown of leaf blocks (a lumpy blob snapped to the block grid), standing on
        a ground skyline."""
        r = np.random.default_rng(seed)
        im = Image.new('L', (self.w, self.h), 0)
        d = ImageDraw.Draw(im)
        for n in range(count):
            x = int(xs[n]) if xs is not None else int(r.integers(0, self.w))
            x = (x // block) * block
            gy = int(ground[min(self.w - 1, max(0, x))])
            hgt = int(r.integers(hmin, hmax)) // block * block
            d.rectangle([x, gy - hgt, x + block - 1, gy + block], fill=255)
            rad = int(r.integers(*crown))
            cy = gy - hgt
            for bx in range(-rad - 1, rad + 2):
                for by in range(-rad, rad // 2 + 2):
                    rr = (bx / (rad + 0.5)) ** 2 + (by / (rad * 0.62 + 0.5)) ** 2
                    if rr < 1.0 - r.random() * 0.35:
                        px, py = x + bx * block, cy + by * block
                        d.rectangle([px, py, px + block - 1, py + block - 1], fill=255)
        m = np.asarray(im, np.float32) / 255
        col = np.broadcast_to(rgb(color), self.a.shape)
        if haze is not None:
            col = lerp(col, np.broadcast_to(rgb(haze), col.shape), haze_amt)
        self.a = lerp(self.a, col, m[..., None])
        return self

    def fog(self, y, height, color, alpha):
        yy = np.arange(self.h)[:, None]
        m = np.exp(-((yy - y) / height) ** 2) * alpha
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), np.broadcast_to(m, (self.h, self.w))[..., None])
        return self

    def rays(self, cx, cy, color, strength=0.35, count=18, seed=3):
        """God rays fanning out from the sun."""
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        ang = np.arctan2(yy - cy, xx - cx)
        r = np.random.default_rng(seed)
        f = np.zeros_like(ang)
        for _ in range(count):
            a0 = r.uniform(-math.pi, math.pi)
            wdt = r.uniform(0.01, 0.05)
            f += np.exp(-((np.angle(np.exp(1j * (ang - a0)))) / wdt) ** 2) * r.uniform(0.4, 1.0)
        d = np.sqrt((xx - cx) ** 2 + (yy - cy) ** 2)
        f *= np.exp(-d / 900.0) * strength
        self.a += f[..., None] * rgb(color)
        return self

    def paste(self, img, x, y, opacity=1.0):
        """Alpha-composites an RGBA image (PIL) at (x, y)."""
        arr = np.asarray(img.convert('RGBA'), np.float32) / 255
        h, w = arr.shape[:2]
        x0, y0 = max(0, x), max(0, y)
        x1, y1 = min(self.w, x + w), min(self.h, y + h)
        if x1 <= x0 or y1 <= y0:
            return self
        sub = arr[y0 - y:y1 - y, x0 - x:x1 - x]
        al = sub[..., 3:4] * opacity
        self.a[y0:y1, x0:x1] = lerp(self.a[y0:y1, x0:x1], sub[..., :3], al)
        return self

    def vignette(self, strength=0.55, color=(0, 0, 0)):
        yy, xx = np.mgrid[0:self.h, 0:self.w]
        d = np.sqrt(((xx - self.w / 2) / (self.w / 2)) ** 2 + ((yy - self.h / 2) / (self.h / 2)) ** 2) / math.sqrt(2)
        m = smooth((d - 0.45) / 0.6) * strength
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), m[..., None])
        return self

    def gradient(self, y0, y1, color, a0, a1):
        yy = np.arange(self.h)[:, None]
        t = np.clip((yy - y0) / max(1, y1 - y0), 0, 1)
        m = lerp(a0, a1, t) * ((yy >= min(y0, y1)) | True)
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), np.broadcast_to(m, (self.h, self.w))[..., None])
        return self

    def hgradient(self, x0, x1, color, a0, a1):
        xx = np.arange(self.w)[None, :]
        t = np.clip((xx - x0) / max(1, x1 - x0), 0, 1)
        m = lerp(a0, a1, t)
        self.a = lerp(self.a, np.broadcast_to(rgb(color), self.a.shape), np.broadcast_to(m, (self.h, self.w))[..., None])
        return self

    def grade(self, lift=(0, 0, 0), gain=(1, 1, 1), sat=1.0, contrast=1.0):
        a = self.a * np.array(gain, np.float32) + rgb(lift)
        g = a.mean(-1, keepdims=True)
        a = lerp(g, a, sat)
        a = (a - 0.5) * contrast + 0.5
        self.a = a
        return self

    def grain(self, amt=0.025, seed=7):
        self.a += (np.random.default_rng(seed).random((self.h, self.w, 1)) - 0.5) * amt
        return self

    def image(self):
        return Image.fromarray((np.clip(self.a, 0, 1) * 255 + 0.5).astype(np.uint8), 'RGB')


# ------------------------------------------------------------------ the creatures
def load(path, height=None, width=None, flip=False):
    im = Image.open(path).convert('RGBA')
    if flip:
        im = im.transpose(Image.FLIP_LEFT_RIGHT)
    if height:
        im = im.resize((max(1, round(im.width * height / im.height)), height), Image.LANCZOS)
    elif width:
        im = im.resize((width, max(1, round(im.height * width / im.width))), Image.LANCZOS)
    return im


def light(im, key=(255, 214, 160), key_gain=1.0, ambient=(60, 70, 90), rim=(255, 190, 120), rim_side=1, rim_px=6,
          rim_amt=0.9, haze=None, haze_amt=0.0, shade_bottom=0.35, contrast=1.08, sat=1.05):
    """Lights a flat model render for its scene: a warm key multiplied in, cool ambient in the shadows, a bright rim on
    the edge facing the light (rim_side +1: the light from the right, -1 from the left, 0 from above), darker
    toward the feet, and optional haze (distance)."""
    a = np.asarray(im, np.float32) / 255
    rgbv, al = a[..., :3], a[..., 3]
    lum = rgbv.mean(-1, keepdims=True)
    col = rgbv * rgb(key) * key_gain * 1.25 + rgb(ambient) * 0.25 * (1 - lum)
    h, w = al.shape
    yy = np.linspace(0, 1, h)[:, None, None]
    col *= 1 - shade_bottom * smooth((yy - 0.45) / 0.55)
    # rim: alpha shifted away from the light, what's left uncovered is the lit edge
    m = Image.fromarray((al * 255).astype(np.uint8))
    dx, dy = -rim_side * rim_px, rim_px if rim_side == 0 else int(rim_px * 0.5)
    shifted = np.asarray(m.transform(m.size, Image.AFFINE, (1, 0, -dx, 0, 1, -dy)), np.float32) / 255
    edge = np.clip(al - shifted, 0, 1)
    edge = np.asarray(Image.fromarray((edge * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.2)), np.float32) / 255
    col = col + edge[..., None] * rgb(rim) * rim_amt
    g = col.mean(-1, keepdims=True)
    col = lerp(g, col, sat)
    col = (col - 0.5) * contrast + 0.5
    if haze is not None:
        col = lerp(col, np.broadcast_to(rgb(haze), col.shape), haze_amt)
    out = np.dstack([np.clip(col, 0, 1), al])
    return Image.fromarray((out * 255 + 0.5).astype(np.uint8), 'RGBA')


def shadow(canvas, cx, cy, rx, ry, alpha=0.55, blur=18):
    im = Image.new('L', (canvas.w, canvas.h), 0)
    ImageDraw.Draw(im).ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=int(255 * alpha))
    m = np.asarray(im.filter(ImageFilter.GaussianBlur(blur)), np.float32)[..., None] / 255
    canvas.a = canvas.a * (1 - m * 0.85)


def silhouette(im, color, alpha=1.0):
    a = np.asarray(im, np.float32)
    out = np.zeros_like(a)
    out[..., :3] = color
    out[..., 3] = a[..., 3] * alpha
    return Image.fromarray(out.astype(np.uint8), 'RGBA')


def outer_glow(im, color, radius=18, alpha=0.6):
    a = im.split()[3].filter(ImageFilter.GaussianBlur(radius))
    g = Image.new('RGBA', im.size, color + (0,))
    g.putalpha(a.point(lambda v: int(v * alpha)))
    return g


# ------------------------------------------------------------------ text
def text(img, xy, s, kind='head', size=96, fill=(255, 255, 255), anchor='la', shadow=True, spacing=0, stroke=0,
         stroke_fill=(0, 0, 0), glow=None):
    d = ImageDraw.Draw(img)
    f = font(kind, size)
    if spacing:
        # letter-spaced
        x, y = xy
        widths = [d.textlength(ch, font=f) + spacing for ch in s]
        total = sum(widths) - spacing
        if anchor[0] == 'm':
            x -= total / 2
        elif anchor[0] == 'r':
            x -= total
        for ch, wd in zip(s, widths):
            text(img, (x, y), ch, kind, size, fill, 'l' + anchor[1], shadow, 0, stroke, stroke_fill, glow)
            x += wd
        return
    if glow:
        lay = Image.new('RGBA', img.size, (0, 0, 0, 0))
        ImageDraw.Draw(lay).text(xy, s, font=f, fill=glow + (255,), anchor=anchor)
        img.alpha_composite(lay.filter(ImageFilter.GaussianBlur(size * 0.18))) if img.mode == 'RGBA' else img.paste(
            lay.filter(ImageFilter.GaussianBlur(size * 0.18)), (0, 0), lay.filter(ImageFilter.GaussianBlur(size * 0.18)))
    if shadow:
        lay = Image.new('RGBA', img.size, (0, 0, 0, 0))
        ImageDraw.Draw(lay).text((xy[0] + size * 0.03, xy[1] + size * 0.05), s, font=f, fill=(0, 0, 0, 170), anchor=anchor)
        lay = lay.filter(ImageFilter.GaussianBlur(size * 0.05))
        img.paste(lay, (0, 0), lay)
    d.text(xy, s, font=f, fill=fill, anchor=anchor, stroke_width=stroke, stroke_fill=stroke_fill)


def text_width(s, kind, size):
    return ImageDraw.Draw(Image.new('RGB', (1, 1))).textlength(s, font=font(kind, size))


def pill(img, box, fill=(20, 16, 12, 170), outline=(232, 170, 70, 255), width=3, radius=18):
    lay = Image.new('RGBA', img.size, (0, 0, 0, 0))
    ImageDraw.Draw(lay).rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)
    img.paste(lay, (0, 0), lay)
