"""The dodo (Raphus cucullatus) - geometry on the shared biped rig (the same part names and leg pivot lengths as every
other biped, so every animation and the gait calibration carry over), modelled after the real bird of Mauritius: about
62-75 cm tall (subfossil skeletons), 10-18 kg, a flightless giant pigeon; the renderer scales it to true size
(Dodo.MODEL_SCALE: the hips ~0.3 blocks up, the crown ~0.72). Minecraft model space: y down, front = -z, 1 unit = 1/16
block (before the model scale). The head is built after the Raphus rex's (geometry_raphusrex: the same dodo head) at
HS of its size, without the hybrid's tomial "fangs".

 - a big, round, plump body (Savery's "Edwards's Dodo" of 1626 is the standard image), fully feathered: the body is a
   ball of soft plumage with a deep breast; the thighs are hidden in it (feathered "trousers" hang over the knees)
 - a short, thick, S-curved neck rising from the front of the ball
 - the head: a big, rounded skull with a feathered "hood" over the crown and nape (cucullatus = hooded), a bare face
   round the eye; the huge beak - the upper bill nearly twice the length of the cranium, long, deep and laterally
   flattened, a slight saddle, the groove where the horny sheath starts, then the swollen tip ending in a strong
   downward hook over the lower bill; long slit nostrils near the base
 - stubby, useless wings: a short feathered arm with a little fan of pale, curled primaries, folded on the flanks
 - stout, yellow, scaly legs with three heavy forward toes, a hind toe and black claws
 - the tail: a short stub hidden in the rump, carrying the dodo's tuft of curly plumes, raised up and back
"""
import math, random

PARTS, BYNAME = [], {}
rng = random.Random(1662)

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

def claw_chain(parent, prefix, pivot, rot, lens, widths, curl, depth_scale=1.0, field_first=False):
    prev, pv, r = parent, pivot, rot
    for k, (ln, wd) in enumerate(zip(lens, widths)):
        nm = f"{prefix}{k}"
        c = part(nm, prev, pv, r, region="claw", field=field_first and k == 0)
        dd = max(0.25, q(wd * depth_scale))
        cube(c, -wd / 2, 0, -dd / 2, wd, ln, dd, "claw")
        prev, pv, r = nm, (0, ln - 0.2, 0), (curl, 0, 0)

def feather(parent, name, pivot, rot, width, length, group="feather"):
    """A flat, tapered tuft of feathers growing up (-y) from its pivot."""
    f = part(name, parent, pivot, rot, region="quill", group=group)
    w2 = max(0.5, q(width * 0.6))
    l1 = q(length * 0.6); l2 = max(0.5, q(length * 0.45))
    cube(f, -width / 2, -l1, -0.25, width, l1 + 0.25, 0.5, "feather")
    cube(f, -w2 / 2, -l1 - l2 + 0.25, -0.25, w2, l2, 0.5, "feather")
    return f

def vane(parent, name, pivot, rot, length, width):
    """A short flight feather of the stubby wing: a thin vane with a stiff shaft, trailing back (+z)."""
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

# ============================================================== the body: a plump ball of plumage
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -45.75, 8), field=True, region="body")
ellipsoid(hips, (0, -6.0, 2.0), (23.0, 23.0, 21.0), n=8, m=3)              # the round rump
ellipsoid(hips, (0, -14.0, 6.0), (12.0, 10.0, 15.0), n=5, m=3)            # the back sloping down to the tail

body = part("body", "hips", (0, -1.5, -8), (-0.04, 0, 0), field=True, region="body")
ellipsoid(body, (0, -4.5, 0.0), (25.5, 26.5, 25.5), n=10, m=3)            # the ball
ellipsoid(body, (0, -8.0, -15.0), (21.5, 20.0, 15.0), n=8, m=3)           # the deep breast
ellipsoid(body, (0, -21.0, -10.0), (13.0, 8.5, 14.0), n=5, m=3)           # the shoulders, up to the neck
rib = part("ribcage", "body", (0, 10, -4), field=True, region="body")
ellipsoid(rib, (0, 0.0, 0.0), (20.0, 9.5, 19.0), n=6, m=3, clip=(-2, 99))  # the round belly (it breathes)

# ============================================================== neck: short, thick, rising in an S from the front of the ball
neck1 = part("neck1", "body", (0, -18.0, -21.0), (-0.85, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -4.5), (9.0, 9.5, 6.25), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, -0.25, -9.0), (0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.0), (7.75, 8.25, 5.75), n=5, m=3, axis="z")
throat = part("throat", "neck2", (0, 5.25, -3.0), field=True, region="neck")
ellipsoid(throat, (0, -0.25, -0.5), (4.5, 2.0, 4.0), n=3, m=2)
neck3 = part("neck3", "neck2", (0, -0.25, -8.5), (0.22, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.5), (7.0, 7.5, 5.25), n=5, m=3, axis="z")

# ============================================================== the head (the Raphus rex's dodo head, without the fangs)
head = part("head", "neck3", (0, -0.75, -7.0), (0.57, 0, 0), field=True, region="head")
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
# the hood's fringe: a little tuft of feathers at the nape (it rises when the bird is alert or displaying)
for sx in (-1, 1):
    nm = f"crest{'L' if sx > 0 else 'R'}"
    part(nm, "head", (sx * 3.0, -10.5, 0.0), field=True, region="quill")
    for k in range(3):
        feather(nm, f"{nm}Plume{k}", (sx * (0.5 + k * 1.6), 0.75 + 0.5 * k, -k * 1.5 + 0.5),
                (-1.75 + 0.12 * k, 0, sx * (0.35 + 0.15 * k)), 4.0, 7.0 - 0.75 * k, group=None)

jaw = part("jaw", "head", (0, 2.5, -14), (0.0, 0, 0), field=True, region="head")
cube(jaw, -6.0, 0.25, -12.5, 12.0, 4.5, 12.5, "beak", {"top": "mouth"})         # the lower beak (mandible), narrowing
cube(jaw, -5.0, 0.25, -21.0, 10.0, 4.5, 8.75, "beak", {"top": "mouth"})         # forward under the upper beak
cube(jaw, -4.0, 0.25, -27.0, 8.0, 4.5, 6.25, "beak", {"top": "mouth"})
bevel(jaw, -5.25, 3.5, -16.0, 10.5, 4.5, 15.0, "beak")                          # its deep underside
bevel(jaw, -4.0, 3.5, -25.0, 8.0, 4.0, 9.25, "beak")
cube(jaw, -3.25, 0.5, -28.5, 6.5, 5.5, 1.75, "beak", {"top": "mouth"})          # its blunt tip (behind the hook)
bevel(jaw, -8.75, -1.0, -3.0, 17.5, 8.0, 9)                                    # jaw joint / adductors (bare skin)
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -3.25, -0.5, -17.0, 6.5, 1.25, 18.0, "tongue")

# the head at HS of the Raphus rex's (everything from the head down, the pivots of its sub-parts too)
HS = 0.72
def _subtree(root):
    out, todo = [], [root]
    while todo:
        nn = todo.pop(); out.append(nn)
        todo += [p["name"] for p in PARTS if p["parent"] == nn]
    return out
for _n in _subtree("head"):
    _p = BYNAME[_n]
    for c in _p["cubes"]:
        for k in ("x", "y", "z"):
            c[k] = q(c[k] * HS)
        for k in ("w", "h", "d"):
            c[k] = max(STEP, q(c[k] * HS))
    if _n != "head":
        _p["pivot"] = tuple(q(v * HS) for v in _p["pivot"])

# ============================================================== the tail: a short stub in the rump, carried up and back
TAIL_W = [10.0, 8.5, 7.25, 6.0, 5.0, 4.0, 3.25, 2.5, 2.0, 1.5]
TAIL_H = [8.0, 7.0, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25, 1.75, 1.5]
TAIL_L = [3.5, 3.0, 2.5, 2.5, 2.0, 2.0, 1.75, 1.5, 1.5, 1.25]
TAIL_R = [0.55, 0.12, 0.06, 0.04, 0.02, 0.0, 0.0, 0.0, -0.02, -0.04]
prev, pv = "hips", (0, -14.0, 19.0)
for i in range(10):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ============================================================== legs: stout, scaly, yellow; the thigh hidden in the plumage
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thigh", "hips", (sx * 9.5, 1, 0), (-0.40, 0, 0), field=True, region="leg")
    ellipsoid(th, (0, 6.0, -0.5), (6.0, 10.5, 7.5), n=6, m=3)                 # the feathered drumstick
    ellipsoid(th, (0, 15.5, -1.0), (4.0, 3.5, 4.25), n=4, m=2)               # knee
    sh = part(f"{nm}Shin", f"{nm}Thigh", (0, 18, -1), (0.92, 0, 0), field=True, region="leg")
    ellipsoid(sh, (0, 4.5, 0.5), (4.0, 7.5, 4.5), n=6, m=3)                  # the thick drumstick of the tibiotarsus
    ellipsoid(sh, (0, 11.5, 0.25), (2.75, 5.0, 3.0), n=4, m=2)               # its lower end
    mt = part(f"{nm}Meta", f"{nm}Shin", (0, 15.5, 0), (-0.80, 0, 0), field=True, region="leg")
    bevel(mt, -2.5, -1.0, -2.5, 5.0, 13.0, 5.0)                               # the short, stout tarsometatarsus
    ellipsoid(mt, (0, 11.5, 0), (3.0, 2.0, 3.0), n=3, m=2)                   # ankle knob
    hal = part(f"{nm}Hallux", f"{nm}Meta", (-sx * 0.5, 10.5, 2.25), (1.2, 0, 0), region="foot")   # the hind toe
    cube(hal, -0.875, 0, -0.875, 1.75, 3.0, 1.75)
    claw_chain(f"{nm}Hallux", f"{nm}HalluxClaw_", (0, 2.8, 0), (0.35, 0, 0), [1.0, 0.75], [1.25, 0.75], 0.3)
    ft = part(f"{nm}Foot", f"{nm}Meta", (0, 12.25, 0), (0.28, 0, 0), field=True, region="foot")
    bevel(ft, -3.25, 0, -3.5, 6.5, 3.0, 6.0)
    # three heavy forward toes (II, III, IV); III the longest; short, blunt, black claws
    for j, (tx, yaw, tl) in enumerate(((-2.0, 0.30, 6.5), (0.0, 0.0, 8.0), (2.0, -0.30, 6.5))):
        t1 = part(f"{nm}Toe{j}a", f"{nm}Foot", (sx * tx, 0.25, -3.0), (0, sx * yaw, 0), region="foot", field=(j == 1))
        bevel(t1, -1.25, 0.25, -tl * 0.55, 2.5, 2.5, tl * 0.55 + 0.5)
        t2 = part(f"{nm}Toe{j}b", f"{nm}Toe{j}a", (0, 0.75, -tl * 0.5), (0.12, 0, 0), region="foot")
        cube(t2, -1.0, 0.25, -tl * 0.5, 2.0, 1.75, tl * 0.5 + 0.25)
        claw_chain(f"{nm}Toe{j}b", f"{nm}ToeClaw{j}_", (0, 0.75, -tl * 0.5 + 0.25), (-1.45, 0, 0),
                   [1.25, 0.75], [1.25, 0.75], 0.25)

# ============================================================== the stubby wings (folded on the flanks)
for sx, nm in ((1, "left"), (-1, "right")):
    ua = part(f"{nm}UpperArm", "body", (sx * 24.0, -10.0, -7.0), (0.95, 0, sx * 0.05), field=True, region="arm")
    bevel(ua, -2.0, -1.0, -2.75, 4.0, 8.0, 5.5)
    fa = part(f"{nm}Forearm", f"{nm}UpperArm", (0, 6.5, 0), (-0.55, 0, 0), field=True, region="arm")
    bevel(fa, -1.75, -0.5, -2.25, 3.5, 6.0, 4.5)
    hd = part(f"{nm}Hand", f"{nm}Forearm", (0, 5.0, 0), (0.30, 0, 0), field=True, region="arm")
    cube(hd, -1.25, 0, -1.25, 2.5, 2.5, 2.5)
    for j in range(4):                       # (the wing's fingers are fused: empty parts that keep the rig)
        part(f"{nm}Finger{j}a", f"{nm}Hand", (0, 2.0, 0), region="arm", field=True)
    # the little wing: a fan of short, pale, curling primaries off the back of the forearm and the hand
    for k in range(5):
        vane(f"{nm}Forearm", f"{nm}Primary{k}", (sx * 0.5, 0.5 + 1.1 * k, 1.75), (0.30 + 0.08 * k, 0, sx * 0.06), 9.5 - 0.4 * k, 4.0)
    for k in range(3):
        vane(f"{nm}Hand", f"{nm}Primary{5 + k}", (sx * 0.3, 0.5 + 0.75 * k, 1.0), (0.45 + 0.12 * k, 0, sx * 0.05), 8.0 - 0.75 * k, 3.5)

# ============================================================== the plumage (every skin): soft plumes breaking the outline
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

def side_coat(parent, zs, ys, width, length, tilt, splay, inset=1.0):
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

# a ruff round the back and sides of the neck
for nk, ln in (("neck3", 0.75), ("neck2", 0.85), ("neck1", 1.0)):
    coat(nk, frange(-8.0, 0.0, 2.75), [(0, 1.0), (-4.0, 0.9), (4.0, 0.9)], 3.5, 7.0 * ln, -1.2, 0.8)
    side_coat(nk, frange(-7.0, 0.0, 3.5), [-1.0], 3.25, 6.0 * ln, -2.6, 0.35)
# the back and the flanks: plumes lying back over the ball (the breast and belly are smooth)
coat("body", frange(-20.0, 8.0, 4.0), [(0, 1.0), (-7.0, 0.95), (7.0, 0.95), (-13.0, 0.85), (13.0, 0.85)], 4.5, 8.5, -1.3, 0.9)
side_coat("body", frange(-14.0, 10.0, 4.0), [-18.0], 4.0, 7.5, -2.7, 0.3)
side_coat("body", frange(4.0, 12.0, 4.0), [4.0, 11.0], 4.0, 7.5, -2.7, 0.3)                 # (behind the wing)
coat("hips", frange(-6.0, 14.0, 4.0), [(0, 1.0), (-7.0, 0.95), (7.0, 0.95), (-13.0, 0.85), (13.0, 0.85)], 4.5, 8.5, -1.35, 0.9)
side_coat("hips", frange(-4.0, 12.0, 4.0), [-10.0, -2.0, 6.0], 4.0, 7.5, -2.7, 0.3)
# the dodo's tuft of curly plumes at the root of the tail: a fan curling up and forward over the rump
for row, (zz, tilt, ln) in enumerate(((0.5, -0.45, 11.0), (2.0, -0.7, 10.0), (3.25, -0.95, 8.5))):
    for k in range(5):
        a = (k - 2) / 2.0
        plume("tail1", (a * (3.5 - 0.5 * row), -TAIL_H[0] / 2 + 0.5, zz + abs(a) * 0.5), (tilt + 0.15 * abs(a), 0, a * 0.5), 3.75, ln - 2.0 * abs(a))
for k in range(4):
    a = (k - 1.5) / 1.5
    plume("tail2", (a * 2.5, -TAIL_H[1] / 2 + 0.5, 1.5), (-0.2 + 0.1 * abs(a), 0, a * 0.45), 3.25, 8.5 - 1.5 * abs(a))
# feathered "trousers" over the knees, and the wing coverts
for sx, nm in ((1, "left"), (-1, "right")):
    for k, (yy, zz) in enumerate(((2.0, -6.0), (7.0, -6.5), (2.0, 4.0), (7.0, 4.5), (4.5, -1.0), (10.0, -1.5))):
        plume(f"{nm}Thigh", (sx * 5.0, yy, zz), (-2.8 + 0.04 * k, 0, sx * 0.25), 4.5, 8.5 - 0.2 * k)
    for k in range(2):
        plume(f"{nm}UpperArm", (sx * 1.5, 0.5 + 3.0 * k, 1.5), (-2.65, 0, sx * 0.25), 3.75, 5.5 - 0.5 * k)

EYES = [(sx * 10.15 * HS, -6.875 * HS, -14.375 * HS) for sx in (-1, 1)]
print("feathers", fi)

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
