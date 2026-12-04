"""Megatherium americanum - the giant ground sloth - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by
QuadrupedModel.java.tpl, with the sloth's own poses layered on top by client/model/MegatheriumPoser.java: rearing up on
the hind legs and the tail, the claw swipes, the claws unfolded).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 0.9: ~17.8 units a metre).

A MAMMAL, a xenarthran - the elephant-sized ground sloth of the Pleistocene Pampas (Walking with Beasts' "Sabre Tooth";
Sid's giant relatives in Ice Age; ARK's Megatherium): about 6 m from nose to tail, ~4 tonnes, built low and heavy:
 - an enormous, very WIDE PELVIS and massive haunches, the back sloping down from the hips to the shoulders
 - a deep barrel of a chest; a short, thick neck; a long, narrow HEAD with a tubular snout and a PREHENSILE UPPER LIP
   that overhangs the lower (it pulled leaves into its mouth like a black rhino), small eyes and small ears; the
   cheekbone (jugal) with its long DESCENDING PROCESS under the eye, and a very DEEP LOWER JAW (its convex underside)
 - long fore limbs ending in three huge CLAWS (digits II-IV, the middle one longest): it could not put them flat, so it
   walked on its KNUCKLES and the OUTER side of the hand, the claws folded inward, held clear of the ground
 - short, massive hind legs with long, inward-turned feet - the weight on the OUTER EDGE of the sole and the big heel,
   one great claw (digit III) curled in under the foot
 - a very THICK, muscular TAIL, carried low: with the hind legs it made a TRIPOD when it reared up to browse
 - a SHAGGY coat of long hair (a fringe hanging from the belly, the backs of the fore arms and the haunches), over a
   hide studded with small bony ossicles (the painter's knobbly pebbling under the fur)
Calves get the shared rig's big-headed proportions; the claws are in the "horn" group (small on a calf)."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q, rng

PARTS, BYNAME = Q.PARTS, Q.BYNAME


def shag(p, xs, y, z0, z1, step=2.75, length=(2.0, 4.25), w=2.0, d=2.75, side=0):
    """A fringe of long hair hanging down (+y) from y, between z0 and z1: tufts of ragged lengths at x in xs."""
    z = z0
    k = 0
    while z <= z1 - d + 1e-6:
        for x in xs:
            ln = length[0] + (length[1] - length[0]) * rng.random()
            dx = 0.25 * ((k % 3) - 1) * side
            cube(p, x + dx - w / 2, y - 0.75, z, w, ln + 0.75, d)
        z += step
        k += 1


# ============================================================== trunk: a huge pelvis, the back sloping to the shoulders
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -27.0, 14.0), field=True, region="body")
ellipsoid(hips, (0, -1.5, 2.0), (13.0, 12.0, 12.0), n=8, m=3)                  # the enormous pelvis & haunches
ellipsoid(hips, (0, -10.5, 1.5), (9.0, 3.0, 8.5), n=4, m=2, clip=(-99, -9.5))       # the broad rump
for sx in (-1, 1):                                                                # the hip bones (ilia) flaring out
    ellipsoid(hips, (sx * 9.0, -4.5, 0.0), (4.25, 4.5, 6.5), n=4, m=2)
shag(hips, (-10.5, 10.5), 6.5, -4.0, 9.0, length=(2.5, 4.75), w=2.25, side=1)    # the long hair of the haunches

body = part("body", "hips", (0, -1.5, -7.0), (0.18, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.5, -13.0), (13.5, 13.25, 14.5), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 2.5, -27.5), (11.25, 10.75, 9.5), n=8, m=3)                    # the deep chest, the shoulders
ellipsoid(body, (0, -6.5, -27.0), (7.5, 3.25, 7.0), n=4, m=2, clip=(-99, -5.5))   # the withers
ellipsoid(body, (0, 10.0, -29.0), (6.75, 3.25, 6.0), n=4, m=2, clip=(9.0, 99))     # the brisket
for sx in (-1, 1):                                                                # the shaggy flanks: a ragged skirt of hair
    shag(body, (sx * 11.5,), 10.0, -24.0, -3.0, length=(2.5, 5.0), w=2.5, side=sx)
rib = part("ribcage", "body", (0, 10.0, -13.0), field=True, region="body")
ellipsoid(rib, (0, 1.75, 0), (10.75, 5.25, 12.0), n=5, m=3, clip=(-2, 99))            # the belly (it breathes: scaled)
shag(rib, (-6.0, -2.0, 2.0, 6.0), 6.0, -10.0, 8.0, step=3.0, length=(1.5, 3.25), w=2.25, d=3.0)   # the belly fringe

# ============================================================== neck: short and thick, a ruff of long hair under it
neck1 = part("neck1", "body", (0, 0.5, -36.0), (-0.3, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 1.0, -3.5), (8.25, 8.75, 6.0), n=5, m=3, axis="z")
shag(neck1, (-3.0, 0.0, 3.0), 8.5, -7.0, 0.0, step=3.0, length=(1.5, 3.0), w=2.5)  # the throat ruff
neck2 = part("neck2", "neck1", (0, 0.5, -6.5), (-0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.75, -3.0), (6.75, 7.25, 5.0), n=5, m=3, axis="z")

# ============================================================== head: long and narrow, the prehensile lip, the deep jaw
head = part("head", "neck2", (0, 0.5, -5.5), (0.46, 0, 0), field=True, region="head")
bevel(head, -4.5, -6.5, -8.5, 9.0, 9.5, 9.0)                                    # the braincase & jaw muscles
bevel(head, -3.75, -6.0, -14.5, 7.5, 8.75, 7.0)                                   # the face
bevel(head, -2.875, -5.25, -20.0, 5.75, 7.25, 6.25, faces_full={"bottom": "mouth"})  # the tubular snout
cube(head, -2.5, 0.75, -21.5, 5.0, 2.0, 3.25, "skin", {"bottom": "mouth"})        # the PREHENSILE upper lip, overhanging
cube(head, -1.5, -3.75, -20.25, 3.0, 2.25, 0.5, "nostril")                       # the bare nose pad
cube(head, -3.25, -7.0, -10.0, 6.5, 1.0, 6.5)                                    # the flat brow (the frontals)
EYE_X = 4.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.25, -11.75, 0.5, 2.0, 2.25, "eye")      # the small eye, set on the side
    cube(head, xo(-4.5, 0.75), -5.25, -12.25, 0.75, 1.0, 3.0)                    # the brow over it
    cube(head, xo(-5.0, 1.25), -2.5, -11.0, 1.25, 2.5, 4.0)                       # the cheekbone (the jugal arch) ...
    cube(head, xo(-4.75, 1.0), 0.0, -10.25, 1.0, 4.0, 2.5)                        # ... and its long descending process
    n = part(f"nostril{LR}", "head", (sx * 1.0, -2.75, -20.5), field=True, region="head")
    cube(n, -0.375, -0.5, -0.5, 0.75, 1.0, 1.0, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -6.0, -10.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.375, 1.0, 2.25, 2.75, "lid")
    # small, rounded ears, half hidden in the fur, set well back
    ear = part(f"ear{LR}", "head", (sx * 4.0, -6.0, -2.5), (-0.1, 0, sx * 0.4), region="head")
    cube(ear, -1.25, -2.0, -0.625, 2.5, 2.25, 1.25)

# the lower jaw: deep, with the great rounded bulge underneath that held the tall cheek teeth
jaw = part("jaw", "head", (0, 2.5, -4.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -2.75, 0.25, -14.5, 5.5, 2.5, 14.0, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 1.0, -12.0, 6.5, 5.25, 9.75)                                   # the deep mandible (its convex underside)
bevel(jaw, -4.0, -2.0, -3.0, 8.0, 6.0, 5.0)                                      # the hinge & the masseters
cube(jaw, -2.25, 0.25, -15.5, 4.5, 2.5, 1.25, "skin", {"top": "mouth"})            # the spout-like chin
shag(jaw, (0.0,), 5.75, -9.0, -3.0, step=3.0, length=(1.0, 1.75), w=3.0)     # a beard of shaggy hair
tongue = part("tongue", "jaw", (0, 0.0, -2.5), field=True, region="head")
cube(tongue, -1.75, -0.25, -11.0, 3.5, 1.0, 10.5, "tongue")

# ============================================================== legs
Q.hind_legs(hip=(9.5, 1.5, 3.0),
            thigh=dict(len=15.0, rot=-0.12, r=(6.75, 10.0, 8.25)),
            shin=dict(len=10.0, rot=0.24, r=(5.0, 6.5, 5.5)),
            meta=dict(len=4.5, rot=-0.12, r=(4.25, 3.25, 4.5)),
            foot=dict(rot=0.0, w=8.5, h=3.5, d=12.0), toes=3, toe_len=2.5, hoof=False)
Q.fore_legs(shoulder=(10.5, 5.0, -28.0),
            upper=dict(len=13.5, rot=0.22, r=(5.75, 8.75, 6.75)),
            fore=dict(len=12.5, rot=-0.32, r=(5.0, 7.0, 5.5)),
            hand=dict(rot=0.10, w=7.5, h=4.0, d=8.0), toes=3, toe_len=3.0, hoof=False, splay=0.06)

for sx, nm in ((1, "left"), (-1, "right")):
    # the long hair hanging from the backs of the fore arms and the thighs
    shag(BYNAME[f"{nm}UpperArm"], (0.0,), 4.0, 3.5, 9.0, step=2.5, length=(2.0, 3.5), w=4.0, d=2.5)
    shag(BYNAME[f"{nm}Thigh"], (0.0,), 4.0, 4.5, 10.0, step=2.5, length=(1.5, 3.0), w=5.0, d=2.5)
    # ---- the hind foot: long, the sole turned inward - the weight on the outer edge and the big heel
    ft = BYNAME[f"{nm}Foot"]
    ft["cubes"] = []
    xo = (lambda a, w: -a - w if sx < 0 else a)                                   # x mirrored for the right foot
    bevel(ft, xo(-4.25, 8.5), 0.0, -7.0, 8.5, 2.75, 11.5)                        # the sole's upper part
    cube(ft, xo(0.0, 4.25), 2.0, -6.75, 4.25, 1.5, 11.0)                          # the OUTER edge, down on the ground
    cube(ft, xo(-4.0, 4.0), 2.0, -5.5, 4.0, 0.75, 8.5)                            # the inner edge, held off it
    bevel(ft, xo(-3.0, 6.5), -1.5, 2.0, 6.5, 5.0, 4.5)                            # the big heel (the calcaneum)
    for j in range(3):
        t = BYNAME[f"{nm}Toe{j}"]
        t["cubes"] = []
        # (toe 0 = the inner toe on the left foot, the outer on the right: by x)
        outer = (j == 2) if sx > 0 else (j == 0)
        inner = (j == 0) if sx > 0 else (j == 2)
        if inner:          # digit III: the great claw, curled in along the inner side of the foot, clear of the ground
            t["pivot"] = (t["pivot"][0], -0.25, -6.0)
            t["rot"] = (-0.15, sx * 0.9, 0)
            cube(t, -1.25, -0.25, -2.0, 2.5, 2.25, 2.0)
            cube(t, -1.0, 0.25, -4.0, 2.0, 1.5, 2.25, "claw")
            cube(t, -0.75, 0.75, -5.25, 1.5, 1.0, 1.5, "claw")
            cube(t, -0.5, 1.25, -6.0, 1.0, 0.75, 1.0, "claw")
        else:              # digits IV and V: short, blunt-nailed, on the outer edge
            t["pivot"] = (t["pivot"][0], 1.0, -6.25)
            cube(t, -1.25, 0.0, -2.0, 2.5, 2.5, 2.0)
            cube(t, -0.75, 0.75, -2.75, 1.5, 1.25, 1.0, "claw")
    # ---- the fore foot: it walks on its KNUCKLES and the outer side of the hand, the three great claws folded in
    hd = BYNAME[f"{nm}Hand"]
    hd["cubes"] = []
    bevel(hd, -3.75, -2.5, -5.0, 7.5, 6.0, 9.0)                                 # the hand, carried knuckles-down
    cube(hd, (2.0 if sx > 0 else -4.0), 2.5, -4.75, 2.0, 1.5, 8.5)               # the OUTER side's pad (metacarpal V)
    cube(hd, -3.0, 2.5, -5.25, 6.0, 1.5, 2.5)                                     # the knuckles on the ground
    lengths = (8.0, 10.0, 7.5)                                                    # digits II, III, IV
    for j in range(3):
        t = BYNAME[f"{nm}Finger{j}"]
        t["cubes"] = []
        t["field"] = True
        t["group"] = "horn"                       # (small on a calf)
        L = lengths[j]
        # pivot at the knuckle; the claw is built pointing forward (-z) and curving down, then folded in
        # (medially) and back along the inner side of the hand: the walking stance
        kx = (-2.75 + 1.25 * j) * sx            # along the inner side of the fist, digit II innermost
        t["pivot"] = (kx, 1.25, -4.25)
        t["rot"] = (0.05, sx * (2.75 - 0.08 * j), 0)            # (tucked in under the raised inner side of the fist)
        cube(t, -1.5, -1.5, -1.75, 3.0, 3.0, 2.0)                                 # the claw's horny base
        segs = 4
        for s in range(segs):
            f = s / segs
            wd = 2.75 * (1.0 - 0.55 * f)
            ln = L / segs + 0.15
            cube(t, -wd / 2, -1.25 + 0.8 * s * s / segs, -1.75 - (s + 1) * L / segs, wd, 2.6 * (1.0 - 0.5 * f), ln, "claw")


# ============================================================== tail: very thick and muscular, carried low
TAIL_W = [13.5, 11.5, 9.0, 6.75, 4.5]
TAIL_H = [12.0, 10.0, 8.0, 6.0, 4.25]
TAIL_L = [8.0, 7.5, 7.0, 6.0, 5.0]
TAIL_R = [-0.78, -0.12, -0.08, -0.04, -0.02]
Q.tail_chain((0, -3.5, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
shag(BYNAME["tail1"], (-4.0, 0.0, 4.0), 5.0, 0.0, 6.0, step=3.0, length=(1.5, 3.0), w=2.5)
shag(BYNAME["tail2"], (-3.0, 3.0), 4.0, 0.0, 5.0, step=2.5, length=(1.0, 2.25), w=2.25)

Q.finish()                       # (no coplanar faces: it may grow a box by a quarter unit - so before the feet are set down)


def _sole(nm):
    """The lowest point of the part in the rest pose (every corner of every box, rotations included)."""
    return max(Q.world(nm, (c["x"] + i * c["w"], c["y"] + c["h"], c["z"] + k * c["d"]))[1]
               for c in BYNAME[nm]["cubes"] for i in (0, 1) for k in (0, 1))


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
import math as _m
_up = lambda v: _m.floor(v * 4.0 + 1e-6) / 4.0          # (snapped to the grid upward: never into the ground)
hips["pivot"] = (hips["pivot"][0], _up(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], _up(pv[1] + d_fore), pv[2])

EYES = [(sx * (EYE_X + 0.25), -4.25 + 1.0, -11.75 + 1.125) for sx in (-1, 1)]
RIG = Q.rig_info(cadence=2.2)
print("megatherium: rig", RIG)
