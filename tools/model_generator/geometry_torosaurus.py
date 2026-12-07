"""Torosaurus latus - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with
TorosaurusPoser's frill display on top), built on the Triceratops' frame (geometry_triceratops.py) with the Chasmosaurus'
fenestrated-frill construction (geometry_chasmosaurus.py). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's model scale).

The "perforated lizard" (Marsh 1891: torus, a hole - not "bull") of the latest Cretaceous of western North America
(Hell Creek, Lance, Javelina...), a chasmosaurine as big as a Triceratops (~8-9 m) with the BIGGEST SKULL of any land
animal ever found (~2.8 m):
 - the Triceratops' body: a broad barrel highest over the hips, pillar hind legs, semi-sprawled shorter fore legs, a
   short thick tail, rows of big rounded tubercles
 - a huge, long head: a deep snout and hooked beak, a SMALL nasal horn, two LONG brow horns sweeping forward over the eyes
 - the FRILL: very long (longer than the rest of the skull), broad and rounded at the back, swept up and back over the
   shoulders, pierced by two big OVAL FENESTRAE either side of a midline bar; the back edge gently wavy with small, low
   epoccipitals and a shallow median notch; the squamosal side wings fan out in the display
(The 2010 "Toroceratops" idea - that a Torosaurus is just an old Triceratops whose frill thinned and opened up - is
nodded to in the Elder skin; the skulls since point to two animals.)"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: broad, deep, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -40.5, 14), field=True, region="body")
ellipsoid(hips, (0, -2.5, 1.0), (16.5, 13.5, 14.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -12.5, 0.5), (7.5, 3.5, 11.0), n=4, m=2, clip=(-99, -11))  # sacral ridge

body = part("body", "hips", (0, -2.0, -10), (0.06, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -14), (18.0, 17.0, 17.0), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 3.5, -33), (16.5, 15.5, 11.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -12.0, -18), (8.5, 4.0, 17.0), n=4, m=2, clip=(-99, -11))  # dorsal ridge
rib = part("ribcage", "body", (0, 12, -18), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (15.0, 6.5, 16.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: short and thick, under the frill
neck1 = part("neck1", "body", (0, 1.5, -42), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.5), (11.0, 11.5, 6.5), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -7.0), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.0), (9.75, 10.5, 5.5), n=5, m=3, axis="z")

# ============================================================== head: huge, with the beak, the horns and the frill
HS = 1.24                                   # the whole head is drawn at this scale (a third of the animal's length)


def P(v):
    return tuple(c * HS for c in v)


def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces)


def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None):
    bevel(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces_full)


def htaper(p, widths, lens, mat, sign=-1):
    taper(p, [q(w * HS) for w in widths], [q(l * HS) for l in lens], mat, sign=sign)


head = part("head", "neck2", (0, 0.5, -6.0), (0.30, 0, 0), field=True, region="head")
hbevel(head, -9.5, -9.0, -15.0, 19, 17, 16)                                     # cranium (horn bases, jaw muscles)
hbevel(head, -8.0, -7.5, -27.0, 16, 15, 13.5, faces_full={"bottom": "mouth"})   # deep face
hbevel(head, -6.0, -6.0, -35.0, 12, 13.0, 9.0, faces_full={"bottom": "mouth"})  # snout
hbevel(head, -4.25, -4.5, -40.25, 8.5, 11.0, 6.0, faces_full={"bottom": "mouth"})   # rostral, narrowing to the beak
hcube(head, -2.75, -2.5, -44.0, 5.5, 9.5, 4.25, "beak")                         # the hooked upper beak
hcube(head, -2.0, 3.0, -45.0, 4.0, 4.5, 2.0, "beak")                            # its hooked point
hcube(head, -3.25, -5.25, -41.25, 6.5, 3.0, 2.0, "beak")                        # keratin over the rostral bone
hcube(head, -2.5, -8.0, -31.0, 5.0, 2.0, 10.0)                                  # nasal bone ridge
hcube(head, -6.5, -10.0, -14.0, 13.0, 2.0, 11.0)                                # skull roof between the horns
for k in range(4):                                                              # rugose skin over the face
    hcube(head, -1.75 + (k % 2) * 0.5, -8.75, -30.0 + k * 2.75, 1.5 + (k % 3) * 0.25, 0.75, 1.5)
EYE_X = q(9.6 * HS)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-9.75, 2.5), -9.25, -18.0, 2.5, 3.0, 6.5)                     # brow boss over the eye
    cube(head, xo(-EYE_X, 0.5), q(-6.5 * HS), q(-15.75 * HS), 0.5, 2.25, 2.75, "eye")   # small eye, deep under the horn
    hcube(head, xo(-10.0, 1.25), -4.0, -16.0, 1.25, 0.75, 3.5)                   # lower lid
    hcube(head, xo(-10.0, 1.5), -1.0, -12.0, 1.5, 7.0, 9.0)                      # jugal flare (the cheek)
    hcube(head, xo(-8.5, 1.0), 2.25, -30.0, 1.0, 2.5, 14.0)                      # upper lip line
    n = part(f"nostril{LR}", "head", P((sx * 4.6, -3.25, -36.0)), field=True, region="head")
    cube(n, -0.375, -1.0, -1.25, 0.75, 2.0, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.3), q(-9.0 * HS), q(-15.75 * HS) + 1.375), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # epijugal: the bony point on each cheek, out and down
    ej = part(f"cheekHorn{LR}", "head", P((sx * 9.75, 5.0, -8.0)), (0.0, 0, sx * 1.9), region="spike", group="horn")
    htaper(ej, [2.25, 1.5, 0.75], [1.0, 1.0, 0.75], "horn")
    # the BROW HORNS: long, from over the eyes forward and up, curving forward toward the tip
    hb = part(f"horn{LR}", "head", P((sx * 6.0, -10.25, -14.0)), (0.80, 0, -sx * 0.12), region="spike", group="horn")
    htaper(hb, [5.0, 4.5, 4.0, 3.5, 3.0], [3.25, 3.25, 3.0, 3.0, 2.75], "horn")
    hb["chain"] = (0.0, 0.6)                                                    # (one root-to-tip colour ramp
    ht = part(f"hornTip{LR}", f"horn{LR}", P((0, -13.6, 0)), (0.22, 0, 0), region="spike")
    htaper(ht, [2.5, 2.0, 1.5, 1.0, 0.5], [2.25, 2.0, 1.75, 1.5, 1.0], "horn")
    ht["chain"] = (0.6, 1.0)                                                    #  over both horn parts)
# the NASAL HORN: short and thick over the nostrils
hn = part("hornNose", "head", P((0, -6.5, -33.0)), (0.38, 0, 0), region="spike", group="horn")   # seated on the snout
htaper(hn, [3.75, 3.0, 2.25, 1.25], [1.25, 1.25, 1.0, 0.75], "horn")                # small, low

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.5, -12.0)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -6.5, 0.25, -21.5, 13, 4.0, 21.5, "skin", {"top": "mouth"})
hbevel(jaw, -5.75, 2.75, -21.0, 11.5, 4.0, 19)                                   # deep lower jaw
hbevel(jaw, -8.5, -2.0, -4.0, 17, 8.0, 7.5)                                      # coronoid / adductors
hcube(jaw, -2.75, 0.25, -27.5, 5.5, 4.5, 6.5, "beak", {"top": "mouth"})         # the predentary beak
hcube(jaw, -2.0, 1.0, -29.0, 4.0, 3.0, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -4), field=True, region="head")
hcube(tongue, -3.0, -0.5, -13.0, 6, 1.25, 13.0, "tongue")


# the FRILL: the longest of any ceratopsian - longer than the rest of the skull - broad, rounded at the back and swept
# up and back over the neck and shoulders; pierced by two big OVAL parietal FENESTRAE either side of a midline bar (the
# "holes" that tell it from a Triceratops); the back edge gently wavy with small, low epoccipitals, a shallow median
# notch. Built in its own plane (x across, -y back along the shield), tilted back from the skull; its two side wings
# (the squamosals) curve forward and down round the neck and fan out flat in the display.
frill = part("shield", "head", P((0, -6.25, -1.5)), (-1.12, 0, 0), field=True, region="head", group="frill")
FRILL_T = 2.25
# (half-width of the parietal plate, row height) for each row from the skull back to the edge; the squamosal wings add
# their own width beside the plate in rows 0..9
ROWS = [(7.0, 2.75), (7.5, 2.75), (8.0, 2.75), (8.75, 2.75), (9.5, 2.75), (10.25, 2.75), (11.0, 2.75), (11.5, 2.75),
        (12.0, 2.75), (12.5, 2.75), (12.75, 2.75), (12.5, 2.5), (11.75, 2.5), (10.25, 2.25), (7.75, 2.0)]
# the fenestrae: rows -> (inner x, outer x) of each opening (ovals either side of the midline bar)
HOLES = {4: (2.5, 4.5), 5: (2.25, 5.75), 6: (2.25, 6.75), 7: (2.25, 7.5), 8: (2.25, 8.0), 9: (2.25, 8.0), 10: (2.5, 7.75),
         11: (2.75, 7.0), 12: (3.25, 5.75)}
HOLE = (2.25, 7.5)                # (build.py's frill painter: the openings' mean extent across, and their rows)
HOLE_ROWS = (4, 12)
NOTCH = {14: 1.25}                # the shallow median notch in the back edge
WING = [(2.0, 2.75), (2.5, 2.75), (3.0, 2.75), (3.25, 2.75), (3.5, 2.75), (3.5, 2.75), (3.25, 2.75), (3.0, 2.75),
        (2.5, 2.75), (1.75, 2.75)]
WING_X = 6.5                      # the wings hinge on the plate's sides here (x)
y = 0.0
for k, (hw, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 3 else 0.25 if k < 6 else 0.0)                   # thicker at the base
    cuts = []
    if k in HOLES:
        a, b = HOLES[k]
        cuts = [(-b, -a), (a, b)]
    if k in NOTCH:
        cuts.append((-NOTCH[k], NOTCH[k]))
    xs = [-hw]
    for a, b in sorted(cuts):
        xs += [a, b]
    xs.append(hw)
    for i in range(0, len(xs), 2):
        if xs[i + 1] - xs[i] >= 0.5:
            hcube(frill, xs[i], -y - ht_, -t / 2, xs[i + 1] - xs[i], ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
# the midline parietal bar, thickened, up the shield to the notch; raised rims round the openings
hcube(frill, -1.25, -y + 4.0, -FRILL_T / 2 - 0.5, 2.5, y - 5.0, 0.75, "frill")
for sx in (-1, 1):
    hcube(frill, sx * 8.75 - 0.5, -y + 3.5, -FRILL_T / 2 - 0.5, 1.0, 24.5, 0.75, "frill")     # the outer rim of the opening
ep = 0
# small, low epoccipitals along the rounded back edge (a wavy rim), the inner ones beside the notch
for sx in (-1, 1):
    for xx, yy_ in ((2.75, 0.0), (6.0, 0.25), (9.0, 1.25), (11.25, 3.25), (12.5, 5.75)):
        x = sx * xx
        hcube(frill, x - 1.25, -y + yy_ - 1.0, -0.75, 2.5, 1.25, 1.5, "scute")
        ep += 1
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.22, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.5 if k < 3 else 0.0)
        start = ROWS[k][0] - WING_X - 0.5                                            # (just under the plate's edge)
        x0 = start if sx > 0 else -start - wd
        hcube(wg, x0, -yy - ht_, -t / 2, wd, ht_ + 0.25, t, "frill")
        if k % 2 == 1:                                                              # small epoccipitals down the edge
            ex = start + wd - 0.5 if sx > 0 else -start - wd - 1.0
            hcube(wg, ex, -yy - ht_ * 0.5 - 0.75, -0.75, 1.5, 1.5, 1.5, "scute")
            ep += 1
        yy += ht_
    # the squamosal bar: a raised rim along the wing
    hcube(wg, (ROWS[2][0] - WING_X + 0.25) if sx > 0 else -(ROWS[2][0] - WING_X + 0.25) - 1.75, -yy + 1.0, -FRILL_T / 2 - 0.5,
          1.75, yy - 4.0, 0.75, "frill")

# ============================================================== legs: pillars behind, shorter sprawling arms in front
Q.hind_legs(hip=(12.0, 1.0, 0.0),
            thigh=dict(len=18.0, rot=-0.12, r=(7.75, 11.5, 9.5)),
            shin=dict(len=13.0, rot=0.30, r=(5.5, 8.25, 6.0)),
            meta=dict(len=5.5, rot=-0.33, r=(4.5, 3.75, 4.75)),
            foot=dict(rot=0.15, w=10.0, h=3.5, d=10.0), toes=3, toe_len=3.5)
Q.fore_legs(shoulder=(13.25, 13.625, -37.5),
            upper=dict(len=14.0, rot=0.36, r=(6.0, 9.0, 7.0)),
            fore=dict(len=11.25, rot=-0.62, r=(4.5, 7.0, 5.0)),
            hand=dict(rot=0.20, w=9.0, h=3.0, d=8.5), toes=5, toe_len=2.75, splay=0.10)

# ============================================================== tail: short and thick, held clear of the ground
TAIL_W = [20, 16.5, 13.5, 11, 8.75, 6.75, 5.0, 3.5]
TAIL_H = [19, 15.5, 12.5, 10, 8.0, 6.25, 4.75, 3.25]
TAIL_L = [9, 8.5, 8.5, 8, 8, 7.5, 7, 6.5]
TAIL_R = [-0.30, -0.10, -0.04, 0.0, 0.03, 0.04, 0.04, 0.05]
Q.tail_chain((0, -4.5, 13.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: rows of big rounded tubercles
oi = 0


def dorsal_row(parent, zs, xs, base, height, tilt, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        for xx, sc in xs:
            x = xx + rng.uniform(-0.15, 0.15); z = zz + rng.uniform(-0.25, 0.25)
            y = Q.surface_top(p, z, x) + lift
            scute(parent, f"tubercle{oi}", (x, y, z), (tilt + rng.uniform(-0.08, 0.08), 0, (-0.35 if xx < -0.5 else 0.35 if xx > 0.5 else 0)),
                  q(base * sc), q(height * sc * rng.uniform(0.85, 1.15)), group)
            oi += 1


def flank_row(parent, zs, y, base, height, sink=0.75, lean=1.35):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        sc = rng.uniform(0.85, 1.15)
        xs = Q.surface_x(p, y, z)
        if xs <= 0.0:
            continue
        for sx in (-1, 1):
            scute(parent, f"tubercle{oi}", (sx * (xs - sink), y, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base * sc), q(height * sc))
            oi += 1


dorsal_row("body", frange(-30, -3, 3.5), [(-3.5, 1.0), (3.5, 1.0)], 2.5, 1.75, 0.0, group="back")
dorsal_row("hips", frange(-8, 9, 3.5), [(-3.5, 1.0), (3.5, 1.0)], 2.5, 1.75, 0.0, group="back")
for n in range(1, 6):
    l = TAIL_L[n - 1]
    s = max(0.55, 1.0 - (n - 1) * 0.1)
    dorsal_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 2.25 * s, 1.5 * s, -0.2, lift=0.5, group="tail")
flank_row("body", frange(-34, -6, 4.0), -3.0, 2.75, 1.75)
flank_row("body", frange(-30, -8, 4.5), 6.0, 2.5, 1.5)
flank_row("hips", frange(-7, 8, 4.0), -4.0, 2.75, 1.75)

EYES = [(sx * EYE_X, q(-6.5 * HS) + 1.125, q(-15.75 * HS) + 1.375) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("torosaurus: tubercles", oi, "epoccipitals", ep, "frill length", FRILL_H, "rig", RIG)
_B = 16.0
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
print("snout z %.1f | frill top %s | tail tip z %.1f | hip y %.1f" % (_pt("head", (0, 0, -45 * HS))[2],
      tuple(round(v, 1) for v in _pt("shield", (0, -FRILL_H, 0))), _pt("tail8", (0, 0, 6.5))[2], 24 - _pt("hips")[1]))

# ============================================================== paint: the Chasmosaurus' recipe (the fenestrated frill and
# its display flush overlay, <variant>_flush.png), its own skins. Keys as the Triceratops' (spike_l / spike_d colour the
# horns root -> tip; frill = (shield, rim, pattern) with frill_style; flush = the frill's display flush colour).
RECIPE = "geometry_chasmosaurus"
_P = dict(eye_glow=60, wrinkles=True, wrinkle_amt=0.22)
SKINS = {
    # Evolution (Jurassic World Evolution): warm brown with dark bands over the back, a pale belly; the great frill
    # rust-orange with bold dark bands and a dark rim
    "evolution": dict(base=(132, 100, 72), stripe=(76, 52, 36), belly=(208, 188, 152), accent=(114, 86, 62),
                      back=(86, 62, 44), back_amt=0.7, spike_l=(232, 220, 192), spike_d=(62, 50, 40),
                      claw0=(40, 34, 30), claw1=(122, 106, 90), ring=(68, 48, 34), iris=((214, 160, 60), (136, 86, 22)),
                      stripe_amt=0.7, blotch_amt=0.5, dorsal_stripes=True, scute=(156, 124, 94),
                      beak=((44, 38, 34), (120, 106, 90)), frill=((206, 116, 58), (64, 36, 26), (118, 52, 30)),
                      frill_style="bands", mask=(78, 56, 40), mask_amt=0.5, flush=(220, 44, 40), **_P),
    # Lance (the Lance Formation of Wyoming, where Marsh's skulls came from): olive-grey, dark saddles, a straw belly;
    # two big pale eye-spots ringed dark high on the frill - flashed at rivals and hunters
    "lance": dict(base=(112, 110, 82), stripe=(56, 54, 38), belly=(202, 194, 154), accent=(94, 92, 66),
                  back=(76, 74, 52), back_amt=0.6, spike_l=(226, 214, 178), spike_d=(52, 46, 34),
                  claw0=(34, 32, 26), claw1=(108, 102, 84), ring=(50, 46, 32), iris=((212, 176, 70), (134, 98, 24)),
                  stripe_amt=0.55, blotch_amt=0.85, scute=(142, 138, 104),
                  beak=((40, 38, 30), (112, 106, 86)), frill=((140, 128, 86), (44, 38, 26), (234, 218, 168)),
                  frill_style="eyespots", flush=(226, 70, 40), **_P),
    # Javelina (the Javelina Formation of Big Bend, Texas - the southern Torosaurus): pale dusty sand, faint rust
    # bands, a cream belly; the frill streaked rust across its length
    "javelina": dict(base=(176, 156, 120), stripe=(124, 86, 56), belly=(230, 218, 188), accent=(154, 134, 100),
                     spike_l=(238, 228, 202), spike_d=(90, 72, 54), claw0=(46, 40, 34), claw1=(132, 118, 98),
                     ring=(106, 82, 58), iris=((222, 170, 72), (148, 92, 26)), stripe_amt=0.6, blotch_amt=0.7,
                     dorsal_stripes=True, scute=(198, 178, 140), beak=((52, 46, 38), (132, 118, 98)),
                     frill=((212, 184, 136), (108, 60, 36), (170, 84, 46)), frill_style="streaks", flush=(220, 56, 40), **_P),
    # Elder (the "Toroceratops" idea: a Triceratops grown old, its frill thinned and opened): the film Triceratops'
    # grey-brown gone grizzled and pale, deep wrinkles, the frill faded tan with the old dark veins
    "elder": dict(base=(134, 124, 110), stripe=(86, 78, 68), belly=(196, 186, 168), accent=(116, 108, 96),
                  back=(96, 88, 76), back_amt=0.7, spike_l=(236, 228, 208), spike_d=(84, 76, 64),
                  claw0=(44, 40, 36), claw1=(128, 120, 108), ring=(72, 64, 54), iris=((196, 150, 80), (120, 84, 34)),
                  stripe_amt=0.35, blotch_amt=0.7, scute=(160, 150, 132), eye_glow=60, wrinkles=True, wrinkle_amt=0.36,
                  beak=((58, 54, 48), (140, 130, 116)), frill=((184, 150, 112), (82, 60, 44), (120, 82, 56)),
                  frill_style="veins", mask=(84, 74, 62), mask_amt=0.4, flush=(206, 52, 46)),
    # Bison: dark chocolate brown (the plains herds), a darker back, a tawny belly; the frill dark, flushed crimson
    # toward its rim even at rest
    "bison": dict(base=(86, 66, 54), stripe=(50, 38, 32), belly=(166, 142, 112), accent=(74, 58, 48),
                  back=(58, 44, 36), back_amt=0.65, spike_l=(220, 208, 186), spike_d=(40, 34, 30),
                  claw0=(28, 26, 24), claw1=(102, 94, 86), ring=(46, 36, 30), iris=((216, 132, 50), (132, 64, 18)),
                  stripe_amt=0.3, blotch_amt=0.5, scute=(118, 96, 80),
                  beak=((30, 28, 26), (98, 92, 86)), frill=((104, 80, 66), (52, 20, 18), (186, 44, 36)),
                  frill_style="flush", flush=(214, 34, 40), **_P),
}
