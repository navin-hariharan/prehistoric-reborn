"""Cearadactylus - geometry on the shared rig (same part names, identical leg pivot lengths, so every animation and the
gait calibration carry over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's
model scale).

The toothed fish-grabbing pterosaur of the Early Cretaceous Santana / Romualdo Formation of Brazil (Ceara), at true
proportions (built on the Pteranodon's pterosaur rig: the same trunk, shoulders and legs, so its ground and flight
poses carry over):
 - a long, low, straight skull, the jaws narrowing behind the eye and then widening again at the tip into a "rosette"
   (a spoon-shaped expansion of both jaws) armed with huge, curved, forward-and-outward pointing fangs that interlock
   when the mouth closes - a fish trap; small, widely spaced teeth further back (the diastema)
 - no head crest; a low keel under the tip of the lower jaw (the low mandibular crest of the 2026 description)
 - big eyes, a long nasoantorbital opening, a short coat of pycnofibres over the body and neck
 - a short deep body, a long neck carried in an S, a stub of a tail, slender legs
 - the wings: a long hand with three small clawed fingers and the long wing finger carrying the membrane back to the
   leg; on the ground it walks on all fours on its knuckles (knuckleWalks), and it vaults into the air off its arms
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1876)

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
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 0.5), (5.0, 5.0, 7.0), n=6, m=3)                     # the small pelvis
ellipsoid(hips, (0, -5.25, 1.5), (2.5, 1.75, 6.0), n=3, m=2, clip=(-99, -4))   # sacral ridge

body = part("body", "hips", (0, -1.0, -5), (-0.30, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.25, -5.0), (5.75, 6.25, 6.5), n=5, m=3)                  # waist
ellipsoid(body, (0, -2.0, -14.5), (7.75, 8.25, 8.25), n=7, m=3)                 # deep chest
ellipsoid(body, (0, 4.25, -16.5), (2.75, 3.75, 6.0), n=4, m=2, clip=(4, 99))    # the keel of the breastbone
ellipsoid(body, (0, -4.25, -20.5), (8.25, 5.75, 5.0), n=5, m=3)                 # broad shoulders: the wing muscles
ellipsoid(body, (0, -9.5, -13.0), (2.25, 1.5, 7.5), n=3, m=2, clip=(-99, -8.5))  # the notarium ridge
rib = part("ribcage", "body", (0, 3.5, -13.5), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (5.75, 4.25, 6.75), n=5, m=3, clip=(-1, 99))

# ============================================================== neck: long, slender, held up in an S
neck1 = part("neck1", "body", (0, -5.5, -23.0), (-0.65, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.0), (3.75, 4.0, 6.75), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -10.0), (0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5.0), (3.25, 3.5, 6.5), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.75, -2.5), field=True, region="neck")
ellipsoid(throat, (0, 0.25, -0.75), (2.5, 1.5, 3.75), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -10.0), (0.45, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.5), (3.0, 3.25, 5.75), n=6, m=3, axis="z")


# ============================================================== head: the long toothed jaws with the rosette at the tip
# A long, low skull: deep round the big eyes, narrowing along the snout, then flaring out again at the tip of both jaws
# into the rosette - a spoon of bone armed with huge curved fangs that point forward and out and interlock when the
# jaws shut (a fish trap). Behind the rosette a gap (diastema) with a few small, widely spaced teeth. No crest on the
# head; a low keel under the tip of the lower jaw.
head = part("head", "neck3", (0, -0.25, -8.5), (0.35, 0, 0), field=True, region="head")
bevel(head, -3.5, -5.25, -6.5, 7.0, 8.0, 12.0)                                   # the skull round the eyes
cube(head, -2.25, -6.0, -6.0, 4.5, 1.0, 11.0)                                    # its rounded roof
bevel(head, -3.75, -2.5, -1.0, 7.5, 4.75, 6.0)                                   # the jaw muscles behind the eye
# the upper jaw, back to front: (z0, z1, width, top y, bottom y) - the gape is at y = 2.0 all along
SNOUT = [(-6.5, -14.0, 5.75, -4.5, 2.0), (-14.0, -21.0, 4.5, -3.5, 2.0), (-21.0, -28.0, 3.5, -2.5, 2.0),
         (-28.0, -34.0, 2.75, -1.75, 2.0), (-34.0, -38.0, 3.5, -1.75, 2.0), (-38.0, -42.0, 4.5, -2.0, 2.0),
         (-42.0, -44.5, 3.5, -1.5, 2.0), (-44.5, -45.75, 2.0, -0.75, 1.75)]
for z0, z1, w_, ytop, ybot in SNOUT:
    if w_ >= 3.0 and z0 - z1 >= 3.0:
        bevel(head, -w_ / 2, ytop, z1, w_, ybot - ytop, z0 - z1 + 0.25, faces_full={"bottom": "mouth"})
    else:
        cube(head, -w_ / 2, ytop, z1, w_, ybot - ytop, z0 - z1 + 0.25, "skin", {"bottom": "mouth"})
for z0, z1, ytop in ((-6.5, -14.0, -4.5), (-14.0, -21.0, -3.5), (-21.0, -28.0, -2.5)):   # the low ridge down the snout
    cube(head, -0.75, ytop - 0.5, z1, 1.5, 0.75, z0 - z1)
EYE_X = 3.6
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    bevel(head, xo(-4.0, 2.25), -5.5, -6.0, 2.25, 2.0, 6.5)                      # brow over the eye
    cube(head, xo(-3.75, 0.5), -4.25, -5.25, 0.5, 3.0, 3.25, "eye")              # eye: big, dark
    # (the long nasoantorbital opening in the side of the snout: painted - ceara_skin)
    n = part(f"nostril{LR}", "head", (sx * 1.75, -2.0, -23.0), field=True, region="head")
    cube(n, -0.375, -0.5, -1.25, 0.75, 1.0, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 3.65, -6.0, -3.6), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 3.0, 3.75, "lid")
# (crestL / crestR: the shared rig's head crests - not used here, it has none)
part("crestL", "head", (1.0, -5.5, -1.0), field=True, region="spike")
part("crestR", "head", (-1.0, -5.5, -1.0), field=True, region="spike")

jaw = part("jaw", "head", (0, 2.0, 3.0), (0.04, 0, 0), field=True, region="head")
# the lower jaw, back to front (head-space z; the jaw's pivot is 3 units behind): (z0, z1, width, depth)
MAND = [(-0.5, -12.0, 6.0, 3.0), (-12.0, -21.0, 4.5, 2.5), (-21.0, -28.0, 3.5, 2.0), (-28.0, -34.0, 2.75, 1.75),
        (-34.0, -38.0, 3.25, 2.0), (-38.0, -42.0, 4.25, 2.25), (-42.0, -44.25, 3.0, 1.75), (-44.25, -45.25, 1.75, 1.25)]
for z0, z1, w_, h_ in MAND:
    if w_ >= 3.0 and z0 - z1 >= 3.0:
        bevel(jaw, -w_ / 2, 0.0, z1 - 3.0, w_, h_, z0 - z1 + 0.25, faces_full={"top": "mouth"})
    else:
        cube(jaw, -w_ / 2, 0.0, z1 - 3.0, w_, h_, z0 - z1 + 0.25, "skin", {"top": "mouth"})
bevel(jaw, -3.5, -1.0, -4.0, 7.0, 4.0, 5.0)                                      # the jaw joint
# the low keel under the rosette (the mandibular crest), thin side to side
for z0, z1, h_ in ((-33.0, -36.0, 0.75), (-36.0, -39.5, 1.5), (-39.5, -42.5, 1.75), (-42.5, -44.0, 1.0)):
    cube(jaw, -0.5, 1.75, z1 - 3.0, 1.0, h_ + 0.25, z0 - z1, "skin")
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -1.25, -0.5, -20.0, 2.5, 1.0, 20.5, "tongue")

# ---- the teeth. The rosette: on each side of each jaw three great fangs splayed forward and out round the spoon, the
# lower ones set between the upper ones so they interlock; the very front pair points almost straight ahead. Behind it
# small teeth, widely spaced, shrinking toward the back.
ti = 0
for sx in (-1, 1):
    # upper rosette: (z, x half-width, length, rake, splay)
    for zz, hw, ln, rk, spl in ((-44.75, 0.6, 5.5, 1.1, 0.2), (-43.0, 1.5, 6.75, 0.8, 0.6), (-40.5, 2.0, 7.0, 0.55, 0.7),
                                (-38.0, 1.6, 5.25, 0.4, 0.55)):
        tooth("head", f"toothU{ti}", (sx * hw, 1.75, zz), ln * rng.uniform(0.96, 1.04), rake=rk, splay=sx * spl); ti += 1
    for k, zz in enumerate((-35.0, -31.5, -28.0, -24.5, -21.0, -17.5, -14.0)):
        hw = 1.1 + 0.18 * k if zz < -28 else 1.5 + 0.15 * k
        tooth("head", f"toothU{ti}", (sx * hw, 1.75, zz), (3.0 - 0.25 * k) * rng.uniform(0.92, 1.08), rake=0.25, splay=sx * 0.18); ti += 1
    # lower rosette, set between the upper fangs
    for zz, hw, ln, rk, spl in ((-44.5, 0.5, 5.25, -1.05, 0.25), (-41.75, 1.5, 6.5, -0.75, 0.62), (-39.25, 1.9, 6.0, -0.55, 0.68),
                                (-36.75, 1.4, 4.75, -0.38, 0.5)):
        tooth("jaw", f"toothL{ti}", (sx * hw, 0.25, zz + 3.0), ln * rng.uniform(0.96, 1.04), up=True, rake=rk, splay=-sx * spl); ti += 1
    for k, zz in enumerate((-33.25, -29.75, -26.25, -22.75, -19.25, -15.75)):
        hw = 1.0 + 0.16 * k if zz < -28 else 1.4 + 0.15 * k
        tooth("jaw", f"toothL{ti}", (sx * hw, 0.25, zz + 3.0), (2.75 - 0.25 * k) * rng.uniform(0.92, 1.08), up=True, rake=-0.25, splay=-sx * 0.16); ti += 1

# ============================================================== tail: a short stub
TAIL_L = [3.5, 1.75, 1.0, 0.75, 0.75, 0.5, 0.5, 0.5, 0.5, 0.5]
prev, pv = "hips", (0, -2.5, 6.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (0.35 if i == 0 else 0.05, 0, 0), field=True, region="tail")
    if i == 0:
        ellipsoid(t, (0, 0, 2.0), (2.0, 1.75, 2.75), n=3, m=2, axis="z")
    elif i == 1:
        cube(t, -0.75, -0.75, -0.25, 1.5, 1.5, 2.25)
    elif i == 2:
        cube(t, -0.5, -0.5, -0.25, 1.0, 1.0, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i])

# ============================================================== legs: slender, the same pivot lengths as the others
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.25), (3.5, 9.5, 4.0), n=6, m=3)
    ellipsoid(th, (0, 16, -1.0), (2.25, 2.5, 2.5), n=3, m=2)                    # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 7.0, 0.25), (2.25, 9.0, 2.5), n=5, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    cube(mt, -1.25, -0.5, -1.25, 2.5, 13.0, 2.5)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.5, 0, -3.0, 5.0, 2.5, 5.0)
    # four long slender toes splayed forward, small curved claws
    for j, (tx, yaw, tl) in enumerate(((-sx * 1.5, sx * 0.15, 6.0), (-sx * 0.5, 0.0, 6.75), (sx * 0.5, 0.0, 6.5), (sx * 1.5, -sx * 0.15, 5.75))):
        nmj = f"{nm}Toe{j}a" if j != 1 else f"{nm}Toe1a"
        t1 = part(nmj, f"{nm}Foot", (tx, 1.0, -2.5), (0, yaw, 0), region="foot", field=(j == 1))
        cube(t1, -0.5, 0.25, -tl, 1.0, 1.25, tl + 0.25)
        claw_chain(nmj, f"{nm}ToeClaw{j}_", (0, 0.75, -tl + 0.25), (-1.4, 0, 0), [1.25, 1.0], [0.75, 0.5], 0.35)

# ============================================================== arms = wings: three small clawed fingers at the end of
# the long hand (metacarpus), and the enormous fourth finger carrying the wing membrane, stretched back to the leg.
# Laid out on the shared wing rig (each bone with its strip of membrane trailing back, +z): on the ground the arm reaches
# down to the knuckles, the wing finger folds back up along the arm and the membranes gather against the bones.
L_UA, L_FA, L_HD, L_F1, L_F2 = 13.0, 21.0, 23.0, 46.0, 42.0
S_TIP = L_UA + L_FA + L_HD + L_F1 + L_F2
ROOT_CHORD = 30.0

def chord(s):
    """Membrane chord at span s from the shoulder: broad at the body (to the leg), a long narrow pointed tip."""
    return ROOT_CHORD * max(0.0, 1.0 - s / S_TIP) ** 0.62

def membrane(parent, name, s0, y0, y1, xoff, dz=1.5):
    p = part(name, parent, (0, 0, 0), region="wing", group="wingS")
    z = 0.5
    while True:
        zc = z + dz * 0.5
        if zc >= chord(s0 + max(y0, -s0)):
            break
        s_at = S_TIP * (1.0 - (zc / ROOT_CHORD) ** (1.0 / 0.62))
        ya, yb = max(y0, -s0), min(y1, s_at - s0)
        if yb - ya < 0.5:
            break
        cube(p, xoff, ya, z, 0.25, yb - ya, dz, "membrane")
        z += dz
    return p

for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 7.0, -2.5, -21.0), (0.55, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 6.0, 0), (3.25, 7.75, 3.5), n=5, m=2)                     # the humerus, the big flight muscle
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, L_UA, 0), (-0.75, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 10.5, 0), (2.25, 11.75, 2.5), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, L_FA, 0), (0.35, 0, 0), field=True, region="arm")
    bevel(hd, -1.75, -0.75, -1.75, 3.5, 4.0, 3.5)                               # wrist
    cube(hd, -1.0, 2.5, -1.0, 2.0, L_HD - 3.5, 2.0)                             # the long metacarpus
    bevel(hd, -1.75, L_HD - 2.5, -1.75, 3.5, 4.0, 3.5)                          # the knuckle it walks on
    # three small hooked fingers at the end of the hand, and the little pteroid bone at the wrist
    claws = [(L_HD - 1.25, 2.25, -0.15), (L_HD - 0.5, 2.5, 0.0), (L_HD + 0.25, 2.25, 0.15), (1.5, 1.5, 0.0)]
    for j, (fy, fl, fz) in enumerate(claws):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (sx * (0.75 if not thumb else -0.75), fy, -1.25),
                  (-1.15 if not thumb else -0.6, 0, -sx * (0.45 + fz) if not thumb else sx * 0.4), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, q(fl * 0.55), 0.75)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, q(fl * 0.45), 0.5)
        sc = 0.6 if thumb else 0.8
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.35, 0, 0),
                   [q(1.75 * sc), q(1.5 * sc), q(1.0 * sc)], [0.75, 0.5, 0.25], 0.5)
    # the wing finger: two very long bones tapering to a point
    w1 = part(f"{nm}WingFinger1", f"{nm}Hand", (sx * 0.75, L_HD + 0.5, 0.5), (0.40, 0, 0), field=True, region="arm", group="wingP")
    bevel(w1, -1.75, -1.5, -1.75, 3.5, 4.0, 3.5)                                # the big knuckle
    cube(w1, -1.25, 2.0, -1.25, 2.5, 22.0, 2.5)
    cube(w1, -1.0, 23.5, -1.0, 2.0, L_F1 - 23.0, 2.0)
    w2 = part(f"{nm}WingFinger2", f"{nm}WingFinger1", (0, L_F1, 0), (0.12, 0, 0), field=True, region="arm")
    cube(w2, -0.75, -0.5, -0.75, 1.5, 20.0, 1.5)
    cube(w2, -0.5, 19.25, -0.5, 1.0, 15.0, 1.0)
    cube(w2, -0.25, 34.0, -0.25, 0.5, L_F2 - 34.0, 0.5)
    membrane(f"{nm}UpperArm", f"{nm}Membrane0", 0.0, 0.0, L_UA + 6.0, -0.25)
    membrane(f"{nm}Forearm", f"{nm}Membrane1", L_UA, -5.0, L_FA + 4.0, 0.0)
    membrane(f"{nm}Hand", f"{nm}Membrane2", L_UA + L_FA, -3.0, L_HD + 3.0, -0.25)
    membrane(f"{nm}WingFinger1", f"{nm}Membrane3", L_UA + L_FA + L_HD, -3.0, L_F1 + 3.0, 0.0)
    membrane(f"{nm}WingFinger2", f"{nm}Membrane4", L_UA + L_FA + L_HD + L_F1, -3.0, L_F2, -0.25)

EYES = [(sx * EYE_X, -2.75, -3.6) for sx in (-1, 1)]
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
