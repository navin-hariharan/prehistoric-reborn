"""Edmontosaurus (E. annectens of Hell Creek, E. regalis of the Horseshoe Canyon Formation) - geometry on the shared
HADROSAUR rig (hadrosaur_rig.py, on top of quadruped_rig.py; animated by HadrosaurModel.java.tpl). Minecraft model
space: y down, front = -z, 1 unit = 1/16 block.

The big CRESTLESS duck-bill of the very end of the Cretaceous, ~12 m long - one of the largest hadrosaurs - as in the
skeletons, the "mummies" (AMNH 5060, "Dakota") and Prehistoric Planet / Walking with Dinosaurs:
 - a LONG, LOW, wedge-shaped skull with no bony crest, ending in a BROAD, FLARED duck bill (keratin, the widest of the
   duck-bills: it cropped plants in wide swathes); the cheeks behind hold the dental batteries - hundreds of teeth
   stacked in columns, grinding tough conifer twigs and needles
 - a huge CIRCUMNARIAL DEPRESSION: the long oval hollow round each nostril over the snout - perhaps an inflatable sac of
   skin to bellow through (built as the parts nostrilL / nostrilR: the renderer swells them in the call)
 - the male's fleshy COMB (E. regalis, 2013): a soft "rooster comb" of skin on the skull roof over the eyes, low,
   cut into segments (one part, crest1 - the renderer shows it on grown males only)
 - a long, thick neck; a deep body highest over the hips (lower spines than the helmet-crested lambeosaurines);
   a crenellated frill of skin along the neck, back and tail (the mummies' dorsal frill)
 - long, powerful hind legs with three hoofed toes; slender fore legs ending in a hoof-like "mitten" - it walks and
   grazes on all fours and runs on two
 - a long, deep tail held out straight by ossified tendons (where the healed T. rex bites are found)
 - fine pebbly scales with larger polygonal ones over the back"""
import math

import hadrosaur_rig as H
from hadrosaur_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = H.PARTS, H.BYNAME

# ============================================================== trunk: big and deep, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -47.0, 10), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.0), (12.0, 12.75, 13.5), n=8, m=3)                  # pelvis & thighs' muscle
ellipsoid(hips, (0, -11.0, 0.0), (5.5, 3.75, 12.5), n=4, m=2, clip=(-99, -10))  # the sacral spines (lower than a lambeosaur's)

body = part("body", "hips", (0, -1.0, -9), (0.13, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -14), (13.0, 13.75, 16.5), n=8, m=3)                 # the long barrel
ellipsoid(body, (0, 3.5, -29.5), (11.0, 11.75, 9.0), n=8, m=3)                # chest / shoulders
ellipsoid(body, (0, -10.0, -12), (5.25, 3.25, 15.5), n=4, m=2, clip=(-99, -9))  # dorsal ridge (neural spines)
rib = part("ribcage", "body", (0, 10, -15), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (11.5, 5.75, 15.0), n=5, m=3, clip=(-2, 99))       # belly (it breathes)

# ============================================================== neck: long, thick, S-curved
neck1 = part("neck1", "body", (0, -1.0, -35.5), (-0.72, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -5.0), (7.5, 8.25, 7.0), n=8, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0, -9.5), (-0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (6.25, 7.0, 6.0), n=7, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0, -8.5), (0.25, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.0), (5.5, 6.25, 5.5), n=5, m=3, axis="z")

# ============================================================== head: the long low skull, the broad bill, no crest
head = part("head", "neck3", (0, 0.5, -7.0), (0.72, 0, 0), field=True, region="head")
bevel(head, -5.0, -5.5, -9.0, 10, 10.5, 11)                                     # cranium & jaw muscles
bevel(head, -4.5, -4.5, -20.0, 9.0, 9.0, 11.5, faces_full={"bottom": "mouth"})   # the long face (dental batteries)
bevel(head, -4.0, -3.5, -28.5, 8.0, 7.0, 9.0, faces_full={"bottom": "mouth"})    # the long, low snout
cube(head, -2.5, -4.25, -27.5, 5.0, 1.5, 19.0)                                  # the flat nasal roof
H.duck_bill(head, -28.5, 7.0, 8.5, 12.0, 4.0, -2.75)                            # the BROAD, flared upper bill
EYE_X = 5.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.5, 1.5), -5.25, -9.0, 1.5, 1.5, 5.0)                        # brow over the eye
    cube(head, xo(-EYE_X, 0.5), -3.75, -7.75, 0.5, 2.0, 2.5, "eye")              # the eye
    cube(head, xo(-5.25, 1.0), 1.0, -19.5, 1.0, 2.25, 15.0)                      # the cheek (over the tooth rows)
    # the circumnarial depression: a long oval of soft skin round the nostril over the snout - the sac it bellows
    # through (the part swells in the call); the nostril opening at its front end
    n = part(f"nostril{LR}", "head", (sx * 4.4, -1.75, -22.5), field=True, region="head")
    cube(n, -0.75, -1.5, -4.5, 1.5, 3.0, 9.0, "skin")                            # the sac
    cube(n, -0.5, -1.0, -5.5, 1.0, 2.0, 1.25, "skin")                            # its rounded front
    cube(n, -0.375 + sx * 0.25, -0.75, -5.25, 0.75, 1.5, 2.5, "nostril")         # the nostril
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -5.75, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.25, 3.5, "lid")

# the lower jaw: long, with the deep coronoid process and the predentary bill
jaw = part("jaw", "head", (0, 4.0, -6.0), (0.04, 0, 0), field=True, region="head")
bevel(jaw, -4.25, 0.0, -15.5, 8.5, 3.75, 15.5)
bevel(jaw, -5.0, -3.0, -4.5, 10.0, 6.5, 6.5)                                    # coronoid / the big adductors (the grinder)
cube(jaw, -3.75, -1.5, -21.5, 7.5, 4.0, 6.25, "skin", {"top": "mouth"})
cube(jaw, -4.0, -2.75, -28.0, 8.0, 2.5, 6.75, "beak", {"top": "mouth"})          # the lower (predentary) bill
cube(jaw, -5.0, -2.25, -29.5, 10.0, 1.5, 1.75, "beak")                          # its broad scoop of an edge
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.75, -0.5, -16.0, 5.5, 1.0, 15.0, "tongue")

# the COMB (a grown male's): a low, fleshy "rooster comb" on the skull roof over and behind the eyes, cut into
# rounded segments, thick at the root, thin along the top. Its pivot is the middle of its base (the skin painter
# colours it by angle and radius from there, like the Corythosaurus' helmet).
COMB_R = 6.5                    # half its length along the skull (units)
COMB_H = 4.75                   # its height above the skull roof at the top
comb = part("crest1", "head", (0, -5.5, -8.0), field=True, region="head", group="crest")
for k in range(9):
    z0 = -COMB_R + k * 1.5
    zc = z0 + 0.75
    t = zc / COMB_R
    prof = math.sqrt(max(0.0, 1.0 - (t * (1.05 if t < 0 else 0.9)) ** 2))
    h = q((0.9 + (COMB_H - 0.9) * prof) * (1.0 if k % 2 == 0 else 0.8))            # the segments
    cube(comb, -1.25, -min(h, 1.5), z0, 2.5, min(h, 1.5) + 0.75, 1.5)               # the thick root
    if h > 1.5:
        cube(comb, -0.75, -h, z0 + 0.125, 1.5, h - 1.25, 1.25)                     # the thin, soft upper comb
cube(comb, -1.0, -0.75, -COMB_R - 0.75, 2.0, 1.5, 1.0)                           # its front, running down to the nasals
cube(comb, -1.0, -0.75, COMB_R - 0.5, 2.0, 1.5, 1.25)                            # its back, meeting the skull

# ============================================================== legs: long hind legs, slender fore legs (the mitten)
H.hind_legs(hip=(9.25, 1.0, 0.0),
            thigh=dict(len=19.0, rot=-0.22, r=(6.0, 11.5, 8.5)),
            shin=dict(len=16.0, rot=0.55, r=(4.25, 9.0, 5.0)),
            meta=dict(len=9.5, rot=-0.33, r=(3.25, 5.75, 3.5)),
            foot=dict(rot=0.0, w=8.5, h=3.0, d=8.5), toes=3, toe_len=3.75)
H.fore_legs(shoulder=(8.25, 11.0, -31.5),
            upper=dict(len=17.0, rot=0.34, r=(4.0, 7.0, 4.75)),
            fore=dict(len=15.5, rot=-0.58, r=(3.0, 8.5, 3.5)),
            hand=dict(rot=0.10, w=5.25, h=2.75, d=5.25), toes=3, toe_len=2.0, splay=0.05)

for _s in ("left", "right"):                                                    # ankles: no gap at the joint
    ellipsoid(BYNAME[f"{_s}Meta"], (0, 0.25, 0), (3.75, 3.0, 4.0), n=3, m=2)

# ============================================================== tail: long and deep, held out straight
TAIL_W = [17.5, 14.5, 12.0, 10.0, 8.25, 6.75, 5.5, 4.5, 3.5, 2.5]
TAIL_H = [19.5, 17.5, 15.5, 13.5, 11.5, 9.5, 7.75, 6.25, 4.75, 3.25]
TAIL_L = [11, 11, 10.5, 10, 9.5, 9.5, 9, 8.5, 8, 7.5]
TAIL_R = [-0.10, 0.02, 0.03, 0.03, 0.03, 0.02, 0.02, 0.02, 0.02, 0.02]
H.tail_chain((0, -4.5, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: the crenellated dorsal frill, rows of big scales
oi = 0


def frill(parent, zs, base, height, lift=0.25, group=None):
    """The mummies' dorsal frill: a row of tall, thin, close-set segments of skin along the midline."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        y = H.surface_top(p, zz, 0.0) + lift
        scute(parent, f"tubercle{oi}", (0.0, y, zz), (rng.uniform(-0.05, 0.05), 0, 0), q(base), q(height), group,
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


frill("neck1", frange(-7.5, -2.0, 2.0), 1.25, 1.25)
frill("body", frange(-26, -3, 2.25), 1.5, 2.0, group="back")
frill("hips", frange(-8, 10, 2.25), 1.5, 2.0, group="back")
for n in range(1, 9):
    l = TAIL_L[n - 1]
    s = max(0.45, 1.0 - (n - 1) * 0.08)
    frill(f"tail{n}", frange(1.0, l - 1.0, 2.25), 1.5 * s, 2.0 * s, group="tail")
flank_row("body", frange(-22, -6, 4.0), -2.0, 1.75, 0.75)
flank_row("hips", frange(-6, 8, 4.0), -3.0, 1.75, 0.75)

EYES = [(sx * EYE_X, -2.75, -6.5) for sx in (-1, 1)]
H.finish()
RIG = H.rig_info()
print("edmontosaurus: tubercles", oi, "rig", RIG)
