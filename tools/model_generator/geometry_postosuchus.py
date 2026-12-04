"""Postosuchus kirkpatricki - the big rauisuchian ("croc-line" archosaur, a pseudosuchian: closer to crocodiles than to
dinosaurs) of the Late Triassic of Texas and Arizona (the Dockum Group's Post Quarry, the Chinle Formation; ~225-205
million years ago) - geometry on the shared QUADRUPED rig (quadruped_rig.py; animated by QuadrupedModel.java.tpl, with
its own poses layered on top by client/model/PostosuchusPoser.java: rearing up on its hind legs, the grab-and-shake,
the dominance fight, scent marking...). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the
renderer's model scale: 0.5, so 32 units are one block - the animal is ~4.6 blocks from the snout to the tail tip, the
hips ~1.15 blocks up).

As the skeletons show (Chatterjee 1985; Long & Murry 1995; Peyer et al. 2008; Weinbaum 2013):
 - a BIG, DEEP, narrow skull (the holotype's ~55 cm long): tall behind, narrowing to a deep snout with a gently arched
   (convex) top line; a large antorbital fenestra in front of the eye (painted as a shallow recess), the eye high under
   a heavy, rugose brow (the postorbital bar); the nostrils at the very tip, set high; a deep lower jaw with a hole of
   its own (the mandibular fenestra, painted)
 - DAGGER-LIKE, SERRATED, recurved teeth - heterodont: a few enlarged, hooked sabre-like ones (the "fangs") among the
   rest; 4 in the premaxilla + 13 in the maxilla per side
 - a moderately long, thick, S-curved neck
 - the PILLAR-ERECT stance of the rauisuchians: the legs straight under the body, not sprawled; the fore legs only
   ~64 % the length of the hind ones, so the back slopes down from the hips to the shoulders (it could walk on its
   hind legs - PostosuchusPoser rears it up); big, long hind feet, small hands whose first finger alone bears a claw
 - two rows of thick, leaf-shaped OSTEODERMS (paramedian scutes) running in pairs from the back of the skull down the
   neck and back onto the tail, a keel on each (the "scute" group: they bristle in the threat display)
 - a long, deep, muscular tail held clear of the ground
Hatchlings get the shared rig's big-headed proportions; the "horn" group (the enlarged fangs) is shrunk on them."""
import quadruped_rig as Q
from quadruped_rig import part, cube, bevel, ellipsoid, taper, q

PARTS, BYNAME = Q.PARTS, Q.BYNAME

# ============================================================== trunk: deep and narrow, sloping down to the shoulders
part("root", None, (0, 24, 0), region="body")
hips = part("hips", "root", (0, -36.0, 18.0), field=True, region="body")
ellipsoid(hips, (0, -0.5, 0.5), (7.0, 8.5, 9.0), n=8, m=3)                         # pelvis & the big thigh muscles
ellipsoid(hips, (0, -7.5, 0.0), (3.25, 1.75, 8.0), n=4, m=2, clip=(-99, -6.5))     # the sacral spines' top line

body = part("body", "hips", (0, -0.5, -6.5), (0.26, 0, 0), field=True, region="body")
ellipsoid(body, (0, 0.5, -11.0), (7.75, 9.25, 13.0), n=8, m=3)                     # the deep, narrow barrel
ellipsoid(body, (0, 1.0, -24.5), (7.25, 9.0, 8.5), n=7, m=3)                       # the chest & shoulders
ellipsoid(body, (0, -7.25, -14.0), (4.25, 2.0, 15.5), n=5, m=2, clip=(-99, -6.25))   # the epaxial muscles along the spine
ellipsoid(body, (0, 8.75, -25.0), (5.0, 2.5, 5.0), n=4, m=2, clip=(7.5, 99))       # the low breast between the fore legs
rib = part("ribcage", "body", (0, 6.5, -12.0), field=True, region="body")
ellipsoid(rib, (0, 1.0, 0), (6.75, 3.5, 10.5), n=5, m=3, clip=(-2, 99))             # the belly (it breathes: scaled)

# ============================================================== neck: thick, moderately long, an S-curve
neck1 = part("neck1", "body", (0, -2.0, -31.5), (-0.92, 0, 0), field=True, region="neck")
ellipsoid(neck1, (0, 0.5, -3.5), (5.75, 7.5, 5.25), n=5, m=3, axis="z")
ellipsoid(neck1, (0, 5.5, -3.0), (3.75, 2.25, 4.0), n=3, m=2)                       # the throat
neck2 = part("neck2", "neck1", (0, -0.25, -6.5), (0.14, 0, 0), field=True, region="neck")
ellipsoid(neck2, (0, 0.25, -3.25), (5.0, 6.5, 4.75), n=5, m=3, axis="z")
ellipsoid(neck2, (0, 4.75, -2.75), (3.25, 2.0, 3.5), n=3, m=2)
neck3 = part("neck3", "neck2", (0, 0.0, -6.0), (0.2, 0, 0), field=True, region="neck")
ellipsoid(neck3, (0, 0.25, -2.75), (4.75, 6.25, 4.25), n=5, m=3, axis="z")

# ============================================================== head: big, deep, narrow; serrated dagger teeth
head = part("head", "neck3", (0, 0.25, -4.75), (0.42, 0, 0), field=True, region="head")
bevel(head, -4.75, -6.75, -7.25, 9.5, 11.0, 8.0)                                  # the deep back of the skull, the jaw muscles
cube(head, -5.25, -2.5, -6.0, 10.5, 5.0, 5.5)                                     # the quadratojugal flare behind the cheeks
bevel(head, -4.25, -6.5, -12.0, 8.5, 10.0, 5.5, faces_full={"bottom": "mouth"})   # the orbit region and the tall cheek
bevel(head, -3.5, -6.0, -17.0, 7.0, 9.25, 5.5, faces_full={"bottom": "mouth"})    # the antorbital region: deep and narrow
bevel(head, -3.0, -5.5, -21.5, 6.0, 8.5, 5.0, faces_full={"bottom": "mouth"})     # the deep snout
bevel(head, -2.5, -5.0, -25.0, 5.0, 7.75, 4.0, faces_full={"bottom": "mouth"})    # ... to the premaxilla
cube(head, -2.0, -4.75, -26.0, 4.0, 6.75, 1.25, "skin", {"bottom": "mouth"})      # the blunt tip
cube(head, -2.25, -6.25, -21.75, 4.5, 1.0, 10.0)                                  # the arched nasals (the convex top line)
cube(head, -1.75, -6.75, -18.5, 3.5, 0.75, 5.0)                                   # ... their crown
cube(head, -3.5, -7.25, -10.75, 7.0, 1.0, 5.0)                                    # the skull roof between the brows
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    xo = (lambda a, w: a if sx < 0 else -a - w)
    cube(head, xo(-4.75, 1.25), -7.0, -12.75, 1.25, 1.5, 4.75, "scute")        # the heavy, rugose brow (postorbital)
    cube(head, xo(-4.25, 0.75), -2.75, -11.75, 0.75, 3.75, 3.0)                   # the cheek below the eye
    cube(head, xo(-3.75, 0.5), 2.5, -24.0, 0.5, 1.0, 17.0, "lip")                 # the upper jaw margin (gums bared)
    n = part(f"nostril{LR}", "head", (sx * 1.25, -4.0, -25.75), field=True, region="head")
    cube(n, -0.375, -0.5, -0.5, 0.75, 0.75, 1.0, "nostril")
    lid = part(f"eyelid{LR}", "head", (sx * 4.55, -7.75, -9.875), field=True, region="head")
    cube(lid, -0.5, 0, -1.75, 1.0, 3.0, 3.5, "lid")
EYE_X = 4.5
EYE_Y, EYE_Z = -4.125, -9.875
for sx in (-1, 1):
    cube(head, (-EYE_X - 0.25) if sx < 0 else (EYE_X - 0.25), -5.5, -11.5, 0.5, 2.75, 3.25, "eye")


def tooth(parent, name, pivot, length, width, down=True, rake=0.0, group=None):
    t = part(name, parent, pivot, (rake, 0, 0), region="tooth", group=group)
    taper(t, [width, width * 0.66, width * 0.34], [length * 0.45, length * 0.35, length * 0.3], "tooth",
          sign=1 if down else -1, depth_scale=1.4)
    return t


# the upper teeth: 4 premaxillary + a row of maxillary daggers, three of them enlarged and hooked (the "fangs");
# recurved backward (a positive rake swings the point back)
TI = 0
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, (z, ln) in enumerate(((-25.25, 1.75), (-24.25, 2.0), (-23.25, 2.25))):
        tooth("head", f"toothPre{LR}{k}", (sx * 1.75, 2.75, z), ln, 0.75, rake=0.12)
    for k, z in enumerate((-21.5, -19.75, -18.0, -16.25, -14.5, -12.75, -11.0)):
        big = k in (1, 2)
        ln = 3.25 if big else max(1.25, 2.25 - 0.15 * k)
        tooth("head", f"toothMax{LR}{k}", (sx * 3.0, 2.75, z), ln, 1.0 if big else 0.75, rake=0.16 if big else 0.1,
              group="horn" if big else None)
        TI += 1

# the lower jaw: long and deep, the mandibular fenestra (painted), the jaw muscles bulging at the hinge
jaw = part("jaw", "head", (0, 3.0, -4.5), (0.03, 0, 0), field=True, region="head")
cube(jaw, -3.25, 0.25, -20.0, 6.5, 2.0, 18.5, "skin", {"top": "mouth"})
bevel(jaw, -3.25, 0.75, -19.5, 6.5, 3.5, 18.0)                                    # the deep dentary
bevel(jaw, -2.5, 0.75, -21.75, 5.0, 3.0, 3.0)                                     # the chin
bevel(jaw, -4.5, -1.5, -4.25, 9.0, 5.75, 6.0)                                     # the hinge and the jaw muscles
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    for k, z in enumerate((-20.25, -18.25, -16.0, -13.75, -11.5, -9.25)):
        tooth("jaw", f"toothLow{LR}{k}", (sx * 2.6, 0.5, z), 2.0 if k == 1 else max(1.0, 1.6 - 0.1 * k), 0.75,
              down=False, rake=-0.1)
        TI += 1
tongue = part("tongue", "jaw", (0, 0.25, -2.5), field=True, region="head")
cube(tongue, -1.75, -0.5, -14.5, 3.5, 1.0, 14.0, "tongue")

# ============================================================== legs: PILLAR-ERECT, straight under the body
Q.hind_legs(hip=(5.75, 1.0, 1.5),
            thigh=dict(len=15.0, rot=-0.32, r=(4.25, 8.25, 5.5)),
            shin=dict(len=13.5, rot=0.58, r=(3.0, 7.0, 3.5)),
            meta=dict(len=6.5, rot=-0.42, r=(2.25, 3.75, 2.5)),
            foot=dict(rot=0.16, w=7.5, h=2.75, d=9.0), toes=4, toe_len=4.5, hoof=False)
Q.fore_legs(shoulder=(6.25, 8.0, -25.5),
            upper=dict(len=11.5, rot=0.22, r=(3.5, 6.25, 4.0)),
            fore=dict(len=10.5, rot=-0.38, r=(2.5, 5.25, 3.0)),
            hand=dict(rot=0.03, w=4.75, h=2.25, d=4.75), toes=5, toe_len=2.25, hoof=False, splay=0.02)

# the hind feet: four long, clawed toes; the hand: five short fingers, only the first (inner) with a big claw
for nm in [p["name"] for p in PARTS if "Toe" in p["name"]]:
    t = BYNAME[nm]
    j = int(nm[-1])
    tl = 4.75 * (1.0 - 0.2 * abs(j - 1.5) / 1.5)
    t["cubes"] = []
    cube(t, -1.25, 0.25, -tl, 2.5, 1.75, tl + 0.5)
    cube(t, -1.0, 0.0, -tl + 0.75, 2.0, 0.5, tl - 0.5)
    tc = part(f"{nm}Claw", nm, (0, 0.75, -tl), (-1.15, 0, 0), region="foot")
    taper(tc, [1.5, 1.0, 0.5], [1.5, 1.25, 1.0], "claw", sign=1)
for sx, nm in ((1, "left"), (-1, "right")):
    for j in range(5):
        t = BYNAME[f"{nm}Finger{j}"]
        t["cubes"] = []
        tl = 2.25 * (1.0 - 0.25 * abs(j - 2) / 2)
        cube(t, -0.875, 0.0, -tl, 1.75, 1.25, tl)
for sx, nm in ((1, "left"), (-1, "right")):
    # (fore_legs lays the fingers out at tx * sx: Finger0 is the inner one - toward the midline - on both hands)
    tc = part(f"{nm}ThumbClaw", f"{nm}Finger0", (0, 0.25, -1.75), (-0.9, 0, 0), region="foot")
    taper(tc, [1.25, 0.75, 0.25], [1.25, 1.0, 0.75], "claw", sign=1)
    cube(BYNAME[f"{nm}Foot"], -2.5, -1.25, 1.25, 5.0, 3.0, 2.5)                   # the heel (the crurotarsal ankle)


def _sole(nm):
    return Q.world(nm)[1] + max(c["y"] + c["h"] for c in BYNAME[nm]["cubes"])


# stand it on the ground (y = 24): the hips set the hind feet down, the shoulders the fore feet
hips["pivot"] = (hips["pivot"][0], q(hips["pivot"][1] + 24.0 - _sole("leftFoot")), hips["pivot"][2])
D_FORE = 24.0 - _sole("leftHand")
for nm in ("leftUpperArm", "rightUpperArm"):
    pv = BYNAME[nm]["pivot"]
    BYNAME[nm]["pivot"] = (pv[0], q(pv[1] + D_FORE), pv[2])

# ============================================================== tail: long, deep and muscular, held clear of the ground
TAIL_W = [10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.5, 2.0]
TAIL_H = [12.0, 10.0, 8.5, 7.0, 5.75, 4.75, 3.75, 3.0, 2.25]
TAIL_L = [7.0, 7.0, 7.0, 6.75, 6.5, 6.25, 6.0, 5.75, 5.5]
TAIL_R = [-0.2, 0.05, 0.06, 0.05, 0.04, 0.02, 0.0, -0.02, -0.03]
Q.tail_chain((0, -2.5, 8.0), TAIL_W, TAIL_H, TAIL_L, TAIL_R)

# ============================================================== the osteoderms: two rows of keeled, leaf-shaped scutes
SCUTES = 0


def osteoderm(parent, name, x, y, z, w, d, h, tilt=0.0):
    """One leaf-shaped paramedian osteoderm lying on the back at (x, y, z) of `parent`: a flat plate with a raised keel."""
    global SCUTES
    grp = "neck" if parent.startswith("neck") else "tail" if parent.startswith("tail") else "back"
    s = part(name, parent, (x, y, z), (0, 0, tilt), region="spike", group=grp)
    cube(s, -w / 2, -0.75, -d / 2, w, 1.25, d, "scute")
    cube(s, -w * 0.3, -1.25, -d * 0.35, w * 0.6, 0.75, d * 0.7, "scute")
    cube(s, -0.375, -1.25 - h, -d * 0.3, 0.75, h + 0.25, d * 0.55, "scute")        # the keel
    SCUTES += 1
    return s


def back_row(parent, zs, top, half, w, d, h, prefix):
    for k, z in enumerate(zs):
        for sx in (-1, 1):
            osteoderm(parent, f"{prefix}{'L' if sx > 0 else 'R'}{k}", sx * half, top(z), z, w, d, h, sx * 0.22)


# the neck: from the back of the skull down the neck
back_row("neck3", [-2.5], lambda z: -6.0, 1.75, 3.0, 3.25, 0.5, "scuteN3")
back_row("neck2", [-4.5, -1.5], lambda z: -6.25, 1.875, 3.25, 3.0, 0.5, "scuteN2")
back_row("neck1", [-5.5, -2.5], lambda z: -7.25, 2.0, 3.5, 3.0, 0.75, "scuteN1")
# the back: along the epaxial ridge of the body, then over the hips
back_row("body", [-28.5, -25.0, -21.5, -18.0, -14.5, -11.0, -7.5, -4.0], lambda z: -8.75, 2.0, 3.75, 3.25, 0.75, "scuteB")
back_row("hips", [-2.0, 1.5, 5.0], lambda z: -8.75, 2.0, 3.75, 3.25, 0.75, "scuteH")
# the tail: onto its first segments, shrinking
for i, (n_, half, w, h) in enumerate((("tail1", 2.0, 3.5, 0.75), ("tail2", 1.75, 3.0, 0.5), ("tail3", 1.5, 2.5, 0.5),
                                     ("tail4", 1.25, 2.0, 0.25))):
    th = TAIL_H[i] / 2
    back_row(n_, [1.5, 5.0] if i < 2 else [3.0], lambda z, th=th: -th + 0.25, half, w, 3.0, h, f"scuteT{i + 1}")

EYES = [(sx * EYE_X, EYE_Y, EYE_Z) for sx in (-1, 1)]
Q.finish()
RIG = Q.rig_info(cadence=2.6)
print("postosuchus: teeth", TI, "osteoderms", SCUTES, "fore shift", round(D_FORE, 2), "rig", RIG)
