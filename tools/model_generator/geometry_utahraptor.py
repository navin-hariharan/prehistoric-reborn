"""Utahraptor ostrommaysi - geometry on the shared rig (the Velociraptor's frame: same part names and leg pivot lengths
as the Velociraptor, the Indoraptor and the Achillobator, so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The largest dromaeosaurid known: Early Cretaceous Cedar Mountain Formation of Utah (~135-130 Ma; Kirkland, Gaston &
Burge 1993; named for John Ostrom and Chris Mays), ~6-7 m long and ~300-500 kg. From the fossils (the Stikes Quarry
"megablock" alone holds adults, juveniles and hatchlings together) and the recent studies of its skull:
 - a long, DEEP, robust skull: a tall snout with a gently CONVEX top (a slight Roman nose over the nostrils), a deep,
   heavy lower jaw with big serrated teeth - built for a stronger bite than the slender Velociraptor's
 - a thick S-curved neck under a heavy ruff; a deep, broad chest; stout, powerful arms with three big hooked claws
 - massive legs - a short, thick metatarsus (a grappler, not a sprinter) and the famous SICKLE CLAW on the second toe:
   ~22-24 cm along the curve in life, held up off the ground
 - a feathered body (the quill knobs of its relatives): a crest of long plumes over the crown and nape, a heavy ruff,
   a fan of flight feathers on the arms and a broad fan of plumes at the end of the long, stiffened tail"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1993071500)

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

# ============================================================== torso: robust and heavy-set - a deep barrel chest, broad hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (8.0, 8.75, 10.5), n=8, m=3)             # broad pelvis & haunches
ellipsoid(hips, (0, -7.75, 2.5), (5.25, 3.5, 10.0), n=4, m=2, clip=(-99, -5))   # sacrum ridge
ellipsoid(hips, (0, 3.5, 5.0), (5.5, 4.5, 6.5), n=4, m=2, clip=(2, 99))   # the pubic boot under the hips

body = part("body", "hips", (0, -1.5, -8), (-0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.75, -5), (7.5, 8.0, 7.75), n=6, m=3)               # a thick waist
ellipsoid(body, (0, -2.0, -18.5), (9.0, 10.25, 12.5), n=8, m=3)           # deep barrel chest
ellipsoid(body, (0, -8.75, -16), (5.0, 3.25, 14.5), n=4, m=2, clip=(-99, -6))  # dorsal muscle line
ellipsoid(body, (0, -4.0, -30.0), (8.0, 8.0, 6.75), n=6, m=3)             # heavy shoulders / neck base
rib = part("ribcage", "body", (0, 5.75, -18), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (8.0, 5.75, 10.25), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: thick and muscular, S-curved
neck1 = part("neck1", "body", (0, -4.25, -34.75), (-0.46, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (5.75, 6.25, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (5.0, 5.5, 6.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 4.75, -3.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (4.0, 2.25, 5.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (4.5, 5.0, 5.75), n=6, m=3, axis="z")

# ============================================================== head: big, DEEP and robust - a tall, blunt snout, heavy jaws
head = part("head", "neck3", (0, -0.5, -7.5), (0.40, 0, 0), field=True, region="head")
bevel(head, -5.5, -8.0, -12.0, 11, 11, 12.25)                              # broad, tall cranium
bevel(head, -6.0, -3.25, -10.0, 12, 6.25, 9.0)                             # bulging jaw muscles
bevel(head, -4.25, -7.25, -23.5, 8.5, 8.75, 13, faces_full={"bottom": "mouth"})   # the long, deep maxilla
bevel(head, -3.5, -6.5, -27.25, 7.0, 7.75, 4.5, faces_full={"bottom": "mouth"})   # deep snout tip
cube(head, -2.0, -8.25, -25.5, 4.0, 1.0, 14.0)                              # nasal ridge
cube(head, -1.75, -9.0, -22.75, 3.5, 0.75, 7.0)                            # the gently convex "Roman nose"
cube(head, -1.25, -9.5, -21.25, 2.5, 0.5, 3.5)
EYE_X = 5.5
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-6.25, 2.25), -8.75, -14.5, 2.25, 1.5, 8.0)              # heavy brow ridge over the eye
    cube(head, xo(-6.25, 1.0), -7.0, -8.0, 1.0, 2.5, 2.0)                  # postorbital bar
    cube(head, xo(-4.75, 0.75), -4.75, -23.0, 0.75, 1.75, 12.0)            # upper lip line (the deep maxilla)
    cube(head, xo(-6.25, 0.75), -1.5, -9.0, 0.75, 3.5, 6.0)                # cheek
    cube(head, xo(-5.65, 0.5), -7.25, -12.5, 0.5, 2.5, 3.0, "eye")         # eye (under the brow)
    cube(head, xo(-6.0, 1.0), -4.75, -12.75, 1.0, 0.75, 3.5)               # lower eyelid
    cube(head, xo(-4.25, 0.5), -4.0, -19.5, 0.5, 2.0, 3.5)                 # the antorbital hollow's rim
    n = part(f"nostril{LR}", "head", (sx * 3.0, -5.5, -26.0), field=True, region="head")
    cube(n, -0.375, -0.75, -1.0, 0.75, 1.5, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 5.53, -9.5, -10.875), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.5, 3.75, "lid")

jaw = part("jaw", "head", (0, 2.25, -10.0), (0.08, 0, 0), field=True, region="head")
cube(jaw, -4.25, 0.25, -17.0, 8.5, 3.5, 18.0, "skin", {"top": "mouth"})
bevel(jaw, -3.75, 2.25, -16.5, 7.5, 4.0, 16.0)                             # deep, heavy dentary
bevel(jaw, -5.5, -0.75, -2.0, 11.0, 5.75, 6.25)                            # jaw joint
for sx in (-1, 1):
    cube(jaw, -4.75 if sx < 0 else 4.0, 0.75, -14.75, 0.75, 2.75, 12.75)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.25, -0.5, -13.0, 4.5, 1.0, 13.5, "tongue")

# teeth: fewer, bigger, serrated and backward-curved (the robust maxilla held ~11 big teeth a side)
ti = 0
for sx in (-1, 1):
    zs = [-25.75, -24.0, -22.25, -20.5, -18.75, -17.0, -15.25, -13.5, -11.75]
    for k, zz in enumerate(zs):
        ln = [2.75, 3.25, 3.25, 3.0, 2.75, 2.5, 2.25, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        tooth("head", f"toothU{ti}", (sx * (3.75 if zz > -23 else 3.25), 1.5, zz), ln, rake=0.24, splay=sx * 0.08); ti += 1
for xx in (-1.75, 0.0, 1.75):
    tooth("head", f"toothU{ti}", (xx, 1.25, -26.75), 2.5, rake=0.28); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-15.5, -13.75, -12.0, -10.25, -8.5, -6.75, -5.0]):
        ln = [2.5, 2.75, 2.5, 2.25, 2.0, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        tooth("jaw", f"toothL{ti}", (sx * 3.5, 0.6, zz), ln, up=True, rake=-0.2, splay=-sx * 0.06); ti += 1
for xx in (-1.5, 0.0, 1.5):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -16.5), 2.25, up=True, rake=-0.3); ti += 1

# the "crests" of the rig: a tuft of long feathers behind each eye, swept back (they lift with its mood and display)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.25, -8.0, -4.0), field=True, region="head")
    for k in range(5):
        cube(c, -0.5 + sx * 0.25 * k, -1.0 - 0.9 * k, -1.5 + k * 1.75, 1.0, 1.75 + 0.9 * k, 1.0, "feather")
# a crest of long plumes from the brow back over the crown (they lift with its mood and in its display)
feather_row("head", frange(-14.0, -1.0, 1.75), -8.5, [(0, 1.0), (-1.75, 0.8), (1.75, 0.8)], 2.25, 5.5, -1.15, 0.5)

# ============================================================== tail: long and stiffened, feather-fringed, a fan of plumes at the tip
TAIL_W = [11.5, 10.0, 8.5, 7.25, 6.0, 5.0, 4.0, 3.25, 2.5, 1.75]
TAIL_H = [11.75, 10.25, 8.75, 7.25, 6.0, 5.0, 4.0, 3.0, 2.25, 1.75]
TAIL_L = [10.5, 11, 11, 11, 10.5, 10.5, 10, 10, 9.5, 9]
TAIL_R = [-0.14, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out stiff
prev, pv = "hips", (0, -3, 10.0)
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
            vane(seg, f"tailFan{vi}", (sx * 0.75, -0.25 - 0.1 * k, 1.0 + k * 0.6), (-0.05 - 0.03 * k, sx * sp * 1.12, 0),
                 ln * 1.08, 3.0 - 0.25 * k, along="x", group="feather"); vi += 1

# ============================================================== legs: raptor legs (same pivot lengths), massive thighs
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.75, -0.5), (6.5, 13.0, 8.5), n=8, m=3)       # massive drumstick (a long, stout femur)
    ellipsoid(th, (0, 16, -1.25), (4.5, 3.75, 5.25), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (4.0, 9.5, 4.5), n=6, m=3)                 # stout shin (the tibia shorter than the femur)
    ellipsoid(sh, (0, 13.5, 0.25), (3.0, 3.0, 3.25), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (3.25, 7.75, 3.5), n=5, m=2)                 # short, very thick metatarsus (a grappler)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.5, 0, -4.25, 7.0, 3.25, 7.0)
    # the two weight-bearing toes (III middle, IV outer)
    for j, (tx, yaw, tl) in ((1, (-sx * 0.5, 0.0, 7.25)), (2, (sx * 2.5, -sx * 0.22, 6.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.25, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.5], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    # toe II, held up off the ground: the big hooked sickle claw
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 2.75, -0.25, -2.0), (-0.55, sx * 0.18, 0), region="foot")
    bevel(s1, -1.25, -0.5, -4.0, 2.5, 3.0, 4.5)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.25, -3.75), (-0.5, 0, 0), region="foot")
    cube(s2, -1.125, -0.25, -2.5, 2.25, 2.0, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, -0.5, -2.25), (-2.5, 0, 0),
               [3.5, 3.5, 3.25, 2.75, 2.25, 1.5, 1.0], [2.25, 2.0, 1.75, 1.5, 1.0, 0.75, 0.5], 0.36)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: strong, three hooked claws, a fan of flight feathers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.75, 3.0, -29.75), (0.35, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (3.25, 6.0, 3.5), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 9.75, 0), (-1.55, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 4.75, 0), (2.75, 5.75, 3.0), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 9.75, 0), (0.75, 0, 0), field=True, region="arm")
    cube(hd, -2.0, 0, -1.5, 4.0, 3.0, 3.0)
    fingers = [(-1.25, 6.0, 0.07), (0.0, 6.75, 0.0), (1.25, 5.75, -0.07), (sx * 2.25, 3.0, sx * 0.55)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 2.75, -0.25 if not thumb else -0.75),
                  (0.25 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.625, 0, -0.625, 1.25, q(fl * 0.55), 1.25)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.22, 0, 0), region="arm")
        cube(f2, -0.5, 0, -0.5, 1.0, q(fl * 0.45), 1.0)
        sc = 0.8 if thumb else 1.0
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                   [q(3.0 * sc), q(2.75 * sc), q(2.25 * sc), 1.5], [1.5, 1.25, 0.75, 0.25], 0.34)
    # flight feathers along the back edge of the forearm (secondaries) and the hand (primaries), trailing back/down
    for k in range(6):
        vane(f"{nm}Forearm", f"{nm}Secondary{k}", (0, 1.0 + k * 1.5, 1.75), (0.25 + 0.04 * k, 0, 0),
             7.5 + k * 0.5, 2.25)
    for k in range(3):
        vane(f"{nm}Hand", f"{nm}Primary{k}", (0, 0.5 + k * 0.9, 1.25), (0.45 + 0.12 * k, 0, 0), 9.5 - k * 0.75, 2.25)
    # covert feathers over the upper arm (the shoulder of the folded wing)
    for k in range(3):
        feather(f"{nm}UpperArm", f"feather{fi}", (sx * 1.5, 2.0 + k * 2.75, 1.5), (-2.5 + 0.12 * k, 0, sx * 0.3), 3.0, 5.5 - 0.5 * k); fi += 1

# ============================================================== the feather coat: a ruff on the neck, plumes down the back
feather_row("neck3", frange(-8, 0, 2.0), -4.0, [(0, 1.0), (-2.75, 0.85), (2.75, 0.85)], 3.0, 5.0, -1.35, 0.9)
feather_row("neck2", frange(-8.5, 0, 2.0), -4.5, [(0, 1.0), (-3.0, 0.9), (3.0, 0.9)], 3.25, 5.75, -1.35, 0.95)
feather_row("neck1", frange(-9.5, 0, 2.0), -5.0, [(0, 1.0), (-3.5, 0.9), (3.5, 0.9)], 3.5, 6.25, -1.3, 1.0)
feather_row("body", frange(-32, -3, 2.5), -10.25, [(0, 1.0), (-4.0, 0.9), (4.0, 0.9)], 3.5, 6.5, -1.3, 1.0)
feather_row("hips", frange(-6, 10, 2.5), -9.75, [(0, 1.0), (-4.0, 0.9), (4.0, 0.9)], 3.5, 6.5, -1.3, 1.0)
for n in range(1, 7):                                                    # a fringe down the tail, shorter toward the tip
    w, l, h = TAIL_W[n - 1], TAIL_L[n - 1], TAIL_H[n - 1]
    sc = max(0.55, 1.0 - (n - 1) * 0.09)
    feather_row(f"tail{n}", frange(0.5, l - 1.0, 2.5), -h / 2 + 0.5, [(0, 1.0), (-w * 0.3, 0.85), (w * 0.3, 0.85)],
                3.25 * sc, 6.0 * sc, -1.4, 0.9)
for sx, nm in ((1, "left"), (-1, "right")):                                  # feathered "trousers" on the thighs
    for k, (yy, zz) in enumerate(((3.0, 4.5), (6.5, 5.0), (10.0, 4.5), (13.0, 3.5))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 4.0, yy, zz), (-2.6 + 0.1 * k, 0, sx * 0.25), 3.5, 6.0 - 0.4 * k); fi += 1
    for k, (yy, zz) in enumerate(((2.0, -4.5), (6.0, -5.75), (10.0, -5.0))):  # and down the outside of the thigh
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 6.0, yy, zz + 2.0), (-2.9 + 0.1 * k, sx * 0.2, sx * 0.9), 3.0, 5.0); fi += 1

# ============================================================== the saddle (shown only when saddled: the renderer)
# one seat over the chest, between the shoulders and the hips, riding on top of the feather coat; a hide blanket under it
sad = part("saddle", "body", (0, -12.75, -17.0), field=True, region="body")
cube(sad, -6.5, 0.0, -8.0, 13.0, 1.0, 16.0, "saddle")                              # the blanket over the feathers
for sx in (-1, 1):
    cube(sad, (6.0 if sx > 0 else -6.75), 0.5, -7.5, 0.75, 8.5, 15.0, "saddle")    # its sides hanging down the flanks
cube(sad, -4.0, -1.75, -4.5, 8.0, 1.75, 9.0, "saddle")                             # the seat
cube(sad, -3.25, -3.5, 3.5, 6.5, 2.0, 1.5, "saddle")                               # the cantle (back)
cube(sad, -2.25, -3.25, -5.0, 4.5, 1.75, 1.25, "saddle")                           # the pommel
cube(sad, -0.5, -4.5, -5.0, 1.0, 1.5, 1.0, "buckle")                               # the horn to hold on to
for sx in (-1, 1):                                                               # the girth strap round the chest
    cube(sad, (6.75 if sx > 0 else -7.75), 8.5, -1.0, 1.0, 10.0, 1.5, "strap")
    cube(sad, (6.5 if sx > 0 else -8.0), 14.0, -1.25, 1.5, 1.5, 2.0, "buckle")
    cube(sad, (6.75 if sx > 0 else -7.75), 3.0, 0.75, 1.0, 1.0, 5.0, "strap")       # the stirrup leathers ...
    cube(sad, (7.0 if sx > 0 else -8.25), 7.5, 0.5, 1.25, 1.0, 3.0, "buckle")      # ... and their irons

EYES = [(sx * EYE_X, -6.0, -11.0) for sx in (-1, 1)]   # (unchanged: the cranium is the Achillobator's)
# The lateral band (the raptor painter's STRIPE; mostly under the plumage here - it shows on the bare face and the tail).
STRIPE = [("head", (5.0, -1.5, -14.0)), ("head", (5.75, -0.5, -7.5)), ("neck3", (4.25, 1.5, -5.0)), ("neck3", (4.5, 1.25, -1.0)),
          ("neck2", (4.75, 1.25, -5.0)), ("neck2", (5.0, 1.0, -1.0)), ("neck1", (5.5, 1.0, -5.0)), ("neck1", (5.75, 0.75, -1.0)),
          ("body", (7.25, -1.75, -30.0)), ("body", (8.5, -3.5, -24.0)), ("body", (8.75, -4.0, -16.0)),
          ("body", (7.5, -4.25, -8.0)), ("body", (7.25, -4.0, -2.0)), ("hips", (8.25, -3.5, -3.0)), ("hips", (8.5, -3.5, 4.0)),
          ("hips", (7.0, -3.0, 9.0))] + \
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

