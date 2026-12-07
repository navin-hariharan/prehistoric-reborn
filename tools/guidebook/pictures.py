"""The guidebook's per-animal pictures, made from the mod's own renders in docs/images/<id>/ (tools/docs_images):

  textures/gui/guidebook/animals/<id>.png (256 x 256):
      photo   (0, 0, 112, 72)    the hero render as a field photograph: a painted backdrop for its world, warm tint, vignette
      thumb   (112, 0, 52, 38)   the same, small, for the index polaroids and the stamp page
      sketch  (0, 72, 216, 84)   a sepia pencil sketch of the side view beside a player, both to scale
      skins   (0, 158 + 34 r, 46, 32) at 50 px steps, 5 a row: each colour scheme
  textures/gui/guidebook/animals/<id>_popup.png (400 x 224): the big picture shown on torn paper

Positions are in SHEET below (gen.py copies them into layout.json).
"""
import json
import math
import os

import numpy as np
from PIL import Image, ImageFilter
from scipy import ndimage

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
DOCS = os.path.join(ROOT, 'docs/images')
OUT = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn/textures/gui/guidebook/animals')
SHEET = {'photo': [0, 0, 112, 72], 'thumb': [112, 0, 52, 38], 'sketch': [0, 72, 216, 84], 'skin0': [0, 158], 'skin': [46, 32],
         'skin_step': [50, 34], 'skins_per_row': 5, 'size': [256, 256], 'popup': [400, 224]}

SCENES = {   # backdrop colours: sky top, sky bottom, ground top, ground bottom
    'triassic': ('#d89a5c', '#f0cfa0', '#b07a44', '#8a5a30'),
    'jurassic': ('#7fb3bf', '#d4e8d4', '#5f8a3e', '#3f6028'),
    'cretaceous': ('#93aed0', '#e4dcc4', '#6f8c3e', '#4c6428'),
    'cenozoic': ('#90bcdc', '#e6eef0', '#a8a454', '#7a7834'),
    'ice': ('#a4bed4', '#eef4f8', '#e4ecf0', '#b8c8d0'),
    'paleozoic': ('#1f5a74', '#5a9ab0', '#3a6a74', '#24484e'),
    'sea_mesozoic': ('#2a6e94', '#7cc0d4', '#2f6878', '#1c4450'),
    'lab': ('#26453e', '#5a8a7a', '#3a4448', '#262c30'),
}
UNDERWATER = {'sea_mesozoic', 'paleozoic'}


def hx(s):
    s = s.lstrip('#')
    return np.array([int(s[i:i + 2], 16) for i in (0, 2, 4)], np.float32)


def load(path):
    return Image.open(path).convert('RGBA')


def crop_alpha(im):
    bb = im.getchannel('A').getbbox()
    return im.crop(bb) if bb else im


def backdrop(w, h, scene, group, seed, horizon=0.68):
    sky0, sky1, g0, g1 = (hx(c) for c in SCENES[scene])
    yy = np.linspace(0, 1, h)[:, None, None]
    rng = np.random.RandomState(seed)
    under = scene in UNDERWATER or (group == 'sea')
    img = np.zeros((h, w, 3), np.float32)
    if under:
        img[:] = sky0 * (1 - yy) + sky1 * yy * 0.6 + sky0 * yy * 0.4
        # light shafts
        xx = np.linspace(0, 1, w)[None, :, None]
        shafts = (np.sin(xx * 23 + yy * 4) > 0.85) * (1 - yy) * 28
        img += shafts
        floor = int(h * 0.86)
        img[floor:] = g0
        img[floor + 3:] = g1
    else:
        hz = int(h * horizon) if group != 'fliers' else int(h * 0.9)
        t = np.clip(yy / max(horizon, 0.01), 0, 1)
        img[:] = sky0 * (1 - t) + sky1 * t
        # far hills
        x = np.arange(w)
        hill = (hz - 6 - 5 * np.sin(x / 13.0 + seed) - 3 * np.sin(x / 5.0 + seed * 2)).astype(int)
        for i in range(w):
            img[hill[i]:hz, i] = sky1 * 0.55 + g0 * 0.45
        gy = np.linspace(0, 1, h - hz)[:, None, None]
        img[hz:] = g0 * (1 - gy) + g1 * gy
        noise = rng.rand(h - hz, w, 1) * 14 - 7
        img[hz:] += noise
    return np.clip(img, 0, 255)


def grade(img, warm=True, vignette=0.35, grain=6, seed=0):
    h, w = img.shape[:2]
    if warm:
        img = img * np.array([1.04, 1.0, 0.9]) + np.array([8, 4, -4])
    yy, xx = np.mgrid[0:h, 0:w].astype(np.float32)
    d = np.sqrt(((xx - w / 2) / (w / 2)) ** 2 + ((yy - h / 2) / (h / 2)) ** 2)
    img = img * (1 - vignette * np.clip(d - 0.55, 0, 1)[..., None])
    img += np.random.RandomState(seed).randn(h, w, 1) * grain
    return np.clip(img, 0, 255)


def fit(im, w, h, pad=2, scale_up=True):
    im = crop_alpha(im)
    s = min((w - 2 * pad) / im.width, (h - 2 * pad) / im.height)
    if not scale_up:
        s = min(s, 1.0)
    nw, nh = max(1, round(im.width * s)), max(1, round(im.height * s))
    return im.resize((nw, nh), Image.LANCZOS)


def sharpen_alpha(im):
    a = np.asarray(im).astype(np.float32)
    a[..., 3] = np.where(a[..., 3] > 110, 255, 0)
    return Image.fromarray(a.astype(np.uint8), 'RGBA')


def photo(src, w, h, scene, group, seed, ground_frac=0.88):
    bg = backdrop(w, h, scene, group, seed)
    animal = sharpen_alpha(fit(src, w, int(h * 0.92), pad=3))
    ox = (w - animal.width) // 2
    oy = int(h * ground_frac) - animal.height if group not in ('fliers', 'sea') else (h - animal.height) // 2
    oy = max(1, min(oy, h - animal.height - 1))
    out = Image.fromarray(bg.astype(np.uint8), 'RGB').convert('RGBA')
    if group not in ('fliers', 'sea'):
        # a soft shadow on the ground
        sh = Image.new('L', (w, h), 0)
        sa = np.zeros((h, w), np.float32)
        cy = oy + animal.height
        cx = ox + animal.width / 2
        yy, xx = np.mgrid[0:h, 0:w]
        sa = np.clip(1 - (((xx - cx) / (animal.width * 0.45)) ** 2 + ((yy - cy) / 3.0) ** 2), 0, 1) * 90
        dark = np.asarray(out).astype(np.float32)
        dark[..., :3] *= (1 - sa[..., None] / 255.0)
        out = Image.fromarray(dark.astype(np.uint8), 'RGBA')
    out.alpha_composite(animal, (ox, oy))
    arr = grade(np.asarray(out)[..., :3].astype(np.float32), seed=seed)
    res = np.dstack([arr, np.full((h, w), 255, np.float32)]).astype(np.uint8)
    return Image.fromarray(res, 'RGBA')


def sketch_of(src, ppb_src, ppb, height_px):
    """A sepia pencil sketch of an RGBA render, scaled from ppb_src to ppb pixels per block."""
    im = crop_alpha(src)
    s = ppb / ppb_src
    nw, nh = max(2, round(im.width * s)), max(2, round(im.height * s))
    big = im.resize((nw * 3, nh * 3), Image.LANCZOS)
    a = np.asarray(big).astype(np.float32)
    lum = (a[..., 0] * 0.3 + a[..., 1] * 0.55 + a[..., 2] * 0.15) / 255
    alpha = a[..., 3] / 255
    gx = ndimage.sobel(lum * alpha, 1)
    gy = ndimage.sobel(lum * alpha, 0)
    edge = np.hypot(gx, gy)
    edge = edge / (np.percentile(edge[alpha > 0.5], 92) + 1e-6) if (alpha > 0.5).any() else edge
    out_a = np.zeros_like(lum)
    # shading: darker body areas hatched
    yy, xx = np.mgrid[0:lum.shape[0], 0:lum.shape[1]]
    hatch = ((xx + yy) % 6 < 1.2) & (lum < 0.42)
    hatch2 = ((xx - yy) % 6 < 1.2) & (lum < 0.25)
    out_a = np.clip(edge * 0.9, 0, 1) * 0.9 + hatch * 0.55 + hatch2 * 0.45
    sil = alpha > 0.5
    outline = sil & ~ndimage.binary_erosion(sil, iterations=2)
    out_a = np.maximum(out_a, outline * 1.0)
    out_a = np.clip(out_a, 0, 1) * (alpha > 0.1)
    wash = sil * 0.22
    small_a = Image.fromarray((np.clip(out_a, 0, 1) * 255).astype(np.uint8), 'L').resize((nw, nh), Image.LANCZOS)
    small_w = Image.fromarray((wash * 255).astype(np.uint8), 'L').resize((nw, nh), Image.LANCZOS)
    la, lw = np.asarray(small_a).astype(np.float32) / 255, np.asarray(small_w).astype(np.float32) / 255
    ink = hx('#5a3e22')
    washc = hx('#b8955f')
    rgba = np.zeros((nh, nw, 4), np.float32)
    al = np.clip(np.maximum(la * 1.4, lw), 0, 1)
    mixc = (ink * np.clip(la * 1.4, 0, 1)[..., None] + washc * (lw * (1 - np.clip(la * 1.4, 0, 1)))[..., None]) / np.maximum(al, 1e-6)[..., None]
    rgba[..., :3] = mixc
    rgba[..., 3] = np.where(al > 0.18, np.clip(al * 1.2, 0, 1), 0) * 255
    return Image.fromarray(np.clip(rgba, 0, 255).astype(np.uint8), 'RGBA')


def player_sketch(ppb):
    """A blocky player figure (head, body, arms, legs), 1.8 blocks tall, in the same sepia ink."""
    h = max(7, round(1.8 * ppb))
    unit = h / 32.0
    w = max(4, round(16 * unit)) + 2
    a = np.zeros((h + 1, w, 4), np.float32)
    ink = np.array([90, 62, 34, 255], np.float32)
    wash = np.array([200, 168, 116, 150], np.float32)

    def box(x0, y0, x1, y1):
        X0, Y0, X1, Y1 = round(x0 * unit) + 1, round(y0 * unit), round(x1 * unit) + 1, round(y1 * unit)
        X1, Y1 = max(X1, X0 + 1), max(Y1, Y0 + 1)
        a[Y0:Y1, X0:X1] = np.where(a[Y0:Y1, X0:X1, 3:4] > 200, a[Y0:Y1, X0:X1], wash)
        if unit >= 0.35:
            a[Y0, X0:X1] = ink
            a[Y1 - 1, X0:X1] = ink
            a[Y0:Y1, X0] = ink
            a[Y0:Y1, X1 - 1] = ink
        else:
            a[Y0:Y1, X0:X1] = ink

    box(4, 0, 12, 8)      # head
    box(4, 8, 12, 20)     # body
    box(0, 8, 4, 20)      # arms
    box(12, 8, 16, 20)
    box(4, 20, 8, 32)     # legs
    box(8, 20, 12, 32)
    if unit >= 0.5:       # eyes
        y = round(4.5 * unit)
        a[y, round(6 * unit) + 1] = ink
        a[y, round(10 * unit) + 1] = ink
    return Image.fromarray(np.clip(a, 0, 255).astype(np.uint8), 'RGBA')


def sketch_panel(sid, size, w, h):
    side = load(os.path.join(DOCS, sid, 'side.png'))
    sw, sh_ = side.width - 32, side.height - 32
    r_len, r_ht = sw / max(size['length'], 0.05), sh_ / max(size['height'], 0.05)
    ppb_src = r_ht if sid == 'beelzebufo' else r_len       # (a flier's side pose differs from its rest pose: go by its length)
    a_w, a_h = sw / ppb_src, sh_ / ppb_src                 # the picture's size in blocks
    gap, pw, ph = 0.5, 0.9, 1.8
    ground = h - 6
    ppb = min((w - 10) / (a_w + gap + pw), (ground - 3) / max(a_h, ph))
    ppb = min(ppb, 60)
    an = sketch_of(side, ppb_src, ppb, h)
    pl = player_sketch(ppb)
    total = an.width + round(gap * ppb) + pl.width
    x0 = (w - total) // 2
    canvas = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    # ground line: a pencil stroke with a soft shadow wash
    g = np.zeros((h, w, 4), np.uint8)
    for x in range(max(0, x0 - 6), min(w, x0 + total + 6)):
        if (x * 7) % 11 != 0:
            g[ground, x] = (120, 92, 58, 180)
    canvas.alpha_composite(Image.fromarray(g, 'RGBA'))
    canvas.alpha_composite(an, (x0, max(0, ground - an.height + 1)))
    canvas.alpha_composite(pl, (x0 + an.width + round(gap * ppb), ground - pl.height + 1))
    return canvas


def popup_picture(src, w, h):
    animal = sharpen_alpha(fit(src, w, h - 14, pad=4))
    out = Image.new('RGBA', (w, h), (0, 0, 0, 0))
    ox, oy = (w - animal.width) // 2, h - 10 - animal.height
    sh = np.zeros((h, w, 4), np.uint8)
    yy, xx = np.mgrid[0:h, 0:w]
    cy, cx = oy + animal.height - 1, ox + animal.width / 2
    sa = np.clip(1 - (((xx - cx) / (animal.width * 0.42)) ** 2 + ((yy - cy) / 5.0) ** 2), 0, 1)
    sh[..., :3] = (90, 62, 34)
    sh[..., 3] = (sa * 110).astype(np.uint8)
    out.alpha_composite(Image.fromarray(sh, 'RGBA'))
    out.alpha_composite(animal, (ox, oy))
    # a little colour reduction keeps it crisp and the file small
    q = out.convert('RGBA').quantize(colors=200, method=Image.FASTOCTREE, dither=Image.NONE).convert('RGBA')
    qa = np.asarray(q).copy()
    qa[..., 3] = np.asarray(out)[..., 3]
    return Image.fromarray(qa, 'RGBA')


def make(sid, info):
    d = os.path.join(DOCS, sid)
    hero = load(os.path.join(d, 'hero.png'))
    seed = sum(map(ord, sid))
    sheet = Image.new('RGBA', tuple(SHEET['size']), (0, 0, 0, 0))
    x, y, w, h = SHEET['photo']
    sheet.alpha_composite(photo(hero, w, h, info['scene'], info['group'], seed), (x, y))
    x, y, w, h = SHEET['thumb']
    sheet.alpha_composite(photo(hero, w, h, info['scene'], info['group'], seed + 1), (x, y))
    x, y, w, h = SHEET['sketch']
    sheet.alpha_composite(sketch_panel(sid, info['size'], w, h), (x, y))
    sw, sh_ = SHEET['skin']
    for i, v in enumerate(info['variants']):
        vi = load(os.path.join(d, 'variants', v['id'] + '.png'))
        px = SHEET['skin0'][0] + (i % SHEET['skins_per_row']) * SHEET['skin_step'][0]
        py = SHEET['skin0'][1] + (i // SHEET['skins_per_row']) * SHEET['skin_step'][1]
        sheet.alpha_composite(photo(vi, sw, sh_, info['scene'], info['group'], seed + 2 + i), (px, py))
    os.makedirs(OUT, exist_ok=True)
    sheet.save(os.path.join(OUT, f'{sid}.png'), optimize=True)
    pw, ph = SHEET['popup']
    popup_picture(hero, pw, ph).save(os.path.join(OUT, f'{sid}_popup.png'), optimize=True)


def make_all(ids, animals):
    for i, sid in enumerate(ids):
        make(sid, animals[sid])
        if (i + 1) % 10 == 0:
            print(f'  pictures: {i + 1} / {len(ids)}')
    print(f'guidebook pictures: {len(ids)} animals')
