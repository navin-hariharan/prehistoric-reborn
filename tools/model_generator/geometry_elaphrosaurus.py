"""Elaphrosaurus bambergi - the "light-footed lizard" of the Tendaguru beds, Tanzania (Late Jurassic, ~154-150 Ma;
Janensch 1920): a lightly built ceratosaur about 6 m long - built on the Gallimimus' geometry (geometry_gallimimus.py: the
same rig and part names, so its runner's gait carries over), made its own after the skeleton (Rauhut & Carrano 2016):
 - a LONG, LOW, slender torso (long dorsal vertebrae) and a LONG NECK - longer than the Gallimimus'
 - tiny, VESTIGIAL ARMS: very short forearms, a small hand with four stubby fingers (like its cousin Limusaurus)
 - a small, light head with a short toothless beak (Limusaurus' adults lost their teeth: it may have done the same)
 - very long, slender runner's legs; a long, thin tail
(The Gallimimus' notes follow.)
Gallimimus - geometry on the shared rig (the Velociraptor's frame: the same part names and leg pivot lengths, so every
animation and the gait calibration carry over), modelled after the real animal (Gallimimus bullatus, the Nemegt
Formation of Mongolia: about 6 m long, 1.9 m at the hip); the renderer scales it to true size
(Gallimimus.GALLI_MODEL_SCALE). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the model scale).

 - a small, light head with big eyes on the sides (a wide field of view) and a long, flat, toothless beak with a blunt,
   rounded, duck-like tip
 - a long, slender neck carried high in an S-curve; a compact, deep-chested body (a big gut: mostly a plant-eater)
 - very long runner's legs (a muscular drumstick thigh, long slim shins and metatarsi), three forward toes with short,
   blunt claws and no hallux - an ostrich's build
 - slender arms with long hands: three long, nearly straight fingers of about equal length
 - a slender, stiff tail held out straight as a counterbalance
 - a low row of small scales down the back; the feathered skins add a shaggy coat of feather tufts, a crest down the
   neck, wing-like plumes on the forearms and a fringe along the tail (group "feather": the renderer shows them only
   on those skins)
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1920)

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

# the head is built at 0.62x the raptor's head (the compy's skull is small for its body) - except the big eyes

def feather(parent, name, pivot, rot, width, length):
    """Flat, slightly tapered tuft of feathers growing up (-y) from its pivot (shown only on the feathered skins)."""
    f = part(name, parent, pivot, rot, region="quill", group="feather")
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

# ============================================================== torso: compact and deep-chested, narrow hips - an ostrich's
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.5), (4.75, 6.5, 8.5), n=8, m=3)                # narrow pelvis, deep haunches
ellipsoid(hips, (0, -6.5, 2.0), (2.75, 2.5, 8.5), n=4, m=2, clip=(-99, -4.5))   # sacrum ridge

body = part("body", "hips", (0, -1.5, -8), (-0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, -2.0, -4.5), (4.5, 6.0, 6.5), n=6, m=3)                # the waist
ellipsoid(body, (0, -1.25, -18.0), (5.25, 7.0, 12.0), n=8, m=3)           # a long, low, slender chest
ellipsoid(body, (0, -6.5, -16.5), (3.0, 2.25, 14.0), n=4, m=2, clip=(-99, -5))  # dorsal muscle line
ellipsoid(body, (0, -3.75, -29.5), (4.25, 5.0, 5.0), n=6, m=3)            # shoulders / neck base
rib = part("ribcage", "body", (0, 4.25, -18), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (4.5, 3.0, 9.5), n=5, m=3, clip=(-1, 99))  # belly (it breathes)

# ============================================================== neck: long, slender, carried high in an S-curve
neck1 = part("neck1", "body", (0, -5.0, -32.5), (-0.95, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -6.75), (2.75, 3.0, 8.25), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -13.0), (0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -6.5), (2.25, 2.5, 8.0), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.25, -4.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (1.75, 1.0, 4.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -12.5), (0.30, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -6.0), (2.0, 2.25, 7.5), n=6, m=3, axis="z")

# ============================================================== head: small and light, big eyes on the sides, a long toothless beak
head = part("head", "neck3", (0, -0.25, -11.75), (0.80, 0, 0), field=True, region="head")
bevel(head, -3.5, -5.25, -7.5, 7.0, 6.5, 8.0)                               # the rounded braincase
bevel(head, -3.25, -2.0, -6.5, 6.5, 4.0, 6.0)                               # jaw muscles
bevel(head, -2.25, -4.5, -14.5, 4.5, 4.25, 8.25, faces_full={"bottom": "mouth"})   # the long, low snout
bevel(head, -1.75, -4.0, -17.5, 3.5, 3.25, 3.5, "beak", faces_full={"bottom": "mouth"})  # a short, pointed beak
cube(head, -1.0, -3.25, -18.25, 2.0, 2.25, 1.0, "beak", {"bottom": "mouth"})          # its narrow tip
cube(head, -0.75, -5.0, -15.0, 1.5, 0.75, 8.5)                               # nasal ridge
EYE_X = 3.5
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.75, 1.0), -5.5, -7.0, 1.0, 1.0, 3.75)                   # brow over the big orbit
    cube(head, xo(-3.75, 0.5), -1.0, -6.0, 0.5, 2.25, 4.0)                   # cheek
    cube(head, xo(-2.5, 0.5), -3.0, -13.75, 0.5, 1.0, 7.0)                   # the lip line
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.25, -6.0, 0.5, 2.5, 2.75, "eye")   # the eye: big, on the side (a wide view)
    cube(head, xo(-3.5, 0.5), -1.75, -7.25, 0.5, 0.75, 3.5)                  # lower rim of the orbit
    n = part(f"nostril{LR}", "head", (sx * 1.4, -3.75, -14.0), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    # (skin-coloured: open, it sits over the eye as a little brow ridge; closed, it covers the eye)
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.75, -4.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.5, 3.0, "skin")

jaw = part("jaw", "head", (0, -0.25, -6.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -2.25, -0.25, -13.25, 4.5, 1.5, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -2.0, 0.75, -12.5, 4.0, 1.5, 11.5)                                # slim lower jaw
cube(jaw, -1.5, -0.5, -12.75, 3.0, 2.0, 1.5, "beak", {"top": "mouth"})        # the lower beak
bevel(jaw, -3.0, -1.0, -1.5, 6.0, 3.25, 4.0)                                 # jaw joint
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.0, -0.5, -9.5, 2.0, 0.75, 9.25, "tongue")

# the "crests": a little ridge of scales behind each eye (they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.25, -5.0, -1.25), field=True, region="head")
    for k in range(3):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -1.0 + k * 0.75, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: slender and stiff, held out straight as a counterbalance
TAIL_W = [8.0, 7.0, 6.0, 5.25, 4.5, 3.75, 3.25, 2.75, 2.25, 1.75]
TAIL_H = [9.0, 7.5, 6.25, 5.25, 4.5, 3.75, 3.25, 2.75, 2.25, 1.75]
TAIL_L = [9.5, 9.5, 9.0, 9.0, 8.5, 8.5, 8.0, 8.0, 7.5, 7.0]
TAIL_R = [-0.10, -0.03, 0.0, 0.02, 0.02, 0.02, 0.02, 0.0, 0.0, -0.02]
prev, pv = "hips", (0, -2.75, 9.0)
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
        cube(t, -0.5, -0.5, TAIL_L[i], 1.0, 1.0, 1.75)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: very long runner's legs - a muscular drumstick, long slim
# shins and metatarsi, three forward toes and no hallux (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 5.75, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.0, -0.25), (3.75, 10.5, 6.0), n=8, m=3)       # the big drumstick (the running muscles)
    ellipsoid(th, (0, 15.5, -1.0), (2.5, 3.0, 3.0), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.0, 0.75), (2.5, 7.5, 3.0), n=6, m=3)                # the calf
    ellipsoid(sh, (0, 11.5, 0.25), (1.5, 5.0, 1.75), n=4, m=2)              # long, thin lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (1.4, 7.75, 1.6), n=5, m=2)                  # the long, slim metatarsus
    ellipsoid(mt, (0, 11.5, 0), (1.6, 1.5, 1.75), n=3, m=2)                 # ankle knob
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.25, 0, -3.0, 4.5, 3.0, 5.0)
    # three forward toes: III (the middle, longest), IV (outer) and II (inner, here Toe0); short, blunt, hoof-like claws
    for j, (tx, yaw, tl) in ((1, (sx * 0.0, 0.0, 7.0)), (2, (sx * 1.5, -sx * 0.22, 5.75))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.75), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -0.875, 0.5, -tl * 0.55, 1.75, 2.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.0, 0.75], [1.0, 0.75], 0.2, depth_scale=1.0)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.5, 0.25, -2.5), (0, sx * 0.22, 0), region="foot")
    bevel(s1, -0.875, 0.5, -3.0, 1.75, 2.25, 3.5)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -2.75), (0.12, 0, 0), region="foot")
    cube(s2, -0.75, 0.25, -2.5, 1.5, 1.75, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.25), (-1.45, 0, 0), [1.0, 0.75], [1.0, 0.75], 0.2)

# ============================================================== arms: TINY and vestigial - a short humerus, a very short
# forearm, a small hand with four stubby fingers (no claws to speak of)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 3.5, 1.0, -28.5), (0.55, 0, -sx * 0.10), field=True, region="arm")
    ellipsoid(ua, (0, 2.25, 0), (1.2, 2.75, 1.3), n=3, m=2)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 4.5, 0), (-1.2, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 1.0, 0), (0.9, 1.5, 1.0), n=3, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 2.25, 0), (0.6, 0, 0), field=True, region="arm")
    cube(hd, -1.0, 0, -0.5, 2.0, 1.25, 1.0)
    fingers = [(-0.6, 1.25, 0.12), (-0.2, 1.5, 0.04), (0.2, 1.25, -0.04), (0.6, 0.75, -0.12)]
    for j, (fx, fl, fz) in enumerate(fingers):
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 1.0, 0.0), (0.2, 0, fz * sx), region="arm", field=True)
        cube(f1, -0.25, 0, -0.25, 0.5, fl, 0.5)

# ============================================================== a low row of small scales down the neck, back and tail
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

scute_row("neck3", frange(-10, -1, 3.0), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("neck2", frange(-10, -1, 3.0), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("neck1", frange(-10, -1, 3.0), [(0, 1.0)], 0.75, 0.5, -0.3, "neck", lift=0.5)
scute_row("body", frange(-31, -2, 3.0), [(0, 1.0)], 1.0, 0.5, -0.3, "back", lift=0.5)
scute_row("hips", frange(-5, 9, 3.0), [(0, 1.0)], 1.0, 0.5, -0.35, "back", lift=0.5)
for n in range(1, 6):
    l = TAIL_L[n - 1]
    scale = max(0.5, 1.0 - (n - 1) * 0.1)
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.5), [(0, 1.0)], 1.0 * scale, 0.5 * scale, -0.4, "tail", lift=0.4)

# ============================================================== plumage (the feathered skins only - the real animal, after
# Ornithomimus: a coat of short shaggy feathers, a crest of them down the neck, wing-like plumes on the forearms of the
# adults, a fringe along the tail; the shins, feet and face stay bare)
fi = 0
def feather_row(parent, zs, ytop, xs, width, length, tilt, splay=0.0):
    """xs: list of (x, scale). Tufts lie back along the body (tilt) and fan outward on the flanks (splay)."""
    global fi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            y = ytop if ytop is not None else surface_top(p, zz, xx) + 0.75
            feather(parent, f"feather{fi}", (xx + rng.uniform(-0.2, 0.2), y, zz + rng.uniform(-0.3, 0.3)),
                    (tilt + rng.uniform(-0.12, 0.12), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.1, 0.1)),
                    q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))
            fi += 1

# the neck's crest and side tufts (lying back along it)
for nk, r in (("neck1", 2.75), ("neck2", 2.25), ("neck3", 2.0)):
    feather_row(nk, frange(-12.0, -1.5, 2.25), None, [(0, 1.0)], 2.0, 3.0, 1.15)
    feather_row(nk, frange(-9.5, -2.0, 3.0), None, [(-r * 0.6, 0.85), (r * 0.6, 0.85)], 2.0, 2.75, 1.2, 0.5)
# back and flanks: a shaggy coat lying back
feather_row("body", frange(-29.0, -2.0, 3.0), None, [(-2.5, 1.0), (0, 1.0), (2.5, 1.0)], 2.75, 4.0, 1.2, 0.35)
feather_row("body", frange(-22.0, -6.0, 4.0), None, [(-4.25, 0.9), (4.25, 0.9)], 2.75, 4.0, 1.25, 0.9)
feather_row("hips", frange(-5.0, 8.0, 3.0), None, [(-2.25, 1.0), (0, 1.0), (2.25, 1.0)], 2.75, 4.25, 1.25, 0.35)
# the tail fringe, shortening to the tip
for n in range(1, 9):
    sc = max(0.45, 1.0 - (n - 1) * 0.08)
    feather_row(f"tail{n}", frange(1.0, TAIL_L[n - 1] - 1.0, 3.0), None, [(-TAIL_W[n - 1] * 0.3, sc), (TAIL_W[n - 1] * 0.3, sc)],
                2.5, 4.0, 1.35, 0.8)
# feathered thighs (the "trousers" of a running bird)
for sx, nm in ((1, "left"), (-1, "right")):
    for k, (yy, zz) in enumerate(((1.0, -3.0), (4.0, -4.0), (7.5, -3.5), (1.5, 2.5), (5.0, 3.0), (9.0, 1.5))):
        feather(f"{nm}Thigh", f"feather{fi}", (sx * 3.25, yy, zz), (-2.7 + 0.08 * k, 0, sx * 0.3), 3.0, 4.5 - 0.25 * k); fi += 1
    # (no arm plumes: the arms are tiny) - a short fuzz on the upper arm
    feather(f"{nm}UpperArm", f"feather{fi}", (sx * 0.5, 1.5, 0.75), (-1.75, 0, sx * 0.15), 1.5, 2.5); fi += 1

EYES = [(sx * (EYE_X + 0.25), -3.0, -4.625) for sx in (-1, 1)]
print("scutes", oi, "feathers", fi)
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

RECIPE = "geometry_gallimimus"     # painted with the Gallimimus' recipe (bare legs, the beak, the coat on the plumed skin)

# (beak: (base, tip) - the recipe shades the short beak almost wholly as "tip": a pale, worn horn, not a black cube)
# ============================================================== skins (the Gallimimus' recipe keys; "feather" = the shaggy
# coat - only the plumed skin wears it)
SKINS = {
    # Tendaguru (natural): sandy ochre, a darker back with faint bars, a pale belly - the Tendaguru coastal plains
    "tendaguru": dict(base=(178, 146, 100), stripe=(104, 76, 48), belly=(230, 214, 180), accent=(158, 124, 82),
                      spike_l=(186, 156, 112), spike_d=(96, 70, 44), claw0=(40, 34, 30), claw1=(120, 106, 90),
                      ring=(80, 58, 40), iris=((236, 196, 80), (168, 110, 28)), stripe_amt=0.55, blotch_amt=0.4,
                      dorsal_stripes=True, eye_glow=90, back=(132, 100, 64), back_amt=0.45, beak=((118, 100, 78), (164, 146, 116))),
    # Cheetah (natural, the sprinter): tawny gold with black spots, a white belly, a dark "tear line" from the eye
    "cheetah": dict(base=(206, 160, 86), stripe=(40, 30, 24), belly=(240, 230, 206), accent=(46, 34, 26),
                    spike_l=(214, 176, 112), spike_d=(44, 34, 26), claw0=(36, 30, 26), claw1=(120, 104, 86),
                    ring=(36, 28, 22), iris=((246, 206, 90), (180, 120, 30)), stripe_amt=0.25, blotch_amt=0.9,
                    spots=True, eye_glow=90, mask=(40, 30, 24), beak=((96, 84, 70), (146, 130, 106))),
    # Dune (natural): pale grey-white with a rusty back and rust-ringed tail
    "dune": dict(base=(206, 198, 184), stripe=(150, 92, 60), belly=(240, 236, 228), accent=(186, 176, 160),
                 spike_l=(214, 204, 190), spike_d=(144, 90, 58), claw0=(46, 40, 36), claw1=(132, 122, 110),
                 ring=(120, 80, 54), iris=((230, 190, 90), (160, 110, 34)), stripe_amt=0.6, blotch_amt=0.3,
                 dorsal_stripes=True, eye_glow=90, back=(170, 104, 66), back_amt=0.55, beak=((142, 128, 108), (188, 174, 152))),
    # Plumed (natural, a fuzzy restoration): dusky brown filament coat, a cream throat, pinkish bare legs
    "plumed": dict(base=(110, 84, 62), stripe=(60, 44, 32), belly=(214, 196, 164), accent=(96, 72, 52),
                   spike_l=(124, 96, 70), spike_d=(58, 42, 30), claw0=(36, 30, 26), claw1=(116, 100, 84),
                   ring=(54, 40, 30), iris=((226, 170, 70), (150, 90, 24)), stripe_amt=0.35, blotch_amt=0.4,
                   dorsal_stripes=True, eye_glow=90, back=(84, 62, 44), back_amt=0.5,
                   feather=((124, 94, 66), (64, 46, 32)), legs=(170, 136, 118), beak=((114, 98, 82), (160, 144, 120))),
}
