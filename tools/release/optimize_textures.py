#!/usr/bin/env python3
"""Shrink the mod's PNG textures (and, with --docs, the documentation pictures) without changing how they look.

The HD entity skins are 2048 px wide true-colour RGBA PNGs: about 2 MB each, over 400 MB in all - nearly the whole
size of the mod jar. A skin only uses a few thousand distinct colours, so it is stored here as an indexed PNG
(a 256-colour palette + transparency), which Minecraft loads exactly like an RGBA one (NativeImage turns it back into
RGBA on load). That cuts a skin to about a fifth of its size. The resolution is NOT reduced.

Safety rules, per file:
  * only images whose alpha is all-or-nothing (0 or 255) are palettised: overlays with soft alpha (the Stegosaurus'
    flushed plates, the Corythosaurus' breeding colours, camouflage...) are only recompressed losslessly;
  * the palettised image is kept only if its mean colour error over the visible texels is below --max-error
    (default 5 on a 0-255 scale) and its alpha is unchanged; otherwise the lossless recompression is kept;
  * a file is only ever replaced by a smaller one, so running this again is harmless (already-indexed files are
    simply recompressed).

    python tools/release/optimize_textures.py            # src/main/resources/**/textures
    python tools/release/optimize_textures.py --docs     # also docs/images (the README pictures)
    python tools/release/optimize_textures.py --dry-run  # report only

Run it after rebuilding skins with tools/model_generator/build.py (which writes full RGBA PNGs) and before a release.
"""
import argparse
import io
import os
import sys

import numpy as np
from PIL import Image

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))


def encode(im):
    b = io.BytesIO()
    im.save(b, 'PNG', optimize=True)
    return b.getvalue()


def optimise(path, max_error, dry):
    raw = open(path, 'rb').read()
    im = Image.open(io.BytesIO(raw))
    im.load()
    best = raw
    if im.mode == 'P':                                    # already indexed (an earlier run): leave it
        return len(raw), len(raw)
    else:
        rgba = im.convert('RGBA')
        a = np.asarray(rgba)
        alpha = a[..., 3]
        lossless = encode(rgba if im.mode == 'RGBA' else im)
        if len(lossless) < len(best):
            best = lossless
        binary_alpha = bool(np.isin(alpha, (0, 255)).all())
        if binary_alpha and a.shape[0] * a.shape[1] >= 64 * 64:
            q = rgba.quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE)
            pal = q.getpalette(rawmode='RGBA')               # the octree averages alpha too (255 -> 254): snap it
            if pal:
                pal = [v if i % 4 != 3 else (255 if v >= 128 else 0) for i, v in enumerate(pal)]
                q.putpalette(pal, rawmode='RGBA')
            back = np.asarray(q.convert('RGBA')).astype(np.int16)
            vis = alpha > 0
            err = np.abs(back[..., :3] - a[..., :3].astype(np.int16))[vis].mean() if vis.any() else 0.0
            if err <= max_error and np.array_equal(back[..., 3], alpha):
                cand = encode(q)
                if len(cand) < len(best):
                    best = cand
    if len(best) < len(raw) and not dry:
        with open(path, 'wb') as fh:
            fh.write(best)
    return len(raw), len(best)


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument('--docs', action='store_true', help='also docs/images')
    ap.add_argument('--dry-run', action='store_true')
    ap.add_argument('--max-error', type=float, default=5.0)
    ap.add_argument('--budget', type=float, default=0, help='stop after this many seconds (run again to go on)')
    args = ap.parse_args()
    dirs = [os.path.join(ROOT, 'src', 'main', 'resources')]
    if args.docs:
        dirs.append(os.path.join(ROOT, 'docs', 'images'))
    import time
    t0 = time.time()
    before = after = n = 0
    for d in dirs:
        for dp, _, fs in os.walk(d):
            for f in sorted(fs):
                if not f.endswith('.png'):
                    continue
                if args.budget and time.time() - t0 > args.budget:
                    print(f'budget reached after {n} PNGs: run again to go on')
                    return 2
                b, a = optimise(os.path.join(dp, f), args.max_error, args.dry_run)
                before += b
                after += a
                n += 1
    print(f'{n} PNGs: {before / 1e6:.1f} MB -> {after / 1e6:.1f} MB'
          f' ({100 * (1 - after / max(1, before)):.0f}% smaller){" (dry run)" if args.dry_run else ""}')


if __name__ == '__main__':
    sys.exit(main())
