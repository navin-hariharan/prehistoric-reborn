"""Paints the Ouranosaurus' sail (geometry_ouranosaurus.py: the sail_* parts) over the hide build.py painted with the
Iguanodon's recipe, and writes its flush overlay (<variant>_flush.png: transparent everywhere but the sail, which the
renderer fades in when it displays or basks - the blood warming in the skin).

usage (after `PR_GEOM=geometry_ouranosaurus python3 build.py OUTDIR`):
    python3 tools/model_generator/ouranosaurus_sail.py OUTDIR [variant,variant]

Each skin's SAIL entry (geometry_ouranosaurus.SAIL) = (root colour, crest colour, pattern colour, style): the sail runs
from the root colour by the back to the crest colour at its top edge; style "stripes" lays pattern-coloured bands
along it (Camp Cretaceous), "bars" dark vertical bars across it, "rim" a dark top edge, "plain" none. The texture's
own grain (its luminance) is kept, so the sail keeps the painted noise and shading of the rest of the hide."""
import os
import pickle
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import contextlib, io
with contextlib.redirect_stdout(io.StringIO()):
    import geometry_ouranosaurus as G  # noqa: E402


def faces(c):
    """The box-UV rectangles of a cube (u0, v0, w, h, kind) in UV units; kind "side" rectangles run top (y min) to
    bottom (y max) of the cube, "cap" the top and bottom faces."""
    u, v, w, h, d = c["u"], c["v"], c["w"], c["h"], c["d"]
    return [(u + d, v, w, d, "cap"), (u + d + w, v, w, d, "cap"),
            (u, v + d, d, h, "side"), (u + d, v + d, w, h, "side"), (u + d + w, v + d, d, h, "side"),
            (u + 2 * d + w, v + d, w, h, "side")]


def world_z(parts, name, z):
    """Rough rest-pose model-space z of a part-local z (the pivots summed; the rig's small rotations ignored)."""
    by = {p["name"]: p for p in parts}
    p = by[name]
    while p is not None:
        z += p["pivot"][2]
        p = by.get(p["parent"]) if p["parent"] else None
    return z


def paint(out, vn, parts, tw):
    root, crest, pat, style = G.SAIL[vn]
    img = Image.open(os.path.join(out, f"{vn}.png")).convert("RGBA")
    A = np.asarray(img).astype(np.float32)
    S = img.width / tw
    flush = np.zeros_like(A)
    root, crest, pat = (np.array(x, np.float32) for x in (root, crest, pat))
    for p in parts:
        if p["name"] not in G.SAIL_PARTS:
            continue
        for c in p["cubes"]:
            spine = c["w"] > c["d"]
            zc = world_z(parts, p["name"], c["z"] + c["d"] / 2)
            hv = max(1.0, c["h"] - 1.25)                       # the visible height (the column's foot is in the back)
            for (u0, v0, fw, fh, kind) in faces(c):
                x0, x1 = int(round(u0 * S)), int(round((u0 + fw) * S))
                y0, y1 = int(round(v0 * S)), int(round((v0 + fh) * S))
                if x1 <= x0 or y1 <= y0:
                    continue
                reg = A[y0:y1, x0:x1, :3]
                lum = reg.mean(axis=2, keepdims=True)
                grain = np.clip(lum / max(1.0, float(lum.mean())), 0.8, 1.2)
                rows = (np.arange(y1 - y0) + 0.5) / S                   # UV units down from the face's top edge
                if kind == "side":
                    frac = np.clip(1.0 - rows / hv, 0.0, 1.0)[:, None, None]     # 0 at the back, 1 at the crest
                else:
                    frac = np.full((y1 - y0, 1, 1), 1.0 if (u0 == c["u"] + c["d"]) else 0.0, np.float32)
                col = root * (1 - frac) + crest * frac
                if style == "stripes":                                   # pale bands along the sail
                    band = ((np.abs(((frac * 4.0) % 1.0) - 0.5) < 0.12) & (frac > 0.15) & (frac < 0.95)).astype(np.float32)
                    col = col * (1 - 0.8 * band) + pat * 0.8 * band
                elif style == "bars":                                    # dark vertical bars across it
                    if int(np.floor(zc / 6.0)) % 2 == 0:
                        col = col * 0.35 + pat * 0.65 * np.clip(frac * 3.0, 0.0, 1.0) + col * 0.65 * (1 - np.clip(frac * 3.0, 0.0, 1.0))
                elif style == "rim":                                     # a dark top edge
                    rim = np.clip((frac - 0.82) / 0.1, 0.0, 1.0)
                    col = col * (1 - rim) + pat * rim
                if spine:                                                # the spines a little paler and proud
                    col = col * 0.82 + np.array([230, 220, 200], np.float32) * 0.18
                A[y0:y1, x0:x1, :3] = np.clip(col * grain, 0, 255)
                fa = (0.25 + 0.75 * frac) * (0.75 if spine else 1.0)
                flush[y0:y1, x0:x1, 0] = 214
                flush[y0:y1, x0:x1, 1] = 46 + 30 * frac[..., 0]
                flush[y0:y1, x0:x1, 2] = 38
                flush[y0:y1, x0:x1, 3] = np.clip(fa[..., 0] * 255.0, 0, 255) * np.ones((1, x1 - x0))
    Image.fromarray(A.astype(np.uint8), "RGBA").save(os.path.join(out, f"{vn}.png"))
    Image.fromarray(flush.astype(np.uint8), "RGBA").save(os.path.join(out, f"{vn}_flush.png"))
    print("sail painted:", vn)


if __name__ == "__main__":
    out = sys.argv[1]
    d = pickle.load(open(os.path.join(out, "parts.pkl"), "rb"))
    only = sys.argv[2].split(",") if len(sys.argv) > 2 else list(G.SAIL)
    for vn in only:
        paint(out, vn, d["parts"], d["tex"][0])
