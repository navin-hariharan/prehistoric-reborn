"""Downscale an entity skin (or one of its overlay layers) by an integer factor without holes or colour bleed.

The skins are painted at PR_RES texels per model unit (4: a supersampled painting) and shipped at SHIP_RES (2): every
shipped texel is the average of the f x f painted texels it covers. Minecraft samples a face by its normalised UV,
so the model's declared texture size (512 wide) is unchanged and only the PNG gets smaller.

Rules (they keep alpha hard: no half-transparent fringe appears at an island border):
  * base skin (every painted texel opaque, the unused atlas space transparent): a shipped texel is opaque if ANY of
    its painted texels is (a face edge that ends inside a shipped texel still samples it: no pinholes), and its
    colour is the mean of its opaque painted texels only (the transparent gap never darkens an edge);
  * overlay layers (glow, flush, display, musth, wet, scars, camouflage): a shipped texel is on if at least half its
    painted texels are (or if it is an isolated speck that would otherwise vanish); its alpha is the mean alpha of
    those painted texels and its colour their alpha-weighted mean - so a glowing eye keeps its size and its strength
    instead of fading at the rim.
UV islands start on whole texture units (= whole shipped texels at 2 per unit), so a shipped texel never mixes two
different cubes; it can mix two faces of one cube where a face edge falls on a quarter unit, as Minecraft would.
"""
import os

import numpy as np
from PIL import Image

SHIP_RES = int(os.environ.get('PR_SHIP_RES', '2'))   # shipped texels per model unit
SHARPEN = float(os.environ.get('PR_SHIP_SHARPEN', '0.5'))   # unsharp amount after the averaging (0 = plain box)
OVERLAY_SUFFIXES = ('_glow', '_flush', '_display', '_musth', '_wet')
OVERLAY_NAMES = ('scars', 'camouflage')


def is_overlay(path):
    b = os.path.basename(path)
    b = b[:-4] if b.endswith('.png') else b
    return b.endswith(OVERLAY_SUFFIXES) or b in OVERLAY_NAMES


def downscale(im, f, overlay):
    """RGBA image (or array) -> RGBA PIL image f times smaller (width and height must divide by f)."""
    a = np.asarray(im.convert('RGBA') if isinstance(im, Image.Image) else im).astype(np.float64)
    H, W = a.shape[:2]
    assert H % f == 0 and W % f == 0, (W, H, f)
    blk = a.reshape(H // f, f, W // f, f, 4)
    al = blk[..., 3]
    nz = al > 0
    cnt = nz.sum((1, 3))
    wsum = al.sum((1, 3))
    rgb = (blk[..., :3] * al[..., None]).sum((1, 3)) / np.maximum(wsum, 1e-9)[..., None]
    if overlay:
        on = cnt * 2 >= f * f
        lone = (cnt > 0) & ~on
        if lone.any():                                   # a speck smaller than a shipped texel: keep it if alone
            p = np.pad(on, 1)
            near = np.zeros_like(on)
            for dy in (0, 1, 2):
                for dx in (0, 1, 2):
                    near |= p[dy:dy + on.shape[0], dx:dx + on.shape[1]]
            on = on | (lone & ~near)
        alpha = np.where(on, wsum / np.maximum(cnt, 1), 0)
    else:
        on = cnt > 0
        alpha = np.where(on, 255, 0)
    if SHARPEN > 0:      # give back the contrast the averaging takes from 1-texel lines (scale mortar, pupils, stripes)
        rgb = unsharp(rgb, on, SHARPEN)
    out = np.zeros((H // f, W // f, 4), np.uint8)
    out[..., :3] = np.where(on[..., None], np.clip(np.rint(rgb), 0, 255), 0).astype(np.uint8)
    out[..., 3] = np.clip(np.rint(alpha), 0, 255).astype(np.uint8)
    return Image.fromarray(out, 'RGBA')


def unsharp(rgb, on, k):
    """rgb + k * (rgb - mean of its opaque 3x3 neighbourhood): only opaque texels count, so the transparent atlas gaps
    never darken or brighten an island edge."""
    h, w = on.shape
    m = on.astype(np.float64)
    pr = np.pad(rgb * m[..., None], ((1, 1), (1, 1), (0, 0))); pm = np.pad(m, 1)
    acc = np.zeros_like(rgb); n = np.zeros_like(m)
    for dy in (0, 1, 2):
        for dx in (0, 1, 2):
            acc += pr[dy:dy + h, dx:dx + w]; n += pm[dy:dy + h, dx:dx + w]
    blur = acc / np.maximum(n, 1)[..., None]
    return np.where(on[..., None], rgb + k * (rgb - blur), rgb)


def ship(im, res, overlay):
    """A texture painted at `res` texels per unit -> the shipped one (SHIP_RES per unit), when res is a multiple of it;
    otherwise (the Distortus' 3 per unit) it is shipped as painted."""
    if res > SHIP_RES and res % SHIP_RES == 0:
        return downscale(im, res // SHIP_RES, overlay)
    return im
