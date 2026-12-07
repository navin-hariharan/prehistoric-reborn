"""Stygimoloch spinifer - geometry on the shared biped rig (the Pachycephalosaurus' frame: the same part names and leg
pivot lengths, so every animation, the dome-heads' poser and the gait calibration carry over), after the real animal
(the "horned devil from the river Styx", latest Cretaceous Hell Creek Formation of Montana: Galton & Sues 1983; perhaps
a half-grown Pachycephalosaurus - Horner & Goodwin 2009 - the debate goes on); the renderer scales it to its size
(~2.5-3 m: Stygimoloch.STYGI_MODEL_SCALE). Minecraft model space: y down, front = -z, 1 unit = 1/16 block.

 - a NARROW, TALL dome (a high, pear-shaped vault - far narrower than the adult Pachycephalosaurus')
 - the CROWN OF HORNS: on each squamosal a cluster of long, sharp bony spikes - three or four up to ~10-15 cm in life,
   sweeping back and up and out from the back corners of the skull, with shorter ones round them (the "horned devil")
 - small knobs on the snout and over the eyes; a short, narrow muzzle with a small beak
 - a slimmer body than the Pachycephalosaurus' barrel; quick legs; the long, stiffened tail
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1983)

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

def knob(p, x, y, z, size, out, mat="horn"):
    """A blunt bony knob (node) growing out of the skull along `out` ('x+', 'x-', 'z+', 'y-'): a broad base and a
    narrower rounded tip - the squamosal ring and the nasal knobs of the dome-heads."""
    s = size
    b, t = max(0.5, q(s)), max(0.5, q(s * 0.55))
    L1, L2 = max(0.5, q(s * 0.75)), max(0.25, q(s * 0.6))
    if out == "x+":
        cube(p, x - 0.25, y - b / 2, z - b / 2, L1 + 0.25, b, b, mat); cube(p, x + L1 - 0.25, y - t / 2, z - t / 2, L2 + 0.25, t, t, mat)
    elif out == "x-":
        cube(p, x - L1, y - b / 2, z - b / 2, L1 + 0.25, b, b, mat); cube(p, x - L1 - L2, y - t / 2, z - t / 2, L2 + 0.25, t, t, mat)
    elif out == "z+":
        cube(p, x - b / 2, y - b / 2, z - 0.25, b, b, L1 + 0.25, mat); cube(p, x - t / 2, y - t / 2, z + L1 - 0.25, t, t, L2 + 0.25, mat)
    else:   # "y-": up
        cube(p, x - b / 2, y - L1, z - b / 2, b, L1 + 0.25, b, mat); cube(p, x - t / 2, y - L1 - L2, z - t / 2, t, L2 + 0.25, t, mat)

# ============================================================== torso: a broad, deep barrel and wide hips (the dome-heads
# were wide-bodied: a big gut for fermenting tough plants)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.25, 1.5), (6.0, 7.25, 9.0), n=8, m=3)              # broad pelvis, heavy haunches
ellipsoid(hips, (0, -7.0, 2.0), (3.25, 2.5, 8.5), n=4, m=2, clip=(-99, -5.0))   # sacrum ridge

body = part("body", "hips", (0, -1.0, -8), (-0.04, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.0, -4.5), (6.0, 7.25, 7.0), n=6, m=3)               # the waist
ellipsoid(body, (0, 0.25, -15.5), (7.0, 8.5, 10.25), n=8, m=3)              # a broad, deep barrel of a chest
ellipsoid(body, (0, -7.25, -14), (3.5, 2.5, 12.5), n=4, m=2, clip=(-99, -5.5))  # dorsal muscle line
ellipsoid(body, (0, -2.25, -25.0), (5.75, 6.5, 5.5), n=6, m=3)             # shoulders / neck base
rib = part("ribcage", "body", (0, 6, -15), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (6.5, 4.0, 8.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: short and thick, carried in a low S-curve
neck1 = part("neck1", "body", (0, -3.0, -29.0), (-0.55, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.5), (4.5, 4.75, 4.75), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -6.25), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.25), (4.0, 4.25, 4.5), n=5, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.75, -3.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.5, 1.25, 3.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -5.75), (0.18, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.0), (3.75, 4.0, 4.25), n=5, m=3, axis="z")

# ============================================================== head: the DOME - a massive, rounded vault of solid bone over
# the braincase, ringed at the back and sides by a shelf of blunt bony knobs (the squamosal nodes); small knobs down the
# snout; a short, narrow muzzle with a small beak at the front; big eyes under the front edge of the dome
head = part("head", "neck3", (0, -0.25, -5.25), (0.30, 0, 0), field=True, region="head")
bevel(head, -4.25, -4.0, -11.0, 8.5, 7.5, 12.0)                             # braincase & cheeks
bevel(head, -3.75, -1.5, -9.25, 7.5, 5.0, 7.0)                              # jaw muscles
ellipsoid(head, (0, -4.5, -6.25), (4.0, 7.0, 6.25), n=12, m=4, mat="dome", clip=(-99, -3.5))   # the dome: narrow, tall, pear-shaped
bevel(head, -2.75, -3.25, -16.5, 5.5, 5.75, 6.5, faces_full={"bottom": "mouth"})   # the short snout
bevel(head, -2.25, -2.75, -19.0, 4.5, 4.25, 3.0, "beak", faces_full={"bottom": "mouth"})  # the small beak
cube(head, -1.0, -3.75, -16.25, 2.0, 0.75, 6.5)                              # nasal ridge
for z in (-15.5, -13.25, -11.25):                                           # the nasal knobs
    for sx in (-1, 1):
        knob(head, sx * 1.0, -3.5, z, 0.9, "y-")
# the CROWN OF HORNS: on each squamosal a cluster of long, sharp spikes sweeping back, up and out from the back corners
# of the skull (the longest at the back), with shorter ones round them, and a few short ones along the sides
hi = 0
def horn(x, y, z, length, pitch, roll, base):
    """A long bony spike growing from the skull (a quill: tapering, banded root to tip), pitched back (-x rot) and
    rolled outward (z rot)."""
    global hi
    quill("head", f"horn{hi}", (q(x), q(y), q(z)), (pitch + rng.uniform(-0.06, 0.06), 0, roll + rng.uniform(-0.05, 0.05)),
          base, length, levels=4, region="spike")
    hi += 1
for sx in (-1, 1):
    horn(sx * 2.0, -3.0, 0.5, 9.5, -0.95, sx * 0.45, 2.0)      # the great horns at the back corners
    horn(sx * 3.25, -2.25, -0.25, 8.5, -0.8, sx * 0.85, 2.0)
    horn(sx * 1.0, -4.0, 0.75, 7.0, -1.15, sx * 0.2, 1.75)
    horn(sx * 3.75, -1.0, 0.75, 6.25, -1.3, sx * 0.95, 1.75)
    horn(sx * 4.0, -2.5, -2.25, 4.75, -0.5, sx * 1.15, 1.5)     # shorter spikes round the sides of the shelf
    horn(sx * 3.75, -3.25, -4.5, 3.25, -0.3, sx * 1.25, 1.0)
    knob(head, sx * 4.25, -1.75, -1.5, 1.0, "x+" if sx > 0 else "x-")      # cheek knobs
horn(0, -4.5, 1.0, 5.0, -1.3, 0.0, 1.5)                                    # one in the middle at the back
EYE_X = 4.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.5, 0.5), -3.25, -10.0, 0.5, 2.5, 2.75, "eye")            # the eye: big, under the dome's rim
    cube(head, xo(-4.5, 0.5), -0.5, -10.75, 0.5, 0.75, 3.5)                  # lower rim of the orbit
    knob(head, xo(-4.75, 0.0) if sx < 0 else 4.75, -4.0, -9.75, 0.8, "x+" if sx > 0 else "x-")   # brow knob
    cube(head, xo(-3.0, 0.5), -1.75, -16.0, 0.5, 1.0, 5.5)                   # the lip line
    n = part(f"nostril{LR}", "head", (sx * 2.1, -2.0, -17.75), field=True, region="head")   # (out to the skin: visible)
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -4.75, -8.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.5, 3.0, "skin")

jaw = part("jaw", "head", (0, 2.75, -9.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -2.5, -0.5, -9.75, 5.0, 1.5, 9.75, "skin", {"top": "mouth"})
bevel(jaw, -2.25, 0.75, -9.25, 4.5, 1.75, 9.0)                               # the deep lower jaw
cube(jaw, -2.0, -0.75, -10.0, 4.0, 2.0, 1.75, "beak", {"top": "mouth"})       # the lower beak
bevel(jaw, -3.5, -1.0, -1.5, 7.0, 3.25, 3.5)                                  # jaw joint
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.25, -0.5, -7.0, 2.5, 0.75, 6.75, "tongue")

# the "crests": the knobbed corners of the cheeks (they twitch with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 3.75, 1.75, -3.0), field=True, region="head")
    cube(c, -0.625, -0.5, -0.75, 1.25, 1.25, 1.5, "horn")
    cube(c, -0.375, 0.5, 0.25, 0.75, 1.0, 1.0, "horn")

# ============================================================== tail: long, deep at the base and stiffened by a lattice of
# bony tendons (held straight out, it barely bends)
TAIL_W = [10.5, 9.0, 7.75, 6.5, 5.5, 4.75, 4.0, 3.25, 2.5, 2.0]
TAIL_H = [11.5, 9.75, 8.25, 7.0, 6.0, 5.0, 4.25, 3.5, 2.75, 2.0]
TAIL_L = [8.0, 8.0, 7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0]
TAIL_R = [-0.08, -0.02, 0.0, 0.02, 0.02, 0.02, 0.01, 0.0, 0.0, -0.01]
prev, pv = "hips", (0, -2.5, 9.25)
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
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: strong, mid-length legs - heavy thighs, sturdy shins,
# three broad, blunt-clawed forward toes and a small inner toe (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.25), (4.75, 10.75, 6.75), n=8, m=3)     # the big drumstick
    ellipsoid(th, (0, 15.5, -1.0), (3.0, 3.25, 3.5), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.0, 0.75), (3.25, 7.5, 3.75), n=6, m=3)               # the calf
    ellipsoid(sh, (0, 11.5, 0.25), (2.25, 5.0, 2.5), n=4, m=2)               # lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.0, 7.75, 2.25), n=5, m=2)                  # the stout metatarsus
    ellipsoid(mt, (0, 11.5, 0), (2.25, 1.75, 2.25), n=3, m=2)                # ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.75, 0, -3.25, 5.5, 3.0, 5.5)
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 6.0)), (2, (sx * 1.75, -sx * 0.24, 5.0))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.125, 0.5, -tl * 0.55, 2.25, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.0, 0.25, -tl * 0.5, 2.0, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.0, 0.75], [1.25, 1.0], 0.2, depth_scale=1.0)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.75, 0.25, -2.5), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -1.0, 0.5, -3.0, 2.0, 2.25, 3.5)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.75), (0.12, 0, 0), region="foot")
    cube(s2, -0.875, 0.25, -2.25, 1.75, 1.75, 2.5)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.0), (-1.45, 0, 0), [1.0, 0.75], [1.0, 0.75], 0.2)

# ============================================================== arms: short and small, with five-fingered hands (four here)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 5.3, 4.0, -25.0), (0.45, 0, -sx * 0.12), field=True, region="arm")   # (its slimmer chest: tucked in to touch it)
    ellipsoid(ua, (0, 2.75, 0), (1.75, 3.5, 1.9), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 5.75, 0), (-1.35, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.25, 0), (1.4, 2.75, 1.5), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 4.75, 0), (0.6, 0, 0), field=True, region="arm")
    cube(hd, -1.5, 0, -0.75, 3.0, 1.75, 1.5)
    fingers = [(-1.0, 2.5, 0.15, 0.9), (0.0, 2.75, 0.0, 0.9), (1.0, 2.5, -0.15, 0.9), (sx * 1.5, 1.5, sx * 0.5, 0.6)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 1.5, -0.25 if not thumb else -0.5),
                  (0.2 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, q(fl * 0.55), 0.75)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.15, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.25, q(fl * 0.45)), 0.5)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.15, 0, 0), [0.75], [0.5], 0.15)

# ============================================================== a low row of small knobbly scales down the neck, back and tail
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
            scute(parent, f"spike{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, 0),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-6, -1, 2.5), [(0, 1.0)], 1.0, 0.75, -0.3, "neck", lift=0.5)
scute_row("neck2", frange(-6, -1, 2.5), [(0, 1.0)], 1.0, 0.75, -0.3, "neck", lift=0.5)
scute_row("neck1", frange(-6, -1, 2.5), [(0, 1.0)], 1.0, 0.75, -0.3, "neck", lift=0.5)
scute_row("body", frange(-27, -2, 3.0), [(-1.75, 0.9), (1.75, 0.9)], 1.25, 0.75, -0.3, "back", lift=0.5)
scute_row("hips", frange(-5, 9, 3.0), [(-1.75, 0.9), (1.75, 0.9)], 1.25, 0.75, -0.35, "back", lift=0.5)
for n in range(1, 7):
    l = TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.1)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 1.25 * scale, 0.75 * scale, -0.4, "tail", lift=0.4)

EYES = [(sx * (EYE_X + 0.25), -2.0, -8.625) for sx in (-1, 1)]
print("scutes", oi)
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
