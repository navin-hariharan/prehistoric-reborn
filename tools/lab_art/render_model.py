"""A small software renderer for block-model item JSONs, as Minecraft draws them: element rotations, the display
transform of a context (gui / ground / firstperson_righthand ...), per-texel texture sampling with a depth buffer and
the GUI's 3D item lighting (Lighting.setupFor3DItems: two directional lights, 0.4 ambient + 0.6 diffuse).

    python3 tools/lab_art/render_model.py paleontologists_handbook out.png [--context gui] [--size 512]

render(model, context, size) returns an RGBA image of the 16 x 16 GUI slot (or the same square around the model for the
other contexts) at `size` pixels; nothing here depends on the game.
"""
import argparse
import json
import math
import os

import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets')
NORMAL = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}
_tex = {}


def texture(ref):
    ns, path = (ref.split(':') + [None])[:2] if ':' in ref else ('minecraft', ref)
    if ref not in _tex:
        _tex[ref] = np.asarray(Image.open(os.path.join(ASSETS, ns, 'textures', path + '.png')).convert('RGBA')).astype(np.float32)
    return _tex[ref]


def auto_uv(face, f, t):
    x1, y1, z1 = f
    x2, y2, z2 = t
    return {'down': [x1, 16 - z2, x2, 16 - z1], 'up': [x1, z1, x2, z2], 'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1],
            'south': [x1, 16 - y2, x2, 16 - y1], 'west': [z1, 16 - y2, z2, 16 - y1], 'east': [16 - z2, 16 - y2, 16 - z1, 16 - y1]}[face]


def corner(face, f, t, a, b):
    """The point of a face at (a, b) in its texture space (a along u, b along v, both 0..1), seen from outside."""
    x1, y1, z1 = f
    x2, y2, z2 = t
    dx, dy, dz = x2 - x1, y2 - y1, z2 - z1
    return {'north': (x2 - a * dx, y2 - b * dy, z1), 'south': (x1 + a * dx, y2 - b * dy, z2),
            'west': (x1, y2 - b * dy, z1 + a * dz), 'east': (x2, y2 - b * dy, z2 - a * dz),
            'up': (x1 + a * dx, y2, z1 + b * dz), 'down': (x1 + a * dx, y1, z2 - b * dz)}[face]


def rx(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = math.cos(a), math.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


def element_rot(rot):
    if not rot:
        return np.eye(3), np.zeros(3)
    a = math.radians(rot['angle'])
    m = {'x': rx, 'y': ry, 'z': rz}[rot['axis']](a)
    return m, np.array(rot['origin'], dtype=float)


def gui_lights():
    s = np.diag([1.0, -1.0, 1.0])
    m = s @ ry(1.0821041) @ rx(3.2375858) @ ry(-math.pi / 8) @ rx(math.pi * 3 / 4)
    out = []
    for l in ((0.2, 1.0, -0.7), (-0.2, 1.0, 0.7)):
        v = np.array(l) / np.linalg.norm(l)
        v = m @ v
        out.append(v / np.linalg.norm(v))
    return out


def render(model, context='gui', size=512, bg=None, light=True):
    disp = model.get('display', {}).get(context, {})
    r = [math.radians(v) for v in disp.get('rotation', [0, 0, 0])]
    R = rx(r[0]) @ ry(r[1]) @ rz(r[2])
    sc = np.array(disp.get('scale', [1, 1, 1]), dtype=float)
    tr = np.array(disp.get('translation', [0, 0, 0]), dtype=float) / 16.0
    S = np.diag([1.0, -1.0, 1.0])                                  # the GUI flips y (screen y runs down)
    lights = gui_lights()
    k = size / 16.0
    col = np.zeros((size, size, 4), np.float32)
    if bg is not None:
        col[...] = (*bg, 255) if len(bg) == 3 else bg
    zbuf = np.full((size, size), -1e9)
    textures = model['textures']

    def resolve(t):
        while t.startswith('#'):
            t = textures[t[1:]]
        return t
    ys, xs = np.mgrid[0:size, 0:size]
    px = xs + 0.5
    py = ys + 0.5
    for e in model['elements']:
        f, t = e['from'], e['to']
        er, eo = element_rot(e.get('rotation'))
        for face, fd in e['faces'].items():
            tex = texture(resolve(fd['texture']))
            th, tw = tex.shape[:2]
            u0, v0, u1, v1 = fd.get('uv') or auto_uv(face, f, t)
            pts, n = [], er @ np.array(NORMAL[face], dtype=float)
            for (a, b) in ((0, 0), (1, 0), (1, 1), (0, 1)):
                p = np.array(corner(face, f, t, a, b), dtype=float)
                p = er @ (p - eo) + eo
                q = R @ ((p / 16.0 - 0.5) * sc) + tr
                q = S @ q
                pts.append((8 + q[0] * 16) * k)
                pts.append((8 + q[1] * 16) * k)
                pts.append(q[2])
            P = np.array(pts).reshape(4, 3)
            nv = S @ (R @ (n / np.where(sc == 0, 1, sc)))
            nv = nv / (np.linalg.norm(nv) or 1)
            if nv[2] <= 1e-6:                                      # back face (culled, as in the game)
                continue
            shade = min(1.0, 0.4 + 0.6 * sum(max(0.0, float(np.dot(l, nv))) for l in lights)) if light else 1.0
            uvc = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
            for tri in ((0, 1, 2), (0, 2, 3)):
                A, B, C = P[list(tri)]
                x0, x1 = int(max(0, math.floor(min(A[0], B[0], C[0])))), int(min(size, math.ceil(max(A[0], B[0], C[0]))))
                y0, y1 = int(max(0, math.floor(min(A[1], B[1], C[1])))), int(min(size, math.ceil(max(A[1], B[1], C[1]))))
                if x1 <= x0 or y1 <= y0:
                    continue
                X, Y = px[y0:y1, x0:x1], py[y0:y1, x0:x1]
                d = (B[1] - C[1]) * (A[0] - C[0]) + (C[0] - B[0]) * (A[1] - C[1])
                if abs(d) < 1e-12:
                    continue
                w0 = ((B[1] - C[1]) * (X - C[0]) + (C[0] - B[0]) * (Y - C[1])) / d
                w1 = ((C[1] - A[1]) * (X - C[0]) + (A[0] - C[0]) * (Y - C[1])) / d
                w2 = 1 - w0 - w1
                inside = (w0 >= -1e-9) & (w1 >= -1e-9) & (w2 >= -1e-9)
                if not inside.any():
                    continue
                z = w0 * A[2] + w1 * B[2] + w2 * C[2]
                ua, ub, uc = (uvc[i][0] for i in tri)
                va, vb, vc = (uvc[i][1] for i in tri)
                U = w0 * ua + w1 * ub + w2 * uc
                V = w0 * va + w1 * vb + w2 * vc
                tx = np.clip((U / 16.0 * tw).astype(int), 0, tw - 1)
                ty = np.clip((V / 16.0 * th).astype(int), 0, th - 1)
                texel = tex[ty, tx]
                zb = zbuf[y0:y1, x0:x1]
                ok = inside & (texel[..., 3] > 25) & (z > zb)
                zb[ok] = z[ok]
                c = col[y0:y1, x0:x1]
                c[ok, :3] = texel[ok, :3] * shade
                c[ok, 3] = 255
    return Image.fromarray(np.clip(col, 0, 255).astype(np.uint8), 'RGBA')


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('item')
    ap.add_argument('out')
    ap.add_argument('--context', default='gui')
    ap.add_argument('--size', type=int, default=512)
    a = ap.parse_args()
    model = json.load(open(os.path.join(ASSETS, 'prehistoricreborn/models/item', a.item + '.json')))
    render(model, a.context, a.size).save(a.out)


if __name__ == '__main__':
    main()
