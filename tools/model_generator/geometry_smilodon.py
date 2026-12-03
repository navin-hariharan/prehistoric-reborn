"""Smilodon fatalis (and S. populator) - the sabre-toothed cat - geometry on the shared QUADRUPED rig (quadruped_rig.py;
animated by QuadrupedModel.java.tpl, with the cat's own poses layered on top by client/model/SmilodonPoser.java).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

A MAMMAL, not a dinosaur - the big cat of the Pleistocene Americas (Rancho La Brea; Ice Age's Diego; Walking with
Beasts' "Half Tooth"), about 1 m at the shoulder and 1.75 m long plus a short tail, built like a bear-cat:
 - the huge SABRE CANINES (up to 28 cm in S. populator), flattened side to side and curving back, sitting outside a
   bony FLANGE on the chin; a short, broad skull with wide cheekbones, a high crest, a small nose and small rounded
   ears; a jaw that gaped 110 degrees to clear the sabres
 - a thick, muscular neck (the head-down stab was driven by the neck muscles)
 - very powerful FORE LIMBS (heavier than any living cat's, to wrestle prey down and pin it), broad paws
 - a deep chest, the back sloping down from the high shoulders to the hips (the hind legs shorter, a short lumbar
   region: built for strength and ambush, not long chases)
 - digitigrade legs (it walks on its toes; the heel raised as the hock), retractable claws
 - a SHORT, BOBBED TAIL like a lynx's
Hatchlings ("cubs") get the shared rig's big-headed proportions; the "horn" group (the sabres) is shrunk on cubs -
real kittens grew their sabres late (the milk sabres came in at about a year and a half)."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep chest, high shoulders, sloping back
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -27.0, 13.0), field=True, region="body")
ellipsoid(hips, (0, -0.5, 1.5), (8.25, 8.75, 9.5), n=8, m=3)                     # pelvis & haunches
ellipsoid(hips, (0, -6.5, 0.0), (5.0, 3.0, 7.5), n=4, m=2, clip=(-99, -5.0))       # the rump's crest

body = part("body", "hips", (0, -1.0, -6.0), (-0.09, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.5, -9.5), (8.75, 10.0, 11.5), n=8, m=3)                    # the barrel (short loins)
ellipsoid(body, (0, 1.0, -22.0), (9.5, 12.0, 9.25), n=8, m=3)                    # the deep chest, the heavy shoulders
ellipsoid(body, (0, -8.0, -22.5), (6.25, 3.75, 7.5), n=4, m=2, clip=(-99, -6.5))  # the withers (the hump of muscle)
ellipsoid(body, (0, 8.5, -23.0), (6.5, 3.5, 6.0), n=4, m=2, clip=(7.0, 99))      # the brisket, low between the fore legs
rib = part("ribcage", "body", (0, 8.0, -12.0), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (7.75, 4.0, 9.5), n=5, m=3, clip=(-2, 99))           # belly (it breathes: scaled)
# the loose fold of skin under the belly (the "primordial pouch" every cat has), swinging at a trot
ellipsoid(rib, (0, 4.0, 5.0), (5.25, 1.75, 5.0), n=3, m=2, clip=(3.0, 99))

# ============================================================== neck: thick and muscular, carried forward and up
neck1 = part("neck1", "body", (0, -1.5, -30.0), (-0.42, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -3.5), (7.25, 8.0, 5.75), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.0, -6.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.5, -3.0), (6.25, 7.0, 5.0), n=5, m=3, axis="z")
ellipsoid(neck2, (0, 5.0, -2.5), (4.25, 2.25, 4.0), n=3, m=2)                      # the throat (the dewlap)

# ============================================================== head: short, broad, the sabres
head = part("head", "neck2", (0, 0.0, -5.5), (0.58, 0, 0), field=True, region="head")
bevel(head, -6.0, -7.0, -10.0, 12.0, 10.75, 10.5)                                # the broad braincase & jaw muscles
cube(head, -7.25, -2.25, -10.75, 14.5, 5.25, 7.0)                                # the wide cheekbones (zygomatic arches)
bevel(head, -5.0, -6.5, -13.5, 10.0, 9.0, 4.25)                                  # brow & face
bevel(head, -3.75, -4.5, -18.0, 7.5, 7.0, 5.0, faces_full={"bottom": "mouth"})   # the short muzzle
cube(head, -4.25, 0.75, -17.5, 8.5, 2.75, 7.75, "skin", {"bottom": "mouth"})      # the upper lips (the jowls)
cube(head, -1.5, -4.75, -18.5, 3.0, 2.0, 1.0, "nostril")                         # the nose leather
cube(head, -1.0, -7.75, -9.0, 2.0, 1.25, 8.0)                                    # the sagittal crest
cube(head, -3.5, -6.75, -15.75, 7.0, 1.0, 3.5)                                   # the bridge of the nose
for sx in (-1, 1):                                                               # the small upper incisors
    for k in range(3):
        cube(head, q(sx * (0.5 + 0.9 * k)) - (0.5 if sx < 0 else 0.0), 2.75, -17.75, 0.5, 1.0, 0.5, "tooth")
EYE_X = 5.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -5.0, -13.0, 0.5, 2.75, 3.25, "eye")            # the eye, set forward (a hunter's)
    cube(head, xo(-5.25, 0.75), -6.0, -13.5, 0.75, 1.0, 4.0)                     # the brow over it
    cube(head, xo(-5.25, 0.75), -2.25, -13.0, 0.75, 0.75, 3.25)                      # the lower lid / tear line
    n = part(f"nostril{LR}", "head", (sx * 1.25, -3.75, -18.5), field=True, region="head")
    cube(n, -0.375, -0.5, -0.5, 0.75, 1.0, 1.0, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -7.25, -11.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 3.0, 3.75, "lid")
    # small, rounded ears set well back and to the side
    ear = part(f"ear{LR}", "head", (sx * 4.0, -6.75, -3.5), (-0.15, 0, sx * 0.35), region="head")
    cube(ear, -1.5, -2.5, -0.75, 3.0, 2.75, 1.5)
    cube(ear, -1.0, -3.25, -0.5, 2.0, 1.0, 1.0)
    # the SABRES: flattened blades, curving back, sitting outside the chin flange (the "horn" group: small on a cub)
    sb = part(f"sabre{LR}", "head", (sx * 3.5, 2.5, -14.25), (0.16, 0, -sx * 0.04), region="tooth", group="horn")
    taper(sb, [1.25, 1.25, 1.0, 1.0, 0.75, 0.5], [2.0, 2.0, 2.0, 2.0, 1.5, 1.25], "tooth", sign=1, depth_scale=1.9)
    cube(sb, -0.5, -0.5, -1.5, 1.0, 1.0, 2.5, "tooth")                           # the root, in the gum

# the lower jaw: slim, with the bony FLANGE on the chin that guarded the sabres
jaw = part("jaw", "head", (0, 2.75, -4.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.75, 0.25, -13.0, 7.5, 2.5, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -3.5, 1.0, -12.75, 7.0, 3.25, 11.0)                                    # the jaw's depth
bevel(jaw, -5.0, -2.0, -3.5, 10.0, 5.5, 5.5)                                     # the hinge and the masseters
cube(jaw, -3.0, 0.25, -13.75, 6.0, 5.0, 2.75, "skin", {"top": "mouth"})          # the chin FLANGE, deep
cube(jaw, -2.5, 4.75, -13.25, 5.0, 1.0, 2.0)                                     # its rounded lower edge
for sx in (-1, 1):                                                               # the small lower canines & incisors
    cube(jaw, q(sx * 2.25) - (0.5 if sx < 0 else 0.0), -0.75, -13.25, 0.5, 1.0, 0.5, "tooth")
    cube(jaw, q(sx * 0.9) - (0.5 if sx < 0 else 0.0), -0.5, -13.5, 0.5, 0.75, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0.0, -2.5), field=True, region="head")
cube(tongue, -2.0, -0.25, -9.5, 4.0, 1.0, 9.5, "tongue")

# ============================================================== legs: massive fore limbs; digitigrade, toes on the ground
Q.hind_legs(hip=(6.5, 1.5, 2.0),
            thigh=dict(len=11.5, rot=-0.42, r=(5.0, 8.0, 6.75)),
            shin=dict(len=10.0, rot=0.98, r=(3.5, 5.75, 4.0)),
            meta=dict(len=6.75, rot=-0.62, r=(2.5, 4.0, 2.75)),
            foot=dict(rot=0.06, w=5.75, h=2.75, d=5.5), toes=4, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(7.25, 5.0, -24.5),
            upper=dict(len=11.0, rot=0.42, r=(4.75, 7.0, 5.75)),
            fore=dict(len=11.0, rot=-0.48, r=(4.0, 6.25, 4.5)),
            hand=dict(rot=0.06, w=6.75, h=3.0, d=6.25), toes=4, toe_len=2.25, hoof=False, splay=0.05)

# cat paws: rounded toe pads with the claws sheathed (just their tips peeking out at the front), and a dewclaw
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    fore = "Finger" in nm
    t["cubes"] = []
    h = 2.25 if fore else 2.0
    cube(t, -1.25, 0.0, -2.5, 2.5, h, 2.75)                                      # the toe pad, rounded over
    cube(t, -0.75, -0.25, -2.75, 1.5, 0.5, 2.25)
    cube(t, -0.375, 0.25, -3.0, 0.75, 0.75, 0.5, "claw")                         # the sheathed claw's tip
for sx, nm in ((1, "left"), (-1, "right")):
    dc = part(f"{nm}Dewclaw", f"{nm}Hand", (sx * 3.25, 0.25, -0.5), (0.3, 0, 0), region="foot")
    cube(dc, -0.75, -1.5, -1.0, 1.5, 1.75, 1.5)
    cube(dc, -0.375, 0.0, -1.5, 0.75, 1.0, 0.75, "claw")
    # the long, broad wrist (the cat's pastern) under the forearm's bulk
    cube(BYNAME[f"{nm}Hand"], -2.25, -3.0, -1.5, 4.5, 3.25, 3.0)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: short and bobbed, carried low
TAIL_W = [5.5, 4.5, 3.5]
TAIL_H = [5.75, 4.75, 3.75]
TAIL_L = [4.0, 3.5, 3.0]
TAIL_R = [-0.85, -0.2, -0.12]
Q.tail_chain((0, -5.0, 9.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
cube(BYNAME["tail3"], -1.5, -1.5, 1.75, 3.0, 3.0, 2.0)                           # the rounded, tufted tip

EYES = [(sx * (EYE_X + 0.25), -5.0 + 1.375, -13.0 + 1.625) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.0)
print("smilodon: rig", RIG)
