"""Stenonychosaurus inequalis - the troodontid of the Dinosaur Park Formation, Alberta (Sternberg 1932; long lumped into
Troodon, named apart again by van der Reest & Currie 2017) - built on the Troodon's geometry (geometry_troodon.py: the same
rig, part names and leg pivot lengths). What sets it apart here:
 - the braincase domed higher still (Dale Russell's "big brain": the encephalization that inspired his 1982
   "dinosauroid"), a heavier brow ridge over the huge forward-facing eyes
 - a slightly shorter, deeper snout
 - drawn a little bigger (Stenonychosaurus.STENO_MODEL_SCALE)

(The Troodon's notes follow.)
Troodon formosus (Stenonychosaurus inequalis) - geometry on the shared rig (the Compsognathus' / Coelurus' frame: the
same part names and leg pivot lengths, so every animation and the gait calibration carry over), modelled after the
Dinosaur Park Formation troodontid skeletons (Russell 1969; Currie 1985; Cullen et al. 2021) at their real proportions;
the renderer scales it to ~2.4 blocks from snout to tail tip with the hips ~0.77 blocks up (Troodon.TROODON_MODEL_SCALE).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

 - a BIG BRAIN: a broad, domed braincase - relative to its body one of the largest brains of any dinosaur
 - HUGE, FORWARD-FACING EYES: the orbits face partly forward over a narrow snout (binocular vision, low light); the
   eyeball's front shows ahead of the face, ringed by a bony brow
 - a narrow, tapering snout packed with many small, coarsely serrated teeth (its name: "wounding tooth")
 - a slender S-curved neck, a short, deep body
 - long, slender legs with a long metatarsus; toe II carries the big retractable sickle claw, held up off the ground
 - long arms that fold like a bird's, three slender fingers with hooked claws, a fan of pennaceous feathers along the
   forearm and the hand
 - a long, stiffened tail ending in a fan of plumes
 - a coat of feathers (the "feather" group: a ruff on the neck, plumes down the back, "trousers", the wing and tail fans;
   the scaly film skin - Jurassic World's - hides them)
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1932)       # (Sternberg named Stenonychosaurus in 1932)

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

# the head: built at 0.66x the raptor's head (the braincase broad and domed, the snout narrow)
HS = 0.66

def hq(v):
    return q(v * HS)

def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, hq(x), hq(y), hq(z), max(STEP, hq(w)), max(STEP, hq(h)), max(STEP, hq(d)), mat, faces)

def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
    bevel(p, hq(x), hq(y), hq(z), hq(w), hq(h), hq(d), mat, faces_full, faces)

def hp(v):
    return tuple(hq(c) for c in v)


def vane(parent, name, pivot, rot, length, width, along="z", group=None):
    """A long pennaceous feather: a thin barred vane with a stiff shaft down the middle."""
    v = part(name, parent, pivot, rot, region="wing", group=group)
    if along == "z":           # vertical vane trailing back (arms)
        cube(v, -0.125, -width / 2, 0, 0.25, width, length, "flight")
        cube(v, -0.2, -0.25, 0, 0.4, 0.5, length * 0.9, "shaft")
    else:                      # horizontal vane trailing back (the tail fan)
        cube(v, -width / 2, -0.125, 0, width, 0.25, length, "flight")
        cube(v, -0.25, -0.2, 0, 0.5, 0.4, length * 0.9, "shaft")
    return v

# ============================================================== torso: short and fairly deep; long legs under it
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.25, 1.25), (5.0, 6.0, 7.75), n=8, m=3)              # pelvis & haunches
ellipsoid(hips, (0, -6.0, 1.5), (3.0, 2.25, 8.0), n=4, m=2, clip=(-99, -4))  # sacrum ridge
ellipsoid(hips, (0, 4.5, -2.25), (2.5, 2.25, 3.75), n=3, m=2)              # the pubic "boot"

body = part("body", "hips", (0, -1.5, -7), (-0.08, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.25, -4.5), (4.75, 5.5, 6.25), n=6, m=3)             # the waist
ellipsoid(body, (0, -1.5, -14), (5.75, 7.0, 8.75), n=8, m=3)              # a deep chest
ellipsoid(body, (0, -6.5, -12), (3.0, 2.0, 10.0), n=4, m=2, clip=(-99, -5.5))  # dorsal muscle line
ellipsoid(body, (0, -3.25, -21.5), (5.0, 5.5, 5.25), n=6, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 4.75, -14), field=True, region="body")
ellipsoid(rib, (0, 0.25, -0.5), (5.0, 4.0, 7.25), n=5, m=3, clip=(-1, 99))   # belly (it breathes)

# ============================================================== neck: slender, S-curved
neck1 = part("neck1", "body", (0, -4.0, -25.0), (-0.62, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.0), (3.25, 3.5, 5.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -8.0), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.0), (2.9, 3.1, 5.25), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.5, -4.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.1, 1.25, 4.25), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.0), (0.32, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.0), (2.75, 3.0, 5.0), n=6, m=3, axis="z")

# ============================================================== head: a broad, domed braincase, huge forward-facing eyes,
#                                                                a narrow tapering snout
head = part("head", "neck3", (0, -0.5, -7.25), (0.40, 0, 0), field=True, region="head")
hbevel(head, -5.5, -8.5, -12.5, 11.0, 11.0, 12.75)                          # the broad braincase (a big brain)
hcube(head, -4.0, -9.75, -10.0, 8.0, 1.75, 8.0)                             # its domed roof
hcube(head, -3.0, -11.0, -8.75, 6.0, 1.5, 5.75)                              # ... domed higher still: the big brain
hbevel(head, -5.75, -3.5, -9.5, 11.5, 6.0, 8.5)                             # jaw muscles
hbevel(head, -2.75, -5.5, -24.5, 5.5, 6.0, 13.5, faces_full={"bottom": "mouth"})   # the narrow, tapering snout
hbevel(head, -2.0, -5.0, -28.0, 4.0, 4.75, 4.5, faces_full={"bottom": "mouth"})    # its slim tip
hcube(head, -1.0, -6.25, -26.5, 2.0, 0.75, 14.0)                            # nasal ridge
EYE_X = 3.1          # the eyeball (raw units): x 2.6..3.6, y -3.25..-1.0, z -11.0..-8.25 - ahead of the braincase,
EYE_C = (3.1, -2.125, -9.625)   # beside the narrow snout: its front shows - it looks forward
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-2.9, 1.4), -4.5, -11.5, 1.4, 4.25, 4.0)                  # the orbit's bony socket (behind / inside the eye)
    cube(head, xo(-3.75, 1.5), -5.75, -11.75, 1.5, 2.5, 4.25)               # the heavy brow over it
    cube(head, xo(-3.5, 1.25), -6.5, -12.0, 1.25, 0.75, 3.5)                # a bony ridge over the brow
    cube(head, xo(-3.6, 1.1), -1.0, -11.25, 1.1, 0.75, 3.25)                # the orbit's lower rim
    cube(head, xo(-3.6, 1.0), -3.25, -11.0, 1.0, 2.25, 2.75, "eye")         # the HUGE eye: its side AND its front show
    hcube(head, xo(-3.0, 0.75), -4.0, -24.5, 0.75, 1.25, 13.0)              # upper lip line
    hcube(head, xo(-5.75, 0.75), -1.25, -8.5, 0.75, 3.25, 5.5)              # cheek
    n = part(f"nostril{LR}", "head", hp((sx * 1.6, -4.5, -27.5)), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 3.15, -5.5, -9.625), field=True, region="head")
    cube(lid, -0.55, 0, -1.5, 1.1, 2.25, 3.0, "skin")

jaw = part("jaw", "head", hp((0, 2.0, -10.0)), (0.06, 0, 0), field=True, region="head")
hcube(jaw, -2.75, 0.25, -17.75, 5.5, 2.75, 18.5, "skin", {"top": "mouth"})
hbevel(jaw, -2.25, 1.75, -17.0, 4.5, 2.5, 16.5)                              # slim lower jaw
hbevel(jaw, -5.0, -0.75, -1.5, 10.0, 5.0, 5.5)                               # jaw joint
tongue = part("tongue", "jaw", hp((0, 0, -3)), field=True, region="head")
hcube(tongue, -1.25, -0.5, -13.5, 2.5, 1.0, 14.0, "tongue")

# teeth: many, small, close-set and coarsely serrated ("wounding tooth")
ti = 0
for sx in (-1, 1):
    for k, zz in enumerate(frange(-27.25, -13.0, 1.5)):
        ln = (1.25 if zz < -15 else 1.0) * rng.uniform(0.9, 1.1)
        tooth("head", f"toothU{ti}", hp((sx * (2.25 if zz > -26.5 else 1.6), 1.0, zz)), q(ln * HS) + 0.25, rake=0.22, splay=sx * 0.06); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate(frange(-16.75, -6.25, 1.5)):
        ln = (1.25 if zz < -9 else 1.0) * rng.uniform(0.9, 1.1)
        tooth("jaw", f"toothL{ti}", hp((sx * 2.25, 0.6, zz)), q(ln * HS) + 0.25, up=True, rake=-0.2, splay=-sx * 0.05); ti += 1

# the rig's "crests": a tuft of feathers behind each eye (they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", hp((sx * 3.25, -8.0, -4.0)), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -1.0 + k * 1.0, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: long and stiffened, a fan of plumes at the tip
TAIL_W = [8.0, 7.0, 6.0, 5.0, 4.25, 3.5, 3.0, 2.5, 2.0, 1.5]
TAIL_H = [8.5, 7.25, 6.0, 5.0, 4.0, 3.25, 2.75, 2.25, 1.75, 1.25]
TAIL_L = [7.0, 7.0, 7.0, 7.0, 6.5, 6.5, 6.5, 6.0, 6.0, 5.5]
TAIL_R = [-0.10, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]   # held out stiff behind it
prev, pv = "hips", (0, -2.5, 8.5)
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
        cube(t, -0.375, -0.375, TAIL_L[i], 0.75, 0.75, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
# the fan: pairs of barred plumes along the last segments, spreading wider toward the tip
vi = 0
for seg, spreads, L in (("tail7", (0.55,), 6.0), ("tail8", (0.4, 0.75), 8.0), ("tail9", (0.3, 0.6, 0.9), 10.0),
                        ("tail10", (0.0, 0.22, 0.5, 0.8), 12.0)):
    for k, sp in enumerate(spreads):
        sides = (0,) if sp == 0.0 else (-1, 1)
        for sx in sides:
            ln = L * (1.0 - 0.12 * k) * rng.uniform(0.94, 1.06)
            vane(seg, f"tailFan{vi}", (sx * 0.5, -0.25 - 0.1 * k, 0.75 + k * 0.5), (-0.04 - 0.03 * k, sx * sp, 0),
                 ln, 2.0 - 0.2 * k, along="x", group="feather"); vi += 1

# ============================================================== legs: long and slender (the rig's pivot lengths); toe II
#                                                                raised, with the big retractable sickle claw
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (4.0, 11.75, 5.75), n=8, m=3)      # drumstick
    ellipsoid(th, (0, 16, -1.0), (2.75, 2.75, 3.25), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.0, 0.75), (2.5, 8.5, 3.0), n=6, m=3)                # the calf, high on the shin
    ellipsoid(sh, (0, 12.5, 0.25), (1.75, 3.75, 2.0), n=3, m=2)             # a slender lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.4, 7.75, 1.6), n=5, m=2)                  # long metatarsus
    ellipsoid(mt, (0, 0.5, 0), (1.6, 1.5, 1.8), n=2, m=2)                   # the ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.25, 0, -3.0, 4.5, 3.0, 5.0)
    # the two weight-bearing toes (III middle, IV outer)
    for j, (tx, yaw, tl) in ((1, (-sx * 0.25, 0.0, 7.25)), (2, (sx * 1.5, -sx * 0.24, 6.25))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.75, 0.5, -tl * 0.55, 1.5, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.625, 0.25, -tl * 0.5, 1.25, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.25, 1.0, 0.75], [1.0, 0.75, 0.5], 0.3, depth_scale=0.9)
    # toe II, held up off the ground: the retractable sickle claw
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.75, -0.25, -1.75), (-0.55, sx * 0.18, 0), region="foot")
    cube(s1, -0.75, -0.25, -3.0, 1.5, 2.0, 3.25)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.25, -2.75), (-0.5, 0, 0), region="foot")
    cube(s2, -0.625, -0.25, -2.0, 1.25, 1.5, 2.25)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, -0.25, -1.75), (-2.5, 0, 0),
               [1.75, 1.75, 1.5, 1.25, 1.0], [1.25, 1.0, 0.75, 0.5, 0.25], 0.42)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 1.25), (1.1, 0, 0), [0.75, 0.5], [0.5, 0.25], 0.4)

# ============================================================== arms: long, folding like a bird's; three slender fingers,
#                                                                a fan of pennaceous feathers along the forearm and hand
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 3.75, 2.0, -21.5), (0.35, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 3.75, 0), (1.4, 4.5, 1.5), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 7.75, 0), (-1.45, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.25, 0), (1.15, 3.75, 1.25), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 7.0, 0), (0.7, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -0.75, 2.5, 2.25, 1.5)
    fingers = [(-0.75, 4.5, 0.12, 1.0), (0.25, 5.75, 0.0, 1.0), (1.0, 5.0, -0.1, 0.85), (sx * 1.25, 1.0, sx * 0.55, 0.35)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 2.0, -0.25 if not thumb else -0.5),
                  (0.25 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        wd = 0.75 if sc > 0.5 else 0.5
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55), wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.22, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.25, q(fl * 0.45)), 0.5)
        if sc > 0.5:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                       [q(1.75 * sc), q(1.25 * sc), 0.75], [0.75, 0.5, 0.25], 0.36)
    # the wing: secondaries along the back edge of the forearm, primaries off the hand, trailing back/down
    for k in range(5):
        vane(f"{nm}Forearm", f"{nm}Secondary{k}", (0, 1.0 + k * 1.4, 1.25), (0.25 + 0.04 * k, 0, 0),
             5.0 + k * 0.4, 1.75, group="feather")
    for k in range(3):
        vane(f"{nm}Hand", f"{nm}Primary{k}", (0, 0.5 + k * 0.6, 0.75), (0.45 + 0.12 * k, 0, 0), 6.75 - k * 0.5, 1.75,
             group="feather")

# ============================================================== the feather coat (the "feather" group)
feather_row("head", frange(-8.0, -1.0, 2.0), hq(-9.75), [(-1.25, 0.8), (1.25, 0.8)], 1.75, 2.5, -1.3, 0.6)   # the crown
feather_row("neck3", frange(-6.5, -0.5, 1.75), -2.75, [(0, 1.0), (-1.9, 0.8), (1.9, 0.8)], 2.25, 3.75, -1.35, 0.9)
feather_row("neck2", frange(-7.0, -0.5, 1.75), -3.0, [(0, 1.0), (-2.2, 0.85), (2.2, 0.85)], 2.5, 4.25, -1.35, 0.95)
feather_row("neck1", frange(-7.5, -0.5, 1.75), -3.25, [(0, 1.0), (-2.5, 0.85), (2.5, 0.85)], 2.75, 4.75, -1.3, 1.0)
feather_row("body", frange(-23, -3, 2.5), -8.25, [(0, 1.0), (-3.25, 0.85), (3.25, 0.85)], 3.0, 5.0, -1.3, 1.0)
feather_row("hips", frange(-5, 4, 2.25), -7.0, [(0, 1.0), (-3.25, 0.85), (3.25, 0.85)], 3.0, 5.0, -1.3, 1.0)
for n in range(1, 7):                                                       # a fringe down the tail
    l, h = TAIL_L[n - 1], TAIL_H[n - 1]
    sc = max(0.5, 1.0 - (n - 1) * 0.09)
    feather_row(f"tail{n}", frange(0.75, l - 1.25, 2.5), -h / 2 + 0.25, [(0, sc), (-TAIL_W[n - 1] * 0.33, sc * 0.85), (TAIL_W[n - 1] * 0.33, sc * 0.85)],
                2.5, 4.0, -1.4, 1.0)
for sx, nm in ((1, "left"), (-1, "right")):                                  # feathered "trousers" on the thighs
    for k, (yy, zz) in enumerate(((3.0, 3.5), (6.5, 4.0), (10.0, 3.5), (13.0, 2.5))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 3.0, yy, zz), (-2.6 + 0.1 * k, 0, sx * 0.25), 2.75, 4.75 - 0.4 * k); fi += 1
    for k in range(2):                                                       # coverts over the upper arm
        feather(f"{nm}UpperArm", f"feather{fi}", (sx * 0.75, 2.0 + k * 3.0, 1.0), (-2.4 + 0.12 * k, 0, sx * 0.25), 2.0, 3.75 - 0.5 * k); fi += 1

EYES = [(sx * EYE_C[0], EYE_C[1], EYE_C[2]) for sx in (-1, 1)]
# the dark band from the snout through the eye and down the neck (the mask), painted from STRIPE (left side; mirrored)
STRIPE = [("head", hp((2.75, -3.25, -21.0))), ("head", (EYE_X + 0.5, -2.125, -9.625)), ("head", hp((5.75, -2.0, -3.0))),
          ("neck3", (2.5, 0.25, -5.0)), ("neck2", (2.9, 0.5, -5.0)), ("neck1", (3.25, 1.0, -5.0)), ("body", (4.75, -2.0, -21.5))]
STRIPE_W = [0.45, 0.6, 0.6, 0.6, 0.55, 0.5, 0.4]
print("feathers", fi, "tail fan", vi, "teeth", ti)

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

RECIPE = "geometry_troodon"     # painted with the Troodon's recipe (the coat, the wing and tail fans, the big eyes and their shine)

# ============================================================== skins (the Troodon's recipe keys; the dinosauroid has no coat)
SKINS = {
    # Dinosaur Park (natural): rufous-tawny, a dark eye-stripe, streaked breast, a ringed tail - the Alberta badlands
    "provincial": dict(base=(150, 96, 60), stripe=(80, 48, 28), belly=(224, 204, 168), accent=(128, 80, 50),
                       spike_l=(200, 166, 120), spike_d=(74, 46, 28), claw0=(26, 22, 18), claw1=(120, 104, 86),
                       ring=(60, 40, 26), iris=((244, 196, 60), (180, 110, 20)), stripe_amt=0.6, blotch_amt=0.5,
                       eye_glow=255, shine=(220, 236, 150),
                       coat=((118, 70, 40), (160, 104, 62), (200, 146, 96), (228, 190, 140)),
                       breast=((226, 208, 172), (242, 230, 204)), streaks=((84, 50, 28), 0.5),
                       feather=((150, 96, 58), (80, 48, 28)), flight=((60, 38, 24), (140, 92, 56), (214, 186, 144)),
                       face=((166, 128, 96), (132, 100, 74), (96, 70, 50)),
                       eye_stripe=((60, 36, 22), 0.9), tail_rings=((70, 42, 24), 0.9)),
    # Horned owl (natural, a night hunter's look): mottled grey-brown, barred and spangled, a pale facial disc
    "owl": dict(base=(120, 104, 86), stripe=(60, 50, 40), belly=(214, 200, 176), accent=(100, 86, 70),
                spike_l=(190, 176, 150), spike_d=(58, 48, 38), claw0=(22, 20, 18), claw1=(110, 100, 86),
                ring=(48, 40, 32), iris=((250, 176, 40), (200, 110, 16)), stripe_amt=0.5, blotch_amt=0.5,
                eye_glow=255, shine=(250, 220, 120),
                coat=((88, 74, 60), (120, 104, 86), (160, 144, 120), (200, 186, 160)),
                breast=((214, 202, 180), (234, 226, 208)), bars=((60, 50, 40), 0.55), spangle=((226, 216, 196), 0.12),
                feather=((120, 104, 86), (62, 52, 42)), flight=((52, 44, 36), (126, 110, 90), (204, 190, 164)),
                face=((214, 200, 176), (186, 170, 146), (110, 94, 76)),
                eye_ring=((232, 222, 200), 0.85), tail_rings=((58, 48, 38), 0.7)),
    # Badlands (natural): pale sandy-grey, fine dark speckles, a dark-ringed tail
    "badlands": dict(base=(178, 166, 146), stripe=(96, 88, 76), belly=(236, 230, 216), accent=(160, 150, 132),
                     spike_l=(222, 214, 198), spike_d=(90, 84, 72), claw0=(24, 22, 20), claw1=(116, 108, 96),
                     ring=(70, 64, 56), iris=((240, 214, 110), (180, 146, 50)), stripe_amt=0.35, blotch_amt=0.35,
                     eye_glow=255, shine=(226, 240, 180),
                     coat=((150, 138, 118), (182, 170, 150), (212, 202, 184), (236, 230, 216)),
                     breast=((238, 232, 220), (248, 244, 236)),
                     feather=((190, 178, 158), (120, 110, 94)), flight=((84, 78, 68), (176, 166, 148), (234, 228, 214)),
                     face=((206, 196, 178), (180, 170, 152), (130, 120, 104)),
                     speckle=((60, 56, 50), 0.12), tail_rings=((64, 58, 50), 0.85)),
    # Raven (natural, the darkest night coat): glossy blue-black, a pale ring round each huge eye
    "raven": dict(base=(40, 40, 46), stripe=(20, 20, 24), belly=(84, 82, 88), accent=(34, 34, 40),
                  spike_l=(110, 110, 120), spike_d=(18, 18, 22), claw0=(16, 16, 18), claw1=(86, 86, 92),
                  ring=(22, 22, 26), iris=((180, 230, 120), (90, 160, 50)), stripe_amt=0.4, blotch_amt=0.4,
                  eye_glow=255, shine=(170, 240, 140),
                  coat=((26, 26, 34), (40, 42, 54), (64, 68, 86), (96, 102, 124)),
                  breast=((70, 70, 80), (92, 92, 102)),
                  feather=((44, 46, 58), (20, 20, 26)), flight=((16, 16, 20), (44, 46, 60), (100, 106, 130)),
                  face=((70, 70, 78), (56, 56, 64), (36, 36, 42)),
                  eye_ring=((200, 204, 196), 0.75), tail_rings=((18, 18, 22), 0.5)),
    # Dinosauroid (the easter egg: Dale Russell & Ron Seguin's 1982 thought experiment - what a Stenonychosaurus might
    # have become had it lived on): smooth, scaly, sage-green skin, no feathers, a pale belly, huge golden eyes
    "dinosauroid": dict(base=(118, 140, 110), stripe=(84, 104, 80), belly=(200, 206, 176), accent=(108, 128, 100),
                        spike_l=(170, 186, 160), spike_d=(70, 88, 68), claw0=(40, 40, 36), claw1=(150, 150, 136),
                        ring=(78, 96, 74), iris=((246, 214, 90), (196, 150, 40)), stripe_amt=0.15, blotch_amt=0.25,
                        eye_glow=255, shine=(240, 236, 170), speckle=((86, 106, 82), 0.08),
                        flight=((84, 104, 80), (118, 140, 110), (160, 176, 150))),
}
