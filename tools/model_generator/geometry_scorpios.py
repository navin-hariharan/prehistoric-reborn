"""Scorpios rex (E750) - geometry on the shared rig (same part names as the Indominus, so every animation carries
over; the leg pivots are identical, so the gait calibration LEG_PX / STRIDE_PX stays valid).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

From the reference sheet and the series: a lean, hunched, bony hybrid; a flat (brachycephalic) face with an
overbite of jagged, uneven teeth; red slit-pupil eyes set high on the skull; a messy crown of quills on the head
and neck; LONG arms with grasping three-fingered hands, an opposable thumb and big hooked claws, the forearms
bristling with venomous spines up to the elbow; raptor legs with a raised sickle claw on each inner toe and a pair
of spurs at the back of each ankle; a long, semi-prehensile tail that curls up at the tip like a scorpion's,
lined with venomous quills that get longer toward the tip."""
import random

PARTS, BYNAME = [], {}
rng = random.Random(1796013789)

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
    """Jagged, uneven fang."""
    t = part(name, parent, pivot, (rake, rng.uniform(-0.12, 0.12), splay), region="tooth")
    widths = [1.0, 0.75, 0.5] if length >= 2.5 else [0.75, 0.5]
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
    """Tapered banded quill growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region=region, group=group)
    y = 0.0
    for k in range(levels):
        f = 1 - k / levels
        wd = max(0.25, q(base * f))
        ln = max(0.25, q(height / levels + (0.25 if k == 0 else 0)))
        cube(s, -wd / 2, -y - ln, -wd / 2, wd, ln, wd, mat)
        y += (ln - 0.15) if k == 0 else ln
    return s

# ============================================================== torso (lean, hunched, bony)
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
bevel(hips, -8.5, -9, -9, 17, 18, 20)
bevel(hips, -6.5, -10.75, -8, 13, 4, 17)
bevel(hips, -9.25, -4.5, -6, 18.5, 12, 13)

body = part("body", "hips", (0, -1.5, -8), (0.06, 0, 0), field=True, region="body")
bevel(body, -9.25, -9.5, -24, 18.5, 19.5, 25)       # torso
bevel(body, -8.5, -9.25, -36, 17, 19, 14)          # chest
bevel(body, -7, -11.0, -34, 14, 4, 30)             # spine ridge
bevel(body, -7.75, -8.5, -41, 15.5, 15.5, 8)       # shoulders
rib = part("ribcage", "body", (0, 6, -22), field=True, region="body")
bevel(rib, -7, 3.5, -11, 14, 4.0, 25)              # (lean) belly
bevel(rib, -6, 3.0, -18, 12, 4.5, 9)               # keel
bevel(rib, -9.75, -12, -6, 19.5, 14, 17)           # flank fill
for side in (-1, 1):                               # bony ribs standing out on the flanks
    for k in range(7):
        x = (9.5 if side > 0 else -10.25) - side * (1.75, 1.5, 0, 0, 0, 0, 0)[k]   # the front ribs follow the narrowing chest
        cube(rib, x, -10.5 + k * 0.25, -5 + k * 2.5 - 12, 0.75, 13.0 - k * 0.5, 1.0)

# ============================================================== neck & head (flat face, overbite, red eyes high up)
neck1 = part("neck1", "body", (0, -3.0, -37), (-0.48, 0, 0), field=True, region="neck")
bevel(neck1, -6.5, -7, -13, 13, 14, 19)
neck2 = part("neck2", "neck1", (0, -0.25, -11), (-0.2, 0, 0), field=True, region="neck")
bevel(neck2, -6, -6.5, -12.5, 12, 13, 17)
throat = part("throat", "neck2", (0, 6.25, -5), field=True, region="neck")
bevel(throat, -4.25, -2.5, -7, 8.5, 3.0, 14)
neck3 = part("neck3", "neck2", (0, -0.5, -11), (0.08, 0, 0), field=True, region="neck")
bevel(neck3, -5.5, -6, -11, 11, 12, 15)

head = part("head", "neck3", (0, -1, -9), (0.66, 0, 0), field=True, region="head")
bevel(head, -7.25, -9.0, -14, 14.5, 13, 15)                                   # cranium
bevel(head, -7.75, -4, -11, 15.5, 7.5, 10)                                     # jaw muscles
bevel(head, -5.75, -7.75, -24.5, 11.5, 9.5, 11.5, faces_full={"bottom": "mouth"})  # short, flat muzzle
bevel(head, -5.0, -6.75, -27.5, 10, 8.25, 4.0, faces_full={"bottom": "mouth"})     # blunt snout (overhangs the jaw)
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    bevel(head, xo(-8.25, 4.5), -11.0, -15.0, 4.5, 3.0, 8)                    # heavy brow
    cube(head, xo(-7.0, 1.0), -4.75, -24.0, 1.0, 1.75, 10)                    # upper lip
    cube(head, xo(-8.25, 1.0), -2.5, -10.5, 1.0, 4.0, 7)                      # cheek
    cube(head, xo(-7.6, 0.5), -8.75, -13.75, 0.5, 2.75, 3.25, "eye")          # eye, set high
    cube(head, xo(-8.0, 1.5), -6.0, -14.0, 1.5, 0.75, 3.75)                   # lower lid
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 3.75, -5.0, -27.25), field=True, region="head")
    cube(n, -0.375, -0.625, -1.0, 0.75, 1.25, 2.0, "nostril")
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 7.4, -11.25, -12.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    for k in range(4):                                                         # cheek quills
        spike("head", f"cheekQuill{'L' if sx > 0 else 'R'}{k}", (sx * 7.5, -1.5 - k * 1.5, -8.5 + k * 1.75),
              (-1.2 - k * 0.1, 0, sx * 1.1), 1.0, 3.0 + k * 0.6, 3, region="head")
# messy crown of quills on the head
hs = 0
for k in range(7):
    for sx in (-1, 0, 1):
        if sx == 0 and k % 2: continue
        zz = -14 + k * 2.1; xx = sx * (2.0 + (k % 3) * 0.9)
        spike("head", f"headSpike{hs}", (xx + rng.uniform(-0.4, 0.4), -9.0, zz),
              (-0.75 - k * 0.07 + rng.uniform(-0.15, 0.15), rng.uniform(-0.2, 0.2), sx * 0.4 + rng.uniform(-0.15, 0.15)),
              1.25, 3.0 + k * 0.6 + rng.uniform(0, 1.5), 3, region="head")
        hs += 1

jaw = part("jaw", "head", (0, 2, -11), (0.10, 0, 0), field=True, region="head")
cube(jaw, -5, 0.25, -15.25, 10, 3.75, 16.25, "skin", {"top": "mouth"})        # shorter than the muzzle: overbite
bevel(jaw, -4.5, 2.75, -14.5, 9, 3.0, 13.5)
bevel(jaw, -6.25, -0.75, -2.5, 12.5, 6.5, 7.5)
for sx in (-1, 1):
    cube(jaw, -5.5 if sx < 0 else 4.5, 0.75, -14.5, 1.0, 3.0, 12)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.75, -0.5, -11.0, 5.5, 1.25, 12.0, "tongue")

ti = 0
for sx in (-1, 1):                     # upper teeth: long, jagged, uneven - they hang over the lower jaw
    for k, zz in enumerate([-26.25, -24.75, -23.25, -21.75, -20.25, -18.75, -17.25, -15.75, -14.25]):
        ln = [4.75, 3.0, 5.25, 3.5, 4.25, 2.75, 3.5, 2.5, 2.25][k] * rng.uniform(0.85, 1.15)
        tooth("head", f"toothU{ti}", (sx * (5.0 if zz > -25 else 4.25), 1.75, zz), ln, rake=0.08 + rng.uniform(-0.1, 0.1),
              splay=sx * (0.12 + rng.uniform(-0.06, 0.1))); ti += 1
for xx in (-2.75, -0.9, 0.9, 2.75):
    tooth("head", f"toothU{ti}", (xx, 1.75, -27.0), rng.uniform(3.0, 4.25), rake=0.25); ti += 1
for sx in (-1, 1):
    for k, zz in enumerate([-14.0, -12.5, -11.0, -9.5, -8.0, -6.5, -5.0]):
        ln = [3.0, 2.25, 3.25, 2.0, 2.5, 1.75, 1.5][k] * rng.uniform(0.85, 1.15)
        tooth("jaw", f"toothL{ti}", (sx * 4.25, 0.6, zz), ln, up=True, rake=-0.12, splay=-sx * 0.1); ti += 1

# quill crest behind the skull (perks up when it listens / raises when it is angry)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 2.25, -8.5, -0.5), field=True, region="spike")
    for k in range(6):
        ln = [10.0, 12.5, 13.5, 12.0, 10.5, 8.5][k]
        spike(nm, f"{nm}Spike{k}", (sx * k * 0.8, k * 0.4, -k * 1.2 + 1.0),
              (-1.05 + k * 0.08, sx * 0.12 * k, sx * (0.3 + k * 0.14)), 1.25, ln, 3)

# ============================================================== tail (long, slender, curls up at the tip like a scorpion's)
TAIL_W = [12, 10.5, 9, 7.75, 6.5, 5.5, 4.5, 3.75, 3, 2.25]
TAIL_H = [12, 10.5, 9, 7.75, 6.75, 5.75, 4.75, 4, 3.25, 2.5]
TAIL_L = [11, 11, 11, 11, 11, 10.5, 10.5, 10, 10, 9.5]
TAIL_R = [-0.14, -0.06, -0.02, 0.0, 0.03, 0.06, 0.11, 0.17, 0.24, 0.32]
prev, pv = "hips", (0, -3, 9.5)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i == 9:
        cube(t, -0.75, -0.75, TAIL_L[i], 1.5, 1.5, 3.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs (raptor: sickle claw raised on the inner toe, ankle spurs)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.0, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    bevel(th, -5.75, -7.5, -8, 11.5, 24, 15.5)
    bevel(th, -4.0, 13.5, -5.5, 8, 5.5, 11)
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    bevel(sh, -4.0, -2, -4.0, 8, 18, 8)
    bevel(sh, -3.0, 0, 2.5, 6, 11, 3.25)
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    bevel(mt, -2.75, -1, -3.0, 5.5, 13.5, 5.5)
    # a pair of short spurs at the back of the ankle
    for k, dx in enumerate((-1.25, 1.25)):
        claw_chain(f"{nm}Meta", f"{nm}Spur{k}_", (dx, 0.5, 2.5), (-1.9, 0, dx * 0.25), [1.75, 1.5, 1.0], [1.25, 0.75, 0.5], -0.25)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.75, 0, -4.5, 7.5, 3.25, 8)
    inner = -1 if sx > 0 else 1                   # toward the body
    for j, (tx, ty) in enumerate(((-2.5, 0.24), (0, 0), (2.5, -0.24))):
        tl = 6.5 if j == 1 else 5.5
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (tx, 0.25, -3.75), (0, ty, 0), region="foot", field=(j == 1))
        bevel(t1, -1.25, 0, -tl * 0.55, 2.5, 3.0, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.5, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.0, 0.25, -tl * 0.5, 2.0, 2.25, tl * 0.5 + 0.25)
        if (tx < 0) == (inner < 0) and j != 1:
            # the inner toe: a big raised sickle claw (held off the ground, like a raptor's)
            claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, -0.25, -tl * 0.5 + 0.5), (-2.5, 0, 0),
                       [2.25, 2.25, 2.0, 1.5], [1.75, 1.25, 1.0, 0.5], 0.42, depth_scale=0.8)
        else:
            claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 1.0, -tl * 0.5 + 0.25), (-1.4, 0, 0),
                       [1.75, 1.5, 1.25], [1.25, 1.0, 0.5], 0.3, depth_scale=0.9)
    claw_chain(f"{nm}Meta", f"{nm}DewClaw_", (0, 9.5, 2.0), (1.1, 0, 0), [1.25, 1.0], [0.75, 0.5], 0.4)

# ============================================================== arms (LONG, grasping, opposable thumb, spined forearms)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 8.25, 6.0, -32), (0.48, 0, -sx * 0.18), field=True, region="arm")
    bevel(ua, -2.75, -1.5, -3.0, 5.5, 16, 6)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 14, 0), (-1.25, 0, 0), field=True, region="arm")
    bevel(fa, -2.25, -1, -2.5, 4.5, 15, 5)
    # venomous spines from the wrist up to the elbow, sweeping back
    for k in range(6):
        spike(f"{nm}Forearm", f"{nm}ElbowSpine{k}", (sx * (0.6 if k % 2 else -0.6), 0.5 + k * 2.2, 2.25),
              (-1.25 - k * 0.04, 0, sx * (0.25 if k % 2 else -0.05)), 1.0, 3.5 + (5 - k) * 0.7, 3, region="arm")
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 13.5, 0), (0.5, 0, 0), field=True, region="arm")
    bevel(hd, -2.75, 0, -2.5, 5.5, 4, 5)
    fingers = [(-1.75, 6.0, 0.08), (0.0, 6.75, 0.0), (1.75, 6.0, -0.08), (sx * 2.75, 4.0, sx * 0.6)]
    for j, (fx, fl, fz) in enumerate(fingers):
        thumb = j == 3
        f1 = part(f"{nm}Finger{j}a", f"{nm}Hand", (fx, 3.5, -0.75 if not thumb else -1.25),
                  (0.4 if not thumb else -0.5, 0, fz * sx if not thumb else fz), region="arm", field=True)
        cube(f1, -0.625, 0, -0.625, 1.25, q(fl * 0.55), 1.25)
        f2 = part(f"{nm}Finger{j}b", f"{nm}Finger{j}a", (0, q(fl * 0.55) - 0.2, 0), (0.3, 0, 0), region="arm")
        cube(f2, -0.5, 0, -0.5, 1.0, q(fl * 0.45), 1.0)
        sc = 0.8 if thumb else 1.0
        claw_chain(f"{nm}Finger{j}b", f"{nm}Claw{j}_", (0, q(fl * 0.45) - 0.2, 0), (0.25, 0, 0),
                   [q(3.5 * sc), q(3.25 * sc), q(2.75 * sc), 2.0], [1.5, 1.25, 0.75, 0.5], 0.32)

# ============================================================== quills (dense on the neck, rows down the back, long on the tail)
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
            spike(parent, f"spike{oi}", (xx + rng.uniform(-0.3, 0.3), ytop, zz + rng.uniform(-0.4, 0.4)),
                  (tilt + rng.uniform(-0.15, 0.15), rng.uniform(-0.12, 0.12),
                   (-0.45 if xx < -1 else 0.45 if xx > 1 else 0) * (1.4 if abs(xx) > 3.5 else 1.0) + rng.uniform(-0.1, 0.1)),
                  q(base * sc), q(height * sc * rng.uniform(0.75, 1.3)), levels, group=group)
            oi += 1

row("neck3", frange(-10, 1, 2.0), -5.75, [(-1.25, 1.0), (1.25, 1.0), (-3.75, 0.8), (3.75, 0.8)], 1.5, 10.0, -0.6, "neck")
row("neck2", frange(-11.5, 2, 2.0), -6.25, [(-1.5, 1.0), (1.5, 1.0), (-4.25, 0.8), (4.25, 0.8)], 1.5, 10.5, -0.65, "neck")
row("neck1", frange(-12, 4, 2.25), -6.75, [(-1.5, 1.0), (1.5, 1.0), (-4.5, 0.75), (4.5, 0.75)], 1.5, 9.5, -0.6, "neck")
row("body", frange(-40, -6, 3.0), -10.75, [(-1.5, 1.0), (1.5, 1.0), (-5.0, 0.6)], 1.5, 7.0, -0.75, "back")
row("hips", frange(-7, 8, 3.0), -10.5, [(-1.5, 1.0), (1.5, 1.0), (5.0, 0.6)], 1.5, 6.5, -0.8, "back")
for n in range(1, 11):
    w, h, l = TAIL_W[n - 1], TAIL_H[n - 1], TAIL_L[n - 1]
    scale = 0.7 + n * 0.07                          # longer toward the tip: the venomous barbs
    xs = [(-w * 0.2, 1.0), (w * 0.2, 1.0)] + ([(-w * 0.42, 0.7), (w * 0.42, 0.7)] if n >= 4 else [])
    row(f"tail{n}", frange(0.75, l - 0.75, 2.4), -h / 2 + 0.25, xs, 1.5, 6.0 * scale, -0.95, "tail")

EYES = [(sx * 7.35, -7.375, -12.125) for sx in (-1, 1)]
print("quills", oi, "head quills", hs, "teeth", ti)
