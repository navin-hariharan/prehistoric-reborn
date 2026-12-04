"""Arsinoitherium zitteli - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl,
with ArsinoitheriumPoser's horn display, horn clash, the bellow and the wading / wallowing poses on top). Minecraft model
space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

A MAMMAL, not a dinosaur: the great two-horned embrithopod (Beadnell 1902; Andrews 1906) of the Late Eocene - Early
Oligocene of the Fayum, Egypt (and Arabia, Ethiopia: A. giganteum) - a distant cousin of the elephants, hyraxes and
sea cows. About 1.75 m at the shoulder and 3 m long (A. zitteli, 0.5-1.5 t), built like a heavy rhinoceros:
 - the HUGE PAIR of NASAL HORNS - side by side, joined at their broad bases over the nose (they rise from the nasals
   and the front of the frontals), sweeping UP and FORWARD to blunt tips, a little apart at the points; HOLLOW (the
   sinuses run up into them) and probably sheathed in keratin (the striations of the bony cores); about 0.6-0.7 m long
   in big males (some are smaller and more upright - females?)
 - a second, SMALL PAIR of knob-like horns behind them, over the eyes (on the frontals)
 - a long, fairly low skull, the small eyes set low under the horns, small ears; a full set of 44 high-crowned
   browsing teeth (the incisors and canines a neat row in front), a broad muzzle with a mobile, tapir-like upper lip
   (the nostrils and the incisive foramen suggest one - speculative)
 - a short, thick neck that turned mostly from side to side; the head carried low
 - a massive barrel of a body, the back fairly level, highest over the shoulders
 - GRAVIPORTAL, pillar-like limbs like an elephant's, the five-toed, plantigrade feet padded and nailed; the fore legs
   held a little out to the sides (the elbows), the forefeet broad (the forearm's huge olecranon)
 - a short, thin tail with a tuft; the skin thick and HAIRLESS, like an elephant's or a rhino's (the BBC "Sea
   Monsters" fact file: "thick, hairless skin resembling elephant hide"), deeply wrinkled at the joints
Hatchlings ("calves") get the shared rig's big-headed proportions; the "horn" group is shrunk on calves."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q, rng

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: a heavy barrel, the back level, high withers
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -41.0, 22.0), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.5), (14.75, 12.25, 13.0), n=8, m=3)                  # the rump & haunches
ellipsoid(hips, (0, -10.75, 0.0), (6.5, 3.0, 9.5), n=4, m=2, clip=(-99, -9.75))   # the croup (the sacrum's line)
ellipsoid(hips, (0, 5.5, -4.0), (13.25, 7.0, 11.0), n=5, m=3, clip=(0, 99))         # the flank before the thighs (the stifle fold)
ellipsoid(hips, (0, 7.0, 6.0), (9.5, 6.5, 9.0), n=4, m=3, clip=(0, 99))            # the rump's underside between the thighs

body = part("body", "hips", (0, -1.0, -8.0), (-0.03, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.0, -15.0), (16.25, 15.5, 17.0), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 1.0, -32.0), (15.0, 16.25, 10.5), n=8, m=3)                  # the chest & the heavy shoulders
ellipsoid(body, (0, -13.25, -28.0), (7.5, 3.25, 12.0), n=4, m=2, clip=(-99, -12.25))  # the withers (the shoulder hump)
ellipsoid(body, (0, 13.5, -34.0), (8.5, 3.5, 6.5), n=4, m=2, clip=(12.0, 99))    # the brisket, low between the fore legs
for sx in (-1, 1):                                                              # the folds of hide behind the shoulders
    cube(body, (14.5 if sx > 0 else -15.5), -6.0, -25.5, 1.0, 17.0, 1.25)
    cube(body, (13.75 if sx > 0 else -14.75), 8.0, -25.25, 1.0, 5.0, 1.0)
rib = part("ribcage", "body", (0, 12.0, -16.0), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (14.25, 6.0, 15.0), n=5, m=3, clip=(-2, 99))         # the belly (it breathes: scaled)

# ============================================================== neck: short, thick, folded; the head carried low
neck1 = part("neck1", "body", (0, 0.5, -40.5), (0.05, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -3.0), (11.25, 12.25, 6.0), n=5, m=3, axis="z")
cube(neck1, -11.5, -3.0, -3.75, 23.0, 10.0, 1.0)                                # a heavy fold of skin round the neck
neck2 = part("neck2", "neck1", (0, 0.5, -6.0), (0.04, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.5, -2.5), (10.0, 11.0, 5.0), n=5, m=3, axis="z")
cube(neck2, -10.25, -2.0, -2.25, 20.5, 9.0, 1.0)                                # another fold
ellipsoid(neck2, (0, 7.5, -1.5), (6.5, 3.0, 4.5), n=3, m=2)                      # the dewlap under the throat

# ============================================================== head: long and low; the two great horns
head = part("head", "neck2", (0, 0.5, -5.0), (0.14, 0, 0), field=True, region="head")
bevel(head, -8.75, -7.5, -12.0, 17.5, 14.5, 12.5)                                # the cranium (the jaw muscles, the brow)
bevel(head, -7.75, -6.75, -21.0, 15.5, 13.5, 10.0, faces_full={"bottom": "mouth"})   # the face, under the horns
bevel(head, -6.5, -5.75, -27.5, 13.0, 11.75, 7.5, faces_full={"bottom": "mouth"})  # the broad muzzle
cube(head, -5.5, -3.25, -30.0, 11.0, 7.0, 3.0, "skin", {"bottom": "mouth"})      # the front of the muzzle, rounded down
cube(head, -5.0, 2.5, -30.25, 10.0, 3.75, 4.25)                                 # the mobile upper lip (tapir-like)
cube(head, -3.5, 3.5, -31.0, 7.0, 2.5, 1.0)                                     # its overhanging front
cube(head, -5.5, -8.75, -13.0, 11.0, 1.5, 11.0)                                 # the skull roof
cube(head, -5.25, -9.25, -25.0, 10.5, 3.0, 12.5)                                # the broad root of the great horns
cube(head, -4.25, -8.0, -28.0, 8.5, 2.0, 3.5)                                   # the nasal ramp running up to it
for sx in (-1, 1):                                                              # the incisor row under the lip
    for k in range(3):
        cube(head, q(sx * (0.6 + 1.1 * k)) - (0.75 if sx < 0 else 0.0), 6.0, -29.25, 0.75, 1.25, 0.75, "tooth")
EYE_X = 7.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -3.75, -15.25, 0.5, 2.0, 2.5, "eye")     # the small eye, set low and forward
    cube(head, xo(-8.25, 1.25), -5.5, -16.25, 1.25, 1.25, 4.5)                  # the brow over it
    cube(head, xo(-8.0, 0.75), -1.25, -15.5, 0.75, 0.75, 3.0)                    # the lower lid / the tear line
    cube(head, xo(-9.25, 1.5), 0.5, -12.0, 1.5, 5.5, 8.5)                       # the cheek (the deep zygomatic)
    cube(head, xo(-7.0, 1.0), 2.5, -28.0, 1.0, 2.75, 12.5)                      # the line of the lips
    n = part(f"nostril{LR}", "head", (sx * 2.5, -2.25, -30.0), field=True, region="head")
    cube(n, -0.5, -1.0, -0.5, 1.0, 2.0, 1.0, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), -5.0, -14.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.5, 3.0, "lid")
    # small, rounded ears set well back on the skull (they flick: ArsinoitheriumPoser)
    ear = part(f"ear{LR}", "head", (sx * 6.0, -6.75, -2.0), (-0.2, 0, sx * 0.55), field=True, region="head")
    cube(ear, -1.75, -3.5, -0.75, 3.5, 3.75, 1.5)
    cube(ear, -1.25, -4.5, -0.5, 2.5, 1.25, 1.0)
    # the SMALL REAR HORNS: blunt knobs over the eyes (the "horn" group: smaller still on a calf)
    hr = part(f"hornRear{LR}", "head", (sx * 4.25, -8.75, -10.5), (-0.25, 0, -sx * 0.3), region="spike", group="horn")
    taper(hr, [3.5, 2.75, 1.75], [1.75, 1.5, 1.0], "horn", sign=-1, depth_scale=1.15)
    # the GREAT NASAL HORNS: side by side, joined at their broad roots over the nose, sweeping up and forward to blunt
    # tips a little apart; deep front-to-back at the root (a triangle in side view), hollow inside (the sinuses).
    # A field: the poser tosses them in the display (the whole head moves) - and a calf's are small.
    hn = part(f"horn{LR}", "head", (sx * 2.75, -9.0, -20.5), (0.68, 0, -sx * 0.2), field=True, region="spike", group="horn")
    taper(hn, [5.0, 4.75, 4.5, 4.25, 4.0, 3.5, 3.0, 2.5, 2.0, 1.5], [3.0, 3.0, 3.0, 3.0, 3.0, 3.0, 2.75, 2.5, 2.25, 1.75],
          "horn", sign=-1, depth_scale=1.8)
    hn["chain"] = (0.0, 1.0)

# the lower jaw: long and deep (the high-crowned cheek teeth need room), the lower lip, the incisors
jaw = part("jaw", "head", (0, 4.5, -9.5), (0.04, 0, 0), field=True, region="head")
cube(jaw, -5.25, 0.25, -19.5, 10.5, 3.0, 19.5, "skin", {"top": "mouth"})
bevel(jaw, -5.0, 1.0, -19.25, 10.0, 4.5, 18.0)                                   # the deep lower jaw
bevel(jaw, -7.0, -2.25, -4.5, 14.0, 7.5, 7.5)                                    # the angle of the jaw, the masseters
cube(jaw, -4.0, 0.25, -21.25, 8.0, 3.5, 2.25, "skin", {"top": "mouth"})         # the lower lip
for sx in (-1, 1):                                                              # the lower incisors and canines
    for k in range(3):
        cube(jaw, q(sx * (0.6 + 1.1 * k)) - (0.75 if sx < 0 else 0.0), -0.75, -20.5, 0.75, 1.0, 0.75, "tooth")
tongue = part("tongue", "jaw", (0, 0.0, -2.5), field=True, region="head")
cube(tongue, -2.75, -0.25, -15.5, 5.5, 1.25, 15.5, "tongue")

# ============================================================== legs: columns like an elephant's, five-toed, padded
Q.hind_legs(hip=(10.0, 1.0, 1.0),
            thigh=dict(len=16.5, rot=-0.06, r=(7.75, 10.75, 9.25)),
            shin=dict(len=14.0, rot=0.12, r=(5.0, 7.75, 5.75)),
            meta=dict(len=4.5, rot=-0.04, r=(4.75, 3.25, 4.75)),
            foot=dict(rot=-0.02, w=10.0, h=3.25, d=10.0), toes=5, toe_len=1.75)
Q.fore_legs(shoulder=(11.75, 2.0, -33.0),
            upper=dict(len=16.5, rot=0.10, r=(7.0, 10.0, 8.0)),
            fore=dict(len=15.0, rot=-0.10, r=(5.0, 7.75, 5.5)),
            hand=dict(rot=0.0, w=10.0, h=3.25, d=9.25), toes=5, toe_len=1.75, splay=0.07)

# the feet: round, padded columns (an elephant's): the toes are hidden in the pad, only their broad nails show at the
# front; the forearm's huge olecranon at the back of the elbow
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    t["cubes"] = []
    cube(t, -1.25, 0.5, -1.75, 2.5, 2.0, 1.75)                                   # the toe's front, in the pad
    cube(t, -1.0, 0.75, -2.5, 2.0, 1.5, 0.75, "claw")                            # its broad, flat nail
for nm in ("leftFoot", "rightFoot", "leftHand", "rightHand"):
    f = BYNAME[nm]
    cube(f, -4.25, 0.5, -3.5, 8.5, 2.5, 8.0)                                     # the round sole pad
for sx, nm in ((1, "left"), (-1, "right")):
    cube(BYNAME[f"{nm}Forearm"], -2.5, -1.0, 2.75, 5.0, 4.0, 2.5)                 # the olecranon
    cube(BYNAME[f"{nm}Shin"], -2.25, -1.5, 3.25, 4.5, 3.0, 2.0)                   # the heel of the hock
    # the pillars: each segment a solid column overlapping the next (graviportal legs, no waist at the joints)
    bevel(BYNAME[f"{nm}Shin"], -5.0, -2.5, -4.75, 10.0, 18.0, 9.5)
    bevel(BYNAME[f"{nm}Meta"], -5.25, -2.0, -5.0, 10.5, 7.0, 10.0)
    bevel(BYNAME[f"{nm}Forearm"], -4.75, -2.5, -4.5, 9.5, 18.5, 9.0)
    bevel(BYNAME[f"{nm}Hand"], -5.25, -2.5, -5.0, 10.5, 5.75, 10.0)
    bevel(BYNAME[f"{nm}Foot"], -5.5, -1.0, -5.25, 11.0, 4.25, 10.5)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: short and thin, hanging, a tuft at the end
TAIL_W = [6.0, 4.5, 3.5, 2.75]
TAIL_H = [6.5, 4.75, 3.5, 2.75]
TAIL_L = [4.5, 4.5, 4.0, 3.5]
TAIL_R = [-1.15, -0.12, -0.08, -0.05]
Q.tail_chain((0, -6.0, 13.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
cube(BYNAME["tail4"], -1.25, -1.25, 3.0, 2.5, 2.5, 2.5)                          # the tuft

EYES = [(sx * (EYE_X + 0.25), -3.75 + 1.0, -15.25 + 1.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.0)
print("arsinoitherium: rig", RIG)
