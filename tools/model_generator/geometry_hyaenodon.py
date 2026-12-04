"""Hyaenodon gigas - the giant hyaenodont "creodont" of the late Eocene / Oligocene of Asia (Walking with Beasts' "Land
of Giants" Hyaenodon, the pack that circles the newborn Indricotherium calf) - geometry on the shared QUADRUPED rig
(quadruped_rig.py; animated by QuadrupedModel.java.tpl, with its own poses layered on top by
client/model/HyaenodonPoser.java). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale).

A MAMMAL - but no dog, cat or hyena: a hypercarnivorous hyaenodont (order Hyaenodonta, the old "Creodonta"), about a
metre at the shoulder, ~2.1 m from the nose to the rump plus a long tail, ~200 kg and more (uchytel.com, Wikipedia):
 - the HUGE, LONG SKULL (H. gigas' was ~50-60 cm: a third of the head-and-body) - a long, low, fairly narrow muzzle,
   a tall SAGITTAL CREST and flaring cheekbones over the massive jaw muscles, small eyes set well forward on the side
   of the long face, short rounded ears set far back
 - long canines (flattened side to side) and a row of blade-like shearing cheek teeth (three pairs of carnassials,
   not the one pair of a dog or cat) - a deep lower jaw
 - a thick, muscular neck carrying that heavy head forward and low
 - a long, barrel-shaped body, the back nearly level (no cat's sloping back, no hyena's high shoulders)
 - relatively short, sturdy legs that walk SEMI-PLANTIGRADE: the wrist and the heel carried low, long flat-footed
   paws with blunt, non-retractile claws (no cat's tiptoe stance)
 - a LONG, thick-based tail carried low
Hatchlings ("pups") get the shared rig's big-headed proportions; the "horn" group (the long canines) is shrunk on pups."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: long and barrel-shaped, the back nearly level
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -24.0, 12.0), field=True, region="body")
ellipsoid(hips, (0, -0.75, 1.0), (6.75, 7.0, 8.25), n=8, m=3)                      # pelvis & haunches
ellipsoid(hips, (0, -6.0, -0.5), (4.5, 2.5, 6.5), n=4, m=2, clip=(-99, -4.75))     # the rump's top line

body = part("body", "hips", (0, -1.0, -5.0), (-0.05, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.0, -8.5), (7.5, 7.75, 10.5), n=8, m=3)                     # the long barrel
ellipsoid(body, (0, 0.5, -19.5), (8.0, 9.0, 8.0), n=8, m=3)                    # the deep chest, the shoulders
ellipsoid(body, (0, -7.25, -20.0), (5.25, 2.75, 6.5), n=4, m=2, clip=(-99, -6.25))  # the withers (a low hump of muscle)
ellipsoid(body, (0, 7.25, -20.5), (5.5, 3.0, 5.0), n=4, m=2, clip=(6.0, 99))  # the brisket, low between the fore legs
rib = part("ribcage", "body", (0, 6.5, -10.0), field=True, region="body")
ellipsoid(rib, (0, 0.75, 0), (6.75, 3.25, 9.0), n=5, m=3, clip=(-2, 99))            # belly (it breathes: scaled)
# the short mane along the spine (a ridge of coarser fur, raised when it bristles - painted darker)
for k, (z, h) in enumerate(((-24.5, 1.25), (-18.5, 1.25), (-12.5, 1.0), (-6.5, 0.75))):
    cube(body, -1.25, -8.25 - h + (0.5 if k == 0 else 0.0) + 0.5 * k, z, 2.5, h + 1.5, 6.25)

# ============================================================== neck: thick and muscular, carried forward and low
neck1 = part("neck1", "body", (0, -1.75, -25.5), (-0.16, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -3.5), (6.5, 7.25, 5.5), n=5, m=3, axis="z")
cube(neck1, -1.25, -7.0, -7.0, 2.5, 2.0, 7.0)                                    # the mane on the nape
neck2 = part("neck2", "neck1", (0, 0.0, -6.0), (-0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.5, -3.0), (5.75, 6.5, 4.75), n=5, m=3, axis="z")
ellipsoid(neck2, (0, 4.75, -2.5), (3.75, 2.0, 3.75), n=3, m=2)                     # the throat

# ============================================================== head: the huge, long skull
head = part("head", "neck2", (0, 0.25, -5.0), (0.36, 0, 0), field=True, region="head")
bevel(head, -5.0, -6.0, -9.25, 10.0, 8.75, 9.75)                                 # the braincase & the jaw muscles
cube(head, -6.25, -2.75, -10.75, 12.5, 4.75, 6.5)                                # the flaring cheekbones (zygomatic arches)
cube(head, -0.75, -8.0, -10.5, 1.5, 2.25, 10.25)                                 # the tall SAGITTAL CREST
cube(head, -2.0, -6.75, -10.0, 4.0, 1.0, 9.75)                                   # its base, the temporal ridges
bevel(head, -4.25, -5.5, -14.25, 8.5, 7.75, 5.25)                                # the brow & the face before the eyes
bevel(head, -3.25, -4.5, -19.0, 6.5, 6.25, 5.25, faces_full={"bottom": "mouth"})   # the LONG, low muzzle: its root
bevel(head, -2.75, -4.0, -23.5, 5.5, 5.75, 5.0, faces_full={"bottom": "mouth"})    # ... narrowing to the nose
cube(head, -3.25, 0.75, -23.0, 6.5, 2.25, 12.25, "skin", {"bottom": "mouth"})    # the upper lips
cube(head, -2.25, -4.75, -22.75, 4.5, 1.0, 9.0)                                  # the bridge of the nose
cube(head, -1.5, -3.75, -24.0, 3.0, 2.25, 0.75, "nostril")                        # the nose leather
for sx in (-1, 1):                                                               # the upper incisors
    for k in range(3):
        cube(head, q(sx * (0.4 + 0.8 * k)) - (0.5 if sx < 0 else 0.0), 2.75, -23.0, 0.5, 1.0, 0.5, "tooth")
    # the shearing cheek teeth: a row of blades along the lip line (three pairs of carnassials)
    for k, z in enumerate((-18.5, -16.5, -14.5, -12.5)):
        cube(head, sx * 2.5 - (0.5 if sx < 0 else 0.0), 2.75, z, 0.5, 0.75 if k < 2 else 1.0, 1.25, "tooth")
EYE_X = 4.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -4.75, -14.0, 0.5, 2.75, 3.25, "eye")       # the small eye, well forward on the long face
    cube(head, xo(-4.5, 0.75), -5.75, -14.5, 0.75, 1.0, 4.0)                     # the brow over it
    cube(head, xo(-4.5, 0.75), -2.0, -14.0, 0.75, 0.75, 3.25)                     # the lower lid
    n = part(f"nostril{LR}", "head", (sx * 1.0, -3.0, -24.0), field=True, region="head")
    cube(n, -0.375, -0.5, -0.5, 0.75, 1.0, 1.0, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -7.0, -12.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 3.0, 3.75, "lid")
    # short, rounded ears set far back on the skull
    ear = part(f"ear{LR}", "head", (sx * 3.75, -6.0, -2.75), (-0.2, 0, sx * 0.3), region="head")
    cube(ear, -1.5, -3.0, -0.75, 3.0, 3.25, 1.5)
    cube(ear, -1.0, -4.0, -0.5, 2.0, 1.25, 1.0)
    # the long upper CANINES, flattened side to side, curving down past the lower jaw (the "horn" group: small on a pup)
    cn = part(f"canine{LR}", "head", (sx * 2.75, 2.75, -21.25), (0.14, 0, sx * 0.06), region="tooth", group="horn")
    taper(cn, [1.0, 1.0, 0.75, 0.5], [1.25, 1.25, 1.0, 0.75], "tooth", sign=1, depth_scale=1.5)
    cube(cn, -0.5, -0.75, -0.75, 1.0, 1.0, 1.5, "tooth")                         # the root, in the gum

# the lower jaw: long and deep (the bone-cracking bite), the masseters bulging at the hinge
jaw = part("jaw", "head", (0, 2.75, -5.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.0, 0.25, -12.0, 6.0, 2.25, 10.75, "skin", {"top": "mouth"})
cube(jaw, -2.25, 0.25, -17.0, 4.5, 2.0, 5.25, "skin", {"top": "mouth"})          # the narrow front, inside the canines
bevel(jaw, -2.75, 1.0, -11.75, 5.5, 3.5, 9.75)                                   # the jaw's depth
bevel(jaw, -2.0, 1.0, -16.75, 4.0, 3.0, 5.25)
bevel(jaw, -4.75, -2.0, -4.25, 9.5, 6.0, 5.75)                                   # the hinge and the masseters
cube(jaw, -1.75, 3.5, -16.25, 3.5, 1.0, 3.0)                                     # the rounded chin
for sx in (-1, 1):
    # the lower canines (just inside the uppers) and incisors
    cube(jaw, q(sx * 1.5) - (0.75 if sx < 0 else 0.0), -1.5, -16.5, 0.75, 1.75, 0.75, "tooth")
    cube(jaw, q(sx * 0.6) - (0.5 if sx < 0 else 0.0), -0.5, -16.75, 0.5, 0.75, 0.5, "tooth")
    # the lower cheek teeth: blades that shear past the uppers
    for z in (-13.5, -11.5, -9.5, -7.5):
        cube(jaw, sx * 2.25 - (0.5 if sx < 0 else 0.0), -0.75, z, 0.5, 1.0, 1.25, "tooth")
tongue = part("tongue", "jaw", (0, 0.0, -2.5), field=True, region="head")
cube(tongue, -1.5, -0.25, -12.5, 3.0, 1.0, 12.25, "tongue")

# ============================================================== legs: short and sturdy, SEMI-PLANTIGRADE (wrist & heel low)
Q.hind_legs(hip=(6.0, 1.25, 1.5),
            thigh=dict(len=11.0, rot=-0.32, r=(4.0, 7.0, 5.5)),
            shin=dict(len=10.0, rot=0.84, r=(2.75, 5.25, 3.0)),
            meta=dict(len=5.5, rot=-0.98, r=(2.0, 3.25, 2.25)),
            foot=dict(rot=0.46, w=5.25, h=2.5, d=6.75), toes=4, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(6.5, 4.25, -20.5),
            upper=dict(len=10.5, rot=0.34, r=(3.75, 6.5, 4.75)),
            fore=dict(len=10.5, rot=-0.56, r=(3.0, 5.75, 3.5)),
            hand=dict(rot=0.22, w=6.0, h=2.75, d=6.75), toes=4, toe_len=2.25, hoof=False, splay=0.05)

# long, flat-footed paws: toe pads with blunt, NON-retractile claws (always out, worn blunt)
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    t["cubes"] = []
    h = 2.0 if "Finger" in nm else 1.75
    cube(t, -1.125, 0.0, -2.5, 2.25, h, 2.75)                                    # the toe pad
    cube(t, -0.75, -0.25, -2.75, 1.5, 0.5, 2.25)
    cube(t, -0.5, 0.25, -3.5, 1.0, 1.0, 1.0, "claw")                             # the blunt claw
for sx, nm in ((1, "left"), (-1, "right")):
    # the broad, low wrist and the heel pad (the semi-plantigrade sole)
    cube(BYNAME[f"{nm}Hand"], -2.25, -2.75, -1.25, 4.5, 3.0, 2.75)
    cube(BYNAME[f"{nm}Foot"], -2.0, -1.0, 1.5, 4.0, 3.0, 2.25)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: long, thick at the base, carried low
TAIL_W = [5.0, 4.25, 3.5, 2.75, 2.25]
TAIL_H = [5.5, 4.5, 3.75, 3.0, 2.5]
TAIL_L = [6.25, 6.25, 6.0, 5.75, 5.25]
TAIL_R = [-0.5, -0.24, -0.12, -0.02, 0.06]
Q.tail_chain((0, -4.0, 8.25), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

EYES = [(sx * (EYE_X + 0.25), -4.75 + 1.375, -14.0 + 1.625) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.1)
print("hyaenodon: rig", RIG)
