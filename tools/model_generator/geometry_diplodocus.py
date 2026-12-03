"""Diplodocus carnegii / hallorum - geometry on the shared QUADRUPED rig with the SAUROPOD layer (the Brachiosaurus'
recipe: quadruped_rig.py, QuadrupedModel.java.tpl + client/model/SauropodAnimator; the whip crack, the neck sweep and
the tripod pose are laid on top by DiplodocusRenderer.Posed).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.85).

One of the longest dinosaurs - ~26 blocks from the nose to the tip of the tail at the true scale - and built nothing
like the Brachiosaurus:
 - HIND legs longer than the fore legs: the back is highest over the hips and slopes DOWN to the shoulders
 - a short, slender, narrow trunk (a "lightweight": far lighter than an Apatosaurus of its length)
 - a long neck (9 segments) carried out nearly level, sweeping a wide arc low over the ground
 - a long, low, horse-like head: the nostrils set far back on top of the skull between the eyes, a broad square
   muzzle with a row of slender PEG TEETH at the very front of the jaws only (it raked the leaves off branches)
 - an immense tail (18 segments, over half its length): deep at the base, then tapering to a thin WHIPLASH - the
   last third is little more than a cord
 - a row of pointed keratinous spines down the midline of the neck, back and tail (Czerkas' skin impressions)
 - pillar legs: three claws on each hind foot, one big THUMB CLAW on each fore foot (its weapon when it rears)"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short and slender, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -30.0, 14), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (10.0, 10.5, 11.0), n=8, m=3)                   # pelvis & haunches
ellipsoid(hips, (0, -10.0, 1.0), (4.0, 2.5, 8.5), n=4, m=2, clip=(-99, -8.5))   # the high sacral ridge

# the trunk slopes DOWN toward the lower shoulders (the hind legs are longer)
body = part("body", "hips", (0, -1.0, -6), (0.12, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -13), (10.0, 11.5, 15.5), n=8, m=3)                    # the barrel (narrow, deep)
ellipsoid(body, (0, 1.0, -28), (9.0, 10.5, 8.5), n=8, m=3)                      # chest / shoulders
rib = part("ribcage", "body", (0, 9, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (8.5, 5.0, 12.5), n=5, m=3, clip=(-2, 99))          # belly (it breathes)

# ============================================================== the NECK: 9 segments, carried out nearly level
NECK_N = 9
NECK_L = [8.0, 7.75, 7.5, 7.5, 7.25, 7.25, 7.0, 7.0, 6.75]
NECK_W = [13.0, 11.0, 9.75, 8.75, 8.0, 7.25, 6.75, 6.25, 5.75]
NECK_H = [15.0, 12.5, 10.75, 9.5, 8.5, 7.75, 7.0, 6.5, 6.0]
NECK_R = [-0.30, -0.06, -0.02, 0.0, 0.0, 0.02, 0.03, 0.04, 0.05]
prev, pv = "body", (0, -2.5, -34.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.18, h_ * 0.18, -l_ + 0.75, w_ * 0.36, h_ * 0.28, l_ - 1.5)    # the throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: long, low and horse-like
head = part("head", f"neck{NECK_N}", pv, (0.42, 0, 0), field=True, region="head")
bevel(head, -3.75, -3.75, -6.0, 7.5, 7.0, 6.5)                                  # braincase
bevel(head, -3.25, -2.75, -11.5, 6.5, 5.75, 6.5, faces_full={"bottom": "mouth"})  # the long face
bevel(head, -3.5, -1.75, -16.0, 7.0, 4.75, 5.0, faces_full={"bottom": "mouth"})   # the broad, square muzzle
cube(head, -3.25, -1.0, -16.5, 6.5, 3.75, 0.75)                                 # its blunt front
cube(head, -2.0, -4.5, -11.0, 4.0, 1.5, 7.5)                                    # the bridge of the snout
EYE_X = 4.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.0, 0.75), -2.75, -6.5, 0.75, 2.0, 2.25, "eye")             # the eye, high and back
    cube(head, xo(-4.0, 1.0), -4.0, -7.25, 1.0, 1.0, 3.75)                       # brow over it
    cube(head, xo(-3.75, 0.75), 1.75, -15.5, 0.75, 1.0, 9.0, "lip")             # the lip line
    # the nostrils: set far BACK on top of the skull, between and in front of the eyes
    nn = part(f"nostril{LR}", "head", (sx * 1.25, -4.5, -7.75), field=True, region="head")
    cube(nn, -0.75, -0.5, -1.25, 1.5, 1.0, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -4.75, -5.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 2.0, 2.5, "lid")
    # the PEG TEETH: slender pencils, only at the very front of the jaw, round the corners of the muzzle
    for k in range(2):
        cube(head, sx * 2.6 - 0.25, 3.0, -15.75 + k * 1.0, 0.5, 1.25, 0.5, "tooth")
for k in range(5):
    cube(head, -2.0 + k * 0.875, 3.0, -16.25, 0.5, 1.25, 0.5, "tooth")

jaw = part("jaw", "head", (0, 3.0, -3.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.25, -12.75, 6.5, 1.75, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 1.25, -12.5, 6.0, 2.75, 11.75)
cube(jaw, -3.5, -0.5, -2.0, 7.0, 3.75, 2.75)                                    # jaw muscles
for k in range(5):
    cube(jaw, -2.0 + k * 0.875, -0.75, -12.5, 0.5, 1.25, 0.5, "tooth")
for sx in (-1, 1):
    cube(jaw, sx * 2.6 - 0.25, -0.75, -11.75, 0.5, 1.25, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.25, -9.0, 3.5, 1.0, 9.0, "tongue")

# ============================================================== legs: long pillars behind, shorter columns in front
Q.hind_legs(hip=(7.5, 1.0, 1.5),
            thigh=dict(len=15.0, rot=-0.05, r=(5.25, 8.75, 6.5)),
            shin=dict(len=11.0, rot=0.10, r=(3.75, 6.25, 4.25)),
            meta=dict(len=3.5, rot=-0.05, r=(3.5, 2.25, 3.5)),
            foot=dict(rot=0.0, w=8.0, h=2.75, d=8.0), toes=3, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(8.0, 6.5, -28.0),
            upper=dict(len=12.5, rot=0.30, r=(4.25, 7.0, 5.0)),
            fore=dict(len=11.0, rot=-0.42, r=(3.25, 6.0, 3.5)),
            hand=dict(rot=0.12, w=5.75, h=2.75, d=5.25), toes=1, toe_len=1.25, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the THUMB CLAW of each fore foot: big, curved, pointing in and back (what it strikes with, reared up)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.0, 0.5, -2.0), (0.35, 0, sx * 0.55), region="foot")
    taper(th, [1.5, 1.0, 0.75, 0.5], [1.25, 1.0, 1.0, 0.75], "claw")

# ============================================================== the tail: deep at the base, then a long WHIPLASH
TAIL_W = [13.0, 11.5, 10.0, 8.75, 7.5, 6.5, 5.5, 4.75, 4.0, 3.25, 2.75, 2.25, 1.75, 1.5, 1.25, 1.0, 0.75, 0.5]
TAIL_H = [14.0, 12.0, 10.25, 8.75, 7.5, 6.25, 5.25, 4.5, 3.75, 3.0, 2.5, 2.0, 1.75, 1.5, 1.25, 1.0, 0.75, 0.5]
TAIL_L = [8.5, 8.5, 8.0, 8.0, 7.5, 7.5, 7.0, 7.0, 7.0, 6.75, 6.75, 6.5, 6.5, 6.5, 6.25, 6.25, 6.0, 6.0]
TAIL_R = [-0.22, -0.05, -0.03, -0.01, 0.0, 0.01, 0.02, 0.02, 0.03, 0.03, 0.03, 0.04, 0.04, 0.04, 0.04, 0.04, 0.03, 0.03]
prev, tpv = "hips", (0, -3.5, 10.0)
for i in range(len(TAIL_W)):
    nm = f"tail{i + 1}"
    t = part(nm, prev, tpv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_, l_ = TAIL_W[i], TAIL_H[i], TAIL_L[i]
    if w_ > 6:
        ellipsoid(t, (0, 0, l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, l_ + 0.75)
    elif w_ >= 2.5:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, l_ + 1.25)
    else:                                         # the lash: a cord, each piece overlapping the next
        cube(t, -w_ / 2, -h_ / 2, -0.5, w_, h_, l_ + 0.75)
    prev, tpv = nm, (0, 0, l_ - 0.25)
# the very tip of the lash: a fine thread
tip = BYNAME[f"tail{len(TAIL_W)}"]
cube(tip, -0.125, -0.125, TAIL_L[-1], 0.25, 0.25, 3.0)

# ============================================================== skin: the row of pointed keratin spines down the midline
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.15, 0.15)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"spine{oi}", (0.0, y, z), (tilt + rng.uniform(-0.05, 0.05), 0, 0), q(base), q(height * rng.uniform(0.9, 1.1)), group)
        oi += 1


for n in range(1, NECK_N + 1):
    s = max(0.45, 1.0 - (n - 1) * 0.07)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 3.5), 1.75 * s, 2.0 * s, 0.35, group="neck")
dorsal_row("body", frange(-34, -2, 3.5), 2.0, 2.25, 0.2, group="back")
dorsal_row("hips", frange(-6, 9, 3.5), 2.25, 2.75, 0.0, group="back")
for n in range(1, 11):
    s = max(0.35, 1.0 - (n - 1) * 0.08)
    dorsal_row(f"tail{n}", frange(1.25, TAIL_L[n - 1] - 1.0, 3.0), 2.25 * s, 3.0 * s, -0.3, group="tail")

EYES = [(sx * EYE_X, -1.75, -5.5) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)
_tip = Q.world(f"tail{len(TAIL_W)}", (0, 0, TAIL_L[-1] + 3.0))
_head = Q.world("head", (0, 0, -16.5))
print("diplodocus: spines", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -4.5, -8))[1], 1), "units",
      "| snout z", round(_head[2], 1), "y", round(24 - _head[1], 1), "| tail tip z", round(_tip[2], 1), "y", round(24 - _tip[1], 1),
      "| hip y", round(24 - Q.world("hips")[1], 1), "| shoulder y", round(24 - Q.world("leftUpperArm")[1], 1))
