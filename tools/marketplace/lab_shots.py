"""The lab machines rendered big and transparent for the marketplace gallery (the DSL renderer on the Java's own poses,
as tools/lab_art/lab_redesign/verify.py --docs draws docs/images/lab/machines.png).

    python3 tools/marketplace/lab_shots.py <out_dir> [size]
"""
import math
import os
import sys

import numpy as np
from PIL import Image
from scipy.ndimage import gaussian_filter

HERE = os.path.dirname(os.path.abspath(__file__))
LAB = os.path.join(HERE, '..', 'lab_art', 'lab_redesign')
sys.path.insert(0, os.path.join(LAB, 'source'))
sys.path.insert(0, LAB)
import verify as V  # noqa: E402
import preview as PV  # noqa: E402
import export as E  # noqa: E402
import machines  # noqa: E402


def frame(variant, jm, model, atlas, k, yaw, pitch, slots, state, size, ss=2):
    """As verify.java_frame, but transparent (RGBA, the glow bloomed into the alpha too)."""
    parts = list(model.parts())
    boxes = [(part, b) for part in parts for b in part.boxes]
    filled = set(slots)
    tr = {}
    for part, (vis, Aj, JT) in zip(parts, jm['parts'][k]):
        S = np.linalg.norm(Aj, axis=0)
        if part.show_if is not None and part.show_if not in filled:
            vis = False
        tr[id(part)] = (Aj / S, JT, S, vis)
    for part in parts:
        if part.parent is not None and not tr[id(part.parent)][3]:
            M, T, S, _ = tr[id(part)]
            tr[id(part)] = (M, T, S, False)
    world = []
    for (part, b) in boxes:
        M, T, S, vis = tr[id(part)]
        if vis:
            world.append((b, M, T, S))
    world += PV.item_boxes(model, tr, slots) + PV.display_boxes(model, tr, state)
    cam = PV.Camera(math.radians(yaw), math.radians(pitch), size / 27.0 * 2, size * 2, size * 2, (0, 10.5, 0))
    col, emit, cov, depth = PV.render(world, atlas, cam)

    def ds(a):
        return a.reshape(size, ss, size, ss, -1).mean(axis=(1, 3)) if a.ndim == 3 else a.reshape(size, ss, size, ss).mean(axis=(1, 3))
    col, emit, cov = ds(col), ds(emit), ds(cov)
    e = emit / 255.0
    bloom = np.stack([gaussian_filter(e[..., k], size / 150.0) for k in range(3)], -1)
    rgb = col / 255.0 + bloom * 0.6
    a = np.clip(np.maximum(cov, bloom.max(-1) * 0.8), 0, 1)
    rgb = np.where(a[..., None] > 1e-3, np.clip(rgb / np.maximum(a[..., None], 1e-3) * cov[..., None] + bloom * 0.6 * (1 - cov[..., None]) / np.maximum(a[..., None], 1e-3), 0, 1), 0)
    out = np.dstack([rgb, a])
    im = Image.fromarray((np.clip(out, 0, 1) * 255).astype(np.uint8), 'RGBA')
    return im.crop(im.getbbox())


if __name__ == '__main__':
    out = sys.argv[1]
    size = int(sys.argv[2]) if len(sys.argv) > 2 else 700
    os.makedirs(out, exist_ok=True)
    poses = V.load_poses(V.POSES)
    for i, (variant, name, *_r) in enumerate(E.VARIANTS):
        model, at = E.build(variant)
        im = frame(variant, poses[name], model, at, 24, *PV.VIEWS['34'], machines.SAMPLE_SLOTS[variant],
                   {'lamp': 'working', 'done': i % 2 == 0}, size)
        im.save(os.path.join(out, f'lab_{variant}.png'))
        print(variant, im.size)
