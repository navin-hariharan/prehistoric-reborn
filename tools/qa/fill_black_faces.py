"""Paints the faces a skin left pure black (#000000: never painted - a claw's tip, the hidden back of a head) the way
the rest of that part is painted: each pure-black texel of such a face takes the mean colour of the part's other
(painted) texels, a little darker, with the texel's own grain kept from its neighbours; a part with nothing painted
gets a dark horn colour. Only faces that check_assets.py flags (more than half pure black) are touched, so a black
pupil or a dark stripe stays as it is.

usage (after a model_generator rebuild, if check_assets.py reports "untextured (black) faces"):
    python3 tools/qa/fill_black_faces.py moganopterus quetzalcoatlus ...     # layer names
"""
import glob
import os
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import check_assets as CA  # noqa: E402

HORN = np.array([40, 34, 28])


def fix_layer(layer):
    path = [p for p in glob.glob(os.path.join(CA.ROOT, 'versions', '1.21.1', 'common', 'src', 'main', 'java', 'com',
                                              'prehistoricreborn', 'client', 'model', '*Model.java'))
            if f'"{layer}"), "main"' in open(p, encoding='utf-8').read()]
    if not path:
        print('no model for', layer)
        return
    md = CA.Model(path[0])
    for f in sorted(glob.glob(os.path.join(CA.TEX, 'entity', layer, '*.png'))):
        if CA.is_overlay(f):
            continue
        im = np.asarray(Image.open(f).convert('RGBA')).copy()
        H, W = im.shape[:2]
        k = int(round(W / md.tw))
        fixed = 0
        boxes = {}
        for c in md.cubes:
            for fname, (u0, v0, fw, fh) in CA.Model.faces(c).items():
                if fw > 1e-6 and fh > 1e-6:
                    boxes.setdefault(c['part'], []).append((fname, CA.texel_box(u0, v0, fw, fh, k)))
        for part, faces in boxes.items():
            bad = []
            for fname, (x0, y0, x1, y1) in faces:
                rgb = im[y0:y1, x0:x1, :3].reshape(-1, 3).astype(int)
                if rgb.size and (rgb.sum(1) == 0).mean() > 0.5:
                    bad.append((x0, y0, x1, y1))
            if not bad:
                continue
            painted = []
            for _fname, (x0, y0, x1, y1) in faces:
                blk = im[y0:y1, x0:x1]
                ok = (blk[..., :3].sum(-1) > 0) & (blk[..., 3] >= 26)
                painted.append(blk[..., :3][ok])
            painted = np.concatenate(painted) if painted else np.zeros((0, 3))
            base = painted.mean(0) * 0.85 if len(painted) else HORN
            rng = np.random.default_rng(abs(hash((layer, part))) % (2 ** 32))
            for x0, y0, x1, y1 in bad:
                blk = im[y0:y1, x0:x1]
                zero = (blk[..., :3].sum(-1) == 0) & (blk[..., 3] >= 26)
                n = int(zero.sum())
                grain = 0.92 + 0.16 * rng.random(n)
                blk[..., :3][zero] = np.clip(base[None, :] * grain[:, None], 1, 255).astype(np.uint8)
                fixed += n
        if fixed:
            Image.fromarray(im).save(f)
            print(f'{os.path.relpath(f, CA.ROOT)}: {fixed} texels painted')


if __name__ == '__main__':
    for layer in sys.argv[1:]:
        fix_layer(layer)
