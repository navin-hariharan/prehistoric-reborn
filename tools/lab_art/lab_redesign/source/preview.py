"""Design previews: renders a machine with its slots' real items (the mod's item textures) and its status display
(as the renderer draws it), from several angles and loop phases.

    python3 preview.py extractor [--phases 0,0.25,0.5] [--views front,34,side,top,back] [--state working] [--out DIR]
"""
import argparse
import math
import os
import sys

import numpy as np
from PIL import Image
from scipy.ndimage import gaussian_filter

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import machines  # noqa: E402
import items as I  # noqa: E402
from dsl import Model, Box  # noqa: E402
from paint import build_atlas  # noqa: E402
from render import Camera, render  # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..', '..'))
TEX = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn/textures')
VIEWS = {'front': (0, 8), '34': (-38, 24), '34r': (38, 24), 'side': (-90, 6), 'top': (-20, 72), 'back': (180, 18), 'low': (-25, 2)}


def vanilla_egg():
    """a stand-in for minecraft:egg (not in this repository): a cream egg on 16 x 16"""
    im = np.zeros((16, 16, 4), np.uint8)
    yy, xx = np.mgrid[0:16, 0:16]
    m = ((xx - 7.5) / 5.2) ** 2 + ((yy - 8.6) / (6.6 + (yy < 8) * 0.0)) ** 2 * (1.0 + 0.25 * (yy < 8)) < 1
    im[m] = (232, 218, 180, 255)
    im[m & (xx < 6) & (yy < 9)] = (250, 242, 220, 255)
    im[m & (xx > 10)] = (196, 180, 140, 255)
    return im


_cache = {}


def item_image(name):
    if name in _cache:
        return _cache[name]
    if name == 'egg':
        img = vanilla_egg()
    elif name.endswith('_egg'):
        img = np.array(Image.open(os.path.join(TEX, 'block', name + '.png')).convert('RGBA'))
    else:
        img = np.array(Image.open(os.path.join(TEX, 'item', name + '.png')).convert('RGBA'))
    _cache[name] = img
    return img


class IBox:
    """an item stand-in box for the renderer (Minecraft axes, its own frame)"""
    __slots__ = ('lo', 'size', 'mat', 'opts', 'uv', 'infl', 'name')

    def __init__(self, lo, size, mat, opts, name='item'):
        self.lo, self.size, self.mat, self.opts, self.uv, self.infl, self.name = lo, size, mat, opts, (0, 0), 0.0, name


def item_boxes(model, tr, slots):
    out = []
    for part in model.parts():
        M, T, S, vis = tr[id(part)]
        if not vis:
            continue
        for a in part.anchors:
            name = next((slots[s] for s in a.slots if s in slots), None)
            if name is None:
                continue
            block = name.endswith('_egg')
            R, t = I.anchor_frame(a, block)
            lo, size = I.item_box(a, block)
            box = IBox(lo, size, 'eggblock' if block else 'sprite', {'img': item_image(name)})
            out.append((box, M @ R, T + M @ (t * S), np.ones(3)))
    return out


def display_boxes(model, tr, state):
    """the status display as the renderer draws it (glowing rectangles 0.05 px in front of the screen)"""
    out = []
    C = I.COLORS
    for part in model.parts():
        M, T, S, vis = tr[id(part)]
        if not vis:
            continue
        for sc in part.screens:
            L = I.display_rects(sc.w, sc.h, sc.lanes)
            rects = []
            prog = state.get('progress', [0.6, 0.25, 0.9, 0.4, 1.0])
            for i, (x, y, w, h) in enumerate(L['bars']):
                rects.append((x, y, w, h, C['track']))
                f = prog[i % len(prog)]
                if f > 0:
                    if L['vertical']:
                        rects.append((x, y, w, h * f, C['full'] if f >= 1 else C['fill']))
                    else:
                        rects.append((x, y, w * f, h, C['full'] if f >= 1 else C['fill']))
            rects.append(L['state'] + (C[state.get('lamp', 'working')],))
            rects.append(L['done'] + (C['done'] if state.get('done', True) else C['off'],))
            for (x, y, w, h, col) in rects:
                if w <= 0:
                    continue
                b = Box(sc.x0 + x, sc.y0 + y, sc.z - 0.04, w, h, 0.03, 'glowrect', {'rgb': col}, 'display')
                b.uv = (0, 0)
                out.append((b, M, T, S))
    return out


def scene_boxes(model, p, slots, state):
    tr = model.transforms(p, set(slots))
    return model.world_boxes(p, set(slots)) + item_boxes(model, tr, slots) + display_boxes(model, tr, state)


def frame(model, atlas, p, yaw, pitch, slots, state, size=360, ss=2, scale=None, target=(0, 10.5, 0)):
    W = size * ss
    scale = scale or size / 27.0
    cam = Camera(math.radians(yaw), math.radians(pitch), scale * ss, W, W, target)
    col, emit, cov, depth = render(scene_boxes(model, p, slots, state), atlas, cam)
    return compose(col, emit, cov, size, ss)


def compose(col, emit, cov, size, ss=2):
    """downsample, a dark gradient behind, a soft bloom of the glowing parts"""
    def ds(a):
        return a.reshape(size, ss, size, ss, -1).mean(axis=(1, 3)) if a.ndim == 3 else a.reshape(size, ss, size, ss).mean(axis=(1, 3))
    col, emit, cov = ds(col), ds(emit), ds(cov)
    yy = np.linspace(0, 1, size)[:, None, None]
    bg = np.array([14, 18, 24], np.float32) * (1 - yy) + np.array([30, 34, 40], np.float32) * yy
    bg = np.broadcast_to(bg, (size, size, 3))
    img = bg * (1 - cov[..., None]) + col * cov[..., None]
    e = emit / 255.0
    bloom = np.stack([gaussian_filter(e[..., k], 2.0) for k in range(3)], -1) * 255 * 0.5
    img = np.clip(img + bloom, 0, 255)
    return Image.fromarray(img.astype(np.uint8))


def sheet(name, phases, views, state, size=300, out=None):
    model = Model(name, getattr(machines, name)())
    atlas = build_atlas(model, 128)
    slots = machines.SAMPLE_SLOTS.get(name, {})
    rows = []
    for p in phases:
        rows.append([frame(model, atlas, p, *VIEWS[v], slots, state, size=size) for v in views])
    S = Image.new('RGB', (size * len(views), size * len(phases)))
    for r, row in enumerate(rows):
        for c, im in enumerate(row):
            S.paste(im, (c * size, r * size))
    if out:
        S.save(out)
    return S


if __name__ == '__main__':
    ap = argparse.ArgumentParser()
    ap.add_argument('names', nargs='+')
    ap.add_argument('--phases', default='0.0,0.3')
    ap.add_argument('--views', default='front,34,side,top')
    ap.add_argument('--lamp', default='working')
    ap.add_argument('--size', type=int, default=300)
    ap.add_argument('--out', default='/tmp/mach_prev')
    a = ap.parse_args()
    os.makedirs(a.out, exist_ok=True)
    for n in a.names:
        sheet(n, [float(x) for x in a.phases.split(',')], a.views.split(','), {'lamp': a.lamp}, a.size,
              os.path.join(a.out, n + '.png'))
        print('wrote', os.path.join(a.out, n + '.png'))
