"""Camarasaurus supremus / lentus - the "chambered lizard", the commonest sauropod of the Morrison Formation - geometry
on the shared QUADRUPED rig with the SAUROPOD layer (the Brachiosaurus' recipe, geometry_brachiosaurus.py; animated by
QuadrupedModel.java.tpl + client/model/SauropodAnimator).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.85).

A macronarian, built shorter, boxier and more compact than the diplodocids:
 - a short, deep, BOXY trunk on thick pillar legs; the fore legs nearly as long as the hind, so the back is almost
   level (a little higher at the shoulders)
 - a fairly short, thick neck (8 segments) carried UP at ~45 degrees - a mid-height browser, between the low Diplodocus
   and the tree-top Brachiosaurus
 - the HEAD: short, deep and blunt (a box), with a high DOMED snout - the huge bony nostril openings (the "chambers")
   in front of and above the eyes - and big SPOON-SHAPED teeth all along both jaws (for cropping tough plants)
 - a fairly short, thick tail held clear of the ground
 - a low ridge of rounded scales down the back; one big thumb claw on each fore foot"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short, deep, boxy; almost level
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -32.0, 16), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (12.0, 11.5, 11.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -10.5, 1.5), (5.5, 2.75, 8.5), n=4, m=2, clip=(-99, -9.0))  # sacral ridge

# the trunk pitches up a little toward the shoulders (the fore legs are a little longer)
body = part("body", "hips", (0, -1.5, -5), (-0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -14), (14.0, 15.0, 16.5), n=8, m=3)                  # the barrel: short and deep
ellipsoid(body, (0, 1.0, -29), (13.5, 15.0, 9.5), n=8, m=3)                   # chest / shoulders: square
cube(body, -11.0, -6.0, -34.0, 22.0, 15.0, 26.0)                              # the boxy flanks between them
ellipsoid(body, (0, -12.0, -20), (6.5, 4.0, 14.0), n=4, m=2, clip=(-99, -11))  # the line of the back
rib = part("ribcage", "body", (0, 11, -17), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (12.0, 6.0, 14.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: short, thick, carried up at ~45 degrees
NECK_N = 8
NECK_L = [6.75, 6.5, 6.25, 6.25, 6.0, 6.0, 5.75, 5.75]
NECK_W = [17.5, 15.5, 13.5, 12.0, 11.0, 10.25, 9.75, 9.5]
NECK_H = [19.5, 17.0, 15.0, 13.25, 12.0, 11.25, 10.75, 10.5]
NECK_R = [-0.66, -0.08, -0.04, 0.0, 0.03, 0.06, 0.09, 0.11]
prev, pv = "body", (0, -6.0, -36.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.32, -h_ * 0.42, -l_ - 0.5, w_ * 0.64, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.22, h_ * 0.16, -l_ + 0.75, w_ * 0.44, h_ * 0.32, l_ - 1.5)    # the deep throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: short, deep, boxy, the domed snout
head = part("head", f"neck{NECK_N}", pv, (0.78, 0, 0), field=True, region="head")
bevel(head, -5.0, -5.0, -6.5, 10.0, 9.5, 7.5)                                  # braincase
bevel(head, -4.75, -4.25, -12.5, 9.5, 9.25, 6.5, faces_full={"bottom": "mouth"})  # the deep face
bevel(head, -4.5, -3.0, -16.0, 9.0, 8.0, 4.0, faces_full={"bottom": "mouth"})  # the blunt, square muzzle
cube(head, -4.0, -2.25, -16.75, 8.0, 6.5, 1.0)                                 # its flat front
# the DOME: the high, rounded snout over the huge nostril openings (the "chambers"), in front of the eyes
bevel(head, -3.75, -8.0, -13.0, 7.5, 4.5, 7.0)
cube(head, -3.0, -9.0, -12.0, 6.0, 1.25, 5.0)
cube(head, -2.75, -6.0, -15.25, 5.5, 2.5, 2.75)                                # its slope down to the muzzle
EYE_X = 5.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.25, 0.75), -3.75, -7.75, 0.75, 2.25, 2.5, "eye")           # the eye, high and back
    cube(head, xo(-5.25, 1.0), -5.0, -8.5, 1.0, 1.0, 4.0)                        # brow over it
    cube(head, xo(-5.0, 0.75), 2.0, -15.75, 0.75, 1.5, 10.5, "lip")            # the lip line
    # the huge nostril openings: on the sides of the dome, above and in front of the eyes
    nn = part(f"nostril{LR}", "head", (sx * 4.0, -6.75, -11.0), field=True, region="head")
    cube(nn, -0.5, -1.25, -2.0, 1.0, 2.5, 4.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -6.0, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.5, 3.0, "lid")
    # big SPOON-SHAPED teeth all along the upper jaw
    for k in range(6):
        cube(head, sx * 3.9 - 0.5, 4.75, -15.5 + k * 1.5, 1.0, 1.25, 1.25, "tooth")
for k in range(4):
    cube(head, -2.6 + k * 1.4, 4.75, -16.25, 1.0, 1.25, 1.0, "tooth")

jaw = part("jaw", "head", (0, 4.75, -4.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -4.5, 0.25, -11.5, 9.0, 2.0, 10.5, "skin", {"top": "mouth"})
bevel(jaw, -4.25, 1.5, -11.25, 8.5, 3.5, 10.5)                                # the deep lower jaw
cube(jaw, -4.75, -0.75, -2.0, 9.5, 5.0, 3.25)                                 # jaw muscles
for sx in (-1, 1):
    for k in range(5):
        cube(jaw, sx * 3.5 - 0.5, -1.25, -11.0 + k * 1.6, 1.0, 1.5, 1.25, "tooth")
for k in range(3):
    cube(jaw, -2.0 + k * 1.5, -1.25, -11.25, 1.0, 1.5, 1.0, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.5, -0.25, -8.5, 5.0, 1.0, 8.5, "tongue")

# ============================================================== legs: thick pillars, the fore legs a little longer
Q.hind_legs(hip=(9.5, 1.0, 1.0),
            thigh=dict(len=15.5, rot=-0.04, r=(6.75, 9.75, 7.75)),
            shin=dict(len=11.0, rot=0.10, r=(5.0, 7.0, 5.25)),
            meta=dict(len=4.0, rot=-0.06, r=(4.5, 2.75, 4.5)),
            foot=dict(rot=0.0, w=10.0, h=3.0, d=9.0), toes=3, toe_len=2.5, hoof=False)
Q.fore_legs(shoulder=(11.0, 8.0, -30.0),
            upper=dict(len=16.5, rot=0.36, r=(5.75, 9.5, 6.5)),
            fore=dict(len=15.0, rot=-0.52, r=(4.5, 8.5, 4.75)),
            hand=dict(rot=0.16, w=7.5, h=3.0, d=7.0), toes=1, toe_len=1.75, splay=0.04)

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

# ============================================================== tail: fairly short, thick, held clear of the ground
TAIL_W = [17, 14.5, 12.0, 10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.25]
TAIL_H = [17, 14.5, 12.0, 10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.25]
TAIL_L = [7.5, 7.0, 6.5, 6.0, 5.75, 5.5, 5.25, 5.0, 4.75, 4.5, 4.5]
TAIL_R = [-0.30, -0.06, -0.03, 0.0, 0.02, 0.03, 0.04, 0.04, 0.05, 0.05, 0.05]
Q.tail_chain((0, -4.0, 10.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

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


dorsal_row("body", frange(-32, -4, 4.0), 2.75, 1.5, group="back")
dorsal_row("hips", frange(-6, 8, 4.0), 2.75, 1.5, group="back")
for n in range(1, NECK_N + 1):
    s = max(0.5, 1.0 - (n - 1) * 0.07)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 4.0), 2.25 * s, 1.25 * s, 0.15, group="neck")
for n in range(1, 6):
    s = max(0.5, 1.0 - (n - 1) * 0.12)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.5), 2.25 * s, 1.25 * s, -0.2, group="tail")

EYES = [(sx * EYE_X, -2.75, -6.5) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.6)
_B = 16.0 / 1.85          # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
print("camarasaurus: knobs", oi, "rig", RIG,
      "| head top", round(24 - _pt("head", (0, -9, -9))[1], 1), "units",
      "| snout z", round(_pt("head", (0, 0, -16.75))[2], 1), "| tail tip z", round(_pt("tail11", (0, 0, 4.5))[2], 1))
_hc = _pt("head", (0, -1, -9))
_nb = _pt("neck1", (0, -6, 0))
_hp = _pt("hips")
_tb = _pt("tail1")
_tt = _pt("tail11", (0, 0, 4.5))
print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | "
      "tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f" % (
          -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B,
          -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
          (_tt[2] - _pt("head", (0, 0, -16.75))[2]) / _B))
