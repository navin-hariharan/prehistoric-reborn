"""Deinosuchus (D. riograndensis / D. rugosus / D. schwimmeri) - the "terror crocodile" of the Late Cretaceous (Campanian,
82-73 million years ago) coasts of the Western Interior Seaway - geometry on the shared QUADRUPED rig (quadruped_rig.py;
animated by QuadrupedModel.java.tpl, with its own crocodilian layer on top: client/model/DeinosuchusPoser.java - the
high walk and the belly crawl, the swinging spine, lying in wait with only the eyes and nostrils out, the gape while it
basks, the jaw hold and the DEATH ROLL, the bellow with the back arched). Minecraft model space: y down, front = -z,
1 unit = 1/16 block (before the renderer's model scale, 1.35: ~11.9 units a block - the animal is ~12.5 blocks from
snout to tail tip, ~10.5 m: the biggest estimates for D. riograndensis).

Not a dinosaur: a giant ALLIGATOROID (a relative of the alligators), as the fossils show (Schwimmer 2002; Cossette &
Brochu 2020; Wikipedia):
 - a long, BROAD, alligator-like snout, flattened, U-shaped in front - and swollen at the tip, a BULBOUS nasal end
   unlike any living crocodilian (the "inflated" premaxillae round the nostrils, the two unexplained pits in front of
   them); the nostrils on a raised disc on top of the snout tip, the eyes raised on top of the skull at the back, so it
   can lie with only the eyes and nostrils out of the water
 - thick, robust teeth: the front ones long and conical (the "banana-sized" teeth), the REAR ones SHORT, ROUNDED and
   BLUNT for crushing turtles; the upper teeth overlap the lower jaw (an alligatoroid's overbite)
 - the jaw joint at the very back of the skull, behind the eyes: the whole head opens
 - a broad, flat trunk on short, semi-erect limbs (the "high walk"; the belly crawl when it slides into the water), the
   hind legs longer, four partly webbed hind toes and five fore fingers
 - the ARMOUR: rows of LARGE, HEAVY, DEEPLY PITTED osteoderms down the back, some nearly HEMISPHERICAL (its trademark:
   even a fragment identifies it); a cluster of big nuchal scutes behind the head
 - a long, deep, flat-sided swimming tail with a double crest of keeled scutes that merges into a single one
Hatchlings get the shared rig's big-headed proportions (their osteoderms are small: the poser shrinks the scute rows)."""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: broad and flat, slung low between the legs
part("root", None, (0, 24, 0), region="body")
HIP_Y = -12.0                                        # the hip joint ~12 units (1 block) up in the high walk
hips = part("hips", "root", (0, HIP_Y, 20.0), field=True, region="body")
ellipsoid(hips, (0, -0.5, 1.5), (11.0, 6.75, 9.0), n=7, m=3)                    # pelvis & the big tail-base muscles
body = part("body", "hips", (0, 0.0, -5.0), (0.0, 0, 0), field=True, region="body")
ellipsoid(body, (0, -0.25, -14.0), (12.25, 6.75, 17.0), n=9, m=3)               # the broad, flat barrel
ellipsoid(body, (0, 0.25, -33.0), (10.75, 6.25, 10.0), n=7, m=3)                # chest & shoulders
rib = part("ribcage", "body", (0, 4.0, -18.0), field=True, region="body")
ellipsoid(rib, (0, 0.75, 0), (11.0, 3.0, 15.0), n=6, m=3, clip=(-1.0, 99))       # the pale belly (it breathes: scaled)

# ============================================================== neck: short, thick, with the nuchal shield
neck1 = part("neck1", "body", (0, -0.75, -42.0), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.25, -2.75), (9.5, 5.75, 4.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -5.0), (0.0, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.25, -2.5), (8.75, 5.25, 3.75), n=5, m=3, axis="z")

# ============================================================== head: the broad, flat, bulbous-tipped skull
head = part("head", "neck2", (0, -0.25, -4.5), (0.0, 0, 0), field=True, region="head")
FACES_MOUTH = {"bottom": "mouth"}
bevel(head, -8.0, -4.25, -9.0, 16.0, 5.5, 10.0, faces_full=FACES_MOUTH)        # the cranial table & the jaw muscles
bevel(head, -7.5, -3.5, -13.0, 15.0, 4.75, 5.0, faces_full=FACES_MOUTH)        # the cheeks round the eyes
bevel(head, -6.5, -3.0, -17.5, 13.0, 4.25, 5.25, faces_full=FACES_MOUTH)       # the broad snout
bevel(head, -5.25, -2.75, -21.75, 10.5, 4.0, 5.0, faces_full=FACES_MOUTH)      # ... narrowing a little
bevel(head, -6.25, -3.75, -25.75, 12.5, 5.0, 4.5, faces_full=FACES_MOUTH)      # the BULBOUS tip (swollen premaxillae)
cube(head, -4.5, -3.25, -26.5, 9.0, 4.25, 1.0, "skin", FACES_MOUTH)            # its rounded, U-shaped front
cube(head, -2.75, -4.5, -25.25, 5.5, 1.0, 3.5)                                  # the raised nasal disc
cube(head, -1.25, -3.5, -21.5, 2.5, 0.75, 13.0)                                 # the low nasal ridge down the snout
for sx in (-1, 1):                                                              # the rough, pitted skull table's edges
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-7.75, 1.0), -4.75, -7.0, 1.0, 1.0, 6.5)
EYE_X, EYE_Y, EYE_Z = 4.25, -5.75, -10.5                                        # raised on top of the skull, far back
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-6.0, 3.75), -5.75, -12.75, 3.75, 1.75, 4.5)                  # the raised orbit
    cube(head, xo(-6.25, 0.5), -6.0, -11.75, 0.5, 1.75, 2.75, "eye")            # the eye, looking up and out
    cube(head, xo(-6.25, 1.25), -6.5, -13.0, 1.25, 0.75, 5.0)                   # the bony brow (palpebral) over it
    cube(head, xo(-8.25, 0.5), 0.5, -13.0, 0.5, 0.75, 13.0, "lip")              # the upper jaw margin (gums bared)
    cube(head, xo(-6.75, 0.5), 0.5, -21.75, 0.5, 0.75, 8.75, "lip")
    n = part(f"nostril{LR}", "head", (sx * 1.25, -4.75, -24.0), field=True, region="head")
    cube(n, -0.5, -0.5, -0.75, 1.0, 0.75, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 1.5), -6.5, -10.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 1.25, 3.0, "lid")

# the lower jaw: hinged at the very back of the skull, as long as it
jaw = part("jaw", "head", (0, 1.25, 1.0), (0.0, 0, 0), field=True, region="head")
FACES_TOP = {"top": "mouth"}
bevel(jaw, -7.75, 0.0, -10.0, 15.5, 3.75, 10.5, faces_full=FACES_TOP)          # the deep rear of the jaw
bevel(jaw, -6.75, 0.0, -18.5, 13.5, 3.25, 9.0, faces_full=FACES_TOP)
bevel(jaw, -5.5, 0.0, -24.5, 11.0, 2.75, 6.5, faces_full=FACES_TOP)
cube(jaw, -4.25, 0.25, -26.0, 8.5, 2.25, 1.75, "skin", FACES_TOP)              # the rounded chin
cube(jaw, -7.25, 2.75, -13.0, 14.5, 1.75, 10.0)                                 # the throat under the rear of the jaw
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -4.5, -0.5, -17.0, 9.0, 0.75, 16.0, "tongue")


# ---- TEETH: thick and robust; long conical ones in front, SHORT, ROUNDED, BLUNT crushers at the back. One part per row
# (region "tooth": skipped far away). Upper teeth hang outside the lower jaw (the overbite); lower ones bite up inside.
def tooth_row(parent, name, pivot, teeth, down):
    """teeth = [(x, z, length, base)]: tapering stacks from the gum line (the part's pivot) - blunt if short."""
    t = part(name, parent, pivot, region="tooth")
    for x, z, ln, b in teeth:
        sgn = 1 if down else -1
        if ln <= 1.0:                                     # a blunt crusher: a low, rounded knob
            cube(t, x - b / 2, 0 if down else -ln, z - b / 2, b, ln, b, "tooth")
            continue
        h1, h2 = q(ln * 0.55), q(ln * 0.45)
        b2 = max(0.5, q(b * 0.6))
        cube(t, x - b / 2, 0 if down else -h1, z - b / 2, b, h1, b, "tooth")
        cube(t, x - b2 / 2, (h1 - 0.1) if down else -(h1 + h2 - 0.1), z - b2 / 2, b2, h2, b2, "tooth")
    return t


UPPER = [(-25.0, 1.5, 1.25, 5.25), (-23.25, 2.75, 1.5, 5.5), (-21.25, 1.5, 1.0, 4.5), (-19.5, 1.75, 1.0, 4.5),
         (-17.75, 3.0, 1.5, 5.25), (-15.75, 2.0, 1.25, 5.75), (-13.75, 1.5, 1.25, 6.5), (-11.75, 1.0, 1.5, 6.75),
         (-9.75, 0.75, 1.5, 7.0), (-7.75, 0.75, 1.5, 7.0)]
LOWER = [(-24.5, 2.0, 1.0, 3.75), (-22.75, 1.25, 1.0, 4.25), (-21.0, 2.75, 1.25, 4.25), (-19.0, 1.25, 1.0, 4.5),
         (-17.0, 1.5, 1.0, 5.25), (-15.0, 1.25, 1.0, 5.5), (-13.0, 1.0, 1.25, 5.75), (-11.0, 0.75, 1.5, 6.0),
         (-9.0, 0.75, 1.5, 6.25)]
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    tooth_row("head", f"toothUpper{LR}", (0, 1.25, 0),
              [(sx * xo, z, ln, b) for z, ln, b, xo in UPPER], down=True)
    tooth_row("jaw", f"toothLower{LR}", (0, 0.0, 0),
              [(sx * xo, z - 1.0, ln, b) for z, ln, b, xo in LOWER], down=False)

# ============================================================== legs: short, semi-erect (the high walk); hind longer
SPRAWL_H, SPRAWL_F = 0.62, 0.58      # the thigh / upper arm turned out from the body (radians from the vertical)
Q.hind_legs(hip=(9.0, -1.0, 1.0),
            thigh=dict(len=7.25, rot=0.10, r=(4.25, 5.5, 4.5)),
            shin=dict(len=5.0, rot=0.06, r=(3.0, 3.75, 3.25)),
            meta=dict(len=0.75, rot=-0.16, r=(2.25, 1.5, 2.25)),
            foot=dict(rot=0.0, w=7.0, h=1.5, d=6.5), toes=4, toe_len=4.75, hoof=False, splay=SPRAWL_H)
Q.fore_legs(shoulder=(9.5, 2.0, -36.0),
            upper=dict(len=5.0, rot=-0.04, r=(3.25, 3.5, 3.5)),
            fore=dict(len=4.25, rot=0.02, r=(2.5, 2.75, 2.75)),
            hand=dict(rot=0.0, w=6.0, h=1.5, d=4.5), toes=5, toe_len=3.25, hoof=False, splay=SPRAWL_F)
for sx, nm in ((1, "left"), (-1, "right")):
    sh = BYNAME[f"{nm}Shin"]
    sh["rot"] = (sh["rot"][0], 0, sx * SPRAWL_H)          # the shins come straight down from the out-turned knees
    ft = BYNAME[f"{nm}Foot"]
    cube(ft, -3.25, 1.0, -7.75, 6.5, 0.5, 3.75)            # the webbing between the hind toes
    for j in range(5):                                     # clawed fingers (fore_legs gives claws only on hooves)
        tl = 3.25 * (1.0 - 0.3 * abs((j - 2) / 2))
        tc = part(f"{nm}FingerClaw{j}", f"{nm}Finger{j}", (0, 0.25, -tl), (-1.1, 0, 0), region="foot")
        taper(tc, [0.75, 0.5], [0.75, 0.5], "claw", sign=1)

# ============================================================== tail: long, deep and flat-sided - the swimming organ
TAIL_W = [17.0, 14.5, 12.0, 10.0, 8.25, 6.75, 5.5, 4.25, 3.25, 2.5]
TAIL_H = [12.5, 11.5, 10.5, 9.75, 9.0, 8.0, 7.0, 5.75, 4.5, 3.25]
TAIL_L = [7.0, 7.0, 6.5, 6.5, 6.5, 6.0, 6.0, 5.5, 5.5, 5.0]
TAIL_R = [-0.10, -0.05, -0.03, -0.01, 0.0, 0.01, 0.02, 0.02, 0.02, 0.02]
Q.tail_chain((0, -1.0, 9.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the ARMOUR: big, pitted, often hemispherical osteoderms
rng = Q.rng
NSCUTE = 0


def osteoderm(p, x, z, w, d, h, x0=None):
    """One osteoderm on part p's top surface at (x, z): a broad pitted base and a rounded (hemispherical) crown."""
    global NSCUTE
    top = Q.surface_top(p, z, x)
    cube(p, x - w / 2, top - h * 0.55, z - d / 2, w, h * 0.55 + 0.75, d, "scute")
    cw, cd = max(0.75, q(w * 0.6)), max(0.75, q(d * 0.6))
    cube(p, x - cw / 2, top - h, z - cd / 2, cw, h * 0.45 + 0.1, cd, "scute")
    NSCUTE += 1


# the back: six rows across (the middle pair biggest), from the shoulders to the hips
for z in Q.frange(-38.0, -3.0, 3.25):
    for x, w, h in ((1.9, 3.0, 2.0), (5.25, 2.75, 1.5)):
        for sx in (-1, 1):
            osteoderm(body, sx * x, z, w, 2.75, h)
for z in Q.frange(-4.0, 6.0, 3.25):                         # over the hips
    for x, w, h in ((1.9, 3.0, 2.0), (5.4, 2.75, 1.5)):
        for sx in (-1, 1):
            osteoderm(hips, sx * x, z, w, 2.75, h)
# the nuchal shield: a cluster of four big hemispherical scutes on the neck
for p, zs in ((neck1, (-1.5, -4.0)),):
    for z in zs:
        for sx in (-1, 1):
            osteoderm(p, sx * 2.6, z, 3.75, 2.5, 2.5)
for sx in (-1, 1):
    osteoderm(neck2, sx * 2.0, -2.0, 2.75, 2.25, 1.5)

# the tail: a double crest of keeled scutes (tail1-tail5) merging into a single one (tail6-tail10)
for i in range(1, len(TAIL_W) + 1):
    t = BYNAME[f"tail{i}"]
    ln = TAIL_L[i - 1]
    top = -TAIL_H[i - 1] / 2
    double = i <= 5
    hgt = 2.75 - 0.15 * i
    for zz in Q.frange(1.0, ln - 0.5, 2.25):
        xs = (TAIL_W[i - 1] * 0.22, -TAIL_W[i - 1] * 0.22) if double else (0.0,)
        for x in xs:
            ty = Q.surface_top(t, zz, x)                     # (rooted in the tail's surface there)
            cube(t, x - 0.5, ty - hgt + 0.5, zz - 1.0, 1.0, hgt, 2.0, "scute")
            NSCUTE += 1
        if double and TAIL_W[i - 1] > 9:                    # a row of low scutes along each side of the tail base
            for sx in (-1, 1):
                x = sx * TAIL_W[i - 1] * 0.36
                y = Q.surface_top(t, zz, x)                  # (sat on the tail's own surface there, sunk half a unit)
                cube(t, x - 1.0, y - 0.75, zz - 1.0, 2.0, 1.25, 2.0, "scute")

EYES = [(sx * (EYE_X + 1.5), EYE_Y + 0.75, EYE_Z) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=3.2)      # short legs on a long body: quick, short steps
print("deinosuchus: osteoderms", NSCUTE, "rig", RIG)
