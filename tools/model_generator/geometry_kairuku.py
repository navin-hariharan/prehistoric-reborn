"""Kairuku - the giant penguin of the Late Oligocene of New Zealand (~27-25 million years ago), as geometry on the shared
biped rig (the Compsognathus' / Leptictidium's frame: the same part names and leg pivot lengths, so every animation, the leg
IK and the gait calibration carry over), modelled after the reconstructed skeleton of K. grebneffi (Ksepka, Fordyce, Ando &
Jones 2012: ~1.3 m tall standing, ~60 kg, reconstructed with the king penguin as the guide) and K. waewaeroa (Giovanardi
et al. 2021: up to 1.38 m, long legs). The renderer scales it to true size (Kairuku.MODEL_SCALE): ~1.3 blocks tall.
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the model scale); 1 unit is ~1 cm of the animal.

 - an UPRIGHT, spindle-shaped body standing over its feet - a penguin's: round belly and rump down almost to the ankles
   (the thighs and knees are hidden inside the body, as in every penguin), a deep chest narrowing to the shoulders
 - a short, thick neck carried upright; a rounded skull and a LONG, SLENDER, STRAIGHT BILL - longer and more slender
   than any living penguin's (a spear for fish and squid); the lower bill opens for the bray
 - LONG, narrow FLIPPERS (the longest humerus of any penguin, living or fossil; probably more flexible than living
   penguins') hanging at the sides - flat blades with a thick leading edge, no fingers
 - short, broad scaly tarsi and big WEBBED feet: three long forward toes and a little hind toe, blunt claws
 - a short, stiff wedge of tail feathers pointing down behind (a prop when it stands, a rudder when it swims)
 - group "feather": tufts of brown down on the head, neck, back and rump - shown on the chicks and on the fledgling skin
   (a juvenile moulting into its adult plumage, like a king penguin's "oakum boy")
The plumage, bill, eyes and feet are painted by build.py kairuku_skin.
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(2012)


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

def feather(parent, name, pivot, rot, width, length, group="feather"):
    """Flat, slightly tapered tuft of down / feathers growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="quill", group=group)
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

# ============================================================== the trunk: an upright, spindle-shaped penguin body
# (the rig's hips pivot sits 45.75 units above the ground like every biped's; the penguin's thighs and knees are hidden
#  inside its body, so the trunk hangs from there almost to the ankles and stands up over the feet)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
# the lower trunk: the broad, round belly and rump, tapering to a rounded bottom just above the feet (~8 units up)
ellipsoid(hips, (0, 8.0, -4.5), (20.5, 30.0, 18.5), n=16, m=4, clip=(-16.0, 37.75))
ellipsoid(hips, (0, 26.0, -5.0), (16.0, 12.0, 15.0), n=6, m=4, clip=(14.0, 37.75))     # the lower belly over the feet
ellipsoid(hips, (0, 6.0, 7.0), (13.0, 17.0, 7.5), n=8, m=3)                           # the rump (where the tail roots)

body = part("body", "hips", (0, -6.0, -4.0), (0.0, 0, 0), field=True, region="body")
ellipsoid(body, (0, -14.0, -0.5), (18.5, 26.0, 17.0), n=14, m=4, clip=(-44.0, 99))    # the chest, deep and round
ellipsoid(body, (0, -38.0, 0.5), (13.0, 15.0, 12.5), n=10, m=4)                       # the shoulders, narrowing to the neck
ellipsoid(body, (0, -20.0, 7.0), (13.5, 21.0, 9.5), n=8, m=3)                         # the back, between the shoulder blades
rib = part("ribcage", "body", (0, -6.0, -12.5), field=True, region="body")
ellipsoid(rib, (0, 0.0, -1.5), (14.5, 18.0, 6.0), n=9, m=3)                            # the breast (it breathes)

# ============================================================== neck: short and thick, carried upright
neck1 = part("neck1", "body", (0, -52.0, 0.0), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, -3.0, -0.5), (10.0, 5.5, 9.5), n=4, m=4)
neck2 = part("neck2", "neck1", (0, -5.0, -0.5), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, -2.75, -0.5), (8.75, 4.5, 8.5), n=4, m=4)
throat = part("throat", "neck2", (0, -2.0, -6.0), field=True, region="neck")
ellipsoid(throat, (0, 0.5, 1.0), (5.5, 3.5, 3.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -4.5, -0.5), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, -2.5, -0.5), (7.75, 4.25, 7.75), n=4, m=4)

# ============================================================== head: a rounded skull and the LONG, SLENDER, STRAIGHT BILL
# (Kairuku grebneffi: a longer, more slender bill than any living penguin's, the tip straight - a fish- and squid-spear)
head = part("head", "neck3", (0, -4.0, -0.5), (0.0, 0, 0), field=True, region="head")
ellipsoid(head, (0, -6.5, -1.0), (7.0, 7.0, 8.75), n=8, m=4)                          # the braincase, rounded
ellipsoid(head, (0, -3.5, -5.0), (6.5, 4.5, 5.5), n=5, m=3)                           # the cheeks
# the upper bill: deep at the base, tapering to a straight, sharp tip ~20 cm out
bevel(head, -3.5, -7.25, -16.0, 7.0, 6.25, 8.0, "beak", faces_full={"bottom": "mouth"})
cube(head, -2.75, -6.5, -22.0, 5.5, 4.75, 6.5, "beak", {"bottom": "mouth"})
cube(head, -2.0, -5.75, -27.0, 4.0, 3.5, 5.5, "beak", {"bottom": "mouth"})
cube(head, -1.25, -5.0, -31.0, 2.5, 2.5, 4.5, "beak", {"bottom": "mouth"})
cube(head, -0.75, -4.25, -33.25, 1.5, 1.75, 2.5, "beak", {"bottom": "mouth"})         # the sharp tip
EYE_X = 5.5
EYE_Y, EYE_Z = -7.0, -6.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), EYE_Y - 1.25, EYE_Z - 1.25, 0.5, 2.5, 2.5, "eye")   # the eye
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), EYE_Y - 1.5, EYE_Z), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.5, 3.0, "skin")
EYE_FACE = (2.5, 2.5)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    n = part(f"nostril{LR}", "head", (sx * 1.5, -6.5, -17.0), field=True, region="head")
    cube(n, -0.25, -0.5, -1.25, 0.5, 0.75, 1.75, "nostril")
# (no crest on a penguin: the rig's crests are two tiny feathered "ear" coverts, kept flush with the head)
for sx in (-1, 1):
    c = part(f"crest{'L' if sx > 0 else 'R'}", "head", (sx * 5.0, -10.0, 2.0), (0, 0, 0), field=True, region="head")
    cube(c, -1.0, -0.25, -1.5, 2.0, 1.0, 3.0)

# the lower bill (the mandible: it gapes for the bray and the fish)
jaw = part("jaw", "head", (0, -1.75, -8.0), (0.0, 0, 0), field=True, region="head")
cube(jaw, -3.0, -1.5, -8.0, 6.0, 2.5, 8.75, "beak", {"top": "mouth"})
cube(jaw, -2.25, -1.25, -14.0, 4.5, 2.25, 6.25, "beak", {"top": "mouth"})
cube(jaw, -1.5, -1.0, -19.5, 3.0, 1.75, 5.75, "beak", {"top": "mouth"})
cube(jaw, -1.0, -0.75, -23.75, 2.0, 1.25, 4.5, "beak", {"top": "mouth"})
cube(jaw, -0.5, -0.5, -25.0, 1.0, 1.0, 1.5, "beak", {"top": "mouth"})
bevel(jaw, -5.0, -2.5, -2.0, 10.0, 4.0, 5.0)                                          # the jaw's root in the cheeks
tongue = part("tongue", "jaw", (0, -1.25, -2), field=True, region="head")
cube(tongue, -1.0, -0.25, -12.0, 2.0, 0.75, 12.0, "tongue")

# ============================================================== tail: a short, stiff wedge of tail feathers, pointing down
TAIL_L = [8.0, 4.0, 0.75, 0.75, 0.75, 0.75, 0.75, 0.75, 0.75, 0.75]
prev, pv = "hips", (0, 22.0, 13.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, ((-0.75 if i == 0 else 0.0), 0, 0), field=True, region="tail")
    if i == 0:
        cube(t, -4.5, -1.5, -2.0, 9.0, 3.0, TAIL_L[0] + 2.0)
        cube(t, -3.5, -1.0, TAIL_L[0] - 0.5, 7.0, 2.0, 2.25)
    elif i == 1:
        cube(t, -2.75, -0.75, -0.5, 5.5, 1.5, TAIL_L[1] + 0.75)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: the shared biped leg chain (thighs and shins hidden
# in the body: a penguin's knee is inside its belly feathers); short, broad, scaly tarsi and big WEBBED feet
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 6.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (sx * 0.5, 8.0, -1.0), (6.0, 10.0, 7.0), n=6, m=3)                   # the drumstick (inside the belly)
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 6.5, 0.5), (4.25, 9.5, 4.5), n=6, m=3)                           # the feathered "trousers"
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="foot")
    ellipsoid(mt, (0, 6.5, 0), (2.75, 7.0, 2.5), n=5, m=3)                              # the tarsus (short, broad)
    ellipsoid(mt, (0, 0.75, 0), (2.75, 2.0, 2.5), n=2, m=2)                             # the ankle
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.0, 1.0, -3.0, 6.0, 3.0, 5.0)                                          # the broad sole pad
    cube(ft, -4.5, 3.0, -9.0, 9.0, 0.75, 6.5, "lid")                                    # the web between the toes
    # three long forward toes (II Toe0, III Toe1 - the longest, IV Toe2) and the little hind toe (I: Toe3)
    for j, tx, yaw, tl in ((1, 0.0, 0.0, 9.5), (2, sx * 2.5, -sx * 0.32, 8.5), (0, -sx * 2.5, sx * 0.32, 8.0),
                           (3, -sx * 1.25, sx * 2.6, 2.5)):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 1.0, -2.5), (0, yaw, 0), region="foot", field=(j == 1))
        cube(t1, -0.75, 1.75, -tl * 0.55, 1.5, 1.75, tl * 0.55 + 0.75)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 1.0, -tl * 0.5), (0.06, 0, 0), region="foot")
        cube(t2, -0.625, 0.875, -tl * 0.5, 1.25, 1.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.0, 0.75], [1.0, 0.75], 0.3, depth_scale=0.8)

# ============================================================== flippers: LONG, narrow, flexible wings (the longest humerus
# of any penguin, living or fossil) hanging at the sides; no fingers (the rig's finger parts stay empty)
FL = [(17.0, 9.0, 1.75), (15.0, 8.0, 1.5), (14.0, 6.5, 1.25)]
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 16.25, -42.0, -1.0), (0.06, 0, -sx * 0.10), field=True, region="arm")
    L0, C0, T0 = FL[0]
    cube(ua, -1.5, -1.5, -4.0, 3.0, 4.5, 8.5)                                          # the shoulder joint
    cube(ua, -T0 / 2, 0.0, -C0 / 2 - 0.5, T0, L0 + 0.5, C0)
    cube(ua, -T0 / 2 + 0.25, 0.75, -C0 / 2 - 1.25, T0 - 0.5, L0 - 1.5, 1.0)            # the thick leading edge
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, L0, 0), (0.04, 0, 0), field=True, region="arm")
    L1, C1, T1 = FL[1]
    cube(fa, -T1 / 2, -0.25, -C1 / 2 - 0.5, T1, L1 + 0.25, C1)
    cube(fa, -T1 / 2 + 0.25, 0.5, -C1 / 2 - 1.0, T1 - 0.5, L1 - 1.0, 0.75)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, L1, 0), (0.05, 0, 0), field=True, region="arm")
    L2, C2, T2 = FL[2]
    cube(hd, -T2 / 2, -0.25, -C2 / 2 - 0.5, T2, L2 * 0.55, C2)
    cube(hd, -T2 / 2, L2 * 0.55 - 0.5, -C2 / 2, T2, L2 * 0.3 + 0.5, C2 - 1.5)
    cube(hd, -T2 / 2 + 0.125, L2 * 0.85 - 0.5, -C2 / 2 + 0.5, T2 - 0.25, L2 * 0.15 + 0.75, C2 - 3.25)
    for j in range(4):                                                                 # (the rig's fingers: none on a flipper)
        part(f"{nm}Finger{j}a", f"{nm}Hand", (0, L2 - 1.0, 0), (0, 0, 0), region="arm", field=True)

# ============================================================== chick down / moult tufts (group "feather": shown on chicks
# and on the fledgling skin - the brown down of a juvenile coming away in tufts, like a king penguin's "oakum boys")
rng2 = random.Random(2021)
for k, (pp, pv, rot, w, ln) in enumerate([
        ("head", (0, -13.0, -1.0), (-0.2, 0, 0), 4.0, 3.5), ("head", (3.0, -12.0, 2.0), (-0.5, 0, 0.5), 3.0, 3.0),
        ("head", (-3.0, -12.0, 2.0), (-0.5, 0, -0.5), 3.0, 3.0),
        ("neck1", (0, -3.0, 8.5), (-1.3, 0, 0), 5.0, 3.5), ("neck2", (5.0, -2.0, 6.0), (-1.2, 0, 0.6), 3.5, 3.0),
        ("neck2", (-5.0, -2.0, 6.0), (-1.2, 0, -0.6), 3.5, 3.0)]):
    feather(pp, f"feather{k}", pv, rot, w, ln)
fi = 6

def zsurf(ells, x, y):
    """The back's surface (largest z) of a union of ellipsoids (centre, radii) at (x, y): where a tuft is rooted."""
    best = None
    for (cx, cy, cz), (rx, ry, rz) in ells:
        k = 1.0 - (x / rx) ** 2 - ((y - cy) / ry) ** 2
        if k > 0:
            z = cz + rz * math.sqrt(k)
            best = z if best is None else max(best, z)
    return best

BODY_ELLS = [((0, -14.0, -0.5), (18.5, 26.0, 17.0)), ((0, -38.0, 0.5), (13.0, 15.0, 12.5)), ((0, -20.0, 7.0), (13.5, 21.0, 9.5))]
HIPS_ELLS = [((0, 8.0, -4.5), (20.5, 30.0, 18.5)), ((0, 6.0, 7.0), (13.0, 17.0, 7.5))]
for (yy, xs) in [(-30.0, (-8.0, 0.0, 8.0)), (-18.0, (-11.0, -3.0, 5.0, 12.0)), (-6.0, (-9.0, 1.0, 10.0)), (-40.0, (-6.0, 6.0))]:
    for xx in xs:
        sx = 1 if xx > 0 else -1
        x1, y1 = xx + rng2.uniform(-0.5, 0.5), yy + rng2.uniform(-1.5, 1.5)
        feather("body", f"feather{fi}", (x1, y1, q(zsurf(BODY_ELLS, x1, y1) - 1.25)),
                (-2.6 + rng2.uniform(-0.15, 0.15), sx * 0.15 * abs(xx) / 10.0, sx * 0.25 * abs(xx) / 10.0),
                q(rng2.uniform(3.5, 5.0)), q(rng2.uniform(3.5, 5.0)))
        fi += 1
for (yy, xs) in [(6.0, (-9.0, 0.0, 9.0)), (16.0, (-6.0, 6.0))]:
    for xx in xs:
        sx = 1 if xx > 0 else -1
        x1 = xx + rng2.uniform(-0.5, 0.5)
        feather("hips", f"feather{fi}", (x1, yy, q(zsurf(HIPS_ELLS, x1, yy) - 1.25)),
                (-2.6 + rng2.uniform(-0.15, 0.15), 0, sx * 0.25 * abs(xx) / 10.0), q(rng2.uniform(3.5, 5.0)), q(rng2.uniform(3.5, 4.5)))
        fi += 1

EYES = [(sx * (EYE_X + 0.25), EYE_Y, EYE_Z) for sx in (-1, 1)]
print("kairuku: parts", len(PARTS), "eye", EYE_FACE)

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
