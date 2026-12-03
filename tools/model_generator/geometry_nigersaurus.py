"""Nigersaurus taqueti - the "Mesozoic cow" / "vacuum-cleaner" rebbachisaurid of the Elrhaz Formation (Early Cretaceous,
Niger) - geometry on the shared QUADRUPED rig with the SAUROPOD layer (the Brachiosaurus' recipe; animated by
QuadrupedModel.java.tpl + client/model/SauropodAnimator; the mowing sweep of the head is laid on top by
NigersaurusRenderer.Posed).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (the renderer's model scale is 1.0: true scale).

A small sauropod (~9 blocks from the muzzle to the tail tip, the hips ~2 blocks up) built for mowing the ground:
 - the HEAD carried DOWN, the muzzle a hand's breadth over the ground (its inner ear says the snout pointed down):
   a small, light, delicate skull ending in a straight, flat, extremely WIDE square muzzle - wider than the skull
   behind it - with a comb of tiny teeth right across the front of both jaws (500+ in its tooth batteries); the
   nostrils long and set back on top of the snout, the eyes high and far back
 - a short, fairly slender neck (7 segments) sloping DOWN from the shoulders: it can't raise its head high at all
 - a light, slender trunk (air-filled bones) with a ridge of tall spines down the back (the rebbachisaurid
   hump), the hind legs longer than the fore legs: the back is highest over the hips
 - a moderately long tail tapering to a thin whip, held level
 - pillar legs: three claws on each hind foot, one small thumb claw on each fore foot"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: light and slender, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -30.0, 13), field=True, region="body")
ellipsoid(hips, (0, -0.5, 1.5), (8.5, 9.0, 9.5), n=8, m=3)                     # pelvis & haunches
ellipsoid(hips, (0, -8.0, 0.0), (2.75, 2.5, 8.5), n=4, m=2, clip=(-99, -7.0))    # the high sacral spines

# the trunk slopes DOWN toward the lower shoulders (the hind legs are longer)
body = part("body", "hips", (0, -0.5, -5), (0.14, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -12), (8.5, 9.5, 13.0), n=8, m=3)                     # the barrel (narrow, light)
ellipsoid(body, (0, 1.5, -25), (7.75, 8.75, 7.5), n=8, m=3)                    # chest / shoulders
ellipsoid(body, (0, -8.0, -14), (2.75, 3.25, 13.0), n=4, m=2, clip=(-99, -6.5)) # the ridge of tall spines down the back
rib = part("ribcage", "body", (0, 7.5, -14), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (7.25, 4.25, 10.5), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: short, sloping DOWN from the shoulders
NECK_N = 7
NECK_L = [6.5, 6.25, 6.25, 6.0, 6.0, 5.75, 5.5]
NECK_W = [10.5, 9.0, 7.75, 6.75, 6.0, 5.5, 5.0]
NECK_H = [12.0, 10.0, 8.5, 7.25, 6.5, 6.0, 5.5]
NECK_R = [0.02, 0.03, 0.03, 0.02, 0.0, -0.02, -0.04]
prev, pv = "body", (0, -1.0, -30.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.18, h_ * 0.18, -l_ + 0.75, w_ * 0.36, h_ * 0.28, l_ - 1.5)    # the throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: small and light, the snout pointing DOWN,
# a straight, flat, extremely wide muzzle (the "vacuum cleaner")
head = part("head", f"neck{NECK_N}", pv, (1.02, 0, 0), field=True, region="head")
bevel(head, -3.0, -3.25, -5.0, 6.0, 6.0, 5.5)                                   # braincase (small)
bevel(head, -2.75, -2.5, -9.5, 5.5, 4.75, 5.0, faces_full={"bottom": "mouth"})  # the slender face
bevel(head, -4.0, -2.0, -12.5, 8.0, 4.0, 3.5, faces_full={"bottom": "mouth"})   # it flares out...
# ...into the MUZZLE: straight across, much wider than the skull, flat in front (the tooth row runs right across it)
bevel(head, -6.5, -1.75, -15.0, 13.0, 3.75, 3.25, faces_full={"bottom": "mouth"})
cube(head, -6.25, -1.25, -15.5, 12.5, 2.75, 0.75)                                # its flat front edge
cube(head, -1.5, -3.5, -12.0, 3.0, 1.25, 7.0)                                    # the narrow bridge of the snout
EYE_X = 3.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.0, 0.75), -2.25, -4.75, 0.75, 1.75, 2.0, "eye")            # the eye, high and far back
    cube(head, xo(-3.0, 1.0), -3.5, -5.25, 1.0, 1.0, 3.0)                        # brow over it
    cube(head, xo(-6.25, 0.75), 1.25, -14.75, 0.75, 0.75, 2.75, "lip")          # the corner of the wide mouth
    cube(head, xo(-2.75, 0.75), 1.5, -9.25, 0.75, 0.75, 4.25, "lip")             # the lip line along the face
    # the nostrils: long slits set BACK on top of the snout
    nn = part(f"nostril{LR}", "head", (sx * 1.0, -3.5, -8.0), field=True, region="head")
    cube(nn, -0.375, -0.5, -1.5, 0.75, 0.75, 3.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.4), -3.75, -3.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.0, 1.0, 1.75, 2.0, "lid")
# the comb of tiny teeth right across the front of the upper jaw (the tooth batteries behind them: 500+ teeth)
for k in range(16):
    cube(head, -5.9 + k * 0.76, 1.75, -15.25, 0.5, 1.25, 0.5, "tooth")

jaw = part("jaw", "head", (0, 2.0, -3.0), (0.03, 0, 0), field=True, region="head")
cube(jaw, -2.5, 0.25, -6.75, 5.0, 1.5, 6.5, "skin", {"top": "mouth"})          # the slender rami...
bevel(jaw, -2.25, 1.0, -7.0, 4.5, 1.75, 7.0)
cube(jaw, -3.0, -0.5, -1.75, 6.0, 2.75, 2.25)                                   # jaw muscles (small: it didn't chew)
# ...and the broad, straight front of the lower jaw under the muzzle
cube(jaw, -6.25, 0.25, -12.0, 12.5, 1.5, 3.0, "skin", {"top": "mouth"})
bevel(jaw, -6.0, 0.75, -12.25, 12.0, 1.75, 3.25)
cube(jaw, -4.0, 0.5, -9.25, 8.0, 1.5, 2.75)
for k in range(15):
    cube(jaw, -5.6 + k * 0.78, -0.75, -12.0, 0.5, 1.25, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.0, -0.25, -9.0, 4.0, 0.75, 8.5, "tongue")

# ============================================================== legs: longer pillars behind, short columns in front
Q.hind_legs(hip=(6.5, 0.5, 1.0),
            thigh=dict(len=14.0, rot=-0.05, r=(4.25, 7.5, 5.25)),
            shin=dict(len=11.0, rot=0.10, r=(3.0, 5.5, 3.5)),
            meta=dict(len=3.0, rot=-0.05, r=(2.75, 2.0, 2.75)),
            foot=dict(rot=0.0, w=6.5, h=2.25, d=6.5), toes=3, toe_len=2.0, hoof=False)
Q.fore_legs(shoulder=(6.75, 5.0, -25.0),
            upper=dict(len=10.5, rot=0.28, r=(3.5, 5.5, 4.0)),
            fore=dict(len=8.5, rot=-0.40, r=(2.75, 4.75, 3.0)),
            hand=dict(rot=0.12, w=4.75, h=2.25, d=4.25), toes=1, toe_len=1.0, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# a small thumb claw on each fore foot
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 1.5, 0.5, -1.5), (0.3, 0, sx * 0.5), region="foot")
    taper(th, [1.0, 0.75, 0.5], [1.0, 0.75, 0.5], "claw")

# ============================================================== the tail: moderately long, tapering to a thin whip
TAIL_W = [10.5, 9.0, 7.75, 6.5, 5.5, 4.75, 4.0, 3.25, 2.75, 2.25, 1.75, 1.5, 1.25]
TAIL_H = [11.0, 9.25, 7.75, 6.5, 5.5, 4.5, 3.75, 3.0, 2.5, 2.0, 1.75, 1.5, 1.25]
TAIL_L = [6.0, 5.75, 5.5, 5.5, 5.25, 5.25, 5.0, 5.0, 4.75, 4.75, 4.5, 4.5, 4.5]
TAIL_R = [-0.16, -0.04, -0.02, 0.0, 0.01, 0.02, 0.02, 0.03, 0.03, 0.03, 0.03, 0.03, 0.03]
Q.tail_chain((0, -3.0, 9.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: the row of low spines down the midline
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.15, 0.15)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.05, 0.05), 0, 0), q(base), q(height * rng.uniform(0.9, 1.1)), group)
        oi += 1


for n in range(1, NECK_N + 1):
    s = max(0.5, 1.0 - (n - 1) * 0.08)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 3.0), 1.5 * s, 1.25 * s, 0.25, group="neck")
dorsal_row("body", frange(-28, -2, 3.0), 1.75, 1.75, 0.15, group="back")
dorsal_row("hips", frange(-5, 8, 3.0), 2.0, 2.0, 0.0, group="back")
for n in range(1, 8):
    s = max(0.4, 1.0 - (n - 1) * 0.1)
    dorsal_row(f"tail{n}", frange(1.25, TAIL_L[n - 1] - 1.0, 2.75), 1.75 * s, 1.75 * s, -0.25, group="tail")

EYES = [(sx * EYE_X, -1.5, -4.0) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.1)
_B = 16.0 / 1.0          # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
_hc = _pt("head", (0, 0, -8))
_mz = _pt("head", (0, 0, -15.5))
_nb = _pt("neck1", (0, -4, 0))
_hp = _pt("hips")
_tb = _pt("tail1")
_tt = _pt(f"tail{len(TAIL_W)}", (0, 0, TAIL_L[-1] + 2.0))
print("nigersaurus: knobs", oi, "rig", RIG)
print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | muzzle f %.2f u %.2f | neck base f %.2f u %.2f | "
      "hip f %.2f u %.2f | tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f | back top u %.2f" % (
          -_hc[2] / _B, (24 - _hc[1]) / _B, -_mz[2] / _B, (24 - _mz[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B,
          -_hp[2] / _B, (24 - _hp[1]) / _B, -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
          (_tt[2] - _mz[2]) / _B, (24 - _pt("hips", (0, -11.5, 0))[1]) / _B))
