"""The Dilophosaurus venom on the screen (textures/gui/venom_splat.png 512x288 and venom_drips.png 512x512): a glossy
black splat with flung droplets and ragged edges, and slimy runs hanging down from it (procedural; usage: python3
venom_overlay.py)."""
import os
import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures', 'gui')
os.makedirs(OUT, exist_ok=True)
rng = np.random.default_rng(65)


def noise(h, w, scale, octaves=4):
    out = np.zeros((h, w))
    amp = 1.0
    for o in range(octaves):
        gh, gw = max(2, int(h / scale * 2 ** o)), max(2, int(w / scale * 2 ** o))
        g = rng.random((gh, gw))
        out += amp * np.asarray(Image.fromarray((g * 255).astype(np.uint8)).resize((w, h), Image.BICUBIC), float) / 255
        amp *= 0.5
    return out / (2 - 2 ** (1 - octaves))


def shade(mask, field, blur=6.0):
    """Black venom with an oily green-grey sheen on the bulges and a few soft glints."""
    f = np.asarray(Image.fromarray(np.clip(field / max(field.max(), 1e-6) * 255, 0, 255).astype(np.uint8))
                   .filter(ImageFilter.GaussianBlur(blur)), float) / 255
    gy, gx = np.gradient(f)
    light = np.clip(-(gx * 0.6 + gy * 0.8) * 60, 0, 1) * mask
    rgb = np.zeros(mask.shape + (3,))
    rgb[..., 0] = 10 + 30 * light
    rgb[..., 1] = 12 + 38 * light
    rgb[..., 2] = 9 + 26 * light
    spec = np.clip((light - 0.8) * 5, 0, 1)
    rgb += spec[..., None] * np.array([70, 78, 66])
    return np.clip(rgb, 0, 255)


def splat():
    W, H = 512, 288
    yy, xx = np.mgrid[0:H, 0:W].astype(float)
    cx, cy = W * 0.47, H * 0.42
    ang = np.arctan2((yy - cy) / H, (xx - cx) / W)
    r = np.hypot((xx - cx) / W, (yy - cy) / H * 0.95)
    lobes = 0.30 + 0.07 * np.sin(ang * 5 + 1.3) + 0.04 * np.sin(ang * 9 + 0.4) + 0.025 * np.sin(ang * 17)
    n = noise(H, W, 60)
    body = (r + 0.06 * (n - 0.5)) < lobes
    field = np.clip(lobes - r, 0, None) + 0.05 * noise(H, W, 30)
    # tendrils flung out from the centre
    for k in range(14):
        a = rng.uniform(-np.pi, np.pi); L = rng.uniform(0.32, 0.55); wdt = rng.uniform(0.012, 0.03)
        t = np.linspace(0.2, L, 60)
        for i, tt in enumerate(t):
            px, py = cx + np.cos(a) * tt * W, cy + np.sin(a) * tt * H * 1.05
            rad = wdt * (1 - i / len(t)) * W + 1.5
            d = np.hypot(xx - px, yy - py)
            body |= d < rad
            field = np.maximum(field, np.clip((rad - d) / W, 0, None) * 0.8)
    # flung droplets
    for k in range(70):
        a = rng.uniform(-np.pi, np.pi); dist = rng.uniform(0.3, 0.75)
        px, py = cx + np.cos(a) * dist * W * 0.62, cy + np.sin(a) * dist * H * 0.7
        rad = rng.uniform(1.5, 7.5) * (1.2 - dist)
        d = np.hypot(xx - px, (yy - py) * 0.9)
        body |= d < rad
        field = np.maximum(field, np.clip((rad - d) / W, 0, None))
    a = Image.fromarray((body * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.2))
    alpha = np.asarray(a, float) / 255
    # thinner (more see-through) towards the ragged edge, almost opaque in the middle
    core = np.clip((lobes - r) / 0.12, 0, 1)
    alpha = alpha * (0.86 + 0.13 * core)
    rgb = shade(body, field, 7.0)
    img = np.dstack([rgb, alpha * 255]).astype(np.uint8)
    Image.fromarray(img, 'RGBA').save(os.path.join(OUT, 'venom_splat.png'))


def drips():
    W, H = 512, 512
    yy, xx = np.mgrid[0:H, 0:W].astype(float)
    body = np.zeros((H, W), bool)
    field = np.zeros((H, W))
    for k in range(16):
        x0 = rng.uniform(0.18, 0.8) * W; top = rng.uniform(0.18, 0.32) * H; L = rng.uniform(0.25, 0.62) * H
        wdt = rng.uniform(3.0, 9.0); wob = rng.uniform(0, 6.3)
        y = np.arange(int(top), int(min(H - 12, top + L)))
        for yi in y:
            t = (yi - top) / L
            px = x0 + 4 * np.sin(t * 7 + wob)
            rad = wdt * (1 - 0.55 * t)
            band = (np.abs(xx[yi] - px) < rad)
            body[yi, band] = True
            field[yi, band] = np.maximum(field[yi, band], (rad - np.abs(xx[yi, band] - px)) / 20)
        by, bx = top + L, x0 + 4 * np.sin(7 + wob)                     # the bead at the end of the run
        rb = wdt * 1.1
        d = np.hypot(xx - bx, (yy - by) * 0.8)
        body |= d < rb
        field = np.maximum(field, np.clip((rb - d) / 20, 0, None))
    a = Image.fromarray((body * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(0.9))
    alpha = np.asarray(a, float) / 255 * 0.9
    rgb = shade(body, field, 2.5)
    Image.fromarray(np.dstack([rgb, alpha * 255]).astype(np.uint8), 'RGBA').save(os.path.join(OUT, 'venom_drips.png'))


splat()
drips()
print('venom_splat.png, venom_drips.png written')
