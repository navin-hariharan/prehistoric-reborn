"""Mammuthus primigenius - the WOOLLY MAMMOTH - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by
QuadrupedModel.java.tpl, with the mammoth's own poses layered on top by client/model/MammothPoser.java: the trunk,
the tusks, the ears, the saddle). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale: a bull 1.15 = ~3.3 m at the shoulder hump, a cow ~0.95 = ~2.7 m).

A MAMMAL of the Pleistocene mammoth steppe (Siberia, Beringia, Europe; Ice Age's Manny, Walking with Beasts' "Mammoth
Journey"), built after the frozen carcasses (Yuka, Lyuba) and the cave paintings:
 - a HIGH DOMED HEAD (a single peak), the face nearly vertical down to the broad tusk sockets and the trunk
 - the TRUNK hanging almost to the ground, tapering, ending in the two "fingers" of the frozen specimens: a long
   pointed upper finger and a short broad lower "thumb" (the nostrils between them)
 - LONG, CURVED, SPIRALLING TUSKS (the "horn" group: a bull's ~2.5-2.7 m along the curve, a cow's far smaller -
   MammothPoser scales them per animal): out of the sockets down and forward, then sweeping out, up and back in, the
   tips turned toward each other
 - SMALL, ROUNDED, HAIRY EARS (38 cm - far smaller than an elephant's: less skin to lose heat through)
 - a HIGH SHOULDER HUMP (fat stored over the withers) and the back sloping steeply down to the low hips
 - pillar legs with round padded feet and small nails; the fore legs a little longer
 - a SHORT TAIL (36 cm) with a long tuft of hair
 - the THICK SHAGGY COAT: long guard hairs hanging in a SKIRT along the flanks and belly, a shawl over the shoulders
   and down the fore legs, a beard of hair down the throat, "trousers" round the upper legs, fringes round the feet
Calves get the shared rig's big-headed proportions and their tusks are barely nubs (the milk tusks)."""

import math

import numpy as np

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME


def fringe(p, side, x, zs, y_top, lens, thick=1.5, depth=2.75, inset=0.75):
    """Long guard hairs hanging in a row of slabs: on side sx at x (outer face), one slab per z in zs, from y_top
    down by lens[i] (a shaggy skirt: every lock its own length)."""
    for z, ln in zip(zs, lens):
        x0 = x - inset if side > 0 else -x - thick + inset
        cube(p, x0, y_top, z - depth / 2, thick, ln, depth)


def curtain(p, x0, x1, z, y_top, lens, thick=1.5, width=2.5):
    """A row of hanging locks across x (front / back fringes): z the slab's front face."""
    n = len(lens)
    for i, ln in enumerate(lens):
        x = x0 + (x1 - x0) * (i + 0.5) / n
        cube(p, x - width / 2, y_top, z, width, ln, thick)


# ============================================================== trunk: the shoulder hump, the back sloping to low hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -28.0, 12.0), field=True, region="body")
ellipsoid(hips, (0, -2.5, 2.0), (9.5, 7.25, 8.5), n=8, m=3)                     # the rump & haunches
ellipsoid(hips, (0, -7.0, 0.5), (6.5, 3.0, 7.5), n=4, m=2, clip=(-99, -6.5))     # the rounded top of the rump (fur)
# the long hair hanging off the rump over the backs of the thighs ("trousers" from behind)
curtain(hips, -8.5, 8.5, 9.0, -3.0, [7.5, 9.0, 8.0, 9.5, 8.5, 7.0], thick=1.5, width=3.0)

body = part("body", "hips", (0, -2.0, -6.0), field=True, region="body")
ellipsoid(body, (0, 0.0, -9.0), (10.75, 10.5, 13.5), n=8, m=3)                   # the barrel
ellipsoid(body, (0, -1.5, -19.5), (11.0, 12.5, 8.5), n=8, m=3)                   # the deep chest and heavy shoulders
ellipsoid(body, (0, -11.75, -19.5), (6.75, 4.5, 8.0), n=5, m=3, clip=(-99, -9.5))  # the HUMP: fat over the withers
ellipsoid(body, (0, -9.5, -10.0), (6.0, 2.5, 7.5), n=4, m=2, clip=(-99, -9.0))    # the back sloping down behind it
ellipsoid(body, (0, 9.0, -21.0), (7.0, 3.5, 6.0), n=4, m=2, clip=(8.0, 99))       # the brisket between the fore legs
# the shawl: long hair falling from the shoulders and the hump down over the tops of the fore legs
for sx in (-1, 1):
    fringe(body, sx, 11.5, [-25.0, -22.5, -20.0, -17.5, -15.0], 2.0, [9.0, 11.0, 12.0, 11.5, 10.0], thick=1.75, depth=2.75)
# the chest's beard of hair, hanging in front between the fore legs
curtain(body, -7.0, 7.0, -28.5, 4.0, [6.5, 8.0, 9.5, 9.0, 8.0, 6.0], thick=1.75, width=2.75)

rib = part("ribcage", "body", (0, 8.0, -9.0), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (9.75, 4.25, 12.0), n=5, m=3, clip=(-2, 99))         # the belly (it breathes: scaled)
# the SKIRT: long guard hairs (up to 90 cm) hanging along the flanks between the legs, and under the belly
for sx in (-1, 1):
    fringe(rib, sx, 10.25, [-7.5, -5.0, -2.5, 0.0, 2.5, 5.0], -3.5, [10.5, 12.0, 11.0, 12.5, 11.5, 10.0], thick=1.5, depth=2.75)
for zz, lens in ((-6.0, [6.0, 7.5, 7.0, 6.5]), (-1.0, [7.0, 8.0, 7.5, 7.0]), (4.0, [6.5, 7.5, 8.0, 6.0])):
    curtain(rib, -7.5, 7.5, zz, 2.0, lens, thick=2.0, width=3.75)

# ============================================================== neck: short and thick, under a mane of hair
neck1 = part("neck1", "body", (0, -3.0, -26.0), (-0.08, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, -0.5, -3.0), (8.25, 9.5, 5.0), n=5, m=3, axis="z")
ellipsoid(neck1, (0, -8.5, -2.5), (5.0, 2.5, 4.5), n=3, m=2, clip=(-99, -7.5))     # the mane over the nape
# the throat's beard
curtain(neck1, -5.5, 5.5, -6.5, 5.0, [6.0, 8.0, 8.5, 7.0], thick=1.75, width=2.75)

# ============================================================== head: the high dome, the tusk sockets, the trunk
head = part("head", "neck1", (0, -1.5, -5.5), (0.08, 0, 0), field=True, region="head")
ellipsoid(head, (0, -4.5, -5.5), (7.25, 7.5, 6.5), n=8, m=3)                    # the cranium
ellipsoid(head, (0, -10.5, -7.0), (4.75, 2.5, 4.25), n=3, m=2, clip=(-99, -9.5))  # the single high DOME (a peak)
ellipsoid(head, (0, 1.5, -6.5), (6.75, 5.25, 5.0), n=5, m=3)                    # the cheeks & the jaw muscles
bevel(head, -5.25, -3.0, -12.5, 10.5, 11.0, 6.75)                                # the broad face (the tusk sheaths)
bevel(head, -4.0, -6.75, -11.75, 8.0, 5.0, 3.0)                                  # the forehead sloping to the dome
for sx in (-1, 1):                                                               # the tusk sockets (alveoli), bulging
    cube(head, (2.0 if sx > 0 else -5.75), 4.0, -12.0, 3.75, 5.0, 4.0)
cube(head, -3.0, 6.75, -11.5, 6.0, 0.75, 5.0, "mouth")                           # the palate (seen when it trumpets)
# the topknot: a tuft of longer hair on the dome (the cave paintings' peaked head; Ice Age)
curtain(head, -3.0, 3.0, -9.0, -12.5, [3.0, 4.0, 3.25], thick=4.5, width=2.25)
EYE_X = 6.25
EYE_Y, EYE_Z = -2.5, -9.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), EYE_Y, EYE_Z, 0.5, 1.5, 1.75, "eye")         # the small eye, set at the side
    cube(head, xo(-EYE_X + 0.25, 0.75), EYE_Y - 1.0, EYE_Z - 0.5, 0.75, 1.0, 2.75)  # the heavy brow over it
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.05), EYE_Y - 0.25, EYE_Z + 0.875),
               field=True, region="head")
    cube(lid, -0.5, 0, -1.0, 1.0, 2.0, 2.0, "lid")
    # the SMALL, ROUNDED, HAIRY EARS (38 cm), set low behind the eyes, lying back against the head
    ear = part(f"ear{LR}", "head", (sx * 6.25, -4.5, -2.5), (0.0, -sx * 0.35, sx * 0.12), field=True, region="head")
    cube(ear, -0.625, -1.75, -0.5, 1.25, 5.25, 4.25)
    cube(ear, -0.5, -2.5, 0.0, 1.0, 1.0, 3.0)                                    # its rounded top
    cube(ear, -0.5, 3.25, 0.25, 1.0, 1.25, 3.25)                                 # the hairy lower lobe

# the lower jaw: short, tucked under the trunk; the pointed lower lip
jaw = part("jaw", "head", (0, 6.5, -6.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.5, 0.0, -5.75, 7.0, 3.0, 6.25, "skin", {"top": "mouth"})
bevel(jaw, -4.5, -1.5, -2.5, 9.0, 4.5, 4.5)                                       # the hinge and the masseters
cube(jaw, -1.5, 0.25, -7.25, 3.0, 2.25, 1.75, "skin", {"top": "mouth"})          # the pointed lower lip
tongue = part("tongue", "jaw", (0, 0.0, -1.0), field=True, region="head")
cube(tongue, -2.0, -0.25, -4.75, 4.0, 1.0, 4.75, "tongue")

# the TRUNK: six tapering segments hanging from the face (each a field: MammothPoser curls and swings them), ending in
# the two "fingers" (the long pointed upper one, the short broad lower "thumb") with the nostrils between them
TRUNK = [  # (segment length, width, depth, rest xRot)
    (5.5, 6.25, 6.0, -0.14),
    (5.25, 5.25, 5.0, 0.07),
    (5.0, 4.5, 4.25, 0.06),
    (4.5, 3.75, 3.5, 0.03),
    (3.75, 3.0, 3.0, -0.12),
    (2.5, 2.75, 2.75, -0.30),
]
prev, pv = "head", (0, 5.0, -11.75)
for i, (ln, w, d, rx) in enumerate(TRUNK):
    t = part(f"trunk{i + 1}", prev, pv, (rx, 0, 0), field=True, region="head")
    if w >= 3.0:
        bevel(t, -w / 2, -0.75, -d / 2, w, ln + 0.75, d)
    else:
        cube(t, -w / 2, -0.5, -d / 2, w, ln + 0.5, d)
    if i < 3:                                                                    # the rings (wrinkles) round the trunk
        cube(t, -w / 2 - 0.25, ln * 0.55, -d / 2 - 0.25, w + 0.5, 0.75, d + 0.5)
    prev, pv = f"trunk{i + 1}", (0, ln, 0)
tip = BYNAME["trunk6"]
cube(tip, -0.625, 2.25, -1.75, 1.25, 2.0, 1.0)                                    # the upper "finger": long and pointed
cube(tip, -1.125, 2.25, 0.5, 2.25, 1.0, 1.0)                                      # the lower "thumb": short and broad
for sx in (-1, 1):
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "trunk6", (sx * 0.625, 2.5, -0.25), field=True, region="head")
    cube(n, -0.375, 0.0, -0.375, 0.75, 0.25, 0.75, "nostril")

# the TUSKS: out of the sockets down and forward, then sweeping out, up and back in, the tips turned in toward each
# other - a spiral (the root of each in the "horn" group: shrunk on calves; MammothPoser sizes them per animal: a bull's
# long and heavy, a cow's short and slender). Each segment runs forward (-z) from its pivot.
TUSK = [  # (length, width, xRot, yRot outward(+), zRot twist)
    (6.5, 3.0, 1.0, 0.26, 0.0),
    (6.5, 2.75, -0.30, 0.10, 0.06),
    (6.25, 2.5, -0.40, -0.12, 0.08),
    (5.75, 2.0, -0.44, -0.36, 0.08),
    (4.75, 1.5, -0.38, -0.50, 0.06),
    (3.25, 1.0, -0.28, -0.50, 0.0),
]
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    prev, pv = "head", (sx * 3.75, 7.0, -10.0)
    for i, (ln, w, rx, ry, rz) in enumerate(TUSK):
        nm = f"tusk{LR}{i + 1}" if i else f"tusk{LR}"
        t = part(nm, prev, pv, (rx, -sx * ry, sx * rz), field=(i == 0), region="tooth",
                 group="horn" if i == 0 else None)
        cube(t, -w / 2, -w / 2, -ln - 0.25, w, w, ln + 0.5, "horn")
        prev, pv = nm, (0, 0, -ln)

# ============================================================== legs: pillars; round padded feet with small nails
Q.hind_legs(hip=(7.0, 1.0, 0.5),
            thigh=dict(len=13.0, rot=-0.03, r=(6.25, 8.5, 7.25)),
            shin=dict(len=9.5, rot=0.06, r=(4.75, 6.25, 5.25)),
            meta=dict(len=2.25, rot=-0.03, r=(4.5, 1.75, 4.5)),
            foot=dict(rot=0.0, w=9.0, h=3.0, d=9.0), toes=3, toe_len=0.75, hoof=True)
Q.fore_legs(shoulder=(7.25, -1.0, -21.0),
            upper=dict(len=14.0, rot=0.06, r=(5.25, 8.0, 6.0)),
            fore=dict(len=12.0, rot=-0.08, r=(4.5, 6.75, 4.75)),
            hand=dict(rot=0.02, w=9.5, h=3.5, d=9.5), toes=5, toe_len=0.75, hoof=True, splay=0.03)

# the hair "trousers" round the upper legs (long hair, flaring toward the knee), and the fringes round the feet
for sx, nm in ((1, "left"), (-1, "right")):
    ua = BYNAME[f"{nm}UpperArm"]
    ellipsoid(ua, (sx * 0.25, 9.0, 0.5), (6.0, 5.5, 6.5), n=3, m=3)
    curtain(ua, -5.0, 5.0, 5.25, 6.0, [6.5, 8.0, 7.0], thick=1.5, width=3.25)    # hanging behind the elbow
    th = BYNAME[f"{nm}Thigh"]
    ellipsoid(th, (sx * 0.5, 8.0, 0.0), (7.0, 5.5, 7.75), n=3, m=3)
    curtain(th, -5.5, 5.5, 6.25, 5.0, [7.0, 8.5, 7.5], thick=1.5, width=3.5)
    for limb, w in ((f"{nm}Forearm", 6.0), (f"{nm}Shin", 6.25)):                 # the shaggy cuff round the ankle
        L = BYNAME[limb]
        ln = 12.0 if "Forearm" in limb else 9.5
        ellipsoid(L, (0, ln - 2.0, 0), (w, 2.25, w), n=3, m=3)

# round elephant feet: the nails are small, flat and pale, set round the front of the pad
for nm in [p["name"] for p in PARTS if "Toe" in p["name"] or "Finger" in p["name"]]:
    t = BYNAME[nm]
    t["cubes"] = []
    cube(t, -1.0, 0.75, -1.25, 2.0, 1.75, 1.0, "claw")


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: short, hanging, with a long tuft of hair
TAIL_W = [3.5, 3.0, 2.5]
TAIL_H = [3.5, 3.0, 2.5]
TAIL_L = [3.0, 2.75, 2.25]
TAIL_R = [-1.25, -0.1, -0.08]
Q.tail_chain((0, -4.0, 10.25), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
cube(BYNAME["tail3"], -1.75, -1.75, 2.0, 3.5, 3.5, 5.0)                          # the long tuft (60 cm hairs)

# ============================================================== the saddle (shown only when saddled: the renderer)
# a long pad over the back behind the hump with two seats: the rider's and a passenger's behind
sad = part("saddle", "body", (0, -10.25, -12.0), field=True, region="body")


def _top(p, z):
    return Q.surface_top(p, z)


cube(sad, -7.0, -0.5, -9.0, 14.0, 1.5, 17.0, "saddle")                            # the blanket
for sx in (-1, 1):
    cube(sad, (6.25 if sx > 0 else -7.75), 0.0, -8.5, 1.5, 9.0, 16.0, "saddle")   # its sides hanging down the flanks
    cube(sad, (7.5 if sx > 0 else -8.25), 8.5, -8.0, 0.75, 1.0, 15.0, "strap")     # the fringe binding
for zc in (-5.0, 3.5):                                                           # the two seats
    cube(sad, -4.5, -2.25, zc - 3.0, 9.0, 1.75, 6.0, "saddle")
    cube(sad, -3.5, -4.0, zc + 2.0, 7.0, 2.0, 1.5, "saddle")                        # the cantle (back)
    cube(sad, -2.5, -3.5, zc - 3.25, 5.0, 1.5, 1.25, "saddle")                      # the pommel
    cube(sad, -0.5, -4.75, zc - 3.25, 1.0, 1.5, 1.0, "buckle")                       # the horn to hold on to
for sx in (-1, 1):                                                               # the girth straps round the belly
    for zz in (-5.5, 3.5):
        cube(sad, (7.75 if sx > 0 else -8.75), 9.0, zz, 1.0, 12.0, 1.5, "strap")
        cube(sad, (7.5 if sx > 0 else -9.0), 15.0, zz - 0.25, 1.5, 1.5, 2.0, "buckle")

EYES = [(sx * (EYE_X + 0.25), EYE_Y + 0.75, EYE_Z + 0.875) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)


# ============================================================== the feeding point: the trunk's tip, in the head's frame
def _mat(name):
    chain = []
    n = name
    while n is not None:
        chain.append(BYNAME[n]); n = BYNAME[n]["parent"]
    M = np.eye(4)
    for p in reversed(chain):
        L = np.eye(4); L[:3, :3] = Q._rot(*p["rot"]); L[:3, 3] = p["pivot"]
        M = M @ L
    return M


_Hinv = np.linalg.inv(_mat("head"))
_tip = (_Hinv @ _mat("trunk6") @ np.array([0.0, 4.0, -0.75, 1.0]))[:3]          # between the fingers
_chin = (_Hinv @ _mat("trunk6") @ np.array([0.0, 4.25, 0.25, 1.0]))[:3]
# (MOUTH = mouthY, mouthZ, chinY, chinZ: the feeding layer puts this point on the plant - the mammoth feeds with the
# tip of its trunk, not its mouth; emit_java.py reads it from RIG)
RIG["MOUTH"] = (round(float(_tip[1]), 3), round(float(_tip[2]), 3), round(float(_chin[1]), 3), round(float(_chin[2]), 3))
SEATS = []
for zc in (-5.0, 3.5):
    w = Q.world("saddle", (0, -2.25, zc))
    SEATS.append((round(-w[2] / 16.0, 3), round((24.0 - w[1]) / 16.0, 3)))
print("mammoth: rig", RIG, "| seats (forward, up) in model blocks", SEATS,
      "| trunk tip height", round(24.0 - Q.world("trunk6", (0, 4.0, 0))[1], 2),
      "| hump top", round(24.0 - Q.world("body", (0, -16.25, -19.5))[1], 2),
      "| tusk tips", [[round(v, 1) for v in Q.world(f"tusk{s}6", (0, 0, -3.25))] for s in "LR"])
