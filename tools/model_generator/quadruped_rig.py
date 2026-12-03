"""Shared QUADRUPED rig for the model generator (Triceratops first; Stegosaurus, Ankylosaurus, the other ceratopsians and
- adapted for their long necks - the sauropods reuse it).

A geometry module builds its animal with these helpers and re-exports PARTS / BYNAME / EYES / RIG, e.g.

    import quadruped_rig as Q
    from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q
    PARTS, BYNAME = Q.PARTS, Q.BYNAME
    ... build the torso, head and the details ...
    Q.hind_legs(...); Q.fore_legs(...); Q.tail_chain(...)
    EYES = [...]; RIG = Q.rig_info()
    Q.finish()                      # no coplanar faces (no z-fighting)

Rig conventions (QuadrupedModel.java.tpl animates these parts by name; every one is a model field):
    root
     hips                      pelvis; its pivot is the hip joint
      body                     the trunk, running forward (-z) to the shoulders
       ribcage                 the belly (it breathes: scaled)
       neck1 .. neckN          the neck chain (any N >= 1, a sauropod's can be 8+), the last one carries...
        head                   ... the head (+ jaw, eyelidL/R, nostrilL/R)
       leftUpperArm > leftForearm > leftHand        fore legs (Hand = the forefoot), same for right*
      tail1 .. tailN           the tail chain (any N >= 2)
      leftThigh > leftShin > leftMeta > leftFoot    hind legs, same for right*
Optional groups (part "group" values) the template animates as sets: "frill" (fanned / flushed in the display),
"horn" (shrunk on hatchlings), "neck" / "back" / "tail" (plates and spikes that bristle - a Stegosaurus' plates).

Gait calibration: rig_info() measures each leg's hip / shoulder height above the ground in the rest pose; the template
swings each pair of legs by the amplitude that makes its planted feet cover exactly the ground the animation phase
advances (IndominusAnimState.STRIDE_PX), so the hind and fore feet both stay planted (tools/anim_harness QuadSlipTest).
Minecraft model space: y down, front = -z, 16 units = 1 block at model scale 1. Sizes snap to 1/4 unit (4x HD skins).
"""
import math
import random

import numpy as np

PARTS, BYNAME = [], {}
rng = random.Random(1797021612)

GRID = 4
STEP = 1.0 / GRID


def q(v):
    return round(v * GRID) / GRID


def part(name, parent, pivot, rot=(0, 0, 0), field=False, region=None, group=None):
    region = region or (BYNAME[parent]["region"] if parent else "body")
    p = dict(name=name, parent=parent, pivot=tuple(pivot), rot=tuple(rot), cubes=[], field=field,
             region=region, group=group)
    PARTS.append(p); BYNAME[name] = p
    return p


def cube(p, x, y, z, w, h, d, mat="skin", faces=None):
    w, h, d = max(STEP, q(w)), max(STEP, q(h)), max(STEP, q(d))
    p["cubes"].append(dict(x=q(x), y=q(y), z=q(z), w=w, h=h, d=d, mat=mat, faces=faces or {}))


def bevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
    """Rounded box built from 3 interlocking cubes (every edge chamfered)."""
    w, h, d = q(w), q(h), q(d)
    m = min(w, h, d)
    if m < 2.5:
        cube(p, x, y, z, w, h, d, mat, faces); return
    a = max(0.5, q(m * 0.17))
    b = max(0.25, min(q(m * 0.08), a - 0.25))
    cube(p, x, y + a, z + a, w, h - 2 * a, d - 2 * a, mat, faces)
    cube(p, x + a, y, z + a, w - 2 * a, h, d - 2 * a, mat, faces_full or faces)
    cube(p, x + b, y + b, z, w - 2 * b, h - 2 * b, d, mat, faces)


LIFT = {2: (0.0, STEP), 3: (0.0, STEP, 0.0), 4: (0.0, STEP, 2 * STEP, STEP)}


def ellipsoid(p, c, r, n=8, m=3, mat="skin", axis="y", clip=None, faces=None):
    """Voxel ellipsoid: n slabs along `axis`, each the union of m rectangles (see geometry_vrex)."""
    ax = "xyz".index(axis)
    o0, o1 = [i for i in range(3) if i != ax]
    cols = [[] for _ in range(m)]
    for k in range(n):
        a0 = -math.pi / 2 + k * math.pi / n
        a1 = a0 + math.pi / n
        s0, s1 = c[ax] + r[ax] * math.sin(a0), c[ax] + r[ax] * math.sin(a1)
        if clip:
            s0, s1 = max(s0, clip[0]), min(s1, clip[1])
            if s1 - s0 < 0.5:
                continue
        f = 0.5 * (math.cos(0.5 * (a0 + a1)) + max(math.cos(a0), math.cos(a1)))
        for j in range(m):
            th = (j + 0.5) / m * math.pi / 2
            hA, hB = q(r[o0] * f * math.cos(th)), q(r[o1] * f * math.sin(th))
            if m == 1:
                hA, hB = q(r[o0] * f * 0.88), q(r[o1] * f * 0.88)
            if hA < STEP or hB < STEP:
                continue
            run = cols[j]
            if run and run[-1][2] == hA and run[-1][3] == hB and abs(run[-1][1] - s0) < 1e-6:
                run[-1][1] = s1
            else:
                run.append([s0, s1, hA, hB])
    for j in range(m):
        e = LIFT.get(m, (0.0,) * m)[j]
        for lo, hi, hA, hB in cols[j]:
            pos, size = [0.0] * 3, [0.0] * 3
            pos[ax], size[ax] = q(lo) - e, q(hi) - q(lo) + 2 * e
            pos[o0], size[o0] = c[o0] - hA, 2 * hA
            pos[o1], size[o1] = c[o1] - hB, 2 * hB
            cube(p, *pos, *size, mat(0.5 * (lo + hi)) if callable(mat) else mat, faces)


def taper(p, widths, lens, mat, sign=1, depth_scale=1.0, x0=0.0):
    """A tapering stack of boxes along +y (sign 1) or -y (sign -1): horns, claws, spikes."""
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd * depth_scale))
        if sign > 0:
            cube(p, x0 - wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, x0 - wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1


def scute(parent, name, pivot, rot, base, height, group=None, mat="scute", region="spike"):
    """A conical bony scute / tubercle growing up (-y) from its pivot: a broad foot, a narrower cone, a point."""
    s = part(name, parent, pivot, rot, region=region, group=group)
    b2 = max(0.5, q(base * 0.6)); b3 = max(0.25, q(base * 0.3))
    h1 = max(0.5, q(height * 0.45)); h2 = max(0.25, q(height * 0.35)); h3 = max(0.25, q(height * 0.3))
    cube(s, -base / 2, -h1, -base / 2, base, h1 + 0.5, base, mat)
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -b2 / 2, b2, h2, b2, mat)
    cube(s, -b3 / 2, -h1 - h2 - h3 + 0.2, -b3 / 2, b3, h3, b3, mat)
    return s


def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0


def surface_x(p, y, z):
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0


def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out


# ============================================================== kinematics (rest pose) for the gait calibration

def _rot(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx); cy, sy = math.cos(ry), math.sin(ry); cz, sz = math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


def world(name, pt=(0, 0, 0)):
    """Rest-pose model-space position of a point given in a part's own frame."""
    chain = []
    n = name
    while n is not None:
        chain.append(BYNAME[n]); n = BYNAME[n]["parent"]
    M = np.eye(4)
    for p in reversed(chain):
        L = np.eye(4); L[:3, :3] = _rot(*p["rot"]); L[:3, 3] = p["pivot"]
        M = M @ L
    return (M @ np.array([*pt, 1.0]))[:3]


# ============================================================== legs & tail

def hind_legs(hip, thigh, shin, meta, foot, toes=3, toe_len=4.5, hoof=True, splay=0.0):
    """Both hind legs. hip = (x, y, z) of the left hip joint on `hips`; thigh / shin / meta = dict(len, rot, r)
    (r = the ellipsoid radii of the segment); foot = dict(rot, w, h, d). Hooves (blunt, hoof-like toe tips) or claws."""
    for sx, nm in ((1, "left"), (-1, "right")):
        th = part(f"{nm}Thigh", "hips", (sx * hip[0], hip[1], hip[2]), (thigh["rot"], 0, -sx * splay), field=True, region="leg")
        r = thigh["r"]
        ellipsoid(th, (sx * 0.5, thigh["len"] * 0.38, 0), r, n=8, m=3)
        ellipsoid(th, (0, thigh["len"] - 1.5, -0.25), (r[0] * 0.62, 3.75, r[2] * 0.6), n=4, m=2)     # knee
        sh = part(f"{nm}Shin", f"{nm}Thigh", (0, thigh["len"], -0.5), (shin["rot"], 0, 0), field=True, region="leg")
        r = shin["r"]
        ellipsoid(sh, (0, shin["len"] * 0.45, 0.5), r, n=6, m=3)
        mt = part(f"{nm}Meta", f"{nm}Shin", (0, shin["len"], 0.25), (meta["rot"], 0, 0), field=True, region="leg")
        r = meta["r"]
        ellipsoid(mt, (0, meta["len"] * 0.5, 0), r, n=4, m=3)
        ft = part(f"{nm}Foot", f"{nm}Meta", (0, meta["len"], 0), (foot["rot"], 0, 0), field=True, region="foot")
        bevel(ft, -foot["w"] / 2, 0, -foot["d"] * 0.6, foot["w"], foot["h"], foot["d"])
        for j in range(toes):
            f = (j - (toes - 1) / 2) / max(1, (toes - 1) / 2)
            tx = f * (foot["w"] / 2 - 1.5)
            tl = toe_len * (1.0 - 0.18 * abs(f))
            t = part(f"{nm}Toe{j}", f"{nm}Foot", (tx, 0.5, -foot["d"] * 0.6 + 0.75), (0, f * 0.25, 0), region="foot")
            cube(t, -1.5, 0, -tl, 3.0, foot["h"] - 0.75, tl)
            if hoof:
                cube(t, -1.75, 0.5, -tl - 1.25, 3.5, foot["h"] - 1.25, 1.75, "claw")
            else:
                taper(t, [1.5, 1.0], [1.5, 1.0], "claw")


def fore_legs(shoulder, upper, fore, hand, toes=5, toe_len=3.0, hoof=True, splay=0.12):
    """Both fore legs on `body`: shoulder = (x, y, z) of the left shoulder joint; upper / fore = dict(len, rot, r);
    hand = dict(rot, w, h, d) - the forefoot. splay turns the upper arms out (a semi-sprawling ceratopsian elbow)."""
    for sx, nm in ((1, "left"), (-1, "right")):
        ua = part(f"{nm}UpperArm", "body", (sx * shoulder[0], shoulder[1], shoulder[2]), (upper["rot"], 0, -sx * splay),
                  field=True, region="arm")
        ellipsoid(ua, (sx * 0.25, upper["len"] * 0.42, 0), upper["r"], n=7, m=3)
        ellipsoid(ua, (0, upper["len"] - 1.25, 0.5), (upper["r"][0] * 0.7, 3.25, upper["r"][2] * 0.7), n=3, m=2)   # elbow
        fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, upper["len"], 0.25), (fore["rot"], 0, sx * splay), field=True, region="arm")
        ellipsoid(fa, (0, fore["len"] * 0.45, 0), fore["r"], n=6, m=3)
        hd = part(f"{nm}Hand", f"{nm}Forearm", (0, fore["len"], 0), (hand["rot"], 0, 0), field=True, region="foot")
        bevel(hd, -hand["w"] / 2, 0, -hand["d"] * 0.55, hand["w"], hand["h"], hand["d"])
        for j in range(toes):
            f = (j - (toes - 1) / 2) / max(1, (toes - 1) / 2)
            tx = f * (hand["w"] / 2 - 1.0)
            tl = toe_len * (1.0 - 0.3 * abs(f))
            t = part(f"{nm}Finger{j}", f"{nm}Hand", (tx * sx, 0.75, -hand["d"] * 0.55 + 0.75), (0, f * sx * 0.3, 0), region="foot")
            cube(t, -1.0, 0, -tl, 2.0, hand["h"] - 1.0, tl)
            if hoof and abs(f) < 0.9:
                cube(t, -1.25, 0.5, -tl - 1.0, 2.5, hand["h"] - 1.5, 1.25, "claw")


def tail_chain(start, widths, heights, lengths, rots, parent="hips"):
    """tail1..tailN from `start` (on hips), tapering ellipsoid segments."""
    prev, pv = parent, start
    for i in range(len(widths)):
        nm = f"tail{i + 1}"
        t = part(nm, prev, pv, (rots[i], 0, 0), field=True, region="tail")
        w_, h_, l_ = widths[i], heights[i], lengths[i]
        if w_ > 6:
            ellipsoid(t, (0, 0, l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
            cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, l_ + 0.75)
        else:
            bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, l_ + 1.25)
        if i == len(widths) - 1:
            cube(t, -0.75, -0.75, l_, 1.5, 1.5, 2.0)
        prev, pv = nm, (0, 0, l_ - 0.25)


def rig_info(cadence=2.0):
    """Leg geometry the template's gait needs: the hip / shoulder joint heights above the ground (rest pose, model
    units) and where the soles are (they should sit on y = 24); cadence = strides per cycle of the shared animation
    phase (calibrated to a biped's long legs: shorter legs step more often - a sauropod's long ones less)."""
    hip = world("leftThigh"); sh = world("leftUpperArm")
    foot_sole = world("leftFoot")[1] + max(c["y"] + c["h"] for c in BYNAME["leftFoot"]["cubes"])
    hand_sole = world("leftHand")[1] + max(c["y"] + c["h"] for c in BYNAME["leftHand"]["cubes"])
    return dict(CADENCE=cadence, HIND_PX=round(24.0 - hip[1], 2), FORE_PX=round(24.0 - sh[1], 2),
                HIND_SOLE=round(foot_sole, 2), FORE_SOLE=round(hand_sole, 2),
                HIP_Z=round(hip[2], 2), SHOULDER_Z=round(sh[2], 2))


# ============================================================== no z-fighting

def _faces(c):
    lo = (c["x"], c["y"], c["z"]); hi = (c["x"] + c["w"], c["y"] + c["h"], c["z"] + c["d"])
    for ax in range(3):
        o = [i for i in range(3) if i != ax]
        for side, val in ((-1, lo[ax]), (1, hi[ax])):
            yield (ax, side, round(val, 4)), ((lo[o[0]], hi[o[0]]), (lo[o[1]], hi[o[1]]))


def _inside(pt, cubes):
    return any(c["x"] < pt[0] < c["x"] + c["w"] and c["y"] < pt[1] < c["y"] + c["h"] and c["z"] < pt[2] < c["z"] + c["d"]
               for c in cubes)


def fix_coplanar(p):
    """Overlapping boxes of one part must never leave two visible faces in the same plane (they would flicker in
    game): wherever that happens, push one of the two faces out by a quarter unit."""
    for _ in range(12):
        planes, moved = {}, 0
        for i, c in enumerate(p["cubes"]):
            for key, rect in _faces(c):
                planes.setdefault(key, []).append((i, rect))
        for (ax, side, val), lst in planes.items():
            for a in range(len(lst)):
                for b in range(a + 1, len(lst)):
                    (i, ra), (j, rb) = lst[a], lst[b]
                    u0, u1 = max(ra[0][0], rb[0][0]), min(ra[0][1], rb[0][1])
                    v0, v1 = max(ra[1][0], rb[1][0]), min(ra[1][1], rb[1][1])
                    if u1 - u0 < 1e-3 or v1 - v0 < 1e-3:
                        continue
                    o = [k for k in range(3) if k != ax]
                    pt = [0.0] * 3; pt[ax] = val + side * 0.05; pt[o[0]] = (u0 + u1) / 2; pt[o[1]] = (v0 + v1) / 2
                    if _inside(pt, p["cubes"]):
                        continue
                    c = p["cubes"][j]; k = "xyz"[ax]; dim = "whd"[ax]
                    if side < 0:
                        c[k] -= STEP
                    c[dim] += STEP
                    moved += 1
                    break
                else:
                    continue
                break
        if not moved:
            return


def finish():
    for _p in PARTS:
        if len(_p["cubes"]) > 1:
            fix_coplanar(_p)
