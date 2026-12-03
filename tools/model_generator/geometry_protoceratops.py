"""Protoceratops andrewsi - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The small, sheep-sized ceratopsian of the Late Cretaceous Djadokhta Formation (the Flaming Cliffs and Tugrikin Shireh,
Gobi Desert), about 2 m long - one of the best-known dinosaurs, from hundreds of skeletons, hatchlings to old adults,
and the 'Fighting Dinosaurs' locked with a Velociraptor:
 - a BIG HEAD for its body: a deep, narrow snout with a high, arched nasal profile, a hooked parrot BEAK (two small
   peg teeth in the upper beak's rim, as in the skulls), a low nasal bump instead of a horn (bigger in males), big eyes
   (a scleral-ring study makes it active by day and by night) and long JUGAL FLARES jutting down and out from the
   cheeks - no brow horns at all
 - a broad FRILL sweeping back and up from the skull, pierced by two big parietal openings, its edge smooth (no
   epoccipitals): bigger and more upright in males (the renderer scales it by sex)
 - a short neck; a compact, narrow body with an arched back, highest over the hips
 - hind legs longer than the fore legs; broad feet with flat, shovel-like claws (the sand-digger); five-fingered hands
 - a deep, flat-sided tail - the tall spines over its middle make a low fin (a display, or a paddle)
Hatchlings have a tiny frill and no nasal bump (the "horn" group): the frill grew as it matured."""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: compact and narrow, the back arched over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -32.5, 10.5), field=True, region="body")
ellipsoid(hips, (0, -2.0, 1.0), (11.0, 10.5, 10.5), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -9.75, 0.5), (5.0, 3.0, 8.0), n=4, m=2, clip=(-99, -8.25))   # sacral ridge (the arch's crest)

body = part("body", "hips", (0, -1.5, -7), (0.11, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -10.5), (11.5, 12.25, 12.0), n=8, m=3)                # the barrel
ellipsoid(body, (0, 3.0, -22.5), (10.5, 11.25, 8.0), n=8, m=3)                 # chest / shoulders
ellipsoid(body, (0, -8.75, -12), (5.0, 3.0, 12.0), n=4, m=2, clip=(-99, -8.0))   # dorsal ridge
rib = part("ribcage", "body", (0, 9.25, -12), field=True, region="body")
ellipsoid(rib, (0, 1.25, 0), (10.0, 4.5, 10.5), n=5, m=3, clip=(-2, 99))       # belly (it breathes)

# ============================================================== neck: short, under the frill
neck1 = part("neck1", "body", (0, 1.5, -29.0), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -2.5), (7.75, 8.25, 4.75), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -5.0), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.25), (7.25, 7.75, 4.25), n=5, m=3, axis="z")

# ============================================================== head: big, deep-snouted, the parrot beak, the frill
HS = 0.78                                   # head drawing scale (a big head for the body, as in the skeletons)
MASK_Z = (-31.0, -22.0)                     # (build.py: the eye stripe runs along the face between these z)
BEAK_TIP_Z = (-27.0, -31.0)                 # (build.py: the beak is worn paler toward its tip between these z)


def P(v):
    return tuple(c * HS for c in v)


def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces)


def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None):
    bevel(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces_full)


def htaper(p, widths, lens, mat, sign=-1):
    taper(p, [q(w * HS) for w in widths], [q(l * HS) for l in lens], mat, sign=sign)


head = part("head", "neck2", (0, 0.5, -4.5), (0.26, 0, 0), field=True, region="head")
hbevel(head, -8.0, -8.0, -12.0, 16, 15.0, 13)                                   # cranium (jaw muscles, the frill's root)
hbevel(head, -6.5, -7.75, -22.0, 13, 14.5, 10.5, faces_full={"bottom": "mouth"})   # face
hbevel(head, -4.75, -8.5, -30.0, 9.5, 15.0, 8.5, faces_full={"bottom": "mouth"})   # the DEEP, narrow snout
hbevel(head, -3.5, -7.5, -35.0, 7.0, 13.0, 5.5, faces_full={"bottom": "mouth"})    # rostral, narrowing to the beak
hcube(head, -2.75, -6.0, -37.5, 5.5, 10.0, 3.0, "beak")                         # the hooked upper beak: narrowing
hcube(head, -2.0, -4.0, -39.5, 4.0, 9.5, 2.25, "beak")                          # forward and curving down...
hcube(head, -1.25, -1.0, -41.0, 2.5, 7.5, 1.75, "beak")                         # ...to the parrot's hook
hcube(head, -0.75, 5.0, -40.5, 1.5, 2.25, 1.5, "beak")                          # its sharp point, over the lower beak
hcube(head, -2.75, -7.75, -35.5, 5.5, 2.75, 2.0, "beak")                        # keratin over the rostral bone
hcube(head, -2.75, -10.25, -31.0, 5.5, 2.25, 9.0)                               # the high, arched nasal profile
hcube(head, -6.0, -9.0, -11.5, 12.0, 1.75, 9.5)                                 # skull roof
for sx in (-1, 1):                                                              # the two peg teeth in the upper beak
    cube(head, q(sx * 1.6 * HS) - (0.75 if sx < 0 else 0.0), q(5.5 * HS), q(-34.5 * HS), 0.75, 1.25, 0.75, "tooth")
EYE_X = q(8.25 * HS)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-8.25, 1.75), -8.25, -16.0, 1.75, 1.75, 5.0)                  # a low brow ridge over the big eye
    cube(head, xo(-EYE_X, 0.5), q(-6.0 * HS), q(-14.5 * HS), 0.5, 2.75, 3.25, "eye")   # the eye (big: it sees at night)
    hcube(head, xo(-8.75, 1.25), -2.75, -14.75, 1.25, 0.75, 4.0)                 # lower lid
    hcube(head, xo(-8.75, 1.5), -0.5, -11.0, 1.5, 6.0, 8.0)                      # cheek
    hcube(head, xo(-6.0, 1.0), 2.5, -27.5, 1.0, 2.5, 13.0)                       # upper lip line
    n = part(f"nostril{LR}", "head", P((sx * 3.5, -3.75, -31.5)), field=True, region="head")
    cube(n, -0.375, -1.0, -1.0, 0.75, 2.0, 2.0, "nostril")
    lid = part(f"eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), q(-8.5 * HS), q(-14.5 * HS) + 1.625),
               field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 3.0, 3.75, "lid")
    # the JUGAL FLARE: a long bony point on each cheek, jutting down and out (Protoceratops' "cheek horns")
    ej = part(f"cheekHorn{LR}", "head", P((sx * 8.0, 5.0, -9.0)), (0.15, 0, sx * 2.05), region="spike", group="horn")
    htaper(ej, [3.5, 2.5, 1.5, 0.75], [1.5, 1.5, 1.25, 1.0], "horn")
# the NASAL BUMP: no horn - a low, rounded boss over the nostrils, bigger in males (the renderer scales it by sex)
hn = part("hornNose", "head", P((0, -10.0, -28.0)), (0.2, 0, 0), region="spike", group="horn")
htaper(hn, [5.0, 3.75, 2.25], [1.0, 1.0, 0.75], "horn")

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.25, -9.5)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -5.0, 0.25, -19.0, 10, 3.75, 19.0, "skin", {"top": "mouth"})
hbevel(jaw, -4.5, 2.5, -18.5, 9.0, 3.75, 16.5)                                   # deep lower jaw
hbevel(jaw, -7.0, -2.0, -3.5, 14, 7.5, 7.0)                                      # coronoid / adductors (a strong bite)
hcube(jaw, -2.25, 0.25, -24.5, 4.5, 4.25, 5.5, "beak", {"top": "mouth"})        # the predentary beak
hcube(jaw, -1.5, 1.0, -26.0, 3.0, 2.75, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -3.25), field=True, region="head")
hcube(tongue, -2.5, -0.5, -11.5, 5.0, 1.25, 11.5, "tongue")

# the FRILL: broad and fan-shaped, built in its own plane (x across, -y up the shield) and swept back and up over the
# neck - flatter than a centrosaur's shield; its edge is smooth (no epoccipitals), a little thickened; two big parietal
# openings pierce it either side of the midline bar. Its short side wings (the squamosals) curve forward round the neck
# and fan out in the display.
frill = part("shield", "head", P((0, -5.5, -0.5)), (-1.0, 0, 0), field=True, region="head", group="frill")
ROWS = [(12.0, 3.0), (15.0, 3.0), (18.0, 3.25), (20.5, 3.25), (22.5, 3.25), (23.5, 3.25), (23.5, 3.0), (22.0, 2.75), (18.5, 2.25)]
HOLE = (2.0, 7.5)                 # the fenestrae: x from .. to (each side) in rows 2..6
HOLE_ROWS = (2, 6)
WING = [(3.0, 2.5), (3.75, 2.5), (4.25, 2.5), (4.25, 2.5), (3.75, 2.25)]
FRILL_T = 2.0
WING_X = 8.5                      # the wings hinge on the central plate's sides here (x)
y = 0.0
for k, (wd, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 2 else 0.0)                                       # thicker at the base
    x0, x1 = -wd / 2 - 0.5, wd / 2 + 0.5
    if HOLE_ROWS[0] <= k <= HOLE_ROWS[1]:                                        # pierced: the bar, the two sides
        hcube(frill, -HOLE[0], -y - ht_, -t / 2, 2 * HOLE[0], ht_ + 0.25, t, "frill")
        for sx in (-1, 1):
            a, b = (HOLE[1], x1) if sx > 0 else (x0, -HOLE[1])
            hcube(frill, a, -y - ht_, -t / 2, b - a, ht_ + 0.25, t, "frill")
    else:
        hcube(frill, x0, -y - ht_, -t / 2, x1 - x0, ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
hcube(frill, -1.0, -y + 2.5, -FRILL_T / 2 - 0.5, 2.0, y - 3.5, 0.75, "frill")    # the median ridge up the shield
hcube(frill, -10.0, -y - 1.0, -1.25, 20.0, 1.75, 2.5, "frill")                   # the smooth, thickened top edge
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.30, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.75 if k < 2 else 0.0)
        x0 = 0.0 if sx > 0 else -wd
        hcube(wg, x0, -yy - ht_ - 0.5, -t / 2, wd, ht_ + 0.25, t, "frill")
        yy += ht_
    hcube(wg, (1.0 if sx > 0 else -3.0), -11.0, -FRILL_T / 2 - 0.5, 2.0, 9.0, 0.75, "frill")   # the squamosal bar

# ============================================================== legs: longer behind; broad, shovel-clawed feet
Q.hind_legs(hip=(8.5, 1.0, 0.0),
            thigh=dict(len=14.5, rot=-0.12, r=(5.25, 8.5, 6.75)),
            shin=dict(len=12.0, rot=0.32, r=(3.75, 6.25, 4.25)),
            meta=dict(len=5.5, rot=-0.35, r=(3.0, 3.0, 3.25)),
            foot=dict(rot=0.15, w=7.0, h=2.5, d=7.5), toes=4, toe_len=3.0)
Q.fore_legs(shoulder=(9.25, 10.75, -27.0),
            upper=dict(len=11.0, rot=0.36, r=(4.0, 6.5, 4.75)),
            fore=dict(len=9.0, rot=-0.62, r=(3.25, 5.0, 3.5)),
            hand=dict(rot=0.20, w=6.25, h=2.5, d=6.25), toes=5, toe_len=2.0, splay=0.10)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: deep and flat-sided, a low fin over its middle
TAIL_W = [13.0, 10.0, 7.75, 6.25, 5.0, 4.0, 3.0, 2.25]
TAIL_H = [12.5, 11.75, 12.0, 11.0, 9.0, 6.75, 4.75, 3.0]
TAIL_L = [6.5, 6.25, 6.0, 5.75, 5.5, 5.0, 4.5, 4.0]
TAIL_R = [-0.30, -0.08, -0.02, 0.02, 0.04, 0.05, 0.05, 0.05]
Q.tail_chain((0, -3.5, 9.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
FIN = [0.0, 2.0, 3.5, 3.5, 2.5, 1.25, 0.0, 0.0]                                 # the tall neural spines: the fin
for n, fh in enumerate(FIN):
    if fh <= 0:
        continue
    t = BYNAME[f"tail{n + 1}"]
    cube(t, -0.75, -TAIL_H[n] / 2 - fh + 0.75, -0.25, 1.5, fh, TAIL_L[n] + 0.5)

# ============================================================== skin: small rounded scales along the back
oi = 0


def dorsal_row(parent, zs, xs, base, height, tilt, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.15, 0.15); z = zz + rng.uniform(-0.25, 0.25)
            yv = Q.surface_top(p, z, x) + lift
            scute(parent, f"tubercle{oi}", (x, yv, z), (tilt + rng.uniform(-0.08, 0.08), 0, (-0.35 if xx < -0.5 else 0.35 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1


def flank_row(parent, zs, yv, base, height, sink=0.75, lean=1.35):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        sc = rng.uniform(0.85, 1.15)
        xs = Q.surface_x(p, yv, z)
        if xs <= 0.0:
            continue
        for sx in (-1, 1):
            scute(parent, f"tubercle{oi}", (sx * (xs - sink), yv, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base * sc), q(height * sc))
            oi += 1


dorsal_row("body", frange(-21, -3, 3.5), [(-2.5, 1.0), (2.5, 1.0)], 1.5, 1.0, 0.0, group="back")
dorsal_row("hips", frange(-5, 6, 3.5), [(-2.5, 1.0), (2.5, 1.0)], 1.5, 1.0, 0.0, group="back")
flank_row("body", frange(-23, -5, 4.5), -2.0, 1.75, 1.0)
flank_row("hips", frange(-4, 5, 4.5), -3.0, 1.75, 1.0)

EYES = [(sx * EYE_X, q(-6.0 * HS) + 1.375, q(-14.5 * HS) + 1.625) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("protoceratops: tubercles", oi, "rig", RIG)
