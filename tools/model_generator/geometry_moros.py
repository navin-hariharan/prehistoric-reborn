"""Moros intrepidus - geometry on the shared rig (the Guanlong's small-tyrannosauroid frame: the same part names and
identical leg pivots, so every animation and the gait calibration carry over). Minecraft model space: y down, front = -z,
1 unit = 1/16 block (before the renderer's model scale: Moros.MOROS_MODEL_SCALE makes it ~3.4 blocks from snout to tail
tip, the hips ~1 block up).

The "harbinger of doom" (Zanno et al. 2019, Communications Biology: the Cenomanian Mussentuchit Member of the Cedar
Mountain Formation, Utah, ~96 million years ago), a small early tyrannosauroid - ~3 m long and ~78 kg, built to run:
 - LONG, slender runner's legs: the shin and the metatarsus as long as the thigh (its fossil is a hind leg); a light,
   narrow body slung between them, a short body and a long, thin tail held out straight as a counterweight
 - a long, fairly low TYRANNOSAUR skull (as the films and Jurassic World Evolution draw it): deeper and blunter at the
   tip than the Guanlong's, the D-shaped front teeth, rough (rugose) nasal bones in two low ridges down the snout instead
   of a crest, a small horn-like boss in front of each eye (the lacrimal, as on its big relatives) and a heavy brow
 - SHORT arms with two big fingers and a vestigial third (the tyrannosaur trend already under way)
 - scaly (Jurassic World Dominion's look); the filament coat (group "feather") is drawn only on the feathered coat"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(201996)        # (Zanno et al. 2019; ~96 million years)

# Built on a 1/4-unit grid and painted at 4 texture pixels per unit (like the Indominus and the T. rex).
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
    p["cubes"].append(dict(x=x, y=y, z=z, w=w, h=h, d=d, mat=mat, faces=faces or {}))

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
    """Voxel ellipsoid centred at c with radii r: n slabs along `axis` (thinner toward the poles), each slab the
    union of m rectangles approximating its elliptical cross-section. The rectangles of a slab get slightly
    different heights so that no two exposed faces are ever coplanar (no z-fighting). clip=(lo, hi) keeps only
    the part of the ellipsoid between those two values of the slab axis."""
    ax = "xyz".index(axis)
    o0, o1 = [i for i in range(3) if i != ax]
    cols = [[] for _ in range(m)]                   # per rectangle: [lo, hi, hA, hB] runs along the slab axis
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
                run[-1][1] = s1                     # same size as the slab below: one taller box, no shared faces
            else:
                run.append([s0, s1, hA, hB])
    for j in range(m):
        e = LIFT.get(m, (0.0,) * m)[j]
        for lo, hi, hA, hB in cols[j]:
            pos, size = [0.0] * 3, [0.0] * 3
            pos[ax], size[ax] = lo - e, hi - lo + 2 * e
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

def tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0, twist=0.25):
    t = part(name, parent, pivot, (rake, rng.uniform(-twist, twist), splay), region="tooth")
    widths = [1.25, 1.0, 0.5] if length >= 3.0 else [1.0, 0.5]
    fr = [0.42, 0.33, 0.25][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def surface_x(p, y, z):
    """Outermost +x surface of a part's cubes along the line (y, z) (to seat the eyes on the dome)."""
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0


def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def scute(parent, name, pivot, rot, base, height, group, length=None):
    """Crocodilian osteoderm: a keeled bony plate (two steps) growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    ln = length or base * 1.2
    b2 = max(0.5, q(base * 0.5))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.5))
    cube(s, -base / 2, -h1, -ln / 2, base, h1 + 0.5, ln, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.25, -ln * 0.35, b2, h2, ln * 0.7, "scute")
    return s



# ============================================================== torso: light and narrow, a small runner's build
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.5), (6.5, 7.75, 9.0), n=8, m=3)                 # pelvis & haunches
ellipsoid(hips, (0, -6.25, 2.0), (3.75, 3.25, 8.0), n=4, m=3, clip=(-99, -4.5))   # sacrum

body = part("body", "hips", (0, -1.5, -7), (-0.08, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.25, -4), (5.75, 6.75, 6.5), n=7, m=3)               # the slim waist
ellipsoid(body, (0, -1.75, -16.5), (6.75, 8.25, 10.5), n=8, m=3)           # light, narrow chest
ellipsoid(body, (0, -6.75, -14), (3.75, 3.25, 13), n=5, m=3, clip=(-99, -5.5))  # the dorsal muscle line
ellipsoid(body, (0, -3.25, -25.5), (5.75, 6.25, 5.5), n=6, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 4.5, -15), field=True, region="body")
ellipsoid(rib, (0, 0.75, -3), (6.0, 5.0, 9.0), n=6, m=3, clip=(-1, 99))    # belly (it breathes)

# ============================================================== neck: slender, S-curved
neck1 = part("neck1", "body", (0, -3.0, -27.0), (-0.46, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.25), (4.75, 5.25, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -7.25), (-0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.0), (4.25, 4.75, 6.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 4.25, -3.25), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.0), (3.25, 2.0, 5.0), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -7.25), (0.16, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.25), (4.0, 4.5, 5.5), n=6, m=3, axis="z")

# ============================================================== head: a tyrannosaur's - long, deep at the blunt tip, no crest
head = part("head", "neck3", (0, -0.5, -5.75), (0.50, 0, 0), field=True, region="head")
bevel(head, -4.75, -6.75, -12.5, 9.5, 9.5, 13.0)                               # cranium
bevel(head, -5.25, -3.0, -10.5, 10.5, 6.0, 9.0)                                # jaw muscles / jugal
# a long snout, tapering a little toward the deep, blunt tip
bevel(head, -3.75, -5.75, -21.5, 7.5, 7.5, 10.0, faces_full={"bottom": "mouth"})   # rear of the snout
bevel(head, -3.5, -5.5, -28.5, 7.0, 7.0, 7.5, faces_full={"bottom": "mouth"})      # mid snout (deeper)
bevel(head, -3.0, -5.25, -34.0, 6.0, 6.75, 6.0, faces_full={"bottom": "mouth"})    # the deep, blunt snout tip (premaxilla)
EYE_X, EYE_Y, EYE_Z = 4.75, -4.0, -9.75                                         # (the eye's centre, its outer face)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    bevel(head, xo(-5.25, 2.25), -7.75, -14.0, 2.25, 1.75, 5.75)               # the brow over the eye (no horn)
    cube(head, xo(-5.25, 1.25), -5.5, -7.0, 1.25, 3.0, 2.0)                    # postorbital bar behind the eye
    bevel(head, xo(-5.75, 2.0), -1.5, -10.75, 2.0, 3.5, 6.5)                   # jugal (cheek) under the eye
    cube(head, xo(-EYE_X - 0.25, 0.5), EYE_Y - 1.375, EYE_Z - 1.625, 0.5, 2.75, 3.25, "eye")   # a big eye on the side
    cube(head, xo(-EYE_X - 0.5, 1.25), EYE_Y + 1.375, EYE_Z - 1.875, 1.25, 0.75, 3.75)       # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 2.0, -3.25, -32.75), field=True, region="head")
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.28), EYE_Y - 3.875, EYE_Z), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.0, -7.0, -2.0), field=True, region="spike")     # (empty: no crest; keeps the rig)

# THE NASAL RIDGES: no crest - two low ridges of rough bone down the top of the snout (the tyrannosaurs' rugose nasals),
# and a small boss in front of each eye (the lacrimal "horn"). Painted as the head ("rug" cubes keep the skin material).
for sx in (-1, 1):
    for zz, ln, hh, top in ((-32.5, 3.0, 0.5, -5.25), (-28.25, 3.75, 0.75, -5.5), (-24.25, 3.75, 1.0, -5.75), (-20.25, 3.75, 0.75, -5.75),
                            (-16.25, 3.5, 0.5, -6.75)):
        cube(head, sx * 1.125 - 0.75, top - hh, zz, 1.5, hh + 0.75, ln)
    bevel(head, (-4.0 if sx < 0 else 1.75), -8.5, -15.75, 2.25, 3.0, 3.0)           # the lacrimal boss
# the lower jaw: slender
jaw = part("jaw", "head", (0, 2.0, -9.5), (0.10, 0, 0), field=True, region="head")
cube(jaw, -3.0, 0.0, -24.75, 6.0, 2.75, 25.5, "skin", {"top": "mouth"})
bevel(jaw, -2.75, 2.0, -24.5, 5.5, 2.5, 12.5)         # the front of the dentary
bevel(jaw, -3.25, 2.0, -12.5, 6.5, 3.0, 12.0)         # the back half
bevel(jaw, -5.0, -1.0, -2.5, 10.0, 5.5, 6.5)          # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -3.25 if sx < 0 else 2.25, 0.5, -23.5, 1.0, 2.25, 21.5)
tongue = part("tongue", "jaw", (0, 0, -2.5), field=True, region="head")
cube(tongue, -1.5, -0.5, -20.5, 3.0, 1.0, 21.0, "tongue")

def blade(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """Small, recurved, serrated tooth: narrow side to side, curving back to a point."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.06, 0.06), splay), region="tooth")
    widths = [0.75, 0.5, 0.25]
    fr = [0.4, 0.33, 0.27]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.6)

def incisor(parent, name, pivot, length, up=False, rake=0.0):
    """A tyrannosauroid front tooth: D-shaped in section - stout and rounded (here: square-ish), straight."""
    t = part(name, parent, pivot, (rake, 0, 0), region="tooth")
    taper(t, [1.0, 0.75, 0.5], [max(0.5, q(length * f)) for f in (0.45, 0.33, 0.22)], "tooth", sign=-1 if up else 1)

ti = 0
for sx in (-1, 1):                                                            # the maxillary row
    zs = [-30.5, -28.5, -26.5, -24.5, -22.5, -20.5, -18.5, -16.5]
    for k, zz in enumerate(zs):
        ln = [2.25, 2.75, 2.75, 2.5, 2.25, 2.0, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        tx = 2.25 if zz < -28 else 2.75 if zz < -21 else 3.0
        blade("head", f"toothU{ti}", (sx * tx, 1.5, zz), ln, rake=0.26 + rng.uniform(-0.04, 0.04), splay=sx * 0.06); ti += 1
for xx in (-1.6, -0.55, 0.55, 1.6):                                          # the D-shaped premaxillary teeth
    incisor("head", f"toothU{ti}", (xx, 1.5, -33.25), 2.0, rake=0.12); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-21.5, -19.5, -17.5, -15.5, -13.5, -11.5, -9.5]):
        ln = [2.0, 2.25, 2.25, 2.0, 1.75, 1.75, 1.5][k] * rng.uniform(0.92, 1.08)
        blade("jaw", f"toothL{ti}", (sx * (1.9 if zz < -19 else 2.25), 0.5, zz), ln, up=True, rake=-0.24 + rng.uniform(-0.04, 0.04),
              splay=-sx * 0.06); ti += 1
for xx in (-1.3, -0.45, 0.45, 1.3):
    incisor("jaw", f"toothL{ti}", (xx, 0.5, -24.0), 1.5, up=True, rake=-0.15); ti += 1

# ============================================================== tail (10 segments): long and slender
TAIL_W = [9.5, 8.25, 7.0, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25, 1.75]
TAIL_H = [10.5, 9.0, 7.75, 6.5, 5.5, 4.5, 3.75, 3.0, 2.5, 1.75]
TAIL_L = [10, 10, 9.75, 9.5, 9.25, 9, 8.75, 8.5, 8.0, 7.5]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.02, 0.03, 0.04, 0.05, 0.06]
prev, pv = "hips", (0, -2.5, 9.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 5:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 2.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots as the others; long and slim)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 7.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.5), (4.25, 11.5, 6.5), n=8, m=3)      # drumstick
    ellipsoid(th, (0, 16, -1.25), (3.25, 3.25, 4.0), n=4, m=3)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (2.75, 9.75, 3.25), n=6, m=3)              # a long, slim shin
    ellipsoid(sh, (0, 13.5, 0.25), (2.0, 3.0, 2.5), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.75, 7.75, 2.0), n=5, m=2)                 # a long metatarsus (a runner's)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.0, 0, -3.75, 6.0, 3.0, 6.75)
    for j, (tx, ty) in enumerate(((-2.0, 0.26), (0, 0), (2.0, -0.26))):
        tl = 6.5 if j == 1 else 5.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.5), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.0, 0.25, -tl * 0.55, 2.0, 2.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.875, 0.25, -tl * 0.5, 1.75, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.5, 1.25, 1.0], [1.0, 0.75, 0.5], 0.32, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 1.75), (1.1, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.4)

# ============================================================== arms: SHORT, two big fingers and a vestigial third
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 5.0, 5.0, -24.0), (0.40, 0, -sx * 0.16), field=True, region="arm")
    ellipsoid(ua, (0, 3.0, 0), (1.5, 3.75, 1.75), n=4, m=2)                 # a short upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.5, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.25, 0), (1.25, 2.75, 1.4), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 4.5, 0), (0.30, sx * 0.35, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -1.0, 2.5, 2.0, 2.0)
    fingers = [(-0.75, 3.25, 0.18, (2.0, 1.5, 1.0), (1.0, 0.75, 0.5)),       # digit I: a hooked thumb claw
               (0.5, 4.0, 0.0, (1.75, 1.5, 1.0), (1.0, 0.75, 0.5)),          # digit II: the longest finger
               (1.0, 1.5, -0.3, (0.75,), (0.5,))]                             # digit III: a vestigial nub
    for j, (fx, fl, fz, cl, cw) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 1.75, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.3, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.35, 0, 0),
                   list(cl), list(cw), 0.45)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth finger: empty, keeps the rig)

# ============================================================== the protofeather coat (group "feather", every skin)
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

fi = 0
def feather(parent, name, pivot, rot, width, length):
    """A tuft of simple filaments: a flat, tapering wisp growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="spike", group="feather")
    l1 = max(0.5, q(length * 0.6)); l2 = max(0.5, q(length * 0.45))
    w2 = max(0.25, q(width * 0.55))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.25, -0.25, w2, l2, 0.5, "feather")

def coat(parent, zs, xs, width, length, tilt, splay=0.0, jitter=0.12, lift=0.5):
    """Rows of tufts rooted on the top surface: xs = list of (x, scale); each lies back (tilt) and out (splay)."""
    global fi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            x = xx + rng.uniform(-0.2, 0.2); z = zz + rng.uniform(-0.25, 0.25)
            y = surface_top(p, z, x) + lift
            feather(parent, f"feather{fi}", (x, y, z), (tilt + rng.uniform(-jitter, jitter), rng.uniform(-0.1, 0.1),
                    side * splay + rng.uniform(-0.08, 0.08)), q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))
            fi += 1

# a short mane down the back of the neck, a low crest of filaments along the back and the tail, wisps on the forearms
for nk, ln in (("neck3", 0.8), ("neck2", 0.9), ("neck1", 1.0)):
    coat(nk, frange(-6.5, 0.5, 2.25), [(0, 1.0), (-1.25, 0.75), (1.25, 0.75)], 2.0, 4.5 * ln, -1.35, 0.12)
coat("body", frange(-27.0, -3.0, 3.0), [(0, 1.0), (-3.0, 0.85), (3.0, 0.85)], 2.25, 5.5, -1.3, 0.8)
coat("hips", frange(-6.0, 9.0, 3.0), [(0, 1.0), (-3.0, 0.85), (3.0, 0.85)], 2.25, 5.0, -1.3, 0.8)
for n in range(1, 9):
    l = TAIL_L[n - 1]
    sc = max(0.5, 1.0 - (n - 1) * 0.07)
    coat(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, sc)], 2.0, 4.5, -1.35)
for sx, nm in ((1, "left"), (-1, "right")):
    fa = BYNAME[f"{nm}Forearm"]
    for k, yy in enumerate((1.0, 2.5, 4.0)):
        feather(f"{nm}Forearm", f"feather{fi}", (0, yy, 1.25), (-2.3 + 0.1 * k, 0, sx * 0.15), 1.25, 2.75 - 0.25 * k)
        fi += 1

EYES = [(sx * (EYE_X - 0.05), EYE_Y, EYE_Z) for sx in (-1, 1)]
print("feathers", fi, "teeth", ti)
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



# ============================================================== painting (tools/new_species)
RECIPE = "geometry_tarbosaurus"      # the tyrannosaurs' painter (the T. rex's scales, stripes, eyes, teeth)
# Its coats: the Dominion look (pale grey-tan with dark tiger stripes down the back), the Evolution 2 look, natural
# schemes, and the shaggy-coated one; every hatchling wears the spotted juvenile coat. The last two are sex-specific
# (as the T. rex's ids 3 / 4).
_B = dict(claw0=(24, 20, 16), claw1=(96, 84, 68), eye_glow=110)
SKINS = {
    "dominion":  dict(_B, base=(150, 140, 120), stripe=(44, 40, 36), belly=(206, 198, 180), accent=(112, 102, 88),
                      ring=(40, 36, 30), iris=((240, 196, 74), (170, 100, 24)), stripe_amt=0.95, blotch_amt=0.35),
    "evolution": dict(_B, base=(118, 92, 62), stripe=(150, 60, 30), belly=(204, 178, 132), accent=(96, 74, 48),
                      ring=(52, 36, 24), iris=((246, 176, 52), (176, 80, 14)), stripe_amt=0.8, blotch_amt=0.5),
    "feathered": dict(_B, base=(128, 104, 74), stripe=(62, 46, 30), belly=(204, 186, 150), accent=(106, 84, 58),
                      ring=(54, 40, 26), iris=((236, 188, 72), (160, 92, 22)), stripe_amt=0.6, blotch_amt=0.5,
                      feather=((150, 120, 84), (70, 52, 34))),
    "harbinger": dict(_B, base=(70, 64, 60), stripe=(150, 40, 30), belly=(140, 128, 112), accent=(56, 50, 46),
                      ring=(24, 20, 18), iris=((252, 170, 44), (180, 70, 12)), stripe_amt=0.9, blotch_amt=0.4, scars=True),
    "mussentuchit": dict(_B, base=(184, 158, 112), stripe=(120, 92, 60), belly=(226, 210, 172), accent=(160, 132, 92),
                      ring=(92, 70, 44), iris=((244, 200, 84), (166, 100, 26)), stripe_amt=0.55, blotch_amt=0.6, spots=True),
    "juvenile":  dict(_B, base=(170, 150, 116), stripe=(84, 70, 50), belly=(222, 210, 180), accent=(72, 58, 40),
                      claw0=(40, 34, 26), claw1=(130, 114, 90), ring=(70, 54, 36), iris=((248, 206, 92), (170, 104, 30)),
                      stripe_amt=0.35, blotch_amt=0.95, spots=True),
}
for _v in SKINS.values():
    _v.setdefault("spike_l", _v["base"]); _v.setdefault("spike_d", _v["stripe"])
