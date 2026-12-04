"""Carcharodontosaurus saharicus - geometry on the shared rig (same part names, identical leg pivots, so every animation
and the gait calibration carry over). Built from the Giganotosaurus' frame (its closest relative in the mod), made its
own animal.
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "shark-toothed lizard" of the Kem Kem beds, as palaeontology shows it (Sereno et al. 1996; Brusatte & Sereno 2007):
a skull ~1.6 m long, longer and lower than the Giganotosaurus' here, lightly built, with a triangular snout in side
view and a huge antorbital opening; the rough, keratin-capped nasals as a knobbly ridge along the top of the snout; a
low rough lacrimal boss over each eye; a nuchal crest across the back of the skull; the sculpted outer face of the
maxilla; and the teeth - among the largest of any theropod, thin, flat, serrated blades ("steak knives") - 12 a side
above and 11 below plus the front ones. No film spikes: a single low row of keeled scutes down the midline and a few
paired osteoderm bumps over the back. Same deep, narrow chest, three-fingered arms, long tail and strong legs as its
relative."""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1996051717)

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


# ============================================================== torso: deep but narrow chest, a low dorsal ridge
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1, 1.5), (11.5, 12.5, 14.5), n=8, m=3)            # pelvis & haunches
ellipsoid(hips, (0, -8.5, 3), (7.5, 5.5, 12), n=4, m=3, clip=(-99, -6))  # sacrum

body = part("body", "hips", (0, -1.5, -8), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -3, -5), (10.0, 11.5, 9.5), n=7, m=3)               # the waist
ellipsoid(body, (0, -2.5, -27), (12.0, 14.5, 17.0), n=9, m=4)           # deep, narrow chest
ellipsoid(body, (0, -11.0, -22), (7.0, 6.5, 22), n=5, m=3, clip=(-99, -8))   # the low ridge of the dorsal spines
ellipsoid(body, (0, -4.5, -40), (10.5, 11.0, 8.5), n=7, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
ellipsoid(rib, (0, 1.5, -5), (10.75, 8.5, 14.0), n=6, m=3, clip=(-1, 99)) # deep belly (it breathes)

# ============================================================== neck: longer and slimmer than a tyrannosaur's
neck1 = part("neck1", "body", (0, -3.0, -41.5), (-0.36, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.5), (9.25, 9.75, 9.5), n=7, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.0), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -5), (8.75, 9.25, 9.0), n=7, m=3, axis="z")
throat = part("throat", "neck2", (0, 7.75, -4), field=True, region="neck")
ellipsoid(throat, (0, -0.5, -1.5), (6.25, 3.5, 7.5), n=4, m=3)
neck3 = part("neck3", "neck2", (0, -0.25, -9.0), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4), (8.25, 8.75, 8.0), n=6, m=3, axis="z")

# ============================================================== head: very long, low and narrow; a triangular snout; the
# rough keratin-capped nasal ridge; a low brow horn; the nuchal crest; the sculpted maxilla
head = part("head", "neck3", (0, -0.75, -7.5), (0.47, 0, 0), field=True, region="head")
bevel(head, -8.0, -9.5, -19.0, 16, 13.5, 20)                                   # cranium (narrow: eyes on the sides)
bevel(head, -8.75, -3.75, -15.0, 17.5, 8.25, 13)                               # jaw muscles / jugal
bevel(head, -6.25, -7.75, -31.0, 12.5, 10.75, 14.5, faces_full={"bottom": "mouth"})   # deep rear of the snout (big antorbital opening)
bevel(head, -5.5, -6.5, -41.0, 11, 9.5, 11, faces_full={"bottom": "mouth"})          # the long, tapering snout
bevel(head, -4.75, -5.0, -48.0, 9.5, 8.0, 8, faces_full={"bottom": "mouth"})         # narrow snout tip (triangular in side view)
cube(head, -2.75, -8.5, -30.5, 5.5, 1.0, 12.5)                                  # nasal ridge (rear)
cube(head, -2.25, -7.25, -41.25, 4.5, 1.0, 11.0)                                # nasal ridge (front)
# the rough, keratin-capped nasals: two rows of knobbly rugosities along the top of the snout (a low "horn" ridge)
for k in range(11):
    z0 = -45.0 + k * 2.5
    top = surface_top(head, z0 + 0.75, 0.0)
    hgt = 1.25 + 0.5 * math.sin(k * 1.7) ** 2 + (0.5 if 3 <= k <= 7 else 0.0)
    for sx in (-1, 1):
        xx = sx * (1.25 + 0.25 * (k % 2)) - 0.75
        cube(head, xx, top - hgt + 0.25, z0 + 0.25 * (sx > 0), 1.5, hgt, 1.75, "horn")
# the nuchal crest: a transverse bony ridge across the back of the skull, knobbed at the corners
cube(head, -6.5, -11.0, -2.75, 13, 1.75, 2.5)
for sx in (-1, 1):
    cube(head, (-7.25 if sx < 0 else 5.25), -11.75, -3.0, 2.0, 1.5, 2.75)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the lacrimal "horn": a low, rough, rounded boss in front of and over the eye (not the Giganotosaurus' spikes)
    bevel(head, xo(-8.75, 3.5), -10.75, -21.0, 3.5, 3.0, 9.0)                 # (overhangs the eye)
    cube(head, xo(-8.25, 2.25), -12.0, -20.0, 2.25, 1.5, 4.25)                # its rough crown
    cube(head, xo(-8.75, 1.75), -8.0, -12.75, 1.75, 3.0, 2.5)                 # postorbital knob
    bevel(head, xo(-9.25, 2.5), -2.5, -15.0, 2.5, 5.0, 8.5)                   # cheek (jugal) boss
    cube(head, xo(-6.75, 1.0), -4.5, -40.0, 1.0, 2.0, 22.5)                   # upper lip bulge
    # the sculpted maxilla: low ridges running along the side of the snout under the antorbital opening
    for k, (zz, ln) in enumerate(((-40.5, 9.0), (-33.0, 11.0), (-29.0, 8.0))):
        cube(head, xo((-5.75, -6.5, -6.5)[k], 0.75), (-1.0, -1.25, 0.25)[k], zz, 0.75, 1.0, ln)
    cube(head, xo(-8.15, 0.5), -6.75, -16.5, 0.5, 2.75, 3.25, "eye")          # eye, on the side of the head
    cube(head, xo(-8.5, 1.5), -4.0, -16.75, 1.5, 0.75, 3.75)                  # lower eyelid
    n = part(f"nostril{LR}", "head", (sx * 3.5, -4.75, -45.5), field=True, region="head")
    cube(n, -0.5, -0.5, -1.0, 1.0, 0.75, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 8.18, -9.25, -14.875), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    part(f"crest{LR}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")      # (no crest)
for zz, xx in ((-9.5, -2.5), (-9.5, 2.5), (-5.5, 0.0)):
    cube(head, xx - 1.0, -10.5, zz - 1.0, 2.0, 1.0, 2.0)                      # knobs on the skull roof

jaw = part("jaw", "head", (0, 2.5, -14), (0.13, 0, 0), field=True, region="head")
cube(jaw, -6.0, 0.25, -19.5, 12, 4.25, 20.5, "skin", {"top": "mouth"})       # rear
cube(jaw, -5.0, 0.5, -33.5, 10, 3.75, 14.5, "skin", {"top": "mouth"})        # front: long and slim
bevel(jaw, -5.5, 3.25, -21.0, 11, 4.0, 20.0)          # dentary, rear
bevel(jaw, -4.5, 3.0, -33.25, 9, 3.75, 13.0)          # dentary, front
cube(jaw, -3.75, 5.5, -33.25, 7.5, 1.75, 3.5)         # the chin
bevel(jaw, -8.0, -1.0, -3.0, 16, 8.0, 9.0)            # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -6.5 if sx < 0 else 5.5, 0.75, -19.0, 1.0, 3.5, 17.0)           # rear lip of the dentary
    cube(jaw, -5.5 if sx < 0 else 4.5, 0.75, -32.5, 1.0, 3.0, 14.0)           # front lip
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.0, -0.5, -27.5, 6.0, 1.25, 28.0, "tongue")

def blade(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """Big, thin, blade-like (ziphodont) "shark" tooth: narrow side to side, long front to back - among the largest teeth
    of any theropod - curving back to a point: a steak knife for slicing flesh, not a bone-crusher."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.05, 0.05), splay), region="tooth")
    widths = [0.75, 0.75, 0.5, 0.25] if length >= 3.0 else [0.75, 0.5, 0.25]
    fr = [0.32, 0.28, 0.24, 0.16][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=2.4)

ti = 0
for sx in (-1, 1):
    zs = [-45.75, -43.25, -40.75, -38.25, -35.75, -33.25, -30.75, -28.25, -25.75, -23.25, -20.75, -18.25]
    for k, zz in enumerate(zs):
        ln = [4.75, 5.5, 6.0, 6.0, 5.75, 5.25, 5.0, 4.5, 4.0, 3.5, 3.0, 2.5][k] * rng.uniform(0.94, 1.06)
        tooth_x = 4.0 if zz < -40.5 else 4.75 if zz < -30.5 else 5.5
        blade("head", f"toothU{ti}", (sx * tooth_x, 2.25, zz), ln, rake=0.2 + rng.uniform(-0.04, 0.04),
              splay=sx * 0.05); ti += 1
for xx in (-2.75, -1.0, 1.0, 2.75):                                            # premaxillary teeth
    blade("head", f"toothU{ti}", (xx, 2.0, -47.25), 4.0, rake=0.28); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-31.0, -28.5, -26.0, -23.5, -21.0, -18.5, -16.0, -13.5, -11.0, -8.5, -6.0]):
        ln = [4.25, 4.75, 4.75, 4.5, 4.25, 4.0, 3.5, 3.0, 2.75, 2.25, 2.0][k] * rng.uniform(0.94, 1.06)
        blade("jaw", f"toothL{ti}", (sx * (4.0 if zz < -19 else 4.75), 0.6, zz), ln, up=True, rake=-0.2 + rng.uniform(-0.04, 0.04),
              splay=-sx * 0.05); ti += 1
for xx in (-2.5, -0.85, 0.85, 2.5):
    blade("jaw", f"toothL{ti}", (xx, 0.6, -32.75), 3.25, up=True, rake=-0.3); ti += 1

# ============================================================== tail (10 segments, long and tapering)
TAIL_W = [17.5, 15.25, 13.25, 11.5, 9.75, 8.25, 6.75, 5.25, 4, 2.75]
TAIL_H = [17.5, 15.25, 13.25, 11.5, 9.75, 8.25, 6.5, 5.0, 3.75, 2.75]
TAIL_L = [13, 13, 12.5, 12.5, 12, 12, 11.5, 11, 10.5, 10]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.03, 0.04, 0.06, 0.08, 0.10]
prev, pv = "hips", (0, -3, 12)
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
        cube(t, -1.0, -1.0, TAIL_L[i], 2.0, 2.0, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (same pivots as the others; long and powerful)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 11.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 5, -0.5), (8.0, 15.0, 11.0), n=8, m=3)         # drumstick
    ellipsoid(th, (0, 16, -1.5), (5.25, 4.5, 6.5), n=4, m=3)                # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6, 0.75), (5.5, 10, 6.5), n=6, m=3)
    ellipsoid(sh, (0, 13, 0.25), (4.25, 4.5, 4.75), n=4, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 5.5, 0), (4.25, 8, 4.25), n=5, m=3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -5.5, 0, -6.0, 11, 3.5, 10.5)
    for j, (tx, ty) in enumerate(((-3.5, 0.28), (0, 0), (3.5, -0.28))):
        tl = 7.75 if j == 1 else 6.75
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -5.0), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.875, 0, -tl * 0.55, 3.75, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.625, 0.25, -tl * 0.5, 3.25, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.25, 2.0, 1.25], [1.75, 1.25, 0.75], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 3.0), (1.1, 0, 0), [1.5, 1.0], [1.0, 0.5], 0.4)

# ============================================================== arms: short, three clawed fingers
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 9.75, 7.5, -35.75), (0.45, 0, -sx * 0.14), field=True, region="arm")
    ellipsoid(ua, (0, 4.0, 0), (2.5, 5.25, 2.75), n=5, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 8.5, 0), (-1.1, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.25, 0), (2.0, 4.25, 2.25), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 7.0, 0), (0.35, 0, 0), field=True, region="arm")
    cube(hd, -1.75, 0, -1.5, 3.5, 2.25, 3.0)
    fingers = [(-1.125, 3.75, 0.12), (0.0, 4.25, 0.0), (1.125, 3.25, -0.12)]
    for j, (fx, fl, fz) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.0, 0.0), (0.30, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                   [1.75, 1.5, 1.0], [1.0, 0.75, 0.5], 0.38)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== the back: a single low row of keeled scutes down the midline
# (no film spikes: a natural carcharodontosaurid), over the moderately raised ridge of the dorsal spines
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, base, height, group, lift=0.75, xs=((0.0, 1.0),)):
    """Low keeled scutes, each seated on the part's own top surface."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.1, 0.1); z = zz + rng.uniform(-0.2, 0.2)
            y = surface_top(p, z, x) + lift
            scute(parent, f"spike{oi}", (x, y, z), (rng.uniform(-0.06, 0.06), 0, 0), q(base * sc),
                  q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-8, -1, 2.5), 1.75, 1.5, "neck")
scute_row("neck2", frange(-10, -1, 2.5), 2.0, 1.75, "neck")
scute_row("neck1", frange(-11, -1, 2.5), 2.0, 2.0, "neck")
scute_row("body", frange(-44, -2, 2.75), 2.5, 2.75, "back")
scute_row("body", frange(-38, -8, 5.5), 1.5, 1.25, "back", lift=0.5, xs=((-4.25, 1.0), (4.25, 1.0)))   # paired osteoderm bumps
scute_row("hips", frange(-8, 12, 2.75), 2.5, 2.5, "back")
for n in range(1, 11):
    w, l = TAIL_W[n - 1], TAIL_L[n - 1]
    scale = max(0.4, 1.0 - (n - 1) * 0.07)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), 2.25 * scale, 2.0 * scale, "tail", lift=0.5)

EYES = [(sx * 7.9, -5.375, -14.875) for sx in (-1, 1)]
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

