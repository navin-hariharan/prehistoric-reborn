"""Flaw checks of the lab machine models (the DSL in source/machines.py), over the whole animation loop:

    python3 tools/lab_art/lab_redesign/analyse.py [names...] [--phases 120] [--quiet]

  a  FLOATING      every box is joined (touching or overlapping, gap <= 0.02 px) through other boxes to the plinth,
                   at every phase; effect parts (Part.fx: light rings, bubbles, packets, dust) are exempt
  b  COLLISION     no moving box (or item) passes into another box while the parts move: oriented-box separating-axis
                   test of every pair whose relative pose changes, at every phase (deeper than 0.03 px = a collision);
                   glass is a thin shell (a box inside a glass box is fine, one crossing its walls is not); liquids
                   may hold moving parts (impellers, bubbles); the designed contacts of machines.ALLOW are listed
  c  TEXTURE       z-fighting (two faces in one plane, facing the same way, overlapping), atlas slots inside the
                   texture and not overlapping, every face 1 texel per px (no stretched faces: scale motions only on
                   liquids and lights), solid faces fully opaque
  d  PHYSICS       liquids stay inside their glass, every turning part has material at its pivot on both sides (an
                   axle, a hinge, a bearing), sliding parts stay on their rails (= a)
  e  FOOTPRINT     everything inside the block (x, z in [-8, 8] px) and under 1.4 blocks (22.4 px), at every phase
  f  ITEMS         each slot's item has room (it touches its support, does not pass into anything, stays in the
                   footprint) at every phase; displays have room for their bars and lamps
Exit code 1 if anything is found (other than the listed designed contacts)."""
import argparse
import math
import os
import sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.join(HERE, 'source'))
import machines  # noqa: E402
import items as I  # noqa: E402
import paint  # noqa: E402
from dsl import Model  # noqa: E402

TOUCH = 0.02          # gap that still counts as touching (px)
DEPTH = 0.03          # penetration that counts as a collision (px)
HEIGHT = 22.4
NONSOLID = {'liquid'}
SHELL = {'glass'}
STRETCH_OK = {'liquid', 'led', 'ember'}


# ------------------------------------------------------------------------------------------------ geometry

class OBB:
    __slots__ = ('c', 'A', 'h', 'name', 'mat', 'part', 'fx', 'kind', 'key')

    def __init__(self, c, A, h, name, mat, part, fx, kind='box', key=None):
        self.c, self.A, self.h, self.name, self.mat, self.part, self.fx, self.kind, self.key = c, A, h, name, mat, part, fx, kind, key

    def corners(self):
        s = np.array([[x, y, z] for x in (-1, 1) for y in (-1, 1) for z in (-1, 1)], float)
        return self.c + (s * self.h) @ self.A.T


def obb_of(lo, size, M, T, S):
    A = M.copy()
    h = np.abs(size * S) / 2
    c = T + M @ ((lo + size / 2) * S)
    return c, A, h


def sat(a, b):
    """-> overlap depth (> 0: they overlap by that much along the best axis; <= 0: separated, -value is a lower
    bound of the gap)"""
    axes = [a.A[:, i] for i in range(3)] + [b.A[:, i] for i in range(3)]
    for i in range(3):
        for j in range(3):
            v = np.cross(a.A[:, i], b.A[:, j])
            n = np.linalg.norm(v)
            if n > 1e-6:
                axes.append(v / n)
    d = b.c - a.c
    best = 1e9
    for L in axes:
        ra = np.sum(a.h * np.abs(a.A.T @ L))
        rb = np.sum(b.h * np.abs(b.A.T @ L))
        ov = ra + rb - abs(d @ L)
        if ov < best:
            best = ov
            if best < -1.0:
                return best
    return best


def inside(a, g, tol=0.02):
    """all of a's corners inside box g"""
    q = (a.corners() - g.c) @ g.A
    return bool(np.all(np.abs(q) <= g.h + tol))


def aabb(o):
    e = np.abs(o.A) @ o.h
    return o.c - e, o.c + e


# ------------------------------------------------------------------------------------------------ the model at a phase

def item_obbs(model, tr):
    out = []
    for part in model.parts():
        M, T, S, vis = tr[id(part)]
        if not vis:
            continue
        for a in part.anchors:
            for block in ((True,) if a.pose == 'block' else (False, True) if a.bsize and any(s in BLOCK_SLOTS.get(model.name, ()) for s in a.slots) else (False,)):
                R, t = I.check_frame(a, block) if a.vol is not None else I.anchor_frame(a, block)
                lo, size = I.check_volume(a, block)
                c, A, h = obb_of(lo, size, M @ R, T + M @ (t * S), S)
                out.append(OBB(c, A, h, 'item:' + a.name + ('/block' if block else ''), 'item', part, False, 'item', a))
    return out


# slots that may hold a block item (a dinosaur egg) in each machine: their anchors are checked for both shapes
BLOCK_SLOTS = {'calcifier': (2,), 'incubator': (0, 1, 2, 3, 4)}


def boxes_at(model, p):
    tr = model.transforms(p)
    out = []
    for part in model.parts():
        M, T, S, vis = tr[id(part)]
        if not vis:
            continue
        fx = any(q.fx for q in chain(part))
        for b in part.boxes:
            c, A, h = obb_of(b.lo, b.size, M, T, S)
            out.append(OBB(c, A, h, b.name, b.mat, part, fx, 'box', b))
    return out, item_obbs(model, tr), tr


def held_by(part):
    """the parts whose boxes may grip a held item: its own part and its ancestors up to the nearest moving one"""
    out = []
    for q in chain(part):
        out.append(q)
        if q.anims:
            break
    return out


def chain(part):
    while part is not None:
        yield part
        part = part.parent


def moving(part):
    return any(q.anims for q in chain(part))


def rigid_root(part):
    """the nearest ancestor (or itself) that moves relative to its parent, or None (static)"""
    for q in chain(part):
        if q.anims:
            return q
    return None


# ------------------------------------------------------------------------------------------------ checks

def use_reference():
    """swap in the original package's machines (reference/source/machines.py + kit.py, run on the v2 DSL core)"""
    import importlib.util
    global machines
    ref = os.path.join(HERE, 'reference', 'source')
    for mod in ('kit', 'machines'):
        spec = importlib.util.spec_from_file_location(mod, os.path.join(ref, mod + '.py'))
        m = importlib.util.module_from_spec(spec)
        sys.modules[mod] = m
        spec.loader.exec_module(m)
    machines = sys.modules['machines']
    machines.ALLOW = {}
    machines.MODELS = ['extractor', 'sequencer', 'combinator', 'hybridizer', 'synthesizer', 'embryonic', 'embryonic_petri',
                       'embryonic_tubes', 'embryonic_full', 'calcifier', 'calcifier_egg', 'incubator']


def allowed(model_name, a, b):
    names = {a.name.split(':')[-1].split('/')[0], b.name.split(':')[-1].split('/')[0]}
    for x, y in machines.ALLOW.get(model_name, []):
        if {x, y} == names or (x == y and names == {x}):
            return (x, y)
    return None


def analyse(name, nph=120, verbose=True):
    model = Model(name, getattr(machines, name)())
    atlas = paint.build_atlas(model, 128)
    find = {k: [] for k in 'abcdef'}
    contacts = {}

    keys = set()

    def add(k, msg):
        base = msg.split(' (phase')[0]
        key = (k, base.rsplit(': ', 1)[0] if ' px deep' in base else base)
        if key not in keys:
            keys.add(key)
            find[k].append(msg)

    phases = [i / nph for i in range(nph)]
    first = None
    for p in phases:
        boxes, items, tr = boxes_at(model, p)
        if first is None:
            first = (boxes, items, tr)
        allb = boxes + items
        n = len(boxes)
        lo_hi = [aabb(o) for o in allb]
        # ---- e: footprint
        for o, (lo, hi) in zip(allb, lo_hi):
            if o.mat == 'glowrect':
                continue
            if lo[0] < -8 - 1e-6 or hi[0] > 8 + 1e-6 or lo[2] < -8 - 1e-6 or hi[2] > 8 + 1e-6 or lo[1] < -1e-6 or hi[1] > HEIGHT + 1e-6:
                add('e', f'{o.part.name}/{o.name} outside the block: x {-hi[0]:.2f}..{-lo[0]:.2f}, y {lo[1]:.2f}..{hi[1]:.2f}, z {lo[2]:.2f}..{hi[2]:.2f} (phase {p:.3f})')
        # ---- a: floating (union-find over touching boxes)
        par = list(range(n))

        def f(i):
            while par[i] != i:
                par[i] = par[par[i]]
                i = par[i]
            return i
        for i in range(n):
            for j in range(i + 1, n):
                li, hi_ = lo_hi[i]
                lj, hj = lo_hi[j]
                if np.any(li > hj + TOUCH) or np.any(lj > hi_ + TOUCH):
                    continue
                if f(i) == f(j):
                    continue
                if sat(boxes[i], boxes[j]) >= -TOUCH:
                    par[f(i)] = f(j)
        ground = {f(i) for i in range(n) if lo_hi[i][0][1] <= 0.01}
        for i in range(n):
            if not boxes[i].fx and f(i) not in ground:
                add('a', f'{boxes[i].part.name}/{boxes[i].name} is not joined to the plinth (phase {p:.3f})')
        # ---- b / f: collisions of moving pairs (and items against everything)
        for i in range(len(allb)):
            a = allb[i]
            for j in range(i + 1, len(allb)):
                b = allb[j]
                if a.fx or b.fx:
                    continue
                if a.kind == 'box' and b.kind == 'box':
                    if rigid_root(a.part) is rigid_root(b.part):
                        continue                       # no relative motion
                if a.kind == 'item' and b.kind == 'item' and a.key is b.key:
                    continue
                if a.kind == 'item' and a.key.held and b.kind == 'box' and b.part in held_by(a.key.part) \
                        or b.kind == 'item' and b.key.held and a.kind == 'box' and a.part in held_by(b.key.part):
                    continue                           # an item gripped by its clamp
                if a.mat in NONSOLID or b.mat in NONSOLID:
                    continue
                li, hi_ = lo_hi[i]
                lj, hj = lo_hi[j]
                if np.any(li > hj) or np.any(lj > hi_):
                    continue
                d = sat(a, b)
                if d <= DEPTH:
                    continue
                if a.mat in SHELL and inside(b, a) or b.mat in SHELL and inside(a, b):
                    continue
                al = allowed(name, a, b)
                tag = f'{a.part.name}/{a.name} x {b.part.name}/{b.name}'
                if al:
                    k = (al, tag)
                    contacts[k] = max(contacts.get(k, 0.0), d)
                    continue
                if a.kind == 'box' and b.kind == 'box':
                    add('b', f'{tag}: {d:.2f} px deep (phase {p:.3f})')
                else:
                    add('f', f'{tag}: {d:.2f} px deep (phase {p:.3f})')
        # ---- b: nothing (static either) passes through a glass pane (except the case's own posts and frame)
        if p == 0.0:
            for g in boxes:
                if g.mat != 'glass':
                    continue
                for o in boxes:
                    if o is g or o.fx or o.mat in NONSOLID or o.mat == 'glass' and o.part is g.part:
                        continue
                    if o.part is g.part and o.name in ('post', 'frame', 'ring', 'grommet'):
                        continue
                    if rigid_root(o.part) is not rigid_root(g.part):
                        continue                    # moving boxes: the collision test above
                    d = sat(o, g)
                    if d > DEPTH and not inside(o, g):
                        add('b', f'{o.part.name}/{o.name} passes through the glass {g.part.name}/{g.name}: {d:.2f} px deep (static)')
        # ---- f: items rest on something
        for it in items:
            ok = False
            for o in boxes:
                if it.key.held and o.part in held_by(it.key.part):
                    if sat(it, o) >= -0.06:
                        ok = True
                        break
                if o.fx or o.mat in NONSOLID:
                    continue
                d = sat(it, o)
                if d >= -0.06:
                    ok = True
                    break
            if not ok:
                add('f', f'{it.name} does not rest on anything (phase {p:.3f})')
        # ---- d: liquids inside their glass
        for o in boxes:
            if o.mat != 'liquid' or o.fx:
                continue
            glass = None
            for q in chain(o.part):
                gl = [g for g in boxes if g.mat == 'glass' and g.part is q]
                if gl:
                    glass = gl
                    break
            if glass is None:
                add('d', f'{o.part.name}/{o.name}: a liquid with no glass around it')
                continue
            lo = np.min([aabb(g)[0] for g in glass], 0)
            hi = np.max([aabb(g)[1] for g in glass], 0)
            l2, h2 = aabb(o)
            if np.any(l2 < lo - 1e-3) or np.any(h2 > hi + 1e-3):
                add('d', f'{o.part.name}/{o.name}: liquid outside its glass (phase {p:.3f}): {np.round(l2, 2)}..{np.round(h2, 2)} vs {np.round(lo, 2)}..{np.round(hi, 2)}')
    # ---- d: pivots of turning parts: material of the part and of its parent on the turning axis near the pivot
    #      (an axle through a bearing, a tongue between a fork's cheeks, a hinge barrel)
    boxes, items, tr = first
    for part in model.parts():
        axes = sorted({ax for k, ax, _ in part.anims if k == 'rot'})
        if not axes or part.fx:
            continue
        M, T, S, vis = tr[id(part)]
        own = [o for o in boxes if part in chain(o.part)]
        par_ = [o for o in boxes if part not in chain(o.part) and o.part in chain(part.parent)]
        for ax in axes:
            u = M[:, ax]
            pts = [T + u * t for t in np.linspace(-4.0, 4.0, 81)]

            def hit(lst, tol):
                for o in lst:
                    for pt in pts:
                        q = (pt - o.c) @ o.A
                        if np.all(np.abs(q) <= o.h + tol):
                            return True
                return False
            if not hit(own, 0.3):
                add('d', f'{part.name} turns about an axis with nothing of it there (no axle / tongue / hinge on the part)')
            if not hit(par_, 0.05):
                add('d', f'{part.name} turns about an axis its parent has nothing on (no bearing / fork / hinge barrel)')
    # ---- c: textures
    check_textures(model, atlas, add, first[0])
    # ---- f: displays
    for part in model.parts():
        for sc in part.screens:
            L = I.display_rects(sc.w, sc.h, sc.lanes)
            if L['bars'][0][2] < (0.5 if L['vertical'] else 0.8) or L['bars'][-1][3] < 0.3 or L['bars'][-1][1] < I.M - 1e-6 or sc.h < 2 * I.LAMP + 2 * I.M + 0.2 - 1e-6:
                add('f', f'{part.name}: display {sc.w} x {sc.h} too small for {sc.lanes} bars and two lamps')
    return find, contacts


def check_textures(model, atlas, add, boxes):
    # slots
    seen = {}
    for part in model.parts():
        for b in part.boxes:
            dx, dy, dz = (int(math.ceil(x - 1e-6)) for x in b.size)
            u, v = b.uv
            W, H = 2 * (dx + dz), dy + dz
            if u < 0 or v < 0 or u + W > 128 or v + H > 128:
                add('c', f'{part.name}/{b.name}: texture slot outside the 128 x 128 texture')
            seen.setdefault(b.key, (u, v, W, H, part.name + '/' + b.name))
            if b.mat not in ('glass', 'liquid', 'amber'):
                for (fu, fv, fw, fh) in faces_of(u, v, dx, dy, dz):
                    if fw and fh and np.any(atlas.color[fv:fv + fh, fu:fu + fw, 3] < 255):
                        add('c', f'{part.name}/{b.name}: see-through texels on a solid face')
                        break
        for kind, axis, fn in part.anims:
            if kind == 'scl':
                mats = {b.mat for q in model.parts() if part in chain(q) for b in q.boxes}
                if not mats <= STRETCH_OK and not part.fx:
                    add('c', f'{part.name}: scale motion stretches the texture of {sorted(mats - STRETCH_OK)}')
    rects = list(seen.values())
    for i in range(len(rects)):
        for j in range(i + 1, len(rects)):
            a, b = rects[i], rects[j]
            if a[0] < b[0] + b[2] and b[0] < a[0] + a[2] and a[1] < b[1] + b[3] and b[1] < a[1] + a[3]:
                add('c', f'texture slots of {a[4]} and {b[4]} overlap')
    # z-fighting: coplanar faces facing the same way that overlap (between boxes with no relative motion)
    F = []
    for o in boxes:
        if o.mat == 'glowrect':
            continue
        for ax in range(3):
            for sg in (-1, 1):
                n = o.A[:, ax] * sg
                c = o.c + n * o.h[ax]
                others = [k for k in range(3) if k != ax]
                F.append((o, n, c, [o.A[:, k] for k in others], [o.h[k] for k in others]))
    for i in range(len(F)):
        oa, na, ca, ua, ha = F[i]
        for j in range(i + 1, len(F)):
            ob, nb, cb, ub, hb = F[j]
            if ob is oa or rigid_root(oa.part) is not rigid_root(ob.part):
                continue
            if na @ nb < 0.9999 or abs((cb - ca) @ na) > 0.004:
                continue
            # overlap of the two rectangles in the plane (separating axes: their edges)
            sep = False
            d = cb - ca
            for L in ua + ub:
                ra = sum(h * abs(u @ L) for u, h in zip(ua, ha))
                rb = sum(h * abs(u @ L) for u, h in zip(ub, hb))
                if abs(d @ L) >= ra + rb - 0.01:
                    sep = True
                    break
            if not sep and not covered(F, oa, ob, na, ca, ua, ha, cb, ub, hb):
                add('c', f'z-fighting: {oa.part.name}/{oa.name} and {ob.part.name}/{ob.name} share a face plane')


def covered(F, oa, ob, n, ca, ua, ha, cb, ub, hb):
    """both faces lie against an opaque face of a third box (facing them, in the same plane) that covers them: no one
    can see them, so they cannot flicker"""
    for oc, nc, cc, uc, hc in F:
        if oc is oa or oc is ob or oc.mat in ('glass', 'liquid', 'amber', 'glowrect') or nc @ n > -0.9999:
            continue
        if abs((cc - ca) @ n) > 0.004:
            continue
        ok = True
        for c0, u0, h0 in ((ca, ua, ha), (cb, ub, hb)):
            for s1 in (-1, 1):
                for s2 in (-1, 1):
                    pt = c0 + s1 * h0[0] * u0[0] + s2 * h0[1] * u0[1]
                    q = pt - cc
                    if any(abs(q @ u) > h + 0.005 for u, h in zip(uc, hc)):
                        ok = False
        if ok:
            return True
    return False


def faces_of(u, v, dx, dy, dz):
    return [(u, v + dz, dz, dy), (u + dz, v + dz, dx, dy), (u + dz + dx, v + dz, dz, dy), (u + dz + dx + dz, v + dz, dx, dy),
            (u + dz, v, dx, dz), (u + dz + dx, v, dx, dz)]


LABELS = {'a': 'floating', 'b': 'moving-part collisions', 'c': 'texture problems', 'd': 'physics', 'e': 'footprint / height',
          'f': 'items / displays'}


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('names', nargs='*')
    ap.add_argument('--phases', type=int, default=120)
    ap.add_argument('--quiet', action='store_true')
    ap.add_argument('--max', type=int, default=12)
    ap.add_argument('--reference', action='store_true', help="analyse the user's original package (reference/source)")
    a = ap.parse_args()
    if a.reference:
        use_reference()
    names = a.names or machines.MODELS
    total = 0
    for nm in names:
        find, contacts = analyse(nm, a.phases)
        n = sum(len(v) for v in find.values())
        total += n
        print(f'{nm:12s} ' + '  '.join(f'{k}:{len(find[k])}' for k in 'abcdef') + f'   designed contacts: {len(contacts)}')
        if not a.quiet:
            for k in 'abcdef':
                for m in find[k][:a.max]:
                    print(f'   {k} {m}')
                if len(find[k]) > a.max:
                    print(f'   {k} ... {len(find[k]) - a.max} more')
            for (al, tag), d in sorted(contacts.items()):
                print(f'   designed contact {al}: {tag} (up to {d:.2f} px)')
    print('total findings:', total)
    sys.exit(1 if total else 0)


if __name__ == '__main__':
    main()
