"""Mosasaurus - geometry on the shared SWIMMER rig (MarineModel.java.tpl).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.6 here: one
block = 10 units). Sizes are multiples of 0.25 so the 4x HD texture maps to whole pixels.

THE SWIMMER RIG (any fish / marine reptile can be built on it; the Dunkleosteus reuses it). The animation code
(MarineModel.java.tpl -> client/model/<Species>Model.java) reads these parts, all "field" parts:
  body                     the trunk (hitbox centre at its pivot); ribcage (breathing), throat (gular pouch / gulps)
  neck -> head             head yaw / pitch, lunges, shakes; eyelidL / eyelidR slide down over the eyes (blinks)
  head -> jaw -> jawFront  the lower jaw opens at the quadrate (jaw) and AGAIN at a second hinge half way along it
                           (jawFront: the mosasaur's intramandibular joint - a fish leaves jawFront empty)
  jaw -> tongue            nostrilL / nostrilR on the snout
  leftFlipper -> leftFlipperTip,  rightFlipper -> rightFlipperTip            (pectoral flippers / fins)
  leftHindFlipper -> leftHindFlipperTip, rightHindFlipper -> rightHindFlipperTip (pelvic flippers / fins)
  tail1 .. tail8           the tail, front to back (the swimming wave runs down it)
  tail8 -> flukeUpper, flukeLower                                           (the tail fin)
Optional groups: "back" (scutes along the back, raised in a threat), "tail" (along the tail), "neck".
Parts named tooth* are the teeth (skipped far off). Empty parts are fine (a fish's jawFront).

What makes it a Mosasaurus (Jurassic World's lagoon giant; Mosasaurus hoffmannii of Maastricht): a long, conical,
crocodile-like skull with a blunt overhanging snout tip, nostrils set far back on top of the snout, a big eye under a
heavy brow; big conical, slightly recurved teeth in both jaws and a second double row on the palate (the pterygoid
teeth that walk prey down the throat); the lower jaw hinged twice (the double-hinged jaw); a short thick neck; a deep,
barrel-chested, streamlined body with a low ridge of scutes down the back (the film's look); four paddle flippers,
the front pair bigger; a long, deep, laterally flattened tail that bends down into a crescent fluke (the hypocercal
tail fin of the fossils), the lower lobe the bigger one."""
import math
import random

PARTS, BYNAME = [], {}
rng = random.Random(7712093)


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


def taper(p, widths, lens, mat, sign=1, depth_scale=1.0):
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd * depth_scale))
        if sign > 0:
            cube(p, -wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, -wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1


def tooth(parent, name, pivot, length, up=False, rake=0.0, splay=0.0, width=1.0):
    """Big conical tooth, a little recurved (raked back)."""
    t = part(name, parent, pivot, (rake, 0, splay), region="tooth")
    widths = [width, width * 0.75, width * 0.5, 0.25] if length >= 2.5 else [width * 0.75, width * 0.5, 0.25]
    fr = [0.34, 0.28, 0.22, 0.16][:len(widths)]
    taper(t, [max(0.25, q(wd)) for wd in widths], [max(0.5, q(length * f)) for f in fr], "tooth",
          sign=-1 if up else 1)


def scute(parent, name, pivot, rot, base, height, group):
    """Low bony keel scute (two steps) growing up (-y) from its pivot, longer than wide."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    b2 = max(0.25, q(base * 0.5))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.5))
    cube(s, -base / 2, -h1, -base * 0.9, base, h1 + 0.25, base * 1.8, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -base * 0.6, b2, h2, base * 1.2, "scute")
    return s


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== trunk (hitbox 2.8 x 2.4 blocks: 28 x 24 units)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -12, 0), field=True, region="body")
# a fusiform barrel: deepest over the chest, tapering into the tail
bevel(body, -9.0, -9.5, -33.0, 18, 19.5, 15)        # shoulders / chest front
bevel(body, -10.5, -11.0, -21.0, 21, 23, 26)       # chest (the deepest part)
bevel(body, -10.0, -10.5, 2.0, 20, 21.5, 16)       # belly
bevel(body, -8.75, -9.5, 15.5, 17.5, 19, 13)       # loins
bevel(body, -7.5, -8.5, 25.0, 15, 16.5, 10)        # hips (into the tail)
bevel(body, -6.5, -12.25, -28.0, 13, 4, 50)        # the muscle ridge along the back
rib = part("ribcage", "body", (0, 6, -12), field=True, region="body")
bevel(rib, -9.25, 0.5, -14.0, 18.5, 6.5, 30)       # the deep chest / belly underneath (breathes)

# ============================================================== neck & throat (short and thick)
neck = part("neck", "body", (0, -1.0, -32.0), (0.02, 0, 0), field=True, region="neck")
bevel(neck, -8.25, -8.25, -11.5, 16.5, 17.25, 13)
throat = part("throat", "neck", (0, 5.5, -6.0), field=True, region="neck")
bevel(throat, -6.5, -1.5, -9.0, 13, 5.25, 13)      # the gular pouch (it swells as it gulps)

# ============================================================== head (the long conical skull)
head = part("head", "neck", (0, -1.0, -10.5), (0.03, 0, 0), field=True, region="head")
bevel(head, -7.5, -7.0, -11.0, 15, 10.5, 12)                                   # cranium
bevel(head, -6.5, -6.5, -17.5, 13, 10.0, 7.5, faces_full={"bottom": "mouth"})    # rear of the snout
bevel(head, -5.5, -5.75, -23.5, 11, 9.25, 7, faces_full={"bottom": "mouth"})     # snout
bevel(head, -4.5, -5.0, -28.5, 9, 8.5, 5.5, faces_full={"bottom": "mouth"})      # front of the snout
bevel(head, -3.25, -4.0, -32.0, 6.5, 7.25, 4.0, faces_full={"bottom": "mouth"})  # the blunt, overhanging tip
cube(head, -1.5, -6.25, -27.5, 3.0, 1.0, 21.5)                                 # the ridge along the top of the snout
cube(head, -5.0, -8.0, -11.0, 10.0, 1.25, 9.5)                                  # skull roof
for sx in (-1, 1):
    cube(head, side(sx, 8.25, 1.75), -6.75, -10.25, 1.75, 1.75, 6.5)           # heavy brow over the eye
    cube(head, side(sx, 7.75, 1.0), -2.0, -10.5, 1.0, 4.25, 8.5)               # cheek / jugal
    cube(head, side(sx, 7.75, 0.5), -4.75, -8.75, 0.5, 2.75, 3.25, "eye")       # the eye
    cube(head, side(sx, 8.0, 1.0), -2.25, -9.0, 1.0, 0.75, 3.75)               # lower eyelid
    cube(head, side(sx, 6.75, 0.5), 1.5, -17.0, 0.5, 2.0, 6.0)                 # upper jaw line (the teeth hang outside the lower jaw)
    cube(head, side(sx, 5.75, 0.5), 1.25, -23.25, 0.5, 2.0, 6.0)
    n = part(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 1.75, -6.0, -19.5), field=True, region="head")
    cube(n, -0.5, -0.25, -1.5, 1.0, 0.75, 3.0, "nostril")                       # nostrils far back on the snout
    lid = part(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 6.5, -4.875, -7.125), field=True, region="head")
    cube(lid, -0.5, 0, -1.875, 1.0, 2.75, 3.75, "lid")                          # hidden in the skull; slides out over the eye
# the scutes along the back of the skull (the film's crest)
oi = 0
for k, zz in enumerate((-9.5, -6.5, -3.5, -0.5)):
    scute("head", f"spike{oi}", (0, -8.0, zz), (-0.15, 0, 0), 1.75, 1.25 + 0.25 * k, "neck"); oi += 1

# ---- the lower jaw: hinged at the quadrate (jaw) and again half way along (jawFront: the double hinge)
jaw = part("jaw", "head", (0, 3.25, -2.5), (0.0, 0, 0), field=True, region="head")
bevel(jaw, -5.75, 0.0, -12.0, 11.5, 6.0, 13.5, faces_full={"top": "mouth"})     # rear of the jaw (narrower than the skull)
bevel(jaw, -7.0, 0.75, -4.0, 14, 5.25, 5.5)                                     # jaw muscles at the hinge
cube(jaw, -5.0, -0.25, -12.5, 10.0, 1.0, 11.0, "mouth")                         # (the floor of the mouth)
tongue = part("tongue", "jaw", (0, 0.0, -1.5), field=True, region="head")
cube(tongue, -2.5, -0.75, -10.0, 5.0, 1.0, 10.0, "tongue")
jawF = part("jawFront", "jaw", (0, 0.5, -11.5), field=True, region="head")
bevel(jawF, -4.5, -0.5, -14.0, 9.0, 5.0, 14.25, faces_full={"top": "mouth"})
bevel(jawF, -3.0, 0.0, -17.5, 6.0, 4.25, 4.0)                                   # chin
cube(jawF, -4.0, -0.75, -13.5, 8.0, 0.75, 13.0, "mouth")
ti = 0
# upper teeth: big conical teeth along the jaw line, the longest in the middle of the snout
UPPER = [(-30.5, 2.75), (-28.5, 3.25), (-26.5, 3.75), (-24.5, 4.0), (-22.5, 4.25), (-20.5, 4.25), (-18.5, 4.0),
         (-16.5, 3.5), (-14.5, 3.0), (-12.5, 2.5)]
for sx in (-1, 1):
    for zz, ln in UPPER:
        half = 2.75 if zz < -28.0 else 3.75 if zz < -23.0 else 4.75 if zz < -17.0 else 5.75
        tooth("head", f"toothU{ti}", (sx * half, 3.0, zz), ln, rake=0.16, splay=sx * 0.08); ti += 1
for xx in (-1.0, 1.0):                                                      # premaxillary pair at the tip
    tooth("head", f"toothU{ti}", (xx, 3.0, -31.25), 2.75, rake=0.3); ti += 1
# the pterygoid teeth: a second double row on the palate, inside the mouth
for sx in (-1, 1):
    for k in range(5):
        tooth("head", f"toothP{ti}", (sx * 2.0, 3.25, -14.5 + k * 2.0), 1.75 - 0.1 * k, rake=0.35, width=0.75); ti += 1
# lower teeth: on the front half (jawFront) and the rear half (jaw); they close inside the upper jaw
for sx in (-1, 1):
    for k, (zz, ln) in enumerate(((-15.5, 2.75), (-13.5, 3.25), (-11.5, 3.5), (-9.5, 3.75), (-7.5, 3.75), (-5.5, 3.5), (-3.5, 3.25), (-1.5, 3.0))):
        tooth("jawFront", f"toothL{ti}", (sx * (2.25 if k < 2 else 3.0 if k < 5 else 3.5), -0.25, zz), ln, up=True, rake=-0.16, splay=-sx * 0.05); ti += 1
    for zz, ln in ((-11.0, 3.0), (-9.0, 2.75), (-7.0, 2.25)):
        tooth("jaw", f"toothL{ti}", (sx * 4.5, -0.25, zz), ln, up=True, rake=-0.12, splay=-sx * 0.05); ti += 1

# ============================================================== flippers (paddles: the front pair bigger)
def flipper(nm, sx, pivot, rot, arm_len, blade_len, blade_w, scale=1.0):
    a = part(nm, "body", pivot, rot, field=True, region="arm")
    L, W = q(arm_len * scale), q(blade_w * scale)
    cube(a, side(sx, L, L), -1.75 * scale, -3.0 * scale, L, 3.5 * scale, 6.5 * scale)          # the arm, short and thick
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.5), (0, -sx * 0.3, 0), field=True, region="arm")
    B = q(blade_len * scale)
    cube(t, side(sx, B * 0.55, B * 0.55), -1.0 * scale, -W * 0.5, B * 0.55, 2.0 * scale, W)        # the paddle
    cube(t, side(sx, B * 0.85, B * 0.3), -0.75 * scale, -W * 0.42, B * 0.3, 1.5 * scale, W * 0.8)
    cube(t, side(sx, B, B * 0.15), -0.5 * scale, -W * 0.3, B * 0.15, 1.0 * scale, W * 0.55)       # rounded tip
    cube(t, side(sx, B * 0.7, B * 0.7), -0.5 * scale, W * 0.5 - 0.25, B * 0.7, 1.0 * scale, 2.0 * scale)  # trailing edge
    for k in range(3):                                                     # the long finger bones under the skin
        cube(t, side(sx, B * 0.9, B * 0.75), -1.25 * scale, (-W * 0.3 + k * W * 0.28), B * 0.75, 0.5, 0.75)
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    flipper(f"{nm}Flipper", sx, (sx * 8.5, 7.5, -22.0), (0.0, -sx * 0.5, sx * 0.4), 7.0, 21.0, 12.0)
    flipper(f"{nm}HindFlipper", sx, (sx * 7.0, 7.0, 21.0), (0.0, -sx * 0.65, sx * 0.35), 5.5, 15.0, 9.0)

# ============================================================== tail (8 segments: long, deep and flattened side to side)
TAIL_W = [14.5, 13.0, 11.25, 9.75, 8.25, 7.0, 5.75, 4.5]
TAIL_H = [16.0, 15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 8.75]
TAIL_L = [11.5, 11.5, 11.0, 11.0, 10.5, 10.5, 10.0, 9.5]
TAIL_R = [0.0, 0.0, 0.0, 0.0, -0.02, -0.04, -0.07, -0.12]          # the end bends down into the fluke
prev, pv = "body", (0, -0.5, 33.0)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i >= 3:            # a keel above and below: the deep, flat swimming tail
        keel = q(1.25 + 0.35 * (i - 3))
        cube(t, -0.75, -TAIL_H[i] / 2 - keel + 0.5, 0.5, 1.5, keel, TAIL_L[i] - 0.5)
        cube(t, -0.75, TAIL_H[i] / 2 - 0.5, 0.5, 1.5, keel * 0.8, TAIL_L[i] - 0.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ---- the crescent fluke on the last segment: a big lower lobe, a smaller upper one
fl = part("flukeLower", "tail8", (0, 1.5, 8.0), (-0.95, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((7.0, 7.0), (6.5, 5.5), (5.5, 3.75), (4.5, 2.0))):
    z0 = sum((7.0, 6.5, 5.5, 4.5)[:k]) - k * 0.5
    cube(fl, -0.75 + 0.125 * k, -hh / 2 + k * 0.6, z0, 1.5 - 0.25 * k, hh, ln + 0.5)
fu = part("flukeUpper", "tail8", (0, -1.5, 8.0), (0.75, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((5.5, 5.0), (4.5, 3.5), (3.5, 1.75))):
    z0 = sum((5.5, 4.5, 3.5)[:k]) - k * 0.5
    cube(fu, -0.625 + 0.125 * k, -hh / 2 - k * 0.5, z0, 1.25 - 0.25 * k, hh, ln + 0.5)

# ============================================================== the ridge of scutes down the back and the tail
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out


for zz in frange(-29.0, 31.0, 4.0):
    top = -12.25 if zz < 22.0 else -8.5
    hh = 1.75 + 0.75 * math.sin(math.pi * (zz + 29.0) / 60.0)
    scute("body", f"spike{oi}", (0, top + 0.25, zz + rng.uniform(-0.2, 0.2)), (-0.12 + rng.uniform(-0.05, 0.05), 0, 0),
          q(2.0), q(hh), "back"); oi += 1
for i in range(3):
    nm = f"tail{i + 1}"
    for zz in frange(2.0, TAIL_L[i] - 2.0, 4.0):
        scute(nm, f"spike{oi}", (0, -TAIL_H[i] / 2 + 0.25, zz), (-0.1, 0, 0), q(1.75 - 0.25 * i), q(1.75 - 0.3 * i), "tail"); oi += 1

EYES = [(sx * 7.5, -3.125, -7.125) for sx in (-1, 1)]
print("teeth", ti, "scutes", oi)
