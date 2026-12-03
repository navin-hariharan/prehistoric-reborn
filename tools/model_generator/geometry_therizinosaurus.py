"""Therizinosaurus - geometry on the shared biped rig (the Gallimimus' / Velociraptor's frame: the same part names and leg
pivot lengths, so every animation and the gait calibration carry over), modelled after the real animal
(Therizinosaurus cheloniformis, the Nemegt Formation of Mongolia: about 9-10 m long, ~5 m tall with the neck raised,
~5 t) and the Jurassic World Dominion animal; the renderer scales it to true size
(Therizinosaurus.THERI_MODEL_SCALE). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the scale).

 - a small head on a long, thick neck carried high; a narrow, low skull ending in a toothless keratin beak (it crops
   leaves), small eyes (poor eyesight - it hunts by movement and sound)
 - a big, deep, pot-bellied body carried steeply upright (a huge gut for fermenting leaves); very broad hips
 - stout legs with a broad, four-toed foot (all four toes bear weight - a plodder, not a runner)
 - long, powerful arms with three fingers, each with an enormous, laterally flattened scythe claw (~1 m on the first
   finger) - the claws it pulls branches down with, and its weapons
 - a short tail
 - the shaggy feather coat of Jurassic World Dominion (group "feather", shown on every skin): long hair-like plumes on the
   neck, back, flanks and thighs, long trailing feathers on the forearms, a fan at the tail; the face, shins and feet
   bare and scaly
"""
import math, random


PARTS, BYNAME = [], {}
rng = random.Random(2022)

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

def feather(parent, name, pivot, rot, width, length):
    """Flat, slightly tapered tuft of feathers growing up (-y) from its pivot (shown only on the feathered skins)."""
    f = part(name, parent, pivot, rot, region="quill", group="feather")
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

# ============================================================== torso: a big pot-bellied body carried steeply upright, very broad hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -2.0, 1.5), (8.5, 9.0, 11.0), n=8, m=3)                 # the broad, deep pelvis
ellipsoid(hips, (0, -9.0, 2.0), (4.5, 3.0, 9.5), n=4, m=2, clip=(-99, -6.5))  # sacrum

body = part("body", "hips", (0, -3.0, -6.5), (-0.55, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.5, -5.0), (8.25, 9.5, 8.0), n=6, m=3)               # the waist
ellipsoid(body, (0, 3.0, -16.5), (10.5, 14.5, 12.5), n=8, m=3)            # the huge, sagging belly and chest (a leaf-fermenting gut)
ellipsoid(body, (0, -8.0, -16.0), (5.0, 3.0, 13.0), n=4, m=2, clip=(-99, -6.5))   # dorsal muscle line
ellipsoid(body, (0, -3.0, -29.0), (7.5, 7.75, 6.5), n=6, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 7, -16), field=True, region="body")
ellipsoid(rib, (0, 1.0, -0.5), (8.0, 5.0, 9.5), n=5, m=3, clip=(-1, 99))  # the belly (it breathes)

# ============================================================== neck: long and thick, carried high
neck1 = part("neck1", "body", (0, -6.0, -33.0), (-0.45, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -6.5), (5.5, 5.75, 8.0), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -12.5), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -6.0), (4.75, 5.0, 7.5), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 3.25, -5.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.5, 1.25, 5.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -11.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -5.5), (4.0, 4.25, 7.0), n=6, m=3, axis="z")

# ============================================================== head: small, narrow and low; a toothless keratin beak; small eyes
head = part("head", "neck3", (0, -0.25, -10.5), (0.92, 0, 0), field=True, region="head")
bevel(head, -3.5, -5.5, -7.0, 7.0, 6.5, 7.75)                              # the braincase
bevel(head, -3.25, -2.25, -6.5, 6.5, 4.0, 6.0)                             # jaw muscles
bevel(head, -2.75, -5.0, -13.25, 5.5, 5.0, 7.0, faces_full={"bottom": "mouth"})   # the deep snout
bevel(head, -2.25, -4.5, -17.25, 4.5, 4.0, 4.5, "beak", faces_full={"bottom": "mouth"})  # the upper beak
cube(head, -1.75, -4.0, -18.25, 3.5, 3.25, 1.25, "beak", {"bottom": "mouth"})         # its blunt, down-turned tip
cube(head, -0.75, -5.5, -13.5, 1.5, 0.75, 8.0)                               # nasal ridge
EYE_X = 3.5
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.75, 1.0), -5.75, -6.25, 1.0, 1.0, 3.25)                 # heavy brow over the small eye
    cube(head, xo(-3.75, 0.5), -1.25, -5.75, 0.5, 2.25, 4.0)                 # cheek
    cube(head, xo(-3.0, 0.5), -2.75, -12.75, 0.5, 1.0, 6.0)                  # the lip line
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.5, -5.5, 0.5, 1.75, 1.75, "eye")   # the eye: small (poor eyesight)
    cube(head, xo(-3.5, 0.5), -2.75, -6.25, 0.5, 0.75, 3.0)                  # lower rim of the orbit
    n = part(f"nostril{LR}", "head", (sx * 1.6, -4.25, -13.75), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.5, -4.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.0, 1.0, 1.75, 2.0, "skin")

jaw = part("jaw", "head", (0, -0.25, -6.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -2.5, -0.25, -11.25, 5.0, 1.5, 10.0, "skin", {"top": "mouth"})
bevel(jaw, -2.25, 0.75, -10.5, 4.5, 1.75, 9.5)                               # the lower jaw
cube(jaw, -2.0, -0.5, -12.0, 4.0, 2.25, 2.25, "beak", {"top": "mouth"})       # the lower beak
bevel(jaw, -3.0, -1.0, -1.5, 6.0, 3.25, 4.0)                                 # jaw joint
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.25, -0.5, -8.5, 2.5, 0.75, 8.25, "tongue")

# the "crests": a little fringe of short quills behind each eye (they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.5, -5.25, -1.0), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -1.0 + k * 0.75, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: short and stout, held a little below the horizontal
TAIL_W = [12.0, 10.5, 9.0, 7.75, 6.5, 5.5, 4.5, 3.75, 3.0, 2.25]
TAIL_H = [13.0, 11.0, 9.25, 7.75, 6.5, 5.5, 4.5, 3.75, 3.0, 2.25]
TAIL_L = [5.5, 5.0, 4.5, 4.25, 4.0, 3.75, 3.5, 3.25, 3.0, 3.0]
TAIL_R = [0.30, 0.06, 0.04, 0.03, 0.02, 0.02, 0.0, -0.02, -0.03, -0.04]
prev, pv = "hips", (0, -3.5, 10.5)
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
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: stout pillars, a broad four-toed foot (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 7.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 6.0, -0.25), (6.25, 12.0, 8.5), n=8, m=3)       # the massive thigh
    ellipsoid(th, (0, 16.0, -1.0), (4.5, 4.0, 5.0), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.5, 0.5), (4.5, 8.5, 5.25), n=6, m=3)                # the thick calf
    ellipsoid(sh, (0, 12.0, 0.25), (3.5, 5.0, 3.75), n=4, m=2)              # lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (3.25, 7.75, 3.5), n=5, m=2)                  # the stout metatarsus
    ellipsoid(mt, (0, 11.5, 0), (3.5, 1.75, 3.75), n=3, m=2)                # ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.5, 0, -3.5, 7.0, 3.25, 6.5)                                # the broad sole
    # four weight-bearing toes: III (the middle), IV (outer), II (inner, Toe0) and the short I (Toe3, inside)
    for j, (tx, yaw, tl) in ((1, (sx * 0.25, 0.0, 7.0)), (2, (sx * 2.5, -sx * 0.30, 6.0))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.25), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.25, 0.5, -tl * 0.55, 2.5, 2.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.0, 0.25, -tl * 0.5, 2.0, 2.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.35, 0, 0),
                   [1.5, 1.0], [1.25, 0.75], 0.3, depth_scale=1.4)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 2.0, 0.25, -3.0), (0, sx * 0.26, 0), region="foot")
    bevel(s1, -1.25, 0.5, -3.5, 2.5, 2.5, 4.0)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -3.25), (0.12, 0, 0), region="foot")
    cube(s2, -1.0, 0.25, -2.75, 2.0, 2.0, 3.0)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.5), (-1.35, 0, 0), [1.5, 1.0], [1.25, 0.75], 0.3, depth_scale=1.4)
    h1 = part(f"{nm}Toe3a", f"{nm}Foot", (-sx * 3.25, 0.75, -1.25), (0, sx * 0.7, 0), region="foot")
    bevel(h1, -1.0, 0.5, -2.75, 2.0, 2.0, 3.25)
    claw_chain(f"{nm}Toe3a", f"{nm}Hallux_", (0, 1.25, -2.5), (-1.35, 0, 0), [1.25, 0.75], [1.0, 0.5], 0.3, depth_scale=1.4)

# ============================================================== arms: long and powerful; three fingers, each with a huge, flat,
# gently curved scythe claw (the first the longest, ~1 m), and a nub
L_CLAW = [16.0, 13.5, 11.0]          # claw lengths in units (finger I, II, III)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 7.0, 2.0, -28.5), (0.55, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 6.5, 0), (2.75, 8.0, 3.0), n=5, m=3)                  # the heavy upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 14.0, 0), (-1.25, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 6.0, 0), (2.25, 7.0, 2.4), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 12.75, 0), (0.75, 0, 0), field=True, region="arm")
    bevel(hd, -2.25, 0, -1.25, 4.5, 3.5, 2.5)
    fingers = [(-1.4, 4.0, 0.10, 0), (0.0, 4.5, 0.0, 1), (1.4, 4.0, -0.10, 2), (sx * 2.25, 1.25, sx * 0.5, -1)]
    for j, (fx, fl, fz, ci) in enumerate(fingers):
        thumb = ci < 0
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 3.0, 0.0 if not thumb else -0.5),
                  (0.25 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        wd = 1.25 if not thumb else 0.75
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.15, 0, 0), region="arm")
        cube(f2, -0.5, 0, -0.5, 1.0, max(0.25, q(fl * 0.45)), 1.0)
        if not thumb:
            # the scythe: long, flattened side to side (thin across, deep fore-and-aft), curving gently back
            L = L_CLAW[ci]
            segs = [L * 0.3, L * 0.27, L * 0.24, L * 0.19]
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                       [q(v) for v in segs], [0.75, 0.75, 0.5, 0.25], 0.13, depth_scale=2.6)

# ============================================================== a low row of small scales down the tail (under the plumes)
oi = 0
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

for n in range(6, 10):
    l = TAIL_L[n - 1]
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 0.75, 0.5, -0.4, "tail", lift=0.4)

# ============================================================== the shaggy coat (Jurassic World Dominion): long, hair-like plumes
# hanging back and down over the neck, back, flanks and thighs, trailing feathers on the forearms, a fan at the tail tip
fi = 0
def plume(parent, pivot, rot, width, length):
    global fi
    feather(parent, f"feather{fi}", pivot, rot, width, length)
    fi += 1

def coat(parent, zs, xs, width, length, tilt, splay=0.0, jitter=0.15, ytop=None):
    """Rows of plumes: xs = list of (x, scale); each hangs back (tilt) and out to the side (splay)."""
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            x = xx + rng.uniform(-0.25, 0.25); z = zz + rng.uniform(-0.3, 0.3)
            y = (ytop if ytop is not None else surface_top(p, z, x)) + 0.75
            plume(parent, (x, y, z), (tilt + rng.uniform(-jitter, jitter), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.1, 0.1)),
                  q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))

def side_coat(parent, zs, ys, xsurf, width, length, tilt, splay):
    """Plumes rooted on the flanks (x = +-xsurf(y, z)) hanging down and back."""
    p = BYNAME[parent]
    for zz in zs:
        for yy in ys:
            for sx in (-1, 1):
                x = surface_x(p, yy, zz) if xsurf is None else xsurf
                if x <= 0.0:
                    continue
                z = zz + rng.uniform(-0.3, 0.3)
                plume(parent, (sx * (x - 0.5), yy + rng.uniform(-0.3, 0.3), z),
                      (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.1, 0.1), sx * splay + rng.uniform(-0.12, 0.12)),
                      q(width * rng.uniform(0.9, 1.1)), q(length * rng.uniform(0.85, 1.15)))

# the neck: a long mane down the top, shaggy tufts on the sides and under the throat
for nk, r, ln in (("neck1", 4.75, 1.0), ("neck2", 4.0, 0.9), ("neck3", 3.5, 0.7)):
    coat(nk, frange(-12.5, -1.0, 2.25), [(0, 1.0), (-r * 0.55, 0.9), (r * 0.55, 0.9)], 2.75, 6.5 * ln, -2.35, 0.6)
    side_coat(nk, frange(-12.0, -1.5, 2.75), [-1.0, 1.75], None, 2.5, 5.5 * ln, -2.6, 0.45)
# the back and flanks: a long shaggy coat lying back and hanging down the sides
coat("body", frange(-30.0, -2.0, 2.75), [(-4.5, 1.0), (0, 1.0), (4.5, 1.0)], 3.25, 8.0, -2.0, 0.5)
side_coat("body", frange(-28.0, -4.0, 3.25), [-5.0, 1.0, 7.0], None, 3.0, 8.0, -2.75, 0.3)
coat("hips", frange(-6.0, 9.0, 2.75), [(-5.0, 1.0), (0, 1.0), (5.0, 1.0)], 3.25, 8.0, -2.1, 0.5)
side_coat("hips", frange(-6.0, 8.0, 3.25), [-4.0, 2.0], None, 3.0, 8.5, -2.8, 0.3)
# the tail: a fringe down its sides, a fan of long plumes at the tip
for n in range(1, 11):
    sc = max(0.55, 1.0 - (n - 1) * 0.05)
    coat(f"tail{n}", frange(0.5, TAIL_L[n - 1] - 0.75, 2.5), [(-TAIL_W[n - 1] * 0.3, sc), (TAIL_W[n - 1] * 0.3, sc)],
         2.75, 6.5, -1.85, 0.9)
for k in range(5):
    plume("tail10", (0.6 * (k - 2), 0.0, TAIL_L[9] - 0.5), (-1.6 + 0.05 * abs(k - 2), 0, 0.28 * (k - 2)), 2.5, 9.0 - abs(k - 2))
# shaggy "trousers" on the thighs
for sx, nm in ((1, "left"), (-1, "right")):
    for k, (yy, zz) in enumerate(((0.5, -5.0), (4.0, -6.0), (8.0, -5.0), (12.0, -3.5), (0.5, 3.0), (4.5, 4.5), (9.0, 3.5),
                                  (2.0, -1.0), (7.0, 0.5))):
        plume(f"{nm}Thigh", (sx * 4.75, yy, zz), (-2.85 + 0.05 * k, 0, sx * 0.35), 3.25, 7.5 - 0.2 * k)
    # the arm coat, and long trailing feathers down the back of the forearm (the "wings" of a therizinosaur)
    for k in range(4):
        plume(f"{nm}UpperArm", (sx * 2.25, 2.0 + 3.0 * k, 1.5), (-2.7, 0, sx * 0.35), 3.0, 6.5)
    for k in range(5):
        plume(f"{nm}Forearm", (sx * 0.75, 1.0 + 2.25 * k, 1.75), (-1.9 + 0.08 * k, 0, sx * 0.12), 2.5, 9.0 - 0.6 * k)

EYES = [(sx * (EYE_X + 0.25), -3.625, -4.625) for sx in (-1, 1)]
print("scutes", oi, "feathers", fi)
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
