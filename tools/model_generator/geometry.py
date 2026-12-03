"""Indominus rex v3 - geometry matched to the concept sheet.
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's 1.28x scale).
Sizes are multiples of 0.25 so the 4x HD texture maps to whole pixels."""
import random

PARTS, BYNAME = [], {}
rng = random.Random(1795911044)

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
    t = part(name, parent, pivot, (rake, 0, splay), region="tooth")
    widths = [1.0, 0.75, 0.5] if length >= 2.25 else [0.75, 0.5]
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

def spike(parent, name, pivot, rot, base, height, levels=3, mat="spike", region="spike", group=None):
    """Tapered banded spike growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region=region, group=group)
    y = 0.0
    for k in range(levels):
        f = 1 - k / levels
        wd = max(0.25, q(base * f))
        ln = max(0.25, q(height / levels + (0.25 if k == 0 else 0)))
        cube(s, -wd / 2, -y - ln, -wd / 2, wd, ln, wd, mat)
        y += (ln - 0.15) if k == 0 else ln
    return s

# ============================================================== torso
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
bevel(hips, -10, -9.5, -9, 20, 20, 21)
bevel(hips, -7.5, -11.5, -8, 15, 4, 18)
bevel(hips, -10.75, -5, -6, 21.5, 13, 14)

body = part("body", "hips", (0, -1.5, -8), (-0.04, 0, 0), field=True, region="body")
bevel(body, -11, -10, -25, 22, 22.5, 26)          # torso
bevel(body, -10, -10, -38, 20, 21.5, 15)          # chest
bevel(body, -9, -11.75, -35, 18, 4.5, 32)         # dorsal muscle ridge
bevel(body, -9, -9, -43, 18, 17.5, 9)             # shoulder / neck base
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
bevel(rib, -8.5, 4.5, -11, 17, 4.5, 27)           # belly sag
bevel(rib, -7, 4.0, -18.5, 14, 5.0, 10)           # pectoral keel
bevel(rib, -11.5, -12, -6, 23, 15, 18)            # rib flank fill
for side in (-1, 1):   # shoulder nodules
    for (yy, zz, ins) in ((-5, -36, 1.0), (-2, -33, 1.0), (-7, -30, 1.0), (-4, -26, 0.0), (1, -37, 1.0), (-6, -21, 0.0)):
        cube(body, (10.75 - ins if side > 0 else -11.75 + ins), yy, zz, 1.0, 1.25, 1.25, "spikebase")   # ins: on the hide

# ============================================================== neck & head
neck1 = part("neck1", "body", (0, -3.5, -38), (-0.42, 0, 0), field=True, region="neck")
bevel(neck1, -8, -8.5, -13, 16, 17.5, 19)
neck2 = part("neck2", "neck1", (0, -0.25, -11), (-0.18, 0, 0), field=True, region="neck")
bevel(neck2, -7.25, -7.75, -12.5, 14.5, 15.5, 17)
throat = part("throat", "neck2", (0, 7.5, -5), field=True, region="neck")
bevel(throat, -5.0, -2.75, -7, 10, 3.25, 14)
neck3 = part("neck3", "neck2", (0, -0.5, -11), (0.05, 0, 0), field=True, region="neck")
bevel(neck3, -6.5, -7, -11, 13, 14, 15)

head = part("head", "neck3", (0, -1, -9), (0.62, 0, 0), field=True, region="head")
bevel(head, -8, -9.5, -15, 16, 13.5, 16)                                  # cranium
bevel(head, -8.5, -4, -12, 17, 7.5, 11)                                    # jaw muscles
bevel(head, -6.5, -8, -30, 13, 10, 17, faces_full={"bottom": "mouth"})   # snout
bevel(head, -5.25, -7, -34, 10.5, 9, 5.5, faces_full={"bottom": "mouth"}) # snout tip
cube(head, -3.75, -9.0, -32.5, 7.5, 1.25, 17)                              # nasal ridge
cube(head, -2.5, -9.75, -28, 5, 1.0, 10)
for sx in (-1, 1):
    bevel(head, -8.75 if sx < 0 else 4.0, -11.25, -16.5, 4.75, 3.25, 10)  # brow ridge
    cube(head, -7.25 if sx < 0 else 6.25, -5.25, -28.5, 1.0, 1.75, 13)     # upper lip bulge (on the snout's side)
    cube(head, -9.0 if sx < 0 else 8.0, -2.5, -11, 1.0, 4.25, 8)           # cheek bone
    cube(head, -8.4 if sx < 0 else 7.9, -7.75, -14.25, 0.5, 2.75, 3.25, "eye")
    cube(head, -8.75 if sx < 0 else 7.25, -5.0, -14.5, 1.5, 0.75, 3.75)    # lower eyelid
    # eye-ring spikes (spiky ridge around the eye, as in the concept)
    for k, (dy, dz, ang) in enumerate(((-4.0, -16.0, -0.4), (-4.25, -13.5, -0.6), (-4.0, -11.0, -0.8),
                                       (-2.5, -9.0, -1.0), (0.5, -9.25, -1.2))):
        spike("head", f"eyeSpike{'L' if sx > 0 else 'R'}{k}", (sx * 8.0, dy - 6.5, dz),
              (ang, 0, sx * 0.9), 1.75, 2.75 + (k % 2) * 0.75, 3, region="head")
    # brow horns
    spike("head", f"browHorn{'L' if sx > 0 else 'R'}", (sx * 6.25, -11.0, -11.0), (-0.55, 0, sx * 0.3), 3.25, 5.0, 4, "spike", "head")
    # snout-ridge nodules
    for k in range(5):
        spike("head", f"snoutSpike{'L' if sx > 0 else 'R'}{k}", (sx * 3.6, -9.0, -31 + k * 3.25),
              (-0.5, 0, sx * 0.35), 1.25, 1.5 + k * 0.25, 2, region="head")
    # nostril (animated flare)
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 5.0, -5.25, -31.75), field=True, region="head")
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    # upper eyelid (animated blink / wide eyes)
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 8.03, -10.25, -12.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
# cranium spike field (head top, two staggered rows)
hs = 0
for k in range(6):
    for sx in (-1, 1):
        zz = -14 + k * 2.4; xx = sx * (1.6 + (k % 2) * 1.3)
        spike("head", f"headSpike{hs}", (xx, -9.25, zz), (-0.6 - k * 0.08, 0, sx * 0.3), 1.75, 2.5 + k * 0.35, 3, region="head")
        hs += 1

jaw = part("jaw", "head", (0, 2, -13), (0.10, 0, 0), field=True, region="head")
cube(jaw, -6, 0.25, -21.5, 12, 4.25, 22.5, "skin", {"top": "mouth"})
bevel(jaw, -5.25, 3.0, -20.5, 10.5, 3.25, 19.5)
bevel(jaw, -7, -0.75, -2.5, 14, 7, 8)
for sx in (-1, 1):
    cube(jaw, -6.5 if sx < 0 else 5.5, 0.75, -20.5, 1.0, 3.25, 18)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.25, -0.5, -16.5, 6.5, 1.25, 17.5, "tongue")

ti = 0
for sx in (-1, 1):
    zs = [-33.25, -31.5, -29.75, -28.0, -26.25, -24.5, -22.75, -21.0, -19.25, -17.5, -16.0]
    for k, zz in enumerate(zs):
        ln = [3.75, 4.25, 3.75, 3.25, 3.5, 3.0, 3.0, 2.5, 2.25, 2.0, 1.75][k]
        tooth("head", f"toothU{ti}", (sx * (6.0 if zz > -31 else 5.0), 2.0, zz), ln, rake=0.12, splay=sx * 0.08); ti += 1
for xx in (-3.5, -1.25, 1.25, 3.5):
    tooth("head", f"toothU{ti}", (xx, 2.0, -33.6), 3.25 if abs(xx) < 2 else 3.75, rake=0.2); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-20.25, -18.5, -16.75, -15.0, -13.25, -11.5, -9.75, -8.0, -6.25]):
        ln = [3.25, 3.5, 3.0, 3.0, 2.75, 2.5, 2.25, 2.0, 1.75][k]
        tooth("jaw", f"toothL{ti}", (sx * 5.25, 0.6, zz), ln, up=True, rake=-0.12, splay=-sx * 0.06); ti += 1
for xx in (-3.0, -1.0, 1.0, 3.0):
    tooth("jaw", f"toothL{ti}", (xx, 0.6, -21.0), 2.75, up=True, rake=-0.25); ti += 1

# head crest (perks up when listening) - long banded quill-spikes behind the skull
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 2.5, -9.0, -1.5), field=True, region="spike")
    for k in range(5):
        ln = [9.5, 11.0, 12.0, 10.5, 8.5][k]
        spike(nm, f"{nm}Spike{k}", (sx * k * 0.9, k * 0.4, -k * 1.4 + 1.0),
              (-1.0 + k * 0.08, sx * 0.1 * k, sx * (0.25 + k * 0.12)), 1.75, ln, 3)

# ============================================================== tail (10 segments, curls up at the tip)
TAIL_W = [15.5, 14, 12.5, 11, 9.5, 8, 6.5, 5, 3.75, 2.5]
TAIL_H = [14.5, 13, 11.5, 10, 8.5, 7, 5.75, 4.75, 3.5, 2.5]
TAIL_L = [11, 11, 11, 11, 10.5, 10.5, 10, 10, 9.5, 9]
TAIL_R = [-0.12, -0.06, -0.03, 0.0, 0.02, 0.05, 0.08, 0.13, 0.19, 0.25]
prev, pv = "hips", (0, -3, 10)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 3.0)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 10.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    bevel(th, -6.75, -8, -8.75, 13.5, 25, 17.5)
    bevel(th, -4.5, 13.5, -6, 9, 6, 12)
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    bevel(sh, -4.75, -2, -4.75, 9.5, 18, 9.5)
    bevel(sh, -3.5, 0, 2.75, 7, 12, 3.75)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    bevel(mt, -3.25, -1, -3.5, 6.5, 13.5, 6.5)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -4.25, 0, -5, 8.5, 3.5, 8.5)
    for j, (tx, ty) in enumerate(((-2.9, 0.24), (0, 0), (2.9, -0.24))):
        tl = 6.5 if j == 1 else 5.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -4.25), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.5, 0, -tl * 0.55, 3.0, 3.25, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.25, 0.25, -tl * 0.5, 2.5, 2.5, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                   [2.0, 1.75, 1.5], [1.5, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.5), (1.1, 0, 0), [1.5, 1.25, 1.0], [1.0, 0.75, 0.5], 0.4)

# ============================================================== arms
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 9.25, 7.5, -34), (0.28, 0, -sx * 0.14), field=True, region="arm")
    bevel(ua, -2.5, -1.5, -2.75, 5, 13, 5.5)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 11, 0), (-1.0, 0, 0), field=True, region="arm")
    bevel(fa, -2, -1, -2.25, 4, 12, 4.5)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 10.25, 0), (0.45, 0, 0), field=True, region="arm")
    bevel(hd, -2.5, 0, -2.25, 5, 3.5, 4.5)
    fingers = [(-1.6, 4.5, 0.06), (0.0, 5.25, 0.0), (1.6, 4.5, -0.06), (sx * 2.5, 2.5, sx * 0.5)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 3.0, -0.75 if not thumb else -1.0),
                  (0.35 if not thumb else -0.2, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.5, 0, -0.5, 1.0, q(fl * 0.55), 1.0)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.2, 0, 0), region="arm")
        cube(f2, -0.375, 0, -0.375, 0.75, q(fl * 0.45), 0.75)
        sc = 0.75 if thumb else 1.0
        # talons hook BACK toward the palm (concave side ventral), like a raptor's hand claw
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.2, 0, 0),
                   [q(3.0 * sc), q(2.75 * sc), q(2.5 * sc), 1.75], [1.25, 1.0, 0.75, 0.5], 0.3)

# ============================================================== dorsal spike field (banded, dense)
oi = 0
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out

def row(parent, zs, ytop, xs, base, height, tilt, group, levels=3):
    global oi
    for zz in zs:
        for xx, sc in xs:
            spike(parent, f"spike{oi}", (xx + rng.uniform(-0.2, 0.2), ytop, zz + rng.uniform(-0.3, 0.3)),
                  (tilt + rng.uniform(-0.1, 0.1), rng.uniform(-0.08, 0.08),
                   (-0.35 if xx < -1 else 0.35 if xx > 1 else 0) * (1.4 if abs(xx) > 4 else 1.0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), levels, group=group)
            oi += 1

row("neck3", frange(-10, 1, 2.5), -6.75, [(-1.5, 1.0), (1.5, 1.0), (-4.5, 0.75), (4.5, 0.75)], 2.25, 12.5, -0.55, "neck")
row("neck2", frange(-11.5, 2, 2.5), -7.5, [(-1.75, 1.0), (1.75, 1.0), (-5.0, 0.75), (5.0, 0.75)], 2.25, 13.0, -0.6, "neck")
row("neck1", frange(-12, 4, 2.5), -8.25, [(-2.0, 1.0), (2.0, 1.0), (-5.5, 0.7), (5.5, 0.7)], 2.25, 12.5, -0.55, "neck")
row("body", frange(-41, -6, 2.5), -11.5, [(0, 1.0), (-3.25, 0.85), (3.25, 0.85), (-6.5, 0.6), (6.5, 0.6)], 2.25, 12.0, -0.62, "back")
row("hips", frange(-7, 9, 2.5), -11.25, [(0, 1.0), (-3.25, 0.8), (3.25, 0.8), (-6.25, 0.55), (6.25, 0.55)], 2.25, 11.0, -0.7, "back")
for n in range(1, 11):
    w, h, l = TAIL_W[n - 1], TAIL_H[n - 1], TAIL_L[n - 1]
    scale = max(0.35, 1.0 - (n - 1) * 0.075)
    xs = [(0, 1.0)] + ([(-w * 0.27, 0.65), (w * 0.27, 0.65)] if n <= 6 else [])
    row(f"tail{n}", frange(0.5, l - 0.5, 2.6 + n * 0.12), -h / 2 + 0.5, xs, 2.25 * scale, 10.0 * scale, -0.8, "tail")

print("spikes", oi, "head spikes", hs, "teeth", ti)
