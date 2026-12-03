"""Apatosaurus louisae / ajax - the "deceptive lizard" (Jurassic World's Gyrosphere-valley sauropod) - geometry on the
shared QUADRUPED rig with the SAUROPOD layer (the Brachiosaurus' recipe, geometry_brachiosaurus.py; animated by
QuadrupedModel.java.tpl + client/model/SauropodAnimator).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.85).

A diplodocid, built quite unlike the Brachiosaurus:
 - HIND legs longer than the fore legs: the back is highest over the hips and slopes DOWN to the shoulders
 - a massive, barrel-deep body on thick pillar legs (one of the heaviest sauropods for its length)
 - THE NECK: enormously broad and deep - triangular in section, with the cervical ribs slung low along each side -
   carried out in front, only a little above the level of the back (it grazes low-to-mid height; it can't reach the
   tree tops like a Brachiosaurus)
 - a long, low, horse-like head with the nostrils high and back between the eyes, peg teeth only at the front
 - a long tail that thins out into a WHIP (the "sonic" tail crack), the tip trailing low
 - a double row of low bumps over the neck (its split neural spines) and a row of rounded scales down the back"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: highest over the hips, a deep heavy barrel
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -38.0, 22), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (13.5, 13.0, 12.5), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -12.0, 1.5), (6.0, 2.5, 10.0), n=4, m=2, clip=(-99, -10.5))  # the sacral hump (the highest point)
ellipsoid(hips, (0, -9.0, -8.0), (9.0, 4.0, 8.0), n=4, m=2)                    # bridging the back to the trunk

# the trunk pitches DOWN toward the lower shoulders (the hind legs are longer)
body = part("body", "hips", (0, -1.0, -6), (0.09, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.0, -18), (15.5, 16.5, 21.0), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 2.0, -37), (14.0, 15.0, 10.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -12.5, -16), (7.0, 4.0, 18.0), n=4, m=2, clip=(-99, -12))  # the ridge of the back
rib = part("ribcage", "body", (0, 13, -20), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (13.5, 6.0, 17.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: 8 broad, deep segments, carried out in front
NECK_N = 8
NECK_L = [7.75, 7.5, 7.25, 7.25, 7.0, 7.0, 6.75, 6.75]
NECK_W = [22.0, 19.5, 17.5, 16.0, 14.5, 13.0, 11.5, 10.0]
NECK_H = [23.0, 20.0, 18.0, 16.25, 14.75, 13.25, 11.75, 10.25]
NECK_R = [-0.44, -0.08, -0.03, 0.0, 0.02, 0.03, 0.04, 0.05]
prev, pv = "body", (0, -4.0, -45.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    # the upper neck: rounded
    ellipsoid(n, (0, -h_ * 0.08, -l_ / 2), (w_ * 0.42, h_ * 0.42, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.28, -h_ * 0.45, -l_ - 0.5, w_ * 0.56, h_ * 0.7, l_ + 1.0)
    # the cervical ribs slung low along each side: the neck is broadest at the bottom (triangular in section)
    for sx in (-1, 1):
        x0 = (w_ * 0.12) if sx > 0 else -(w_ * 0.12) - w_ * 0.38
        cube(n, x0, h_ * 0.02, -l_ - 0.25, w_ * 0.38, h_ * 0.4, l_ + 0.5)
    cube(n, -w_ * 0.22, h_ * 0.25, -l_ + 0.5, w_ * 0.44, h_ * 0.25, l_ - 1.0)      # the throat between them
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: long, low and horse-like
head = part("head", f"neck{NECK_N}", pv, (0.62, 0, 0), field=True, region="head")
bevel(head, -4.25, -4.75, -6.5, 8.5, 8.75, 7.5)                                # braincase
bevel(head, -3.75, -3.75, -13.0, 7.5, 7.25, 7.5, faces_full={"bottom": "mouth"})  # the long face
bevel(head, -4.0, -2.5, -19.0, 8.0, 6.0, 6.5, faces_full={"bottom": "mouth"})  # the square muzzle
cube(head, -3.5, -1.75, -19.75, 7.0, 5.0, 1.0)                                 # its blunt front
cube(head, -2.5, -5.0, -10.5, 5.0, 1.5, 5.0)                                  # the brow ridge between the eyes
EYE_X = 4.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.75, 0.75), -3.25, -8.0, 0.75, 2.0, 2.5, "eye")             # the eye, high and back
    cube(head, xo(-4.75, 1.0), -4.5, -8.75, 1.0, 1.0, 4.0)                       # brow over it
    cube(head, xo(-4.5, 0.75), 1.75, -18.5, 0.75, 1.25, 11.0, "lip")            # the lip line
    # the nostrils: high on the head, between and in front of the eyes (a diplodocid's)
    nn = part(f"nostril{LR}", "head", (sx * 1.5, -4.0, -12.0), field=True, region="head")
    cube(nn, -0.5, 0.0, -1.25, 1.0, 0.5, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -5.5, -6.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")
# pencil-like peg teeth, only across the front of the mouth
for k in range(6):
    cube(head, -3.25 + k * 1.15, 3.25, -19.5, 0.75, 1.0, 0.75, "tooth")
for sx in (-1, 1):
    for k in range(2):
        cube(head, sx * 3.0 - 0.375, 3.25, -18.5 + k * 1.25, 0.75, 1.0, 0.75, "tooth")

jaw = part("jaw", "head", (0, 3.25, -4.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.5, 0.25, -14.75, 7.0, 2.0, 14.0, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 1.25, -14.5, 6.5, 2.75, 14.0)
cube(jaw, -3.75, -0.5, -2.0, 7.5, 4.0, 3.0)                                   # jaw muscles
for k in range(6):
    cube(jaw, -2.75 + k * 1.1, -0.5, -14.5, 0.75, 1.0, 0.75, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.0, -0.25, -11.0, 4.0, 1.0, 11.0, "tongue")

# ============================================================== legs: tall thick pillars behind, shorter in front
Q.hind_legs(hip=(10.0, 1.0, 1.0),
            thigh=dict(len=19.0, rot=-0.03, r=(7.25, 10.5, 8.25)),
            shin=dict(len=12.5, rot=0.08, r=(5.25, 7.25, 5.5)),
            meta=dict(len=4.0, rot=-0.05, r=(4.75, 2.75, 4.75)),
            foot=dict(rot=0.0, w=10.5, h=3.0, d=9.5), toes=3, toe_len=2.75, hoof=False)
Q.fore_legs(shoulder=(11.5, 9.0, -37.0),
            upper=dict(len=15.5, rot=0.32, r=(5.75, 9.0, 6.5)),
            fore=dict(len=14.0, rot=-0.42, r=(4.5, 8.0, 4.75)),
            hand=dict(rot=0.10, w=7.5, h=3.0, d=7.0), toes=1, toe_len=1.75, splay=0.05)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the big thumb claw of each fore foot, pointing in and back
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.75, 0.75, -2.5), (0.2, 0, sx * 0.5), region="foot")
    taper(th, [1.75, 1.25, 0.5], [1.25, 1.0, 0.75], "claw")

# ============================================================== tail: long, thinning into the WHIP; the tip trails low
TAIL_W = [20, 17, 14.5, 12.5, 10.5, 9.0, 7.5, 6.0, 4.75, 3.75, 3.0, 2.25, 1.75, 1.5, 1.25, 1.0]
TAIL_H = [21, 17.5, 15, 12.5, 10.5, 9.0, 7.25, 5.75, 4.5, 3.5, 2.75, 2.25, 1.75, 1.5, 1.25, 1.0]
TAIL_L = [7.0, 6.5, 6.0, 5.5, 5.0, 4.75, 4.5, 4.25, 4.5, 4.5, 4.25, 4.25, 4.0, 4.0, 4.0, 4.0]
TAIL_R = [-0.20, -0.07, -0.06, -0.05, -0.04, -0.03, -0.03, -0.02, -0.01, 0.0, 0.01, 0.01, 0.02, 0.02, 0.03, 0.03]
Q.tail_chain((0, -5.0, 11.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: the split neural spines of the neck, knobs down the back
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None, x=0.0):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, x) + lift
        scute(parent, f"knob{oi}", (x, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group)
        oi += 1


dorsal_row("body", frange(-40, -4, 4.0), 2.75, 1.5, group="back")
dorsal_row("hips", frange(-6, 8, 3.5), 3.0, 1.75, group="back")
for n in range(1, NECK_N + 1):                       # a DOUBLE row over the neck (the bifid neural spines)
    s = max(0.5, 1.0 - (n - 1) * 0.07)
    for sx in (-1, 1):
        dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.5, -2.0, 4.5), 2.0 * s, 1.0 * s, 0.15, group="neck", x=sx * 2.0 * s)
for n in range(1, 8):
    s = max(0.45, 1.0 - (n - 1) * 0.1)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.25), 2.0 * s, 1.25 * s, -0.2, group="tail")

EYES = [(sx * EYE_X, -2.25, -6.75) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.6)
print("apatosaurus: knobs", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -4.75, -6))[1], 1), "units",
      "| neck base top", round(24 - Q.world("neck1", (0, -11, 0))[1], 1),
      "| hip top", round(24 - Q.world("hips", (0, -13, 2))[1], 1),
      "| snout z", round(Q.world("head", (0, 0, -19.75))[2], 1),
      "| tail tip z", round(Q.world("tail16", (0, 0, 6.0))[2], 1), "y", round(24 - Q.world("tail16", (0, 0, 6.0))[1], 1))
