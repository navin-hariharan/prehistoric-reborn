"""Rugops primus - geometry on the shared rig (same part names and leg pivot lengths as the T. rex and the Indominus:
every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "wrinkle face" of Late Cretaceous Niger (Echkar Formation, ~95 Ma): a small abelisaurid (~4.4-6 m), modelled on the
abelisaurid frame (the Carnotaurus' build - independent of the Majungasaurus) but its own head and proportions:
 - a SHORT, TALL, blunt skull with a rounded, U-shaped snout front and a broad, flat nasal platform; a low skull roof, no
   horns and no dome; only a partly formed brow over the eye (Sereno et al. 2004)
 - the two ROWS OF SEVEN PITS down the nasal bones (the vessel grooves / anchors of display skin) as dark pits the painter
   rims - and between them a paired, low fleshy CREST (crestL / crestR: it rises and flushes in the face display)
 - rough, papillate armour-like bumps over the front and sides of the snout, and a deeply wrinkled, rugose face
   (painted by rugops_skin)
 - many small teeth in a U-shaped row (the highest tooth count of the abelisaurids): a slicing, not a crushing, bite
 - a short, thick neck, a compact deep chest, sturdy legs (the T. rex's pivots), a medium-long tail and the tiny,
   stubby arms of an abelisaurid
 - small paired knobbly osteoderms down the neck, back and tail and one row of small feature scales along the flanks"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(2004052100)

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
    """Blade-like, backward-curved theropod tooth."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.08, 0.08), splay), region="tooth")
    widths = [1.0, 0.75, 0.5] if length >= 2.5 else [0.75, 0.5, 0.25]
    fr = [0.42, 0.33, 0.25]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.1)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def scute(parent, name, pivot, rot, base, height, group=None):
    """A conical bony feature scale growing up (-y) from its pivot: a broad foot, a narrower cone, a point."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    b2 = max(0.5, q(base * 0.6)); b3 = max(0.25, q(base * 0.3))
    h1 = max(0.5, q(height * 0.45)); h2 = max(0.25, q(height * 0.35)); h3 = max(0.25, q(height * 0.3))
    cube(s, -base / 2, -h1, -base / 2, base, h1 + 0.5, base, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -b2 / 2, b2, h2, b2, "scute")
    cube(s, -b3 / 2, -h1 - h2 - h3 + 0.2, -b3 / 2, b3, h3, b3, "scute")
    return s

def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def surface_x(p, y, z):
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0

# ============================================================== torso: compact, deep-chested (a smaller abelisaurid)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (9.25, 10.25, 10.5), n=8, m=3)            # pelvis & haunches
ellipsoid(hips, (0, -9.5, 2.5), (5.5, 3.25, 10.0), n=4, m=2, clip=(-99, -7))  # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.05, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.5, -5), (9.0, 9.75, 8.0), n=6, m=3)                # waist
ellipsoid(body, (0, -1.25, -18.5), (10.5, 12.0, 11.5), n=8, m=3)          # deep, barrel chest
ellipsoid(body, (0, -10.5, -15), (5.75, 3.25, 14.0), n=4, m=2, clip=(-99, -8))  # dorsal muscle line
ellipsoid(body, (0, -4.0, -29.5), (9.0, 9.25, 6.25), n=6, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 6.25, -18), field=True, region="body")
ellipsoid(rib, (0, 1.5, -0.5), (9.0, 6.25, 10.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: short and thick (it carries a big head)
neck1 = part("neck1", "body", (0, -4.5, -33.5), (-0.34, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (7.0, 7.5, 6.75), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (6.5, 7.0, 6.5), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 5.75, -3.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (4.75, 2.5, 5.25), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.10, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.25), (6.25, 6.75, 6.0), n=6, m=3, axis="z")

# ============================================================== head: short, tall and blunt - the "wrinkle face"
head = part("head", "neck3", (0, -0.75, -7.5), (0.40, 0, 0), field=True, region="head")
bevel(head, -8.25, -10.5, -14.5, 16.5, 15, 16.0)                             # high, rounded cranium
bevel(head, -9.0, -4.5, -11.5, 18.0, 9.0, 10.5)                              # jaw muscles / cheeks
bevel(head, -5.75, -11.0, -24.0, 11.5, 14.5, 11.0, faces_full={"bottom": "mouth"})  # TALL, short snout
bevel(head, -5.0, -10.25, -27.25, 10, 13.25, 4.0, faces_full={"bottom": "mouth"})   # rounded, blunt snout tip
cube(head, -3.75, -9.5, -28.0, 7.5, 10.0, 1.0)                               # the U-shaped front of the snout
cube(head, -3.5, -11.75, -25.75, 7.0, 1.0, 13.5)                             # the broad, flat nasal platform
cube(head, -3.0, -11.25, -11.5, 6.0, 1.0, 7.5)                               # low skull roof (no dome, no horns)
EYE_X = 8.4
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-8.75, 2.25), -10.5, -14.0, 2.25, 1.75, 5.25)              # a low, partly formed brow
    cube(head, xo(-8.75, 1.0), -4.75, -12.75, 1.0, 0.75, 3.75)                # lower eyelid
    cube(head, xo(-EYE_X, 0.5), -7.5, -12.5, 0.5, 2.75, 3.25, "eye")         # the eye, set high under the brow
    cube(head, xo(-9.5, 1.25), -3.75, -11.0, 1.25, 4.5, 7.5)                  # jugal (cheek) bulge
    cube(head, xo(-6.5, 0.75), -1.25, -23.5, 0.75, 3.0, 10.5)                 # upper lip line
    cube(head, xo(-6.25, 1.0), -7.25, -21.0, 1.0, 3.5, 4.0)                   # the antorbital boss
    n = part(f"nostril{LR}", "head", (sx * 5.3, -6.25, -26.0), field=True, region="head")
    cube(n, -0.375, -0.75, -1.0, 0.75, 1.5, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X - 0.22), -10.25, -10.875), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # the row of SEVEN pits down each nasal bone (blood-vessel grooves / the anchors of a crest or display skin):
    # dark pits just proud of the nasal platform (the painter rims them)
    for k in range(7):
        cube(head, sx * 2.35 - 0.375, -12.0, -24.5 + k * 1.75, 0.75, 0.5, 0.75, "nostril")
    # the paired, low fleshy CREST along the nasals between the pit rows (display skin: it rises and flushes in the
    # face display - RugopsPoser / the flush overlay); pivot at its rear, cubes running forward
    crest = part(f"crest{LR}", "head", (sx * 0.95, -11.5, -12.0), field=True, region="spike")
    for (z0, z1, h) in ((-13.5, -11.5, 1.0), (-11.5, -9.0, 1.75), (-9.0, -6.25, 2.25), (-6.25, -3.5, 2.5),
                        (-3.5, -1.0, 2.0), (-1.0, 1.25, 1.25)):
        cube(crest, -0.375, -h, z0, 0.75, h + 0.5, z1 - z0, "crest")
    # papillate, armour-like bumps on the front and sides of the snout (the rough dermis of the real skull)
    for (y, z, w) in ((-8.25, -26.0, 1.0), (-5.75, -25.5, 0.75), (-3.25, -24.75, 1.0), (-9.0, -21.5, 0.75),
                      (-6.75, -18.75, 1.0), (-4.0, -19.5, 0.75), (-8.5, -16.5, 0.75)):
        cube(head, xo(-6.0, 0.5) if z > -25 else xo(-5.25, 0.5), y, z, 0.5, w, w, "scute")
for (x, y, w) in ((-2.5, -8.0, 1.0), (0.0, -8.75, 0.75), (2.5, -8.0, 1.0), (-1.25, -5.5, 0.75), (1.25, -5.5, 1.0), (-2.75, -3.0, 0.75),
                  (0.0, -2.5, 1.0), (2.75, -3.0, 0.75)):
    cube(head, x - w / 2, y, -28.5, w, w, 0.5, "scute")                     # ...and over its blunt front

jaw = part("jaw", "head", (0, 2.5, -11.0), (0.10, 0, 0), field=True, region="head")
cube(jaw, -5.5, 0.25, -16.25, 11.0, 4.0, 16.75, "skin", {"top": "mouth"})
bevel(jaw, -4.75, 3.25, -15.75, 9.5, 3.75, 15)       # deep, U-shaped lower jaw
bevel(jaw, -8.0, -1.0, -3.0, 16, 7.5, 8.5)          # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -6.0 if sx < 0 else 5.0, 0.75, -15.5, 1.0, 3.0, 13)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.0, -0.5, -12.0, 6, 1.25, 12.5, "tongue")

# many small teeth (more than any other abelisaurid) in a U-shaped row: a slicing, not a crushing, bite
ti = 0
for sx in (-1, 1):
    zs = [-26.0, -24.5, -23.0, -21.5, -20.0, -18.5, -17.0, -15.5, -14.0]
    for k, zz in enumerate(zs):
        ln = [2.25, 2.75, 3.0, 2.75, 2.75, 2.5, 2.25, 2.0, 1.75][k] * rng.uniform(0.92, 1.08)
        tooth("head", f"toothU{ti}", (sx * (4.75 if zz < -24 else 5.0), 2.75, zz), ln, rake=0.16, splay=sx * 0.07); ti += 1
for xx in (-3.0, -1.0, 1.0, 3.0):                                           # premaxillary teeth (the U-shaped front)
    tooth("head", f"toothU{ti}", (xx, 2.5, -27.25), 2.0, rake=0.2); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-15.0, -13.5, -12.0, -10.5, -9.0, -7.5, -6.0]):
        ln = [2.0, 2.25, 2.25, 2.0, 2.0, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        tooth("jaw", f"toothL{ti}", (sx * 4.5, 0.6, zz), ln, up=True, rake=-0.14, splay=-sx * 0.06); ti += 1
for xx in (-2.5, -0.75, 0.75, 2.5):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -15.75), 1.75, up=True, rake=-0.25); ti += 1

# ============================================================== tail: medium-long, deep at the base
TAIL_W = [14.5, 13, 11.25, 9.5, 8, 6.5, 5.25, 4, 3, 2]
TAIL_H = [15.5, 13.75, 12, 10, 8.5, 7, 5.5, 4.25, 3.25, 2.25]
TAIL_L = [11, 11, 11, 10.5, 10.5, 10, 10, 9.5, 9, 8.5]
TAIL_R = [-0.10, -0.04, -0.01, 0.0, 0.01, 0.02, 0.02, 0.03, 0.03, 0.04]
prev, pv = "hips", (0, -3, 10.0)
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
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: sturdy (same pivots as the T. rex)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (7.0, 12.5, 9.25), n=8, m=3)      # thick drumstick
    ellipsoid(th, (0, 16, -1.25), (4.75, 4.0, 5.5), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (4.25, 9.75, 4.75), n=6, m=3)
    ellipsoid(sh, (0, 13.5, 0.25), (3.5, 3.0, 3.75), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (3.0, 7.75, 3.25), n=5, m=2)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.0, 0, -4.5, 8, 3.5, 8)
    for j, (tx, ty) in enumerate(((-2.75, 0.24), (0, 0), (2.75, -0.24))):
        tl = 6.25 if j == 1 else 5.25
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.75), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.75, 1.5, 1.0], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: tiny abelisaurid arms, stubby fingers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.5, 5.75, -27.75), (0.55, 0, -sx * 0.15), field=True, region="arm")
    ellipsoid(ua, (0, 2.25, 0), (1.75, 3.0, 2.0), n=3, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 4.75, 0), (-0.6, 0, 0), field=True, region="arm")
    cube(fa, -1.25, -0.5, -1.25, 2.5, 2.25, 2.5)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 1.75, 0), (0.3, 0, 0), field=True, region="arm")
    cube(hd, -1.5, 0, -1.0, 3.0, 1.25, 2.0)
    for j, (fx, fl) in enumerate(((-1.0, 1.25), (-0.35, 1.5), (0.35, 1.25), (1.0, 0.75))):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 1.0, 0.0), (0.2, 0, fx * sx * 0.25), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, fl, 0.75)
        if j in (1, 2):
            claw_chain(f"{nm}Finger{j}a", f"{nm}Claw{j}_", (0, fl - 0.2, 0), (0.25, 0, 0), [0.75, 0.5], [0.5, 0.25], 0.3)

# ============================================================== osteoderms and feature scales
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def dorsal_row(parent, zs, xs, base, height, tilt, group, lift=0.75):
    """Low paired osteoderms down the midline (they bristle with the 'spike' groups)."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.1, 0.1); z = zz + rng.uniform(-0.2, 0.2)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, (-0.3 if xx < -0.5 else 0.3 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

def flank_row(parent, zs, y, base, height, sink=0.75, lean=1.3):
    """Small conical feature scales in a row along both sides, pointing out and a little up (static)."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        sc = rng.uniform(0.85, 1.15)
        xs = surface_x(p, y, z)
        if xs <= 0.0:
            continue
        for sx in (-1, 1):
            scute(parent, f"scale{oi}", (sx * (xs - sink), y, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base * sc), q(height * sc))
            oi += 1

# a paired row of small knobbly osteoderms from the back of the skull down the neck, back and tail (the paired dorsal
# rows of abelisaurid skin) - smaller and blunter than the Carnotaurus'
dorsal_row("neck3", frange(-7.5, 0, 2.5), [(-1.5, 1.0), (1.5, 1.0)], 1.5, 1.25, -0.3, "neck")
dorsal_row("neck2", frange(-8.5, 0, 2.5), [(-1.75, 1.0), (1.75, 1.0)], 1.5, 1.25, -0.3, "neck")
dorsal_row("neck1", frange(-9.0, 0, 2.5), [(-2.0, 1.0), (2.0, 1.0)], 1.75, 1.5, -0.3, "neck")
dorsal_row("body", frange(-34, -2, 3.0), [(-2.0, 1.0), (2.0, 1.0)], 1.75, 1.5, -0.3, "back")
dorsal_row("hips", frange(-7, 10, 3.0), [(-2.0, 1.0), (2.0, 1.0)], 1.75, 1.5, -0.35, "back")
for n in range(1, 8):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.09)
    xs = [(-1.0, 1.0), (1.0, 1.0)] if n <= 4 else [(0, 1.0)]
    dorsal_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), xs, 1.5 * scale, 1.25 * scale, -0.4, "tail", lift=0.5)

# one row of small feature scales along the flanks and the base of the tail
flank_row("body", frange(-25, -8, 4.5), -5.5, 1.75, 1.75)
flank_row("hips", frange(-5, 6, 4.5), -5.0, 2.0, 2.0)
for n in range(1, 3):
    flank_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.5, 4.0), -1.5, 1.5, 1.5)

EYES = [(sx * EYE_X, -6.125, -10.875) for sx in (-1, 1)]
PITS = [(sx * 2.35, -12.0, -24.125 + k * 1.75) for sx in (-1, 1) for k in range(7)]   # pit centres (head-local), for the painter
print("osteoderms / feature scales", oi, "teeth", ti)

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
