"""Titanis walleri, the North American terror bird (Phorusrhacidae; Pliocene - early Pleistocene of Florida and Texas,
~5-1.8 million years ago) - geometry on the shared biped rig (the Troodon's / Coelurus' frame: the same part names and
leg pivot lengths, so every animation and the gait calibration carry over), built as a BIRD: a short, deep, rounded body
with no bony tail (a stub carrying a fan of drooping tail plumes), a long, thick S-curved neck, small wings, long legs.
The renderer scales it to the hips ~1.1 blocks up and the crown ~1.95 blocks up (Titanis.TITANIS_MODEL_SCALE: a bird of
~2 m and ~150 kg - Baskin 1995; Chandler 1994; Gould & Quitmyer 2005). Minecraft model space: y down, front = -z,
1 unit = 1/16 block (before the renderer's model scale).

 - the HEAD: one of the largest skulls of any bird (~36-56 cm): tall and narrow, a short braincase behind a massive,
   deep, laterally flattened upper beak whose tip ends in a sharp downward HOOK over the lower beak - the "hatchet";
   heavy bony brows over the eyes (a fierce look), slit nostrils high on the beak; no teeth
 - a crest of long plumes on the nape (the rig's crests: they rise in its display)
 - a long, thick, strongly muscled neck (the hatchet strikes are driven by it), ruffed with feathers
 - SMALL WINGS, too small to fly but stoutly built: a fan of short quills and a clawed digit (Chandler 1994); spread in
   the display (the rig's arm fan)
 - long legs: feathered "drumsticks", bare scaly shins and a long, slender tarsometatarsus (a runner's); three forward
   toes with toe II held up off the ground carrying an enlarged hooked claw (~8 cm: a seriema's), a small hallux
 - a shaggy coat of contour feathers (the "feather" group)
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1963)       # (Brodkorb named Titanis walleri in 1963)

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


# ============================================================== torso: a bird's - short, deep and rounded, carried a
#                                                                little nose-up over the long legs
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (7.25, 8.0, 8.5), n=8, m=3)                # the rump & haunches
ellipsoid(hips, (0, -7.25, 0.5), (4.25, 2.5, 8.0), n=4, m=2, clip=(-99, -5.5))   # the synsacrum's ridge
ellipsoid(hips, (0, 4.75, -1.5), (4.0, 3.0, 4.5), n=3, m=2)               # the belly under the hips

body = part("body", "hips", (0, -1.5, -7), (-0.16, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.75, -3.5), (7.5, 8.25, 6.5), n=6, m=3)             # the waist
ellipsoid(body, (0, -1.0, -11.5), (8.0, 9.5, 8.25), n=8, m=3)             # the deep, rounded chest
ellipsoid(body, (0, -6.75, -9.0), (4.5, 2.5, 9.5), n=4, m=2, clip=(-99, -6.0))   # the back
ellipsoid(body, (0, -3.5, -18.5), (6.25, 6.75, 5.5), n=6, m=3)            # the shoulders / the base of the neck
rib = part("ribcage", "body", (0, 5.5, -11.5), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (6.75, 4.5, 7.75), n=5, m=3, clip=(-1, 99))   # the breast and belly (it breathes)

# ============================================================== neck: long, thick and muscular, carried in an S - the
#                                                                engine of the hatchet strikes
neck1 = part("neck1", "body", (0, -5.0, -21.5), (-0.95, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (4.5, 4.75, 6.0), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.0), (0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (3.9, 4.25, 5.75), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 3.0, -4.25), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (2.5, 1.5, 4.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -9.0), (0.55, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.0), (3.5, 4.0, 5.25), n=6, m=3, axis="z")

# ============================================================== head: a short braincase behind a massive, tall, narrow
#                                                                beak ending in the downward hook
head = part("head", "neck3", (0, -0.75, -8.0), (0.45, 0, 0), field=True, region="head")
MB = {"bottom": "mouth"}
bevel(head, -3.5, -9.0, -8.0, 7.0, 8.75, 10.5)                              # the braincase
bevel(head, -3.75, -4.25, -6.5, 7.5, 5.0, 6.0)                              # the jaw muscles / cheeks
cube(head, -2.5, -9.75, -6.5, 5.0, 1.0, 7.5)                                # the crown
# the beak: tall and laterally flattened, the culmen curving down to the hook (stepped so it reads blocky)
bevel(head, -2.75, -9.75, -15.0, 5.5, 9.5, 8.25, "beak", faces_full=MB)
bevel(head, -2.25, -9.25, -19.5, 4.5, 9.0, 4.75, "beak", faces_full=MB)
bevel(head, -1.875, -8.25, -22.5, 3.75, 8.0, 3.25, "beak", faces_full=MB)
cube(head, -1.5, -7.0, -24.25, 3.0, 6.75, 2.0, "beak", MB)                  # the swollen tip ...
cube(head, -1.25, -5.5, -25.5, 2.5, 6.0, 1.5, "beak", MB)
cube(head, -1.0, 0.5, -25.5, 2.0, 2.5, 2.0, "beak")                        # ... hooking down past the lower beak's tip ...
cube(head, -0.75, 3.0, -25.0, 1.5, 1.75, 1.75, "beak")                      # ... to a sharp point,
cube(head, -0.5, 4.75, -24.5, 1.0, 1.0, 1.25, "beak")                       # curving back under
cube(head, -0.75, -10.25, -18.5, 1.5, 0.75, 11.0, "beak")                   # the keel of the culmen
cube(head, -0.625, -9.0, -22.75, 1.25, 0.75, 4.5, "beak")
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-2.5, 0.25), -2.0, -21.5, 0.25, 1.5, 13.0, "beak")       # the cutting edge (tomium), a little proud
EYE_C = (3.75, -5.375, -6.75)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.25, 1.0), -6.75, -8.375, 1.0, 2.75, 3.25, "eye")      # the eye, under ...
    cube(head, xo(-4.5, 1.5), -8.5, -9.25, 1.5, 1.75, 5.0)                  # ... the heavy bony brow (the fierce look)
    cube(head, xo(-4.0, 0.75), -4.0, -8.25, 0.75, 0.75, 3.0)                # the orbit's lower rim
    n = part(f"nostril{LR}", "head", (sx * 2.3, -7.25, -14.25), field=True, region="head")
    cube(n, -0.25, -0.25, -0.75, 0.5, 0.5, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 3.8, -7.0, -6.75), field=True, region="head")
    cube(lid, -0.55, 0, -1.65, 1.1, 2.5, 3.3, "lid")

jaw = part("jaw", "head", (0, -0.25, -5.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -2.5, 0.25, -9.5, 5.0, 3.5, 9.0, "beak", {"top": "mouth"})          # the deep lower beak, narrowing ...
cube(jaw, -2.0, 0.25, -14.5, 4.0, 3.0, 5.25, "beak", {"top": "mouth"})
cube(jaw, -1.5, 0.25, -17.5, 3.0, 2.5, 3.25, "beak", {"top": "mouth"})       # ... to its tip, behind the hook
bevel(jaw, -3.25, -0.25, -1.5, 6.5, 4.5, 4.5)                                # the gape and the jaw joint
tongue = part("tongue", "jaw", (0, 0.25, -2.5), field=True, region="head")
cube(tongue, -1.0, -0.5, -11.0, 2.0, 0.75, 11.0, "tongue")

# the nuchal crest: plumes on the crown and nape that rise and fan in its display (the rig's crests)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 1.25, -9.25, -1.5), (-0.7, sx * 0.12, sx * 0.18), field=True, region="head")
    for k in range(4):                                                       # flat plumes, longer toward the nape
        ln = 4.5 + k * 1.1
        cube(c, -0.75, -ln, -0.25 + k * 1.2, 1.5, ln, 0.5, "feather")
        cube(c, -0.5, -ln - 1.25, -0.25 + k * 1.2, 1.0, 1.5, 0.5, "feather")

# the whole head built above at 1.25x: brought down to its real size (~21 units from the occiput to the hook: ~48 cm at
# the renderer's scale - the upper end of the 36-56 cm estimates for Titanis' skull)
HS = 0.8
def _shrink(name):
    p = BYNAME[name]
    for c in p["cubes"]:
        for k in ("x", "y", "z"):
            c[k] = q(c[k] * HS)
        for k in ("w", "h", "d"):
            c[k] = max(STEP, q(c[k] * HS))
    if name != "head":
        p["pivot"] = tuple(q(v * HS) for v in p["pivot"])
for _p in [pp["name"] for pp in PARTS if pp["name"] == "head" or (pp["parent"] in ("head", "jaw"))]:
    _shrink(_p)
EYE_C = tuple(q(v * HS) for v in EYE_C)

# ============================================================== tail: no bony tail - a short stub (the pygostyle) under a
#                                                                fan of long, drooping tail plumes
prev, pv = "hips", (0, -3.5, 9.25)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (-0.35 if i == 0 else 0.0, 0, 0), field=True, region="tail")
    if i == 0:
        ellipsoid(t, (0, 0, 1.75), (5.0, 4.25, 3.25), n=4, m=3, axis="z")
    elif i == 1:
        ellipsoid(t, (0, 0, 0.75), (3.0, 2.5, 1.75), n=3, m=2, axis="z")
    prev, pv = nm, ((0, 0, 3.5) if i == 0 else (0, 0, 1.0))
vi = 0
for seg, spreads, L, droop in (("tail1", (0.0, 0.3, 0.62, 0.95), 13.0, -0.55), ("tail2", (0.15, 0.45, 0.8), 15.0, -0.5),
                               ("tail3", (0.0, 0.28), 14.0, -0.45)):
    for k, sp in enumerate(spreads):
        sides = (0,) if sp == 0.0 else (-1, 1)
        for sx in sides:
            ln = L * (1.0 - 0.08 * k) * rng.uniform(0.92, 1.06)
            vane(seg, f"tailFan{vi}", (sx * 0.75, -1.0 + 0.25 * k, 1.5 if seg == "tail1" else 0.5), (droop - 0.05 * k, sx * sp, 0),
                 ln, 2.5 - 0.15 * k, along="x", group="feather"); vi += 1

# ============================================================== legs: long, a runner's (the rig's pivot lengths) -
#                                                                feathered drumsticks, bare scaly shins and feet
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 6.0, -0.5), (5.0, 12.25, 6.5), n=8, m=3)      # the big drumstick
    ellipsoid(th, (0, 16, -1.0), (3.25, 3.0, 3.75), n=4, m=2)              # the knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.5, 0.75), (3.0, 8.0, 3.5), n=6, m=3)                # the calf, high on the tibiotarsus
    ellipsoid(sh, (0, 12.5, 0.25), (1.9, 3.75, 2.1), n=3, m=2)             # its slender lower end
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.5, 7.75, 1.75), n=5, m=2)                 # the long, slender tarsometatarsus
    ellipsoid(mt, (0, 0.5, 0), (1.9, 1.6, 2.1), n=2, m=2)                   # the ankle
    for k in range(5):                                                       # the big scales (scutes) down its front
        cube(mt, -1.0, 2.0 + k * 2.25, -1.875, 2.0, 1.75, 0.5, "scute")
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.5, 0, -3.0, 5.0, 3.0, 5.0)
    # the two weight-bearing toes (III middle, IV outer)
    for j, (tx, yaw, tl) in ((1, (-sx * 0.25, 0.0, 7.75)), (2, (sx * 1.75, -sx * 0.26, 6.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.875, 0.5, -tl * 0.55, 1.75, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.25, 1.0, 0.75], [1.0, 0.75, 0.5], 0.3, depth_scale=0.9)
    # toe II, held up off the ground (a seriema's): the enlarged, hooked claw (~8 cm)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.9, -0.25, -1.75), (-0.45, sx * 0.2, 0), region="foot")
    cube(s1, -0.75, -0.25, -3.0, 1.5, 2.0, 3.25)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.25, -2.75), (-0.4, 0, 0), region="foot")
    cube(s2, -0.625, -0.25, -2.0, 1.25, 1.5, 2.25)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, -0.25, -1.75), (-2.3, 0, 0),
               [1.25, 1.0, 0.75, 0.5], [1.0, 0.75, 0.5, 0.25], 0.42)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 10.75, 1.25), (1.3, 0, 0), [0.5, 0.5], [0.5, 0.25], 0.3)   # the small hallux

# ============================================================== wings: small, stout, folded at the flanks; a fan of short
#                                                                quills and a clawed digit (spread in the display)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 6.75, -2.0, -15.5), (0.75, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 3.25, 0), (1.6, 3.75, 1.75), n=4, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.5, 0), (-2.2, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 2.75, 0), (1.3, 3.25, 1.4), n=4, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 5.75, 0), (0.9, 0, 0), field=True, region="arm")
    cube(hd, -0.875, 0, -0.75, 1.75, 2.5, 1.5)
    for j, (fx, fl) in enumerate(((-0.5, 1.5), (0.25, 2.0), (0.6, 1.25))):   # the fused fingers: stubs inside the wing
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.0, 0.0), (0.2, 0, 0), region="arm", field=True)
        cube(f1, -0.375, 0, -0.375, 0.75, fl, 0.75)
    # the clawed digit (the alula): a short, stout finger with a hooked claw, standing out at the wrist
    f3 = part(f"{nm}Finger3a", f"{nm}Hand", (sx * 0.75, 0.75, -0.75), (-0.35, 0, sx * 0.5), region="arm", field=True)
    cube(f3, -0.375, 0, -0.375, 0.75, 1.5, 0.75)
    claw_chain(f"{nm}Finger3a", f"{nm}Claw3_", (0, 1.3, 0), (0.3, 0, 0), [1.0, 0.75, 0.5], [0.75, 0.5, 0.25], 0.45)
    for k in range(4):                                                       # secondaries along the forearm
        vane(f"{nm}Forearm", f"{nm}Secondary{k}", (0, 0.75 + k * 1.3, 1.0), (0.3 + 0.05 * k, 0, 0),
             5.5 + k * 0.5, 2.0, group="feather")
    for k in range(3):                                                       # primaries off the hand
        vane(f"{nm}Hand", f"{nm}Primary{k}", (0, 0.5 + k * 0.6, 0.6), (0.5 + 0.12 * k, 0, 0), 8.0 - k * 0.75, 2.0,
             group="feather")

# ============================================================== the feather coat (the "feather" group): shaggy
fi = 0
feather_row("head", frange(-5.0, 1.0, 1.75), -7.75, [(-1.25, 0.65), (1.25, 0.65)], 1.25, 2.0, -1.3, 0.5)          # the crown
feather_row("neck3", frange(-7.0, -0.5, 1.75), -3.75, [(0, 1.0), (-2.4, 0.85), (2.4, 0.85)], 2.5, 3.75, -1.35, 0.9)
feather_row("neck2", frange(-8.0, -0.5, 1.75), -4.0, [(0, 1.0), (-2.75, 0.85), (2.75, 0.85)], 2.75, 4.25, -1.35, 0.95)
feather_row("neck1", frange(-8.5, -0.5, 1.75), -4.5, [(0, 1.0), (-3.25, 0.9), (3.25, 0.9)], 3.0, 5.0, -1.3, 1.0)
feather_row("body", frange(-20.5, -1.5, 2.5), -9.25, [(0, 1.0), (-4.25, 0.9), (4.25, 0.9)], 3.25, 5.5, -1.3, 1.0)
feather_row("hips", frange(-5, 6, 2.25), -9.0, [(0, 1.0), (-4.0, 0.9), (4.0, 0.9)], 3.25, 5.5, -1.3, 1.0)
feather_row("tail1", frange(0.5, 3.0, 2.25), -3.75, [(0, 0.9), (-2.25, 0.8), (2.25, 0.8)], 3.0, 5.0, -1.4, 1.0)
for sx, nm in ((1, "left"), (-1, "right")):                                  # the shaggy "trousers" on the drumsticks
    for k, (yy, zz) in enumerate(((3.0, 4.0), (7.0, 4.25), (11.0, 3.75), (14.5, 2.75))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 3.5, yy, zz), (-2.6 + 0.1 * k, 0, sx * 0.25), 3.25, 5.5 - 0.5 * k); fi += 1
    for k in range(2):                                                       # coverts over the wing
        feather(f"{nm}UpperArm", f"feather{fi}", (sx * 0.75, 1.5 + k * 3.0, 1.0), (-2.4 + 0.12 * k, 0, sx * 0.25), 2.25, 3.75 - 0.5 * k); fi += 1

EYES = [(sx * EYE_C[0], EYE_C[1], EYE_C[2]) for sx in (-1, 1)]
print("feathers", fi, "tail fan", vi)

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

