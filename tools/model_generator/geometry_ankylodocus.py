"""Ankylodocus - the lab hybrid of Ankylosaurus and Diplodocus (Jurassic World: The Game, Jurassic World Evolution's
Secrets of Dr. Wu, JWE2, JWE3): geometry on the shared QUADRUPED rig with the SAUROPOD layer (the Diplodocus' recipe:
quadruped_rig.py, QuadrupedModel.java.tpl + client/model/SauropodAnimator; its tail-club swing is laid on top by
AnkylodocusPoser through AnkylodocusRenderer.Posed). Minecraft model space: y down, front = -z, 1 unit = 1/16 block
(before the renderer's model scale, 1.7).

"The largest bioengineered species" (JWE2): ~28 blocks from the nose to the club at the true scale, ~5.9 to the top of
the hips. The Diplodocus' long horizontal body plan, clad in the Ankylosaurus' armour:
 - the Diplodocus frame: hind legs longer than the fore legs (the back highest over the hips), pillar legs, a long
   neck (9 segments) carried out nearly level, a long, low head - but a heavier, BROADER trunk to carry the plates
 - an armoured, Ankylosaurus-like face (JW: The Game): a pavement of bony plates over the skull roof, heavy brows, and
   short pyramid horns at the back corners of the skull and under the eyes
 - the neck armoured with bony HALF-RINGS of keeled plates (one over every segment: the ankylosaur's cervical
   half-rings, repeated down a sauropod neck)
 - the back a pavement of OSTEODERMS - transverse rows of keeled plates - with a midline row of tall, sharp SPIKES
   along the back and the hips ("sharp spikes on its back", JWE2) and a fringe of flat triangular spikes down each flank
 - the tail: long (15 segments), deep and flexible at the base like a diplodocid's - a whip that carries the club like
   a flail - edged with paired plates and lateral spikes, the end a stiffened HANDLE (ossified tendons) and the TAIL
   CLUB: two great bony knobs side by side and a smaller one at the tip ("about 8 feet long", JW: The Game)
 - three claws on each hind foot, one thumb claw on each fore foot (the sauropod rear-up stomp)
The club, the horns and the spikes are tiny on hatchlings ("horn" group: shrunk by the template)."""
import math

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: the Diplodocus frame, broader under the armour
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -30.0, 14), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (12.0, 10.75, 11.5), n=8, m=3)                  # pelvis & haunches (broad ilia)
ellipsoid(hips, (0, -9.75, 1.0), (8.0, 2.5, 9.0), n=4, m=2, clip=(-99, -8.25))  # the flat armoured top over the hips

body = part("body", "hips", (0, -1.0, -6), (0.11, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.0, -13), (12.5, 11.75, 16.0), n=8, m=3)                   # the barrel: wider than a Diplodocus'
ellipsoid(body, (0, 1.25, -28), (11.0, 10.75, 8.75), n=8, m=3)                  # chest / shoulders
ellipsoid(body, (0, -8.75, -15), (9.0, 2.25, 17.0), n=4, m=2, clip=(-99, -8))   # the flat armoured top of the back
rib = part("ribcage", "body", (0, 9, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (10.5, 5.0, 13.0), n=5, m=3, clip=(-2, 99))         # the bare belly (it breathes)

# ============================================================== the NECK: 9 segments, carried out nearly level
NECK_N = 9
NECK_L = [8.0, 7.75, 7.5, 7.5, 7.25, 7.25, 7.0, 7.0, 6.75]
NECK_W = [14.0, 12.0, 10.75, 9.75, 9.0, 8.25, 7.5, 7.0, 6.5]
NECK_H = [15.5, 13.0, 11.25, 10.0, 9.0, 8.25, 7.5, 7.0, 6.5]
NECK_R = [-0.28, -0.06, -0.02, 0.0, 0.0, 0.02, 0.03, 0.04, 0.05]
prev, pv = "body", (0, -2.5, -34.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.18, h_ * 0.18, -l_ + 0.75, w_ * 0.36, h_ * 0.28, l_ - 1.5)    # the throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: long and low, with an ankylosaur's armoured face
head = part("head", f"neck{NECK_N}", pv, (0.42, 0, 0), field=True, region="head")
bevel(head, -4.25, -4.0, -6.0, 8.5, 7.25, 6.5)                                  # braincase (broad)
bevel(head, -3.75, -2.75, -11.5, 7.5, 5.75, 6.5, faces_full={"bottom": "mouth"})  # the long face
bevel(head, -3.75, -1.75, -16.0, 7.5, 4.75, 5.0, faces_full={"bottom": "mouth"})  # the broad, square muzzle
cube(head, -3.5, -1.0, -16.5, 7.0, 3.75, 0.75)                                  # its blunt front
cube(head, -2.25, -4.5, -11.0, 4.5, 1.5, 7.5)                                   # the bridge of the snout
# the armoured skull roof (the ankylosaur's caputegulae): a pavement of plates from the snout to the back of the skull
cube(head, -4.0, -4.75, -6.25, 8.0, 0.75, 5.75, "scute")
cube(head, -2.75, -5.25, -10.75, 5.5, 0.75, 4.5, "scute")
cube(head, -2.25, -2.75, -15.75, 4.5, 1.0, 4.25, "scute")
EYE_X = 4.25
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.25, 0.75), -2.75, -6.5, 0.75, 2.0, 2.25, "eye")            # the eye, high and back
    cube(head, xo(-4.5, 1.25), -4.25, -7.5, 1.25, 1.25, 4.0, "scute")            # the heavy bony brow over it
    cube(head, xo(-3.75, 0.75), 1.75, -15.5, 0.75, 1.0, 9.0, "lip")             # the lip line
    nn = part(f"nostril{LR}", "head", (sx * 1.25, -4.5, -8.25), field=True, region="head")
    cube(nn, -0.75, -0.5, -1.25, 1.5, 1.0, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -4.75, -5.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 2.0, 2.5, "lid")
    # the squamosal horn: a pyramid at the back corner of the skull, pointing back and out
    h1 = part(f"hornSq{LR}", "head", (sx * 4.0, -3.5, -0.5), (-0.7, 0.0, sx * 0.95), region="spike", group="horn")
    taper(h1, [2.75, 2.0, 1.25, 0.5], [1.25, 1.25, 1.0, 0.75], "horn", sign=-1)
    # the quadratojugal horn: under and behind the eye, pointing down and back
    h2 = part(f"hornQj{LR}", "head", (sx * 4.0, 1.25, -3.75), (0.8, 0, sx * 1.25), region="spike", group="horn")
    taper(h2, [2.25, 1.5, 1.0, 0.5], [1.0, 1.0, 0.75, 0.5], "horn", sign=-1)
    # the peg teeth at the front of the jaw
    for k in range(2):
        cube(head, sx * 2.85 - 0.25, 3.0, -15.75 + k * 1.0, 0.5, 1.25, 0.5, "tooth")
for k in range(5):
    cube(head, -2.0 + k * 0.875, 3.0, -16.25, 0.5, 1.25, 0.5, "tooth")

jaw = part("jaw", "head", (0, 3.0, -3.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.5, 0.25, -12.75, 7.0, 1.75, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 1.25, -12.5, 6.5, 2.75, 11.75)
cube(jaw, -4.0, -0.5, -2.0, 8.0, 3.75, 2.75)                                    # jaw muscles
for k in range(5):
    cube(jaw, -2.0 + k * 0.875, -0.75, -12.5, 0.5, 1.25, 0.5, "tooth")
for sx in (-1, 1):
    cube(jaw, sx * 2.85 - 0.25, -0.75, -11.75, 0.5, 1.25, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.25, -9.0, 3.5, 1.0, 9.0, "tongue")

# ============================================================== legs: long pillars behind, shorter columns in front
Q.hind_legs(hip=(8.75, 1.0, 1.5),
            thigh=dict(len=15.0, rot=-0.05, r=(5.75, 9.0, 7.0)),
            shin=dict(len=11.0, rot=0.10, r=(4.25, 6.5, 4.75)),
            meta=dict(len=3.5, rot=-0.05, r=(3.75, 2.25, 3.75)),
            foot=dict(rot=0.0, w=8.5, h=2.75, d=8.5), toes=3, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(9.25, 6.5, -28.0),
            upper=dict(len=12.5, rot=0.30, r=(4.75, 7.25, 5.5)),
            fore=dict(len=11.0, rot=-0.42, r=(3.75, 6.25, 4.0)),
            hand=dict(rot=0.12, w=6.25, h=2.75, d=5.75), toes=1, toe_len=1.25, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the THUMB CLAW of each fore foot (what it strikes with, reared up)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.25, 0.5, -2.25), (0.35, 0, sx * 0.55), region="foot")
    taper(th, [1.5, 1.0, 0.75, 0.5], [1.25, 1.0, 1.0, 0.75], "claw")

# ============================================================== the tail: a deep, flexible whip that carries the club
TAIL_W = [13.5, 12.0, 10.5, 9.25, 8.0, 7.0, 6.25, 5.5, 5.0, 4.75, 4.5, 4.5, 4.25, 4.25, 4.25]
TAIL_H = [14.5, 12.5, 10.75, 9.25, 8.0, 7.0, 6.25, 5.5, 5.0, 4.75, 4.5, 4.5, 4.25, 4.25, 4.25]
TAIL_L = [8.5, 8.5, 8.0, 8.0, 7.75, 7.5, 7.25, 7.0, 7.0, 6.75, 6.75, 6.5, 6.5, 6.25, 6.25]
TAIL_R = [-0.22, -0.05, -0.03, -0.01, 0.0, 0.01, 0.02, 0.02, 0.02, 0.02, 0.02, 0.01, 0.01, 0.0, 0.0]
TAIL_START = (0, -3.5, 10.0)
prev, tpv = "hips", TAIL_START
for i in range(len(TAIL_W)):
    nm = f"tail{i + 1}"
    t = part(nm, prev, tpv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_, l_ = TAIL_W[i], TAIL_H[i], TAIL_L[i]
    if w_ > 6:
        ellipsoid(t, (0, 0, l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, l_ + 0.75)
    else:                                         # the handle: stiff, the vertebrae interlocked
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, l_ + 1.25)
    prev, tpv = nm, (0, 0, l_ - 0.25)
TAIL_N = len(TAIL_W)

# the CLUB: two great rounded knobs either side of the end of the handle and a smaller one behind
CLUB_PIVOT = (0, 0.25, TAIL_L[-1] - 2.75)
club = part("club", f"tail{TAIL_N}", CLUB_PIVOT, region="spike", group="horn")
for sx in (-1, 1):
    ellipsoid(club, (sx * 5.25, 0.0, 3.0), (5.5, 4.0, 6.5), n=6, m=3, mat="club", axis="z")   # the great side knobs
ellipsoid(club, (0, 0.0, 9.25), (3.5, 3.0, 2.75), n=4, m=2, mat="club", axis="z")          # the small terminal knob
cube(club, -2.5, -3.25, -1.75, 5.0, 6.5, 10.0, "club")                                     # the knobs fused round the tail
CLUB_CENTRE = (0.0, 0.0, 4.0)      # the middle of the knobs, in the club part's frame

# ============================================================== the OSTEODERMS
oi = 0


def keeled_row(parent, z, xs, base, height, lift=0.5, group="back", tilt=0.0):
    """A transverse row of keeled plates across the back, following its curve."""
    global oi
    p = BYNAME[parent]
    for xx, sc in xs:
        x = xx + rng.uniform(-0.15, 0.15)
        zz = z + rng.uniform(-0.25, 0.25)
        y = Q.surface_top(p, zz, x) + lift
        lean = max(-1.2, min(1.2, xx / 10.0))
        scute(parent, f"osteoderm{oi}", (q(x), q(y), q(zz)), (tilt + rng.uniform(-0.06, 0.06), 0, -lean),
              q(base * sc), q(height * sc * rng.uniform(0.9, 1.1)), group)
        oi += 1


def half_ring(parent, z, rx, ry, n, base, height):
    """A band of keeled plates in an arch over the neck: n plates from one side to the other."""
    global oi
    for k in range(n):
        a = math.pi * (0.14 + 0.72 * k / (n - 1))                               # round the top of the neck
        x, y = -math.cos(a) * rx, -math.sin(a) * ry
        tilt = math.cos(a) * 1.1
        scute(parent, f"ring{oi}", (q(x), q(y), z), (0, 0, -tilt), q(base), q(height * (1.0 if 0 < k < n - 1 else 1.4)),
              group="neck")
        oi += 1


def spike(parent, pivot, rot, base, length, group="back"):
    """A tall, sharp keratin-sheathed bony spike (the midline spikes of the back)."""
    global oi
    s = part(f"spike{oi}", parent, pivot, rot, region="spike", group=group)
    taper(s, [q(base), q(base * 0.72), q(base * 0.46), q(max(0.5, base * 0.22))],
          [q(length * 0.28), q(length * 0.28), q(length * 0.26), q(length * 0.22)], "spike", sign=-1, depth_scale=0.6)
    oi += 1


def flank_spikes(parent, zs, y, length, base, sink=1.0, droop=0.25):
    """A fringe of flat triangular spikes along the flank, pointing out sideways."""
    global oi
    p = BYNAME[parent]
    for zz in zs:
        xs = Q.surface_x(p, y, zz)
        if xs <= 0.0:
            continue
        sc = rng.uniform(0.85, 1.1)
        for sx in (-1, 1):
            s = part(f"flankSpike{oi}", parent, (sx * (xs - sink), y, zz), (rng.uniform(-0.1, 0.1), 0, sx * (math.pi / 2 - droop)),
                     region="spike", group="back")
            taper(s, [q(base * sc), q(base * sc * 0.72), q(base * sc * 0.45), q(max(0.5, base * sc * 0.2))],
                  [q(length * sc * 0.3)] * 3 + [q(length * sc * 0.2)], "spike", sign=-1, depth_scale=0.42)
            oi += 1


# the neck: a half-ring of keeled plates over every segment, smaller toward the head
for n in range(1, NECK_N + 1):
    s = max(0.5, 1.0 - (n - 1) * 0.065)
    w_, h_, l_ = NECK_W[n - 1], NECK_H[n - 1], NECK_L[n - 1]
    half_ring(f"neck{n}", -l_ * 0.5, w_ * 0.5 - 0.25, h_ * 0.5 - 0.25, 5, 2.75 * s, 1.5 * s)
# the back and the hips: rows of keeled plates either side of the midline
ROW = [(-10.5, 0.85), (-6.5, 1.0), (-2.75, 1.05), (2.75, 1.05), (6.5, 1.0), (10.5, 0.85)]
for z in frange(-33.5, -3.0, 5.25):
    keeled_row("body", z, ROW, 3.5, 1.75)
for z in frange(-6.0, 10.0, 5.25):
    keeled_row("hips", z, [(-9.5, 0.85), (-5.75, 1.0), (-2.25, 1.05), (2.25, 1.05), (5.75, 1.0), (9.5, 0.85)], 3.25, 1.75)
# the sharp spikes down the middle of the back, tallest over the hips
for z, ln in zip(frange(-33.0, -5.0, 5.75), [5.5, 6.25, 7.0, 7.75, 8.25]):
    y = Q.surface_top(body, z, 0.0) + 0.75
    spike("body", (0.0, q(y), q(z)), (-0.25 + rng.uniform(-0.04, 0.04), 0, 0), 3.5, ln)
for z, ln in zip(frange(-4.0, 9.0, 6.0), [9.0, 8.25, 7.25]):
    y = Q.surface_top(hips, z, 0.0) + 0.75
    spike("hips", (0.0, q(y), q(z)), (-0.3 + rng.uniform(-0.04, 0.04), 0, 0), 3.5, ln)
# the flank spikes
flank_spikes("body", frange(-32.0, -6.0, 5.0), 2.0, 8.0, 4.25)
flank_spikes("hips", frange(-4.0, 8.0, 5.5), 0.0, 7.0, 4.0)
# the tail: paired keeled plates down the top and triangular spikes along the edges, smaller toward the club
for n in range(1, 12):
    l_ = TAIL_L[n - 1]
    s = max(0.45, 1.0 - (n - 1) * 0.06)
    w_ = TAIL_W[n - 1]
    keeled_row(f"tail{n}", l_ * 0.5, [(-w_ * 0.22, 1.0), (w_ * 0.22, 1.0)], 2.75 * s, 1.5 * s, lift=0.5, group="tail")
    if n <= 9:
        flank_spikes(f"tail{n}", [l_ * 0.45], 0.0, 6.0 * s, 3.75 * s, sink=0.75, droop=0.1)

EYES = [(sx * EYE_X, -2.75 + 1.0, -6.5 + 1.25) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)


def tail_rest():
    """The rest geometry AnkylodocusClub needs: the hips' pivot, each tail joint's offset and rest pitch, the club."""
    return dict(hips=hips["pivot"], offsets=[BYNAME[f"tail{i + 1}"]["pivot"] for i in range(TAIL_N)],
                pitch=TAIL_R, club_pivot=CLUB_PIVOT, club_centre=CLUB_CENTRE)


_club = Q.world("club", CLUB_CENTRE)
_head = Q.world("head", (0, 0, -16.5))
print("ankylodocus: osteoderms/spikes", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -5.25, -8))[1], 1), "units",
      "| snout z", round(_head[2], 1), "y", round(24 - _head[1], 1), "| club z", round(_club[2], 1), "y", round(24 - _club[1], 1),
      "| hip y", round(24 - Q.world("hips")[1], 1), "| shoulder y", round(24 - Q.world("leftUpperArm")[1], 1))
