"""Aquilops americanus - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl),
built on the Protoceratops' frame (geometry_protoceratops.py), much smaller (the renderer's scale makes it ~60 cm).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "eagle face" (Farke et al. 2014) of the Early Cretaceous Cloverly Formation of Montana (~108 million years ago):
the oldest named ceratopsian of North America, a tiny early neoceratopsian - about 60 cm long and 1.5 kg, the size of a
raven - known from a skull no bigger than a palm:
 - a big head for its size: a low, narrow snout ending in a strongly HOOKED, eagle-like beak with a pointed, forward
   jutting tip of the rostral bone over it; small cheek points; no horns at all
 - a SHORT, small frill sweeping straight back (no openings: an early ceratopsian)
 - a light, slender body; long hind legs (a quick, partly two-legged runner), short arms
 - a long tail, not deep: no fin"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: compact and narrow, the back arched over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -32.5, 10.5), field=True, region="body")
ellipsoid(hips, (0, -2.0, 1.0), (9.5, 9.5, 10.0), n=8, m=3)                    # pelvis & haunches (light)
ellipsoid(hips, (0, -9.75, 0.5), (5.0, 3.0, 8.0), n=4, m=2, clip=(-99, -8.25))   # sacral ridge (the arch's crest)

body = part("body", "hips", (0, -1.5, -7), (0.11, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -10.5), (9.75, 10.75, 11.5), n=8, m=3)                # the slender barrel
ellipsoid(body, (0, 2.5, -21.5), (8.75, 9.75, 7.5), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -8.75, -12), (5.0, 3.0, 12.0), n=4, m=2, clip=(-99, -8.0))   # dorsal ridge
rib = part("ribcage", "body", (0, 9.25, -12), field=True, region="body")
ellipsoid(rib, (0, 1.25, 0), (10.0, 4.5, 10.5), n=5, m=3, clip=(-2, 99))       # belly (it breathes)

# ============================================================== neck: short, under the frill
neck1 = part("neck1", "body", (0, 1.5, -29.0), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -2.5), (7.75, 8.25, 4.75), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -5.0), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.25), (7.25, 7.75, 4.25), n=5, m=3, axis="z")

# ============================================================== head: big, deep-snouted, the parrot beak, the frill
HS = 0.74                                   # head drawing scale (a big head for the body)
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
hbevel(head, -4.25, -7.0, -30.0, 8.5, 12.5, 8.5, faces_full={"bottom": "mouth"})   # the low, narrow snout
hbevel(head, -3.0, -6.5, -35.0, 6.0, 11.0, 5.5, faces_full={"bottom": "mouth"})    # rostral, narrowing to the beak
hcube(head, -2.75, -6.0, -37.5, 5.5, 10.0, 3.0, "beak")                         # the hooked upper beak: narrowing
hcube(head, -2.0, -6.0, -39.5, 4.0, 11.5, 2.25, "beak")                         # forward and curving down...
hcube(head, -1.25, -4.75, -41.0, 2.5, 11.25, 1.75, "beak")                      # ...to the parrot's hook
hcube(head, -0.75, 5.0, -40.5, 1.5, 2.25, 1.5, "beak")                          # its sharp point, over the lower beak
hcube(head, -2.75, -7.75, -35.5, 5.5, 2.75, 2.0, "beak")                        # keratin over the rostral bone
hcube(head, -1.5, -7.25, -42.5, 3.0, 2.5, 7.25, "beak")                         # the EAGLE's beak: the rostral's pointed
hcube(head, -1.0, -6.5, -44.0, 2.0, 4.5, 1.5, "beak")                           # tip juts forward over the hook...
hcube(head, -1.0, -5.0, -42.5, 2.0, 6.5, 1.75, "beak")                          # ...and curls down into it (one piece)
hcube(head, -2.5, -8.25, -31.0, 5.0, 1.5, 9.0)                                  # the low nasal profile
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
    htaper(ej, [2.5, 1.75, 1.0], [1.0, 1.0, 0.75], "horn")
# no horns: only a faint swelling over the nose (the "horn" group: none on a hatchling)
hn = part("hornNose", "head", P((0, -8.0, -27.0)), (0.2, 0, 0), region="spike", group="horn")
htaper(hn, [3.0, 2.0], [0.75, 0.5], "horn")

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.25, -9.5)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -5.0, 0.25, -19.0, 10, 3.75, 19.0, "skin", {"top": "mouth"})
hbevel(jaw, -4.5, 2.5, -18.5, 9.0, 3.75, 16.5)                                   # deep lower jaw
hbevel(jaw, -7.0, -2.0, -3.5, 14, 7.5, 7.0)                                      # coronoid / adductors (a strong bite)
hcube(jaw, -2.25, 0.25, -24.5, 4.5, 4.25, 5.5, "beak", {"top": "mouth"})        # the predentary beak
hcube(jaw, -1.5, 1.0, -26.0, 3.0, 2.75, 1.75, "beak")
hcube(jaw, -1.0, 1.25, -28.0, 2.0, 2.25, 2.0, "beak")                          # its tip, tucked under the hook
tongue = part("tongue", "jaw", (0, 0, -3.25), field=True, region="head")
hcube(tongue, -2.5, -0.5, -11.5, 5.0, 1.25, 11.5, "tongue")

# the FRILL: broad and fan-shaped, built in its own plane (x across, -y up the shield) and swept back and up over the
# neck - flatter than a centrosaur's shield; its edge is smooth (no epoccipitals), a little thickened; two big parietal
# openings pierce it either side of the midline bar. Its short side wings (the squamosals) curve forward round the neck
# and fan out in the display.
frill = part("shield", "head", P((0, -5.5, -0.5)), (-1.25, 0, 0), field=True, region="head", group="frill")
ROWS = [(12.0, 2.75), (14.0, 2.75), (15.5, 2.75), (16.0, 2.5), (14.5, 2.25)]
HOLE = (2.0, 7.5)                 # the fenestrae: x from .. to (each side) in rows 2..6
HOLE_ROWS = (99, 99)                # (no openings: an early ceratopsian's short frill)
WING = [(2.0, 2.25), (2.5, 2.25), (2.5, 2.25)]
FRILL_T = 2.0
WING_X = 7.0                      # the wings hinge on the central plate's sides here (x)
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
hcube(frill, -7.25, -y - 0.75, -1.0, 14.5, 1.5, 2.0, "frill")                    # the smooth, thickened back edge
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.30, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.75 if k < 2 else 0.0)
        x0 = 0.0 if sx > 0 else -wd
        hcube(wg, x0, -yy - ht_ - 0.5, -t / 2, wd, ht_ + 0.25, t, "frill")
        yy += ht_
    hcube(wg, (0.75 if sx > 0 else -2.25), -6.5, -FRILL_T / 2 - 0.5, 1.5, 5.5, 0.75, "frill")   # the squamosal bar

# ============================================================== legs: longer behind; broad, shovel-clawed feet
Q.hind_legs(hip=(7.5, 1.0, 0.0),
            thigh=dict(len=14.5, rot=-0.18, r=(4.5, 7.75, 6.0)),
            shin=dict(len=13.0, rot=0.38, r=(3.0, 6.75, 3.5)),
            meta=dict(len=6.5, rot=-0.42, r=(2.5, 3.5, 2.75)),
            foot=dict(rot=0.15, w=5.5, h=2.0, d=7.0), toes=3, toe_len=3.5)
Q.fore_legs(shoulder=(7.75, 9.75, -25.5),
            upper=dict(len=13.0, rot=0.36, r=(3.25, 6.75, 4.0)),
            fore=dict(len=11.0, rot=-0.62, r=(2.5, 5.75, 2.75)),
            hand=dict(rot=0.20, w=5.0, h=2.0, d=5.0), toes=5, toe_len=1.75, splay=0.10)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
d_fore = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + d_fore), pv[2])

# ============================================================== tail: deep and flat-sided, a low fin over its middle
TAIL_W = [11.0, 8.5, 6.75, 5.5, 4.5, 3.5, 2.75, 2.0]
TAIL_H = [10.5, 8.75, 7.25, 6.0, 5.0, 4.0, 3.0, 2.25]
TAIL_L = [7.0, 7.0, 7.0, 6.75, 6.5, 6.0, 5.5, 5.0]
TAIL_R = [-0.30, -0.08, -0.02, 0.02, 0.04, 0.05, 0.05, 0.05]
Q.tail_chain((0, -3.5, 9.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
FIN = [0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0]                                  # (no fin: a slim tail)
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
print("aquilops: tubercles", oi, "rig", RIG)

# ============================================================== paint: the Protoceratops' recipe (trike_skin: the beak, the
# face mask, the frill), its own skins. spike_l / spike_d colour the cheek points (root -> tip).
RECIPE = "geometry_protoceratops"
_P = dict(eye_glow=70, wrinkles=True, wrinkle_amt=0.14)
SKINS = {
    # Evolution (Jurassic World Evolution 3): leaf green with dark stripes over the back, a cream belly; the frill
    # orange with dark veins, a dark eye-mask
    "evolution": dict(base=(96, 128, 72), stripe=(52, 74, 40), belly=(222, 220, 180), accent=(84, 112, 62),
                      back=(62, 86, 46), back_amt=0.6, spike_l=(232, 222, 190), spike_d=(70, 62, 44),
                      claw0=(40, 38, 30), claw1=(120, 116, 96), ring=(50, 66, 36), iris=((224, 176, 60), (150, 96, 20)),
                      stripe_amt=0.75, blotch_amt=0.45, dorsal_stripes=True, scute=(122, 152, 94),
                      beak=((52, 46, 36), (180, 160, 120)), frill=((226, 130, 56), (70, 40, 26), (120, 60, 30)),
                      frill_style="veins", mask=(46, 52, 36), mask_amt=0.6, **_P),
    # Cloverly (the Cloverly Formation of Montana, where its skull was found): warm brown, dark bands, a buff belly; the
    # frill banded rust and sand
    "cloverly": dict(base=(150, 112, 78), stripe=(92, 62, 40), belly=(226, 206, 170), accent=(132, 98, 68),
                     back=(104, 74, 50), back_amt=0.6, spike_l=(234, 220, 190), spike_d=(90, 64, 42),
                     claw0=(44, 36, 30), claw1=(128, 108, 90), ring=(84, 58, 38), iris=((222, 164, 62), (146, 88, 22)),
                     stripe_amt=0.7, blotch_amt=0.6, dorsal_stripes=True, scute=(172, 136, 100),
                     beak=((48, 40, 34), (164, 140, 110)), frill=((206, 170, 120), (104, 62, 38), (160, 82, 44)),
                     frill_style="bands", mask=(98, 64, 42), mask_amt=0.5, **_P),
    # Raven (it was the size of one): glossy blue-black, a slate belly, a pale ivory beak; the frill with two pale
    # eye-spots ringed dark
    "raven": dict(base=(48, 50, 58), stripe=(28, 30, 36), belly=(112, 116, 126), accent=(58, 62, 74),
                  back=(34, 36, 44), back_amt=0.6, spike_l=(220, 216, 204), spike_d=(40, 40, 46),
                  claw0=(24, 24, 28), claw1=(92, 92, 98), ring=(30, 32, 38), iris=((230, 190, 70), (160, 110, 24)),
                  stripe_amt=0.3, blotch_amt=0.4, scute=(70, 74, 86),
                  beak=((176, 170, 150), (236, 230, 210)), frill=((70, 74, 88), (24, 24, 30), (214, 210, 196)),
                  frill_style="eyespots", **_P),
    # Fern: the Early Cretaceous understorey - mottled olive and moss, a pale yellow throat; the frill flushed crimson
    # toward its rim
    "fern": dict(base=(110, 116, 68), stripe=(62, 70, 38), belly=(210, 208, 150), accent=(80, 96, 50),
                 back=(74, 82, 44), back_amt=0.55, spike_l=(226, 216, 178), spike_d=(60, 58, 38),
                 claw0=(36, 36, 28), claw1=(112, 110, 90), ring=(60, 66, 36), iris=((210, 178, 64), (134, 100, 22)),
                 stripe_amt=0.35, blotch_amt=0.95, scute=(132, 140, 86),
                 beak=((44, 42, 32), (150, 140, 110)), frill=((140, 130, 86), (64, 24, 22), (196, 52, 40)),
                 frill_style="flush", **_P),
    # Sagebrush: pale sandy grey with a russet back and a white belly (the dry Montana uplands); the frill veined rust
    "sagebrush": dict(base=(180, 168, 140), stripe=(124, 98, 72), belly=(238, 232, 216), accent=(160, 146, 118),
                      back=(150, 104, 72), back_amt=0.6, spike_l=(238, 230, 210), spike_d=(110, 88, 64),
                      claw0=(52, 46, 40), claw1=(140, 128, 112), ring=(118, 90, 64), iris=((216, 160, 68), (140, 88, 26)),
                      stripe_amt=0.4, blotch_amt=0.6, scute=(198, 186, 158),
                      beak=((60, 52, 44), (170, 156, 132)), frill=((210, 182, 140), (112, 64, 40), (168, 84, 48)),
                      frill_style="veins", **_P),
}
