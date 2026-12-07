"""Plateosaurus engelhardti - the "flat lizard" of the Late Triassic of Europe (the Trossingen and Frick bonebeds of
Germany and Switzerland, ~214-204 Ma) - geometry on the shared biped rig, built from its sauropodomorph cousin the
Mussaurus' (geometry_mussaurus.py: the same part names, leg and arm pivots, so MussaurusPoser's rearing, display,
hatchling-on-all-fours and feeding poses carry over - PlateosaurusPoser is its copy for this model; painted with the
Mussaurus' recipe and its own skins). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's scale, Plateosaurus.PLATEO_MODEL_SCALE).

Hundreds of skeletons are known - it is the best-known early dinosaur. What sets it apart from the Mussaurus:
 - a LONG, LOW skull (the Mussaurus' is short and deep), the snout drawn out, a long row of leaf-shaped teeth
 - a longer neck (three long segments)
 - (scaled up by the renderer: ~8 m against the Mussaurus' ~6, the hips ~2 blocks up)
 - the hands: the same huge, hooked thumb claw on a strong, grasping hand"""
import math, random


PARTS, BYNAME = [], {}
rng = random.Random(2015)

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


# ============================================================== torso: a long, deep, barrel-shaped trunk (a big plant-eater's gut),
# held near level from a broad pelvis; the shoulders a little lower than the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.5), (6.0, 7.25, 9.5), n=8, m=3)                  # the broad pelvis and the haunches
ellipsoid(hips, (0, -7.0, 2.0), (3.0, 2.25, 8.5), n=4, m=2, clip=(-99, -5.0))  # sacrum ridge
ellipsoid(hips, (0, 4.5, -2.0), (4.5, 3.5, 5.0), n=4, m=2, clip=(2.5, 99))     # the belly behind (between the thighs)

body = part("body", "hips", (0, -2.0, -7.0), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -0.5, -4.5), (5.75, 7.5, 7.0), n=6, m=3)                 # the waist
ellipsoid(body, (0, 1.75, -19.0), (8.0, 10.5, 14.5), n=8, m=3)               # the deep barrel of the gut
ellipsoid(body, (0, -7.5, -18.0), (3.5, 2.5, 14.5), n=4, m=2, clip=(-99, -6.0))  # dorsal muscle line
ellipsoid(body, (0, -1.5, -33.5), (6.0, 7.0, 6.0), n=6, m=3)                 # the shoulders / the neck's base
rib = part("ribcage", "body", (0, 8.0, -19), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (6.5, 4.0, 10.5), n=5, m=3, clip=(-1, 99))     # the belly (it breathes)

# ============================================================== neck: long, slender and flexible, carried up in a gentle S
neck1 = part("neck1", "body", (0, -4.0, -37.5), (-0.62, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -7.5), (3.6, 3.9, 9.0), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -15.0), (0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -7.25), (2.9, 3.15, 8.5), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.5, -6.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (1.75, 1.0, 5.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -14.5), (0.24, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -7.0), (2.5, 2.75, 8.25), n=6, m=3, axis="z")

# ============================================================== head: small, deep and short-snouted (a sauropodomorph's): a big
# nostril at the front of the snout, a large eye; leaf-shaped, serrated teeth along the jaws, no beak
head = part("head", "neck3", (0, -0.25, -13.75), (0.70, 0, 0), field=True, region="head")
bevel(head, -2.75, -4.75, -5.75, 5.5, 5.5, 6.5)                              # the braincase
bevel(head, -2.5, -2.0, -5.25, 5.0, 3.25, 4.75)                              # jaw muscles
bevel(head, -2.0, -3.75, -13.25, 4.0, 3.75, 8.25, faces_full={"bottom": "mouth"})   # the long, low snout
bevel(head, -1.5, -3.25, -15.0, 3.0, 3.25, 2.25, faces_full={"bottom": "mouth"})    # its narrow, rounded tip
cube(head, -0.5, -4.25, -13.25, 1.0, 0.75, 9.0)                              # nasal ridge
EYE_X = 2.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.0, 0.75), -5.0, -5.25, 0.75, 0.75, 3.0)                  # brow ridge over the eye
    cube(head, xo(-3.0, 0.5), -1.25, -4.75, 0.5, 2.0, 3.25)                  # cheek
    cube(head, xo(-2.25, 0.5), -1.5, -13.0, 0.5, 1.0, 7.75)                  # the lip line (over the teeth)
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.5, -4.75, 0.5, 2.0, 2.0, "eye")    # the large eye
    cube(head, xo(-2.75, 0.5), -2.5, -5.25, 0.5, 0.75, 2.75)                 # lower rim of the orbit
    n = part(f"nostril{LR}", "head", (sx * 1.0, -2.75, -14.25), field=True, region="head")
    cube(n, -0.375, -0.5, -0.75, 0.75, 1.0, 1.25, "nostril")                 # the big, round nostril near the snout's tip
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.5, -3.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.0, 1.0, 2.0, 2.0, "skin")

def leaf_tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """A leaf-shaped (lanceolate), coarsely serrated tooth: narrow at the root, broad fore-and-aft in the middle, a
    blunt tip - a plant-cropper's, not a meat-eater's blade."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.08, 0.08), splay), region="tooth")
    s = -1 if up else 1
    segs = [(0.5, 0.5, 0.5), (0.5, max(0.5, q(length * 0.45)), 1.0), (0.25, 0.5, 0.75)]
    y = 0.0
    for wd, ln, dd in segs:
        cube(t, -wd / 2, (y if s > 0 else -y - ln), -dd / 2, wd, ln, dd, "tooth")
        y += ln - 0.1
    return t

for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, z in enumerate((-14.0, -12.75, -11.5, -10.25, -9.0, -7.75, -6.5)):   # upper: a long row, just outside the lower jaw
        leaf_tooth("head", f"toothU{LR}{k}", (sx * 1.5, -0.25, z), 1.5 - 0.06 * k, rake=-0.12, splay=sx * 0.05)

jaw = part("jaw", "head", (0, -0.25, -4.75), (0.02, 0, 0), field=True, region="head")
cube(jaw, -1.5, -0.25, -10.0, 3.0, 1.25, 10.25, "skin", {"top": "mouth"})
bevel(jaw, -1.5, 0.75, -9.75, 3.0, 1.5, 9.75)                                # the long lower jaw
cube(jaw, -1.25, -0.25, -10.75, 2.5, 1.75, 1.25, "skin", {"top": "mouth"})     # the rounded chin
bevel(jaw, -2.5, -1.0, -1.0, 5.0, 3.0, 3.5)                                  # jaw joint
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, z in enumerate((-9.5, -8.25, -7.0, -5.75, -4.5, -3.25)):
        leaf_tooth("jaw", f"toothD{LR}{k}", (sx * 1.0, -0.25, z), 1.4 - 0.08 * k, up=True, rake=0.12, splay=sx * 0.05)
tongue = part("tongue", "jaw", (0, 0, -1.5), field=True, region="head")
cube(tongue, -0.875, -0.5, -7.75, 1.75, 0.75, 7.5, "tongue")

# small rounded bumps behind each eye (the template's "crests": they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.0, -4.75, -0.75), field=True, region="head")
    cube(c, -0.375, -0.5, -0.75, 0.75, 0.5, 1.5)

# ============================================================== tail: long and deep at the root (the counterweight of the long
# neck), tapering to a thin tip, held out behind and drooping a little
TAIL_W = [10.0, 8.75, 7.5, 6.5, 5.5, 4.75, 4.0, 3.25, 2.75, 2.0]
TAIL_H = [11.5, 10.0, 8.5, 7.25, 6.0, 5.0, 4.25, 3.5, 2.75, 2.0]
TAIL_L = [9.5, 9.5, 9.0, 9.0, 8.5, 8.5, 8.0, 7.5, 7.0, 6.5]
TAIL_R = [-0.05, 0.0, 0.02, 0.02, 0.02, 0.01, 0.0, 0.0, -0.01, -0.02]
prev, pv = "hips", (0, -2.5, 10.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 3:
        ellipsoid(t, (0, 0.5, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42 + 0.5, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: pillar-like and heavily muscled (a long thigh, a stout shin,
# a short, broad metatarsus) and a broad foot of four toes on the ground, the first with a big claw (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.75, -0.25), (5.5, 11.75, 8.0), n=8, m=3)    # the massive thigh
    ellipsoid(th, (0, 15.75, -1.0), (3.5, 3.5, 4.0), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.0, 0.75), (3.75, 7.75, 4.4), n=6, m=3)               # the calf
    ellipsoid(sh, (0, 11.75, 0.25), (2.9, 4.75, 3.1), n=4, m=2)              # lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.9, 7.5, 2.9), n=5, m=2)                    # the short, broad metatarsus
    ellipsoid(mt, (0, 11.5, 0), (3.1, 1.75, 3.1), n=3, m=2)                  # ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.0, 0, -3.0, 6.0, 3.25, 5.75)                                # the broad sole
    # three forward toes - III (the middle), IV (outer), II (inner, Toe0) - and the first toe (Toe3, inside): short,
    # stout and on the ground, with the biggest claw of the foot
    for j, (tx, yaw, tl) in ((1, (sx * 0.25, 0.0, 6.0)), (2, (sx * 2.25, -sx * 0.26, 5.25))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.125, 0.5, -tl * 0.55, 2.25, 2.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.875, 0.25, -tl * 0.5, 1.75, 2.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.35, 0, 0),
                   [1.25, 0.75], [1.0, 0.5], 0.3, depth_scale=1.4)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.75, 0.25, -2.5), (0, sx * 0.22, 0), region="foot")
    bevel(s1, -1.125, 0.5, -3.5, 2.25, 2.5, 4.0)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -3.25), (0.12, 0, 0), region="foot")
    cube(s2, -0.875, 0.25, -2.5, 1.75, 2.0, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.25), (-1.35, 0, 0), [1.5, 0.75], [1.0, 0.5], 0.3, depth_scale=1.4)
    h1 = part(f"{nm}Toe3a", f"{nm}Foot", (-sx * 2.75, 0.75, -1.5), (0, sx * 0.40, 0), region="foot")
    bevel(h1, -1.0, 0.75, -2.75, 2.0, 2.0, 3.25)                             # the first toe: short and stout, on the ground
    claw_chain(f"{nm}Toe3a", f"{nm}Hallux_", (0, 1.25, -2.5), (-1.25, 0, 0), [1.5, 1.0, 0.5], [1.25, 1.0, 0.5], 0.3, depth_scale=1.4)

# ============================================================== arms: strong, about half the leg's length; a five-fingered hand -
# the THUMB (Finger0) with a huge, curved, sharp claw (held off the ground; its weapon), the second (Finger1) and third
# (Finger2) fingers with smaller claws, a short fourth finger (Finger3, a nub) and a vestige of a fifth in the palm
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 5.75, 3.0, -32.0), (0.40, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 5.25, 0), (2.25, 6.25, 2.5), n=5, m=3)                # the heavy upper arm (a big deltoid crest)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 11.0, 0), (-1.10, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 4.0, 0), (1.75, 5.0, 1.9), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 8.5, 0), (0.55, 0, 0), field=True, region="arm")
    bevel(hd, -1.75, 0, -1.0, 3.5, 3.0, 2.0)
    cube(hd, (1.5 if sx > 0 else -2.0), 1.5, -0.5, 0.5, 1.0, 1.0)            # the fifth finger: a vestige in the palm
    # (x, finger length, splay, claw: (length, width, depth) or None) - the thumb medial (toward the body's midline)
    fingers = [(-1.25, 2.5, 0.35, (5.0, 1.5, 1.75)), (-0.25, 3.25, 0.05, (2.75, 1.0, 1.25)),
               (0.75, 3.0, -0.08, (2.25, 0.875, 1.0)), (1.5, 1.25, -0.3, None)]
    for j, (fx, fl, fz, cl) in enumerate(fingers):
        nub = cl is None
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.5, -0.25 if not nub else 0.25),
                  (0.2 if not nub else 0.5, 0, fz * sx), region="arm", field=True)
        wd = 1.5 if j == 0 else 1.0 if j < 3 else 0.75
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55) if not nub else fl, wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, (q(fl * 0.55) if not nub else fl) - 0.2, 0), (0.15, 0, 0), region="arm")
        if not nub:
            cube(f2, -wd / 2 + 0.125, 0, -wd / 2 + 0.125, wd - 0.25, max(0.25, q(fl * 0.45)), wd - 0.25)
            L, cw, cd = cl
            curl = 0.42 if j == 0 else 0.3                                    # the thumb claw: strongly curved, a hook
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.3 if j == 0 else 0.25, 0, 0),
                       [q(L * 0.4), q(L * 0.35), q(L * 0.25)], [cw, cw * 0.8, cw * 0.5], curl, depth_scale=cd / cw)
        else:
            cube(f2, -0.25, 0, -0.25, 0.5, 0.5, 0.5)

# ============================================================== a low line of small, rounded scales down the neck, back and tail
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

scute_row("neck1", frange(-12.0, -2.0, 3.0), [(0, 0.8)], 0.75, 0.5, -0.3, "neck", lift=0.4)
scute_row("body", frange(-34.0, -3.0, 3.5), [(0, 1.0)], 1.0, 0.5, -0.3, "back", lift=0.4)
scute_row("hips", frange(-4.0, 9.0, 3.5), [(0, 1.0)], 1.0, 0.5, -0.3, "back", lift=0.4)
for n in range(1, 9):
    l = TAIL_L[n - 1]
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.5), [(0, max(0.6, 1.0 - 0.05 * n))], 0.75, 0.75, -0.4, "tail", lift=0.25)

EYES = [(sx * (EYE_X + 0.25), -3.5, -3.75) for sx in (-1, 1)]
print("plateosaurus: scutes", oi)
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


# ============================================================== paint: the Mussaurus' recipe, its own skins
RECIPE = "geometry_mussaurus"
_E = dict(eye_glow=80, beak=((120, 104, 86), (60, 52, 44)))
SKINS = {
    # New Blood (Walking with Dinosaurs, 1999: the herd trekking across the Triassic desert): dull olive-brown, darker
    # mottling down the back, a pale khaki belly
    "new_blood": dict(base=(126, 112, 76), stripe=(70, 60, 40), belly=(214, 204, 168), accent=(108, 96, 64),
                      spike_l=(160, 146, 108), spike_d=(64, 56, 38), claw0=(34, 30, 24), claw1=(146, 132, 108),
                      ring=(66, 58, 40), iris=((222, 170, 64), (150, 96, 24)), stripe_amt=0.5, blotch_amt=0.75,
                      back=(88, 78, 52), back_amt=0.5, throat=((200, 190, 150), 0.5), **_E),
    # Trossingen (the Swabian bonebed of hundreds of skeletons): rust-red with dark bands across the back and tail
    "trossingen": ("laguna_colorada", dict(base=(168, 100, 70), stripe=(84, 40, 28), back=(120, 66, 44),
                                           tail_rings=((90, 44, 30), 0.55))),
    # Frick (the Swiss clay pit): grey-green with a pale belly and a dark face, speckled
    "frick": ("ashbed", dict(base=(104, 116, 98), stripe=(54, 62, 50), accent=(90, 100, 84), back=(72, 82, 66),
                             face=((60, 66, 56), 0.55), throat=((180, 186, 166), 0.5))),
    # Keuper (the Triassic red-and-green marls): olive above, a bold orange throat, banded like the striped Mussaurus
    "keuper": ("striped", dict(base=(132, 122, 80), throat=((214, 120, 56), 0.75))),
    # Engelhardt (the classic museum restoration): sandy ochre, plain, a darker back line
    "engelhardt": ("steppe", dict(base=(186, 156, 104), back=(150, 116, 70), hood=((150, 132, 108), 0.45))),
}
