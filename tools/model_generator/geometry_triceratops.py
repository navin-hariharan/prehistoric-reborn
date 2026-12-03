"""Triceratops horridus - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The three-horned face of the Late Cretaceous (Hell Creek), as in the skeletons and the films:
 - a HUGE head, a third of the body length: a deep snout ending in a hooked, parrot-like beak (keratin), a short thick
   nasal horn, two long brow horns sweeping forward and up over the eyes, small eyes set deep under them, cheek
   (epijugal) points, and the solid bony FRILL rising up and back over the neck, rimmed with epoccipital points
 - a short, thick neck hidden under the frill; a broad barrel of a body, highest over the hips; a belly the animal
   breathes with
 - pillar-like hind legs with broad, hoofed, four-toed feet; shorter, semi-sprawled fore legs (the elbows turned out)
   with five short, hoofed fingers - so the back slopes down from the hips to the shoulders
 - a short, thick tail held clear of the ground
 - rows of big rounded tubercles along the back and flanks (the skin impressions of the real fossils)"""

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
HS = 1.18                                   # the whole head is drawn at this scale (a third of the animal's length)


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
    htaper(hb, [5.0, 4.5, 4.0, 3.5, 3.0], [3.0, 3.0, 3.0, 2.75, 2.5], "horn")
    hb["chain"] = (0.0, 0.6)                                                    # (one root-to-tip colour ramp
    ht = part(f"hornTip{LR}", f"horn{LR}", P((0, -13.6, 0)), (0.22, 0, 0), region="spike")
    htaper(ht, [2.5, 2.0, 1.5, 1.0, 0.5], [2.25, 2.0, 1.75, 1.5, 1.0], "horn")
    ht["chain"] = (0.6, 1.0)                                                    #  over both horn parts)
# the NASAL HORN: short and thick over the nostrils
hn = part("hornNose", "head", P((0, -6.5, -33.0)), (0.38, 0, 0), region="spike", group="horn")   # seated on the snout
htaper(hn, [4.5, 3.75, 3.0, 2.25, 1.25], [1.5, 1.5, 1.5, 1.25, 1.0], "horn")

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.5, -12.0)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -6.5, 0.25, -21.5, 13, 4.0, 21.5, "skin", {"top": "mouth"})
hbevel(jaw, -5.75, 2.75, -21.0, 11.5, 4.0, 19)                                   # deep lower jaw
hbevel(jaw, -8.5, -2.0, -4.0, 17, 8.0, 7.5)                                      # coronoid / adductors
hcube(jaw, -2.75, 0.25, -27.5, 5.5, 4.5, 6.5, "beak", {"top": "mouth"})         # the predentary beak
hcube(jaw, -2.0, 1.0, -29.0, 4.0, 3.0, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -4), field=True, region="head")
hcube(tongue, -3.0, -0.5, -13.0, 6, 1.25, 13.0, "tongue")

# the FRILL: a solid bony shield rising up and back from the back of the skull, wider toward the top, rimmed with
# the triangular epoccipitals. Built in its own plane (x across, -y up the shield), tilted back over the neck; its
# two side wings curve forward and down round the neck (a saddle) and fan out flat in the display.
frill = part("shield", "head", P((0, -6.0, -1.5)), (-1.10, 0, 0), field=True, region="head", group="frill")
ROWS = [(14.0, 3.0), (17.5, 3.0), (20.0, 3.0), (21.5, 3.0), (22.0, 3.0), (21.5, 2.75), (20.0, 2.5), (17.5, 2.25),
        (14.0, 2.0), (9.0, 1.75)]
WING = [(4.0, 3.0), (5.5, 3.0), (6.75, 3.0), (7.75, 3.0), (8.25, 3.0), (8.5, 2.75), (8.0, 2.5), (7.0, 2.25), (5.0, 2.0)]
FRILL_T = 2.75
WING_X = 10.5                     # the wings hinge on the central plate's sides here (x)
y = 0.0
for k, (wd, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 3 else 0.0)                                       # thicker at the base
    hcube(frill, -wd / 2 - (0.75 if k < 9 else 0.0), -y - ht_, -t / 2, wd + (1.5 if k < 9 else 0.0), ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
hcube(frill, -1.25, -y + 3.0, -FRILL_T / 2 - 0.5, 2.5, y - 4.0, 0.75, "frill")   # a low median ridge up the shield
ep = 0
for xx in (-4.0, 0.0, 4.0):                                                      # epoccipitals along the top edge
    hcube(frill, xx - 1.0, -y - 1.75, -1.0, 2.0, 2.0, 2.0, "scute"); ep += 1
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.32, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.75 if k < 3 else 0.0)
        x0 = 0.0 if sx > 0 else -wd
        hcube(wg, x0, -yy - ht_ - 0.5, -t / 2, wd, ht_ + 0.25, t, "frill")
        # an epoccipital at the outer edge of every other row
        if k % 2 == 0 and k > 0:
            hcube(wg, (wd - 0.75) if sx > 0 else (-wd - 1.0), -yy - ht_ * 0.5 - 1.25, -1.0, 1.75, 2.0, 2.0, "scute"); ep += 1
        yy += ht_
    hcube(wg, (1.5 if sx > 0 else -3.5), -16.0, -FRILL_T / 2 - 0.5, 2.0, 12.0, 0.75, "frill")   # the squamosal bar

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
print("triceratops: tubercles", oi, "epoccipitals", ep, "rig", RIG)
