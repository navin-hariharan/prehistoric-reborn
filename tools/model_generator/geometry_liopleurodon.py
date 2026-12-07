"""Liopleurodon ferox - the pliosaur of the Middle-Late Jurassic seas of Europe (the Oxford Clay of England, the
Callovian of France and Germany, ~166-155 million years ago) - geometry on the shared SWIMMER rig (MarineModel.java.tpl;
geometry_mosasaurus.py documents the rig: the same part names, so the swimming, hunting and action animation carries
over). Minecraft model space: y down, front = -z, 1 unit = 1/16 block (before the renderer's model scale - 0.8 here:
~7.5 blocks from snout to tail fin, the real animal's ~6.4 m; the "Sea Monsters" giant of Walking with Dinosaurs is the
same model at the size the config switch asks for). Sizes are multiples of 0.25 so the 4x texture maps to whole pixels.

A PLIOSAUR is a short-necked, big-headed plesiosaur - nothing like the Mosasaurus' long lizard body:
  head                 the HUGE head (a fifth of the animal): a long, triangular skull, broad at the back where the
                       jaw muscles bulge, tapering to a narrow snout whose tip SPREADS a little (the spatulate front
                       that carries the rosette of fangs); the eyes high and set forward on the skull (it could look up
                       at prey against the light), the nostrils high on the snout (the water passed through them: the
                       directional "smell" of Cruickshank et al. 1991)
  teeth                big, conical, ridged teeth - the LONGEST in the rosette at the snout's tip (the fangs that
                       splay out and interlock), shorter toward the back; the lower jaw's first teeth just as big
  jaw                  one long lower jaw (the symphysis fused at the chin: jawFront rides on it as its front half)
  neck                 SHORT and thick - barely there under the back of the skull
  body                 a broad, flattened, teardrop trunk (the gastralia basket underneath: ribcage)
  flippers             FOUR big, wing-like hydrofoil flippers - the HIND pair the bigger (pliosaurs "flew" through the
                       water with them); long, narrow and pointed
  tail1 .. tail8       a SHORT tail tapering quickly, ending in a small upright, diamond-shaped tail fin (the
                       plesiosaur tail fin of the Rhomaleosaurus / Seeleyosaurus fossils)
  back                 a low row of rounded bosses down the spine (texture for the scheme's markings)"""
import math
import random

PARTS, BYNAME = [], {}
rng = random.Random(16418105)

RECIPE = "geometry_mosasaurus"     # painted with the Mosasaurus' swimmer recipe (mosasaurus_skin), in its own schemes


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
    """A low rounded boss on the spine (two steps) growing up (-y) from its pivot."""
    s = part(name, parent, pivot, rot, region="spike", group=group)
    b2 = max(0.25, q(base * 0.55))
    h1 = max(0.5, q(height * 0.6)); h2 = max(0.25, q(height * 0.45))
    cube(s, -base / 2, -h1, -base * 0.7, base, h1 + 0.25, base * 1.4, "scute")
    cube(s, -b2 / 2, -h1 - h2 + 0.1, -base * 0.45, b2, h2, base * 0.9, "scute")
    return s


def side(sx, a, w):
    """x of a cube of width w whose outer face is at |a| on side sx (+1 left, -1 right)."""
    return a - w if sx > 0 else -a


# ============================================================== trunk: broad, flattened teardrop (hitbox ~24 units deep)
part("root", None, (0, 24, 0), region="body")
body = part("body", "root", (0, -12, 0), field=True, region="body")
bevel(body, -10.5, -8.5, -27.0, 21, 17.5, 12)        # shoulders (the pectoral girdle)
bevel(body, -13.5, -10.0, -17.0, 27, 20.5, 19)      # chest: the broadest, deepest part
bevel(body, -13.0, -9.5, 0.5, 26, 19.5, 15)         # belly
bevel(body, -11.0, -8.5, 14.0, 22, 17.0, 10)        # the pelvic girdle (the big hind flippers' muscles)
bevel(body, -8.0, -7.0, 22.5, 16, 13.5, 8)          # hips into the tail
bevel(body, -7.0, -11.25, -22.0, 14, 4, 42)         # the muscle ridge along the back
rib = part("ribcage", "body", (0, 6, -4), field=True, region="body")
bevel(rib, -11.5, 0.5, -17.0, 23, 5.5, 32)          # the flat belly over the gastralia basket (breathes)

# ============================================================== neck & throat: short and thick
neck = part("neck", "body", (0, -1.0, -26.0), (0.0, 0, 0), field=True, region="neck")
bevel(neck, -9.0, -7.75, -9.5, 18, 15.5, 11)
throat = part("throat", "neck", (0, 4.5, -5.0), field=True, region="neck")
bevel(throat, -7.0, -1.0, -8.0, 14, 4.75, 11.5)     # the throat under the back of the jaws (it bulges as it gulps)

# ============================================================== head: the long triangular skull, the spatulate tip
head = part("head", "neck", (0, -0.5, -8.5), (0.02, 0, 0), field=True, region="head")
FM = {"bottom": "mouth"}
bevel(head, -11.0, -6.5, -10.0, 22, 9.5, 11.5)                          # the back of the skull: jaw muscles bulge out
bevel(head, -9.0, -6.0, -17.5, 18, 8.75, 8.0, faces_full=FM)        # temporal / orbit region
bevel(head, -6.75, -5.25, -24.5, 13.5, 8.0, 7.5, faces_full=FM)           # the snout's root
bevel(head, -4.75, -4.5, -31.0, 9.5, 7.25, 7.0, faces_full=FM)         # the long snout...
bevel(head, -3.75, -4.0, -36.5, 7.5, 6.5, 6.0, faces_full=FM)          # ... narrowing ...
bevel(head, -4.25, -4.0, -40.5, 8.5, 6.5, 4.5, faces_full=FM)          # ... then the tip SPREADS (the rosette)
cube(head, -3.0, -3.5, -41.5, 6.0, 5.5, 1.25, "skin", FM)              # its rounded front
cube(head, -1.25, -7.0, -24.0, 2.5, 1.25, 17.0)                        # the midline ridge down the top of the snout
cube(head, -6.0, -7.25, -10.5, 12.0, 1.0, 9.0)                         # the skull roof
cube(head, -1.0, -8.25, -9.5, 2.0, 1.25, 8.0)                          # the sagittal crest
EYE_X, EYE_Y, EYE_Z = 7.75, -5.5, -15.0                                # the eyes high on the skull, looking up and forward
for sx in (-1, 1):
    LR = "L" if sx > 0 else "R"
    cube(head, side(sx, 9.0, 2.0), -6.75, -18.0, 2.0, 1.5, 6.0)        # the bony rim over the eye
    cube(head, side(sx, 9.25, 0.5), -5.25, -16.75, 0.5, 2.25, 3.0, "eye")
    cube(head, side(sx, 9.25, 1.0), -3.0, -17.0, 1.0, 0.75, 3.5)        # lower eyelid
    cube(head, side(sx, 11.5, 1.25), -3.5, -8.5, 1.25, 6.0, 8.0)        # the bulging jaw muscles behind the eye
    cube(head, side(sx, 6.25, 0.5), 2.0, -24.0, 0.5, 1.5, 7.0, "lip")   # the upper jaw line (the teeth hang outside)
    cube(head, side(sx, 4.75, 0.5), 1.75, -31.5, 0.5, 1.5, 7.5, "lip")
    cube(head, side(sx, 4.25, 0.5), 1.75, -40.0, 0.5, 1.5, 8.0, "lip")
    n = part(f"nostril{LR}", "head", (sx * 1.75, -4.75, -27.5), field=True, region="head")
    cube(n, -0.5, -0.25, -1.25, 1.0, 0.75, 2.5, "nostril")             # the nostrils high on the snout
    lid = part(f"eyelid{LR}", "head", (sx * 8.0, -5.375, -15.25), field=True, region="head")
    cube(lid, -0.5, 0, -1.5, 1.0, 2.25, 3.0, "lid")                     # hidden in the skull; slides out over the eye

# ---- the lower jaw: one long jaw hinged at the back of the skull; jawFront = its front half (the symphysis)
jaw = part("jaw", "head", (0, 3.0, -4.0), (0.0, 0, 0), field=True, region="head")
FT = {"top": "mouth"}
bevel(jaw, -9.5, 0.0, -12.0, 19.0, 5.5, 13.0, faces_full=FT)           # the deep rear of the jaw
bevel(jaw, -6.0, 0.25, -21.0, 12.0, 4.75, 9.5, faces_full=FT)
cube(jaw, -5.5, -0.25, -20.5, 11.0, 1.0, 19.0, "mouth")                  # the floor of the mouth
tongue = part("tongue", "jaw", (0, 0.0, -2.0), field=True, region="head")
cube(tongue, -3.0, -0.75, -15.0, 6.0, 1.0, 14.0, "tongue")
jawF = part("jawFront", "jaw", (0, 0.5, -20.5), field=True, region="head")
bevel(jawF, -4.25, -0.25, -12.5, 8.5, 4.25, 12.75, faces_full=FT)
bevel(jawF, -4.5, 0.0, -17.0, 9.0, 4.0, 5.0, faces_full=FT)             # the chin spreads too (the lower rosette)
cube(jawF, -3.5, -0.75, -16.5, 7.0, 0.75, 16.0, "mouth")
ti = 0
# upper teeth: the rosette's fangs at the tip the longest, then shorter back along the jaw
UPPER = [(-40.0, 5.0, 3.75), (-38.0, 4.75, 3.75), (-35.5, 3.75, 3.25), (-33.0, 3.25, 4.0), (-30.5, 3.25, 4.25),
         (-28.0, 3.0, 4.75), (-25.5, 2.75, 5.5), (-23.0, 2.5, 5.75), (-20.5, 2.25, 6.0)]
for sx in (-1, 1):
    for zz, ln, half in UPPER:
        tooth("head", f"toothU{ti}", (sx * half, 2.75, zz), ln, rake=0.12, splay=sx * (0.22 if zz < -37 else 0.08),
              width=1.25 if ln >= 4.5 else 1.0); ti += 1
for xx in (-1.25, 1.25):                                                    # the front pair of the rosette, splayed out
    tooth("head", f"toothU{ti}", (xx, 2.75, -41.0), 4.5, rake=0.35, splay=xx * 0.2, width=1.25); ti += 1
# lower teeth: on the chin (jawFront) the big fangs, then smaller along the jaw; they close outside / between the uppers
for sx in (-1, 1):
    for k, (zz, ln, hx) in enumerate(((-16.0, 4.75, 3.25), (-14.0, 4.5, 3.5), (-11.5, 3.5, 3.0), (-9.0, 3.0, 3.25),
                                      (-6.5, 2.75, 3.5), (-4.0, 2.75, 3.75), (-1.5, 2.5, 4.0))):
        tooth("jawFront", f"toothL{ti}", (sx * hx, -0.25, zz), ln, up=True, rake=-0.12, splay=-sx * (0.2 if k < 2 else 0.05),
              width=1.25 if ln >= 4.5 else 1.0); ti += 1
    for zz, ln in ((-19.0, 2.5), (-16.5, 2.25), (-14.0, 2.0), (-11.5, 1.75)):
        tooth("jaw", f"toothL{ti}", (sx * 5.0, -0.25, zz), ln, up=True, rake=-0.1, splay=-sx * 0.05); ti += 1


# ============================================================== flippers: four long, narrow, pointed hydrofoils
def flipper(nm, sx, pivot, rot, arm_len, blade_len, blade_w, scale=1.0):
    a = part(nm, "body", pivot, rot, field=True, region="arm")
    L, W = q(arm_len * scale), q(blade_w * scale)
    cube(a, side(sx, L, L), -1.75 * scale, -3.25 * scale, L, 3.5 * scale, 7.0 * scale)        # the stout upper arm / thigh
    t = part(nm + "Tip", nm, (sx * (L - 0.5), 0, 0.5), (0, -sx * 0.35, 0), field=True, region="arm")
    B = q(blade_len * scale)
    cube(t, side(sx, B * 0.45, B * 0.45), -1.0 * scale, -W * 0.5, B * 0.45, 2.0 * scale, W)       # the broad inner blade
    cube(t, side(sx, B * 0.72, B * 0.27), -0.75 * scale, -W * 0.4, B * 0.27, 1.5 * scale, W * 0.72)
    cube(t, side(sx, B * 0.9, B * 0.18), -0.5 * scale, -W * 0.3, B * 0.18, 1.0 * scale, W * 0.48)
    cube(t, side(sx, B, B * 0.1), -0.5 * scale, -W * 0.18, B * 0.1, 0.75 * scale, W * 0.26)        # the pointed tip
    cube(t, side(sx, B * 0.6, B * 0.6), -0.5 * scale, W * 0.5 - 0.25, B * 0.6, 1.0 * scale, 2.0 * scale)  # trailing edge
    for k in range(3):                                                  # the long finger bones under the skin
        cube(t, side(sx, B * 0.85, B * 0.7), -1.25 * scale, (-W * 0.3 + k * W * 0.26), B * 0.7, 0.5, 0.75)
    return a


for sx, nm in ((1, "left"), (-1, "right")):
    flipper(f"{nm}Flipper", sx, (sx * 11.0, 5.5, -17.0), (0.0, -sx * 0.45, sx * 0.3), 6.5, 26.0, 11.0)
    flipper(f"{nm}HindFlipper", sx, (sx * 10.0, 5.5, 15.5), (0.0, -sx * 0.55, sx * 0.3), 6.5, 28.0, 11.5)   # the bigger pair

# ============================================================== tail: short, tapering fast, a small diamond fin
TAIL_W = [15.0, 12.5, 10.25, 8.25, 6.5, 5.0, 3.75, 2.75]
TAIL_H = [13.0, 11.25, 9.5, 8.0, 6.75, 5.5, 4.5, 3.5]
TAIL_L = [6.5, 6.0, 6.0, 5.5, 5.5, 5.0, 5.0, 4.5]
TAIL_R = [0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0]
prev, pv = "body", (0, -0.25, 30.0)
for i in range(8):
    nm = f"tail{i + 1}"
    t = part(nm, prev, pv, (TAIL_R[i], 0, 0), field=True, region="tail")
    bevel(t, -TAIL_W[i] / 2, -TAIL_H[i] / 2, -1.0, TAIL_W[i], TAIL_H[i], TAIL_L[i] + 1.25)
    prev, pv = nm, (0, 0, TAIL_L[i] - 0.25)

# ---- the small upright, diamond-shaped tail fin (two lobes, over and under the last segments)
fu = part("flukeUpper", "tail8", (0, -1.25, 1.0), (0.35, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((6.0, 4.5), (4.5, 3.0), (3.0, 1.5))):
    z0 = sum((6.0, 4.5, 3.0)[:k]) - k * 0.5
    cube(fu, -0.5, -hh - k * 0.25, z0, 1.0, hh, ln + 0.5)
fl = part("flukeLower", "tail8", (0, 1.25, 1.0), (-0.35, 0, 0), field=True, region="tail")
for k, (ln, hh) in enumerate(((6.0, 4.5), (4.5, 3.0), (3.0, 1.5))):
    z0 = sum((6.0, 4.5, 3.0)[:k]) - k * 0.5
    cube(fl, -0.5, k * 0.25, z0, 1.0, hh, ln + 0.5)


# ============================================================== the low bosses down the spine
def frange(a, b, s):
    out, v = [], a
    while v <= b + 1e-6:
        out.append(v); v += s
    return out


oi = 0
for zz in frange(-20.0, 20.0, 5.0):
    hh = 1.0 + 0.5 * math.sin(math.pi * (zz + 20.0) / 40.0)
    scute("body", f"spike{oi}", (0, -11.0, zz + rng.uniform(-0.2, 0.2)), (-0.05, 0, 0), q(2.0), q(hh), "back"); oi += 1
for i in range(2):
    nm = f"tail{i + 1}"
    scute(nm, f"spike{oi}", (0, -TAIL_H[i] / 2 + 0.25, 2.5), (-0.05, 0, 0), q(1.75 - 0.25 * i), q(1.0), "tail"); oi += 1

EYES = [(sx * (EYE_X + 1.5), EYE_Y, EYE_Z) for sx in (-1, 1)]

# ============================================================== skins (the Mosasaurus' recipe keys)
# back = the darker back (back_amt), flecks = pale spots, scute = the bosses down the spine, stripe/blotch = the pattern
SKINS = {
    # Sea Monsters (Walking with Dinosaurs, 1999 - "Sea Monsters", 2003): the series' giant - dark grey-olive above,
    # mottled darker, a cream-grey belly, small pale eyes
    "sea_monsters": dict(base=(96, 100, 92), stripe=(46, 50, 46), belly=(206, 204, 186), accent=(78, 82, 74),
                         back=(52, 56, 52), back_amt=0.8, flecks=((150, 152, 138), 0.08),
                         spike_l=(126, 128, 116), spike_d=(44, 46, 42), claw0=(22, 22, 20), claw1=(92, 94, 86),
                         ring=(36, 38, 34), iris=((214, 206, 150), (120, 110, 60)), stripe_amt=0.3, blotch_amt=0.85,
                         eye_glow=80, scute=(70, 74, 66)),
    # Oxford Clay (the English fossils): countershaded like a big fish - deep slate-blue back, a white belly
    "oxford_clay": dict(base=(78, 92, 110), stripe=(34, 42, 56), belly=(226, 228, 224), accent=(60, 72, 90),
                        back=(36, 44, 60), back_amt=0.9, spike_l=(108, 120, 136), spike_d=(30, 36, 48),
                        claw0=(18, 20, 24), claw1=(84, 92, 104), ring=(26, 30, 40), iris=((186, 206, 212), (80, 110, 124)),
                        stripe_amt=0.15, blotch_amt=0.3, eye_glow=90, scute=(48, 58, 76)),
    # Orca: the killer whale's bold black and white - a black back, a white belly and a pale eye patch
    "orca": dict(base=(40, 42, 46), stripe=(20, 20, 22), belly=(236, 236, 232), accent=(34, 36, 40),
                 back=(22, 22, 24), back_amt=0.95, spike_l=(70, 72, 76), spike_d=(18, 18, 20), claw0=(16, 16, 18),
                 claw1=(80, 80, 84), ring=(20, 20, 22), iris=((200, 120, 60), (120, 60, 20)), stripe_amt=0.0,
                 blotch_amt=0.1, eye_glow=90, scute=(30, 30, 34)),
    # Leopard: pale silver-grey spotted dark all over, like a leopard seal
    "leopard": dict(base=(148, 150, 146), stripe=(46, 46, 48), belly=(220, 220, 212), accent=(120, 122, 118),
                    back=(104, 108, 106), back_amt=0.55, flecks=((52, 54, 56), 0.2), spike_l=(170, 172, 166),
                    spike_d=(60, 62, 60), claw0=(24, 24, 24), claw1=(110, 112, 108), ring=(44, 46, 46),
                    iris=((220, 200, 110), (140, 110, 30)), stripe_amt=0.2, blotch_amt=0.45, eye_glow=90, scute=(96, 98, 96)),
    # Silt: the murky olive-brown of an ambusher of turbid coastal water, barred darker across the back
    "silt": dict(base=(112, 100, 70), stripe=(52, 44, 30), belly=(214, 202, 168), accent=(92, 82, 58),
                 back=(70, 62, 44), back_amt=0.65, spike_l=(150, 136, 100), spike_d=(52, 44, 30), claw0=(22, 20, 16),
                 claw1=(98, 90, 70), ring=(40, 34, 24), iris=((232, 182, 70), (150, 96, 22)), stripe_amt=0.85,
                 blotch_amt=0.45, dorsal_stripes=True, eye_glow=90, scute=(86, 76, 54)),
}
print("liopleurodon: teeth", ti, "bosses", oi)
