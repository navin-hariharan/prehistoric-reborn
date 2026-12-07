"""Ouranosaurus nigeriensis - the "brave monitor lizard" of the Early Cretaceous of Niger (the Elrhaz Formation at
Gadoufaoua, in the Tenere desert, ~115 million years ago) - geometry on the shared HADROSAUR rig (hadrosaur_rig.py,
animated by HadrosaurModel.java.tpl), built from its iguanodont cousin the Iguanodon's (geometry_iguanodon.py: the same
part names, leg and arm pivots and tail chain, so everything the hadrosaur template animates - on four legs to graze, on
two to run and call - carries over; painted with the Iguanodon's recipe and its own skins, the sail repainted by
ouranosaurus_sail.py). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's scale,
Ouranosaurus.OURANO_MODEL_SCALE: ~8 blocks from the bill to the tail tip).

What sets it apart from the Iguanodon:
 - THE SAIL: very tall neural spines from the shoulders back over the hips and down the first half of the tail, the
   tallest over the hips - a sail of skin (or, some think, a hump of muscle and fat like a bison's: either way the
   silhouette). Its columns stand on the body, the hips and tail1..tail3 (it flexes with the tail as it walks); the
   renderer flushes it (<variant>_flush.png) in display and when it basks.
 - a long, LOW, flat skull: the snout drawn out into a BROAD, flat, duck-like toothless bill (wider than any
   iguanodont's), and a pair of low rounded bumps on the nasals in front of the eyes
 - a lighter build than the Iguanodon (~7-8 m), longer, more slender fore limbs, a small thumb spike
 - pebbly scales; no dorsal frill where the sail is (a short row on the end of the tail)"""
import math

import hadrosaur_rig as H
from hadrosaur_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = H.PARTS, H.BYNAME
RECIPE = "geometry_iguanodon"

# ============================================================== trunk: a little lighter than the Iguanodon's
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -46.0, 10), field=True, region="body")
ellipsoid(hips, (0, -1.5, 1.0), (11.0, 12.0, 13.0), n=8, m=3)                    # pelvis & thighs' muscle
ellipsoid(hips, (0, -10.5, 0.0), (4.5, 3.25, 12.0), n=4, m=2, clip=(-99, -9.5))   # the sacral spine bases (the sail's root)

body = part("body", "hips", (0, -1.0, -9), (0.13, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -14), (12.0, 12.75, 16.5), n=8, m=3)                   # the long barrel
ellipsoid(body, (0, 3.5, -29.5), (10.0, 10.75, 9.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -9.5, -13), (4.25, 3.0, 16.0), n=4, m=2, clip=(-99, -8.5))  # the dorsal muscles (the sail's root)
rib = part("ribcage", "body", (0, 10, -15), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (10.5, 5.5, 15.0), n=5, m=3, clip=(-2, 99))         # belly (it breathes)

# ============================================================== neck: long and S-curved, a little slimmer
neck1 = part("neck1", "body", (0, -1.0, -35.5), (-0.72, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -5.0), (6.75, 7.75, 7.0), n=8, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0, -9.5), (-0.15, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -4.5), (5.75, 6.5, 6.0), n=7, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0, -8.5), (0.25, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -4.0), (5.0, 5.75, 5.5), n=5, m=3, axis="z")

# ============================================================== head: long, LOW and flat, the broad duck-like bill
head = part("head", "neck3", (0, 0.5, -7.0), (0.74, 0, 0), field=True, region="head")
bevel(head, -4.75, -5.0, -9.0, 9.5, 10.0, 11)                                   # cranium & jaw muscles
bevel(head, -4.25, -4.0, -20.0, 8.5, 8.25, 11.5, faces_full={"bottom": "mouth"})  # the long face (dental batteries)
bevel(head, -3.75, -2.75, -29.0, 7.5, 6.5, 9.5, faces_full={"bottom": "mouth"})   # the long, LOW snout
cube(head, -2.5, -3.5, -28.0, 5.0, 1.25, 19.5)                                  # the flat nasal roof
H.duck_bill(head, -29.0, 6.5, 8.0, 11.0, 3.5, -1.75)                            # the BROAD, flat upper bill
# the nasal bumps: a pair of low, rounded swellings on the nasals in front of the eyes
for sx in (-1, 1):
    cube(head, sx * 1.75 - 1.25, -5.0, -16.5, 2.5, 1.5, 4.0)
    cube(head, sx * 1.75 - 0.875, -5.5, -15.75, 1.75, 0.75, 2.5)
EYE_X = 4.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.25, 1.5), -4.75, -9.0, 1.5, 1.5, 5.0)                       # brow over the eye
    cube(head, xo(-EYE_X, 0.5), -3.25, -7.75, 0.5, 2.0, 2.5, "eye")              # the eye
    cube(head, xo(-5.0, 1.0), 1.0, -19.5, 1.0, 2.25, 15.0)                       # the cheek (over the tooth rows)
    n = part(f"nostril{LR}", "head", (sx * 3.6, -1.0, -23.5), field=True, region="head")
    cube(n, -0.75, -1.25, -4.0, 1.5, 2.5, 8.0, "skin")                           # the narial fossa's soft skin
    cube(n, -0.375 + sx * 0.25, -0.75, -4.75, 0.75, 1.5, 2.25, "nostril")        # the nostril
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), -5.25, -6.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.25, 3.5, "lid")

# the lower jaw: long and low, the broad predentary bill under the upper one
jaw = part("jaw", "head", (0, 4.0, -6.0), (0.04, 0, 0), field=True, region="head")
bevel(jaw, -4.0, 0.0, -15.5, 8.0, 3.5, 15.5)
bevel(jaw, -4.75, -3.0, -4.5, 9.5, 6.25, 6.5)                                   # coronoid / the big adductors
cube(jaw, -3.5, -1.5, -21.5, 7.0, 3.5, 6.25, "skin", {"top": "mouth"})
cube(jaw, -4.0, -1.75, -29.0, 8.0, 2.5, 7.75, "beak", {"top": "mouth"})          # the broad lower (predentary) bill
cube(jaw, -4.25, -1.5, -30.5, 8.5, 1.75, 1.75, "beak")                           # its square front
tongue = part("tongue", "jaw", (0, 0, -3), field=True, region="head")
cube(tongue, -2.5, -0.5, -16.0, 5.0, 1.0, 15.0, "tongue")

# no crest: an empty part keeps the shared rig (the crest animation moves nothing)
part("crest1", "head", (0, -5.0, -8.0), field=True, region="head", group="crest")

# ============================================================== legs: long hind legs, longer slender fore legs
H.hind_legs(hip=(8.75, 1.0, 0.0),
            thigh=dict(len=19.0, rot=-0.22, r=(5.5, 11.0, 8.0)),
            shin=dict(len=16.0, rot=0.55, r=(4.0, 8.75, 4.75)),
            meta=dict(len=9.5, rot=-0.33, r=(3.0, 5.5, 3.25)),
            foot=dict(rot=0.0, w=8.0, h=3.0, d=8.25), toes=3, toe_len=3.75)
H.fore_legs(shoulder=(7.75, 11.0, -31.5),
            upper=dict(len=17.0, rot=0.34, r=(4.5, 7.5, 5.0)),
            fore=dict(len=15.5, rot=-0.58, r=(3.5, 8.5, 3.75)),
            hand=dict(rot=0.10, w=5.75, h=2.5, d=5.25), toes=3, toe_len=2.0, splay=0.05)

# the thumb spike: smaller than the Iguanodon's, pointing up and in
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.25, 0.25, -1.25), (-0.2, 0, -sx * 0.55), region="foot")
    H.taper(th, [2.5, 2.0, 1.5, 0.75], [1.75, 1.75, 1.5, 1.25], "claw", sign=-1)
for _s in ("left", "right"):                                                    # ankles: no gap at the joint
    ellipsoid(BYNAME[f"{_s}Meta"], (0, 0.25, 0), (3.5, 3.0, 3.75), n=3, m=2)

# ============================================================== tail: long and deep, held out straight
TAIL_W = [16.0, 13.5, 11.25, 9.5, 8.0, 6.5, 5.25, 4.25, 3.25, 2.5]
TAIL_H = [18.5, 16.5, 14.75, 13.0, 11.0, 9.25, 7.5, 6.0, 4.5, 3.0]
TAIL_L = [11, 11, 10.5, 10, 9.5, 9.5, 9, 8.5, 8, 7.5]
TAIL_R = [-0.10, 0.02, 0.03, 0.03, 0.03, 0.02, 0.02, 0.02, 0.02, 0.02]
H.tail_chain((0, -4.5, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== THE SAIL
# The profile along the back in model space (z, front -): low over the shoulders, rising to its crest over the hips and
# the base of the tail, then falling away down the first half of the tail. Each column stands on the top of the part
# under it (body / hips / tail1..tail4), so the sail flexes with the spine.
SAIL_Z0, SAIL_Z1 = -27.0, 60.0
SAIL_PEAK = 21.0
CREST_Z0, CREST_Z1 = 6.0, 22.0


def sail_height(z):
    """Height of the sail above the back at model-space z."""
    if z <= SAIL_Z0 or z >= SAIL_Z1:
        return 0.0
    if z < CREST_Z0:
        t = (z - SAIL_Z0) / (CREST_Z0 - SAIL_Z0)
        return 2.5 + (SAIL_PEAK - 2.5) * math.sin(t * math.pi / 2) ** 1.3
    if z <= CREST_Z1:
        return SAIL_PEAK
    t = (z - CREST_Z1) / (SAIL_Z1 - CREST_Z1)
    return 2.0 + (SAIL_PEAK - 2.0) * math.cos(t * math.pi / 2) ** 1.15


SAIL_PARTS = []          # (part name, [cube indices]) - ouranosaurus_sail.py repaints these cubes
NSPINES = 0


def _sail_on(pname, zs, spine_every):
    """Columns of sail on part pname at its local zs; every spine_every-th one a spine (proud of the skin)."""
    global NSPINES
    p = BYNAME[pname]
    sp = part(f"sail_{pname}", pname, (0, 0, 0), region="spike")
    for k, z in enumerate(zs):
        wz = H.world(pname, (0, 0, z))[2]
        h = q(sail_height(wz))
        if h < 1.0:
            continue
        top = H.surface_top(p, z, 0.0)
        cube(sp, -0.375, top - h, z - 0.625, 0.75, h + 1.25, 1.25, "skin")                  # the skin between the spines
        if k % spine_every == 0:
            cube(sp, -0.625, top - h - 0.5, z - 0.375, 1.25, h + 1.75, 0.75, "skin")        # a neural spine
            cube(sp, -0.875, top - q(h * 0.35), z - 0.5, 1.75, q(h * 0.35) + 1.0, 1.0, "skin")   # thicker at its root
            NSPINES += 1
    SAIL_PARTS.append(sp["name"])


_sail_on("body", frange(-30.0, 2.5, 1.25), 2)
_sail_on("hips", frange(-10.0, 14.0, 1.25), 2)
for n in range(1, 5):
    _sail_on(f"tail{n}", frange(-1.25, TAIL_L[n - 1] + 0.5, 1.25), 2)

# ============================================================== skin: rows of big scales; the dorsal frill only past the sail
oi = 0


def frill(parent, zs, base, height, lift=0.25, group=None):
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
for n in range(5, 9):
    l = TAIL_L[n - 1]
    s = max(0.45, 1.0 - (n - 1) * 0.08)
    frill(f"tail{n}", frange(1.0, l - 1.0, 2.25), 1.5 * s, 2.0 * s, group="tail")
flank_row("body", frange(-22, -6, 4.0), -2.0, 1.5, 0.75)
flank_row("hips", frange(-6, 8, 4.0), -3.0, 1.5, 0.75)

EYES = [(sx * EYE_X, -2.25, -6.5) for sx in (-1, 1)]
H.finish()
RIG = H.rig_info()

# ============================================================== skins (painted on the Iguanodon's recipe; the sail by
# ouranosaurus_sail.py: SAIL = (root, crest, pattern, style) per skin)
SKINS = {
    # Camp Cretaceous (the Nublar Ouranosaurus pair of season 3, after the park's concept art): dark brown, a cream belly;
    # the sail orange banded with cream
    "camp_cretaceous": ("evolution", dict(base=(96, 72, 52), stripe=(52, 38, 28), belly=(222, 206, 172), accent=(120, 92, 64),
                                          back=(70, 52, 38), back_amt=0.6, flank_stripes=((200, 178, 138), 0.35, 0.8),
                                          scute=(118, 92, 66), beak=((56, 50, 46), (150, 138, 118)))),
    # Gadoufaoua (the desert of its bones): sand-tan, a paler belly, faint rust saddles; the sail rust-red to the tip
    "gadoufaoua": ("isle_of_wight", dict(base=(190, 160, 112), stripe=(132, 96, 62), belly=(236, 222, 190),
                                         accent=(204, 176, 128), back=(160, 124, 84), back_amt=0.5, saddles=0.4)),
    # Elrhaz (the river plains of the Elrhaz Formation): olive-grey, a darker back; the sail deep red rimmed black
    "elrhaz": ("bernissart", dict(base=(112, 116, 90), stripe=(58, 62, 46), belly=(212, 206, 180), accent=(136, 140, 108),
                                  back=(78, 82, 62), back_amt=0.6, scute=(130, 134, 104))),
    # Tenere (a hot-country animal in the colours of the dunes at dusk): warm ochre with dark stripes; the sail
    # pale with dark vertical bars, the spines picked out
    "tenere": ("wealden", dict(base=(176, 122, 70), stripe=(86, 52, 30), belly=(232, 210, 168), accent=(196, 146, 92),
                               back=(130, 84, 48), back_amt=0.5, saddles=0.55)),
    # Rebirth (the animated cameo: grey-brown with a darker sail, after the film's Spinosaurus)
    "rebirth": ("bernissart", dict(base=(118, 108, 96), stripe=(64, 58, 52), belly=(206, 198, 182), accent=(140, 128, 112),
                                   back=(84, 76, 68), back_amt=0.7, scute=(132, 122, 108))),
}
# the sail's colours: root (by the back), crest (its top edge), pattern colour, style (bars / stripes / rim / plain)
SAIL = {
    "camp_cretaceous": ((150, 84, 46), (226, 128, 48), (232, 214, 170), "stripes"),
    "gadoufaoua": ((170, 120, 76), (178, 70, 40), (120, 50, 30), "plain"),
    "elrhaz": ((96, 70, 52), (172, 40, 34), (40, 26, 22), "rim"),
    "tenere": ((206, 168, 112), (232, 198, 140), (70, 42, 26), "bars"),
    "rebirth": ((92, 78, 66), (72, 58, 50), (150, 116, 84), "bars"),
}
print("ouranosaurus: spines", NSPINES, "tubercles", oi, "sail parts", SAIL_PARTS, "rig", RIG)
