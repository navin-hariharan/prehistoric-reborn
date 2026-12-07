"""Amargasaurus cazaui - the spiny-necked dicraeosaurid of the Early Cretaceous La Amarga Formation (Neuquen, Argentina,
~129-122 Ma) - geometry on the shared QUADRUPED rig with the SAUROPOD layer, built from the Diplodocus' (its diplodocoid
cousin: geometry_diplodocus.py; animated by QuadrupedModel.java.tpl + SauropodAnimator, the whip, the neck sweep and the
SPINE RATTLE laid on top by AmargasaurusRenderer.Posed / AmargasaurusPoser).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 0.9).

A small sauropod (~10 m, ~2.6 t) built nothing like the long-necked diplodocids:
 - a SHORT neck (6 segments; dicraeosaurids had the shortest necks of the group), carried low - a low browser
 - a DOUBLE ROW of tall spines on the neck (the forked neural spines of its neck vertebrae: up to ~65 cm, the tallest
   over the middle of the neck), swept back in a V, each sheathed in keratin (no skin sail between them: the sheath
   is the current reading; the sail is the older one) - a smaller double row over the back and hips
 - a deep, compact trunk, the hind legs longer than the fore legs (the back highest over the hips)
 - the diplodocoid head: long and low, peg teeth at the front only
 - a long tail ending in a whip (shorter than the Diplodocus' lash)"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short and slender, highest over the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -30.0, 14), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (10.0, 10.5, 11.0), n=8, m=3)                   # pelvis & haunches
ellipsoid(hips, (0, -10.0, 1.0), (4.0, 2.5, 8.5), n=4, m=2, clip=(-99, -8.5))   # the high sacral ridge

# the trunk slopes DOWN toward the lower shoulders (the hind legs are longer)
body = part("body", "hips", (0, -1.0, -6), (0.10, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -13), (11.0, 12.5, 15.0), n=8, m=3)                    # the barrel (compact, deep)
ellipsoid(body, (0, 1.0, -28), (9.0, 10.5, 8.5), n=8, m=3)                      # chest / shoulders
rib = part("ribcage", "body", (0, 9, -16), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (8.5, 5.0, 12.5), n=5, m=3, clip=(-2, 99))          # belly (it breathes)

# ============================================================== the NECK: 9 segments, carried out nearly level
NECK_N = 6
NECK_L = [6.5, 6.25, 6.25, 6.0, 6.0, 5.75]
NECK_W = [13.5, 11.5, 10.0, 9.0, 8.0, 7.25]
NECK_H = [15.0, 12.75, 11.0, 9.75, 8.75, 8.0]
NECK_R = [-0.34, -0.06, -0.02, 0.02, 0.05, 0.08]       # carried a little above the back, forward: a low browser
prev, pv = "body", (0, -2.5, -34.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.3, -h_ * 0.42, -l_ - 0.5, w_ * 0.6, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.18, h_ * 0.18, -l_ + 0.75, w_ * 0.36, h_ * 0.28, l_ - 1.5)    # the throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: long, low and horse-like
head = part("head", f"neck{NECK_N}", pv, (0.42, 0, 0), field=True, region="head")
bevel(head, -3.75, -3.75, -6.0, 7.5, 7.0, 6.5)                                  # braincase
bevel(head, -3.25, -2.75, -11.5, 6.5, 5.75, 6.5, faces_full={"bottom": "mouth"})  # the long face
bevel(head, -3.5, -1.75, -16.0, 7.0, 4.75, 5.0, faces_full={"bottom": "mouth"})   # the broad, square muzzle
cube(head, -3.25, -1.0, -16.5, 6.5, 3.75, 0.75)                                 # its blunt front
cube(head, -2.0, -4.5, -11.0, 4.0, 1.5, 7.5)                                    # the bridge of the snout
EYE_X = 4.0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.0, 0.75), -2.75, -6.5, 0.75, 2.0, 2.25, "eye")             # the eye, high and back
    cube(head, xo(-4.0, 1.0), -4.0, -7.25, 1.0, 1.0, 3.75)                       # brow over it
    cube(head, xo(-3.75, 0.75), 1.75, -15.5, 0.75, 1.0, 9.0, "lip")             # the lip line
    # the nostrils: set far BACK on top of the skull, between and in front of the eyes
    nn = part(f"nostril{LR}", "head", (sx * 1.25, -4.5, -7.75), field=True, region="head")
    cube(nn, -0.75, -0.5, -1.25, 1.5, 1.0, 2.5, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * (EYE_X + 0.5), -4.75, -5.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 2.0, 2.5, "lid")
    # the PEG TEETH: slender pencils, only at the very front of the jaw, round the corners of the muzzle
    for k in range(2):
        cube(head, sx * 2.6 - 0.25, 3.0, -15.75 + k * 1.0, 0.5, 1.25, 0.5, "tooth")
for k in range(5):
    cube(head, -2.0 + k * 0.875, 3.0, -16.25, 0.5, 1.25, 0.5, "tooth")

jaw = part("jaw", "head", (0, 3.0, -3.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.25, -12.75, 6.5, 1.75, 12.0, "skin", {"top": "mouth"})
bevel(jaw, -3.0, 1.25, -12.5, 6.0, 2.75, 11.75)
cube(jaw, -3.5, -0.5, -2.0, 7.0, 3.75, 2.75)                                    # jaw muscles
for k in range(5):
    cube(jaw, -2.0 + k * 0.875, -0.75, -12.5, 0.5, 1.25, 0.5, "tooth")
for sx in (-1, 1):
    cube(jaw, sx * 2.6 - 0.25, -0.75, -11.75, 0.5, 1.25, 0.5, "tooth")
tongue = part("tongue", "jaw", (0, 0, -2), field=True, region="head")
cube(tongue, -1.75, -0.25, -9.0, 3.5, 1.0, 9.0, "tongue")

# the head is smaller for the body than the Diplodocus' (scaled about the head's joint with the neck)
HEAD_S = 0.8
for _nm in ("head", "jaw", "tongue", "eyelidL", "eyelidR", "nostrilL", "nostrilR"):
    _p = BYNAME[_nm]
    for c in _p["cubes"]:
        for k in ("x", "y", "z", "w", "h", "d"):
            c[k] = q(c[k] * HEAD_S) if k in "xyz" else max(0.25, q(c[k] * HEAD_S))
    if _nm != "head":
        _p["pivot"] = tuple(q(v * HEAD_S) for v in _p["pivot"])
EYE_X = EYE_X * HEAD_S

# ============================================================== legs: long pillars behind, shorter columns in front
Q.hind_legs(hip=(7.5, 1.0, 1.5),
            thigh=dict(len=15.0, rot=-0.05, r=(5.25, 8.75, 6.5)),
            shin=dict(len=11.0, rot=0.10, r=(3.75, 6.25, 4.25)),
            meta=dict(len=3.5, rot=-0.05, r=(3.5, 2.25, 3.5)),
            foot=dict(rot=0.0, w=8.0, h=2.75, d=8.0), toes=3, toe_len=2.25, hoof=False)
Q.fore_legs(shoulder=(8.0, 6.5, -28.0),
            upper=dict(len=12.5, rot=0.30, r=(4.25, 7.0, 5.0)),
            fore=dict(len=11.0, rot=-0.42, r=(3.25, 6.0, 3.5)),
            hand=dict(rot=0.12, w=5.75, h=2.75, d=5.25), toes=1, toe_len=1.25, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the THUMB CLAW of each fore foot: big, curved, pointing in and back (what it strikes with, reared up)
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.0, 0.5, -2.0), (0.35, 0, sx * 0.55), region="foot")
    taper(th, [1.5, 1.0, 0.75, 0.5], [1.25, 1.0, 1.0, 0.75], "claw")

# ============================================================== the tail: deep at the base, then a long WHIPLASH
TAIL_W = [13.5, 11.75, 10.25, 8.75, 7.5, 6.25, 5.25, 4.25, 3.5, 2.75, 2.25, 1.75, 1.25, 1.0]
TAIL_H = [14.5, 12.25, 10.5, 9.0, 7.5, 6.25, 5.0, 4.0, 3.25, 2.5, 2.0, 1.5, 1.25, 1.0]
TAIL_L = [8.0, 8.0, 7.5, 7.5, 7.0, 7.0, 6.75, 6.5, 6.25, 6.0, 6.0, 5.75, 5.5, 5.5]
TAIL_R = [-0.22, -0.05, -0.03, -0.01, 0.0, 0.01, 0.02, 0.02, 0.03, 0.03, 0.03, 0.04, 0.04, 0.03]
prev, tpv = "hips", (0, -3.5, 10.0)
for i in range(len(TAIL_W)):
    nm = f"tail{i + 1}"
    t = part(nm, prev, tpv, (TAIL_R[i], 0, 0), field=True, region="tail")
    w_, h_, l_ = TAIL_W[i], TAIL_H[i], TAIL_L[i]
    if w_ > 6:
        ellipsoid(t, (0, 0, l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
        cube(t, -w_ * 0.3, -h_ * 0.42, -0.5, w_ * 0.6, h_ * 0.84, l_ + 0.75)
    elif w_ >= 2.5:
        bevel(t, -w_ / 2, -h_ / 2, -1.0, w_, h_, l_ + 1.25)
    else:                                         # the lash: a cord, each piece overlapping the next
        cube(t, -w_ / 2, -h_ / 2, -0.5, w_, h_, l_ + 0.75)
    prev, tpv = nm, (0, 0, l_ - 0.25)
# the very tip of the lash: a fine thread
tip = BYNAME[f"tail{len(TAIL_W)}"]
cube(tip, -0.125, -0.125, TAIL_L[-1], 0.25, 0.25, 3.0)

# ============================================================== skin: the row of pointed keratin spines down the midline
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.15, 0.15)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"spine{oi}", (0.0, y, z), (tilt + rng.uniform(-0.05, 0.05), 0, 0), q(base), q(height * rng.uniform(0.9, 1.1)), group)
        oi += 1


# the DOUBLE ROW of tall neck spines: one pair per neck segment, swept back and splayed out in a V; tallest over the middle
# of the neck. Named nspine<n>L / nspine<n>R (AmargasaurusPoser raises and rattles them by name).
NSPINE_H = [15.0, 20.0, 22.0, 20.0, 15.0, 9.0]
NSPINE_TILT = [-0.62, -0.55, -0.48, -0.42, -0.36, -0.3]   # (leaning back: the neck is carried up, so its frame already leans forward)
for n in range(1, NECK_N + 1):
    p = BYNAME[f"neck{n}"]
    z = -NECK_L[n - 1] * 0.55
    y = Q.surface_top(p, z, 0.0) + 1.0
    for sx, LR in ((1, "L"), (-1, "R")):
        sp = part(f"nspine{n}{LR}", f"neck{n}", (sx * 1.25, y, z), (NSPINE_TILT[n - 1], 0, sx * 0.24), region="spike", group="neck")
        h = NSPINE_H[n - 1]
        taper(sp, [2.0, 1.5, 1.25, 1.0, 0.5], [h * 0.22, h * 0.22, h * 0.2, h * 0.2, h * 0.16], "spike", sign=-1)
# a smaller double row over the back and hips, and a single low row down the base of the tail
for parent, zs, hh in (("body", frange(-32, -4, 4.5), 3.0), ("hips", frange(-5, 8, 4.0), 3.5)):
    for zz in zs:
        pp = BYNAME[parent]
        y = Q.surface_top(pp, zz, 1.0) + 0.75
        for sx, LR in ((1, "L"), (-1, "R")):
            scute(parent, f"bspine{oi}{LR}", (sx * 1.25, y, zz), (-0.45, 0, sx * 0.18), 1.5, hh * rng.uniform(0.85, 1.15), "back", mat="spike")
        oi += 1
for n in range(1, 7):
    s = max(0.35, 1.0 - (n - 1) * 0.12)
    dorsal_row(f"tail{n}", frange(1.25, TAIL_L[n - 1] - 1.0, 3.0), 1.75 * s, 2.25 * s, -0.3, group="tail")

EYES = [(sx * EYE_X, -1.75 * HEAD_S, -5.5 * HEAD_S) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.7)
_tip = Q.world(f"tail{len(TAIL_W)}", (0, 0, TAIL_L[-1] + 3.0))
_head = Q.world("head", (0, 0, -16.5))
print("amargasaurus: spines", oi, "rig", RIG,
      "| head top", round(24 - Q.world("head", (0, -4.5, -8))[1], 1), "units",
      "| snout z", round(_head[2], 1), "y", round(24 - _head[1], 1), "| tail tip z", round(_tip[2], 1), "y", round(24 - _tip[1], 1),
      "| hip y", round(24 - Q.world("hips")[1], 1), "| shoulder y", round(24 - Q.world("leftUpperArm")[1], 1))

_B = 16.0 / 0.9     # model units per block at the true scale
_hc = Q.world("head", (0, 0, -8)); _nb = Q.world("neck1"); _hp = Q.world("hips"); _tb = Q.world("tail1")
print("blocks: head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f" % (
    -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B, -_tb[2] / _B, (24 - _tb[1]) / _B,
    -_tip[2] / _B, (24 - _tip[1]) / _B, (_tip[2] - _head[2]) / _B))

# ============================================================== paint: the Diplodocus' recipe, its own skins
RECIPE = "geometry_diplodocus"
# spike_l / spike_d: the keratin of the neck spines (banded: pale shaft, a dark band, a pale band, a dark tip)
_P = dict(stripe_amt=0.3, blotch_amt=0.5, eye_glow=50, wrinkles=True, wrinkle_amt=0.25)
SKINS = {
    # Evolution (Jurassic World Evolution 2): sandy tan with dark brown bands across the back, the spines striped
    # cream and black
    "evolution": dict(base=(176, 146, 104), stripe=(112, 84, 54), belly=(228, 212, 180), accent=(156, 126, 88),
                      back=(120, 88, 58), back_amt=0.55, spike_l=(236, 222, 190), spike_d=(40, 32, 26),
                      claw0=(40, 34, 28), claw1=(130, 114, 94), ring=(106, 78, 50), iris=((214, 160, 60), (138, 86, 20)),
                      scute=(200, 176, 136), saddles=((112, 76, 48), 0.6), **_P),
    # La Amarga (the formation it comes from: dry Patagonian scrub): warm grey with rust-red spines
    "la_amarga": dict(base=(150, 140, 126), stripe=(100, 92, 82), belly=(214, 206, 192), accent=(132, 122, 108),
                      back=(108, 98, 88), back_amt=0.5, spike_l=(214, 120, 76), spike_d=(96, 40, 28),
                      claw0=(42, 38, 34), claw1=(126, 118, 106), ring=(96, 88, 78), iris=((210, 150, 58), (134, 82, 20)),
                      scute=(170, 150, 128), dapple=((186, 178, 164), 0.35), **_P),
    # Spinebacker: deep green with a near-black back, the spines black tipped yellow - a warning
    "spinebacker": dict(base=(82, 104, 66), stripe=(52, 70, 42), belly=(168, 178, 124), accent=(72, 92, 58),
                        back=(36, 44, 30), back_amt=0.7, spike_l=(228, 206, 86), spike_d=(26, 26, 22),
                        claw0=(32, 32, 28), claw1=(104, 108, 88), ring=(50, 64, 40), iris=((222, 196, 60), (150, 120, 20)),
                        scute=(110, 124, 82), saddles=((44, 56, 36), 0.45), **_P),
    # Neuquen dusk: blue-grey with pale streaks, the spines flushed red-violet (a display colour)
    "neuquen": dict(base=(112, 118, 132), stripe=(74, 78, 92), belly=(196, 198, 204), accent=(100, 106, 120),
                    back=(72, 76, 92), back_amt=0.6, spike_l=(214, 120, 150), spike_d=(90, 36, 66),
                    claw0=(36, 36, 40), claw1=(112, 112, 118), ring=(70, 74, 88), iris=((200, 170, 90), (120, 96, 30)),
                    scute=(150, 150, 164), neck_bands=0.3, **_P),
    # Alive (the mobile park game's striking look): bright ochre-orange with dark stripes, the spines black and white
    "alive": dict(base=(204, 140, 64), stripe=(120, 70, 32), belly=(238, 214, 168), accent=(184, 122, 54),
                  back=(140, 84, 40), back_amt=0.5, spike_l=(240, 236, 226), spike_d=(30, 26, 24),
                  claw0=(40, 32, 26), claw1=(132, 110, 86), ring=(130, 80, 36), iris=((90, 170, 200), (30, 90, 130)),
                  scute=(220, 170, 104), saddles=((110, 60, 28), 0.7), **_P),
}
