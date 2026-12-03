"""Ankylosaurus magniventris - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The armoured "living tank" of the latest Cretaceous (Hell Creek, Lance, Scollard), as in the skeletons and the films:
 - a short, broad, triangular head, wider than it is long, with a squared-off beak, small leaf-shaped cheek teeth, the
   eyes set far back, and four pyramid HORNS at its corners (the squamosal horns at the back corners pointing back
   and out, the quadratojugal horns under the eyes pointing down and back)
 - a short, thick neck armoured with two bony HALF-RINGS (cervical half-rings) of keeled plates over the top
 - a body as wide as it is long, low and flat-topped, carried on short, massive, straight legs (the hind legs a
   little longer), the belly low to the ground - and UNARMOURED (its weak spot)
 - the back a pavement of OSTEODERMS: transverse rows of keeled oval plates, small pebbly ossicles between them, a
   fringe of triangular spikes along each flank (bigger on the films' animal)
 - a stiff tail held straight out (the end half a "handle" of interlocking vertebrae), edged with small triangular
   osteoderms, ending in the TAIL CLUB: two huge rounded bony knobs side by side and a small one at the tip (the club
   and the horns are in the "horn" group: tiny on hatchlings - juvenile ankylosaurids had barely any club)"""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: very broad, low and flat-topped
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -27.0, 16), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.0), (17.0, 11.0, 13.5), n=8, m=3)                    # the broad pelvis (ilia flare out)
ellipsoid(hips, (0, -9.0, 0.5), (13.0, 3.0, 11.0), n=4, m=2, clip=(-99, -8))     # the flat top over the hips

body = part("body", "hips", (0, -1.0, -10), (0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.75, -14), (20.0, 11.75, 18.0), n=8, m=3)                    # the barrel: wider than it is deep
ellipsoid(body, (0, 2.5, -30), (16.5, 10.0, 9.0), n=8, m=3)                     # chest / shoulders
ellipsoid(body, (0, -8.5, -15), (15.0, 2.5, 17.0), n=4, m=2, clip=(-99, -8))     # the flat armoured top
rib = part("ribcage", "body", (0, 9.5, -15), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (17.5, 4.25, 16.0), n=5, m=3, clip=(-1.5, 99))       # the soft belly (it breathes)

# ============================================================== neck: short and thick, under the half-rings
neck1 = part("neck1", "body", (0, 1.0, -38), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.0), (9.5, 7.5, 5.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -5.5), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.75), (8.25, 6.75, 4.5), n=5, m=3, axis="z")

# ============================================================== head: short, broad and triangular, horned at the corners
head = part("head", "neck2", (0, 0.5, -4.5), (0.14, 0, 0), field=True, region="head")
bevel(head, -8.0, -5.5, -6.5, 16.0, 10.0, 7.0)                                   # the broad back of the skull
bevel(head, -6.75, -5.0, -11.5, 13.5, 9.0, 6.0, faces_full={"bottom": "mouth"})  # cheeks
bevel(head, -5.25, -4.25, -15.5, 10.5, 7.5, 5.0, faces_full={"bottom": "mouth"})  # the snout, narrowing
cube(head, -4.0, -3.0, -17.75, 8.0, 5.5, 2.5, "beak")                            # the squared-off keratin beak
cube(head, -3.25, 1.0, -18.25, 6.5, 1.5, 1.0, "beak")                            # its cutting edge
cube(head, -7.0, -6.0, -11.0, 14.0, 0.75, 9.0, "scute")                          # the armoured skull roof (caputegulae)
cube(head, -3.5, -5.5, -15.0, 7.0, 1.0, 4.0, "scute")                            # over the nose
EYE_X = 7.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-7.5, 1.25), -4.5, -10.0, 1.25, 1.5, 4.0, "scute")             # the bony brow over the eye
    cube(head, xo(-EYE_X, 0.5), -3.0, -9.25, 0.5, 2.0, 2.5, "eye")              # the eye, set far back
    cube(head, xo(-6.0, 0.75), 1.5, -15.0, 0.75, 1.25, 9.0)                    # the cheek fold over the teeth
    n = part(f"nostril{LR}", "head", (sx * 2.5, -2.0, -17.0), field=True, region="head")
    cube(n, -0.375, -0.75, -1.0, 0.75, 1.5, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -5.25, -8.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.5, 3.5, "lid")
    # the squamosal horn: a pyramid at the back corner of the skull, pointing back and out
    h1 = part(f"hornSq{LR}", "head", (sx * 7.0, -4.25, -1.5), (-0.6, 0.0, sx * 1.0), region="spike", group="horn")
    taper(h1, [4.5, 3.5, 2.25, 1.0], [2.0, 2.0, 1.5, 1.25], "horn", sign=-1)
    # the quadratojugal horn: under and behind the eye, pointing down and back
    h2 = part(f"hornQj{LR}", "head", (sx * 7.25, 1.5, -4.5), (0.75, 0, sx * 1.3), region="spike", group="horn")
    taper(h2, [3.75, 2.75, 1.75, 0.75], [1.75, 1.5, 1.25, 1.0], "horn", sign=-1)

jaw = part("jaw", "head", (0, 2.75, -4.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -5.25, 0.0, -11.0, 10.5, 1.75, 11.0, "skin", {"top": "mouth"})
bevel(jaw, -5.0, 1.0, -10.5, 10.0, 2.75, 10.0)                                     # the lower jaw
cube(jaw, -3.25, 0.0, -13.25, 6.5, 2.25, 2.75, "beak", {"top": "mouth"})         # the predentary beak
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.25, -0.5, -9.0, 4.5, 1.0, 9.0, "tongue")
for sx in (-1, 1):                                                              # small leaf-shaped cheek teeth
    for k in range(4):
        t = part(f"tooth{'L' if sx > 0 else 'R'}{k}", "head", (sx * 3.75, 2.25, -14.0 + k * 2.0), region="tooth")
        cube(t, -0.25, -0.25, -0.5, 0.5, 1.0, 1.0, "tooth")

# ============================================================== the cervical half-rings: two bony bands over the neck
oi = 0


def half_ring(parent, z, rx, ry, n, base, height, keel=1.0):
    """A band of keeled plates in an arch over the neck: n plates from one side to the other."""
    global oi
    for k in range(n):
        a = math.pi * (0.12 + 0.76 * k / (n - 1))                               # round the top of the neck
        x, y = -math.cos(a) * rx, -math.sin(a) * ry
        tilt = math.cos(a) * 1.1
        scute(parent, f"ring{oi}", (q(x), q(y), z), (0, 0, -tilt), q(base), q(height * (keel if 0 < k < n - 1 else 1.4)),
              group="neck")
        oi += 1


half_ring("neck1", -3.0, 9.0, 7.0, 6, 3.25, 1.75)
half_ring("neck2", -2.75, 7.75, 6.25, 6, 3.0, 1.5)

# ============================================================== legs: short, massive, straight
Q.hind_legs(hip=(13.0, 1.0, 0.0),
            thigh=dict(len=12.75, rot=-0.10, r=(6.5, 8.0, 7.25)),
            shin=dict(len=8.0, rot=0.24, r=(4.75, 5.5, 5.25)),
            meta=dict(len=3.0, rot=-0.26, r=(4.0, 2.25, 4.25)),
            foot=dict(rot=0.12, w=9.0, h=2.5, d=8.5), toes=3, toe_len=2.75)
Q.fore_legs(shoulder=(14.5, 6.25, -31.0),
            upper=dict(len=10.0, rot=0.20, r=(5.25, 6.5, 5.75)),
            fore=dict(len=7.75, rot=-0.34, r=(4.0, 5.0, 4.25)),
            hand=dict(rot=-0.03, w=8.0, h=2.5, d=7.0), toes=5, toe_len=2.0, splay=0.16)

# ============================================================== tail: stiff, held straight out, ending in the club
TAIL_W = [18, 14.5, 11.5, 9.0, 7.25, 6.0, 5.0, 4.5]
TAIL_H = [12, 10.0, 8.25, 6.75, 5.5, 4.75, 4.25, 4.0]
TAIL_L = [9, 8.5, 8.0, 7.5, 7.5, 7.0, 7.0, 6.5]
TAIL_R = [-0.10, -0.03, 0.0, 0.02, 0.02, 0.01, 0.0, 0.0]
Q.tail_chain((0, -3.5, 13.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# the CLUB: two great rounded knobs either side of the tail tip and a small one behind
club = part("club", "tail8", (0, 0.25, 3.5), region="spike", group="horn")
for sx in (-1, 1):
    ellipsoid(club, (sx * 4.75, 0.0, 2.25), (5.0, 3.5, 5.5), n=6, m=3, mat="club", axis="z")   # the great side knobs
ellipsoid(club, (0, 0.0, 7.25), (3.0, 2.5, 2.25), n=4, m=2, mat="club", axis="z")       # the small terminal knob
cube(club, -2.0, -2.75, -1.5, 4.0, 5.5, 8.0, "club")                                    # the knobs fused round the tail

# ============================================================== the OSTEODERMS


def keeled_row(parent, z, xs, base, height, lift=0.5, group="back", tilt=0.0):
    """A transverse row of keeled plates across the back, following its curve."""
    global oi
    p = BYNAME[parent]
    for xx, sc in xs:
        x = xx + rng.uniform(-0.15, 0.15)
        zz = z + rng.uniform(-0.25, 0.25)
        y = Q.surface_top(p, zz, x) + lift
        lean = max(-1.2, min(1.2, xx / 12.0))
        scute(parent, f"osteoderm{oi}", (q(x), q(y), q(zz)), (tilt + rng.uniform(-0.06, 0.06), 0, -lean),
              q(base * sc), q(height * sc * rng.uniform(0.9, 1.1)), group)
        oi += 1


def flank_spikes(parent, zs, y, length, base, sink=1.0, droop=0.25):
    """A fringe of flat triangular spikes along the flank, pointing out sideways (the films' spiked silhouette)."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        xs = Q.surface_x(p, y, zz)
        if xs <= 0.0:
            continue
        sc = rng.uniform(0.85, 1.1)
        for sx in (-1, 1):
            s = part(f"flankSpike{oi}", parent, (sx * (xs - sink), y, zz), (rng.uniform(-0.1, 0.1), 0, sx * (math.pi / 2 - droop)),
                     region="spike", group="back")
            taper(s, [q(base * sc), q(base * sc * 0.72), q(base * sc * 0.45), q(max(0.5, base * sc * 0.2))],
                  [q(length * sc * 0.3)] * 3 + [q(length * sc * 0.2)], "spike", sign=-1, depth_scale=0.42)
            oi += 1


ROW = [(-12.5, 0.85), (-8.25, 1.0), (-3.0, 1.1), (3.0, 1.1), (8.25, 1.0), (12.5, 0.85)]
for z in frange(-35.0, -2.0, 5.5):
    keeled_row("body", z, ROW, 3.75, 2.0)
for z in frange(-7.0, 10.0, 5.5):
    keeled_row("hips", z, [(-10.5, 0.85), (-6.0, 1.0), (-2.0, 1.05), (2.0, 1.05), (6.0, 1.0), (10.5, 0.85)], 3.5, 1.75)
# small pebbly ossicles between the rows
for z in frange(-32.0, -4.0, 5.5):
    keeled_row("body", z, [(-10.5, 0.5), (-5.5, 0.55), (0.0, 0.5), (5.5, 0.55), (10.5, 0.5)], 2.0, 0.75, lift=0.25)
flank_spikes("body", frange(-34.0, -4.0, 5.0), 1.0, 8.5, 4.75)
flank_spikes("hips", frange(-5.0, 9.0, 5.0), -0.5, 7.5, 4.25)
# the tail: paired keeled plates down the top and triangular spikes along the edges, smaller toward the club
for n in range(1, 6):
    l = TAIL_L[n - 1]
    s = max(0.5, 1.0 - (n - 1) * 0.12)
    w = TAIL_W[n - 1]
    keeled_row(f"tail{n}", l * 0.5, [(-w * 0.22, 1.0), (w * 0.22, 1.0)], 2.75 * s, 1.5 * s, lift=0.5, group="tail")
    flank_spikes(f"tail{n}", [l * 0.45], 0.0, 6.0 * s, 4.0 * s, sink=0.75, droop=0.1)

EYES = [(sx * EYE_X, -3.0 + 1.0, -9.25 + 1.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.6)      # short legs: quicker, shorter steps
print("ankylosaurus: osteoderms", oi, "rig", RIG)
