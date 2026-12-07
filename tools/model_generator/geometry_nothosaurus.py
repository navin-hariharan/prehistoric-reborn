"""Nothosaurus (N. mirabilis / N. giganteus) - the "false lizard" of the Middle Triassic (Anisian-Ladinian, ~240-210
million years ago) shores of the Tethys sea (the Muschelkalk of Germany, the Alps, China) - geometry on the shared
QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with its own layer on top: client/model/
NothosaurusPoser.java - the high walk and the seal's galumph on land, lying hauled out on the shore, floating at the
surface, the bark, carrying a fish in its jaws). Built on the Deinosuchus' crocodile frame (geometry_deinosuchus.py: the
same part names, so its sprawl calibration carries over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's model scale, 0.42: ~3.4 blocks from snout to tail tip - a small Nothosaurus, ~3 m).

A SAUROPTERYGIAN - the plesiosaurs' cousin from before they went fully to sea - built like a seal crossed with a lizard:
 - a long, slender body, low and supple; a LONG NECK (two long segments)
 - a long, FLAT, narrow skull, the eyes and nostrils set high on it; the jaws lined with long, slender NEEDLE TEETH,
   the biggest at the front - huge procumbent FANGS that splay outward and interlock when the mouth shuts (a fish trap)
 - paddle-like limbs: the fore limbs short and strong (it pulled itself through the water and up the shore with them),
   the hind feet long and WEBBED
 - a long, deep, flat-sided swimming tail - no armour: smooth, finely scaled skin
Hatchlings get the shared rig's big-headed proportions."""
import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

RECIPE = "geometry_deinosuchus"     # painted with the Deinosuchus' crocodilian recipe (dsuch_skin), in its own schemes

# ============================================================== trunk: long, slender, slung low between the legs
part("root", None, (0, 24, 0), region="body")
HIP_Y = -10.0
hips = part("hips", "root", (0, HIP_Y, 18.0), field=True, region="body")
ellipsoid(hips, (0, -0.25, 1.5), (7.0, 5.25, 7.5), n=6, m=3)                     # pelvis & the tail-base muscles
body = part("body", "hips", (0, 0.0, -4.0), (0.0, 0, 0), field=True, region="body")
ellipsoid(body, (0, -0.25, -12.0), (7.75, 5.75, 14.0), n=8, m=3)                # the long, supple barrel
ellipsoid(body, (0, 0.25, -27.0), (7.0, 5.25, 8.0), n=6, m=3)                   # chest & shoulders
rib = part("ribcage", "body", (0, 3.5, -15.0), field=True, region="body")
ellipsoid(rib, (0, 0.5, 0), (6.75, 2.5, 12.0), n=5, m=3, clip=(-1.0, 99))       # the pale belly (it breathes: scaled)

# ============================================================== the long neck: two long segments
neck1 = part("neck1", "body", (0, -0.75, -34.0), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.0, -4.5), (5.25, 4.5, 5.75), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.0, -9.0), (0.06, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.0, -4.25), (4.5, 4.0, 5.5), n=5, m=3, axis="z")

# ============================================================== head: long, flat, narrow; the eyes and nostrils high
head = part("head", "neck2", (0, -0.25, -8.5), (0.06, 0, 0), field=True, region="head")
FACES_MOUTH = {"bottom": "mouth"}
bevel(head, -4.5, -3.5, -6.5, 9.0, 4.75, 7.5, faces_full=FACES_MOUTH)          # the flat skull table & jaw muscles
bevel(head, -3.5, -3.0, -11.0, 7.0, 4.0, 5.0, faces_full=FACES_MOUTH)          # the orbits
bevel(head, -2.5, -2.5, -15.5, 5.0, 3.5, 5.0, faces_full=FACES_MOUTH)          # the long, narrow snout ...
cube(head, -2.0, -2.25, -19.5, 4.0, 3.0, 4.5, "skin", FACES_MOUTH)             # ...
cube(head, -2.5, -2.25, -21.5, 5.0, 3.0, 2.25, "skin", FACES_MOUTH)            # the tip spreads (the fang rosette)
cube(head, -0.75, -3.25, -15.0, 1.5, 0.75, 9.0)                                 # the ridge down the snout
EYE_X, EYE_Y, EYE_Z = 3.0, -3.25, -9.0                                          # set high, looking up and out
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-3.75, 2.0), -3.75, -10.75, 2.0, 1.25, 3.5)                    # the raised orbit
    cube(head, xo(-3.75, 0.5), -3.5, -10.25, 0.5, 1.5, 2.5, "eye")              # the eye
    cube(head, xo(-3.75, 1.0), -4.25, -11.0, 1.0, 0.5, 4.0)                     # the brow over it
    cube(head, xo(-3.75, 0.5), 0.75, -11.0, 0.5, 0.5, 9.0, "lip")               # the jaw line
    n = part(f"nostril{LR}", "head", (sx * 1.0, -2.75, -13.0), field=True, region="head")
    cube(n, -0.25, -0.25, -0.5, 0.5, 0.5, 1.0, "nostril")                       # the nostrils just ahead of the eyes
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -3.75, -9.0), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 1.5, 2.5, "lid")

# the lower jaw, as long as the skull
jaw = part("jaw", "head", (0, 1.0, 0.5), (0.0, 0, 0), field=True, region="head")
FACES_TOP = {"top": "mouth"}
bevel(jaw, -4.25, 0.0, -7.0, 8.5, 2.5, 7.0, faces_full=FACES_TOP)
bevel(jaw, -2.75, 0.0, -15.5, 5.5, 2.0, 8.75, faces_full=FACES_TOP)
cube(jaw, -2.0, 0.0, -21.0, 4.0, 1.75, 5.75, "skin", FACES_TOP)
cube(jaw, -2.25, 0.0, -22.5, 4.5, 1.75, 1.75, "skin", FACES_TOP)                # the chin spreads too
tongue = part("tongue", "jaw", (0, 0, -1), field=True, region="head")
cube(tongue, -1.5, -0.5, -12.0, 3.0, 0.5, 11.0, "tongue")


# ---- TEETH: long slender needles; the front FANGS huge, splayed out, interlocking. One part per row.
def tooth_row(parent, name, pivot, teeth, down):
    """teeth = [(x, z, length)]: slender two-step needles from the gum line (the part's pivot)."""
    t = part(name, parent, pivot, region="tooth")
    for x, z, ln in teeth:
        h1, h2 = q(ln * 0.55), max(0.25, q(ln * 0.5))
        cube(t, x - 0.25, 0 if down else -h1, z - 0.25, 0.5, h1, 0.5, "tooth")
        cube(t, x - 0.125, (h1 - 0.1) if down else -(h1 + h2 - 0.1), z - 0.125, 0.25, h2, 0.25, "tooth")
    return t


UPPER = [(-21.25, 2.75, 1.5), (-20.0, 2.5, 2.25), (-18.25, 1.25, 1.75), (-16.5, 1.25, 2.0), (-14.75, 1.0, 2.25),
         (-13.0, 1.0, 2.5), (-11.25, 0.75, 2.75)]
LOWER = [(-21.75, 2.5, 1.75), (-20.5, 2.25, 2.0), (-17.25, 1.0, 1.5), (-15.5, 1.0, 1.75), (-13.75, 0.75, 2.0),
         (-12.0, 0.75, 2.25)]
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    tooth_row("head", f"toothUpper{LR}", (0, 0.75, 0), [(sx * xo, z, ln) for z, ln, xo in UPPER], down=True)
    tooth_row("jaw", f"toothLower{LR}", (0, 0.0, 0), [(sx * xo, z + 0.5, ln) for z, ln, xo in LOWER], down=False)

# ============================================================== legs: short, sprawling paddles; long webbed hind feet
SPRAWL_H, SPRAWL_F = 0.62, 0.58
Q.hind_legs(hip=(6.0, -0.5, 1.0),
            thigh=dict(len=5.75, rot=0.10, r=(2.75, 3.75, 3.0)),
            shin=dict(len=4.0, rot=0.06, r=(2.0, 2.75, 2.25)),
            meta=dict(len=0.75, rot=-0.16, r=(1.5, 1.0, 1.5)),
            foot=dict(rot=0.0, w=6.0, h=1.25, d=5.5), toes=5, toe_len=4.5, hoof=False, splay=SPRAWL_H)
Q.fore_legs(shoulder=(6.25, 1.5, -29.0),
            upper=dict(len=4.25, rot=-0.04, r=(2.25, 2.5, 2.5)),
            fore=dict(len=3.5, rot=0.02, r=(1.75, 2.0, 2.0)),
            hand=dict(rot=0.0, w=5.0, h=1.25, d=4.0), toes=5, toe_len=3.0, hoof=False, splay=SPRAWL_F)
for sx, nm in ((1, "left"), (-1, "right")):
    sh = BYNAME[f"{nm}Shin"]
    sh["rot"] = (sh["rot"][0], 0, sx * SPRAWL_H)          # the shins come straight down from the out-turned knees
    ft = BYNAME[f"{nm}Foot"]
    cube(ft, -3.0, 0.75, -7.25, 6.0, 0.5, 4.0)             # the webbing between the long hind toes
    hd = BYNAME[f"{nm}Hand"]
    cube(hd, -2.5, 0.75, -4.75, 5.0, 0.5, 2.75)            # the fore paddle's webbing
    for j in range(5):
        tl = 3.0 * (1.0 - 0.3 * abs((j - 2) / 2))
        tc = part(f"{nm}FingerClaw{j}", f"{nm}Finger{j}", (0, 0.25, -tl), (-1.1, 0, 0), region="foot")
        taper(tc, [0.5, 0.25], [0.5, 0.25], "claw", sign=1)

# ============================================================== tail: long, deep, flat-sided - the swimming tail
TAIL_W = [10.0, 8.5, 7.25, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25, 1.75]
TAIL_H = [8.5, 8.0, 7.5, 7.0, 6.25, 5.5, 4.75, 4.0, 3.25, 2.5]
TAIL_L = [5.5, 5.5, 5.5, 5.25, 5.25, 5.0, 5.0, 4.75, 4.5, 4.25]
TAIL_R = [-0.08, -0.04, -0.02, -0.01, 0.0, 0.01, 0.02, 0.02, 0.02, 0.02]
Q.tail_chain((0, -0.75, 8.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
for i in range(4, len(TAIL_W) + 1):                        # a low fin of skin along the top of the tail
    t = BYNAME[f"tail{i}"]
    top = Q.surface_top(t, TAIL_L[i - 1] / 2, 0.0)
    cube(t, -0.25, top - 1.0, 0.25, 0.5, 1.25, TAIL_L[i - 1] - 0.25)

EYES = [(sx * (EYE_X + 0.25), EYE_Y, EYE_Z) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=4.0)      # short legs on a long body: quick, short steps

# ============================================================== skins (the Deinosuchus' recipe keys: band = crossbands,
# scute = (no osteoderms: unused), jaw_spots = freckles along the jaws, belly = the pale underside)
SKINS = {
    # Sea Monsters (Walking with Dinosaurs' "Sea Monsters", 2003 - the Triassic leg: the Nothosaurus colony on the
    # shore): a seal's dusky grey-brown, a paler grey belly
    "sea_monsters": dict(base=(108, 104, 94), stripe=(60, 58, 52), belly=(196, 190, 172), accent=(92, 88, 80),
                         back=(72, 70, 64), back_amt=0.7, spike_l=(150, 146, 134), spike_d=(52, 50, 46),
                         claw0=(30, 28, 26), claw1=(110, 104, 94), ring=(46, 44, 40), iris=((60, 46, 34), (24, 18, 14)),
                         stripe_amt=0.1, blotch_amt=0.45, dorsal_stripes=False, eye_glow=90, scute=(120, 116, 104),
                         wrinkles=True, wrinkle_amt=0.1, band=(70, 68, 62), band_amt=0.15, jaw_spots=(70, 66, 60)),
    # Muschelkalk (the shell-limestone of the German Triassic, its type locality): warm sandy tan, darker brown
    # crossbands down the back and tail, a cream belly
    "muschelkalk": dict(base=(158, 132, 92), stripe=(84, 64, 42), belly=(230, 214, 176), accent=(136, 112, 76),
                        back=(112, 90, 62), back_amt=0.55, spike_l=(196, 172, 128), spike_d=(80, 62, 42),
                        claw0=(34, 28, 22), claw1=(128, 110, 86), ring=(70, 54, 36), iris=((216, 172, 76), (136, 96, 30)),
                        stripe_amt=0.5, blotch_amt=0.5, dorsal_stripes=True, eye_glow=90, scute=(170, 146, 104),
                        wrinkles=True, wrinkle_amt=0.12, band=(92, 70, 46), band_amt=0.55, jaw_spots=(88, 66, 44)),
    # Harbour Seal: pale silver-grey, spotted dark all over like a harbour seal
    "harbour_seal": dict(base=(150, 152, 150), stripe=(56, 58, 58), belly=(214, 214, 206), accent=(130, 132, 130),
                         back=(118, 120, 120), back_amt=0.5, spike_l=(184, 186, 180), spike_d=(60, 62, 62),
                         claw0=(28, 28, 28), claw1=(110, 112, 110), ring=(50, 52, 52), iris=((52, 44, 38), (20, 16, 14)),
                         stripe_amt=0.2, blotch_amt=0.3, dorsal_stripes=False, eye_glow=90, scute=(160, 162, 158),
                         wrinkles=True, wrinkle_amt=0.08, band=(80, 82, 82), band_amt=0.1, jaw_spots=(60, 62, 62),
                         speckle=True),
    # Tethys: the shallow Tethys sea - blue-green above, banded darker, a pale aqua-white belly
    "tethys": dict(base=(78, 110, 104), stripe=(36, 56, 54), belly=(208, 222, 210), accent=(64, 94, 90),
                   back=(48, 74, 72), back_amt=0.65, spike_l=(124, 156, 146), spike_d=(34, 52, 50),
                   claw0=(24, 28, 28), claw1=(96, 112, 108), ring=(32, 48, 46), iris=((206, 200, 110), (120, 116, 40)),
                   stripe_amt=0.4, blotch_amt=0.4, dorsal_stripes=True, eye_glow=90, scute=(104, 132, 124),
                   wrinkles=True, wrinkle_amt=0.1, band=(40, 62, 60), band_amt=0.45, jaw_spots=(40, 60, 58)),
    # Juvenile: a youngster's darker, striped coat - near-black with pale yellow crossbands (lizard young are boldly marked)
    "juvenile": dict(base=(58, 58, 52), stripe=(30, 30, 26), belly=(190, 184, 150), accent=(50, 50, 44),
                     back=(40, 40, 36), back_amt=0.6, spike_l=(120, 118, 100), spike_d=(30, 30, 26),
                     claw0=(22, 22, 20), claw1=(96, 92, 80), ring=(30, 30, 26), iris=((210, 190, 90), (120, 100, 30)),
                     stripe_amt=0.3, blotch_amt=0.3, dorsal_stripes=True, eye_glow=100, scute=(80, 80, 70),
                     wrinkles=True, wrinkle_amt=0.1, band=(196, 182, 104), band_amt=0.5, jaw_spots=(150, 140, 100)),
}
print("nothosaurus: rig", RIG)
