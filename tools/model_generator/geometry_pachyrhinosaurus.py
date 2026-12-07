"""Pachyrhinosaurus canadensis / lakustai - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by
QuadrupedModel.java.tpl), built on the Styracosaurus' frame (geometry_styracosaurus.py). Minecraft model space: y down,
front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The "thick-nosed lizard" (Sternberg 1950) of the Late Cretaceous of Alberta and the Alaskan North Slope (the Prince
Creek Formation - dinosaurs that lived through polar winters), a centrosaurine ceratopsian 6-8 m long, bigger than a
Styracosaurus - as in the skeletons of the Pipestone Creek bonebed (and Walking with Dinosaurs 3D's Patchi, Prehistoric
Planet's "Ice Worlds"):
 - NO nasal horn: instead a huge, flat-topped, rugose bony BOSS over the nose (thick, wide, knobbly - for shoving
   matches, like a musk ox's horn boss), and smaller rugose pads over the eyes
 - a short frill whose top edge carries two big, flattened spikes curving out to the sides, a little hook beside the
   midline, short outer spikes - and the "unicorn" spike of P. lakustai standing up in the middle
 - a short, thick neck under the frill; a broad barrel of a body, highest over the hips; pillar hind legs, semi-sprawled
   fore legs; a short tail; rows of rounded tubercles (centrosaur skin)
Hatchlings have small bosses and spikes (the "horn" group) - the boss grew with age."""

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
HS = 1.06                                   # head drawing scale (the Styracosaurus' head, a little bigger and broader)
MASK_Z = (-36.0, -25.5)                     # (build.py: the film mask runs along the face between these z)
BEAK_TIP_Z = (-38.75, -42.0)                 # (build.py: the beak is worn paler toward its tip between these z)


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
    # the brow bosses: low, rugose pads over the eyes (no horns at all)
    hb = part(f"browHorn{LR}", "head", P((sx * 5.0, -8.75, -15.5)), (0.0, 0, -sx * 0.18), region="spike", group="horn")
    hcube(hb, -2.75, -1.75, -3.25, 5.5, 2.0, 6.5, "horn")
    hcube(hb, -2.0, -2.75, -2.25, 4.0, 1.25, 4.5, "horn")
    hb["chain"] = (0.0, 0.5)
# the NASAL BOSS: a huge, flat-topped, knobbly pad of bone over the nose and up to the eyes (keratin-covered in life) -
# its ramming and shoving weapon instead of a horn
hn = part("hornNose", "head", P((0, -6.5, -27.0)), (0.0, 0, 0), region="spike", group="horn")
hcube(hn, -5.0, -3.0, -8.5, 10.0, 3.5, 15.5, "horn")                             # the base of the boss, over the snout
hcube(hn, -4.25, -5.0, -7.5, 8.5, 2.25, 13.0, "horn")                            # its thick, flat top
hcube(hn, -3.0, -5.75, -6.0, 6.0, 1.0, 9.5, "horn")                              # the crown of the pad
for k, (bx, bz, bw) in enumerate([(-3.25, -6.75, 1.75), (1.5, -6.25, 1.75), (-1.0, -4.25, 2.0), (2.0, -2.0, 1.5),
                                  (-3.5, -1.5, 1.5), (-0.5, 0.75, 2.0), (1.75, 2.5, 1.5), (-2.75, 3.0, 1.5)]):
    hcube(hn, bx, -6.5 - (k % 2) * 0.25, bz, bw, 1.0, bw, "horn")                 # the rugose knobs over its surface
for sx in (-1, 1):
    hcube(hn, (2.5 if sx > 0 else -5.75), -4.0, -6.5, 3.25, 2.0, 10.0, "horn")   # the swollen sides of the pad
hn["chain"] = (0.0, 0.45)

# the lower beak (predentary) and the jaw
jaw = part("jaw", "head", P((0, 4.25, -10.5)), (0.05, 0, 0), field=True, region="head")
hcube(jaw, -5.5, 0.25, -19.5, 11, 3.75, 19.5, "skin", {"top": "mouth"})
hbevel(jaw, -5.0, 2.5, -19.0, 10.0, 3.75, 17)                                    # deep lower jaw
hbevel(jaw, -7.5, -2.0, -3.5, 15, 7.5, 7.0)                                      # coronoid / adductors
hcube(jaw, -2.5, 0.25, -25.0, 5.0, 4.25, 6.0, "beak", {"top": "mouth"})         # the predentary beak
hcube(jaw, -1.75, 1.0, -26.5, 3.5, 2.75, 1.75, "beak")
tongue = part("tongue", "jaw", (0, 0, -3.5), field=True, region="head")
hcube(tongue, -2.75, -0.5, -12.0, 5.5, 1.25, 12.0, "tongue")

# the FRILL: short (a centrosaurine's), built in its own plane (x across, -y up the shield) and tilted back over the
# neck; its side wings curve forward round the neck and fan out in the display. Along its top edge: the PARIETAL
# SPIKES, the Styracosaurus' crown - children of the shield, so they rise with it in the display.
frill = part("shield", "head", P((0, -5.5, -1.25)), (-1.02, 0, 0), field=True, region="head", group="frill")
ROWS = [(13.0, 2.75), (15.5, 2.75), (17.5, 2.75), (18.5, 2.75), (19.0, 2.5), (18.5, 2.25), (16.5, 2.0)]
WING = [(3.5, 2.75), (4.75, 2.75), (5.75, 2.75), (6.5, 2.75), (6.75, 2.5), (6.25, 2.25)]
FRILL_T = 2.5
WING_X = 9.0                      # the wings hinge on the central plate's sides here (x)
y = 0.0
for k, (wd, ht_) in enumerate(ROWS):
    t = FRILL_T + (0.75 if k < 3 else 0.0)                                       # thicker at the base
    hcube(frill, -wd / 2 - 0.75, -y - ht_, -t / 2, wd + 1.5, ht_ + 0.25, t, "frill")
    y += ht_
FRILL_H = q(y * HS)
hcube(frill, -1.0, -y + 2.5, -FRILL_T / 2 - 0.5, 2.0, y - 3.5, 0.75, "frill")    # a low median ridge up the shield
# the thick parietal bar along the top edge the spikes grow from
hcube(frill, -9.25, -y - 1.25, -1.75, 18.5, 2.25, 3.5, "frill")
ep = 0
# (x on the top edge, length, fan-out angle, back-sweep, base width): a small hook beside the midline, then the three
# long spikes (P3, P4, P5 of the palaeontologists - P4/P5 the longest), the outer ones fanning out sideways
SPIKES = [(2.5, 4.0, 0.15, -0.75, 2.5), (5.75, 13.5, 0.95, 0.10, 3.75), (8.75, 5.0, 1.25, -0.10, 2.5)]
# the "unicorn": the small midline spike of P. lakustai, standing up and back from the middle of the top edge
mid = part("frillSpikeMid", "shield", P((0.0, -y - 0.5, 0.0)), (-0.45, 0, 0), region="spike", group="horn")
htaper(mid, [2.75, 2.25, 1.75, 1.0], [1.75, 1.75, 1.5, 1.25], "horn")
mid["chain"] = (0.0, 1.0)
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, (xx, ln, fan, back, base) in enumerate(SPIKES):
        sp = part(f"frillSpike{k}{LR}", "shield", P((sx * xx, -y - 0.5, 0.0)), (back, 0, sx * fan), region="spike", group="horn")
        n = 6 if ln > 8 else 3
        widths = [base * (1.0 - 0.8 * j / max(1, n - 1)) for j in range(n)]
        htaper(sp, widths, [ln / n + 0.1] * n, "horn")
        sp["chain"] = (0.0, 1.0)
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
    hcube(wg, (1.25 if sx > 0 else -3.25), -13.0, -FRILL_T / 2 - 0.5, 2.0, 10.0, 0.75, "frill")   # the squamosal bar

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
print("pachyrhinosaurus: tubercles", oi, "epoccipitals", ep, "frill spikes", 2 * len(SPIKES) + 1, "rig", RIG)

# ============================================================== paint: the Styracosaurus' recipe (trike_skin: the beak, the
# face mask, the frill), its own skins. spike_l / spike_d colour the boss, the brow pads and the frill spikes (root -> tip).
RECIPE = "geometry_styracosaurus"
_P = dict(eye_glow=60, wrinkles=True, wrinkle_amt=0.22)
SKINS = {
    # Patchi (Walking with Dinosaurs 3D, the film): warm grey-brown with darker bands, a pale belly, the face and boss
    # pale, the frill a rusty orange-red veined dark
    "patchi": dict(base=(126, 108, 90), stripe=(78, 64, 52), belly=(206, 192, 170), accent=(110, 94, 78),
                   back=(88, 74, 60), back_amt=0.65, spike_l=(222, 212, 190), spike_d=(92, 80, 66),
                   claw0=(40, 36, 32), claw1=(120, 110, 96), ring=(64, 52, 42), iris=((206, 160, 72), (128, 86, 28)),
                   stripe_amt=0.6, blotch_amt=0.5, dorsal_stripes=True, scute=(150, 132, 112),
                   beak=((46, 40, 36), (120, 108, 94)), frill=((196, 96, 54), (70, 40, 28), (120, 52, 32)),
                   frill_style="veins", mask=(200, 188, 168), mask_amt=0.6, **_P),
    # Ice Worlds (Prehistoric Planet: the herds of the Alaskan winter): frost-grey with a dark face mask and a dark
    # back, the frill grey with pale eye-spots
    "ice_worlds": dict(base=(150, 150, 146), stripe=(96, 96, 96), belly=(214, 214, 210), accent=(130, 130, 128),
                       back=(92, 92, 94), back_amt=0.7, spike_l=(232, 230, 222), spike_d=(70, 70, 72),
                       claw0=(36, 36, 38), claw1=(116, 116, 116), ring=(70, 70, 72), iris=((196, 150, 70), (118, 80, 26)),
                       stripe_amt=0.35, blotch_amt=0.6, scute=(170, 170, 166),
                       beak=((36, 36, 38), (112, 110, 108)), frill=((140, 138, 134), (54, 54, 58), (226, 222, 208)),
                       frill_style="eyespots", mask=(60, 58, 60), mask_amt=0.75, **_P),
    # Evolution (Jurassic World Evolution 2): olive-green with dark stripes, a cream belly; the frill ochre-yellow
    # banded dark
    "evolution": dict(base=(108, 116, 74), stripe=(58, 64, 38), belly=(206, 200, 160), accent=(92, 100, 64),
                      back=(70, 78, 46), back_amt=0.6, spike_l=(226, 216, 180), spike_d=(64, 58, 40),
                      claw0=(36, 34, 28), claw1=(112, 108, 88), ring=(56, 60, 36), iris=((214, 178, 70), (136, 100, 24)),
                      stripe_amt=0.8, blotch_amt=0.45, dorsal_stripes=True, scute=(138, 142, 100),
                      beak=((40, 38, 32), (112, 108, 90)), frill=((214, 178, 76), (70, 56, 28), (120, 80, 34)),
                      frill_style="bands", **_P),
    # Pipestone Creek (the great P. lakustai bonebed of Alberta): rufous brown, a darker saddle, a buff belly; the frill
    # flushed crimson toward its spikes
    "pipestone": dict(base=(150, 94, 62), stripe=(94, 56, 36), belly=(218, 196, 164), accent=(130, 82, 54),
                      back=(102, 60, 40), back_amt=0.6, spike_l=(230, 214, 186), spike_d=(80, 50, 34),
                      claw0=(42, 34, 30), claw1=(124, 104, 90), ring=(84, 50, 34), iris=((216, 160, 62), (138, 84, 22)),
                      stripe_amt=0.45, blotch_amt=0.6, scute=(172, 118, 84),
                      beak=((44, 36, 32), (122, 104, 90)), frill=((160, 100, 72), (66, 24, 20), (192, 48, 36)),
                      frill_style="flush", **_P),
    # Prince Creek (the Alaskan North Slope, its winter coat): dark umber with a pale grey belly and dappled flanks; the
    # frill dark with pale veins
    "prince_creek": dict(base=(84, 72, 62), stripe=(50, 42, 36), belly=(172, 164, 152), accent=(72, 62, 54),
                         back=(58, 50, 44), back_amt=0.65, spike_l=(218, 210, 194), spike_d=(44, 38, 34),
                         claw0=(30, 28, 26), claw1=(102, 96, 90), ring=(46, 40, 36), iris=((212, 140, 56), (130, 70, 20)),
                         stripe_amt=0.3, blotch_amt=0.85, scute=(116, 104, 94),
                         beak=((30, 28, 28), (98, 94, 90)), frill=((96, 84, 76), (40, 30, 26), (180, 160, 140)),
                         frill_style="veins", **_P),
}
