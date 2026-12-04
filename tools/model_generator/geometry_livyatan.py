"""Livyatan melvillei - geometry on the shared SWIMMER rig (MarineModel.java.tpl; geometry_mosasaurus.py documents the
rig). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.6 here: one
block = 10 units). Sizes are multiples of 0.25 so the 4x HD texture maps to whole pixels.

A WHALE on the swimmer rig (a mammal: it swims by beating its tail up and down - LivyatanPoser turns the rig's
side-to-side wave into the cetacean's vertical stroke - and the tail fin is a pair of horizontal flukes):
  body                 the trunk: a deep, rounded barrel; ribcage = the belly (it heaves with each breath)
  neck                 no neck to see: the short, thick join of the head to the trunk; throat = the grooved throat
  head                 the great head (~20 % of the body: the skull alone was 3 m): the high, rounded forehead over the
                       supracranial basin (the spermaceti organ that ran the length of the snout - the "battering ram"),
                       a short, broad, robust snout, the small eye low behind the corner of the mouth; ONE blowhole on
                       top at the front, offset to the left as in the sperm whale (nostrilL; nostrilR is empty)
  jaw                  the massive lower jaw, as long as the snout; jawFront is empty (one hinge, as in any mammal)
  teeth                the largest biting teeth of any animal: ~36 cm, in BOTH jaws (the sperm whale has none above),
                       9 a side above and 10 a side below - the uppers outside the lower jaw, the lowers rising inside
                       the upper, interlocking when the jaws close (they sheared past each other: grip and tear)
  leftFlipper ...      the small, paddle-shaped pectoral flippers; leftHindFlipper ... are empty (no hind limbs)
  tail1 .. tail8       the tail stock, flattened side to side toward the flukes, a keel under its rear half; the low
                       dorsal hump on tail2 and the row of knuckles behind it down the back (the sperm whale's)
  flukeUpper/Lower     the LEFT and the RIGHT fluke: horizontal, wide, swept back, notched in the middle
After the reconstructions of Lambert et al. 2010 (Nature) and C. Letenneur: ~16 blocks from snout to fluke notch (the
holotype's 13.5-17.5 m; Mosasaurus in this mod is 19 film-scaled blocks but far slimmer)."""
import random

PARTS, BYNAME = [], {}
rng = random.Random(9101716)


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


ORIGIN = {}


def bpart(name, parent, bpivot, rot=(0, 0, 0), field=False, region=None, group=None):
    """A part whose pivot is given in body coordinates (no rest rotation on the chains that use it)."""
    po = ORIGIN[parent]
    p = part(name, parent, tuple(q(a - b) for a, b in zip(bpivot, po)), rot, field, region, group)
    ORIGIN[name] = tuple(bpivot)
    return p


def bc(p, x, y, z, w, h, d, mat="skin", faces=None, round_=False, faces_full=None):
    """A cube (or a rounded box) given in body coordinates, in part p."""
    o = ORIGIN[p["name"]]
    if round_:
        bevel(p, x - o[0], y - o[1], z - o[2], w, h, d, mat, faces_full=faces_full, faces=faces)
    else:
        cube(p, x - o[0], y - o[1], z - o[2], w, h, d, mat, faces)


def taper(p, widths, lens, mat, sign=1):
    y = 0.0
    for wd, ln in zip(widths, lens):
        dd = max(0.25, q(wd))
        if sign > 0:
            cube(p, -wd / 2, y, -dd / 2, wd, ln, dd, mat)
        else:
            cube(p, -wd / 2, -y - ln, -dd / 2, wd, ln, dd, mat)
        y += ln - 0.1


def tooth(parent, name, bpivot, length, up=False, rake=0.0, splay=0.0, width=1.75):
    """A huge conical tooth (thick at the root, a blunt, slightly recurved point)."""
    t = bpart(name, parent, bpivot, (rake, 0, splay), region="tooth")
    widths = [width, width * 0.8, width * 0.6, width * 0.35]
    fr = [0.32, 0.28, 0.24, 0.16]
    taper(t, [max(0.25, q(wd)) for wd in widths], [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1)


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== trunk (hitbox 3.2 x 3.2 blocks: 32 x 32 units)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -16, 0), field=True, region="body")
ORIGIN["body"] = (0.0, 0.0, 0.0)
# a deep, rounded barrel, deepest just behind the flippers, narrowing into the tail stock
bc(body, -14.0, -15.0, -36.0, 28, 29.5, 16, round_=True)       # shoulders (behind the head)
bc(body, -15.0, -16.0, -22.0, 30, 32, 24, round_=True)         # chest (the deepest part)
bc(body, -14.5, -15.5, 0.0, 29, 31, 18, round_=True)           # belly
bc(body, -13.0, -14.25, 16.0, 26, 28.5, 18.5, round_=True)     # loins (into the tail stock)
rib = bpart("ribcage", "body", (0, 10.0, -6.0), field=True, region="body")
bc(rib, -12.0, 9.0, -24.0, 24, 7.0, 38, round_=True)          # the belly underneath (it heaves as it breathes)

# ============================================================== the join of the head (no neck to see) & the throat
neck = bpart("neck", "body", (0, -1.0, -35.0), field=True, region="neck")
bc(neck, -13.5, -14.5, -42.0, 27, 26.5, 8.5, round_=True)
throat = bpart("throat", "neck", (0, 9.0, -40.0), field=True, region="neck")
bc(throat, -10.5, 8.5, -47.0, 21, 6.0, 10.5, round_=True)       # the grooved throat behind the jaw

# ============================================================== the great head
head = bpart("head", "neck", (0, -1.0, -41.0), field=True, region="head")
# the cranium and the high forehead (the supracranial basin, the spermaceti organ in it), rounded in front
bc(head, -13.0, -14.75, -58.0, 26, 20.75, 19, round_=True, faces_full={"bottom": "mouth"})
bc(head, -12.0, -13.25, -66.0, 24, 19.25, 10, round_=True, faces_full={"bottom": "mouth"})   # the forehead, over the snout
bc(head, -10.0, -10.75, -71.0, 20, 16.0, 6.5, round_=True, faces_full={"bottom": "mouth"})   # the blunt, rounded front
bc(head, -7.5, -7.5, -72.75, 15, 12.0, 2.5, round_=True, faces_full={"bottom": "mouth"})     # its rounded tip
# the short, broad, robust snout under the case (the upper jaw, the teeth along its edge)
bc(head, -10.25, 1.5, -71.5, 20.5, 4.5, 26, round_=True, faces_full={"bottom": "mouth"})
for sx in (-1, 1):
    # the lip line along the upper jaw, and the bulge of the great temporal muscle behind the eye
    bc(head, side(sx, 10.75, 0.75), 3.0, -66.0, 0.75, 2.75, 18.0)
    bc(head, side(sx, 13.5, 1.0), -10.0, -54.0, 1.0, 9.0, 11.0)
    bc(head, side(sx, 13.25, 0.5), -0.5, -50.75, 0.5, 2.0, 2.75, "eye")           # the small eye, low on the head
    bc(head, side(sx, 13.5, 0.75), -1.75, -51.25, 0.75, 0.75, 3.75)                # the brow fold over it
    bc(head, side(sx, 13.5, 0.75), 1.5, -51.25, 0.75, 0.75, 3.75)                  # and the fold under it
    lid = bpart(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 12.0, -0.5, -49.375), field=True, region="head")
    bc(lid, sx * 12.0 - 0.5, -0.75, -51.0, 1.0, 2.5, 3.25, "lid")                 # hidden in the head; slides out over the eye
# ONE blowhole: on top at the front of the head, offset to the left (the sperm whale's S-shaped slit)
bl = bpart("nostrilL", "head", (5.0, -13.75, -64.0), field=True, region="head")
bc(bl, 3.5, -13.5, -65.5, 1.5, 0.5, 2.0, "nostril")
bc(bl, 4.75, -13.5, -63.75, 1.5, 0.5, 2.0, "nostril")
bc(bl, 5.75, -13.5, -62.0, 1.25, 0.5, 1.5, "nostril")
bpart("nostrilR", "head", (-5.0, -13.75, -64.0), field=True, region="head")                   # (one blowhole: empty)

# ---- the massive lower jaw (one hinge), and the tongue
jaw = bpart("jaw", "head", (0, 6.0, -47.0), field=True, region="head")
bc(jaw, -10.5, 6.0, -60.0, 21, 8.5, 18.5, round_=True, faces_full={"top": "mouth"})    # the rear of the jaw (the hinge, the muscle)
bc(jaw, -8.0, 6.25, -72.0, 16, 7.0, 14, round_=True, faces_full={"top": "mouth"})   # the long, robust front of the jaw
bc(jaw, -6.25, 6.75, -73.25, 12.5, 5.5, 2.5, round_=True)                                  # the chin
bc(jaw, -7.0, 6.0, -71.0, 14, 0.75, 21, "mouth")                                       # the floor of the mouth
tongue = bpart("tongue", "jaw", (0, 6.0, -50.0), field=True, region="head")
bc(tongue, -4.5, 5.25, -64.0, 9.0, 1.25, 14, "tongue")
bpart("jawFront", "jaw", (0, 6.5, -62.0), field=True, region="head")                   # (one hinge: empty)

# ---- the teeth: uppers hang just outside the lower jaw; lowers rise inside the upper jaw, between the uppers
ti = 0
UP = [(-70.0, 2.75), (-67.5, 3.5), (-65.0, 4.0), (-62.5, 4.25), (-60.0, 4.25), (-57.5, 4.0), (-55.0, 3.5), (-52.5, 3.0), (-50.0, 2.5)]
LOW = [(-71.25, 2.5), (-68.75, 3.25), (-66.25, 3.75), (-63.75, 4.25), (-61.25, 4.5), (-58.75, 4.25), (-56.25, 3.75),
       (-53.75, 3.25), (-51.25, 2.75), (-49.0, 2.25)]
for sx in (-1, 1):
    for k, (zz, ln) in enumerate(UP):
        xx = 9.0 if zz < -66.0 else 9.25 if zz < -61.0 else 11.5
        tooth("head", f"toothU{ti}", (sx * xx, 6.0, zz), ln, rake=0.1, splay=sx * 0.1, width=1.75 if ln > 3.0 else 1.5); ti += 1
    for k, (zz, ln) in enumerate(LOW):
        xx = 6.0 if zz < -66.0 else 6.75 if zz < -58.0 else 8.5
        tooth("jaw", f"toothL{ti}", (sx * xx, 6.25, zz), ln, up=True, rake=-0.1, splay=-sx * 0.06, width=1.75 if ln > 3.0 else 1.5); ti += 1


# ============================================================== the pectoral flippers (small paddles)
def flipper(nm, sx, bpivot, rot, arm_len, blade_len, blade_w):
    a = bpart(nm, "body", bpivot, rot, field=True, region="arm")
    L, W = q(arm_len), q(blade_w)
    cube(a, side(sx, L, L), -1.75, -3.0, L, 3.5, 6.5)                                  # the short, thick arm
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.25), (0, -sx * 0.25, 0), field=True, region="arm")
    B = q(blade_len)
    cube(t, side(sx, B * 0.55, B * 0.55), -1.0, -W * 0.5, B * 0.55, 2.0, W)            # the paddle
    cube(t, side(sx, B * 0.85, B * 0.3), -0.75, -W * 0.42, B * 0.3, 1.5, W * 0.84)
    cube(t, side(sx, B, B * 0.15), -0.5, -W * 0.3, B * 0.15, 1.0, W * 0.6)             # the rounded tip
    for k in range(3):                                                                # the finger bones under the skin
        cube(t, side(sx, B * 0.9, B * 0.75), -1.25, (-W * 0.32 + k * W * 0.3), B * 0.75, 0.5, 0.75)
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    flipper(f"{nm}Flipper", sx, (sx * 13.0, 10.5, -27.0), (0.0, -sx * 0.45, sx * 0.55), 4.0, 15.0, 7.5)
    # no hind limbs: the rig's pelvic flippers stay empty (only a vestigial pelvis inside the body)
    bpart(f"{nm}HindFlipper", "body", (sx * 8.0, 12.0, 22.0), field=True, region="arm")
    part(f"{nm}HindFlipperTip", f"{nm}HindFlipper", (0, 0, 0), field=True, region="arm")

# ============================================================== tail stock (8 segments), flattened toward the flukes
TAIL_W = [24.0, 21.0, 18.0, 15.0, 12.0, 9.5, 7.5, 6.0]
TAIL_H = [26.0, 24.0, 21.5, 19.0, 16.5, 14.0, 11.5, 9.0]
TAIL_L = [8.5, 8.0, 7.5, 7.0, 6.75, 6.25, 5.75, 5.25]
prev, pv = "body", (0, -1.0, 33.5)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (0, 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.25, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.5)
    if i >= 4:             # the keel under the rear of the tail stock
        keel = q(1.5 + 0.5 * (i - 4))
        cube(t, -1.0, TAIL_H[i] / 2 - 0.5, 0.0, 2.0, keel, TAIL_L[i])
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
# the low dorsal hump (on tail2) and the knuckles behind it down the back of the tail stock (tail3 .. tail6)
t2 = BYNAME["tail2"]
cube(t2, -3.5, -TAIL_H[1] / 2 - 1.5, -0.5, 7.0, 2.0, 8.0)
cube(t2, -2.25, -TAIL_H[1] / 2 - 2.75, 0.75, 4.5, 1.5, 5.5)
cube(t2, -1.25, -TAIL_H[1] / 2 - 3.5, 2.0, 2.5, 1.0, 3.0)
for i in range(2, 6):
    t = BYNAME[f"tail{i + 1}"]
    for zz in (1.0, TAIL_L[i] * 0.55):
        cube(t, -1.25, -TAIL_H[i] / 2 - 0.75, zz, 2.5, 1.25, 1.75)

# ---- the flukes: horizontal, wide and swept back, the left one on flukeUpper and the right on flukeLower
for nm, sx in (("flukeUpper", 1), ("flukeLower", -1)):
    f = part(nm, "tail8", (0, 0.0, 4.25), (0, 0, 0), field=True, region="tail")
    # spanwise strips from the root out to the pointed tip, each swept further back, the chord shrinking
    # (x from, width, leading edge z, trailing edge z, thickness): the leading edge sweeps back to the pointed tip, the
    # trailing edge runs nearly straight across, dipping in at the middle (the median notch)
    STRIPS = [(0.0, 4.0, -2.0, 6.0, 2.0), (4.0, 4.0, -0.5, 9.5, 1.75), (8.0, 4.0, 1.5, 10.5, 1.5),
              (12.0, 4.0, 3.5, 11.0, 1.25), (16.0, 3.5, 5.75, 11.0, 1.0), (19.5, 3.0, 8.0, 11.25, 0.75)]
    for x0, wd, lead, trail, th in STRIPS:
        cube(f, side(sx, x0 + wd, wd), -th / 2, lead, wd, th, trail - lead)
    cube(f, side(sx, 3.0, 3.0), -1.25, -2.0, 3.0, 2.5, 4.5)                    # the thick root of the fluke
    # the median notch: the trailing edge dips in at the middle (nothing behind the root strip's inner edge)

# the eye centres, head-local (for the dark ring painted round them)
EYES = [(sx * 13.0, -0.5 - ORIGIN["head"][1], -49.375 - ORIGIN["head"][2]) for sx in (-1, 1)]
print("teeth", ti, "parts", len(PARTS))
