"""Vastatosaurus rex (V-Rex, King Kong 2005) - geometry on the shared rig (same part names, identical leg pivots,
so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

From the film, the reference art and "The World of Kong": the descendant of Tyrannosaurus on Skull Island - bigger and
bulkier, with a massive, rugged skull, heavy bony brow ridges that give it its scowl, big asymmetric peg-shaped teeth
jutting from the gums, three-fingered arms longer than a T. rex's, a narrow waist between ribcage and hips (it is
surprisingly agile), and pebbly grey-green crocodilian skin with rows of bony scutes along the neck, back, hips and tail."""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1796022264)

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

# ============================================================== torso: barrel chest, a waist, heavy hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1, 1.5), (12.5, 12.5, 14.5), n=8, m=3)            # pelvis & haunches
ellipsoid(hips, (0, -8.5, 3), (8.5, 5, 12), n=4, m=3, clip=(-99, -6))  # sacrum

body = part("body", "hips", (0, -1.5, -8), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -3, -5), (10.75, 11.5, 9), n=7, m=3)                # the waist (narrow ribcage, flexible)
ellipsoid(body, (0, -2.5, -27), (13.5, 14.5, 16.5), n=9, m=4)           # barrel chest
ellipsoid(body, (0, -10.5, -22), (9.5, 5.5, 20), n=5, m=3, clip=(-99, -8))   # dorsal muscle line
ellipsoid(body, (0, -4.5, -40), (11.5, 11.5, 8.5), n=7, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
ellipsoid(rib, (0, 1.5, -5), (12, 8.5, 13.5), n=6, m=3, clip=(-1, 99)) # deep belly (it breathes)

# ============================================================== neck: short, thick, S-curved
neck1 = part("neck1", "body", (0, -3.0, -41.5), (-0.36, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.5), (10.5, 10.75, 9), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (10, 10.25, 8.5), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 8.25, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.5), (7, 3.5, 7), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (9.75, 9.75, 7.5), n=6, m=3, axis="z")

# ============================================================== head: massive, rugged, armoured, glowering brows
head = part("head", "neck3", (0, -0.75, -7.5), (0.50, 0, 0), field=True, region="head")
bevel(head, -11.0, -10.5, -18.5, 22, 16, 19.5)                               # broad cranium
bevel(head, -11.75, -4.75, -15, 23.5, 9.5, 14)                               # jaw muscles / jugal flare
bevel(head, -8.0, -9.25, -33, 16, 12.5, 17, faces_full={"bottom": "mouth"})   # deep snout
bevel(head, -6.75, -8.25, -37.5, 13.5, 11, 5.75, faces_full={"bottom": "mouth"})   # blunt snout tip
cube(head, -4.0, -10.25, -35.5, 8, 1.25, 21)                                 # nasal ridge
for k in range(8):                                                           # rough nasal rugosities
    cube(head, -3.0 + (k % 2) * 0.5, -11.0, -34.5 + k * 2.5, 2.0 + (k % 3) * 0.25, 1.0, 1.75)
    cube(head, 1.0 - (k % 2) * 0.5, -11.0, -33.25 + k * 2.5, 2.0, 1.0, 1.5)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the heavy, bony brow ridge that gives it its scowl: a thick shelf over the eye with knobs on top
    bevel(head, xo(-12.5, 5.5), -11.75, -22.0, 5.5, 3.0, 10.5)              # (overhangs the eye: hooded, glowering)
    cube(head, xo(-12.0, 3.0), -12.5, -20.5, 3.0, 1.0, 3.0)                # knobs along the brow
    cube(head, xo(-11.75, 2.5), -12.25, -16.75, 2.5, 0.75, 2.5)
    cube(head, xo(-12.75, 2.25), -10.25, -13.5, 2.25, 2.75, 3.0)            # postorbital knob
    bevel(head, xo(-12.75, 3.5), -3.75, -13.5, 3.5, 6.0, 9.5)               # cheek boss
    for k in range(4):                                                       # knob row along the cheek
        cube(head, xo(-13.0 + (3.5, 1.75, 0.75, 0.0)[k], 1.5), -1.5 + (k % 2) * 0.5, -22.5 + k * 3.0, 1.5, 1.75, 2.0)   # (on the narrowing face)
    cube(head, xo(-9.0, 1.0), -5.75, -32.0, 1.0, 2.0, 16)                   # upper lip bulge
    cube(head, xo(-11.15, 0.5), -9.5, -17.0, 0.5, 2.75, 3.25, "eye")        # eye, deep under the brow
    cube(head, xo(-11.5, 1.5), -6.75, -17.25, 1.5, 0.75, 3.75)              # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 4.75, -8.75, -36.0), field=True, region="head")
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.0, "nostril")                     # (on top of the snout tip)
    lid = part(f"eyelid{LR}", "head", (sx * 10.93, -12.0, -15.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (no crest)
for k, (zz, xx) in enumerate(((-10.5, 0.0), (-7.5, -3.5), (-7.5, 3.5), (-4.5, 0.0), (-2.0, -4.0), (-2.0, 4.0))):
    cube(head, xx - 1.0, -11.25, zz - 1.0, 2.0, 1.0, 2.0)                   # bony knobs on the skull roof

jaw = part("jaw", "head", (0, 2.5, -14), (0.13, 0, 0), field=True, region="head")
cube(jaw, -7.25, 0.25, -23.25, 14.5, 4.5, 24.25, "skin", {"top": "mouth"})
bevel(jaw, -6.5, 3.5, -22.5, 13, 4.75, 22)          # deep dentary
bevel(jaw, -9.25, -1.0, -3.0, 18.5, 8.5, 9.5)        # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -7.75 if sx < 0 else 6.75, 0.75, -22.5, 1.0, 3.5, 20)
    for k in range(4):                                                       # knobbly chin and jaw line
        cube(jaw, (-7.5 if sx < 0 else 6.0), 6.5 + (k % 2) * 0.5, -21.0 + k * 4.5, 1.5, 1.75, 2.25)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -4.0, -0.5, -18.0, 8, 1.25, 19.0, "tongue")

def peg(parent, name, pivot, length, up=False, rake=0.0, splay=0.0, twist=0.3):
    """Thick, peg-shaped, slightly crooked V-Rex tooth."""
    t = part(name, parent, pivot, (rake, rng.uniform(-twist, twist), splay), region="tooth")
    widths = [1.5, 1.25, 1.0, 0.5] if length >= 3.5 else [1.25, 1.0, 0.5]
    fr = [0.34, 0.3, 0.22, 0.14][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.2)

# teeth: big, asymmetric, peg-shaped and crooked, jutting out of the gums even with the mouth shut
tooth = peg
ti = 0
for sx in (-1, 1):
    zs = [-35.0, -32.75, -30.5, -28.25, -26.0, -23.75, -21.5, -19.25, -17.0]
    for k, zz in enumerate(zs):
        ln = [6.0, 7.5, 6.5, 5.5, 6.75, 5.0, 4.5, 3.75, 3.0][k] * rng.uniform(0.85, 1.2)
        tooth("head", f"toothU{ti}", (sx * (7.25 if zz > -33 else 6.25), 2.25, zz + rng.uniform(-0.3, 0.3)), ln,
              rake=rng.uniform(0.0, 0.25), splay=sx * rng.uniform(0.05, 0.3), twist=0.3); ti += 1
for xx in (-3.75, -1.25, 1.25, 3.75):                                         # premaxillary teeth
    tooth("head", f"toothU{ti}", (xx, 2.25, -37.0), rng.uniform(4.0, 5.25), rake=rng.uniform(0.15, 0.35)); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-21.5, -19.25, -17.0, -14.75, -12.5, -10.25, -8.0]):
        ln = [5.0, 5.75, 5.0, 4.5, 4.0, 3.25, 2.75][k] * rng.uniform(0.85, 1.2)
        tooth("jaw", f"toothL{ti}", (sx * 6.25, 0.6, zz + rng.uniform(-0.3, 0.3)), ln, up=True,
              rake=rng.uniform(-0.25, 0.0), splay=-sx * rng.uniform(0.05, 0.3), twist=0.3); ti += 1
for xx in (-3.25, -1.0, 1.0, 3.25):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -22.75), rng.uniform(2.75, 3.5), up=True, rake=-0.25); ti += 1

# ============================================================== tail (10 segments, long, heavy at the base)
TAIL_W = [19, 16.5, 14.5, 12.5, 10.5, 8.75, 7, 5.5, 4, 2.75]
TAIL_H = [18, 15.5, 13.5, 11.75, 10, 8.5, 6.75, 5.25, 4, 2.75]
TAIL_L = [12, 12, 11.5, 11.5, 11, 11, 10.5, 10, 9.5, 9]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.03, 0.04, 0.06, 0.08, 0.10]
prev, pv = "hips", (0, -3, 12)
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
        cube(t, -1.0, -1.0, TAIL_L[i], 2.0, 2.0, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots as the others; massive)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 11.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 5, -0.5), (8.75, 15.5, 11.5), n=8, m=3)        # huge drumstick
    ellipsoid(th, (0, 16, -1.5), (5.75, 4.5, 7), n=4, m=3)                  # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6, 0.75), (6, 10, 7), n=6, m=3)
    ellipsoid(sh, (0, 13, 0.25), (4.5, 4.5, 5), n=4, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 5.5, 0), (4.5, 8, 4.5), n=5, m=3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -5.75, 0, -6.0, 11.5, 3.5, 10.5)
    for j, (tx, ty) in enumerate(((-3.5, 0.28), (0, 0), (3.5, -0.28))):
        tl = 7.5 if j == 1 else 6.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -5.0), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -2.0, 0, -tl * 0.55, 4.0, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.75, 0.25, -tl * 0.5, 3.5, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.25, 2.0, 1.25], [2.0, 1.25, 0.75], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 3.25), (1.1, 0, 0), [1.5, 1.0], [1.0, 0.5], 0.4)

# ============================================================== arms: longer than a T. rex's, three clawed fingers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 11.5, 7.0, -36.0), (0.45, 0, -sx * 0.14), field=True, region="arm")
    ellipsoid(ua, (0, 4.5, 0), (2.75, 6.0, 3.0), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 9.5, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.75, 0), (2.25, 5.0, 2.5), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 8.0, 0), (0.35, 0, 0), field=True, region="arm")
    cube(hd, -2.0, 0, -1.5, 4.0, 2.25, 3.0)
    fingers = [(-1.25, 4.0, 0.12), (0.0, 4.5, 0.0), (1.25, 3.75, -0.12)]
    for j, (fx, fl, fz) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.0, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                   [1.75, 1.5, 1.0], [1.0, 0.75, 0.5], 0.38)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== crocodilian scutes: rows down the neck, back, hips and tail
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, xs, base, height, tilt, group, lift=0.75):
    """xs: (x offset, size scale). Each plate sits on the part's own top surface at its x / z."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.15, 0.15); z = zz + rng.uniform(-0.25, 0.25)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, (-0.3 if xx < -1 else 0.3 if xx > 1 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-9, -1, 2.75), [(-2.0, 1.0), (2.0, 1.0), (-5.5, 0.7), (5.5, 0.7)], 2.25, 2.0, -0.3, "neck")
scute_row("neck2", frange(-11, -1, 2.75), [(-2.25, 1.0), (2.25, 1.0), (-6.0, 0.75), (6.0, 0.75)], 2.5, 2.25, -0.3, "neck")
scute_row("neck1", frange(-12, -1, 2.75), [(-2.5, 1.0), (2.5, 1.0), (-6.5, 0.75), (6.5, 0.75)], 2.75, 2.5, -0.3, "neck")
scute_row("body", frange(-44, -2, 3.0), [(-2.5, 1.0), (2.5, 1.0), (-6.75, 0.75), (6.75, 0.75)], 2.75, 2.5, -0.3, "back")
scute_row("hips", frange(-8, 12, 3.0), [(-2.5, 1.0), (2.5, 1.0), (-6.5, 0.75), (6.5, 0.75)], 2.75, 2.5, -0.35, "back")
for n in range(1, 11):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.45, 1.0 - (n - 1) * 0.065)
    xs = [(-max(1.0, w * 0.14), 1.0), (max(1.0, w * 0.14), 1.0)] if n <= 7 else [(0, 1.0)]
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), xs, 2.5 * scale, 2.25 * scale, -0.4, "tail", lift=0.5)

EYES = [(sx * 10.9, -8.125, -15.375) for sx in (-1, 1)]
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
