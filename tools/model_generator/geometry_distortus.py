"""Distortus rex (D-Rex, Jurassic World Rebirth) - geometry on the shared rig (same part names, identical leg pivots,
so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

Modelled on the film stills and the reference sheet: a huge, hunched, six-limbed mutant T. rex.
 - the head is one enormous, smooth, bald dome of a cranium (it never finished forming) that sweeps up from the
   neck and bulges forward over the face like a giant forehead; small beady eyes sit low on its sides, sunk under
   a fleshy brow; under it a short, wide face with a lipless grin of crooked teeth and raw red gums
 - almost no neck: the head hangs low and forward from a massive hunched shoulder mass, with heavy folds of skin
   at the throat
 - two enormous gorilla arms (thick forearms, huge clawed hands) it lumbers and knuckle-walks on, plus a pair of
   small T. rex arms hanging from the chest
 - thick, wrinkled hind legs, a long tapering tail with a low dorsal ridge
The rounded masses are built as voxel ellipsoids (stacked slabs, each the union of a few rectangles)."""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1796016999)

# Built on a 1/3-unit grid and painted at 3 texture pixels per unit (PR_RES=3): every face then covers whole
# texture pixels (the D-Rex is big; at the other models' 4 px/unit its texture would be twice the size).
GRID = 3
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
    p["cubes"].append(dict(x=x, y=y, z=z, w=w, h=h, d=d, mat=mat, faces=faces or {}))

def bevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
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
    """Voxel ellipsoid centred at c with radii r: n slabs along `axis` (thinner toward the poles), each slab the
    union of m rectangles approximating its elliptical cross-section. The rectangles of a slab get slightly
    different heights so that no two exposed faces are ever coplanar (no z-fighting). clip=(lo, hi) keeps only
    the part of the ellipsoid between those two values of the slab axis."""
    ax = "xyz".index(axis)
    o0, o1 = [i for i in range(3) if i != ax]
    cols = [[] for _ in range(m)]                   # per rectangle: [lo, hi, hA, hB] runs along the slab axis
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
                run[-1][1] = s1                     # same size as the slab below: one taller box, no shared faces
            else:
                run.append([s0, s1, hA, hB])
    for j in range(m):
        e = LIFT.get(m, (0.0,) * m)[j]
        for lo, hi, hA, hB in cols[j]:
            pos, size = [0.0] * 3, [0.0] * 3
            pos[ax], size[ax] = lo - e, hi - lo + 2 * e
            pos[o0], size[o0] = c[o0] - hA, 2 * hA
            pos[o1], size[o1] = c[o1] - hB, 2 * hB
            cube(p, *pos, *size, mat(0.5 * (lo + hi)) if callable(mat) else mat, faces)

def taper(p, widths, lens, mat, sign=1, depth_scale=1.0):
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd * depth_scale))
        if sign > 0:
            cube(p, -wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, -wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1

def tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0, twist=0.25):
    t = part(name, parent, pivot, (rake, rng.uniform(-twist, twist), splay), region="tooth")
    widths = [1.25, 1.0, 0.5] if length >= 3.0 else [1.0, 0.5]
    fr = [0.42, 0.33, 0.25][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def surface_x(p, y, z):
    """Outermost +x surface of a part's cubes along the line (y, z) (to seat the eyes on the dome)."""
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0

# ============================================================== torso (massive, hunched shoulders)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -2, 2), (13.5, 13.5, 15.5), n=7, m=3)            # pelvis & haunches
ellipsoid(hips, (0, -10, 4), (9, 6, 12), n=5, m=2, clip=(-99, -9))                  # sacrum

body = part("body", "hips", (0, -1.5, -8), (-0.14, 0, 0), field=True, region="body")
ellipsoid(body, (0, -4, -20), (15.5, 17, 24), n=9, m=3)            # barrel of the torso
ellipsoid(body, (0, -11, -34), (16, 11.5, 16), n=8, m=3, clip=(-99, -9))            # the hump of the shoulders
ellipsoid(body, (0, 1, -40), (14.5, 15, 12), n=8, m=3, clip=(-5, 99))              # deep chest
for sx in (-1, 1):
    ellipsoid(body, (sx * 13.5, -6, -41), (7, 10, 9.5), n=5, m=3)   # shoulder (deltoid) masses
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
ellipsoid(rib, (0, 1, -2), (14.5, 10.5, 20), n=7, m=3, clip=(-3, 99))              # belly and flanks (it breathes)

# ============================================================== neck (almost none: heavy folds of skin)
neck1 = part("neck1", "body", (0, -2, -48), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3), (13, 14, 7), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -5), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3), (12.5, 13.5, 6), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 9.5, -3), field=True, region="neck")
ellipsoid(throat, (0, 0, -1), (8.5, 4.5, 7), n=5, m=3)                 # sagging folds of the throat
ellipsoid(throat, (0, 2.5, -4), (6.5, 3, 5), n=4, m=2)
neck3 = part("neck3", "neck2", (0, 0.5, -4.5), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -2.5), (12, 13, 6), n=6, m=3, axis="z")

# ============================================================== the head: a huge, smooth dome over a short grinning face
head = part("head", "neck3", (0, 2, -4), (-0.16, 0, 0), field=True, region="head")
# the dome: one huge smooth egg of a cranium, flattened underneath where the jaws hang from it
ellipsoid(head, (0, -5.5, -15.5), (13.75, 15.5, 21.5), n=11, m=4, mat="dome", clip=(-99, 5.5))
ellipsoid(head, (0, -8.5, -24), (12, 12, 13.5), n=8, m=3, mat="dome")              # bulging forward over the face
ellipsoid(head, (0, -2.5, 0), (12.25, 12.5, 8), n=5, m=3, mat="dome")              # back of the skull into the neck

def mouth_hw(z):
    """Half-width of the jaw line (the bared gums) along the head."""
    if z > -22: return 10.25
    return max(3.5, 10.25 * math.sqrt(max(0.0, 1.0 - ((z + 22.0) / 16.75) ** 2)))

# the face: a short, wide upper jaw tucked under the dome, built in slices that follow the jaw line; its flat
# underside is the palate (gums)
MOUTH_Y = 8.75
zz = -38.0
while zz < -7.9:
    hw = q(mouth_hw(zz + 1.0))
    cube(head, -hw, -1.0, zz, 2 * hw, MOUTH_Y + 1.0, 2.0, "skin", {"bottom": "mouth", "west": "lip", "east": "lip", "north": "lip"})
    zz += 2.0
for sx in (-1, 1):
    ellipsoid(head, (sx * 9.0, 4.0, -8.5), (4.5, 5.5, 8.0), n=5, m=3)            # heavy jowls at the gape
EYE_Y, EYE_Z = -1.5, -21.5
EYES = []
for sx in (-1, 1):
    X = surface_x(head, EYE_Y, EYE_Z) - 0.25                    # set into the side of the dome
    LR = "L" if sx > 0 else "R"
    cube(head, sx * X - 0.25, EYE_Y - 1.375, EYE_Z - 1.625, 0.5, 2.75, 3.25, "eye")    # small, beady
    ellipsoid(head, (sx * X, EYE_Y - 3.0, EYE_Z + 0.25), (2.5, 1.75, 4.0), n=3, m=3, mat="dome")  # heavy brow
    lid = part(f"eyelid{LR}", "head", (sx * (X + 0.5), EYE_Y - 3.875, EYE_Z), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    EYES.append((sx * X, EYE_Y, EYE_Z))
    n = part(f"nostril{LR}", "head", (sx * 3.0, 0.5, -37.75), field=True, region="head")
    cube(n, -0.75, -0.25, -0.25, 1.5, 0.5, 0.75, "nostril")                        # small slit nostrils
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (no crest)

jaw = part("jaw", "head", (0, MOUTH_Y, -6), (0.07, 0, 0), field=True, region="head")
zz = -32.0
while zz < -1.9:                                              # the jaw's top (gums) follows the jaw line
    hw = q(mouth_hw(zz + 1.0 - 6.0) - 1.25)
    cube(jaw, -hw, 0.25, zz, 2 * hw, 2.0, 2.0, "skin", {"top": "mouth", "west": "lip", "east": "lip", "north": "lip"})
    zz += 2.0
ellipsoid(jaw, (0, 2.0, -14.5), (8.75, 7.0, 17.5), n=6, m=3, clip=(1.5, 99))     # heavy, rounded lower jaw
ellipsoid(jaw, (0, 3.0, -27.0), (6.25, 5.0, 5.5), n=5, m=3, clip=(1.5, 99))      # the chin
ellipsoid(jaw, (0, 2.5, -1.0), (10.0, 6.5, 6.0), n=5, m=3)                        # jaw hinge
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -4.5, -0.25, -20.0, 9, 1.25, 20.0, "tongue")

# teeth galore: long, crooked, splayed, in outer and inner rows, bared in a permanent grin
ti = 0
for sx in (-1, 1):
    for row, (inset, n0, scale) in enumerate(((1.0, 13, 1.0), (3.0, 9, 0.7))):
        for k in range(n0):
            zz = -36.0 + k * (27.0 / n0) + rng.uniform(-0.4, 0.4)
            ln = rng.uniform(3.0, 6.0) * scale * (1.0 if zz < -16 else 0.8)
            tooth("head", f"toothU{ti}", (sx * (mouth_hw(zz) - inset), MOUTH_Y, zz), ln,
                  rake=rng.uniform(-0.25, 0.3), splay=sx * rng.uniform(-0.1, 0.4)); ti += 1
for xx in (-2.25, 0.0, 2.25):
    tooth("head", f"toothU{ti}", (xx + rng.uniform(-0.3, 0.3), MOUTH_Y - 0.25, -37.0), rng.uniform(3.5, 5.0), rake=rng.uniform(0.1, 0.45)); ti += 1
for sx in (-1, 1):
    for row, (inset, n0, scale) in enumerate(((2.25, 12, 1.0), (4.25, 7, 0.7))):
        for k in range(n0):
            zz = -30.5 + k * (24.0 / n0) + rng.uniform(-0.4, 0.4)
            tooth("jaw", f"toothL{ti}", (sx * (mouth_hw(zz - 6.0) - inset), 0.5, zz), rng.uniform(2.5, 5.0) * scale, up=True,
                  rake=rng.uniform(-0.4, 0.1), splay=-sx * rng.uniform(-0.1, 0.35)); ti += 1
for xx in (-1.5, 1.5):
    tooth("jaw", f"toothL{ti}", (xx, 0.5, -31.0), rng.uniform(2.5, 4.0), up=True, rake=rng.uniform(-0.5, -0.1)); ti += 1

# ============================================================== tail (long, heavy at the base, whip-thin at the tip)
TAIL_W = [21, 18, 15.5, 13, 11, 9, 7.25, 5.75, 4.25, 3]
TAIL_H = [21, 18, 15.5, 13, 10.75, 8.75, 7, 5.5, 4.25, 3]
TAIL_L = [11.5, 11.5, 11, 11, 10.5, 10.5, 10, 9.5, 9, 9]
TAIL_R = [0.10, 0.02, 0.0, -0.02, -0.03, -0.04, -0.04, -0.04, -0.03, -0.02]
prev, pv = "hips", (0, -3, 12)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 6:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.5), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -1.0, -1.0, TAIL_L[i], 2.0, 2.0, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots; massive, wrinkled)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 13.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.75, 5, -1), (10.25, 16.5, 14), n=8, m=3)                 # huge drumstick
    ellipsoid(th, (0, 16, -1.5), (6.5, 5, 7.5), n=4, m=3)                      # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6, 1), (6.5, 10.5, 7.5), n=6, m=3)
    ellipsoid(sh, (0, 13, 0.5), (5, 5, 5.5), n=4, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 5.5, 0), (5, 8.5, 5), n=5, m=3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -6.5, 0, -7, 13, 3.75, 12)
    for j, (tx, ty) in enumerate(((-4.0, 0.3), (0, 0), (4.0, -0.3))):
        tl = 8.0 if j == 1 else 6.75
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -5.75), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -2.25, 0, -tl * 0.55, 4.5, 3.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.75, 0.25, -tl * 0.5, 3.5, 2.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.5, 2.25, 1.5], [2.25, 1.5, 0.75], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 3.75), (1.1, 0, 0), [1.75, 1.25], [1.25, 0.5], 0.4)

# ============================================================== the gorilla arms (the rig's arms: it lumbers on them)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 16.5, -3.0, -42), (0.36, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 2, 0), (8, 9, 8.5), n=6, m=3)                    # shoulder
    ellipsoid(ua, (0, 12, 0.5), (6.75, 12, 7.25), n=7, m=3)                # upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 22.5, 1), (-0.62, 0, sx * 0.05), field=True, region="arm")
    ellipsoid(fa, (0, 10, 0), (8.25, 13.5, 8.75), n=7, m=3)                 # massive gorilla forearm
    ellipsoid(fa, (0, 22.5, 0), (6.25, 4.5, 6.75), n=4, m=3)                 # wrist
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 26.0, 0), (-0.65, 0, 0), field=True, region="arm")
    ellipsoid(hd, (0, 2, -1.5), (7.5, 3.5, 6.5), n=4, m=3)              # broad knuckled hand
    fingers = [(-4.0, 6.0, 0.12), (-1.25, 6.5, 0.03), (1.5, 6.5, -0.05), (sx * 5.75, 4.5, sx * 0.6)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx if not thumb else fx, 3.0, -5.0 if not thumb else -1.0),
                  (-0.5 if not thumb else 0.1, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -1.25, 0, -1.25, 2.5, q(fl * 0.55), 2.5)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.3, 0, 0), region="arm")
        cube(f2, -1.0, 0, -1.0, 2.0, q(fl * 0.45), 2.0)
        sc = 0.8 if thumb else 1.0
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.4, 0, 0),
                   [q(2.75 * sc), q(2.5 * sc), q(2.0 * sc), 1.5], [2.25, 1.75, 1.25, 0.5], 0.38)

# ============================================================== the small arms (a second, T. rex-like pair on the chest)
for sx, nm in ((1, "L"), (-1, "R")):
    sa = part(f"smallArm{nm}", "body", (sx * 6.5, 10.0, -50), (0.35, 0, -sx * 0.18), region="arm", group="feather")
    ellipsoid(sa, (0, 4.5, 0), (2.25, 5.5, 2.5), n=4, m=2)
    sf = part(f"smallForearm{nm}", f"smallArm{nm}", (0, 9.0, 0), (-1.1, 0, 0), region="arm")
    cube(sf, -1.25, -0.5, -1.25, 2.5, 6.5, 2.5)
    for j, fx in enumerate((-0.6, 0.6)):
        claw_chain(f"smallForearm{nm}", f"smallClaw{nm}{j}_", (fx, 5.75, 0), (0.4, 0, fx * 0.3),
                   [2.0, 1.75, 1.25], [0.75, 0.5, 0.5], 0.4)

# ============================================================== a low, knobbly dorsal ridge (the rig's spike groups)
oi = 0
def surface_top(p, z):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= 0 <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def ridge(parent, z0, z1, ytop, size, group, step=3.0):
    global oi
    zz = z0
    while zz <= z1 + 1e-6:
        y = surface_top(BYNAME[parent], zz) + 0.75
        s = part(f"spike{oi}", parent, (rng.uniform(-0.4, 0.4), y, zz), (rng.uniform(-0.2, 0.1), 0, rng.uniform(-0.1, 0.1)),
                 region="spike", group=group)
        sz = q(size * rng.uniform(0.75, 1.2))
        bevel(s, -sz / 2, -sz * 0.6, -sz * 0.6, sz, sz * 0.9, sz * 1.2, "skin")
        oi += 1; zz += step

ridge("neck1", -5, -1, 0, 1.5, "neck")
ridge("body", -44, -4, 0, 1.75, "back", 3.5)
ridge("hips", -4, 12, 0, 1.75, "back", 3.5)
for n in range(1, 9):
    h = TAIL_H[n - 1]
    ridge(f"tail{n}", 1.5, TAIL_L[n - 1] - 2.0, 0, max(1.0, 2.0 - n * 0.12), "tail", 3.0)

print("ridge", oi, "teeth", ti)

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

for _p in PARTS:
    if len(_p["cubes"]) > 1:
        fix_coplanar(_p)
