"""Ichthyosaurus communis - the "fish lizard" of the Early Jurassic seas (Hettangian-Sinemurian, ~201-191 million years
ago: the Blue Lias of Lyme Regis and Somerset; the first complete skeletons were found by Joseph and Mary Anning,
1811-1812) - geometry on the shared SWIMMER rig (MarineModel.java.tpl; geometry_mosasaurus.py documents the rig).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 0.62 here: ~4.3
blocks long - the real animal ~2-3.3 m; a little bigger so it can carry a rider). Sizes are multiples of 0.25.

The ichthyosaur is the dolphin's double, 150 million years earlier (convergent evolution):
  body                 a deep, fusiform, dolphin-shaped trunk (the soft-tissue outlines of Stenopterygius); a fleshy
                       triangular DORSAL FIN on the back (no bones in it - only the skin fossils show it)
  neck                 no neck to see: the head joins the trunk directly
  head                 a long, slender, pointed ROSTRUM lined with many small conical teeth (fish and squid), and the
                       HUGE EYE (the largest of any vertebrate for its size in its relatives - a ring of bony plates,
                       the sclerotic ring, round it): it hunted deep and in the dark
  flippers             the front pair big and paddle-shaped, the hind pair small
  tail1 .. tail8       the tail stock, the spine bending DOWN into the lower lobe of a big, crescent (lunate) tail fin
  saddle               the riding saddle (shown only when saddled: the renderer) - packed last on the UV sheet"""
import random

PARTS, BYNAME = [], {}
rng = random.Random(18111812)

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


def peg(parent, name, pivot, length, up=False, rake=0.0):
    """A small conical tooth."""
    t = part(name, parent, pivot, (rake, 0, 0), region="tooth")
    l1, l2 = max(0.5, q(length * 0.6)), max(0.25, q(length * 0.45))
    if up:
        cube(t, -0.25, -l1, -0.25, 0.5, l1, 0.5, "tooth")
        cube(t, -0.125, -l1 - l2 + 0.1, -0.125, 0.25, l2, 0.25, "tooth")
    else:
        cube(t, -0.25, 0, -0.25, 0.5, l1, 0.5, "tooth")
        cube(t, -0.125, l1 - 0.1, -0.125, 0.25, l2, 0.25, "tooth")


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== trunk: deep and fusiform (hitbox ~20 units deep)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -10.5, 0), field=True, region="body")
bevel(body, -7.0, -8.0, -21.0, 14, 15.5, 9)         # shoulders
bevel(body, -8.5, -9.5, -13.0, 17, 19.0, 15)        # chest: the deepest
bevel(body, -8.0, -9.0, 1.5, 16, 17.5, 10)          # belly
bevel(body, -6.5, -7.5, 11.0, 13, 14.5, 8)          # loins
bevel(body, -5.0, -6.0, 18.5, 10, 11.5, 6)          # into the tail stock
rib = part("ribcage", "body", (0, 6.5, -4), field=True, region="body")
bevel(rib, -7.0, 0.0, -10.0, 14, 4.0, 20)           # the pale belly (breathes)
# the fleshy dorsal fin: a swept-back triangle on the back (no bones)
for k, (z0, ln, hh) in enumerate(((0.0, 9.0, 2.0), (1.5, 7.0, 2.0), (3.0, 5.0, 2.0), (4.5, 3.0, 1.75))):
    cube(body, -0.75 + 0.125 * k, -9.0 - 2.0 * (k + 1) + 0.25, z0, 1.5 - 0.25 * k, hh + 0.25, ln)

# ============================================================== neck & throat: the head joins the trunk directly
neck = part("neck", "body", (0, -1.0, -20.5), field=True, region="neck")
bevel(neck, -6.0, -6.5, -5.5, 12, 13, 6.5)
throat = part("throat", "neck", (0, 4.0, -3.0), field=True, region="neck")
bevel(throat, -4.0, -1.0, -6.0, 8, 3.5, 7.0)

# ============================================================== head: the huge eye, the long toothed rostrum
head = part("head", "neck", (0, -0.5, -5.0), (0.02, 0, 0), field=True, region="head")
FM = {"bottom": "mouth"}
bevel(head, -5.5, -5.5, -9.0, 11, 10.0, 10)                         # the cranium (the eyes take most of its sides)
bevel(head, -3.5, -3.75, -13.5, 7.0, 6.5, 5.0, faces_full=FM)      # the rostrum's root
bevel(head, -2.25, -2.5, -20.0, 4.5, 4.25, 7.0, faces_full=FM)     # the long rostrum ...
cube(head, -1.5, -1.75, -27.0, 3.0, 3.0, 7.25, "skin", FM)         # ... slender ...
cube(head, -1.0, -1.25, -31.0, 2.0, 2.25, 4.25, "skin", FM)        # ... to a fine point
cube(head, -0.5, -4.0, -16.0, 1.0, 0.75, 7.0)                      # the ridge down the top of the rostrum
EYE_X, EYE_Y, EYE_Z = 5.5, -1.75, -5.5
# (build.py: the huge eye's face is 4.5 x 4.0 - the iris is painted to fill it, a big round pupil, inside the ring)
EYE_PAINT = dict(face=(4.5, 4.0), pupil="round")
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    cube(head, side(sx, 6.0, 0.5), -3.75, -7.75, 0.5, 4.0, 4.5, "eye")         # the HUGE eye
    # the sclerotic ring: bony plates round the eye
    cube(head, side(sx, 6.25, 0.75), -4.75, -8.25, 0.75, 1.0, 5.5, "scute")
    cube(head, side(sx, 6.25, 0.75), 0.25, -8.25, 0.75, 1.0, 5.5, "scute")
    cube(head, side(sx, 6.25, 0.75), -3.75, -8.75, 0.75, 4.0, 1.0, "scute")
    cube(head, side(sx, 6.25, 0.75), -3.75, -3.25, 0.75, 4.0, 1.0, "scute")
    cube(head, side(sx, 3.25, 0.5), 1.5, -13.0, 0.5, 0.75, 4.5, "lip")
    cube(head, side(sx, 2.0, 0.5), 1.0, -20.0, 0.5, 0.75, 7.0, "lip")
    n = part(f"nostril{LR}", "head", (sx * 2.25, -3.0, -11.5), field=True, region="head")
    cube(n, -0.25, -0.25, -1.0, 0.5, 0.5, 2.0, "nostril")              # the nostrils just in front of the eyes
    lid = part(f"eyelid{LR}", "head", (sx * 4.75, -3.875, -5.5), field=True, region="head")
    cube(lid, -0.5, 0, -2.25, 1.0, 4.0, 4.5, "lid")                      # hidden in the skull; slides out over the eye

jaw = part("jaw", "head", (0, 2.75, -2.0), field=True, region="head")
FT = {"top": "mouth"}
bevel(jaw, -4.5, 0.0, -9.0, 9.0, 3.0, 9.5, faces_full=FT)
cube(jaw, -3.0, 0.25, -14.0, 6.0, 2.25, 5.25, "skin", FT)
cube(jaw, -3.0, -0.25, -14.0, 6.0, 0.5, 13.0, "mouth")
tongue = part("tongue", "jaw", (0, 0.0, -1.0), field=True, region="head")
cube(tongue, -1.5, -0.5, -10.0, 3.0, 0.75, 9.0, "tongue")
jawF = part("jawFront", "jaw", (0, 0.25, -13.5), field=True, region="head")
cube(jawF, -1.75, -0.25, -8.0, 3.5, 2.0, 8.25, "skin", FT)
cube(jawF, -1.25, 0.0, -14.5, 2.5, 1.5, 6.75, "skin", FT)
cube(jawF, -1.25, -0.5, -14.0, 2.5, 0.5, 13.5, "mouth")
ti = 0
for sx in (-1, 1):            # many small conical teeth all along the rostrum and the lower jaw
    for k in range(9):
        zz = -29.0 + k * 2.0
        hx = 0.75 if zz < -24 else 1.25 if zz < -18 else 1.75
        peg("head", f"toothU{ti}", (sx * hx, 1.0 if zz < -24 else 1.5, zz), 1.25, rake=0.2); ti += 1
    for k in range(6):
        zz = -13.5 + k * 2.0
        peg("jawFront", f"toothL{ti}", (sx * (0.75 if zz < -9 else 1.25), -0.25, zz), 1.0, up=True, rake=-0.2); ti += 1


# ============================================================== flippers: big front paddles, small hind ones
def flipper(nm, sx, pivot, rot, arm_len, blade_len, blade_w):
    a = part(nm, "body", pivot, rot, field=True, region="arm")
    L, W = q(arm_len), q(blade_w)
    cube(a, side(sx, L, L), -1.0, -2.25, L, 2.0, 4.5)
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.5), (0, -sx * 0.4, 0), field=True, region="arm")
    B = q(blade_len)
    cube(t, side(sx, B * 0.5, B * 0.5), -0.75, -W * 0.5, B * 0.5, 1.5, W)
    cube(t, side(sx, B * 0.8, B * 0.3), -0.5, -W * 0.4, B * 0.3, 1.25, W * 0.75)
    cube(t, side(sx, B, B * 0.2), -0.25, -W * 0.28, B * 0.2, 0.75, W * 0.45)
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    flipper(f"{nm}Flipper", sx, (sx * 7.0, 6.5, -13.5), (0.0, -sx * 0.5, sx * 0.45), 3.5, 14.0, 7.0)
    flipper(f"{nm}HindFlipper", sx, (sx * 5.5, 5.5, 10.0), (0.0, -sx * 0.6, sx * 0.4), 2.5, 7.5, 4.0)

# ============================================================== tail: the stock narrows, the spine bends into the lower lobe
TAIL_W = [9.0, 7.5, 6.25, 5.25, 4.25, 3.5, 2.75, 2.25]
TAIL_H = [10.0, 8.75, 7.5, 6.5, 5.5, 4.75, 4.0, 3.25]
TAIL_L = [5.0, 5.0, 4.75, 4.5, 4.25, 4.0, 3.75, 3.5]
TAIL_R = [0.0, 0.0, 0.0, 0.0, 0.0, -0.03, -0.06, -0.1]
prev, pv = "body", (0, -0.5, 23.5)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i >= 4:                                                             # the keels of the flattened stock
        cube(t, -0.5, -TAIL_H[i] / 2 - 0.75, 0.5, 1.0, 1.0, TAIL_L[i] - 0.5)
        cube(t, -0.5, TAIL_H[i] / 2 - 0.25, 0.5, 1.0, 1.0, TAIL_L[i] - 0.5)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
# the big crescent tail fin: two tall, swept-back lobes of almost the same size (the lower one carries the spine)
fl = part("flukeLower", "tail8", (0, 1.0, 2.5), (-1.05, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((4.5, 6.0), (4.0, 4.5), (3.5, 3.0), (2.5, 1.75))):
    z0 = sum((4.5, 4.0, 3.5, 2.5)[:k]) - k * 0.75
    cube(fl, -0.625 + 0.125 * k, -hh / 2 + k * 0.5, z0, 1.25 - 0.25 * k, hh, ln + 0.75)
fu = part("flukeUpper", "tail8", (0, -1.0, 2.5), (0.95, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((4.25, 5.5), (3.75, 4.0), (3.25, 2.75), (2.25, 1.5))):
    z0 = sum((4.25, 3.75, 3.25, 2.25)[:k]) - k * 0.75
    cube(fu, -0.625 + 0.125 * k, -hh / 2 - k * 0.5, z0, 1.25 - 0.25 * k, hh, ln + 0.75)

# ============================================================== the saddle (shown only when saddled: the renderer)
sad = part("saddle", "body", (0, -9.25, -9.0), field=True, region="body")
cube(sad, -4.75, -1.5, -5.0, 9.5, 1.75, 10.0, "saddle")                         # the seat
cube(sad, -3.75, -3.25, -5.5, 7.5, 2.0, 2.0, "saddle")                          # pommel
cube(sad, -4.0, -3.0, 4.0, 8.0, 1.75, 1.75, "saddle")                           # cantle
cube(sad, -0.75, -4.75, -5.75, 1.5, 1.75, 1.5, "buckle")                        # the horn (a handhold)
for sx in (-1, 1):
    cube(sad, side(sx, 5.5, 0.75), -0.75, -4.0, 0.75, 7.5, 8.0, "saddle")       # the flaps down the flanks
    cube(sad, side(sx, 9.25, 0.75), 3.0, -1.0, 0.75, 1.5, 0.75, "strap")
    cube(sad, side(sx, 9.0, 3.5), 6.5, -1.0, 3.5, 0.75, 1.5, "strap")           # the girth strap
    cube(sad, side(sx, 6.25, 1.0), 6.75, -1.25, 1.0, 1.25, 2.0, "buckle")
PACK_LAST = ["saddle"]

EYES = [(sx * (EYE_X + 0.5), EYE_Y, EYE_Z) for sx in (-1, 1)]
# the riding saddle (mount_saddle): a racing saddle - black leather on a red and white blanket
SADDLE = dict(leather=(46, 40, 38), stitch=(210, 200, 180), blanket=(170, 40, 36),
              weave=((226, 222, 214), (40, 44, 70)), strap=(36, 30, 28), buckle=(196, 196, 200))

# ============================================================== skins (the Mosasaurus' recipe keys)
SKINS = {
    # Jet (the fossil skin and melanin of Lindgren et al. 2018: ichthyosaurs were dark - black above, a little paler
    # beneath; Whitby jet is fossil wood found with the Yorkshire ichthyosaurs)
    "jet": dict(base=(48, 50, 56), stripe=(22, 22, 26), belly=(132, 132, 136), accent=(40, 42, 48),
                back=(24, 24, 28), back_amt=0.9, spike_l=(110, 110, 104), spike_d=(30, 30, 30), claw0=(16, 16, 18),
                claw1=(80, 80, 84), ring=(20, 20, 22), iris=((200, 170, 90), (120, 90, 30)), stripe_amt=0.05,
                blotch_amt=0.2, eye_glow=120, scute=(150, 144, 120)),
    # Dolphin: the bottlenose's grey, countershaded to a white belly (Ichthyosaurus in Jurassic World Evolution 2 and
    # ARK are dolphin-grey and blue)
    "dolphin": dict(base=(120, 130, 140), stripe=(66, 74, 84), belly=(232, 234, 234), accent=(100, 110, 120),
                    back=(74, 84, 96), back_amt=0.85, spike_l=(170, 170, 160), spike_d=(60, 66, 74), claw0=(22, 24, 28),
                    claw1=(100, 108, 118), ring=(46, 52, 60), iris=((140, 190, 220), (50, 100, 140)), stripe_amt=0.05,
                    blotch_amt=0.25, eye_glow=110, scute=(190, 186, 170)),
    # Spotted: the Atlantic spotted dolphin's dark back speckled pale, pale flanks speckled dark
    "spotted": dict(base=(96, 108, 122), stripe=(40, 46, 56), belly=(222, 224, 226), accent=(80, 92, 106),
                    back=(52, 60, 74), back_amt=0.8, flecks=((206, 212, 218), 0.22), spike_l=(160, 160, 150),
                    spike_d=(44, 50, 60), claw0=(20, 22, 26), claw1=(96, 104, 114), ring=(36, 42, 50),
                    iris=((214, 196, 120), (130, 104, 40)), stripe_amt=0.1, blotch_amt=0.4, eye_glow=110, scute=(176, 172, 156)),
    # Blue Lias: steel-blue over silver, dark bars across the back like a mackerel (the fish it chased)
    "blue_lias": dict(base=(92, 120, 140), stripe=(34, 50, 66), belly=(220, 228, 232), accent=(74, 102, 124),
                      back=(46, 70, 92), back_amt=0.7, spike_l=(156, 166, 166), spike_d=(36, 52, 66), claw0=(18, 22, 26),
                      claw1=(90, 104, 116), ring=(30, 42, 54), iris=((230, 210, 120), (150, 120, 30)), stripe_amt=0.8,
                      blotch_amt=0.2, dorsal_stripes=True, eye_glow=110, scute=(170, 172, 160)),
    # Sunset: warm red-brown above (a shallow-water hunter's ochre), a peach belly
    "sunset": dict(base=(146, 92, 66), stripe=(70, 40, 30), belly=(236, 206, 176), accent=(124, 76, 54),
                   back=(96, 56, 40), back_amt=0.75, spike_l=(190, 160, 126), spike_d=(66, 40, 30), claw0=(26, 18, 16),
                   claw1=(112, 82, 66), ring=(52, 32, 24), iris=((236, 196, 90), (160, 110, 30)), stripe_amt=0.15,
                   blotch_amt=0.4, eye_glow=110, scute=(196, 170, 136)),
}
print("ichthyosaurus: teeth", ti)
