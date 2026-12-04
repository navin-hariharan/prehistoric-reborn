"""Patagotitan mayorum - the "giant of Patagonia" - geometry on the shared QUADRUPED rig with the SAUROPOD layer (the
Brachiosaurus' recipe: quadruped_rig.py, QuadrupedModel.java.tpl + client/model/SauropodAnimator; the infrasound rumble,
the titanic stomp and the bulldozing walk are laid on top by PatagotitanRenderer.Posed / PatagotitanPoser).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 2.0: 8 units a block).

An Early Cretaceous (latest Albian, ~101.6 Ma) TITANOSAUR of the Cerro Barcino Formation, Chubut - one of the largest
land animals ever: ~31 m (Paul 2019 / 2024) to ~37 m (Carballido et al. 2017) long, ~50-57 t (Otero & Carballido 2020).
The biggest animal in the mod - built quite unlike its cousin the Dreadnoughtus (a shorter, barrel-bodied, armoured
titanosaur with a thick, level neck):
 - a LONG body, deep at the shoulders, the back rising a little to a shallow hump over the hips; titanosaurs walked
   WIDE-GAUGE - the feet set far apart under the belly, the legs splayed a little outward
 - pillar legs, the fore legs shorter in the upper arm (the humerus ~70% of the femur) but long in the forearm and the
   upright horseshoe of the hand: the shoulders about as high as the hips; no fore claws, three hind claws
 - THE NECK: very long (~13 m, 11 segments - its front and middle vertebrae five times as long as they were wide),
   slimmer for its length than the Dreadnoughtus', rising gently from the shoulders and carried forward and a little up
   in a long, shallow curve - the head held ~12 blocks up
 - a long, low head (titanosaur skulls: Tapuiasaurus, Sarmientosaurus): a rounded, slightly broadened muzzle, the
   nostrils drawn back high on the face in a low bony bulge before the eyes, pencil teeth at the front of the jaws only
 - a long, MUSCULAR tail - wide at the base (its tail vertebrae have broad transverse processes) - held well clear of the
   ground, ending in a short, slim tip
 - no osteoderms are known from Patagotitan: a smooth, heavily wrinkled hide with a faint row of low rounded scales down
   the midline and pebbled feature scales on the flanks"""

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
body = part("body", "hips", (0, -1.0, -7), (0.03, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.0, -22), (18.0, 17.5, 26.0), n=8, m=3)                  # the long, deep trunk
ellipsoid(body, (0, 1.5, -44), (16.0, 17.5, 11.5), n=8, m=3)                  # chest / shoulders: deep
ellipsoid(body, (0, -14.0, -24), (7.5, 4.0, 24.0), n=4, m=2, clip=(-99, -13))  # the line of the back
ellipsoid(body, (0, -11.5, -45), (9.0, 4.5, 8.0), n=4, m=2, clip=(-99, -10))   # the withers
rib = part("ribcage", "body", (0, 14.5, -24), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (15.5, 6.0, 21.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: 11 long segments, rising gently, slim for its length
NECK_N = 11
NECK_L = [10.0, 10.0, 9.75, 9.75, 9.5, 9.5, 9.25, 9.25, 9.0, 8.75, 8.5]
NECK_W = [22.0, 19.0, 16.75, 15.0, 13.75, 12.75, 11.75, 11.0, 10.25, 9.5, 9.0]
NECK_H = [24.0, 20.0, 17.5, 15.5, 14.0, 13.0, 12.0, 11.0, 10.25, 9.75, 9.25]
# lifted a little at the base, then held out long and low - only a little above the level of the back
NECK_R = [-0.27, -0.03, -0.02, -0.01, 0.0, 0.0, 0.0, 0.01, 0.01, 0.01, 0.02]
prev, pv = "body", (0, -4.0, -52.0)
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
Q.fore_legs(shoulder=(15.0, 7.5, -43.5),
            upper=dict(len=17.5, rot=0.22, r=(6.5, 10.0, 7.25)),
            fore=dict(len=18.0, rot=-0.30, r=(5.5, 9.25, 5.75)),
            hand=dict(rot=0.08, w=9.0, h=3.5, d=8.0), toes=0, toe_len=1.0, splay=0.08)

# the pillars: an elephantine wrist and ankle, as thick as the foot they stand on (no narrow joint above the pad)
for nm in ("left", "right"):
    bevel(BYNAME[f"{nm}Forearm"], -4.25, 18.0 - 5.5, -4.0, 8.5, 6.5, 8.0)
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
TAIL_W = [25.0, 21.5, 18.5, 15.75, 13.5, 11.5, 9.75, 8.25, 7.0, 6.0, 5.0, 4.25, 3.5, 2.75, 2.25]
TAIL_H = [23.0, 19.5, 16.75, 14.25, 12.25, 10.5, 9.0, 7.75, 6.5, 5.5, 4.5, 3.75, 3.0, 2.5, 2.0]
TAIL_L = [8.0, 7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5, 5.25, 5.0, 4.75, 4.5]
TAIL_R = [-0.20, -0.05, -0.03, -0.02, -0.01, 0.0, 0.0, 0.01, 0.01, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02]
Q.tail_chain((0, -5.5, 12.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: a faint row of low rounded scales down the midline
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group)
        oi += 1


dorsal_row("body", frange(-50, -6, 5.0), 2.5, 1.0, group="back")
dorsal_row("hips", frange(-8, 9, 4.5), 2.5, 1.0, group="back")
for n in range(1, NECK_N + 1, 2):
    s = max(0.5, 1.0 - (n - 1) * 0.05)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.5, -2.0, 5.0), 2.0 * s, 0.75 * s, 0.15, group="neck")
for n in range(1, 8):
    s = max(0.45, 1.0 - (n - 1) * 0.09)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 4.0), 2.25 * s, 1.0 * s, -0.15, group="tail")

EYES = [(sx * EYE_X, -2.5, -6.75) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.5)
_B = 16.0 / 2.0           # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
_TN = f"tail{len(TAIL_W)}"
if __name__ == "__main__" or True:
    _sn = _pt("head", (0, 0, -20.25))
    _hc = _pt("head", (0, -1, -10))
    _nb = _pt("neck1", (0, -6, 0))
    _hp = _pt("hips")
    _tb = _pt("tail1")
    _tt = _pt(_TN, (0, 0, TAIL_L[-1]))
    print("patagotitan: knobs", oi, "rig", RIG,
          "| head top", round(24 - _pt("head", (0, -7.5, -11))[1], 1), "units | back top", round(24 - _pt("body", (0, -18, -24))[1], 1))
    print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | "
          "tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f | back top %.2f | shoulder %.2f" % (
              -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B,
              -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
              (_tt[2] - _sn[2]) / _B, (24 - _pt("body", (0, -18, -24))[1]) / _B, (24 - _pt("leftUpperArm")[1]) / _B))
