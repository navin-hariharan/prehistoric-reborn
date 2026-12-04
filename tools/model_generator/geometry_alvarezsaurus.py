"""Alvarezsaurus calvoi (Bonaparte 1991; Bajo de la Carpa Formation, Neuquen, Argentina, ~86-83 Ma) - geometry on the
shared rig (the Compsognathus' / Coelurus' frame: the same part names and leg pivot lengths, so every animation and the
gait calibration carry over), at the proportions of an alvarezsaurid; the renderer scales it to ~1.35 blocks from
snout to tail tip with the hips ~0.41 blocks up (Alvarezsaurus.ALVA_MODEL_SCALE).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

 - a small, light, bird-like skull: a big rounded braincase with large orbits (alvarezsaurids had owl-like hearing and
   big eyes - Choiniere et al. 2021, Shuvuuia), a long, slender, tapering snout, many tiny, peg-like teeth
 - a slender, moderately long neck; a short, compact body
 - LONG LEGS for its size (a runner: an unusually long metatarsus, Bonaparte 1991) - the rig's legs, built slim
 - VERY SHORT, STOUT ARMS: a thick upper arm and forearm (the powerful digging stroke) and a single enlarged thumb
   claw; fingers II and III are tiny nubs - the alvarezsaurid "one-finger" hand, used to tear into insect nests
 - a long, slim tail, about half its length
 - a coat of soft filament feathers all over (Shuvuuia preserved feather fibres): a mane down the neck and back,
   "trousers", short fringes on the arms, a fringe along the tail
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1991)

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

# the head: built at 0.52x the raptor's head - small, light and bird-like (alvarezsaurid skulls are tiny)
HS = 0.5

def hq(v):
    return q(v * HS)

def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, hq(x), hq(y), hq(z), max(STEP, hq(w)), max(STEP, hq(h)), max(STEP, hq(d)), mat, faces)

def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
    bevel(p, hq(x), hq(y), hq(z), hq(w), hq(h), hq(d), mat, faces_full, faces)

def hp(v):
    return tuple(hq(c) for c in v)


# ============================================================== torso: short and compact
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.5), (4.25, 5.25, 7.5), n=8, m=3)               # pelvis & haunches
ellipsoid(hips, (0, -5.0, 2.0), (2.5, 2.0, 7.5), n=4, m=2, clip=(-99, -3.5))  # sacrum ridge
ellipsoid(hips, (0, 4.0, -2.25), (2.0, 1.75, 3.25), n=3, m=2)               # the pubic "boot"

body = part("body", "hips", (0, -1.5, -7), (-0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.0, -4.5), (4.0, 4.75, 6.0), n=6, m=3)                # the waist
ellipsoid(body, (0, -1.5, -12.5), (5.0, 6.0, 7.75), n=8, m=3)              # a short, deep-ish chest
ellipsoid(body, (0, -5.5, -11.5), (2.5, 1.75, 9.0), n=4, m=2, clip=(-99, -4.5))  # dorsal muscle line
ellipsoid(body, (0, -2.75, -19.5), (4.5, 5.0, 4.75), n=6, m=3)             # shoulders / neck base (the digging muscles)
ellipsoid(body, (0, 2.0, -18.5), (3.75, 3.25, 3.5), n=4, m=2)               # the deep keeled breastbone (alvarezsaurids)
rib = part("ribcage", "body", (0, 4, -12.5), field=True, region="body")
ellipsoid(rib, (0, 0.25, -0.5), (4.5, 3.5, 6.75), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: slender, S-curved, moderately long
neck1 = part("neck1", "body", (0, -3.75, -22.5), (-0.55, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.75), (2.75, 3.0, 5.0), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -7.25), (-0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.75), (2.25, 2.6, 4.75), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.25, -4.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (1.75, 1.0, 4.25), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -7.25), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.5), (2.1, 2.5, 4.5), n=6, m=3, axis="z")

# ============================================================== head: small and bird-like; a big rounded braincase and big
# eyes, a long, slender, tapering snout
head = part("head", "neck3", (0, -0.5, -6.5), (0.36, 0, 0), field=True, region="head")
hbevel(head, -5.75, -8.75, -14.0, 11.5, 11.75, 14.25)                        # the big, rounded braincase
hbevel(head, -4.5, -9.75, -12.0, 9.0, 2.0, 10.0)                             # (the domed crown)
hbevel(head, -5.25, -3.0, -10.0, 10.5, 5.25, 8.0)                            # jaw muscles (small)
hbevel(head, -2.5, -5.5, -34.0, 5.0, 5.25, 21.0, faces_full={"bottom": "mouth"})   # the long, slender snout
hbevel(head, -1.75, -4.75, -41.0, 3.5, 4.0, 8.0, faces_full={"bottom": "mouth"})   # a narrow, pointed, bird-like tip
hcube(head, -1.0, -6.25, -38.0, 2.0, 0.75, 25.0)                             # nasal ridge
EYE_X = 2.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-5.75, 1.25), -9.25, -14.5, 1.25, 1.5, 8.0)               # the brow over the big orbit
    hcube(head, xo(-6.0, 0.75), -1.5, -9.5, 0.75, 3.5, 6.5)                  # cheek
    hcube(head, xo(-3.0, 0.75), -4.0, -35.0, 0.75, 1.25, 22.5)               # upper lip line
    cube(head, xo(-EYE_X - 0.25, 0.5), -3.0, -6.375, 0.5, 2.25, 2.75, "eye")   # the eye (big: a night forager)
    hcube(head, xo(-5.25, 0.75), -1.5, -13.5, 0.75, 1.0, 7.5)                # lower rim of the orbit
    n = part(f"nostril{LR}", "head", hp((sx * 1.75, -4.0, -39.5)), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.25, -5.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.625, 1.0, 2.25, 3.25, "skin")

jaw = part("jaw", "head", hp((0, 2.0, -10.0)), (0.06, 0, 0), field=True, region="head")
hcube(jaw, -2.25, 0.25, -30.5, 4.5, 2.25, 31.5, "skin", {"top": "mouth"})
hbevel(jaw, -1.75, 1.5, -29.5, 3.5, 2.0, 28.5)                               # the thin, slender lower jaw
hbevel(jaw, -4.5, -0.75, -2.0, 9.0, 4.75, 5.5)                               # jaw joint
tongue = part("tongue", "jaw", hp((0, 0, -3)), field=True, region="head")
hcube(tongue, -0.75, -0.5, -26.0, 1.5, 1.0, 26.5, "tongue")                   # a long tongue (for insects)

# teeth: many tiny pegs, near the front of the jaws
ti = 0
for sx in (-1, 1):
    for k, zz in enumerate([-40.0, -38.0, -36.0, -34.0, -32.0, -30.0, -28.0, -26.0]):
        tooth("head", f"toothU{ti}", hp((sx * (1.75 if zz > -38 else 1.25), 1.25, zz)), 0.5 + 0.25 * (k % 2), rake=0.12, splay=sx * 0.06); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-29.0, -27.0, -25.0, -23.0, -21.0, -19.0]):
        tooth("jaw", f"toothL{ti}", hp((sx * 1.5, 0.6, zz)), 0.5 + 0.25 * (k % 2), up=True, rake=-0.12, splay=-sx * 0.05); ti += 1

# the rig's "crests": the "ear" tufts round the facial disc behind each eye (they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", hp((sx * 3.5, -7.0, -2.5)), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -0.75 + k * 0.75, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: long and slim, about half its length
TAIL_W = [6.75, 5.75, 4.75, 4.0, 3.5, 3.0, 2.5, 2.0, 1.75, 1.25]
TAIL_H = [7.25, 6.0, 5.0, 4.0, 3.5, 3.0, 2.5, 2.0, 1.75, 1.25]
TAIL_L = [7.75, 7.75, 7.5, 7.5, 7.25, 7.0, 7.0, 6.75, 6.5, 6.25]
TAIL_R = [-0.10, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out behind it, a balancing pole
prev, pv = "hips", (0, -2.25, 8.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_ = TAIL_W[i], TAIL_H[i]
    if i < 3:
        ellipsoid(t, (0, 0, TAIL_L[i] / 2), (w_ / 2, h_ / 2, TAIL_L[i] / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, TAIL_L[i] + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.375, -0.375, TAIL_L[i], 0.75, 0.75, 2.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long and slender; a long, thin metatarsus (a runner)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 5.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (3.25, 11.25, 5.0), n=8, m=3)      # a lean drumstick
    ellipsoid(th, (0, 16, -1.0), (2.25, 2.5, 2.75), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.0, 0.75), (2.0, 8.25, 2.5), n=6, m=3)               # the calf muscle, high on the shin
    ellipsoid(sh, (0, 12.5, 0.25), (1.25, 3.75, 1.5), n=3, m=2)             # a thin lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.0, 7.75, 1.25), n=5, m=2)                 # the long, thin, bird-like metatarsus
    ellipsoid(mt, (0, 0.5, 0), (1.25, 1.5, 1.5), n=2, m=2)                  # the ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -1.75, 0, -2.75, 3.5, 2.75, 4.5)
    # three slender forward toes: III (the middle, longest), IV (outer) and II (inner, here Toe0)
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 7.0)), (2, (sx * 1.25, -sx * 0.24, 5.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.5), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.625, 0.5, -tl * 0.55, 1.25, 2.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.5, 0.25, -tl * 0.5, 1.0, 1.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.0, 0.75, 0.5], [0.75, 0.5, 0.5], 0.3, depth_scale=0.9)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.25, 0.25, -2.25), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -0.625, 0.5, -2.75, 1.25, 2.0, 3.25)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.5), (0.12, 0, 0), region="foot")
    cube(s2, -0.5, 0.25, -2.25, 1.0, 1.5, 2.5)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.0), (-1.4, 0, 0), [1.0, 0.75, 0.5], [0.75, 0.5, 0.5], 0.3,
               depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 1.0), (1.1, 0, 0), [0.75, 0.5], [0.5, 0.25], 0.4)

# ============================================================== arms: very short and stout, one enlarged thumb claw
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 3.75, 2.5, -19.5), (0.55, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 1.75, 0), (1.6, 2.6, 1.75), n=4, m=2)                  # a short, thick humerus (big crests)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 3.75, 0), (-1.35, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 1.25, 0), (1.4, 2.0, 1.5), n=4, m=2)                  # short, stout forearm (the olecranon)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 2.75, 0), (0.55, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -1.0, 2.5, 1.75, 2.0)                                 # a broad, stout palm
    # finger I: massive, with the one big claw; II and III: tiny splints; the rig's fourth slot: a hidden nub
    fingers = [(-0.25, 2.5, 0.0, 1.0), (0.75, 1.0, -0.15, 0.3), (1.0, 0.75, -0.3, 0.25), (sx * 0.75, 0.5, sx * 0.4, 0.2)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j == 0
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if j == 3 else sx), 1.5, 0.0 if j != 3 else -0.25),
                  (0.15 if j != 3 else -0.25, 0, fz * sx if j != 3 else fz), region="arm", field=True)
        wd = 1.5 if thumb else 0.5
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.6), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.6) - 0.2, 0), (0.25, 0, 0), region="arm")
        cube(f2, -(wd - 0.25) / 2, 0, -(wd - 0.25) / 2, wd - 0.25, max(0.25, q(fl * 0.4)), wd - 0.25)
        if thumb:                                                            # the great thumb claw: deep and hooked
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.4) - 0.2, 0), (0.3, 0, 0),
                       [2.0, 1.75, 1.25, 0.75], [1.5, 1.25, 1.0, 0.5], 0.42, depth_scale=1.5)
        elif j < 3:                                                          # a tiny claw on the splint fingers
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.4) - 0.2, 0), (0.3, 0, 0),
                       [0.5, 0.25], [0.5, 0.25], 0.3)

# ============================================================== the filament coat (the "feather" group)
feather_row("head", frange(-6.0, -0.5, 1.5), hq(-9.0), [(0, 1.0)], 1.25, 2.0, -1.25, 0.0)          # soft down on the crown
feather_row("neck3", frange(-6.5, -0.5, 1.5), -2.25, [(0, 1.0), (-1.5, 0.75), (1.5, 0.75)], 1.75, 3.0, -1.35, 0.9)
feather_row("neck2", frange(-7.0, -0.5, 1.5), -2.5, [(0, 1.0), (-1.75, 0.8), (1.75, 0.8)], 2.0, 3.5, -1.35, 0.95)
feather_row("neck1", frange(-7.5, -0.5, 1.75), -2.75, [(0, 1.0), (-2.0, 0.8), (2.0, 0.8)], 2.25, 3.75, -1.3, 1.0)
feather_row("body", frange(-20, -3, 2.25), -7.0, [(0, 1.0), (-2.75, 0.8), (2.75, 0.8)], 2.5, 4.25, -1.3, 1.0)
feather_row("hips", frange(-4, 7, 2.25), -6.0, [(0, 1.0), (-2.75, 0.8), (2.75, 0.8)], 2.5, 4.25, -1.3, 1.0)
for n in range(1, 8):                                                       # a fringe along the top and sides of the tail
    l, h = TAIL_L[n - 1], TAIL_H[n - 1]
    sc = max(0.45, 1.0 - (n - 1) * 0.09)
    feather_row(f"tail{n}", frange(1.0, l - 1.5, 2.5), -h / 2 + 0.25, [(0, sc), (-TAIL_W[n - 1] * 0.35, sc * 0.8), (TAIL_W[n - 1] * 0.35, sc * 0.8)],
                2.0, 3.5, -1.4, 1.1)
for sx, nm in ((1, "left"), (-1, "right")):                                  # feathered "trousers" on the thighs
    for k, (yy, zz) in enumerate(((3.0, 3.0), (6.5, 3.5), (10.0, 3.0), (13.0, 2.0))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 2.5, yy, zz), (-2.6 + 0.1 * k, 0, sx * 0.25), 2.25, 4.25 - 0.4 * k); fi += 1
    feather(f"{nm}Forearm", f"feather{fi}", (0, 1.0, 1.0), (-2.2, 0, 0), 1.5, 2.25); fi += 1   # a short fringe on the stubby arm
    feather(f"{nm}UpperArm", f"feather{fi}", (sx * 0.75, 1.5, 1.25), (-2.4, 0, sx * 0.25), 1.75, 2.75); fi += 1

EYES = [(sx * (EYE_X + 0.25), -1.875, -5.0) for sx in (-1, 1)]
# a dark line from the snout through the eye to the back of the head (the facial disc's rim), painted from STRIPE
STRIPE = [("head", hp((2.75, -3.25, -26.0))), ("head", (EYE_X + 0.5, -1.875, -5.0)), ("head", hp((5.5, -2.5, -2.0))),
          ("neck3", (2.0, 0.0, -5.0))]
STRIPE_W = [0.4, 0.5, 0.55, 0.45]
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
