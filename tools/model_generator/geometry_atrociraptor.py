"""Atrociraptor marshalli - geometry on the Velociraptor's frame (geometry_velociraptor.py: the same rig, part names and
leg pivot lengths as the Velociraptor and the Indoraptor, so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "savage robber" of the Horseshoe Canyon Formation, Alberta (Late Cretaceous, ~70 Ma; Currie & Varricchio 2004),
known from a skull: what sets it apart from the Velociraptor -
 - a SHORT, DEEP, boxy snout (a tall maxilla) instead of the long, low, upturned one; a heavy brow
 - big, near-equal teeth set at a forward slant (PROCUMBENT) in short, deep jaws
 - (Jurassic World Dominion, 2022) a scaly, heavier-headed raptor with only a short crest of quills
The rest of the frame is the Velociraptor's.

(The Velociraptor's notes follow.)
Velociraptor - geometry on the shared rig (same part names and leg pivot lengths as the Indoraptor, whose frame it
is: every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

An original look for this mod: the agile pack hunter, smaller and lighter than the Indoraptor.
 - a long, narrow, slightly upturned raptor skull: a low brow ridge over each eye, a slim snout full of small, sharp,
   backward-curved teeth, and a low crest of short quills from the back of the head
 - a slender S-curved neck with a ruff of short, feather-like quills, a compact, deep chest and narrow hips
 - grasping arms with three long clawed fingers
 - raptor legs: two weight-bearing toes and the big sickle claw held up off the ground
 - a long, stiff tail
 - a sandy-khaki hide with dark tiger bands over the back and tail, a cream belly and a dark slate band from the eye
   along the neck and flank (painted from STRIPE below)"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(2004071100)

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

# ============================================================== head: SHORT and DEEP - the "savage robber's" boxy skull
head = part("head", "neck3", (0, -0.5, -7.25), (0.40, 0, 0), field=True, region="head")
bevel(head, -5.25, -7.5, -12.0, 10.5, 10.25, 12.25)                        # cranium (a little broader)
bevel(head, -5.75, -3.0, -10.0, 11.5, 6.0, 9.0)                            # heavy jaw muscles
bevel(head, -4.25, -7.0, -20.0, 8.5, 8.75, 9.75, faces_full={"bottom": "mouth"})   # the short, TALL snout (deep maxilla)
bevel(head, -3.5, -6.5, -22.75, 7.0, 8.25, 3.5, faces_full={"bottom": "mouth"})    # blunt snout tip
cube(head, -2.0, -7.75, -22.0, 4.0, 0.75, 10.5)                             # a high, straight nasal ridge
cube(head, -1.5, -8.25, -19.5, 3.0, 0.75, 5.0)                              # a low boss over the nostrils
EYE_X = 5.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-6.0, 2.25), -8.0, -14.25, 2.25, 1.25, 7.75)             # a heavy, scowling brow ridge
    cube(head, xo(-5.5, 1.5), -8.75, -13.0, 1.5, 0.75, 4.0)                # bony bumps on the brow
    cube(head, xo(-6.0, 1.0), -6.25, -8.0, 1.0, 2.5, 1.75)                 # postorbital bar
    cube(head, xo(-4.75, 0.75), -4.0, -20.5, 0.75, 1.5, 9.25)              # upper lip line
    cube(head, xo(-6.0, 0.75), -1.25, -9.0, 0.75, 3.5, 6.0)                # cheek
    cube(head, xo(-5.4, 0.5), -6.75, -12.25, 0.5, 2.5, 3.0, "eye")         # eye
    cube(head, xo(-5.75, 1.0), -4.25, -12.5, 1.0, 0.75, 3.5)               # lower eyelid
    cube(head, xo(-4.5, 0.5), -4.5, -17.5, 0.5, 2.0, 3.0)                  # the antorbital hollow's rim (small, low)
    n = part(f"nostril{LR}", "head", (sx * 3.25, -5.0, -21.5), field=True, region="head")
    cube(n, -0.375, -0.75, -0.75, 0.75, 1.5, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 5.28, -9.0, -10.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.5, 3.75, "lid")

jaw = part("jaw", "head", (0, 2.0, -10.0), (0.08, 0, 0), field=True, region="head")
cube(jaw, -4.0, 0.25, -12.25, 8.0, 3.75, 13.25, "skin", {"top": "mouth"})
bevel(jaw, -3.75, 2.25, -12.0, 7.5, 3.25, 11.5)                            # a deep, short dentary
bevel(jaw, -5.25, -0.75, -2.0, 10.5, 5.5, 6.0)                             # jaw joint
for sx in (-1, 1):
    cube(jaw, -4.5 if sx < 0 else 3.75, 0.75, -11.5, 0.75, 3.0, 9.5)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.25, -0.5, -9.0, 4.5, 1.0, 9.5, "tongue")

# teeth: BIG, near-equal, strongly PROCUMBENT (slanted forward) teeth - Atrociraptor's mark (Currie & Varricchio 2004)
ti = 0
for sx in (-1, 1):
    zs = [-21.5, -20.0, -18.5, -17.0, -15.5, -14.0, -12.5]
    for k, zz in enumerate(zs):
        ln = [2.75, 2.75, 2.75, 2.5, 2.5, 2.25, 2.0][k] * rng.uniform(0.92, 1.08)
        tooth("head", f"toothU{ti}", (sx * (3.75 if zz > -21 else 3.0), 1.75, zz), ln, rake=-0.22, splay=sx * 0.08); ti += 1
for xx in (-1.5, 0.0, 1.5):
    tooth("head", f"toothU{ti}", (xx, 1.5, -22.5), 2.25, rake=-0.3); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-11.0, -9.5, -8.0, -6.5, -5.0, -3.5]):
        ln = [2.25, 2.25, 2.0, 2.0, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        tooth("jaw", f"toothL{ti}", (sx * 3.25, 0.6, zz), ln, up=True, rake=0.18, splay=-sx * 0.06); ti += 1
for xx in (-1.25, 0.0, 1.25):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -12.0), 2.0, up=True, rake=0.3); ti += 1

# a short, stiff crest of quills at the back of the head (crests: they perk up and bristle) - shorter than the
# Velociraptor's mane: the Dominion animals are mostly scaly
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 1.25, -7.25, -2.5), field=True, region="spike")
    for k in range(6):
        ln = [1.75, 2.25, 2.75, 3.0, 2.75, 2.25][k] * rng.uniform(0.9, 1.1)
        quill(nm, f"{nm}Quill{k}", (sx * (k % 3) * 0.75, k * 0.25, -k * 1.0 + 3.0),
              (-1.3 + k * 0.04, sx * 0.05 * k, sx * (0.15 + (k % 3) * 0.15)), 0.75, ln, 2)
for k in range(5):                                                         # rough bony bumps over the skull and snout
    for sx in (-1, 1):
        quill("head", f"skullQuill{k}{'L' if sx > 0 else 'R'}", (sx * (1.25 + (k % 2) * 0.75), -7.5, -18.0 + k * 2.75),
              (-1.2 - k * 0.04, 0, sx * 0.3), 0.75, 0.75 + k * 0.25, 2, region="head")

# ============================================================== tail: very long, thin, whip-like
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
    if i == 9:
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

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

# ============================================================== arms: long, thin, long fingers and hooked claws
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

# ============================================================== quills down the neck, osteoderms down the back and tail
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def quill_row(parent, zs, xs, base, height, tilt, group, levels=3):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.15, 0.15); z = zz + rng.uniform(-0.25, 0.25)
            y = surface_top(p, z, x) + 0.75
            quill(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.1, 0.1), rng.uniform(-0.08, 0.08),
                  (-0.3 if xx < -0.5 else 0.3 if xx > 0.5 else 0)), q(base * sc), q(height * sc * rng.uniform(0.8, 1.2)),
                  levels, group=group)
            oi += 1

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

quill_row("neck3", frange(-8, 0, 1.75), [(-0.75, 1.0), (0.75, 1.0)], 0.75, 2.25, -1.0, "neck", levels=2)
quill_row("neck2", frange(-9, 0, 2.0), [(-0.75, 1.0), (0.75, 1.0)], 0.75, 2.0, -1.0, "neck", levels=2)
quill_row("neck1", frange(-9.5, 0, 2.25), [(-0.75, 0.9), (0.75, 0.9)], 0.75, 1.75, -1.05, "neck", levels=2)
scute_row("body", frange(-32, -2, 2.5), [(-1.25, 1.0), (1.25, 1.0)], 1.5, 1.5, -0.3, "back")
scute_row("hips", frange(-6, 10, 2.5), [(-1.25, 1.0), (1.25, 1.0)], 1.5, 1.5, -0.35, "back")
for n in range(1, 9):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.07)
    xs = [(-0.75, 1.0), (0.75, 1.0)] if n <= 5 else [(0, 1.0)]
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 2.75), xs, 1.5 * scale, 1.25 * scale, -0.4, "tail", lift=0.5)

EYES = [(sx * EYE_X, -5.5, -10.75) for sx in (-1, 1)]
# The golden lateral stripe (painted): left-side points (part, local point) along the flank; mirrored for the right.
STRIPE = [("head", (4.75, -1.5, -13.0)), ("head", (5.5, -0.5, -7.5)), ("neck3", (3.5, 1.5, -5.0)), ("neck3", (3.75, 1.25, -1.0)),
          ("neck2", (4.0, 1.25, -5.0)), ("neck2", (4.25, 1.0, -1.0)), ("neck1", (4.5, 1.0, -5.0)), ("neck1", (4.75, 0.75, -1.0)),
          ("body", (6.25, -1.75, -30.0)), ("body", (7.25, -3.5, -24.0)), ("body", (7.25, -4.0, -16.0)),
          ("body", (6.25, -4.25, -8.0)), ("body", (6.0, -4.0, -2.0)), ("hips", (7.0, -3.5, -3.0)), ("hips", (7.25, -3.5, 4.0)),
          ("hips", (6.0, -3.0, 9.0))] + \
         [(f"tail{i + 1}", (TAIL_W[i] / 2 - 0.25, -0.5, TAIL_L[i] * f)) for i in range(8) for f in (0.3, 0.8)]
# band width along the stripe (x the base width): full on the neck and flank, thinning down the tail
STRIPE_W = [0.8, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 0.95, 0.9, 0.85, 0.8] + \
           [max(0.35, 0.75 - i * 0.055) for i in range(16)]
print("quills/scutes", oi, "teeth", ti)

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

RECIPE = "geometry_velociraptor"     # painted with the Velociraptor's recipe (the banded hide, the lateral band), in its own schemes

# ============================================================== skins (the Velociraptor's recipe keys: stripe = the tiger
# bands, accent = the blotches, gold = the band from the eye down the flank, back = a darker back, mask = an eye band)
SKINS = {
    # Ghost (Jurassic World Dominion): the pale one - bone-white, faint grey bands, a smoky mask round the eyes
    "ghost": dict(base=(214, 212, 204), stripe=(150, 150, 148), belly=(236, 234, 228), accent=(192, 190, 182),
                  spike_l=(232, 230, 224), spike_d=(120, 120, 120), claw0=(30, 30, 32), claw1=(120, 118, 114),
                  ring=(70, 72, 78), iris=((236, 226, 150), (180, 156, 70)), stripe_amt=0.45, blotch_amt=0.35,
                  dorsal_stripes=True, eye_glow=120, mask=(96, 98, 104)),
    # Panthera (Jurassic World Dominion): the black one - charcoal-black with darker rosette blotches, golden eyes
    "panthera": dict(base=(44, 44, 46), stripe=(22, 22, 24), belly=(84, 82, 80), accent=(30, 30, 32),
                     spike_l=(92, 92, 92), spike_d=(18, 18, 20), claw0=(16, 16, 18), claw1=(86, 84, 82),
                     ring=(18, 18, 20), iris=((252, 206, 60), (200, 120, 20)), stripe_amt=0.35, blotch_amt=0.6,
                     dorsal_stripes=True, eye_glow=140, back=(30, 30, 32), back_amt=0.6),
    # Red (Jurassic World Dominion): brick-red with dark maroon bands over the back, a rusty belly
    "red": dict(base=(150, 58, 40), stripe=(64, 22, 18), belly=(196, 132, 100), accent=(124, 44, 30),
                spike_l=(196, 120, 92), spike_d=(56, 20, 16), claw0=(22, 16, 14), claw1=(108, 80, 66),
                ring=(44, 18, 14), iris=((250, 198, 70), (196, 104, 20)), stripe_amt=0.7, blotch_amt=0.4,
                dorsal_stripes=True, eye_glow=120, back=(110, 38, 28), back_amt=0.5),
    # Tiger (Jurassic World Dominion): tawny orange with bold black tiger stripes, a cream belly
    "tiger": dict(base=(196, 120, 52), stripe=(30, 22, 18), belly=(232, 210, 170), accent=(176, 102, 42),
                  spike_l=(222, 186, 140), spike_d=(30, 24, 20), claw0=(20, 18, 16), claw1=(104, 88, 70),
                  ring=(34, 26, 20), iris=((246, 220, 90), (190, 140, 30)), stripe_amt=1.0, blotch_amt=0.3,
                  dorsal_stripes=True, eye_glow=120),
    # Horseshoe Canyon (natural): olive-brown with a darker back, dull bars and a buff belly - a raptor of the
    # Maastrichtian swamps and coal forests of Alberta
    "horseshoe": dict(base=(122, 104, 74), stripe=(62, 50, 36), belly=(206, 190, 150), accent=(104, 90, 62),
                      spike_l=(168, 150, 112), spike_d=(56, 46, 34), claw0=(22, 20, 18), claw1=(100, 90, 74),
                      ring=(44, 36, 28), iris=((236, 186, 70), (176, 110, 24)), stripe_amt=0.6, blotch_amt=0.45,
                      dorsal_stripes=True, eye_glow=120, back=(84, 70, 50), back_amt=0.5,
                      gold=((70, 58, 42), (92, 78, 56), (50, 42, 30))),
}
