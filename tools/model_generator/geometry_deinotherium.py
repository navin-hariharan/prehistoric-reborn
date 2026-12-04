"""Deinotherium giganteum (and D. proavum / bozasi) - the "terrible beast", the hoe-tusker - geometry on the shared
QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with the proboscidean's own poses layered on top by
client/model/DeinotheriumPoser.java). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale, 1.5: ~4.5 blocks at the shoulder).

A MAMMAL - a proboscidean of the Miocene to Early Pleistocene of Europe, Asia and Africa (13 to 1 million years ago),
one of the largest land mammals that ever lived: D. giganteum bulls stood 3.6-4.0 m at the shoulder and weighed 8.8-12 t
(Larramendi 2016), D. proavum about the same. It is NOT an elephant or a mammoth, and is built to look unlike one:
 - LONG, SLENDER LEGS (the limbs proportionally longer and slimmer than any other proboscidean's, the toe bones long:
   built to stride long distances across open woodland), a short body, high at the withers
 - a short neck and a LOW, FLAT, broad skull - no domed forehead - the nasal opening set far back on top of it
 - a SHORT, THICK, muscular TRUNK (Markov et al. 2001: shorter and more robust than an elephant's, more like a
   tapir's, though long enough to reach water - it hangs to about the chest)
 - NO upper tusks; the LOWER JAW turned sharply DOWN at the front (the downturned symphysis) and two big TUSKS growing
   from it, curving DOWN AND BACK toward the chest like a pair of hooks or hoes - for pulling down and stripping
   branches and bark (Markov et al. 2001) - not for digging
 - moderate ears, smaller than an African elephant's (spread out in its warning display)
 - little hair: a thinly bristled, wrinkled grey-brown hide; a thin tail ending in a tuft
Calves get the shared rig's big-headed proportions; the tusks (the "horn" group) are only stubs on a calf."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short, deep, the withers the highest point
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -38.0, 15.0), field=True, region="body")
ellipsoid(hips, (0, 1.0, 2.0), (9.25, 9.75, 9.0), n=8, m=3)                      # the pelvis & the rump
ellipsoid(hips, (0, -5.5, 1.0), (6.0, 3.5, 7.0), n=4, m=2, clip=(-99, -5.0))      # the croup, rounded off
ellipsoid(hips, (0, 5.5, -1.0), (8.0, 4.5, 7.5), n=4, m=2, clip=(4.0, 99))        # the flanks' lower edge (the stifle fold)

body = part("body", "hips", (0, -1.0, -4.0), (-0.03, 0, 0), field=True, region="body")
ellipsoid(body, (0, 4.5, -13.5), (10.5, 11.75, 14.5), n=8, m=3)                  # the barrel (short: a proboscidean)
ellipsoid(body, (0, 3.0, -28.5), (10.25, 12.75, 9.25), n=8, m=3)                 # the deep chest & the shoulders
ellipsoid(body, (0, -8.5, -25.0), (6.5, 3.75, 9.5), n=4, m=2, clip=(-99, -6.5))   # the withers (the high spines)
ellipsoid(body, (0, -6.0, -12.0), (7.0, 3.0, 9.0), n=4, m=2, clip=(-99, -5.0))    # the back, dipping a little behind them
ellipsoid(body, (0, 12.5, -30.0), (7.0, 3.0, 6.5), n=4, m=2, clip=(11.5, 99))      # the brisket between the fore legs
for sx in (-1, 1):                                                                 # the shoulder blades under the hide
    ellipsoid(body, (sx * 8.5, -1.0, -28.5), (2.5, 8.0, 5.5), n=4, m=2)
rib = part("ribcage", "body", (0, 13.0, -14.0), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (9.0, 4.0, 11.5), n=5, m=3, clip=(-1.5, 99))         # the belly (it breathes: scaled)

# ============================================================== neck: very short and thick, the head carried forward
neck1 = part("neck1", "body", (0, -0.5, -37.0), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 1.5, -3.0), (8.25, 10.0, 5.75), n=5, m=3, axis="z")
ellipsoid(neck1, (0, 9.5, -2.0), (5.5, 2.5, 4.5), n=3, m=2)                       # the throat

# ============================================================== head: low, flat and broad; the short trunk
head = part("head", "neck1", (0, -0.5, -5.5), (0.34, 0, 0), field=True, region="head")
bevel(head, -7.5, -7.5, -12.5, 15.0, 13.5, 13.5)                                 # the braincase: broad, LOW, flat on top
bevel(head, -8.25, -2.0, -11.0, 16.5, 7.5, 9.0)                                  # the cheeks & the jaw muscles
bevel(head, -6.25, -6.5, -18.0, 12.5, 10.5, 6.25)                                 # the face, tapering to the trunk
cube(head, -5.25, -7.75, -16.5, 10.5, 1.5, 10.5)                                 # the flat forehead (no dome)
cube(head, -4.5, -8.25, -6.5, 9.0, 1.25, 6.0)                                    # the low crown of the skull
cube(head, -3.75, -6.0, -19.5, 7.5, 6.0, 2.0)                                    # the root of the trunk (the nasal opening)
cube(head, -4.5, 3.25, -17.25, 9.0, 1.5, 5.5, "skin", {"bottom": "mouth"})       # the upper lip under the trunk
for sx in (-1, 1):                                                                 # the brow over each small eye
    cube(head, (sx * 6.5) - (0.5 if sx > 0 else 1.0) + (0 if sx > 0 else 0.5), -6.0, -13.5, 1.0, 1.25, 4.5)
    # the temporal fold, where the musth gland weeps (painted)
    cube(head, (sx * 7.75) - (0.5 if sx > 0 else 0.75) + (0 if sx > 0 else 0.25), -3.0, -9.5, 0.75, 4.0, 3.5)
EYE_X = 7.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.5, -14.25, 0.5, 2.75, 3.25, "eye")      # the small eye, set low on the side
    # (the rig's nostril parts: buried in the root of the trunk - the real nostrils are at the trunk's tip)
    n = part(f"nostril{LR}", "head", (sx * 1.25, -3.0, -18.25), field=True, region="head")
    cube(n, -0.5, -0.5, -0.5, 1.0, 1.0, 1.0)
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -6.75, -12.625), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 3.0, 3.75, "lid")
    # the EAR: a moderate flap lying back against the side of the head and the neck (spread out in the warning display)
    ear = part(f"ear{LR}", "head", (sx * 8.0, -4.5, -4.0), (-0.12, sx * 0.5, 0), field=True, region="head")
    x0 = 0.0 if sx > 0 else -1.0
    cube(ear, x0, 0.0, 0.0, 1.0, 11.5, 9.5)                                      # the flap
    cube(ear, x0, 1.0, 9.25, 1.0, 9.5, 2.25)                                     # its rounded back edge
    cube(ear, x0, 11.25, 1.0, 1.0, 2.75, 7.5)                                    # the lobe hanging below
    cube(ear, x0, 13.75, 2.5, 1.0, 1.25, 4.0)
    cube(ear, x0, -1.0, 1.0, 1.0, 1.25, 7.75)                                    # the top rim
    cube(ear, x0 - (0.5 if sx > 0 else -0.5), 0.5, -0.25, 1.0, 7.0, 2.5)        # the thick root against the head

# the SHORT, THICK TRUNK, hanging from the face to about the chest (three segments: it curls, lifts, swings)
tr1 = part("trunk1", "head", (0, -2.0, -19.0), (-0.36, 0, 0), field=True, region="head")
bevel(tr1, -3.25, 0.0, -3.0, 6.5, 7.0, 6.0)
tr2 = part("trunk2", "trunk1", (0, 6.5, -0.25), (0.08, 0, 0), field=True, region="head")
bevel(tr2, -2.75, 0.0, -2.5, 5.5, 6.5, 5.0)
tr3 = part("trunk3", "trunk2", (0, 6.0, 0.0), (0.16, 0, 0), field=True, region="head")
bevel(tr3, -2.25, 0.0, -2.0, 4.5, 5.5, 4.0)
cube(tr3, -2.0, 5.25, -1.75, 4.0, 1.5, 3.5)                                       # the tip
cube(tr3, -1.5, 6.5, -1.0, 1.25, 0.5, 1.25, "nostril")                           # the nostrils at the tip
cube(tr3, 0.25, 6.5, -1.0, 1.25, 0.5, 1.25, "nostril")
cube(tr3, -0.75, 6.0, -2.5, 1.5, 1.25, 1.0)                                       # the finger-like lip at the tip

# the LOWER JAW: a short ramus, the front turned sharply DOWN (the symphysis) - the tusks grow from its tip
jaw = part("jaw", "head", (0, 3.75, -5.0), (0.02, 0, 0), field=True, region="head")
cube(jaw, -5.0, 0.0, -11.5, 10.0, 3.0, 11.0, "skin", {"top": "mouth"})          # the ramus (the cheek teeth inside)
bevel(jaw, -6.25, -1.5, -5.0, 12.5, 6.5, 6.5)                                    # the angle of the jaw, the masseters
bevel(jaw, -4.25, 1.5, -12.5, 8.5, 5.5, 7.0)                                     # the deep body of the jaw
bevel(jaw, -3.5, 2.5, -14.5, 7.0, 8.5, 4.5)                                      # the downturned SYMPHYSIS
cube(jaw, -3.0, 0.25, -14.75, 6.0, 2.5, 3.0, "skin", {"top": "mouth"})           # the lower lip
cube(jaw, -2.75, 10.5, -14.0, 5.5, 2.0, 3.5)                                      # the tusks' sockets
tongue = part("tongue", "jaw", (0, 0.0, -2.0), field=True, region="head")
cube(tongue, -2.5, -0.25, -9.0, 5.0, 1.0, 9.0, "tongue")
# the TUSKS: out of the symphysis, down, then hooking back toward the chest (the "horn" group: stubs on a calf)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    tk = part(f"tusk{LR}", "jaw", (sx * 1.75, 11.5, -12.75), (0.18, 0, -sx * 0.05), region="tooth", group="horn")
    taper(tk, [2.5, 2.25, 2.25, 2.0], [2.5, 2.5, 2.5, 2.0], "tooth", sign=1, depth_scale=1.0)
    tt = part(f"tuskTip{LR}", f"tusk{LR}", (0, 8.75, 0.0), (0.75, 0, sx * 0.04), region="tooth")
    taper(tt, [2.0, 1.75, 1.5, 1.25, 0.75], [2.25, 2.0, 2.0, 1.75, 1.25], "tooth", sign=1, depth_scale=1.0)

# ============================================================== legs: LONG and slim pillars; the elephant's padded feet
Q.hind_legs(hip=(7.25, 1.5, 1.5),
            thigh=dict(len=16.5, rot=-0.06, r=(6.0, 9.5, 7.0)),
            shin=dict(len=14.0, rot=0.12, r=(4.25, 7.75, 4.75)),
            meta=dict(len=4.0, rot=-0.06, r=(4.75, 3.0, 4.75)),
            foot=dict(rot=0.0, w=9.0, h=3.0, d=9.0), toes=3, toe_len=1.25, hoof=True)
Q.fore_legs(shoulder=(7.75, 7.0, -29.0),
            upper=dict(len=17.0, rot=0.12, r=(5.75, 9.5, 6.75)),
            fore=dict(len=15.5, rot=-0.16, r=(4.25, 8.25, 4.75)),
            hand=dict(rot=0.04, w=9.25, h=3.0, d=9.0), toes=5, toe_len=1.0, hoof=True, splay=0.03)

# the lower legs are straight COLUMNS (graviportal), not tapering bones: a rounded pillar down the shin / forearm and
# the short pastern, flaring a little into the foot
for sx, nm in ((1, "left"), (-1, "right")):
    bevel(BYNAME[f"{nm}Thigh"], -3.75, 8.0, -3.75, 7.5, 9.5, 7.5)                # (the knee: no waist above the column)
    bevel(BYNAME[f"{nm}Shin"], -3.75, 0.5, -3.25, 7.5, 14.0, 7.5)
    bevel(BYNAME[f"{nm}Meta"], -4.0, -1.0, -4.0, 8.0, 5.0, 8.0)
    bevel(BYNAME[f"{nm}UpperArm"], -3.75, 9.0, -3.5, 7.5, 9.0, 7.5)              # (the elbow)
    bevel(BYNAME[f"{nm}Forearm"], -3.75, 0.5, -3.75, 7.5, 15.5, 7.5)

# round, padded feet: the toes are only the toenails peeking out round the front of the pad
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    t["cubes"] = []
    cube(t, -1.0, 0.75, -1.5, 2.0, 1.75, 1.0, "claw")                              # the toenail
for sx, nm in ((1, "left"), (-1, "right")):
    for part_nm in (f"{nm}Foot", f"{nm}Hand"):
        p = BYNAME[part_nm]
        cube(p, -4.25, 0.25, -4.5, 8.5, 2.75, 8.25)                               # the broad sole pad, rounded

def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: thin, hanging, a tuft of hair at the end
TAIL_W = [4.5, 3.5, 2.5]
TAIL_H = [4.75, 3.5, 2.5]
TAIL_L = [6.0, 6.0, 5.5]
TAIL_R = [-1.2, -0.12, -0.08]
Q.tail_chain((0, -3.0, 10.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
cube(BYNAME["tail3"], -1.5, -1.25, 5.0, 3.0, 2.5, 3.0)                           # the tuft of coarse hair

EYES = [(sx * (EYE_X + 0.25), -4.5 + 1.375, -14.25 + 1.625) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)

# It FEEDS WITH ITS TRUNK: while it eats, DeinotheriumPoser holds the trunk out in this reaching pose (the xRot of
# trunk1..3 - keep in step with DeinotheriumPoser.REACH) and the feeding layer (FeedingAnimator) puts the trunk's TIP on
# the plant - so the model's MOUTH point (the feeding layer's aim point, in the head's frame) is the tip of the reaching
# trunk, not the front of the jaw: emit_java.py takes RIG["MOUTH"] when the geometry gives one.
TRUNK_REACH = (-1.3, -0.15, -0.1)
TRUNK_TIP = (0.0, 7.25, 0.0)                      # the tip, in trunk3's frame


def _rx(a):
    import math as _m
    return ((1, 0, 0), (0, _m.cos(a), -_m.sin(a)), (0, _m.sin(a), _m.cos(a)))


def _apply(Rm, v):
    return tuple(sum(Rm[i][j] * v[j] for j in range(3)) for i in range(3))


def _tip_in_head():
    # head frame <- trunk1 <- trunk2 <- trunk3 (each: its pivot, then its xRot)
    chain = [(BYNAME[n]["pivot"], a) for n, a in zip(("trunk1", "trunk2", "trunk3"), TRUNK_REACH)]
    p = TRUNK_TIP
    for pivot, a in reversed(chain):
        p = _apply(_rx(a), p)
        p = (p[0] + pivot[0], p[1] + pivot[1], p[2] + pivot[2])
    return p


_tip = _tip_in_head()
RIG["MOUTH"] = (round(_tip[1], 4), round(_tip[2], 4), round(_tip[1] + 1.0, 4), round(_tip[2], 4))
print("deinotherium: rig", RIG)
