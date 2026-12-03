"""Suchomimus ("crocodile mimic") - geometry on the shared rig (same part names and leg pivot lengths as the Indominus,
the T. rex and the Baryonyx: every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The big fish-eating spinosaurid of the Early Cretaceous river deltas of Niger, longer than the Baryonyx:
 - a very long, low, narrow crocodile snout, the upper jaw's tip hooked down over the lower in a spoon-shaped rosette,
   the nostrils set far back, a low crest along the nose, and some hundred hooked, backward-curving conical teeth
 - a long neck, a long low torso and a long deep tail
 - long powerful arms with three clawed fingers: the huge sickle-shaped thumb claw
 - a LOW RIDGE (a short sail) of tall neural spines along the back, highest over the hips and running onto the tail
   (materials "sail" and "sailrib", painted by build.py's spinosaurus_sail with this file's sail profile)
 - no armour: a row of small keeled scales down the tail"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1999040917)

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

# ============================================================== torso: long and low, a slim waist, a deep chest
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (9.0, 9.5, 11.5), n=8, m=3)                # pelvis & haunches
ellipsoid(hips, (0, -8.5, 2.0), (5.0, 3.5, 11.0), n=4, m=2, clip=(-99, -6))   # sacral ridge (the ridge's root)

BODY_RX = -0.05
body = part("body", "hips", (0, -1.5, -8), (BODY_RX, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.5, -5.5), (8.5, 9.0, 8.5), n=6, m=3)                # the waist
ellipsoid(body, (0, -1.75, -21.0), (10.0, 11.25, 13.5), n=8, m=3)          # long deep chest
ellipsoid(body, (0, -8.75, -19.0), (5.25, 3.75, 17.0), n=4, m=2, clip=(-99, -7))  # the muscles along the spine
ellipsoid(body, (0, -3.75, -34.5), (8.5, 8.75, 7.5), n=6, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -20), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (8.75, 6.25, 12.0), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: long and fairly straight
neck1 = part("neck1", "body", (0, -4.0, -39.0), (-0.30, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -6.0), (6.5, 7.0, 8.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -12.0), (-0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -6.0), (5.75, 6.25, 8.0), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 5.25, -4.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (4.25, 2.0, 5.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -12.0), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -5.5), (5.0, 5.5, 7.5), n=6, m=3, axis="z")

# ============================================================== head: the very long, low crocodile snout
head = part("head", "neck3", (0, -0.5, -11.0), (0.34, 0, 0), field=True, region="head")
bevel(head, -6.0, -8.5, -13.0, 12, 10.5, 13.5)                                # cranium
bevel(head, -6.5, -3.25, -11.0, 13, 6.25, 9.5)                                # jaw muscles
bevel(head, -4.75, -6.75, -25.5, 9.5, 7.75, 13.5, faces_full={"bottom": "mouth"})   # snout base
bevel(head, -3.25, -5.0, -36.5, 6.5, 6.0, 12.0, faces_full={"bottom": "mouth"})  # long, low, narrow snout
bevel(head, -2.75, -4.5, -43.0, 5.5, 5.5, 7.0, faces_full={"bottom": "mouth"})   # ... narrowing toward the tip
cube(head, -2.25, -4.0, -45.0, 4.5, 4.75, 2.5, "skin", {"bottom": "mouth"})     # the notch behind the rosette
bevel(head, -3.25, -4.5, -49.5, 6.5, 5.5, 5.0, faces_full={"bottom": "mouth"})  # the spoon-shaped rosette
cube(head, -2.0, 0.75, -49.75, 4.0, 1.5, 2.5)                                 # its tip hooks down over the lower jaw
cube(head, -1.5, -5.75, -36.0, 3.0, 0.75, 11.0)                               # nasal ridge
cube(head, -1.75, -7.25, -25.0, 3.5, 0.75, 12.0)
cube(head, -0.75, -8.5, -31.0, 1.5, 1.75, 10.0)                               # the low crest along the nose
cube(head, -0.5, -9.5, -26.0, 1.0, 1.25, 7.5)
cube(head, -0.5, -7.0, -40.0, 1.0, 1.5, 6.0)
EYE_X = 6.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-6.25, 2.5), -9.25, -14.0, 2.5, 1.25, 7.0)                 # brow ridge over the eye
    cube(head, xo(-6.75, 1.0), -6.5, -7.5, 1.0, 2.5, 2.0)                    # postorbital bar
    cube(head, xo(-5.25, 0.75), -3.0, -25.0, 0.75, 1.5, 12.5)                # upper lip line
    cube(head, xo(-3.75, 0.75), -2.25, -36.0, 0.75, 1.25, 10.5)
    cube(head, xo(-7.0, 0.75), -1.75, -9.5, 0.75, 3.5, 6.5)                  # cheek
    cube(head, xo(-6.15, 0.5), -7.25, -11.75, 0.5, 2.75, 3.25, "eye")        # eye
    cube(head, xo(-6.5, 1.0), -4.5, -12.0, 1.0, 0.75, 3.75)                  # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 2.25, -4.25, -31.0), field=True, region="head")   # set far back
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 6.03, -9.75, -10.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # no head crest: empty parts keep the shared rig
    part(f"crest{LR}", "head", (sx * 2.0, -8.0, -1.5), field=True, region="spike")

jaw = part("jaw", "head", (0, 1.5, -11.0), (0.08, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.25, -35.5, 6.5, 2.75, 35.75, "skin", {"top": "mouth"})
bevel(jaw, -2.75, 2.0, -34.0, 5.5, 2.5, 33.0)                               # slender dentary
bevel(jaw, -3.25, 0.0, -37.0, 6.5, 3.75, 5.0)                               # the lower rosette
bevel(jaw, -6.0, -0.75, -3.0, 12.0, 6.0, 7.0)                               # jaw joint
for sx in (-1, 1):
    cube(jaw, -3.75 if sx < 0 else 3.0, 0.75, -32.5, 0.75, 2.25, 28.0)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.0, -0.5, -27.0, 4, 1.0, 27.5, "tongue")

# teeth: about a hundred small, hooked (backward-curving) conical teeth all along the narrow jaws, longer in the rosettes
ti = 0
def upper_x(zz):
    return 2.5 if zz < -45 else 2.0 if zz < -43 else 2.25 if zz < -36.5 else 2.75 if zz < -24.5 else 3.75
for sx in (-1, 1):
    zz, k = -48.5, 0
    while zz <= -14.0:
        ln = (2.25 if zz < -45 else 1.6 - 0.012 * (zz + 45)) * rng.uniform(0.9, 1.1)
        tooth("head", f"toothU{ti}", (sx * upper_x(zz), 1.0, zz), ln, rake=0.24, splay=sx * 0.1); ti += 1
        zz += 1.5 if zz < -44 else 1.45; k += 1
for xx in (-1.0, 1.0):
    tooth("head", f"toothU{ti}", (xx, 2.0, -49.0), 1.5, rake=0.35); ti += 1
for sx in (-1, 1):
    zz = -36.0
    while zz <= -7.0:
        ln = (2.0 if zz < -33 else 1.45 - 0.01 * (zz + 33)) * rng.uniform(0.9, 1.1)
        xx = 2.5 if zz < -32.5 else 2.25 if zz < -26 else 2.75
        tooth("jaw", f"toothL{ti}", (sx * xx, 0.6, zz), ln, up=True, rake=-0.24, splay=-sx * 0.08); ti += 1
        zz += 1.5
for xx in (-1.0, 1.0):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -36.25), 1.75, up=True, rake=-0.3); ti += 1

# ============================================================== tail: long and deep (a swimmer's tail)
TAIL_W = [14.5, 13.0, 11.5, 10.0, 8.5, 7.0, 5.75, 4.5, 3.25, 2.25]
TAIL_H = [15.5, 14.0, 12.5, 11.0, 9.5, 8.0, 6.5, 5.0, 3.75, 2.5]
TAIL_L = [12.0, 12.0, 12.0, 11.5, 11.0, 11.0, 10.5, 10.0, 9.5, 9.0]
TAIL_R = [-0.10, -0.04, -0.01, 0.0, 0.02, 0.02, 0.03, 0.04, 0.05, 0.06]
prev, pv = "hips", (0, -3, 10.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 5:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 3.0)
    # the ridge runs on down the root of the tail, lower and lower (sail-coloured, with its spines)
    if i <= 2:
        fin = q(max(1.25, 3.5 - 1.0 * i))
        top = surface_top(t, TAIL_L[i] * 0.5, 0.0)
        for k in range(int(TAIL_L[i] // 2)):
            zz = 0.25 + k * 2.0
            cube(t, -0.5, top - fin + 0.75, zz, 1.0, fin + 0.5, 2.0, "sail")
        for k in range(int(TAIL_L[i] // 3)):
            cube(t, -0.75, top - fin, 1.0 + k * 3.0, 1.5, fin + 1.0, 1.0, "sailrib")
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots and lengths as the Indominus)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.75), (6.5, 13.0, 8.75), n=8, m=3)     # heavy drumstick
    ellipsoid(th, (0, 16, -1.25), (4.5, 4.0, 5.5), n=4, m=2)                # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.75), (4.25, 9.75, 4.75), n=6, m=3)
    ellipsoid(sh, (0, 13.5, 0.25), (3.25, 3.25, 3.5), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (3.0, 7.75, 3.25), n=5, m=2)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.25, 0, -5.0, 8.5, 3.5, 8.5)
    for j, (tx, ty) in enumerate(((-2.9, 0.24), (0, 0), (2.9, -0.24))):
        tl = 6.5 if j == 1 else 5.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.25), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.5], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.25, 1.0], [1.0, 0.5], 0.4)

# ============================================================== arms: powerful, three fingers, the huge sickle thumb claw
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 7.0, 5.5, -34.0), (0.30, 0, -sx * 0.14), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (3.0, 6.25, 3.25), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 10.0, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 4.5, 0), (2.5, 5.25, 2.75), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 9.0, 0), (0.45, 0, 0), field=True, region="arm")
    bevel(hd, -2.75, 0, -2.25, 5.5, 3.5, 4.5)
    # finger 0: the thumb (inner side) with the great sickle claw; 1 and 2: shorter clawed fingers; 3: none
    fingers = [(-sx * 2.25, 3.25, 0.0), (0.25 * sx, 4.5, -0.04), (sx * 2.0, 4.0, -0.1)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 0
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 3.0, -0.5 if not thumb else -1.0),
                  (0.30 if not thumb else 0.1, 0, fz * sx if not thumb else -sx * 0.25), region="arm", field=True)
        cube(f1, -0.75 if thumb else -0.5, 0, -0.75 if thumb else -0.5, 1.5 if thumb else 1.0, q(fl * 0.55), 1.5 if thumb else 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.2, 0, 0), region="arm")
        cube(f2, -0.625 if thumb else -0.375, 0, -0.625 if thumb else -0.375, 1.25 if thumb else 0.75, q(fl * 0.45), 1.25 if thumb else 0.75)
        if thumb:   # the great thumb claw: long, deep, sickle-curved
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.15, 0, 0),
                       [3.25, 3.25, 3.0, 2.75, 2.25, 1.75], [2.25, 2.0, 1.75, 1.25, 0.75, 0.5], 0.38, depth_scale=1.3)
        else:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                       [2.25, 2.0, 1.5, 1.0], [1.25, 1.0, 0.75, 0.5], 0.3)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== the low ridge (a short sail) along the back
# In hips coordinates (Z along the back, front = -; up = -y). The ridge stands on the top of the back: low over the
# shoulders, highest over the hips, then running on down the root of the tail (the tail parts carry that bit).
SAIL_Z0, SAIL_Z1 = -46.0, 11.5
SAIL_PEAK = 7.5
SPINE_STEP = 3.0

def sail_height(Z):
    """Height of the ridge above the back at hips-z Z: a bump peaking over the hips, falling faster toward the tail."""
    if Z < SAIL_Z0 or Z > SAIL_Z1:
        return 0.0
    w = 24.0 if Z < -1.0 else 11.0
    return 1.25 + (SAIL_PEAK - 1.25) * math.exp(-((Z + 1.0) / w) ** 2)

_BP = (0.0, -1.5, -8.0)     # body pivot in hips coordinates (y, z used)

def _body_to_hips(y, z):
    c, s = math.cos(BODY_RX), math.sin(BODY_RX)
    return _BP[1] + c * y - s * z, _BP[2] + s * y + c * z

def _hips_to_body(Y, Z):
    c, s = math.cos(-BODY_RX), math.sin(-BODY_RX)
    y, z = Y - _BP[1], Z - _BP[2]
    return c * y - s * z, s * y + c * z

def _hide_top(p, z):
    ys = [c["y"] for c in p["cubes"] if c["mat"] not in ("sail", "sailrib") and c["x"] <= 0.0 <= c["x"] + c["w"]
          and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def back_top(Z):
    """y (hips coordinates) of the top of the back (the hide, not the ridge) at hips-z Z."""
    if Z >= -7.0:
        return _hide_top(hips, Z)
    zl = Z + 8.0
    for _ in range(3):
        Y, Zh = _body_to_hips(_hide_top(body, zl), zl)
        zl += Z - Zh
    return Y

_SR_Z = [SAIL_Z0 - 2.0 + 0.25 * k for k in range(int((SAIL_Z1 - SAIL_Z0 + 4.0) / 0.25) + 1)]
_SR_Y = [back_top(z) for z in _SR_Z]

def sail_root(Z):
    """The ridge's root line (hips y at hips-z Z): build.py's sail painter measures the height up the ridge from it."""
    import numpy as _np
    return _np.interp(Z, _SR_Z, _SR_Y)

def sail_cube(Z, h, width, depth, mat):
    """One column of the ridge at hips-z Z (centre), h tall above the back: in the body part or the hips part."""
    root = back_top(Z)
    top = root - h
    if Z < -7.0:
        y0, zc = _hips_to_body(top, Z)
        y1, _ = _hips_to_body(root + 1.5, Z)
        cube(body, -width / 2, y0, zc - depth / 2, width, q(y1 - y0), depth, mat)
    else:
        cube(hips, -width / 2, top, Z - depth / 2, width, q(root + 1.5 - top), depth, mat)

Z = SAIL_Z0 + 1.0
while Z < SAIL_Z1 - 0.5:
    sail_cube(Z, q(sail_height(Z)), 1.0, 2.0, "sail")                     # the skin between the spines
    Z += 2.0
Z = SAIL_Z0 + 1.5
while Z < SAIL_Z1 - 0.5:
    h = q(sail_height(Z))
    sail_cube(Z, q(h + 0.5), 1.5, 1.0, "sailrib")                          # the tall neural spines
    sail_cube(Z, q(h * 0.5), 2.0, 1.5, "sailrib")                          # thicker at the root
    Z += SPINE_STEP
SAIL_TOP0 = back_top(-1.0)

# ============================================================== a row of small keeled scales down the tail
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, xs, base, height, tilt, group, lift=0.75):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.1, 0.1); z = zz + rng.uniform(-0.2, 0.2)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, (-0.3 if xx < -0.5 else 0.3 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

for n in range(4, 10):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.45, 1.0 - (n - 1) * 0.07)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 1.75 * scale, 1.5 * scale, -0.4, "tail", lift=0.5)

EYES = [(sx * EYE_X, -5.875, -10.125) for sx in (-1, 1)]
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
