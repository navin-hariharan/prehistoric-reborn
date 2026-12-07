"""Titanosaurus indicus - the namesake titanosaur (Lydekker, 1877: the Lameta Formation of central India) - geometry on
the shared QUADRUPED rig with the SAUROPOD layer, built from the Patagotitan's (geometry_patagotitan.py; animated by
QuadrupedModel.java.tpl + SauropodAnimator, the infrasound rumble laid on top by TitanosaurusRenderer.Posed /
TitanosaurusPoser). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.95).

The real Titanosaurus is known only from a few tail vertebrae (a "dubious name"), so its look is the group's: built as
the BIGGEST-FEELING titanosaur of its family in the mod - the walking mountain of ARK: Survival Evolved's "Titanosaur":
 - a massive, broad, deep barrel of a body, the withers high and humped, the hips broad
 - a THICK neck (11 segments), deep at the base and held out and up in a strong curve
 - thick pillar legs set wide apart (wide-gauge), the fore legs long - the shoulders as high as the hips
 - a heavy, thick tail
 - a single row of big, rounded bony knobs (osteoderms) down the midline of the back, from the withers to the tail,
   and smaller ones up the neck - a ridge you could climb along"""

import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, scute, q, rng, frange

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: long, deep at the chest, a shallow hump at the hips
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -46.0, 26), field=True, region="body")
ellipsoid(hips, (0, -1.0, 2.0), (18.0, 15.0, 14.0), n=8, m=3)                  # pelvis & the broad haunches
ellipsoid(hips, (0, -13.0, 0.5), (8.0, 3.0, 11.0), n=4, m=2, clip=(-99, -11.5))  # the sacral hump
ellipsoid(hips, (0, -8.0, -10.0), (12.5, 6.0, 9.0), n=4, m=2)                  # bridging the back to the trunk

# the trunk: dips a little forward of the hump, then deepens into the chest
body = part("body", "hips", (0, -1.0, -7), (-0.03, 0, 0), field=True, region="body")
ellipsoid(body, (0, 2.5, -22), (21.0, 19.5, 26.0), n=8, m=3)                  # the massive barrel: broader than deep
ellipsoid(body, (0, 1.0, -44), (18.5, 19.5, 12.0), n=8, m=3)                  # chest / shoulders: very deep
ellipsoid(body, (0, -15.5, -24), (8.5, 4.5, 24.0), n=4, m=2, clip=(-99, -14.5))  # the line of the back
ellipsoid(body, (0, -15.0, -43), (10.5, 5.5, 9.0), n=4, m=2, clip=(-99, -13))   # the humped withers
rib = part("ribcage", "body", (0, 16.0, -24), field=True, region="body")
ellipsoid(rib, (0, 1.5, 0), (18.5, 6.5, 21.0), n=5, m=3, clip=(-2, 99))        # belly (it breathes)

# ============================================================== the NECK: 11 long segments, rising gently, slim for its length
NECK_N = 11
NECK_L = [10.0, 10.0, 9.75, 9.75, 9.5, 9.5, 9.25, 9.25, 9.0, 8.75, 8.5]
NECK_W = [26.0, 22.5, 20.0, 18.0, 16.5, 15.25, 14.0, 13.0, 12.0, 11.0, 10.25]
NECK_H = [28.0, 24.0, 21.0, 18.75, 17.0, 15.5, 14.25, 13.0, 12.0, 11.0, 10.25]
# a thick neck held out and up in a strong curve
NECK_R = [-0.42, -0.06, -0.04, -0.02, -0.01, 0.0, 0.02, 0.03, 0.04, 0.05, 0.06]
prev, pv = "body", (0, -5.0, -52.0)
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
head = part("head", f"neck{NECK_N}", pv, (0.58, 0, 0), field=True, region="head")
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
Q.hind_legs(hip=(15.5, 1.0, 1.0),
            thigh=dict(len=22.0, rot=-0.03, r=(9.0, 12.5, 10.0)),
            shin=dict(len=14.5, rot=0.07, r=(7.0, 9.0, 7.25)),
            meta=dict(len=4.5, rot=-0.04, r=(6.0, 3.5, 6.0)),
            foot=dict(rot=0.0, w=12.0, h=3.5, d=10.5), toes=3, toe_len=2.75, hoof=False, splay=0.05)
Q.fore_legs(shoulder=(17.0, 7.5, -43.5),
            upper=dict(len=20.5, rot=0.22, r=(7.5, 11.0, 8.25)),
            fore=dict(len=20.0, rot=-0.30, r=(6.5, 10.25, 6.75)),
            hand=dict(rot=0.08, w=9.0, h=3.5, d=8.0), toes=0, toe_len=1.0, splay=0.08)

# the pillars: an elephantine wrist and ankle, as thick as the foot they stand on (no narrow joint above the pad)
for nm in ("left", "right"):
    bevel(BYNAME[f"{nm}Forearm"], -4.75, 20.0 - 5.5, -4.5, 9.5, 6.5, 9.0)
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
TAIL_W = [28.0, 24.0, 20.5, 17.5, 15.0, 12.75, 10.75, 9.0, 7.5, 6.25, 5.25, 4.25, 3.5, 2.75, 2.25]
TAIL_H = [26.0, 22.0, 18.75, 16.0, 13.75, 11.75, 10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.5, 2.0]
TAIL_L = [8.0, 7.75, 7.5, 7.25, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5, 5.25, 5.0, 4.75, 4.5]
TAIL_R = [-0.20, -0.05, -0.03, -0.02, -0.01, 0.0, 0.0, 0.01, 0.01, 0.02, 0.02, 0.02, 0.02, 0.02, 0.02]
Q.tail_chain((0, -5.5, 12.5), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== skin: a faint row of low rounded scales down the midline
oi = 0


def dorsal_row(parent, zs, base, height, tilt=0.0, lift=0.5, group=None, mat="scute"):
    global oi
    p = BYNAME[parent]
    for zz in zs:
        z = zz + rng.uniform(-0.2, 0.2)
        y = Q.surface_top(p, z, 0.0) + lift
        scute(parent, f"knob{oi}", (0.0, y, z), (tilt + rng.uniform(-0.06, 0.06), 0, 0), q(base), q(height * rng.uniform(0.85, 1.15)), group, mat=mat)
        oi += 1


# the single row of big rounded osteoderm knobs down the midline (painted as bone: the "claw" material)
dorsal_row("body", frange(-52, -4, 5.5), 6.5, 5.0, group="back", lift=1.5, mat="claw")
dorsal_row("hips", frange(-7, 10, 5.0), 6.0, 4.5, group="back", lift=1.5, mat="claw")
for n in range(1, NECK_N + 1):
    s = max(0.45, 1.0 - (n - 1) * 0.06)
    dorsal_row(f"neck{n}", frange(-NECK_L[n - 1] + 2.5, -2.0, 5.0), 4.5 * s, 3.25 * s, 0.15, group="neck", lift=0.75, mat="claw")
for n in range(1, 10):
    s = max(0.4, 1.0 - (n - 1) * 0.08)
    dorsal_row(f"tail{n}", frange(1.5, TAIL_L[n - 1] - 1.0, 4.0), 5.0 * s, 3.5 * s, -0.15, group="tail", lift=0.75, mat="claw")

EYES = [(sx * EYE_X, -2.5, -6.75) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=1.5)
_B = 16.0 / 1.95          # model units per block at the true scale
_pt = lambda nm, p=(0, 0, 0): Q.world(nm, p)
_TN = f"tail{len(TAIL_W)}"
if __name__ == "__main__" or True:
    _sn = _pt("head", (0, 0, -20.25))
    _hc = _pt("head", (0, -1, -10))
    _nb = _pt("neck1", (0, -6, 0))
    _hp = _pt("hips")
    _tb = _pt("tail1")
    _tt = _pt(_TN, (0, 0, TAIL_L[-1]))
    print("titanosaurus: knobs", oi, "rig", RIG,
          "| head top", round(24 - _pt("head", (0, -7.5, -11))[1], 1), "units | back top", round(24 - _pt("body", (0, -18, -24))[1], 1))
    print("blocks (forward of z=0 / up): head centre f %.2f u %.2f | neck base f %.2f u %.2f | hip f %.2f u %.2f | "
          "tail base f %.2f u %.2f | tail tip f %.2f u %.2f | length %.2f | back top %.2f | shoulder %.2f" % (
              -_hc[2] / _B, (24 - _hc[1]) / _B, -_nb[2] / _B, (24 - _nb[1]) / _B, -_hp[2] / _B, (24 - _hp[1]) / _B,
              -_tb[2] / _B, (24 - _tb[1]) / _B, -_tt[2] / _B, (24 - _tt[1]) / _B,
              (_tt[2] - _sn[2]) / _B, (24 - _pt("body", (0, -18, -24))[1]) / _B, (24 - _pt("leftUpperArm")[1]) / _B))


# ============================================================== paint: the Patagotitan's recipe, its own skins
RECIPE = "geometry_patagotitan"
# The big back knobs are cut from the "claw" material, so they are painted as bone: claw1 = the root, claw0 = the crown.
_P = dict(stripe_amt=0.3, blotch_amt=0.5, eye_glow=50, wrinkles=True)
SKINS = {
    # ARK Titan (the walking base of ARK: Survival Evolved): stone-grey, a darker slate back, the ridge of knobs pale
    # bone, faint pale streaks down the flanks
    "ark_titan": dict(base=(132, 132, 130), stripe=(88, 88, 88), belly=(204, 200, 192), accent=(116, 116, 114),
                      back=(84, 86, 90), back_amt=0.7, spike_l=(214, 206, 190), spike_d=(90, 88, 84),
                      claw0=(220, 212, 192), claw1=(110, 108, 104), ring=(78, 78, 80), iris=((220, 176, 70), (150, 100, 24)),
                      scute=(176, 172, 164), wrinkle_amt=0.4, brindle=((176, 174, 168), 0.4), mud=0.3, folds=0.6, **_P),
    # Lameta (the red-brown beds of the Lameta Formation, Jabalpur): rust-ochre, a dark red-brown back, cream belly
    "lameta": dict(base=(166, 108, 72), stripe=(112, 68, 44), belly=(226, 198, 160), accent=(146, 94, 62),
                   back=(110, 64, 42), back_amt=0.6, spike_l=(218, 180, 132), spike_d=(104, 66, 44),
                   claw0=(226, 196, 150), claw1=(118, 78, 52), ring=(106, 66, 44), iris=((216, 156, 60), (140, 86, 22)),
                   scute=(206, 162, 116), wrinkle_amt=0.32, saddles=((112, 64, 42), 0.45), mud=0.5, folds=0.5, **_P),
    # Deccan (the lava fields of the Deccan Traps): basalt-black, ash-grey streaks, a dark grey belly, ember eyes
    "deccan": dict(base=(70, 70, 74), stripe=(44, 44, 48), belly=(146, 144, 140), accent=(62, 62, 66),
                   back=(40, 40, 44), back_amt=0.75, spike_l=(150, 146, 140), spike_d=(40, 40, 42),
                   claw0=(170, 164, 154), claw1=(56, 54, 54), ring=(42, 42, 46), iris=((236, 120, 40), (170, 50, 14)),
                   scute=(110, 108, 106), wrinkle_amt=0.36, brindle=((150, 148, 144), 0.55), mud=0.25, folds=0.55,
                   **dict(_P, eye_glow=80)),
    # Narmada (the river valley of its fossils): olive-brown with darker crossbands, a sandy belly
    "narmada": dict(base=(122, 112, 80), stripe=(80, 72, 50), belly=(204, 194, 156), accent=(108, 98, 70),
                    back=(78, 72, 50), back_amt=0.6, spike_l=(196, 186, 150), spike_d=(80, 72, 50),
                    claw0=(206, 196, 160), claw1=(96, 88, 62), ring=(76, 70, 50), iris=((200, 170, 70), (124, 96, 26)),
                    scute=(150, 140, 106), wrinkle_amt=0.3, saddles=((78, 70, 48), 0.55), dapple=((170, 162, 124), 0.3),
                    mud=0.45, folds=0.45, **_P),
    # Monsoon: rain-dark slate blue-green, a paler belly, moss-green on the back
    "monsoon": dict(base=(92, 108, 108), stripe=(60, 72, 72), belly=(174, 184, 176), accent=(82, 96, 96),
                    back=(70, 92, 70), back_amt=0.55, spike_l=(176, 184, 170), spike_d=(60, 70, 66),
                    claw0=(190, 196, 180), claw1=(80, 92, 88), ring=(56, 68, 68), iris=((200, 190, 90), (120, 110, 30)),
                    scute=(130, 142, 128), wrinkle_amt=0.34, neck_bands=0.3, saddles=((62, 80, 66), 0.4), mud=0.35,
                    folds=0.5, **_P),
}
