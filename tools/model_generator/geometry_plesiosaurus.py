"""Plesiosaurus dolichodeirus - the first plesiosaur ever described (Conybeare 1821; Mary Anning's complete skeleton
from Lyme Regis, 1823) - Early Jurassic (Sinemurian, ~199-191 million years ago) seas of England - geometry on the
shared SWIMMER rig (MarineModel.java.tpl; geometry_mosasaurus.py documents the rig). Minecraft model space: y down,
front = -z, 1 unit = 1/16 block (before the renderer's model scale, 0.62 here: ~4.8 blocks long - the real animal was
~3.5 m; a little bigger, so it can carry a rider). Sizes are multiples of 0.25 (the 4x texture maps to whole pixels).

"A snake threaded through a turtle" (the old description): a small head on a LONG neck, a broad, flat, barrel trunk,
four big flippers of nearly the same size, a short tail.
  neck -> neck2 -> neck3 -> neck4 -> head   the long neck in four segments (~40 % of the animal): the rig turns
                       "neck"; PlesiosaurusPoser spreads the look, the swim wave and the Loch Ness "periscope" (the neck
                       raised out of the water) down the whole chain
  head                 SMALL, a short broad snout, a big eye, the nostrils just ahead of the eyes; long, slender,
                       NEEDLE teeth that interlock - a fish trap
  jaw, jawFront        the lower jaw (its front half the chin)
  body                 the broad, flattened barrel; ribcage = the gastralia basket under the belly (it breathes)
  flippers             four long, narrow, pointed hydrofoils, the fore and hind pair alike (it "flew" under water)
  tail1 .. tail8       a short tail tapering to a point, a small diamond fin at its end
  saddle               the riding saddle (shown only when saddled: the renderer) - packed last on the UV sheet"""
import random

PARTS, BYNAME = [], {}
rng = random.Random(18230201)

RECIPE = "geometry_mosasaurus"     # painted with the Mosasaurus' swimmer recipe, in its own schemes


def q(v):
    return round(v * 4) / 4


def part(name, parent, pivot, rot=(0, 0, 0), field=False, region=None, group=None):
    region = region or (BYNAME[parent]["region"] if parent else "body")
    p = dict(name=name, parent=parent, pivot=tuple(pivot), rot=tuple(rot), cubes=[], field=field,
             region=region, group=group)
    PARTS.append(p); BYNAME[name] = p
    return p


def cube(p, x, y, z, w, h, d, mat="skin", faces=None):
    w, h, d = max(0.25, q(w)), max(0.25, q(h)), max(0.25, q(d))
    p["cubes"].append(dict(x=q(x), y=q(y), z=q(z), w=w, h=h, d=d, mat=mat, faces=faces or {}))


def bevel(p, x, y, z, w, h, d, mat="skin", faces_full=None, faces=None):
    """Rounded box built from 3 interlocking cubes (every edge chamfered in two steps, no z-fighting)."""
    w, h, d = q(w), q(h), q(d)
    m = min(w, h, d)
    if m < 2.5:
        cube(p, x, y, z, w, h, d, mat, faces); return
    a = max(0.5, q(m * 0.17))
    b = max(0.25, min(q(m * 0.08), a - 0.25))
    cube(p, x, y + a, z + a, w, h - 2 * a, d - 2 * a, mat, faces)
    cube(p, x + a, y, z + a, w - 2 * a, h, d - 2 * a, mat, faces_full or faces)
    cube(p, x + b, y + b, z, w - 2 * b, h - 2 * b, d, mat, faces)


def needle(parent, name, pivot, length, up=False, rake=0.0, splay=0.0):
    """A long, slender needle tooth (two steps)."""
    t = part(name, parent, pivot, (rake, 0, splay), region="tooth")
    l1, l2 = max(0.5, q(length * 0.55)), max(0.5, q(length * 0.5))
    if up:
        cube(t, -0.25, -l1, -0.25, 0.5, l1, 0.5, "tooth")
        cube(t, -0.125, -l1 - l2 + 0.1, -0.125, 0.25, l2, 0.25, "tooth")
    else:
        cube(t, -0.25, 0, -0.25, 0.5, l1, 0.5, "tooth")
        cube(t, -0.125, l1 - 0.1, -0.125, 0.25, l2, 0.25, "tooth")


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== trunk: the broad, flat barrel (hitbox ~20 units deep)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -11, 0), field=True, region="body")
bevel(body, -9.0, -7.0, -21.0, 18, 14, 10)          # the shoulders (the pectoral girdle: broad plates underneath)
bevel(body, -11.5, -8.5, -13.0, 23, 17.5, 17)       # the chest: broadest
bevel(body, -11.0, -8.0, 3.0, 22, 16.5, 12)         # belly
bevel(body, -9.0, -7.0, 14.0, 18, 14.0, 8)          # the pelvic girdle
bevel(body, -6.5, -5.5, 21.0, 13, 11.0, 6)          # into the tail
bevel(body, -5.5, -9.25, -17.0, 11, 3, 34)          # the low ridge along the back
rib = part("ribcage", "body", (0, 5.5, -2), field=True, region="body")
bevel(rib, -10.0, 0.5, -14.0, 20, 4.5, 28)          # the flat belly (the gastralia basket: breathes)

# ============================================================== the long neck: four segments, tapering to the head
NECK_W = [9.75, 8.25, 7.0, 6.0]
NECK_H = [9.5, 8.0, 6.75, 5.75]
NECK_L = [10.0, 10.0, 9.5, 9.0]
NECK_R = [-0.12, -0.06, 0.0, 0.06]      # the neck carried rising a little, the head level
prev, pv = "body", (0, -1.0, -20.5)
for i in range(4):
    nm = "neck" if i == 0 else f"neck{i + 1}"
    n = part(nm, prev, pv, (NECK_R[i], 0, 0), field=True, region="neck")
    bevel(n, -NECK_W[i] / 2, -NECK_H[i] / 2, -NECK_L[i] - 0.75, NECK_W[i], NECK_H[i], NECK_L[i] + 1.5)
    prev, pv = nm, (0, 0, -NECK_L[i])
throat = part("throat", "neck4", (0, 2.25, -6.5), field=True, region="neck")
bevel(throat, -2.75, -0.75, -4.5, 5.5, 2.5, 6.0)     # the throat under the jaws (it gulps fish)

# ============================================================== head: small, a short broad snout, needle teeth
head = part("head", "neck4", (0, -0.25, -8.5), (0.04, 0, 0), field=True, region="head")
FM = {"bottom": "mouth"}
bevel(head, -3.75, -3.25, -5.0, 7.5, 5.75, 6.0)                         # the cranium
bevel(head, -3.25, -2.75, -9.0, 6.5, 4.5, 4.5, faces_full=FM)           # the snout's root
bevel(head, -2.5, -2.25, -12.5, 5.0, 3.75, 4.0, faces_full=FM)          # the short snout
cube(head, -1.75, -1.75, -13.25, 3.5, 3.0, 1.0, "skin", FM)             # the rounded tip
cube(head, -0.75, -3.75, -9.5, 1.5, 0.75, 6.0)                          # the ridge down the snout
EYE_X, EYE_Y, EYE_Z = 3.5, -1.5, -5.5
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    cube(head, side(sx, 4.0, 0.5), -2.25, -6.75, 0.5, 2.0, 2.5, "eye")      # the big eye
    cube(head, side(sx, 3.75, 1.25), -3.5, -7.0, 1.25, 0.75, 3.0)           # the brow
    cube(head, side(sx, 4.0, 0.75), -0.25, -7.0, 0.75, 0.5, 3.0)            # lower eyelid
    cube(head, side(sx, 3.25, 0.5), 1.75, -9.0, 0.5, 0.75, 4.0, "lip")      # the jaw line
    cube(head, side(sx, 2.5, 0.5), 1.25, -12.5, 0.5, 0.75, 3.5, "lip")
    n = part(f"nostril{LR}", "head", (sx * 0.9, -2.5, -9.25), field=True, region="head")
    cube(n, -0.25, -0.25, -0.75, 0.5, 0.5, 1.5, "nostril")                   # the nostrils just ahead of the eyes
    lid = part(f"eyelid{LR}", "head", (sx * 3.25, -2.375, -5.5), field=True, region="head")
    cube(lid, -0.5, 0, -1.25, 1.0, 2.0, 2.5, "lid")                          # hidden in the skull; slides out over the eye

jaw = part("jaw", "head", (0, 2.5, -1.5), field=True, region="head")
FT = {"top": "mouth"}
bevel(jaw, -3.5, 0.0, -7.0, 7.0, 2.75, 7.5, faces_full=FT)
cube(jaw, -2.75, -0.25, -7.0, 5.5, 0.5, 6.5, "mouth")
tongue = part("tongue", "jaw", (0, 0.0, -1.0), field=True, region="head")
cube(tongue, -1.5, -0.5, -6.0, 3.0, 0.75, 6.0, "tongue")
jawF = part("jawFront", "jaw", (0, 0.25, -6.75), field=True, region="head")
bevel(jawF, -2.5, -0.25, -5.0, 5.0, 2.25, 5.25, faces_full=FT)
cube(jawF, -1.75, 0.0, -5.75, 3.5, 1.75, 1.0)                           # the chin
cube(jawF, -2.0, -0.5, -4.75, 4.0, 0.5, 4.5, "mouth")
ti = 0
for sx in (-1, 1):                     # the needle teeth: long and slender, splayed out, interlocking (a fish trap)
    for zz, ln, hx in ((-13.0, 2.25, 1.25), (-12.0, 2.5, 1.75), (-11.0, 2.5, 2.0), (-10.0, 2.25, 2.25), (-9.0, 2.0, 2.5),
                       (-8.0, 1.75, 2.75), (-7.0, 1.5, 3.0)):
        needle("head", f"toothU{ti}", (sx * hx, 1.75, zz), ln, rake=0.25, splay=sx * 0.35); ti += 1
    for zz, ln, hx in ((-4.5, 2.25, 1.5), (-3.5, 2.25, 1.75), (-2.5, 2.0, 2.0), (-1.5, 1.75, 2.25), (-0.5, 1.5, 2.25)):
        needle("jawFront", f"toothL{ti}", (sx * hx, -0.25, zz), ln, up=True, rake=-0.25, splay=-sx * 0.35); ti += 1


# ============================================================== flippers: four long, narrow, pointed hydrofoils
def flipper(nm, sx, pivot, rot, arm_len, blade_len, blade_w):
    a = part(nm, "body", pivot, rot, field=True, region="arm")
    L, W = q(arm_len), q(blade_w)
    cube(a, side(sx, L, L), -1.25, -2.5, L, 2.5, 5.5)                    # the stout upper arm / thigh
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.5), (0, -sx * 0.35, 0), field=True, region="arm")
    B = q(blade_len)
    cube(t, side(sx, B * 0.45, B * 0.45), -0.75, -W * 0.5, B * 0.45, 1.5, W)
    cube(t, side(sx, B * 0.72, B * 0.27), -0.5, -W * 0.4, B * 0.27, 1.25, W * 0.72)
    cube(t, side(sx, B * 0.9, B * 0.18), -0.5, -W * 0.3, B * 0.18, 1.0, W * 0.48)
    cube(t, side(sx, B, B * 0.1), -0.25, -W * 0.18, B * 0.1, 0.75, W * 0.26)
    cube(t, side(sx, B * 0.6, B * 0.6), -0.25, W * 0.5 - 0.25, B * 0.6, 0.75, 1.5)   # the trailing edge
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    flipper(f"{nm}Flipper", sx, (sx * 9.5, 5.0, -12.5), (0.0, -sx * 0.45, sx * 0.3), 5.0, 21.0, 8.5)
    flipper(f"{nm}HindFlipper", sx, (sx * 9.0, 5.0, 12.5), (0.0, -sx * 0.55, sx * 0.3), 5.0, 19.0, 8.0)

# ============================================================== tail: short, to a point, a small diamond fin
TAIL_W = [11.0, 9.0, 7.5, 6.0, 4.75, 3.75, 2.75, 2.0]
TAIL_H = [9.5, 8.0, 6.75, 5.5, 4.5, 3.75, 3.0, 2.25]
TAIL_L = [4.5, 4.5, 4.25, 4.0, 4.0, 3.75, 3.5, 3.25]
prev, pv = "body", (0, -0.25, 26.0)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (0, 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
fu = part("flukeUpper", "tail8", (0, -0.75, 0.5), (0.3, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((4.5, 3.0), (3.25, 2.0), (2.0, 1.0))):
    z0 = sum((4.5, 3.25, 2.0)[:k]) - k * 0.5
    cube(fu, -0.375, -hh - k * 0.25, z0, 0.75, hh, ln + 0.5)
fl = part("flukeLower", "tail8", (0, 0.75, 0.5), (-0.3, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((4.5, 3.0), (3.25, 2.0), (2.0, 1.0))):
    z0 = sum((4.5, 3.25, 2.0)[:k]) - k * 0.5
    cube(fl, -0.375, k * 0.25, z0, 0.75, hh, ln + 0.5)

# ============================================================== the saddle (shown only when saddled: the renderer)
sad = part("saddle", "body", (0, -9.0, -6.0), field=True, region="body")
cube(sad, -6.0, -1.5, -6.0, 12.0, 1.75, 12.0, "saddle")                         # the seat
cube(sad, -4.5, -3.25, -6.5, 9.0, 2.0, 2.0, "saddle")                           # pommel
cube(sad, -5.0, -3.0, 5.0, 10.0, 1.75, 1.75, "saddle")                          # cantle
cube(sad, -0.75, -4.75, -6.75, 1.5, 1.75, 1.5, "buckle")                        # the horn (a handhold)
for sx in (-1, 1):
    cube(sad, side(sx, 7.0, 0.75), -0.75, -4.5, 0.75, 7.0, 9.0, "saddle")       # the flaps down the flanks
    cube(sad, side(sx, 12.0, 0.75), 3.0, -1.0, 0.75, 1.5, 0.75, "strap")
    cube(sad, side(sx, 11.75, 4.75), 5.5, -1.0, 4.75, 0.75, 1.5, "strap")       # the girth strap round the barrel
    cube(sad, side(sx, 7.75, 1.0), 6.0, -1.25, 1.0, 1.25, 2.0, "buckle")
PACK_LAST = ["saddle"]

EYES = [(sx * (EYE_X + 0.5), EYE_Y, EYE_Z) for sx in (-1, 1)]
# the riding saddle's colours (mount_saddle): sea-going leather on a sailcloth blanket
SADDLE = dict(leather=(104, 70, 44), stitch=(222, 206, 170), blanket=(222, 214, 190),
              weave=((40, 66, 110), (176, 56, 44)), strap=(64, 44, 30), buckle=(170, 150, 96))

# ============================================================== skins (the Mosasaurus' recipe keys)
SKINS = {
    # Lyme Regis (Mary Anning's coast): countershaded - a dark slate-olive back, a pale cream belly, faint dapples
    "lyme_regis": dict(base=(98, 108, 100), stripe=(46, 54, 50), belly=(222, 220, 200), accent=(80, 90, 84),
                       back=(54, 62, 58), back_amt=0.8, flecks=((150, 160, 150), 0.08), spike_l=(130, 138, 128),
                       spike_d=(44, 50, 46), claw0=(22, 24, 22), claw1=(92, 98, 92), ring=(36, 40, 38),
                       iris=((206, 196, 120), (120, 104, 40)), stripe_amt=0.2, blotch_amt=0.6, eye_glow=80, scute=(70, 78, 72)),
    # Nessie (the Loch Ness legend - the "surgeon's photo" of 1934 was a plesiosaur's neck): the peat-dark brown-black
    # of a Highland loch, a muddy bronze belly
    "nessie": dict(base=(62, 58, 46), stripe=(30, 28, 22), belly=(150, 132, 94), accent=(54, 50, 40),
                   back=(34, 32, 26), back_amt=0.85, spike_l=(96, 90, 72), spike_d=(30, 28, 22), claw0=(18, 16, 14),
                   claw1=(80, 74, 60), ring=(26, 24, 20), iris=((190, 150, 70), (110, 80, 24)), stripe_amt=0.15,
                   blotch_amt=0.5, eye_glow=110, scute=(48, 44, 36)),
    # Blue Lias (the pale limestone and shale of the Dorset cliffs): pale blue-grey with darker mottling, a white belly
    "blue_lias": dict(base=(132, 146, 156), stripe=(66, 78, 90), belly=(230, 232, 230), accent=(112, 126, 138),
                      back=(84, 98, 112), back_amt=0.7, flecks=((190, 200, 206), 0.12), spike_l=(160, 172, 180),
                      spike_d=(62, 74, 86), claw0=(24, 26, 30), claw1=(104, 114, 124), ring=(50, 60, 70),
                      iris=((180, 210, 220), (80, 120, 140)), stripe_amt=0.2, blotch_amt=0.7, eye_glow=90, scute=(96, 110, 122)),
    # Dappled: warm sandy brown dappled dark like a leopard shark, the flippers banded
    "dappled": dict(base=(150, 124, 86), stripe=(66, 50, 32), belly=(230, 214, 178), accent=(126, 102, 70),
                    back=(108, 88, 60), back_amt=0.5, flecks=((70, 54, 36), 0.18), spike_l=(178, 156, 116),
                    spike_d=(62, 48, 30), claw0=(26, 22, 18), claw1=(112, 96, 74), ring=(52, 40, 28),
                    iris=((234, 186, 70), (150, 100, 22)), stripe_amt=0.55, blotch_amt=0.75, dorsal_stripes=True,
                    eye_glow=90, scute=(120, 98, 68)),
}
print("plesiosaurus: teeth", ti)
