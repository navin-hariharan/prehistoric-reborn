"""Pterodactylus antiquus - the first pterosaur ever named (Cuvier 1809, from the Solnhofen limestone of Bavaria, Late
Jurassic ~150 Ma) - geometry on the Dimorphodon's pterosaur rig (geometry_dimorphodon.py: the same trunk, wings, legs
and part names, so its ground and flight poses carry over). A pterodactyloid, built unlike the Dimorphodon:
 - a LONG, LOW, narrow, pointed skull with straight jaws and ~90 small, conical teeth along the front half; a big eye
   at the back; in the adults a low soft-tissue CREST along the back of the skull, ending in a little cusp
 - a LONG, slender neck (pterodactyloids' long cervicals)
 - a very SHORT tail - a stub (no long vaned tail: the tail parts are tiny so the rig's chain stays)
 - a fine coat of pycnofibres; the wing finger long, the membrane to the leg
(The Dimorphodon's notes follow.)
Dimorphodon - geometry on the shared rig (same part names, identical leg pivot lengths, so every animation and the
gait calibration carry over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's
model scale).

The little Early Jurassic pterosaur of the Dorset coast (Lyme Regis), at true proportions (built on the Pteranodon's
pterosaur rig: the same trunk, shoulders and legs, so its ground and flight poses carry over):
 - the big, deep, narrow "puffin" head, its sides opened up by huge windows in the skull, a big eye at the back
 - two kinds of teeth ("two-form tooth"): a few long fangs at the front of each jaw, a row of small lancet teeth behind
 - a short strong neck, a short body with a ruff of pycnofibres
 - the long stiff tail ending in a diamond-shaped vane (part tailVane)
 - sturdy legs with big hooked toe claws and the long fifth toe
 - the wings: three big hooked climbing claws on each hand (macronyx: "large claw") and the long wing finger
   carrying the membrane back to the leg; on the ground it walks on all fours on its knuckles (knuckleWalks)
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1809)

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


# ============================================================== torso: short and deep (the flight muscles), pitched up
# (the Pteranodon's trunk, a little smaller and without the notarium: same shoulder, hip and leg pivots, so every
# ground and flight pose of the shared pterosaur rig carries over)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 0.5), (4.75, 4.75, 6.5), n=6, m=3)                    # the small pelvis
ellipsoid(hips, (0, -5.0, 1.5), (2.25, 1.5, 5.5), n=3, m=2, clip=(-99, -4))     # sacral ridge

body = part("body", "hips", (0, -1.0, -5), (-0.30, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.25, -5.0), (5.5, 6.0, 6.5), n=5, m=3)                    # waist
ellipsoid(body, (0, -2.0, -14.0), (7.25, 7.75, 8.0), n=7, m=3)                  # deep chest
ellipsoid(body, (0, 4.0, -16.0), (2.5, 3.5, 5.5), n=4, m=2, clip=(4, 99))       # the keel of the breastbone
ellipsoid(body, (0, -4.0, -20.0), (7.75, 5.5, 5.0), n=5, m=3)                   # broad shoulders: the wing muscles
rib = part("ribcage", "body", (0, 3.5, -13.5), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (5.5, 4.0, 6.5), n=5, m=3, clip=(-1, 99))
# a shaggy ruff of pycnofibres ("hair") over the shoulders and down the back of the neck
ruff = part("ruff", "body", (0, -8.5, -17.0), region="body")
for k, (zz, w_, h_) in enumerate(((-4.0, 9.0, 2.0), (0.5, 10.0, 2.25), (5.0, 8.5, 2.0), (9.5, 6.5, 1.75))):
    cube(ruff, -w_ / 2, -h_ + 0.25 * k, zz, w_, h_, 4.75)

# ============================================================== neck: LONG and slender (the pterodactyloid neck)
neck1 = part("neck1", "body", (0, -5.5, -23.0), (-0.75, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.0), (3.0, 3.25, 6.5), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -10.0), (0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5.0), (2.5, 2.75, 6.25), n=5, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.25, -3.0), field=True, region="neck")
ellipsoid(throat, (0, 0.25, -0.5), (2.0, 1.25, 3.75), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -10.0), (0.5, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.5), (2.25, 2.5, 5.75), n=5, m=3, axis="z")

# ============================================================== head: long, low and pointed, a fine-toothed fish-trap
head = part("head", "neck3", (0, -0.5, -8.5), (0.30, 0, 0), field=True, region="head")
# the profile of the upper skull, back to front: (z0, z1, half width, top y) - the bottom (the gape) is at y = 1.0
SKULL = [(4.0, -2.0, 3.5, -6.0), (-2.0, -8.0, 3.5, -6.25), (-8.0, -14.0, 3.0, -5.25), (-14.0, -20.0, 2.5, -4.25),
         (-20.0, -26.0, 2.0, -3.5), (-26.0, -32.0, 1.5, -2.75), (-32.0, -37.0, 1.25, -2.0), (-37.0, -40.0, 0.75, -1.25)]
for i, (z0, z1, hw, top) in enumerate(SKULL):
    if i < 3:
        bevel(head, -hw, top, z1, 2 * hw, 1.0 - top, z0 - z1 + 0.25, faces_full={"bottom": "mouth"})
    else:
        cube(head, -hw, top, z1, 2 * hw, 1.0 - top, z0 - z1 + 0.25, "skin", {"bottom": "mouth"})
cube(head, -0.5, -5.0, -24.0, 1.0, 0.75, 14.0)                                    # the straight ridge down the snout
bevel(head, -4.0, -4.5, -4.0, 8.0, 5.25, 7.0)                                     # the jaw muscles behind the eye
EYE_X = 3.6
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.0, 1.75), -6.5, -9.0, 1.75, 1.25, 5.5)                       # brow over the eye
    cube(head, xo(-3.85, 0.5), -5.25, -8.0, 0.5, 2.75, 3.0, "eye")                # eye: big, round
    cube(head, xo(-3.6, 0.5), -2.25, -8.5, 0.5, 1.5, 4.5)                         # the cheek bar under it
    # the long naso-antorbital opening: a hollow in the side of the snout (darker skin over it)
    cube(head, xo(-2.85, 0.5), -3.75, -22.0, 0.5, 3.0, 10.5, "lid")
    n = part(f"nostril{LR}", "head", (sx * 1.0, -3.0, -24.5), field=True, region="head")
    cube(n, -0.25, -0.5, -1.0, 0.5, 0.75, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 3.65, -6.25, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 3.0, 3.0, "lid")
# the soft-tissue crest along the back of the skull, ending in a backward cusp (part occiput, painted by the crest
# recipe from its root to its top); the rig's head crests are empty here
crest = part("occiput", "head", (0, -6.0, -6.0), region="head")
for k, (zz, hh) in enumerate(((-6.0, 0.75), (-4.0, 1.75), (-2.0, 2.75), (0.0, 3.5), (2.0, 3.5), (4.0, 2.75))):
    cube(crest, -0.375, -hh, zz, 0.75, hh + 0.5, 2.25, "crest")
cube(crest, -0.375, -4.25, 6.0, 0.75, 3.5, 1.75, "crest")                         # the backward cusp
part("crestL", "head", (1.0, -6.5, -6.0), field=True, region="spike")
part("crestR", "head", (-1.0, -6.5, -6.0), field=True, region="spike")

jaw = part("jaw", "head", (0, 1.5, 1.5), (0.04, 0, 0), field=True, region="head")
JAW = [(0.0, -8.0, 3.25, 2.75), (-8.0, -16.0, 2.75, 2.25), (-16.0, -24.0, 2.0, 2.0), (-24.0, -32.0, 1.5, 1.75),
       (-32.0, -38.0, 1.25, 1.5), (-38.0, -41.0, 0.75, 1.25)]
for i, (z0, z1, hw, h_) in enumerate(JAW):
    if i < 2:
        bevel(jaw, -hw, 0.0, z1, 2 * hw, h_, z0 - z1 + 0.25, faces_full={"top": "mouth"})
    else:
        cube(jaw, -hw, 0.0, z1, 2 * hw, h_, z0 - z1 + 0.25, "skin", {"top": "mouth"})
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -0.75, -0.5, -24.0, 1.5, 0.75, 24.5, "tongue")

# teeth: many small, slender, conical teeth along the front half of both jaws (a fish-trap)
ti = 0
for sx in (-1, 1):
    for k in range(10):
        zz = -39.0 + k * 1.75
        hw = 0.75 + 0.07 * k
        tooth("head", f"toothU{ti}", (sx * hw, 0.75, zz), (1.25 if k < 6 else 1.0) * rng.uniform(0.9, 1.1), rake=0.05, splay=sx * 0.12); ti += 1
    for k in range(9):
        zz = -39.75 + k * 1.75
        tooth("jaw", f"toothL{ti}", (sx * (0.6 + 0.07 * k), 0.5, zz), (1.0 if k < 5 else 0.75) * rng.uniform(0.9, 1.1), up=True, rake=-0.05, splay=-sx * 0.1); ti += 1

# ============================================================== tail: a short stub (the rig's ten tail parts kept, tiny)
TAIL_L = [2.0, 1.25, 1.0, 0.75, 0.5, 0.5, 0.25, 0.25, 0.25, 0.25]
TAIL_R = [1.5, 1.0, 0.75, 0.5, 0.25, 0.25, 0.25, 0.25, 0.25, 0.25]
prev, pv = "hips", (0, -2.5, 6.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (0.25 if i == 0 else 0.0, 0, 0), field=True, region="tail")
    r_ = TAIL_R[i]
    if i == 0:
        ellipsoid(t, (0, 0, 1.25), (2.25, 2.0, 2.5), n=3, m=2, axis="z")
    elif i < 3:
        cube(t, -r_, -r_, -0.25, 2 * r_, 2 * r_, TAIL_L[i] + 0.25)
    prev, pv = nm, (0, 0, TAIL_L[i])
part("tailVane", "tail10", (0, 0, 0.5), region="tail")       # (no vane: the shared painter's name only)

# ============================================================== legs: the Pteranodon's (same pivot lengths), sturdier;
# five toes - the fifth a long splint turned back and out (it carried the membrane between the legs)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.25), (3.75, 9.5, 4.25), n=6, m=3)
    ellipsoid(th, (0, 16, -1.0), (2.5, 2.5, 2.75), n=3, m=2)                    # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 7.0, 0.25), (2.5, 9.0, 2.75), n=5, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    cube(mt, -1.5, -0.5, -1.5, 3.0, 13.0, 3.0)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.75, 0, -3.0, 5.5, 2.5, 5.0)
    for j, (tx, yaw, tl) in enumerate(((-sx * 1.75, sx * 0.18, 5.5), (-sx * 0.6, 0.0, 6.25), (sx * 0.6, 0.0, 6.0), (sx * 1.75, -sx * 0.18, 5.25))):
        nmj = f"{nm}Toe{j}a"
        t1 = part(nmj, f"{nm}Foot", (tx, 1.0, -2.5), (0, yaw, 0), region="foot", field=(j == 1))
        cube(t1, -0.5, 0.25, -tl, 1.0, 1.25, tl + 0.25)
        claw_chain(nmj, f"{nm}ToeClaw{j}_", (0, 0.75, -tl + 0.25), (-1.4, 0, 0), [1.75, 1.25], [1.0, 0.5], 0.4)
    t5 = part(f"{nm}Toe4a", f"{nm}Foot", (sx * 2.5, 1.25, 1.0), (0.0, sx * 2.3, 0.0), region="foot")
    cube(t5, -0.375, 0.0, -5.0, 0.75, 0.75, 5.25)

# ============================================================== arms = wings: three big hooked fingers (macronyx: "large
# claw") on a short hand, and the long wing finger carrying the membrane back to the leg. Laid out on the shared wing
# rig exactly as the Pteranodon's (each bone with its strip of membrane trailing back, +z); on the ground the arm
# reaches down to the knuckles and the wing finger folds back up along it.
L_UA, L_FA, L_HD, L_F1, L_F2 = 14.0, 24.25, 19.0, 50.0, 44.0
S_TIP = L_UA + L_FA + L_HD + L_F1 + L_F2
ROOT_CHORD = 26.0

def chord(s):
    """Membrane chord at span s from the shoulder: broad at the body (to the leg), a narrow pointed tip."""
    return ROOT_CHORD * max(0.0, 1.0 - s / S_TIP) ** 0.6

def membrane(parent, name, s0, y0, y1, xoff, dz=1.5):
    p = part(name, parent, (0, 0, 0), region="wing", group="wingS")
    z = 0.5
    while True:
        zc = z + dz * 0.5
        if zc >= chord(s0 + max(y0, -s0)):
            break
        s_at = S_TIP * (1.0 - (zc / ROOT_CHORD) ** (1.0 / 0.6))
        ya, yb = max(y0, -s0), min(y1, s_at - s0)
        if yb - ya < 0.5:
            break
        cube(p, xoff, ya, z, 0.25, yb - ya, dz, "membrane")
        z += dz
    return p

for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.75, -2.5, -20.5), (0.55, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 6.5, 0), (3.25, 8.0, 3.5), n=5, m=2)                      # the humerus, the big flight muscle
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, L_UA, 0), (-0.75, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 12.0, 0), (2.25, 13.25, 2.5), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, L_FA, 0), (0.35, 0, 0), field=True, region="arm")
    bevel(hd, -1.75, -0.75, -1.75, 3.5, 4.0, 3.5)                               # wrist
    cube(hd, -1.0, 2.5, -1.0, 2.0, L_HD - 3.5, 2.0)                             # the metacarpus
    bevel(hd, -1.75, L_HD - 2.5, -1.75, 3.5, 4.0, 3.5)                          # the knuckle it walks on
    # three big hooked climbing claws at the end of the hand, and the little pteroid bone at the wrist
    claws = [(L_HD - 1.25, 3.0, -0.15), (L_HD - 0.5, 3.25, 0.0), (L_HD + 0.25, 3.0, 0.15), (1.5, 1.5, 0.0)]
    for j, (fy, fl, fz) in enumerate(claws):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (sx * (0.75 if not thumb else -0.75), fy, -1.25),
                  (-1.15 if not thumb else -0.6, 0, -sx * (0.45 + fz) if not thumb else sx * 0.4), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        sc = 0.6 if thumb else 1.15
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.35, 0, 0),
                   [q(1.75 * sc), q(1.5 * sc), q(1.0 * sc)], [1.0, 0.75, 0.25], 0.55)
    # the wing finger: two long bones tapering to a point
    w1 = part(f"{nm}WingFinger1", f"{nm}Hand", (sx * 0.75, L_HD + 0.5, 0.5), (0.40, 0, 0), field=True, region="arm", group="wingP")
    bevel(w1, -1.75, -1.5, -1.75, 3.5, 4.0, 3.5)                                # the big knuckle
    cube(w1, -1.25, 2.0, -1.25, 2.5, 22.0, 2.5)
    cube(w1, -1.0, 23.5, -1.0, 2.0, L_F1 - 23.0, 2.0)
    w2 = part(f"{nm}WingFinger2", f"{nm}WingFinger1", (0, L_F1, 0), (0.12, 0, 0), field=True, region="arm")
    cube(w2, -0.75, -0.5, -0.75, 1.5, 20.0, 1.5)
    cube(w2, -0.5, 19.25, -0.5, 1.0, 14.0, 1.0)
    cube(w2, -0.25, 33.0, -0.25, 0.5, L_F2 - 33.0, 0.5)
    membrane(f"{nm}UpperArm", f"{nm}Membrane0", 0.0, 0.0, L_UA + 6.0, -0.25)
    membrane(f"{nm}Forearm", f"{nm}Membrane1", L_UA, -5.0, L_FA + 4.0, 0.0)
    membrane(f"{nm}Hand", f"{nm}Membrane2", L_UA + L_FA, -3.0, L_HD + 3.0, -0.25)
    membrane(f"{nm}WingFinger1", f"{nm}Membrane3", L_UA + L_FA + L_HD, -3.0, L_F1 + 3.0, 0.0)
    membrane(f"{nm}WingFinger2", f"{nm}Membrane4", L_UA + L_FA + L_HD + L_F1, -3.0, L_F2, -0.25)

EYES = [(sx * EYE_X, -3.875, -6.5) for sx in (-1, 1)]
print("parts", len(PARTS), "cubes", sum(len(p["cubes"]) for p in PARTS))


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


RECIPE = "geometry_zhenyuanopterus"     # painted with the Zhenyuanopterus' recipe (the Dimorphodon's membranes, fuzz and face + the crest,
#                                        the rostrum and the needle teeth), in its own schemes

# ============================================================== skins (the Dimorphodon's recipe keys: membrane = the wing
# (base, mid, trailing edge), face = (face, eye ring, snout stripe), fuzz = the pycnofibres, beak = the jaw tips,
# vane = the crest's colours (root, rim))
SKINS = {
    # Solnhofen (natural): the lagoon's grey-brown, a paler belly, buff wings darker at the trailing edge
    "solnhofen": dict(base=(126, 112, 96), stripe=(70, 60, 50), belly=(206, 196, 178), accent=(110, 96, 82),
                      spike_l=(180, 168, 150), spike_d=(70, 60, 50), claw0=(26, 22, 20), claw1=(100, 92, 84),
                      ring=(70, 58, 48), iris=((220, 170, 70), (150, 96, 30)), stripe_amt=0.4, blotch_amt=0.4,
                      dorsal_stripes=True, eye_glow=90, back=(96, 84, 70), back_amt=0.5,
                      membrane=((150, 128, 104), (172, 150, 124), (84, 68, 54)), beak=((176, 160, 136), (96, 84, 70)),
                      face=((170, 150, 126), (100, 80, 62), (110, 94, 78)), fuzz=(110, 96, 80), vane=((178, 120, 84), (110, 70, 50)), crest=((150, 104, 74), (196, 140, 96), (80, 56, 40)), rostrum=((112, 98, 82), (70, 60, 50))),
    # Crested (the breeding display): sooty brown with a bright scarlet crest and face, wings dark-edged
    "crested": dict(base=(84, 70, 62), stripe=(44, 36, 32), belly=(196, 184, 168), accent=(72, 60, 54),
                    spike_l=(170, 156, 140), spike_d=(44, 36, 32), claw0=(22, 20, 18), claw1=(96, 88, 80),
                    ring=(190, 54, 40), iris=((246, 200, 60), (190, 120, 20)), stripe_amt=0.35, blotch_amt=0.3,
                    dorsal_stripes=True, eye_glow=90, back=(60, 50, 44), back_amt=0.6,
                    membrane=((104, 84, 72), (126, 100, 84), (40, 32, 28)), beak=((200, 170, 120), (90, 70, 50)),
                    face=((214, 72, 48), (190, 50, 36), (220, 110, 60)), fuzz=(70, 58, 50), vane=((222, 60, 40), (150, 30, 24)), crest=((180, 40, 30), (240, 80, 50), (90, 20, 16)), rostrum=((76, 62, 54), (196, 160, 110))),
    # Gull (natural): white below and on the head, pale grey back and wings, black wingtips, a yellow bill
    "gull": dict(base=(196, 198, 202), stripe=(130, 134, 140), belly=(240, 240, 240), accent=(180, 182, 188),
                 spike_l=(230, 230, 230), spike_d=(120, 124, 130), claw0=(30, 30, 32), claw1=(110, 110, 112),
                 ring=(200, 120, 60), iris=((240, 220, 140), (180, 150, 70)), stripe_amt=0.15, blotch_amt=0.2,
                 eye_glow=90, back=(160, 166, 176), back_amt=0.6,
                 membrane=((196, 200, 206), (220, 222, 226), (40, 40, 44)), beak=((236, 196, 60), (200, 70, 40)),
                 face=((236, 236, 234), (220, 150, 70), (210, 210, 208)), fuzz=(214, 216, 220), vane=((236, 196, 70), (200, 140, 40)), crest=((220, 220, 222), (246, 246, 246), (150, 154, 160)), rostrum=((232, 196, 70), (210, 80, 40))),
    # Tern (natural): pale grey with a black cap from the eye back over the crest, a coral bill
    "tern": dict(base=(176, 178, 182), stripe=(110, 112, 118), belly=(236, 236, 234), accent=(160, 162, 168),
                 spike_l=(220, 220, 220), spike_d=(30, 30, 34), claw0=(24, 24, 26), claw1=(110, 108, 106),
                 ring=(26, 26, 28), iris=((60, 50, 40), (30, 24, 20)), stripe_amt=0.15, blotch_amt=0.2,
                 eye_glow=70, back=(150, 152, 160), back_amt=0.55, mask=(28, 28, 30),
                 membrane=((180, 182, 190), (204, 206, 212), (70, 72, 80)), beak=((226, 90, 60), (180, 50, 40)),
                 face=((40, 40, 44), (26, 26, 28), (60, 60, 64)), fuzz=(170, 172, 178), vane=((30, 30, 34), (20, 20, 22)), crest=((30, 30, 34), (40, 40, 44), (14, 14, 16)), rostrum=((214, 84, 56), (60, 30, 26)), cap=(26, 26, 28)),
    # Flapling (the Solnhofen juveniles - hatchlings flew within days): mottled tawny with dark spots, a fluffy coat
    "flapling": dict(base=(160, 128, 90), stripe=(84, 60, 40), belly=(220, 204, 170), accent=(132, 100, 68),
                     spike_l=(196, 170, 130), spike_d=(80, 56, 36), claw0=(28, 22, 18), claw1=(110, 90, 70),
                     ring=(80, 56, 38), iris=((210, 150, 60), (140, 80, 24)), stripe_amt=0.5, blotch_amt=0.7,
                     dorsal_stripes=True, eye_glow=90, back=(120, 90, 60), back_amt=0.5, spots=True,
                     membrane=((150, 112, 80), (176, 138, 100), (90, 62, 42)), beak=((190, 170, 130), (110, 90, 66)),
                     face=((190, 160, 120), (130, 96, 62), (120, 96, 70)), fuzz=(150, 118, 82), vane=((160, 120, 80), (96, 66, 44)), crest=((150, 116, 80), (170, 134, 94), (96, 70, 46)), rostrum=((150, 120, 86), (110, 88, 64))),
}
