"""Raphus rex (the "DodoRex") - geometry on the shared rig (the T. rex's frame: the same part names and identical leg
pivots, so every animation and the gait calibration carry over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

A lab-made hybrid of the Tyrannosaurus rex and the dodo (Raphus cucullatus), as ARK: Survival Evolved (2015) shows the
DodoRex: "from a distance a T. rex with a dodo's head".
 - the T. rex's body: the barrel chest, the heavy legs, the thick tail, the short neck
 - the dodo's head: a big, rounded skull with heavy brows, the eyes in a patch of bare skin, and the dodo's huge beak -
   long, deep, laterally flattened, a swollen horny tip that ends in a strong downward hook overhanging the lower beak;
   slit nostrils near the top of the beak; a short row of sharp tomial "fangs" along the cutting edge of the upper beak
   (ARK's beak "lined with fangs"); a tuft of feathers at the back of the head (it rises when the animal is alert)
 - the feather coat (group "feather", shown on every skin): a mane down the back of the neck, a coat over the back,
   flanks and shoulders, shaggy "trousers" on the thighs; the face, the front of the neck, the belly, the shins and feet
   and most of the tail are bare (ARK), with bony scutes down the front of the shins and the bald tail; a dodo's curly
   tuft of plumes at the root of the tail
 - stubby dodo wings in place of the T. rex's arms: a short feathered arm with a fan of short primaries and two little
   claws (the hybrid's tiny hand) - spread out for the feather display
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1796111527)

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
    """Rounded box built from 3 interlocking cubes (every edge chamfered in two steps, no z-fighting)."""
    w, h, d = q(w), q(h), q(d)
    m = min(w, h, d)
    if m < 2.5:
        cube(p, x, y, z, w, h, d, mat, faces); return
    a = max(0.5, q(m * 0.17))
    b = max(0.25, min(q(m * 0.08), a - 0.25))
    cube(p, x, y + a, z + a, w, h - 2 * a, d - 2 * a, mat, faces)
    cube(p, x + a, y, z + a, w - 2 * a, h, d - 2 * a, mat, faces_full or faces)
    cube(p, x + b, y + b, z, w - 2 * b, h - 2 * b, d, mat, faces)

def taper(p, widths, lens, mat, sign=1, depth_scale=1.0):
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd * depth_scale))
        if sign > 0:
            cube(p, -wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, -wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def scute(parent, name, pivot, rot, base, height, group, length=None):
    """A low keeled bony scute growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    ln = length or base * 1.2
    b2 = max(0.5, q(base * 0.55))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.45))
    cube(s, -base / 2, -h1, -ln / 2, base, h1 + 0.25, ln, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.25, -ln * 0.35, b2, h2, ln * 0.7, "scute")
    return s

def feather(parent, name, pivot, rot, width, length, group="feather"):
    """A flat, tapered tuft of feathers growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="quill", group=group)
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.25, -0.25, w2, l2, 0.5, "feather")
    return f

def vane(parent, name, pivot, rot, length, width):
    """A short flight feather of the stubby wing: a thin barred vane with a stiff shaft, trailing back (+z)."""
    v = part(name, parent, pivot, rot, region="wing", group="feather")
    cube(v, -0.25, -width / 2, 0, 0.5, width, length, "flight")
    cube(v, -0.375, -0.375, 0, 0.75, 0.75, length * 0.85, "shaft")
    return v

def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def surface_top(p, z, x=0.0):
    ys = [c["y"] for c in p["cubes"] if c["x"] <= x <= c["x"] + c["w"] and c["z"] <= z <= c["z"] + c["d"]]
    return min(ys) if ys else 0.0

def surface_x(p, y, z):
    xs = [c["x"] + c["w"] for c in p["cubes"] if c["y"] <= y <= c["y"] + c["h"] and c["z"] <= z <= c["z"] + c["d"]]
    return max(xs) if xs else 0.0

# ============================================================== torso (the T. rex's barrel chest)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
bevel(hips, -11, -10.5, -9.5, 22, 21.5, 22)
bevel(hips, -8.5, -12.25, -8.5, 17, 4, 19)
bevel(hips, -12, -5, -6.5, 24, 13.5, 15)

body = part("body", "hips", (0, -1.5, -8), (-0.04, 0, 0), field=True, region="body")
bevel(body, -12.75, -11, -26, 25.5, 25, 27)       # torso
bevel(body, -11.75, -10.5, -38.5, 23.5, 24.5, 15)  # chest
bevel(body, -10, -12.5, -36, 20, 4.5, 33)         # dorsal muscle ridge
bevel(body, -10.5, -9.75, -43, 21, 19.5, 9)       # shoulder / neck base
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
bevel(rib, -10, 5.5, -12, 20, 5.5, 29)            # deep, bare belly
bevel(rib, -8.5, 5.0, -19.5, 17, 6.0, 11)         # pectoral keel
bevel(rib, -13.25, -12.5, -6.5, 26.5, 16.5, 19)   # rib flank fill

# ============================================================== neck (short, thick S-curve) & the dodo's head
neck1 = part("neck1", "body", (0, -2.5, -38.5), (-0.36, 0, 0), field=True, region="neck")
bevel(neck1, -9.75, -9.75, -11, 19.5, 19.5, 16)
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.12, 0, 0), field=True, region="neck")
bevel(neck2, -9.25, -9.25, -10.5, 18.5, 18.5, 14)
throat = part("throat", "neck2", (0, 8.25, -4), field=True, region="neck")
bevel(throat, -6.5, -3.0, -6.5, 13, 3.75, 12)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.06, 0, 0), field=True, region="neck")
bevel(neck3, -9.0, -8.75, -9, 18, 17.5, 11.5)

head = part("head", "neck3", (0, -0.75, -7.5), (0.42, 0, 0), field=True, region="head")
# the skull: big and rounded (a domed crown), feathered over the crown and nape, the face bare round the eyes
bevel(head, -10.0, -11.0, -17.0, 20.0, 16.0, 18.0)                            # cranium
bevel(head, -10.75, -4.5, -14.0, 21.5, 9.0, 13.0)                             # jaw muscles / cheeks
bevel(head, -8.5, -12.5, -14.5, 17.0, 3.5, 14.5)                              # the domed crown ...
bevel(head, -6.0, -13.75, -12.0, 12.0, 2.5, 10.0)                             # ... rounded off on top
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-9.75, 4.0), -11.75, -17.5, 4.0, 2.0, 7.0)                  # a low brow over the eye
    cube(head, xo(-10.4, 0.5), -8.25, -16.0, 0.5, 2.75, 3.25, "eye")          # eye (in the bare face, set to the side)
    cube(head, xo(-10.75, 1.5), -5.5, -16.25, 1.5, 0.75, 3.75)                # lower eyelid
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 10.18, -10.75, -14.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")

# the beak: long, deep and laterally flattened, narrowing all the way; a slight saddle, the groove, then the swollen
# horny tip, which steps down into a strong hook that overhangs the tip of the lower beak (stepped so it reads blocky)
MB = {"bottom": "mouth"}
BEAK = [  # (z front, z back, width, top y, bottom y)
    (-27.0, -16.5, 13.0, -9.5, 1.5),      # the base (the cere), nearly as deep as the face
    (-31.0, -26.5, 11.5, -9.0, 1.25),
    (-34.5, -30.5, 10.5, -8.5, 1.0),      # the saddle
    (-36.5, -34.0, 9.5, -8.25, 1.0),      # the groove where the horny sheath starts
    (-41.0, -36.0, 9.0, -10.25, 1.0),     # the swollen horny tip
    (-43.5, -40.5, 8.0, -9.75, 1.5),
    (-45.5, -43.0, 7.0, -8.5, 3.0),       # curving down ...
    (-47.0, -44.75, 6.0, -6.5, 4.5),
    (-48.25, -45.0, 5.0, -3.75, 6.0),     # ... the front of the hook ...
]
for z0, z1, w, ytop, ybot in BEAK:
    bevel(head, -w / 2, ytop, z0, w, ybot - ytop, z1 - z0, "beak", faces_full=MB)
cube(head, -2.0, 5.5, -48.0, 4.0, 3.0, 3.25, "beak")                           # ... hooking down ...
cube(head, -1.5, 8.25, -47.25, 3.0, 2.0, 2.5, "beak")                          # ... to its point, over the lower beak
cube(head, -1.75, -11.0, -41.0, 3.5, 1.0, 5.0, "beak")                         # the rounded crest of the swollen tip
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-6.75, 0.75), -0.75, -27.0, 0.75, 2.5, 10.25, "beak")        # the cutting edge (tomium) bulge
    cube(head, xo(-5.75, 0.75), -0.75, -34.0, 0.75, 2.0, 7.25, "beak")
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 6.55, -6.25, -24.0), field=True, region="head")
    cube(n, -0.375, -0.5, -2.0, 0.75, 1.0, 4.0, "nostril")                      # a long slit nostril near the base
# the tomial "fangs": short, sharp points along the cutting edge of the upper beak (ARK's beak "lined with fangs")
ti = 0
for sx in (-1, 1):
    for k, zz in enumerate((-39.0, -35.0, -31.0, -27.0, -23.0, -19.5)):
        ln = [2.5, 3.0, 2.75, 2.5, 2.0, 1.75][k]
        half = [4.75, 4.75, 5.25, 5.75, 6.5, 6.5][k]
        t = part(f"toothU{ti}", "head", (sx * (half - 0.75), 1.25, zz), (0.12, 0, sx * 0.06), region="tooth")
        taper(t, [1.25, 0.75, 0.5], [q(ln * 0.4), q(ln * 0.35), q(ln * 0.3)], "beak", sign=1)
        ti += 1
# the crest: a tuft of feathers at the back of the head (rises when it is alert, flattens when it submits)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 2.5, -11.5, -2.0), field=True, region="quill")
    for k in range(4):
        feather(nm, f"{nm}Plume{k}", (sx * (0.6 + k * 1.1), 0.75 + 0.25 * k, -k * 1.6 + 1.5),
                (-1.35 + 0.1 * k, sx * 0.08 * k, sx * (0.22 + 0.1 * k)), 3.25, 10.0 - 0.8 * k, group=None)

jaw = part("jaw", "head", (0, 2.5, -14), (0.10, 0, 0), field=True, region="head")
cube(jaw, -6.0, 0.25, -12.5, 12.0, 4.5, 12.5, "beak", {"top": "mouth"})         # the lower beak (mandible), narrowing
cube(jaw, -5.0, 0.25, -21.0, 10.0, 4.5, 8.75, "beak", {"top": "mouth"})         # forward under the upper beak
cube(jaw, -4.0, 0.25, -27.0, 8.0, 4.5, 6.25, "beak", {"top": "mouth"})
bevel(jaw, -5.25, 3.5, -16.0, 10.5, 4.5, 15.0, "beak")                          # its deep underside
bevel(jaw, -4.0, 3.5, -25.0, 8.0, 4.0, 9.25, "beak")
cube(jaw, -3.25, 0.5, -28.5, 6.5, 5.5, 1.75, "beak", {"top": "mouth"})          # its blunt tip (behind the hook)
bevel(jaw, -8.75, -1.0, -3.0, 17.5, 8.0, 9)                                    # jaw joint / adductors (bare skin)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.25, -0.5, -17.0, 6.5, 1.25, 18.0, "tongue")

# ============================================================== tail (10 segments, held straight and heavy; bald)
TAIL_W = [18, 16, 14, 12, 10.25, 8.5, 7, 5.5, 4, 2.75]
TAIL_H = [17, 15, 13.25, 11.5, 9.75, 8.25, 6.75, 5.25, 4, 2.75]
TAIL_L = [11.5, 11.5, 11.5, 11, 11, 10.5, 10.5, 10, 9.5, 9]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.02, 0.03, 0.05, 0.07, 0.09]
prev, pv = "hips", (0, -3, 10.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -1.0, -1.0, TAIL_L[i], 2.0, 2.0, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (the T. rex's pivots; bald, scaly shins with scutes)
oi = 0
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 11.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    bevel(th, -7.75, -9, -10, 15.5, 26, 20)
    bevel(th, -5.25, 13.5, -6.75, 10.5, 6.5, 13.5)
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    bevel(sh, -5.5, -2, -5.5, 11, 18, 11)
    bevel(sh, -4.0, 0, 3.0, 8, 12, 4)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    bevel(mt, -3.75, -1, -4.0, 7.5, 13.5, 7.5)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -5.0, 0, -5.5, 10, 3.5, 9.5)
    for j, (tx, ty) in enumerate(((-3.25, 0.26), (0, 0), (3.25, -0.26))):
        tl = 7.0 if j == 1 else 6.0
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.5), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.75, 0, -tl * 0.55, 3.5, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.5, 0.25, -tl * 0.5, 3.0, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.25], [1.75, 1.25, 0.75], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.75), (1.1, 0, 0), [1.25, 1.0], [1.0, 0.5], 0.4)
    # the osteoderms down the front of the bare shin and the metatarsus (ARK: "legs protected by osteoderms")
    for k, yy in enumerate((1.0, 4.5, 8.0, 11.5)):
        scute(f"{nm}Shin", f"legScute{oi}", (0, yy, -5.0), (1.5708, 0, 0), 3.0 - 0.25 * k, 1.25, None, length=2.75); oi += 1
    for k, yy in enumerate((1.5, 5.0, 8.5)):
        scute(f"{nm}Meta", f"legScute{oi}", (0, yy, -3.5), (1.5708, 0, 0), 2.5 - 0.25 * k, 1.0, None, length=2.5); oi += 1

# ============================================================== the stubby dodo wings (a short feathered arm, two little claws)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 12.25, 4.0, -34.0), (0.35, 0, -sx * 0.42), field=True, region="arm")
    bevel(ua, -2.75, -1.5, -3.25, 5.5, 10.0, 6.5)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 8.5, 0), (-1.0, 0, 0), field=True, region="arm")
    bevel(fa, -2.25, -0.75, -2.5, 4.5, 7.5, 5.0)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 6.5, 0), (0.40, 0, 0), field=True, region="arm")
    cube(hd, -1.5, 0, -1.25, 3.0, 2.25, 2.5)
    fingers = [(-0.75, 2.75, 0.08), (0.75, 3.0, -0.08), (sx * 1.5, 0.75, sx * 0.4)]
    for j, (fx, fl, fz) in enumerate(fingers):
        vest = j == 2
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 2.0, 0.0), (0.30, 0, fz), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        if vest:
            continue
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.2, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                   [1.5, 1.25, 0.75], [1.0, 0.75, 0.5], 0.35)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)
    # the wing: a fan of short, broad primaries off the back of the forearm and the hand, trailing back along the flank
    for k in range(7):
        vane(f"{nm}Forearm", f"{nm}Primary{k}", (sx * 0.6, 0.0 + 1.1 * k, 2.25), (0.42 + 0.05 * k, 0, sx * 0.1), 12.5 - 0.5 * k, 4.75)
    for k in range(3):
        vane(f"{nm}Hand", f"{nm}Primary{7 + k}", (sx * 0.3, 0.25 + 0.75 * k, 1.0), (0.2 + 0.12 * k, 0, sx * 0.08), 10.0 - 0.75 * k, 4.0)

# ============================================================== the bald tail's scutes (low, like the T. rex's)
def scute_row(parent, zs, ytop, xs, base, height, tilt, group):
    global oi
    for zz in zs:
        for xx, sc in xs:
            scute(parent, f"spike{oi}", (xx + rng.uniform(-0.15, 0.15), ytop, zz + rng.uniform(-0.25, 0.25)),
                  (tilt + rng.uniform(-0.08, 0.08), 0, (-0.25 if xx < -1 else 0.25 if xx > 1 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

for n in range(3, 11):
    w, h, l = TAIL_W[n - 1], TAIL_H[n - 1], TAIL_L[n - 1]
    scale = max(0.4, 1.0 - (n - 1) * 0.07)
    xs = [(-max(0.9, w * 0.13), 1.0), (max(0.9, w * 0.13), 1.0)] if n <= 8 else [(0, 1.0)]
    scute_row(f"tail{n}", frange(0.75, l - 0.75, 3.0), -h / 2 + 0.25, xs, 2.0 * scale, 1.5 * scale, -0.4, "tail")

# ============================================================== the feather coat (every skin)
fi = 0
def plume(parent, pivot, rot, width, length):
    global fi
    feather(parent, f"feather{fi}", pivot, rot, width, length)
    fi += 1

def coat(parent, zs, xs, width, length, tilt, splay=0.0, jitter=0.15, lift=0.75):
    """Rows of plumes rooted on the top surface: xs = list of (x, scale); each lies back (tilt) and out (splay)."""
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            x = xx + rng.uniform(-0.25, 0.25); z = zz + rng.uniform(-0.3, 0.3)
            y = surface_top(p, z, x) + lift
            plume(parent, (x, y, z), (tilt + rng.uniform(-jitter, jitter), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.1, 0.1)),
                  q(width * sc), q(length * sc * rng.uniform(0.85, 1.15)))

def side_coat(parent, zs, ys, width, length, tilt, splay, inset=0.75):
    """Plumes rooted on the flanks (x = +-surface) hanging down and back."""
    p = BYNAME[parent]
    for zz in zs:
        for yy in ys:
            for sx in (-1, 1):
                x = surface_x(p, yy, zz)
                if x <= 0.0:
                    continue
                z = zz + rng.uniform(-0.3, 0.3)
                plume(parent, (sx * (x - inset), yy + rng.uniform(-0.3, 0.3), z),
                      (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.1, 0.1), sx * splay + rng.uniform(-0.12, 0.12)),
                      q(width * rng.uniform(0.9, 1.1)), q(length * rng.uniform(0.85, 1.15)))

# the mane: down the back and sides of the neck (the front of the neck stays bare)
for nk, ln in (("neck3", 0.85), ("neck2", 0.95), ("neck1", 1.0)):
    coat(nk, frange(-9.5, 1.5, 2.0), [(0, 1.0), (-4.25, 0.95), (4.25, 0.95), (-7.5, 0.85), (7.5, 0.85)], 4.0, 12.0 * ln, -1.1, 0.9)
    side_coat(nk, frange(-9.0, 1.0, 2.5), [-5.0, -0.5], 3.5, 10.0 * ln, -2.55, 0.35)
# the back and the flanks: a dense coat lying back and hanging down the sides (the belly stays bare)
coat("body", frange(-41.0, -5.0, 2.25), [(0, 1.0), (-4.75, 0.95), (4.75, 0.95), (-9.0, 0.85), (9.0, 0.85)], 4.5, 12.5, -1.22, 1.0)
side_coat("body", frange(-40.0, -4.0, 2.75), [-6.5, -1.5], 4.0, 10.5, -2.6, 0.3)
side_coat("body", frange(-17.0, -4.0, 2.75), [3.5, 8.5], 4.0, 10.5, -2.6, 0.3)          # (clear of the wing)
coat("hips", frange(-8.0, 10.0, 2.25), [(0, 1.0), (-4.75, 0.95), (4.75, 0.95), (-8.75, 0.8), (8.75, 0.8)], 4.25, 11.5, -1.25, 1.0)
side_coat("hips", frange(-8.0, 9.0, 2.75), [-6.0, -1.0, 4.0], 4.0, 10.0, -2.65, 0.3)
# the dodo's curly tail tuft: a fan of plumes at the root of the tail, curling up and back
for row, (zz, tilt, ln) in enumerate(((3.0, -0.75, 10.5), (5.5, -0.9, 9.5), (8.0, -1.05, 8.5))):
    for k in range(7):
        a = (k - 3) / 3.0
        plume("tail1", (a * (6.0 - row), -TAIL_H[0] / 2 + 0.75, zz + abs(a) * 1.0), (tilt + 0.12 * abs(a), 0, a * 0.6), 4.0, ln - 2.0 * abs(a))
for k in range(5):
    a = (k - 2) / 2.0
    plume("tail2", (a * 4.0, -TAIL_H[1] / 2 + 0.75, 2.0), (-1.1 + 0.1 * abs(a), 0, a * 0.5), 3.5, 8.0 - 1.5 * abs(a))
# shaggy "trousers" on the thighs
for sx, nm in ((1, "left"), (-1, "right")):
    for k, (yy, zz) in enumerate(((-6.0, -7.5), (-1.0, -8.5), (4.0, -8.0), (9.0, -6.5), (-6.0, 1.5), (-1.0, 3.5), (4.0, 5.5),
                                  (9.0, 4.5), (-3.5, -3.0), (2.0, -2.0), (7.0, 0.0), (12.0, -2.5))):
        plume(f"{nm}Thigh", (sx * 7.0, yy, zz), (-2.75 + 0.03 * k, 0, sx * 0.3), 4.0, 9.5 - 0.15 * k)
    # the wing coverts over the upper arm
    for k in range(3):
        plume(f"{nm}UpperArm", (sx * 1.75, 0.5 + 2.5 * k, 1.75), (-2.6, 0, sx * 0.3), 3.75, 6.5 - 0.5 * k)

EYES = [(sx * 10.15, -6.875, -14.375) for sx in (-1, 1)]
print("scutes", oi, "feathers", fi, "fangs", ti)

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
