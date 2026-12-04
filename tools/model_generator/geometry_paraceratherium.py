"""Paraceratherium transouralicum (= "Indricotherium", "Baluchitherium") - the largest land mammal that ever lived -
geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with the browsing lip,
the ears and the neck swing layered on top by client/model/ParaceratheriumPoser.java). Minecraft model space: y down,
front = -z, 1 unit = 1/16 block (before the renderer's model scale: 1.65, so 1 unit ~ 0.1 block ~ 10 cm).

A MAMMAL - a giant hornless rhinoceros of the Oligocene of Asia (Mongolia, China, Kazakhstan, Pakistan; Walking with
Beasts' "Land of Giants"), as in the skeletons and the restorations:
 - ~4.8 m at the shoulder (the revised figure), ~7.4 m long, 11-20 t; the back slopes down from the high WITHERS (the
   great neck ligament's spines) to the hips
 - long, pillar-like LEGS built for walking (long metapodials), three-toed feet like a rhino's: a round pad, three
   blunt hoof-nails at the front
 - a LONG NECK (~2-2.5 m) held up and forward - the head carried ~6.5-7 m up - with a wide atlas and axis for the
   ligaments that held up the head
 - the head: a long (1.3 m), low skull with NO HORN; a domed forehead; a retracted nasal notch (the nostrils set back
   and high), the PREHENSILE UPPER LIP (or a short proboscis, like a tapir's) that drapes over the front of the mouth -
   it browsed tree tops, curling the lip round twigs; a pair of conical, tusk-like INCISORS in each jaw, the upper
   pair pointing down, the lower pair forward; eyes set at the side; ears big and mobile (Prothero's elephant-like ears
   for shedding heat, here a little smaller)
 - a short, thin tail with a tuft, hanging down
 - thick, hairless, grey skin in heavy FOLDS (no skin is known: rhinoceros-like, as every restoration shows it) - the
   folds at the shoulders, the elbows and the thighs are modelled as raised bands, the creases are painted
Hatchlings ("calves") get the shared rig's big-headed proportions; the tusks (the "horn" group) are small on a calf."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: high withers, the back sloping down to the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -34.0, 15.0), field=True, region="body")
ellipsoid(hips, (0, -0.5, 1.0), (8.75, 9.25, 9.5), n=8, m=3)                      # pelvis & haunches (narrow: a long-legged browser)
ellipsoid(hips, (0, -7.5, 0.0), (5.25, 3.0, 8.5), n=4, m=2, clip=(-99, -6.5))     # the rump's ridge

body = part("body", "hips", (0, -1.0, -5.0), (-0.17, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -10.5), (9.25, 9.75, 12.0), n=8, m=3)                   # the barrel
ellipsoid(body, (0, -0.5, -23.0), (9.75, 11.0, 8.75), n=8, m=3)                    # the deep chest and the shoulders
ellipsoid(body, (0, -9.5, -22.0), (5.25, 4.75, 10.0), n=4, m=2, clip=(-99, -8.0))  # the WITHERS (the neck ligament's spines)
ellipsoid(body, (0, 8.0, -24.0), (6.25, 3.5, 5.5), n=4, m=2, clip=(7.0, 99))     # the brisket between the fore legs
# the rhino's heavy skin folds: a band round the body behind the shoulders, and one in front of the thighs
ellipsoid(body, (0, 0.25, -16.5), (9.75, 10.5, 1.25), n=2, m=3)
ellipsoid(body, (0, 1.25, 0.5), (9.5, 9.75, 1.25), n=2, m=3)
rib = part("ribcage", "body", (0, 7.5, -11.0), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (8.0, 3.75, 10.0), n=5, m=3, clip=(-2, 99))          # the belly (it breathes: scaled)

# ============================================================== neck: long, carried up and forward
neck1 = part("neck1", "body", (0, 2.5, -30.5), (-0.72, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.25, -5.0), (5.75, 7.25, 6.25), n=5, m=3, axis="z")
ellipsoid(neck1, (0, 0.5, -0.5), (6.5, 8.0, 2.0), n=2, m=3, axis="z")       # the fold at the neck's root
ellipsoid(neck1, (0, -5.75, -2.5), (3.0, 2.25, 7.0), n=3, m=2, clip=(-99, -5.0))   # the ligament ridge along the top
neck2 = part("neck2", "neck1", (0, 0.0, -10.0), (-0.1, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.25, -4.75), (4.75, 6.0, 5.75), n=5, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0.0, -9.5), (0.02, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0.25, -4.0), (4.25, 5.5, 5.0), n=5, m=3, axis="z")
ellipsoid(neck3, (0, 4.25, -3.5), (3.0, 1.75, 3.75), n=3, m=2)                    # the throat

# ============================================================== head: long and low, no horn, the prehensile lip, the tusks
head = part("head", "neck3", (0, 0.25, -7.5), (0.82, 0, 0), field=True, region="head")
bevel(head, -3.75, -3.75, -6.0, 7.5, 7.0, 6.5)                                    # the braincase, the jaw muscles
cube(head, -2.5, -4.75, -7.5, 5.0, 1.25, 6.0)                                     # the domed forehead
cube(head, -4.25, -0.75, -10.0, 8.5, 3.25, 5.5)                                   # the cheekbones (zygomatic arches)
bevel(head, -3.0, -3.5, -13.5, 6.0, 6.25, 8.0, faces_full={"bottom": "mouth"})    # the long face
bevel(head, -2.5, -3.0, -17.5, 5.0, 5.25, 4.5, faces_full={"bottom": "mouth"})    # the snout
cube(head, -1.25, -4.0, -16.5, 2.5, 1.0, 5.5)                                     # the narrow nasal bones over the notch
cube(head, -1.75, -1.25, 0.0, 3.5, 3.0, 1.0)                                      # the occiput
EYE_X = 3.1
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -2.5, -9.75, 0.5, 2.75, 3.25, "eye")       # the eye, at the side
    cube(head, xo(-3.5, 0.75), -3.25, -10.0, 0.75, 0.75, 3.75)                    # the brow over it
    cube(head, xo(-3.5, 0.75), 0.25, -9.5, 0.75, 0.5, 2.75)                       # the lower lid
    # the nostrils: set back and high, in the retracted nasal notch (the soft nose of a lipped browser)
    n = part(f"nostril{LR}", "head", (sx * 1.25, -2.75, -17.25), field=True, region="head")
    cube(n, -0.5, -0.5, -0.75, 1.0, 1.0, 1.5, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -4.75, -8.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 3.0, 3.75, "lid")
    # big, mobile ears (to shed heat), set high at the back of the skull
    ear = part(f"ear{LR}", "head", (sx * 2.75, -3.5, -1.5), (-0.2, 0, sx * 0.55), field=True, region="head")
    cube(ear, -1.75, -5.0, -0.5, 3.5, 4.5, 1.0)
    cube(ear, -1.25, -6.0, -0.25, 2.5, 1.25, 0.75)
    cube(ear, -1.0, -0.75, -0.75, 2.0, 1.25, 1.5)                                 # its base
    # the upper TUSKS: conical incisors pointing down at the front of the upper jaw (bigger in males)
    tk = part(f"tusk{LR}", "head", (sx * 1.5, 2.0, -17.0), (-0.12, 0, -sx * 0.06), region="tooth", group="horn")
    taper(tk, [1.25, 1.0, 0.75, 0.5], [1.0, 0.75, 0.75, 0.5], "tooth", sign=1)

# the PREHENSILE UPPER LIP: a fleshy, mobile overhang draping over the front of the mouth (ParaceratheriumPoser curls
# it round the twigs it browses, and it twitches as it sniffs)
lip = part("upperLip", "head", (0, -1.25, -17.25), field=True, region="head")
bevel(lip, -2.5, -1.5, -3.0, 5.0, 4.75, 3.25)
cube(lip, -1.75, 2.75, -3.25, 3.5, 1.25, 2.25)                                    # its pointed tip, hanging down
cube(lip, -2.25, 2.25, -0.5, 4.5, 1.0, 1.0, "skin", {"bottom": "mouth"})          # the lip line under it

# the lower jaw: long and slim, the forward-pointing lower tusks at its tip
jaw = part("jaw", "head", (0, 2.75, -4.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -2.75, 0.0, -13.0, 5.5, 2.25, 12.75, "skin", {"top": "mouth"})
bevel(jaw, -2.5, 0.75, -12.75, 5.0, 2.75, 11.5)                                   # the jaw's depth
bevel(jaw, -4.0, -2.0, -2.75, 8.0, 5.25, 4.25)                                    # the hinge and the masseters
cube(jaw, -2.0, 0.0, -14.5, 4.0, 2.75, 1.75, "skin", {"top": "mouth"})             # the chin
for sx in (-1, 1):
    lt = part("lowerTusk" + ("L" if sx > 0 else "R"), "jaw", (sx * 1.0, 0.75, -14.25), (1.25, 0, 0), region="tooth", group="horn")
    taper(lt, [0.75, 0.5, 0.5], [0.75, 0.75, 0.5], "tooth", sign=-1)
tongue = part("tongue", "jaw", (0, 0.0, -2.0), field=True, region="head")
cube(tongue, -1.5, -0.25, -8.0, 3.0, 1.0, 8.0, "tongue")

# ============================================================== legs: long pillars, three-toed rhino feet
Q.hind_legs(hip=(6.25, 2.0, 2.0),
            thigh=dict(len=13.5, rot=-0.26, r=(4.0, 7.5, 5.5)),
            shin=dict(len=12.5, rot=0.46, r=(2.75, 6.25, 3.25)),
            meta=dict(len=7.0, rot=-0.22, r=(2.25, 4.0, 2.5)),
            foot=dict(rot=0.02, w=5.5, h=2.75, d=5.25), toes=3, toe_len=1.75, hoof=True)
Q.fore_legs(shoulder=(6.5, 4.5, -24.5),
            upper=dict(len=15.0, rot=0.22, r=(4.0, 7.5, 5.25)),
            fore=dict(len=19.0, rot=-0.24, r=(2.75, 9.75, 3.0)),
            hand=dict(rot=0.02, w=5.75, h=2.75, d=5.5), toes=3, toe_len=1.75, hoof=True, splay=0.03)

# rhino feet: a round pad with three blunt hoof-nails at the front (the middle one the biggest)
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    mid = nm.endswith("1")
    t["cubes"] = []
    cube(t, -1.25, 0.25, -1.75, 2.5, 2.0, 2.0)                                     # the toe, under the skin of the foot
    w = 2.25 if mid else 1.75
    cube(t, -w / 2, 0.75, -2.5, w, 1.5, 1.25, "claw")                              # the hoof-nail
for nm in ("leftFoot", "rightFoot", "leftHand", "rightHand"):
    f = BYNAME[nm]
    f["cubes"] = []
    bevel(f, -2.75, -0.5, -3.25, 5.5, 3.25, 5.5)                                    # the round foot pad, elephant-like
for sx, nm in ((1, "left"), (-1, "right")):
    # the folds of skin over the elbows and the knees
    ellipsoid(BYNAME[f"{nm}UpperArm"], (0, 12.0, 0.25), (4.0, 1.25, 4.5), n=2, m=2)
    ellipsoid(BYNAME[f"{nm}Thigh"], (0, 11.5, -0.25), (4.0, 1.25, 4.25), n=2, m=2)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: short and thin, hanging down, a tuft at the end
TAIL_W = [4.0, 3.0, 2.25]
TAIL_H = [4.25, 3.25, 2.5]
TAIL_L = [5.0, 4.75, 4.25]
TAIL_R = [-1.25, -0.12, -0.08]
Q.tail_chain((0, -4.5, 9.75), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
cube(BYNAME["tail3"], -1.25, -1.25, 3.75, 2.5, 2.5, 2.5, "feather")              # the tuft of hair at the tip

# ============================================================== the saddle (shown only when saddled: the renderer)
# the biggest saddle in the mod (ARK's): a long double saddle on the back behind the withers, following the slope down
# to the hips - two seats (the rider's and a passenger's behind), a blanket stepped down the barrel, a girth strap.
# (Packed last on the UV sheet - PACK_LAST - so the rest of the model's UVs are unchanged by it.)
sad = part("saddle", "body", (0, -9.0, -8.0), field=True, region="body")
cube(sad, -3.5, -0.75, -4.5, 7.0, 1.0, 6.5, "saddle")                              # the pad: under the front seat
cube(sad, -3.5, 0.0, 2.0, 7.0, 1.0, 2.75, "saddle")                                #   and the rear one, lower down the slope
cube(sad, -5.75, 0.25, -5.0, 11.5, 0.75, 8.0, "saddle")                            # the blanket, stepped down the barrel
for sx in (-1, 1):
    xo = (lambda a, w: a if sx > 0 else -a - w)
    cube(sad, xo(5.5, 2.5), 2.25, -5.5, 2.5, 0.75, 9.0, "saddle")
    cube(sad, xo(7.75, 0.75), 2.25, -5.5, 0.75, 4.5, 9.0, "saddle")
    cube(sad, xo(8.0, 1.25), 6.0, -5.5, 1.25, 0.75, 9.0, "saddle")
    cube(sad, xo(8.75, 0.75), 6.25, -5.5, 0.75, 4.25, 9.0, "saddle")
    cube(sad, xo(9.25, 0.5), 9.75, -5.25, 0.5, 0.75, 8.5, "strap")               # the binding along its edge
    cube(sad, xo(9.0, 0.75), 10.5, -2.25, 0.75, 6.5, 1.25, "strap")              # the girth strap
    cube(sad, xo(8.75, 1.25), 13.0, -2.5, 1.25, 1.25, 1.75, "buckle")
# the front seat (the rider's): seat, pommel with its horn, cantle
cube(sad, -3.25, -2.5, -4.25, 6.5, 1.75, 4.75, "saddle")
cube(sad, -2.0, -3.5, -4.5, 4.0, 1.25, 1.0, "saddle")
cube(sad, -0.5, -4.75, -4.5, 1.0, 1.25, 1.0, "buckle")
cube(sad, -2.75, -4.0, 0.25, 5.5, 1.5, 1.25, "saddle")
# the passenger's seat behind, with its own cantle
cube(sad, -3.25, -1.5, 1.25, 6.5, 1.5, 3.75, "saddle")
cube(sad, -2.75, -3.0, 4.5, 5.5, 1.5, 1.25, "saddle")
PACK_LAST = ["saddle"]

EYES = [(sx * (EYE_X + 0.25), -2.5 + 1.375, -9.75 + 1.625) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)
SEATS = []
for _pt in ((0, -2.5, -2.0), (0, -1.5, 3.0)):
    _w = Q.world("saddle", _pt)
    SEATS.append((round(-_w[2] / 16.0, 3), round((24.0 - _w[1]) / 16.0, 3)))
print("paraceratherium: rig", RIG, "| seats (forward, up) in model blocks", SEATS)
