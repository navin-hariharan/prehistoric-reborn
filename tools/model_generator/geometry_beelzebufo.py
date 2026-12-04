"""Beelzebufo ampinga - the "devil frog" of the Late Cretaceous (Maastrichtian) Maevarano Formation of Madagascar -
geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with the frog's own body
plan laid over it by client/model/BeelzebufoPoser.java: the hop, the frog kick in the water, the tongue, the gulp,
burying itself, the threat inflation, the calling throat, the tadpole). Minecraft model space: y down, front = -z,
1 unit = 1/16 block before the renderer's model scale (Beelzebufo.MODEL_SCALE 0.5: 32 units are one block).

A FROG, not a dinosaur - the biggest frog known (Evans, Jones & Krause 2008; Evans et al. 2014): up to ~40 cm from the
snout to the vent and ~4.5 kg (the early estimate; "the size of a slightly squashed beach-ball"), probably a relative or
a look-alike of the South American horned frogs (Ceratophrys, the "Pac-Man frogs"), as the reconstructions show it:
 - a ROUND, squat body, as broad as it is long, sitting low with its belly on the ground; the sacral hump over the hips
 - an ENORMOUS HEAD as wide as the body, with a gigantic mouth: the jaw hinge far back behind the eyes (a Pac-Man gape)
   and a deep, broad lower jaw - the bite of a big one was put at 500-2200 N (Lappin et al. 2017)
 - the ARMOURED HEAD: the skull-roof bones are rough with bony sculpture - a flat bony shield ("casque") over the top of
   the head between and behind the eyes, ridged along its edges (Evans 2008: "a protective shield")
 - eyes set high on top of the head, bulging, under horn-like upper eyelids (Ceratophrys' "horns"; small on a froglet)
 - a row of small teeth along the upper jaw and two fang-like odontoids at the front of the lower jaw (horned frogs)
 - a broad, sticky TONGUE folded in the floor of the mouth (BeelzebufoPoser flicks it out); a throat (the gular skin)
   that pulses and swells when it calls
 - short, sturdy FORE LEGS on four spread fingers, set well forward under the head
 - big, folded HIND LEGS: fat thighs pointing forward-out, the shin folded back along them, the long tarsus and the
   long-toed, half-webbed foot flat on the ground; the metatarsal "spade" (the digging tubercle of a burrowing frog)
 - no tail - but the TADPOLE has one: tail1 / tail2 (a deep, finned swimming tail) are shown only on a hatchling and
   shrink away through the froglet stage (BeelzebufoPoser; hidden inside the rump on an adult)
"""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: round and squat, the belly near the ground
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -8.5, 4.0), field=True, region="body")
ellipsoid(hips, (0, -0.75, 1.25), (11.25, 6.75, 6.5), n=8, m=3)                     # the round rump
ellipsoid(hips, (0, -6.25, -0.25), (4.0, 2.25, 4.0), n=4, m=2, clip=(-99, -5.25))   # the sacral hump
ellipsoid(hips, (0, 4.0, 2.0), (8.5, 2.25, 5.0), n=4, m=2, clip=(3.5, 99))          # the haunches' underside

body = part("body", "hips", (0, -0.75, -3.0), (-0.12, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.0, -4.5), (12.75, 7.25, 8.0), n=8, m=3)                      # the broad, round trunk
ellipsoid(body, (0, -5.25, -4.0), (7.0, 3.0, 6.5), n=4, m=2, clip=(-99, -4.25))     # the dorsal ridge (warts, painted)
for sx in (-1, 1):
    # the dorsolateral folds: a raised ridge of skin down each side of the back
    cube(body, sx * 7.25 - (1.5 if sx < 0 else 0.0), -5.75, -10.5, 1.5, 1.25, 11.5)
rib = part("ribcage", "body", (0, 3.75, -4.5), field=True, region="body")
ellipsoid(rib, (0, 0.5, 0), (11.0, 3.25, 7.25), n=5, m=3, clip=(-2.0, 99))         # the belly (it breathes; it inflates)

# ============================================================== no neck: one short link to the head (the shoulders)
neck1 = part("neck1", "body", (0, -1.5, -10.0), (0.02, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -0.5), (11.75, 6.5, 2.75), n=4, m=3, axis="z")

# ============================================================== head: as wide as the body, the Pac-Man mouth
head = part("head", "neck1", (0, -0.5, -1.0), (0.1, 0, 0), field=True, region="head")
bevel(head, -12.75, -6.25, -6.5, 25.5, 7.5, 7.75, faces_full={"bottom": "mouth"})      # the broad back of the skull
bevel(head, -11.75, -5.75, -10.25, 23.5, 7.0, 4.75, faces_full={"bottom": "mouth"})    # the face, narrowing...
bevel(head, -9.25, -5.0, -12.75, 18.5, 6.25, 3.5, faces_full={"bottom": "mouth"})      # ...to the round snout
cube(head, -6.0, -4.25, -13.5, 12.0, 5.25, 1.0, "skin", {"bottom": "mouth"})          # its blunt front
cube(head, -12.5, -0.75, -10.0, 25.0, 1.75, 10.5, "lip", {"bottom": "mouth"})         # the upper lip, all round
cube(head, -9.0, -0.5, -12.5, 18.0, 1.5, 2.75, "lip", {"bottom": "mouth"})
# the ARMOURED head: a flat bony shield over the skull roof between and behind the eyes, ridged along its edges and
# at the back (the casque), and the rough bony brow running forward to the snout
cube(head, -5.25, -7.25, -9.5, 10.5, 1.25, 9.0, "plate")
cube(head, -10.0, -7.0, -4.75, 20.0, 1.0, 4.25, "plate")                               # the casque's wings behind the eyes
for sx in (-1, 1):
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.5, 1.5), -7.75, -9.0, 1.5, 1.5, 8.25, "plate")                  # the shield's raised edges
cube(head, -9.5, -7.75, -1.25, 19.0, 1.5, 1.75, "plate")                              # its back rim (the occipital ridge)
cube(head, -3.25, -5.75, -12.5, 6.5, 1.0, 3.75, "plate")                              # the bony snout plate
# teeth: a row of small, sharp teeth along the upper jaw
for sx in (-1, 1):
    for k, (x, z) in enumerate(((5.25, -12.25), (7.5, -11.5), (9.75, -10.25), (11.25, -8.5), (11.75, -6.5), (11.75, -4.5))):
        cube(head, sx * x - (0.5 if sx < 0 else 0.0), 0.75, z, 0.5, 0.75, 0.75, "tooth")
EYE_X, EYE_Y, EYE_Z = 7.25, -9.25, -6.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    # the eye: high on top of the head, bulging up and out of its socket
    bevel(head, xo(-8.75, 4.25), -8.5, -9.0, 4.25, 2.75, 4.75)                      # the socket's bulge
    cube(head, xo(-EYE_X - 1.5, 0.5), EYE_Y, EYE_Z - 1.625, 0.5, 2.75, 3.25, "eye")  # the eye (its outer face)
    cube(head, xo(-EYE_X - 1.0, 2.75), EYE_Y - 0.25, EYE_Z - 1.375, 2.75, 2.5, 2.75, "eye")   # its dome
    n = part(f"nostril{LR}", "head", (sx * 2.5, -5.0, -12.5), field=True, region="head")
    cube(n, -0.5, -0.5, -0.5, 1.0, 1.0, 1.25, "nostril")
    # the upper eyelid with its pointed "horn" (shrunk on a froglet: the "horn" group)
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X - 0.25), EYE_Y - 0.5, EYE_Z), field=True, region="head")
    cube(lid, -2.0, 0.0, -1.875, 4.0, 1.25, 3.75, "lid")
    # (the horn sits on the head at the lid's top edge, not on the lid: the lid folds down over the eye from that edge
    #  to shut - eyelids.py - and a horn on it would stretch with it)
    hn = part(f"lidHorn{LR}", "head", (sx * (EYE_X - 0.25 + 0.75), EYE_Y - 0.5 + 0.25, EYE_Z + 0.25), (0.55, 0, -sx * 0.3),
              region="spike", group="horn")
    taper(hn, [2.0, 1.25, 0.6], [1.5, 1.5, 1.25], "horn", sign=-1)
    # the tympanum (eardrum): a flat disc behind the eye
    cube(head, xo(-12.75, 0.25), -5.25, -4.75, 0.25, 3.0, 3.0, "lid")

# the lower jaw: broad and deep, hinged far back (the gape opens the whole head)
jaw = part("jaw", "head", (0, 1.0, 0.5), (0.02, 0, 0), field=True, region="head")
cube(jaw, -12.25, 0.0, -9.0, 24.5, 1.25, 8.5, "skin", {"top": "mouth"})
cube(jaw, -9.5, 0.0, -12.25, 19.0, 1.25, 3.5, "skin", {"top": "mouth"})
cube(jaw, -6.0, 0.0, -13.25, 12.0, 1.25, 1.25, "skin", {"top": "mouth"})
bevel(jaw, -12.0, 0.75, -9.25, 24.0, 3.25, 9.0)                                    # the deep jaw
bevel(jaw, -9.25, 0.75, -12.5, 18.5, 3.0, 4.0)
cube(jaw, -6.0, 1.0, -13.5, 12.0, 2.5, 1.5)                                         # the rounded chin
for sx in (-1, 1):
    # the two fang-like odontoids at the front of the lower jaw (horned frogs bite and hold with them)
    cube(jaw, sx * 3.5 - (0.75 if sx < 0 else 0.0), -1.5, -12.75, 0.75, 1.75, 0.75, "tooth")
# the throat (the gular skin): pulses as it breathes, swells when it calls
throat = part("throat", "jaw", (0, 3.0, -4.5), field=True, region="head")
ellipsoid(throat, (0, 0.25, 0), (9.0, 1.75, 4.75), n=3, m=3, clip=(-0.5, 99))
# the broad, sticky tongue, folded in the floor of the mouth (flicked out by the poser)
tongue = part("tongue", "jaw", (0, -0.25, -2.5), field=True, region="head")
cube(tongue, -4.0, -0.5, -8.0, 8.0, 1.0, 8.0, "tongue")
tip = part("tongueTip", "tongue", (0, 0, -8.0), field=True, region="head")
cube(tip, -4.75, -0.75, -2.5, 9.5, 1.5, 2.75, "tongue")                             # the sticky pad

# ============================================================== legs
# hind legs: the fat thigh forward along the flank, the shin folded back along it, the long tarsus and foot flat on the
# ground (all in the leg's fore-and-aft plane, so the planted feet only ever slide straight back; the toes fan out)
Q.hind_legs(hip=(10.25, 1.5, 3.5),
            thigh=dict(len=10.5, rot=-1.15, r=(4.0, 6.5, 4.5)),
            shin=dict(len=10.0, rot=2.6, r=(2.75, 6.0, 3.0)),
            meta=dict(len=6.5, rot=-2.8, r=(1.75, 3.75, 1.75)),
            foot=dict(rot=0.0, w=6.0, h=1.5, d=6.5), toes=4, toe_len=4.5, hoof=False)
# fore legs: short and sturdy, under the head - the elbow back along the body, the forearm forward, the hands turned in
Q.fore_legs(shoulder=(9.5, 3.0, -9.0),
            upper=dict(len=5.5, rot=0.6, r=(2.5, 3.25, 2.75)),
            fore=dict(len=5.75, rot=-1.0, r=(2.0, 3.25, 2.25)),
            hand=dict(rot=0.4, w=5.0, h=1.25, d=4.0), toes=4, toe_len=3.0, hoof=False, splay=0.12)

for sx, nm in ((1, "left"), (-1, "right")):
    # the foot flat on the ground: its absolute pitch 0 (thigh + shin + tarsus + foot)
    a = sum(BYNAME[f"{nm}{s}"]["rot"][0] for s in ("Thigh", "Shin", "Meta"))
    ft = BYNAME[f"{nm}Foot"]
    ft["rot"] = (-a, 0, 0)
    # the metatarsal "spade" (a burrowing frog's digging tubercle) at the heel, on the inner side
    cube(ft, -sx * 2.25 - 1.0, 0.25, 0.5, 2.0, 1.25, 2.25, "claw")
    # the toes fan out forward and to the side (the outer ones most)
    for j in range(4):
        t = BYNAME[f"{nm}Toe{j}"]
        t["rot"] = (t["rot"][0], t["rot"][1] - sx * 0.35, t["rot"][2])

# long, slender, half-webbed toes (the web a thin sheet between them), round toe tips; no claws
for nm in [p["name"] for p in PARTS if "Toe" in p["name"]]:
    t = BYNAME[nm]
    j = int(nm[-1])
    tl = 4.5 * (0.8 + 0.12 * j)
    t["cubes"] = []
    cube(t, -0.75, 0.0, -tl, 1.5, 1.0, tl)
    cube(t, -1.0, -0.25, -tl - 0.75, 2.0, 1.25, 1.0)                                 # the round toe tip
    cube(t, -1.75, 0.5, -tl * 0.6, 3.5, 0.25, tl * 0.6)                              # the web
for nm in [p["name"] for p in PARTS if "Finger" in p["name"]]:
    t = BYNAME[nm]
    t["cubes"] = []
    cube(t, -0.625, 0.0, -2.5, 1.25, 1.0, 2.5)
    cube(t, -0.875, -0.25, -3.25, 1.75, 1.25, 1.0)                                    # the round finger tip
for sx, side in ((1, "left"), (-1, "right")):
    for j in range(4):                      # the fingers turned in (a frog's hands point inward and forward)
        t = BYNAME[f"{side}Finger{j}"]
        t["rot"] = (t["rot"][0], t["rot"][1] * 0.5 + sx * 0.3, t["rot"][2])


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== the TADPOLE's tail (hidden on the adult)
# a deep, finned swimming tail: tail1 the muscular root, tail2 the fin; the poser shows it on a hatchling (scaled
# to its full size) and shrinks it into the rump through the froglet stage
TAIL_W = [5.0, 3.0]
TAIL_H = [9.0, 7.0]
TAIL_L = [11.0, 13.0]
TAIL_R = [-0.05, 0.02]
Q.tail_chain((0, -1.0, 6.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
for nm, fin in (("tail1", 5.0), ("tail2", 4.5)):
    t = BYNAME[nm]
    L = TAIL_L[int(nm[-1]) - 1]
    cube(t, -0.5, -TAIL_H[int(nm[-1]) - 1] / 2 - fin * 0.6, 0.0, 1.0, fin * 0.6, L, "membrane")     # the upper fin
    cube(t, -0.5, TAIL_H[int(nm[-1]) - 1] / 2, 1.0, 1.0, fin * 0.45, L - 1.0, "membrane")           # the lower fin

EYES = [(sx * (EYE_X + 1.5), EYE_Y + 1.375, EYE_Z) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=3.6)      # short legs: quick, short steps in its slow crawl
print("beelzebufo: rig", RIG)
