"""Checks the mod's machine models (the generated Java, as LabModel plays it) against the DSL, re-runs the flaw
checks on the Java's own poses, and renders them.

    bash tools/anim_harness/run.sh            # (or just its LabMachineTest) writes tools/anim_harness/out/lab_poses.txt
    python3 tools/lab_art/lab_redesign/verify.py [--sheet out.png] [--views front,34,side,top] [--docs]

lab_poses.txt is what the Java (client/lab/LabModel playing the generated LabMachineModels) computes: every box's
corners and texture coordinates, every part's transform at 80 phases of the loop, the item anchors, status screens
and conditional parts. This script
  1. compares it with the DSL (source/dsl.py): box corners and part transforms at all 80 phases, visibility, every
     vertex's texture coordinate against the DSL renderer's box-UV sampling (render.sample), and the anchors /
     screens / conditional parts one by one;
  2. checks the texture conversion (export.convert_textures): the mod's skin lit + its glow added on top gives the
     DSL's shader (render.shade) for every texel, light level and alpha;
  3. re-runs the moving-part collision test of analyse.py on the Java's poses (every pair of boxes - and every item
     anchor - that move against each other, at the 80 phases; the designed contacts of machines.ALLOW excepted);
  4. renders the Java poses with the DSL renderer, the slots' items (the mod's item textures) and the status
     display: --sheet writes a sheet (rows: machines, columns: views x phases), --docs the docs images.
"""
import argparse
import math
import os
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'source'))
sys.path.insert(0, HERE)
import machines  # noqa: E402
import items as I  # noqa: E402
import preview as PV  # noqa: E402
import export as E  # noqa: E402
import analyse as A  # noqa: E402

ROOT = os.path.abspath(os.path.join(HERE, '..', '..', '..'))
POSES = os.path.join(ROOT, 'tools/anim_harness/out/lab_poses.txt')
NF = 80


def load_poses(path):
    data, cur = {}, None
    with open(path) as f:
        for line in f:
            t = line.split()
            if t[0] == 'model':
                cur = data[t[1]] = {'boxes': [], 'frames': [], 'parts': [], 'items': [], 'screens': [], 'showif': {}}
            elif t[0] == 'box':
                v = np.array(t[2:], float)
                cur['boxes'].append((int(t[2]), v[1:7], v[7:].reshape(6, 4, 5)))
            elif t[0] == 'item':
                cur['items'].append((t[1], int(t[2]), int(t[3]), np.array(t[4:12], float), tuple(int(x) for x in t[12:])))
            elif t[0] == 'screen':
                cur['screens'].append((int(t[1]), int(t[2]), np.array(t[3:8], float)))
            elif t[0] == 'showif':
                cur['showif'][int(t[1])] = int(t[2])
            elif t[0] == 'frame':
                cur['frames'].append([])
                cur['parts'].append([])
            elif t[0] == 'P':
                v = np.array(t[1:], float)
                cur['parts'][-1].append((v[0] > 0.5, v[1:10].reshape(3, 3), v[10:13]))
            else:
                v = np.array(t, float)
                cur['frames'][-1].append((v[0] > 0.5, v[1:10].reshape(3, 3), v[10:13]))
    return data


def expected_uv(b, face, pos):
    """the texture coordinate the DSL renderer samples at a point of a face (render.sample, unclipped)"""
    dx, dy, dz = b.size
    idx, idy, idz = (int(math.ceil(x - 1e-6)) for x in b.size)
    u0, v0 = b.uv
    lo, hi = b.lo, b.lo + b.size
    px, py, pz = pos
    f = ['west', 'north', 'east', 'south', 'up', 'down'][face]
    if f == 'north':
        a = (hi[0] - px) / dx; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz, v0 + idz, dx, dy
    elif f == 'south':
        a = (px - lo[0]) / dx; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz + idx + idz, v0 + idz, dx, dy
    elif f == 'west':
        a = (pz - lo[2]) / dz; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0, v0 + idz, dz, dy
    elif f == 'east':
        a = (hi[2] - pz) / dz; bb = (hi[1] - py) / dy; fu, fv, fw, fh = u0 + idz + idx, v0 + idz, dz, dy
    elif f == 'up':
        a = (hi[0] - px) / dx; bb = (hi[2] - pz) / dz; fu, fv, fw, fh = u0 + idz, v0, dx, dz
    else:
        a = (hi[0] - px) / dx; bb = (pz - lo[2]) / dz; fu, fv, fw, fh = u0 + idz + idx, v0, dx, dz
    return fu + a * fw, fv + bb * fh


def corners(lo, hi):
    return np.array([[x, y, z] for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])])


def check_numbers(variant, jm, model):
    """-> (worst corner, worst part transform, worst uv, visibility mismatches, anchor/screen mismatches)"""
    worst_c = worst_p = worst_uv = 0.0
    vis_bad = meta_bad = 0
    parts = list(model.parts())
    boxes = [(part, b) for part in parts for b in part.boxes]
    assert len(boxes) == len(jm['boxes']), (variant, len(boxes), len(jm['boxes']))
    for (part, b), (pas, bounds, verts) in zip(boxes, jm['boxes']):
        assert np.allclose(bounds[:3], b.lo, atol=1e-5) and np.allclose(bounds[3:] - bounds[:3], b.size, atol=1e-5)
        assert (pas & 3) == E.mat_pass(b.mat)
        for f in range(6):
            for c in range(4):
                x, y, z, u, v = verts[f, c]
                eu, ev = expected_uv(b, f, (x, y, z))
                worst_uv = max(worst_uv, abs(u * 128 - eu), abs(v * 128 - ev))
    for k in range(NF):
        tr = model.transforms(k / NF)
        for (part, b), (jvis, Aj, JT) in zip(boxes, jm['frames'][k]):
            M, T, S, vis = tr[id(part)]
            if vis != jvis:
                vis_bad += 1
                continue
            if not vis:
                continue
            c = corners(b.lo, b.lo + b.size)
            worst_c = max(worst_c, np.abs((T + (c * S) @ M.T) - (JT + c @ Aj.T)).max())
        for part, (jvis, Aj, JT) in zip(parts, jm['parts'][k]):
            M, T, S, vis = tr[id(part)]
            if vis != jvis:
                vis_bad += 1
            elif vis:
                worst_p = max(worst_p, np.abs(M * S - Aj).max(), np.abs(T - JT).max())
    index = {id(p): i for i, p in enumerate(parts)}
    anchors = [a for p in parts for a in p.anchors]
    if len(anchors) != len(jm['items']):
        meta_bad += 1
    for a, (name, pi, pose, d, slots) in zip(anchors, jm['items']):
        x, y, z = a.pos
        want = np.array([-x, y, z, -a.ry, a.tilt, -a.roll, a.size, a.bsize])
        if name != a.name or pi != index[id(a.part)] or pose != E.POSES[a.pose] or slots != a.slots or np.abs(d - want).max() > 1e-5:
            meta_bad += 1
    screens = [s for p in parts for s in p.screens]
    if len(screens) != len(jm['screens']):
        meta_bad += 1
    for s, (pi, lanes, d) in zip(screens, jm['screens']):
        if pi != index[id(s.part)] or lanes != s.lanes or np.abs(d - [-s.x0, s.y0, s.z, s.w, s.h]).max() > 1e-5:
            meta_bad += 1
    if {index[id(p)]: p.show_if for p in parts if p.show_if is not None} != jm['showif']:
        meta_bad += 1
    return worst_c, worst_p, worst_uv, vis_bad, meta_bad


def check_texture_conversion(at):
    """mod: skin' lit + glow' (fullbright, added) == DSL: shade(lit) blended with the texel's alpha"""
    skin, glow, g8 = E.convert_textures(at)
    sk = np.array(skin).astype(float)
    col = at.color.astype(float)
    gl = at.glow.astype(float)
    k = np.clip(gl.max(-1, keepdims=True) / 140.0, 0, 1)
    a = col[..., 3:4] / 255.0
    worst = 0.0
    for li in (0.5, 0.8, 1.0, 1.15):
        pkg = (col[..., :3] * li * (1 - k) + gl * k * 0.92 + gl * 0.06) * a
        mod = sk[..., :3] * li * a + g8
        worst = max(worst, np.abs(pkg - mod).max())
    return worst


def java_collisions(variant, jm, model):
    """analyse.py's moving-pair collision test (boxes and items) on the Java's poses"""
    parts = list(model.parts())
    boxes = [(part, b) for part in parts for b in part.boxes]
    found = set()
    for k in range(NF):
        obbs = []
        for (part, b), (vis, Aj, JT) in zip(boxes, jm['frames'][k]):
            if not vis:
                continue
            S = np.linalg.norm(Aj, axis=0)
            c, Ax, h = A.obb_of(b.lo, b.size, Aj / S, JT, S)
            obbs.append(A.OBB(c, Ax, h, b.name, b.mat, part, any(q.fx for q in A.chain(part)), 'box', b))
        for part, (vis, Aj, JT) in zip(parts, jm['parts'][k]):
            if not vis:
                continue
            S = np.linalg.norm(Aj, axis=0)
            for a in part.anchors:
                for block in ((True,) if a.pose == 'block' else (False, True) if any(s in A.BLOCK_SLOTS.get(variant, ()) for s in a.slots) else (False,)):
                    R, t = I.check_frame(a, block) if a.vol is not None else I.anchor_frame(a, block)
                    lo, size = I.check_volume(a, block)
                    M = Aj / S
                    c, Ax, h = A.obb_of(lo, size, M @ R, JT + M @ (t * S), S)
                    obbs.append(A.OBB(c, Ax, h, 'item:' + a.name, 'item', part, False, 'item', a))
        for i in range(len(obbs)):
            a = obbs[i]
            la, ha = A.aabb(a)
            for j in range(i + 1, len(obbs)):
                b = obbs[j]
                if a.fx or b.fx or a.mat in A.NONSOLID or b.mat in A.NONSOLID:
                    continue
                if a.kind == 'box' and b.kind == 'box' and A.rigid_root(a.part) is A.rigid_root(b.part):
                    continue
                if a.kind == 'item' and b.kind == 'item' and a.key is b.key:
                    continue
                if a.kind == 'item' and a.key.held and b.kind == 'box' and b.part in A.held_by(a.key.part) \
                        or b.kind == 'item' and b.key.held and a.kind == 'box' and a.part in A.held_by(b.key.part):
                    continue
                lb, hb = A.aabb(b)
                if np.any(la > hb) or np.any(lb > ha):
                    continue
                d = A.sat(a, b)
                if d <= A.DEPTH or a.mat in A.SHELL and A.inside(b, a) or b.mat in A.SHELL and A.inside(a, b):
                    continue
                if A.allowed(variant, a, b):
                    continue
                found.add(f'{a.part.name}/{a.name} x {b.part.name}/{b.name}')
    return sorted(found)


# ------------------------------------------------------------------------------------------------ renders

class JBox:
    __slots__ = ('lo', 'size', 'mat', 'uv', 'infl', 'name', 'opts')

    def __init__(self, b):
        self.lo, self.size, self.mat, self.uv, self.infl, self.name, self.opts = b.lo, b.size, b.mat, b.uv, 0.0, b.name, b.opts


def java_frame(variant, jm, model, atlas, k, yaw, pitch, slots, state, size):
    """the Java's pose k rendered with the DSL renderer, the items and the display (on the Java's part transforms)"""
    parts = list(model.parts())
    boxes = [(part, b) for part in parts for b in part.boxes]
    filled = set(slots)
    tr = {}
    for part, (vis, Aj, JT) in zip(parts, jm['parts'][k]):
        S = np.linalg.norm(Aj, axis=0)
        if part.show_if is not None and part.show_if not in filled:
            vis = False
        tr[id(part)] = (Aj / S, JT, S, vis)
    # conditional parts hide their children too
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
    return PV.compose(col, emit, cov, size)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--poses', default=POSES)
    ap.add_argument('--sheet', default=None)
    ap.add_argument('--views', default='front,34,34r,top')
    ap.add_argument('--phases', default='0,20,40')
    ap.add_argument('--docs', action='store_true')
    args = ap.parse_args()
    poses = load_poses(args.poses)
    ok = True
    rows = {}
    print(f'{"model":12s} {"corners":>9s} {"parts":>9s} {"uv":>9s} {"vis":>4s} {"meta":>4s} {"tex":>6s} {"collisions":>10s}')
    for variant, name, method, kind, desc in E.VARIANTS:
        model, at = E.build(variant)
        jm = poses[name]
        wc, wp, wuv, vbad, mbad = check_numbers(variant, jm, model)
        tex = check_texture_conversion(at)
        col = java_collisions(variant, jm, model)
        print(f'{variant:12s} {wc:9.1e} {wp:9.1e} {wuv:9.1e} {vbad:4d} {mbad:4d} {tex:6.2f} {len(col):10d}', flush=True)
        for c in col:
            print('   collision:', c)
        ok &= wc < 1e-3 and wp < 1e-3 and wuv < 1e-3 and vbad == 0 and mbad == 0 and tex <= 1.0 and not col
        if args.sheet or args.docs:
            slots = machines.SAMPLE_SLOTS.get(variant, {})
            state = {'lamp': 'working', 'done': True}
            row = []
            for v in args.views.split(','):
                for k in (int(x) for x in args.phases.split(',')):
                    row.append(java_frame(variant, jm, model, at, k, *PV.VIEWS[v], slots, state, 220))
            rows[variant] = row
    print('columns: corners / parts = largest difference Java vs DSL over every box corner / part transform and the 80 '
          'phases (px); uv = largest texture coordinate difference vs render.sample (texels); vis = visibility '
          'mismatches; meta = item anchor / screen / conditional-part mismatches; tex = largest skin+glow vs shader '
          'difference (0..255); collisions = moving boxes or items passing into each other on the Java poses')
    if args.sheet and rows:
        t = 220
        cols = max(len(r) for r in rows.values())
        sheet = Image.new('RGB', (cols * t, len(rows) * t))
        for y, r in enumerate(rows.values()):
            for x, im in enumerate(r):
                sheet.paste(im, (x * t, y * t))
        sheet.save(args.sheet, optimize=True)
        print('wrote', args.sheet)
    if args.docs:
        write_docs(poses)
    if not ok:
        print('MISMATCH')
        sys.exit(1)
    print('OK: the Java models match the DSL and pass the collision test')


TITLES = {'extractor': ('DNA EXTRACTOR', 'Amber specimen drill'), 'sequencer': ('DNA SEQUENCER', 'Triple-helix read columns'),
          'combinator': ('DNA COMBINATOR', 'Twin-tank fusion core'), 'hybridizer': ('DNA HYBRIDIZER', 'Gimbal fusion core'),
          'synthesizer': ('DNA SYNTHESIZER', 'Nucleotide brewing vat'), 'embryonic': ('EMBRYONIC MACHINE', 'Long-neck micro-injector'),
          'calcifier': ('CALCIFICATION MACHINE', 'Talon cradle'), 'incubator': ('INCUBATOR', 'Rib-cage hatchery, egg turner')}


def write_docs(poses):
    """docs/images/lab/machines.png (the eight models with items, working, 3/4 view, captioned) and animations.png
    (four machines at four phases of the loop)"""
    from PIL import ImageDraw, ImageFont
    out = os.path.join(ROOT, 'docs/images/lab')
    t = 300
    sheet = Image.new('RGB', (4 * t, 2 * t))
    d = ImageDraw.Draw(sheet)
    try:
        f1 = ImageFont.truetype('/usr/share/fonts/truetype/google-fonts/Poppins-Bold.ttf', 15)
        f2 = ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf', 10)
    except OSError:
        f1 = f2 = ImageFont.load_default()
    for i, (variant, name, *_r) in enumerate(E.VARIANTS):
        model, at = E.build(variant)
        im = java_frame(variant, poses[name], model, at, 24, *PV.VIEWS['34'], machines.SAMPLE_SLOTS[variant],
                        {'lamp': 'working', 'done': i % 2 == 0}, t)
        sheet.paste(im, ((i % 4) * t, (i // 4) * t))
        x0, y0 = (i % 4) * t + 10, (i // 4) * t + 8
        d.text((x0, y0), TITLES[variant][0], font=f1, fill=(236, 244, 240))
        d.text((x0 + 1, y0 + 20), TITLES[variant][1], font=f2, fill=(150, 220, 210))
    sheet.save(os.path.join(out, 'machines.png'), optimize=True)
    pick = ['extractor', 'synthesizer', 'embryonic', 'incubator']
    ks = [0, 20, 40, 60]
    t = 160
    strip = Image.new('RGB', (len(ks) * t, len(pick) * t))
    for r, variant in enumerate(pick):
        name = dict((v[0], v[1]) for v in E.VARIANTS)[variant]
        model, at = E.build(variant)
        for c, k in enumerate(ks):
            strip.paste(java_frame(variant, poses[name], model, at, k, *PV.VIEWS['34'], machines.SAMPLE_SLOTS[variant],
                                   {'lamp': 'working', 'done': False}, t), (c * t, r * t))
    strip.save(os.path.join(out, 'animations.png'), optimize=True)
    print('wrote docs/images/lab/machines.png and animations.png')


if __name__ == '__main__':
    main()
