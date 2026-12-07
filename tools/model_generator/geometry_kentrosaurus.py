"""Kentrosaurus aethiopicus - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl,
the quick double lash laid on top by KentrosaurusRenderer), built on the Stegosaurus' frame (geometry_stegosaurus.py) - half
its size (the renderer's scale). Minecraft model space: y down, front = -z, 1 unit = 1/16 block.

The "spiky lizard" (Hennig 1915) of the Late Jurassic Tendaguru Formation of Tanzania, a stegosaur ~4.5 m long, as in the
mounted skeletons (Berlin):
 - the Stegosaurus' build - the small, low head, the short neck, the back arched over the hips on long hind legs, short
   fore legs - but slimmer, the tail long and thin
 - PLATES only on the front half: pairs of narrow, upright plates along the neck and the shoulders, getting taller...
 - ...becoming SPIKES over the hips: pairs of tall, slender spikes on the hips and all along the tail, longer and
   longer toward the tip, the last pairs the longest, swept back (no separate thagomizer: the whole back half is one)
 - a long SHOULDER SPIKE on each side, jutting back and out from the shoulder
 - small rounded osteoderms on the flanks"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep and narrow, arched highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -44.0, 14), field=True, region="body")
ellipsoid(hips, (0, -3.0, 1.0), (11.75, 13.0, 14.0), n=8, m=3)                 # pelvis & the big thigh muscles
ellipsoid(hips, (0, -14.5, 1.0), (5.5, 3.0, 11.0), n=4, m=2, clip=(-99, -13))  # the high sacral arch

body = part("body", "hips", (0, -1.5, -10), (0.24, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -12), (12.0, 14.0, 15.0), n=8, m=3)                  # the deep, narrower barrel
ellipsoid(body, (0, 3.5, -28), (11.5, 12.0, 10.0), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -12.5, -14), (5.0, 3.0, 15.0), n=4, m=2, clip=(-99, -11))  # dorsal ridge
rib = part("ribcage", "body", (0, 11, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (11.5, 6.0, 14.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== neck: short, curving down from the shoulders
neck1 = part("neck1", "body", (0, 2.5, -35), (0.16, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.5), (7.5, 8.5, 6.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -6.5), (0.12, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.25), (6.25, 7.0, 5.5), n=5, m=3, axis="z")
neck3 = part("neck3", "neck2", (0, 0.25, -6.0), (0.08, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0, -3.0), (5.25, 5.75, 5.0), n=5, m=3, axis="z")

# ============================================================== head: tiny, long and narrow, held low
head = part("head", "neck3", (0, 0.5, -5.5), (0.10, 0, 0), field=True, region="head")
bevel(head, -4.25, -5.0, -7.0, 8.5, 8.5, 8.0)                                   # braincase (the small brain)
bevel(head, -3.75, -4.25, -13.0, 7.5, 7.25, 6.5, faces_full={"bottom": "mouth"})   # cheeks
bevel(head, -3.0, -3.5, -18.5, 6.0, 6.0, 6.0, faces_full={"bottom": "mouth"})   # the narrow snout
cube(head, -2.25, -2.75, -21.5, 4.5, 4.75, 3.25, "beak")                        # the keratin upper beak
cube(head, -1.75, -0.5, -22.25, 3.5, 2.5, 1.25, "beak")                         # its point
cube(head, -1.5, -5.5, -15.0, 3.0, 1.0, 9.0)                                    # nasal ridge
cube(head, -3.5, -5.75, -6.5, 7.0, 1.0, 5.0)                                    # skull roof
EYE_X = 4.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.5, 1.25), -4.75, -10.5, 1.25, 1.5, 4.0)                    # brow ridge over the eye
    cube(head, xo(-EYE_X, 0.5), -3.5, -9.75, 0.5, 2.0, 2.5, "eye")              # the eye, high on the side
    cube(head, xo(-4.25, 0.75), 2.0, -16.5, 0.75, 1.25, 11.0)                   # the cheek fold over the teeth
    n = part(f"nostril{LR}", "head", (sx * 2.6, -1.75, -19.75), field=True, region="head")
    cube(n, -0.375, -0.75, -1.0, 0.75, 1.5, 2.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -5.75, -8.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 2.5, 3.5, "lid")

jaw = part("jaw", "head", (0, 2.75, -5.0), (0.05, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.0, -13.0, 6.5, 2.0, 13.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 1.25, -12.5, 6.0, 3.0, 12.0)                                   # the lower jaw
cube(jaw, -1.75, 0.0, -16.0, 3.5, 2.5, 3.25, "beak", {"top": "mouth"})          # the predentary beak
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.5, -10.0, 3.5, 1.0, 10.0, "tongue")
for sx in (-1, 1):                                                              # the leaf-shaped cheek teeth
    for k in range(5):
        t = part(f"tooth{'L' if sx > 0 else 'R'}{k}", "head", (sx * 2.5, 2.5, -16.0 + k * 2.0), region="tooth")
        cube(t, -0.25, -0.25, -0.5, 0.5, 1.0, 1.0, "tooth")

# throat ossicles: a pavement of small bony studs under the neck (the gular armour of the real skeletons)
oi = 0
for nm, zs, y0, half in (("neck1", (-1.5, -4.0), 6.5, 4.0), ("neck2", (-1.5, -4.0), 5.25, 3.25), ("neck3", (-1.5,), 4.0, 2.5)):
    for zz in zs:
        for xx in (-half * 0.55, 0.0, half * 0.55):
            cube(BYNAME[nm], xx - 0.75, y0, zz - 0.75, 1.5, 1.0, 1.5, "scute")
            oi += 1

# ============================================================== legs: long pillars behind, short ones in front
Q.hind_legs(hip=(10.5, 1.0, 0.0),
            thigh=dict(len=19.5, rot=-0.10, r=(6.5, 11.0, 8.5)),
            shin=dict(len=14.5, rot=0.26, r=(4.75, 8.5, 5.5)),
            meta=dict(len=6.0, rot=-0.28, r=(4.0, 4.0, 4.25)),
            foot=dict(rot=0.12, w=9.0, h=3.5, d=9.0), toes=3, toe_len=3.25)
Q.fore_legs(shoulder=(10.0, 10.0, -30.0),
            upper=dict(len=15.25, rot=0.29, r=(4.75, 7.5, 5.75)),
            fore=dict(len=12.75, rot=-0.49, r=(3.75, 6.75, 4.25)),
            hand=dict(rot=-0.08, w=7.5, h=3.0, d=7.0), toes=5, toe_len=2.25, splay=0.06)

# ============================================================== tail: long and muscular, held clear of the ground
TAIL_W = [15, 12.0, 9.75, 8.0, 6.5, 5.25, 4.25, 3.25]
TAIL_H = [16, 12.5, 10.0, 8.25, 6.75, 5.5, 4.5, 3.5]
TAIL_L = [10.5, 10.5, 10.5, 10, 10, 9.5, 9.5, 10.0]
TAIL_R = [-0.16, -0.04, 0.0, 0.03, 0.04, 0.05, 0.05, 0.04]
Q.tail_chain((0, -6.0, 13.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the PLATES: two staggered rows, 17 in all
PLATE_PROFILE = [0.62, 0.84, 0.97, 1.0, 0.95, 0.84, 0.68, 0.5, 0.3]           # width (along the body) up the plate


def plate(parent, name, z, side, height, width, lean=0.18, tilt=0.12, sink=1.25):
    """A broad, thin, rounded-diamond plate standing up from the spine: pivot at its root (sunk into the back),
    its blade in the y-z plane, leaning a little back, the rows splaying a little outward."""
    p = BYNAME[parent]
    x = side * 1.25
    y = Q.surface_top(p, z, x) + sink
    pl = part(name, parent, (x, y, z), (-lean, 0, side * tilt), region="spike", group="horn")
    n = len(PLATE_PROFILE)
    hk = height / n
    for k, f in enumerate(PLATE_PROFILE):
        w = max(1.0, q(width * f))
        th = 1.75 if k < 3 else 1.25 if k < 6 else 1.0                         # thick at the root, thin at the rim
        zc = 0.8 * (k / n) * width * 0.25                                       # the blade sweeps a little back
        cube(pl, -th / 2, -(k + 1) * hk, zc - w / 2, th, hk + 0.25, w, "plate")
    cube(pl, -0.5, -height * 0.85, -0.5, 1.0, height * 0.8, 1.0, "plate")      # a midrib (the plate's thick core)
    return pl


# (parent, z on the parent, side, height, width) - the left (+1) and right (-1) rows alternate
# (parent, z on the parent, height, width) - each a PAIR, side by side: narrow upright plates on the neck and shoulders
PLATES = [("neck3", -2.0, 4.0, 3.0), ("neck2", -3.0, 5.0, 3.5), ("neck1", -3.5, 6.0, 4.0), ("body", -31.0, 7.5, 4.75),
          ("body", -25.0, 9.0, 5.5), ("body", -19.0, 10.5, 6.0), ("body", -13.0, 11.5, 6.0)]
PLATES_N = 0
for i, (pa, z, h, w) in enumerate(PLATES):
    for s in (-1, 1):
        plate(pa, f"plate{PLATES_N}", z, s, h, w, tilt=0.16)
        PLATES_N += 1

# ============================================================== the SPIKES: pairs from the hips to the tail tip
# (parent, z on the parent, length, base width, back-sweep, splay out) - the last ones the longest (the "thagomizer"
# run all down the tail)
SPIKES = [("body", -6.0, 10.0, 2.5, -0.30, 0.22), ("hips", -4.0, 11.5, 2.75, -0.40, 0.25), ("hips", 4.0, 12.0, 2.75, -0.45, 0.28),
          ("tail1", 4.5, 12.0, 2.5, -0.55, 0.32), ("tail2", 5.0, 11.5, 2.5, -0.62, 0.36), ("tail3", 5.0, 11.5, 2.25, -0.70, 0.42),
          ("tail4", 5.0, 12.0, 2.25, -0.78, 0.5), ("tail5", 5.0, 12.5, 2.25, -0.85, 0.58), ("tail6", 5.0, 13.5, 2.25, -0.92, 0.68),
          ("tail7", 5.0, 15.0, 2.25, -1.0, 0.8), ("tail8", 4.5, 16.0, 2.25, -1.1, 0.9)]
for j, (pa, z, ln, base, back, out) in enumerate(SPIKES):
    t = BYNAME[pa]
    for sx in (-1, 1):
        LR = "L" if sx > 0 else "R"
        x = sx * 1.25
        yy = Q.surface_top(t, z, x) + 1.0
        sp = part(f"spike{j}{LR}", pa, (x, yy, z), (back, 0, sx * out), region="spike", group="horn")
        n = 5
        widths = [base, base * 0.8, base * 0.6, base * 0.42, base * 0.24]
        taper(sp, [q(w) for w in widths], [q(ln / n + 0.1)] * n, "horn", sign=-1)
        sp["chain"] = (0.0, 1.0)

# ============================================================== the SHOULDER SPIKES: long, jutting back and out
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    bd = BYNAME["body"]
    xs = Q.surface_x(bd, 2.0, -27.0)
    sh = part(f"shoulderSpike{LR}", "body", (sx * (xs - 1.0), 1.0, -27.0), (-1.05, 0, sx * 0.95), region="spike", group="horn")
    widths = [3.25, 2.75, 2.25, 1.75, 1.25, 0.75]
    taper(sh, [q(w) for w in widths], [q(17.0 / 6 + 0.1)] * 6, "horn", sign=-1)
    sh["chain"] = (0.0, 1.0)

# ============================================================== skin: small rounded osteoderms over hips and flanks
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
            scute(parent, f"ossicle{oi}", (sx * (xs - sink), y, z), (rng.uniform(-0.1, 0.1), 0, sx * lean),
                  q(base * sc), q(height * sc))
            oi += 1


flank_row("hips", frange(-7, 9, 4.0), -5.0, 2.25, 1.25)
flank_row("body", frange(-26, -6, 5.0), -1.0, 2.0, 1.0)

EYES = [(sx * EYE_X, -3.5 + 1.0, -9.75 + 1.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info()
print("kentrosaurus: plates", PLATES_N, "spikes", 2 * len(SPIKES) + 2, "ossicles", oi, "rig", RIG)

# ============================================================== paint: the Stegosaurus' recipe (the plates painted and their
# flush overlay, <variant>_flush.png), its own skins. plate = (root, blade, rim, pattern) with plate_style; spike_l / spike_d
# colour the spikes (root -> tip); flush = the plates' alarm flush.
RECIPE = "geometry_stegosaurus"
_P = dict(eye_glow=60, wrinkles=True, wrinkle_amt=0.2)
SKINS = {
    # Evolution (Jurassic World Evolution): sandy orange-brown with dark tiger bands, a cream belly; the plates and
    # spikes pale, the plates rimmed dark
    "evolution": dict(base=(178, 126, 76), stripe=(92, 58, 34), belly=(228, 208, 170), accent=(156, 108, 66),
                      back=(120, 82, 50), back_amt=0.6, spike_l=(232, 220, 192), spike_d=(70, 54, 40),
                      claw0=(40, 34, 30), claw1=(124, 108, 92), ring=(84, 56, 36), iris=((214, 160, 60), (136, 86, 22)),
                      stripe_amt=0.85, blotch_amt=0.4, dorsal_stripes=True, scute=(190, 150, 110),
                      beak=((48, 40, 34), (124, 108, 92)), plate=((150, 108, 70), (214, 180, 130), (80, 50, 32), (120, 80, 50)),
                      plate_style="rim", flush=(210, 50, 40), **_P),
    # ARK (the survival game's Kentrosaurus): dark olive green with a pale belly, the spikes bone-white tipped red
    "ark": dict(base=(80, 96, 62), stripe=(46, 58, 36), belly=(196, 196, 160), accent=(70, 84, 54),
                back=(54, 66, 40), back_amt=0.65, spike_l=(236, 230, 214), spike_d=(150, 40, 34),
                claw0=(34, 34, 28), claw1=(110, 110, 94), ring=(48, 58, 36), iris=((222, 182, 60), (150, 104, 20)),
                stripe_amt=0.45, blotch_amt=0.6, scute=(110, 124, 86),
                beak=((40, 40, 32), (114, 112, 96)), plate=((80, 92, 60), (200, 196, 170), (150, 44, 36), (110, 70, 50)),
                plate_style="bands", flush=(216, 40, 40), **_P),
    # Tendaguru (the Tanzanian site of the Berlin skeletons): red-ochre earth with dark brown bands, a buff belly; the
    # plates veined dark
    "tendaguru": dict(base=(160, 96, 62), stripe=(96, 54, 34), belly=(222, 196, 162), accent=(140, 84, 54),
                      back=(108, 62, 40), back_amt=0.6, spike_l=(228, 210, 178), spike_d=(84, 50, 32),
                      claw0=(42, 34, 30), claw1=(124, 104, 90), ring=(86, 52, 34), iris=((216, 160, 62), (138, 84, 22)),
                      stripe_amt=0.6, blotch_amt=0.55, scute=(180, 120, 86),
                      beak=((44, 36, 32), (122, 104, 90)), plate=((140, 84, 56), (196, 150, 108), (92, 52, 34), (110, 60, 38)),
                      plate_style="veins", flush=(208, 44, 40), **_P),
    # Savanna: dusty grey-tan (the dry plains of the Jurassic East Africa), faint dappling, a pale belly
    "savanna": dict(base=(168, 158, 136), stripe=(118, 106, 86), belly=(226, 220, 204), accent=(146, 136, 116),
                    back=(130, 118, 98), back_amt=0.55, spike_l=(236, 230, 214), spike_d=(96, 86, 70),
                    claw0=(48, 44, 38), claw1=(136, 128, 114), ring=(110, 98, 80), iris=((210, 166, 74), (134, 94, 30)),
                    stripe_amt=0.35, blotch_amt=0.8, scute=(190, 180, 158),
                    beak=((54, 50, 44), (138, 130, 116)), plate=((150, 140, 118), (206, 198, 176), (110, 98, 80), (130, 118, 98)),
                    plate_style="rim", flush=(214, 56, 46), **_P),
    # Ember: charcoal brown, the plates and spike roots fiery orange-red (flushed even at rest)
    "ember": dict(base=(74, 64, 58), stripe=(44, 38, 34), belly=(140, 128, 116), accent=(64, 56, 50),
                  back=(52, 44, 40), back_amt=0.6, spike_l=(220, 120, 70), spike_d=(40, 32, 30),
                  claw0=(28, 26, 24), claw1=(100, 94, 88), ring=(44, 38, 34), iris=((226, 130, 50), (140, 60, 18)),
                  stripe_amt=0.3, blotch_amt=0.5, scute=(106, 94, 86),
                  beak=((30, 28, 26), (98, 92, 86)), plate=((90, 60, 48), (210, 96, 52), (60, 28, 24), (170, 60, 36)),
                  plate_style="fire", flush=(232, 60, 36), **_P),
}
