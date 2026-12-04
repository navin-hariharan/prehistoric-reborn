"""Chasmosaurus belli / russelli - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl,
with ChasmosaurusPoser's frill tilt on top). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale).

The "opening lizard" (Lambe 1914, for the huge openings in its frill) of the Late Cretaceous Dinosaur Park Formation of
Alberta, a chasmosaurine ceratopsid about 4.3-4.8 m long (1.5-2 t) - smaller than a Styracosaurus' bulk, much smaller
than a Triceratops - as in the skeletons (and Jurassic World Evolution 1 / 2):
 - a long, low head: a long snout, a hooked keratin beak, a SHORT, triangular NASAL HORN over the nostrils and SHORT
   BROW HORNS over the eyes (usually short or nearly absent in C. belli - they vary a lot between individuals: the
   poser lengthens or shortens them per animal); a small epijugal point on each cheek
 - the FRILL: VERY LONG - longer than the skull - and broad, BROADER AT THE BACK than at the front, barely raised above
   the line of the snout (it sweeps back low over the neck and the shoulders); pierced by two HUGE, TRIANGULAR parietal
   FENESTRAE (the "chasms"), one point toward each back corner, so the frill is a light frame - a display frill, not
   armour; the back edge a shallow V (the median embayment of C. belli); the side bars (squamosals) rimmed with flat
   triangular epoccipitals, three more on the back edge each side
 - a short, thick neck under the frill; a broad barrel of a body, highest over the hips
 - pillar-like hind legs with hoofed toes; shorter, semi-sprawled fore legs - the back slopes down to the shoulders
 - a short tail held clear of the ground; the skin of NMC 2245: rows of big polygonal feature scales, evenly spaced
   among small ones (the tubercle rows), getting smaller down the flanks
Hatchlings have stubby horns (the "horn" group) and a small frill - the frill grew long and opened up as it matured.
(The trunk, legs and tail are the Styracosaurus' frame, a little slimmer.)"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: broad, deep, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -39.75, 13), field=True, region="body")
ellipsoid(hips, (0, -2.5, 1.0), (15.0, 12.75, 13.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -12.0, 0.5), (6.75, 3.25, 10.0), n=4, m=2, clip=(-99, -10.5))  # sacral ridge

body = part("body", "hips", (0, -2.0, -9), (0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -13), (16.0, 15.75, 15.5), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 3.5, -30), (14.5, 14.25, 10.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -11.25, -16), (7.25, 3.75, 15.5), n=4, m=2, clip=(-99, -10.25))  # dorsal ridge
rib = part("ribcage", "body", (0, 11.5, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (13.5, 6.0, 14.5), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: short and thick, under the frill
neck1 = part("neck1", "body", (0, 1.5, -38.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.25), (9.75, 10.25, 6.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -6.5), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.75), (8.75, 9.5, 5.25), n=5, m=3, axis="z")

# ============================================================== head: long and low, short horns, the long frill
HS = 1.12                                   # (a big head: the skull and frill are a third of the animal)
MASK_Z = (-37.0 * HS, -27.0 * HS)                     # (build.py: a mask runs along the face between these z)
BEAK_TIP_Z = (-39.5 * HS, -42.5 * HS)                # (build.py: the beak is worn paler toward its tip between these z)


def P(v):
    return tuple(c * HS for c in v)


def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces)


def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None):
    bevel(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces_full)


def htaper(p, widths, lens, mat, sign=-1):
    taper(p, [q(w * HS) for w in widths], [q(l * HS) for l in lens], mat, sign=sign)


head = part("head", "neck2", (0, 0.5, -5.5), (0.30, 0, 0), field=True, region="head")
hbevel(head, -8.25, -8.0, -13.0, 16.5, 15.0, 14)                                # cranium (jaw muscles, the frill's root)
hbevel(head, -6.75, -7.0, -24.0, 13.5, 13.5, 12.0, faces_full={"bottom": "mouth"})   # the face
hbevel(head, -5.0, -6.5, -33.0, 10.0, 12.0, 9.5, faces_full={"bottom": "mouth"})   # the long snout
hbevel(head, -3.5, -5.25, -38.5, 7.0, 10.5, 6.0, faces_full={"bottom": "mouth"})   # rostral, narrowing to the beak
hcube(head, -2.5, -3.25, -42.0, 5.0, 9.0, 4.0, "beak")                          # the hooked upper beak
hcube(head, -1.75, 2.25, -43.0, 3.5, 4.0, 1.75, "beak")                         # its hooked point
hcube(head, -2.75, -6.0, -39.5, 5.5, 2.75, 2.0, "beak")                         # keratin over the rostral bone
hcube(head, -2.5, -8.75, -31.5, 5.0, 2.25, 7.0)                                 # the nasal boss (horn root)
hcube(head, -5.75, -9.0, -12.5, 11.5, 1.75, 10.0)                               # skull roof
for k in range(5):                                                              # rugose skin along the face
    hcube(head, -1.5 + (k % 2) * 0.5, -7.5, -22.5 + k * 2.25, 1.5 + (k % 3) * 0.25, 1.0, 1.5)
EYE_X = q(8.35 * HS)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-8.5, 2.25), -8.5, -16.5, 2.25, 2.5, 5.5)                     # brow ridge over the eye
    cube(head, xo(-EYE_X, 0.5), q(-5.75 * HS), q(-14.25 * HS), 0.5, 2.25, 2.75, "eye")   # the eye
    hcube(head, xo(-8.5, 1.25), -3.25, -14.0, 1.25, 0.75, 3.0)                   # lower lid
    hcube(head, xo(-8.75, 1.5), -0.5, -11.0, 1.5, 6.5, 8.0)                      # jugal flare (the cheek)
    hcube(head, xo(-7.0, 1.0), 2.25, -30.0, 1.0, 2.5, 15.5)                      # upper lip line
    n = part(f"nostril{LR}", "head", P((sx * 3.6, -3.25, -35.0)), field=True, region="head")
    cube(n, -0.375, -1.0, -1.25, 0.75, 2.0, 2.5, "nostril")
    lid = part(f"eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), q(-8.25 * HS), q(-14.25 * HS) + 1.375),
               field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # epijugal: a small bony point on each cheek, out and down
    ej = part(f"cheekHorn{LR}", "head", P((sx * 8.5, 4.5, -7.5)), (0.0, 0, sx * 1.9), region="spike", group="horn")
    htaper(ej, [2.0, 1.25, 0.75], [0.75, 0.75, 0.5], "horn")
    # the BROW HORNS: short, rising up and a little out and back over the eyes (a field: the poser varies their length)
    hb = part(f"browHorn{LR}", "head", P((sx * 5.25, -8.75, -14.75)), (-0.15, 0, -sx * 0.3), field=True, region="spike",
              group="horn")
    htaper(hb, [3.5, 2.75, 2.0, 1.25, 0.5], [1.5, 1.5, 1.25, 1.0, 0.75], "horn")
    hb["chain"] = (0.0, 1.0)
# the NASAL HORN: short and triangular, rising up and a little forward over the nostrils (two parts: one ramp)
hn = part("hornNose", "head", P((0, -8.5, -28.5)), (0.18, 0, 0), region="spike", group="horn")
htaper(hn, [5.0, 4.25, 3.5], [1.75, 1.75, 1.5], "horn")
hn["chain"] = (0.0, 0.6)
ht = part("hornNoseTip", "hornNose", P((0, -4.75, 0)), (0.06, 0, 0), region="spike")
htaper(ht, [2.75, 1.75, 0.75], [1.25, 1.0, 0.75], "horn")
ht["chain"] = (0.6, 1.0)

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.25, -10.5)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -5.25, 0.25, -22.5, 10.5, 3.75, 22.5, "skin", {"top": "mouth"})
hbevel(jaw, -4.75, 2.5, -22.0, 9.5, 3.75, 20)                                    # long lower jaw
hbevel(jaw, -7.25, -2.0, -3.5, 14.5, 7.5, 7.0)                                   # coronoid / adductors
hcube(jaw, -2.5, 0.25, -28.0, 5.0, 4.25, 6.0, "beak", {"top": "mouth"})         # the predentary beak
hcube(jaw, -1.75, 1.0, -29.5, 3.5, 2.75, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -3.5), field=True, region="head")
hcube(tongue, -2.5, -0.5, -14.0, 5.0, 1.25, 14.0, "tongue")

# the FRILL: very long and broad, broader at the back, sweeping back LOW (barely raised above the snout) over the neck
# and shoulders. Built in its own plane (x across, -y back along the shield), tilted back from the skull. Two HUGE,
# triangular FENESTRAE pierce the parietal either side of a midline bar, each pointing to a back corner; the back edge
# is a shallow V. The side bars are the squamosals (the "wings": they fan out flat in the display), rimmed with flat
# triangular epoccipitals.
frill = part("shield", "head", P((0, -5.5, -1.0)), (-1.17, 0, 0), field=True, region="head", group="frill")
FRILL_T = 2.0
# (half-width of the parietal plate, row height) for each row from the skull back to the edge; the squamosal wings add
# their own width beside the plate in rows 0..8
ROWS = [(7.0, 2.75), (7.25, 2.75), (7.75, 2.75), (8.25, 2.75), (8.75, 2.75), (9.25, 2.75), (9.75, 2.75), (10.25, 2.75),
        (10.75, 2.75), (11.25, 2.75), (19.0, 2.75), (19.75, 2.75), (20.0, 2.75), (19.75, 2.5), (19.0, 2.25)]
# the fenestrae: rows -> (inner x, outer x) of each opening (a triangle: narrow at the front, its point to the corner)
HOLES = {2: (2.5, 4.0), 3: (2.5, 5.0), 4: (2.5, 5.75), 5: (2.5, 6.5), 6: (2.5, 7.25), 7: (2.5, 8.0), 8: (2.5, 8.5),
         9: (2.5, 9.0), 10: (2.5, 13.0), 11: (2.75, 15.0), 12: (3.25, 14.0)}
HOLE = (2.5, 9.0)                 # (build.py's frill painter: the openings' mean extent across, and their rows)
HOLE_ROWS = (2, 12)
# the back edge: the V of the median embayment (rows -> half-width of the notch at the middle)
NOTCH = {13: 1.0, 14: 3.75}
WING = [(1.75, 2.75), (2.25, 2.75), (3.0, 2.75), (3.75, 2.75), (4.5, 2.75), (5.25, 2.75), (5.75, 2.75), (6.25, 2.75),
        (6.75, 2.75), (7.25, 2.75)]
WING_X = 7.0                      # the wings hinge on the plate's sides here (x) - the plate widens past it, the wing
#                                   rows start where it ends
y = 0.0
for k, (hw, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 3 else 0.25 if k < 6 else 0.0)                   # thicker at the base
    x0, x1 = -hw, hw
    cuts = []
    if k in HOLES:
        a, b = HOLES[k]
        cuts = [(-b, -a), (a, b)]
    if k in NOTCH:
        cuts.append((-NOTCH[k], NOTCH[k]))
    xs = [x0]
    for a, b in sorted(cuts):
        xs += [a, b]
    xs.append(x1)
    for i in range(0, len(xs), 2):
        if xs[i + 1] - xs[i] >= 0.5:
            hcube(frill, xs[i], -y - ht_, -t / 2, xs[i + 1] - xs[i], ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
# the midline parietal bar, thickened, up the shield to the notch; the rims round the openings (raised bars)
hcube(frill, -1.25, -y + 6.0, -FRILL_T / 2 - 0.5, 2.5, y - 7.0, 0.75, "frill")
ep = 0
# epoccipitals on the back edge: three a side, flat triangles pointing back (rows of 2 stacked boxes), the inner ones
# beside the notch
for sx in (-1, 1):
    for xx in (5.75, 10.75, 15.5):
        x = sx * xx
        hcube(frill, x - 1.5, -y - 1.25, -0.75, 3.0, 1.5, 1.5, "scute")
        hcube(frill, x - 0.75, -y - 2.25, -0.5, 1.5, 1.25, 1.0, "scute")
        ep += 1
    # the back corners: a big epoccipital at each, angled out
    hcube(frill, sx * 19.5 - 1.25, -y + 1.25, -0.75, 2.5, 2.25, 1.5, "scute")
    hcube(frill, sx * 20.5 - 0.75, -y + 0.25, -0.5, 1.5, 1.5, 1.0, "scute")
    ep += 1
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.12, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.5 if k < 3 else 0.0)
        start = ROWS[k][0] - WING_X - 0.5                                            # (just under the plate's edge)
        x0 = start if sx > 0 else -start - wd
        hcube(wg, x0, -yy - ht_, -t / 2, wd, ht_ + 0.25, t, "frill")
        # flat triangular epoccipitals all down the outer edge of the squamosal
        if k >= 1:
            ex = start + wd - 0.5 if sx > 0 else -start - wd - 1.5
            hcube(wg, ex, -yy - ht_ * 0.5 - 1.0, -0.75, 2.0, 2.0, 1.5, "scute")
            hcube(wg, ex + (1.25 if sx > 0 else -0.5), -yy - ht_ * 0.5 - 0.5, -0.5, 1.25, 1.0, 1.0, "scute")
            ep += 1
        yy += ht_
    # the squamosal bar: a raised rim along the wing
    hcube(wg, (ROWS[2][0] - WING_X + 0.5) if sx > 0 else -(ROWS[2][0] - WING_X + 0.5) - 1.75, -yy + 1.0, -FRILL_T / 2 - 0.5,
          1.75, yy - 6.0, 0.75, "frill")

# ============================================================== legs: pillars behind, shorter sprawling arms in front
Q.hind_legs(hip=(10.75, 1.0, 0.0),
            thigh=dict(len=17.5, rot=-0.12, r=(6.75, 10.5, 8.5)),
            shin=dict(len=13.0, rot=0.30, r=(4.75, 7.5, 5.25)),
            meta=dict(len=5.5, rot=-0.33, r=(4.0, 3.5, 4.25)),
            foot=dict(rot=0.15, w=8.75, h=3.25, d=8.75), toes=3, toe_len=3.25)
Q.fore_legs(shoulder=(12.0, 13.25, -34.5),
            upper=dict(len=13.75, rot=0.36, r=(5.25, 8.25, 6.25)),
            fore=dict(len=11.0, rot=-0.62, r=(4.0, 6.25, 4.5)),
            hand=dict(rot=0.20, w=8.0, h=3.0, d=7.75), toes=5, toe_len=2.5, splay=0.10)

# ============================================================== tail: short and thick, held clear of the ground
TAIL_W = [18.0, 14.75, 12.0, 9.75, 7.75, 6.0, 4.5, 3.0]
TAIL_H = [17.0, 14.0, 11.25, 9.0, 7.25, 5.5, 4.25, 2.75]
TAIL_L = [8.5, 8.0, 8.0, 7.75, 7.5, 7.0, 6.5, 6.0]
TAIL_R = [-0.30, -0.10, -0.04, 0.0, 0.03, 0.04, 0.04, 0.05]
Q.tail_chain((0, -4.25, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: rows of big feature scales (NMC 2245)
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


# the feature scales: evenly spaced in rows, big along the back, smaller down the flanks (as on the hip skin)
dorsal_row("body", frange(-27, -3, 4.0), [(-3.0, 1.0), (3.0, 1.0)], 2.75, 1.25, 0.0, group="back")
dorsal_row("hips", frange(-7, 8, 4.0), [(-3.0, 1.0), (3.0, 1.0)], 2.75, 1.25, 0.0, group="back")
for n in range(1, 6):
    l = TAIL_L[n - 1]
    s = max(0.55, 1.0 - (n - 1) * 0.1)
    dorsal_row(f"tail{n}", frange(1.0, l - 1.0, 3.5), [(0, 1.0)], 2.25 * s, 1.0 * s, -0.2, lift=0.5, group="tail")
flank_row("body", frange(-31, -6, 4.5), -4.5, 2.75, 1.25)
flank_row("body", frange(-29, -8, 4.5), 1.5, 2.25, 1.0)
flank_row("body", frange(-27, -10, 5.0), 7.0, 1.75, 0.75)
flank_row("hips", frange(-6, 7, 4.5), -5.0, 2.75, 1.25)
flank_row("hips", frange(-4, 6, 5.0), 1.0, 2.0, 0.75)

EYES = [(sx * EYE_X, q(-5.75 * HS) + 1.125, q(-14.25 * HS) + 1.375) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("chasmosaurus: tubercles", oi, "epoccipitals", ep, "frill length", FRILL_H, "rig", RIG)
