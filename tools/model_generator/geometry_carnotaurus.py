"""Carnotaurus - geometry on the shared rig (same part names and leg pivot lengths as the T. rex and the Indominus:
every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "meat-eating bull" of Late Cretaceous Patagonia, smaller and much lighter than a T. rex:
 - a short, deep, blunt "bulldog" skull with a high, rounded skull roof and big eyes set high under a heavy brow
 - two thick, conical bull HORNS above the eyes, jutting out sideways and a little up (painted as horn, not skin)
 - a long, strong neck (it rams with its head), a slim, deep chest and narrow waist
 - absurdly tiny arms: a short upper arm, a stub of a forearm and a hand of four little nubs with no real claws
 - long, slender runner's legs (same pivots as the T. rex) and a long tail, deep and muscular at the base
 - rows of big conical feature scales along the neck, flanks and the base of the tail (as in the skin impressions of
   the real fossil), and a paired row of low osteoderms down the back (the "spike" groups: they bristle)"""
import math, random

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

# ============================================================== torso: strong hips, a slim deep chest
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (9.0, 10.0, 11.0), n=8, m=3)              # pelvis & haunches
ellipsoid(hips, (0, -9.25, 2.5), (5.5, 3.25, 10.5), n=4, m=2, clip=(-99, -7))  # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.5, -5), (8.5, 9.5, 8.0), n=6, m=3)                 # waist
ellipsoid(body, (0, -1.5, -19.5), (10.0, 11.5, 12.5), n=8, m=3)           # slim, deep chest
ellipsoid(body, (0, -10.25, -16), (5.5, 3.25, 15.0), n=4, m=2, clip=(-99, -8))  # dorsal muscle line
ellipsoid(body, (0, -4.0, -31.5), (8.5, 9.0, 6.5), n=6, m=3)              # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -19), field=True, region="body")
ellipsoid(rib, (0, 1.5, -0.5), (8.5, 6.0, 11.0), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: long and strong (it rams with its head)
neck1 = part("neck1", "body", (0, -4.5, -35.5), (-0.36, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5), (6.5, 7.0, 7.25), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (6.0, 6.5, 7.0), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 5.5, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (4.5, 2.25, 5.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -9.5), (0.10, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.5), (5.75, 6.25, 6.25), n=6, m=3, axis="z")

# ============================================================== head: short, deep, blunt - the bull's head
head = part("head", "neck3", (0, -0.75, -8.0), (0.40, 0, 0), field=True, region="head")
bevel(head, -8.5, -10.5, -15.0, 17, 15, 16.5)                               # high, rounded cranium
bevel(head, -9.25, -4.5, -12.0, 18.5, 9.0, 11)                              # jaw muscles / cheeks
bevel(head, -6.25, -9.5, -24.0, 12.5, 13, 11.0, faces_full={"bottom": "mouth"})   # short, deep snout
bevel(head, -5.5, -8.5, -27.25, 11, 11.5, 4.25, faces_full={"bottom": "mouth"})    # blunt "bulldog" snout tip
cube(head, -2.75, -10.25, -26.0, 5.5, 1.0, 13)                              # nasal ridge
for k in range(5):                                                          # rough, pitted nasal bone
    cube(head, -2.25 + (k % 2) * 0.75, -10.75, -25.25 + k * 2.5, 1.5 + (k % 3) * 0.25, 0.75, 1.5)
cube(head, -3.5, -11.25, -10.0, 7.0, 1.0, 8.5)                              # domed skull roof between the horns
EYE_X = 8.65
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-9.25, 3.0), -11.0, -14.5, 3.0, 2.5, 6.25)                # heavy brow over the eye
    cube(head, xo(-9.0, 1.0), -4.75, -12.75, 1.0, 0.75, 3.75)                # lower eyelid
    cube(head, xo(-EYE_X, 0.5), -7.5, -12.5, 0.5, 2.75, 3.25, "eye")        # big eye, set high
    cube(head, xo(-9.75, 1.25), -3.75, -11.5, 1.25, 4.5, 8.0)               # jugal (cheek) bulge
    cube(head, xo(-6.75, 0.75), -1.0, -23.0, 0.75, 2.75, 10.0)              # upper lip line
    cube(head, xo(-6.5, 1.0), -6.75, -20.5, 1.0, 3.25, 3.5)                 # the antorbital boss
    n = part(f"nostril{LR}", "head", (sx * 5.4, -5.75, -26.25), field=True, region="head")
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 8.43, -10.25, -10.875), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # (no crest: empty parts keep the shared rig, the crest animation moves nothing)
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")
    # the bull HORN: a thick cone from above the eye, out to the side and a little up (and a touch back)
    horn = part(f"horn{LR}", "head", (sx * 5.75, -9.5, -12.0), (-0.22, 0, sx * 0.92), region="spike")
    taper(horn, [4.75, 4.0, 3.25, 2.5, 1.75, 1.0], [2.5, 2.0, 1.75, 1.5, 1.25, 1.0], "horn", sign=-1)

jaw = part("jaw", "head", (0, 2.5, -11.0), (0.10, 0, 0), field=True, region="head")
cube(jaw, -5.75, 0.25, -16.25, 11.5, 4.0, 16.75, "skin", {"top": "mouth"})
bevel(jaw, -5.0, 3.25, -15.75, 10, 3.5, 15)          # slender, shallow lower jaw
bevel(jaw, -8.0, -1.0, -3.0, 16, 7.5, 8.5)          # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -6.25 if sx < 0 else 5.25, 0.75, -15.5, 1.0, 3.0, 13)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.0, -0.5, -12.0, 6, 1.25, 12.5, "tongue")

ti = 0
for sx in (-1, 1):
    zs = [-26.0, -24.25, -22.5, -20.75, -19.0, -17.25, -15.5]
    for k, zz in enumerate(zs):
        ln = [2.75, 3.25, 3.5, 3.25, 3.0, 2.5, 2.0][k] * rng.uniform(0.92, 1.08)
        tooth("head", f"toothU{ti}", (sx * (5.0 if zz < -24 else 5.25), 2.75, zz), ln, rake=0.16, splay=sx * 0.07); ti += 1
for xx in (-3.0, -1.0, 1.0, 3.0):                                           # premaxillary teeth
    tooth("head", f"toothU{ti}", (xx, 2.5, -26.75), 2.5, rake=0.2); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-15.0, -13.25, -11.5, -9.75, -8.0, -6.25]):
        ln = [2.5, 2.75, 2.75, 2.5, 2.25, 2.0][k] * rng.uniform(0.92, 1.08)
        tooth("jaw", f"toothL{ti}", (sx * 4.75, 0.6, zz), ln, up=True, rake=-0.14, splay=-sx * 0.06); ti += 1
for xx in (-2.5, -0.75, 0.75, 2.5):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -15.75), 2.25, up=True, rake=-0.25); ti += 1

# ============================================================== tail: long, deep and muscular at the base
TAIL_W = [14, 12.5, 11, 9.5, 8, 6.5, 5.25, 4, 3, 2]
TAIL_H = [15, 13.5, 12, 10, 8.5, 7, 5.5, 4.25, 3.25, 2.25]
TAIL_L = [12, 12, 12, 11.5, 11.5, 11, 11, 10.5, 10, 9.5]
TAIL_R = [-0.10, -0.04, -0.01, 0.0, 0.01, 0.02, 0.02, 0.03, 0.03, 0.04]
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
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long, slender runner's legs (T. rex pivots)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (6.75, 12.5, 9.0), n=8, m=3)      # powerful drumstick
    ellipsoid(th, (0, 16, -1.25), (4.5, 4.0, 5.5), n=4, m=2)                # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (4.0, 9.75, 4.5), n=6, m=3)                # long, slim shin
    ellipsoid(sh, (0, 13.5, 0.25), (3.25, 3.0, 3.5), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.75, 7.75, 3.0), n=5, m=2)                 # long metatarsus (a sprinter)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.0, 0, -4.5, 8, 3.5, 8)
    for j, (tx, ty) in enumerate(((-2.75, 0.24), (0, 0), (2.75, -0.24))):
        tl = 6.5 if j == 1 else 5.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.75), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.75, 1.5, 1.0], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: absurdly tiny, four little nubs for fingers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.25, 5.75, -29.75), (0.55, 0, -sx * 0.15), field=True, region="arm")
    ellipsoid(ua, (0, 2.25, 0), (1.75, 3.0, 2.0), n=3, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 4.75, 0), (-0.6, 0, 0), field=True, region="arm")
    cube(fa, -1.25, -0.5, -1.25, 2.5, 2.25, 2.5)                            # a stub of a forearm
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 1.75, 0), (0.3, 0, 0), field=True, region="arm")
    cube(hd, -1.5, 0, -1.0, 3.0, 1.25, 2.0)
    for j, (fx, fl) in enumerate(((-1.0, 1.25), (-0.35, 1.5), (0.35, 1.25), (1.0, 0.75))):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 1.0, 0.0), (0.2, 0, fx * sx * 0.25), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, fl, 0.75)
        if j in (1, 2):                                                     # a tiny blunt nail on the two middle ones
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
    """Big conical feature scales in a row along both sides, pointing out and a little up (static)."""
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

dorsal_row("neck3", frange(-8, 0, 2.5), [(-1.5, 1.0), (1.5, 1.0)], 1.75, 1.5, -0.3, "neck")
dorsal_row("neck2", frange(-10, 0, 2.5), [(-1.75, 1.0), (1.75, 1.0)], 1.75, 1.5, -0.3, "neck")
dorsal_row("neck1", frange(-10.5, 0, 2.5), [(-2.0, 1.0), (2.0, 1.0)], 2.0, 1.75, -0.3, "neck")
dorsal_row("body", frange(-36, -2, 2.75), [(-2.0, 1.0), (2.0, 1.0)], 2.0, 1.75, -0.3, "back")
dorsal_row("hips", frange(-7, 10, 2.75), [(-2.0, 1.0), (2.0, 1.0)], 2.0, 1.75, -0.35, "back")
for n in range(1, 9):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.08)
    xs = [(-1.0, 1.0), (1.0, 1.0)] if n <= 5 else [(0, 1.0)]
    dorsal_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), xs, 1.75 * scale, 1.5 * scale, -0.4, "tail", lift=0.5)

# the rows of big feature scales down the sides (largest along the flank, smaller on the neck and the tail)
flank_row("body", frange(-34, -6, 3.5), -6.5, 3.0, 3.5)
flank_row("body", frange(-30, -8, 4.0), 0.5, 2.5, 2.75)
flank_row("hips", frange(-6, 7, 3.5), -5.5, 3.0, 3.5)
for n in range(1, 5):
    flank_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.5, 3.5), -1.5, max(1.25, 2.25 - 0.3 * n), max(1.25, 2.5 - 0.35 * n))

EYES = [(sx * EYE_X, -6.125, -10.875) for sx in (-1, 1)]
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
