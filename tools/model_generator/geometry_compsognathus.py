"""Compsognathus - geometry on the shared rig (the Velociraptor's frame: the same part names and leg pivot lengths, so
every animation and the gait calibration carry over), modelled after the real animal at its real proportions; the
renderer scales it to about a metre long (Compsognathus.COMPY_MODEL_SCALE).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

 - a small, long, low, pointed skull with big eyes and small hooked teeth (a lizard-eater's - one specimen has a
   whole lizard, Bavarisaurus, in its belly)
 - a long, thin, S-curved neck; a slim, shallow-chested body; a very long slender tail, half its length
 - long, thin runner's legs with a bird-like metatarsus and three slender forward toes (no sickle claw)
 - short arms with two big clawed fingers and a tiny third
 - a low row of small scales down the neck, back and tail
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(150)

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

# the head is built at 0.62x the raptor's head (the compy's skull is small for its body) - except the big eyes
HS = 0.62

def hq(v):
    return q(v * HS)

def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, hq(x), hq(y), hq(z), max(STEP, hq(w)), max(STEP, hq(h)), max(STEP, hq(d)), mat, faces)

def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
    bevel(p, hq(x), hq(y), hq(z), hq(w), hq(h), hq(d), mat, faces_full, faces)

def hp(v):
    return tuple(hq(c) for c in v)

# ============================================================== torso: slim, shallow-chested, light - a runner
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (5.0, 6.0, 8.5), n=8, m=3)                # pelvis & haunches
ellipsoid(hips, (0, -6.0, 2.0), (3.0, 2.5, 8.5), n=4, m=2, clip=(-99, -4))   # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.5, -5), (4.5, 5.25, 6.5), n=6, m=3)                # the slim waist
ellipsoid(body, (0, -1.75, -18), (5.5, 6.75, 10.5), n=8, m=3)             # a narrow, shallow chest
ellipsoid(body, (0, -6.5, -16), (3.0, 2.25, 13.0), n=4, m=2, clip=(-99, -5))  # dorsal muscle line
ellipsoid(body, (0, -3.5, -29.0), (4.75, 5.25, 5.5), n=6, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 4, -18), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (5.0, 4.0, 8.75), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: long, thin, S-curved (a third longer than a raptor's)
neck1 = part("neck1", "body", (0, -4.0, -33.0), (-0.52, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.0), (3.25, 3.5, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.5), (-0.08, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5.0), (2.9, 3.25, 6.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.75, -4.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.25, 1.25, 4.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -9.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.5), (2.6, 3.0, 6.0), n=6, m=3, axis="z")

# ============================================================== head: small, long, low and pointed; big eyes
head = part("head", "neck3", (0, -0.5, -8.25), (0.40, 0, 0), field=True, region="head")
hbevel(head, -5.0, -7.25, -12.0, 10, 10, 12.25)                            # cranium
hbevel(head, -5.5, -3.0, -10.0, 11, 5.75, 9.0)                             # jaw muscles
hbevel(head, -3.5, -5.5, -24.0, 7, 6.5, 13, faces_full={"bottom": "mouth"})   # long, low, tapering snout
hbevel(head, -2.5, -5.0, -27.5, 5.0, 5.25, 4.5, faces_full={"bottom": "mouth"})  # pointed snout tip
hcube(head, -1.5, -6.25, -25.0, 3.0, 0.75, 13.5)                            # nasal ridge
EYE_X = 3.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-5.5, 1.5), -7.75, -14.0, 1.5, 1.25, 6.5)               # brow over the big orbit
    hcube(head, xo(-5.75, 0.75), -1.25, -9.0, 0.75, 3.25, 6.0)             # cheek
    hcube(head, xo(-4.0, 0.75), -4.25, -23.0, 0.75, 1.25, 11.5)            # upper lip line
    cube(head, xo(-EYE_X - 0.25, 0.5), -3.25, -8.75, 0.5, 2.5, 3.0, "eye")  # the eye: big for the head (full size)
    hcube(head, xo(-5.25, 0.75), -2.75, -15.0, 0.75, 1.0, 5.25)            # lower rim of the orbit
    hcube(head, xo(-3.5, 0.5), -3.5, -19.5, 0.5, 1.5, 3.5)                 # the antorbital hollow's rim
    n = part(f"nostril{LR}", "head", hp((sx * 2.25, -4.5, -26.5)), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    # (skin-coloured: open, it sits over the eye as a little brow ridge; closed, it covers the eye)
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.5, -7.25), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.5, 3.5, "skin")

jaw = part("jaw", "head", hp((0, 2.0, -10.0)), (0.06, 0, 0), field=True, region="head")
hcube(jaw, -3.5, 0.25, -17.25, 7.0, 3.0, 18.25, "skin", {"top": "mouth"})
hbevel(jaw, -3.0, 2.0, -16.5, 6.0, 2.75, 16.0)                             # slim lower jaw
hbevel(jaw, -4.75, -0.75, -2.0, 9.5, 5.0, 6.0)                             # jaw joint
tongue = part("tongue", "jaw", hp((0, 0, -3)), field=True, region="head")
hcube(tongue, -1.75, -0.5, -13.0, 3.5, 1.0, 13.5, "tongue")

# teeth: small, sharp, a little hooked - a lizard-eater's
ti = 0
for sx in (-1, 1):
    for k, zz in enumerate([-26.0, -24.0, -22.0, -20.0, -18.0, -16.0, -14.0]):
        ln = [1.5, 1.75, 1.75, 1.5, 1.5, 1.25, 1.25][k] * rng.uniform(0.9, 1.1)
        tooth("head", f"toothU{ti}", hp((sx * (3.0 if zz > -25 else 2.25), 1.5, zz)), q(ln * HS) + 0.25, rake=0.25, splay=sx * 0.08); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-15.5, -13.5, -11.5, -9.5, -7.5]):
        ln = [1.5, 1.5, 1.25, 1.25, 1.0][k] * rng.uniform(0.9, 1.1)
        tooth("jaw", f"toothL{ti}", hp((sx * 2.75, 0.6, zz)), q(ln * HS) + 0.25, up=True, rake=-0.22, splay=-sx * 0.06); ti += 1

# the "crests": a row of small raised scales behind each eye (they twitch and lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", hp((sx * 2.5, -6.75, -3.0)), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -1.0 + k * 1.0, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: very long and slender - half its length
TAIL_W = [8.0, 7.0, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25, 1.75, 1.25]
TAIL_H = [8.5, 7.25, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25, 1.75, 1.25]
TAIL_L = [10.5, 11, 11.5, 11.5, 11.5, 11, 11, 10.5, 10.5, 10]
TAIL_R = [-0.12, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out stiff behind it
prev, pv = "hips", (0, -2.5, 9.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 3:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.375, -0.375, TAIL_L[i], 0.75, 0.75, 2.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long and slender, three forward toes (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (3.75, 11.5, 5.5), n=8, m=3)       # lean drumstick
    ellipsoid(th, (0, 16, -1.0), (2.75, 2.75, 3.25), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (2.25, 9.5, 2.5), n=6, m=3)                # long, thin shin
    ellipsoid(sh, (0, 13.5, 0.25), (1.75, 2.75, 2.0), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.5, 7.75, 1.75), n=5, m=2)                 # long, bird-like metatarsus
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.25, 0, -3.0, 4.5, 3.0, 5.0)
    # three slender forward toes: III (the middle, longest), IV (outer) and II (inner, here Toe0)
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 7.0)), (2, (sx * 1.5, -sx * 0.24, 5.75))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.875, 0.5, -tl * 0.55, 1.75, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.25, 1.0, 0.75], [1.0, 0.75, 0.5], 0.3, depth_scale=0.9)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.5, 0.25, -2.5), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -0.875, 0.5, -3.0, 1.75, 2.25, 3.5)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.75), (0.12, 0, 0), region="foot")
    cube(s2, -0.75, 0.25, -2.5, 1.5, 1.75, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.25), (-1.4, 0, 0), [1.25, 1.0, 0.75], [1.0, 0.75, 0.5], 0.3,
               depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 1.5), (1.1, 0, 0), [0.75, 0.5], [0.5, 0.25], 0.4)

# ============================================================== arms: short, two big clawed fingers and a tiny third
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 3.75, 1.75, -28.5), (0.35, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 3.0, 0), (1.4, 3.75, 1.5), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.25, 0), (-1.45, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.75, 0), (1.2, 3.25, 1.3), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 6.0, 0), (0.7, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -0.875, 2.5, 2.0, 1.75)
    # finger I (thick, with a big claw), finger II (the longest), III (a tiny stub), and the thumb slot (a nub)
    fingers = [(-0.75, 4.25, 0.12, 1.0), (0.5, 5.0, 0.0, 0.9), (1.0, 1.5, -0.1, 0.45), (sx * 1.25, 1.0, sx * 0.55, 0.35)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 1.75, -0.25 if not thumb else -0.5),
                  (0.25 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        wd = 0.75 if sc > 0.5 else 0.5
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.22, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.25, q(fl * 0.45)), 0.5)
        if sc > 0.5:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                       [q(1.5 * sc), q(1.25 * sc), 0.75], [0.75, 0.5, 0.25], 0.34)

# ============================================================== a low row of small scales down the neck, back and tail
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
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, 0),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-8, -1, 2.25), [(0, 1.0)], 0.75, 0.75, -0.3, "neck", lift=0.5)
scute_row("neck2", frange(-8.5, -1, 2.25), [(0, 1.0)], 0.75, 0.75, -0.3, "neck", lift=0.5)
scute_row("neck1", frange(-9, -1, 2.25), [(0, 1.0)], 0.75, 0.75, -0.3, "neck", lift=0.5)
scute_row("body", frange(-31, -2, 2.5), [(0, 1.0)], 1.0, 0.75, -0.3, "back", lift=0.5)
scute_row("hips", frange(-5, 9, 2.5), [(0, 1.0)], 1.0, 0.75, -0.35, "back", lift=0.5)
for n in range(1, 7):
    l = TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.1)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 1.0 * scale, 0.75 * scale, -0.4, "tail", lift=0.4)

EYES = [(sx * (EYE_X + 0.25), -2.0, -7.25) for sx in (-1, 1)]
# a dark band from the snout through the eye and down the neck (the Russet's), painted from STRIPE (left side; mirrored)
STRIPE = [("head", hp((3.75, -3.0, -18.0))), ("head", (EYE_X + 0.5, -2.0, -7.25)), ("head", hp((5.5, -2.0, -2.0))),
          ("neck3", (2.5, 0.0, -6.0)), ("neck3", (2.75, 0.25, -1.5)), ("neck2", (2.9, 0.5, -6.0)), ("neck2", (3.0, 0.75, -1.0)),
          ("neck1", (3.25, 1.0, -6.0)), ("neck1", (3.5, 1.0, -1.0)), ("body", (4.5, -2.0, -29.0)), ("body", (5.25, -3.0, -22.0))]
STRIPE_W = [0.45, 0.55, 0.6, 0.6, 0.6, 0.6, 0.6, 0.55, 0.5, 0.45, 0.35]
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
