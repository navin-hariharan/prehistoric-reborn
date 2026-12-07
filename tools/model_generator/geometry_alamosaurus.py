"""Alamosaurus sanjuanensis - the last North American titanosaur - geometry on the shared QUADRUPED rig with the SAUROPOD
layer, built from the Patagotitan's (geometry_patagotitan.py; animated by QuadrupedModel.java.tpl + SauropodAnimator, the
infrasound rumble and the armour hunch laid on top by AlamosaurusRenderer.Posed / AlamosaurusPoser).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.8).

A saltasaurid TITANOSAUR of the latest Cretaceous (Maastrichtian, ~70-66 Ma) of New Mexico, Utah and Texas (the Ojo
Alamo / North Horn / Javelina formations) - it shared Texas and Utah with Tyrannosaurus rex. ~26-30 m, perhaps 30-70 t.
What sets it apart from its cousin the Patagotitan:
 - a shorter, deeper-bodied, stockier build (saltasaurids were the bulldogs of the titanosaurs): a shorter trunk, a
   deep chest, the shoulders standing a little higher than the hips
 - a shorter neck (10 segments), carried higher - rising more steeply from the shoulders
 - a shorter tail
 - OSTEODERMS (a titanosaur scute was found with its bones): a double row of big rounded bony knobs down the back and
   the hips, smaller ones up the neck and down the tail, and big oval plates scattered over the flanks and haunches -
   the armoured back of the park games"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: long, deep at the chest, a shallow hump at the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -46.0, 26), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (16.0, 14.0, 13.5), n=8, m=3)                  # pelvis & the broad haunches
ellipsoid(hips, (0, -13.0, 0.5), (8.0, 3.0, 11.0), n=4, m=2, clip=(-99, -11.5))  # the sacral hump
ellipsoid(hips, (0, -8.0, -10.0), (12.5, 6.0, 9.0), n=4, m=2)                  # bridging the back to the trunk

# the trunk: dips a little forward of the hump, then deepens into the chest
body = part("body", "hips", (0, -1.0, -7), (-0.05, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.5, -19), (19.0, 18.5, 22.0), n=8, m=3)                  # the short, deep, broad trunk
ellipsoid(body, (0, 1.0, -38), (17.0, 19.0, 11.0), n=8, m=3)                  # chest / shoulders: very deep
ellipsoid(body, (0, -14.5, -20), (7.5, 4.0, 21.0), n=4, m=2, clip=(-99, -13.5))  # the line of the back
ellipsoid(body, (0, -13.0, -39), (9.5, 4.5, 8.0), n=4, m=2, clip=(-99, -11.5))  # the withers: a little higher
rib = part("ribcage", "body", (0, 15.0, -21), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (16.5, 6.0, 18.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: 11 long segments, rising gently, slim for its length
NECK_N = 10
NECK_L = [9.5, 9.5, 9.25, 9.25, 9.0, 9.0, 8.75, 8.5, 8.25, 8.0]
NECK_W = [23.0, 19.5, 17.0, 15.25, 14.0, 13.0, 12.0, 11.0, 10.25, 9.5]
NECK_H = [25.0, 20.5, 18.0, 16.0, 14.5, 13.25, 12.25, 11.25, 10.5, 9.75]
# raised more steeply than the Patagotitan's from the shoulders, then curving forward to the head
NECK_R = [-0.48, -0.06, -0.04, -0.02, 0.0, 0.02, 0.03, 0.04, 0.05, 0.06]
prev, pv = "body", (0, -5.0, -46.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    # the long cervical ribs: a low ridge down each side of the underside
    cube(n, -w_ * 0.36, h_ * 0.12, -l_ + 0.5, w_ * 0.72, h_ * 0.26, l_ - 1.0)
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: long and low, a rounded muzzle, the nasal bulge
head = part("head", f"neck{NECK_N}", pv, (0.5, 0, 0), field=True, region="head")
bevel(head, -4.5, -5.0, -7.0, 9.0, 9.0, 7.5)                                  # braincase
bevel(head, -4.0, -4.0, -13.5, 8.0, 7.5, 7.0, faces_full={"bottom": "mouth"})  # the long face
bevel(head, -4.25, -3.0, -19.0, 8.5, 6.25, 6.0, faces_full={"bottom": "mouth"})  # the muzzle, a little broadened
cube(head, -3.5, -2.25, -19.75, 7.0, 5.0, 1.0)                                # its rounded front
cube(head, -2.75, -1.5, -20.25, 5.5, 3.75, 0.75)
# the nostrils drawn back high on the face: a low bony bulge just in front of the eyes
bevel(head, -3.25, -6.75, -12.5, 6.5, 2.75, 6.5)
cube(head, -2.5, -7.25, -11.5, 5.0, 0.75, 4.0)
cube(head, -2.25, -5.25, -16.5, 4.5, 1.5, 4.25)                                 # the nasal line sloping to the muzzle
EYE_X = 4.75
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.75, 0.75), -3.5, -8.0, 0.75, 2.0, 2.5, "eye")              # the eye, high and back
    cube(head, xo(-4.75, 1.0), -4.75, -8.75, 1.0, 1.0, 4.0)                      # brow over it
    cube(head, xo(-4.5, 0.75), 1.75, -18.75, 0.75, 1.25, 12.0, "lip")          # the long lip line
    nn = part(f"nostril{LR}", "head", (sx * 2.0, -7.0, -11.0), field=True, region="head")
    cube(nn, -0.75, -0.25, -1.75, 1.5, 0.75, 3.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -5.5, -6.75), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")
# pencil teeth, only at the front of the jaws
for k in range(6):
    cube(head, -3.0 + k * 1.1, 3.25, -19.25, 0.75, 1.25, 0.75, "tooth")
for sx in (-1, 1):
    cube(head, sx * 3.4 - 0.375, 3.25, -18.0, 0.75, 1.25, 0.75, "tooth")

jaw = part("jaw", "head", (0, 3.25, -4.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.75, 0.25, -14.75, 7.5, 2.0, 14.0, "skin", {"top": "mouth"})
bevel(jaw, -3.5, 1.25, -14.5, 7.0, 2.75, 14.0)
cube(jaw, -4.25, -0.5, -2.0, 8.5, 4.0, 3.0)                                   # jaw muscles
for k in range(5):
    cube(jaw, -2.5 + k * 1.1, -0.75, -14.5, 0.75, 1.25, 0.75, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -2.25, -0.25, -11.5, 4.5, 1.0, 11.5, "tongue")

# ============================================================== legs: massive columns, set WIDE apart (wide-gauge)
Q.hind_legs(hip=(14.0, 1.0, 1.0),
            thigh=dict(len=22.0, rot=-0.03, r=(8.0, 11.5, 9.0)),
            shin=dict(len=14.5, rot=0.07, r=(6.0, 8.0, 6.25)),
            meta=dict(len=4.5, rot=-0.04, r=(6.0, 3.5, 6.0)),
            foot=dict(rot=0.0, w=12.0, h=3.5, d=10.5), toes=3, toe_len=2.75, hoof=False, splay=0.05)
Q.fore_legs(shoulder=(15.5, 7.5, -38.0),
            upper=dict(len=21.0, rot=0.22, r=(6.5, 10.0, 7.25)),
            fore=dict(len=20.5, rot=-0.30, r=(5.5, 9.25, 5.75)),
            hand=dict(rot=0.08, w=9.0, h=3.5, d=8.0), toes=0, toe_len=1.0, splay=0.08)

# the pillars: an elephantine wrist and ankle, as thick as the foot they stand on (no narrow joint above the pad)
for nm in ("left", "right"):
    bevel(BYNAME[f"{nm}Forearm"], -4.25, 20.5 - 5.5, -4.0, 8.5, 6.5, 8.0)
    bevel(BYNAME[f"{nm}Meta"], -5.25, -1.5, -4.75, 10.5, 6.0, 9.5)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# ============================================================== tail: long and muscular, wide at the base, held clear
TAIL_W = [25.0, 21.0, 17.75, 15.0, 12.75, 10.75, 9.0, 7.5, 6.25, 5.0, 4.0, 3.0, 2.25]
TAIL_H = [23.5, 19.75, 16.75, 14.0, 12.0, 10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.25]
TAIL_L = [7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5, 5.25, 5.0, 4.75]
TAIL_R = [-0.22, -0.06, -0.04, -0.03, -0.02, -0.01, 0.0, 0.01, 0.01, 0.02, 0.02, 0.02, 0.02]
Q.tail_chain((0, -5.5, 12.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the OSTEODERMS: a double row of knobs, plates on the flanks
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None, x=0.0, mat="scute"):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.3, 0.3)
        y = Q.surface_top(p, z, x) + lift
        scute(parent, f"knob{oi}", (x, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, -x * 0.04), q(base), q(height * rng.uniform(0.85, 1.15)), group, mat=mat)
        oi += 1


def flank_plates(parent, ys, zs, base, height, group=None, jitter=1.5):
    """Big low oval plates set into the hide of the flanks, tilted out to lie along the side (both sides)."""
    global oi
    p = BYNAME[parent]
    for y0 in ys:
        for zz in zs:
            z = zz + rng.uniform(-jitter, jitter)
            y = y0 + rng.uniform(-0.75, 0.75)
            for sx in (-1, 1):
                x = Q.surface_x(p, y, z) - 0.75
                if x <= 1.0:
                    continue
                b = q(base * rng.uniform(0.8, 1.2))
                scute(parent, f"plate{oi}", (sx * x, y, z), (rng.uniform(-0.1, 0.1), 0, -sx * (1.35 + rng.uniform(-0.15, 0.15))),
                      b, q(height * rng.uniform(0.8, 1.2)), group, mat="claw")
                oi += 1


# the double row of big rounded knobs down the back and over the hips (the armoured back)
for sx in (-1, 1):
    dorsal_row("body", frange(-42, -4, 5.0), 4.5, 3.0, group="back", x=sx * 3.5, lift=1.0, mat="claw")
    dorsal_row("hips", frange(-6, 9, 4.5), 4.5, 3.0, group="back", x=sx * 3.5, lift=1.0, mat="claw")
dorsal_row("body", frange(-40, -6, 9.0), 2.5, 1.25, group="back")                 # (low ones between the rows)
for n in range(1, NECK_N + 1, 2):
    s = max(0.5, 1.0 - (n - 1) * 0.06)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.5, -2.0, 4.5), 2.25 * s, 1.0 * s, 0.15, group="neck")
for n in range(1, 8):
    s = max(0.45, 1.0 - (n - 1) * 0.09)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.5), 2.75 * s, 1.5 * s, -0.15, group="tail")
# the flank plates: two loose rows down the body, one over the haunches
flank_plates("body", (-8.0, 1.0), frange(-34, -6, 6.0), 5.5, 2.5, group="flank")
flank_plates("hips", (-5.0,), frange(-4, 8, 5.5), 4.5, 1.75, group="flank")

EYES = [(sx * EYE_X, -2.5, -6.75) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.5)
_B = 16.0 / 1.8          # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
_TN = f"tail{len(TAIL_W)}"
if __name__ == "__main__" or True:
    _sn = _pt("head", (0, 0, -20.25))
    _hc = _pt("head", (0, -1, -10))
    _nb = _pt("neck1", (0, -6, 0))
    _hp = _pt("hips")
    _tb = _pt("tail1")
    _tt = _pt(_TN, (0, 0, TAIL_L[-1]))
    print("alamosaurus: osteoderms", oi, "rig", RIG,
          "| head top", round(24 - _pt("head", (0, -7.5, -11))[1], 1), "units | back top", round(24 - _pt("body", (0, -18, -24))[1], 1))
    print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | "
          "tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f | back top %.2f | shoulder %.2f" % (
              -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B,
              -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
              (_tt[2] - _sn[2]) / _B, (24 - _pt("body", (0, -18, -24))[1]) / _B, (24 - _pt("leftUpperArm")[1]) / _B))


# ============================================================== paint: the Patagotitan's recipe, its own skins
RECIPE = "geometry_patagotitan"
# The big osteoderms (the double row down the back, the flank plates) are cut from the "claw" material, so they are
# painted as bone, not hide: claw1 = the root (sunk in the hide), claw0 = the worn, pale crown. (The hind claws share it.)
_P = dict(stripe_amt=0.3, blotch_amt=0.5, eye_glow=50, wrinkles=True)
SKINS = {
    # Evolution (Jurassic World Evolution 2: "armoured spikes on its back"): stony blue-grey, a dark slate back with the
    # osteoderm knobs picked out pale, rust-brown bands across the neck
    "evolution": dict(base=(120, 124, 128), stripe=(78, 82, 88), belly=(196, 194, 186), accent=(104, 108, 114),
                      back=(70, 74, 82), back_amt=0.7, spike_l=(206, 200, 186), spike_d=(86, 82, 76),
                      claw0=(206, 198, 180), claw1=(104, 104, 104), ring=(70, 72, 78), iris=((204, 150, 64), (128, 80, 22)),
                      scute=(196, 188, 170), wrinkle_amt=0.34, neck_bands=0.35, saddles=((124, 84, 60), 0.4), mud=0.3,
                      folds=0.5, **_P),
    # Ojo Alamo (the San Juan Basin, New Mexico - the type locality): dusty red-brown of the badlands, a sandy belly,
    # ochre knobs
    "ojo_alamo": dict(base=(156, 104, 78), stripe=(106, 66, 46), belly=(222, 196, 162), accent=(138, 90, 66),
                      back=(110, 70, 50), back_amt=0.6, spike_l=(214, 180, 128), spike_d=(104, 70, 46),
                      claw0=(222, 190, 140), claw1=(120, 84, 60), ring=(104, 66, 46), iris=((214, 156, 64), (138, 84, 22)),
                      scute=(210, 172, 118), wrinkle_amt=0.3, brindle=((104, 60, 40), 0.55), mud=0.45, folds=0.45, **_P),
    # Javelina (Big Bend, Texas: dry scrub country): pale sage-khaki, darker olive saddles, a cream belly
    "javelina": dict(base=(150, 148, 116), stripe=(100, 98, 74), belly=(220, 214, 186), accent=(134, 132, 102),
                     back=(102, 104, 78), back_amt=0.55, spike_l=(196, 192, 160), spike_d=(90, 88, 66),
                     claw0=(214, 206, 170), claw1=(110, 106, 82), ring=(94, 94, 70), iris=((196, 168, 72), (120, 96, 28)),
                     scute=(186, 182, 146), wrinkle_amt=0.28, saddles=((96, 98, 70), 0.5), dapple=((196, 194, 160), 0.3),
                     mud=0.35, folds=0.4, **_P),
    # North Horn (Utah's highlands): deep umber with a near-black back, the knobs dark horn
    "north_horn": dict(base=(104, 84, 68), stripe=(68, 54, 44), belly=(186, 170, 148), accent=(92, 74, 60),
                       back=(58, 46, 38), back_amt=0.75, spike_l=(150, 132, 112), spike_d=(52, 42, 34),
                       claw0=(170, 150, 120), claw1=(70, 56, 46), ring=(62, 50, 40), iris=((214, 128, 52), (140, 62, 18)),
                       scute=(122, 104, 86), wrinkle_amt=0.36, neck_bands=0.25, saddles=((66, 52, 42), 0.4), mud=0.3,
                       folds=0.6, **_P),
    # Badlands (Prehistoric Planet's "North America": the last giants of Laramidia): warm grey-ochre, a rust-red back
    # and rust streaks down the neck, pale ochre knobs
    "badlands": dict(base=(150, 132, 108), stripe=(102, 86, 68), belly=(214, 202, 178), accent=(136, 118, 96),
                     back=(140, 82, 54), back_amt=0.55, spike_l=(220, 196, 150), spike_d=(110, 86, 60),
                     claw0=(226, 204, 158), claw1=(124, 92, 64), ring=(110, 80, 58), iris=((220, 164, 70), (144, 90, 26)),
                     scute=(214, 188, 140), wrinkle_amt=0.32, brindle=((132, 70, 44), 0.5), neck_bands=0.2, mud=0.4,
                     folds=0.5, **_P),
}
