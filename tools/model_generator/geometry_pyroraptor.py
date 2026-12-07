"""Pyroraptor olympius - geometry on the shared rig (the Velociraptor's frame with the Achillobator's plumage system:
the same part names and leg pivot lengths as the Velociraptor, the Indoraptor and the Achillobator, so every animation
and the gait calibration carry over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale).

The "fire thief from Olympus" (Allain & Taquet 2000): a dromaeosaurid of the Late Cretaceous of southern France
(~70 Ma, Provence; its bones turned up after a forest fire - hence the name), known from teeth, claws and limb bones:
a lightly built raptor about 2.5 m long, with the big sickle claw on each foot - and, like its relatives, feathered.
Jurassic World Dominion (2022) shows it fully feathered in fiery red and orange, a swimmer that hunts under the ice of
a frozen lake. Built as:
 - the Velociraptor's slender frame, its long, low skull and narrow jaws
 - a thick coat of contour feathers over the neck, back, hips and thighs (the "feather" group: they bristle with its
   mood); a crest tuft behind each eye; a fan of flight feathers on each arm; a feather-fringed tail ending in a broad
   fan of plumes (its rudder in the water)
 - the face round the eyes, the shins and the feet scaly (painted by build.py: the raptor's skin, then the
   Achillobator's plumage recipe)"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(2000102400)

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
    """Voxel ellipsoid (see geometry_vrex): n slabs along `axis`, each the union of m rectangles; equal consecutive
    slabs merge into one box and the rectangles of a slab get different heights (no coplanar faces)."""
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

def taper(p, widths, lens, mat, sign=1, depth_scale=1.0):
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd * depth_scale))
        if sign > 0:
            cube(p, -wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, -wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1

def tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    t = part(name, parent, pivot, (rake, rng.uniform(-0.1, 0.1), splay), region="tooth")
    widths = [0.75, 0.5, 0.25] if length >= 2.0 else [0.5, 0.25]
    fr = [0.45, 0.33, 0.22][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def quill(parent, name, pivot, rot, base, height, levels=3, group=None, region="spike"):
    """A long thin quill growing up (-y) from its pivot (banded: dark root, glossy shaft, pale tip)."""
    s = part(name, parent, pivot, rot, region=region, group=group)
    y = 0.0
    for k in range(levels):
        f = 1 - k / levels
        wd = max(0.25, q(base * f))
        ln = max(0.25, q(height / levels + (0.25 if k == 0 else 0)))
        cube(s, -wd / 2, -y - ln, -wd / 2, wd, ln, wd, "spike")
        y += (ln - 0.15) if k == 0 else ln
    return s

def scute(parent, name, pivot, rot, base, height, group, length=None):
    """A small keeled bony osteoderm growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    ln = length or base * 1.3
    b2 = max(0.5, q(base * 0.5))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.5))
    cube(s, -base / 2, -h1, -ln / 2, base, h1 + 0.5, ln, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.25, -ln * 0.35, b2, h2, ln * 0.7, "scute")
    return s

def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def surface_x(p, y, z):
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0


def feather(parent, name, pivot, rot, width, length, group="feather"):
    """Flat, slightly tapered tuft of contour feathers growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="quill", group=group)
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

fi = 0
def feather_row(parent, zs, ytop, xs, width, length, tilt, splay=0.0):
    """xs: list of (x, scale). Tufts lie back along the body (tilt) and fan outward on the flanks (splay)."""
    global fi
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            feather(parent, f"feather{fi}", (xx + rng.uniform(-0.3, 0.3), ytop, zz + rng.uniform(-0.4, 0.4)),
                    (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.12, 0.12)),
                    q(width * sc), q(length * sc * rng.uniform(0.8, 1.2)))
            fi += 1

def vane(parent, name, pivot, rot, length, width, along="z", group=None):
    """A long flight feather: a thin barred vane with a stiff shaft down the middle."""
    v = part(name, parent, pivot, rot, region="wing", group=group)
    if along == "z":           # vertical vane trailing back (arms)
        cube(v, -0.125, -width / 2, 0, 0.25, width, length, "flight")
        cube(v, -0.2, -0.25, 0, 0.4, 0.5, length * 0.9, "shaft")
    else:                      # horizontal vane trailing back (the tail fan)
        cube(v, -width / 2, -0.125, 0, width, 0.25, length, "flight")
        cube(v, -0.25, -0.2, 0, 0.5, 0.4, length * 0.9, "shaft")
    return v

def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

# ============================================================== torso: narrow hips, a ribby chest, a slim waist
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (6.75, 7.75, 9.75), n=8, m=3)             # pelvis & haunches
ellipsoid(hips, (0, -7.25, 2.5), (4.5, 3.25, 9.5), n=4, m=2, clip=(-99, -5))   # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.75, -5), (6.25, 7.0, 7.0), n=6, m=3)               # the slim waist
ellipsoid(body, (0, -2.0, -18.5), (7.5, 9.0, 11.5), n=8, m=3)             # compact, deep chest
ellipsoid(body, (0, -8.25, -16), (4.25, 3.0, 14.0), n=4, m=2, clip=(-99, -6))  # dorsal muscle line
ellipsoid(body, (0, -4.0, -29.5), (6.75, 7.0, 6.0), n=6, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 5, -18), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (6.75, 5.25, 9.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: long, slender, S-curved
neck1 = part("neck1", "body", (0, -4.25, -33.5), (-0.48, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (4.5, 5.0, 6.25), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (4.0, 4.5, 6.0), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 4.25, -3.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (3.25, 1.75, 4.75), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (3.75, 4.25, 5.5), n=6, m=3, axis="z")

# ============================================================== head: long, narrow and low (the Velociraptor's), a little shorter, feathered behind the eyes
head = part("head", "neck3", (0, -0.5, -7.25), (0.44, 0, 0), field=True, region="head")
bevel(head, -5.0, -7.25, -12.0, 10, 10, 12.25)                             # cranium
bevel(head, -5.5, -3.0, -10.0, 11, 5.75, 9.0)                              # jaw muscles
bevel(head, -3.5, -5.75, -24.0, 7, 7.0, 13, faces_full={"bottom": "mouth"})   # long, narrow snout
bevel(head, -2.75, -5.5, -27.0, 5.5, 6.0, 4.0, faces_full={"bottom": "mouth"})  # snout tip
cube(head, -1.75, -6.5, -25.5, 3.5, 0.75, 14)                               # nasal ridge (a gentle upturn)
cube(head, -1.25, -7.0, -21.0, 2.5, 0.75, 6.0)
EYE_X = 5.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.75, 2.0), -7.75, -14.0, 2.0, 1.0, 7.5)                # low brow ridge over the eye
    cube(head, xo(-5.75, 1.0), -6.25, -8.0, 1.0, 2.25, 1.75)               # postorbital bar
    cube(head, xo(-4.0, 0.75), -4.5, -23.0, 0.75, 1.25, 11.5)              # upper lip line
    cube(head, xo(-5.75, 0.75), -1.25, -9.0, 0.75, 3.25, 6.0)              # cheek
    cube(head, xo(-5.15, 0.5), -6.75, -12.25, 0.5, 2.5, 3.0, "eye")        # eye
    cube(head, xo(-5.5, 1.0), -4.25, -12.5, 1.0, 0.75, 3.5)                # lower eyelid
    cube(head, xo(-3.5, 0.5), -3.5, -19.5, 0.5, 1.5, 3.0)                  # the antorbital hollow's rim
    n = part(f"nostril{LR}", "head", (sx * 2.5, -4.75, -25.75), field=True, region="head")
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 5.03, -9.0, -10.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.5, 3.75, "lid")

jaw = part("jaw", "head", (0, 2.0, -10.0), (0.08, 0, 0), field=True, region="head")
cube(jaw, -3.75, 0.25, -16.75, 7.5, 3.25, 17.75, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 2.25, -16.0, 6.5, 2.75, 15.5)                            # slim dentary
bevel(jaw, -5.0, -0.75, -2.0, 10.0, 5.25, 6.0)                             # jaw joint
for sx in (-1, 1):
    cube(jaw, -4.25 if sx < 0 else 3.5, 0.75, -15.5, 0.75, 2.5, 13.5)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.0, -0.5, -13.0, 4, 1.0, 13.5, "tongue")

# teeth: many small, sharp, backward-curved teeth along the narrow jaws
ti = 0
for sx in (-1, 1):
    zs = [-25.5, -24.0, -22.5, -21.0, -19.5, -18.0, -16.5, -15.0, -13.5, -12.0]
    for k, zz in enumerate(zs):
        ln = [2.0, 2.25, 2.25, 2.0, 2.0, 1.75, 1.75, 1.5, 1.5, 1.25][k] * rng.uniform(0.9, 1.1)
        tooth("head", f"toothU{ti}", (sx * (3.25 if zz > -24 else 2.75), 1.75, zz), ln, rake=0.22, splay=sx * 0.08); ti += 1
for xx in (-1.5, 0.0, 1.5):
    tooth("head", f"toothU{ti}", (xx, 1.5, -26.75), 1.75, rake=0.28); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-15.25, -13.75, -12.25, -10.75, -9.25, -7.75, -6.25]):
        ln = [1.75, 2.0, 1.75, 1.75, 1.5, 1.5, 1.25][k] * rng.uniform(0.9, 1.1)
        tooth("jaw", f"toothL{ti}", (sx * 3.0, 0.6, zz), ln, up=True, rake=-0.2, splay=-sx * 0.06); ti += 1
for xx in (-1.25, 0.0, 1.25):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -16.25), 1.5, up=True, rake=-0.3); ti += 1

# the "crests" of the rig: a tuft of long feathers behind each eye, swept back (they lift with its mood and display)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.0, -7.0, -3.5), field=True, region="head")
    for k in range(4):
        cube(c, -0.5 + sx * 0.25 * k, -1.0 - 0.75 * k, -1.5 + k * 1.5, 1.0, 1.5 + 0.75 * k, 1.0, "feather")
# a crown of short feathers over the back of the skull
feather_row("head", frange(-8.0, -1.0, 2.25), -7.25, [(-1.5, 0.8), (1.5, 0.8)], 1.75, 2.5, -1.3, 0.6)

# ============================================================== tail: long and stiff, feather-fringed, a broad fan of plumes (a swimmer's rudder)
TAIL_W = [10.5, 9.25, 8.0, 7.0, 6.0, 5.0, 4.0, 3.25, 2.5, 1.75]
TAIL_H = [10.5, 9.25, 8.0, 6.75, 5.75, 4.75, 3.75, 3.0, 2.25, 1.75]
TAIL_L = [10.5, 11, 11, 11, 10.5, 10.5, 10, 10, 9.5, 9]
TAIL_R = [-0.14, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out stiff
prev, pv = "hips", (0, -3, 9.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 4:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
# the fan: pairs of long barred plumes along the last segments, spreading wider toward the tip
vi = 0
for seg, spreads, L in (("tail7", (0.6,), 9.0), ("tail8", (0.45, 0.8), 12.0), ("tail9", (0.3, 0.6, 0.95), 15.0),
                        ("tail10", (0.0, 0.22, 0.5, 0.8), 18.0)):
    for k, sp in enumerate(spreads):
        sides = (0,) if sp == 0.0 else (-1, 1)
        for sx in sides:
            ln = L * (1.0 - 0.12 * k) * rng.uniform(0.94, 1.06)
            vane(seg, f"tailFan{vi}", (sx * 0.75, -0.25 - 0.1 * k, 1.0 + k * 0.6), (-0.05 - 0.03 * k, sx * sp, 0),
                 ln, 2.75 - 0.25 * k, along="x", group="feather"); vi += 1

# ============================================================== legs: raptor legs (same pivot lengths as the others)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 8.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (5.25, 12.0, 7.25), n=8, m=3)      # lean drumstick
    ellipsoid(th, (0, 16, -1.25), (3.75, 3.5, 4.5), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (3.25, 9.5, 3.75), n=6, m=3)               # long slender shin
    ellipsoid(sh, (0, 13.5, 0.25), (2.5, 3.0, 2.75), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.25, 7.75, 2.5), n=5, m=2)                 # long metatarsus
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.0, 0, -3.75, 6.0, 3.0, 6.25)
    # the two weight-bearing toes (III middle, IV outer)
    for j, (tx, yaw, tl) in ((1, (-sx * 0.5, 0.0, 6.5)), (2, (sx * 2.0, -sx * 0.22, 5.75))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.25), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.25, 0, -tl * 0.55, 2.5, 2.75, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.0, 0.25, -tl * 0.5, 2.0, 2.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.75, 1.5, 1.25], [1.25, 0.75, 0.5], 0.3, depth_scale=0.9)
    # toe II, held up off the ground: the big hooked sickle claw
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 2.25, -0.25, -2.0), (-0.55, sx * 0.18, 0), region="foot")
    bevel(s1, -1.0, -0.5, -3.5, 2.0, 2.5, 4.0)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.25, -3.25), (-0.5, 0, 0), region="foot")
    cube(s2, -0.875, -0.25, -2.25, 1.75, 1.75, 2.5)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, -0.5, -2.0), (-2.5, 0, 0),
               [2.0, 2.0, 1.75, 1.5, 1.25], [1.25, 1.0, 1.0, 0.75, 0.5], 0.42)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.0), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: long, thin, three hooked claws, a fan of flight feathers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 5.5, 3.0, -29.0), (0.35, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (2.0, 5.75, 2.25), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 9.75, 0), (-1.55, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 4.75, 0), (1.75, 5.5, 2.0), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 9.75, 0), (0.75, 0, 0), field=True, region="arm")
    cube(hd, -1.75, 0, -1.25, 3.5, 2.75, 2.5)
    fingers = [(-1.25, 6.25, 0.07), (0.0, 7.0, 0.0), (1.25, 6.0, -0.07), (sx * 2.0, 2.5, sx * 0.55)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 2.5, -0.25 if not thumb else -0.75),
                  (0.25 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.22, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        sc = 0.7 if thumb else 1.0
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                   [q(2.25 * sc), q(2.0 * sc), q(1.75 * sc), 1.25], [1.0, 0.75, 0.5, 0.25], 0.32)
    # flight feathers along the back edge of the forearm (secondaries) and the hand (primaries): small wings
    for k in range(6):
        vane(f"{nm}Forearm", f"{nm}Secondary{k}", (0, 1.0 + k * 1.5, 1.5), (0.25 + 0.04 * k, 0, 0), 7.0 + k * 0.5, 2.0)
    for k in range(3):
        vane(f"{nm}Hand", f"{nm}Primary{k}", (0, 0.5 + k * 0.9, 1.0), (0.45 + 0.12 * k, 0, 0), 9.0 - k * 0.75, 2.0)
    for k in range(3):                                                     # coverts over the upper arm
        feather(f"{nm}UpperArm", f"feather{fi}", (sx * 1.25, 2.0 + k * 2.75, 1.25), (-2.5 + 0.12 * k, 0, sx * 0.3), 2.5, 5.0 - 0.5 * k); fi += 1

# ============================================================== the feather coat: a thick, insulating plumage (cold-hardy)
feather_row("neck3", frange(-8, 0, 2.0), -3.25, [(0, 1.0), (-2.5, 0.85), (2.5, 0.85)], 2.75, 4.75, -1.35, 0.9)
feather_row("neck2", frange(-8.5, 0, 2.0), -3.5, [(0, 1.0), (-2.75, 0.9), (2.75, 0.9)], 3.0, 5.25, -1.35, 0.95)
feather_row("neck1", frange(-9.5, 0, 2.0), -4.0, [(0, 1.0), (-3.0, 0.9), (3.0, 0.9)], 3.25, 5.75, -1.3, 1.0)
feather_row("body", frange(-32, -3, 2.5), -9.0, [(0, 1.0), (-3.5, 0.9), (3.5, 0.9)], 3.25, 6.0, -1.3, 1.0)
feather_row("hips", frange(-6, 10, 2.5), -8.5, [(0, 1.0), (-3.5, 0.9), (3.5, 0.9)], 3.25, 6.0, -1.3, 1.0)
for n in range(1, 7):                                                    # a fringe down the tail, shorter toward the tip
    w, l, h = TAIL_W[n - 1], TAIL_L[n - 1], TAIL_H[n - 1]
    sc = max(0.55, 1.0 - (n - 1) * 0.09)
    feather_row(f"tail{n}", frange(0.5, l - 1.0, 2.5), -h / 2 + 0.5, [(0, 1.0), (-w * 0.3, 0.85), (w * 0.3, 0.85)],
                3.0 * sc, 5.5 * sc, -1.4, 0.9)
for sx, nm in ((1, "left"), (-1, "right")):                                  # feathered "trousers" on the thighs
    for k, (yy, zz) in enumerate(((3.0, 4.0), (6.5, 4.5), (10.0, 4.0), (13.0, 3.0))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 3.25, yy, zz), (-2.6 + 0.1 * k, 0, sx * 0.25), 3.25, 5.5 - 0.4 * k); fi += 1
    for k, (yy, zz) in enumerate(((2.0, -4.0), (6.0, -5.0), (10.0, -4.5))):  # and down the outside of the thigh
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 5.0, yy, zz + 2.0), (-2.9 + 0.1 * k, sx * 0.2, sx * 0.9), 2.75, 4.75); fi += 1

EYES = [(sx * EYE_X, -5.5, -10.75) for sx in (-1, 1)]
# The lateral band (the raptor painter's STRIPE; mostly under the plumage - it shows on the bare face and the tail).
STRIPE = [("head", (4.5, -1.5, -13.0)), ("head", (5.25, -0.5, -7.5)), ("neck3", (3.5, 1.5, -5.0)), ("neck3", (3.75, 1.25, -1.0)),
          ("neck2", (4.0, 1.25, -5.0)), ("neck2", (4.25, 1.0, -1.0)), ("neck1", (4.5, 1.0, -5.0)), ("neck1", (4.75, 0.75, -1.0)),
          ("body", (6.25, -1.75, -30.0)), ("body", (7.25, -3.5, -24.0)), ("body", (7.25, -4.0, -16.0)),
          ("body", (6.25, -4.25, -8.0)), ("body", (6.0, -4.0, -2.0)), ("hips", (7.0, -3.5, -3.0)), ("hips", (7.25, -3.5, 4.0)),
          ("hips", (6.0, -3.0, 9.0))] + \
         [(f"tail{i + 1}", (TAIL_W[i] / 2 - 0.25, -0.5, TAIL_L[i] * f)) for i in range(8) for f in (0.3, 0.8)]
STRIPE_W = [0.8, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 0.95, 0.9, 0.85, 0.8] + \
           [max(0.35, 0.75 - i * 0.055) for i in range(16)]
print("feathers", fi, "tail fan", vi, "teeth", ti)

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


RECIPE = "geometry_achillobator"     # painted with the Achillobator's recipe (the raptor's bare skin + the plumage), in its own schemes

# ============================================================== skins (the Achillobator's recipe keys: coat = the plumage,
# dark to light; breast = a paler breast; bars / streaks = barring and shaft streaks; cape = a mantle; feather = the
# contour tufts; flight = the vanes (dark, mid, pale tip); face = the bare face; the rest are the raptor's skin keys)
SKINS = {
    # Dominion (Jurassic World Dominion, 2022): fiery red and orange plumage, darker crimson over the back, a
    # golden-orange breast, orange vanes with dark tips, a grey-pink face
    "dominion": dict(base=(150, 70, 44), stripe=(70, 30, 22), belly=(214, 150, 100), accent=(128, 56, 36),
                     spike_l=(210, 150, 100), spike_d=(60, 26, 20), claw0=(24, 20, 18), claw1=(130, 110, 96),
                     ring=(46, 24, 20), iris=((250, 210, 80), (200, 130, 30)), stripe_amt=0.4, blotch_amt=0.3,
                     dorsal_stripes=True, eye_glow=120,
                     gold=((80, 34, 24), (110, 50, 34), (52, 22, 16)), band_width=0.9,
                     coat=((118, 30, 20), (178, 58, 30), (218, 104, 44), (240, 156, 74)),
                     breast=((242, 172, 92), (190, 96, 46)), streaks=((96, 24, 18), 0.3),
                     cape=((112, 26, 20), 0.7),
                     feather=((200, 70, 34), (112, 30, 20)),
                     flight=((70, 24, 18), (206, 84, 34), (246, 170, 84)),
                     face=((150, 110, 100), (176, 136, 122), (90, 60, 54))),
    # Provence (natural): a rusty kite - russet plumage streaked dark, a buff breast, barred vanes
    "provence": dict(base=(150, 106, 72), stripe=(70, 46, 30), belly=(222, 196, 156), accent=(128, 88, 58),
                     spike_l=(204, 172, 130), spike_d=(66, 44, 30), claw0=(24, 20, 18), claw1=(120, 104, 86),
                     ring=(52, 36, 26), iris=((246, 190, 70), (180, 110, 24)), stripe_amt=0.55, blotch_amt=0.4,
                     dorsal_stripes=True, eye_glow=120,
                     gold=((96, 64, 44), (124, 86, 58), (70, 46, 32)), band_width=0.9,
                     coat=((92, 52, 30), (146, 86, 48), (186, 126, 76), (222, 176, 124)),
                     breast=((232, 210, 172), (166, 120, 80)), streaks=((70, 40, 24), 0.45),
                     feather=((160, 96, 54), (84, 48, 28)),
                     flight=((60, 40, 28), (150, 102, 64), (224, 196, 150)), bars=((70, 44, 28), 0.4),
                     face=((164, 130, 100), (188, 156, 124), (100, 76, 56))),
    # Frostfire (natural, a winter coat): frost-white and pale grey with a flame-orange face and crest, cold-hardy
    "frostfire": dict(base=(200, 196, 190), stripe=(120, 116, 112), belly=(236, 234, 228), accent=(180, 176, 170),
                      spike_l=(232, 230, 224), spike_d=(110, 106, 100), claw0=(26, 26, 28), claw1=(124, 120, 116),
                      ring=(70, 64, 60), iris=((250, 170, 60), (200, 90, 20)), stripe_amt=0.35, blotch_amt=0.3,
                      dorsal_stripes=True, eye_glow=120,
                      gold=((150, 146, 140), (170, 166, 160), (120, 116, 110)), band_width=0.9,
                      coat=((128, 128, 130), (178, 178, 180), (214, 214, 214), (240, 240, 238)),
                      breast=((246, 244, 240), (196, 194, 190)), bars=((140, 140, 144), 0.35),
                      cape=((236, 120, 46), 0.75, ("head",)),
                      feather=((220, 220, 220), (150, 150, 154)),
                      flight=((96, 96, 100), (190, 190, 192), (246, 246, 244)),
                      face=((224, 150, 110), (240, 176, 134), (140, 80, 56))),
    # Cormorant (natural, a diving bird's look): glossy black-green plumage with a bronze sheen, an orange throat
    "cormorant": dict(base=(52, 56, 52), stripe=(26, 28, 26), belly=(110, 104, 90), accent=(44, 48, 44),
                      spike_l=(100, 104, 96), spike_d=(20, 22, 20), claw0=(16, 16, 16), claw1=(90, 90, 86),
                      ring=(24, 26, 24), iris=((90, 200, 120), (30, 130, 70)), stripe_amt=0.3, blotch_amt=0.3,
                      dorsal_stripes=True, eye_glow=130,
                      gold=((40, 42, 38), (56, 60, 54), (26, 28, 26)), band_width=0.9,
                      coat=((20, 26, 24), (38, 50, 44), (66, 80, 66), (120, 104, 70)),
                      breast=((70, 70, 62), (36, 40, 36)), streaks=((100, 84, 50), 0.35),
                      feather=((44, 58, 50), (20, 26, 22)),
                      flight=((18, 22, 20), (48, 60, 52), (110, 100, 74)),
                      face=((210, 130, 60), (230, 160, 84), (120, 70, 34))),
    # Olympus (natural): golden-orange with a black mantle and a black-tipped tail fan - the "fire thief"
    "olympus": dict(base=(176, 120, 60), stripe=(70, 44, 24), belly=(232, 204, 150), accent=(150, 100, 50),
                    spike_l=(220, 186, 130), spike_d=(56, 36, 22), claw0=(22, 20, 18), claw1=(120, 104, 84),
                    ring=(44, 30, 20), iris=((246, 220, 100), (190, 150, 40)), stripe_amt=0.45, blotch_amt=0.35,
                    dorsal_stripes=True, eye_glow=120,
                    gold=((90, 60, 34), (120, 82, 46), (60, 40, 24)), band_width=0.9,
                    coat=((150, 84, 26), (206, 136, 52), (234, 178, 84), (246, 214, 140)),
                    breast=((248, 226, 170), (204, 150, 80)),
                    cape=((26, 22, 20), 0.85),
                    feather=((220, 150, 60), (130, 76, 28)),
                    flight=((24, 20, 18), (196, 128, 50), (240, 200, 120)),
                    face=((170, 132, 96), (196, 160, 120), (100, 74, 52))),
}
