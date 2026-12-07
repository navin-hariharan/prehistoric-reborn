"""Monolophosaurus jiangi - geometry on the shared rig (the Allosaurus' frame: the same part names, identical leg pivots,
so every animation and the gait calibration carry over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's model scale: Monolophosaurus.MONO_MODEL_SCALE makes it ~8 blocks from snout to tail tip).

The "single-crested lizard" (Zhao & Currie 1993: the Shishugou Formation of Xinjiang, Middle Jurassic, ~165 million
years ago), a ~5.5 m early tetanuran - lighter than an Allosaurus:
 - THE CREST: one long, tall midline crest of the nasal and premaxillary bones, running from just behind the nostrils
   back over the eyes, flat-topped and highest over the snout, its sides hollowed by air spaces (drawn as dished
   panels); keratin-covered and colourful (painted with the scheme's crest colours)
 - a long, fairly low skull with no lacrimal horns; big blade teeth
 - a slender neck and body, long arms with three clawed fingers, long legs; a low midline row of small scales"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1993)

# Built on a 1/4-unit grid and painted at 4 texture pixels per unit (like the Indominus and the T. rex).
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


def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def scute(parent, name, pivot, rot, base, height, group, length=None):
    """Crocodilian osteoderm: a keeled bony plate (two steps) growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    ln = length or base * 1.2
    b2 = max(0.5, q(base * 0.5))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.5))
    cube(s, -base / 2, -h1, -ln / 2, base, h1 + 0.5, ln, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.25, -ln * 0.35, b2, h2, ln * 0.7, "scute")
    return s



# ============================================================== torso: deep but narrow chest, lean waist
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1, 1.5), (10.0, 11.0, 12.5), n=8, m=3)              # pelvis & haunches
ellipsoid(hips, (0, -8.25, 2.5), (6.0, 4.75, 11), n=4, m=3, clip=(-99, -6))  # sacrum

body = part("body", "hips", (0, -1.5, -8), (-0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.75, -5), (8.75, 10.0, 8.5), n=7, m=3)              # the lean waist
ellipsoid(body, (0, -2.25, -24), (9.75, 12.0, 15.0), n=9, m=4)           # a lighter, narrow chest
ellipsoid(body, (0, -10.0, -19), (6.0, 5.0, 19), n=5, m=3, clip=(-99, -8))  # the dorsal muscle line
ellipsoid(body, (0, -4.25, -36), (9.25, 9.75, 7.5), n=7, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -20), field=True, region="body")
ellipsoid(rib, (0, 1.5, -4), (9.5, 7.5, 12.5), n=6, m=3, clip=(-1, 99))   # belly (it breathes)

# ============================================================== neck: S-curved and muscular
neck1 = part("neck1", "body", (0, -3.25, -37.5), (-0.42, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.5), (8.0, 8.75, 8.75), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.25), (-0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (7.25, 8.0, 8.25), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 6.75, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.5), (5.25, 3.0, 6.75), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -9.25), (0.14, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (6.75, 7.5, 7.25), n=6, m=3, axis="z")

# ============================================================== head: long and low, THE CREST along the top, no horns
head = part("head", "neck3", (0, -0.75, -7.25), (0.52, 0, 0), field=True, region="head")
bevel(head, -7.75, -9.75, -18.5, 15.5, 13.5, 19)                              # cranium (narrow: eyes on the sides)
bevel(head, -8.5, -4.0, -14.5, 17, 8.5, 12.5)                                 # jaw muscles / jugal
# the long snout tapers down to the tip in three steps (the Allosaurus' wedge-shaped skull in profile)
bevel(head, -6.0, -9.0, -27.0, 12.0, 12.25, 10.5, faces_full={"bottom": "mouth"})   # rear of the snout
bevel(head, -5.5, -8.0, -35.0, 11.0, 11.25, 9.0, faces_full={"bottom": "mouth"})    # mid snout
bevel(head, -4.5, -6.75, -40.0, 9.0, 10.0, 6.0, faces_full={"bottom": "mouth"})     # snout tip
# THE CREST: one tall midline blade on the snout, flat-topped, from behind the nostrils back over the eyes.
# Profile (head-local z -> height above the skull line): a steep front, a long flat top, a gentle fall behind the eyes.
def crest_h(z):
    if z < -38.5 or z > -12.0: return 0.0
    if z < -33.0: return 2.0 + (z + 38.5) / 5.5 * 5.0
    if z < -20.0: return 7.0 + (z + 33.0) / 13.0 * 0.75
    return 7.75 - (z + 20.0) / 8.0 * 6.5
def skull_top(z):
    return -9.75 if z > -27.0 else -9.0 if z > -35.0 else -6.75
CREST_W = 2.25
cz = -38.5
while cz < -12.0 - 1e-6:
    zc = cz + 0.5
    h = q(crest_h(zc))
    if h >= 0.5:
        top = skull_top(zc)
        cube(head, -CREST_W / 2, top - h, cz, CREST_W, h + 1.0, 1.0, "horn")
    cz += 1.0
for sx in (-1, 1):                                       # the dished, hollow sides (air spaces): a thin rim round each
    for z0, ln in ((-31.5, 7.0), (-23.5, 6.0)):
        cube(head, sx * (CREST_W / 2) - (0.25 if sx < 0 else 0.0), -15.75, z0, 0.25, 1.0, ln, "horn")
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the LACRIMAL HORN: a triangular keratin crest in front of and above the eye, rising to a blunt point
    bevel(head, xo(-8.25, 3.0), -10.75, -17.5, 3.0, 2.75, 6.0)               # the brow (postorbital) over the eye
    cube(head, xo(-8.5, 1.5), -7.5, -12.0, 1.5, 3.0, 2.5)                     # postorbital bar behind the eye
    bevel(head, xo(-9.0, 2.5), -2.75, -15.0, 2.5, 5.0, 8.5)                   # big jugal (cheek) under the eye
    cube(head, xo(-6.5, 1.0), -5.5, -34.0, 1.0, 2.5, 18)                      # upper lip bulge
    cube(head, xo(-6.25, 0.75), -8.0, -28.5, 0.75, 3.5, 7.0)                  # the antorbital hollow's rim
    cube(head, xo(-7.9, 0.5), -7.0, -16.0, 0.5, 2.75, 3.25, "eye")           # eye, on the side of the head
    cube(head, xo(-8.25, 1.5), -4.25, -16.25, 1.5, 0.75, 3.75)                # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 3.25, -6.5, -38.0), field=True, region="head")
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.25, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 7.93, -9.5, -14.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (empty: the crest is one midline blade)

jaw = part("jaw", "head", (0, 2.5, -13.5), (0.12, 0, 0), field=True, region="head")
cube(jaw, -5.25, 0.25, -26.0, 10.5, 4.0, 27.0, "skin", {"top": "mouth"})
bevel(jaw, -4.75, 3.0, -25.5, 9.5, 3.75, 24.5)        # slender dentary
bevel(jaw, -7.25, -1.0, -3.0, 14.5, 7.5, 8.5)         # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -5.75 if sx < 0 else 4.75, 0.75, -25.0, 1.0, 3.25, 22)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.75, -0.5, -21.0, 5.5, 1.25, 21.5, "tongue")

def blade(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """Thin, serrated, blade-like tooth: narrow side to side, long front to back, curving back to a point."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.06, 0.06), splay), region="tooth")
    widths = [0.75, 0.75, 0.5, 0.25] if length >= 3.0 else [0.75, 0.5, 0.25]
    fr = [0.34, 0.28, 0.22, 0.16][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.7)

ti = 0
for sx in (-1, 1):
    zs = [-38.0, -35.75, -33.5, -31.25, -29.0, -26.75, -24.5, -22.25, -20.0, -17.75]
    for k, zz in enumerate(zs):
        ln = [3.5, 4.0, 4.25, 4.0, 3.75, 3.5, 3.25, 2.75, 2.5, 2.0][k] * rng.uniform(0.92, 1.08)
        tooth_x = 4.0 if zz < -35 else 4.75
        blade("head", f"toothU{ti}", (sx * tooth_x, 2.25, zz), ln, rake=0.22 + rng.uniform(-0.04, 0.04),
              splay=sx * 0.06); ti += 1
for xx in (-2.75, -1.0, 1.0, 2.75):                                            # premaxillary teeth
    blade("head", f"toothU{ti}", (xx, 2.0, -39.5), 3.0, rake=0.3); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-23.5, -21.25, -19.0, -16.75, -14.5, -12.25, -10.0, -7.75, -5.5]):
        ln = [3.25, 3.75, 3.5, 3.25, 3.0, 2.75, 2.5, 2.0, 1.75][k] * rng.uniform(0.92, 1.08)
        blade("jaw", f"toothL{ti}", (sx * 4.25, 0.6, zz), ln, up=True, rake=-0.2 + rng.uniform(-0.04, 0.04),
              splay=-sx * 0.06); ti += 1
for xx in (-2.5, -0.85, 0.85, 2.5):
    blade("jaw", f"toothL{ti}", (xx, 0.6, -25.25), 2.5, up=True, rake=-0.3); ti += 1

# ============================================================== tail (10 segments, long and tapering)
TAIL_W = [15.5, 13.5, 11.75, 10.0, 8.5, 7.0, 5.75, 4.5, 3.5, 2.5]
TAIL_H = [16.0, 14.0, 12.25, 10.5, 9.0, 7.5, 6.0, 4.75, 3.5, 2.5]
TAIL_L = [12.5, 12.5, 12, 12, 11.5, 11.5, 11, 10.5, 10, 9.5]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.03, 0.04, 0.05, 0.06, 0.08]
prev, pv = "hips", (0, -3, 11)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 5:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.5), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots as the others; long and powerful)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 10.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 5, -0.5), (7.25, 14.0, 10.0), n=8, m=3)        # drumstick
    ellipsoid(th, (0, 16, -1.5), (4.75, 4.25, 6.0), n=4, m=3)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6, 0.75), (4.75, 9.75, 5.75), n=6, m=3)
    ellipsoid(sh, (0, 13, 0.25), (3.75, 4.0, 4.25), n=4, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 5.5, 0), (3.5, 8, 3.75), n=5, m=3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.75, 0, -5.25, 9.5, 3.5, 9.5)
    for j, (tx, ty) in enumerate(((-3.0, 0.28), (0, 0), (3.0, -0.28))):
        tl = 7.25 if j == 1 else 6.25
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.5), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.625, 0, -tl * 0.55, 3.25, 3.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.375, 0.25, -tl * 0.5, 2.75, 2.25, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.25], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.75), (1.1, 0, 0), [1.25, 1.0], [0.75, 0.5], 0.4)

# ============================================================== arms: long and strong, three big hooked claws
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 8.0, 7.0, -33.0), (0.40, 0, -sx * 0.16), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (2.5, 6.0, 2.75), n=5, m=2)                 # a muscular upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 10.0, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.5, 0), (2.0, 4.5, 2.25), n=5, m=2)
    # the hand held palm-in (Allosaurus could not turn its palms down): turned a little toward the body
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 7.5, 0), (0.30, sx * 0.35, 0), field=True, region="arm")
    cube(hd, -1.75, 0, -1.5, 3.5, 2.5, 3.0)
    fingers = [(-1.125, 3.25, 0.18, (2.75, 2.25, 1.5), (1.5, 1.0, 0.5)),     # the thumb: short, the biggest claw
               (0.0, 5.0, 0.0, (2.25, 1.75, 1.25), (1.25, 0.75, 0.5)),
               (1.125, 4.25, -0.14, (1.75, 1.5, 1.0), (1.0, 0.75, 0.5))]
    for j, (fx, fl, fz, cl, cw) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.25, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.3, 0, 0),
                   list(cl), list(cw), 0.42)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== a low midline row of small bony scutes
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, xs, base, height, tilt, group, lift=0.75):
    """xs: (x offset, size scale). Each scute sits on the part's own top surface at its x / z."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.1, 0.1); z = zz + rng.uniform(-0.25, 0.25)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, (-0.3 if xx < -0.5 else 0.3 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-8, -1, 2.5), [(0, 0.8)], 1.75, 1.75, -0.35, "neck")
scute_row("neck2", frange(-10, -1, 2.5), [(0, 0.9)], 1.75, 2.0, -0.35, "neck")
scute_row("neck1", frange(-11, -1, 2.5), [(0, 1.0)], 2.0, 2.25, -0.35, "neck")
scute_row("body", frange(-38, -2, 2.75), [(0, 0.75)], 2.0, 1.25, -0.35, "back")
scute_row("hips", frange(-7, 11, 2.75), [(0, 0.75)], 2.0, 1.25, -0.4, "back")
for n in range(1, 10):
    l = TAIL_L[n - 1]
    scale = max(0.45, 1.0 - (n - 1) * 0.07)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 1.75 * scale, 2.0 * scale, -0.45, "tail", lift=0.5)

EYES = [(sx * 7.65, -5.625, -14.375) for sx in (-1, 1)]
print("scutes", oi, "teeth", ti)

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



# ============================================================== painting (tools/new_species)
RECIPE = "geometry_allosaurus"     # the Allosaurus' painter (its scales, dorsal stripes, the keratin "horn" = the crest)
# Its schemes: Evolution (Jurassic World Evolution's: grey-green with a blue-and-white crest), Tigerstripe (tan with
# black stripes, an orange crest), Shishugou (rusty brown, a red crest), Junggar (grey with a yellow crest) and
# Lakeshore (olive with a turquoise crest).
SKINS = {
    "evolution":       dict(base=(104, 116, 104), stripe=(46, 54, 50), belly=(200, 202, 186), accent=(84, 96, 86),
                            spike_l=(150, 160, 146), spike_d=(46, 52, 48), claw0=(22, 22, 20), claw1=(100, 100, 92),
                            ring=(38, 42, 40), iris=((236, 204, 70), (160, 120, 24)), stripe_amt=0.85, blotch_amt=0.5,
                            dorsal_stripes=True, eye_glow=100, horn=((70, 120, 196), (226, 232, 236)), face=(90, 104, 120)),
    "tigerstripe": dict(base=(176, 146, 98), stripe=(40, 32, 24), belly=(226, 208, 168), accent=(150, 120, 78),
                            spike_l=(200, 176, 130), spike_d=(44, 34, 24), claw0=(24, 20, 16), claw1=(108, 94, 76),
                            ring=(44, 34, 24), iris=((246, 196, 64), (178, 104, 20)), stripe_amt=0.95, blotch_amt=0.4,
                            dorsal_stripes=True, eye_glow=100, horn=((238, 120, 36), (176, 60, 24)), face=(186, 120, 72)),
    "shishugou":       dict(base=(146, 92, 60), stripe=(74, 42, 28), belly=(214, 184, 146), accent=(122, 74, 48),
                            spike_l=(176, 124, 88), spike_d=(70, 40, 26), claw0=(24, 20, 16), claw1=(104, 88, 72),
                            ring=(62, 36, 24), iris=((246, 192, 62), (176, 96, 20)), stripe_amt=0.7, blotch_amt=0.6,
                            dorsal_stripes=True, eye_glow=100, horn=((206, 50, 40), (120, 28, 24)), face=(160, 84, 60)),
    "junggar":         dict(base=(128, 124, 116), stripe=(62, 58, 54), belly=(208, 204, 194), accent=(106, 102, 96),
                            spike_l=(170, 166, 156), spike_d=(60, 56, 52), claw0=(22, 22, 20), claw1=(104, 102, 96),
                            ring=(50, 48, 44), iris=((230, 210, 80), (150, 126, 30)), stripe_amt=0.6, blotch_amt=0.8,
                            spots=True, eye_glow=100, horn=((246, 206, 60), (186, 130, 30)), face=(130, 122, 106)),
    "lakeshore":       dict(base=(100, 108, 70), stripe=(42, 48, 34), belly=(194, 190, 146), accent=(80, 88, 56),
                            spike_l=(160, 160, 118), spike_d=(40, 44, 30), claw0=(20, 20, 16), claw1=(94, 94, 74),
                            ring=(34, 38, 26), iris=((226, 204, 70), (150, 120, 24)), stripe_amt=0.85, blotch_amt=0.55,
                            dorsal_stripes=True, eye_glow=100, horn=((50, 170, 170), (24, 96, 104)), face=(96, 110, 84)),
}
