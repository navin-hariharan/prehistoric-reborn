"""Spinosaurus - geometry (same rig / part names as the T. rex and the Indominus so the animation code carries over).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).
Sizes are multiples of 0.25 so the 4x HD texture maps to whole pixels.

What makes it a Spinosaurus (Jurassic Park III / the Kem Kem beds): a long, low crocodile skull with a rosette of
big teeth at the tip and a notch behind it, nostrils set far back, a small bony crest in front of the eyes and
straight conical teeth; a long neck; a leaner body carrying the great SAIL of neural spines (tallest over the middle
of the back, a membrane between bony rods that stand proud of it); big, robust arms with a huge thumb claw; a long,
deep, paddle-like tail with a low fin of spines along the top. The legs are the T. rex's (same pivots and lengths, so
the gait calibration stays valid), a little leaner.
Sail cubes use the materials "sail" (membrane) and "sailrib" (the spines); build.py paints them per variant."""
import math
import random

PARTS, BYNAME = [], {}
rng = random.Random(9004417)

def q(v):
    return round(v * 4) / 4

def part(name, parent, pivot, rot=(0, 0, 0), field=False, region=None, group=None):
    region = region or (BYNAME[parent]["region"] if parent else "body")
    p = dict(name=name, parent=parent, pivot=tuple(pivot), rot=tuple(rot), cubes=[], field=field,
             region=region, group=group)
    PARTS.append(p); BYNAME[name] = p
    return p

def cube(p, x, y, z, w, h, d, mat="skin", faces=None):
    w, h, d = max(0.25, q(w)), max(0.25, q(h)), max(0.25, q(d))
    p["cubes"].append(dict(x=x, y=y, z=z, w=w, h=h, d=d, mat=mat, faces=faces or {}))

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

def tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """Straight, conical fish-catching tooth (no blade, no curve)."""
    t = part(name, parent, pivot, (rake, 0, splay), region="tooth")
    widths = [1.0, 0.75, 0.5, 0.25] if length >= 3.0 else [0.75, 0.5, 0.25]
    fr = [0.34, 0.28, 0.22, 0.16][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.0)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def scute(parent, name, pivot, rot, base, height, group):
    """Low bony bump (two steps) growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    b2 = max(0.25, q(base * 0.55))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.45))
    cube(s, -base / 2, -h1, -base / 2, base, h1 + 0.25, base, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -b2 / 2, b2, h2, b2, "scute")
    return s

# ============================================================== torso (leaner and longer than the T. rex)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
bevel(hips, -10, -10.5, -9.5, 20, 21, 22)
bevel(hips, -7.5, -12.25, -8.5, 15, 4, 19)
bevel(hips, -11, -5, -6.5, 22, 13, 15)

body = part("body", "hips", (0, -1.5, -8), (-0.04, 0, 0), field=True, region="body")
bevel(body, -11.25, -11, -31, 22.5, 23.5, 32)      # torso
bevel(body, -10.25, -10.5, -46, 20.5, 22, 17)      # chest
bevel(body, -8.0, -12.5, -47, 16, 4.5, 45)         # dorsal muscle ridge (the sail's root)
bevel(body, -9.0, -9.5, -52, 18, 17.5, 9)          # shoulder / neck base
rib = part("ribcage", "body", (0, 6, -27), field=True, region="body")
bevel(rib, -9, 4.5, -12, 18, 5.0, 29)              # belly (shallower than the rex's)
bevel(rib, -7.5, 4.0, -19.5, 15, 5.5, 11)          # pectoral keel
bevel(rib, -12.25, -12.5, -6.5, 24.5, 15.5, 19)    # rib flank fill

# ============================================================== the sail
# Heights in hips coordinates: Z runs along the back (front = -), the sail's root line follows the top of the back.
SAIL_Z0, SAIL_Z1 = -58.0, 14.0
SAIL_PEAK = 28.0

def sail_height(Z):
    """Height of the sail above the back at hips-z Z: low over the shoulders, tallest over the middle of the back,
    falling away over the hips onto the root of the tail (the Jurassic Park III profile)."""
    t = (Z - SAIL_Z0) / (SAIL_Z1 - SAIL_Z0)
    t = min(max(t, 0.0), 1.0)
    rise = math.sin(math.pi * min(1.0, t / 0.92)) ** 0.85
    skew = 1.0 - 0.28 * t                                    # the back half lower than the front
    return 3.0 + (SAIL_PEAK - 3.0) * rise * skew

def sail_base(Z):
    """y (hips coordinates, up = -) of the top of the back at Z, a little inside the skin."""
    return -12.25 + 1.0 if Z > -7.0 else -15.5 + 1.0

SPINE_STEP = 4.0
SAIL_TOP0 = -14.5          # the back's top line in hips coordinates (the sail stands on it)
sail_cols = []
z = SAIL_Z0 + 1.0
while z < SAIL_Z1 - 1.0:
    sail_cols.append(z); z += 2.0

def sail_cube(Z, h, width, depth, mat):
    """One column of the sail at hips-z Z (centre), h tall above the back: in the body part or the hips part."""
    base = sail_base(Z)
    top = SAIL_TOP0 - h                                      # one smooth top line over the step from back to hips
    if Z < -7.0:                                             # body part: body = hips + (0, -1.5, -8)
        p, zz, off = body, Z + 8.0, 1.5
    else:
        p, zz, off = hips, Z, 0.0
    hh = q(base - top)
    cube(p, -width / 2, top + off, zz - depth / 2, width, hh + 1.5, depth, mat)

for Z in sail_cols:
    h = q(sail_height(Z))
    sail_cube(Z, h, 1.0, 2.0, "sail")                       # the membrane
# the neural spines: bony rods standing proud of the membrane, poking out a little at the top edge
Z = SAIL_Z0 + 2.0
while Z < SAIL_Z1 - 1.0:
    h = q(sail_height(Z))
    sail_cube(Z, q(h + 0.75), 1.5, 1.0, "sailrib")
    sail_cube(Z, q(h * 0.55), 2.0, 1.5, "sailrib")           # thicker at the root
    Z += SPINE_STEP

# ============================================================== neck (long, a gentle S)
neck1 = part("neck1", "body", (0, -2.5, -48.5), (-0.40, 0, 0), field=True, region="neck")
bevel(neck1, -8.0, -8.25, -13, 16, 16.5, 17)
neck2 = part("neck2", "neck1", (0, -0.25, -11.5), (-0.10, 0, 0), field=True, region="neck")
bevel(neck2, -7.25, -7.5, -13, 14.5, 15, 15.5)
throat = part("throat", "neck2", (0, 6.75, -5), field=True, region="neck")
bevel(throat, -5.0, -2.5, -7.5, 10, 3.5, 13)
neck3 = part("neck3", "neck2", (0, -0.25, -11.5), (0.12, 0, 0), field=True, region="neck")
bevel(neck3, -6.75, -7.0, -11.5, 13.5, 13.5, 13)

# ============================================================== head (the long, low crocodile skull)
head = part("head", "neck3", (0, -0.5, -9.5), (0.44, 0, 0), field=True, region="head")
bevel(head, -6.0, -8.0, -15.0, 12, 12, 16.5)                                  # cranium
bevel(head, -6.75, -3.5, -12.0, 13.5, 7.5, 11)                                # jaw muscles / quadrate
bevel(head, -4.75, -6.75, -22.5, 9.5, 8.75, 8.5)                              # the snout rising to the brow
bevel(head, -4.0, -5.0, -36.0, 8, 7, 22, faces_full={"bottom": "mouth"})      # long, low snout
bevel(head, -5.0, -5.5, -44.5, 10, 7.5, 9.5, faces_full={"bottom": "mouth"})  # the rosette (wide tip)
cube(head, -2.0, -5.75, -42.5, 4, 1.0, 21)                                    # nasal ridge
for k, hk in enumerate((1.0, 1.75, 2.25, 2.0, 1.25)):                       # the little bony crest before the eyes
    cube(head, -1.0, -5.5 - hk, -29.0 + k * 1.75, 2.0, hk + 0.75, 1.75)
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.75, 2.0), -9.0, -13.5, 2.0, 1.75, 6.5)                 # brow ridge
    cube(head, xo(-7.0, 1.75), -2.0, -11.0, 1.75, 4.25, 7.0)                 # cheek
    cube(head, xo(-4.5, 0.75), -2.5, -35.0, 0.75, 1.75, 21)                  # upper lip line
    cube(head, xo(-5.5, 0.75), -2.75, -44.0, 0.75, 2.0, 8.5)                 # rosette lip
    cube(head, xo(-6.25, 0.5), -5.5, -10.0, 0.5, 2.75, 3.25, "eye")          # eye (high on the side)
    cube(head, xo(-6.5, 1.0), -2.75, -10.25, 1.0, 0.75, 3.75)                # lower eyelid
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 1.75, -5.25, -25.5), field=True, region="head")
    cube(n, -0.5, -0.5, -1.25, 1.0, 1.0, 2.5, "nostril")                     # nostrils set far back on the snout
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 6.0, -8.0, -8.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # no movable crest: empty parts keep the shared rig (the crest animation moves nothing)
    part(f"crest{'L' if sx > 0 else 'R'}", "head", (sx * 1.5, -8.5, -14.0), field=True, region="spike")

jaw = part("jaw", "head", (0, 2.0, -11.0), (0.06, 0, 0), field=True, region="head")
cube(jaw, -4.0, 0.25, -26.0, 8.0, 3.5, 26.0, "skin", {"top": "mouth"})
cube(jaw, -4.75, 0.25, -33.5, 9.5, 3.75, 7.75, "skin", {"top": "mouth"})     # the rosette of the lower jaw
bevel(jaw, -3.5, 2.75, -25.0, 7, 3.0, 24)            # deep, narrow dentary
bevel(jaw, -6.5, -1.0, -3.5, 13, 7.0, 8.5)           # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -4.5 if sx < 0 else 3.75, 0.5, -32.5, 0.75, 2.5, 29)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.5, -0.5, -24.0, 5.0, 1.25, 24.0, "tongue")

ti = 0
for sx in (-1, 1):
    # the rosette: a few big teeth at the tip, then the notch, then a long row of smaller ones
    for zz, ln in ((-43.5, 4.25), (-41.25, 4.75), (-39.0, 4.0)):
        tooth("head", f"toothU{ti}", (sx * 4.25, 1.75, zz), ln, rake=0.12, splay=sx * 0.10); ti += 1
    for k in range(9):
        zz = -34.5 + k * 2.25
        ln = [2.75, 3.25, 3.25, 3.0, 2.75, 2.5, 2.25, 2.0, 1.75][k]
        tooth("head", f"toothU{ti}", (sx * 3.5, 1.75, zz), ln, rake=0.06, splay=sx * 0.05); ti += 1
for xx in (-2.0, 0.0, 2.0):                                                # premaxillary teeth
    tooth("head", f"toothU{ti}", (xx, 1.75, -44.0), 3.25, rake=0.25); ti += 1
for sx in (-1, 1):
    for zz, ln in ((-32.5, 3.75), (-30.5, 4.0)):
        tooth("jaw", f"toothL{ti}", (sx * 4.0, 0.6, zz), ln, up=True, rake=-0.12, splay=-sx * 0.08); ti += 1
    for k in range(9):
        zz = -25.0 + k * 2.25
        ln = [2.75, 3.0, 2.75, 2.5, 2.5, 2.25, 2.0, 1.75, 1.5][k]
        tooth("jaw", f"toothL{ti}", (sx * 3.25, 0.6, zz), ln, up=True, rake=-0.06, splay=-sx * 0.05); ti += 1
for xx in (-1.5, 1.5):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -33.0), 3.0, up=True, rake=-0.25); ti += 1

# ============================================================== tail (10 segments: long, deep and paddle-like)
TAIL_W = [16, 13.5, 11.5, 9.75, 8.25, 6.75, 5.5, 4.25, 3.25, 2.5]
TAIL_H = [16, 14.5, 13.25, 12, 10.75, 9.5, 8.25, 7, 5.75, 4.25]
TAIL_L = [12.5, 12.5, 12.5, 12, 12, 11.5, 11.5, 11, 10.5, 10]
TAIL_R = [-0.10, -0.05, -0.02, 0.0, 0.01, 0.02, 0.03, 0.04, 0.05, 0.06]
prev, pv = "hips", (0, -3, 10.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -1.0, -1.25, TAIL_L[i], 2.0, 2.5, 3.0)
    # the tail fin: a low run of spines along the top (sail-coloured) and a keel underneath, for swimming
    if 1 <= i <= 8:
        fin = q(max(1.5, 4.25 - 0.3 * i))
        for k in range(int(TAIL_L[i] // 2)):
            zz = 0.25 + k * 2.0
            cube(t, -0.5, -TAIL_H[i] / 2 - fin + 0.5, zz, 1.0, fin, 2.0, "sail")
        for k in range(int(TAIL_L[i] // 4)):
            cube(t, -0.75, -TAIL_H[i] / 2 - fin, 1.0 + k * 4.0, 1.5, fin + 0.75, 1.0, "sailrib")
    if 3 <= i <= 8:
        keel = q(max(1.25, 2.75 - 0.2 * (i - 3)))
        cube(t, -0.5, TAIL_H[i] / 2 - 0.5, 0.5, 1.0, keel, TAIL_L[i] - 0.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (the T. rex's pivots and lengths, a little leaner)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 10.25, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    bevel(th, -7.0, -9, -9.5, 14, 25.5, 19)
    bevel(th, -4.75, 13.5, -6.25, 9.5, 6.5, 12.5)
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    bevel(sh, -5.0, -2, -5.0, 10, 18, 10)
    bevel(sh, -3.5, 0, 2.75, 7, 12, 3.75)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    bevel(mt, -3.5, -1, -3.75, 7, 13.5, 7)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -5.25, 0, -5.5, 10.5, 3.25, 9.5)
    for j, (tx, ty) in enumerate(((-3.5, 0.30), (0, 0), (3.5, -0.30))):     # long, splayed toes (for soft river banks)
        tl = 8.0 if j == 1 else 7.0
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.5), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.25, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [1.75, 1.5, 1.0], [1.5, 1.0, 0.75], 0.25, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.25, 1.0], [1.0, 0.5], 0.4)

# ============================================================== arms (big and robust; a huge hooked thumb claw)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 9.0, 7.5, -42.0), (0.30, 0, -sx * 0.14), field=True, region="arm")
    bevel(ua, -2.75, -1.5, -3.0, 5.5, 13, 6)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 11, 0), (-1.05, 0, 0), field=True, region="arm")
    bevel(fa, -2.25, -1, -2.5, 4.5, 11, 5)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 9.5, 0), (0.45, 0, 0), field=True, region="arm")
    bevel(hd, -2.75, 0, -2.5, 5.5, 3.5, 5)
    # (fx, length, splay); finger 0 is the thumb, turned in, with the biggest claw
    fingers = [(sx * -2.25, 3.0, -sx * 0.45), (-0.5 * sx, 5.0, 0.05 * sx), (1.6 * sx, 4.25, -0.08 * sx)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 0
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 3.0, -0.75 if not thumb else -1.25),
                  (0.35 if not thumb else -0.15, 0, fz), region="arm", field=True)
        cube(f1, -0.625, 0, -0.625, 1.25, q(fl * 0.55), 1.25)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.2, 0, 0), region="arm")
        cube(f2, -0.5, 0, -0.5, 1.0, q(fl * 0.45), 1.0)
        if thumb:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                       [3.5, 3.25, 2.75, 2.0], [1.75, 1.25, 1.0, 0.5], 0.32)
        else:
            claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                       [2.25, 2.0, 1.75, 1.25], [1.25, 1.0, 0.75, 0.5], 0.3)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== low scutes along the neck (the shared "neck" group)
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def scute_row(parent, zs, ytop, xs, base, height, tilt, group):
    global oi
    for zz in zs:
        for xx, sc in xs:
            scute(parent, f"spike{oi}", (xx + rng.uniform(-0.1, 0.1), ytop, zz + rng.uniform(-0.2, 0.2)),
                  (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-10, 0, 2.5), -6.75, [(0, 1.0)], 1.75, 1.5, -0.3, "neck")
scute_row("neck2", frange(-12, 1, 2.5), -7.25, [(0, 1.0)], 2.0, 1.75, -0.3, "neck")
scute_row("neck1", frange(-12, 2, 2.5), -8.0, [(0, 1.0)], 2.0, 2.0, -0.3, "neck")

EYES = [(sx * 6.0, -4.125, -8.375) for sx in (-1, 1)]
print("teeth", ti, "neck scutes", oi, "sail columns", len(sail_cols))
