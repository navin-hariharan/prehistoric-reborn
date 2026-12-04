"""Vectipelta barretti - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale).

The spiky armoured dinosaur of the Early Cretaceous Wessex Formation (Isle of Wight; Pond et al. 2023) - a small
ankylosaur (~4 m; the Ankylosaurus is nearly twice as long) with the "polacanthid" build of the Wealden armoured
dinosaurs (Polacanthus, Gastonia), not the Ankylosaurus' broad tank:
 - a small, fairly narrow head (no skull is known: it is drawn on its relatives) with a narrow beak, small cheek teeth,
   little bony knobs at the back corners of the skull instead of big horns, the skull roof armoured
 - a longer, slimmer neck than an ankylosaurid's under two bony half-rings, each ending in a pair of upturned spikes
 - a body narrower than it is long, the long hind legs carrying the hips well above the shoulders - the back slopes
   down to the short fore legs (a Polacanthus' long hind limbs)
 - TALL BLADE-LIKE SPIKES over the shoulders and a row of them down each flank, flattened fore-and-aft with sharp
   edges and RECURVED (swept back toward the tips) - the "blade-like and recurved" spikes that set Vectipelta apart
   from Polacanthus; biggest over the shoulders, shorter toward the hips (the spikes are in the "horn" group: small
   nubs on hatchlings, whose armour has not grown)
 - small keeled osteoderms in rows down the back
 - the SACRAL SHIELD: a single sheet of fused bony armour over the hips, studded with keeled bosses in rosettes (as in
   Polacanthus and in Dongyangopelta - Vectipelta's closest relative in the 2023 analysis - known from its shield)
 - a long tapering tail with NO club, edged on both sides with flat triangular blade spikes swept back - a spiked
   tail to swipe with"""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: the hips high, the back sloping to the shoulders
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -27.0, 14), field=True, region="body")
ellipsoid(hips, (0, -1.0, 1.0), (12.5, 9.5, 11.0), n=8, m=3)                     # the pelvis (ilia flaring out)
ellipsoid(hips, (0, -7.5, 0.5), (10.0, 2.5, 9.5), n=4, m=2, clip=(-99, -6.5))     # the broad top under the shield

body = part("body", "hips", (0, -0.5, -8), (0.08, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.0, -13), (13.5, 10.0, 14.5), n=8, m=3)                      # the barrel
ellipsoid(body, (0, 2.5, -25.5), (11.0, 8.75, 7.5), n=8, m=3)                    # chest / shoulders
ellipsoid(body, (0, -6.25, -14), (10.0, 2.25, 14.0), n=4, m=2, clip=(-99, -6))   # the armoured top
rib = part("ribcage", "body", (0, 8.5, -14), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (11.5, 3.5, 12.5), n=5, m=3, clip=(-1.5, 99))        # the soft belly (it breathes)

# ============================================================== neck: longer and slimmer than an ankylosaurid's
neck1 = part("neck1", "body", (0, 1.0, -32), (-0.12, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0, -3.25), (7.0, 5.75, 5.0), n=5, m=3, axis="z")
neck2 = part("neck2", "neck1", (0, 0.25, -6.0), (-0.04, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0, -3.0), (6.0, 5.0, 4.5), n=5, m=3, axis="z")

# ============================================================== head: small and narrow, knobbed at the back corners
head = part("head", "neck2", (0, 0.5, -5.0), (0.34, 0, 0), field=True, region="head")
bevel(head, -5.5, -4.5, -6.0, 11.0, 8.5, 6.5)                                    # the back of the skull
bevel(head, -4.75, -4.0, -10.5, 9.5, 7.5, 5.0, faces_full={"bottom": "mouth"})   # cheeks
bevel(head, -3.75, -3.25, -14.25, 7.5, 6.0, 4.25, faces_full={"bottom": "mouth"})  # the narrow snout
cube(head, -3.0, -2.25, -16.25, 6.0, 4.5, 2.25, "beak")                          # the narrow keratin beak
cube(head, -2.5, 1.5, -16.5, 5.0, 1.25, 1.0, "beak")                             # its cutting edge
cube(head, -5.0, -5.0, -10.5, 10.0, 0.75, 8.5, "scute")                          # the armoured skull roof
cube(head, -3.0, -4.25, -14.0, 6.0, 0.75, 3.5, "scute")                          # over the nose
EYE_X = 5.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-5.75, 1.0), -4.0, -9.75, 1.0, 1.25, 3.5, "scute")            # the bony brow over the eye
    cube(head, xo(-EYE_X, 0.5), -2.5, -9.0, 0.5, 1.75, 2.25, "eye")             # the eye
    cube(head, xo(-4.5, 0.75), 1.25, -14.0, 0.75, 1.0, 8.0)                    # the cheek fold over the teeth
    n = part(f"nostril{LR}", "head", (sx * 2.0, -1.5, -16.0), field=True, region="head")
    cube(n, -0.375, -0.625, -0.75, 0.75, 1.25, 1.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.25), -4.5, -7.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")
    # little bony knobs at the back corners of the skull (no big ankylosaurid horns)
    h1 = part(f"knobSq{LR}", "head", (sx * 5.0, -3.5, -1.0), (-0.7, 0.0, sx * 1.0), region="spike", group="horn")
    taper(h1, [2.25, 1.5, 0.75], [1.0, 0.75, 0.75], "horn", sign=-1)
    h2 = part(f"knobQj{LR}", "head", (sx * 5.25, 1.25, -4.0), (0.8, 0, sx * 1.3), region="spike", group="horn")
    taper(h2, [1.75, 1.0], [1.0, 0.75], "horn", sign=-1)

jaw = part("jaw", "head", (0, 2.5, -4.0), (0.04, 0, 0), field=True, region="head")
cube(jaw, -3.75, 0.0, -10.5, 7.5, 1.5, 10.5, "skin", {"top": "mouth"})
bevel(jaw, -3.5, 0.75, -10.0, 7.0, 2.5, 9.5)                                     # the lower jaw
cube(jaw, -2.5, 0.0, -12.25, 5.0, 2.0, 2.25, "beak", {"top": "mouth"})          # the predentary beak
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.5, -8.0, 3.5, 1.0, 8.0, "tongue")
for sx in (-1, 1):                                                              # small leaf-shaped cheek teeth
    for k in range(2):                                                          # (the rest are hidden by the cheek folds)
        t = part(f"tooth{'L' if sx > 0 else 'R'}{k}", "head", (sx * 2.75, 2.0, -13.0 + k * 2.0), region="tooth")
        cube(t, -0.25, -0.25, -0.5, 0.5, 1.0, 1.0, "tooth")

# ============================================================== the blade spikes

oi = 0


def blade(parent, pivot, side, theta, length, base, lean=-0.15, curve=0.45, flat=2.4, group="horn"):
    """A blade-like RECURVED spike: flattened fore-and-aft (broad along the body, thin across - its edges front and
    back), growing out at `theta` from straight up toward the side (`side` +1 left / -1 right; pi/2 = straight out),
    leaning back by `lean`, and swept back toward the tip by `curve` (a second, bent segment)."""
    global oi
    nm = f"blade{oi}"
    oi += 1
    l1, l2 = length * 0.55, length * 0.45
    s = part(nm, parent, pivot, (lean + rng.uniform(-0.05, 0.05), 0, side * theta), region="spike", group=group)
    taper(s, [q(base), q(base * 0.78), q(max(0.5, base * 0.6))], [q(l1 * 0.36), q(l1 * 0.34), q(l1 * 0.3) + 0.25],
          "spike", sign=-1, depth_scale=flat)
    s["chain"] = (0.0, 0.55)
    tip = part(nm + "t", nm, (0, -l1 + 0.5, 0), (-curve, 0, 0), region="spike")
    taper(tip, [q(max(0.5, base * 0.5)), q(max(0.5, base * 0.36)), q(max(0.25, base * 0.22))],
          [q(l2 * 0.42), q(l2 * 0.33), q(l2 * 0.25) + 0.25], "spike", sign=-1, depth_scale=flat * 0.95)
    tip["chain"] = (0.55, 1.0)
    return s


def half_ring(parent, z, rx, ry, n, base, height, spike_len, spike_base):
    """A band of keeled plates in an arch over the neck, ending each side in an upturned blade spike."""
    global oi
    for k in range(n):
        a = math.pi * (0.2 + 0.6 * k / (n - 1))                                 # round the top of the neck
        x, y = -math.cos(a) * rx, -math.sin(a) * ry
        scute(parent, f"ring{oi}", (q(x), q(y), z), (0, 0, -math.cos(a) * 1.1), q(base), q(height), group="neck")
        oi += 1
    a = math.pi * 0.12
    for sx in (-1, 1):
        blade(parent, (q(sx * math.cos(a) * rx * 0.95), q(-math.sin(a) * ry), z), sx, 0.75, spike_len, spike_base,
              lean=-0.25, curve=0.35, flat=1.9)


half_ring("neck1", -3.25, 6.75, 5.5, 5, 2.5, 1.5, 7.0, 1.75)
half_ring("neck2", -3.0, 5.75, 4.75, 5, 2.25, 1.25, 5.75, 1.5)

# ============================================================== legs: long hind legs, short stout fore legs
Q.hind_legs(hip=(10.0, 1.0, 0.5),
            thigh=dict(len=12.5, rot=-0.12, r=(6.25, 7.75, 6.75)),
            shin=dict(len=8.5, rot=0.26, r=(4.5, 5.5, 5.0)),
            meta=dict(len=3.0, rot=-0.28, r=(3.5, 2.25, 3.75)),
            foot=dict(rot=0.14, w=8.0, h=2.25, d=7.5), toes=3, toe_len=2.25)
Q.fore_legs(shoulder=(10.5, 5.9, -27.0),
            upper=dict(len=9.75, rot=0.20, r=(5.0, 6.0, 5.25)),
            fore=dict(len=8.0, rot=-0.34, r=(3.75, 4.75, 4.0)),
            hand=dict(rot=-0.03, w=7.0, h=2.25, d=6.25), toes=5, toe_len=1.75, splay=0.14)

# ============================================================== tail: long, tapering, NO club
TAIL_W = [15, 12.0, 9.5, 7.5, 6.0, 4.75, 3.75, 2.75]
TAIL_H = [10.5, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.25]
TAIL_L = [8, 7.5, 7.5, 7.0, 7.0, 6.75, 6.5, 6.5]
TAIL_R = [-0.08, -0.02, 0.0, 0.02, 0.02, 0.02, 0.01, 0.0]
Q.tail_chain((0, -3.0, 11.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the sacral shield: one sheet of fused armour over the hips
shield = part("sacralShield", "hips", (0, 0, 0), region="spike")
ellipsoid(shield, (0, -1.0, 1.0), (13.25, 10.25, 11.75), n=6, m=3, mat="scute", clip=(-99, -5.0))


def keeled(parent, x, z, base, height, lift=0.25, group=None, tilt=0.0):
    """A keeled osteoderm / boss on top of a part, following its curve."""
    global oi
    p = BYNAME[parent]
    y = Q.surface_top(p, z, x) + lift
    lean = max(-1.2, min(1.2, x / 11.0))
    scute(parent, f"osteoderm{oi}", (q(x), q(y), q(z)), (tilt + rng.uniform(-0.05, 0.05), 0, -lean), q(base), q(height), group)
    oi += 1


# the shield's rosettes: a big keeled boss ringed by small ossicles, in rows across the hips
for z in frange(-7.5, 9.0, 5.5):
    for x in (-8.5, -3.0, 3.0, 8.5):
        keeled("sacralShield", x + rng.uniform(-0.2, 0.2), z, 3.0, 1.75)
for z in frange(-4.75, 6.5, 5.5):
    for x in (-11.0, -5.75, 0.0, 5.75, 11.0):
        keeled("sacralShield", x, z, 1.5, 0.75, lift=0.0)
# small keeled osteoderms in rows down the back
for z in frange(-27.0, -3.0, 5.0):
    for x, sc in ((-7.0, 0.9), (-2.75, 1.0), (2.75, 1.0), (7.0, 0.9)):
        keeled("body", x + rng.uniform(-0.15, 0.15), z + rng.uniform(-0.2, 0.2), 2.75 * sc, 1.5 * sc, lift=0.5, group="back")


def flank_blades(parent, zs, y, lengths, bases, theta, sink=1.0, lean=-0.2, curve=0.5, flat=2.4):
    """A row of blade spikes down the flank, pointing out and up, swept back."""
    p = BYNAME[parent]
    for zz, ln, b in zip(zs, lengths, bases):
        xs = Q.surface_x(p, y, zz)
        if xs <= 0.0:
            continue
        sc = rng.uniform(0.92, 1.06)
        for sx in (-1, 1):
            blade(parent, (q(sx * (xs - sink)), y, zz), sx, theta, ln * sc, b, lean=lean, curve=curve, flat=flat)


# the tall shoulder spikes: up and out over the shoulders, the biggest of all
flank_blades("body", [-27.0, -22.0], -4.5, [15.0, 13.0], [2.5, 2.25], 0.55, sink=1.75, lean=-0.3, curve=0.5)
# the flank row: out to the side and a little up, smaller toward the hips
flank_blades("body", frange(-17.5, -1.5, 4.0), -0.5, [12.0, 11.0, 10.0, 9.0, 8.0], [2.75, 2.5, 2.4, 2.25, 2.0], 0.95, sink=1.25, flat=1.25)
# short spikes along the edge of the hips, below the shield
flank_blades("hips", [-3.5, 1.5, 6.5], 0.0, [7.0, 6.25, 5.5], [2.0, 1.85, 1.75], 1.1, sink=1.0, curve=0.35, flat=1.3)
# the tail: flat triangular blades along both edges, swept back; smaller toward the tip; none on the last segment
for n in range(1, 8):
    l = TAIL_L[n - 1]
    s = max(0.35, 1.0 - (n - 1) * 0.11)
    tp = BYNAME[f"tail{n}"]
    xs = Q.surface_x(tp, 0.0, l * 0.5)
    for sx in (-1, 1):
        blade(f"tail{n}", (q(sx * (xs - 0.75)), 0.0, q(l * 0.5)), sx, 1.45, 8.5 * s, 1.75 * s + 0.5, lean=-0.55, curve=0.35,
              flat=1.7)
    keeled(f"tail{n}", -TAIL_W[n - 1] * 0.2, l * 0.45, 2.25 * s, 1.25 * s, group="tail")
    keeled(f"tail{n}", TAIL_W[n - 1] * 0.2, l * 0.45, 2.25 * s, 1.25 * s, group="tail")

EYES = [(sx * EYE_X, -2.5 + 0.875, -9.0 + 1.125) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.4)      # short-ish legs: quicker steps than a big animal's
print("vectipelta: armour parts", oi, "rig", RIG)
