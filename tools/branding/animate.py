"""Animated GIFs of the animals for the README, rendered from the mod's real models, skins and animation code.

usage (from the repo root; run tools/anim_harness/run.sh once first so the harness is compiled):
    python tools/branding/animate.py                     # every animal below
    python tools/branding/animate.py tyrannosaurus_rex   # just one
-> docs/images/<animal>/anim/<move>.gif and run.gif

How it works: the animation harness is run again with -Dseq=<action>, which records that action frame by frame
(one frame per game tick, 20 per second). Every frame is rendered with the docs renderer at a fixed camera, then
placed on a sunset card (the colours of the logo) with a soft ground shadow and saved as a looping GIF.
"""
import json, math, os, subprocess, sys, io, contextlib
import numpy as np
from PIL import Image, ImageFilter

ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
HARNESS = os.path.join(ROOT, 'tools', 'anim_harness')
GEN = os.path.join(ROOT, 'tools', 'model_generator')

# animal -> geometry, texture resolution, harness class, pose file, skin, feathers shown, signature move(s), label
# (several moves separated by commas play one after another in the same GIF)
ANIMALS = {
    'indominus_rex':     ('geometry', '4', 'AnimHarness', 'poses.json', 'classic_white', False, 'act_ROAR', 'roar'),
    'tyrannosaurus_rex': ('geometry_trex', '4', 'TrexHarness', 'poses_trex.json', 'classic', True, 'act_ROAR', 'roar'),
    'scorpios_rex':      ('geometry_scorpios', '4', 'ScorpHarness', 'poses_scorp.json', 'e750', False, 'act_SPINE_STRIKE', 'spine_strike'),
    'distortus_rex':     ('geometry_distortus', '3', 'DistHarness', 'poses_dist.json', 'rebirth', None, 'act_GRAB', 'grab'),
    'vastatosaurus_rex': ('geometry_vrex', '4', 'VRexHarness', 'poses_vrex.json', 'male', False, 'act_ROAR', 'roar'),
    'indoraptor':        ('geometry_indoraptor', '4', 'IndoHarness', 'poses_indo.json', 'prototype', None, 'act_ROAR', 'roar'),
    'dilophosaurus':     ('geometry_dilophosaurus', '4', 'DiloHarness', 'poses_dilo.json', 'wild', None,
                          'frill_out,frill_display,spit_flared,frill_fold', 'frill_and_spit'),
    'oviraptor':         ('geometry_oviraptor', '4', 'OviHarness', 'poses_ovi.json', 'male', None,
                          'fan_out,threat_display,peck_fanned,fan_fold', 'threat_display'),
}
W, H = 560, 350          # GIF size
SS = 2                   # supersampling
YAW, PITCH = -0.62, 0.10
KEY = (255, 0, 255)      # render background, keyed out


def record(cls, seq):
    subprocess.run(['java', f'-Dseq={seq}', '-cp', 'out', f'harness.{cls}'], cwd=HARNESS, check=True,
                   stdout=subprocess.DEVNULL)


def load_model(geom, res):
    os.environ['PR_GEOM'] = geom; os.environ['PR_RES'] = res
    ns = {'__file__': os.path.join(GEN, 'build.py'), '__name__': 'build'}
    sys.path.insert(0, GEN)
    old = sys.argv; sys.argv = ['x', '/tmp/branding_tmp']
    with contextlib.redirect_stdout(io.StringIO()):
        exec(open(ns['__file__']).read().split('# ------------------------------------------------------------------ main')[0], ns)
    sys.argv = old
    for m in [m for m in sys.modules if m.startswith('geometry')]:
        del sys.modules[m]
    return ns


def mats_from(ns, pose):
    G = ns['G']; Mx = {}
    for p in G.PARTS:
        v = pose.get(p['name'])
        x, y, z, rx, ry, rz, sx, sy, sz = v if v else (*p['pivot'], *p['rot'], 1, 1, 1)
        L = np.eye(4); L[:3, :3] = ns['rot_zyx'](rx, ry, rz) @ np.diag([sx, sy, sz]); L[:3, 3] = (x, y, z)
        Mx[p['name']] = (Mx[p['parent']] @ L) if p['parent'] else L
    return Mx


def view():
    cy, sy, cp, sp = math.cos(YAW), math.sin(YAW), math.cos(PITCH), math.sin(PITCH)
    return np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])


def bounds(ns, Mx, only):
    V = view(); pts = []
    for c in ns['CUBES']:
        if only and c['part'] not in only: continue
        Mw = Mx[c['part']]
        for dx in (0, c['w']):
            for dy in (0, c['h']):
                for dz in (0, c['d']):
                    pts.append(V @ (Mw[:3, :3] @ np.array((c['x'] + dx, c['y'] + dy, c['z'] + dz), float) + Mw[:3, 3]))
    pts = np.array(pts)
    return pts[:, :2].min(0), pts[:, :2].max(0)


def backdrop():
    """A sunset card in the style of the logo: deep blue sky warming to an orange glow behind the animal,
    a dark jungle floor, a soft vignette."""
    y, x = np.mgrid[0:H * SS, 0:W * SS] / np.array([H * SS, W * SS])[:, None, None]
    stops = [(0.0, (20, 40, 86)), (0.45, (92, 86, 132)), (0.78, (236, 128, 62)), (0.8, (40, 52, 30)), (1.0, (16, 22, 12))]
    img = np.zeros((H * SS, W * SS, 3))
    for (t0, c0), (t1, c1) in zip(stops, stops[1:]):
        m = (y >= t0) & (y <= t1)
        t = ((y - t0) / (t1 - t0))[..., None]
        img = np.where(m[..., None], np.array(c0) * (1 - t) + np.array(c1) * t, img)
    sun = np.exp(-(((x - 0.5) / 0.3) ** 2 + ((y - 0.74) / 0.18) ** 2)) * (y < 0.8)
    img = img + np.array((255, 200, 110)) * (sun * 0.55)[..., None]
    v = np.clip(1 - 0.55 * ((x - 0.5) ** 2 + (y - 0.5) ** 2) * 2.2, 0, 1)
    return np.clip(img * v[..., None], 0, 255)


def frame(ns, tex, glow, Mx, only, fit, ground_y, bg):
    path = '/tmp/branding_frame.png'
    ns['world_mats'] = lambda pose=None, Mx=Mx: Mx
    S = max(W, H) * SS
    ns['render'](tex, glow, path, yaw=YAW, pitch=PITCH, size=S, pose={'_': 0}, only=only, bg=KEY, fit=fit)
    a = np.asarray(Image.open(path).convert('RGB')).astype(float)[:H * SS, :W * SS]
    mask = (np.abs(a - np.array(KEY)).sum(2) > 30).astype(float)
    out = bg.copy()
    # contact shadow under the feet
    yy, xx = np.mgrid[0:H * SS, 0:W * SS]
    cols = np.where(mask.any(0))[0]
    if len(cols):
        cx, half = (cols.min() + cols.max()) / 2, (cols.max() - cols.min()) / 2
        sh = np.exp(-(((xx - cx) / (half * 0.85 + 1)) ** 2 + ((yy - ground_y) / (12 * SS)) ** 2) * 2)
        out = out * (1 - 0.6 * sh[..., None])
    # warm sunset rim light on the upper edges
    m_img = Image.fromarray((mask * 255).astype(np.uint8))
    shifted = np.asarray(m_img.transform(m_img.size, Image.AFFINE, (1, 0, 3 * SS, 0, 1, 3 * SS)), float) / 255
    rim = np.clip(mask - shifted, 0, 1)
    rim = np.asarray(Image.fromarray((rim * 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(1.2 * SS)), float) / 255 * mask
    a = np.clip((a - 128) * 1.08 + 128 + 14, 0, 255)           # a touch more exposure and contrast
    body = a + np.array((255, 160, 70)) * (rim * 0.6)[..., None]
    out = out * (1 - mask[..., None]) + np.clip(body, 0, 255) * mask[..., None]
    im = Image.fromarray(out.astype(np.uint8)).resize((W, H), Image.LANCZOS)
    return im


def make(sp):
    geom, res, cls, posefile, skin, feather, move, label = ANIMALS[sp]
    record(cls, move)
    poses = json.load(open(os.path.join(HARNESS, posefile)))
    ns = load_model(geom, res)
    G = ns['G']
    only = None if feather is None or feather else [p['name'] for p in G.PARTS if p.get('group') != 'feather']
    tex_dir = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures', 'entity', sp)
    tex, glow = Image.open(f'{tex_dir}/{skin}.png'), Image.open(f'{tex_dir}/{skin}_glow.png')
    out_dir = os.path.join(ROOT, 'docs', 'images', sp, 'anim'); os.makedirs(out_dir, exist_ok=True)
    seq = []
    for mv in move.split(','):
        seq += sorted([k for k in poses if k.rsplit('_f', 1)[0] == mv and k.rsplit('_f', 1)[-1].isdigit()],
                      key=lambda k: int(k.rsplit('_f', 1)[1]))
    clips = {label: seq}
    run = sorted([k for k in poses if k.startswith('run_c')], key=lambda k: int(k[5:]))
    # one stride: from the first run frame to the frame that matches it best again
    def flat(k): return np.concatenate([np.array(v[3:6]) for v in poses[k].values()])
    f0 = flat(run[0]); dist = [np.abs(flat(k) - f0).sum() for k in run]
    period = min(range(8, len(run)), key=lambda i: dist[i])
    clips['run'] = run[:period]
    for name, keys in clips.items():
        mats = [mats_from(ns, poses[k]) for k in keys]
        lo = np.min([bounds(ns, m, only)[0] for m in mats], 0); hi = np.max([bounds(ns, m, only)[1] for m in mats], 0)
        # fit all frames: animal fills ~82 % of the card, standing on a ground line near the bottom
        sc = min((W * SS * 0.86) / (hi[0] - lo[0]), (H * SS * 0.80) / (hi[1] - lo[1]))
        off = np.array([(W * SS - (hi[0] - lo[0]) * sc) / 2 - lo[0] * sc, H * SS * 0.90 - hi[1] * sc])
        ground_y = H * SS * 0.90
        bg = backdrop()
        frames = [frame(ns, tex, glow, m, only, (sc, off), ground_y, bg) for m in mats]
        if name != 'run':      # hold the rest pose a moment so the loop breathes
            frames = [frames[0]] * 8 + frames + [frames[-1]] * 6
        pal = frames[len(frames) // 2].quantize(colors=255, method=Image.MEDIANCUT, dither=Image.NONE)
        q = [f.quantize(palette=pal, dither=Image.FLOYDSTEINBERG) for f in frames]
        path = os.path.join(out_dir, f'{name}.gif')
        q[0].save(path, save_all=True, append_images=q[1:], duration=50, loop=0, optimize=True, disposal=1)
        print(f'{sp}: {name}.gif  {len(frames)} frames  {os.path.getsize(path) // 1024} KB')


if __name__ == '__main__':
    for sp in (sys.argv[1:] or list(ANIMALS)):
        make(sp)
