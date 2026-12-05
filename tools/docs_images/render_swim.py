"""Renders the SWIMMING poses (tools/anim_harness SwimHarness -> poses_swim_<animal>.json) at the water line, to check
the swim animation by eye: the parts under the surface are tinted water-blue and the surface is drawn as a line, at the
height the animal really floats at in game (SwimProfile.waterlinePx; read from SwimProfile.java). Also prints, for the
swimming pose, how high the back, the eyes and the nostrils sit above the surface (model units) - the numbers the
waterline was picked from (the back awash, the nostrils out).

usage (from the repo root, after tools/anim_harness/run.sh):
    python tools/docs_images/render_swim.py spinosaurus            # build/docs_images/spinosaurus/swim/*.png (not committed)
    python tools/docs_images/render_swim.py all                    # every animal in the table
    python tools/docs_images/render_swim.py baryonyx --out /tmp/x  # somewhere else
"""
import os, sys, re, json, math, subprocess
ROOT = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..'))
# animal: (geometry module, texture variant, harness poses name, SwimProfile constant or None = vanilla float)
SPECIES = {
    'spinosaurus':      ('geometry_spinosaurus', 'isla_sorna', 'spino', 'SPINOSAURUS'),
    'baryonyx':         ('geometry_baryonyx', 'fallen_kingdom', 'baryonyx', 'BARYONYX'),
    'suchomimus':       ('geometry_suchomimus', 'chaos_theory', 'suchomimus', 'SUCHOMIMUS'),
    'ceratosaurus':     ('geometry_ceratosaurus', 'fallen_kingdom', 'ceratosaurus', 'CERATOSAURUS'),
    'tyrannosaurus_rex': ('geometry_trex', 'classic', 'trex', 'TYRANNOSAURUS'),
    'indominus_rex':    ('geometry', 'classic_white', 'indominus', None),
    'compsognathus':    ('geometry_compsognathus', 'lost_world', 'compy', None),
    'gallimimus':       ('geometry_gallimimus', 'nublar', 'gallimimus', None),
    'parasaurolophus':  ('geometry_parasaurolophus', 'isla_sorna', 'para', 'PARASAUROLOPHUS'),
    'corythosaurus':    ('geometry_corythosaurus', 'isla_sorna', 'cory', 'CORYTHOSAURUS'),
    'edmontosaurus':    ('geometry_edmontosaurus', 'evolution', 'edmonto', 'EDMONTOSAURUS'),
    'lambeosaurus':     ('geometry_lambeosaurus', 'isla_sorna', 'lambeo', 'LAMBEOSAURUS'),
    'brachiosaurus':    ('geometry_brachiosaurus', 'nublar', 'brachio', 'BRACHIOSAURUS'),
    'diplodocus':       ('geometry_diplodocus', 'titans', 'diplo', 'DIPLODOCUS'),
    'apatosaurus':      ('geometry_apatosaurus', 'jurassic_world', 'apato', 'APATOSAURUS'),
    'mamenchisaurus':   ('geometry_mamenchisaurus', 'sorna', 'mamen', 'MAMENCHISAURUS'),
    'camarasaurus':     ('geometry_camarasaurus', 'evolution', 'camara', 'CAMARASAURUS'),
    'nigersaurus':      ('geometry_nigersaurus', 'evolution', 'niger', 'NIGERSAURUS'),
    'dreadnoughtus':    ('geometry_dreadnoughtus', 'dominion', 'dread', 'DREADNOUGHTUS'),
    'triceratops':      ('geometry_triceratops', 'nublar', 'trike', None),
    'stegosaurus':      ('geometry_stegosaurus', 'sorna', 'stego', None),
    'ankylosaurus':     ('geometry_ankylosaurus', 'nublar', 'anky', None),
    'protoceratops':    ('geometry_protoceratops', 'flaming_cliffs', 'proto', None),
    'smilodon':         ('geometry_smilodon', 'diego', 'smilo', 'SMILODON'),
    'hyaenodon':        ('geometry_hyaenodon', 'land_of_giants', 'hyaeno', 'HYAENODON'),
    'postosuchus':      ('geometry_postosuchus', 'new_blood', 'posto', 'POSTOSUCHUS'),
    'dimetrodon':       ('geometry_dimetrodon', 'dominion', 'dimetro', 'DIMETRODON'),
    'deinosuchus':      ('geometry_deinosuchus', 'olive', 'deinosuchus', 'DEINOSUCHUS'),
    'beelzebufo':       ('geometry_beelzebufo', 'ceratophrys', 'beelz', 'BEELZEBUFO'),
    'zhenyuanopterus':  ('geometry_zhenyuanopterus', 'jehol', 'zhen', 'ZHENYUANOPTERUS'),
}
# (pose, file name, yaw, pitch)
SHOTS = [('swim_cruise', 'cruise_side', -1.5708, 0.05), ('swim_cruise', 'cruise_34', -0.75, 0.30),
         ('swim_cruise', 'cruise_front', -0.15, 0.12), ('swim_cruise_c6', 'stroke_a', -1.5708, 0.05),
         ('swim_cruise_c12', 'stroke_b', -1.5708, 0.05), ('swim_tread', 'tread', -0.9, 0.2),
         ('swim_turn_right', 'turn', -0.2, 1.1), ('swim_fast', 'fast', -1.0, 0.25), ('swim_dive', 'dive', -1.5708, 0.05),
         ('swim_glide', 'glide', -1.0, 0.25), ('swim_glide_c8', 'glide_top', 0.0, 1.45), ('wade', 'wade', -1.0, 0.15),
         ('haul', 'haul', -1.5708, 0.05)]


def waterlines():
    src = open(os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/entity/swim/SwimProfile.java')).read()
    out = {}
    for name, args in re.findall(r'public static final SwimProfile (\w+) = new SwimProfile\(([^)]*)\)', src):
        out[name] = float(args.split(',')[3].strip().rstrip('F'))
    for name, px in re.findall(r'public static final SwimProfile (\w+) = \w+\.withWaterline\(([\d.]+)F\)', src):
        out[name] = float(px)
    return out


def main():
    args = sys.argv[1:]
    sp = args[0]
    outd = args[args.index('--out') + 1] if '--out' in args else None
    if sp == 'all':
        for k in SPECIES:
            subprocess.check_call([sys.executable, os.path.abspath(__file__), k] + (['--out', os.path.join(outd, k)] if outd else []))
        return
    geom, variant, harness, profile = SPECIES[sp]
    wl = waterlines().get(profile) if profile else None
    os.environ['PR_GEOM'] = geom
    os.environ['PR_RES'] = '4'
    here = os.path.join(ROOT, 'tools', 'model_generator')
    sys.argv = ['x', os.path.join(os.environ.get('TMPDIR', '/tmp'), 'docs_tmp')]
    sys.path.insert(0, here)
    import io, contextlib
    g = {'__file__': here + '/build.py', '__name__': 'swimrender'}
    with contextlib.redirect_stdout(io.StringIO()):
        exec(open(here + '/build.py').read().split('# ------------------------------------------------------------------ main')[0], g)
    import numpy as np
    from PIL import Image, ImageDraw
    G = g['G']
    poses = json.load(open(os.path.join(ROOT, 'tools', 'anim_harness', f'poses_swim_{harness}.json')))
    tex_dir = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn/textures/entity', sp)
    TX = np.asarray(Image.open(f'{tex_dir}/{variant}.png').convert('RGB'), float)
    feather_parts = [p['name'] for p in G.PARTS if p.get('group') == 'feather']

    def mats(pose):
        Mx = {}
        for p in G.PARTS:
            v = pose.get(p['name'])
            x, y, z, rx, ry, rz, sx, sy, sz = v if v else (*p['pivot'], *p['rot'], 1, 1, 1)
            L = np.eye(4); L[:3, :3] = g['rot_zyx'](rx, ry, rz) @ np.diag([sx, sy, sz]); L[:3, 3] = (x, y, z)
            Mx[p['name']] = (Mx[p['parent']] @ L) if p['parent'] else L
        return Mx

    def heights(Mx):
        """Height above the feet (model units) of the highest point of the back, of the eyes and of the nostrils."""
        res = {}
        for c in g['CUBES']:
            part = next(p for p in G.PARTS if p['name'] == c['part'])
            region = part['region']
            Mw = Mx[c['part']]
            for dx in (0, c['w']):
                for dy in (0, c['h']):
                    for dz in (0, c['d']):
                        y = (Mw[:3, :3] @ np.array([c['x'] + dx, c['y'] + dy, c['z'] + dz]) + Mw[:3, 3])[1]
                        key = 'back' if c['part'] in ('hips', 'body', 'ribcage') else 'head' if region == 'head' else None
                        if 'nostril' in c['part']: key = 'nostril'
                        if 'eye' in c['part'].lower() and 'lid' not in c['part'].lower(): key = 'eye'
                        if key: res[key] = max(res.get(key, -1e9), 24.0 - y)
        return res

    sink = float(poses.pop('_sink', 0.0))               # (the harness sinks the model this far while swimming)
    if wl is None:
        # vanilla's float: the water at 0.45 x the hitbox height, in model units - not known here: draw it at the hips
        wl = 0.55 * (24.0 - poses['swim_cruise']['hips'][1]) if 'swim_cruise' in poses else 30.0
    yw = 24.0 - wl + sink                              # the surface, in model y (down)
    for pn in ('swim_cruise', 'swim_tread', 'swim_fast'):
        if pn in poses:
            h = heights(mats(poses[pn]))
            print(f'{sp} {pn}: above the surface (model units) ' + ', '.join(f'{k} {v - (24.0 - yw):+.1f}' for k, v in sorted(h.items()))
                  + f'  [waterline {wl:.1f}]')
    od = outd or os.path.join(ROOT, 'build', 'docs_images', sp, 'swim')
    os.makedirs(od, exist_ok=True)
    shots = list(SHOTS)
    if '--strip' in args:                       # one stroke cycle, frame by frame (side view): <cycle>_strip.png
        cyc = args[args.index('--strip') + 1]
        frames = [k for k in poses if k.startswith(cyc + '_c')]
        top = '--top' in args
        shots = [(k, f'strip_{i:02d}', 0.0 if top else -1.5708, 1.45 if top else 0.05) for i, k in enumerate(sorted(frames, key=lambda k: int(k.split('_c')[-1])))]
    for pose_name, fn, yaw, pitch in shots:
        if pose_name not in poses: continue
        Mx = mats(poses[pose_name])
        render(g, np, Image, ImageDraw, TX, Mx, f'{od}/{fn}.png', yaw, pitch, yw, skip=set(feather_parts))
    if '--strip' in args:
        ims = [Image.open(f'{od}/{fn}.png').convert('RGB').resize((240, 240)) for _, fn, _, _ in shots[::2]]
        strip = Image.new('RGB', (240 * min(6, len(ims)), 240 * ((len(ims) + 5) // 6)), (255, 255, 255))
        for i, im in enumerate(ims): strip.paste(im, ((i % 6) * 240, (i // 6) * 240))
        strip.save(f'{od}/strip.png')
    print('done', sp, '->', od)


def render(g, np, Image, ImageDraw, TX, Mp, path, yaw, pitch, yw, size=700, skip=()):
    """build.py's render(), plus: what lies below the surface (model y > yw) tinted water-blue, and the surface drawn."""
    cy, sy, cp, spn = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    V = np.array([[1, 0, 0], [0, cp, -spn], [0, spn, cp]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    light = np.array([-0.35, -0.85, -0.4]); light /= np.linalg.norm(light)
    faces = []
    for c in g['CUBES']:
        if c['part'] in skip: continue
        Mw = Mp[c['part']]
        for f in g['FACES']:
            u0, v0, fw, fh, O, ds, dt, n = g['face_geom'](c, f)
            Nw = Mw[:3, :3] @ np.array(n, float)
            if (V @ Nw)[2] > -1e-4: continue
            Ow = Mw[:3, :3] @ np.array(O, float) + Mw[:3, 3]
            Sw = Mw[:3, :3] @ (np.array(ds, float) * fw); Tw = Mw[:3, :3] @ (np.array(dt, float) * fh)
            lam = 0.55 + 0.45 * max(0, -float(Nw @ light))
            faces.append((V @ Ow, V @ Sw, V @ Tw, Ow[1], Sw[1], Tw[1], u0, v0, fw, fh, lam))
    pts = np.array([f[0] for f in faces] + [f[0] + f[1] + f[2] for f in faces])
    mn, mx = pts[:, :2].min(0), pts[:, :2].max(0)
    sc = (size - 80) / max(mx - mn); off = (size - (mx - mn) * sc) / 2 - mn * sc
    img = np.zeros((size, size, 3)); img[:] = (214, 216, 220)
    zb = np.full((size, size), np.inf)
    KX, KY = TX.shape[1] / g['TEX_W'], TX.shape[0] / g['TEX_H']   # texels per unit of the shipped PNG: sample by UV
    water = np.array([40.0, 110.0, 150.0])
    for O, S, Tv, oy, syw, tyw, u0, v0, fw, fh, lam in faces:
        o = O[:2] * sc + off; s2 = S[:2] * sc; t2 = Tv[:2] * sc
        quad = np.array([o, o + s2, o + s2 + t2, o + t2])
        x0, y0 = np.floor(quad.min(0)).astype(int); x1, y1 = np.ceil(quad.max(0)).astype(int)
        x0, y0 = max(x0, 0), max(y0, 0); x1, y1 = min(x1, size - 1), min(y1, size - 1)
        if x1 < x0 or y1 < y0: continue
        A = np.array([[s2[0], t2[0]], [s2[1], t2[1]]])
        if abs(np.linalg.det(A)) < 1e-9: continue
        Ai = np.linalg.inv(A)
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        dx, dy = gx - o[0], gy - o[1]
        a = Ai[0, 0] * dx + Ai[0, 1] * dy; b = Ai[1, 0] * dx + Ai[1, 1] * dy
        ins = (a >= 0) & (a <= 1) & (b >= 0) & (b <= 1)
        if not ins.any(): continue
        a, b = a[ins], b[ins]; X = gx[ins].astype(int); Y = gy[ins].astype(int)
        z = O[2] + a * S[2] + b * Tv[2]
        nearer = z < zb[Y, X]
        if not nearer.any(): continue
        X, Y, z, a, b = X[nearer], Y[nearer], z[nearer], a[nearer], b[nearer]
        tu = np.clip(((u0 + a * fw) * KX).astype(int), 0, TX.shape[1] - 1)
        tv = np.clip(((v0 + b * fh) * KY).astype(int), 0, TX.shape[0] - 1)
        cc = TX[tv, tu] * lam
        wy = oy + a * syw + b * tyw
        under = (wy > yw)[:, None]
        cc = np.where(under, cc * 0.35 + water * 0.65, cc)
        zb[Y, X] = z; img[Y, X] = np.clip(cc, 0, 255)
    out = Image.fromarray(img.astype(np.uint8))
    d = ImageDraw.Draw(out)
    # the surface: the outline of a big square of water at the waterline, seen from the camera
    span = float(max(mx - mn)) / sc * 0.6 + 40.0
    corners = [V @ np.array([x, yw, z]) for x, z in ((-span, -span), (span, -span), (span, span), (-span, span))]
    poly = [tuple(c[:2] * sc + off) for c in corners]
    d.line(poly + [poly[0]], fill=(30, 90, 140), width=2)
    if abs(pitch) < 0.2:
        ys = int((V @ np.array([0.0, yw, 0.0]))[1] * sc + off[1])
        d.line([(0, ys), (size, ys)], fill=(30, 90, 140), width=1)
    out.save(path)


if __name__ == '__main__':
    main()
