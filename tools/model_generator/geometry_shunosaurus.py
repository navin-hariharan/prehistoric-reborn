"""Shunosaurus lii - the club-tailed sauropod of the Middle Jurassic Lower Shaximiao Formation (Dashanpu, Sichuan,
China, ~170-160 Ma) - geometry on the shared QUADRUPED rig with the SAUROPOD layer, built from the Camarasaurus'
(geometry_camarasaurus.py; animated by QuadrupedModel.java.tpl + SauropodAnimator, the club swing and the club contest
laid on top by ShunosaurusRenderer.Posed / ShunosaurusPoser).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.05).

A small, early eusauropod (~10 m, ~3 t) known from many complete skeletons - and the first sauropod found with a TAIL
CLUB (Dong, Peng & Huang 1989):
 - a compact, deep trunk on pillar legs, the back nearly level
 - a fairly short neck (8 segments), slimmer than the Camarasaurus', carried up at ~30 degrees
 - a small, long, low head (not the Camarasaurus' domed box) with spoon-shaped teeth along the jaws
 - the tail: thick at the base, ending in a bony CLUB of fused vertebrae armed with TWO PAIRS of short conical spikes
 - a low row of rounded scales down the back"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: short, deep, boxy; almost level
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -32.0, 16), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (12.0, 11.5, 11.0), n=8, m=3)                  # pelvis & haunches
ellipsoid(hips, (0, -10.5, 1.5), (5.5, 2.75, 8.5), n=4, m=2, clip=(-99, -9.0))  # sacral ridge

# the trunk pitches up a little toward the shoulders (the fore legs are a little longer)
body = part("body", "hips", (0, -1.5, -5), (-0.07, 0, 0), field=True, region="body")
ellipsoid(body, (0, 1.5, -14), (14.0, 15.0, 16.5), n=8, m=3)                  # the barrel: short and deep
ellipsoid(body, (0, 1.0, -29), (13.5, 15.0, 9.5), n=8, m=3)                   # chest / shoulders: square
cube(body, -11.0, -6.0, -34.0, 22.0, 15.0, 26.0)                              # the boxy flanks between them
ellipsoid(body, (0, -12.0, -20), (6.5, 4.0, 14.0), n=4, m=2, clip=(-99, -11))  # the line of the back
rib = part("ribcage", "body", (0, 11, -17), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (12.0, 6.0, 14.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: short, thick, carried up at ~45 degrees
NECK_N = 8
NECK_L = [6.75, 6.5, 6.25, 6.25, 6.0, 6.0, 5.75, 5.75]
NECK_W = [15.5, 13.25, 11.5, 10.25, 9.25, 8.5, 8.0, 7.5]
NECK_H = [17.5, 15.0, 13.0, 11.5, 10.25, 9.5, 8.75, 8.25]
NECK_R = [-0.48, -0.06, -0.03, 0.0, 0.02, 0.04, 0.05, 0.06]
prev, pv = "body", (0, -6.0, -36.0)
for i in range(NECK_N):
    nm = f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    w_, h_, l_ = NECK_W[i], NECK_H[i], NECK_L[i]
    ellipsoid(n, (0, 0, -l_ / 2), (w_ / 2, h_ / 2, l_ / 2 + 1.25), n=3, m=3, axis="z")
    cube(n, -w_ * 0.32, -h_ * 0.42, -l_ - 0.5, w_ * 0.64, h_ * 0.84, l_ + 1.0)
    cube(n, -w_ * 0.22, h_ * 0.16, -l_ + 0.75, w_ * 0.44, h_ * 0.32, l_ - 1.5)    # the deep throat
    prev, pv = nm, (0, 0, -l_ + 0.25)

# ============================================================== the HEAD: small, long and low (an early eusauropod: no dome)
head = part("head", f"neck{NECK_N}", pv, (0.6, 0, 0), field=True, region="head")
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
    # spoon-shaped teeth, at the front and along the sides of the jaws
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

# the head scaled up a little for the body (the Diplodocus' is small for its size)
HEAD_S = 1.15
for _nm in ("head", "jaw", "tongue", "eyelidL", "eyelidR", "nostrilL", "nostrilR"):
    _p = BYNAME[_nm]
    for c in _p["cubes"]:
        for k in ("x", "y", "z", "w", "h", "d"):
            c[k] = q(c[k] * HEAD_S) if k in "xyz" else max(0.25, q(c[k] * HEAD_S))
    if _nm != "head":
        _p["pivot"] = tuple(q(v * HEAD_S) for v in _p["pivot"])
EYE_X = EYE_X * HEAD_S

# ============================================================== legs: thick pillars, the fore legs a little longer
Q.hind_legs(hip=(9.5, 1.0, 1.0),
            thigh=dict(len=15.5, rot=-0.04, r=(6.75, 9.75, 7.75)),
            shin=dict(len=11.0, rot=0.10, r=(5.0, 7.0, 5.25)),
            meta=dict(len=4.0, rot=-0.06, r=(4.5, 2.75, 4.5)),
            foot=dict(rot=0.0, w=10.0, h=3.0, d=9.0), toes=3, toe_len=2.5, hoof=False)
Q.fore_legs(shoulder=(11.0, 8.0, -30.0),
            upper=dict(len=16.5, rot=0.36, r=(5.75, 9.5, 6.5)),
            fore=dict(len=15.0, rot=-0.52, r=(4.5, 8.5, 4.75)),
            hand=dict(rot=0.16, w=7.5, h=3.0, d=7.0), toes=1, toe_len=1.75, splay=0.04)

# put the soles on the ground: the hips (hind legs) first, then the shoulders (fore legs)
_sole = lambda nm: Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])
dy = 24.0 - _sole("leftFoot")
hips["pivot"] = (hips["pivot"][0], hips["pivot"][1] + dy, hips["pivot"][2])
for side in ("left", "right"):
    ua = BYNAME[f"{side}UpperArm"]
    for _ in range(3):
        d = 24.0 - _sole(f"{side}Hand")
        ua["pivot"] = (ua["pivot"][0], q(ua["pivot"][1] + d * 0.97), ua["pivot"][2])

# the big thumb claw of each fore foot, pointing in and back
for sx, nm in ((1, "left"), (-1, "right")):
    th = part(f"{nm}Thumb", f"{nm}Hand", (-sx * 2.75, 0.75, -2.5), (0.2, 0, sx * 0.5), region="foot")
    taper(th, [1.75, 1.25, 0.5], [1.25, 1.0, 0.75], "claw")

# ============================================================== tail: fairly short, thick, held clear of the ground
TAIL_W = [17, 14.75, 12.75, 11.0, 9.5, 8.25, 7.0, 6.0, 5.25, 4.5, 4.0, 3.75, 3.75]
TAIL_H = [17, 14.75, 12.75, 11.0, 9.5, 8.25, 7.0, 6.0, 5.25, 4.5, 4.0, 3.75, 3.75]
TAIL_L = [7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5, 5.25, 5.0, 4.75, 4.5]
TAIL_R = [-0.26, -0.05, -0.03, 0.0, 0.01, 0.02, 0.03, 0.03, 0.03, 0.03, 0.02, 0.0, 0.0]
Q.tail_chain((0, -4.0, 10.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)
# THE CLUB: the last vertebrae fused and swollen into a bony knob, with two pairs of short conical spikes on top
_TN = f"tail{len(TAIL_W)}"
club = part("tailClub", _TN, (0, 0, TAIL_L[-1] * 0.5), region="tail")
ellipsoid(club, (0, 0, 2.5), (5.0, 4.0, 5.25), n=4, m=3, mat="scute", axis="z")
bevel(club, -3.5, -2.75, -1.0, 7.0, 5.5, 8.0, "scute")
for k, (zz, tilt) in enumerate(((0.75, -0.35), (4.25, -0.65))):
    for sx, LR in ((1, "L"), (-1, "R")):
        sp = part(f"clubSpike{k}{LR}", "tailClub", (sx * 2.25, -2.5, zz), (tilt, 0, sx * 0.55), region="spike")
        taper(sp, [2.5, 2.0, 1.25, 0.75], [2.25, 2.25, 2.0, 1.5], "spike", sign=-1)

# ============================================================== skin: a low ridge of rounded scales down the back
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group)
        oi += 1


dorsal_row("body", frange(-32, -4, 4.0), 2.75, 1.5, group="back")
dorsal_row("hips", frange(-6, 8, 4.0), 2.75, 1.5, group="back")
for n in range(1, NECK_N + 1):
    s = max(0.5, 1.0 - (n - 1) * 0.07)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.0, -1.5, 4.0), 2.25 * s, 1.25 * s, 0.15, group="neck")
for n in range(1, 6):
    s = max(0.5, 1.0 - (n - 1) * 0.12)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 3.5), 2.25 * s, 1.25 * s, -0.2, group="tail")

EYES = [(sx * EYE_X, -1.75 * HEAD_S, -5.5 * HEAD_S) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.6)
_B = 16.0 / 1.05          # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
print("shunosaurus: knobs", oi, "rig", RIG,
      "| head top", round(24 - _pt("head", (0, -9, -9))[1], 1), "units",
      "| snout z", round(_pt("head", (0, 0, -16.75))[2], 1), "| club z", round(_pt("tailClub", (0, 0, 7.0))[2], 1))
_hc = _pt("head", (0, -1, -9))
_nb = _pt("neck1", (0, -6, 0))
_hp = _pt("hips")
_tb = _pt("tail1")
_tt = _pt("tailClub", (0, 0, 7.0))
print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | "
      "tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f" % (
          -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B,
          -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
          (_tt[2] - _pt("head", (0, 0, -18.5))[2]) / _B))
_cl = _pt("tailClub", (0, 0, 2.5))
print("club centre f %.2f u %.2f | its distance from the hip joint %.2f blocks" % (-_cl[2] / _B, (24 - _cl[1]) / _B, ((_cl[2] - _hp[2]) ** 2 + (_cl[1] - _hp[1]) ** 2) ** 0.5 / _B))


# ============================================================== paint: the Camarasaurus' recipe, its own skins
RECIPE = "geometry_camarasaurus"
# scute = the bony club; spike_l / spike_d = the club's spikes (banded keratin)
_P = dict(stripe_amt=0.3, blotch_amt=0.5, eye_glow=50, wrinkles=True, wrinkle_amt=0.26)
SKINS = {
    # Evolution (Jurassic World Evolution 2): olive-khaki with dark brown bands down the flanks, a cream belly
    "evolution": dict(base=(138, 128, 92), stripe=(90, 80, 54), belly=(214, 204, 168), accent=(122, 112, 80),
                      back=(96, 84, 58), back_amt=0.55, spike_l=(220, 206, 176), spike_d=(60, 48, 36),
                      claw0=(40, 36, 30), claw1=(124, 114, 98), ring=(90, 80, 56), iris=((212, 160, 60), (134, 86, 20)),
                      scute=(176, 156, 120), saddles=((92, 74, 48), 0.55), **_P),
    # Dashanpu (the quarry in Zigong where it was dug up by the dozen): rust-red earth tones, a darker back
    "dashanpu": dict(base=(160, 100, 70), stripe=(108, 62, 42), belly=(222, 196, 162), accent=(142, 88, 62),
                     back=(106, 60, 40), back_amt=0.6, spike_l=(226, 198, 150), spike_d=(80, 44, 30),
                     claw0=(44, 34, 28), claw1=(130, 104, 86), ring=(100, 62, 42), iris=((214, 150, 56), (136, 80, 18)),
                     scute=(190, 140, 100), neck_bands=0.25, **_P),
    # Sichuan bamboo: deep moss green, pale yellow-green belly, dark bars across the tail
    "bamboo": dict(base=(92, 112, 70), stripe=(58, 74, 44), belly=(186, 196, 140), accent=(80, 98, 60),
                   back=(56, 70, 42), back_amt=0.6, spike_l=(210, 210, 160), spike_d=(44, 50, 32),
                   claw0=(34, 34, 28), claw1=(108, 112, 92), ring=(56, 70, 42), iris=((214, 196, 70), (140, 120, 24)),
                   scute=(128, 136, 96), saddles=((52, 66, 40), 0.6), **_P),
    # Zigong (the Dinosaur Museum's lantern-festival dinosaurs): slate grey with a bright orange-red club
    "zigong": dict(base=(110, 114, 120), stripe=(72, 76, 82), belly=(190, 192, 194), accent=(98, 102, 108),
                   back=(70, 74, 82), back_amt=0.6, spike_l=(236, 150, 70), spike_d=(150, 50, 30),
                   claw0=(36, 36, 38), claw1=(112, 112, 116), ring=(70, 74, 82), iris=((220, 170, 70), (140, 90, 20)),
                   scute=(206, 104, 60), neck_bands=0.3, **_P),
}
