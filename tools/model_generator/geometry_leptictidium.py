"""Leptictidium - geometry on the shared biped rig (the Compsognathus' / Segisaurus' frame: the same part names and leg
pivot lengths, so every animation, the leg IK and the gait calibration carry over), modelled after the Messel pit
skeletons (L. nasutum, L. auderiense, L. tobieni: Storch & Lister 1985, von Koenigswald & Storch 1987; Rose 2006) and
the Walking with Beasts "New Dawn" animal. A MAMMAL, not a dinosaur: the renderer scales it to true size
(Leptictidium.MODEL_SCALE) - about 0.8 blocks from the nose to the tail tip, the hips ~0.14 blocks up, a kilogram or so.
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the model scale); 1 unit is ~3 mm of the animal.

 - a long, narrow skull (~10 cm) running out into a LONG, MOBILE SNOUT - a proboscis like a sengi's (the muscle scars
   in front of the eyes) - with a moist nose pad at the tip and whiskers along its sides; big rounded ears (the rig's
   "crests": they flick with its mood); round dark eyes; a slender lower jaw with small, sharp insect-eater's teeth
 - a short neck; a compact, rounded body (head and body ~37 cm)
 - LONG, POWERFUL HIND LEGS: big haunches, a slim shin and a long foot (the rig's metatarsus) on slender toes - a
   bipedal hopper / runner (the Messel debate: kangaroo-like hops or a sengi's bounding run)
 - SHORT ARMS with small, "almost human" five-fingered hands (fingers I and V short, III the longest)
 - a VERY LONG, THIN TAIL (42-43 vertebrae in L. nasutum - more than almost any mammal), more than half its length,
   held out behind as a counterweight
The fur is painted (build.py lepti_skin); whiskers are thin strands (region "spike").
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1962)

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


def feather(parent, name, pivot, rot, width, length, group="feather"):
    """Flat, slightly tapered tuft of filament feathers growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="quill", group=group)
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

fi = 0
def feather_row(parent, zs, ytop, xs, width, length, tilt, splay=0.0):
    """xs: list of (x, scale). Tufts lie back along the body (tilt) and fan outward on the flanks (splay)."""
    global fi
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            feather(parent, f"feather{fi}", (xx + rng.uniform(-0.25, 0.25), ytop, zz + rng.uniform(-0.4, 0.4)),
                    (tilt + rng.uniform(-0.12, 0.12), rng.uniform(-0.08, 0.08), side * splay + rng.uniform(-0.1, 0.1)),
                    q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))
            fi += 1

def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

# ============================================================== torso: a compact, rounded little mammal's body
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -2.0, 2.0), (10.5, 11.5, 13.0), n=8, m=3)              # the rump & the haunches' roots
ellipsoid(hips, (0, 6.5, -1.0), (7.0, 4.0, 8.0), n=4, m=2, clip=(4.0, 99))   # the belly between the thighs

body = part("body", "hips", (0, -1.5, -8), (0.15, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.0, 0.0), (10.0, 11.0, 8.0), n=6, m=3)               # the loins, into the rump
ellipsoid(body, (0, 0.0, -16.0), (10.5, 11.5, 14.0), n=8, m=3)            # the waist: a round little belly
ellipsoid(body, (0, 1.5, -33.0), (10.0, 11.5, 12.0), n=8, m=3)            # the chest, deep
ellipsoid(body, (0, -8.0, -12.0), (7.5, 4.5, 15.0), n=5, m=2, clip=(-99, -6.5))   # the arched back over the loins
ellipsoid(body, (0, -0.5, -45.0), (8.5, 9.5, 7.5), n=6, m=3)              # the shoulders, the scruff
rib = part("ribcage", "body", (0, 7, -24), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (9.25, 5.0, 16.0), n=5, m=3, clip=(-1, 99))   # the belly (it breathes - fast)

# ============================================================== neck: short and thick, hidden in the fur
neck1 = part("neck1", "body", (0, -2.5, -50.0), (-0.38, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.0), (7.5, 8.0, 5.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0, -5.0), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.5), (6.75, 7.25, 4.0), n=4, m=3, axis="z")
throat = part("throat", "neck2", (0, 4.0, -2.0), field=True, region="neck")
ellipsoid(throat, (0, 0, 0), (4.5, 2.5, 3.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, 0, -4.5), (0.18, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -2.0), (6.25, 6.75, 3.5), n=4, m=3, axis="z")

# ============================================================== head: a long, narrow skull and the long, mobile snout
head = part("head", "neck3", (0, -0.5, -3.5), (0.22, 0, 0), field=True, region="head")
ellipsoid(head, (0, -1.75, -7.0), (6.5, 6.25, 7.5), n=6, m=3)              # the braincase (rounded)
cube(head, -6.75, -0.5, -8.0, 13.5, 3.75, 5.0)                             # the cheeks (zygomatic arches)
bevel(head, -4.5, -5.5, -22.0, 9.0, 8.5, 8.5, faces_full={"bottom": "mouth"})     # the snout's root
bevel(head, -3.25, -4.75, -28.0, 6.5, 6.5, 6.5, faces_full={"bottom": "mouth"})   # the long, narrow muzzle
cube(head, -2.75, 1.75, -27.5, 5.5, 0.75, 12.0, "skin", {"bottom": "mouth"})      # the upper lips
EYE_X = 6.75
EYE_Y, EYE_Z = -2.5, -11.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    _eye = dict(d=3.0, h=3.0)
    cube(head, xo(-EYE_X - 0.25, 0.5), EYE_Y - 1.5, EYE_Z - 1.5, 0.5, 3.0, 3.0, "eye")   # the eye: big, round and dark
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -6.25, EYE_Z), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 3.0, 3.5, "skin")
EYE_FACE = (3.0, 3.0)

# the proboscis: the long, mobile, twitching snout (its own part: LeptictidiumPoser sniffs and swings it)
snout = part("snout", "head", (0, -1.75, -27.5), field=True, region="head")
cube(snout, -2.25, -2.0, -6.0, 4.5, 4.0, 6.5)
cube(snout, -1.75, -1.5, -9.5, 3.5, 3.25, 3.75)
cube(snout, -1.5, -1.25, -10.25, 3.0, 2.75, 1.0, "nostril")                 # the moist nose pad
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    n = part(f"nostril{LR}", "snout", (sx * 0.75, -0.25, -10.25), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.75, 0.5, "nostril")
    for k in range(4):                                                     # the whiskers (vibrissae), splayed back
        w = part(f"whisker{LR}{k}", "snout", (sx * (2.0 - 0.1 * k), -0.75 + 0.5 * k, -2.0 - 1.5 * k),
                 (rng.uniform(-0.08, 0.08), sx * (0.55 + 0.12 * k), sx * (0.1 - 0.08 * k)), region="spike")
        ln = [7.0, 8.0, 7.5, 6.0][k]
        cube(w, 0 if sx > 0 else -ln, -0.125, -0.125, ln, 0.25, 0.25, "spike")

jaw = part("jaw", "head", (0, 2.5, -12.0), (0.0, 0, 0), field=True, region="head")
cube(jaw, -3.0, 0.0, -14.0, 6.0, 2.0, 14.5, "skin", {"top": "mouth"})      # the long, slender lower jaw
cube(jaw, -2.25, -0.5, -14.0, 4.5, 0.75, 6.0, "skin", {"top": "mouth"})    # its tip (closes up under the muzzle)
bevel(jaw, -5.5, -1.5, -2.5, 11.0, 4.75, 6.0)                              # the jaw joint
tongue = part("tongue", "jaw", (0, 0.25, -2), field=True, region="head")
cube(tongue, -1.25, -0.25, -11.0, 2.5, 0.75, 11.0, "tongue")
ti = 0
for sx in (-1, 1):                                                         # small, sharp insect-eater's teeth
    for k, zz in enumerate([-27.0, -25.25, -23.5, -21.5]):                # (further back they would be hidden in the cheek)
        ln = [1.25, 1.0, 1.25, 0.75][k]
        tooth("head", f"toothU{ti}", (sx * 2.0, 2.25, zz), ln, rake=0.15, splay=sx * 0.06); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-13.0, -11.0, -9.0, -7.0, -5.0]):
        ln = [1.0, 0.75, 0.75, 0.75, 0.5][k]
        tooth("jaw", f"toothL{ti}", (sx * 2.25, 0.25, zz), ln, up=True, rake=-0.15, splay=-sx * 0.05); ti += 1

# the big, rounded ears (the rig's "crests": they flick back and forth with its mood)
EAR_ROWS = [(-0.25, 2.0, 3.5), (-2.0, 2.5, 5.0), (-4.5, 2.5, 6.0), (-7.0, 2.0, 5.75), (-9.0, 1.5, 4.5), (-10.5, 1.0, 2.75)]
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 4.5, -7.0, -3.5), (-0.30, 0, sx * 0.40), field=True, region="head")
    cube(c, -1.5, -1.0, -2.0, 3.0, 2.0, 4.0)                                # the base of the ear
    for y0, h, d in EAR_ROWS:
        cube(c, -0.375, y0 - h, -d / 2 + 0.5, 0.75, h, d)                  # the thin, rounded flap

# ============================================================== tail: very long and thin - more than half its length
TAIL_W = [9.5, 7.5, 6.25, 5.25, 4.5, 3.75, 3.25, 2.75, 2.25, 1.75]
TAIL_H = [10.0, 7.75, 6.5, 5.5, 4.5, 3.75, 3.25, 2.75, 2.25, 1.75]
TAIL_L = [15.0, 16.0, 16.5, 16.5, 16.5, 16.5, 16.5, 16.5, 16.5, 16.0]
TAIL_R = [-0.16, -0.05, -0.03, -0.02, -0.01, 0.0, 0.0, 0.01, 0.015, 0.02]
prev, pv = "hips", (0, -3.0, 12.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 2:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=4, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    elif w_ >= 2.5:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    else:
        cube(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long and powerful - big haunches, a long foot
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 5.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 1.0, 4.5, 0.75), (6.25, 11.5, 9.0), n=8, m=3)       # the big haunch (a jumper's thigh)
    ellipsoid(th, (sx * 0.5, 11.0, 0.0), (4.25, 5.5, 5.5), n=4, m=3)        # its lower half, down to the knee
    ellipsoid(th, (0, 16, -1.0), (2.5, 2.75, 3.0), n=4, m=2)                # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.5, 1.25), (2.75, 7.5, 3.5), n=6, m=3)               # the calf, high on the shin
    ellipsoid(sh, (0, 12.5, 0.25), (1.4, 3.75, 1.6), n=3, m=2)              # the slim lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.3, 7.75, 1.5), n=5, m=2)                  # the long foot (the metatarsals)
    ellipsoid(mt, (0, 0.5, 0), (1.5, 1.5, 1.75), n=2, m=2)                  # the ankle
    cube(mt, -0.75, -0.5, 0.75, 1.5, 2.0, 1.75)                             # the heel (the calcaneus)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -1.75, 0.75, -2.5, 3.5, 2.25, 4.0)
    # four slender toes: III (the longest, Toe1), IV (outer, Toe2), II (inner, Toe0) and the short V (Toe3)
    for j, tx, yaw, tl in ((1, 0.0, 0.0, 6.0), (2, sx * 1.25, -sx * 0.18, 5.5), (0, -sx * 1.25, sx * 0.18, 5.0),
                           (3, sx * 1.75, -sx * 0.45, 3.0)):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.25), (0, yaw, 0), region="foot", field=(j == 1))
        cube(t1, -0.5, 1.5, -tl * 0.55, 1.0, 1.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 1.0, -tl * 0.5), (0.10, 0, 0), region="foot")
        cube(t2, -0.375, 0.75, -tl * 0.5, 0.75, 1.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.25, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [0.75, 0.5], [0.75, 0.5], 0.3, depth_scale=0.8)

# ============================================================== arms: short, with small, almost human five-fingered hands
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 5.75, 4.5, -44.0), (0.30, 0, -sx * 0.06), field=True, region="arm")
    ellipsoid(ua, (0, 3.25, 0), (2.0, 4.0, 2.25), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.5, 0), (-1.10, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.0, 0), (1.5, 3.5, 1.6), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 6.25, 0), (0.60, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -0.75, 2.5, 1.75, 1.5)
    # II (Finger0), III (the longest, Finger1), IV (Finger2), the short I (the thumb, Finger3) and V (Finger4)
    fingers = [(0, -0.6, 2.5, 0.06), (1, 0.15, 3.0, 0.0), (2, 0.85, 2.5, -0.08), (3, -1.25, 1.5, 0.45), (4, 1.3, 1.5, -0.4)]
    for j, fx, fl, fz in fingers:
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 1.5, -0.25), (0.25, 0, fz * sx), region="arm", field=(j < 4))
        cube(f1, -0.3, 0, -0.3, 0.6, q(fl * 0.55), 0.6)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.15, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.5, q(fl * 0.45)), 0.5)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, max(0.5, q(fl * 0.45)) - 0.15, 0), (0.25, 0, 0), [0.5], [0.5], 0.3)

EYES = [(sx * (EYE_X + 0.25), EYE_Y, EYE_Z) for sx in (-1, 1)]
print("teeth", ti, "eye", EYE_FACE)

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
