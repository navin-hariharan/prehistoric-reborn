"""Lambeosaurus lambei - geometry on the shared HADROSAUR rig (hadrosaur_rig.py, on top of quadruped_rig.py; animated
by HadrosaurModel.java.tpl). Minecraft model space: y down, front = -z, 1 unit = 1/16 block.

"Lambe's lizard" of the Dinosaur Park Formation (Alberta, ~76 Ma) - the biggest of the crested duck-bills in the mod
(~9.5 m for L. lambei, L. magnicristatus larger), as in the skeletons (with skin impressions):
 - the CREST: the HATCHET - a tall, hollow, squarish blade of the premaxillae and nasals rising over the snout and in
   front of the eyes, leaning a little forward (the axe head), and a solid bony SPUR running back and up from its
   rear (the handle) past the back of the skull. crest1 is the blade (vertical slabs, as the Corythosaurus' helmet),
   crest2 the spur. Its nasal passages loop through the blade: the resonating chamber of its call.
 - a longer, lower skull than the Corythosaurus', a broader duck BILL (keratin), the cheeks holding the dental batteries
 - an S-curved neck; a deep body, highest over the hips (tall neural spines), sloping to the shoulders
 - long, powerful hind legs with three hoofed toes; slender fore legs a little over half as long, ending in a
   hoof-like "mitten" - it walks on all fours, runs on two and stands up on two to keep watch
 - a long, deep tail held out straight by ossified tendons
 - pebbly, non-overlapping scales with low ridges of larger ones"""

import hadrosaur_rig as H
from hadrosaur_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = H.PARTS, H.BYNAME

# ============================================================== trunk: deep, tall-spined, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -47.0, 10), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.0), (11.5, 12.5, 13.0), n=8, m=3)                  # pelvis & thighs' muscle
ellipsoid(hips, (0, -12.5, 0.0), (5.5, 5.0, 12.5), n=4, m=2, clip=(-99, -10))  # the tall sacral spines

body = part("body", "hips", (0, -1.0, -9), (0.13, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -13), (12.5, 13.5, 15.5), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 3.5, -28), (10.5, 11.5, 9.0), n=8, m=3)                   # chest / shoulders
ellipsoid(body, (0, -11.0, -11), (5.25, 4.5, 15.5), n=4, m=2, clip=(-99, -9))  # the tall dorsal ridge (neural spines)
rib = part("ribcage", "body", (0, 10, -15), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (11.0, 5.5, 14.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: S-curved, rising from the chest
neck1 = part("neck1", "body", (0, -1.0, -34), (-0.75, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -4.5), (7.25, 8.25, 6.5), n=8, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0, -9.0), (-0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.0), (6.0, 6.75, 5.5), n=7, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0, -8.0), (0.25, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.5), (5.25, 6.0, 5.0), n=5, m=3, axis="z")

# ============================================================== head: the long, low skull, the broad bill, the hatchet
head = part("head", "neck3", (0, 0.5, -6.0), (0.75, 0, 0), field=True, region="head")
bevel(head, -5.0, -6.0, -9.0, 10, 11, 11)                                       # cranium & jaw muscles
bevel(head, -4.25, -5.0, -17.5, 8.5, 9.5, 9.5, faces_full={"bottom": "mouth"})   # the face (dental batteries)
bevel(head, -3.5, -3.75, -23.0, 7.0, 6.75, 6.5, faces_full={"bottom": "mouth"})   # the snout, narrowing
H.duck_bill(head, -23.0, 6.0, 5.75, 7.25, 4.25, -3.0)                            # the broad upper bill
EYE_X = 4.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.25, 1.5), -5.75, -8.5, 1.5, 1.75, 4.5)                      # brow over the eye
    cube(head, xo(-EYE_X, 0.5), -4.0, -7.75, 0.5, 2.0, 2.5, "eye")               # the eye
    cube(head, xo(-5.0, 1.0), 1.0, -15.5, 1.0, 2.0, 11.5)                        # the cheek (over the tooth rows)
    n = part(f"nostril{LR}", "head", (sx * 2.4, -0.75, -26.0), field=True, region="head")
    cube(n, -0.375, -0.75, -1.5, 0.75, 1.5, 3.0, "nostril")                      # nostril in the bill's side
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -6.25, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.25, 3.5, "lid")

# the lower jaw with the predentary bill
jaw = part("jaw", "head", (0, 4.0, -6.0), (0.04, 0, 0), field=True, region="head")
bevel(jaw, -4.0, 0.0, -12.0, 8.0, 3.5, 12.0)
bevel(jaw, -4.75, -2.5, -4.0, 9.5, 6.0, 6.0)                                    # coronoid / adductors
cube(jaw, -3.0, -1.5, -15.5, 6.0, 3.75, 4.0, "skin", {"top": "mouth"})
cube(jaw, -3.0, -2.5, -22.5, 6.0, 2.5, 7.5, "beak", {"top": "mouth"})          # the lower (predentary) bill
cube(jaw, -3.25, -2.25, -23.5, 6.5, 1.5, 1.25, "beak")
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.25, -0.5, -12.0, 4.5, 1.0, 11.0, "tongue")

# the HATCHET: crest1 (the blade) rooted on the skull roof over the back of the snout; vertical slabs, each as tall as
# the blade's profile there - the front edge rising steeply (leaning forward: its top overhangs a little), the top
# nearly level, the back edge dropping to the spur - thick at the root and thin up top. Its pivot is the middle of
# the blade's base (the skin painter colours it by angle and radius from there, like the helmet).
BLADE_R = 7.0                   # half its length along the skull (units)
BLADE_H = 13.5                  # its height above the skull roof at the front-top corner
crest = part("crest1", "head", (0, -5.75, -14.5), field=True, region="head", group="crest")
for k in range(8):
    z0 = -BLADE_R + k * 1.75
    t = (z0 + 0.9 + BLADE_R) / (2 * BLADE_R)                                       # 0 front .. 1 back
    prof = min(1.0, (t + 0.1) / 0.16) ** 0.5 * (1.0 - 0.4 * max(0.0, t - 0.45) / 0.55)
    h = q(1.5 + (BLADE_H - 1.5) * prof)
    lo = q(h * 0.5)
    cube(crest, -2.25, -lo, z0, 4.5, lo + 1.25, 2.125)                               # the thick root of the blade
    cube(crest, -1.5, -h, z0, 3.0, h - lo + 0.25, 1.875)                    # the thin upper blade
    if h > 3.0:
        cube(crest, -1.0, -h - 0.5, z0 + 0.25, 2.0, 0.75, 1.25)                    # the rounded rim
cube(crest, -1.25, -BLADE_H - 0.5, -BLADE_R - 1.0, 2.5, 4.5, 1.25)                 # the overhanging front-top corner
cube(crest, -2.0, -1.0, -BLADE_R - 1.5, 4.0, 3.5, 1.75)                            # the front running down to the bill
# the SPUR (crest2): solid bone from the blade's back edge, running back and up past the back of the skull
spur = part("crest2", "crest1", (0, -8.0, BLADE_R - 0.5), (-0.55, 0, 0), field=True, region="head", group="crest")
cube(spur, -1.25, -1.5, -0.5, 2.5, 3.0, 4.5)
cube(spur, -1.0, -1.25, 3.75, 2.0, 2.5, 4.0)
cube(spur, -0.75, -1.0, 7.5, 1.5, 1.75, 3.0)
cube(spur, -0.5, -0.75, 10.25, 1.0, 1.25, 1.25)
cube(crest, -1.75, -8.5, BLADE_R - 1.75, 3.5, 8.5, 2.25)                           # the blade's back, bracing the spur

# ============================================================== legs: long hind legs, slender fore legs (the mitten)
H.hind_legs(hip=(9.0, 1.0, 0.0),
            thigh=dict(len=19.0, rot=-0.22, r=(5.75, 11.0, 8.25)),
            shin=dict(len=16.0, rot=0.55, r=(4.0, 9.0, 4.75)),
            meta=dict(len=9.5, rot=-0.33, r=(3.0, 5.75, 3.25)),
            foot=dict(rot=0.0, w=8.0, h=3.0, d=8.0), toes=3, toe_len=3.5)
H.fore_legs(shoulder=(8.0, 11.0, -30.0),
            upper=dict(len=17.0, rot=0.34, r=(3.75, 7.0, 4.5)),
            fore=dict(len=15.5, rot=-0.58, r=(2.75, 8.5, 3.25)),
            hand=dict(rot=0.10, w=5.0, h=2.75, d=5.0), toes=3, toe_len=2.0, splay=0.05)

for _s in ("left", "right"):                                                    # ankles: no gap at the joint
    ellipsoid(BYNAME[f"{_s}Meta"], (0, 0.25, 0), (3.5, 3.0, 3.75), n=3, m=2)

# ============================================================== tail: long and VERY deep (tall spines, long chevrons)
TAIL_W = [17, 14, 11.5, 9.5, 8.0, 6.5, 5.25, 4.25, 3.25, 2.5]
TAIL_H = [21, 19, 17, 15, 12.5, 10.25, 8.0, 6.25, 4.75, 3.25]
TAIL_L = [10, 10, 10, 9.5, 9, 9, 8.5, 8, 7.5, 7]
TAIL_R = [-0.10, 0.02, 0.03, 0.03, 0.03, 0.02, 0.02, 0.02, 0.02, 0.02]
H.tail_chain((0, -4.5, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: a low ridge along the back, rows of larger scales
oi = 0


def ridge(parent, zs, base, height, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        y = H.surface_top(p, zz, 0.0) + lift
        scute(parent, f"tubercle{oi}", (0.0, y, zz), (rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height), group,
              mat="skin")
        oi += 1


def flank_row(parent, zs, y, base, height, sink=0.75, lean=1.35):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        xs = H.surface_x(p, y, z)
        if xs <= 0.0:
            continue
        for sx in (-1, 1):
            scute(parent, f"tubercle{oi}", (sx * (xs - sink), y, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base), q(height), mat="scute")
            oi += 1


ridge("body", frange(-24, -3, 3.0), 1.75, 1.25, group="back")
ridge("hips", frange(-8, 10, 3.0), 1.75, 1.25, group="back")
for n in range(1, 8):
    l = TAIL_L[n - 1]
    s = max(0.5, 1.0 - (n - 1) * 0.08)
    ridge(f"tail{n}", frange(1.0, l - 1.0, 3.0), 1.5 * s, 1.25 * s, group="tail")
flank_row("body", frange(-21, -5, 4.0), -1.0, 1.75, 0.75)
flank_row("hips", frange(-6, 8, 4.0), -2.0, 1.75, 0.75)

EYES = [(sx * EYE_X, -3.0, -6.5) for sx in (-1, 1)]
H.finish()
RIG = H.rig_info()
print("lambeosaurus: tubercles", oi, "rig", RIG)
