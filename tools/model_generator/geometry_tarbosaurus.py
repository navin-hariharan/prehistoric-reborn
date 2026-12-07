"""Tarbosaurus bataar - the "alarming lizard" of the Nemegt Formation, Mongolia (Late Cretaceous): T. rex's closest
Asian cousin - geometry built from the T. rex's (geometry_trex.py: the same rig and part names, so the animation code
carries over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

What sets it apart from the T. rex (Hurum & Sabath 2003):
 - a NARROW skull - the T. rex's broad back of the head (its forward-facing eyes) is missing: the head is ~20 % narrower
   all over, the eyes look out to the sides
 - the smallest arms, for its size, of any tyrannosaur (~25 % shorter than the T. rex's)
 - the lower jaw locks stiff at the joint (the "locking" bite): drawn as the T. rex's, the behaviour does the rest
The leg pivots are the T. rex's (gait calibration stays valid); the renderer draws it smaller (~11 blocks long)."""
import random

PARTS, BYNAME = [], {}
rng = random.Random(1796010276)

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
    """Thick, banana-shaped T. rex tooth."""
    t = part(name, parent, pivot, (rake, 0, splay), region="tooth")
    widths = [1.25, 1.0, 0.75, 0.5] if length >= 3.0 else [1.0, 0.75, 0.5]
    fr = [0.36, 0.28, 0.22, 0.14][:len(widths)]
    taper(t, widths, [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1, depth_scale=1.15)

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def scute(parent, name, pivot, rot, base, height, group):
    """Low bony osteoderm bump (two steps) growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    b2 = max(0.25, q(base * 0.55))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.45))
    cube(s, -base / 2, -h1, -base / 2, base, h1 + 0.25, base, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -b2 / 2, b2, h2, b2, "scute")
    return s

def feather(parent, name, pivot, rot, width, length):
    """Flat, slightly tapered tuft of proto-feathers growing up (-y) from its pivot (feathered variant only)."""
    f = part(name, parent, pivot, rot, region="quill", group="feather")
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.1, -0.25, w2, l2, 0.5, "feather")
    return f

# ============================================================== torso (barrel chest)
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
bevel(rib, -10, 5.5, -12, 20, 5.5, 29)            # deep belly
bevel(rib, -8.5, 5.0, -19.5, 17, 6.0, 11)         # pectoral keel
bevel(rib, -13.25, -12.5, -6.5, 26.5, 16.5, 19)   # rib flank fill

# ============================================================== neck (short, thick S-curve) & head
neck1 = part("neck1", "body", (0, -2.5, -38.5), (-0.36, 0, 0), field=True, region="neck")
bevel(neck1, -9.75, -9.75, -11, 19.5, 19.5, 16)
neck2 = part("neck2", "neck1", (0, -0.25, -8.5), (-0.12, 0, 0), field=True, region="neck")
bevel(neck2, -9.25, -9.25, -10.5, 18.5, 18.5, 14)
throat = part("throat", "neck2", (0, 8.25, -4), field=True, region="neck")
bevel(throat, -6.5, -3.0, -6.5, 13, 3.75, 12)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.06, 0, 0), field=True, region="neck")
bevel(neck3, -9.0, -8.75, -9, 18, 17.5, 11.5)

head = part("head", "neck3", (0, -0.75, -7.5), (0.50, 0, 0), field=True, region="head")
bevel(head, -10.25, -10.25, -17.5, 20.5, 15.5, 18.5)                         # broad cranium
bevel(head, -11.0, -4.5, -14, 22, 9.0, 13)                                   # jaw muscles / jugal flare
bevel(head, -7.5, -9.0, -32, 15, 12, 16, faces_full={"bottom": "mouth"})    # deep snout
bevel(head, -6.25, -8.0, -36.5, 12.5, 10.5, 5.75, faces_full={"bottom": "mouth"})  # blunt snout tip
cube(head, -3.75, -10.0, -34.5, 7.5, 1.25, 20)                               # nasal ridge
for k in range(7):                                                            # nasal rugosities
    cube(head, -2.75 + (k % 2) * 0.5, -10.75, -33.5 + k * 2.75, 1.75 + (k % 3) * 0.25, 1.0, 1.75)
    cube(head, 1.0 - (k % 2) * 0.5, -10.75, -32.25 + k * 2.75, 1.75, 1.0, 1.5)
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-9.25, 4.5), -12.0, -19.0, 4.5, 2.25, 5.5)                 # lacrimal horn base
    cube(head, xo(-8.75, 3.0), -13.25, -18.25, 3.0, 1.5, 3.5)                # lacrimal horn tip
    cube(head, xo(-11.0, 2.0), -8.75, -11.0, 2.0, 3.5, 5.0)                  # postorbital boss
    bevel(head, xo(-11.75, 3.25), -3.25, -12.5, 3.25, 5.5, 9)                # jugal (cheek) boss
    cube(head, xo(-8.5, 1.0), -5.75, -31.0, 1.0, 2.0, 15)                    # upper lip bulge
    cube(head, xo(-10.15, 0.5), -8.25, -16.0, 0.5, 2.75, 3.25, "eye")        # eye (forward-set)
    cube(head, xo(-10.5, 1.5), -5.5, -16.25, 1.5, 0.75, 3.75)                # lower eyelid
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 5.75, -6.0, -35.75), field=True, region="head")
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 9.93, -10.75, -14.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # no crest on a T. rex: empty parts keep the shared rig (the crest animation moves nothing)
    part(f"crest{'L' if sx > 0 else 'R'}", "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")

jaw = part("jaw", "head", (0, 2.5, -14), (0.10, 0, 0), field=True, region="head")
cube(jaw, -6.75, 0.25, -22.25, 13.5, 4.5, 23.25, "skin", {"top": "mouth"})
bevel(jaw, -6.0, 3.5, -21.5, 12, 4.25, 21)          # deep dentary
bevel(jaw, -8.75, -1.0, -3.0, 17.5, 8.0, 9)          # jaw joint / adductors
for sx in (-1, 1):
    cube(jaw, -7.25 if sx < 0 else 6.25, 0.75, -21.5, 1.0, 3.5, 19)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.75, -0.5, -17.0, 7.5, 1.25, 18.0, "tongue")

ti = 0
for sx in (-1, 1):
    zs = [-34.0, -31.75, -29.5, -27.25, -25.0, -22.75, -20.5, -18.25]
    for k, zz in enumerate(zs):
        ln = [4.25, 5.0, 4.75, 4.25, 4.0, 3.5, 3.0, 2.5][k]
        tooth("head", f"toothU{ti}", (sx * (6.5 if zz > -32 else 5.5), 2.25, zz), ln, rake=0.10, splay=sx * 0.08); ti += 1
for xx in (-3.5, -1.25, 1.25, 3.5):                                       # premaxillary teeth (D-shaped)
    tooth("head", f"toothU{ti}", (xx, 2.25, -36.0), 3.5, rake=0.18); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-20.5, -18.25, -16.0, -13.75, -11.5, -9.25, -7.0]):
        ln = [3.75, 4.25, 4.0, 3.5, 3.0, 2.5, 2.0][k]
        tooth("jaw", f"toothL{ti}", (sx * 5.75, 0.6, zz), ln, up=True, rake=-0.10, splay=-sx * 0.06); ti += 1
for xx in (-3.0, -1.0, 1.0, 3.0):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -21.75), 3.0, up=True, rake=-0.22); ti += 1

# ============================================================== tail (10 segments, held straight and heavy)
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

# ============================================================== legs (same pivots as the Indominus, heavier)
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

# ============================================================== arms (tiny, two fingers + a vestigial third)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 10.5, 9.0, -33.5), (0.40, 0, -sx * 0.12), field=True, region="arm")
    bevel(ua, -1.75, -1.0, -2.0, 3.5, 8.0, 4.0)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.75, 0), (-1.15, 0, 0), field=True, region="arm")
    cube(fa, -1.5, -0.75, -1.5, 3.0, 6.0, 3.0)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 5.0, 0), (0.40, 0, 0), field=True, region="arm")
    cube(hd, -1.75, 0, -1.5, 3.5, 2.25, 3.0)
    fingers = [(-0.75, 3.5, 0.08), (0.75, 3.75, -0.08), (sx * 1.75, 0.75, sx * 0.4)]
    for j, (fx, fl, fz) in enumerate(fingers):
        vest = j == 2
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 2.0, 0.0), (0.30, 0, fz), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        if vest:
            continue
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.2, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                   [1.75, 1.5, 1.0], [1.0, 0.75, 0.5], 0.35)
    part(f"{nm}Finger3a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)   # (no fourth digit: empty, keeps the rig)

# ============================================================== osteoderm scutes (low rows; the "spike" groups)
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
            scute(parent, f"spike{oi}", (xx + rng.uniform(-0.15, 0.15), ytop, zz + rng.uniform(-0.25, 0.25)),
                  (tilt + rng.uniform(-0.08, 0.08), 0, (-0.25 if xx < -1 else 0.25 if xx > 1 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1

scute_row("neck3", frange(-8, 1, 3.0), -8.5, [(-1.75, 1.0), (1.75, 1.0)], 2.0, 1.75, -0.3, "neck")
scute_row("neck2", frange(-10, 2, 3.0), -9.0, [(-2.0, 1.0), (2.0, 1.0)], 2.0, 1.75, -0.3, "neck")
scute_row("neck1", frange(-10, 3, 3.0), -9.5, [(-2.25, 1.0), (2.25, 1.0)], 2.25, 2.0, -0.3, "neck")
scute_row("body", frange(-40, -6, 3.0), -12.25, [(-2.25, 1.0), (2.25, 1.0), (-6.25, 0.7), (6.25, 0.7)], 2.25, 2.0, -0.3, "back")
scute_row("hips", frange(-7, 10, 3.0), -12.0, [(-2.25, 1.0), (2.25, 1.0), (-6.0, 0.7), (6.0, 0.7)], 2.25, 2.0, -0.35, "back")
for n in range(1, 11):
    w, h, l = TAIL_W[n - 1], TAIL_H[n - 1], TAIL_L[n - 1]
    scale = max(0.4, 1.0 - (n - 1) * 0.07)
    xs = [(-max(0.9, w * 0.13), 1.0), (max(0.9, w * 0.13), 1.0)] if n <= 8 else [(0, 1.0)]
    scute_row(f"tail{n}", frange(0.75, l - 0.75, 3.0), -h / 2 + 0.25, xs, 2.0 * scale, 1.75 * scale, -0.4, "tail")

# ============================================================== feather coat (shown only on the feathered variant)
fi = 0
def feather_row(parent, zs, ytop, xs, width, length, tilt, splay=0.0):
    """xs: list of (x, scale). Tufts lie back along the body (tilt) and fan outward on the flanks (splay)."""
    global fi
    for zz in zs:
        for xx, sc in xs:
            side = -1 if xx < -0.5 else 1 if xx > 0.5 else 0
            feather(parent, f"feather{fi}", (xx + rng.uniform(-0.3, 0.3), ytop, zz + rng.uniform(-0.4, 0.4)),
                    (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.1, 0.1), side * splay + rng.uniform(-0.12, 0.12)),
                    q(width * sc), q(length * sc * rng.uniform(0.8, 1.2)))
            fi += 1

# shaggy mane on the neck and shoulders, a crest of plumes down the back, a fringe along the tail, arm tufts
feather_row("neck3", frange(-8, 1, 2.0), -8.75, [(0, 1.0), (-4.5, 0.9), (4.5, 0.9), (-7.75, 0.8), (7.75, 0.8)], 4.0, 12.0, -0.8, 1.0)
feather_row("neck2", frange(-10, 2, 2.0), -9.25, [(0, 1.0), (-4.5, 0.95), (4.5, 0.95), (-8.0, 0.85), (8.0, 0.85)], 4.25, 13.5, -0.8, 1.0)
feather_row("neck1", frange(-10, 3, 2.0), -9.75, [(0, 1.0), (-5.0, 0.95), (5.0, 0.95), (-8.5, 0.9), (8.5, 0.9)], 4.5, 14.0, -0.8, 1.05)
feather_row("body", frange(-41, -6, 2.25), -12.5, [(0, 1.0), (-4.75, 0.9), (4.75, 0.9), (-9.5, 0.8), (9.5, 0.8)], 4.25, 12.0, -0.9, 1.1)
feather_row("hips", frange(-7, 10, 2.25), -12.25, [(0, 1.0), (-4.75, 0.9), (4.75, 0.9), (-9.0, 0.75), (9.0, 0.75)], 4.0, 11.0, -0.95, 1.1)
for n in range(1, 9):
    w, h, l = TAIL_W[n - 1], TAIL_H[n - 1], TAIL_L[n - 1]
    scale = max(0.45, 1.0 - (n - 1) * 0.08)
    xs = [(0, 1.0)] + ([(-w * 0.3, 0.8), (w * 0.3, 0.8)] if n <= 5 else [])
    feather_row(f"tail{n}", frange(0.5, l - 0.5, 2.5), -h / 2 + 0.25, xs, 3.75 * scale, 10.0 * scale, -1.0, 0.9)
for nm in ("leftUpperArm", "rightUpperArm"):
    for k, yy in enumerate((0.5, 3.0, 5.5)):
        feather(nm, f"feather{fi}", (0, yy, 1.75), (1.2, 0, 0), 2.5, 4.5 - k * 0.5); fi += 1


# ============================================================== Tarbosaurus: the narrow skull, the smaller arms
SKULL_K = 0.8
ARM_K = 0.75


def _subtree(root):
    out, todo = [], [root]
    while todo:
        n = todo.pop()
        out.append(n)
        todo.extend(p["name"] for p in PARTS if p["parent"] == n)
    return out


for nm in _subtree("head"):
    p = BYNAME[nm]
    for c in p["cubes"]:
        x0, x1 = c["x"] * SKULL_K, (c["x"] + c["w"]) * SKULL_K
        c["x"] = q(x0)
        c["w"] = max(0.25, q(x1 - x0))
    if nm != "head":
        px, py, pz = p["pivot"]
        p["pivot"] = (q(px * SKULL_K), py, pz)
for side in ("left", "right"):
    for nm in _subtree(f"{side}UpperArm"):
        p = BYNAME[nm]
        for c in p["cubes"]:
            for k in ("x", "y", "z"):
                c[k] = q(c[k] * ARM_K)
            for k in ("w", "h", "d"):
                c[k] = max(0.25, q(c[k] * ARM_K))
        if nm != f"{side}UpperArm":
            px, py, pz = p["pivot"]
            p["pivot"] = (q(px * ARM_K), q(py * ARM_K), q(pz * ARM_K))

EYES = [(sx * q(9.9 * SKULL_K), -6.875, -14.375) for sx in (-1, 1)]
print("scutes", oi, "feathers", fi, "teeth", ti)
