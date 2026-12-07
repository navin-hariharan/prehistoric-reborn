"""Shrinks the mod's PNGs without a visible change (the jar is mostly textures, and PNG barely compresses in a jar).

For every PNG under shared/resources/assets (and docs/ - the gallery, guidebook and marketplace pictures - with --docs):
  1. if it has more than 256 colours, try a 256-colour palette (libimagequant, dithered) and keep it only if the
     colours barely move: mean error <= 1.0 and 99th percentile <= 5 (of 255) on every visible pixel, and alpha within
     8 - invisible (the older textures were already palettes; the newer ones were saved as full colour with painting
     noise);
  2. recompress losslessly (oxipng, strip metadata);
  3. write it only if it came out smaller.
Already-optimised files are remembered in tools/qa/optimized_pngs.json (path -> md5 of the optimised file), so a
re-run only touches new or regenerated textures.

    pip install --break-system-packages pyoxipng imagequant
    python3 tools/qa/optimize_pngs.py            optimise what is new or changed
    python3 tools/qa/optimize_pngs.py --check    list PNGs not optimised yet (exit 1 if any)
    python3 tools/qa/optimize_pngs.py --all      ignore the record, try every file again
    python3 tools/qa/optimize_pngs.py --docs     docs/ too (not in the jar, but in the repository and the source zip)
"""
import hashlib
import io
import json
import os
import sys
from multiprocessing import Pool

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
ASSETS = os.path.join(ROOT, 'shared', 'resources', 'assets')
RECORD = os.path.join(ROOT, 'tools', 'qa', 'optimized_pngs.json')
MEAN_MAX, P99_MAX, ALPHA_MAX = 1.0, 5.0, 8


def md5(b):
    return hashlib.md5(b).hexdigest()


def pngs():
    out = []
    roots = [ASSETS] + ([os.path.join(ROOT, 'docs')] if '--docs' in sys.argv else [])
    for d, _, fs in (w for r in roots for w in os.walk(r)):
        for f in fs:
            if f.endswith('.png'):
                out.append(os.path.relpath(os.path.join(d, f), ROOT).replace(os.sep, '/'))
    return sorted(out)


def palette(data):
    """The 256-colour version if it is visually identical, else None."""
    import numpy as np
    from PIL import Image
    import imagequant
    im = Image.open(io.BytesIO(data))
    if im.mode == 'P' or im.mode in ('1', 'L', 'LA'):
        return None                                           # already compact
    rgba = im.convert('RGBA')
    a = np.asarray(rgba)
    if len(np.unique(a.reshape(-1, 4).view(np.uint32))) <= 256:
        q = rgba.quantize(256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.NONE)   # exact: <= 256 colours
    else:
        q = imagequant.quantize_pil_image(rgba, dithering_level=1.0, max_colors=256, min_quality=0, max_quality=100)
    b = np.asarray(q.convert("RGBA")).astype(np.float64)
    af = a.astype(np.float64)   # (float: squared differences overflow 16-bit integers)
    vis = af[..., 3] > 0
    if vis.any():
        err = np.sqrt(((af[..., :3] - b[..., :3]) ** 2).mean(-1))[vis]
        if not np.isfinite(err).all() or err.mean() > MEAN_MAX or np.percentile(err, 99) > P99_MAX:
            return None
    if np.abs(af[..., 3] - b[..., 3]).max() > ALPHA_MAX:
        return None
    # pure black means "untextured" to tools/qa/check_assets.py and fill_black_faces.py: never make a pixel that
    # wasn't pure black, pure black
    if (vis & (b[..., :3].sum(-1) == 0) & (af[..., :3].sum(-1) > 0)).any():
        return None
    buf = io.BytesIO()
    q.save(buf, 'PNG')
    return buf.getvalue()


def optimise(rel):
    import oxipng
    path = os.path.join(ROOT, rel)
    data = open(path, 'rb').read()
    best = data
    try:
        p = palette(data)
        if p is not None:
            best = min(best, oxipng.optimize_from_memory(p, level=4, strip=oxipng.StripChunks.all()), key=len)
        best = min(best, oxipng.optimize_from_memory(data, level=4, strip=oxipng.StripChunks.all()), key=len)
    except Exception as e:                                        # an odd file: leave it as it is
        print('skipped', rel, e, flush=True)
        return rel, len(data), len(data), md5(data)
    if len(best) < len(data):
        with open(path, 'wb') as f:
            f.write(best)
    return rel, len(data), len(best), md5(best)


def main():
    record = {}
    if os.path.exists(RECORD) and '--all' not in sys.argv:
        record = json.load(open(RECORD))
    todo = [r for r in pngs() if record.get(r) != md5(open(os.path.join(ROOT, r), 'rb').read())]
    if '--check' in sys.argv:
        for r in todo:
            print('not optimised:', r)
        print(f'{len(todo)} PNG(s) not optimised')
        sys.exit(1 if todo else 0)
    before = after = 0
    with Pool(max(1, os.cpu_count() or 1)) as pool:
        for i, (rel, b, a, h) in enumerate(pool.imap_unordered(optimise, todo, chunksize=4), 1):
            before += b
            after += a
            record[rel] = h
            if i % 100 == 0:
                print(f'{i}/{len(todo)}: {before / 1e6:.1f} MB -> {after / 1e6:.1f} MB', flush=True)
    record = {k: record[k] for k in sorted(record) if os.path.exists(os.path.join(ROOT, k))}
    with open(RECORD, 'w') as f:
        json.dump(record, f, indent=0, sort_keys=True)
        f.write('\n')
    print(f'{len(todo)} PNG(s): {before / 1e6:.1f} MB -> {after / 1e6:.1f} MB')


if __name__ == '__main__':
    main()
