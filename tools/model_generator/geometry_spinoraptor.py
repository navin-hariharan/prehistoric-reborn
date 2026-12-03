"""Spinoraptor - geometry on the shared rig (the Velociraptor's frame: same part names and leg pivot lengths as the
Velociraptor and the Indoraptor, so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

Dr. Henry Wu's hybrid of Jurassic World Evolution (Secrets of Dr. Wu, 2018; Evolution 2's Secret Species Pack, 2024):
"a Velociraptor with a Spinosaurus head and neck and a greatly reduced sail", Spinosaurus size and power with the
Velociraptor's speed and intelligence (~6.5 m long, 2.8 m tall, 800 kg, 20 cm claws; its name means "spined thief").
 - the raptor frame, built heavier: a deep chest, thick thighs, raptor legs with the big sickle claw held up
 - the SPINOSAURUS head: a long, low crocodile snout with a rosette of big conical teeth at the tip and a notch behind
   it, nostrils set far back, a small bony crest before the eyes, straight conical fish-catching teeth
 - a thicker spinosaur neck with a row of low scutes
 - a reduced SAIL of neural spines along the back - low over the shoulders, tallest over the middle of the back,
   falling away onto the root of the tail - in two parts of its own (sailFront on the body, sailRear on the hips) so
   it can be raised in the display (materials "sail" / "sailrib", painted by build.py's spinosaurus_sail with this
   file's profile: sail_height, sail_root, SAIL_Z0, SPINE_STEP)
 - long raptor arms with three clawed fingers and the spinosaurid's big hooked thumb claw
 - a long, deep, paddle-like tail with a low fin of spines along the top and a keel below (it swims)
 - the raptor's lateral band from the eye along the neck and flank onto the tail (STRIPE: the bioluminescent Lux skin
   glows along it)"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(2018061200)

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


# ============================================================== torso: the raptor's, built heavier (800 kg)
BODY_RX = -0.10
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (7.5, 8.25, 10.25), n=8, m=3)             # pelvis & haunches
ellipsoid(hips, (0, -7.5, 2.5), (5.0, 3.5, 9.75), n=4, m=2, clip=(-99, -5))   # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (BODY_RX, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.75, -5), (7.0, 7.5, 7.5), n=6, m=3)                # the waist
ellipsoid(body, (0, -2.0, -18.5), (8.5, 9.75, 12.0), n=8, m=3)            # deep chest
ellipsoid(body, (0, -8.5, -16), (4.75, 3.25, 14.5), n=4, m=2, clip=(-99, -6))  # dorsal muscle line (the sail's root)
ellipsoid(body, (0, -4.0, -30.0), (7.5, 7.5, 6.5), n=6, m=3)              # shoulders / neck base
rib = part("ribcage", "body", (0, 5.5, -18), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (7.5, 5.5, 10.0), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: a spinosaur neck - thicker, a gentle S
neck1 = part("neck1", "body", (0, -4.25, -34.5), (-0.46, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (5.25, 5.75, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.75), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (4.75, 5.25, 6.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 4.75, -3.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (3.75, 2.0, 5.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.75), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (4.25, 4.75, 5.75), n=6, m=3, axis="z")

# ============================================================== head: the Spinosaurus' long, low crocodile skull
head = part("head", "neck3", (0, -0.5, -7.5), (0.44, 0, 0), field=True, region="head")
bevel(head, -4.75, -7.25, -12.0, 9.5, 10, 12.25)                           # cranium
bevel(head, -5.25, -3.0, -10.0, 10.5, 5.75, 9.0)                           # jaw muscles / quadrate
bevel(head, -3.75, -6.25, -18.0, 7.5, 7.5, 7.0)                            # the snout rising to the brow
bevel(head, -3.0, -4.5, -32.0, 6.0, 5.5, 15.0, faces_full={"bottom": "mouth"})     # long, low, narrow snout
bevel(head, -3.75, -5.0, -38.0, 7.5, 6.0, 7.0, faces_full={"bottom": "mouth"})     # the rosette (the wide tip)
cube(head, -1.5, -5.25, -36.5, 3.0, 0.75, 18.5)                            # nasal ridge
for k, hk in enumerate((0.75, 1.25, 1.75, 1.5, 1.0)):                     # the little bony crest before the eyes
    cube(head, -0.75, -6.25 - hk, -19.0 + k * 1.5, 1.5, hk + 0.75, 1.5)
EYE_X = 4.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.5, 2.0), -7.75, -14.0, 2.0, 1.25, 7.0)                # brow ridge over the eye
    cube(head, xo(-5.5, 1.0), -6.25, -8.0, 1.0, 2.25, 1.75)                # postorbital bar
    cube(head, xo(-3.5, 0.75), -2.0, -31.0, 0.75, 1.5, 14.0)               # upper lip line
    cube(head, xo(-4.25, 0.75), -2.5, -37.0, 0.75, 1.75, 6.0)              # rosette lip
    cube(head, xo(-5.75, 0.75), -1.25, -9.0, 0.75, 3.25, 6.0)              # cheek
    cube(head, xo(-4.9, 0.5), -6.75, -12.25, 0.5, 2.5, 3.0, "eye")         # eye (high on the side)
    cube(head, xo(-5.25, 1.0), -4.25, -12.5, 1.0, 0.75, 3.5)               # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 1.5, -4.75, -23.5), field=True, region="head")
    cube(n, -0.375, -0.5, -1.0, 0.75, 1.0, 2.0, "nostril")                 # nostrils set far back on the snout
    lid = part(f"eyelid{LR}", "head", (sx * 4.78, -9.0, -10.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.5, 3.75, "lid")
    # no movable crest: empty parts keep the shared rig (the crest animation moves nothing)
    part(f"crest{LR}", "head", (sx * 1.25, -7.0, -12.0), field=True, region="spike")

jaw = part("jaw", "head", (0, 2.0, -10.0), (0.08, 0, 0), field=True, region="head")
cube(jaw, -3.0, 0.25, -25.5, 6.0, 3.0, 25.5, "skin", {"top": "mouth"})
cube(jaw, -3.5, 0.25, -27.5, 7.0, 3.25, 3.5, "skin", {"top": "mouth"})     # the rosette of the lower jaw
bevel(jaw, -2.5, 2.0, -25.0, 5.0, 2.75, 24.0)                              # deep, narrow dentary
bevel(jaw, -4.75, -0.75, -2.0, 9.5, 5.25, 6.0)                             # jaw joint
for sx in (-1, 1):
    cube(jaw, -3.5 if sx < 0 else 2.75, 0.75, -26.0, 0.75, 2.25, 23.5)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -1.75, -0.5, -22.0, 3.5, 1.0, 22.5, "tongue")

# teeth: straight, conical fish-catching teeth - the rosette of big ones at the tip, the notch, then a long row
ti = 0
for sx in (-1, 1):
    for zz, ln in ((-36.5, 3.0), (-35.0, 3.5), (-33.5, 3.0)):
        tooth("head", f"toothU{ti}", (sx * 3.0, 0.75, zz), ln, rake=0.12, splay=sx * 0.10); ti += 1
    for k in range(9):
        zz = -29.75 + k * 1.75
        ln = [1.75, 2.25, 2.25, 2.0, 2.0, 1.75, 1.5, 1.5, 1.25][k] * rng.uniform(0.92, 1.08)
        tooth("head", f"toothU{ti}", (sx * 2.5, 0.75, zz), ln, rake=0.06, splay=sx * 0.05); ti += 1
for xx in (-1.25, 0.0, 1.25):                                              # premaxillary teeth
    tooth("head", f"toothU{ti}", (xx, 0.75, -37.25), 2.25, rake=0.25); ti += 1
for sx in (-1, 1):
    for zz, ln in ((-26.5, 2.75), (-25.0, 3.0)):
        tooth("jaw", f"toothL{ti}", (sx * 2.75, 0.6, zz), ln, up=True, rake=-0.12, splay=-sx * 0.08); ti += 1
    for k in range(8):
        zz = -22.0 + k * 1.75
        ln = [1.75, 2.0, 1.75, 1.75, 1.5, 1.5, 1.25, 1.25][k] * rng.uniform(0.92, 1.08)
        tooth("jaw", f"toothL{ti}", (sx * 2.25, 0.6, zz), ln, up=True, rake=-0.06, splay=-sx * 0.05); ti += 1
for xx in (-1.0, 1.0):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -27.25), 2.0, up=True, rake=-0.25); ti += 1

# ============================================================== tail: long, deep and paddle-like (it swims)
TAIL_W = [11.5, 10.0, 8.75, 7.5, 6.5, 5.5, 4.5, 3.5, 2.75, 2.0]
TAIL_H = [12.5, 11.5, 10.5, 9.25, 8.0, 6.75, 5.5, 4.5, 3.5, 2.5]
TAIL_L = [10.5, 11, 11, 11, 10.5, 10.5, 10, 10, 9.5, 9]
TAIL_R = [-0.14, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out stiff
prev, pv = "hips", (0, -3, 9.75)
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
    # the tail fin: a low run of spines along the top (sail-coloured), and a keel underneath
    if 1 <= i <= 8:
        fin = q(max(1.25, 3.25 - 0.25 * i))
        for k in range(int(TAIL_L[i] // 2)):
            cube(t, -0.5, -h_ / 2 - fin + 0.5, 0.25 + k * 2.0, 1.0, fin, 2.0, "sail")
        for k in range(int(TAIL_L[i] // 4)):
            cube(t, -0.75, -h_ / 2 - fin, 1.0 + k * 4.0, 1.5, fin + 0.75, 1.0, "sailrib")
    if 3 <= i <= 8:
        keel = q(max(1.0, 2.25 - 0.2 * (i - 3)))
        cube(t, -0.5, h_ / 2 - 0.5, 0.5, 1.0, keel, TAIL_L[i] - 0.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: raptor legs (same pivot lengths), heavier
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 8.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (6.0, 12.5, 8.0), n=8, m=3)       # heavy drumstick
    ellipsoid(th, (0, 16, -1.25), (4.25, 3.75, 5.0), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (3.75, 9.75, 4.25), n=6, m=3)              # shin
    ellipsoid(sh, (0, 13.5, 0.25), (2.75, 3.0, 3.0), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.5, 7.75, 2.75), n=5, m=2)                 # metatarsus
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.25, 0, -4.0, 6.5, 3.0, 6.5)
    # the two weight-bearing toes (III middle, IV outer)
    for j, (tx, yaw, tl) in ((1, (-sx * 0.5, 0.0, 7.0)), (2, (sx * 2.25, -sx * 0.22, 6.25))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.5), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.375, 0, -tl * 0.55, 2.75, 2.75, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.125, 0.25, -tl * 0.5, 2.25, 2.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.75, 1.5, 1.25], [1.25, 0.75, 0.5], 0.3, depth_scale=0.9)
    # toe II, held up off the ground: the big hooked sickle claw (20 cm)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 2.5, -0.25, -2.0), (-0.55, sx * 0.18, 0), region="foot")
    bevel(s1, -1.125, -0.5, -3.75, 2.25, 2.75, 4.25)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.25, -3.5), (-0.5, 0, 0), region="foot")
    cube(s2, -1.0, -0.25, -2.25, 2.0, 1.75, 2.5)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, -0.5, -2.0), (-2.5, 0, 0),
               [2.25, 2.25, 2.0, 1.75, 1.5, 1.0], [1.5, 1.25, 1.0, 1.0, 0.75, 0.5], 0.4)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.25), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: long raptor arms, the big hooked thumb claw
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.25, 3.0, -29.5), (0.35, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (2.5, 6.0, 2.75), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 9.75, 0), (-1.55, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 4.75, 0), (2.0, 5.75, 2.25), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 9.75, 0), (0.75, 0, 0), field=True, region="arm")
    cube(hd, -2.0, 0, -1.5, 4.0, 3.0, 3.0)
    fingers = [(-1.25, 6.25, 0.07), (0.0, 7.0, 0.0), (1.25, 6.0, -0.07), (sx * 2.25, 3.75, sx * 0.5)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 2.75, -0.25 if not thumb else -0.75),
                  (0.25 if not thumb else -0.15, 0, fz * sx if not thumb else fz), region="arm", field=True)
        wd = 1.5 if thumb else 1.0
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.22, 0, 0), region="arm")
        cube(f2, -wd * 0.4, 0, -wd * 0.4, wd * 0.8, q(fl * 0.45), wd * 0.8)
        if thumb:   # the spinosaurid's great hooked thumb claw
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                       [2.75, 2.75, 2.5, 2.0, 1.5], [1.75, 1.5, 1.25, 0.75, 0.5], 0.36, depth_scale=1.25)
        else:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                       [2.25, 2.0, 1.75, 1.25], [1.0, 0.75, 0.5, 0.25], 0.32)

# ============================================================== the reduced sail along the back
# In hips coordinates (Z along the back, front = -; up = -y). The sail stands on the top of the back: low over the
# shoulders, tallest over the middle of the back, falling away over the hips onto the root of the tail. Two parts of
# their own (sailFront on the body, sailRear on the hips), pivoted on the sail's root line: the display raises them.
SAIL_Z0, SAIL_Z1 = -40.0, 11.0
SAIL_PEAK = 12.5
SPINE_STEP = 3.0

def sail_height(Z):
    """Height of the sail above the back at hips-z Z (the profile the painter reads too)."""
    t = (Z - SAIL_Z0) / (SAIL_Z1 - SAIL_Z0)
    if t < 0.0 or t > 1.0:
        return 0.0
    rise = math.sin(math.pi * min(1.0, t / 0.96)) ** 0.85
    skew = 1.0 - 0.3 * t                                   # the back half lower than the front
    return 1.25 + (SAIL_PEAK - 1.25) * rise * skew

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
    """y (hips coordinates) of the top of the back (the hide, not the sail) at hips-z Z."""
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
    """The sail's root line (hips y at hips-z Z): build.py's sail painter measures the height up the sail from it."""
    import numpy as _np
    return _np.interp(Z, _SR_Z, _SR_Y)

# the two sail parts, pivoted on the root line (body / hips coordinates)
_FZ = -22.0                                                 # sailFront: body-local z of its pivot
sailFront = part("sailFront", "body", (0, q(_hide_top(body, _FZ) + 1.0), _FZ), field=True, region="body")
_RZ = 2.0                                                   # sailRear: hips z of its pivot
sailRear = part("sailRear", "hips", (0, q(back_top(_RZ) + 1.0), _RZ), field=True, region="body")

def sail_cube(Z, h, width, depth, mat):
    """One column of the sail at hips-z Z (centre), h tall above the back: in sailFront or sailRear."""
    root = back_top(Z)
    top = root - h
    if Z < -7.0:
        y0, zc = _hips_to_body(top, Z)
        y1, _ = _hips_to_body(root + 1.5, Z)
        px, py, pz = sailFront["pivot"]
        cube(sailFront, -width / 2, y0 - py, zc - depth / 2 - pz, width, q(y1 - y0), depth, mat)
    else:
        px, py, pz = sailRear["pivot"]
        cube(sailRear, -width / 2, top - py, Z - depth / 2 - pz, width, q(root + 1.5 - top), depth, mat)

Z = SAIL_Z0 + 1.0
while Z < SAIL_Z1 - 0.5:
    sail_cube(Z, q(sail_height(Z)), 1.0, 2.0, "sail")                     # the skin between the spines
    Z += 2.0
Z = SAIL_Z0 + 1.5
while Z < SAIL_Z1 - 0.5:
    h = q(sail_height(Z))
    sail_cube(Z, q(h + 0.75), 1.5, 1.0, "sailrib")                         # the neural spines, proud of the skin
    sail_cube(Z, q(h * 0.5), 2.0, 1.5, "sailrib")                          # thicker at the root
    Z += SPINE_STEP
SAIL_TOP0 = back_top(-14.0)

# ============================================================== low scutes along the neck (the shared "neck" group)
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

scute_row("neck3", frange(-8, 0, 2.25), [(0, 1.0)], 1.5, 1.25, -0.3, "neck")
scute_row("neck2", frange(-9, 0, 2.25), [(0, 1.0)], 1.75, 1.5, -0.3, "neck")
scute_row("neck1", frange(-9.5, 0, 2.25), [(0, 1.0)], 1.75, 1.75, -0.3, "neck")

EYES = [(sx * EYE_X, -5.5, -10.75) for sx in (-1, 1)]
# The lateral band (painted; the Lux skin's glowing line): left-side points (part, local point) along the flank,
# mirrored for the right.
STRIPE = [("head", (4.25, -1.5, -13.0)), ("head", (5.0, -0.5, -7.5)), ("neck3", (4.0, 1.5, -5.0)), ("neck3", (4.25, 1.25, -1.0)),
          ("neck2", (4.5, 1.25, -5.0)), ("neck2", (4.75, 1.0, -1.0)), ("neck1", (5.25, 1.0, -5.0)), ("neck1", (5.5, 0.75, -1.0)),
          ("body", (7.0, -1.75, -30.0)), ("body", (8.25, -3.5, -24.0)), ("body", (8.25, -4.0, -16.0)),
          ("body", (7.0, -4.25, -8.0)), ("body", (6.75, -4.0, -2.0)), ("hips", (7.75, -3.5, -3.0)), ("hips", (8.0, -3.5, 4.0)),
          ("hips", (6.75, -3.0, 9.0))] + \
         [(f"tail{i + 1}", (TAIL_W[i] / 2 - 0.25, -0.5, TAIL_L[i] * f)) for i in range(8) for f in (0.3, 0.8)]
STRIPE_W = [0.8, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 0.95, 0.9, 0.85, 0.8] + \
           [max(0.35, 0.75 - i * 0.055) for i in range(16)]
print("teeth", ti, "neck scutes", oi)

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
