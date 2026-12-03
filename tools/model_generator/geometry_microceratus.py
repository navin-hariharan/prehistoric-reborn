"""Microceratus - geometry on the shared biped rig (the Velociraptor's / Compsognathus' frame: the same part names and leg
pivot lengths, so every animation and the gait calibration carry over), modelled after the real animal (Microceratus
gobiensis, the Late Cretaceous of Inner Mongolia - first named Microceratops in 1953 - and its kin among the small
basal ceratopsians): about 60 cm long; the renderer scales it to true size (Microceratus.MODEL_SCALE).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the model scale).

 - a big head for its size: a deep, short skull with a hooked, parrot-like beak (the rostral bone over a small
   predentary), flaring cheek bosses (the "crests" here), big eyes set high, and a small thin frill swept back and up
   over the neck (material "frill")
 - a short, thick neck; a compact, deep-bellied body (a plant-eater's gut)
 - long, slender runner's legs with three forward toes with blunt claws and a small inner toe
 - short arms with small, blunt-clawed hands (it runs on two legs and feeds on all fours now and then)
 - a medium-length tail, deep at the base, tapering to a point
 - a faint row of small scales down the back and tail
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1953)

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
    """A small blunt bony knob growing out of the skull along `out` ('x+', 'x-', 'z+', 'y-', 'y+')."""
    s = size
    b, t = max(0.5, q(s)), max(0.5, q(s * 0.55))
    L1, L2 = max(0.5, q(s * 0.75)), max(0.25, q(s * 0.6))
    if out == "x+":
        cube(p, x - 0.25, y - b / 2, z - b / 2, L1 + 0.25, b, b, mat); cube(p, x + L1 - 0.25, y - t / 2, z - t / 2, L2 + 0.25, t, t, mat)
    elif out == "x-":
        cube(p, x - L1, y - b / 2, z - b / 2, L1 + 0.25, b, b, mat); cube(p, x - L1 - L2, y - t / 2, z - t / 2, L2 + 0.25, t, t, mat)
    elif out == "z+":
        cube(p, x - b / 2, y - b / 2, z - 0.25, b, b, L1 + 0.25, mat); cube(p, x - t / 2, y - t / 2, z + L1 - 0.25, t, t, L2 + 0.25, mat)
    elif out == "y+":
        cube(p, x - b / 2, y - 0.25, z - b / 2, b, L1 + 0.25, b, mat); cube(p, x - t / 2, y + L1 - 0.25, z - t / 2, t, L2 + 0.25, t, mat)
    else:   # "y-": up
        cube(p, x - b / 2, y - L1, z - b / 2, b, L1 + 0.25, b, mat); cube(p, x - t / 2, y - L1 - L2, z - t / 2, t, L2 + 0.25, t, mat)

# ============================================================== torso: compact and deep-bellied (a plant-eater's gut),
# light in front - a little runner
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.25, 1.5), (5.75, 6.75, 9.0), n=8, m=3)                # pelvis & haunches
ellipsoid(hips, (0, -6.5, 2.0), (3.0, 2.5, 8.0), n=4, m=2, clip=(-99, -4.5))   # sacrum ridge

body = part("body", "hips", (0, -1.25, -8), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.5, -4.5), (5.5, 6.5, 6.5), n=6, m=3)                # the waist
ellipsoid(body, (0, -0.5, -13.5), (6.25, 7.75, 8.75), n=8, m=3)            # a deep, round belly
ellipsoid(body, (0, -6.0, -12), (3.0, 2.25, 10.0), n=4, m=2, clip=(-99, -4.5))  # dorsal muscle line
ellipsoid(body, (0, -3.0, -21.5), (5.0, 5.5, 5.0), n=6, m=3)               # shoulders / neck base
rib = part("ribcage", "body", (0, 4.5, -14), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (5.5, 4.0, 7.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: short and thick (it carries a big head)
neck1 = part("neck1", "body", (0, -3.5, -24.5), (-0.42, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -2.5), (3.75, 4.0, 3.5), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -4.5), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.25), (3.5, 3.75, 3.25), n=5, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.5, -2.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.5, 1.25, 3.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -4.25), (0.18, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -2.25), (3.25, 3.5, 3.25), n=5, m=3, axis="z")

# ============================================================== head: big for the body - a deep, short skull with a
# parrot-like hooked beak (the rostral bone), flaring cheeks, big eyes set high, and a small frill swept back over the neck
head = part("head", "neck3", (0, -0.25, -4.0), (0.30, 0, 0), field=True, region="head")
bevel(head, -3.75, -5.75, -9.0, 7.5, 7.75, 9.25)                            # cranium & braincase
bevel(head, -4.25, -2.5, -7.75, 8.5, 5.0, 6.75)                             # the jaw muscles (wide cheeks)
bevel(head, -2.5, -5.0, -14.5, 5.0, 6.25, 6.0, faces_full={"bottom": "mouth"})   # the short, deep snout
cube(head, -2.0, -4.5, -16.25, 4.0, 5.75, 2.0, "skin", {"bottom": "mouth"})     # the snout's front (the beak's root)
bevel(head, -1.75, -4.0, -18.0, 3.5, 5.0, 2.25, "beak", faces_full={"bottom": "mouth"})   # the upper beak (rostral): wide at the root
cube(head, -1.25, -3.25, -19.25, 2.5, 4.25, 1.5, "beak")                       # ... narrowing ...
cube(head, -0.75, -2.25, -20.25, 1.5, 3.25, 1.25, "beak")                      # ... to a narrow, keeled edge
cube(head, -0.5, 0.5, -20.75, 1.0, 2.0, 1.5, "beak")                         # ... hooked down at the tip, like a parrot's
cube(head, -1.0, -5.5, -15.5, 2.0, 0.75, 6.75)                               # nasal ridge
EYE_X = 3.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.0, 0.5), -4.0, -8.25, 0.5, 2.5, 3.0, "eye")             # the eye: big, set high
    cube(head, xo(-4.0, 1.0), -5.75, -8.75, 1.0, 1.0, 4.0)                   # brow over the orbit
    cube(head, xo(-4.0, 0.5), -1.25, -8.5, 0.5, 0.75, 3.5)                   # lower rim of the orbit
    cube(head, xo(-3.0, 0.5), -1.5, -15.0, 0.5, 1.0, 5.5)                    # the lip line
    n = part(f"nostril{LR}", "head", (sx * 1.5, -3.75, -15.75), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -6.25, -6.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.5, 3.5, "skin")

jaw = part("jaw", "head", (0, 1.75, -7.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -2.0, -0.5, -9.0, 4.0, 1.5, 9.0, "skin", {"top": "mouth"})
bevel(jaw, -2.5, 0.75, -8.5, 5.0, 2.5, 8.5)                                 # the deep lower jaw
cube(jaw, -1.5, -0.75, -10.75, 3.0, 2.5, 2.25, "beak", {"top": "mouth"})       # the lower beak (predentary)
cube(jaw, -1.0, -0.25, -12.0, 2.0, 1.75, 1.5, "beak", {"top": "mouth"})       # ... a scoop under the hook
bevel(jaw, -3.75, -1.0, -1.5, 7.5, 3.5, 3.5)                                  # jaw joint
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.25, -0.5, -6.5, 2.5, 0.75, 6.25, "tongue")

# the "crests": the jugal bosses, the small bony points flaring from the cheeks (they twitch with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 4.0, 1.25, -5.0), field=True, region="head")
    knob(c, 0, 0, 0, 1.25, "x+" if sx > 0 else "x-")

# the frill: a small, thin plate of bone swept back and up from the back of the skull, over the neck
FRILL_H = 7.25
frill = part("frill", "head", (0, -3.25, -1.75), (-1.2, 0, 0), region="head")     # rooted in the back of the skull
ROWS = [(0.0, 1.75, 7.5), (1.75, 1.75, 9.5), (3.5, 1.5, 10.5), (5.0, 1.25, 10.0), (6.25, 1.0, 7.5)]   # (from, height, width)
for k, (y0, hh, ww) in enumerate(ROWS):
    cube(frill, -ww / 2, -y0 - hh - (0.25 if k else 0.0), -0.5 + 0.125 * k, ww, hh + (0.25 if k else 0.0), 1.0 - 0.25 * (k // 2), "frill")
cube(frill, -1.0, -6.5, -0.75, 2.0, 6.5, 1.5, "frill")                     # the thickened midline (parietal bar)
for sx in (-1, 1):                                                          # the thickened rim (squamosals)
    cube(frill, sx * 4.75 - 0.5, -5.75, -0.625, 1.0, 3.25, 1.25, "frill")

# a big head for so small an animal (a basal ceratopsian's skull is about a fifth of its length): scale the head and
# everything on it about the head's pivot
HEAD_S = 1.3
def _scale_part(p, k, pivot_too):
    if pivot_too:
        p["pivot"] = tuple(q(v * k) for v in p["pivot"])
    for c in p["cubes"]:
        for a in ("x", "y", "z"):
            c[a] = q(c[a] * k)
        for a in ("w", "h", "d"):
            c[a] = max(STEP, q(c[a] * k))
_scale_part(head, HEAD_S, False)
for _p in PARTS:
    if _p["parent"] in ("head", "jaw"):
        _scale_part(_p, HEAD_S, True)
EYE_X = EYE_X * HEAD_S
FRILL_H = FRILL_H * HEAD_S

# ============================================================== tail: medium length, deep at the base, tapering
TAIL_W = [8.5, 7.25, 6.25, 5.25, 4.5, 3.75, 3.0, 2.5, 2.0, 1.5]
TAIL_H = [9.5, 8.0, 6.75, 5.75, 4.75, 4.0, 3.25, 2.5, 2.0, 1.5]
TAIL_L = [7.5, 7.5, 7.0, 7.0, 6.75, 6.5, 6.0, 5.5, 5.0, 4.5]
TAIL_R = [-0.10, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.02, 0.0, -0.02]
prev, pv = "hips", (0, -2.25, 9.0)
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
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 1.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: long and slender (a runner), three forward toes
# with blunt claws and a small inner toe (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.5), (4.5, 11.25, 6.5), n=8, m=3)       # the drumstick
    ellipsoid(th, (0, 16, -1.0), (2.75, 2.75, 3.25), n=4, m=2)              # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.0, 0.5), (2.5, 9.0, 2.75), n=6, m=3)                # long shin
    ellipsoid(sh, (0, 13.5, 0.25), (1.75, 2.75, 2.0), n=3, m=2)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.6, 7.75, 1.85), n=5, m=2)                 # long metatarsus
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.25, 0, -3.0, 4.5, 3.0, 5.0)
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 6.0)), (2, (sx * 1.5, -sx * 0.24, 5.0))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.875, 0.5, -tl * 0.55, 1.75, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.0, 0.75], [1.0, 0.75], 0.2, depth_scale=1.0)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.5, 0.25, -2.5), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -0.875, 0.5, -2.5, 1.75, 2.25, 3.0)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.25), (0.12, 0, 0), region="foot")
    cube(s2, -0.75, 0.25, -2.0, 1.5, 1.75, 2.25)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -1.75), (-1.45, 0, 0), [0.75, 0.5], [0.75, 0.5], 0.2)

# ============================================================== arms: short and slight, small hands with blunt claws
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 4.75, 3.5, -21.0), (0.40, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 2.5, 0), (1.4, 3.25, 1.5), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 5.25, 0), (-1.35, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.25, 0), (1.15, 2.75, 1.25), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 4.75, 0), (0.6, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -0.75, 2.5, 1.75, 1.5)
    fingers = [(-0.75, 2.25, 0.15, 0.9), (0.0, 2.5, 0.0, 0.9), (0.75, 2.25, -0.15, 0.9), (sx * 1.25, 1.25, sx * 0.5, 0.6)]
    for j, (fx, fl, fz, sc) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * (1 if thumb else sx), 1.5, -0.25 if not thumb else -0.5),
                  (0.2 if not thumb else -0.25, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, q(fl * 0.55), 0.75)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.15, 0, 0), region="arm")
        cube(f2, -0.25, 0, -0.25, 0.5, max(0.25, q(fl * 0.45)), 0.5)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.15, 0, 0), [0.5], [0.5], 0.15)

# ============================================================== a faint row of small scales down the back and tail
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

scute_row("body", frange(-21, -2, 2.75), [(0, 1.0)], 1.0, 0.5, -0.3, "back", lift=0.5)
scute_row("hips", frange(-5, 9, 2.75), [(0, 1.0)], 1.0, 0.5, -0.35, "back", lift=0.5)
for n in range(1, 6):
    l = TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.12)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 2.75), [(0, 1.0)], 1.0 * scale, 0.5 * scale, -0.4, "tail", lift=0.4)

EYES = [(sx * (EYE_X + 0.25 * HEAD_S), -2.75 * HEAD_S, -6.75 * HEAD_S) for sx in (-1, 1)]
# a dark band through the eye (painted by the generic skin code when a scheme asks for it), from STRIPE (left side; mirrored)
STRIPE = [("head", (2.5 * HEAD_S, -3.0 * HEAD_S, -14.0 * HEAD_S)), ("head", (EYE_X + 0.5, -2.75 * HEAD_S, -6.75 * HEAD_S)), ("head", (4.25 * HEAD_S, -2.0 * HEAD_S, -2.0 * HEAD_S)),
          ("neck3", (3.25, 0.0, -2.0)), ("neck2", (3.5, 0.25, -2.0)), ("neck1", (3.75, 0.5, -2.0)), ("body", (5.0, -2.0, -21.0))]
STRIPE_W = [0.45, 0.55, 0.55, 0.5, 0.5, 0.45, 0.35]
BEAK_TIP_Z = (-16.0 * HEAD_S, -20.5 * HEAD_S)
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
