"""Moganopterus - geometry on the shared rig (the Pteranodon's pterosaur recipe: same part names, identical leg pivot
lengths and the same arm bones, so every animation, the knuckle-walk and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The big fishing pterosaur of the Early Cretaceous Yixian lakes (Lü et al. 2012: a skull ~95 cm long - the largest of
any toothed pterosaur - and a ~7 m wingspan), at true proportions (built at 0.37 model scale: ~7 blocks of wingspan,
the head ~1 block long):
 - the needle head: extremely long, thin, straight-edged jaws (the skull ~11.5 times longer than tall), both tapering
   to a point; a comb of ~60 long, slender, slightly recurved teeth set vertically from the tip back to the end of the
   long rectangular nasoantorbital opening - the fish trap; big eyes far back on the small cranium
 - the crests: a tiny low triangle on the front of the snout, and a long, low, narrow parietal crest swept back from the
   back of the skull at ~15 degrees (part crestBone: the renderer scales it down for a female)
 - a long, slender neck (the boreopterids' elongated neck vertebrae, ~5 times longer than high), held up in a gentle S
 - a lanky, light body, a stub of a tail, slender legs with long splayed toes for wading
 - the wings: a long hand (metacarpus) with three small clawed fingers and the enormous wing finger carrying the
   membrane back to the leg; folded up along the arm on the ground (knuckleWalks)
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
    """A long, slender needle tooth (two tapering stages, a hair recurved by its rake)."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.1, 0.1), splay), region="tooth")
    taper(t, [0.5, 0.25], [max(0.5, q(length * 0.5)), max(0.5, q(length * 0.55))], "tooth", sign=-1 if up else 1)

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
ellipsoid(body, (0, -2.0, -14.5), (7.25, 7.75, 8.0), n=7, m=3)                  # deep chest (a lanky, light build)
ellipsoid(body, (0, 4.25, -16.5), (2.75, 3.75, 6.0), n=4, m=2, clip=(4, 99))    # the keel of the breastbone
ellipsoid(body, (0, -4.25, -20.5), (8.25, 5.75, 5.0), n=5, m=3)                 # broad shoulders: the wing muscles
ellipsoid(body, (0, -9.5, -13.0), (2.25, 1.5, 7.5), n=3, m=2, clip=(-99, -8.5))  # the notarium ridge
rib = part("ribcage", "body", (0, 3.5, -13.5), field=True, region="body")
ellipsoid(rib, (0, 0.75, -0.5), (5.75, 4.25, 6.75), n=5, m=3, clip=(-1, 99))

# ============================================================== neck: long and slender (the elongated neck vertebrae of the
# boreopterids, ~5 times longer than high), held up in a gentle S
neck1 = part("neck1", "body", (0, -5.5, -23.0), (-0.78, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -6.5), (3.5, 3.75, 8.25), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -13.0), (0.14, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -6.5), (2.75, 3.0, 7.75), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.0, -3.0), field=True, region="neck")
ellipsoid(throat, (0, 0.25, -1.0), (1.75, 1.25, 4.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -13.0), (0.42, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -5.5), (2.25, 2.5, 6.75), n=6, m=3, axis="z")

# ============================================================== head: the needle head - a small cranium with big eyes, and
# the extremely long, thin, straight jaws (~11.5 times longer than tall) lined with long needle teeth: the fish trap
head = part("head", "neck3", (0, -0.25, -11.0), (0.44, 0, 0), field=True, region="head")
GAPE = 0.5                                                                         # the upper jaw's edge (y)
TIP = -40.0                                                                        # the snout tip (z)

def jaw_w(z):
    """Width of the upper jaw at z (head frame): 4 units behind the snout, tapering straight to a point."""
    return max(0.75, 4.0 - (4.0 - 0.75) * (-5.0 - z) / (-5.0 - TIP)) if z < -5.0 else 4.0

bevel(head, -2.75, -3.75, -5.25, 5.5, 4.25, 8.75)                                 # the small cranium round the eyes
cube(head, -2.0, -4.25, -4.5, 4.0, 1.0, 7.25)                                     # its rounded roof
# the rostrum: straight-edged, its top sloping down to the pointed tip (skin over bone; the gape below)
ROSTRUM = [(-5.0, -12.0, -3.0), (-12.0, -19.0, -2.5), (-19.0, -26.0, -2.0), (-26.0, -32.0, -1.5),
           (-32.0, -36.5, -1.0), (-36.5, -40.0, -0.5)]
for z0, z1, top in ROSTRUM:
    w_ = jaw_w(0.5 * (z0 + z1)) + 0.25
    if w_ >= 3.0:
        bevel(head, -w_ / 2, top, z1, w_, GAPE - top, z0 - z1 + 0.25, faces_full={"bottom": "mouth"})
    else:
        cube(head, -w_ / 2, top, z1, w_, GAPE - top, z0 - z1 + 0.25, "skin", {"bottom": "mouth"})
cube(head, -0.5, -3.5, -14.0, 1.0, 0.75, 9.5)                                     # the ridge of the snout behind the opening
# the tiny low triangular crest on the front of the snout (Lu et al.: ~5 cm long, 6 mm tall)
cube(head, -0.25, -1.75, -33.25, 0.5, 0.75, 3.5, "crest")
cube(head, -0.25, -2.25, -32.0, 0.5, 0.75, 1.25, "crest")
EYE_X = 3.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.25, 1.25), -4.75, -3.75, 1.25, 1.75, 4.0)                    # the brow ridge over the eye (the lid hides in it)
    cube(head, xo(-3.0, 0.5), -3.0, -2.75, 0.5, 2.0, 2.5, "eye")                 # eye: big, dark
    # the long rectangular nasoantorbital opening (skin over it, darker): ~22 % of the snout's length
    cube(head, xo(-(jaw_w(-9.0) + 0.25) / 2 - 0.125, 0.5), -2.25, -14.0, 0.5, 1.75, 8.5, "lid")
    n = part(f"nostril{LR}", "head", (sx * 1.0, -1.0, -28.0), field=True, region="head")   # (out to the skin: visible)
    cube(n, -0.375, -0.375, -0.75, 0.75, 0.75, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 2.85, -4.75, -1.5), field=True, region="head")   # (up in the brow until it blinks)
    cube(lid, -0.375, 0, -1.25, 0.75, 1.75, 2.5, "lid")
# the long, low, narrow parietal crest swept back from the back of the skull at ~15 degrees (its whole length is
# unknown - it runs off the fossil slab; drawn ~40 cm: small and low on a female - the renderer scales it)
crest = part("crestBone", "head", (0, -3.75, 2.0), (0.16, 0, 0), field=True, region="head")
CREST = [(0.0, 5.0, 2.5, 0.75), (5.0, 10.0, 2.25, 0.75), (10.0, 15.0, 1.75, 0.5), (15.0, 19.0, 1.25, 0.5),
         (19.0, 22.0, 0.75, 0.5)]
for z0, z1, h_, w_ in CREST:
    cube(crest, -w_ / 2, -h_ * 0.7, z0 - 0.25, w_, h_, z1 - z0 + 0.25, "crest")
cube(crest, -0.75, -0.75, -4.0, 1.5, 1.5, 4.5, "crest")                           # its root on the skull roof
# (crestL / crestR: the shared rig's head crests - not used here, the bony crest above doesn't move)
part("crestL", "head", (1.0, -3.75, 0.0), field=True, region="spike")
part("crestR", "head", (-1.0, -3.75, 0.0), field=True, region="spike")

# the lower jaw: as long and thin as the snout, a little narrower (the upper teeth close outside it), pointed, no keel
jaw = part("jaw", "head", (0, GAPE, 2.0), (0.03, 0, 0), field=True, region="head")
JAW = [(1.5, -7.0, 2.25), (-7.0, -14.0, 2.0), (-14.0, -21.0, 1.75), (-21.0, -28.0, 1.5), (-28.0, -34.0, 1.25),
       (-34.0, -39.0, 1.0), (-39.0, -42.0, 0.75)]
for z0, z1, h_ in JAW:
    w_ = max(0.5, jaw_w(0.5 * (z0 + z1) - 2.0) - 0.5)
    if w_ >= 3.0:
        bevel(jaw, -w_ / 2, 0.0, z1, w_, h_, z0 - z1 + 0.25, faces_full={"top": "mouth"})
    else:
        cube(jaw, -w_ / 2, 0.0, z1, w_, h_, z0 - z1 + 0.25, "skin", {"top": "mouth"})
bevel(jaw, -2.5, -0.75, -2.0, 5.0, 3.0, 4.0)                                       # the jaw joint
pouch = part("pouch", "jaw", (0, 2.0, -8.0), region="head")                        # a little throat skin under the jaw
cube(pouch, -1.0, -0.25, -9.0, 2.0, 1.0, 11.0)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -0.625, -0.25, -22.0, 1.25, 0.5, 22.25, "tongue")

# the teeth: long, slender, slightly recurved needles set vertically from the tip back to the end of the opening (~15
# above and ~17 below on each side: here 13 and 14), the front ones the longest; they interlock outside the opposite jaw
# when it closes - the fish trap
ti = 0
for sx in (-1, 1):
    for k in range(13):
        zz = TIP + 1.25 + k * 2.6
        ln = 2.75 - 1.25 * k / 12.0
        hw = jaw_w(zz) / 2 + 0.05
        tooth("head", f"toothU{ti}", (sx * hw, GAPE - 0.5, zz), ln * rng.uniform(0.94, 1.06),
              rake=(-0.45 if k == 0 else -0.2 if k == 1 else 0.06), splay=-sx * 0.12); ti += 1
    for k in range(14):
        zz = TIP - 2.0 + 2.0 + k * 2.45                                            # (jaw frame: head z - 2)
        ln = 2.5 - 1.1 * k / 13.0
        hw = max(0.25, jaw_w(zz - 2.0) - 0.5) / 2 - 0.05
        tooth("jaw", f"toothL{ti}", (sx * hw, 0.5, zz - 2.0 + 1.25), ln * rng.uniform(0.94, 1.06), up=True,
              rake=(0.45 if k == 0 else 0.2 if k == 1 else -0.06), splay=sx * 0.22); ti += 1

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

# ============================================================== the saddle (shown only when saddled: the renderer)
# (the Pteranodon's saddle - the same rig, the same seat; packed last on the UV sheet - PACK_LAST - so the rest of the
# model's UVs are unchanged by it)
sad = part("saddle", "body", (0, -10.25, -12.5), field=True, region="body")
cube(sad, -5.0, -1.5, -5.5, 10.0, 1.75, 11.0, "saddle")                         # the seat
cube(sad, -4.0, -3.25, -6.0, 8.0, 2.0, 2.0, "saddle")                           # pommel
cube(sad, -4.5, -3.0, 4.5, 9.0, 1.75, 1.75, "saddle")                           # cantle
cube(sad, -0.75, -4.75, -6.25, 1.5, 1.75, 1.5, "buckle")                        # the horn
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(sad, xo(-5.75, 0.75), -0.5, -4.0, 0.75, 6.0, 8.0, "saddle")             # the flaps
    cube(sad, xo(-7.25, 0.75), 2.0, -1.0, 0.75, 9.5, 1.5, "strap")               # girth strap down the chest
    cube(sad, xo(-7.5, 1.0), 4.5, -1.25, 1.0, 1.5, 2.0, "buckle")
    cube(sad, xo(-6.75, 0.5), 5.5, 1.5, 0.5, 4.5, 0.5, "strap")                  # stirrup leather
    cube(sad, xo(-7.0, 1.0), 10.0, 0.75, 1.0, 0.5, 2.0, "buckle")                # stirrup
PACK_LAST = ["saddle"]

EYES = [(sx * EYE_X, -2.0, -1.5) for sx in (-1, 1)]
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
