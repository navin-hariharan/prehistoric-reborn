"""Lystrosaurus - "shovel lizard", the dicynodont that survived the Great Dying (the end-Permian mass extinction,
~252 million years ago) and then was everywhere: in the earliest Triassic perhaps nine animals in ten on land were
Lystrosaurus (Karoo Basin of South Africa, India, China, Russia, Antarctica). Geometry on the shared QUADRUPED rig
(quadruped_rig.py; animated by QuadrupedModel.java.tpl, with the sprawling gait, the swinging spine, the den and the
tusk gape laid over it by LystrosaurusPoser), built from its fellow synapsid the Dimetrodon's sprawling frame
(geometry_dimetrodon.py: the same rig, legs laid out the same way - but no sail, and a stocky little barrel of a body;
painted with the Dimetrodon's recipe and its own skins). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's scale, Lystrosaurus.LYSTRO_MODEL_SCALE: ~1.25 blocks from beak to tail tip; the parts below are
scaled up 1.4x at the end - SCALE_UP).

NOT a dinosaur: a SYNAPSID, a distant cousin of the mammals, about the size of a pig (most ~1 m):
 - a short, high, blunt skull with the snout bent STEEPLY DOWN, ending in a horny BEAK (no teeth in it); a pair of
   TUSKS (the caniniform processes of the upper jaw) pointing down beside the beak; the eyes and nostrils set high
 - a short, thick neck; a stocky BARREL of a body, low-slung
 - legs: the fore legs SPRAWLING out to the sides, the hind legs more upright; broad feet with stout DIGGING claws
 - a very short, stubby tail
 - wrinkled, naked skin (the Dimetrodon recipe's wrinkles), a few rows of low bumps over the back"""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME
RECIPE = "geometry_dimetrodon"

# ============================================================== trunk: a stocky little barrel, slung low
part("root", None, (0, 24, 0), region="body")
HIP_Y = -13.75                                      # the hip joint ~13.75 units above the ground
hips = part("hips", "root", (0, HIP_Y, 8), field=True, region="body")
ellipsoid(hips, (0, -0.5, 0.5), (8.0, 7.25, 7.0), n=7, m=3)                   # the broad pelvis & haunches

body = part("body", "hips", (0, -0.5, -5), (-0.02, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.5, -8.5), (9.5, 8.5, 10.5), n=8, m=3)                   # the barrel
ellipsoid(body, (0, 0.5, -18.0), (8.75, 7.75, 6.5), n=7, m=3)                 # chest & the big shoulders (the digging arms)
ellipsoid(body, (0, -6.75, -10.0), (4.0, 2.0, 11.0), n=4, m=2, clip=(-99, -6.0))   # the back's muscle line
rib = part("ribcage", "body", (0, 5.0, -10), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (8.5, 3.5, 9.0), n=5, m=3, clip=(-1.5, 99))      # the low belly (it breathes)

# ============================================================== neck: very short and thick
neck1 = part("neck1", "body", (0, -1.0, -23.5), (0.05, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -2.0), (6.25, 6.25, 3.5), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -3.75), (0.04, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -1.75), (5.75, 6.0, 3.0), n=5, m=3, axis="z")

# ============================================================== head: short and high, the snout bent steeply down to a beak
head = part("head", "neck2", (0, 0.0, -3.25), (0.08, 0, 0), field=True, region="head")
bevel(head, -4.5, -6.0, -6.5, 9.0, 8.5, 7.0)                                   # the high braincase & the jaw muscles
bevel(head, -4.0, -6.25, -10.5, 8.0, 7.5, 4.5)                                 # the broad, flat face between the eyes
cube(head, -3.25, -6.75, -11.0, 6.5, 1.0, 9.5)                                 # the skull roof
# the snout: bent sharply downward in front of the eyes (each block lower than the last)
bevel(head, -3.5, -4.25, -13.75, 7.0, 7.25, 3.75, faces_full={"bottom": "mouth"})
bevel(head, -3.0, -2.25, -15.5, 6.0, 6.5, 2.5, faces_full={"bottom": "mouth"})
cube(head, -2.5, -0.5, -16.75, 5.0, 5.0, 1.75, "claw", {"bottom": "mouth"})     # the horny upper beak (keratin)
cube(head, -2.0, 3.5, -16.5, 4.0, 1.25, 1.5, "claw")                            # its cutting edge, down at the front
EYE_X = 4.25
EYE_Y, EYE_Z = -4.25, -9.0                                                      # high, and well forward
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.75, 1.0), -6.25, -10.5, 1.0, 1.25, 3.5)                   # the brow over the eye (high-set)
    cube(head, xo(-EYE_X, 0.5), -5.0, -10.0, 0.5, 2.0, 2.0, "eye")             # the eye
    cube(head, xo(-4.5, 0.5), -1.0, -9.5, 0.5, 3.0, 4.0)                       # the cheek / the zygomatic arch
    n = part(f"nostril{LR}", "head", (sx * 1.75, -3.75, -14.0), field=True, region="head")    # set high on the snout
    cube(n, -0.375, -0.5, -0.5, 0.75, 1.0, 0.75, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -6.25, -9.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")

# the TUSKS: the caniniform processes of the upper jaw, a stout tusk each side pointing down beside the beak
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    cube(head, sx * 3.25 - 1.0, 0.5, -15.0, 2.0, 2.5, 2.5)                     # the bony boss the tusk grows from
    t = part(f"toothTusk{LR}", "head", (sx * 3.25, 2.75, -13.75), (-0.22, 0, sx * 0.1), region="tooth")
    taper(t, [1.5, 1.25, 1.0, 0.5], [1.5, 1.25, 1.0, 0.75], "tooth", sign=1)

jaw = part("jaw", "head", (0, 2.0, -5.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.0, 0.0, -10.0, 6.0, 1.5, 9.5, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 0.5, -10.0, 6.5, 3.0, 9.0)                                   # the deep lower jaw
cube(jaw, -2.25, -0.25, -12.25, 4.5, 3.25, 2.5, "claw", {"top": "mouth"})      # the horny lower beak (the shovel)
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.5, -0.5, -8.0, 3.0, 1.0, 8.0, "tongue")

# ============================================================== legs: the fore legs sprawling out, the hind legs more upright;
# broad, stout-clawed digging feet
SPRAWL_H, SPRAWL_F = 0.45, 0.95
Q.hind_legs(hip=(6.75, 1.25, 1.0),
            thigh=dict(len=5.75, rot=0.08, r=(3.25, 4.25, 3.75)),
            shin=dict(len=3.75, rot=0.06, r=(2.5, 3.0, 2.75)),
            meta=dict(len=2.0, rot=-0.14, r=(2.0, 1.75, 2.0)),
            foot=dict(rot=0.0, w=5.5, h=1.75, d=4.75), toes=5, toe_len=2.75, hoof=False, splay=SPRAWL_H)
Q.fore_legs(shoulder=(7.25, 4.25, -18.5),
            upper=dict(len=6.0, rot=-0.05, r=(3.0, 4.25, 3.25)),
            fore=dict(len=5.25, rot=0.02, r=(2.5, 3.5, 2.5)),
            hand=dict(rot=0.0, w=5.5, h=1.75, d=4.5), toes=5, toe_len=2.5, hoof=False, splay=SPRAWL_F)
for sx, nm in ((1, "left"), (-1, "right")):
    sh = BYNAME[f"{nm}Shin"]
    sh["rot"] = (sh["rot"][0], 0, sx * SPRAWL_H)
    for j in range(5):                       # stout digging claws on the hands
        t = BYNAME[f"{nm}Finger{j}"]
        tl = 2.5 * (1.0 - 0.3 * abs((j - 2) / 2))
        tc = part(f"{nm}FingerClaw{j}", f"{nm}Finger{j}", (0, 0.25, -tl), (-1.0, 0, 0), region="foot")
        taper(tc, [1.25, 0.75], [1.25, 0.75], "claw", sign=1)

# ============================================================== tail: very short and stubby
TAIL_W = [8.0, 6.0, 4.25, 2.75]
TAIL_H = [8.5, 6.25, 4.5, 3.0]
TAIL_L = [4.0, 3.5, 3.0, 2.5]
TAIL_R = [-0.32, -0.14, -0.08, -0.04]
Q.tail_chain((0, -0.5, 6.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== a few rows of low bumps down the back (the wrinkled hide's warts)
bi = 0
for zz in Q.frange(-18.0, -2.0, 4.0):
    for xx in (-3.0, 0.0, 3.0):
        y = Q.surface_top(BYNAME["body"], zz, xx) + 0.5
        Q.scute("body", f"bump{bi}", (xx, y, zz), (0, 0, 0), 1.25, 0.75, "back", mat="skin"); bi += 1
for zz in Q.frange(-4.0, 6.0, 4.0):
    for xx in (-2.5, 2.5):
        y = Q.surface_top(BYNAME["hips"], zz, xx) + 0.5
        Q.scute("hips", f"bump{bi}", (xx, y, zz), (0, 0, 0), 1.25, 0.75, "back", mat="skin"); bi += 1

# ============================================================== built at 1.4x (about the ground point): the legs long enough in model
# units for the template's stride lift (a short leg folds right over at the run); the renderer scales it back down
SCALE_UP = 1.4
for _p in PARTS:
    if _p["parent"] is not None:
        _p["pivot"] = tuple(q(v * SCALE_UP) for v in _p["pivot"])
    for _c in _p["cubes"]:
        for _k in ("x", "y", "z"):
            _c[_k] = q(_c[_k] * SCALE_UP)
        for _k in ("w", "h", "d"):
            _c[_k] = max(Q.STEP, q(_c[_k] * SCALE_UP))
EYES = [(sx * EYE_X * SCALE_UP, (EYE_Y + 1.0) * SCALE_UP, EYE_Z * SCALE_UP) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=5.0)      # short legs: quick, short steps

# (the Dimetrodon's recipe paints a sail by these: it has none)
SAIL_Z0, SPINE_STEP = 0.0, 1.0


def sail_frac(Zh, Yh):
    import numpy as np
    return np.zeros(len(Zh))


# ============================================================== skins (the Dimetrodon's recipe: the wrinkled synapsid hide)
_NOSAIL = dict(sail=((120, 110, 100), (120, 110, 100), (120, 110, 100)), sail_bands=(100, 90, 80), sail_style="bars",
               rib=((150, 140, 130), (80, 72, 64)), flush=(200, 110, 90))
SKINS = {
    # Dominion (the Amber Clave market's fighting Lystrosaurus): a pinkish-grey, wrinkled, almost naked hide, darker over
    # the back - a furless vole with tusks
    "dominion": ("dominion", dict(_NOSAIL, base=(164, 130, 118), stripe=(110, 84, 76), belly=(208, 182, 168),
                                  accent=(150, 116, 104), back=(122, 94, 86), back_amt=0.55, stripe_amt=0.2, blotch_amt=0.5,
                                  wrinkle_amt=0.3, claw0=(40, 34, 30), claw1=(150, 134, 116))),
    # Survivor (the tame of the survival games, ARK: Survival Evolved): sandy brown, a darker back, a cream belly
    "survivor": ("red_beds", dict(_NOSAIL, base=(156, 120, 82), stripe=(92, 66, 44), belly=(222, 204, 170),
                                  accent=(140, 104, 70), back=(110, 80, 54), back_amt=0.6, stripe_amt=0.45, blotch_amt=0.5,
                                  dorsal_stripes=False, claw0=(34, 28, 24), claw1=(130, 116, 96))),
    # Karoo (the red mudstones of the Karoo Basin): dusty red-brown with dark saddles, a buff belly
    "karoo": ("red_beds", dict(_NOSAIL, base=(146, 94, 66), stripe=(76, 46, 32), belly=(214, 186, 150),
                               accent=(126, 80, 56), back=(98, 60, 42), back_amt=0.5, stripe_amt=0.75, blotch_amt=0.45,
                               claw0=(32, 26, 22), claw1=(120, 100, 82))),
    # Great Dying (the ash-grey world after the extinction): grey, mottled darker, a pale belly
    "great_dying": ("bromacker", dict(_NOSAIL, base=(120, 118, 112), stripe=(66, 64, 60), belly=(196, 192, 180),
                                      accent=(104, 102, 96), back=(84, 82, 78), back_amt=0.55, stripe_amt=0.3,
                                      blotch_amt=0.9, claw0=(28, 28, 26), claw1=(116, 112, 104))),
    # Triassic herds (Walking with Monsters: the survivors' herds crossing the Early Triassic desert): olive-tan,
    # faint stripes across the back
    "triassic": ("dominion", dict(_NOSAIL, base=(150, 136, 96), stripe=(88, 78, 52), belly=(214, 204, 168),
                                  accent=(134, 120, 84), back=(108, 96, 64), back_amt=0.5, stripe_amt=0.6, blotch_amt=0.4,
                                  dorsal_stripes=True, claw0=(34, 30, 24), claw1=(128, 116, 94))),
}
print("lystrosaurus: bumps", bi, "rig", RIG)
