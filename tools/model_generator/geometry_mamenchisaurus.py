"""Mamenchisaurus hochuanensis / sinocanadorum - geometry on the shared QUADRUPED rig with the SAUROPOD layer (the
Brachiosaurus' recipe: quadruped_rig.py, QuadrupedModel.java.tpl + client/model/SauropodAnimator; the long reach of the
neck, the tail-club swing and the roundup panic are laid on top by MamenchisaurusRenderer.Posed).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.7).

The longest neck of any animal that ever lived - about HALF of its ~26 blocks at the true scale - on a compact body:
 - NINETEEN neck segments, one per cervical vertebra (the record: no other animal has more), slender and light (the
   vertebrae were hollowed out with air sacs) and stiffened by long overlapping neck ribs: carried rising forward at
   about 35 degrees, the head ~10 blocks up and ~11 blocks in front of the shoulders
 - a short, deep trunk, the back nearly level (the fore legs only a little shorter than the hind legs)
 - a boxy head with a high, rounded snout, the big nostrils up on top of it in front of the eyes, a row of SPOON-SHAPED
   teeth all along the jaws (it stripped leaves and cropped bamboo-like horsetails, ferns and cycads)
 - a fairly short tail for a sauropod (a quarter of its length) ending in a small bony TAIL CLUB like its Sichuan
   relatives Omeisaurus and Shunosaurus
 - pillar legs: three claws on each hind foot, one big thumb claw on each fore foot; a row of low rounded scales
   down the back"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short and deep, the back nearly level
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -31.0, 15), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (11.0, 11.0, 11.0), n=8, m=3)                   # pelvis & haunches
ellipsoid(hips, (0, -10.5, 1.0), (4.5, 2.5, 8.5), n=4, m=2, clip=(-99, -9.0))   # the sacral ridge

body = part("body", "hips", (0, -1.0, -6), (0.04, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -13), (11.5, 12.5, 15.0), n=8, m=3)                    # the barrel (deep)
ellipsoid(body, (0, 0.5, -27), (10.5, 12.0, 9.0), n=8, m=3)                     # chest / shoulders
ellipsoid(body, (0, -10.5, -24), (5.0, 3.0, 10.0), n=4, m=2, clip=(-99, -10))   # the withers
rib = part("ribcage", "body", (0, 10, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (9.5, 5.5, 12.5), n=5, m=3, clip=(-2, 99))          # belly (it breathes)

# ============================================================== the NECK: 19 segments, one per vertebra, rising forward
NECK_N = 19
NECK_L = [7.5, 7.25, 7.0, 7.0, 6.75, 6.75, 6.75, 6.5, 6.5, 6.5, 6.5, 6.25, 6.25, 6.25, 6.0, 6.0, 6.0, 5.75, 5.75]
NECK_W = [14.0, 12.5, 11.25, 10.25, 9.5, 9.0, 8.5, 8.0, 7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5, 5.5]
NECK_H = [16.0, 13.75, 12.0, 10.75, 10.0, 9.25, 8.75, 8.25, 8.0, 7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.25, 6.0, 6.0]
# the base lifts the neck, it keeps rising gently through the middle, and levels a little toward the head
NECK_R = [-0.46, -0.03, -0.03, -0.025, -0.02, -0.02, -0.015, -0.01, 0.0, 0.0, 0.0, 0.01, 0.015, 0.02, 0.02, 0.025, 0.03, 0.03, 0.03]
prev, pv = "body", (0, -3.0, -33.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.0), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    # the long neck ribs: a ridge down each side of the underside (they stiffened the neck)
    cube(n, -w_ * 0.36, h_ * 0.12, -l_ + 0.5, w_ * 0.72, h_ * 0.26, l_ - 1.0)
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: boxy, a high rounded snout
head = part("head", f"neck{NECK_N}", pv, (0.62, 0, 0), field=True, region="head")
bevel(head, -4.0, -4.25, -6.0, 8.0, 7.75, 6.5)                                  # braincase
bevel(head, -3.75, -3.75, -11.0, 7.5, 7.0, 5.5, faces_full={"bottom": "mouth"})  # the deep face
bevel(head, -3.5, -3.25, -14.5, 7.0, 6.25, 4.0, faces_full={"bottom": "mouth"})  # the rounded snout
cube(head, -3.0, -2.5, -15.0, 6.0, 5.25, 0.75)                                  # its blunt front
bevel(head, -2.75, -5.5, -12.5, 5.5, 2.25, 6.0)                                  # the high bony nasal rise
EYE_X = 4.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.25, 0.75), -3.0, -6.25, 0.75, 2.0, 2.25, "eye")            # the eye, high and back
    cube(head, xo(-4.25, 1.0), -4.25, -7.0, 1.0, 1.0, 3.5)                       # brow over it
    cube(head, xo(-3.75, 0.75), 1.75, -14.25, 0.75, 1.0, 9.0, "lip")            # the lip line
    # the big nostrils: high on the snout in front of the eyes
    nn = part(f"nostril{LR}", "head", (sx * 1.5, -5.5, -11.0), field=True, region="head")
    cube(nn, -0.75, -0.5, -1.5, 1.5, 1.0, 3.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -5.0, -5.25), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 2.0, 2.5, "lid")
    # SPOON-SHAPED teeth all along the upper jaw
    for k in range(5):
        cube(head, sx * 3.1 - 0.375, 2.75, -14.25 + k * 1.5, 0.75, 1.25, 0.75, "tooth")
for k in range(4):
    cube(head, -1.75 + k * 1.0, 2.75, -14.75, 0.75, 1.25, 0.5, "tooth")

jaw = part("jaw", "head", (0, 3.0, -3.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.5, 0.25, -11.25, 7.0, 1.75, 10.75, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 1.25, -11.0, 6.5, 3.0, 10.5)
cube(jaw, -3.75, -0.5, -2.0, 7.5, 4.0, 2.75)                                    # jaw muscles
for sx in (-1, 1):
    for k in range(5):
        cube(jaw, sx * 2.9 - 0.375, -0.75, -10.75 + k * 1.5, 0.75, 1.25, 0.75, "tooth")
for k in range(3):
    cube(jaw, -1.25 + k * 1.0, -0.75, -11.0, 0.75, 1.25, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.0, -0.25, -8.5, 4.0, 1.0, 8.5, "tongue")

# ============================================================== legs: pillars, the hind a little longer
Q.hind_legs(hip=(8.0, 1.0, 1.5),
            thigh=dict(len=14.5, rot=-0.05, r=(5.75, 9.0, 7.0)),
            shin=dict(len=11.0, rot=0.10, r=(4.0, 6.5, 4.5)),
            meta=dict(len=3.5, rot=-0.05, r=(3.75, 2.25, 3.75)),
            foot=dict(rot=0.0, w=8.5, h=2.75, d=8.5), toes=3, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(8.75, 6.0, -27.0),
            upper=dict(len=13.0, rot=0.28, r=(4.5, 7.25, 5.25)),
            fore=dict(len=11.5, rot=-0.40, r=(3.5, 6.25, 3.75)),
            hand=dict(rot=0.12, w=6.0, h=2.75, d=5.5), toes=1, toe_len=1.25, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the thumb claw of each fore foot
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.0, 0.5, -2.0), (0.35, 0, sx * 0.55), region="foot")
    taper(th, [1.5, 1.0, 0.75, 0.5], [1.25, 1.0, 1.0, 0.75], "claw")

# ============================================================== the tail: fairly short, ending in a small bony CLUB
TAIL_W = [14.0, 12.0, 10.25, 8.75, 7.5, 6.5, 5.5, 4.75, 4.25, 3.75, 3.5, 3.25]
TAIL_H = [15.0, 12.5, 10.5, 8.75, 7.5, 6.5, 5.5, 4.75, 4.25, 3.75, 3.5, 3.25]
TAIL_L = [8.0, 8.0, 7.5, 7.5, 7.0, 7.0, 6.5, 6.5, 6.0, 6.0, 5.5, 5.5]
TAIL_R = [-0.20, -0.04, -0.02, 0.0, 0.01, 0.02, 0.03, 0.03, 0.03, 0.03, 0.02, 0.02]
prev, tpv = "hips", (0, -3.5, 10.5)
for i in range(len(TAIL_W)):
    nm = f"tail{i + 1}"
    t = part(nm, prev, tpv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_, l_ = TAIL_W[i], TAIL_H[i], TAIL_L[i]
    if w_ > 6:
        ellipsoid(t, (0, 0, l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, l_ + 0.75)
    else:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, l_ + 1.25)
    prev, tpv = nm, (0, 0, l_ - 0.25)
# the CLUB: the last vertebrae swollen and fused into a small bony knob, with a few blunt bumps
club = part("tailClub", f"tail{len(TAIL_W)}", (0, 0, TAIL_L[-1] - 0.5), field=True, region="tail")
ellipsoid(club, (0, 0, 3.0), (3.5, 3.0, 4.25), n=6, m=3, axis="z")
bevel(club, -2.75, -2.25, 0.0, 5.5, 4.5, 6.5)
for sx in (-1, 1):
    ellipsoid(club, (sx * 2.75, -0.5, 3.25), (1.25, 1.25, 1.5), n=4, m=2, axis="z")
ellipsoid(club, (0, -2.75, 3.0), (1.25, 1.0, 1.5), n=4, m=2, axis="z")

# ============================================================== skin: the low rounded scales down the back
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.15, 0.15)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.05, 0.05), 0, 0), q(base), q(height * rng.uniform(0.9, 1.1)), group)
        oi += 1


for n in range(1, NECK_N + 1, 2):
    s = max(0.5, 1.0 - (n - 1) * 0.03)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 4.0), 1.75 * s, 1.0 * s, 0.2, group="neck")
dorsal_row("body", frange(-32, -2, 4.0), 2.25, 1.25, 0.1, group="back")
dorsal_row("hips", frange(-6, 9, 4.0), 2.5, 1.5, 0.0, group="back")
for n in range(1, 9):
    s = max(0.4, 1.0 - (n - 1) * 0.08)
    dorsal_row(f"tail{n}", frange(1.25, TAIL_L[n - 1] - 1.0, 3.5), 2.25 * s, 1.25 * s, -0.1, group="tail")

EYES = [(sx * EYE_X, -2.0, -5.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)
_club = Q.world("tailClub", (0, 0, 7.25))
_head = Q.world("head", (0, 0, -15.0))
_neck0 = Q.world("neck1")
print("mamenchisaurus: knobs", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -5.5, -8))[1], 1), "units",
      "| snout z", round(_head[2], 1), "y", round(24 - _head[1], 1), "| club tip z", round(_club[2], 1), "y", round(24 - _club[1], 1),
      "| neck base z", round(_neck0[2], 1), "y", round(24 - _neck0[1], 1),
      "| hip y", round(24 - Q.world("hips")[1], 1), "z", round(Q.world("hips")[2], 1),
      "| shoulder y", round(24 - Q.world("leftUpperArm")[1], 1))
