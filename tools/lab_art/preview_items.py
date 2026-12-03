"""Preview of the 3D item models as Minecraft shows them in an inventory slot: element rotations, the model's
'gui' display transform (rotation X-Y-Z, translation, scale), orthographic projection and directional shading.
Each item is drawn large and at true 16 x 16 size (and 32 x 32), to check it still reads.

usage:  python tools/lab_art/preview_items.py out.png [item ...]
"""
import json
import math
import os
import sys

from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/prehistoricreborn')

NORMAL = {'up': (0, 1, 0), 'down': (0, -1, 0), 'north': (0, 0, -1), 'south': (0, 0, 1), 'east': (1, 0, 0), 'west': (-1, 0, 0)}
_cache = {}


def tex(ref):
    ns, path = ref.split(':')
    if ref not in _cache:
        _cache[ref] = Image.open(os.path.join(ASSETS, 'textures', path + '.png')).convert('RGBA')
    return _cache[ref]


def auto_uv(face, f, t):
    x1, y1, z1 = f
    x2, y2, z2 = t
    return {'down': [x1, 16 - z2, x2, 16 - z1], 'up': [x1, z1, x2, z2], 'north': [16 - x2, 16 - y2, 16 - x1, 16 - y1],
            'south': [x1, 16 - y2, x2, 16 - y1], 'west': [z1, 16 - y2, z2, 16 - y1], 'east': [16 - z2, 16 - y2, 16 - z1, 16 - y1]}[face]


def point(face, f, t, a, b):
    x1, y1, z1 = f
    x2, y2, z2 = t
    dx, dy, dz = x2 - x1, y2 - y1, z2 - z1
    return {'north': (x2 - a * dx, y2 - b * dy, z1), 'south': (x1 + a * dx, y2 - b * dy, z2),
            'west': (x1, y2 - b * dy, z1 + a * dz), 'east': (x2, y2 - b * dy, z2 - a * dz),
            'up': (x1 + a * dx, y2, z1 + b * dz), 'down': (x1 + a * dx, y1, z2 - b * dz)}[face]


def norm(v):
    l = math.sqrt(sum(c * c for c in v))
    return tuple(c / l for c in v)

def dot(a, b):
    return sum(x * y for x, y in zip(a, b))


NORMALS = NORMAL


def rot_point(p, rot):
    if not rot:
        return p
    a = math.radians(rot['angle'])
    o = rot['origin']
    x, y, z = p[0] - o[0], p[1] - o[1], p[2] - o[2]
    c, s = math.cos(a), math.sin(a)
    if rot['axis'] == 'y':
        x, z = x * c + z * s, -x * s + z * c
    elif rot['axis'] == 'x':
        y, z = y * c - z * s, y * s + z * c
    else:
        x, y = x * c - y * s, x * s + y * c
    return (x + o[0], y + o[1], z + o[2])


def mat_rx(a):
    c, s = math.cos(a), math.sin(a)
    return [[1, 0, 0], [0, c, -s], [0, s, c]]


def mat_ry(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, 0, s], [0, 1, 0], [-s, 0, c]]


def mat_rz(a):
    c, s = math.cos(a), math.sin(a)
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


def mul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def apply(m, v):
    return tuple(sum(m[i][k] * v[k] for k in range(3)) for i in range(3))


def render_item(model, size=256, bg=(139, 139, 139)):
    disp = model.get('display', {}).get('gui', {'rotation': [30, 225, 0], 'translation': [0, 0, 0], 'scale': [0.625] * 3})
    rx, ry, rz = (math.radians(v) for v in disp['rotation'])
    R = mul(mul(mat_rx(rx), mat_ry(ry)), mat_rz(rz))          # rotationXYZ: Rx * Ry * Rz
    sc = disp['scale'][0]
    tr = disp.get('translation', [0, 0, 0])
    light = norm((-0.3, 0.8, 0.5))
    img = Image.new('RGB', (size, size), bg)       # RGB: PIL only blends translucent polygons onto RGB
    d = ImageDraw.Draw(img, 'RGBA')
    quads = []
    texmap = model['textures']
    for e in model['elements']:
        f, t = e['from'], e['to']
        rot = e.get('rotation')
        for face, fd in e['faces'].items():
            im = tex(texmap[fd['texture'].lstrip('#')])
            u0, v0, u1, v1 = fd.get('uv', auto_uv(face, f, t))
            us = sorted(set([u0, u1] + list(range(int(math.ceil(min(u0, u1))), int(math.floor(max(u0, u1))) + 1))))
            vs = sorted(set([v0, v1] + list(range(int(math.ceil(min(v0, v1))), int(math.floor(max(v0, v1))) + 1))))
            if u1 < u0:
                us = us[::-1]
            if v1 < v0:
                vs = vs[::-1]
            n = rot_point(NORMALS[face], {'angle': rot['angle'], 'axis': rot['axis'], 'origin': [0, 0, 0]} if rot else None)
            n = apply(R, n)
            if n[2] <= 0:
                continue
            shade = 0.55 + 0.45 * max(0.0, dot(n, light))
            for i in range(len(us) - 1):
                for j in range(len(vs) - 1):
                    ua, ub, va, vb = us[i], us[i + 1], vs[j], vs[j + 1]
                    if ua == ub or va == vb:
                        continue
                    tx = min(im.width - 1, int((ua + ub) / 2 * im.width / 16))
                    ty = min(im.height - 1, int((va + vb) / 2 * im.height / 16))
                    r, g, b, a = im.getpixel((tx, ty))
                    if a < 8:
                        continue
                    pts = []
                    for (uu, vv) in ((ua, va), (ub, va), (ub, vb), (ua, vb)):
                        aa = (uu - u0) / (u1 - u0) if u1 != u0 else 0
                        bb = (vv - v0) / (v1 - v0) if v1 != v0 else 0
                        p = rot_point(point(face, f, t, aa, bb), rot)
                        q = ((p[0] / 16 - 0.5) * sc, (p[1] / 16 - 0.5) * sc, (p[2] / 16 - 0.5) * sc)
                        q = apply(R, q)
                        q = (q[0] + tr[0] / 16, q[1] + tr[1] / 16, q[2] + tr[2] / 16)
                        pts.append(q)
                    depth = sum(p[2] for p in pts) / 4
                    quads.append((depth, [(size / 2 + p[0] * size, size / 2 - p[1] * size) for p in pts],
                                  (int(r * shade), int(g * shade), int(b * shade), a)))
    quads.sort(key=lambda q: q[0])
    for _, pts, col in quads:
        d.polygon(pts, fill=col)
    return img


def main():
    out = sys.argv[1]
    names = sys.argv[2:]
    cols = 5
    cell = 200
    sheet = Image.new('RGBA', (cols * cell, ((len(names) + cols - 1) // cols) * (cell + 14)), (139, 139, 139, 255))
    dr = ImageDraw.Draw(sheet)
    for i, n in enumerate(names):
        with open(os.path.join(ASSETS, 'models/item', n + '.json')) as fh:
            model = json.load(fh)
        big = render_item(model, 512).resize((150, 150), Image.LANCZOS)
        x, y = (i % cols) * cell, (i // cols) * (cell + 14)
        sheet.paste(big, (x + 2, y + 2))
        small = render_item(model, 256, (55, 55, 55)).resize((16, 16), Image.LANCZOS)
        mid = render_item(model, 256).resize((32, 32), Image.LANCZOS)
        sheet.paste(small, (x + 153, y + 5))
        sheet.paste(mid, (x + 156, y + 30))
        dr.text((x + 4, y + 154), n[:30], fill=(20, 20, 20, 255))
    sheet.save(out)


if __name__ == '__main__':
    main()
