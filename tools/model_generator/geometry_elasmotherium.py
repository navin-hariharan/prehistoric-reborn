"""Elasmotherium sibiricum - the "Siberian unicorn" - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by
QuadrupedModel.java.tpl, with the rhino's own poses layered on top by client/model/ElasmotheriumPoser.java).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

A MAMMAL - a giant rhinoceros of the Pleistocene Eurasian steppe (the Pontic-Caspian steppe to western Siberia; it lived
until at least 39,000 years ago), about 4.5 m long and over 2 m at the shoulder, ~3.5 t - as the skeletons and the
reconstructions show it:
 - a LONG, LOW, heavy head carried near the ground (a grazer of tough, gritty steppe grasses, like a white rhino): a
   long nasal region, a broad, SQUARE grazing lip, small eyes set low and well back, upright leaf-shaped ears
 - the great FRONTAL DOME between the eyes (25-35 cm across, bigger and rougher in males) carrying ONE HUGE FOREHEAD HORN
   (the "unicorn"; no horn has ever been found - a long keratin horn as in most reconstructions, a stubby pad in the
   2021 study; the poser makes a male's long, a female's shorter: Elasmotherium#hornScale)
 - a massive HUMP of neck muscle over the shoulders (it carried that head, and swept snow and dug for roots with it)
 - long legs for a rhino (it could gallop - built for speed on the open steppe), three hoofed toes on each foot
 - a SHAGGY woolly coat like the woolly rhino's and the mammoth's: long hair hanging in a mane over the hump, a beard
   under the throat, a skirt along the belly and fringes down the backs of the fore legs; a short tail with a tuft
Hatchlings ("calves") get the shared rig's big-headed proportions and a stub of a horn (the "horn" group is shrunk)."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep barrel, the shoulder hump, back sloping to the rump
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -40.0, 18.0), field=True, region="body")
ellipsoid(hips, (0, -2.0, 1.5), (14.0, 13.5, 13.5), n=8, m=3)                    # pelvis & haunches (round rhino rump)
ellipsoid(hips, (0, -11.5, -1.0), (7.0, 3.0, 10.0), n=4, m=2, clip=(-99, -10.5))  # the croup

body = part("body", "hips", (0, -1.5, -9.0), (-0.04, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.0, -15.0), (15.75, 16.5, 17.5), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 1.0, -34.0), (14.5, 17.5, 11.5), n=8, m=3)                   # the deep chest, the shoulders
ellipsoid(body, (0, -15.0, -32.0), (10.0, 9.0, 13.5), n=6, m=3, clip=(-99, -10.0))   # the HUMP of neck muscle (withers)
ellipsoid(body, (0, -20.0, -35.0), (6.5, 4.5, 8.0), n=4, m=2, clip=(-99, -18.5))     # its crown, highest over the shoulders
ellipsoid(body, (0, -11.5, -15.0), (7.0, 3.0, 12.0), n=4, m=2, clip=(-99, -10.5))    # the back, falling to the croup
ellipsoid(body, (0, 13.0, -36.0), (8.0, 4.0, 7.0), n=4, m=2, clip=(12.0, 99))        # the brisket
rib = part("ribcage", "body", (0, 12.5, -16.0), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (13.5, 5.5, 15.0), n=5, m=3, clip=(-2, 99))          # belly (it breathes: scaled)

# ============================================================== neck: short, thick, carried forward and DOWN (a grazer)
neck1 = part("neck1", "body", (0, -1.0, -44.0), (0.22, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -3.5), (10.5, 12.5, 6.5), n=5, m=3, axis="z")
ellipsoid(neck1, (0, -9.0, -1.5), (6.0, 3.5, 6.0), n=3, m=2, clip=(-99, -7.5))     # the hump running up the nape
neck2 = part("neck2", "neck1", (0, 0.5, -7.0), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.5, -3.0), (9.0, 11.0, 5.5), n=5, m=3, axis="z")

# ============================================================== head: long, low and heavy; the frontal dome and the horn
head = part("head", "neck2", (0, 0.0, -5.5), (0.30, 0, 0), field=True, region="head")
bevel(head, -7.5, -8.0, -12.0, 15.0, 15.0, 13.0)                                 # the back of the skull, the jaw muscles
bevel(head, -6.75, -7.75, -22.0, 13.5, 13.5, 11.0, faces_full={"bottom": "mouth"})   # the face under the dome
bevel(head, -5.5, -6.0, -31.0, 11.0, 11.5, 10.0, faces_full={"bottom": "mouth"})     # the long nasal region
bevel(head, -5.25, -4.5, -35.5, 10.5, 9.5, 5.5, faces_full={"bottom": "mouth"})      # the muzzle
cube(head, -5.0, -2.0, -36.75, 10.0, 7.0, 1.75)                                  # the broad, SQUARE grazing lip
cube(head, -4.5, 2.75, -36.0, 9.0, 2.25, 8.0, "skin", {"bottom": "mouth"})       # the upper lip's edge
# the FRONTAL DOME: a great rounded boss between and above the eyes (the horn's root)
ellipsoid(head, (0, -9.5, -17.5), (7.0, 4.0, 7.5), n=4, m=3, clip=(-99, -7.0))
cube(head, -5.0, -12.5, -21.0, 10.0, 2.0, 7.5)
cube(head, -3.5, -7.25, -30.0, 7.0, 1.5, 8.0)                                    # the nasal bridge (no nose horn)
cube(head, -6.25, -6.0, -5.0, 12.5, 4.0, 4.5)                                    # the nuchal crest at the back
EYE_X = 6.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-EYE_X - 0.25, 0.5), -3.25, -19.75, 0.5, 2.25, 2.75, "eye")     # the small eye, low and well back
    cube(head, xo(-7.25, 0.75), -4.25, -20.0, 0.75, 1.0, 3.25)                   # the brow over it
    cube(head, xo(-7.25, 0.75), -1.0, -19.75, 0.75, 0.75, 2.75)                  # the lower lid
    cube(head, xo(-6.75, 1.0), 1.5, -30.0, 1.0, 2.5, 12.0)                       # the lip line
    # the nostrils: on the front corners of the muzzle, opening forward and out (a rhino's)
    n = part(f"nostril{LR}", "head", (sx * 4.5, -2.0, -35.0), (0, sx * 0.5, 0), field=True, region="head")
    cube(n, -0.5, -1.25, -0.75, 1.0, 2.5, 1.25, "nostril")
    lid = part("eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.25), -4.5, -19.5 + 1.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.0, 3.0, "lid")
    # the upright, leaf-shaped ears, high on the back of the head, a fringe of long hair round them
    ear = part(f"ear{LR}", "head", (sx * 5.5, -7.0, -4.0), (-0.35, sx * 0.35, sx * 0.55), region="head")
    cube(ear, -2.25, -4.5, -1.0, 4.5, 4.75, 1.75)                                # the funnel of the ear
    cube(ear, -1.75, -6.25, -0.75, 3.5, 2.0, 1.25)
    cube(ear, -1.0, -7.5, -0.5, 2.0, 1.5, 1.0, "plume")                           # the hair tuft at the tip
    cube(ear, -1.0, -3.75, -1.25, 2.0, 2.75, 0.25, "mouth")                       # the inside of the ear
# the HORN: one huge keratin horn from the dome, sweeping up and a little forward then back (two parts: one curve;
# a field so the poser can grow a male's long and a female's short - Elasmotherium#hornScale)
horn = part("horn", "head", (0, -13.0, -17.5), (-0.55, 0, 0), field=True, region="spike", group="horn")
taper(horn, [7.0, 6.25, 5.5, 4.75, 4.0], [2.5, 2.5, 2.5, 2.5, 2.25], "horn", sign=-1, depth_scale=1.1)
horn["chain"] = (0.0, 0.55)
htip = part("hornTip", "horn", (0, -11.25, 0), (0.42, 0, 0), region="head")      # (region: drawn with the head)
taper(htip, [3.5, 2.75, 2.0, 1.25, 0.5], [2.5, 2.5, 2.25, 2.0, 1.5], "horn", sign=-1, depth_scale=1.1)
htip["chain"] = (0.55, 1.0)

# the lower jaw: long and deep (the high-crowned grinding teeth), the broad lower lip
jaw = part("jaw", "head", (0, 4.0, -9.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -4.75, 0.25, -27.25, 9.5, 3.0, 25.5, "skin", {"top": "mouth"})
bevel(jaw, -4.5, 1.5, -26.5, 9.0, 4.5, 23.0)                                      # the deep jaw
bevel(jaw, -6.5, -2.5, -5.0, 13.0, 8.5, 7.0)                                     # the angle of the jaw, the masseters
cube(jaw, -4.5, 0.75, -27.5, 9.0, 3.25, 1.5, "skin", {"top": "mouth"})          # the broad lower lip (under the upper one)
tongue = part("tongue", "jaw", (0, 0.0, -3.0), field=True, region="head")
cube(tongue, -2.75, -0.25, -21.0, 5.5, 1.0, 21.0, "tongue")

# ============================================================== legs: long for a rhino; three hoofed toes
Q.hind_legs(hip=(10.0, 1.0, 1.0),
            thigh=dict(len=17.0, rot=-0.10, r=(6.5, 10.5, 8.25)),
            shin=dict(len=14.5, rot=0.32, r=(4.75, 7.75, 5.25)),
            meta=dict(len=7.0, rot=-0.36, r=(3.5, 4.25, 3.75)),
            foot=dict(rot=0.14, w=8.0, h=3.25, d=8.0), toes=3, toe_len=3.0)
Q.fore_legs(shoulder=(11.0, 9.0, -36.5),
            upper=dict(len=15.5, rot=0.30, r=(5.75, 9.0, 6.75)),
            fore=dict(len=15.0, rot=-0.34, r=(4.25, 7.5, 4.75)),
            hand=dict(rot=0.04, w=8.0, h=3.25, d=7.75), toes=3, toe_len=3.0, splay=0.03)


# the pillar-like lower legs: thick cannons running down into the round, three-toed feet (no ankle "waist")
for nm in ("left", "right"):
    fa = BYNAME[f"{nm}Forearm"]
    cube(fa, -3.25, 9.0, -3.25, 6.5, 6.5, 6.5)                                     # the cannon (into the forefoot)
    cube(fa, -2.75, 13.0, -2.75, 5.5, 2.5, 5.5)
    mt = BYNAME[f"{nm}Meta"]
    cube(mt, -3.25, 2.0, -3.25, 6.5, 5.5, 6.5)                                     # the hind cannon
    cube(mt, -2.75, 6.0, -2.75, 5.5, 1.75, 5.5)
    sh = BYNAME[f"{nm}Shin"]
    cube(sh, -3.5, 9.0, -3.0, 7.0, 6.0, 6.5)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: short, thin, a tuft of long hair at the end
TAIL_W = [6.5, 5.0, 3.75, 3.0]
TAIL_H = [7.0, 5.5, 4.0, 3.0]
TAIL_L = [4.5, 4.5, 4.0, 3.5]
TAIL_R = [-0.95, -0.35, -0.12, -0.06]
Q.tail_chain((0, -7.0, 13.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
tt = BYNAME["tail4"]
cube(tt, -2.0, -1.5, 2.0, 4.0, 3.5, 4.5, "plume")                                 # the tuft
cube(tt, -1.25, -1.0, 6.0, 2.5, 2.5, 2.0, "plume")

# ============================================================== the SHAGGY COAT: long hair hanging in fringes ("plume")
# (each fringe a few staggered locks so it reads as hair, not a slab)


def locks(p, x0, x1, y, z0, z1, length, width=2.25, depth=2.5, jitter=1.25, mat="plume"):
    """A row of hanging locks along z (or x), from y down by `length` (each a little longer or shorter)."""
    zs = frange(z0, z1, depth - 0.25)
    for i, z in enumerate(zs):
        for x in frange(x0, x1, width):
            ln = length + rng.uniform(-jitter, jitter)
            cube(p, x, y, z, width, max(1.0, ln), depth, mat)


# the mane: long hair over the hump and down the nape
locks(body, -4.0, 1.5, -25.0, -40.0, -30.0, 3.5, width=2.5, depth=3.0, jitter=1.0)        # the crest of the mane
for sx in (-1, 1):                                                                # hanging down the sides of the hump
    x = 8.5 if sx > 0 else -10.75
    for z in frange(-44.0, -24.0, 2.75):
        cube(body, x, -18.0 + rng.uniform(-1.0, 1.0), z, 2.25, 7.0 + rng.uniform(-1.5, 1.5), 3.0, "plume")
locks(neck1, -4.5, 2.25, -12.5, -6.5, -1.0, 3.5, width=2.25, depth=2.75, jitter=0.75)
# the beard: a fringe under the throat and the jaw angle
locks(neck1, -6.5, 4.0, 9.5, -7.0, -0.5, 5.0, width=2.5, depth=2.75)
locks(neck2, -5.75, 3.5, 8.5, -6.0, -1.0, 4.5, width=2.25, depth=2.5)
locks(jaw, -3.5, 1.25, 4.75, -6.0, -1.0, 3.25, width=2.25, depth=2.5, jitter=0.75)
# the brisket and the belly skirt (between the legs: kept off the inner thighs and arms)
locks(body, -6.0, 3.75, 15.5, -40.0, -32.0, 4.0, width=2.5, depth=2.75)
locks(rib, -9.0, 6.75, 5.5, -11.0, 11.0, 3.5, width=2.5, depth=2.75)
# the flanks' long hair: a ragged line down each side of the barrel
for sx in (-1, 1):
    x = 13.5 if sx > 0 else -15.75
    for z in frange(-27.0, -6.0, 3.25):
        ln = 5.0 + rng.uniform(-1.25, 1.25)
        cube(body, x, 6.0, z, 2.25, ln, 3.0, "plume")
    xh = 12.25 if sx > 0 else -14.5
    for z in frange(-4.0, 6.0, 3.25):
        cube(hips, xh, 3.0, z, 2.25, 4.0 + rng.uniform(-1.0, 1.0), 3.0, "plume")
# feathering: long hair down the backs of the upper fore legs
for nm, sx in (("leftUpperArm", 1), ("rightUpperArm", -1)):
    ua = BYNAME[nm]
    for y in frange(3.0, 12.0, 3.0):
        cube(ua, -3.0, y, 4.75, 6.0, 4.0 + rng.uniform(-0.75, 0.75), 2.25, "plume")
for nm in ("leftThigh", "rightThigh"):
    th = BYNAME[nm]
    for y in frange(4.0, 12.0, 3.5):
        cube(th, -3.5, y, 6.75, 7.0, 4.25 + rng.uniform(-0.75, 0.75), 2.0, "plume")

# ============================================================== the saddle (shown only when saddled: the renderer)
# a short riding saddle for one, on the flat of the back behind the hump: a pad and a blanket draped down the stepped
# barrel, the seat with its pommel (a horn to hold on to) and cantle, a girth strap round the belly under the coat.
# (Packed last on the UV sheet - PACK_LAST - so the rest of the model's UVs are unchanged by it.)
sad = part("saddle", "body", (0, -15.0, -13.0), field=True, region="body")
cube(sad, -4.5, -0.75, -5.5, 9.0, 1.0, 11.0, "saddle")                             # the pad on the spine
cube(sad, -10.0, 0.75, -6.5, 20.0, 0.75, 13.0, "saddle")                            # the blanket over the shoulders of the back
for sx in (-1, 1):
    xo = (lambda a, w: a if sx > 0 else -a - w)
    cube(sad, xo(9.75, 0.75), 1.0, -6.5, 0.75, 4.5, 13.0, "saddle")              # its sides hanging down the barrel
    cube(sad, xo(10.25, 3.5), 5.0, -6.0, 3.5, 0.75, 12.0, "saddle")              # stepping out over the flank
    cube(sad, xo(13.5, 0.75), 5.25, -6.0, 0.75, 5.5, 12.0, "saddle")
    cube(sad, xo(14.25, 0.5), 10.0, -5.75, 0.5, 0.75, 11.5, "strap")            # the binding along its edge
    cube(sad, xo(15.75, 0.75), 10.75, -1.0, 0.75, 10.5, 1.5, "strap")            # the girth strap
    cube(sad, xo(15.5, 1.25), 15.0, -1.25, 1.25, 1.5, 2.0, "buckle")
cube(sad, -3.75, -2.5, -4.0, 7.5, 1.75, 7.5, "saddle")                             # the seat
cube(sad, -3.25, -4.25, 2.75, 6.5, 1.75, 1.5, "saddle")                            # the cantle (back)
cube(sad, -2.25, -3.75, -4.5, 4.5, 1.25, 1.25, "saddle")                           # the pommel
cube(sad, -0.5, -5.0, -4.5, 1.0, 1.5, 1.0, "buckle")                               # the horn to hold on to
PACK_LAST = ["saddle"]

EYES = [(sx * (EYE_X + 0.25), -3.25 + 1.125, -19.75 + 1.375) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.0)
_seat = Q.world("saddle", (0, -2.5, -0.25))
SEATS = [(round(-_seat[2] / 16.0, 3), round((24.0 - _seat[1]) / 16.0, 3))]
print("elasmotherium: rig", RIG, "| seat (forward, up) in model blocks", SEATS)
