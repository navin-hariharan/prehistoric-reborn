"""Chilesaurus - geometry on the shared biped rig (the Gallimimus' / Therizinosaurus' frame: the same part names and leg
pivot lengths, so every animation and the gait calibration carry over), modelled after the real animal (Chilesaurus
diegosuarezi, the Toqui Formation of Aysen, southern Chile, latest Jurassic: about 3.2 m long as an adult, ~0.9 m at
the hip); the renderer scales it to true size (Chilesaurus.CHILE_MODEL_SCALE). Minecraft model space: y down, front =
-z, 1 unit = 1/16 block (before the scale). The "platypus dinosaur": a meat-eater's body put together with a
plant-eater's parts -

 - a small, short-faced head; the tip of the snout a short beak (the short premaxilla, keratin-sheathed) and behind it
   leaf-shaped, spatulate teeth leaning forward (procumbent) - a plant-cropper's, like an early sauropodomorph's
 - a moderately long, slender neck in a gentle S; a theropod's body held near level, but deep-bellied (the pubis
   turned backward, as in the bird-hipped dinosaurs, made room for a long gut)
 - short but stout, strong arms (like an Allosaurus') with two blunt-clawed fingers - the first with a big, broad
   claw - a nub of a third and a vestige of a fourth
 - sturdy legs, not a runner's (a small knee crest, a short, stout metatarsus) and a broad foot whose first toe reaches
   the ground: a four-toed print
 - a theropod's tail, a little shorter and thicker than a runner's
 - a low row of small scales down the back; the feathered skins add a fuzz of short filaments (group "feather": the
   renderer shows them only on those skins - its covering is unknown)
"""
import math, random



PARTS, BYNAME = [], {}
rng = random.Random(2015)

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

def feather(parent, name, pivot, rot, width, length):
    """Flat, slightly tapered tuft of feathers growing up (-y) from its pivot (shown only on the feathered skins)."""
    f = part(name, parent, pivot, rot, region="quill", group="feather")
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

# ============================================================== torso: a theropod's body, held near level - but deep-bellied
# (the backward-turned pubis made room for a plant-eater's long gut); a narrow pelvis
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.0), (5.25, 6.75, 8.75), n=8, m=3)                # pelvis and the haunches
ellipsoid(hips, (0, -7.0, 1.5), (2.75, 2.25, 8.0), n=4, m=2, clip=(-99, -5.0))  # sacrum ridge
ellipsoid(hips, (0, 4.0, -2.5), (3.5, 3.0, 4.5), n=4, m=2, clip=(2.5, 99))      # the belly behind (over the swept-back pubis)

body = part("body", "hips", (0, -2.0, -7.0), (-0.16, 0, 0), field=True, region="body")
ellipsoid(body, (0, -1.0, -4.0), (5.0, 7.0, 6.0), n=6, m=3)                 # the waist
ellipsoid(body, (0, 0.75, -15.0), (6.5, 9.25, 10.75), n=8, m=3)             # a deep, rounded gut (a plant-eater's)
ellipsoid(body, (0, -7.0, -14.5), (3.0, 2.25, 11.5), n=4, m=2, clip=(-99, -5.5))  # dorsal muscle line
ellipsoid(body, (0, -2.5, -26.5), (5.0, 6.0, 5.5), n=6, m=3)               # shoulders / neck base
rib = part("ribcage", "body", (0, 6.5, -15), field=True, region="body")
ellipsoid(rib, (0, 0.5, -0.5), (5.5, 3.75, 8.0), n=5, m=3, clip=(-1, 99))  # the belly (it breathes)

# ============================================================== neck: moderately long and slender, carried up in a gentle S
neck1 = part("neck1", "body", (0, -4.5, -30.0), (-0.64, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -5.0), (3.25, 3.5, 6.5), n=6, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -10.0), (0.16, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.75), (2.75, 3.0, 6.0), n=6, m=3, axis="z")
throat = part("throat", "neck2", (0, 2.25, -4.5), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (1.75, 1.0, 4.25), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -9.5), (0.32, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.5), (2.5, 2.75, 5.75), n=6, m=3, axis="z")

# ============================================================== head: small and short-faced; a short, beaked tip (the short
# premaxilla, sheathed in keratin) and behind it rows of leaf-shaped, forward-leaning teeth - a plant-eater's
head = part("head", "neck3", (0, -0.25, -9.0), (0.74, 0, 0), field=True, region="head")
bevel(head, -3.0, -4.75, -6.0, 6.0, 5.5, 6.75)                               # the braincase
bevel(head, -2.75, -2.0, -5.5, 5.5, 3.25, 5.0)                               # jaw muscles
bevel(head, -2.25, -4.0, -11.25, 4.5, 4.0, 6.0, faces_full={"bottom": "mouth"})   # the short, deep snout
bevel(head, -1.75, -3.5, -13.75, 3.5, 3.25, 2.75, "beak", faces_full={"bottom": "mouth"})   # the beaked tip
cube(head, -1.25, -3.0, -14.5, 2.5, 2.5, 1.0, "beak", {"bottom": "mouth"})        # its blunt, slightly hooked end
cube(head, -0.5, -4.5, -11.0, 1.0, 0.75, 6.5)                                # nasal ridge
EYE_X = 3.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.25, 0.75), -5.0, -5.5, 0.75, 0.75, 3.0)                  # brow ridge over the eye
    cube(head, xo(-3.25, 0.5), -1.25, -5.0, 0.5, 2.0, 3.5)                   # cheek
    cube(head, xo(-2.5, 0.5), -1.5, -10.75, 0.5, 1.0, 5.25)                  # the lip line (over the teeth)
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.25, -5.0, 0.5, 1.75, 1.75, "eye")  # the eye
    cube(head, xo(-3.0, 0.5), -2.5, -5.5, 0.5, 0.75, 2.75)                   # lower rim of the orbit
    n = part(f"nostril{LR}", "head", (sx * 1.25, -3.0, -12.25), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.05), -5.25, -4.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.0, 1.0, 1.75, 2.0, "skin")

def leaf_tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """A spatulate, leaf-shaped tooth: narrow at the root, broad fore-and-aft in the middle, a blunt tip; leaning
    forward (procumbent) - a plant-cropper's, not a meat-eater's blade."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.08, 0.08), splay), region="tooth")
    s = -1 if up else 1
    segs = [(0.5, 0.5, 0.5), (0.5, max(0.5, q(length * 0.45)), 1.0), (0.25, 0.5, 0.75)]
    y = 0.0
    for wd, ln, dd in segs:
        cube(t, -wd / 2, (y if s > 0 else -y - ln), -dd / 2, wd, ln, dd, "tooth")
        y += ln - 0.1
    return t

for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, z in enumerate((-10.25, -9.0, -7.75, -6.5)):                     # upper: just outside the lower jaw
        leaf_tooth("head", f"toothU{LR}{k}", (sx * 1.75, -0.25, z), 1.5 - 0.1 * k, rake=-0.35, splay=sx * 0.05)

jaw = part("jaw", "head", (0, -0.25, -5.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -1.75, -0.25, -8.75, 3.5, 1.25, 9.0, "skin", {"top": "mouth"})
bevel(jaw, -1.75, 0.75, -8.25, 3.5, 1.5, 8.0)                                # the lower jaw
cube(jaw, -1.25, -0.5, -9.5, 2.5, 1.75, 1.5, "beak", {"top": "mouth"})        # a small keratin tip
bevel(jaw, -2.75, -1.0, -1.0, 5.5, 3.0, 3.5)                                 # jaw joint
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, z in enumerate((-7.75, -6.5, -5.25)):
        leaf_tooth("jaw", f"toothD{LR}{k}", (sx * 1.25, -0.25, z), 1.5 - 0.1 * k, up=True, rake=0.35, splay=sx * 0.05)
tongue = part("tongue", "jaw", (0, 0, -1.5), field=True, region="head")
cube(tongue, -1.0, -0.5, -6.5, 2.0, 0.75, 6.25, "tongue")

# small bony brow bumps behind each eye (the template's "crests": they lift with its mood)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    c = part(nm, "head", (sx * 2.25, -5.0, -1.0), field=True, region="head")
    for k in range(2):
        cube(c, -0.375, -0.5 - 0.25 * (k % 2), -0.75 + k * 0.75, 0.75, 0.75 + 0.25 * (k % 2), 0.75)

# ============================================================== tail: a theropod's tail, a little shorter and thicker than a
# runner's - held out behind as the counterweight, drooping a little
TAIL_W = [8.5, 7.5, 6.5, 5.5, 4.75, 4.0, 3.5, 3.0, 2.5, 2.0]
TAIL_H = [9.5, 8.0, 6.75, 5.75, 4.75, 4.0, 3.5, 3.0, 2.5, 2.0]
TAIL_L = [8.5, 8.5, 8.0, 8.0, 7.5, 7.5, 7.0, 6.5, 6.0, 5.5]
TAIL_R = [-0.08, -0.02, 0.0, 0.01, 0.01, 0.01, 0.0, 0.0, -0.01, -0.02]
prev, pv = "hips", (0, -2.5, 9.0)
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

# ============================================================== legs: sturdy, not a runner's (a small knee crest, a short, stout
# metatarsus) - and a broad foot whose first toe (the hallux) reaches the ground and bears weight (same pivots as the rig)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 5.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.25, 5.5, -0.25), (4.25, 11.0, 6.5), n=8, m=3)       # the muscular thigh
    ellipsoid(th, (0, 15.75, -1.0), (2.75, 3.0, 3.25), n=4, m=2)             # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 5.0, 0.75), (2.9, 7.5, 3.5), n=6, m=3)                 # the calf
    ellipsoid(sh, (0, 11.75, 0.25), (2.0, 4.75, 2.25), n=4, m=2)             # lower shin
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    ellipsoid(mt, (0, 6.0, 0), (2.1, 7.5, 2.25), n=5, m=2)                   # the stout metatarsus
    ellipsoid(mt, (0, 11.5, 0), (2.4, 1.6, 2.5), n=3, m=2)                   # ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -2.75, 0, -2.75, 5.5, 3.25, 5.25)                              # the broad sole
    # three forward toes - III (the middle), IV (outer), II (inner, Toe0) - and the hallux (Toe3, inside), long enough
    # to reach the ground: a four-toed print
    for j, (tx, yaw, tl) in ((1, (sx * 0.25, 0.0, 6.5)), (2, (sx * 2.0, -sx * 0.28, 5.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -2.5), (0, yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.0, 0.5, -tl * 0.55, 2.0, 2.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -0.75, 0.25, -tl * 0.5, 1.5, 2.0, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.35, 0, 0),
                   [1.25, 0.75], [1.0, 0.5], 0.3, depth_scale=1.4)
    s1 = part(f"{nm}Toe0a", f"{nm}Foot", (-sx * 1.75, 0.25, -2.25), (0, sx * 0.24, 0), region="foot")
    bevel(s1, -1.0, 0.5, -3.25, 2.0, 2.5, 3.75)
    s2 = part(f"{nm}Toe0b", f"{nm}Toe0a", (0, 0.75, -3.0), (0.12, 0, 0), region="foot")
    cube(s2, -0.75, 0.25, -2.5, 1.5, 2.0, 2.75)
    claw_chain(f"{nm}Toe0b", f"{nm}Sickle_", (0, 0.75, -2.25), (-1.35, 0, 0), [1.25, 0.75], [1.0, 0.5], 0.3, depth_scale=1.4)
    h1 = part(f"{nm}Toe3a", f"{nm}Foot", (-sx * 2.5, 0.75, -0.75), (0, sx * 0.55, 0), region="foot")
    bevel(h1, -0.875, 0.75, -3.0, 1.75, 2.0, 3.5)                            # the hallux: low, on the ground
    claw_chain(f"{nm}Toe3a", f"{nm}Hallux_", (0, 1.5, -2.75), (-1.35, 0, 0), [1.0, 0.75], [0.75, 0.5], 0.3, depth_scale=1.4)

# ============================================================== arms: short but stout and strong (like an Allosaurus'); a hand
# of two blunt-clawed fingers - the first with a big, broad claw (its weapon), the second smaller - and a tiny third
# finger, a nub (Finger2), with a vestige of a fourth (Finger3)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 4.5, 2.5, -25.5), (0.45, 0, -sx * 0.12), field=True, region="arm")
    ellipsoid(ua, (0, 4.25, 0), (1.8, 5.0, 2.0), n=5, m=3)                  # the heavy upper arm
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 9.0, 0), (-1.30, 0, 0), field=True, region="arm")
    ellipsoid(fa, (0, 3.5, 0), (1.5, 4.25, 1.6), n=5, m=2)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 7.5, 0), (0.70, 0, 0), field=True, region="arm")
    bevel(hd, -1.5, 0, -0.875, 3.0, 2.5, 1.75)
    # (x, finger length, splay, claw: (length, width, depth) or None)
    fingers = [(-0.75, 2.75, 0.12, (4.25, 1.25, 1.5)), (0.75, 3.25, -0.06, (3.0, 1.0, 1.25)),
               (1.5, 1.0, -0.25, None), (-1.25, 0.75, 0.4, None)]
    for j, (fx, fl, fz, cl) in enumerate(fingers):
        nub = cl is None
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx * sx, 2.25, -0.25 if not nub else 0.25),
                  (0.2 if not nub else 0.5, 0, fz * sx), region="arm", field=True)
        wd = 1.25 if j == 0 else 1.0 if j == 1 else 0.75
        cube(f1, -wd / 2, 0, -wd / 2, wd, q(fl * 0.55) if not nub else fl, wd)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, (q(fl * 0.55) if not nub else fl) - 0.2, 0), (0.15, 0, 0), region="arm")
        if not nub:
            cube(f2, -wd / 2 + 0.125, 0, -wd / 2 + 0.125, wd - 0.25, max(0.25, q(fl * 0.45)), wd - 0.25)
            # the claw: short, deep and blunt - a weapon for a shove and a rake, not a slashing hook
            L, cw, cd = cl
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                       [q(L * 0.4), q(L * 0.35), q(L * 0.25)], [cw, cw * 0.8, cw * 0.5], 0.3, depth_scale=cd / cw)
        else:
            cube(f2, -0.25, 0, -0.25, 0.5, 0.5, 0.5)

# ============================================================== a low row of small scales down the back and the tail
oi = 0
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

scute_row("neck1", frange(-10.0, -2.0, 2.5), [(0, 0.8)], 0.75, 0.5, -0.3, "neck", lift=0.4)
scute_row("body", frange(-27.0, -3.0, 3.0), [(0, 1.0)], 1.0, 0.75, -0.3, "back", lift=0.4)
scute_row("hips", frange(-4.0, 8.0, 3.0), [(0, 1.0)], 1.0, 0.75, -0.3, "back", lift=0.4)
for n in range(1, 9):
    l = TAIL_L[n - 1]
    scute_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, max(0.5, 1.0 - 0.06 * n))], 0.75, 0.5, -0.4, "tail", lift=0.4)

# ============================================================== the filament coat (group "feather": the feathered skins only) -
# a fuzz of short filaments down the neck, back and tail, a fringe behind the arms and the thighs
fi = 0
def plume(parent, pivot, rot, width, length):
    global fi
    feather(parent, f"feather{fi}", pivot, rot, width, length)
    fi += 1

def coat(parent, zs, xs, width, length, tilt, splay=0.0, jitter=0.15, ytop=None):
    """Rows of filament tufts: xs = list of (x, scale); each lies back (tilt) and out to the side (splay)."""
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            x = xx + rng.uniform(-0.25, 0.25); z = zz + rng.uniform(-0.3, 0.3)
            y = (ytop if ytop is not None else surface_top(p, z, x)) + 0.75
            plume(parent, (x, y, z), (tilt + rng.uniform(-jitter, jitter), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.1, 0.1)),
                  q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))

for nk, r in (("neck1", 3.0), ("neck2", 2.5), ("neck3", 2.25)):
    coat(nk, frange(-10.0, -1.0, 2.25), [(-r * 0.45, 0.9), (r * 0.45, 0.9)], 1.75, 3.25, -2.3, 0.5)
coat("body", frange(-28.0, -2.0, 2.75), [(-3.0, 1.0), (0, 1.0), (3.0, 1.0)], 2.0, 4.0, -2.1, 0.45)
coat("hips", frange(-5.0, 9.0, 2.75), [(-3.25, 1.0), (0, 1.0), (3.25, 1.0)], 2.0, 4.0, -2.1, 0.45)
for n in range(1, 8):
    sc = max(0.6, 1.0 - (n - 1) * 0.06)
    coat(f"tail{n}", frange(0.5, TAIL_L[n - 1] - 0.75, 2.5), [(-TAIL_W[n - 1] * 0.25, sc), (TAIL_W[n - 1] * 0.25, sc)],
         1.75, 3.5, -1.9, 0.7)
for sx, nm in ((1, "left"), (-1, "right")):
    for k, (yy, zz) in enumerate(((0.5, 3.5), (4.0, 4.5), (8.0, 3.5), (2.0, -4.0), (6.0, -4.5))):
        plume(f"{nm}Thigh", (sx * 3.75, yy, zz), (-2.85 + 0.05 * k, 0, sx * 0.3), 2.25, 4.0 - 0.2 * k)
    for k in range(3):
        plume(f"{nm}Forearm", (sx * 0.5, 1.0 + 2.25 * k, 1.25), (-1.9 + 0.08 * k, 0, sx * 0.12), 1.75, 3.5 - 0.4 * k)

EYES = [(sx * (EYE_X + 0.25), -3.375, -4.125) for sx in (-1, 1)]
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
