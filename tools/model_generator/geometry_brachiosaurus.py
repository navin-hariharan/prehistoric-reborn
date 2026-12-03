"""Brachiosaurus altithorax (and its African cousin Giraffatitan, the Jurassic Park look) - geometry on the shared
QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl + the SAUROPOD layer, client/model/SauropodAnimator).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 2.0: 8 units = 1 block).

The first SAUROPOD on the rig - the long-necked giants reuse this file's recipe (see sauropod_parts below and the
SAUROPOD section in quadruped_rig.py): a giraffe-like build -
 - fore legs much longer than the hind legs (the name: "arm lizard"), so the back slopes UP to high withers
 - pillar legs: elephant-like hind feet with three claws, tall columnar fore feet with only a thumb claw
 - a deep, short barrel of a body; a fairly short, thick tail held clear of the ground
 - a very long neck (8 segments) carried steeply upward, ~13 blocks to the top of the head at the true scale
 - a small head with the high bony NASAL ARCH over the snout (the nostrils on top of it), a broad muzzle with
   chisel-like teeth, eyes set high and back
 - a low ridge of rounded scales down the back; skin folds round the neck and legs"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep, short, highest over the shoulders
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -34.0, 20), field=True, region="body")
ellipsoid(hips, (0, -1.5, 2.0), (12.5, 12.0, 12.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -11.0, 1.5), (5.5, 3.0, 9.5), n=4, m=2, clip=(-99, -9.5))  # sacral ridge

# the trunk pitches up toward the high shoulders (the fore legs are longer)
body = part("body", "hips", (0, -2.0, -6), (-0.22, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -16), (14.0, 15.5, 19.0), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 1.0, -34), (13.0, 15.0, 10.5), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -12.5, -26), (7.0, 4.5, 15.0), n=4, m=2, clip=(-99, -12))  # the withers
rib = part("ribcage", "body", (0, 11, -20), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (12.0, 6.0, 15.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: 8 segments, carried steeply upward
NECK_N = 8
NECK_L = [9.5, 9.5, 9.25, 9.0, 9.0, 8.75, 8.5, 8.5]
NECK_W = [17.0, 14.5, 12.5, 11.0, 10.0, 9.0, 8.25, 7.5]
NECK_H = [19.0, 16.0, 13.5, 12.0, 10.75, 9.75, 9.0, 8.25]
NECK_R = [-0.55, -0.10, -0.06, -0.03, 0.0, 0.03, 0.05, 0.08]
prev, pv = "body", (0, -6.5, -42.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.2, h_ * 0.16, -l_ + 0.75, w_ * 0.4, h_ * 0.3, l_ - 1.5)      # the throat (a dewlap fold)
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: small, with the high nasal arch
head = part("head", f"neck{NECK_N}", pv, (1.12, 0, 0), field=True, region="head")
bevel(head, -4.5, -4.5, -6.0, 9.0, 8.5, 7.0)                                   # braincase
bevel(head, -4.0, -3.5, -12.5, 8.0, 7.5, 7.0, faces_full={"bottom": "mouth"})  # face
bevel(head, -4.25, -2.0, -17.0, 8.5, 6.0, 5.25, faces_full={"bottom": "mouth"})  # the broad muzzle
cube(head, -3.75, -1.25, -17.75, 7.5, 4.75, 1.0)                               # its blunt front
# the nasal arch: a bony dome rising high over the snout in front of the eyes (Giraffatitan; the films)
bevel(head, -3.25, -9.0, -12.0, 6.5, 6.5, 7.0)
cube(head, -2.5, -10.25, -11.0, 5.0, 1.5, 5.0)
cube(head, -2.0, -6.5, -15.0, 4.0, 3.0, 3.5)                                  # its slope down to the muzzle
EYE_X = 5.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.0, 0.75), -3.5, -7.25, 0.75, 2.0, 2.5, "eye")              # the eye, high and back
    cube(head, xo(-5.0, 1.0), -4.75, -8.0, 1.0, 1.0, 4.0)                        # brow over it
    cube(head, xo(-4.75, 0.75), 1.75, -15.75, 0.75, 1.25, 10.0, "lip")          # the lip line
    # the nostrils: on TOP of the arch (the sneeze comes out of these)
    nn = part(f"nostril{LR}", "head", (sx * 1.6, -10.0, -10.5), field=True, region="head")
    cube(nn, -0.75, -0.5, -1.5, 1.5, 1.0, 3.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -5.75, -6.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")
    # spoon-shaped (chisel) teeth along the upper jaw
    for k in range(5):
        cube(head, sx * 3.0 - 0.375, 3.75, -17.0 + k * 1.5, 0.75, 1.0, 1.0, "tooth")
for k in range(3):
    cube(head, -1.75 + k * 1.25, 3.75, -17.25, 0.75, 1.0, 0.75, "tooth")

jaw = part("jaw", "head", (0, 3.5, -4.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.75, 0.25, -13.0, 7.5, 2.0, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -3.5, 1.5, -12.75, 7.0, 3.0, 12.0)
cube(jaw, -4.0, -0.5, -2.0, 8.0, 4.5, 3.0)                                    # jaw muscles
for k in range(6):
    cube(jaw, -2.75 + k * 1.1, -0.5, -12.75, 0.75, 1.0, 0.75, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.0, -0.25, -9.5, 4.0, 1.0, 9.5, "tongue")

# ============================================================== legs: short pillars behind, tall columns in front
Q.hind_legs(hip=(9.5, 1.0, 1.0),
            thigh=dict(len=16.0, rot=-0.04, r=(6.5, 9.5, 7.5)),
            shin=dict(len=11.5, rot=0.10, r=(4.75, 6.75, 5.0)),
            meta=dict(len=4.0, rot=-0.06, r=(4.25, 2.75, 4.25)),
            foot=dict(rot=0.0, w=9.5, h=3.0, d=9.0), toes=3, toe_len=2.5, hoof=False)
Q.fore_legs(shoulder=(11.0, 8.5, -35.0),
            upper=dict(len=19.0, rot=0.42, r=(5.5, 10.0, 6.25)),
            fore=dict(len=18.5, rot=-0.64, r=(4.0, 10.0, 4.25)),
            hand=dict(rot=0.22, w=7.0, h=3.0, d=6.5), toes=1, toe_len=1.5, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the thumb claw of each fore foot (the only claw a sauropod's hand has), pointing in and back
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.5, 0.75, -2.25), (0.2, 0, sx * 0.5), region="foot")
    taper(th, [1.5, 1.0, 0.5], [1.0, 1.0, 0.75], "claw")

# ============================================================== tail: fairly short, thick, held clear of the ground
TAIL_W = [17, 14, 11.5, 9.5, 8.0, 6.75, 5.5, 4.5, 3.5, 2.5]
TAIL_H = [17, 14, 11.5, 9.5, 8.0, 6.75, 5.5, 4.5, 3.5, 2.5]
TAIL_L = [9.0, 9.0, 9.0, 8.5, 8.5, 8.0, 8.0, 7.5, 7.0, 7.0]
TAIL_R = [-0.34, -0.06, -0.02, 0.0, 0.02, 0.03, 0.04, 0.04, 0.05, 0.05]
Q.tail_chain((0, -4.0, 11.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: a low ridge of rounded scales down the back
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group)
        oi += 1


dorsal_row("body", frange(-38, -4, 4.0), 2.5, 1.5, group="back")
dorsal_row("hips", frange(-6, 8, 4.0), 2.5, 1.5, group="back")
for n in range(1, NECK_N + 1):
    s = max(0.5, 1.0 - (n - 1) * 0.07)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 4.0), 2.0 * s, 1.25 * s, 0.15, group="neck")
for n in range(1, 6):
    s = max(0.5, 1.0 - (n - 1) * 0.12)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.5), 2.0 * s, 1.25 * s, -0.2, group="tail")

EYES = [(sx * EYE_X, -2.5, -6.0) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.6)
print("brachiosaurus: knobs", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -10.25, -9))[1], 1), "units",
      "| snout z", round(Q.world("head", (0, 0, -17.75))[2], 1), "| tail tip z", round(Q.world("tail10", (0, 0, 8))[2], 1))
