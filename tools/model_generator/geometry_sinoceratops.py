"""Sinoceratops zhuchengensis - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "Chinese horned face" of the Late Cretaceous Wangshi Group (Zhucheng, Shandong), the only centrosaurine known
from Asia, about 7 m long - between a Styracosaurus and a Triceratops - as in the skeletons and in Fallen Kingdom,
where it licks the paralysed Owen and breaks free of a Carnotaurus:
 - a big head with a deep snout, a hooked keratin beak and a SHORT, STOUT NASAL HORN standing straight up over the
   nostrils; the brow horns only low, rounded bosses over the eyes
 - a frill taller than a Styracosaurus' (the film's), pierced by two big FENESTRAE (left open, as on the film animals),
   whose top edge carries the CROWN: ten short HORNLETS that curl forward over the frill, and on its back two thick
   knob-like processes jutting back and up (the film's two central spikes); knobby epoccipitals down the sides
 - a short, thick neck under the frill; a broad barrel of a body, highest over the hips
 - pillar-like hind legs with hoofed toes; shorter, semi-sprawled fore legs - the back slopes down to the shoulders
 - a short tail held clear of the ground; rows of rounded tubercles along the back and flanks (centrosaur skin)
Hatchlings have stubby horns and hornlets (the "horn" group) and a small frill - the crown grew as it matured.
(The trunk, legs and tail are the Styracosaurus' frame: the renderer draws it ~20 % bigger.)"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: broad, deep, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -39.75, 13), field=True, region="body")
ellipsoid(hips, (0, -2.5, 1.0), (15.5, 13.0, 13.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -12.0, 0.5), (7.0, 3.25, 10.0), n=4, m=2, clip=(-99, -10.5))  # sacral ridge

body = part("body", "hips", (0, -2.0, -9), (0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -13), (16.5, 16.0, 15.5), n=8, m=3)                  # the barrel
ellipsoid(body, (0, 3.5, -30), (15.0, 14.5, 10.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -11.5, -16), (7.5, 3.75, 15.5), n=4, m=2, clip=(-99, -10.5))  # dorsal ridge
rib = part("ribcage", "body", (0, 11.5, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (14.0, 6.0, 14.5), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: short and thick, under the frill
neck1 = part("neck1", "body", (0, 1.5, -38.5), (-0.10, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.25), (10.0, 10.5, 6.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.5, -6.5), (-0.05, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -2.75), (9.0, 9.75, 5.25), n=5, m=3, axis="z")

# ============================================================== head: deep and narrow, the long nasal horn, the frill
HS = 1.0                                    # head drawing scale (proportionally a little smaller than the Triceratops')
MASK_Z = (-34.0, -24.0)                     # (build.py: the film mask runs along the face between these z)
BEAK_TIP_Z = (-36.5, -39.5)                 # (build.py: the beak is worn paler toward its tip between these z)


def P(v):
    return tuple(c * HS for c in v)


def hcube(p, x, y, z, w, h, d, mat="skin", faces=None):
    cube(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces)


def hbevel(p, x, y, z, w, h, d, mat="skin", faces_full=None):
    bevel(p, x * HS, y * HS, z * HS, w * HS, h * HS, d * HS, mat, faces_full)


def htaper(p, widths, lens, mat, sign=-1):
    taper(p, [q(w * HS) for w in widths], [q(l * HS) for l in lens], mat, sign=sign)


head = part("head", "neck2", (0, 0.5, -5.5), (0.30, 0, 0), field=True, region="head")
hbevel(head, -8.5, -8.0, -13.0, 17, 15.5, 14)                                   # cranium (jaw muscles, the frill's root)
hbevel(head, -7.0, -7.0, -23.5, 14, 14.0, 11.5, faces_full={"bottom": "mouth"})   # deep face
hbevel(head, -5.25, -6.5, -31.0, 10.5, 12.5, 8.5, faces_full={"bottom": "mouth"})  # the deep, narrow snout
hbevel(head, -3.75, -5.0, -35.5, 7.5, 10.5, 5.5, faces_full={"bottom": "mouth"})   # rostral, narrowing to the beak
hcube(head, -2.5, -3.0, -39.0, 5.0, 9.0, 4.0, "beak")                           # the hooked upper beak
hcube(head, -1.75, 2.5, -40.0, 3.5, 4.0, 1.75, "beak")                          # its hooked point
hcube(head, -2.75, -5.75, -36.5, 5.5, 2.75, 2.0, "beak")                        # keratin over the rostral bone
hcube(head, -2.75, -9.0, -31.5, 5.5, 2.5, 7.5)                                  # the swollen nasal boss (horn root)
hcube(head, -6.0, -9.0, -12.5, 12.0, 1.75, 10.0)                                # skull roof
for k in range(4):                                                              # rugose skin over the face
    hcube(head, -1.5 + (k % 2) * 0.5, -7.75, -23.0 + k * 2.5, 1.5 + (k % 3) * 0.25, 0.75, 1.5)
EYE_X = q(8.6 * HS)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    hcube(head, xo(-8.75, 2.25), -8.5, -16.5, 2.25, 2.5, 5.5)                    # brow ridge over the eye
    cube(head, xo(-EYE_X, 0.5), q(-5.75 * HS), q(-14.25 * HS), 0.5, 2.25, 2.75, "eye")   # the eye
    hcube(head, xo(-9.0, 1.25), -3.25, -14.5, 1.25, 0.75, 3.5)                   # lower lid
    hcube(head, xo(-9.0, 1.5), -0.5, -11.0, 1.5, 6.5, 8.0)                       # jugal flare (the cheek)
    hcube(head, xo(-7.25, 1.0), 2.25, -27.0, 1.0, 2.5, 12.5)                     # upper lip line
    n = part(f"nostril{LR}", "head", P((sx * 3.9, -3.0, -32.0)), field=True, region="head")
    cube(n, -0.375, -1.0, -1.25, 0.75, 2.0, 2.5, "nostril")
    lid = part(f"eyelidL" if sx > 0 else "eyelidR", "head", (sx * (EYE_X + 0.3), q(-8.25 * HS), q(-14.25 * HS) + 1.375),
               field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")
    # epijugal: a small bony point on each cheek, out and down
    ej = part(f"cheekHorn{LR}", "head", P((sx * 8.75, 4.5, -7.5)), (0.0, 0, sx * 1.9), region="spike", group="horn")
    htaper(ej, [2.0, 1.25, 0.75], [0.75, 0.75, 0.5], "horn")
    # the brow "horns": only low, rounded bosses over the eyes (a centrosaurine)
    hb = part(f"browHorn{LR}", "head", P((sx * 5.5, -8.75, -14.5)), (0.5, 0, -sx * 0.25), region="spike", group="horn")
    htaper(hb, [3.5, 2.5, 1.25], [1.25, 1.0, 0.75], "horn")
# the NASAL HORN: SHORT and stout, rising straight up over the nostrils (Sinoceratops' is a low, thick horn - nothing
# like a Styracosaurus' lance); two parts so the paint runs root -> tip
hn = part("hornNose", "head", P((0, -8.75, -29.0)), (0.08, 0, 0), region="spike", group="horn")
htaper(hn, [6.0, 5.5, 4.75], [2.0, 2.0, 1.75], "horn")
hn["chain"] = (0.0, 0.6)
ht = part("hornNoseTip", "hornNose", P((0, -5.4, 0)), (-0.12, 0, 0), region="spike")
htaper(ht, [3.75, 2.75, 1.75, 0.75], [1.5, 1.25, 1.0, 0.75], "horn")
ht["chain"] = (0.6, 1.0)

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.25, -10.5)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -5.5, 0.25, -19.5, 11, 3.75, 19.5, "skin", {"top": "mouth"})
hbevel(jaw, -5.0, 2.5, -19.0, 10.0, 3.75, 17)                                    # deep lower jaw
hbevel(jaw, -7.5, -2.0, -3.5, 15, 7.5, 7.0)                                      # coronoid / adductors
hcube(jaw, -2.5, 0.25, -25.0, 5.0, 4.25, 6.0, "beak", {"top": "mouth"})         # the predentary beak
hcube(jaw, -1.75, 1.0, -26.5, 3.5, 2.75, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -3.5), field=True, region="head")
hcube(tongue, -2.75, -0.5, -12.0, 5.5, 1.25, 12.0, "tongue")

# the FRILL: a centrosaurine's, but taller than a Styracosaurus' (as Fallen Kingdom drew it), built in its own plane
# (x across, -y up the shield) and tilted back over the neck; its side wings curve forward round the neck and fan out
# in the display. Two big openings (the parietal FENESTRAE) pierce it either side of the midline - left open, as in the
# film animals. Along its top edge: the CROWN - ten short HORNLETS that curl FORWARD over the frill (five a side), and
# on the shield's back two thick knob-like processes jutting back and up (the film's "two central spikes").
frill = part("shield", "head", P((0, -5.5, -1.25)), (-0.98, 0, 0), field=True, region="head", group="frill")
ROWS = [(13.5, 2.75), (16.0, 2.75), (18.0, 2.75), (19.5, 2.75), (20.5, 2.75), (21.0, 2.5), (20.5, 2.5), (18.5, 2.25)]
HOLE = (2.75, 7.75)               # the fenestrae: x from .. to (each side) in rows 2..5
HOLE_ROWS = (2, 5)
WING = [(3.5, 2.75), (4.75, 2.75), (5.75, 2.75), (6.5, 2.75), (6.75, 2.75), (6.5, 2.5), (5.75, 2.25)]
FRILL_T = 2.5
WING_X = 9.5                      # the wings hinge on the central plate's sides here (x)
y = 0.0
for k, (wd, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 3 else 0.0)                                       # thicker at the base
    x0, x1 = -wd / 2 - 0.75, wd / 2 + 0.75
    if HOLE_ROWS[0] <= k <= HOLE_ROWS[1]:                                        # pierced: the bar, the two sides
        hcube(frill, -HOLE[0], -y - ht_, -t / 2, 2 * HOLE[0], ht_ + 0.25, t, "frill")
        for sx in (-1, 1):
            a, b = (HOLE[1], x1) if sx > 0 else (x0, -HOLE[1])
            hcube(frill, a, -y - ht_, -t / 2, b - a, ht_ + 0.25, t, "frill")
    else:
        hcube(frill, x0, -y - ht_, -t / 2, x1 - x0, ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
hcube(frill, -1.0, -y + 2.5, -FRILL_T / 2 - 0.5, 2.0, y - 3.5, 0.75, "frill")    # a low median ridge up the shield
# the thick parietal bar along the top edge the hornlets grow from
hcube(frill, -10.25, -y - 1.25, -1.75, 20.5, 2.25, 3.5, "frill")
ep = 0
# the CROWN: (x on the top edge, length, fan-out angle, base width) - five a side, each a two-part horn whose tip
# curls forward over the face of the frill (the hook that gives Sinoceratops its crown)
HORNLETS = [(1.5, 5.5, 0.04, 2.75), (4.25, 6.25, 0.16, 3.0), (6.75, 6.5, 0.32, 3.0), (8.75, 6.0, 0.52, 2.75),
            (10.25, 5.0, 0.80, 2.5)]
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, (xx, ln, fan, base) in enumerate(HORNLETS):
        sp = part(f"frillSpike{k}{LR}", "shield", P((sx * xx, -y - 0.75, 0.25)), (0.15, 0, sx * fan), region="spike", group="horn")
        l0 = ln * 0.55
        htaper(sp, [base, base * 0.8], [l0 / 2 + 0.1] * 2, "horn")
        sp["chain"] = (0.0, 0.55)
        tip = part(f"frillSpikeTip{k}{LR}", f"frillSpike{k}{LR}", P((0, -l0 + 0.2, 0)), (1.25, 0, 0), region="spike")
        htaper(tip, [base * 0.62, base * 0.42, base * 0.22], [(ln - l0) / 3 + 0.15] * 3, "horn")
        tip["chain"] = (0.55, 1.0)
    # the knob-like parietal process on the back of the shield, jutting back and up (the film's central spikes)
    kp = part(f"frillKnob{LR}", "shield", P((sx * 2.0, -y + 4.0, 1.25)), (-0.6, 0, sx * 0.12), region="spike", group="horn")
    htaper(kp, [3.0, 2.5, 1.75, 1.0], [1.5, 1.5, 1.25, 1.0], "horn")
    kp["chain"] = (0.1, 1.0)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    wg = part(f"frillWing{LR}", "shield", (sx * q(WING_X * HS), 0, 0), (0, sx * 0.34, 0), region="head", group="frill")
    yy = 0.0
    for k, (wd, ht_) in enumerate(WING):
        t = FRILL_T + (0.75 if k < 3 else 0.0)
        x0 = 0.0 if sx > 0 else -wd
        hcube(wg, x0, -yy - ht_ - 0.5, -t / 2, wd, ht_ + 0.25, t, "frill")
        # small knobby epoccipitals down the outer edge
        if k % 2 == 1:
            hcube(wg, (wd - 0.75) if sx > 0 else (-wd - 1.0), -yy - ht_ * 0.5 - 1.25, -1.0, 1.75, 1.75, 2.0, "scute"); ep += 1
        yy += ht_
    hcube(wg, (1.25 if sx > 0 else -3.25), -14.0, -FRILL_T / 2 - 0.5, 2.0, 11.0, 0.75, "frill")   # the squamosal bar

# ============================================================== legs: pillars behind, shorter sprawling arms in front
Q.hind_legs(hip=(11.0, 1.0, 0.0),
            thigh=dict(len=17.5, rot=-0.12, r=(7.0, 10.75, 8.75)),
            shin=dict(len=13.0, rot=0.30, r=(5.0, 7.75, 5.5)),
            meta=dict(len=5.5, rot=-0.33, r=(4.25, 3.5, 4.5)),
            foot=dict(rot=0.15, w=9.0, h=3.25, d=9.0), toes=3, toe_len=3.25)
Q.fore_legs(shoulder=(12.25, 13.25, -34.5),
            upper=dict(len=13.75, rot=0.36, r=(5.5, 8.5, 6.5)),
            fore=dict(len=11.0, rot=-0.62, r=(4.25, 6.5, 4.75)),
            hand=dict(rot=0.20, w=8.25, h=3.0, d=8.0), toes=5, toe_len=2.5, splay=0.10)

# ============================================================== tail: short and thick, held clear of the ground
TAIL_W = [18.5, 15.0, 12.25, 10, 8.0, 6.25, 4.75, 3.25]
TAIL_H = [17.5, 14.25, 11.5, 9.25, 7.5, 5.75, 4.5, 3.0]
TAIL_L = [8.5, 8.0, 8.0, 7.5, 7.5, 7.0, 6.5, 6.0]
TAIL_R = [-0.30, -0.10, -0.04, 0.0, 0.03, 0.04, 0.04, 0.05]
Q.tail_chain((0, -4.25, 12.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: rows of rounded tubercles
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


dorsal_row("body", frange(-28, -3, 3.5), [(-3.25, 1.0), (3.25, 1.0)], 2.25, 1.5, 0.0, group="back")
dorsal_row("hips", frange(-7, 8, 3.5), [(-3.25, 1.0), (3.25, 1.0)], 2.25, 1.5, 0.0, group="back")
for n in range(1, 6):
    l = TAIL_L[n - 1]
    s = max(0.55, 1.0 - (n - 1) * 0.1)
    dorsal_row(f"tail{n}", frange(1.0, l - 1.0, 3.0), [(0, 1.0)], 2.0 * s, 1.25 * s, -0.2, lift=0.5, group="tail")
flank_row("body", frange(-31, -6, 4.0), -3.0, 2.5, 1.5)
flank_row("body", frange(-27, -8, 4.5), 5.5, 2.25, 1.25)
flank_row("hips", frange(-6, 7, 4.0), -4.0, 2.5, 1.5)

EYES = [(sx * EYE_X, q(-5.75 * HS) + 1.125, q(-14.25 * HS) + 1.375) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("sinoceratops: tubercles", oi, "epoccipitals", ep, "hornlets", 2 * len(HORNLETS), "rig", RIG)
