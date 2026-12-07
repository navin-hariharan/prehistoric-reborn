"""Heterodontosaurus tucki - "different-toothed lizard", a tiny ornithischian of the Early Jurassic of southern Africa
(the upper Elliot Formation of South Africa and Lesotho, ~200-190 million years ago: about 1.2 m long, a third of it
tail, ~2-3.5 kg) - geometry on the shared rig, built from its cousin the Hypsilophodon's (geometry_hypsilophodon.py: the
same part names and leg pivot lengths, so every animation and the gait calibration carry over; painted on its recipe,
its own skins). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's scale,
Heterodontosaurus.HETERO_MODEL_SCALE).

What sets it apart from the Hypsilophodon:
 - THREE KINDS OF TEETH: small incisor-like pegs at the front of the upper jaw behind a short horny beak, a pair of big
   curved TUSKS (caniniform teeth: the lower one rising outside the snout into a notch in the upper jaw, a smaller upper
   one behind the pegs), and chisel-like cheek teeth behind - a short, deep, boxy head
 - LONG ARMS with big, strong hands - five fingers, the first three with large curved claws (grasping, digging)
 - a slimmer body, long legs, a long tail
 - the BRISTLES (group "feather": the renderer shows them on the bristled skins): a mane of long, stiff, hair-like
   filaments down the neck, the back and the top of the tail, like its cousin Tianyulong's, and a fringe on the thighs
"""

import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1849)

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


# ============================================================== torso: compact, a deep plant-eater's belly
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (4.75, 6.25, 8.5), n=8, m=3)                # pelvis and haunches
ellipsoid(hips, (0, -6.25, 2.0), (2.75, 2.25, 8.0), n=4, m=2, clip=(-99, -4.5))   # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.04, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.75, -4.5), (4.75, 6.0, 6.5), n=6, m=3)                # the waist
ellipsoid(body, (0, -0.75, -14.5), (5.25, 7.0, 9.0), n=8, m=3)             # a slimmer belly than the Hypsilophodon's
ellipsoid(body, (0, -6.25, -13), (3.0, 2.0, 10.5), n=4, m=2, clip=(-99, -5))  # dorsal muscle line
ellipsoid(body, (0, -2.75, -22.5), (4.25, 5.0, 4.75), n=6, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 5, -14), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (5.0, 3.25, 7.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: short, carried forward and a little up
neck1 = part("neck1", "body", (0, -3.5, -25.5), (-0.62, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.75), (3.25, 3.5, 5.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -7.0), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.5), (2.75, 3.0, 4.75), n=5, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.25, -3.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.25), (1.75, 1.0, 3.25), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -6.5), (0.22, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.25), (2.5, 2.75, 4.5), n=5, m=3, axis="z")

# ============================================================== head: short and deep, a huge eye, a short pointed beak
head = part("head", "neck3", (0, -0.25, -6.25), (0.52, 0, 0), field=True, region="head")
bevel(head, -3.5, -5.5, -7.0, 7.0, 6.75, 7.5)                               # the rounded braincase
bevel(head, -3.25, -2.25, -6.5, 6.5, 4.25, 6.0)                             # jaw muscles
bevel(head, -2.75, -4.5, -9.75, 5.5, 4.25, 4.0, faces_full={"bottom": "mouth"})     # the short, deep snout ...
bevel(head, -2.5, -4.0, -12.25, 5.0, 3.75, 3.0, faces_full={"bottom": "mouth"})     # ... boxy (the tusks' roots)
bevel(head, -1.5, -3.0, -14.25, 3.0, 2.75, 2.5, "beak", faces_full={"bottom": "mouth"})  # the horny beak
cube(head, -0.875, -2.5, -15.0, 1.75, 2.25, 1.0, "beak", {"bottom": "mouth"})          # its pointed, hooked tip
cube(head, -0.75, -5.0, -10.0, 1.5, 0.75, 4.5)                              # nasal ridge
EYE_X = 3.5
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.75, 1.25), -6.0, -7.25, 1.25, 1.0, 4.5)                  # the palpebral bar: a bony brow over the eye
    cube(head, xo(-3.0, 0.75), -2.5, -10.75, 0.75, 2.5, 4.75)                # the cheek (fleshy, over the tooth row)
    cube(head, xo(-3.75, 0.75), -1.0, -6.0, 0.75, 2.25, 4.0)                 # the cheek pouch's bulge at the jaw joint
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.75, -6.25, 0.5, 3.0, 3.25, "eye")  # the eye: very big, on the side
    cube(head, xo(-3.5, 0.5), -1.75, -7.25, 0.5, 0.75, 3.75)                 # lower rim of the orbit
    n = part(f"nostril{LR}", "head", (sx * 1.25, -2.75, -12.25), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    # (skin-coloured: open, it sits over the eye as a little brow ridge; closed, it covers the eye)
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -6.0, -4.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.75, 3.5, "skin")
    # the incisor-like pegs at the front of the upper jaw, behind the beak
    for k in range(2):
        tooth("head", f"tooth{LR}{k}", (sx * (1.2 - 0.1 * k), -0.5, -13.0 + k * 0.6), 0.75, rake=0.05, splay=sx * 0.05)
    # the upper tusk (the smaller caniniform), down over the lower jaw
    tooth("head", f"toothTuskU{LR}", (sx * 1.6, -0.5, -11.75), 1.5, rake=-0.1, splay=sx * 0.08)
    # the cheek teeth (chisel-like): a short row
    for k in range(3):
        tooth("head", f"toothCheek{LR}{k}", (sx * 1.9, -0.5, -10.0 + k * 1.0), 0.5)

jaw = part("jaw", "head", (0, -0.25, -6.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -2.0, -0.25, -8.5, 4.0, 1.5, 7.5, "skin", {"top": "mouth"})
bevel(jaw, -1.75, 0.75, -8.25, 3.5, 1.75, 7.25)                              # the deep lower jaw
cube(jaw, -1.25, -0.5, -9.0, 2.5, 2.0, 1.75, "beak", {"top": "mouth"})        # the predentary: the lower beak
bevel(jaw, -3.0, -1.0, -1.5, 6.0, 3.25, 4.0)                                 # jaw joint
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    t = part(f"toothTusk{LR}", "jaw", (sx * 1.55, -0.25, -7.25), (0.18, 0, sx * 0.06), region="tooth")
    taper(t, [1.0, 0.75, 0.5], [1.25, 1.25, 1.0], "tooth", sign=-1)            # the big lower tusk, curving up and back
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -0.75, -0.5, -6.0, 1.5, 0.75, 5.75, "tongue")

# the "crests": a little ridge of scales behind each eye (they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.25, -5.25, -1.25), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -1.0 + k * 0.75, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: long, held out straight and stiff (ossified tendons)
TAIL_W = [8.0, 7.0, 6.25, 5.5, 4.75, 4.0, 3.5, 3.0, 2.5, 2.0]
TAIL_H = [9.0, 7.75, 6.5, 5.5, 4.75, 4.0, 3.5, 3.0, 2.5, 2.0]
TAIL_L = [9.0, 9.0, 9.0, 8.5, 8.5, 8.0, 8.0, 7.5, 7.0, 7.0]
TAIL_R = [-0.07, -0.02, 0.0, 0.01, 0.01, 0.0, 0.0, 0.0, 0.0, -0.01]
prev, pv = "hips", (0, -2.75, 9.0)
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
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 1.75)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long runner's legs - a muscular thigh, a long shin, three
# forward toes with short claws and a small hallux (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 5.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.25), (3.75, 10.25, 6.25), n=8, m=3)    # the big drumstick (the running muscles)
    ellipsoid(th, (0, 15.5, -1.0), (2.5, 3.0, 3.0), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.0, 0.75), (2.75, 7.5, 3.25), n=6, m=3)              # the calf
    ellipsoid(sh, (0, 11.5, 0.25), (1.6, 5.0, 1.9), n=4, m=2)               # long, thin lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.5, 7.75, 1.7), n=5, m=2)                  # the long metatarsus
    ellipsoid(mt, (0, 11.5, 0), (1.7, 1.5, 1.85), n=3, m=2)                 # ankle knob
    hal = part(f"{nm}Hallux", f"{nm}Meta", (-sx * 1.25, 9.5, 1.0), (0.9, 0, 0), region="foot")   # the little first toe
    cube(hal, -0.5, 0, -0.5, 1.0, 2.0, 1.0)
    claw_chain(f"{nm}Hallux", f"{nm}HalluxClaw_", (0, 1.8, 0), (0.4, 0, 0), [0.75, 0.5], [0.75, 0.5], 0.2)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.25, 0, -3.0, 4.5, 3.0, 5.0)
    # three forward toes: III (the middle, longest), IV (outer) and II (inner, here Toe0); short, slightly pointed claws
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 6.5)), (2, (sx * 1.5, -sx * 0.24, 5.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.875, 0.5, -tl * 0.55, 1.75, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.25, 0.75], [1.0, 0.75], 0.25, depth_scale=1.0)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.5, 0.25, -2.5), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -0.875, 0.5, -3.0, 1.75, 2.25, 3.5)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.75), (0.12, 0, 0), region="foot")
    cube(s2, -0.75, 0.25, -2.5, 1.5, 1.75, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.25), (-1.45, 0, 0), [1.0, 0.75], [1.0, 0.75], 0.25)

# ============================================================== arms: short, with five-fingered hands (the fourth and fifth
# fingers tiny) - it plucked at plants and steadied itself, it never walked on them
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 3.75, 2.5, -22.25), (0.45, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 3.75, 0), (1.6, 4.5, 1.75), n=4, m=2)                    # long, muscular arms
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 7.75, 0), (-1.35, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.0, 0), (1.3, 3.75, 1.4), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 6.75, 0), (0.6, 0, 0), field=True, region="arm")
    cube(hd, -1.5, 0, -0.875, 3.0, 2.0, 1.75)                                  # a big, broad hand
    # (x, length, splay, claw?) - fingers 0..2 the long ones with small claws, 3 the thumb (I), 4 the tiny outer pair
    fingers = [(-0.875, 3.5, 0.12, 0.9), (0.0, 3.75, 0.0, 0.9), (0.875, 3.25, -0.12, 0.9), (sx * 1.5, 2.25, sx * 0.55, 0.9),
               (sx * -1.25, 1.25, -sx * 0.35, 0.35)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j >= 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 1.5, -0.25 if not thumb else -0.5),
                  (0.2 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=j < 4)
        wd = 0.75 if sc > 0.5 else 0.5
        cube(f1, -wd / 2, 0, -wd / 2, wd, max(0.5, q(fl * 0.55)), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, max(0.5, q(fl * 0.55)) - 0.2, 0), (0.15, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.25, q(fl * 0.45)), 0.5)
        if sc > 0.5:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, max(0.25, q(fl * 0.45)) - 0.2, 0), (0.15, 0, 0),
                       [1.25, 1.0, 0.5] if j < 3 else [0.75, 0.5], [1.0, 0.75, 0.5] if j < 3 else [0.75, 0.5], 0.3)   # big curved claws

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

scute_row("neck3", frange(-6, -1, 2.5), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("neck2", frange(-6, -1, 2.5), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("neck1", frange(-7, -1, 3.0), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("body", frange(-24, -2, 3.0), [(0, 1.0)], 1.0, 0.5, -0.3, "back", lift=0.5)
scute_row("hips", frange(-5, 9, 3.0), [(0, 1.0)], 1.0, 0.5, -0.35, "back", lift=0.5)
for n in range(1, 7):
    l = TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.1)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.5), [(0, 1.0)], 1.0 * scale, 0.5 * scale, -0.4, "tail", lift=0.4)

# ============================================================== the BRISTLES (the bristled skins): long, stiff, hair-like filaments
fi = 0
def feather_row(parent, zs, xs, width, length, tilt, splay=0.0):
    """xs: list of (x, scale). Filaments stand up and lean back along the body (tilt), fanning out on the flanks (splay)."""
    global fi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            y = surface_top(p, zz, xx) + 0.75
            feather(parent, f"feather{fi}", (xx + rng.uniform(-0.15, 0.15), y, zz + rng.uniform(-0.3, 0.3)),
                    (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.08, 0.08)),
                    q(width * sc), q(length * sc * rng.uniform(0.8, 1.2)))
            fi += 1

# a mane down the back of the neck
for nk in ("neck1", "neck2", "neck3"):
    feather_row(nk, frange(-6.0, -1.0, 1.75), [(0, 0.8)], 0.75, 3.0, 0.75)
# the back: a crest of long bristles down the midline, shorter ones either side
feather_row("body", frange(-23.0, -2.0, 1.75), [(0, 1.0)], 0.75, 6.5, 0.7)
feather_row("body", frange(-21.0, -4.0, 3.0), [(-1.75, 0.7), (1.75, 0.7)], 0.75, 3.5, 0.85, 0.35)
feather_row("hips", frange(-5.0, 8.0, 1.75), [(0, 1.0)], 0.75, 7.0, 0.75)
feather_row("hips", frange(-4.0, 7.0, 3.0), [(-1.75, 0.7), (1.75, 0.7)], 0.75, 3.75, 0.85, 0.35)
# the top of the tail: the longest bristles over its base, dwindling to the tip
for n in range(1, 9):
    sc = max(0.35, 1.1 - (n - 1) * 0.1)
    feather_row(f"tail{n}", frange(0.5, TAIL_L[n - 1] - 0.5, 2.0), [(0, sc)], 0.75, 7.5, 1.0)
for sx, nm in ((1, "left"), (-1, "right")):
    # a fringe on the back of the thighs
    for k, (yy, zz) in enumerate(((1.0, 2.5), (4.0, 2.75), (7.0, 2.25))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 2.5, yy, zz), (-2.6 + 0.08 * k, 0, sx * 0.3), 1.0, 3.5 - 0.25 * k); fi += 1

EYES = [(sx * (EYE_X + 0.25), -3.0, -4.625) for sx in (-1, 1)]
print("heterodontosaurus: scutes", oi, "bristles", fi)
RECIPE = "geometry_hypsilophodon"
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


# ============================================================== skins (painted on the Hypsilophodon's recipe; feather = the bristles)
SKINS = {
    # Elliot (the red mudstones of the upper Elliot Formation): rusty tan, a dark mask through the eye, cream below; the
    # bristles banded russet and black
    "elliot": ("wessex", dict(base=(168, 112, 70), stripe=(70, 44, 28), belly=(230, 212, 176), accent=(150, 98, 60),
                              back=(122, 78, 48), back_amt=0.55, feather=((150, 92, 56), (40, 30, 24)), eye_glow=80)),
    # Karoo (a porcupine's colours): dark grey-brown, the long bristles black with pale tips
    "karoo": ("slate", dict(base=(92, 84, 76), stripe=(40, 36, 32), belly=(176, 168, 152), accent=(80, 72, 64),
                            back=(60, 56, 52), back_amt=0.6, feather=((40, 36, 34), (214, 206, 190)), eye_glow=80)),
    # Plumed (after the bristle-coated restorations of the 2020s documentaries): chestnut with a white-striped back,
    # the bristles chestnut tipped white - a striped grass mouse's pattern
    "plumed": ("dappled", dict(base=(132, 86, 52), stripe=(236, 226, 206), belly=(232, 220, 196), accent=(116, 74, 46),
                               dorsal_stripes=True, stripe_amt=0.7, back=(96, 60, 38), back_amt=0.5,
                               feather=((128, 80, 48), (232, 224, 206)), eye_glow=80)),
    # Scaly (no bristles: the old, bare-skinned museum look): olive-ochre, dark blotches
    "scaly": ("wessex", dict(base=(150, 138, 84), stripe=(72, 64, 36), belly=(224, 216, 172), accent=(132, 120, 72),
                             back=(112, 100, 58), back_amt=0.5, blotch_amt=0.8, eye_glow=80)),
}
