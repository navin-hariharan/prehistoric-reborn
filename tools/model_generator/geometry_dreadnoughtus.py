"""Dreadnoughtus schrani - "fears nothing" - geometry on the shared QUADRUPED rig with the SAUROPOD layer (the
Brachiosaurus' recipe: quadruped_rig.py, QuadrupedModel.java.tpl + client/model/SauropodAnimator; the bulldozing walk,
the tail swipe and the male's throat-sac display are laid on top by DreadnoughtusRenderer.Posed).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.95).

A giant TITANOSAUR (Late Cretaceous Patagonia, the Cerro Fortaleza Formation): the heaviest land animal whose mass can be
worked out from a near-complete skeleton - ~26 m long and still growing when it died. Built quite unlike the diplodocids:
 - an enormous, WIDE body - titanosaurs walked "wide-gauge", the feet set far apart under a barrel of a belly - with the
   back nearly level (the fore legs almost as long as the hind legs) and the hips broad
 - pillar legs: the fore feet a horseshoe of columns with no claws at all, the hind feet short with three claws
 - THE NECK: ~11 m (nearly half its length), thick and deep, held out in front only a little above the level of the
   back (Lacovara et al. 2014: near-horizontal, not raised like a Brachiosaurus'); a loose fold of skin under the throat
   - the throat sac that a male blows up in display (speculative: Prehistoric Planet's titanosaurs)
 - a small head for the size: a broad, rounded, squared-off muzzle with pencil teeth across the front only
 - a fairly short, deep tail (~9 m) carried clear of the ground, no whip
 - bony OSTEODERMS (titanosaur scutes) set in the hide: big oval plates scattered down the flanks and the hips and a row
   of low knobs down the back"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: enormous, wide and deep, the back nearly level
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -40.0, 22), field=True, region="body")
ellipsoid(hips, (0, -0.5, 2.0), (16.5, 13.5, 13.0), n=8, m=3)                  # pelvis & the broad haunches
ellipsoid(hips, (0, -12.0, 0.5), (8.0, 2.5, 10.0), n=4, m=2, clip=(-99, -10.5))  # the sacral ridge
ellipsoid(hips, (0, -8.0, -9.0), (12.0, 5.0, 8.0), n=4, m=2)                   # bridging the back to the trunk

body = part("body", "hips", (0, -1.0, -6), (0.02, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.5, -19), (19.0, 17.5, 22.0), n=8, m=3)                  # the barrel: as wide as it is deep
ellipsoid(body, (0, 1.0, -38), (16.5, 16.0, 10.5), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -13.0, -20), (8.0, 4.0, 20.0), n=4, m=2, clip=(-99, -12))  # the ridge of the back
rib = part("ribcage", "body", (0, 14, -21), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (16.5, 6.0, 18.0), n=5, m=3, clip=(-2, 99))        # the huge belly (it breathes)

# ============================================================== the NECK: 10 thick segments, near-horizontal
NECK_N = 10
NECK_L = [9.0, 9.0, 8.75, 8.75, 8.5, 8.5, 8.25, 8.25, 8.0, 8.0]
NECK_W = [24.0, 21.5, 19.5, 17.75, 16.25, 15.0, 13.75, 12.5, 11.5, 10.5]
NECK_H = [25.0, 21.5, 19.0, 17.0, 15.5, 14.25, 13.0, 12.0, 11.0, 10.25]
# the base lifts the neck a little, then it runs out almost level, lifting slightly toward the head
NECK_R = [-0.30, -0.03, -0.02, -0.01, 0.0, 0.0, 0.01, 0.01, 0.02, 0.02]
prev, pv = "body", (0, -3.0, -46.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    # the cervical ribs: a ridge down each side of the underside
    cube(n, -w_ * 0.38, h_ * 0.1, -l_ + 0.5, w_ * 0.76, h_ * 0.28, l_ - 1.0)
    prev, pv = nm, (0, 0, -l_ + 0.25)

# the THROAT SAC: a loose fold of skin under the front of the neck (blown up by a displaying male - the renderer)
sac = part("throatSac", f"neck{NECK_N - 1}", (0, NECK_H[NECK_N - 2] * 0.3, -NECK_L[NECK_N - 2] * 0.45), field=True, region="neck")
ellipsoid(sac, (0, 2.0, 0), (4.5, 3.25, 6.0), n=6, m=3)

# ============================================================== the HEAD: small, a broad rounded square muzzle
head = part("head", f"neck{NECK_N}", pv, (0.55, 0, 0), field=True, region="head")
bevel(head, -4.75, -5.0, -6.5, 9.5, 9.0, 7.0)                                 # braincase
bevel(head, -4.5, -4.25, -12.0, 9.0, 8.0, 6.0, faces_full={"bottom": "mouth"})  # the face
bevel(head, -4.75, -3.0, -16.5, 9.5, 6.75, 5.0, faces_full={"bottom": "mouth"})  # the broad, squared muzzle
cube(head, -4.25, -2.25, -17.25, 8.5, 5.5, 1.0)                               # its blunt front
bevel(head, -3.0, -6.0, -11.5, 6.0, 2.0, 6.5)                                  # the nasal rise before the eyes
EYE_X = 5.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.0, 0.75), -3.25, -7.5, 0.75, 2.0, 2.5, "eye")              # the eye, high and back
    cube(head, xo(-5.0, 1.0), -4.5, -8.25, 1.0, 1.0, 4.0)                        # brow over it
    cube(head, xo(-4.75, 0.75), 1.75, -16.0, 0.75, 1.25, 10.0, "lip")           # the lip line
    nn = part(f"nostril{LR}", "head", (sx * 1.75, -5.75, -10.5), field=True, region="head")
    cube(nn, -0.75, -0.25, -1.5, 1.5, 0.75, 3.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -5.25, -6.25), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")
# pencil teeth, only across the front of the broad muzzle
for k in range(7):
    cube(head, -3.75 + k * 1.1, 3.5, -16.75, 0.75, 1.25, 0.75, "tooth")

jaw = part("jaw", "head", (0, 3.5, -4.0), (0.03, 0, 0), field=True, region="head")
cube(jaw, -4.25, 0.25, -12.75, 8.5, 2.0, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -4.0, 1.25, -12.5, 8.0, 3.0, 12.0)
cube(jaw, -4.5, -0.5, -2.0, 9.0, 4.25, 3.0)                                   # jaw muscles
for k in range(6):
    cube(jaw, -3.25 + k * 1.1, -0.75, -12.5, 0.75, 1.25, 0.75, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.5, -0.25, -9.5, 5.0, 1.0, 9.5, "tongue")

# ============================================================== legs: thick columns, set WIDE apart (wide-gauge)
Q.hind_legs(hip=(13.0, 1.0, 1.0),
            thigh=dict(len=19.5, rot=-0.03, r=(7.75, 11.0, 8.75)),
            shin=dict(len=13.0, rot=0.07, r=(5.75, 7.75, 6.0)),
            meta=dict(len=4.0, rot=-0.04, r=(5.75, 3.25, 5.75)),
            foot=dict(rot=0.0, w=11.5, h=3.25, d=10.0), toes=3, toe_len=2.5, hoof=False)
Q.fore_legs(shoulder=(14.0, 7.0, -38.0),
            upper=dict(len=17.5, rot=0.26, r=(6.25, 9.5, 7.0)),
            fore=dict(len=15.5, rot=-0.34, r=(5.5, 9.0, 5.75)),
            hand=dict(rot=0.08, w=8.5, h=3.25, d=7.5), toes=0, toe_len=1.0, splay=0.06)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# ============================================================== tail: fairly short and deep, carried clear of the ground
TAIL_W = [23.0, 20.0, 17.0, 14.5, 12.5, 10.5, 9.0, 7.5, 6.25, 5.0, 4.0, 3.25, 2.5]
TAIL_H = [24.0, 20.5, 17.5, 15.0, 12.75, 10.75, 9.0, 7.5, 6.25, 5.0, 4.0, 3.25, 2.5]
TAIL_L = [7.5, 7.0, 7.0, 6.5, 6.5, 6.0, 6.0, 5.5, 5.5, 5.0, 5.0, 4.5, 4.5]
TAIL_R = [-0.22, -0.06, -0.04, -0.03, -0.02, -0.01, 0.0, 0.0, 0.01, 0.01, 0.02, 0.02, 0.02]
Q.tail_chain((0, -5.0, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the OSTEODERMS: knobs down the back, plates on the flanks
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None, x=0.0):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, x) + lift
        scute(parent, f"knob{oi}", (x, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group)
        oi += 1


def flank_plates(parent, ys, zs, base, height, group=None, jitter=1.25):
    """Big low oval plates set into the hide of the flanks, tilted out to lie along the side (both sides)."""
    global oi
    p = BYNAME[parent]
    for y0 in ys:
        for zz in zs:
            z = zz + rng.uniform(-jitter, jitter)
            y = y0 + rng.uniform(-0.75, 0.75)
            for sx in (-1, 1):
                x = Q.surface_x(p, y, z) - 0.75
                if x <= 1.0:
                    continue
                b = q(base * rng.uniform(0.8, 1.2))
                scute(parent, f"plate{oi}", (sx * x, y, z), (rng.uniform(-0.1, 0.1), 0, -sx * (1.35 + rng.uniform(-0.15, 0.15))),
                      b, q(height * rng.uniform(0.8, 1.2)), group)
                oi += 1


dorsal_row("body", frange(-44, -4, 4.0), 3.0, 1.5, group="back")
dorsal_row("hips", frange(-6, 9, 3.5), 3.25, 1.75, group="back")
for n in range(1, NECK_N + 1, 2):
    s = max(0.5, 1.0 - (n - 1) * 0.06)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.5, -2.0, 4.5), 2.25 * s, 1.0 * s, 0.15, group="neck")
for n in range(1, 8):
    s = max(0.45, 1.0 - (n - 1) * 0.09)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.5), 2.5 * s, 1.25 * s, -0.15, group="tail")
# the flank plates: two loose rows down the body, one over the haunches
flank_plates("body", (-7.0, 2.0), frange(-34, -6, 6.5), 4.5, 1.75, group="flank")
flank_plates("hips", (-4.0,), frange(-4, 8, 6.0), 4.25, 1.75, group="flank")

EYES = [(sx * EYE_X, -2.25, -6.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.55)
_head = Q.world("head", (0, 0, -17.25))
_tip = Q.world(f"tail{len(TAIL_W)}", (0, 0, TAIL_L[-1] + 2.0))
_neck0 = Q.world("neck1")
print("dreadnoughtus: osteoderms", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -5.0, -6))[1], 1), "units",
      "| snout z", round(_head[2], 1), "y", round(24 - _head[1], 1),
      "| tail tip z", round(_tip[2], 1), "y", round(24 - _tip[1], 1),
      "| neck base z", round(_neck0[2], 1), "y", round(24 - _neck0[1], 1),
      "| hip y", round(24 - Q.world("hips")[1], 1), "z", round(Q.world("hips")[2], 1),
      "| back top", round(24 - Q.world("body", (0, -17, -20))[1], 1),
      "| shoulder y", round(24 - Q.world("leftUpperArm")[1], 1))
