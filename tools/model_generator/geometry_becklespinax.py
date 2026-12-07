"""Becklespinax altispinax - geometry on the shared rig (the Metriacanthosaurus' allosauroid frame: the same part names,
identical leg pivots and the same two ridge parts, so every animation, the gait calibration and the ridge display carry
over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale:
Becklespinax.BECKLE_MODEL_SCALE, ~10 blocks long).

"Beckles' spine" (Olshevsky 1991, after Samuel Beckles, who found it): the Early Cretaceous Wealden of Battle, East
Sussex, England (~140 million years ago) - known only from three back vertebrae with very TALL neural spines (once
called "Altispinax", the "high spine"); everything else is drawn after its allosauroid relatives:
 - THE SAIL: a tall, short hump of skin over the spines of the middle of the back - three to four times the height of
   the vertebrae, far taller than the Metriacanthosaurus' low ridge; the old books' "Altispinax" with its sail.
   ridgeFront / ridgeRear: the model raises it in display, and it flushes (<variant>_flush.png)
 - a long, deep allosauroid skull with a low, smooth nasal ridge and small rounded bosses in front of the eyes
 - long, strong three-fingered arms, long legs, small scutes down the neck and the tail"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1964160)          # (Alick Walker named the genus in 1964; ~160 million years old)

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



# ============================================================== torso: deep but narrow chest, lean waist
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1, 1.5), (10.0, 11.0, 12.5), n=8, m=3)              # pelvis & haunches
ellipsoid(hips, (0, -8.25, 2.5), (6.0, 4.75, 11), n=4, m=3, clip=(-99, -6))  # sacrum

body = part("body", "hips", (0, -1.5, -8), (-0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.75, -5), (8.75, 10.0, 8.5), n=7, m=3)              # the lean waist
ellipsoid(body, (0, -2.25, -24), (10.5, 12.75, 15.0), n=9, m=4)           # deep, narrow chest
ellipsoid(body, (0, -10.0, -19), (6.0, 5.0, 19), n=5, m=3, clip=(-99, -8))  # the dorsal muscle line
ellipsoid(body, (0, -4.25, -36), (9.25, 9.75, 7.5), n=7, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -20), field=True, region="body")
ellipsoid(rib, (0, 1.5, -4), (9.5, 7.5, 12.5), n=6, m=3, clip=(-1, 99))   # belly (it breathes)

# ============================================================== neck: S-curved and muscular
neck1 = part("neck1", "body", (0, -3.25, -37.5), (-0.42, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.5), (8.0, 8.75, 8.75), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.25), (-0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (7.25, 8.0, 8.25), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 6.75, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.5), (5.25, 3.0, 6.75), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -9.25), (0.14, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (6.75, 7.5, 7.25), n=6, m=3, axis="z")

# ============================================================== head: long and deep; a midline nasal crest, lacrimal bosses
head = part("head", "neck3", (0, -0.75, -7.25), (0.50, 0, 0), field=True, region="head")
bevel(head, -7.75, -10.25, -18.5, 15.5, 14.0, 19)                             # cranium (narrow: eyes on the sides)
bevel(head, -8.5, -4.0, -14.5, 17, 8.5, 12.5)                                 # jaw muscles / jugal
# the long, DEEP snout: tall and blunt, its top nearly straight (Yangchuanosaurus / Sinraptor in profile)
bevel(head, -6.25, -10.0, -27.0, 12.5, 13.25, 10.5, faces_full={"bottom": "mouth"})  # rear of the snout
bevel(head, -5.75, -9.5, -35.0, 11.5, 12.75, 9.0, faces_full={"bottom": "mouth"})    # mid snout
bevel(head, -5.0, -8.5, -40.0, 10.0, 11.75, 6.0, faces_full={"bottom": "mouth"})     # the blunt snout tip
bevel(head, -4.0, -6.75, -41.0, 8.0, 9.5, 2.0, faces_full={"bottom": "mouth"})       # (its rounded front)
# the NASAL CREST: a low, rugose midline ridge up the snout from behind the nostrils to between the eyes, knobbly along
# its top (keratin-covered: the "bright crest")
for z0, ln, top in ((-28.0, 9.5, -10.0), (-35.25, 7.75, -9.5), (-38.75, 4.0, -8.5)):   # a low, smooth nasal ridge
    cube(head, -1.0, top - 0.75, z0, 2.0, 1.25, ln)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the LACRIMAL BOSS: a rounded, rugose keratin knob in front of and above the eye (no Allosaurus-style horn)
    cube(head, xo(-6.75, 3.0), -11.25, -23.0, 3.0, 1.75, 6.0, "horn")      # a small rounded lacrimal boss
    bevel(head, xo(-8.25, 3.0), -11.0, -17.5, 3.0, 3.0, 6.0)                 # the heavy brow (postorbital) over the eye
    cube(head, xo(-8.0, 2.0), -12.25, -16.75, 2.0, 1.5, 3.5, "horn")         # its little rugose boss
    cube(head, xo(-8.5, 1.5), -7.5, -12.0, 1.5, 3.0, 2.5)                     # postorbital bar behind the eye
    bevel(head, xo(-9.0, 2.5), -2.75, -15.0, 2.5, 5.0, 8.5)                   # big jugal (cheek) under the eye
    cube(head, xo(-6.5, 1.0), -5.5, -34.0, 1.0, 2.5, 18)                      # upper lip bulge
    cube(head, xo(-6.5, 0.75), -8.5, -28.5, 0.75, 4.0, 7.0)                   # the antorbital hollow's rim
    cube(head, xo(-7.9, 0.5), -7.0, -16.0, 0.5, 2.75, 3.25, "eye")           # eye, on the side of the head
    cube(head, xo(-8.25, 1.5), -4.25, -16.25, 1.5, 0.75, 3.75)                # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 4.85, -6.0, -38.25), field=True, region="head")   # (on the side of the deep snout)
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.25, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 7.93, -9.5, -14.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (empty: the horns are fixed)

jaw = part("jaw", "head", (0, 2.5, -13.5), (0.12, 0, 0), field=True, region="head")
cube(jaw, -5.25, 0.25, -26.0, 10.5, 4.0, 27.0, "skin", {"top": "mouth"})
bevel(jaw, -4.75, 3.0, -25.5, 9.5, 3.75, 24.5)        # slender dentary
bevel(jaw, -7.25, -1.0, -3.0, 14.5, 7.5, 8.5)         # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -5.75 if sx < 0 else 4.75, 0.75, -25.0, 1.0, 3.25, 22)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.75, -0.5, -21.0, 5.5, 1.25, 21.5, "tongue")

def blade(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """Thin, serrated, blade-like tooth: narrow side to side, long front to back, curving back to a point."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.06, 0.06), splay), region="tooth")
    widths = [0.75, 0.75, 0.5, 0.25] if length >= 3.0 else [0.75, 0.5, 0.25]
    fr = [0.34, 0.28, 0.22, 0.16][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.7)

ti = 0
for sx in (-1, 1):
    zs = [-38.0, -35.75, -33.5, -31.25, -29.0, -26.75, -24.5, -22.25, -20.0, -17.75]
    for k, zz in enumerate(zs):
        ln = [3.5, 4.0, 4.25, 4.0, 3.75, 3.5, 3.25, 2.75, 2.5, 2.0][k] * rng.uniform(0.92, 1.08)
        tooth_x = 4.0 if zz < -35 else 4.75
        blade("head", f"toothU{ti}", (sx * tooth_x, 2.25, zz), ln, rake=0.22 + rng.uniform(-0.04, 0.04),
              splay=sx * 0.06); ti += 1
for xx in (-2.75, -1.0, 1.0, 2.75):                                            # premaxillary teeth
    blade("head", f"toothU{ti}", (xx, 2.0, -39.5), 3.0, rake=0.3); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-23.5, -21.25, -19.0, -16.75, -14.5, -12.25, -10.0, -7.75, -5.5]):
        ln = [3.25, 3.75, 3.5, 3.25, 3.0, 2.75, 2.5, 2.0, 1.75][k] * rng.uniform(0.92, 1.08)
        blade("jaw", f"toothL{ti}", (sx * 4.25, 0.6, zz), ln, up=True, rake=-0.2 + rng.uniform(-0.04, 0.04),
              splay=-sx * 0.06); ti += 1
for xx in (-2.5, -0.85, 0.85, 2.5):
    blade("jaw", f"toothL{ti}", (xx, 0.6, -25.25), 2.5, up=True, rake=-0.3); ti += 1

# ============================================================== tail (10 segments, long and tapering)
TAIL_W = [15.5, 13.5, 11.75, 10.0, 8.5, 7.0, 5.75, 4.5, 3.5, 2.5]
TAIL_H = [16.0, 14.0, 12.25, 10.5, 9.0, 7.5, 6.0, 4.75, 3.5, 2.5]
TAIL_L = [12.5, 12.5, 12, 12, 11.5, 11.5, 11, 10.5, 10, 9.5]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.03, 0.04, 0.05, 0.06, 0.08]
prev, pv = "hips", (0, -3, 11)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 5:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.5), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots as the others; long and powerful)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 10.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 5, -0.5), (7.25, 14.0, 10.0), n=8, m=3)        # drumstick
    ellipsoid(th, (0, 16, -1.5), (4.75, 4.25, 6.0), n=4, m=3)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6, 0.75), (4.75, 9.75, 5.75), n=6, m=3)
    ellipsoid(sh, (0, 13, 0.25), (3.75, 4.0, 4.25), n=4, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 5.5, 0), (3.5, 8, 3.75), n=5, m=3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.75, 0, -5.25, 9.5, 3.5, 9.5)
    for j, (tx, ty) in enumerate(((-3.0, 0.28), (0, 0), (3.0, -0.28))):
        tl = 7.25 if j == 1 else 6.25
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.5), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.625, 0, -tl * 0.55, 3.25, 3.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.375, 0.25, -tl * 0.5, 2.75, 2.25, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.25], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.75), (1.1, 0, 0), [1.25, 1.0], [0.75, 0.5], 0.4)

# ============================================================== arms: long and strong, three big hooked claws
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 8.0, 7.0, -33.0), (0.40, 0, -sx * 0.16), field=True, region="arm")
    ellipsoid(ua, (0, 4.75, 0), (2.5, 6.0, 2.75), n=5, m=2)                 # a muscular upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 10.0, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.5, 0), (2.0, 4.5, 2.25), n=5, m=2)
    # the hand held palm-in (Allosaurus could not turn its palms down): turned a little toward the body
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 7.5, 0), (0.30, sx * 0.35, 0), field=True, region="arm")
    cube(hd, -1.75, 0, -1.5, 3.5, 2.5, 3.0)
    fingers = [(-1.125, 3.25, 0.18, (2.75, 2.25, 1.5), (1.5, 1.0, 0.5)),     # the thumb: short, the biggest claw
               (0.0, 5.0, 0.0, (2.25, 1.75, 1.25), (1.25, 0.75, 0.5)),
               (1.125, 4.25, -0.14, (1.75, 1.5, 1.0), (1.0, 0.75, 0.5))]
    for j, (fx, fl, fz, cl, cw) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.25, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.3, 0, 0),
                   list(cl), list(cw), 0.42)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)


# ============================================================== THE BACK RIDGE: the "moderately tall" neural spines
# In hips coordinates (Z along the back, front = -; up = -y). Skin over spines ~1.5x the height of the vertebrae: low
# over the shoulders, a hump highest over the back of the ribcage and the hips, then falling away down the root of the
# tail (the tail parts carry that bit). Built into two parts of its own - ridgeFront (on the body) and ridgeRear (on
# the hips), pivoted on the line of the back - which the model raises (stretches up from the root) in display.
BODY_RX = -0.07
SAIL_Z0, SAIL_Z1 = -38.0, 8.0
SAIL_PEAK = 15.0
SPINE_STEP = 3.0
SINK = 2.0                    # how far each column runs down into the back (hides the root when the ridge is raised)

def sail_height(Z):
    """Height of the ridge above the back at hips-z Z: a hump peaking over the back of the ribcage / the hips."""
    if Z < SAIL_Z0 or Z > SAIL_Z1:
        return 0.0
    w = 13.0 if Z < -14.0 else 11.0
    return 1.25 + (SAIL_PEAK - 1.25) * math.exp(-((Z + 14.0) / w) ** 2)   # a tall hump over the middle of the back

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
    """y (hips coordinates) of the top of the back (the hide, not the ridge) at hips-z Z."""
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
    """The ridge's root line (hips y at hips-z Z): build.py's sail painter measures the height up the ridge from it."""
    import numpy as _np
    return _np.interp(Z, _SR_Z, _SR_Y)

# the two ridge parts, pivoted on the back line (body / hips coordinates)
_FZ = -24.0
_fy, _fz = _hips_to_body(back_top(_FZ), _FZ)
ridgeF = part("ridgeFront", "body", (0, q(_fy), q(_fz)), field=True, region="body")
ridgeR = part("ridgeRear", "hips", (0, q(back_top(2.0)), 2.0), field=True, region="body")

def sail_cube(Z, h, width, depth, mat):
    """One column of the ridge at hips-z Z (centre), h tall above the back: in the front or the rear ridge part."""
    root = back_top(Z)
    top = root - h
    if Z < -7.0:
        y0, zc = _hips_to_body(top, Z)
        y1, _ = _hips_to_body(root + SINK, Z)
        px, py, pz = ridgeF["pivot"]
        cube(ridgeF, -width / 2, y0 - py, zc - depth / 2 - pz, width, q(y1 - y0), depth, mat)
    else:
        px, py, pz = ridgeR["pivot"]
        cube(ridgeR, -width / 2, top - py, Z - depth / 2 - pz, width, q(root + SINK - top), depth, mat)

Z = SAIL_Z0 + 1.0
while Z < SAIL_Z1 - 0.5:
    sail_cube(Z, q(sail_height(Z)), 1.25, 2.0, "sail")                    # the skin over the spines (a thick hump)
    Z += 2.0
Z = SAIL_Z0 + 1.5
while Z < SAIL_Z1 - 0.5:
    h = q(sail_height(Z))
    sail_cube(Z, q(h + 0.5), 1.75, 1.0, "sailrib")                         # the tall neural spines
    sail_cube(Z, q(h * 0.55), 2.5, 1.75, "sailrib")                        # broad at the root (a muscular hump)
    Z += SPINE_STEP
SAIL_TOP0 = back_top(-5.0)

# the ridge runs on down the root of the tail, lower and lower (with its spines)
for i in range(3):
    t = BYNAME[f"tail{i + 1}"]
    fin = q(max(1.0, 2.75 - 0.75 * i))
    top = surface_top(t, TAIL_L[i] * 0.5, 0.0)
    for k in range(int(TAIL_L[i] // 2)):
        zz = 0.25 + k * 2.0
        cube(t, -0.625, top - fin + 0.75, zz, 1.25, fin + 0.75, 2.0, "sail")
    for k in range(int(TAIL_L[i] // 3)):
        cube(t, -0.875, top - fin, 1.0 + k * 3.0, 1.75, fin + 1.25, 1.0, "sailrib")

# ============================================================== small bony scutes down the neck and the tail tip
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, xs, base, height, tilt, group, lift=0.75):
    """xs: (x offset, size scale). Each scute sits on the part's own top surface at its x / z."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.1, 0.1); z = zz + rng.uniform(-0.25, 0.25)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, (-0.3 if xx < -0.5 else 0.3 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-8, -1, 2.5), [(0, 0.8)], 1.75, 1.75, -0.35, "neck")
scute_row("neck2", frange(-10, -1, 2.5), [(0, 0.9)], 1.75, 2.0, -0.35, "neck")
scute_row("neck1", frange(-11, -1, 2.5), [(0, 1.0)], 2.0, 2.25, -0.35, "neck")
for n in range(4, 10):                                                          # (tail1-3 carry the ridge)
    l = TAIL_L[n - 1]
    scale = max(0.45, 1.0 - (n - 1) * 0.07)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 1.75 * scale, 2.0 * scale, -0.45, "tail", lift=0.5)

EYES = [(sx * 7.65, -5.625, -14.375) for sx in (-1, 1)]
print("scutes", oi, "teeth", ti)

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
RECIPE = "geometry_metriacanthosaurus"   # its relative's painter: the sail and spines (spinosaurus_sail), the flush overlay
# Its schemes: Wealden (the Sussex river-plain: brown with a rust-and-cream sail), Altispinax (the old books' look:
# a green-grey "lizard" with a dark-barred sail), Sunback (the basker: sandy with an orange sail banded black), Battle
# (dark slate with a blood-red sail) and Weald Clay (pale grey-brown, the sail spotted).
SKINS = {
    "wealden":    dict(base=(120, 96, 68), stripe=(52, 40, 28), belly=(206, 188, 150), accent=(98, 78, 54),
                       spike_l=(164, 144, 110), spike_d=(54, 42, 30), claw0=(24, 22, 18), claw1=(104, 94, 78),
                       ring=(46, 36, 26), iris=((240, 192, 60), (170, 100, 20)), stripe_amt=0.8, blotch_amt=0.5,
                       dorsal_stripes=True, eye_glow=110, horn=((168, 92, 56), (110, 56, 34)), face=(146, 96, 66),
                       sail=((120, 96, 68), (190, 110, 60), (226, 210, 176)), sail_bands=(70, 44, 28), sail_spots=False,
                       rib=((220, 204, 170), (96, 70, 46)), flush=(226, 70, 40)),
    "altispinax": dict(base=(96, 110, 88), stripe=(40, 48, 36), belly=(190, 192, 160), accent=(78, 92, 70),
                       spike_l=(150, 160, 134), spike_d=(40, 46, 34), claw0=(20, 20, 18), claw1=(94, 96, 82),
                       ring=(34, 40, 30), iris=((226, 208, 80), (150, 124, 30)), stripe_amt=0.85, blotch_amt=0.55,
                       dorsal_stripes=True, eye_glow=110, horn=((120, 130, 100), (70, 78, 56)), face=(104, 116, 92),
                       sail=((96, 110, 88), (120, 128, 96), (60, 66, 48)), sail_bands=(36, 42, 30), sail_spots=False,
                       rib=((200, 204, 176), (70, 76, 58)), flush=(200, 80, 50)),
    "sunback":    dict(base=(186, 150, 98), stripe=(84, 56, 32), belly=(232, 214, 176), accent=(160, 124, 76),
                       spike_l=(212, 186, 140), spike_d=(80, 54, 30), claw0=(26, 22, 18), claw1=(114, 98, 76),
                       ring=(80, 54, 32), iris=((248, 196, 64), (180, 100, 20)), stripe_amt=0.7, blotch_amt=0.6,
                       dorsal_stripes=True, eye_glow=110, horn=((226, 120, 44), (160, 70, 24)), face=(196, 128, 74),
                       sail=((186, 150, 98), (240, 140, 44), (40, 30, 24)), sail_bands=(36, 28, 22), sail_spots=False,
                       rib=((244, 226, 186), (120, 74, 36)), flush=(255, 100, 30)),
    "battle":     dict(base=(70, 72, 80), stripe=(26, 26, 30), belly=(168, 164, 158), accent=(56, 58, 66),
                       spike_l=(140, 140, 146), spike_d=(28, 28, 32), claw0=(16, 16, 18), claw1=(90, 90, 94),
                       ring=(24, 24, 28), iris=((250, 180, 50), (190, 80, 14)), stripe_amt=0.9, blotch_amt=0.4,
                       dorsal_stripes=True, scars=True, eye_glow=130, horn=((160, 40, 34), (90, 20, 18)), face=(110, 60, 56),
                       sail=((70, 72, 80), (176, 36, 30), (60, 16, 16)), sail_bands=(28, 28, 32), sail_spots=False,
                       rib=((190, 184, 178), (52, 50, 54)), flush=(240, 40, 36)),
    "weald_clay": dict(base=(160, 148, 130), stripe=(88, 76, 62), belly=(226, 220, 204), accent=(134, 122, 106),
                       spike_l=(204, 194, 176), spike_d=(84, 72, 58), claw0=(26, 24, 20), claw1=(114, 104, 90),
                       ring=(76, 64, 52), iris=((234, 204, 84), (160, 118, 30)), stripe_amt=0.55, blotch_amt=0.95,
                       spots=True, eye_glow=110, horn=((176, 124, 94), (112, 74, 52)), face=(160, 130, 106),
                       sail=((160, 148, 130), (178, 136, 104), (96, 74, 58)), sail_bands=(92, 78, 64), sail_spots=True,
                       rib=((236, 228, 210), (124, 106, 86)), flush=(224, 84, 56)),
}
