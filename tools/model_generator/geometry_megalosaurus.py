"""Megalosaurus bucklandii - geometry on the shared rig (the Allosaurus' frame: the same part names, identical leg pivots,
so every animation and the gait calibration carry over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's model scale: Megalosaurus.MEGALO_MODEL_SCALE makes it ~9 blocks from snout to tail tip).

The first dinosaur ever named (William Buckland, 1824: the "great lizard" from the Stonesfield Slate of Oxfordshire,
Middle Jurassic, ~166 million years ago), a 6-7 m megalosaurid - heavier-set and lower-slung than the Allosaurus:
 - a long, LOW skull - no lacrimal horns, only a rough brow ridge over the eye - with a long row of blade teeth, the
   front of the upper jaw a little down-turned; a heavier, thicker neck
 - a deep, BROAD chest and a thick, heavy tail (a powerfully built animal)
 - SHORT, very robust arms - the megalosaurids' hallmark - with a huge hooked thumb claw and two smaller fingers
 - long, strong legs; a low midline row of small rounded scales (not the Allosaurus' bony scutes) down the back"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1824)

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
ellipsoid(body, (0, -2.75, -5), (9.75, 10.25, 8.5), n=7, m=3)             # a heavier waist
ellipsoid(body, (0, -2.25, -24), (11.75, 12.75, 15.0), n=9, m=4)          # deep, BROAD chest
ellipsoid(body, (0, -10.0, -19), (6.0, 5.0, 19), n=5, m=3, clip=(-99, -8))  # the dorsal muscle line
ellipsoid(body, (0, -4.25, -36), (9.25, 9.75, 7.5), n=7, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -20), field=True, region="body")
ellipsoid(rib, (0, 1.5, -4), (9.5, 7.5, 12.5), n=6, m=3, clip=(-1, 99))   # belly (it breathes)

# ============================================================== neck: S-curved and muscular
neck1 = part("neck1", "body", (0, -3.25, -37.5), (-0.42, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.5), (8.75, 9.25, 8.75), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.25), (-0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (8.0, 8.5, 8.25), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 6.75, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.5), (5.25, 3.0, 6.75), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -9.25), (0.14, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (6.75, 7.5, 7.25), n=6, m=3, axis="z")

# ============================================================== head: long and LOW; no horns, a rough brow
head = part("head", "neck3", (0, -0.75, -7.25), (0.52, 0, 0), field=True, region="head")
bevel(head, -7.75, -9.75, -18.5, 15.5, 13.5, 19)                              # cranium (narrow: eyes on the sides)
bevel(head, -8.5, -4.0, -14.5, 17, 8.5, 12.5)                                 # jaw muscles / jugal
# the long snout tapers down to the tip in three steps (the Allosaurus' wedge-shaped skull in profile)
bevel(head, -6.0, -8.25, -27.0, 12.0, 11.5, 10.5, faces_full={"bottom": "mouth"})   # rear of the snout (low)
bevel(head, -5.5, -7.25, -35.0, 11.0, 10.5, 9.0, faces_full={"bottom": "mouth"})    # mid snout
bevel(head, -4.5, -6.5, -41.0, 9.0, 10.25, 7.0, faces_full={"bottom": "mouth"})     # snout tip, a little down-turned
for sx in (-1, 1):                                                            # the paired NASAL RIDGES
    for z0, ln, top in ((-28.0, 11.5, -9.0), (-35.25, 7.75, -8.0), (-40.25, 5.25, -7.25)):
        cube(head, sx * 2.25 - 0.875, top, z0, 1.75, 1.0, ln)                # a low, rough line down the snout
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the LACRIMAL HORN: a triangular keratin crest in front of and above the eye, rising to a blunt point
    cube(head, xo(-7.0, 3.25), -10.5, -23.0, 3.25, 1.75, 6.5)               # (no horn: a low, rough lacrimal ridge)
    bevel(head, xo(-8.5, 3.25), -11.0, -18.0, 3.25, 3.0, 6.5)                # the heavy, rough brow over the eye
    cube(head, xo(-8.5, 1.5), -7.5, -12.0, 1.5, 3.0, 2.5)                     # postorbital bar behind the eye
    bevel(head, xo(-9.0, 2.5), -2.75, -15.0, 2.5, 5.0, 8.5)                   # big jugal (cheek) under the eye
    cube(head, xo(-6.5, 1.0), -5.5, -34.0, 1.0, 2.5, 18)                      # upper lip bulge
    cube(head, xo(-6.25, 0.75), -8.0, -28.5, 0.75, 3.5, 7.0)                  # the antorbital hollow's rim
    cube(head, xo(-7.9, 0.5), -7.0, -16.0, 0.5, 2.75, 3.25, "eye")           # eye, on the side of the head
    cube(head, xo(-8.25, 1.5), -4.25, -16.25, 1.5, 0.75, 3.75)                # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 3.25, -6.5, -38.0), field=True, region="head")
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.25, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 7.93, -9.5, -14.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (empty: no horns)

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
for xx in (-2.75, -1.0, 1.0, 2.75):                                            # premaxillary teeth (under the down-turned tip)
    blade("head", f"toothU{ti}", (xx, 3.5, -40.25), 3.0, rake=0.3); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-23.5, -21.25, -19.0, -16.75, -14.5, -12.25, -10.0, -7.75, -5.5]):
        ln = [3.25, 3.75, 3.5, 3.25, 3.0, 2.75, 2.5, 2.0, 1.75][k] * rng.uniform(0.92, 1.08)
        blade("jaw", f"toothL{ti}", (sx * 4.25, 0.6, zz), ln, up=True, rake=-0.2 + rng.uniform(-0.04, 0.04),
              splay=-sx * 0.06); ti += 1
for xx in (-2.5, -0.85, 0.85, 2.5):
    blade("jaw", f"toothL{ti}", (xx, 0.6, -25.25), 2.5, up=True, rake=-0.3); ti += 1

# ============================================================== tail (10 segments, long and tapering)
TAIL_W = [16.5, 14.5, 12.5, 10.75, 9.0, 7.5, 6.0, 4.75, 3.5, 2.5]
TAIL_H = [16.75, 14.75, 12.75, 11.0, 9.25, 7.75, 6.25, 4.75, 3.5, 2.5]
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

# ============================================================== arms: SHORT and very robust, a huge hooked thumb claw
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 9.0, 7.0, -33.0), (0.40, 0, -sx * 0.18), field=True, region="arm")
    ellipsoid(ua, (0, 3.75, 0), (3.0, 4.75, 3.25), n=5, m=2)                 # a short, thick upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 8.0, 0), (-1.05, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.75, 0), (2.5, 3.5, 2.75), n=5, m=2)                  # a short, heavy forearm
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 5.75, 0), (0.30, sx * 0.35, 0), field=True, region="arm")
    cube(hd, -2.0, 0, -1.75, 4.0, 2.5, 3.5)
    fingers = [(-1.25, 3.25, 0.2, (3.75, 3.0, 2.0, 1.0), (2.0, 1.5, 1.0, 0.5)),   # the thumb: THE claw
               (0.0, 4.25, 0.0, (2.25, 1.75, 1.0), (1.25, 0.75, 0.5)),
               (1.25, 3.5, -0.16, (1.75, 1.25, 0.75), (1.0, 0.75, 0.5))]
    for j, (fx, fl, fz, cl, cw) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.25, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.625 if j == 0 else -0.5, 0, -0.625 if j == 0 else -0.5, 1.25 if j == 0 else 1.0, q(fl * 0.55), 1.25 if j == 0 else 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.3, 0, 0),
                   list(cl), list(cw), 0.45)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== a low midline row of small bony scutes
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
scute_row("body", frange(-38, -2, 2.75), [(0, 0.8)], 2.0, 1.5, -0.35, "back")
scute_row("hips", frange(-7, 11, 2.75), [(0, 0.8)], 2.0, 1.5, -0.4, "back")
for n in range(1, 10):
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
RECIPE = "geometry_allosaurus"     # the Allosaurus' painter (its scales, dorsal stripes, the face wash)
# Its schemes: Stonesfield (the slate country of Oxfordshire: a mottled stone-brown), Crystal Palace (the 1854 statue's
# look: a weathered, mossy grey-green "stone" hide), Buckland (Victorian museum sepia with dark bands), Bathonian
# (a dark forest hunter: olive-black with rust bands) and Wessex (the river-plain: sandy with brown rosettes).
SKINS = {
    "stonesfield":    dict(base=(132, 116, 92), stripe=(62, 50, 38), belly=(204, 192, 166), accent=(108, 94, 74),
                           spike_l=(160, 146, 120), spike_d=(60, 50, 40), claw0=(26, 22, 20), claw1=(106, 96, 84),
                           ring=(52, 42, 32), iris=((236, 190, 70), (166, 100, 24)), stripe_amt=0.6, blotch_amt=0.8,
                           eye_glow=100, horn=((132, 116, 92), (62, 50, 38)), face=(140, 112, 84)),
    "crystal_palace": dict(base=(122, 130, 112), stripe=(80, 92, 72), belly=(176, 178, 160), accent=(98, 112, 88),
                           spike_l=(150, 156, 138), spike_d=(76, 84, 70), claw0=(70, 72, 66), claw1=(150, 150, 140),
                           ring=(64, 68, 60), iris=((212, 200, 120), (130, 118, 60)), stripe_amt=0.25, blotch_amt=0.95,
                           spots=True, eye_glow=60, horn=((122, 130, 112), (80, 92, 72)), face=(128, 134, 116)),
    "buckland":       dict(base=(150, 118, 80), stripe=(66, 44, 28), belly=(214, 192, 152), accent=(124, 96, 64),
                           spike_l=(176, 148, 108), spike_d=(64, 44, 28), claw0=(26, 22, 18), claw1=(110, 94, 74),
                           ring=(60, 42, 28), iris=((244, 194, 66), (172, 100, 20)), stripe_amt=0.9, blotch_amt=0.45,
                           dorsal_stripes=True, eye_glow=100, horn=((150, 118, 80), (66, 44, 28)), face=(160, 108, 76)),
    "bathonian":      dict(base=(72, 74, 58), stripe=(140, 66, 36), belly=(160, 150, 120), accent=(58, 60, 46),
                           spike_l=(110, 100, 78), spike_d=(40, 40, 30), claw0=(18, 18, 16), claw1=(90, 86, 72),
                           ring=(30, 30, 24), iris=((250, 176, 50), (180, 80, 14)), stripe_amt=0.85, blotch_amt=0.5,
                           dorsal_stripes=True, scars=True, eye_glow=110, horn=((72, 74, 58), (140, 66, 36)), face=(110, 70, 50)),
    "wessex":         dict(base=(190, 158, 112), stripe=(104, 74, 44), belly=(232, 214, 178), accent=(150, 116, 74),
                           spike_l=(206, 180, 140), spike_d=(96, 66, 40), claw0=(28, 24, 20), claw1=(116, 100, 80),
                           ring=(86, 62, 38), iris=((246, 200, 70), (180, 108, 22)), stripe_amt=0.5, blotch_amt=0.95,
                           spots=True, eye_glow=100, horn=((190, 158, 112), (104, 74, 44)), face=(184, 140, 96)),
}
