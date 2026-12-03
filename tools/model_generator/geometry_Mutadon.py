"""Mutadon - an original flying raptor for this mod - geometry on the shared rig (same part names, identical leg
pivot lengths, so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

A lean raptor with membrane wings (built to the creator's own Blender render):
 - a long, dark raptor head full of teeth, a row of short dark spines on the back of the skull (crestL / crestR:
   they lift when it is roused)
 - long arms that carry leathery wings: three hooked claws at the wrist and one enormously long wing finger
   (leftWingFinger1/2), with the membrane (group "wingS") stretched from the finger tip back to the flank and hips.
   The wing finger (group "wingP") folds back along the forearm on the ground and the membranes gather up against
   the bones; in the air the finger swings out and the membranes stretch taut
 - raptor legs with the raised sickle claw (it strikes with them from the air), a long whip-thin tail
The skin is a voxel "digital camo" of white, greys and blue-black; the head blue-black; the membranes rust-orange
mottled with dark brown."""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1796045207)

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


# ============================================================== torso: lean, a deep chest (the flight muscles)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (7.75, 8.25, 10.5), n=8, m=3)
ellipsoid(hips, (0, -7.25, 2.5), (4.5, 3.0, 9.5), n=4, m=2, clip=(-99, -5))

body = part("body", "hips", (0, -1.5, -8), (-0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.5, -5), (6.75, 7.25, 7.5), n=6, m=3)                  # slim waist
ellipsoid(body, (0, -1.75, -18), (9.25, 10.25, 11.75), n=8, m=3)            # deep chest
ellipsoid(body, (0, 4.5, -20), (4.0, 4.5, 8.5), n=4, m=2, clip=(5, 99))        # the keel
ellipsoid(body, (0, -8.25, -16), (4.75, 3.0, 13.0), n=4, m=2, clip=(-99, -6))
ellipsoid(body, (0, -4.5, -28.5), (9.0, 7.75, 6.5), n=6, m=3)              # broad shoulders (the wing muscles)
rib = part("ribcage", "body", (0, 5, -18), field=True, region="body")
ellipsoid(rib, (0, 1.0, -0.5), (7.0, 5.75, 9.75), n=5, m=3, clip=(-1, 99))

# ============================================================== neck: slender, S-curved
neck1 = part("neck1", "body", (0, -4.5, -33.0), (-0.55, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (5.25, 5.75, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (4.5, 5.0, 6.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 3.75, -3.5), field=True, region="neck")
ellipsoid(throat, (0, 0.25, -0.5), (3.5, 2.0, 4.75), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.0), (4.0, 4.5, 5.5), n=6, m=3, axis="z")

# ============================================================== head: long, low raptor head, the jaws full of teeth
head = part("head", "neck3", (0, -0.5, -6.5), (0.40, 0, 0), field=True, region="head")
bevel(head, -4.5, -6.75, -11.0, 9.0, 9.25, 11.0)                             # cranium
bevel(head, -4.75, -2.5, -9.5, 9.5, 5.0, 8.0)                                # jaw muscles
bevel(head, -3.0, -5.5, -19.25, 6.0, 6.25, 9.5, faces_full={"bottom": "mouth"})     # snout
bevel(head, -2.5, -4.75, -25.0, 5.0, 5.5, 6.25, faces_full={"bottom": "mouth"})     # snout tip
cube(head, -1.5, -6.0, -23.0, 3.0, 1.0, 14.5)                                # nasal ridge
for k, zz in enumerate((-21.5, -18.5, -15.5)):                               # knobbly bumps along the nose
    cube(head, -0.75, -6.75, zz, 1.5, 1.0, 1.75 - 0.25 * k, "spike")
EYE_X = 4.6
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    bevel(head, xo(-5.25, 3.0), -8.0, -13.0, 3.0, 2.25, 7.75)                # heavy brow
    cube(head, xo(-5.0, 1.75), -9.0, -11.5, 1.75, 1.25, 2.0, "spike")        # brow horns: short dark knobs
    cube(head, xo(-4.75, 1.5), -9.25, -8.75, 1.5, 1.5, 1.75, "spike")
    cube(head, xo(-5.5, 1.0), -6.0, -7.25, 1.0, 2.75, 1.75)                  # postorbital bar
    cube(head, xo(-3.75, 0.75), -3.5, -23.0, 0.75, 2.0, 14.0)                # upper lip line
    cube(head, xo(-5.0, 0.75), -1.25, -8.5, 0.75, 3.0, 5.5)                  # cheek
    cube(head, xo(-4.85, 0.5), -6.0, -11.0, 0.5, 2.5, 2.75, "eye")           # eye (small and fierce)
    n = part(f"nostril{LR}", "head", (sx * 2.0, -5.0, -24.0), field=True, region="head")
    cube(n, -0.375, -0.5, -0.875, 0.75, 1.0, 1.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 4.7, -8.5, -9.6), field=True, region="head")
    cube(lid, -0.5, 0, -1.6, 1.0, 3.0, 3.25, "lid")

jaw = part("jaw", "head", (0, 2.0, -8.5), (0.08, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.25, -16.25, 6.5, 3.0, 17.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 2.25, -16.0, 6.0, 2.75, 15.5)
bevel(jaw, -4.5, -0.75, -2.0, 9.0, 5.25, 6.0)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -1.5, -0.5, -12.0, 3.0, 1.0, 12.5, "tongue")

ti = 0
for sx in (-1, 1):
    for k in range(11):                                                       # upper teeth, front to back
        zz = -24.5 + k * 1.35
        xx = sx * (2.1 + 0.65 * min(1.0, k / 4.0))
        ln = [1.75, 2.25, 2.5, 2.5, 2.25, 2.25, 2.0, 2.0, 1.75, 1.5, 1.25][k] * rng.uniform(0.9, 1.1)
        tooth("head", f"toothU{ti}", (xx, 1.0, zz), ln, rake=0.14, splay=sx * 0.08); ti += 1
    for k in range(10):                                                       # lower teeth
        zz = -15.75 + k * 1.3
        xx = sx * (2.2 + 0.4 * min(1.0, k / 4.0))
        ln = [1.75, 2.0, 2.0, 1.75, 1.75, 1.75, 1.5, 1.5, 1.25, 1.25][k] * rng.uniform(0.9, 1.1)
        tooth("jaw", f"toothL{ti}", (xx, 0.6, zz), ln, up=True, rake=-0.12, splay=-sx * 0.06); ti += 1

# the crest: rows of short dark spines on the back of the skull, swept back (they lift when it is roused)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 1.75, -6.5, -4.5), field=True, region="spike")
    for k in range(5):
        quill(nm, f"{nm}Spine{k}", (sx * (0.5 + 0.35 * k), 0.25 * k, -k * 1.5 + 2.0),
              (-0.75 + k * 0.05, 0, sx * (0.25 + 0.1 * k)), [1.5, 1.5, 1.25, 1.25, 1.0][k],
              [3.0, 4.0, 4.25, 3.75, 3.0][k] * rng.uniform(0.9, 1.1), levels=3)
# a short ridge of dark spines down the back of the neck
nsi = 0
for parent, zs in (("neck3", (-6.0, -3.0)), ("neck2", (-7.0, -4.0, -1.0)), ("neck1", (-7.5, -4.0))):
    pp = BYNAME[parent]
    for zz in zs:
        y = surface_top(pp, zz, 0.0) + 0.5
        quill(parent, f"neckSpine{nsi}", (0, y, zz), (-0.55, 0, 0), 1.25, 2.5 * rng.uniform(0.85, 1.1), levels=3, group="neck")
        nsi += 1

# ============================================================== tail: long and whip-thin, a dark tip
TAIL_W = [11.5, 9.75, 8.25, 6.75, 5.5, 4.5, 3.5, 2.75, 2.25, 1.75]
TAIL_H = [11.0, 9.5, 8.0, 6.5, 5.25, 4.25, 3.5, 2.75, 2.25, 1.75]
TAIL_L = [11, 12, 12, 12, 11.5, 11.5, 11, 10.5, 10, 10]
TAIL_R = [-0.16, -0.05, 0.0, 0.02, 0.02, 0.02, 0.0, -0.03, -0.06, -0.1]       # the end curls up a little
prev, pv = "hips", (0, -3, 9.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 4:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    elif i < 9:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    else:
        cube(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] * 0.6)
        cube(t, -w_ * 0.35, -h_ * 0.35, TAIL_L[i] * 0.6 - 1.25, w_ * 0.7, h_ * 0.7, TAIL_L[i] * 0.5 + 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: raptor legs (same pivot lengths as the others)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 8.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 5.5, -0.5), (6.5, 12.25, 8.5), n=8, m=3)        # heavy drumstick
    ellipsoid(th, (0, 16, -1.25), (4.25, 3.75, 4.75), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (3.75, 9.5, 4.25), n=6, m=3)               # sturdy shin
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




# ============================================================== arms = wings: three hooked claws at the wrist and one
# enormously long wing finger carrying a leathery membrane, stretched from the finger tip back to the flank and hips.
# The wing is laid out spread: the upper arm, forearm, hand and the two wing-finger bones run out in a line (with the
# flight pose's arm rotations), each bone carrying its own strip of membrane trailing back (+z) in the wing's plane.
# The membrane strips (group "wingS") gather up against their bones when the wing folds; the wing finger (group
# "wingP") folds back along the forearm.
L_UA, L_FA, L_HD, L_F1, L_F2 = 15.0, 17.0, 4.0, 44.0, 42.0
S_TIP = L_UA + L_FA + L_HD + L_F1 + L_F2          # shoulder -> wing tip, model units
ROOT_CHORD = 40.0                                  # at the body: from the shoulder back to the hips

def chord(s):
    """Membrane chord (from the leading-edge bones back to the trailing edge) at span s from the shoulder: broad at
    the body, a concave trailing edge sweeping out to a pointed tip."""
    return ROOT_CHORD * max(0.0, 1.0 - s / S_TIP) ** 0.7

def membrane(parent, name, s0, y0, y1, xoff, dz=1.5):
    """One bone's strip of membrane, in the bone's own frame: bands parallel to the bone (y), stacked back in z, each
    as long as the chord allows - a voxel staircase along the trailing edge. y0/y1 run a little past the bone ends
    so the strips overlap at the joints (no light through the wing when it bends); neighbours sit at different x."""
    p = part(name, parent, (0, 0, 0), region="wing", group="wingS")
    z = 0.5
    while True:
        zc = z + dz * 0.5
        if zc >= chord(s0 + max(y0, -s0)):
            break
        s_at = S_TIP * (1.0 - (zc / ROOT_CHORD) ** (1.0 / 0.7))     # span where the chord falls to zc
        ya, yb = max(y0, -s0), min(y1, s_at - s0)
        if yb - ya < 0.5:
            break
        cube(p, xoff, ya, z, 0.25, yb - ya, dz, "membrane")
        z += dz
    return p

for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 8.0, -1.0, -28.0), (0.15, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 6.75, 0), (3.75, 8.5, 4.0), n=5, m=2)                   # the big wing muscle
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, L_UA, 0), (-1.25, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 8.5, 0), (3.0, 9.5, 3.25), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, L_FA, 0), (0.55, 0, 0), field=True, region="arm")
    bevel(hd, -1.75, -0.5, -1.75, 3.5, 5.0, 3.5)                              # wrist
    # three hooked claws at the wrist (pointing forward and up off the leading edge), and a small inner one
    claws = [(0.75, 3.0, -0.15), (1.75, 3.25, 0.0), (2.75, 2.75, 0.15), (0.25, 1.75, 0.0)]     # (y on the wrist, length, splay)
    for j, (fy, fl, fz) in enumerate(claws):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (sx * (0.5 if not thumb else -0.75), fy, -1.25),
                  (-1.15 if not thumb else -0.6, 0, -sx * (0.45 + fz) if not thumb else sx * 0.4), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        sc = 0.7 if thumb else 1.0
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.35, 0, 0),
                   [q(2.0 * sc), q(1.75 * sc), q(1.25 * sc)], [1.0, 0.75, 0.375], 0.5)
    # the wing finger: two long bones, the outer one swept a little further back
    w1 = part(f"{nm}WingFinger1", f"{nm}Hand", (sx * 0.75, 4.0, 0.5), (0.10, 0, 0), field=True, region="arm", group="wingP")
    bevel(w1, -1.75, -1.25, -1.75, 3.5, 3.75, 3.5)                            # the big knuckle
    cube(w1, -1.5, 1.5, -1.5, 3.0, 19.0, 3.0)
    cube(w1, -1.25, 20.25, -1.25, 2.5, L_F1 - 19.5, 2.5)
    w2 = part(f"{nm}WingFinger2", f"{nm}WingFinger1", (0, L_F1, 0), (0.14, 0, 0), field=True, region="arm")
    cube(w2, -1.0, -0.5, -1.0, 2.0, 19.5, 2.0)
    cube(w2, -0.625, 18.75, -0.625, 1.25, 18.0, 1.25)
    cube(w2, -0.375, 36.5, -0.375, 0.75, L_F2 - 36.5, 0.75)
    # the membrane, one strip per bone (alternating x so overlapping strips never share a plane)
    membrane(f"{nm}UpperArm", f"{nm}Membrane0", 0.0, 0.0, L_UA + 7.0, -0.25)
    membrane(f"{nm}Forearm", f"{nm}Membrane1", L_UA, -5.0, L_FA + 4.0, 0.0)
    membrane(f"{nm}Hand", f"{nm}Membrane2", L_UA + L_FA, -3.0, L_HD + 3.0, -0.25)
    membrane(f"{nm}WingFinger1", f"{nm}Membrane3", L_UA + L_FA + L_HD, -3.0, L_F1 + 3.0, 0.0)
    membrane(f"{nm}WingFinger2", f"{nm}Membrane4", L_UA + L_FA + L_HD + L_F1, -3.0, L_F2, -0.25)

EYES = [(sx * EYE_X, -4.75, -9.6) for sx in (-1, 1)]
print("teeth", ti, "neck spines", nsi, "parts", len(PARTS))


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
