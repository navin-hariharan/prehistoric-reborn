"""The true in-game size of every animal (blocks): its model's rest pose, measured from the same geometry and model
scale tools/docs_images/render.py draws with. Writes tools/guidebook/sizes.json (committed: gen.py reads it), used for
the to-scale sketch beside a player on each animal's guidebook spread.

usage: python3 tools/guidebook/sizes.py [animal ...]
"""
import contextlib
import io
import json
import os
import subprocess
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(HERE, 'sizes.json')

CHILD = r'''
import os, sys, json, io, contextlib
import numpy as np
ROOT = sys.argv[1]; SP = sys.argv[2]
RENDER = os.path.join(ROOT, 'tools/docs_images/render.py')
src = open(RENDER).read()
ns = {'__name__': 'x', '__file__': RENDER}
sys.argv = ['render.py', 'none']
exec(compile(src[:src.index('CFG = ALL[SP]')], RENDER, 'exec'), ns)
cfg, scale = ns['ALL'][SP], ns['SCALE'][SP]
os.environ['PR_GEOM'] = cfg['geom']; os.environ['PR_RES'] = cfg['res']
here = os.path.join(ROOT, 'tools', 'model_generator')
sys.argv = ['x', os.path.join(os.environ.get('TMPDIR', '/tmp'), 'docs_tmp')]; sys.path.insert(0, here)
g = {'__name__': 'x', '__file__': here + '/build.py'}
with contextlib.redirect_stdout(io.StringIO()):
    exec(open(here + '/build.py').read().split('# ------------------------------------------------------------------ main')[0], g)
skip = set(cfg.get('exclude') or [])
pts = []
for c in g['CUBES']:
    if c['part'] in skip: continue
    Mw = g['M'][c['part']]
    o = np.array((c['x'], c['y'], c['z']), float); s = np.array((c['w'], c['h'], c['d']), float)
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                p = o + s * np.array((dx, dy, dz))
                pts.append((Mw @ np.array([*p, 1.0]))[:3])
pts = np.array(pts); ext = (pts.max(0) - pts.min(0)) * scale / 16.0
print(json.dumps({'length': round(float(ext[2]), 2), 'height': round(float(ext[1]), 2), 'width': round(float(ext[0]), 2)}))
'''


def main():
    sizes = json.load(open(OUT)) if os.path.exists(OUT) else {}
    src = open(os.path.join(ROOT, 'tools/docs_images/render.py')).read()
    ns = {'__name__': 'x', '__file__': os.path.join(ROOT, 'tools/docs_images/render.py')}
    argv = sys.argv
    sys.argv = ['render.py', 'none']
    exec(compile(src[:src.index('CFG = ALL[SP]')], 'render.py', 'exec'), ns)
    sys.argv = argv
    want = argv[1:] or sorted(ns['ALL'])
    for sp in want:
        r = subprocess.run([sys.executable, '-c', CHILD, ROOT, sp], capture_output=True, text=True)
        if r.returncode:
            print(sp, 'FAILED', r.stderr.strip().splitlines()[-1:])
            continue
        sizes[sp] = json.loads(r.stdout.strip().splitlines()[-1])
        print(sp, sizes[sp])
    json.dump(dict(sorted(sizes.items())), open(OUT, 'w'), indent=1)
    open(OUT, 'a').write('\n')


if __name__ == '__main__':
    main()
