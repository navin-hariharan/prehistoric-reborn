"""Stegosaurus stenops - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The plated dinosaur of the Late Jurassic Morrison Formation, as in the skeletons and the films:
 - a tiny, long and narrow head held low to the ground (the "walnut-sized" brain), a toothless keratin beak in front
   of small leaf-shaped cheek teeth, the eyes high on the sides
 - a short neck curving down from the shoulders, its throat armoured with a pavement of small bony ossicles
 - a deep, narrow body arched highest over the hips: LONG pillar-like hind legs with three hoofed toes, SHORT fore
   legs (half the length) with five stubby hoofed fingers - the back slopes steeply down to the shoulders
 - the PLATES: two staggered rows of 17 broad, thin, diamond-shaped bony plates from the neck to half way down the
   tail, small on the neck, biggest over the hips and the base of the tail (shrunk on hatchlings: the "horn" group).
   Their skin is laced with blood vessels: the renderer flushes them red when it is alarmed (<variant>_flush.png)
 - a long, muscular tail held clear of the ground, ending in the THAGOMIZER: two pairs of long bony spikes pointing
   out sideways and back (also "horn" group)
 - small rounded osteoderms scattered over the hips and the flanks"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep and narrow, arched highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -44.0, 14), field=True, region="body")
ellipsoid(hips, (0, -3.0, 1.0), (13.0, 13.5, 14.5), n=8, m=3)                  # pelvis & the big thigh muscles
ellipsoid(hips, (0, -14.5, 1.0), (5.5, 3.0, 11.0), n=4, m=2, clip=(-99, -13))  # the high sacral arch

body = part("body", "hips", (0, -1.5, -10), (0.24, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -12), (13.5, 15.0, 15.0), n=8, m=3)                  # the deep barrel
ellipsoid(body, (0, 3.5, -28), (11.5, 12.0, 10.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -12.5, -14), (5.0, 3.0, 15.0), n=4, m=2, clip=(-99, -11))  # dorsal ridge
rib = part("ribcage", "body", (0, 11, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (11.5, 6.0, 14.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: short, curving down from the shoulders
neck1 = part("neck1", "body", (0, 2.5, -35), (0.16, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.5), (7.5, 8.5, 6.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -6.5), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.25), (6.25, 7.0, 5.5), n=5, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0.25, -6.0), (0.08, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.0), (5.25, 5.75, 5.0), n=5, m=3, axis="z")

# ============================================================== head: tiny, long and narrow, held low
head = part("head", "neck3", (0, 0.5, -5.5), (0.10, 0, 0), field=True, region="head")
bevel(head, -4.25, -5.0, -7.0, 8.5, 8.5, 8.0)                                   # braincase (the small brain)
bevel(head, -3.75, -4.25, -13.0, 7.5, 7.25, 6.5, faces_full={"bottom": "mouth"})   # cheeks
bevel(head, -3.0, -3.5, -18.5, 6.0, 6.0, 6.0, faces_full={"bottom": "mouth"})   # the narrow snout
cube(head, -2.25, -2.75, -21.5, 4.5, 4.75, 3.25, "beak")                        # the keratin upper beak
cube(head, -1.75, -0.5, -22.25, 3.5, 2.5, 1.25, "beak")                         # its point
cube(head, -1.5, -5.5, -15.0, 3.0, 1.0, 9.0)                                    # nasal ridge
cube(head, -3.5, -5.75, -6.5, 7.0, 1.0, 5.0)                                    # skull roof
EYE_X = 4.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.5, 1.25), -4.75, -10.5, 1.25, 1.5, 4.0)                    # brow ridge over the eye
    cube(head, xo(-EYE_X, 0.5), -3.5, -9.75, 0.5, 2.0, 2.5, "eye")              # the eye, high on the side
    cube(head, xo(-4.25, 0.75), 2.0, -16.5, 0.75, 1.25, 11.0)                   # the cheek fold over the teeth
    n = part(f"nostril{LR}", "head", (sx * 2.6, -1.75, -19.75), field=True, region="head")
    cube(n, -0.375, -0.75, -1.0, 0.75, 1.5, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -5.75, -8.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.5, 3.5, "lid")

jaw = part("jaw", "head", (0, 2.75, -5.0), (0.05, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.0, -13.0, 6.5, 2.0, 13.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 1.25, -12.5, 6.0, 3.0, 12.0)                                   # the lower jaw
cube(jaw, -1.75, 0.0, -16.0, 3.5, 2.5, 3.25, "beak", {"top": "mouth"})          # the predentary beak
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.5, -10.0, 3.5, 1.0, 10.0, "tongue")
for sx in (-1, 1):                                                              # the leaf-shaped cheek teeth
    for k in range(5):
        t = part(f"tooth{'L' if sx > 0 else 'R'}{k}", "head", (sx * 2.5, 2.5, -16.0 + k * 2.0), region="tooth")
        cube(t, -0.25, -0.25, -0.5, 0.5, 1.0, 1.0, "tooth")

# throat ossicles: a pavement of small bony studs under the neck (the gular armour of the real skeletons)
oi = 0
for nm, zs, y0, half in (("neck1", (-1.5, -4.0), 6.5, 4.0), ("neck2", (-1.5, -4.0), 5.25, 3.25), ("neck3", (-1.5,), 4.0, 2.5)):
    for zz in zs:
        for xx in (-half * 0.55, 0.0, half * 0.55):
            cube(BYNAME[nm], xx - 0.75, y0, zz - 0.75, 1.5, 1.0, 1.5, "scute")
            oi += 1

# ============================================================== legs: long pillars behind, short ones in front
Q.hind_legs(hip=(10.5, 1.0, 0.0),
            thigh=dict(len=19.5, rot=-0.10, r=(6.5, 11.0, 8.5)),
            shin=dict(len=14.5, rot=0.26, r=(4.75, 8.5, 5.5)),
            meta=dict(len=6.0, rot=-0.28, r=(4.0, 4.0, 4.25)),
            foot=dict(rot=0.12, w=9.0, h=3.5, d=9.0), toes=3, toe_len=3.25)
Q.fore_legs(shoulder=(10.0, 10.0, -30.0),
            upper=dict(len=15.25, rot=0.29, r=(4.75, 7.5, 5.75)),
            fore=dict(len=12.75, rot=-0.49, r=(3.75, 6.75, 4.25)),
            hand=dict(rot=-0.08, w=7.5, h=3.0, d=7.0), toes=5, toe_len=2.25, splay=0.06)

# ============================================================== tail: long and muscular, held clear of the ground
TAIL_W = [16, 13.5, 11.5, 9.5, 7.75, 6.25, 5.0, 4.0]
TAIL_H = [17, 14.0, 11.5, 9.5, 7.75, 6.25, 5.0, 4.0]
TAIL_L = [10, 9.5, 9.5, 9, 9, 8.5, 8, 9.0]
TAIL_R = [-0.16, -0.04, 0.0, 0.03, 0.04, 0.05, 0.05, 0.04]
Q.tail_chain((0, -6.0, 13.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the PLATES: two staggered rows, 17 in all
PLATE_PROFILE = [0.62, 0.84, 0.97, 1.0, 0.95, 0.84, 0.68, 0.5, 0.3]           # width (along the body) up the plate


def plate(parent, name, z, side, height, width, lean=0.18, tilt=0.12, sink=1.25):
    """A broad, thin, rounded-diamond plate standing up from the spine: pivot at its root (sunk into the back),
    its blade in the y-z plane, leaning a little back, the rows splaying a little outward."""
    p = BYNAME[parent]
    x = side * 1.25
    y = Q.surface_top(p, z, x) + sink
    pl = part(name, parent, (x, y, z), (-lean, 0, side * tilt), region="spike", group="horn")
    n = len(PLATE_PROFILE)
    hk = height / n
    for k, f in enumerate(PLATE_PROFILE):
        w = max(1.0, q(width * f))
        th = 1.75 if k < 3 else 1.25 if k < 6 else 1.0                         # thick at the root, thin at the rim
        zc = 0.8 * (k / n) * width * 0.25                                       # the blade sweeps a little back
        cube(pl, -th / 2, -(k + 1) * hk, zc - w / 2, th, hk + 0.25, w, "plate")
    cube(pl, -0.5, -height * 0.85, -0.5, 1.0, height * 0.8, 1.0, "plate")      # a midrib (the plate's thick core)
    return pl


# (parent, z on the parent, side, height, width) - the left (+1) and right (-1) rows alternate
PLATES = [("neck2", -3.0, 1, 5.5, 5.0), ("neck1", -5.0, -1, 7.0, 6.0), ("neck1", -1.0, 1, 8.5, 7.0),
          ("body", -31.0, -1, 10.5, 8.5), ("body", -25.0, 1, 12.5, 10.0), ("body", -19.0, -1, 14.5, 11.5),
          ("body", -13.0, 1, 16.5, 13.0), ("body", -6.5, -1, 18.0, 14.0), ("hips", -6.5, 1, 19.5, 15.0),
          ("hips", 0.5, -1, 20.0, 15.5), ("hips", 7.5, 1, 19.0, 15.0), ("tail1", 4.0, -1, 17.0, 13.5),
          ("tail2", 1.0, 1, 14.5, 12.0), ("tail2", 6.5, -1, 12.0, 10.0), ("tail3", 3.0, 1, 9.5, 8.0),
          ("tail4", 1.0, -1, 7.0, 6.0), ("tail4", 6.0, 1, 5.0, 4.5)]
for i, (pa, z, s, h, w) in enumerate(PLATES):
    plate(pa, f"plate{i}", z, s, h, w)

# ============================================================== the THAGOMIZER: two pairs of spikes at the tail tip
SPIKES = [("tail7", 3.0, 13.0, 2.75, -0.55, 0.95), ("tail8", 2.5, 12.0, 2.5, -0.75, 0.9)]
for j, (pa, z, ln, base, back, out) in enumerate(SPIKES):
    t = BYNAME[pa]
    yy = Q.surface_top(t, z, 0.0) + 1.0
    for sx in (-1, 1):
        LR = "L" if sx > 0 else "R"
        sp = part(f"thagomizer{j}{LR}", pa, (sx * 1.0, yy, z), (back, 0, sx * out), region="spike", group="horn")
        n = 5
        widths = [base, base * 0.82, base * 0.64, base * 0.46, base * 0.26]
        taper(sp, [q(w) for w in widths], [q(ln / n + 0.1)] * n, "horn", sign=-1)

# ============================================================== skin: small rounded osteoderms over hips and flanks
def flank_row(parent, zs, y, base, height, sink=0.75, lean=1.35):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        sc = rng.uniform(0.85, 1.15)
        xs = Q.surface_x(p, y, z)
        if xs <= 0.0:
            continue
        for sx in (-1, 1):
            scute(parent, f"ossicle{oi}", (sx * (xs - sink), y, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base * sc), q(height * sc))
            oi += 1


flank_row("hips", frange(-7, 9, 4.0), -5.0, 2.25, 1.25)
flank_row("body", frange(-26, -6, 5.0), -1.0, 2.0, 1.0)

EYES = [(sx * EYE_X, -3.5 + 1.0, -9.75 + 1.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("stegosaurus: plates", len(PLATES), "ossicles", oi, "rig", RIG)
