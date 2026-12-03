"""Dimetrodon grandis - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl,
with the sprawling gait, the swinging spine and the sail laid over it by DimetrodonPoser).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale: 0.5, so 32 units are
one block - the animal is ~3.3 blocks from snout to tail tip, the top of the sail ~1.65 blocks up).

NOT a dinosaur: a sail-backed SYNAPSID of the Early Permian red beds of Texas and Oklahoma (295-272 million years ago),
closer to mammals than to any reptile - the top predator of its world, as the skeletons show:
 - a big, DEEP, narrow skull with a short, tall snout; the upper tooth row steps down at the front (the notch between
   the premaxilla and the maxilla) and carries TWO KINDS OF TEETH ("two-measure teeth"): sharp front teeth, a pair of
   huge caniniform fangs, then smaller serrated cheek teeth; the eye high and far back, the single temporal opening
   behind it (the synapsid hallmark) - a low swelling there
 - a short thick neck, a broad, low barrel of a body slung between SPRAWLING legs: upper arm and thigh held out to the
   sides, the elbows and knees bent, the forearms and shins coming down to broad five-toed, clawed feet
 - the SAIL: a tall, rounded fan of elongated neural spines from the shoulders to the hips (each spine ~1 m in the
   biggest), skin stretched between them; tallest over the middle of the back. Its own parts (sailFront on the body,
   sailRear on the hips: the spine flexes between them as it walks); the renderer flushes its skin warm in the sun
   (<variant>_flush.png). A hatchling's spines are short: DimetrodonPoser shrinks the sail's height.
 - a long, tapering, slightly flat-sided tail dragged low"""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: a broad, low barrel between sprawling legs
part("root", None, (0, 24, 0), region="body")
HIP_Y = -15.0                                       # the hip joint ~15 units (0.47 blocks) above the ground
hips = part("hips", "root", (0, HIP_Y, 12), field=True, region="body")
ellipsoid(hips, (0, -0.5, 0.5), (8.5, 7.0, 8.5), n=7, m=3)                   # pelvis & the thigh muscles
ellipsoid(hips, (0, -6.0, 0.0), (3.5, 2.0, 7.5), n=4, m=2, clip=(-99, -5.0))   # the sacral spine bases

body = part("body", "hips", (0, -0.5, -6), (-0.02, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.75, -12.5), (9.75, 7.75, 13.5), n=8, m=3)              # the broad barrel
ellipsoid(body, (0, 0.5, -25.5), (8.75, 7.25, 8.0), n=7, m=3)                # chest & shoulders
ellipsoid(body, (0, -6.5, -14.0), (3.5, 2.0, 15.0), n=4, m=2, clip=(-99, -5.5))   # the dorsal muscles (the sail's root)
rib = part("ribcage", "body", (0, 5.0, -14), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (8.75, 3.5, 11.5), n=5, m=3, clip=(-1.5, 99))    # the low belly (it breathes)

# ============================================================== neck: short and thick
neck1 = part("neck1", "body", (0, -0.5, -32.0), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -2.5), (6.25, 6.25, 4.25), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -4.75), (0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.25), (5.75, 6.0, 4.0), n=5, m=3, axis="z")

# ============================================================== head: deep and narrow, the two kinds of teeth
head = part("head", "neck2", (0, 0.25, -4.25), (0.06, 0, 0), field=True, region="head")
bevel(head, -4.25, -5.75, -6.5, 8.5, 9.25, 7.5)                                # the deep braincase & jaw muscles
bevel(head, -3.75, -5.5, -11.5, 7.5, 8.75, 5.75, faces_full={"bottom": "mouth"})   # the tall cheek
bevel(head, -3.25, -5.0, -16.0, 6.5, 8.0, 5.0, faces_full={"bottom": "mouth"})     # the short, deep snout
cube(head, -2.75, -3.75, -18.0, 5.5, 6.0, 2.5, "skin", {"bottom": "mouth"})        # its blunt tip (the premaxilla)
cube(head, -2.25, -6.0, -15.0, 4.5, 1.0, 8.5)                                      # the nasal ridge
cube(head, -3.25, -6.25, -6.0, 6.5, 1.0, 4.5)                                      # the skull roof
EYE_X = 3.75
EYE_Y, EYE_Z = -3.0, -7.5                                                          # high and far back
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.25, 1.0), -4.75, -9.25, 1.0, 1.25, 3.75)                      # the brow over the eye
    cube(head, xo(-EYE_X, 0.5), -3.75, -8.5, 0.5, 2.0, 2.0, "eye")                 # the eye
    cube(head, xo(-4.75, 0.75), -2.5, -4.5, 0.75, 3.0, 3.25)                       # the temporal swelling (the fenestra)
    cube(head, xo(-3.75, 0.5), 1.25, -15.75, 0.5, 1.25, 11.0, "lip")               # the upper jaw margin (gums bared)
    n = part(f"nostril{LR}", "head", (sx * 1.5, -3.25, -17.75), field=True, region="head")
    cube(n, -0.375, -0.5, -0.75, 0.75, 1.25, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -5.0, -7.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")

jaw = part("jaw", "head", (0, 2.5, -3.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.0, -14.5, 6.5, 1.5, 13.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 0.75, -14.0, 6.0, 3.0, 12.5)                                  # the lower jaw, deep at the back
cube(jaw, -2.25, 0.25, -15.75, 4.5, 2.25, 2.0, "skin", {"top": "mouth"})       # its rounded chin
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.5, -0.5, -10.0, 3.0, 1.0, 10.0, "tongue")


def tooth(parent, name, pivot, length, width, down=True, rake=0.0):
    t = part(name, parent, pivot, (rake, 0, 0), region="tooth")
    taper(t, [width, width * 0.66, width * 0.34], [length * 0.45, length * 0.35, length * 0.3], "tooth",
          sign=1 if down else -1)
    return t


# TWO KINDS OF TEETH. Upper: two sharp front teeth on the premaxilla (below the notch), the big caniniform FANG, then
# a row of smaller serrated cheek teeth; lower: a front fang that sits in the notch, and a row of cheek teeth
ti = 0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    tooth("head", f"toothInc{LR}0", (sx * 1.0, 2.25, -17.25), 1.75, 0.75)
    tooth("head", f"toothInc{LR}1", (sx * 1.9, 2.0, -16.5), 1.5, 0.75)
    tooth("head", f"toothFang{LR}", (sx * 3.25, 2.0, -14.25), 3.75, 1.25, rake=-0.08)    # the caniniform fang
    for k in range(5):
        tooth("head", f"toothCheek{LR}{k}", (sx * 2.85, 2.0, -12.5 + k * 1.75), 1.25 - 0.1 * k, 0.75)
        ti += 1
    tooth("jaw", f"toothLow{LR}0", (sx * 1.6, 0.25, -14.75), 2.25, 1.0, down=False, rake=0.06)   # the lower fang
    for k in range(4):
        tooth("jaw", f"toothLow{LR}{k + 1}", (sx * 2.6, 0.25, -12.0 + k * 2.0), 1.0, 0.75, down=False)
        ti += 1

# ============================================================== legs: SPRAWLING - the upper bones out to the sides,
# the elbows and knees bent, the shins and forearms coming straight down to broad, clawed five-toed feet
SPRAWL_H, SPRAWL_F = 0.95, 0.95       # the thigh / upper arm held out from the body (radians from the vertical)
Q.hind_legs(hip=(6.5, 1.5, 1.0),
            thigh=dict(len=8.25, rot=0.10, r=(3.5, 5.5, 4.0)),
            shin=dict(len=5.0, rot=0.08, r=(2.75, 3.75, 3.0)),
            meta=dict(len=2.25, rot=-0.18, r=(2.0, 2.0, 2.25)),
            foot=dict(rot=0.0, w=6.0, h=1.75, d=5.0), toes=5, toe_len=3.5, hoof=False, splay=SPRAWL_H)
Q.fore_legs(shoulder=(6.75, 3.25, -26.5),
            upper=dict(len=7.25, rot=-0.05, r=(3.0, 4.75, 3.5)),
            fore=dict(len=7.0, rot=0.02, r=(2.25, 4.0, 2.5)),
            hand=dict(rot=0.0, w=5.5, h=1.75, d=4.5), toes=5, toe_len=2.75, hoof=False, splay=SPRAWL_F)
# the shins come straight down from the out-turned knees (the fore legs' forearms are turned back the same way already)
for sx, nm in ((1, "left"), (-1, "right")):
    sh = BYNAME[f"{nm}Shin"]
    sh["rot"] = (sh["rot"][0], 0, sx * SPRAWL_H)
    for j in range(5):                       # (fore_legs gives the hands claws only on hooves: clawed fingers)
        t = BYNAME[f"{nm}Finger{j}"]
        tl = 2.75 * (1.0 - 0.3 * abs((j - 2) / 2))
        tc = part(f"{nm}FingerClaw{j}", f"{nm}Finger{j}", (0, 0.25, -tl), (-1.2, 0, 0), region="foot")
        taper(tc, [1.0, 0.5], [1.0, 0.75], "claw", sign=1)

# ============================================================== tail: long, tapering, dragged low
TAIL_W = [11.0, 9.0, 7.5, 6.0, 5.0, 4.0, 3.25, 2.5, 2.0]
TAIL_H = [11.5, 9.5, 8.0, 6.75, 5.5, 4.5, 3.75, 3.0, 2.25]
TAIL_L = [6.0, 5.5, 5.5, 5.5, 5.5, 5.0, 5.0, 5.0, 5.0]
TAIL_R = [-0.2, -0.07, -0.04, -0.02, 0.0, 0.02, 0.03, 0.03, 0.02]
Q.tail_chain((0, -1.5, 8.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the SAIL
# Profile in hips coordinates (rest pose, the trunk is level): z along the back (front -), the sail stands on the back's
# top line and rises in a rounded arch to ~31 units over the middle of the trunk.
SAIL_Z0, SAIL_Z1 = -40.0, 6.0          # from the shoulders to the sacrum (hips z)
SAIL_PEAK = 31.0
SPINE_STEP = 2.5
BACK_TOP = -7.0                         # the top of the back in hips coordinates (where the spines leave the muscle)
SPLIT_Z = -6.5                          # sailFront (body) in front of it, sailRear (hips) behind


def sail_height(Z):
    """Height above the back at hips-z Z: a rounded arch, steep at the front, its crest just behind mid-back."""
    t = (Z - SAIL_Z0) / (SAIL_Z1 - SAIL_Z0)
    if t <= 0.0 or t >= 1.0:
        return 0.0
    t2 = t ** 0.85                                       # the crest a little forward of the middle
    return 2.0 + (SAIL_PEAK - 2.0) * math.sin(math.pi * t2) ** 0.75


def sail_frac(Zh, Yh):
    """0 at the root .. 1 at the top edge (build.py paints by it) for hips-space points (arrays)."""
    import numpy as np
    H = np.array([max(1.0, sail_height(z)) for z in Zh])
    return np.clip((BACK_TOP + 1.0 - Yh) / H, 0.0, 1.0)


body_pv = BYNAME["body"]["pivot"]                       # body origin in hips space (level trunk: a plain offset)
sf = part("sailFront", "body", (0, BACK_TOP - body_pv[1] + 1.0, SPLIT_Z - body_pv[2]), field=True, region="spike")
sr = part("sailRear", "hips", (0, BACK_TOP + 1.0, SPLIT_Z), field=True, region="spike")


def sail_col(Z, h, w, d, mat):
    """One column of the sail at hips-z Z, h tall above the back's top line, in whichever part holds that z."""
    p, base = (sf, sf) if Z < SPLIT_Z else (sr, sr)
    pv_z = SPLIT_Z
    cube(p, -w / 2, -h, (Z - pv_z) - d / 2, w, h + 1.0, d, mat)


z = SAIL_Z0 + 1.0
while z < SAIL_Z1 - 0.5:
    h = q(sail_height(z))
    if h >= 1.0:
        sail_col(z, h, 0.75, 1.25, "sail")                          # the skin between the spines
    z += 1.0
Z = SAIL_Z0 + 1.5
NSPINES = 0
while Z < SAIL_Z1 - 1.0:
    h = q(sail_height(Z))
    if h >= 1.0:
        sail_col(Z, q(h + 1.0), 1.25, 0.75, "sailrib")               # the spine (proud of the skin, a little longer)
        sail_col(Z, q(h * 0.4), 1.75, 1.0, "sailrib")                # thicker at the root
        NSPINES += 1
    Z += SPINE_STEP

EYES = [(sx * EYE_X, EYE_Y + 0.25, EYE_Z) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=5.2)      # short sprawling legs: quick, short steps
print("dimetrodon: spines", NSPINES, "teeth", ti, "rig", RIG)
