"""Maiasaura peeblesorum ("good mother lizard", the Two Medicine Formation of Montana, ~76.7 Ma) - geometry on the shared
HADROSAUR rig (hadrosaur_rig.py, on top of quadruped_rig.py; animated by HadrosaurModel.java.tpl). Minecraft model
space: y down, front = -z, 1 unit = 1/16 block.

A mid-sized (~9 m, 2-4 t), heavily built saurolophine duck-bill, as in the Egg Mountain skeletons and Horner's
reconstructions (and Jurassic World Evolution's / The Isle's animals):
 - a DEEP, fairly short skull for a duck-bill: a broad, rounded, down-turned bill (less flared than an
   Edmontosaurus'), a long face over the dental batteries, the large oval hollow round each nostril
 - the SOLID BROW CREST: the nasals and frontals rise into a short, thick, rounded spike-like knob on the skull roof
   between and just in front of the eyes (crest1 - painted like the helmet crests; a hatchling has only a bump). It
   may have been butted in contests between males (the head-butting of Jurassic World Evolution's lore)
 - a thick, deep neck; a deep, barrel-chested body highest over the hips, with a low ridge of larger scales down the
   back and rows of feature scales along the flanks
 - long, powerful hind legs with three hoofed toes; slender fore legs ending in the hoof-like "mitten" - it walks and
   grazes on all fours and runs on two
 - a deep tail held out straight by ossified tendons, shorter than an Edmontosaurus'"""
import math

import hadrosaur_rig as H
from hadrosaur_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = H.PARTS, H.BYNAME

# ============================================================== trunk: deep and heavy, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -47.0, 10), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.0), (12.25, 12.75, 13.0), n=8, m=3)                  # pelvis & thighs' muscle
ellipsoid(hips, (0, -11.5, 0.0), (5.5, 4.0, 12.0), n=4, m=2, clip=(-99, -10))   # the sacral spines (moderate)

body = part("body", "hips", (0, -1.0, -9), (0.13, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.75, -13.5), (13.25, 14.0, 15.5), n=8, m=3)                # the deep barrel
ellipsoid(body, (0, 3.75, -28.0), (11.25, 12.0, 9.0), n=8, m=3)                 # chest / shoulders
ellipsoid(body, (0, -10.25, -11.5), (5.25, 3.5, 15.0), n=4, m=2, clip=(-99, -9))  # dorsal ridge (neural spines)
rib = part("ribcage", "body", (0, 10, -15), field=True, region="body")
ellipsoid(rib, (0, 1.25, 0), (11.75, 6.0, 14.5), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: thick and deep, S-curved
neck1 = part("neck1", "body", (0, -1.0, -34.0), (-0.72, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -4.75), (7.75, 8.5, 6.75), n=8, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0, -9.0), (-0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.25), (6.5, 7.25, 5.75), n=7, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0, -8.0), (0.25, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.75), (5.75, 6.5, 5.25), n=5, m=3, axis="z")

# ============================================================== head: deep, shortish; the broad rounded bill
head = part("head", "neck3", (0, 0.5, -6.5), (0.72, 0, 0), field=True, region="head")
bevel(head, -5.25, -6.0, -9.0, 10.5, 11.5, 11)                                  # cranium & jaw muscles
bevel(head, -4.75, -5.25, -18.0, 9.5, 10.0, 9.5, faces_full={"bottom": "mouth"})   # the deep face (dental batteries)
bevel(head, -4.0, -4.25, -24.5, 8.0, 8.0, 7.0, faces_full={"bottom": "mouth"})    # the snout, deep, narrowing
cube(head, -2.5, -5.0, -24.0, 5.0, 1.5, 16.0)                                   # the arched nasal roof
H.duck_bill(head, -24.5, 6.0, 7.5, 9.5, 4.5, -3.25)                              # the broad, rounded upper bill
cube(head, -4.25, 1.0, -30.75, 8.5, 1.0, 1.25, "beak")                          # its down-turned front edge
EYE_X = 5.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.75, 1.5), -5.5, -9.0, 1.5, 1.5, 4.75)                       # brow over the eye
    cube(head, xo(-EYE_X, 0.5), -4.0, -7.75, 0.5, 2.25, 2.5, "eye")              # the eye
    cube(head, xo(-5.5, 1.0), 1.0, -17.5, 1.0, 2.5, 13.0)                        # the cheek (over the tooth rows)
    # the oval hollow round the nostril (a part: it flares with the breath), the nostril at its front
    n = part(f"nostril{LR}", "head", (sx * 4.0, -1.25, -22.5), field=True, region="head")
    cube(n, -0.5, -1.5, -3.75, 1.0, 3.0, 7.5, "skin")
    cube(n, -0.375 + sx * 0.25, -1.0, -5.25, 0.75, 1.75, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -6.25, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.25, 3.5, "lid")

# the lower jaw: deep, with the coronoid process and the predentary bill
jaw = part("jaw", "head", (0, 4.0, -6.0), (0.04, 0, 0), field=True, region="head")
bevel(jaw, -4.5, 0.0, -13.0, 9.0, 4.0, 13.0)
bevel(jaw, -5.0, -3.0, -4.5, 10.0, 6.5, 6.5)                                    # coronoid / the big adductors (the grinder)
cube(jaw, -3.5, -1.5, -18.5, 7.0, 4.0, 5.75, "skin", {"top": "mouth"})
cube(jaw, -3.75, -2.75, -24.5, 7.5, 2.5, 6.25, "beak", {"top": "mouth"})          # the lower (predentary) bill
cube(jaw, -4.25, -2.25, -25.75, 8.5, 1.5, 1.5, "beak")                          # its rounded scoop of an edge
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.5, -0.5, -14.0, 5.0, 1.0, 13.0, "tongue")

# the BROW CREST: the nasals and frontals rise into a short, solid, rounded knob on the skull roof between and just in
# front of the eyes - thick at the root, rising steeply at the front (from the arched nasals) to a blunt, slightly
# backward-leaning tip over the eyes, falling away behind onto the skull roof. Its pivot is the middle of its base (the
# skin painter colours it by angle and radius from there, like the Corythosaurus' helmet).
CREST_R = 4.5                   # half its length along the skull (units)
CREST_H = 5.25                  # its height above the skull roof at the tip
crest = part("crest1", "head", (0, -5.75, -11.0), field=True, region="head", group="crest")
for k in range(9):
    z0 = -CREST_R + k * 1.0
    t = (z0 + 0.5 + CREST_R) / (2 * CREST_R)                                     # 0 front .. 1 back
    prof = math.sin(math.pi * min(1.0, max(0.0, (t - 0.02) / 0.9))) ** 0.7        # a rounded hump, peak a little behind the middle
    prof *= 0.85 + 0.3 * t if t < 0.6 else 1.0
    h = q(1.0 + (CREST_H - 1.0) * min(1.0, prof))
    wd = q(3.5 - 1.5 * min(1.0, h / CREST_H))
    cube(crest, -2.25, -min(h, 1.75), z0, 4.5, min(h, 1.75) + 0.75, 1.0)          # the broad root (the nasal-frontal suture)
    if h > 1.75:
        cube(crest, -wd / 2, -h, z0, wd, h - 1.25, 1.0)                  # the solid knob, narrowing upward
cube(crest, -1.25, -CREST_H - 0.5, -0.75, 2.5, 1.0, 2.5)                          # the blunt, rounded tip
cube(crest, -2.0, -0.75, -CREST_R - 1.25, 4.0, 1.5, 1.5)                          # its front, running down onto the nasals

# ============================================================== legs: long, powerful hind legs; slender fore legs
H.hind_legs(hip=(9.5, 1.0, 0.0),
            thigh=dict(len=19.0, rot=-0.22, r=(6.25, 11.75, 8.75)),
            shin=dict(len=16.0, rot=0.55, r=(4.5, 9.0, 5.0)),
            meta=dict(len=9.5, rot=-0.33, r=(3.25, 5.75, 3.5)),
            foot=dict(rot=0.0, w=8.5, h=3.0, d=8.5), toes=3, toe_len=3.75)
H.fore_legs(shoulder=(8.5, 11.0, -30.0),
            upper=dict(len=17.0, rot=0.34, r=(4.25, 7.25, 4.75)),
            fore=dict(len=15.5, rot=-0.58, r=(3.0, 8.5, 3.5)),
            hand=dict(rot=0.10, w=5.25, h=2.75, d=5.25), toes=3, toe_len=2.0, splay=0.05)

for _s in ("left", "right"):                                                    # ankles: no gap at the joint
    ellipsoid(BYNAME[f"{_s}Meta"], (0, 0.25, 0), (3.75, 3.0, 4.0), n=3, m=2)

# ============================================================== tail: deep, held out straight (shorter than Edmontosaurus')
TAIL_W = [17.5, 14.5, 12.0, 9.75, 8.0, 6.5, 5.25, 4.25, 3.25, 2.5]
TAIL_H = [20.0, 18.0, 15.75, 13.5, 11.25, 9.25, 7.5, 6.0, 4.5, 3.0]
TAIL_L = [10, 10, 10, 9.5, 9, 8.5, 8, 7.5, 7, 6.5]
TAIL_R = [-0.10, 0.02, 0.03, 0.03, 0.03, 0.02, 0.02, 0.02, 0.02, 0.02]
H.tail_chain((0, -4.5, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: a low ridge of larger scales, rows down the flanks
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


ridge("neck1", frange(-7.0, -2.0, 2.5), 1.25, 1.0)
ridge("body", frange(-25, -3, 2.75), 1.75, 1.25, group="back")
ridge("hips", frange(-8, 10, 2.75), 1.75, 1.25, group="back")
for n in range(1, 8):
    l = TAIL_L[n - 1]
    s = max(0.5, 1.0 - (n - 1) * 0.08)
    ridge(f"tail{n}", frange(1.0, l - 1.0, 2.75), 1.5 * s, 1.25 * s, group="tail")
flank_row("body", frange(-22, -5, 3.5), -1.5, 1.75, 0.75)
flank_row("hips", frange(-6, 8, 3.5), -2.5, 1.75, 0.75)
flank_row("body", frange(-20, -8, 4.0), 5.0, 1.5, 0.6)

EYES = [(sx * EYE_X, -3.0, -6.5) for sx in (-1, 1)]
H.finish()
RIG = H.rig_info()
print("maiasaura: tubercles", oi, "rig", RIG)
