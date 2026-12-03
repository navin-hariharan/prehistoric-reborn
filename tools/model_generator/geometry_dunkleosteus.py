"""Dunkleosteus - geometry on the shared SWIMMER rig (MarineModel.java.tpl; geometry_mosasaurus.py documents the rig).
Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale, 1.2 here: one
block = 13.3 units). Sizes are multiples of 0.25 so the 4x HD texture maps to whole pixels.

How the fish fills the rig:
  body                 the armoured chest (the thoracic shield: a bony box round the front of the trunk, with the
                       median dorsal plate on top and the spinal plates over the pectoral fins) and the unarmoured
                       front of the trunk behind it; ribcage = the belly under it
  neck                 the craniothoracic joint (the hinge between the head shield and the chest shield, where the gill
                       opening is); throat = the soft gular floor under it
  head                 the bony head shield: a blunt, rounded skull of fused plates, a big eye in a ring of bony
                       sclerotic plates, cheek plates, small nostrils; under the snout the upper blades - a pair of fang-
                       like anterior supragnathals at the tip and the long posterior supragnathal blades along the sides
  jaw                  the lower jaw (the inferognathal): a bony blade with a sharp, self-sharpening cutting edge that
                       shears inside the upper blades, rising to an upturned fang at the tip (the "beak")
  jawFront, tongue     none (a fish has one jaw hinge, no tongue to speak of); eyelidL / eyelidR are empty (no eyelids)
  leftFlipper ...      the pectoral fins (behind the spinal plates) and the pelvic fins (leftHindFlipper ...)
  tail1 .. tail8       the scaleless, unarmoured rear half of the body, tapering to the tail stalk
  flukeUpper/Lower     the shark-like (heterocercal) tail fin: the upper lobe the bigger one
  back group           the tall first dorsal fin (raised in a threat display); a second dorsal and an anal fin on tail4
Materials: "plate" = the bony armour (the skull and the chest shield), "tooth" = the bony blades and fangs.
After Engelman's 2023 reconstruction: a short, deep, tuna-like trunk behind an armoured front, a big head, a shark-like
tail and dorsal fin; ~7.5 blocks from snout to tail tip (the classic 6-9 m size)."""
import random

PARTS, BYNAME = [], {}
rng = random.Random(3720917)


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


# Parts below are positioned in the BODY's frame (body-relative coordinates, no rest rotation on the chain to the head
# and the jaw), then converted to each part's own frame.
ORIGIN = {}


def bpart(name, parent, bpivot, rot=(0, 0, 0), field=False, region=None, group=None):
    """A part whose pivot is given in body coordinates."""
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


def fang(parent, name, bpivot, length, up=False, rake=0.0, width=1.5):
    """A bony fang (the blades' pointed tips), tapering; down from the upper jaw or up from the lower."""
    t = bpart(name, parent, bpivot, (rake, 0, 0), region="tooth")
    widths = [width, width * 0.7, width * 0.45, 0.25]
    fr = [0.34, 0.28, 0.22, 0.16]
    taper(t, [max(0.25, q(wd)) for wd in widths], [max(0.5, q(length * f)) for f in fr], "tooth", sign=-1 if up else 1)


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== body (hitbox 1.8 x 1.6 blocks: 24 x 21 units)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -10.5, 0), field=True, region="body")
ORIGIN["body"] = (0.0, 0.0, 0.0)
# the thoracic shield: a bony box round the front of the trunk
bc(body, -11.0, -11.5, -19.0, 22, 22, 18, "plate", round_=True)
bc(body, -2.5, -12.75, -17.0, 5.0, 1.5, 14, "plate")                     # the median dorsal plate
bc(body, -1.0, -13.75, -14.0, 2.0, 1.25, 9, "plate")                      # its keel
for sx in (-1, 1):
    bc(body, side(sx, 12.25, 1.75), 2.75, -11.0, 1.75, 3.5, 9.5, "plate")  # the spinal plate over the pectoral fin
    bc(body, side(sx, 11.5, 0.75), -8.0, -16.0, 0.75, 9.0, 12.5, "plate")  # the flank plate (the anterior lateral)
bc(body, -9.0, 10.25, -16.0, 18, 1.0, 14, "plate")                        # the ventral shield
# the soft, unarmoured trunk behind it
bc(body, -10.0, -10.5, -2.0, 20, 20.5, 15, round_=True)
rib = bpart("ribcage", "body", (0, 7.0, 5.0), field=True, region="body")
bc(rib, -8.0, 7.0, -1.0, 16, 4.5, 12, round_=True)                        # the belly (it pulses with the gills)

# ============================================================== the joint (neck), the throat, the gill opening
neck = bpart("neck", "body", (0, -8.0, -18.0), field=True, region="neck")
bc(neck, -9.5, -9.5, -19.5, 19, 15.5, 3.0)                                 # the hinge (hidden between the shields)
for sx in (-1, 1):
    bc(neck, side(sx, 10.25, 0.5), -3.0, -19.0, 0.5, 8.0, 0.75, "nostril")   # the gill opening: a dark slit
throat = bpart("throat", "neck", (0, 6.5, -20.0), field=True, region="neck")
bc(throat, -7.0, 6.5, -21.0, 14, 3.5, 6.0, round_=True)                    # the soft gular floor

# ============================================================== the head shield
head = bpart("head", "neck", (0, -8.0, -18.0), field=True, region="head")
bc(head, -10.0, -11.0, -36.0, 20, 12.0, 18, "plate", round_=True, faces_full={"bottom": "mouth"})   # the skull
bc(head, -8.0, -9.5, -40.0, 16, 11.0, 6.0, "plate", round_=True, faces_full={"bottom": "mouth"})    # the blunt snout
bc(head, -6.0, -7.5, -41.0, 12, 8.0, 1.5, "plate")                                                  # its rounded tip
bc(head, -6.0, -12.0, -34.0, 12, 1.0, 14, "plate")                                                  # the low dome of the skull roof
bc(head, -3.5, -12.5, -27.0, 7.0, 0.75, 7.0, "plate")                                               # the pineal / central plates
for sx in (-1, 1):
    bc(head, side(sx, 10.75, 1.0), -1.5, -34.0, 1.0, 5.0, 13)           # the cheek (suborbital) plate
    bc(head, side(sx, 10.5, 0.75), -8.0, -26.5, 0.75, 6.5, 6.5, "plate")  # the postorbital plate behind the eye
    bc(head, side(sx, 10.75, 0.75), -6.5, -32.75, 0.75, 5.0, 5.0, "plate")  # the ring of sclerotic plates round the eye
    bc(head, side(sx, 11.25, 0.5), -5.375, -32.0, 0.5, 2.75, 3.25, "eye")   # the big eye
    n = bpart(f"nostril{'L' if sx > 0 else 'R'}", "head", (sx * 3.0, -9.0, -38.5), field=True, region="head")
    bc(n, sx * 3.0 - 0.5, -9.25, -39.25, 1.0, 0.75, 1.5, "nostril")      # small nostrils on the snout (just out of the plate)
    bpart(f"eyelid{'L' if sx > 0 else 'R'}", "head", (sx * 9.5, -4.0, -30.25), field=True, region="head")   # (no eyelids)
    # the posterior supragnathal: the long upper blade along the jaw line, with a serrated cutting edge
    bc(head, side(sx, 6.5, 1.25), 1.25, -37.0, 1.25, 1.75, 10.5, "tooth")
    for k, zz in enumerate((-36.5, -34.0, -31.5, -29.0)):
        bc(head, side(sx, 6.5, 1.0), 3.0, zz, 1.0, 0.75 if k else 1.0, 1.25, "tooth")
# the anterior supragnathals: the fang-like pair at the tip of the snout
fi = 0
for xx in (-1.5, 1.5):
    fang("head", f"toothU{fi}", (xx, 1.25, -40.25), 4.25, rake=0.12, width=1.75); fi += 1

# ---- the lower jaw (inferognathal): one hinge, a blade with a cutting edge and an upturned fang at the tip
jaw = bpart("jaw", "head", (0, 1.5, -21.0), field=True, region="head")
bc(jaw, -7.0, 1.5, -30.0, 14, 6.0, 10.5, round_=True, faces_full={"top": "mouth"})     # the rear of the jaw (muscle)
bc(jaw, -5.5, 2.0, -38.0, 11, 5.0, 8.5, round_=True, faces_full={"top": "mouth"})      # the blade's bony shaft
bc(jaw, -3.5, 2.5, -40.0, 7.0, 4.0, 2.25)                                             # the chin
bc(jaw, -4.5, 1.25, -37.5, 9.0, 0.75, 16.0, "mouth")                                  # the floor of the mouth
for sx in (-1, 1):
    bc(jaw, side(sx, 5.25, 1.0), 0.5, -37.0, 1.0, 1.5, 10.5, "tooth")                # the cutting edge (inside the upper blade)
    for zz in (-35.5, -32.5, -29.5):
        bc(jaw, side(sx, 5.25, 0.75), -0.25, zz, 0.75, 0.75, 1.25, "tooth")        # its serrations
for xx in (-1.25, 1.25):
    fang("jaw", f"toothL{fi}", (xx, 2.5, -38.75), 3.75, up=True, rake=-0.15, width=1.75); fi += 1
bpart("jawFront", "jaw", (0, 2.0, -30.0), field=True, region="head")                   # (no second hinge: empty)


# ============================================================== fins (thin, shark-like)
def fin(nm, sx, bpivot, rot, arm_len, blade_len, blade_w):
    a = bpart(nm, "body", bpivot, rot, field=True, region="arm")
    L, W = q(arm_len), q(blade_w)
    cube(a, side(sx, L, L), -1.25, -2.5, L, 2.5, 5.0)                                  # the fleshy base
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.5), (0, -sx * 0.35, 0), field=True, region="arm")
    B = q(blade_len)
    cube(t, side(sx, B * 0.5, B * 0.5), -0.5, -W * 0.5, B * 0.5, 1.0, W)              # the fin blade, swept back
    cube(t, side(sx, B * 0.8, B * 0.3), -0.375, -W * 0.25, B * 0.3, 0.75, W * 0.7)
    cube(t, side(sx, B, B * 0.2), -0.25, W * 0.05, B * 0.2, 0.5, W * 0.45)            # the pointed tip, raked back
    for k in range(3):                                                                # the radials under the skin
        cube(t, side(sx, B * 0.75, B * 0.6), -0.75, (-W * 0.35 + k * W * 0.25), B * 0.6, 0.5, 0.5)
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    fin(f"{nm}Flipper", sx, (sx * 10.5, 6.5, -1.0), (0.0, -sx * 0.55, sx * 0.55), 2.5, 13.0, 7.0)
    fin(f"{nm}HindFlipper", sx, (sx * 6.5, 9.5, 10.0), (0.0, -sx * 0.45, sx * 0.6), 2.0, 7.5, 4.5)

# ============================================================== the tall first dorsal fin (raised in a threat)
dors = bpart("spike0", "body", (0, -10.0, 3.0), (-0.08, 0, 0), region="spike", group="back")
for k, (yy, zz, dd) in enumerate(((-2.75, -1.0, 9.5), (-5.25, 0.75, 7.5), (-7.75, 2.5, 5.5), (-9.75, 4.25, 3.75), (-11.25, 5.75, 2.0))):
    cube(dors, -0.75 + 0.125 * k, yy, zz, 1.5 - 0.25 * k, 2.75, dd)

# ============================================================== tail (8 segments: the soft rear half, tapering)
TAIL_W = [18.0, 15.5, 13.0, 10.5, 8.5, 6.5, 5.0, 4.0]
TAIL_H = [19.0, 17.0, 15.0, 12.5, 10.0, 8.0, 6.5, 5.5]
TAIL_L = [6.5, 6.0, 6.0, 5.5, 5.5, 5.0, 4.5, 4.25]
TAIL_R = [0.0, 0.0, 0.0, 0.0, 0.0, 0.02, 0.04, 0.07]          # the end turns up into the tail fin's upper lobe
prev, pv = "body", (0, -0.5, 11.5)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    if i >= 5:            # the tail stalk: a low keel along each side
        for sx in (-1, 1):
            cube(t, side(sx, TAIL_W[i] / 2 + 0.5, 1.0), -0.5, 0.0, 1.0, 1.0, TAIL_L[i])
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)
# the second dorsal fin and the anal fin (small, low)
cube(BYNAME["tail4"], -0.5, -TAIL_H[3] / 2 - 2.5, 0.5, 1.0, 3.0, 4.5)
cube(BYNAME["tail4"], -0.375, -TAIL_H[3] / 2 - 4.0, 2.5, 0.75, 1.75, 2.5)
cube(BYNAME["tail4"], -0.5, TAIL_H[3] / 2 - 0.5, 0.5, 1.0, 2.75, 4.0)
cube(BYNAME["tail4"], -0.375, TAIL_H[3] / 2 + 2.0, 2.0, 0.75, 1.5, 2.5)

# ---- the shark-like tail fin: the upper lobe long (the spine runs up into it), the lower lobe shorter
fu = part("flukeUpper", "tail8", (0, -1.0, 3.75), (0.6, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((7.0, 5.5), (6.0, 4.25), (5.0, 3.0), (4.0, 1.75))):
    z0 = sum((7.0, 6.0, 5.0, 4.0)[:k]) - k * 0.75
    cube(fu, -0.75 + 0.125 * k, -hh / 2 - k * 0.6, z0, 1.5 - 0.25 * k, hh, ln + 0.5)
fl = part("flukeLower", "tail8", (0, 1.25, 3.75), (-0.8, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((6.0, 4.75), (5.0, 3.25), (3.75, 1.75))):
    z0 = sum((6.0, 5.0, 3.75)[:k]) - k * 0.75
    cube(fl, -0.625 + 0.125 * k, -hh / 2 + k * 0.6, z0, 1.25 - 0.25 * k, hh, ln + 0.5)

# the eye centres, head-local (for the dark ring painted round them)
EYES = [(sx * 11.0, -4.0 - ORIGIN["head"][1], -30.4 - ORIGIN["head"][2]) for sx in (-1, 1)]
print("fangs", fi, "parts", len(PARTS))
