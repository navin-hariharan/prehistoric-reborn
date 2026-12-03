"""Builds UV layout + HD (4x) procedural textures and renders previews.
usage: python build.py OUTDIR [variant,variant]
The creature is picked with the PR_GEOM environment variable: geometry (Indominus rex, default) or geometry_trex."""
import sys, os, math, pickle, time, importlib
import numpy as np
from PIL import Image, ImageDraw
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
G = importlib.import_module(os.environ.get("PR_GEOM", "geometry"))
TREX = G.__name__ == "geometry_trex"
SCORP = G.__name__ == "geometry_scorpios"
DIST = G.__name__ == "geometry_distortus"
VREX = G.__name__ == "geometry_vrex"
INDO = G.__name__ == "geometry_indoraptor"
DILO = G.__name__ == "geometry_dilophosaurus"
TEMP = G.__name__ == "geometry_Mutadon"
OVI = G.__name__ == "geometry_oviraptor"
RAPTOR = G.__name__ == "geometry_velociraptor"
BARY = G.__name__ == "geometry_baryonyx"
GIGA = G.__name__ == "geometry_giga"
SPINO = G.__name__ == "geometry_spinosaurus"
CARNO = G.__name__ == "geometry_carnotaurus"
ALLO = G.__name__ == "geometry_allosaurus"
CERATO = G.__name__ == "geometry_ceratosaurus"
HERRERA = G.__name__ == "geometry_herrerasaurus"
COMPY = G.__name__ == "geometry_compsognathus"
MICRO = G.__name__ == "geometry_microraptor"   # the compy's frame + four feathered wings; coat & sheen: microraptor_skin()
QUETZ = G.__name__ == "geometry_quetzalcoatlus"   # the Pteranodon's pterosaur recipe (PTERO): wings, beak and crest painted by
#                                                    pteranodon_skin (its crest by height), the fibre coat: quetz_skin()
PTERO = G.__name__ == "geometry_pteranodon" or QUETZ   # the pterosaurs (membrane wings, beak, crest)
TRIKE = G.__name__ == "geometry_triceratops"
GALLI = G.__name__ == "geometry_gallimimus"
STYRACO = G.__name__ == "geometry_styracosaurus"  # quadruped rig; frill, beak and mask painted like the Triceratops' (trike_skin)
SINO = G.__name__ == "geometry_sinoceratops"   # quadruped rig (the Styracosaurus' frame); the crowned frill: trike_skin
PROTO = G.__name__ == "geometry_protoceratops"   # quadruped rig (small: the pet ceratopsian); its frill, beak and mask: trike_skin
CERATOPSID = TRIKE or STYRACO or SINO or PROTO   # the big-frilled ceratopsians: trike_skin paints the beak, the face mask and the frill
PACHY = G.__name__ == "geometry_pachycephalosaurus"   # biped rig (the Gallimimus' frame); its dome & knobs: pachy_skin()
THERI = G.__name__ == "geometry_therizinosaurus"   # the Gallimimus' biped frame; every skin wears the shaggy feather coat
HYPSI = G.__name__ == "geometry_hypsilophodon"   # the Gallimimus' biped frame, small; beak painted like the Gallimimus'
STEGO = G.__name__ == "geometry_stegosaurus"     # quadruped rig; its plates also get a flush overlay (<variant>_flush.png)
PARA = G.__name__ == "geometry_parasaurolophus"   # the first on the shared hadrosaur rig (hadrosaur_rig.py)
CORY = G.__name__ == "geometry_corythosaurus"     # hadrosaur rig; the helmet crest + its breeding-display overlay (<variant>_display.png)
EDMONTO = G.__name__ == "geometry_edmontosaurus"  # hadrosaur rig; the male's fleshy comb (painted like the helmet) + its display
#                                                    overlay (<variant>_display.png) and the healed tail-bite scars (scars.png)
LAMBEO = G.__name__ == "geometry_lambeosaurus"   # hadrosaur rig; the hatchet crest (blade crest1 painted like the helmet, spur crest2)
HADRO = PARA or CORY or EDMONTO or LAMBEO  # hadrosaur rig species: their crests / bills are painted by hadrosaur_skin()
QUAD = hasattr(G, "RIG")         # built on the shared quadruped rig (quadruped_rig.py, QuadrupedModel.java.tpl)
MOSA = G.__name__ == "geometry_mosasaurus"      # the swimmer rig (see geometry_mosasaurus.py)
DUNK = G.__name__ == "geometry_dunkleosteus"    # the swimmer rig, a fish: bony armour ("plate") and blades painted by dunk_skin()
BRACHIO = G.__name__ == "geometry_brachiosaurus"   # the first sauropod (quadruped rig + the sauropod layer)
APATO = G.__name__ == "geometry_apatosaurus"     # sauropod (Brachiosaurus recipe); apato_skin(): thin stripes, the whip tail
DIPLO = G.__name__ == "geometry_diplodocus"       # sauropod (quadruped rig + the sauropod layer); painted by brachio_skin + diplo_skin
MAMEN = G.__name__ == "geometry_mamenchisaurus"   # sauropod (quadruped rig + the sauropod layer); brachio_skin + diplo_skin + mamen_skin
CAMARA = G.__name__ == "geometry_camarasaurus"   # sauropod (Brachiosaurus recipe, boxy); brachio_skin + diplo_skin
NIGER = G.__name__ == "geometry_nigersaurus"     # small sauropod, head down (quadruped rig + sauropod layer); brachio_skin + diplo_skin + niger_skin
DREAD = G.__name__ == "geometry_dreadnoughtus"   # titanosaur (quadruped rig + the sauropod layer); brachio_skin + diplo_skin + dread_skin
ANKYDOC = G.__name__ == "geometry_ankylodocus"   # lab hybrid sauropod (quadruped rig + the sauropod layer): brachio_skin + diplo_skin + ankydoc_skin (its armour, horns, spikes, club)
SAURO = BRACHIO or DIPLO or MAMEN or CAMARA or NIGER or DREAD or ANKYDOC   # the sauropods: neck bands / giraffe patches (brachio_skin), the low knobs / spines down the back
ANKY = G.__name__ == "geometry_ankylosaurus"     # quadruped rig; osteoderms, horns and the tail club painted by anky_skin()
SAUROPOD = BRACHIO or APATO or CAMARA or NIGER or DREAD    # the long-necked giants: brachio_skin() paints the neck bands, patches and the pale throat
SUCHO = G.__name__ == "geometry_suchomimus"     # the Baryonyx's frame; its low back ridge painted by spinosaurus_sail()
MICROCERA = G.__name__ == "geometry_microceratus"   # the compy's biped frame; beak, cheek bosses & little frill: microceratus_skin()
SMILO = G.__name__ == "geometry_smilodon"   # quadruped rig: the sabre-toothed cat (a mammal) - its fur coat is painted by smilo_skin()
DIMORPH = G.__name__ == "geometry_dimorphodon"   # the Pteranodon's pterosaur rig (membranes: pteranodon_skin); face, fuzz & tail vane: dimorphodon_skin()
DIMETRO = G.__name__ == "geometry_dimetrodon"   # quadruped rig (sprawling); the sail painted by dimetro_sail() + its warm flush
#                                                 overlay (<variant>_flush.png, faded in by the renderer as it warms in the sun)
SPINOR = G.__name__ == "geometry_spinoraptor"   # the Velociraptor's frame (painted like it: RAPTOR) + the Spinosaurus' sail and
#                                                 tail fin (spinosaurus_sail), its display flush (<variant>_flush.png) and the Lux
#                                                 skin's bioluminescence in the glow texture (spinor_lux_glow)
RAPTOR = RAPTOR or SPINOR
RAPHUS = G.__name__ == "geometry_raphusrex"   # the T. rex frame with a dodo's head: bare skin, feather coat, beak & wings by raphus_skin()

OUT = sys.argv[1] if len(sys.argv) > 1 else "out"
os.makedirs(OUT, exist_ok=True)
RES = int(os.environ.get("PR_RES", "4"))   # texture pixels per model unit (vanilla = 1)
TEX_W = 512                  # declared texture width in model units

# ------------------------------------------------------------------ kinematics
def rot_zyx(rx, ry, rz):
    cx, sx = math.cos(rx), math.sin(rx); cy, sy = math.cos(ry), math.sin(ry); cz, sz = math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx

def world_mats(pose=None):
    M = {}
    for p in G.PARTS:
        rot = p["rot"]
        if pose and p["name"] in pose:
            rot = tuple(a + b for a, b in zip(rot, pose[p["name"]]))
        L = np.eye(4); L[:3, :3] = rot_zyx(*rot); L[:3, 3] = p["pivot"]
        M[p["name"]] = (M[p["parent"]] @ L) if p["parent"] else L
    return M

M = world_mats()
def wpt(name, pt, Mx=None):
    return ((Mx or M)[name] @ np.array([*pt, 1.0]))[:3]

# ------------------------------------------------------------------ cubes & faces
CUBES = []
for p in G.PARTS:
    for c in p["cubes"]:
        c["part"] = p["name"]; CUBES.append(c)

FACES = ("top", "bottom", "west", "north", "east", "south")
def face_geom(c, f):
    """-> (u0, v0, fw, fh, origin_local, ds_vec, dt_vec, normal) in model units. local(s,t) = O + s*ds + t*dt"""
    x0, y0, z0, w, h, d = c["x"], c["y"], c["z"], c["w"], c["h"], c["d"]
    u, v = c["u"], c["v"]
    if f == "top":    return (u + d, v, w, d, (x0, y0, z0 + d), (1, 0, 0), (0, 0, -1), (0, -1, 0))
    if f == "bottom": return (u + d + w, v, w, d, (x0, y0 + h, z0 + d), (1, 0, 0), (0, 0, -1), (0, 1, 0))
    if f == "west":   return (u, v + d, d, h, (x0, y0, z0 + d), (0, 0, -1), (0, 1, 0), (-1, 0, 0))
    if f == "north":  return (u + d, v + d, w, h, (x0, y0, z0), (1, 0, 0), (0, 1, 0), (0, 0, -1))
    if f == "east":   return (u + d + w, v + d, d, h, (x0 + w, y0, z0), (0, 0, 1), (0, 1, 0), (1, 0, 0))
    if f == "south":  return (u + 2 * d + w, v + d, w, h, (x0 + w, y0, z0 + d), (-1, 0, 0), (0, 1, 0), (0, 0, 1))

# ------------------------------------------------------------------ UV packing (declared units, integer offsets)
order = sorted(CUBES, key=lambda c: (-(c["d"] + c["h"]), -(c["w"] + c["d"])))
x = y = shelf = 0
for c in order:
    fw = int(math.ceil(2 * (c["w"] + c["d"])))
    fh = int(math.ceil(c["d"] + c["h"]))
    if x + fw > TEX_W:
        x = 0; y += shelf; shelf = 0
    c["u"], c["v"] = x, y
    x += fw; shelf = max(shelf, fh)
USED_H = y + shelf
TEX_H = int(math.ceil(USED_H / 16.0) * 16)

def report():
    if RAPHUS:
        print("head top", round(24 - wpt("head", (0, -12, -10))[1], 1), "px | beak tip z", round(wpt("head", (0, 0, -45))[2], 1),
              "| hook point y", round(wpt("head", (0, 9, -42))[1], 1), "| tail tip z", round(wpt("tail10", (0, 0, 11))[2], 1))
        for nm in ("leftFoot", "rightFoot"):
            print(nm, "sole y =", round(wpt(nm, (0, 3.5, 0))[1], 2), "(ground = 24)")
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H)
        return
    if QUETZ:
        tip = wpt("head", (0, 0, -69.5)); top = wpt("crestBone", (0, -8.75, 2.0))
        print("beak tip", [round(v, 1) for v in tip], "| crest top", [round(v, 1) for v in top],
              "-> head height %.1f units = %.2f blocks at 0.6" % (24 - top[1], (24 - top[1]) / 16 * 0.6))
        print("head centre", [round(v, 1) for v in wpt("head", (0, -1, -20))], "| neck mid", [round(v, 1) for v in wpt("neck2", (0, 0, -14))])
        print("wing tip (rest)", [round(v, 1) for v in wpt("leftWingFinger2", (0, G.L_F2, 0))], "| span (straight) %.1f units = %.2f blocks at 0.6"
              % (2 * (7.0 + G.S_TIP), 2 * (7.0 + G.S_TIP) / 16 * 0.6))
        for nm in ("leftFoot", "rightFoot"):
            print(nm, "sole y =", round(wpt(nm, (0, 3.5, 0))[1], 2), "(ground = 24)")
        for nm in ("leftHand", "rightHand"):
            print(nm, "knuckle y =", round(wpt(nm, (0, 24.5, 0))[1], 2), "z", round(wpt(nm, (0, 24.5, 0))[2], 1), "(ground = 24)")
        print("shoulder", [round(v, 1) for v in wpt("leftUpperArm", (0, 0, 0))])
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H)
        return
    if DIMORPH:
        print("snout tip z", round(wpt("head", (0, 0, -38.0))[2], 1), "| head top", round(24 - wpt("head", (0, -10, -10))[1], 1),
              "| tail vane tip z", round(wpt("tailVane", (0, 0, 13.0))[2], 1), "y", round(24 - wpt("tailVane", (0, 0, 13.0))[1], 1),
              "| wing tip", [round(v, 1) for v in wpt("leftWingFinger2", (0, G.L_F2, 0))])
    if PTERO or DIMORPH:
        if PTERO:
            print("beak tip z", round(wpt("head", (0, 0, -54.5))[2], 1), "| crest tip", [round(v, 1) for v in wpt("crestBone", (0, -1, 33.5))],
                  "| wing tip", [round(v, 1) for v in wpt("leftWingFinger2", (0, 42, 0))])
        for nm in ("leftFoot", "rightFoot"):
            print(nm, "sole y =", round(wpt(nm, (0, 3.5, 0))[1], 2), "(ground = 24)")
        for nm in ("leftHand", "rightHand"):
            kn = (0, G.L_HD + 1.5, 0) if DIMORPH else (0, 24.5, 0)
            print(nm, "knuckle y =", round(wpt(nm, kn)[1], 2), "z", round(wpt(nm, kn)[2], 1), "(ground = 24)")
        if PTERO:
            print("seat", [round(v, 2) for v in wpt("saddle", (0, -1.5, 0))], "| shoulder", [round(v, 1) for v in wpt("leftUpperArm", (0, 0, 0))])
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H)
        return
    if QUAD:
        print("rig", G.RIG, "| head front z", round(min(wpt(c["part"], (c["x"], 0, c["z"]))[2] for c in CUBES if c["part"] == "head"), 1))
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H)
        return
    if DUNK:
        print("head top", round(24 - wpt("head", (0, -4, -8))[1], 1), "px | snout z", round(wpt("head", (0, 0, -23))[2], 1),
              "| tail fin tip z", round(wpt("flukeUpper", (0, 0, 26))[2], 1), "| belly y", round(wpt("ribcage", (0, 4.5, 5))[1], 2), "(hitbox bottom = 24)")
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H,
              "| PNG", TEX_W * RES, "x", TEX_H * RES)
        return
    if MOSA:
        print("head top", round(24 - wpt("head", (0, -8, -8))[1], 1), "px | snout z", round(wpt("head", (0, 0, -28))[2], 1),
              "| fluke tip z", round(wpt("flukeLower", (0, 0, 20))[2], 1), "| belly y", round(wpt("ribcage", (0, 7, 0))[1], 2), "(hitbox bottom = 24)")
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H,
              "| PNG", TEX_W * RES, "x", TEX_H * RES)
        return
    if TREX or SCORP or DIST or VREX or INDO or DILO or TEMP or OVI or RAPTOR or BARY or GIGA or SPINO or CARNO or ALLO or CERATO or HERRERA or COMPY or MICRO or GALLI or HYPSI or PACHY or THERI or SUCHO or MICROCERA:
        print("head top", round(24 - wpt("head", (0, -10, -8))[1], 1), "px | snout z", round(wpt("head", (0, 0, -36))[2], 1),
              "| tail tip z", round(wpt("tail10", (0, 0, 11))[2], 1))
        for nm in ("leftFoot", "rightFoot"):
            print(nm, "sole y =", round(wpt(nm, (0, 3.5, 0))[1], 2), "(ground = 24)")
        print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H)
        return
    for nm in ("leftFoot", "rightFoot"):
        print(nm, "sole y =", round(wpt(nm, (0, 3.25, 0))[1], 2), "(ground = 24)")
    print("head top", round(24 - wpt("head", (0, -9, -6))[1], 1), "px | snout z", round(wpt("head", (0, 0, -33))[2], 1),
          "| tail tip z", round(wpt("tail10", (0, 0, 11))[2], 1), "y", round(24 - wpt("tail10", (0, 0, 11))[1], 1))
    print("hand claw height", round(24 - wpt("leftClaw1_3", (0, 1.5, 0))[1], 1),
          "| toe claw height", round(24 - wpt("leftToeClaw1_2", (0, 1.25, 0))[1], 1))
    print("cubes", len(CUBES), "parts", len(G.PARTS), "| UV", TEX_W, "x", USED_H, "-> declared", TEX_W, "x", TEX_H,
          "| PNG", TEX_W * RES, "x", TEX_H * RES)

# ------------------------------------------------------------------ texel field generation
def part_grad(p):
    ys = [c["y"] for c in p["cubes"]] + [c["y"] + c["h"] for c in p["cubes"]]
    return min(ys), max(ys)

PART_EXT = {p["name"]: part_grad(p) if p["cubes"] else (0, 1) for p in G.PARTS}
PART_INDEX = {p["name"]: i for i, p in enumerate(G.PARTS)}
REGIONS = ["body", "neck", "head", "tail", "leg", "foot", "arm", "tooth", "claw", "spike", "quill", "wing"]
MATS = ["skin", "mouth", "tongue", "eye", "nostril", "tooth", "claw", "spike", "quill", "horn", "lid", "spikebase",
        "scute", "feather", "dome", "lip", "crest", "frill", "frillrib", "beak", "mask", "plume", "flight", "shaft",
        "membrane", "sail", "sailrib", "saddle", "strap", "buckle", "plate", "club"]

def gen_texels():
    rows = []
    for ci, c in enumerate(CUBES):
        p = G.BYNAME[c["part"]]; Mw = M[c["part"]]
        y0, y1 = PART_EXT[c["part"]]
        for fi, f in enumerate(FACES):
            u0, v0, fw, fh, O, ds, dt, n = face_geom(c, f)
            if fw * RES < 1e-6 or fh * RES < 1e-6: continue
            # every texel the face samples - also the partly covered edge texels of a face that does not start / end
            # on a texel boundary (1/8-unit cubes at 4 px per unit, 1/3-unit cubes at 3): left blank they are holes
            px0, py0 = int(math.floor(u0 * RES + 1e-3)), int(math.floor(v0 * RES + 1e-3))
            nx = int(math.ceil((u0 + fw) * RES - 1e-3)) - px0; ny = int(math.ceil((v0 + fh) * RES - 1e-3)) - py0
            ii, jj = np.meshgrid(np.arange(nx), np.arange(ny))
            if abs(u0 * RES - px0) < 1e-9 and abs(v0 * RES - py0) < 1e-9:     # on the texel grid (the usual case)
                s = (ii.ravel() + 0.5) / RES; t = (jj.ravel() + 0.5) / RES
            else:
                s = np.clip((px0 + ii.ravel() + 0.5) / RES - u0, 0, fw); t = np.clip((py0 + jj.ravel() + 0.5) / RES - v0, 0, fh)
            L = np.array(O)[None] + s[:, None] * np.array(ds)[None] + t[:, None] * np.array(dt)[None]
            W = (Mw[:3, :3] @ L.T).T + Mw[:3, 3]
            Nw = Mw[:3, :3] @ np.array(n, float)
            mat = c["faces"].get(f, c["mat"])
            k = len(s)
            # gradient along part growth axis (teeth/claws/spikes/quills)
            ext = max(1e-3, max(abs(y0), abs(y1)))
            g = np.abs(L[:, 1]) / ext
            if "chain" in p:
                g = (p["chain"][0] + g * (p["chain"][1] - p["chain"][0]))
            rows.append(dict(px=(px0 + ii.ravel()).astype(np.int32), py=(py0 + jj.ravel()).astype(np.int32),
                             W=W, L=L, N=np.repeat(Nw[None], k, 0), s=s, t=t, fw=np.full(k, fw), fh=np.full(k, fh),
                             mat=np.full(k, MATS.index(mat)), reg=np.full(k, REGIONS.index(p["region"])),
                             face=np.full(k, fi), cube=np.full(k, ci), g=np.clip(g, 0, 1),
                             part=np.full(k, PART_INDEX[c["part"]])))
    T = {key: np.concatenate([r[key] for r in rows]) for key in rows[0]}
    return T

# claw chain gradient bookkeeping
for p in G.PARTS:
    if p["region"] == "claw":
        base, k = p["name"].rsplit("_", 1)
        n = sum(1 for q in G.PARTS if q["name"].startswith(base + "_"))
        p["chain"] = (int(k) / n, (int(k) + 1) / n)

# ------------------------------------------------------------------ noise
def hash3(ix, iy, iz, seed=0):
    h = (ix.astype(np.int64) * 73856093) ^ (iy.astype(np.int64) * 19349663) ^ (iz.astype(np.int64) * 83492791) ^ (seed * 2654435761)
    h = (h ^ (h >> 13)) * 1274126177
    h = h ^ (h >> 16)
    return (h & 0xFFFFFF).astype(np.float64) / float(0xFFFFFF)

def cellular(P, seed=0):
    base = np.floor(P).astype(np.int64)
    F1 = np.full(len(P), 9.0); F2 = np.full(len(P), 9.0); ID = np.zeros(len(P))
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                cx, cy, cz = base[:, 0] + dx, base[:, 1] + dy, base[:, 2] + dz
                jx = hash3(cx, cy, cz, seed); jy = hash3(cx, cy, cz, seed + 1); jz = hash3(cx, cy, cz, seed + 2)
                d = np.sqrt((cx + jx - P[:, 0]) ** 2 + (cy + jy - P[:, 1]) ** 2 + (cz + jz - P[:, 2]) ** 2)
                closer = d < F1
                F2 = np.where(closer, F1, np.minimum(F2, d))
                ID = np.where(closer, jx, ID)
                F1 = np.where(closer, d, F1)
    return F1, F2, ID

def brick_cells(P, seed=0, jitter=0.55):
    """Chebyshev cellular noise -> squarish voxel bricks. Returns F1, F2, cell id, feature point."""
    base = np.floor(P).astype(np.int64)
    n = len(P)
    F1 = np.full(n, 9.0); F2 = np.full(n, 9.0); ID = np.zeros(n); FP = np.zeros((n, 3))
    for dx in (-1, 0, 1):
        for dy in (-1, 0, 1):
            for dz in (-1, 0, 1):
                cx, cy, cz = base[:, 0] + dx, base[:, 1] + dy, base[:, 2] + dz
                jx = 0.5 + (hash3(cx, cy, cz, seed) - 0.5) * jitter
                jy = 0.5 + (hash3(cx, cy, cz, seed + 1) - 0.5) * jitter
                jz = 0.5 + (hash3(cx, cy, cz, seed + 2) - 0.5) * jitter
                fx, fy, fz = cx + jx, cy + jy, cz + jz
                d = np.maximum(np.maximum(np.abs(fx - P[:, 0]), np.abs(fy - P[:, 1])), np.abs(fz - P[:, 2]))
                closer = d < F1
                F2 = np.where(closer, F1, np.minimum(F2, d))
                ID = np.where(closer, hash3(cx, cy, cz, seed + 5), ID)
                FP[closer] = np.stack([fx, fy, fz], 1)[closer]
                F1 = np.where(closer, d, F1)
    return F1, F2, ID, FP

def vnoise(P, seed=0):
    i = np.floor(P).astype(np.int64); f = P - i
    f = f * f * (3 - 2 * f)
    out = 0
    for dx in (0, 1):
        for dy in (0, 1):
            for dz in (0, 1):
                w = (f[:, 0] if dx else 1 - f[:, 0]) * (f[:, 1] if dy else 1 - f[:, 1]) * (f[:, 2] if dz else 1 - f[:, 2])
                out = out + w * hash3(i[:, 0] + dx, i[:, 1] + dy, i[:, 2] + dz, seed)
    return out

def fbm(P, oct=4, seed=0):
    a, s, tot = 1.0, 1.0, 0.0
    out = 0
    for o in range(oct):
        out = out + a * vnoise(P * s, seed + o * 7)
        tot += a; a *= 0.5; s *= 2.03
    return out / tot

def sstep(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)

def chunked(fn, P, n=600000):
    outs = [fn(P[i:i + n]) for i in range(0, len(P), n)]
    if isinstance(outs[0], tuple):
        return tuple(np.concatenate([o[k] for o in outs]) for k in range(len(outs[0])))
    return np.concatenate(outs)

# ------------------------------------------------------------------ ambient occlusion
def cube_world_aabb(c):
    Mw = M[c["part"]]
    xs = [c["x"], c["x"] + c["w"]]; ys = [c["y"], c["y"] + c["h"]]; zs = [c["z"], c["z"] + c["d"]]
    pts = np.array([[a, b, d] for a in xs for b in ys for d in zs])
    W = (Mw[:3, :3] @ pts.T).T + Mw[:3, 3]
    return W.min(0), W.max(0)

def compute_ao(T):
    n = len(T["W"])
    ao = np.ones(n)
    inv = {p["name"]: np.linalg.inv(M[p["name"]]) for p in G.PARTS}
    boxes = [cube_world_aabb(c) for c in CUBES]
    # feather tufts are only shown on one variant: they never shade the skin under them
    # (nor do the Mutadon's wing membranes: they are only folded against the body on the ground, spread in the air)
    occluder = np.array([c["mat"] not in ("feather", "membrane") for c in CUBES])
    bmin = np.array([b[0] for b in boxes]); bmax = np.array([b[1] for b in boxes])
    rs = np.random.default_rng(3)
    dirs = rs.normal(size=(10, 3)); dirs /= np.linalg.norm(dirs, axis=1, keepdims=True)
    dist = np.array([0.9, 1.6, 2.6, 3.8, 1.2, 2.0, 3.2, 4.6, 1.4, 2.9])
    # group texels by (cube, face)
    key = T["cube"] * 6 + T["face"]
    order = np.argsort(key, kind="stable")
    ks = key[order]
    bounds = np.flatnonzero(np.diff(ks)) + 1
    groups = np.split(order, bounds)
    for idx in groups:
        Wp = T["W"][idx]; Nn = T["N"][idx[0]]
        lo = Wp.min(0) - 5; hi = Wp.max(0) + 5
        cand = np.flatnonzero(np.all(bmax >= lo, 1) & np.all(bmin <= hi, 1) & occluder)
        if len(cand) == 0: continue
        occ = np.zeros(len(idx))
        for dvec, dd in zip(dirs, dist):
            dv = dvec if np.dot(dvec, Nn) > 0 else -dvec
            dv = 0.55 * Nn + 0.45 * dv
            dv /= np.linalg.norm(dv)
            S = Wp + Nn * 0.15 + dv * dd
            inside = np.zeros(len(idx), bool)
            for ci in cand:
                c = CUBES[ci]; Iv = inv[c["part"]]
                Lp = (Iv[:3, :3] @ S.T).T + Iv[:3, 3]
                inside |= ((Lp[:, 0] > c["x"]) & (Lp[:, 0] < c["x"] + c["w"]) & (Lp[:, 1] > c["y"]) &
                           (Lp[:, 1] < c["y"] + c["h"]) & (Lp[:, 2] > c["z"]) & (Lp[:, 2] < c["z"] + c["d"]))
            occ += inside * (1.4 - dd * 0.2)
        ao[idx] = np.clip(1 - occ / 7.0, 0, 1)
    return ao

# ------------------------------------------------------------------ palettes (from the concept sheet)
VARIANTS = {
    # name: base skin, stripe/blotch colour, belly, accent spots, spike light/dark, claw dark/light, eye ring, iris, mouth
    "classic_white":  dict(base=(214, 210, 202), stripe=(58, 58, 62), belly=(228, 224, 216), accent=(150, 146, 140),
                           spike_l=(232, 228, 220), spike_d=(52, 52, 56), claw0=(20, 20, 22), claw1=(70, 70, 74),
                           ring=(40, 40, 44), iris=((255, 60, 40), (170, 12, 10)), stripe_amt=0.85, blotch_amt=0.6),
    "albino":         dict(base=(240, 237, 232), stripe=(206, 198, 196), belly=(246, 244, 240), accent=(226, 220, 216),
                           spike_l=(248, 246, 242), spike_d=(214, 204, 200), claw0=(190, 182, 170), claw1=(236, 230, 220),
                           ring=(212, 184, 186), iris=((255, 120, 140), (200, 40, 70)), stripe_amt=0.45, blotch_amt=0.3),
    "black_edition":  dict(base=(34, 34, 38), stripe=(150, 150, 156), belly=(52, 52, 58), accent=(84, 84, 90),
                           spike_l=(40, 40, 44), spike_d=(196, 196, 200), claw0=(14, 14, 16), claw1=(70, 70, 76),
                           ring=(10, 10, 12), iris=((255, 50, 36), (160, 8, 8)), stripe_amt=0.6, blotch_amt=0.55),
    "jurassic_camo":  dict(base=(170, 158, 110), stripe=(40, 38, 28), belly=(196, 186, 140), accent=(96, 92, 52),
                           spike_l=(186, 174, 124), spike_d=(44, 40, 30), claw0=(24, 22, 18), claw1=(84, 76, 56),
                           ring=(36, 32, 24), iris=((255, 80, 40), (170, 20, 10)), stripe_amt=0.75, blotch_amt=0.85),
    "snow":           dict(base=(206, 218, 230), stripe=(98, 118, 146), belly=(226, 234, 242), accent=(160, 178, 200),
                           spike_l=(232, 240, 248), spike_d=(80, 100, 128), claw0=(40, 48, 62), claw1=(120, 136, 160),
                           ring=(70, 84, 106), iris=((255, 70, 60), (170, 14, 20)), stripe_amt=0.8, blotch_amt=0.5),
    "desert":         dict(base=(198, 164, 108), stripe=(112, 78, 44), belly=(220, 194, 146), accent=(160, 120, 70),
                           spike_l=(216, 186, 134), spike_d=(96, 64, 36), claw0=(38, 28, 20), claw1=(110, 84, 58),
                           ring=(84, 58, 34), iris=((255, 84, 40), (170, 22, 10)), stripe_amt=0.8, blotch_amt=0.55),
    "jungle":         dict(base=(118, 140, 70), stripe=(34, 46, 26), belly=(170, 180, 112), accent=(80, 100, 46),
                           spike_l=(150, 168, 96), spike_d=(30, 40, 22), claw0=(22, 24, 18), claw1=(80, 86, 56),
                           ring=(26, 34, 20), iris=((255, 70, 40), (170, 16, 10)), stripe_amt=0.85, blotch_amt=0.6),
    "raven":          dict(base=(36, 34, 38), stripe=(150, 22, 28), belly=(58, 30, 34), accent=(96, 18, 24),
                           spike_l=(40, 36, 40), spike_d=(176, 26, 32), claw0=(12, 12, 14), claw1=(64, 60, 64),
                           ring=(120, 14, 20), iris=((255, 50, 30), (180, 10, 8)), stripe_amt=0.85, blotch_amt=0.5,
                           glow_stripes=True),
}
# T. rex coats (from the reference sheet): earthy browns, amber eyes. scars = bite-marked, feather = feather coat colours.
TREX_VARIANTS = {
    "classic":      dict(base=(132, 100, 66), stripe=(54, 38, 26), belly=(186, 160, 118), accent=(104, 78, 50),
                         claw0=(24, 20, 16), claw1=(92, 80, 64), ring=(44, 32, 22), iris=((246, 196, 70), (170, 96, 20)),
                         stripe_amt=0.8, blotch_amt=0.55, eye_glow=110),
    "bite_marked":  dict(base=(98, 88, 74), stripe=(42, 36, 30), belly=(156, 140, 116), accent=(76, 68, 56),
                         claw0=(20, 18, 16), claw1=(84, 76, 66), ring=(36, 30, 24), iris=((240, 184, 64), (160, 88, 18)),
                         stripe_amt=0.7, blotch_amt=0.6, scars=True, eye_glow=110),
    "feathered":    dict(base=(140, 94, 58), stripe=(70, 44, 26), belly=(196, 166, 122), accent=(116, 76, 44),
                         claw0=(24, 20, 16), claw1=(96, 80, 60), ring=(50, 34, 22), iris=((246, 190, 66), (166, 92, 20)),
                         stripe_amt=0.7, blotch_amt=0.5, feather=((156, 104, 62), (66, 42, 26)), eye_glow=110),
    "adult_male":   dict(base=(86, 66, 46), stripe=(30, 22, 16), belly=(150, 124, 90), accent=(64, 48, 32),
                         claw0=(16, 14, 12), claw1=(76, 66, 54), ring=(26, 18, 12), iris=((250, 176, 52), (170, 80, 14)),
                         stripe_amt=0.95, blotch_amt=0.6, eye_glow=110),
    "adult_female": dict(base=(176, 146, 102), stripe=(104, 78, 50), belly=(214, 192, 152), accent=(150, 120, 82),
                         claw0=(30, 26, 20), claw1=(112, 98, 78), ring=(84, 62, 40), iris=((246, 200, 84), (168, 100, 26)),
                         stripe_amt=0.6, blotch_amt=0.45, eye_glow=110),
    "juvenile":     dict(base=(186, 156, 108), stripe=(92, 68, 44), belly=(222, 202, 162), accent=(78, 56, 36),
                         claw0=(40, 34, 26), claw1=(130, 114, 90), ring=(70, 52, 34), iris=((248, 206, 92), (170, 104, 30)),
                         stripe_amt=0.35, blotch_amt=0.95, spots=True, eye_glow=110),
}
for _v in TREX_VARIANTS.values():          # scutes take the skin colours; no spikes on a T. rex
    _v.setdefault("spike_l", _v["base"]); _v.setdefault("spike_d", _v["stripe"])
# Scorpios rex: charcoal-black bony hide, rust/bronze banded venom quills, glowing red slit-pupil eyes
SCORPIOS_VARIANTS = {
    "e750":      dict(base=(46, 43, 45), stripe=(20, 19, 21), belly=(70, 61, 56), accent=(92, 62, 44),
                      spike_l=(118, 78, 50), spike_d=(30, 22, 19), claw0=(14, 12, 12), claw1=(112, 86, 62),
                      ring=(12, 10, 10), iris=((255, 46, 34), (176, 0, 0)), stripe_amt=0.55, blotch_amt=0.5),
    "offspring": dict(base=(62, 55, 52), stripe=(28, 24, 24), belly=(90, 77, 68), accent=(110, 74, 50),
                      spike_l=(138, 94, 60), spike_d=(36, 26, 21), claw0=(20, 16, 14), claw1=(124, 96, 70),
                      ring=(18, 14, 14), iris=((255, 60, 40), (180, 10, 6)), stripe_amt=0.5, blotch_amt=0.6),
}
if TREX:
    VARIANTS = TREX_VARIANTS
if SCORP:
    VARIANTS = SCORPIOS_VARIANTS
# Distortus rex (as in the film and the reference sheet): olive-khaki, deeply wrinkled hide with dark tiger stripes
# over the back and tail and a paler belly; the huge bald dome of the head smooth, sallow and faintly veined
DISTORTUS_VARIANTS = {
    "rebirth": dict(base=(122, 112, 68), stripe=(48, 43, 27), belly=(172, 160, 114), accent=(102, 93, 56),
                    spike_l=(84, 78, 48), spike_d=(44, 40, 26), claw0=(22, 19, 15), claw1=(112, 98, 74),
                    ring=(52, 44, 30), iris=((236, 150, 60), (150, 62, 18)), stripe_amt=0.9, blotch_amt=0.6,
                    dome=((176, 162, 116), (142, 128, 86)), eye_glow=60, wrinkles=True, dorsal_stripes=True),
}
if DIST:
    VARIANTS = DISTORTUS_VARIANTS
# Vastatosaurus rex (King Kong, 2005): pebbly grey-green crocodilian hide, darker bony scutes, a pale grey belly,
# orange eyes. The old male is dark and scarred from fights; the matriarch olive-grey; the juvenile greener and banded.
VREX_VARIANTS = {
    "male":     dict(base=(80, 86, 76), stripe=(44, 48, 42), belly=(142, 142, 126), accent=(62, 68, 60),
                     spike_l=(150, 150, 134), spike_d=(44, 48, 42), claw0=(20, 19, 16), claw1=(118, 110, 92),
                     ring=(36, 38, 30), iris=((250, 150, 40), (160, 66, 10)), stripe_amt=0.35, blotch_amt=0.7,
                     scars=True, eye_glow=90, wrinkles=True, wrinkle_amt=0.2, dorsal_stripes=True),
    "female":   dict(base=(98, 100, 86), stripe=(56, 58, 48), belly=(160, 158, 138), accent=(80, 82, 68),
                     spike_l=(164, 162, 142), spike_d=(56, 58, 48), claw0=(22, 20, 16), claw1=(124, 116, 96),
                     ring=(44, 44, 34), iris=((250, 160, 50), (166, 76, 14)), stripe_amt=0.3, blotch_amt=0.6,
                     eye_glow=90, wrinkles=True, wrinkle_amt=0.2, dorsal_stripes=True),
    "juvenile": dict(base=(92, 104, 80), stripe=(50, 60, 44), belly=(164, 168, 142), accent=(74, 84, 64),
                     spike_l=(156, 160, 136), spike_d=(50, 60, 44), claw0=(24, 22, 18), claw1=(130, 122, 100),
                     ring=(40, 46, 32), iris=((252, 170, 60), (170, 84, 16)), stripe_amt=0.85, blotch_amt=0.5,
                     eye_glow=90, wrinkles=True, wrinkle_amt=0.3, dorsal_stripes=True),
}
if VREX:
    VARIANTS = VREX_VARIANTS
# Indoraptor (Jurassic World: Fallen Kingdom): glossy black scales, a broken golden stripe from the jaw along the neck
# and flank onto the tail (plus gold flecks around it), a dark charcoal belly, amber-gold eyes, dark claws
INDO_VARIANTS = {
    "prototype": dict(base=(44, 44, 50), stripe=(20, 20, 24), belly=(66, 64, 66), accent=(54, 54, 62),
                      spike_l=(52, 52, 58), spike_d=(14, 14, 16), claw0=(12, 12, 13), claw1=(84, 78, 70),
                      ring=(12, 12, 14), iris=((255, 200, 72), (196, 116, 22)), stripe_amt=0.45, blotch_amt=0.45,
                      eye_glow=160, gold=((206, 146, 40), (240, 196, 92), (120, 78, 22)), gloss=True),
}
if INDO:
    VARIANTS = INDO_VARIANTS
# Dilophosaurus (an original look for this mod): warm sandy-ochre hide with dark umber saddles over the back and
# tail, a cream belly and throat; bone-white crests with dark rims; the frill a deep teal-blue membrane on golden ribs
# with a row of pale eye-spots near the edge; amber-green eyes
DILO_VARIANTS = {
    "wild": dict(base=(176, 142, 92), stripe=(70, 48, 32), belly=(226, 210, 176), accent=(150, 118, 76),
                 spike_l=(222, 212, 190), spike_d=(64, 52, 42), claw0=(28, 24, 20), claw1=(120, 104, 84),
                 ring=(58, 42, 30), iris=((214, 196, 70), (120, 132, 36)), stripe_amt=0.92, blotch_amt=0.45,
                 dorsal_stripes=True, eye_glow=120,
                 crest=((214, 198, 168), (120, 84, 54), (52, 36, 26)),
                 frill=((26, 82, 98), (44, 128, 140), (232, 226, 190)), frillrib=((150, 118, 58), (70, 52, 30))),
}
if DILO:
    VARIANTS = DILO_VARIANTS
# Mutadon (an original flying raptor, built to its creator's Blender render): a voxel "digital camo" of white, pale
# grey, slate and blue-black, paler underneath; a blue-black head with dark spines and small amber eyes; leathery wing
# membranes in rust-orange mottled with dark brown, the camo running out along the arm and finger bones
TEMP_VARIANTS = {
    "storm": dict(base=(178, 181, 187), stripe=(34, 38, 50), belly=(236, 237, 239), accent=(104, 108, 118),
                  spike_l=(46, 54, 76), spike_d=(14, 16, 22), claw0=(14, 14, 18), claw1=(72, 74, 82),
                  ring=(14, 16, 24), iris=((240, 196, 70), (176, 112, 24)), stripe_amt=0.0, blotch_amt=0.0,
                  eye_glow=120,
                  camo=((236, 237, 239), (180, 183, 189), (106, 110, 120), (34, 38, 50)),
                  head=((30, 37, 54), (58, 70, 96), (15, 18, 27)),
                  membrane=((232, 140, 64), (206, 104, 38), (150, 70, 28), (88, 40, 20))),
}
if TEMP:
    VARIANTS = TEMP_VARIANTS
# Oviraptor (this mod's own design, coloured after its creator's concept sheet): a coat of dark slate-brown feathers
# with pale cream-tan edges and barring, paler underneath; long barred flight feathers on the arms and the tail fan;
# grey-brown scaly shins and feet, a dark grey horn beak and orange eyes. The male has a big red-orange casque and a
# bright blue face; the female a smaller dusky-brown casque and a grey-blue face.
OVI_VARIANTS = {
    "male":   dict(base=(118, 106, 94), stripe=(58, 52, 48), belly=(168, 156, 138), accent=(92, 82, 72),
                   spike_l=(196, 170, 132), spike_d=(52, 48, 46), claw0=(24, 22, 20), claw1=(116, 104, 88),
                   ring=(30, 30, 36), iris=((250, 160, 40), (184, 80, 12)), stripe_amt=0.0, blotch_amt=0.0,
                   eye_glow=110,
                   coat=((52, 50, 54), (92, 82, 76), (150, 128, 102), (218, 198, 162)),
                   face=((46, 108, 178), (92, 160, 214), (30, 56, 98)),
                   crest=((236, 108, 46), (160, 40, 26), (96, 26, 20)),
                   feather=((52, 48, 48), (204, 178, 136)),
                   flight=((34, 32, 34), (96, 82, 70), (214, 192, 152)),
                   beak=((58, 58, 62), (124, 120, 116))),
    "female": dict(base=(122, 112, 100), stripe=(62, 56, 50), belly=(176, 164, 146), accent=(96, 86, 76),
                   spike_l=(190, 168, 136), spike_d=(56, 52, 48), claw0=(26, 24, 22), claw1=(118, 106, 90),
                   ring=(34, 34, 38), iris=((236, 150, 46), (170, 76, 16)), stripe_amt=0.0, blotch_amt=0.0,
                   eye_glow=110,
                   coat=((64, 60, 58), (104, 94, 84), (158, 140, 116), (220, 204, 172)),
                   face=((96, 118, 140), (138, 156, 172), (60, 72, 88)),
                   crest=((168, 130, 98), (104, 76, 58), (62, 46, 36)),
                   feather=((62, 56, 54), (200, 180, 146)),
                   flight=((44, 40, 40), (108, 94, 80), (212, 194, 158)),
                   beak=((70, 68, 70), (134, 128, 122))),
}
if OVI:
    VARIANTS = OVI_VARIANTS
# Velociraptor (an original look for this mod): a sandy-khaki hide with dark brown tiger bands over the back and tail,
# a cream belly and throat; a dark slate band from behind the eye along the neck and flank onto the tail; pale quills
# with dark roots; dark claws; amber-yellow eyes
RAPTOR_VARIANTS = {
    # Slate: cool grey with a blue band from the eye down the flank
    "slate": dict(base=(132, 136, 136), stripe=(52, 56, 62), belly=(210, 210, 202), accent=(108, 112, 114),
                  spike_l=(196, 198, 196), spike_d=(48, 52, 58), claw0=(22, 22, 24), claw1=(100, 100, 98),
                  ring=(40, 42, 46), iris=((250, 204, 64), (196, 120, 20)), stripe_amt=0.55, blotch_amt=0.35,
                  dorsal_stripes=True, eye_glow=120,
                  gold=((44, 90, 160), (74, 128, 198), (28, 56, 104)), solid_band=True, band_width=1.7),
    # Fern: olive green with bold black tiger bands and a dark band along the flank
    "fern": dict(base=(116, 122, 74), stripe=(32, 32, 24), belly=(200, 196, 152), accent=(96, 102, 62),
                 spike_l=(184, 184, 140), spike_d=(40, 40, 30), claw0=(20, 20, 18), claw1=(96, 94, 78),
                 ring=(34, 36, 26), iris=((230, 220, 80), (150, 150, 30)), stripe_amt=0.95, blotch_amt=0.45,
                 dorsal_stripes=True, eye_glow=120,
                 gold=((40, 44, 30), (62, 66, 44), (24, 26, 18))),
    # Dune: sandy khaki with dark brown bands and a dark slate band
    "dune": dict(base=(186, 158, 108), stripe=(70, 50, 34), belly=(232, 220, 190), accent=(158, 130, 86),
                 spike_l=(206, 190, 158), spike_d=(66, 52, 40), claw0=(22, 20, 18), claw1=(104, 92, 78),
                 ring=(46, 38, 30), iris=((250, 204, 64), (196, 120, 20)), stripe_amt=0.85, blotch_amt=0.4,
                 dorsal_stripes=True, eye_glow=120,
                 gold=((62, 70, 80), (86, 96, 108), (40, 44, 52))),
    # Ember: reddish-brown with dark maroon bands and a crimson band along the flank
    "ember": dict(base=(156, 98, 66), stripe=(64, 30, 24), belly=(218, 194, 164), accent=(132, 80, 52),
                  spike_l=(214, 184, 150), spike_d=(70, 36, 28), claw0=(22, 18, 16), claw1=(104, 84, 70),
                  ring=(50, 28, 22), iris=((252, 176, 52), (190, 90, 16)), stripe_amt=0.8, blotch_amt=0.45,
                  dorsal_stripes=True, eye_glow=120,
                  gold=((150, 40, 34), (186, 66, 50), (96, 24, 20)), solid_band=True, band_width=1.7),
}
if RAPTOR:
    VARIANTS = RAPTOR_VARIANTS
# Baryonyx: "fallen_kingdom" as in Jurassic World: Fallen Kingdom (drab grey, a greyish-black back flecked with
# turquoise scales, a cream-white belly, turquoise round the eyes) and three natural river-hunter schemes.
# back = colour the dorsal side darkens to; flecks = (colour, share of the back's scales); mask = dark eye-to-snout band
BARY_VARIANTS = {
    "fallen_kingdom": dict(base=(126, 126, 120), stripe=(62, 64, 66), belly=(222, 214, 192), accent=(108, 110, 106),
                           spike_l=(92, 94, 94), spike_d=(40, 42, 44), claw0=(22, 22, 24), claw1=(104, 102, 96),
                           ring=(40, 132, 140), iris=((236, 214, 120), (176, 140, 50)), stripe_amt=0.35, blotch_amt=0.35,
                           eye_glow=120, back=(50, 52, 56), back_amt=0.85, flecks=((70, 176, 176), 0.22)),
    # Riverine: olive green with dark bands over the back, a cream belly and a rust-red patch round each eye
    "riverine": dict(base=(108, 120, 72), stripe=(42, 50, 30), belly=(208, 202, 160), accent=(92, 104, 60),
                     spike_l=(120, 128, 84), spike_d=(40, 46, 30), claw0=(22, 22, 18), claw1=(98, 96, 78),
                     ring=(150, 56, 40), iris=((232, 200, 80), (170, 120, 30)), stripe_amt=0.8, blotch_amt=0.45,
                     dorsal_stripes=True, eye_glow=120, back=(76, 88, 50), back_amt=0.5),
    # Sandbar: pale sand with grey-brown saddles, a white belly and a dark band through the eye (like a heron)
    "sandbar": dict(base=(184, 160, 120), stripe=(98, 84, 66), belly=(234, 228, 210), accent=(160, 138, 102),
                    spike_l=(170, 150, 116), spike_d=(80, 68, 54), claw0=(26, 24, 20), claw1=(110, 100, 86),
                    ring=(62, 54, 46), iris=((240, 196, 70), (180, 110, 24)), stripe_amt=0.75, blotch_amt=0.35,
                    dorsal_stripes=True, eye_glow=120, back=(146, 124, 92), back_amt=0.45, mask=(70, 60, 50)),
    # Umber: dark mud-brown with rusty orange bands and a buff belly
    "umber": dict(base=(90, 66, 48), stripe=(156, 84, 44), belly=(200, 174, 136), accent=(74, 54, 40),
                  spike_l=(110, 82, 60), spike_d=(44, 32, 24), claw0=(20, 16, 14), claw1=(100, 84, 70),
                  ring=(36, 26, 20), iris=((250, 180, 60), (190, 96, 20)), stripe_amt=0.7, blotch_amt=0.4,
                  dorsal_stripes=True, eye_glow=120, back=(66, 48, 36), back_amt=0.5),
}
if BARY:
    VARIANTS = BARY_VARIANTS
# Giganotosaurus. "dominion": the film's look (Jurassic World Dominion) - grey-green with dark dull-green stripes over
# the back and tail, a pale dull-green belly, yellow eyes, darker bony spikes, and the battle scars down its face.
# The other three are natural colour schemes for a big South American predator: "patagonia" (rust-ochre with dark
# brown bands, a cream belly - the arid Patagonian plains), "ash" (pale ash-grey mottled with charcoal blotches) and
# "umber" (dark chocolate brown, near-black down the spine, a tan belly, amber eyes).
GIGA_VARIANTS = {
    "dominion":  dict(base=(104, 110, 94), stripe=(50, 60, 46), belly=(170, 174, 146), accent=(86, 94, 76),
                      spike_l=(118, 106, 84), spike_d=(44, 46, 38), claw0=(30, 30, 32), claw1=(96, 96, 98),
                      ring=(42, 46, 38), iris=((246, 214, 70), (186, 140, 24)), stripe_amt=0.85, blotch_amt=0.55,
                      dorsal_stripes=True, scars=True, joker=True, eye_glow=100),
    "patagonia": dict(base=(162, 112, 68), stripe=(76, 46, 28), belly=(222, 200, 160), accent=(136, 92, 54),
                      spike_l=(196, 164, 120), spike_d=(64, 40, 26), claw0=(26, 22, 18), claw1=(104, 90, 72),
                      ring=(70, 44, 28), iris=((250, 196, 60), (176, 104, 18)), stripe_amt=0.9, blotch_amt=0.45,
                      dorsal_stripes=True, eye_glow=100),
    "ash":       dict(base=(154, 152, 146), stripe=(66, 64, 64), belly=(214, 210, 200), accent=(84, 82, 82),
                      spike_l=(196, 192, 182), spike_d=(52, 50, 50), claw0=(24, 24, 26), claw1=(98, 96, 94),
                      ring=(52, 50, 50), iris=((236, 186, 70), (170, 98, 22)), stripe_amt=0.35, blotch_amt=1.0,
                      spots=True, eye_glow=100),
    "umber":     dict(base=(84, 60, 44), stripe=(36, 26, 20), belly=(170, 140, 104), accent=(108, 76, 52),
                      spike_l=(150, 124, 94), spike_d=(30, 22, 18), claw0=(18, 16, 14), claw1=(86, 76, 64),
                      ring=(30, 22, 16), iris=((250, 160, 50), (176, 74, 14)), stripe_amt=0.75, blotch_amt=0.5,
                      dorsal_stripes=True, eye_glow=100),
}
if GIGA:
    VARIANTS = GIGA_VARIANTS
# Spinosaurus: one look after the film (Jurassic Park III) and three natural colour schemes. sail = (root, membrane,
# top edge), sail_bands = dark bars down the sail between the spines, sail_spots = dark spots on it, rib = spine colours
SPINO_VARIANTS = {
    # Isla Sorna (the film): grey-brown with darker bands over the back, a pale belly; a rust-red sail with dark bars
    "isla_sorna": dict(base=(118, 108, 92), stripe=(62, 54, 44), belly=(186, 176, 156), accent=(98, 90, 76),
                       spike_l=(150, 140, 120), spike_d=(60, 52, 42), claw0=(24, 22, 20), claw1=(104, 96, 84),
                       ring=(46, 40, 34), iris=((242, 190, 60), (170, 96, 18)), stripe_amt=0.75, blotch_amt=0.5,
                       dorsal_stripes=True, eye_glow=110,
                       sail=((110, 96, 80), (168, 76, 50), (96, 38, 28)), sail_bands=(70, 34, 26), sail_spots=False,
                       rib=((206, 190, 160), (92, 74, 60))),
    # Kem Kem: sandy ochre with brown bands, a cream belly; an ochre sail barred dark brown, rusty at the top
    "kem_kem": dict(base=(186, 150, 100), stripe=(104, 72, 42), belly=(230, 214, 178), accent=(160, 124, 80),
                    spike_l=(214, 192, 150), spike_d=(96, 66, 40), claw0=(28, 22, 18), claw1=(116, 98, 78),
                    ring=(84, 60, 36), iris=((246, 196, 70), (176, 100, 22)), stripe_amt=0.8, blotch_amt=0.45,
                    dorsal_stripes=True, eye_glow=110,
                    sail=((176, 140, 92), (206, 158, 86), (150, 74, 38)), sail_bands=(110, 70, 38), sail_spots=False,
                    rib=((232, 216, 184), (120, 92, 60))),
    # Nile: dark olive like a Nile crocodile, mottled, a yellowish belly; an olive sail with pale yellow bars
    "nile": dict(base=(94, 102, 70), stripe=(40, 46, 30), belly=(190, 182, 126), accent=(74, 82, 54),
                 spike_l=(170, 168, 120), spike_d=(40, 46, 30), claw0=(22, 22, 18), claw1=(100, 100, 80),
                 ring=(34, 38, 26), iris=((220, 210, 80), (130, 140, 30)), stripe_amt=0.6, blotch_amt=0.85,
                 dorsal_stripes=True, eye_glow=110,
                 sail=((90, 98, 66), (110, 118, 70), (60, 66, 40)), sail_bands=(196, 186, 104), sail_spots=True,
                 rib=((190, 184, 140), (66, 70, 46))),
    # Crimson: dark slate with black bands and a pale grey belly; a scarlet display sail, black-rimmed and spotted
    "crimson": dict(base=(72, 74, 82), stripe=(28, 28, 32), belly=(170, 166, 160), accent=(58, 60, 68),
                    spike_l=(150, 148, 146), spike_d=(30, 30, 34), claw0=(16, 16, 18), claw1=(92, 90, 92),
                    ring=(24, 24, 28), iris=((255, 176, 46), (190, 80, 12)), stripe_amt=0.85, blotch_amt=0.4,
                    dorsal_stripes=True, eye_glow=120,
                    sail=((70, 70, 78), (192, 40, 36), (34, 20, 22)), sail_bands=(120, 20, 22), sail_spots=True,
                    rib=((176, 168, 164), (40, 36, 38))),
}
if SPINO:
    VARIANTS = SPINO_VARIANTS
# Suchomimus: "chaos_theory" - the series look (Jurassic World: Chaos Theory, season 2): orange with dark leopard-like
# rosettes over the neck, body and tail, a lime-green belly, glossy black feet and red-orange eyes; and three natural
# schemes for the river deltas of the Elrhaz Formation (Niger): "tenere" (sandy ochre with brown bands and a dark band
# through the eye, like a heron), "delta" (olive green mottled darker, like the crocodiles it shared the rivers with)
# and "slate" (dark blue-grey barred with yellow, a pale yellow belly). The low back ridge is painted like the
# Spinosaurus' sail (sail = root, skin, top edge; sail_bands; rib = the spines); feet = the colour of the feet.
SUCHO_VARIANTS = {
    "chaos_theory": dict(base=(204, 110, 46), stripe=(58, 30, 20), belly=(168, 196, 72), accent=(74, 38, 22),
                         spike_l=(214, 150, 96), spike_d=(64, 34, 22), claw0=(20, 18, 18), claw1=(98, 88, 80),
                         ring=(54, 26, 18), iris=((242, 100, 40), (168, 38, 16)), stripe_amt=0.5, blotch_amt=1.0,
                         spots=True, eye_glow=120, feet=(24, 24, 26),
                         sail=((196, 104, 44), (214, 122, 54), (110, 52, 26)), sail_bands=(66, 34, 22), sail_spots=True,
                         rib=((226, 190, 150), (96, 58, 36))),
    "tenere":       dict(base=(184, 150, 104), stripe=(96, 66, 40), belly=(230, 216, 184), accent=(160, 124, 82),
                         spike_l=(208, 186, 146), spike_d=(90, 62, 38), claw0=(26, 22, 18), claw1=(112, 98, 80),
                         ring=(76, 54, 34), iris=((244, 196, 70), (176, 104, 22)), stripe_amt=0.85, blotch_amt=0.45,
                         dorsal_stripes=True, eye_glow=110, mask=(80, 58, 40),
                         sail=((178, 142, 98), (198, 142, 84), (138, 78, 42)), sail_bands=(108, 70, 40), sail_spots=False,
                         rib=((232, 214, 180), (120, 90, 58))),
    "delta":        dict(base=(96, 104, 66), stripe=(38, 44, 28), belly=(196, 188, 136), accent=(78, 86, 52),
                         spike_l=(160, 160, 116), spike_d=(40, 46, 30), claw0=(22, 22, 18), claw1=(98, 98, 78),
                         ring=(34, 40, 26), iris=((224, 206, 76), (140, 136, 28)), stripe_amt=0.6, blotch_amt=0.9,
                         dorsal_stripes=True, eye_glow=110, back=(62, 70, 42), back_amt=0.6,
                         sail=((92, 100, 64), (120, 116, 66), (64, 70, 40)), sail_bands=(176, 168, 100), sail_spots=False,
                         rib=((188, 182, 136), (64, 68, 44))),
    "slate":        dict(base=(66, 76, 98), stripe=(204, 168, 62), belly=(222, 206, 146), accent=(54, 62, 82),
                         spike_l=(150, 154, 166), spike_d=(34, 38, 50), claw0=(18, 18, 22), claw1=(92, 92, 100),
                         ring=(30, 34, 46), iris=((246, 210, 80), (190, 130, 24)), stripe_amt=0.75, blotch_amt=0.35,
                         dorsal_stripes=True, eye_glow=120, back=(42, 48, 66), back_amt=0.55,
                         sail=((66, 76, 98), (82, 96, 132), (34, 38, 56)), sail_bands=(204, 168, 62), sail_spots=False,
                         rib=((176, 178, 186), (46, 50, 66))),
}
if SUCHO:
    VARIANTS = SUCHO_VARIANTS
# Carnotaurus: the film look (Fallen Kingdom / Camp Cretaceous' "Toro": rust-red with dark bands, a pale belly) and
# three natural schemes. spike_l / spike_d colour the horns (root -> tip), scute the tips of the feature scales.
CARNO_VARIANTS = {
    # Toro: rust red with dark maroon-black bands over the back, a cream-tan belly, dark grey-brown horns
    "toro": dict(base=(174, 78, 48), stripe=(46, 20, 18), belly=(214, 178, 140), accent=(140, 58, 38),
                 spike_l=(96, 78, 66), spike_d=(34, 28, 26), claw0=(22, 18, 16), claw1=(100, 86, 74),
                 ring=(40, 18, 14), iris=((252, 176, 48), (196, 84, 14)), stripe_amt=0.95, blotch_amt=0.5,
                 dorsal_stripes=True, eye_glow=120, scute=(176, 112, 84)),
    # Pampas: sandy ochre with brown rosettes and bands, a pale cream belly
    "pampas": dict(base=(190, 152, 98), stripe=(82, 52, 30), belly=(230, 214, 178), accent=(140, 104, 64),
                   spike_l=(206, 190, 160), spike_d=(76, 62, 46), claw0=(26, 22, 18), claw1=(112, 96, 78),
                   ring=(78, 54, 34), iris=((246, 200, 70), (184, 110, 22)), stripe_amt=0.9, blotch_amt=0.9,
                   dorsal_stripes=True, eye_glow=120, scute=(226, 206, 168)),
    # Dusk: the night hunter - dark slate grey with near-black bands, a pale grey belly, yellow-green eyes
    "dusk": dict(base=(98, 102, 108), stripe=(22, 24, 30), belly=(178, 176, 166), accent=(66, 70, 78),
                 spike_l=(150, 148, 140), spike_d=(30, 30, 34), claw0=(16, 16, 18), claw1=(90, 90, 92),
                 ring=(24, 26, 30), iris=((214, 230, 84), (120, 150, 30)), stripe_amt=0.95, blotch_amt=0.45,
                 dorsal_stripes=True, eye_glow=140, scute=(150, 152, 150)),
    # Marsh: olive green with dark brown bands (the coastal swamps it lived in), a straw-yellow belly
    "marsh": dict(base=(120, 126, 74), stripe=(32, 34, 18), belly=(204, 196, 146), accent=(88, 96, 56),
                  spike_l=(170, 160, 126), spike_d=(46, 42, 30), claw0=(20, 20, 16), claw1=(96, 94, 74),
                  ring=(34, 36, 22), iris=((236, 186, 60), (170, 100, 20)), stripe_amt=1.0, blotch_amt=0.55,
                  dorsal_stripes=True, eye_glow=120, scute=(186, 180, 136)),
}
if CARNO:
    VARIANTS = CARNO_VARIANTS
# Allosaurus: "fallen_kingdom" - the film look (Fallen Kingdom / Battle at Big Rock): dusky brown with dark tiger bands
# over the back and tail, a pale tan belly, and the trademark rust-red lacrimal horns; "big_rock" - the darker, bigger
# Big Rock animal (charcoal-brown, blood-red horns and face wash); and two natural Morrison Formation schemes:
# "morrison" (ochre with dark brown rosettes, a cream belly) and "fern" (olive-green with slate bands, for the
# conifer and fern forests). horn = the lacrimal horns (root, tip), face = a wash over the snout and the horns' skin.
ALLO_VARIANTS = {
    "fallen_kingdom": dict(base=(128, 98, 72), stripe=(52, 36, 26), belly=(206, 186, 152), accent=(110, 82, 58),
                           spike_l=(150, 120, 92), spike_d=(52, 38, 28), claw0=(26, 22, 20), claw1=(104, 92, 80),
                           ring=(50, 34, 26), iris=((246, 196, 64), (178, 104, 20)), stripe_amt=0.85, blotch_amt=0.5,
                           dorsal_stripes=True, eye_glow=100, horn=((176, 72, 44), (120, 36, 24)), face=(150, 82, 60)),
    "big_rock":       dict(base=(86, 74, 64), stripe=(34, 28, 24), belly=(176, 160, 136), accent=(74, 62, 54),
                           spike_l=(132, 116, 100), spike_d=(36, 30, 26), claw0=(20, 18, 16), claw1=(96, 86, 76),
                           ring=(30, 24, 20), iris=((250, 182, 52), (186, 88, 16)), stripe_amt=0.8, blotch_amt=0.55,
                           dorsal_stripes=True, scars=True, eye_glow=110, horn=((170, 48, 36), (96, 22, 18)),
                           face=(128, 58, 46)),
    "morrison":       dict(base=(184, 140, 88), stripe=(92, 60, 34), belly=(228, 210, 170), accent=(152, 108, 64),
                           spike_l=(206, 180, 140), spike_d=(86, 58, 34), claw0=(26, 22, 18), claw1=(112, 96, 78),
                           ring=(80, 56, 34), iris=((246, 200, 70), (180, 108, 22)), stripe_amt=0.55, blotch_amt=0.95,
                           spots=True, eye_glow=100, horn=((196, 118, 62), (128, 70, 34)), face=(176, 120, 76)),
    "fern":           dict(base=(108, 112, 74), stripe=(44, 50, 40), belly=(196, 190, 146), accent=(84, 92, 60),
                           spike_l=(168, 160, 122), spike_d=(42, 44, 32), claw0=(20, 20, 16), claw1=(96, 94, 74),
                           ring=(36, 40, 28), iris=((226, 204, 70), (150, 120, 24)), stripe_amt=0.9, blotch_amt=0.5,
                           dorsal_stripes=True, eye_glow=100, horn=((150, 92, 52), (88, 48, 28)), face=(112, 104, 70)),
}
if ALLO:
    VARIANTS = ALLO_VARIANTS
# Ceratosaurus: "fallen_kingdom" - the film look (Fallen Kingdom / Jurassic Park III's riverbank animal): charcoal grey
# with black bands, a smoky belly, and flame-orange horns, brow and osteoderm row; "camp_cretaceous" - the series'
# animal: a blood-red head, a mustard-yellow body barred black; and two natural schemes: "riverbank" (olive brown with
# dark bands, for the river forests where it hunted fish and crocodiles) and "lourinha" (sandy ochre with dark
# rosettes, the Portuguese Late Jurassic). horn = (root, tip) of the nasal horn and the brow hornlets, face = a wash
# over the head (strongest round the horns), scute = the worn tops of the osteoderms.
CERATO_VARIANTS = {
    "fallen_kingdom":  dict(base=(70, 70, 72), stripe=(22, 22, 24), belly=(150, 142, 128), accent=(56, 56, 58),
                            spike_l=(120, 112, 104), spike_d=(30, 28, 28), claw0=(20, 18, 18), claw1=(96, 90, 86),
                            ring=(26, 24, 24), iris=((252, 196, 60), (200, 96, 18)), stripe_amt=0.85, blotch_amt=0.45,
                            dorsal_stripes=True, eye_glow=110, horn=((214, 108, 40), (150, 46, 24)), face=(168, 82, 44),
                            face_amt=0.55, scute=(204, 104, 46)),
    "camp_cretaceous": dict(base=(196, 156, 62), stripe=(30, 26, 22), belly=(226, 206, 146), accent=(176, 132, 48),
                            spike_l=(200, 176, 120), spike_d=(40, 32, 24), claw0=(22, 20, 18), claw1=(100, 90, 80),
                            ring=(40, 26, 20), iris=((246, 200, 70), (180, 100, 18)), stripe_amt=1.0, blotch_amt=0.4,
                            dorsal_stripes=True, eye_glow=110, horn=((176, 48, 34), (98, 24, 18)), face=(172, 44, 32),
                            face_amt=0.85, red_head=True, scute=(150, 60, 36)),
    "riverbank":       dict(base=(110, 96, 64), stripe=(48, 40, 28), belly=(196, 184, 148), accent=(90, 80, 52),
                            spike_l=(168, 156, 124), spike_d=(52, 44, 32), claw0=(22, 20, 16), claw1=(100, 92, 76),
                            ring=(42, 36, 26), iris=((230, 196, 70), (156, 110, 24)), stripe_amt=0.9, blotch_amt=0.6,
                            dorsal_stripes=True, eye_glow=100, horn=((170, 150, 112), (82, 66, 46)), face=(120, 98, 66),
                            face_amt=0.3, scute=(164, 150, 116)),
    "lourinha":        dict(base=(186, 150, 98), stripe=(96, 64, 38), belly=(230, 214, 176), accent=(156, 116, 70),
                            spike_l=(210, 186, 146), spike_d=(90, 62, 36), claw0=(26, 22, 18), claw1=(112, 96, 78),
                            ring=(84, 58, 36), iris=((246, 200, 70), (180, 108, 22)), stripe_amt=0.5, blotch_amt=0.95,
                            spots=True, eye_glow=100, horn=((204, 140, 80), (120, 70, 36)), face=(178, 124, 78),
                            face_amt=0.4, scute=(222, 196, 150)),
}
if CERATO:
    VARIANTS = CERATO_VARIANTS
# Herrerasaurus: "telltale" - the game look (Jurassic Park: The Game): bright red with dark red tiger stripes, yellow
# patches along the flanks and a white underbelly; and three natural schemes for a Late Triassic ambusher:
# "ischigualasto" (dusty ochre with brown bands and a dark mask through the eye, for the floodplains of the Valley of
# the Moon), "woodland" (dark olive-green mottled black, for hunting from cover in the conifer and fern forests) and
# "nightstalker" (charcoal slate with faint bands and a pale grey belly - the night hunter, with bright eye-shine).
HERRERA_VARIANTS = {
    "telltale":      dict(base=(184, 42, 30), stripe=(78, 12, 14), belly=(234, 228, 216), accent=(226, 180, 58),
                          spike_l=(150, 44, 34), spike_d=(70, 20, 18), claw0=(24, 18, 16), claw1=(106, 92, 82),
                          ring=(70, 16, 14), iris=((252, 214, 70), (204, 120, 18)), stripe_amt=1.0, blotch_amt=0.6,
                          dorsal_stripes=True, eye_glow=120),
    "ischigualasto": dict(base=(178, 140, 92), stripe=(84, 56, 34), belly=(226, 212, 178), accent=(150, 112, 70),
                          spike_l=(200, 176, 136), spike_d=(80, 56, 34), claw0=(26, 22, 18), claw1=(112, 96, 78),
                          ring=(70, 48, 30), iris=((240, 196, 72), (176, 104, 22)), stripe_amt=0.9, blotch_amt=0.6,
                          dorsal_stripes=True, eye_glow=120, mask=(76, 54, 36)),
    "woodland":      dict(base=(86, 98, 58), stripe=(28, 32, 22), belly=(186, 182, 132), accent=(60, 70, 40),
                          spike_l=(140, 140, 104), spike_d=(34, 36, 26), claw0=(20, 20, 16), claw1=(94, 92, 74),
                          ring=(30, 34, 22), iris=((222, 206, 70), (140, 128, 24)), stripe_amt=0.7, blotch_amt=0.9,
                          spots=True, eye_glow=120, back=(54, 62, 38), back_amt=0.55),
    "nightstalker":  dict(base=(78, 80, 86), stripe=(26, 26, 32), belly=(170, 168, 162), accent=(60, 62, 70),
                          spike_l=(130, 130, 132), spike_d=(28, 28, 32), claw0=(16, 16, 18), claw1=(90, 90, 94),
                          ring=(22, 22, 26), iris=((210, 236, 96), (110, 156, 30)), stripe_amt=0.6, blotch_amt=0.45,
                          dorsal_stripes=True, eye_glow=170, back=(46, 48, 54), back_amt=0.6),
}
if HERRERA:
    VARIANTS = HERRERA_VARIANTS
# Compsognathus: the film look (The Lost World: green with dark stripes over the back, flecked with rust, and a yellow
# underbelly) and three natural schemes: "solnhofen" (sandy with brown rosettes, for the dry scrub of the Bavarian
# lagoon islands), "canjuers" (grey-brown, banded darker, a pale belly) and "russet" (rich red-brown with a dark band
# through the eye, like a small ground bird).
COMPY_VARIANTS = {
    "lost_world": dict(base=(104, 132, 60), stripe=(34, 46, 26), belly=(222, 200, 92), accent=(86, 114, 48),
                       spike_l=(120, 146, 72), spike_d=(40, 52, 28), claw0=(24, 26, 20), claw1=(104, 104, 84),
                       ring=(36, 46, 26), iris=((232, 196, 70), (160, 104, 22)), stripe_amt=0.95, blotch_amt=0.5,
                       dorsal_stripes=True, eye_glow=90, back=(70, 94, 42), back_amt=0.45, flecks=((150, 74, 48), 0.10)),
    "solnhofen": dict(base=(192, 164, 112), stripe=(110, 78, 44), belly=(234, 222, 190), accent=(150, 116, 72),
                      spike_l=(206, 184, 140), spike_d=(104, 74, 44), claw0=(30, 26, 22), claw1=(120, 106, 88),
                      ring=(100, 72, 44), iris=((240, 190, 70), (170, 98, 22)), stripe_amt=0.55, blotch_amt=0.95,
                      spots=True, eye_glow=90),
    "canjuers": dict(base=(130, 122, 106), stripe=(58, 56, 54), belly=(212, 206, 192), accent=(104, 98, 86),
                     spike_l=(170, 164, 150), spike_d=(56, 54, 50), claw0=(24, 24, 24), claw1=(104, 100, 96),
                     ring=(48, 46, 44), iris=((226, 200, 96), (150, 112, 36)), stripe_amt=0.85, blotch_amt=0.4,
                     dorsal_stripes=True, eye_glow=90, back=(96, 90, 80), back_amt=0.5),
    "russet": dict(base=(156, 86, 54), stripe=(76, 38, 26), belly=(226, 196, 156), accent=(128, 68, 42),
                   spike_l=(176, 120, 86), spike_d=(70, 36, 24), claw0=(26, 20, 18), claw1=(112, 92, 78),
                   ring=(52, 30, 22), iris=((246, 176, 52), (176, 84, 14)), stripe_amt=0.6, blotch_amt=0.5,
                   dorsal_stripes=True, eye_glow=90, back=(120, 62, 40), back_amt=0.4,
                   gold=((58, 34, 26), (74, 44, 32), (40, 24, 18)), solid_band=True, band_width=0.9),
}
if COMPY:
    VARIANTS = COMPY_VARIANTS
# Microraptor: four-winged and feathered all over. "dominion" - the film look (Jurassic World Dominion's Microraptors:
# jet black plumage with a vivid blue-violet iridescence, amber eyes); "jehol" - the colour read from its fossil feathers
# (Li et al. 2012: glossy iridescent black like a crow's or a starling's, here with a starling's green-purple oil-slick
# sheen and pale spangled feather tips); and two non-iridescent schemes for a small forest hunter: "barred" (grey-brown
# barred dark, a pale barred breast, like a cuckoo or a sparrowhawk) and "rufous" (chestnut with dark streaks, a cream
# belly and black-tipped flight feathers, like a kestrel). coat = 4 contour-feather tones (dark centre .. pale fringe),
# sheen = (colour A, colour B, strength) of the structural iridescence, flight = (vane, mid, bars/tip) of the flight
# feathers, bars = (colour, strength) of transverse barring, spangle = pale feather-tip spots, face = the bare skin
# round the eye; the scaly toes take base/stripe like any other skin.
MICRO_VARIANTS = {
    "dominion": dict(base=(40, 40, 46), stripe=(18, 18, 22), belly=(58, 58, 66), accent=(34, 34, 40),
                     spike_l=(60, 60, 70), spike_d=(16, 16, 20), claw0=(14, 14, 16), claw1=(72, 70, 72),
                     ring=(12, 12, 16), iris=((252, 184, 46), (196, 96, 14)), stripe_amt=0.2, blotch_amt=0.2,
                     eye_glow=120,
                     coat=((18, 18, 26), (36, 38, 52), (62, 66, 90), (100, 108, 146)),
                     feather=((40, 42, 58), (14, 14, 20)),
                     flight=((14, 14, 20), (34, 36, 50), (70, 76, 104)),
                     sheen=((44, 110, 240), (140, 60, 220), 1.5),
                     face=((34, 34, 40), (52, 52, 60), (18, 18, 22))),
    "jehol": dict(base=(44, 42, 40), stripe=(20, 20, 20), belly=(60, 58, 56), accent=(36, 34, 34),
                  spike_l=(64, 62, 60), spike_d=(18, 18, 18), claw0=(16, 16, 16), claw1=(76, 72, 68),
                  ring=(14, 14, 14), iris=((120, 70, 36), (60, 30, 14)), stripe_amt=0.2, blotch_amt=0.2,
                  eye_glow=90,
                  coat=((18, 20, 18), (36, 38, 36), (60, 62, 60), (100, 100, 96)),
                  feather=((42, 44, 42), (14, 14, 14)),
                  flight=((16, 16, 16), (38, 38, 38), (76, 76, 74)),
                  sheen=((40, 180, 110), (160, 60, 180), 1.3), spangle=((222, 212, 176), 0.08),
                  face=((40, 38, 36), (58, 54, 50), (20, 20, 20))),
    "barred": dict(base=(110, 100, 92), stripe=(48, 42, 38), belly=(200, 194, 180), accent=(90, 82, 76),
                   spike_l=(150, 140, 128), spike_d=(46, 40, 36), claw0=(22, 20, 20), claw1=(104, 96, 88),
                   ring=(40, 36, 34), iris=((248, 196, 60), (190, 120, 20)), stripe_amt=0.3, blotch_amt=0.3,
                   eye_glow=110,
                   coat=((86, 80, 74), (130, 120, 110), (172, 162, 148), (222, 214, 198)),
                   feather=((138, 128, 116), (70, 64, 58)),
                   flight=((58, 54, 52), (96, 90, 84), (196, 188, 172)),
                   bars=((48, 42, 38), 0.6), breast=((222, 216, 200), (70, 62, 58)),
                   face=((150, 136, 120), (176, 160, 140), (90, 80, 72))),
    "rufous": dict(base=(150, 96, 62), stripe=(66, 40, 28), belly=(226, 204, 166), accent=(126, 80, 52),
                   spike_l=(176, 130, 92), spike_d=(60, 36, 24), claw0=(24, 20, 18), claw1=(110, 94, 80),
                   ring=(50, 32, 24), iris=((60, 36, 20), (26, 14, 8)), stripe_amt=0.4, blotch_amt=0.4,
                   eye_glow=90,
                   coat=((92, 50, 30), (150, 86, 50), (190, 122, 74), (226, 176, 120)),
                   feather=((176, 104, 62), (82, 46, 28)),
                   flight=((34, 26, 24), (150, 90, 54), (222, 184, 132)),
                   streaks=((52, 30, 22), 0.6), breast=((232, 214, 178), (120, 70, 44)), dark_tips=True,
                   face=((176, 150, 120), (200, 176, 146), (110, 84, 60))),
}
if MICRO:
    VARIANTS = MICRO_VARIANTS
# Gallimimus: "nublar" - the film look (Jurassic Park's flock, Jurassic World's Gyrosphere valley: scaly, a warm grey-tan
# with dark brown stripes over the back and tail, a cream belly, a dark horn beak) - and three natural schemes, two of
# them feathered like the real animal (Ornithomimus fossils keep the feathers): "nemegt" (a shaggy sandy-brown coat,
# barred darker, a pale belly - the Nemegt river plains), "ostrich" (sooty black-brown plumage over a pale grey belly,
# like a cock ostrich) and "gobi" (scaly, sand-coloured with rust rosettes, for the desert). feather = (root, tip) of
# the tufts (shown only on those skins), beak = the keratin beak (base, tip).
GALLI_VARIANTS = {
    "nublar": dict(base=(168, 146, 112), stripe=(78, 58, 40), belly=(226, 214, 184), accent=(146, 122, 90),
                   spike_l=(176, 152, 118), spike_d=(80, 60, 42), claw0=(40, 34, 30), claw1=(118, 104, 90),
                   ring=(66, 50, 38), iris=((236, 192, 82), (168, 104, 26)), stripe_amt=0.85, blotch_amt=0.45,
                   dorsal_stripes=True, eye_glow=90, back=(118, 96, 70), back_amt=0.45, beak=((88, 78, 68), (52, 46, 42))),
    "nemegt": dict(base=(150, 116, 80), stripe=(88, 62, 40), belly=(224, 206, 172), accent=(128, 96, 64),
                   spike_l=(160, 126, 90), spike_d=(84, 60, 40), claw0=(36, 30, 26), claw1=(116, 100, 84),
                   ring=(70, 50, 34), iris=((232, 186, 76), (160, 96, 24)), stripe_amt=0.4, blotch_amt=0.5,
                   dorsal_stripes=True, eye_glow=90, back=(112, 84, 56), back_amt=0.4,
                   feather=((164, 128, 88), (86, 60, 38)), legs=(128, 110, 92), beak=((112, 100, 84), (62, 54, 46))),
    "ostrich": dict(base=(66, 60, 58), stripe=(34, 30, 30), belly=(196, 192, 184), accent=(84, 76, 72),
                    spike_l=(90, 84, 80), spike_d=(30, 28, 28), claw0=(34, 32, 30), claw1=(126, 118, 108),
                    ring=(30, 28, 28), iris=((214, 150, 70), (140, 72, 24)), stripe_amt=0.3, blotch_amt=0.3,
                    eye_glow=90, back=(44, 40, 40), back_amt=0.5,
                    feather=((72, 66, 64), (26, 24, 24)), legs=(164, 140, 128), beak=((150, 132, 112), (96, 82, 70))),
    "gobi": dict(base=(204, 174, 126), stripe=(140, 86, 52), belly=(238, 226, 196), accent=(168, 120, 76),
                 spike_l=(212, 186, 144), spike_d=(128, 82, 50), claw0=(44, 36, 30), claw1=(130, 112, 92),
                 ring=(120, 80, 48), iris=((240, 196, 80), (172, 106, 24)), stripe_amt=0.5, blotch_amt=0.95,
                 spots=True, eye_glow=90, beak=((120, 104, 86), (70, 60, 50))),
}
if GALLI:
    VARIANTS = GALLI_VARIANTS
# Pachycephalosaurus: "lost_world" - the film look (The Lost World: Jurassic Park's dome-head, rounded up by the
# InGen hunters: dark brown with slate-blue bands over the back, a tan belly, a pale bony dome flecked with brown) -
# and three natural schemes: "hell_creek" (olive-brown with faint bands, a cream belly and a sandy dome - the river
# plains of Montana), "crimson_crown" (the dome as a display: grey-brown with pale speckles and a crown flushed deep
# red, like a cassowary's casque) and "badlands" (rusty ochre barred dark brown, a bone-white dome with dark knobs).
# dome = (rim, crown), dome_spots = brown flecks on it, knob = (root, tip) of the bony knobs, beak = (base, tip)
PACHY_VARIANTS = {
    "lost_world": dict(base=(110, 82, 58), stripe=(52, 60, 80), belly=(196, 172, 132), accent=(92, 68, 48),
                       spike_l=(170, 150, 118), spike_d=(70, 54, 40), claw0=(34, 28, 24), claw1=(112, 98, 84),
                       ring=(50, 40, 32), iris=((224, 170, 64), (150, 90, 22)), stripe_amt=0.8, blotch_amt=0.45,
                       dorsal_stripes=True, eye_glow=70, back=(82, 62, 46), back_amt=0.4,
                       dome=((150, 126, 96), (204, 188, 156)), dome_spots=(92, 66, 44),
                       knob=((132, 108, 82), (212, 198, 170)), beak=((120, 106, 90), (74, 64, 56)), scute=(140, 116, 88)),
    "hell_creek": dict(base=(124, 112, 76), stripe=(70, 62, 40), belly=(214, 202, 160), accent=(106, 96, 64),
                       spike_l=(196, 184, 146), spike_d=(76, 68, 46), claw0=(36, 32, 26), claw1=(116, 106, 86),
                       ring=(64, 56, 38), iris=((222, 182, 70), (144, 102, 26)), stripe_amt=0.45, blotch_amt=0.6,
                       dorsal_stripes=True, eye_glow=70, back=(96, 86, 58), back_amt=0.45,
                       dome=((160, 146, 104), (226, 214, 176)),
                       knob=((140, 128, 92), (224, 214, 182)), beak=((118, 110, 88), (70, 64, 52)), scute=(150, 138, 100)),
    "crimson_crown": dict(base=(116, 104, 94), stripe=(66, 58, 54), belly=(206, 196, 180), accent=(98, 88, 80),
                          spike_l=(186, 174, 160), spike_d=(64, 56, 52), claw0=(30, 28, 28), claw1=(110, 104, 98),
                          ring=(56, 48, 44), iris=((232, 180, 60), (160, 90, 20)), stripe_amt=0.3, blotch_amt=0.5,
                          spots=True, eye_glow=70, back=(86, 76, 70), back_amt=0.5,
                          dome=((150, 58, 46), (206, 74, 52)), dome_rim=(120, 104, 92),
                          knob=((118, 100, 88), (232, 220, 200)), beak=((104, 96, 90), (60, 56, 54)), scute=(140, 128, 116)),
    "badlands": dict(base=(168, 116, 72), stripe=(84, 52, 32), belly=(230, 206, 166), accent=(146, 98, 60),
                     spike_l=(214, 196, 160), spike_d=(80, 50, 30), claw0=(32, 26, 22), claw1=(118, 100, 82),
                     ring=(78, 50, 32), iris=((238, 186, 66), (168, 96, 20)), stripe_amt=0.9, blotch_amt=0.4,
                     dorsal_stripes=True, eye_glow=70, back=(132, 88, 54), back_amt=0.4,
                     dome=((206, 194, 170), (240, 234, 218)),
                     knob=((96, 66, 44), (60, 40, 28)), beak=((130, 108, 84), (78, 62, 48)), scute=(178, 132, 88)),
}
if PACHY:
    VARIANTS = PACHY_VARIANTS
# Microceratus: "jurassic_world" - the film look (Jurassic World / Fallen Kingdom's little ceratopsians: slate-blue with a
# yellow underbelly, dark spots over the body and small dark stripes down the back, a mustard-yellow frill) - and three
# schemes: "ember" (the film's other look - Jurassic World's clones came in more than one colour: a red-and-yellow head
# and frill fading into a green body), and two natural schemes for a small plant-eater of the Late Cretaceous Gobi:
# "gobi" (sand-coloured with brown speckles, a pale belly and a sandy frill rimmed rust) and "fern" (green banded darker
# over the back, a cream belly - for the undergrowth it hides in).
# beak = the keratin beak (base, tip), frill = (base, rim, flush) of the bony frill (flush washes its upper edge),
# face = (colour, amount) washed over the head, horn = the cheek bosses (root, tip), scute = the small back scales
MICROCERA_VARIANTS = {
    "jurassic_world": dict(base=(82, 104, 134), stripe=(30, 38, 54), belly=(226, 200, 96), accent=(66, 86, 114),
                           spike_l=(120, 136, 156), spike_d=(34, 42, 58), claw0=(26, 26, 30), claw1=(110, 108, 104),
                           ring=(30, 36, 50), iris=((236, 186, 62), (164, 100, 20)), stripe_amt=0.75, blotch_amt=0.9,
                           spots=True, dorsal_stripes=True, eye_glow=90, back=(58, 74, 100), back_amt=0.45,
                           beak=((150, 142, 124), (74, 68, 60)), frill=((214, 170, 70), (110, 74, 40), (190, 96, 46)),
                           horn=((150, 136, 110), (232, 214, 170)), scute=(120, 140, 170)),
    "gobi": dict(base=(194, 164, 116), stripe=(116, 80, 48), belly=(236, 222, 190), accent=(160, 124, 82),
                 spike_l=(210, 188, 146), spike_d=(110, 78, 46), claw0=(32, 28, 24), claw1=(122, 106, 88),
                 ring=(104, 74, 46), iris=((236, 184, 70), (166, 96, 22)), stripe_amt=0.45, blotch_amt=0.95,
                 spots=True, eye_glow=90, back=(170, 138, 96), back_amt=0.35,
                 beak=((150, 132, 104), (80, 68, 54)), frill=((206, 174, 124), (150, 80, 44), (176, 96, 54)),
                 horn=((176, 150, 112), (236, 222, 190)), scute=(212, 186, 140)),
    "fern": dict(base=(96, 120, 62), stripe=(40, 54, 30), belly=(220, 214, 160), accent=(80, 102, 50),
                 spike_l=(130, 150, 90), spike_d=(40, 52, 28), claw0=(26, 28, 22), claw1=(108, 106, 86),
                 ring=(38, 50, 28), iris=((226, 200, 70), (150, 120, 22)), stripe_amt=0.85, blotch_amt=0.55,
                 dorsal_stripes=True, eye_glow=90, back=(68, 88, 44), back_amt=0.5,
                 beak=((134, 130, 104), (66, 64, 50)), frill=((118, 140, 76), (54, 70, 38), (150, 142, 70)),
                 horn=((120, 130, 90), (210, 208, 160)), scute=(126, 146, 84)),
    "ember": dict(base=(92, 112, 60), stripe=(44, 56, 30), belly=(224, 210, 150), accent=(78, 96, 50),
                  spike_l=(150, 150, 96), spike_d=(48, 58, 30), claw0=(28, 26, 22), claw1=(112, 104, 86),
                  ring=(50, 34, 26), iris=((246, 196, 60), (184, 104, 16)), stripe_amt=0.55, blotch_amt=0.45,
                  dorsal_stripes=True, eye_glow=90, back=(70, 86, 44), back_amt=0.45,
                  beak=((146, 128, 104), (70, 60, 50)), frill=((206, 70, 44), (240, 196, 70), (120, 30, 26)),
                  face=((200, 80, 48), 0.55), horn=((196, 150, 70), (240, 214, 120)), scute=(134, 104, 80)),
}
if MICROCERA:
    VARIANTS = MICROCERA_VARIANTS
# Therizinosaurus: every skin wears the shaggy feather coat (feather = the plumes' root and tip colours; plumes = per-part
# overrides {part-name fragment: (root, tip)}; legs = the bare, scaly shins and feet; beak = the keratin beak (base, tip)).
# "dominion" - the film look (Jurassic World Dominion: a shaggy coat of dark chocolate-brown plumes, sooty at the tips,
# a grey-brown face and legs, black claws) - and three natural schemes: "nemegt" (sandy ochre barred with brown, for the
# river plains of the Nemegt), "russet" (a rufous red-brown coat with a pale throat, like a Mongolian red deer in winter)
# and "pied" (black-and-white, like the giant panda of its formula: white neck, body and tail, black shoulders, arms and
# thighs, a black tail tip).
THERI_VARIANTS = {
    "dominion": dict(base=(92, 74, 60), stripe=(50, 40, 34), belly=(132, 114, 96), accent=(80, 64, 52),
                     spike_l=(110, 98, 86), spike_d=(52, 44, 38), claw0=(22, 20, 20), claw1=(84, 78, 72),
                     ring=(50, 42, 36), iris=((214, 156, 64), (138, 86, 22)), stripe_amt=0.35, blotch_amt=0.5,
                     eye_glow=80, back=(62, 50, 42), back_amt=0.5,
                     feather=((104, 80, 62), (40, 32, 28)), legs=(96, 88, 80), beak=((76, 68, 60), (36, 32, 30))),
    "nemegt": dict(base=(168, 136, 94), stripe=(96, 72, 46), belly=(214, 196, 160), accent=(136, 110, 78),
                   spike_l=(168, 140, 104), spike_d=(90, 66, 42), claw0=(34, 28, 24), claw1=(124, 108, 88),
                   ring=(82, 60, 40), iris=((228, 180, 72), (156, 96, 26)), stripe_amt=0.45, blotch_amt=0.55,
                   dorsal_stripes=True, eye_glow=80, back=(126, 100, 70), back_amt=0.4,
                   feather=((184, 148, 98), (96, 68, 42)), legs=(138, 120, 98), beak=((124, 110, 92), (64, 56, 48))),
    "russet": dict(base=(146, 82, 52), stripe=(70, 44, 32), belly=(206, 180, 150), accent=(116, 78, 56),
                   spike_l=(150, 110, 84), spike_d=(66, 40, 30), claw0=(26, 20, 18), claw1=(110, 92, 78),
                   ring=(60, 38, 28), iris=((236, 170, 60), (168, 90, 20)), stripe_amt=0.3, blotch_amt=0.45,
                   eye_glow=80, back=(104, 68, 50), back_amt=0.45,
                   feather=((164, 86, 52), (74, 38, 28)), legs=(120, 100, 86), beak=((104, 92, 80), (52, 46, 40)),
                   plumes={"neck3": ((214, 190, 158), (150, 112, 82)), "throat": ((214, 190, 158), (150, 112, 82))}),
    "pied": dict(base=(214, 210, 200), stripe=(150, 146, 138), belly=(226, 222, 212), accent=(196, 192, 184),
                 spike_l=(196, 192, 186), spike_d=(40, 38, 38), claw0=(24, 22, 22), claw1=(100, 96, 92),
                 ring=(40, 38, 38), iris=((210, 150, 70), (130, 80, 30)), stripe_amt=0.2, blotch_amt=0.3,
                 eye_glow=80, back=(200, 196, 186), back_amt=0.3,
                 feather=((236, 232, 222), (184, 180, 170)), legs=(108, 104, 100), beak=((90, 86, 82), (40, 38, 36)),
                 plumes={"UpperArm": ((44, 42, 42), (22, 20, 20)), "Forearm": ((44, 42, 42), (22, 20, 20)),
                         "Thigh": ((44, 42, 42), (22, 20, 20)), "neck1": ((236, 232, 222), (190, 186, 176)),
                         "tail8": ((44, 42, 42), (22, 20, 20)), "tail9": ((44, 42, 42), (22, 20, 20)),
                         "tail10": ((44, 42, 42), (22, 20, 20))}),
}
if THERI:
    VARIANTS = THERI_VARIANTS
# Hypsilophodon: "jurassic_world" - the Jurassic World look (Mattel's Danger Pack figure: dark red and amber, light
# orange eyes, a dark brown upper beak, a shaggy coat down the back, feather patches on the thighs and dull orange
# tail feathers - the only skin with the feathers) - and three natural schemes for a small, fast animal of the Wessex
# woodlands and fern brakes: "wessex" (olive green above, a pale stripe down each flank, countershaded white below,
# like a forest antelope), "dappled" (warm fawn with white dapples, like a young deer in the undergrowth) and "slate"
# (blue-grey with dark bars on the back and tail, a pale throat). beak = the horny beak (base, tip), feather = the
# tufts (root, tip), legs = the bare, scaly shins and feet of the feathered skin.
HYPSI_VARIANTS = {
    "jurassic_world": dict(base=(138, 46, 36), stripe=(200, 116, 50), belly=(228, 170, 92), accent=(160, 68, 42),
                           spike_l=(180, 104, 58), spike_d=(70, 26, 22), claw0=(34, 24, 20), claw1=(112, 90, 72),
                           ring=(60, 24, 20), iris=((252, 176, 84), (214, 110, 34)), stripe_amt=0.65, blotch_amt=0.45,
                           dorsal_stripes=True, eye_glow=80, back=(92, 30, 26), back_amt=0.45,
                           feather=((140, 50, 36), (210, 128, 56)), legs=(146, 64, 44), beak=((96, 66, 48), (46, 32, 26))),
    "wessex": dict(base=(116, 124, 76), stripe=(50, 58, 32), belly=(234, 228, 198), accent=(96, 104, 62),
                   spike_l=(150, 150, 110), spike_d=(60, 64, 40), claw0=(36, 32, 26), claw1=(116, 106, 86),
                   ring=(56, 58, 38), iris=((214, 160, 66), (140, 88, 24)), stripe_amt=0.75, blotch_amt=0.5,
                   dorsal_stripes=True, eye_glow=80, back=(68, 76, 42), back_amt=0.55, beak=((136, 126, 104), (70, 64, 54))),
    "dappled": dict(base=(178, 128, 80), stripe=(88, 54, 32), belly=(240, 226, 200), accent=(146, 100, 62),
                    spike_l=(196, 160, 118), spike_d=(96, 62, 40), claw0=(38, 30, 24), claw1=(124, 104, 84),
                    ring=(86, 58, 36), iris=((226, 170, 70), (150, 92, 26)), stripe_amt=0.3, blotch_amt=0.95,
                    spots=True, eye_glow=80, back=(128, 86, 54), back_amt=0.35, beak=((150, 134, 110), (84, 74, 62))),
    "slate": dict(base=(120, 130, 140), stripe=(38, 42, 52), belly=(212, 212, 204), accent=(90, 98, 108),
                  spike_l=(150, 156, 160), spike_d=(44, 48, 56), claw0=(30, 30, 32), claw1=(108, 106, 104),
                  ring=(44, 46, 52), iris=((232, 196, 92), (168, 120, 30)), stripe_amt=0.85, blotch_amt=0.35,
                  dorsal_stripes=True, eye_glow=80, back=(76, 84, 96), back_amt=0.4, beak=((92, 90, 88), (44, 44, 46))),
}
if HYPSI:
    VARIANTS = HYPSI_VARIANTS
# Pteranodon: the film look (Jurassic Park III's aviary / Jurassic World: dusky grey-brown, dark leathery wings, a
# rust-red crest) and three natural sea-bird schemes. membrane = (by the body, mid-wing, trailing edge / tip),
# crest = (root, tip, rim), beak = (base, tip), cap = a dark crown, wingtip = dark wing tips, bands = barred wings
PTERO_VARIANTS = {
    # Aviary: grey-brown, a paler belly, dark brown-grey wings with a rusty cast, a rust-red crest darkening to its tip
    "aviary": dict(base=(116, 104, 94), stripe=(72, 62, 56), belly=(170, 158, 142), accent=(96, 86, 78),
                   spike_l=(150, 140, 126), spike_d=(60, 52, 46), claw0=(26, 22, 20), claw1=(96, 86, 76),
                   ring=(46, 38, 34), iris=((214, 150, 60), (140, 70, 20)), stripe_amt=0.45, blotch_amt=0.5,
                   dorsal_stripes=True, eye_glow=90, back=(84, 74, 68), back_amt=0.6,
                   membrane=((92, 72, 62), (118, 88, 70), (52, 40, 36)), crest=((176, 70, 44), (112, 38, 28), (58, 24, 20)),
                   beak=((150, 136, 116), (84, 74, 64))),
    # Niobrara: a gull of the Western Interior Seaway - white head, neck and belly, a grey back and wings with black
    # tips, a yellow crest flushed orange, a yellow beak
    "niobrara": dict(base=(222, 222, 218), stripe=(170, 172, 176), belly=(240, 240, 236), accent=(204, 206, 206),
                     spike_l=(220, 216, 206), spike_d=(90, 90, 94), claw0=(30, 30, 32), claw1=(110, 110, 112),
                     ring=(150, 150, 154), iris=((230, 200, 90), (150, 110, 30)), stripe_amt=0.0, blotch_amt=0.25,
                     eye_glow=90, back=(128, 132, 140), back_amt=0.9,
                     membrane=((150, 154, 162), (128, 132, 140), (36, 36, 40)), wingtip=True,
                     crest=((232, 178, 62), (206, 96, 42), (110, 56, 30)), beak=((226, 196, 96), (196, 120, 50))),
    # Tern: pale grey, a black cap and a black crest, an orange-red beak, pale wings with a darker trailing edge
    "tern": dict(base=(200, 202, 204), stripe=(160, 162, 166), belly=(236, 236, 234), accent=(184, 186, 190),
                 spike_l=(200, 200, 200), spike_d=(40, 40, 44), claw0=(24, 24, 26), claw1=(90, 90, 94),
                 ring=(30, 30, 34), iris=((90, 70, 50), (40, 30, 24)), stripe_amt=0.0, blotch_amt=0.2,
                 eye_glow=70, back=(160, 164, 172), back_amt=0.8, cap=(28, 28, 32),
                 membrane=((182, 184, 190), (164, 166, 174), (84, 86, 94)), crest=((40, 40, 44), (22, 22, 26), (10, 10, 12)),
                 beak=((222, 94, 50), (150, 44, 30))),
    # Ember: warm ochre with dark bands over the back, a cream belly, rust wings barred dark, a gold-to-crimson crest
    "ember": dict(base=(170, 124, 80), stripe=(92, 56, 34), belly=(214, 188, 144), accent=(146, 102, 62),
                  spike_l=(196, 170, 130), spike_d=(74, 46, 30), claw0=(26, 20, 16), claw1=(104, 86, 66),
                  ring=(70, 44, 28), iris=((236, 170, 60), (170, 84, 20)), stripe_amt=0.85, blotch_amt=0.4,
                  dorsal_stripes=True, eye_glow=100,
                  membrane=((140, 80, 50), (172, 102, 58), (66, 34, 24)), bands=(84, 44, 28),
                  crest=((222, 168, 62), (172, 36, 34), (74, 20, 20)), beak=((172, 152, 112), (80, 64, 48))),
}
if PTERO:
    VARIANTS = PTERO_VARIANTS
# Quetzalcoatlus: the film look (Jurassic World Dominion: pale grey fibres, black wings flushed light orange, a blue
# crest, a black tuft at the back of the head) and three natural schemes. As the Pteranodon's (pteranodon_skin) plus
# fibres = the colour of the fibre coat's tips (quetz_skin), tuft = the head tuft (light, dark), glow = membrane flush
QUETZ_VARIANTS = {
    # Dominion: pale grey pycnofibres, a darker grey back, black wings with a light orange flush, a blue crest
    "dominion": dict(base=(176, 176, 172), stripe=(120, 120, 120), belly=(214, 212, 206), accent=(150, 150, 148),
                     spike_l=(70, 66, 64), spike_d=(18, 18, 20), claw0=(26, 24, 22), claw1=(96, 92, 88),
                     ring=(60, 58, 56), iris=((210, 150, 60), (130, 70, 20)), stripe_amt=0.0, blotch_amt=0.3,
                     eye_glow=80, back=(132, 132, 130), back_amt=0.6, fibres=(206, 204, 198),
                     membrane=((40, 34, 32), (196, 128, 70), (22, 20, 20)), flush=True,
                     crest=((72, 120, 182), (46, 84, 160), (20, 34, 70)), beak=((190, 178, 152), (96, 88, 76))),
    # Northropi: a stork's colours - white head, neck and body, black wings, a scarlet crest, a pale horn beak
    "northropi": dict(base=(228, 226, 220), stripe=(196, 194, 190), belly=(242, 240, 234), accent=(214, 212, 206),
                      spike_l=(236, 232, 226), spike_d=(150, 146, 140), claw0=(30, 28, 26), claw1=(110, 104, 98),
                      ring=(170, 60, 44), iris=((230, 196, 80), (150, 104, 26)), stripe_amt=0.0, blotch_amt=0.15,
                      eye_glow=80, back=(206, 204, 200), back_amt=0.5, fibres=(248, 246, 240),
                      membrane=((52, 50, 52), (34, 34, 38), (14, 14, 16)), wingtip=True,
                      crest=((214, 58, 40), (176, 30, 30), (90, 16, 16)), beak=((226, 214, 178), (150, 132, 98))),
    # Javelina: the dry plains of Big Bend - sandy ochre fibres, a rust-brown back, a cream belly, brown wings barred
    # darker, an orange crest, a dark-tipped beak
    "javelina": dict(base=(190, 150, 100), stripe=(118, 82, 52), belly=(232, 214, 176), accent=(160, 120, 80),
                     spike_l=(150, 104, 66), spike_d=(66, 40, 24), claw0=(30, 22, 16), claw1=(110, 90, 68),
                     ring=(96, 60, 34), iris=((236, 176, 70), (170, 90, 22)), stripe_amt=0.35, blotch_amt=0.45,
                     dorsal_stripes=True, eye_glow=90, back=(140, 96, 60), back_amt=0.6, fibres=(218, 186, 136),
                     membrane=((122, 82, 54), (150, 104, 66), (60, 36, 24)), bands=(78, 46, 28),
                     crest=((236, 150, 50), (206, 84, 34), (96, 40, 20)), beak=((196, 172, 124), (62, 50, 40))),
    # Lawsoni: smoky slate grey, a paler throat, charcoal wings with a pale trailing edge, a yellow crest tipped orange
    "lawsoni": dict(base=(110, 112, 118), stripe=(70, 72, 80), belly=(176, 176, 178), accent=(92, 94, 100),
                    spike_l=(84, 84, 90), spike_d=(30, 30, 34), claw0=(24, 24, 26), claw1=(92, 92, 96),
                    ring=(50, 50, 56), iris=((224, 186, 80), (150, 100, 26)), stripe_amt=0.2, blotch_amt=0.5,
                    eye_glow=90, back=(80, 82, 90), back_amt=0.7, fibres=(150, 152, 158),
                    membrane=((64, 64, 70), (52, 52, 58), (150, 150, 152)),
                    crest=((238, 206, 70), (226, 128, 40), (110, 60, 20)), beak=((170, 164, 150), (70, 68, 64))),
}
if QUETZ:
    VARIANTS = QUETZ_VARIANTS
# Dimorphodon: the film look (Jurassic World's aviary: slate grey with a blue cast, dark stripes down the back, a pink
# face with reddish skin round the eyes, wings paler than the body) and three natural schemes. membrane = (by the body,
# mid-wing, trailing edge / tip) as the Pteranodon's; face = (snout, flush round the eyes, stripe down the snout);
# cheek = pale cheeks; fuzz = the pycnofibre coat; vane = (tail vane, its rim); feet = bare feet in their own colour
DIMORPH_VARIANTS = {
    # Aviary: slate grey with a blue cast, darker dorsal stripes, a pale belly; a pink face, a dark pinkish-grey stripe
    # down the snout, red round the eyes, yellow eyes; pale grey-mauve wings with a darker trailing edge
    "aviary": dict(base=(98, 104, 116), stripe=(44, 46, 54), belly=(168, 166, 166), accent=(84, 90, 104),
                   spike_l=(150, 146, 140), spike_d=(52, 50, 52), claw0=(24, 22, 24), claw1=(96, 92, 90),
                   ring=(150, 56, 52), iris=((236, 206, 70), (180, 130, 26)), stripe_amt=0.75, blotch_amt=0.35,
                   dorsal_stripes=True, eye_glow=90, back=(64, 68, 80), back_amt=0.6,
                   membrane=((132, 126, 136), (156, 150, 158), (78, 70, 80)), beak=((150, 140, 130), (90, 84, 80)),
                   face=((192, 132, 132), (172, 74, 70), (112, 86, 92)), fuzz=(70, 72, 82), vane=((96, 92, 110), (40, 38, 46))),
    # Puffin: the old Lyme Regis restorations - a black back and crown, white belly and cheeks, the deep snout banded
    # orange, red and yellow like a puffin's bill, orange feet
    "puffin": dict(base=(36, 36, 40), stripe=(20, 20, 22), belly=(236, 234, 228), accent=(46, 46, 50),
                   spike_l=(200, 196, 188), spike_d=(40, 40, 42), claw0=(24, 22, 22), claw1=(110, 104, 98),
                   ring=(196, 70, 44), iris=((150, 110, 70), (70, 44, 26)), stripe_amt=0.0, blotch_amt=0.15,
                   eye_glow=80, back=(18, 18, 20), back_amt=0.75,
                   membrane=((46, 44, 48), (62, 58, 62), (20, 20, 22)), beak=((222, 120, 40), (190, 50, 34)),
                   face=((232, 110, 40), (204, 48, 36), (238, 196, 70)), cheek=(226, 226, 220), fuzz=(28, 28, 30),
                   vane=((222, 104, 40), (24, 24, 26)), feet=(232, 120, 50), puffin=True),
    # Lias: the sandy-ochre of the Blue Lias cliffs' yellow beds - tawny with dark brown flecks and saddles, a cream belly,
    # russet wings with a dark trailing edge, a dark-banded vane
    "lias": dict(base=(168, 132, 86), stripe=(90, 60, 38), belly=(222, 204, 166), accent=(142, 106, 66),
                 spike_l=(198, 172, 132), spike_d=(80, 56, 36), claw0=(28, 22, 18), claw1=(110, 90, 70),
                 ring=(74, 50, 34), iris=((222, 150, 56), (150, 74, 20)), stripe_amt=0.55, blotch_amt=0.7,
                 dorsal_stripes=True, eye_glow=90, back=(118, 86, 56), back_amt=0.5, spots=True,
                 membrane=((132, 86, 56), (160, 108, 66), (66, 40, 28)), beak=((170, 150, 116), (86, 70, 52)),
                 face=((180, 140, 96), (150, 90, 52), (96, 66, 44)), fuzz=(128, 94, 60), vane=((150, 96, 56), (56, 34, 22))),
    # Canopy: a forest climber - mossy olive with dark bars, a yellow throat and face, green-brown wings barred dark
    "canopy": dict(base=(96, 108, 62), stripe=(44, 52, 30), belly=(206, 198, 120), accent=(78, 90, 50),
                   spike_l=(178, 170, 120), spike_d=(52, 56, 34), claw0=(26, 24, 18), claw1=(98, 92, 70),
                   ring=(46, 50, 30), iris=((232, 120, 40), (170, 60, 20)), stripe_amt=0.8, blotch_amt=0.5,
                   dorsal_stripes=True, eye_glow=100, back=(66, 76, 42), back_amt=0.55,
                   membrane=((84, 88, 54), (106, 106, 64), (44, 44, 28)), bands=(52, 50, 30), beak=((170, 160, 110), (80, 76, 50)),
                   face=((214, 190, 70), (190, 140, 40), (70, 74, 40)), fuzz=(72, 82, 46), vane=((210, 180, 60), (44, 48, 28))),
}
if DIMORPH:
    VARIANTS = DIMORPH_VARIANTS
# Triceratops: the film look (Jurassic Park / Jurassic World: grey-brown, a darker back, a tan-orange frill veined with
# brown) and three natural schemes. spike_l / spike_d colour the horns (root -> tip), beak the keratin beak (base,
# worn edge), frill = (shield, rim, pattern) with frill_style: veins / eyespots / bands / flush; scute the tubercles.
TRIKE_VARIANTS = {
    # Nublar: the films' grey-brown, a dark back, a pale belly; the frill tan-orange with dark brown veins and rim
    "nublar": dict(base=(128, 114, 94), stripe=(78, 66, 52), belly=(190, 176, 150), accent=(108, 96, 80),
                   back=(86, 74, 60), back_amt=0.75, spike_l=(226, 214, 184), spike_d=(66, 58, 48),
                   claw0=(40, 36, 32), claw1=(120, 110, 96), ring=(62, 52, 42), iris=((206, 156, 64), (130, 84, 22)),
                   stripe_amt=0.45, blotch_amt=0.6, eye_glow=60, scute=(150, 136, 114), wrinkles=True, wrinkle_amt=0.2,
                   beak=((46, 42, 38), (118, 108, 94)), frill=((182, 132, 82), (84, 54, 36), (112, 70, 42)),
                   frill_style="veins", mask=(70, 58, 46)),
    # Hell Creek: olive with dark brown bands, a straw belly; two big pale eye-spots on the frill (a display)
    "hell_creek": dict(base=(118, 116, 80), stripe=(56, 52, 34), belly=(204, 194, 150), accent=(96, 96, 64),
                       spike_l=(222, 208, 170), spike_d=(52, 46, 34), claw0=(34, 32, 26), claw1=(110, 104, 84),
                       ring=(48, 44, 30), iris=((214, 178, 70), (136, 100, 24)), stripe_amt=0.9, blotch_amt=0.7,
                       dorsal_stripes=True, eye_glow=60, scute=(146, 140, 100), wrinkles=True, wrinkle_amt=0.2,
                       beak=((40, 38, 30), (112, 106, 86)), frill=((146, 124, 80), (44, 38, 26), (232, 216, 168)),
                       frill_style="eyespots"),
    # Prairie: sandy ochre, faint rust bands, a cream belly; the frill banded rust and cream
    "prairie": dict(base=(178, 148, 102), stripe=(118, 74, 46), belly=(228, 212, 174), accent=(150, 122, 82),
                    spike_l=(232, 220, 190), spike_d=(82, 66, 48), claw0=(44, 36, 30), claw1=(128, 112, 92),
                    ring=(104, 76, 50), iris=((222, 170, 70), (150, 92, 24)), stripe_amt=0.6, blotch_amt=0.8,
                    dorsal_stripes=True, eye_glow=60, scute=(196, 170, 124), wrinkles=True, wrinkle_amt=0.2,
                    beak=((50, 42, 34), (128, 112, 92)), frill=((206, 170, 118), (98, 52, 32), (150, 72, 40)),
                    frill_style="bands"),
    # Slate: rhino grey, plain; the frill flushed crimson toward the rim (blood under the skin - the display)
    "slate": dict(base=(92, 94, 98), stripe=(56, 58, 64), belly=(156, 154, 150), accent=(78, 80, 86),
                  back=(66, 68, 74), back_amt=0.6, spike_l=(212, 208, 196), spike_d=(40, 40, 42),
                  claw0=(30, 30, 32), claw1=(104, 104, 106), ring=(48, 48, 54), iris=((200, 120, 50), (120, 60, 20)),
                  stripe_amt=0.3, blotch_amt=0.5, eye_glow=60, scute=(124, 124, 126), wrinkles=True, wrinkle_amt=0.24,
                  beak=((34, 34, 36), (104, 102, 100)), frill=((104, 98, 98), (60, 22, 20), (182, 46, 38)),
                  frill_style="flush"),
}
if TRIKE:
    VARIANTS = TRIKE_VARIANTS
# Styracosaurus: the franchise look (the Jurassic Park novel / Fallen Kingdom's Dinosaur Protection Group roster and
# the games: warm brown, dark stripes, a rust-orange frill veined dark) and three natural schemes; same keys as the
# Triceratops' (spike_l / spike_d colour the nasal horn and the parietal spikes, root -> tip).
STYRACO_VARIANTS = {
    # Nublar: warm brown, dark tiger stripes over the back, a buff belly; the frill rust-orange with dark veins and rim
    "nublar": dict(base=(138, 108, 76), stripe=(70, 50, 34), belly=(200, 178, 140), accent=(118, 92, 64),
                   back=(92, 70, 50), back_amt=0.7, spike_l=(232, 218, 186), spike_d=(60, 48, 38),
                   claw0=(40, 34, 30), claw1=(122, 106, 90), ring=(66, 48, 34), iris=((214, 160, 60), (136, 86, 22)),
                   stripe_amt=0.8, blotch_amt=0.5, dorsal_stripes=True, eye_glow=60, scute=(160, 132, 100), wrinkles=True,
                   wrinkle_amt=0.2, beak=((44, 38, 34), (120, 106, 90)), frill=((196, 110, 56), (70, 40, 28), (120, 56, 30)),
                   frill_style="veins", mask=(74, 54, 40)),
    # Alberta: olive-brown with dark blotches, a straw belly; two big pale eye-spots on the frill (a display to rivals)
    "alberta": dict(base=(112, 108, 74), stripe=(54, 50, 34), belly=(200, 190, 146), accent=(92, 90, 60),
                    spike_l=(226, 214, 176), spike_d=(50, 44, 32), claw0=(34, 32, 26), claw1=(108, 102, 82),
                    ring=(48, 44, 30), iris=((212, 176, 70), (134, 98, 24)), stripe_amt=0.5, blotch_amt=0.9,
                    eye_glow=60, scute=(142, 136, 98), wrinkles=True, wrinkle_amt=0.2,
                    beak=((40, 38, 30), (112, 106, 86)), frill=((132, 120, 78), (40, 36, 24), (230, 214, 164)),
                    frill_style="eyespots"),
    # Badlands: pale sandy grey-tan with faint rust bands, a cream belly; the frill banded rust and sand
    "badlands": dict(base=(170, 152, 124), stripe=(120, 84, 58), belly=(226, 214, 186), accent=(148, 130, 104),
                     spike_l=(236, 226, 200), spike_d=(86, 70, 54), claw0=(46, 40, 34), claw1=(130, 116, 98),
                     ring=(104, 82, 60), iris=((220, 168, 72), (146, 92, 26)), stripe_amt=0.65, blotch_amt=0.7,
                     dorsal_stripes=True, eye_glow=60, scute=(194, 176, 146), wrinkles=True, wrinkle_amt=0.22,
                     beak=((52, 44, 36), (130, 116, 96)), frill=((200, 172, 128), (104, 58, 36), (156, 76, 42)),
                     frill_style="bands"),
    # Ember: dark charcoal-brown, plain; the frill flushed crimson toward the spikes (blood under the skin - the display)
    "ember": dict(base=(78, 68, 62), stripe=(46, 40, 38), belly=(146, 134, 122), accent=(66, 58, 54),
                  back=(56, 48, 44), back_amt=0.6, spike_l=(216, 206, 188), spike_d=(38, 34, 32),
                  claw0=(28, 26, 26), claw1=(100, 96, 92), ring=(44, 38, 36), iris=((214, 120, 46), (130, 58, 18)),
                  stripe_amt=0.3, blotch_amt=0.5, eye_glow=60, scute=(112, 102, 94), wrinkles=True, wrinkle_amt=0.24,
                  beak=((30, 28, 28), (98, 94, 90)), frill=((98, 82, 76), (56, 18, 18), (192, 44, 34)),
                  frill_style="flush"),
}
if STYRACO:
    VARIANTS = STYRACO_VARIANTS
# Sinoceratops: the film look (Fallen Kingdom: bright forest green, a white belly and face, the frill ringed orange,
# white and green round its openings, the hornlets white with black tips) and three natural schemes; same keys as the
# Triceratops' (spike_l / spike_d colour the nasal horn, the hornlets and the knobs, root -> tip). frill_style "rings"
# (new): concentric rings round each fenestra in the frill's pattern colour and frill2.
SINO_VARIANTS = {
    # Nublar (Fallen Kingdom): forest green, a white underside and face; the frill green ringed orange and white
    "nublar": dict(base=(70, 112, 62), stripe=(40, 72, 38), belly=(226, 228, 214), accent=(60, 98, 54),
                   back=(46, 80, 42), back_amt=0.6, spike_l=(238, 236, 226), spike_d=(26, 24, 22),
                   claw0=(36, 36, 32), claw1=(120, 118, 106), ring=(36, 56, 30), iris=((222, 176, 58), (150, 92, 20)),
                   stripe_amt=0.35, blotch_amt=0.45, eye_glow=60, scute=(98, 136, 86), wrinkles=True, wrinkle_amt=0.2,
                   beak=((40, 40, 36), (124, 120, 108)), frill=((76, 120, 64), (36, 60, 32), (226, 120, 44)),
                   frill2=(236, 232, 216), frill_style="rings", mask=(224, 226, 212), mask_amt=0.85),
    # Wangshi: warm grey-brown, a darker saddle and faint bands, a buff belly; the frill russet with dark veins
    "wangshi": dict(base=(126, 108, 86), stripe=(74, 60, 46), belly=(204, 188, 160), accent=(108, 92, 74),
                    back=(84, 70, 56), back_amt=0.7, spike_l=(230, 220, 194), spike_d=(62, 52, 42),
                    claw0=(38, 34, 30), claw1=(118, 106, 92), ring=(62, 50, 40), iris=((210, 158, 62), (132, 86, 22)),
                    stripe_amt=0.55, blotch_amt=0.6, dorsal_stripes=True, eye_glow=60, scute=(152, 134, 108),
                    wrinkles=True, wrinkle_amt=0.2, beak=((44, 40, 36), (120, 108, 94)),
                    frill=((170, 106, 66), (72, 44, 30), (100, 56, 34)), frill_style="veins", mask=(80, 64, 50)),
    # Loess: pale yellow-ochre (the dusty plains of Shandong), rust bands, a cream belly; the frill banded rust and cream
    "loess": dict(base=(184, 160, 110), stripe=(132, 88, 52), belly=(232, 220, 186), accent=(160, 138, 94),
                  spike_l=(236, 226, 198), spike_d=(90, 70, 50), claw0=(46, 40, 32), claw1=(132, 118, 96),
                  ring=(110, 84, 56), iris=((224, 172, 70), (152, 94, 26)), stripe_amt=0.65, blotch_amt=0.7,
                  dorsal_stripes=True, eye_glow=60, scute=(200, 178, 132), wrinkles=True, wrinkle_amt=0.22,
                  beak=((54, 46, 36), (134, 120, 98)), frill=((212, 182, 128), (110, 60, 34), (164, 80, 40)),
                  frill_style="bands"),
    # Dusk: blue-grey slate with a dark back, a pale grey belly; the frill flushed crimson toward the crown
    "dusk": dict(base=(88, 94, 104), stripe=(52, 56, 66), belly=(160, 162, 164), accent=(74, 80, 90),
                 back=(60, 64, 74), back_amt=0.65, spike_l=(216, 212, 200), spike_d=(34, 34, 38),
                 claw0=(30, 30, 34), claw1=(104, 104, 110), ring=(46, 48, 56), iris=((206, 128, 52), (128, 62, 20)),
                 stripe_amt=0.3, blotch_amt=0.5, eye_glow=60, scute=(124, 128, 134), wrinkles=True, wrinkle_amt=0.24,
                 beak=((32, 32, 36), (102, 102, 104)), frill=((100, 98, 106), (58, 22, 26), (190, 48, 44)),
                 frill_style="flush"),
}
if SINO:
    VARIANTS = SINO_VARIANTS
# Protoceratops: no franchise look (it is not in the Jurassic Park / World films) - four natural Gobi schemes; same keys as
# the Triceratops' (spike_l / spike_d colour the nasal bump and the jugal flares, root -> tip).
PROTO_VARIANTS = {
    # Flaming Cliffs: warm red-ochre (the Bayanzag sandstone), dark rust bands over the back, a cream belly; the frill
    # with two big pale display eye-spots ringed dark
    "flaming_cliffs": dict(base=(178, 112, 70), stripe=(104, 56, 34), belly=(232, 210, 172), accent=(156, 96, 60),
                           back=(128, 74, 46), back_amt=0.6, spike_l=(234, 218, 186), spike_d=(96, 62, 40),
                           claw0=(44, 34, 28), claw1=(130, 108, 88), ring=(88, 52, 32), iris=((226, 166, 62), (150, 84, 22)),
                           stripe_amt=0.75, blotch_amt=0.6, dorsal_stripes=True, eye_glow=70, scute=(196, 140, 98),
                           wrinkles=True, wrinkle_amt=0.18, beak=((52, 40, 32), (138, 118, 96)),
                           frill=((222, 160, 96), (74, 40, 26), (240, 226, 192)), frill_style="eyespots", mask=(96, 56, 36),
                           mask_amt=0.6),
    # Gobi: pale dune sand, countershaded (darker back, near-white belly), faint dappling - hard to see on sand; the
    # frill banded sand and rust
    "gobi": dict(base=(206, 184, 140), stripe=(150, 122, 86), belly=(240, 232, 212), accent=(184, 162, 120),
                 back=(170, 146, 106), back_amt=0.55, spike_l=(240, 232, 210), spike_d=(118, 96, 70),
                 claw0=(54, 46, 38), claw1=(144, 128, 108), ring=(124, 100, 70), iris=((214, 170, 80), (140, 96, 34)),
                 stripe_amt=0.35, blotch_amt=0.75, eye_glow=70, scute=(218, 198, 156), wrinkles=True, wrinkle_amt=0.16,
                 beak=((60, 52, 42), (150, 134, 112)), frill=((226, 204, 156), (120, 76, 46), (184, 100, 56)),
                 frill_style="bands"),
    # Tugrik: dusky grey-brown (the scrub of Tugrikin Shireh), dark mottling, a buff belly; the frill flushed crimson
    # toward its rim (blood under the skin - the display)
    "tugrik": dict(base=(118, 106, 94), stripe=(66, 58, 52), belly=(196, 184, 164), accent=(100, 90, 80),
                   back=(80, 72, 64), back_amt=0.65, spike_l=(222, 212, 192), spike_d=(52, 46, 40),
                   claw0=(36, 32, 30), claw1=(112, 104, 96), ring=(56, 48, 42), iris=((210, 128, 52), (130, 62, 20)),
                   stripe_amt=0.4, blotch_amt=0.85, eye_glow=70, scute=(146, 134, 118), wrinkles=True, wrinkle_amt=0.2,
                   beak=((34, 32, 30), (108, 102, 96)), frill=((120, 104, 96), (60, 24, 24), (186, 52, 42)),
                   frill_style="flush", mask=(62, 54, 48), mask_amt=0.55),
    # Saxaul: olive-khaki (the saxaul thickets of the oases), dark brown bands, a straw belly; the frill olive with dark
    # veins and a dark rim
    "saxaul": dict(base=(132, 126, 84), stripe=(72, 64, 40), belly=(210, 200, 154), accent=(112, 108, 70),
                   back=(94, 88, 56), back_amt=0.6, spike_l=(228, 216, 180), spike_d=(66, 58, 40),
                   claw0=(38, 34, 28), claw1=(116, 108, 88), ring=(62, 56, 36), iris=((214, 178, 70), (136, 100, 24)),
                   stripe_amt=0.7, blotch_amt=0.6, dorsal_stripes=True, eye_glow=70, scute=(158, 150, 106),
                   wrinkles=True, wrinkle_amt=0.18, beak=((42, 40, 32), (118, 110, 90)),
                   frill=((176, 160, 96), (52, 44, 28), (96, 64, 36)), frill_style="veins"),
}
if PROTO:
    VARIANTS = PROTO_VARIANTS
# Stegosaurus: the film look (The Lost World / Jurassic World: grey-brown with a darker back and faint dark bands, the
# plates grey-olive rimmed rust-red) and three natural schemes. plate = (root, blade, rim, pattern) with plate_style:
# rim / bands / veins / fire; flush = the colour the plates flush when it is alarmed (blood pumped into their skin).
STEGO_VARIANTS = {
    # Sorna (The Lost World / Jurassic World): grey-brown, a dark back, faint darker bands, a pale belly; the plates
    # grey-olive with dark veins, edged rust-red
    "sorna": dict(base=(116, 110, 94), stripe=(74, 68, 56), belly=(178, 168, 146), accent=(100, 96, 82),
                  back=(78, 74, 62), back_amt=0.7, spike_l=(214, 204, 178), spike_d=(70, 62, 50),
                  claw0=(40, 36, 32), claw1=(116, 108, 94), ring=(60, 54, 44), iris=((190, 150, 70), (110, 74, 26)),
                  stripe_amt=0.55, blotch_amt=0.55, eye_glow=60, scute=(140, 132, 112), wrinkles=True, wrinkle_amt=0.22,
                  beak=((44, 40, 36), (112, 104, 92)), plate=((96, 92, 78), (128, 122, 98), (150, 64, 40), (70, 66, 54)),
                  plate_style="veins", flush=(196, 36, 30)),
    # Morrison: warm ochre, dark brown flank bands over the back, a cream belly; the plates cream banded dark brown
    "morrison": dict(base=(168, 132, 84), stripe=(96, 62, 38), belly=(222, 204, 164), accent=(146, 112, 70),
                     spike_l=(232, 220, 190), spike_d=(78, 58, 40), claw0=(42, 34, 28), claw1=(126, 108, 88),
                     ring=(92, 64, 40), iris=((214, 166, 64), (140, 88, 22)), stripe_amt=0.85, blotch_amt=0.6,
                     dorsal_stripes=True, eye_glow=60, scute=(190, 160, 116), wrinkles=True, wrinkle_amt=0.2,
                     beak=((48, 40, 32), (124, 108, 88)), plate=((150, 116, 76), (220, 200, 160), (92, 56, 34), (110, 66, 38)),
                     plate_style="bands", flush=(204, 44, 34)),
    # Fern: mossy green with darker blotches, a yellow-green belly; the plates olive with a black rim
    "fern": dict(base=(92, 110, 66), stripe=(50, 62, 36), belly=(190, 194, 138), accent=(74, 92, 52),
                 back=(58, 72, 42), back_amt=0.6, spike_l=(212, 206, 168), spike_d=(48, 50, 34),
                 claw0=(34, 34, 26), claw1=(108, 106, 84), ring=(46, 54, 32), iris=((206, 180, 70), (126, 100, 24)),
                 stripe_amt=0.4, blotch_amt=0.85, eye_glow=60, scute=(124, 136, 92), wrinkles=True, wrinkle_amt=0.2,
                 beak=((36, 38, 30), (106, 104, 84)), plate=((72, 86, 52), (150, 150, 92), (34, 34, 28), (96, 110, 60)),
                 plate_style="rim", flush=(190, 40, 34)),
    # Dusk: slate blue-grey, a pale belly; the plates a fiery display - orange at the root to red at the rim
    "dusk": dict(base=(84, 90, 100), stripe=(52, 56, 66), belly=(160, 160, 156), accent=(72, 78, 88),
                 back=(60, 64, 74), back_amt=0.65, spike_l=(210, 206, 196), spike_d=(44, 44, 48),
                 claw0=(30, 30, 32), claw1=(104, 104, 108), ring=(46, 48, 56), iris=((210, 130, 50), (126, 64, 20)),
                 stripe_amt=0.3, blotch_amt=0.5, eye_glow=60, scute=(118, 122, 130), wrinkles=True, wrinkle_amt=0.24,
                 beak=((32, 32, 36), (100, 100, 104)), plate=((80, 84, 92), (222, 132, 58), (150, 34, 30), (190, 72, 40)),
                 plate_style="fire", flush=(210, 30, 36)),
}
if STEGO:
    VARIANTS = STEGO_VARIANTS
# Ankylosaurus: the film look (Jurassic World / Fallen Kingdom / Camp Cretaceous: a dusky grey-brown hide, dark brown
# osteoderms with pale worn keels, a tan belly) and three natural schemes - the "rust" one after the fossil nodosaur
# Borealopelta, whose preserved pigment shows a reddish-brown back countershaded paler below. osteo = (osteoderm root,
# worn keel); club = (bone, pitting); scute = the skull roof / brow armour.
ANKY_VARIANTS = {
    # Nublar (the films): grey-brown, a darker back, dark brown armour with pale tan keels, a tan belly
    "nublar": dict(base=(112, 102, 88), stripe=(76, 68, 58), belly=(184, 164, 134), accent=(98, 90, 78),
                   back=(80, 72, 62), back_amt=0.65, spike_l=(206, 190, 160), spike_d=(74, 62, 50),
                   claw0=(38, 34, 30), claw1=(112, 104, 92), ring=(58, 50, 42), iris=((196, 150, 66), (112, 72, 26)),
                   stripe_amt=0.35, blotch_amt=0.6, eye_glow=60, scute=(92, 80, 66), wrinkles=True, wrinkle_amt=0.26,
                   beak=((40, 36, 32), (110, 100, 86)), osteo=((84, 72, 58), (196, 178, 146)), club=((176, 160, 130), (92, 80, 64))),
    # Rust (Borealopelta's countershading): a reddish-brown back fading to a pale buff belly, rust-brown armour
    "rust": dict(base=(146, 94, 64), stripe=(104, 62, 40), belly=(218, 190, 152), accent=(128, 82, 54),
                 back=(110, 62, 40), back_amt=0.8, spike_l=(214, 186, 150), spike_d=(86, 50, 32),
                 claw0=(42, 32, 26), claw1=(124, 100, 80), ring=(84, 50, 34), iris=((210, 160, 60), (130, 80, 22)),
                 stripe_amt=0.25, blotch_amt=0.5, eye_glow=60, scute=(118, 70, 46), wrinkles=True, wrinkle_amt=0.24,
                 beak=((46, 34, 28), (122, 100, 80)), osteo=((112, 64, 42), (204, 166, 124)), club=((196, 162, 124), (110, 70, 46))),
    # Scollard: olive-green with dark bands across the back, a pale yellow-green belly, olive armour with straw keels
    "scollard": dict(base=(98, 108, 72), stripe=(56, 64, 40), belly=(192, 190, 140), accent=(82, 92, 58),
                     spike_l=(210, 202, 160), spike_d=(56, 58, 38), claw0=(34, 34, 26), claw1=(106, 104, 82),
                     ring=(50, 56, 36), iris=((206, 178, 70), (126, 98, 24)), stripe_amt=0.8, blotch_amt=0.55,
                     dorsal_stripes=True, eye_glow=60, scute=(76, 84, 54), wrinkles=True, wrinkle_amt=0.22,
                     beak=((36, 38, 30), (104, 102, 82)), osteo=((70, 78, 50), (196, 190, 140)), club=((186, 178, 136), (84, 86, 56))),
    # Ash: charcoal grey, a pale grey belly, near-black armour with bone-white keels and a bone-white club
    "ash": dict(base=(78, 78, 80), stripe=(52, 52, 56), belly=(162, 160, 156), accent=(68, 68, 72),
                back=(56, 56, 60), back_amt=0.6, spike_l=(222, 216, 204), spike_d=(40, 40, 42),
                claw0=(28, 28, 30), claw1=(100, 100, 104), ring=(40, 40, 44), iris=((214, 120, 48), (128, 58, 18)),
                stripe_amt=0.3, blotch_amt=0.5, eye_glow=60, scute=(54, 54, 58), wrinkles=True, wrinkle_amt=0.26,
                beak=((30, 30, 32), (96, 96, 100)), osteo=((46, 46, 50), (222, 216, 202)), club=((222, 214, 198), (96, 92, 86))),
}
if ANKY:
    VARIANTS = ANKY_VARIANTS
# Dimetrodon: the film look (Jurassic World Dominion's amber-mine animals: a dull greenish-brown hide, a paler underside,
# a red-orange sail barred with dark grey) and three natural schemes. sail = (root, membrane, top edge), sail_bands = the
# bars down the skin between the spines, sail_style = bars / rings / spots / fire, rib = the spines (root, tip);
# flush = the warm colour the sail's skin flushes as blood is pumped through it in the sun.
DIMETRO_VARIANTS = {
    # Dominion: dull greenish-brown, darker over the back, a pale buff underside; a red-orange sail with dark grey bars
    "dominion": dict(base=(104, 98, 70), stripe=(66, 62, 44), belly=(176, 164, 128), accent=(88, 84, 60),
                     back=(72, 68, 48), back_amt=0.65, spike_l=(190, 176, 150), spike_d=(64, 56, 46),
                     claw0=(30, 28, 24), claw1=(110, 100, 86), ring=(52, 48, 36), iris=((214, 160, 56), (140, 82, 20)),
                     stripe_amt=0.35, blotch_amt=0.6, eye_glow=70, scute=(120, 112, 82), wrinkles=True, wrinkle_amt=0.2,
                     sail=((100, 92, 66), (200, 92, 46), (150, 56, 34)), sail_bands=(70, 66, 62), sail_style="bars",
                     rib=((176, 160, 132), (70, 62, 54)), flush=(236, 96, 40)),
    # Red Beds: the rust-red of the Texas Permian red beds - brick-red, dark brown saddles over the back, a cream belly;
    # an ochre-yellow sail ringed with dark brown bands
    "red_beds": dict(base=(150, 82, 56), stripe=(78, 40, 28), belly=(214, 184, 150), accent=(128, 70, 48),
                     back=(96, 50, 34), back_amt=0.5, spike_l=(220, 196, 160), spike_d=(80, 46, 30),
                     claw0=(34, 26, 22), claw1=(120, 98, 80), ring=(70, 36, 26), iris=((230, 176, 60), (150, 90, 20)),
                     stripe_amt=0.8, blotch_amt=0.5, dorsal_stripes=True, eye_glow=70, scute=(170, 104, 74), wrinkles=True,
                     wrinkle_amt=0.2, sail=((150, 84, 56), (214, 170, 84), (120, 64, 36)), sail_bands=(92, 50, 30),
                     sail_style="rings", rib=((224, 204, 170), (96, 60, 40)), flush=(240, 90, 44)),
    # Bromacker (the German Dimetrodon teutonis of the Thuringian Forest): mottled olive-grey, a yellowish belly; a
    # dark olive sail with rows of pale yellow spots
    "bromacker": dict(base=(96, 104, 84), stripe=(52, 58, 44), belly=(186, 182, 136), accent=(76, 84, 64),
                      back=(62, 68, 52), back_amt=0.6, spike_l=(196, 192, 160), spike_d=(52, 56, 42),
                      claw0=(28, 30, 24), claw1=(106, 106, 90), ring=(42, 46, 34), iris=((220, 196, 70), (130, 110, 26)),
                      stripe_amt=0.3, blotch_amt=0.9, eye_glow=70, scute=(118, 124, 98), wrinkles=True, wrinkle_amt=0.22,
                      sail=((90, 98, 78), (88, 96, 66), (48, 54, 38)), sail_bands=(218, 206, 120), sail_style="spots",
                      rib=((200, 196, 160), (60, 64, 48)), flush=(226, 120, 52)),
    # Ember: dark charcoal with faint black bars, a grey belly; a fiery display sail - orange at the root to crimson at the
    # top edge, black-barred
    "ember": dict(base=(66, 64, 66), stripe=(30, 30, 32), belly=(150, 144, 138), accent=(56, 54, 56),
                  back=(46, 44, 46), back_amt=0.6, spike_l=(170, 160, 150), spike_d=(36, 34, 34),
                  claw0=(20, 20, 20), claw1=(96, 92, 90), ring=(30, 28, 28), iris=((250, 170, 46), (180, 80, 14)),
                  stripe_amt=0.6, blotch_amt=0.4, dorsal_stripes=True, eye_glow=80, scute=(90, 86, 86), wrinkles=True,
                  wrinkle_amt=0.22, sail=((70, 66, 64), (232, 126, 40), (176, 30, 30)), sail_bands=(36, 22, 22),
                  sail_style="fire", rib=((150, 140, 132), (40, 30, 30)), flush=(250, 70, 36)),
}
if DIMETRO:
    VARIANTS = DIMETRO_VARIANTS
# Mosasaurus: the film look (Jurassic World's lagoon animal: blue-grey, a darker mottled back, pale flecks, a white
# belly) and three natural schemes - countershaded like whales and sharks (the fossil melanin of mosasaurs shows a
# dark back and a pale belly). back = the darker back, flecks = pale scales scattered over it, scute = the back ridge.
MOSA_VARIANTS = {
    # Lagoon (Jurassic World): slate blue-grey, darker mottling over the back, pale flecks, white belly, pale eyes
    "lagoon": dict(base=(116, 126, 130), stripe=(58, 66, 72), belly=(216, 216, 208), accent=(86, 96, 102),
                   back=(60, 70, 78), back_amt=0.75, flecks=((176, 184, 182), 0.14),
                   spike_l=(150, 156, 156), spike_d=(52, 58, 62), claw0=(24, 24, 26), claw1=(96, 98, 100),
                   ring=(40, 46, 50), iris=((226, 222, 150), (150, 140, 60)), stripe_amt=0.35, blotch_amt=0.75,
                   eye_glow=90, scute=(84, 92, 98)),
    # Maastricht (Mosasaurus hoffmannii's home): near-black back fading to umber flanks and a cream belly
    "maastricht": dict(base=(96, 82, 68), stripe=(40, 34, 30), belly=(226, 216, 196), accent=(72, 62, 52),
                       back=(34, 30, 28), back_amt=0.9,
                       spike_l=(120, 106, 92), spike_d=(30, 26, 24), claw0=(20, 18, 16), claw1=(92, 84, 74),
                       ring=(28, 24, 22), iris=((236, 180, 70), (160, 92, 22)), stripe_amt=0.25, blotch_amt=0.45,
                       eye_glow=90, scute=(56, 48, 42)),
    # Abyssal: deep navy back, slate-blue flanks scattered with pale spots, a pale blue-grey belly
    "abyssal": dict(base=(70, 88, 108), stripe=(30, 38, 52), belly=(198, 208, 214), accent=(52, 66, 84),
                    back=(26, 34, 50), back_amt=0.85, flecks=((160, 180, 196), 0.2),
                    spike_l=(110, 124, 140), spike_d=(24, 30, 42), claw0=(18, 20, 24), claw1=(84, 92, 104),
                    ring=(22, 28, 38), iris=((170, 210, 220), (70, 120, 140)), stripe_amt=0.2, blotch_amt=0.35,
                    eye_glow=100, scute=(44, 56, 72)),
    # Tiger: olive-bronze with dark bars over the back and tail like a tiger shark, a straw-cream belly
    "tiger": dict(base=(130, 122, 86), stripe=(44, 40, 28), belly=(222, 214, 182), accent=(102, 96, 66),
                  back=(88, 84, 58), back_amt=0.5,
                  spike_l=(156, 148, 110), spike_d=(40, 36, 26), claw0=(22, 20, 16), claw1=(98, 92, 70),
                  ring=(36, 32, 22), iris=((240, 196, 70), (170, 110, 24)), stripe_amt=0.95, blotch_amt=0.35,
                  dorsal_stripes=True, eye_glow=90, scute=(84, 78, 54)),
}
if MOSA:
    VARIANTS = MOSA_VARIANTS
# Dunkleosteus: the series look (Walking with Monsters' armoured giant: an olive-bronze, pitted bony shield over a dusky,
# mottled body, a pale belly) and three natural schemes for an open-water predator - countershaded steel-blue and
# silver like a tuna (Cleveland, after the Cleveland Shale of Ohio), a grouper's mottled browns (an ambusher), and an
# olive body barred dark like a barracuda. armour = the bony plates (light, dark), back = the darker back, flecks =
# pale spots scattered over it.
DUNK_VARIANTS = {
    "monsters": dict(base=(104, 100, 80), stripe=(52, 50, 40), belly=(210, 200, 168), accent=(80, 76, 58),
                     back=(64, 62, 48), back_amt=0.7, armour=((156, 144, 108), (82, 74, 56)),
                     spike_l=(150, 140, 110), spike_d=(52, 50, 40), claw0=(24, 22, 18), claw1=(96, 90, 72),
                     ring=(40, 38, 30), iris=((222, 196, 92), (140, 104, 30)), stripe_amt=0.2, blotch_amt=0.75,
                     eye_glow=90, scute=(84, 80, 62)),
    "cleveland": dict(base=(80, 96, 112), stripe=(34, 42, 54), belly=(222, 226, 228), accent=(64, 78, 94),
                      back=(36, 46, 62), back_amt=0.85, flecks=((150, 168, 184), 0.1), armour=((128, 136, 144), (54, 60, 70)),
                      spike_l=(120, 130, 140), spike_d=(30, 36, 46), claw0=(18, 20, 24), claw1=(84, 92, 104),
                      ring=(24, 30, 40), iris=((206, 214, 214), (96, 116, 128)), stripe_amt=0.15, blotch_amt=0.3,
                      eye_glow=100, scute=(56, 64, 76)),
    "grouper": dict(base=(132, 100, 66), stripe=(62, 44, 30), belly=(216, 194, 154), accent=(72, 50, 32),
                    back=(84, 60, 40), back_amt=0.6, flecks=((204, 174, 124), 0.17), armour=((178, 146, 102), (94, 70, 46)),
                    spike_l=(170, 140, 100), spike_d=(60, 42, 28), claw0=(24, 18, 14), claw1=(104, 82, 60),
                    ring=(44, 32, 22), iris=((236, 170, 60), (160, 90, 20)), stripe_amt=0.15, blotch_amt=0.95,
                    eye_glow=90, scute=(98, 74, 50)),
    "barred": dict(base=(112, 120, 96), stripe=(36, 42, 32), belly=(212, 214, 190), accent=(88, 96, 74),
                   back=(70, 80, 62), back_amt=0.65, armour=((144, 150, 122), (66, 72, 56)),
                   spike_l=(140, 148, 120), spike_d=(34, 40, 30), claw0=(20, 22, 18), claw1=(90, 96, 78),
                   ring=(30, 36, 26), iris=((214, 222, 120), (120, 140, 40)), stripe_amt=0.95, blotch_amt=0.3,
                   dorsal_stripes=True, eye_glow=90, scute=(74, 82, 62)),
}
if DUNK:
    VARIANTS = DUNK_VARIANTS
# Parasaurolophus: the film look (Jurassic Park III / Jurassic World: tan-brown, dark tiger stripes over the back, a
# cream belly and an orange-red crest banded dark) and three natural schemes (display colours on the crest, as in
# crested birds and lizards). beak = the bill (base, worn edge); crest = (base, band, tip) with crest_style bands /
# tip / stripe; a calf takes a parent's colours (a small crest).
PARA_VARIANTS = {
    # Isla Sorna (the films): tan-brown with dark stripes over the back and tail, cream belly, orange-red crest
    "isla_sorna": dict(base=(168, 128, 86), stripe=(72, 48, 30), belly=(222, 204, 166), accent=(146, 108, 70),
                       spike_l=(196, 160, 112), spike_d=(80, 56, 36), claw0=(44, 36, 28), claw1=(120, 104, 86),
                       ring=(70, 50, 34), iris=((214, 164, 60), (140, 90, 20)), stripe_amt=0.9, blotch_amt=0.5,
                       dorsal_stripes=True, eye_glow=60, scute=(180, 146, 102), wrinkles=True, wrinkle_amt=0.16,
                       beak=((104, 84, 64), (150, 132, 108)), crest=((204, 94, 46), (92, 42, 26), (232, 150, 80)),
                       crest_style="bands"),
    # Walkeri (Alberta): olive green dappled paler, a straw belly; a deep crimson crest with a pale tip
    "walkeri": dict(base=(110, 118, 72), stripe=(60, 66, 38), belly=(210, 204, 150), accent=(142, 148, 96),
                    spike_l=(150, 156, 106), spike_d=(52, 58, 34), claw0=(36, 34, 28), claw1=(110, 104, 86),
                    ring=(48, 52, 32), iris=((220, 180, 70), (140, 104, 24)), stripe_amt=0.4, blotch_amt=0.9,
                    eye_glow=60, scute=(140, 146, 100), wrinkles=True, wrinkle_amt=0.16, back=(80, 88, 52), back_amt=0.6,
                    beak=((44, 42, 34), (120, 112, 90)), crest=((150, 36, 34), (96, 22, 24), (226, 210, 170)),
                    crest_style="tip"),
    # Tubicen (New Mexico): sandy ochre banded rust, a cream belly; a slate-blue crest striped white
    "tubicen": dict(base=(190, 146, 98), stripe=(130, 70, 40), belly=(232, 214, 178), accent=(166, 124, 82),
                    spike_l=(210, 176, 128), spike_d=(110, 66, 40), claw0=(46, 38, 30), claw1=(130, 112, 92),
                    ring=(112, 74, 46), iris=((224, 170, 70), (150, 92, 24)), stripe_amt=0.75, blotch_amt=0.6,
                    dorsal_stripes=True, eye_glow=60, scute=(206, 170, 124), wrinkles=True, wrinkle_amt=0.16,
                    beak=((60, 50, 40), (140, 122, 100)), crest=((84, 104, 132), (226, 228, 220), (60, 74, 98)),
                    crest_style="stripe"),
    # Dusk (the marshes): slate grey with a darker back, a pale grey belly; a golden crest with a black band
    "dusk": dict(base=(98, 104, 110), stripe=(56, 60, 68), belly=(178, 180, 176), accent=(120, 126, 132),
                 spike_l=(150, 154, 156), spike_d=(44, 46, 52), claw0=(30, 30, 32), claw1=(104, 104, 106),
                 ring=(46, 48, 54), iris=((206, 150, 60), (130, 80, 20)), stripe_amt=0.35, blotch_amt=0.55,
                 eye_glow=60, scute=(128, 132, 136), wrinkles=True, wrinkle_amt=0.18, back=(62, 66, 74), back_amt=0.7,
                 beak=((36, 36, 38), (110, 108, 104)), crest=((214, 174, 62), (34, 32, 30), (240, 214, 120)),
                 crest_style="bands"),
}
if PARA:
    VARIANTS = PARA_VARIANTS
# Corythosaurus: the film look (Jurassic Park III's herds / Jurassic World Evolution: dark-yellow to olive-green mottling
# over the back, a creamy tan underside, a thick dark-grey line between the two; a rosy helmet streaked light grey) and
# three natural schemes. crest_shape "helmet": crest = (base, pattern, rim) painted by angle / radius on the plate with
# crest_style streaks (a fan of pale streaks) / rim (a bright edge) / bars (dark bars across); display = the colour the
# crest flushes to in a breeding male (<variant>_display.png, faded in by the renderer). A calf takes a parent's colours.
CORY_VARIANTS = {
    # Isla Sorna (the films): olive-green mottled dark yellow, a cream-tan belly lined dark grey; a rosy helmet
    "isla_sorna": dict(base=(128, 126, 66), stripe=(62, 60, 58), belly=(226, 208, 164), accent=(186, 160, 64),
                       spike_l=(170, 164, 110), spike_d=(66, 64, 46), claw0=(40, 36, 30), claw1=(118, 108, 90),
                       ring=(58, 56, 40), iris=((214, 168, 60), (140, 92, 20)), stripe_amt=0.35, blotch_amt=0.95,
                       eye_glow=60, scute=(150, 146, 92), wrinkles=True, wrinkle_amt=0.16, back=(98, 102, 56), back_amt=0.55,
                       beak=((58, 52, 44), (138, 126, 104)), crest=((196, 98, 100), (214, 210, 204), (150, 70, 74)),
                       crest_shape="helmet", crest_style="streaks", display=(250, 66, 92)),
    # Casuarius (the cassowary it is named for): glossy brown-black, a dun belly; a blue casque edged scarlet
    "casuarius": dict(base=(80, 70, 62), stripe=(40, 36, 34), belly=(164, 144, 118), accent=(104, 90, 76),
                      spike_l=(110, 100, 90), spike_d=(30, 28, 26), claw0=(26, 24, 22), claw1=(96, 90, 80),
                      ring=(30, 28, 26), iris=((222, 160, 60), (150, 80, 20)), stripe_amt=0.25, blotch_amt=0.45,
                      eye_glow=70, scute=(84, 76, 68), wrinkles=True, wrinkle_amt=0.2, back=(52, 46, 42), back_amt=0.6,
                      beak=((34, 32, 30), (104, 98, 90)), crest=((56, 104, 164), (34, 66, 112), (186, 42, 40)),
                      crest_shape="helmet", crest_style="rim", display=(60, 160, 236)),
    # Delta (the river deltas of the Dinosaur Park Formation): olive-brown barred paler over the back, a straw belly;
    # an ochre helmet barred dark brown
    "delta": dict(base=(120, 104, 70), stripe=(70, 58, 38), belly=(214, 200, 150), accent=(150, 132, 92),
                  spike_l=(170, 156, 116), spike_d=(64, 54, 36), claw0=(40, 34, 28), claw1=(120, 108, 88),
                  ring=(64, 54, 36), iris=((222, 178, 70), (146, 100, 24)), stripe_amt=0.85, blotch_amt=0.5,
                  dorsal_stripes=True, eye_glow=60, scute=(150, 134, 96), wrinkles=True, wrinkle_amt=0.16,
                  beak=((52, 46, 38), (132, 120, 98)), crest=((222, 150, 48), (96, 58, 30), (240, 204, 120)),
                  crest_shape="helmet", crest_style="bars", display=(248, 172, 40)),
    # Red Deer (the badlands it is dug out of): warm rust-tan mottled dark brown, a cream belly; a cream helmet with a
    # crimson rim
    "red_deer": dict(base=(170, 112, 76), stripe=(86, 54, 36), belly=(230, 212, 180), accent=(190, 140, 96),
                     spike_l=(200, 160, 120), spike_d=(84, 52, 34), claw0=(44, 34, 28), claw1=(126, 106, 88),
                     ring=(90, 58, 38), iris=((220, 166, 66), (148, 90, 22)), stripe_amt=0.5, blotch_amt=0.8,
                     eye_glow=60, scute=(190, 140, 100), wrinkles=True, wrinkle_amt=0.16, back=(128, 80, 54), back_amt=0.5,
                     beak=((60, 46, 38), (140, 120, 100)), crest=((226, 208, 172), (176, 150, 120), (168, 40, 44)),
                     crest_shape="helmet", crest_style="rim", display=(226, 54, 58)),
}
if CORY:
    VARIANTS = CORY_VARIANTS
# Edmontosaurus: the game look (Jurassic World Evolution: olive-green over the back with dark brown bands, a cream
# belly; a red comb) and three natural schemes after the fossil sites and the documentaries. The male's fleshy comb is
# painted like the Corythosaurus' helmet (crest_shape "helmet": crest = (base, pattern, rim), crest_style bars /
# rim / streaks); display = the colour it flushes to (<variant>_display.png). A calf takes a parent's colours.
EDMONTO_VARIANTS = {
    # Evolution (Jurassic World Evolution's herds): olive-green back banded dark brown, khaki flanks, a cream belly;
    # a red comb
    "evolution": dict(base=(126, 122, 80), stripe=(66, 54, 36), belly=(226, 214, 176), accent=(150, 140, 92),
                      spike_l=(160, 150, 106), spike_d=(62, 54, 38), claw0=(40, 36, 30), claw1=(118, 108, 90),
                      ring=(60, 52, 36), iris=((214, 168, 60), (140, 92, 20)), stripe_amt=0.8, blotch_amt=0.45,
                      dorsal_stripes=True, eye_glow=60, scute=(140, 132, 90), wrinkles=True, wrinkle_amt=0.16,
                      back=(96, 98, 56), back_amt=0.55,
                      beak=((60, 54, 44), (146, 134, 110)), crest=((176, 64, 52), (120, 38, 34), (214, 120, 92)),
                      crest_shape="helmet", crest_style="bars", display=(236, 46, 40)),
    # Regalis (the Horseshoe Canyon "rooster comb" animal): slate-grey back, buff flanks dappled, a pale belly; a
    # bright scarlet comb
    "regalis": dict(base=(100, 102, 112), stripe=(50, 50, 58), belly=(222, 198, 152), accent=(176, 152, 110),
                    spike_l=(150, 146, 136), spike_d=(52, 50, 50), claw0=(30, 30, 30), claw1=(104, 100, 94),
                    ring=(48, 46, 46), iris=((222, 170, 64), (146, 88, 22)), stripe_amt=0.6, blotch_amt=0.6,
                    dorsal_stripes=True, eye_glow=60, scute=(150, 144, 130), wrinkles=True, wrinkle_amt=0.18,
                    back=(54, 56, 66), back_amt=0.75,
                    beak=((36, 34, 32), (112, 106, 98)), crest=((200, 44, 40), (140, 26, 30), (236, 96, 70)),
                    crest_shape="helmet", crest_style="rim", display=(255, 40, 34)),
    # Hell Creek (E. annectens, the T. rex's country): warm brown dappled darker over the back, a sandy belly; a
    # rusty-orange comb streaked pale
    "hell_creek": dict(base=(146, 108, 74), stripe=(78, 52, 34), belly=(222, 200, 160), accent=(176, 136, 96),
                       spike_l=(184, 150, 112), spike_d=(74, 50, 32), claw0=(42, 34, 28), claw1=(124, 106, 88),
                       ring=(76, 52, 34), iris=((220, 166, 66), (148, 90, 22)), stripe_amt=0.45, blotch_amt=0.9,
                       eye_glow=60, scute=(168, 128, 92), wrinkles=True, wrinkle_amt=0.16, back=(110, 76, 50), back_amt=0.55,
                       beak=((58, 46, 38), (140, 120, 100)), crest=((206, 112, 50), (234, 196, 150), (160, 70, 36)),
                       crest_shape="helmet", crest_style="streaks", display=(250, 104, 30)),
    # Arctic (the Prince Creek herds of Alaska - Prehistoric Planet's Ice Worlds): pale ash-grey mottled charcoal,
    # a dark back, an off-white belly; a dark wine comb rimmed pink
    "arctic": dict(base=(196, 192, 182), stripe=(70, 70, 72), belly=(236, 234, 226), accent=(214, 210, 200),
                   spike_l=(176, 174, 168), spike_d=(58, 58, 60), claw0=(32, 32, 34), claw1=(112, 110, 108),
                   ring=(62, 62, 64), iris=((200, 150, 70), (120, 80, 30)), stripe_amt=0.35, blotch_amt=1.0,
                   eye_glow=70, scute=(170, 166, 158), wrinkles=True, wrinkle_amt=0.2, back=(120, 118, 114), back_amt=0.5,
                   beak=((44, 42, 42), (120, 116, 112)), crest=((110, 40, 56), (70, 26, 38), (214, 120, 140)),
                   crest_shape="helmet", crest_style="rim", display=(226, 52, 96)),
}
if EDMONTO:
    VARIANTS = EDMONTO_VARIANTS
# Lambeosaurus: the film / game look (Isla Sorna - Jurassic World Alive's: tan, dark brown markings, a pale underside,
# an orange crest) and three natural schemes. crest_shape "hatchet": the blade (crest1) is painted like the
# Corythosaurus' helmet (crest = (base, pattern, rim), crest_style streaks / rim / bars), the spur (crest2) runs from
# the blade's colour out to spur (its colour at the tip). A calf takes a parent's colours.
LAMBEO_VARIANTS = {
    # Isla Sorna (the films' islands; Jurassic World Alive's colours): tan, dark brown markings, a cream belly; an
    # orange hatchet streaked darker, the spur tipped dark brown
    "isla_sorna": dict(base=(178, 138, 92), stripe=(86, 58, 38), belly=(228, 212, 178), accent=(156, 116, 76),
                       spike_l=(200, 166, 120), spike_d=(84, 58, 38), claw0=(44, 36, 28), claw1=(122, 106, 88),
                       ring=(82, 56, 36), iris=((216, 166, 62), (142, 92, 22)), stripe_amt=0.85, blotch_amt=0.6,
                       dorsal_stripes=True, eye_glow=60, scute=(186, 150, 106), wrinkles=True, wrinkle_amt=0.16,
                       beak=((70, 56, 44), (150, 132, 108)), crest=((228, 124, 46), (150, 66, 30), (246, 192, 112)),
                       crest_shape="hatchet", crest_style="streaks", spur=(96, 52, 30)),
    # Lambei (Alberta's Dinosaur Park Formation): sage green dappled olive, a straw belly; a mustard-yellow hatchet
    # rimmed black, the spur black
    "lambei": dict(base=(118, 128, 88), stripe=(62, 70, 46), belly=(214, 208, 160), accent=(146, 154, 106),
                   spike_l=(160, 166, 120), spike_d=(56, 62, 40), claw0=(36, 34, 28), claw1=(110, 104, 86),
                   ring=(54, 60, 38), iris=((222, 178, 70), (142, 102, 24)), stripe_amt=0.35, blotch_amt=0.95,
                   eye_glow=60, scute=(146, 152, 108), wrinkles=True, wrinkle_amt=0.16, back=(84, 94, 60), back_amt=0.6,
                   beak=((44, 42, 34), (122, 114, 92)), crest=((226, 182, 52), (150, 112, 30), (40, 36, 30)),
                   crest_shape="hatchet", crest_style="rim", spur=(42, 38, 32)),
    # Magnicristatus (the great-crested one): deep chestnut, a darker back, a buff belly; an ivory hatchet barred
    # crimson, the spur crimson
    "magnicristatus": dict(base=(132, 76, 52), stripe=(70, 38, 28), belly=(220, 196, 160), accent=(160, 100, 70),
                           spike_l=(184, 132, 100), spike_d=(66, 36, 26), claw0=(40, 30, 26), claw1=(120, 100, 86),
                           ring=(70, 40, 30), iris=((224, 164, 66), (150, 86, 22)), stripe_amt=0.4, blotch_amt=0.7,
                           eye_glow=60, scute=(156, 104, 78), wrinkles=True, wrinkle_amt=0.18, back=(92, 50, 36), back_amt=0.65,
                           beak=((46, 36, 30), (130, 112, 96)), crest=((232, 222, 196), (168, 40, 44), (196, 60, 56)),
                           crest_shape="hatchet", crest_style="bars", spur=(170, 42, 44)),
    # Estuary (the coasts and river deltas): slate blue-grey, countershaded to a white belly; a teal hatchet streaked
    # white, the spur white
    "estuary": dict(base=(104, 116, 126), stripe=(58, 66, 78), belly=(222, 224, 220), accent=(126, 138, 146),
                    spike_l=(160, 168, 172), spike_d=(48, 54, 62), claw0=(30, 30, 34), claw1=(106, 108, 112),
                    ring=(52, 58, 68), iris=((210, 156, 62), (130, 84, 20)), stripe_amt=0.3, blotch_amt=0.55,
                    eye_glow=60, scute=(132, 142, 150), wrinkles=True, wrinkle_amt=0.18, back=(66, 76, 88), back_amt=0.75,
                    beak=((36, 38, 42), (112, 112, 110)), crest=((46, 132, 136), (214, 230, 226), (30, 84, 92)),
                    crest_shape="hatchet", crest_style="streaks", spur=(226, 232, 228)),
}
if LAMBEO:
    VARIANTS = LAMBEO_VARIANTS
# Brachiosaurus: the film look (Jurassic Park's first dinosaur: grey-green, faint darker bands down the neck, a pale
# throat and belly) and three natural schemes. crest = (the nasal arch colour, how strongly it shows) - a display
# flush on the arch; neck_bands = vertical bands down the neck (giraffe-like); patches = reticulated blotches
# (a giraffe's pattern); scute = the low knobs down the back.
BRACHIO_VARIANTS = {
    # Nublar: the films' muted grey-green, a darker back, faint bands down the neck, a cream throat and belly
    "nublar": dict(base=(116, 122, 98), stripe=(74, 80, 62), belly=(188, 184, 156), accent=(100, 106, 84),
                   back=(84, 90, 70), back_amt=0.7, spike_l=(160, 160, 140), spike_d=(70, 72, 60),
                   claw0=(40, 38, 34), claw1=(120, 114, 100), ring=(66, 70, 56), iris=((196, 160, 80), (120, 90, 30)),
                   stripe_amt=0.35, blotch_amt=0.6, eye_glow=50, scute=(132, 136, 112), wrinkles=True, wrinkle_amt=0.26,
                   neck_bands=0.45, crest=((128, 116, 92), 0.3)),
    # Morrison (Brachiosaurus altithorax, Colorado): sandy ochre, rust bands over the back, a cream belly
    "morrison": dict(base=(170, 140, 98), stripe=(122, 78, 48), belly=(222, 204, 166), accent=(148, 118, 80),
                     spike_l=(212, 190, 150), spike_d=(96, 70, 48), claw0=(44, 36, 30), claw1=(128, 112, 92),
                     ring=(108, 80, 54), iris=((214, 164, 70), (140, 90, 24)), stripe_amt=0.65, blotch_amt=0.7,
                     dorsal_stripes=True, eye_glow=50, scute=(184, 156, 116), wrinkles=True, wrinkle_amt=0.24,
                     crest=((164, 92, 56), 0.5)),
    # Tendaguru (Giraffatitan, Tanzania): warm chestnut patches on a cream ground, like a giraffe
    "tendaguru": dict(base=(200, 182, 146), stripe=(116, 72, 44), belly=(226, 214, 186), accent=(132, 86, 52),
                      spike_l=(216, 200, 164), spike_d=(90, 62, 40), claw0=(42, 34, 28), claw1=(126, 108, 88),
                      ring=(100, 70, 46), iris=((210, 150, 60), (130, 80, 20)), stripe_amt=0.0, blotch_amt=0.0,
                      eye_glow=50, scute=(170, 140, 104), wrinkles=True, wrinkle_amt=0.22,
                      patches=((132, 82, 48), 0.85), crest=((120, 70, 42), 0.35)),
    # Highland: dark slate grey like an elephant, the nasal arch flushed crimson (a display)
    "highland": dict(base=(92, 94, 100), stripe=(60, 62, 70), belly=(146, 146, 146), accent=(80, 82, 90),
                     back=(64, 66, 74), back_amt=0.6, spike_l=(150, 150, 152), spike_d=(44, 44, 48),
                     claw0=(30, 30, 32), claw1=(104, 104, 106), ring=(50, 50, 56), iris=((200, 120, 50), (120, 60, 20)),
                     stripe_amt=0.3, blotch_amt=0.5, eye_glow=50, scute=(112, 112, 118), wrinkles=True, wrinkle_amt=0.3,
                     crest=((168, 44, 40), 0.8)),
}
if BRACHIO:
    VARIANTS = BRACHIO_VARIANTS
# Diplodocus: one look from the screen (Walking with Dinosaurs' "Time of the Titans" herds) and three natural schemes.
# saddles = (colour, strength): dark crossbands over the back and down the whole tail, fading on the flanks (a
# diplodocid's counter-shaded "zebra" banding); tail_tip = the whiplash darkening to its tip; dapple = small pale
# spots over the back (forest light). The keratin spines (scute) down the midline get their own colour.
DIPLO_VARIANTS = {
    # Titans (Walking with Dinosaurs, 1999): grey-olive, darker brown saddles over the back and tail, a pale belly
    "titans": dict(base=(126, 124, 104), stripe=(86, 78, 62), belly=(196, 188, 160), accent=(108, 104, 86),
                   back=(92, 88, 72), back_amt=0.6, spike_l=(150, 140, 116), spike_d=(66, 60, 48),
                   claw0=(40, 36, 32), claw1=(122, 114, 100), ring=(70, 66, 54), iris=((196, 156, 70), (120, 84, 26)),
                   stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(96, 88, 70), wrinkles=True, wrinkle_amt=0.24,
                   saddles=((74, 62, 48), 0.8), tail_tip=((70, 64, 54), 0.6)),
    # Morrison (D. carnegii, Wyoming): sandy tan with bold rust-brown crossbands over the back and down the tail
    "morrison": dict(base=(178, 150, 108), stripe=(124, 82, 50), belly=(228, 212, 176), accent=(152, 122, 84),
                     spike_l=(196, 168, 126), spike_d=(92, 64, 42), claw0=(44, 36, 30), claw1=(128, 112, 92),
                     ring=(108, 80, 54), iris=((214, 164, 70), (140, 90, 24)), stripe_amt=0.35, blotch_amt=0.6,
                     eye_glow=50, scute=(120, 82, 54), wrinkles=True, wrinkle_amt=0.22,
                     saddles=((116, 70, 42), 0.85), tail_tip=((96, 60, 40), 0.5)),
    # Fernwood (the forest herds): deep moss green above, dappled with pale spots, a cream throat and belly
    "fernwood": dict(base=(92, 112, 72), stripe=(58, 74, 46), belly=(200, 198, 158), accent=(80, 98, 62),
                     back=(62, 80, 50), back_amt=0.75, spike_l=(126, 132, 92), spike_d=(48, 58, 36),
                     claw0=(36, 34, 28), claw1=(114, 110, 92), ring=(56, 66, 44), iris=((206, 170, 70), (128, 96, 26)),
                     stripe_amt=0.25, blotch_amt=0.7, eye_glow=50, scute=(70, 84, 52), wrinkles=True, wrinkle_amt=0.22,
                     dapple=((176, 178, 136), 0.55), tail_tip=((50, 60, 40), 0.45)),
    # Seismo (D. hallorum, the old "Seismosaurus" of New Mexico): rusty red-brown, dark bands, a pale throat
    "seismo": dict(base=(150, 92, 66), stripe=(92, 52, 38), belly=(214, 184, 150), accent=(130, 80, 58),
                   back=(110, 64, 46), back_amt=0.6, spike_l=(176, 132, 100), spike_d=(70, 40, 30),
                   claw0=(38, 30, 26), claw1=(120, 102, 86), ring=(96, 60, 44), iris=((220, 150, 60), (140, 74, 20)),
                   stripe_amt=0.3, blotch_amt=0.6, eye_glow=50, scute=(84, 50, 36), wrinkles=True, wrinkle_amt=0.26,
                   saddles=((80, 42, 32), 0.75), neck_bands=0.25, tail_tip=((60, 36, 28), 0.6)),
}
if DIPLO:
    VARIANTS = DIPLO_VARIANTS
# Apatosaurus: the film look (Jurassic World: a variable grey, darker over the back, the underside of the neck pale, and
# THIN, triangular vertical stripes down the flanks and neck - pale on this one; blue eyes) and three natural schemes.
# flank_stripes = (colour, strength, frequency) - narrow upright stripes, widest low on the flank and pointed at the top;
# saddles = dark bands across the back (amount); whip = the darker tip of the whip tail (amount); neck_bands as the
# Brachiosaurus'.
APATO_VARIANTS = {
    # Jurassic World (the Gyrosphere valley herd): grey with a faint tan cast, a slate back, pale stripes, blue eyes
    "jurassic_world": dict(base=(132, 130, 122), stripe=(96, 98, 100), belly=(196, 192, 178), accent=(116, 114, 108),
                           back=(86, 90, 96), back_amt=0.75, spike_l=(160, 158, 150), spike_d=(70, 70, 70),
                           claw0=(38, 36, 34), claw1=(118, 112, 102), ring=(64, 66, 70), iris=((110, 170, 220), (34, 80, 150)),
                           stripe_amt=0.2, blotch_amt=0.45, eye_glow=50, scute=(140, 140, 134), wrinkles=True,
                           wrinkle_amt=0.28, flank_stripes=((206, 202, 188), 0.45, 0.9), whip=0.35),
    # Morrison (Como Bluff, Wyoming): olive-brown, dark bands over the back, a buff belly
    "morrison": dict(base=(132, 114, 82), stripe=(84, 66, 44), belly=(206, 190, 150), accent=(118, 100, 70),
                     spike_l=(190, 172, 134), spike_d=(86, 66, 44), claw0=(44, 36, 30), claw1=(128, 112, 92),
                     ring=(90, 72, 50), iris=((206, 156, 70), (130, 84, 24)), stripe_amt=0.55, blotch_amt=0.65,
                     dorsal_stripes=True, eye_glow=50, scute=(158, 138, 102), wrinkles=True, wrinkle_amt=0.24,
                     saddles=0.55, whip=0.5),
    # Louisae (the Carnegie quarry, Utah): warm russet with darker stripes, a cream throat and belly
    "louisae": dict(base=(156, 98, 66), stripe=(98, 54, 36), belly=(222, 200, 164), accent=(138, 84, 56),
                    back=(112, 66, 44), back_amt=0.6, spike_l=(200, 164, 128), spike_d=(88, 52, 36), claw0=(42, 34, 28),
                    claw1=(126, 104, 84), ring=(94, 60, 40), iris=((214, 160, 66), (140, 86, 22)), stripe_amt=0.3,
                    blotch_amt=0.55, eye_glow=50, scute=(170, 120, 88), wrinkles=True, wrinkle_amt=0.24,
                    flank_stripes=((96, 52, 34), 0.55, 0.75), neck_bands=0.25, whip=0.45),
    # Floodplain: dark olive-green, mottled like an elephant's hide in the mud, pale underneath
    "floodplain": dict(base=(92, 104, 78), stripe=(62, 72, 52), belly=(172, 174, 142), accent=(80, 92, 66),
                       back=(64, 74, 56), back_amt=0.7, spike_l=(150, 156, 128), spike_d=(56, 62, 46), claw0=(36, 36, 30),
                       claw1=(112, 110, 94), ring=(54, 60, 44), iris=((196, 170, 80), (118, 96, 30)), stripe_amt=0.3,
                       blotch_amt=0.8, eye_glow=50, scute=(112, 122, 94), wrinkles=True, wrinkle_amt=0.32, whip=0.4),
}
if APATO:
    VARIANTS = APATO_VARIANTS
# Mamenchisaurus: one look from the screen (The Lost World: the herd in the hunters' roundup on Isla Sorna) and three
# natural schemes. As the Diplodocus (diplo_skin): saddles / dapple / tail_tip; neck_bands as the Brachiosaurus';
# mamen_skin(): streaks = (colour, strength) - thin pale upright streaks down the neck and flanks (light through
# bamboo); club = (bone, knobs) - the tail club.
MAMEN_VARIANTS = {
    # Sorna (The Lost World, 1997): dusky grey-brown, a darker back, faint dark bands down the long neck, a pale throat
    "sorna": dict(base=(128, 116, 98), stripe=(84, 74, 62), belly=(196, 186, 162), accent=(112, 102, 86),
                  back=(90, 82, 70), back_amt=0.65, spike_l=(156, 144, 122), spike_d=(70, 62, 52),
                  claw0=(40, 36, 32), claw1=(120, 112, 98), ring=(72, 64, 54), iris=((200, 160, 76), (124, 88, 30)),
                  stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(146, 134, 112), wrinkles=True, wrinkle_amt=0.26,
                  neck_bands=0.35, saddles=((86, 76, 62), 0.45), club=((150, 136, 112), (92, 82, 68))),
    # Sichuan (the red beds of the Shaximiao Formation): rusty orange-brown, dark crossbands, a cream belly
    "sichuan": dict(base=(168, 104, 64), stripe=(104, 58, 36), belly=(226, 198, 158), accent=(146, 90, 56),
                    back=(122, 70, 44), back_amt=0.6, spike_l=(200, 150, 108), spike_d=(90, 52, 34),
                    claw0=(44, 34, 28), claw1=(128, 106, 86), ring=(104, 62, 40), iris=((222, 160, 62), (146, 82, 22)),
                    stripe_amt=0.35, blotch_amt=0.6, eye_glow=50, scute=(184, 128, 88), wrinkles=True, wrinkle_amt=0.24,
                    saddles=((104, 56, 34), 0.7), tail_tip=((92, 52, 34), 0.4), club=((196, 156, 116), (110, 66, 42))),
    # Bamboo (the forest herds): olive green above, thin pale streaks like light through the stems, a pale belly
    "bamboo": dict(base=(104, 116, 74), stripe=(66, 78, 46), belly=(206, 204, 162), accent=(90, 102, 64),
                   back=(70, 84, 50), back_amt=0.7, spike_l=(150, 156, 110), spike_d=(56, 64, 40),
                   claw0=(38, 36, 30), claw1=(116, 112, 92), ring=(60, 70, 44), iris=((210, 176, 72), (130, 98, 28)),
                   stripe_amt=0.25, blotch_amt=0.6, eye_glow=50, scute=(120, 132, 86), wrinkles=True, wrinkle_amt=0.22,
                   streaks=((196, 200, 150), 0.5), club=((160, 162, 120), (74, 84, 52))),
    # Monsoon: dark slate grey-blue, dappled with pale spots over the back, a cream throat and belly
    "monsoon": dict(base=(96, 102, 108), stripe=(62, 66, 72), belly=(204, 200, 184), accent=(84, 90, 96),
                    back=(66, 72, 80), back_amt=0.7, spike_l=(150, 152, 150), spike_d=(56, 58, 62),
                    claw0=(36, 36, 38), claw1=(116, 114, 110), ring=(58, 62, 68), iris=((196, 176, 96), (120, 100, 40)),
                    stripe_amt=0.25, blotch_amt=0.65, eye_glow=50, scute=(128, 132, 134), wrinkles=True, wrinkle_amt=0.28,
                    dapple=((180, 184, 176), 0.5), neck_bands=0.2, club=((172, 170, 160), (70, 72, 76))),
}
if MAMEN:
    VARIANTS = MAMEN_VARIANTS
# Camarasaurus: the game look (Jurassic World Evolution's "blunt-nosed" sauropod: dusty tan-grey, darker brown bands
# over the back, a pale belly, the domed snout flushed rust) and three natural schemes. crest = the domed snout over the
# big nostrils (brachio_skin's arch flush); saddles / dapple = diplo_skin's crossbands and pale spots over the back.
CAMARA_VARIANTS = {
    # Evolution (Jurassic World Evolution): dusty tan-grey, brown saddles over the back and neck, a cream belly
    "evolution": dict(base=(150, 138, 116), stripe=(98, 80, 60), belly=(212, 200, 172), accent=(130, 118, 98),
                      back=(110, 98, 80), back_amt=0.6, spike_l=(176, 164, 140), spike_d=(80, 70, 56),
                      claw0=(42, 38, 32), claw1=(124, 116, 100), ring=(84, 74, 58), iris=((200, 150, 64), (126, 82, 24)),
                      stripe_amt=0.3, blotch_amt=0.6, eye_glow=50, scute=(132, 118, 96), wrinkles=True, wrinkle_amt=0.26,
                      saddles=((96, 76, 56), 0.8), neck_bands=0.3, crest=((150, 92, 64), 0.3)),
    # Supremus (Cope's giant, Garden Park, Colorado): warm ochre-brown, dark chestnut saddles, a buff belly
    "supremus": dict(base=(166, 120, 78), stripe=(108, 66, 40), belly=(222, 198, 156), accent=(146, 104, 66),
                     spike_l=(204, 170, 126), spike_d=(96, 62, 40), claw0=(44, 36, 30), claw1=(128, 110, 90),
                     ring=(106, 72, 46), iris=((214, 160, 66), (138, 86, 22)), stripe_amt=0.45, blotch_amt=0.65,
                     dorsal_stripes=True, eye_glow=50, scute=(176, 136, 96), wrinkles=True, wrinkle_amt=0.24,
                     saddles=((104, 60, 38), 0.8), crest=((176, 100, 60), 0.35)),
    # Lentus (the young one of Dinosaur National Monument, Utah): sage green-grey dappled with pale spots
    "lentus": dict(base=(110, 122, 96), stripe=(70, 82, 60), belly=(200, 198, 168), accent=(96, 108, 84),
                   back=(78, 90, 66), back_amt=0.7, spike_l=(148, 154, 128), spike_d=(56, 64, 46),
                   claw0=(36, 36, 30), claw1=(114, 112, 96), ring=(62, 70, 52), iris=((204, 170, 76), (126, 98, 30)),
                   stripe_amt=0.25, blotch_amt=0.7, eye_glow=50, scute=(96, 108, 80), wrinkles=True, wrinkle_amt=0.22,
                   dapple=((186, 186, 150), 0.55), crest=((120, 120, 92), 0.25)),
    # Uplands (the migrants to the western highlands): slate blue-grey, pale bands down the neck, the dome flushed red
    "uplands": dict(base=(104, 108, 116), stripe=(70, 72, 82), belly=(170, 170, 168), accent=(92, 96, 104),
                    back=(72, 76, 86), back_amt=0.65, spike_l=(156, 158, 160), spike_d=(50, 52, 58),
                    claw0=(32, 32, 34), claw1=(108, 108, 110), ring=(56, 58, 66), iris=((206, 130, 56), (128, 64, 20)),
                    stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(120, 122, 128), wrinkles=True, wrinkle_amt=0.3,
                    saddles=((66, 68, 80), 0.6), neck_bands=0.35, crest=((166, 60, 50), 0.5)),
}
if CAMARA:
    VARIANTS = CAMARA_VARIANTS
# Nigersaurus: the game look (Jurassic World Evolution's Nigersaurus: brown, a lighter underbelly) and three natural
# schemes for the river plains of the Elrhaz Formation (Niger). saddles / dapple = diplo_skin's crossbands and pale spots
# over the back; muzzle = niger_skin's dark horny edge of the wide muzzle (colour, amount), the pale tooth comb under it.
NIGER_VARIANTS = {
    # Evolution (Jurassic World Evolution): warm mid brown, darker over the back, a light buff underbelly and throat
    "evolution": dict(base=(132, 98, 68), stripe=(88, 62, 42), belly=(214, 190, 152), accent=(118, 88, 60),
                      back=(96, 70, 48), back_amt=0.6, spike_l=(168, 136, 100), spike_d=(74, 54, 38),
                      claw0=(40, 34, 28), claw1=(122, 110, 94), ring=(80, 60, 42), iris=((206, 150, 60), (130, 80, 22)),
                      stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(112, 84, 58), wrinkles=True, wrinkle_amt=0.24,
                      saddles=((90, 64, 44), 0.45), muzzle=((58, 46, 36), 0.7)),
    # Elrhaz (the river plains of the Elrhaz Formation): sandy ochre with bold rust crossbands over the back and tail
    "elrhaz": dict(base=(184, 150, 100), stripe=(132, 86, 50), belly=(232, 214, 176), accent=(160, 124, 80),
                   spike_l=(204, 176, 130), spike_d=(98, 66, 40), claw0=(44, 36, 30), claw1=(130, 114, 94),
                   ring=(112, 82, 52), iris=((218, 166, 70), (142, 92, 24)), stripe_amt=0.35, blotch_amt=0.6,
                   eye_glow=50, scute=(130, 90, 56), wrinkles=True, wrinkle_amt=0.22,
                   saddles=((128, 76, 44), 0.85), tail_tip=((100, 62, 40), 0.4), muzzle=((70, 50, 34), 0.65)),
    # Gadoufaoua (the fossil field "where camels fear to go"): pale dune grey-buff, a dark face, faint bands
    "gadoufaoua": dict(base=(170, 162, 142), stripe=(112, 104, 88), belly=(222, 216, 198), accent=(150, 142, 124),
                       back=(128, 120, 104), back_amt=0.5, spike_l=(196, 190, 172), spike_d=(86, 80, 68),
                       claw0=(38, 36, 32), claw1=(126, 120, 108), ring=(92, 86, 72), iris=((196, 150, 70), (118, 80, 28)),
                       stripe_amt=0.25, blotch_amt=0.5, eye_glow=50, scute=(136, 128, 110), wrinkles=True, wrinkle_amt=0.28,
                       saddles=((118, 108, 92), 0.5), neck_bands=0.25, muzzle=((52, 48, 42), 0.85)),
    # Tenere (the green delta the Tenere desert once was): deep olive green above, dappled pale, a cream belly
    "tenere": dict(base=(96, 112, 70), stripe=(62, 76, 44), belly=(206, 200, 160), accent=(84, 98, 60),
                   back=(64, 80, 46), back_amt=0.75, spike_l=(132, 138, 96), spike_d=(50, 60, 36),
                   claw0=(36, 34, 28), claw1=(116, 112, 92), ring=(58, 68, 44), iris=((210, 172, 70), (130, 98, 26)),
                   stripe_amt=0.25, blotch_amt=0.7, eye_glow=50, scute=(76, 90, 54), wrinkles=True, wrinkle_amt=0.22,
                   dapple=((180, 182, 138), 0.55), muzzle=((48, 54, 36), 0.6)),
}
if NIGER:
    VARIANTS = NIGER_VARIANTS
# Dreadnoughtus: the film / game look (Jurassic World Dominion's Biosyn valley titanosaur, Jurassic World Evolution 2's
# "dirty light brown") and three natural schemes. saddles / dapple = diplo_skin's crossbands and pale spots; dread_skin():
# plates = (colour, strength) - the osteoderm plates on the flanks picked out paler / darker than the hide; sac = (colour,
# strength) - the male's throat sac (it flushes when blown up in display); mud = strength of the dried-mud lower legs.
DREAD_VARIANTS = {
    # Dominion (Jurassic World Dominion / Evolution 2): dirty light brown-grey, a darker back, faint bands down the neck
    "dominion": dict(base=(146, 132, 112), stripe=(96, 84, 68), belly=(204, 194, 170), accent=(128, 116, 98),
                     back=(104, 94, 80), back_amt=0.65, spike_l=(176, 164, 140), spike_d=(80, 70, 58),
                     claw0=(42, 38, 32), claw1=(124, 116, 100), ring=(84, 74, 60), iris=((196, 150, 70), (122, 82, 26)),
                     stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(172, 160, 136), wrinkles=True, wrinkle_amt=0.3,
                     neck_bands=0.3, saddles=((98, 86, 70), 0.45), plates=((184, 170, 146), 0.5),
                     sac=((168, 92, 74), 0.4), mud=0.45),
    # Moss (Jurassic World Evolution's dark moss base genome): dark moss green, a near-black back, an olive belly
    "moss": dict(base=(82, 96, 62), stripe=(52, 62, 40), belly=(160, 164, 120), accent=(72, 84, 54),
                 back=(50, 60, 40), back_amt=0.75, spike_l=(128, 138, 96), spike_d=(44, 52, 34),
                 claw0=(34, 34, 28), claw1=(108, 106, 88), ring=(48, 56, 38), iris=((200, 176, 80), (120, 98, 30)),
                 stripe_amt=0.3, blotch_amt=0.7, eye_glow=50, scute=(104, 116, 80), wrinkles=True, wrinkle_amt=0.3,
                 dapple=((128, 140, 96), 0.4), plates=((118, 128, 88), 0.45), sac=((176, 110, 62), 0.4), mud=0.35),
    # Patagonia (the red beds of the Cerro Fortaleza Formation): warm ochre, dark rust saddles, a cream belly
    "patagonia": dict(base=(178, 134, 88), stripe=(118, 74, 46), belly=(228, 206, 168), accent=(156, 114, 74),
                      back=(132, 90, 58), back_amt=0.55, spike_l=(210, 178, 134), spike_d=(100, 66, 42),
                      claw0=(46, 38, 30), claw1=(130, 112, 92), ring=(110, 74, 48), iris=((216, 160, 64), (140, 86, 22)),
                      stripe_amt=0.4, blotch_amt=0.6, eye_glow=50, scute=(196, 160, 116), wrinkles=True, wrinkle_amt=0.26,
                      saddles=((116, 66, 40), 0.7), plates=((204, 170, 126), 0.45), sac=((186, 76, 54), 0.45), mud=0.4),
    # Ashfall (herds of the volcanic nesting grounds): charcoal grey dappled with pale ash, a smoke-grey belly
    "ashfall": dict(base=(92, 92, 96), stripe=(58, 58, 64), belly=(178, 176, 170), accent=(80, 80, 86),
                    back=(60, 60, 66), back_amt=0.7, spike_l=(150, 148, 146), spike_d=(52, 52, 56),
                    claw0=(32, 32, 34), claw1=(108, 106, 104), ring=(54, 54, 60), iris=((214, 120, 48), (140, 58, 18)),
                    stripe_amt=0.25, blotch_amt=0.6, eye_glow=50, scute=(132, 130, 128), wrinkles=True, wrinkle_amt=0.32,
                    dapple=((190, 188, 180), 0.5), neck_bands=0.2, plates=((150, 146, 140), 0.5),
                    sac=((196, 64, 44), 0.5), mud=0.3),
}
if DREAD:
    VARIANTS = DREAD_VARIANTS
# Ankylodocus (the lab hybrid): the game looks and two of the lab's own. The hide is a diplodocid's (saddles = dark
# crossbands over the back and down the tail; dapple = pale spots), the armour an ankylosaur's: osteo = (osteoderm
# root, worn keel), spike_l / spike_d = the keratin of the spikes and horns (worn point, root), club = (bone, pitting).
ANKYDOC_VARIANTS = {
    # Wu (Jurassic World Evolution: Secrets of Dr. Wu): a grey-olive hide, dark brown saddles, brown armour with pale keels
    "wu": dict(base=(118, 116, 94), stripe=(82, 76, 60), belly=(192, 182, 152), accent=(104, 100, 82),
               back=(88, 84, 68), back_amt=0.6, spike_l=(212, 198, 166), spike_d=(76, 64, 50),
               claw0=(38, 34, 30), claw1=(118, 110, 96), ring=(64, 58, 48), iris=((206, 162, 70), (124, 84, 26)),
               stripe_amt=0.3, blotch_amt=0.55, eye_glow=50, scute=(82, 72, 58), wrinkles=True, wrinkle_amt=0.26,
               saddles=((72, 60, 46), 0.75), osteo=((80, 68, 54), (198, 182, 150)), club=((184, 168, 136), (88, 76, 60)),
               beak=((40, 36, 32), (110, 100, 86))),
    # Game (Jurassic World: The Game): a green body - leaf green, a darker back, olive armour with straw keels, a cream belly
    "game": dict(base=(92, 124, 66), stripe=(56, 82, 40), belly=(210, 206, 158), accent=(80, 110, 58),
                 back=(60, 88, 44), back_amt=0.7, spike_l=(214, 204, 156), spike_d=(66, 70, 40),
                 claw0=(36, 34, 26), claw1=(110, 106, 84), ring=(52, 70, 38), iris=((214, 186, 70), (132, 104, 24)),
                 stripe_amt=0.3, blotch_amt=0.6, eye_glow=50, scute=(70, 84, 48), wrinkles=True, wrinkle_amt=0.22,
                 dapple=((168, 182, 118), 0.4), osteo=((66, 80, 44), (204, 198, 150)), club=((192, 184, 140), (82, 86, 54)),
                 beak=((36, 38, 30), (104, 102, 82))),
    # Ironclad (the lab's own): charcoal grey, near-black armour with bone-white keels, spikes and club
    "ironclad": dict(base=(80, 80, 82), stripe=(54, 54, 58), belly=(164, 162, 156), accent=(70, 70, 74),
                     back=(58, 58, 62), back_amt=0.6, spike_l=(226, 220, 206), spike_d=(42, 42, 44),
                     claw0=(28, 28, 30), claw1=(100, 100, 104), ring=(42, 42, 46), iris=((220, 126, 50), (130, 60, 18)),
                     stripe_amt=0.3, blotch_amt=0.5, eye_glow=55, scute=(52, 52, 56), wrinkles=True, wrinkle_amt=0.26,
                     saddles=((44, 44, 48), 0.5), osteo=((44, 44, 48), (224, 218, 204)), club=((226, 218, 202), (98, 94, 88)),
                     beak=((30, 30, 32), (96, 96, 100))),
    # Rust (the lab's own, after the nodosaur Borealopelta's countershading): a reddish-brown back fading to a buff belly,
    # dark rust bands down the tail, rust-brown armour with sandy keels
    "rust": dict(base=(150, 98, 66), stripe=(104, 62, 40), belly=(220, 192, 154), accent=(130, 84, 56),
                 back=(112, 64, 42), back_amt=0.75, spike_l=(218, 190, 152), spike_d=(88, 50, 32),
                 claw0=(42, 32, 26), claw1=(124, 100, 80), ring=(86, 52, 34), iris=((214, 160, 60), (132, 80, 22)),
                 stripe_amt=0.25, blotch_amt=0.5, eye_glow=50, scute=(118, 70, 46), wrinkles=True, wrinkle_amt=0.24,
                 saddles=((96, 52, 34), 0.7), osteo=((112, 64, 42), (206, 168, 126)), club=((198, 164, 126), (110, 70, 46)),
                 beak=((46, 34, 28), (122, 100, 80))),
}
if ANKYDOC:
    VARIANTS = ANKYDOC_VARIANTS

# Smilodon (a mammal: a coat of short fur, no scales). "diego" - the Ice Age look (Diego: a warm orange-tan coat, dark
# brown stripes down the back and the tail, a cream muzzle, chest and belly, green eyes); and three natural coats for a
# Pleistocene cat: "la_brea" (S. fatalis of the Rancho La Brea tar pits: a plain tawny lion's coat, the belly paler),
# "pampas" (S. populator of the South American grasslands, Walking with Beasts' "Half Tooth": rich reddish-brown with
# faint dark spots, a darker back) and "glacier" (a thick pale winter coat for the cold steppes, silver-cream with faint
# grey rosettes). fur keys: base / back (the darker back) / belly (the pale underside, the muzzle and the chin) /
# stripe (stripe_amt: stripes over the back; spot_amt: rosettes and spots) / ear (the backs of the ears) / tip (the
# tail tip) / nose (the nose leather) / lip (the dark lip line).
SMILO_VARIANTS = {
    "diego":   dict(base=(214, 132, 58), back=(176, 96, 40), belly=(240, 222, 186), stripe=(92, 50, 26), stripe_amt=0.8,
                    spot_amt=0.0, ear=(110, 62, 34), tip=(98, 56, 30), nose=(64, 40, 36), lip=(70, 40, 28),
                    claw0=(48, 40, 34), claw1=(206, 196, 176), ring=(150, 86, 38), iris=((150, 198, 70), (78, 128, 34)),
                    eye_glow=110, spike_l=(240, 234, 214), spike_d=(120, 100, 80), accent=(214, 132, 58),
                    blotch_amt=0.0),
    "la_brea": dict(base=(178, 140, 92), back=(150, 112, 70), belly=(226, 210, 176), stripe=(110, 80, 52), stripe_amt=0.0,
                    spot_amt=0.12, ear=(84, 62, 44), tip=(80, 58, 40), nose=(120, 78, 70), lip=(60, 44, 34),
                    claw0=(44, 38, 32), claw1=(200, 190, 170), ring=(112, 84, 56), iris=((222, 170, 64), (150, 100, 30)),
                    eye_glow=110, spike_l=(240, 234, 214), spike_d=(120, 100, 80), accent=(178, 140, 92),
                    blotch_amt=0.0),
    "pampas":  dict(base=(160, 96, 56), back=(118, 66, 36), belly=(220, 192, 150), stripe=(70, 40, 24), stripe_amt=0.0,
                    spot_amt=0.6, ear=(62, 38, 26), tip=(58, 36, 24), nose=(96, 56, 48), lip=(50, 32, 24),
                    claw0=(40, 34, 28), claw1=(196, 184, 162), ring=(90, 54, 32), iris=((230, 176, 58), (160, 96, 22)),
                    eye_glow=110, spike_l=(240, 234, 214), spike_d=(120, 100, 80), accent=(160, 96, 56),
                    blotch_amt=0.0),
    "glacier": dict(base=(214, 208, 192), back=(178, 172, 160), belly=(244, 242, 234), stripe=(108, 106, 104), stripe_amt=0.0,
                    spot_amt=0.45, ear=(96, 92, 88), tip=(70, 68, 66), nose=(128, 100, 98), lip=(70, 66, 64),
                    claw0=(48, 46, 44), claw1=(210, 206, 196), ring=(130, 124, 116), iris=((176, 206, 214), (96, 140, 160)),
                    eye_glow=130, spike_l=(240, 234, 214), spike_d=(120, 100, 80), accent=(214, 208, 192),
                    blotch_amt=0.0),
}
if SMILO:
    VARIANTS = SMILO_VARIANTS
# Spinoraptor (Jurassic World Evolution): "evolution" - the Secrets of Dr. Wu look (slate-grey with dark tiger bands, a
# pale belly, a burnt-orange band from the eye along the flank, a rust sail barred dark); "arid" - Evolution's Arid
# Pattern (sand and ochre with brown bands); "lux" - Evolution 2's bioluminescent Lux skin (a deep blue-black hide with
# a cyan band, cyan spots on the sail and dots on the head that glow in the dark: lux = the glow colour); "marsh" - an
# original wetland scheme (olive with black bands, a pale yellow belly, an olive sail with yellow bars)
SPINOR_VARIANTS = {
    "evolution": dict(base=(122, 126, 124), stripe=(36, 38, 42), belly=(206, 202, 190), accent=(94, 98, 102),
                      spike_l=(170, 166, 156), spike_d=(52, 52, 56), claw0=(22, 22, 24), claw1=(104, 100, 96),
                      ring=(40, 40, 44), iris=((250, 196, 60), (190, 104, 18)), stripe_amt=0.85, blotch_amt=0.35,
                      dorsal_stripes=True, eye_glow=120,
                      gold=((196, 96, 40), (226, 128, 58), (128, 56, 24)), band_width=1.2,
                      sail=((104, 104, 106), (176, 82, 46), (92, 36, 26)), sail_bands=(56, 30, 24), sail_spots=False,
                      rib=((214, 200, 176), (86, 70, 60)), flush=(240, 90, 40)),
    "arid": dict(base=(184, 150, 100), stripe=(98, 66, 38), belly=(232, 216, 182), accent=(160, 126, 82),
                 spike_l=(212, 190, 150), spike_d=(92, 64, 40), claw0=(26, 22, 18), claw1=(112, 96, 76),
                 ring=(80, 56, 34), iris=((246, 196, 70), (176, 100, 22)), stripe_amt=0.85, blotch_amt=0.45,
                 dorsal_stripes=True, eye_glow=120,
                 gold=((122, 80, 46), (148, 98, 58), (86, 56, 32)), band_width=1.0,
                 sail=((176, 140, 92), (204, 150, 80), (150, 70, 36)), sail_bands=(110, 68, 36), sail_spots=False,
                 rib=((234, 218, 186), (116, 88, 58)), flush=(232, 96, 44)),
    "lux": dict(base=(52, 60, 80), stripe=(18, 20, 30), belly=(118, 126, 142), accent=(40, 46, 66),
                spike_l=(96, 108, 128), spike_d=(18, 20, 28), claw0=(14, 14, 18), claw1=(84, 92, 104),
                ring=(14, 16, 24), iris=((140, 236, 255), (40, 150, 210)), stripe_amt=0.7, blotch_amt=0.4,
                dorsal_stripes=True, eye_glow=170,
                gold=((70, 200, 214), (120, 232, 240), (36, 120, 140)), solid_band=True, band_width=0.9,
                sail=((40, 46, 62), (30, 60, 92), (14, 22, 40)), sail_bands=(16, 20, 30), sail_spots=True,
                rib=((120, 150, 170), (30, 40, 60)), flush=(60, 220, 255), lux=(90, 240, 255)),
    "marsh": dict(base=(98, 106, 66), stripe=(34, 38, 24), belly=(204, 196, 132), accent=(80, 88, 52),
                  spike_l=(170, 168, 120), spike_d=(40, 44, 28), claw0=(22, 22, 18), claw1=(100, 100, 80),
                  ring=(34, 38, 26), iris=((224, 214, 80), (140, 140, 30)), stripe_amt=0.9, blotch_amt=0.6,
                  dorsal_stripes=True, eye_glow=120,
                  gold=((58, 62, 38), (78, 82, 52), (36, 40, 24)), band_width=0.9,
                  sail=((92, 100, 64), (112, 120, 66), (56, 62, 36)), sail_bands=(200, 190, 100), sail_spots=True,
                  rib=((192, 186, 140), (66, 70, 46)), flush=(226, 120, 40)),
}
if SPINOR:
    VARIANTS = SPINOR_VARIANTS

# Raphus rex (the DodoRex, ARK: Survival Evolved): the bare skin (base / stripe / belly / accent: the face, the front of
# the neck, the belly and the tail, wrinkled), the feather coat painted over the body (coat: dark feather centre, mid,
# pale underside, fringe; rust: the "rusted gold" patches and how much of the coat they cover), the plumes (feather:
# root, tip), the bare face round the eyes (face), the scaly dodo legs and the little hand (legs), the beak (beak: base,
# hook) and the wing quills (flight: vane, bars, tip). "ark" - ARK's DodoRex: brown and dark-brown feathers, rusted gold
# in places, grey bare skin, orange eyes; "white_dodo" - the legendary white dodo of Reunion: ivory plumage, a pink face,
# a yellow beak and legs; "slate" - the real dodo of Mauritius: blue-grey plumage, a white tail tuft, a greenish-yellow
# hooked beak, yellow legs; "nightfall" - a dusky night hunter: near-black plumage with a green-violet sheen, a dark
# red-violet face and ember-orange eyes. tuft = the tail tuft's own plumes (root, tip), when it differs.
RAPHUS_VARIANTS = {
    "ark":        dict(base=(122, 110, 104), stripe=(88, 78, 74), belly=(156, 142, 132), accent=(108, 96, 90),
                       stripe_amt=0.25, blotch_amt=0.35, ring=(70, 54, 44), iris=((248, 176, 52), (186, 96, 18)), eye_glow=110,
                       claw0=(30, 26, 22), claw1=(118, 104, 86), spike_l=(150, 132, 104), spike_d=(80, 70, 60),
                       coat=((60, 40, 26), (106, 72, 44), (148, 112, 76), (176, 132, 82)), rust=((196, 146, 58), 0.34),
                       feather=((112, 76, 46), (52, 34, 22)), face=((168, 146, 132), (140, 116, 104)), legs=(168, 140, 86),
                       beak=((146, 136, 116), (204, 176, 92)), flight=((84, 56, 32), (212, 166, 90), (236, 210, 156)),
                       tuft=((222, 190, 120), (150, 104, 54))),
    "white_dodo": dict(base=(196, 178, 172), stripe=(170, 150, 146), belly=(214, 200, 194), accent=(186, 168, 162),
                       stripe_amt=0.15, blotch_amt=0.25, ring=(150, 118, 110), iris=((236, 196, 80), (170, 118, 30)), eye_glow=110,
                       claw0=(52, 46, 40), claw1=(178, 166, 146), spike_l=(214, 196, 160), spike_d=(150, 136, 110),
                       coat=((206, 200, 188), (228, 224, 214), (244, 242, 234), (252, 250, 244)), rust=((226, 204, 146), 0.16),
                       feather=((236, 232, 222), (196, 190, 176)), face=((222, 176, 166), (196, 150, 140)), legs=(214, 184, 92),
                       beak=((214, 200, 160), (236, 196, 76)), flight=((214, 208, 194), (168, 160, 144), (252, 250, 244))),
    "slate":      dict(base=(118, 116, 120), stripe=(92, 90, 96), belly=(146, 144, 146), accent=(108, 106, 112),
                       stripe_amt=0.2, blotch_amt=0.3, ring=(70, 68, 72), iris=((240, 214, 110), (176, 150, 50)), eye_glow=110,
                       claw0=(36, 34, 32), claw1=(140, 130, 112), spike_l=(150, 146, 140), spike_d=(86, 84, 88),
                       coat=((62, 68, 78), (104, 110, 120), (150, 152, 156), (174, 176, 180)), rust=((168, 156, 114), 0.1),
                       feather=((116, 122, 132), (60, 64, 74)), face=((158, 148, 146), (132, 122, 122)), legs=(196, 168, 66),
                       beak=((150, 160, 128), (208, 200, 86)), flight=((58, 62, 72), (150, 154, 160), (222, 222, 220)),
                       tuft=((236, 234, 228), (196, 194, 188))),
    "nightfall":  dict(base=(72, 64, 74), stripe=(48, 42, 52), belly=(96, 86, 96), accent=(64, 56, 68),
                       stripe_amt=0.25, blotch_amt=0.3, ring=(38, 28, 34), iris=((250, 128, 46), (190, 52, 18)), eye_glow=170,
                       claw0=(18, 16, 18), claw1=(92, 84, 80), spike_l=(96, 88, 92), spike_d=(40, 36, 42),
                       coat=((24, 22, 30), (48, 44, 60), (76, 70, 86), (70, 104, 104)), rust=((112, 78, 120), 0.22),
                       feather=((54, 48, 66), (20, 18, 26)), face=((118, 70, 88), (90, 52, 70)), legs=(84, 76, 68),
                       beak=((70, 66, 66), (150, 124, 72)), flight=((22, 20, 28), (64, 104, 106), (110, 140, 138)),
                       tuft=((92, 124, 122), (34, 36, 50))),
}
if RAPHUS:
    VARIANTS = RAPHUS_VARIANTS

TOOTH0, TOOTH1 = np.array((186, 168, 138)), np.array((246, 240, 224))
GUM, GUM_DARK = np.array((178, 70, 78)), np.array((104, 26, 36))
TONGUE, TONGUE_DARK = np.array((188, 86, 96)), np.array((118, 40, 52))

def C(v): return np.array(v, float)
def mix(a, b, t):
    t = np.asarray(t, float)
    if t.ndim == 1: t = t[:, None]
    return a * (1 - t) + b * t

EYES = [np.array(e, float) for e in G.EYES] if hasattr(G, "EYES") else [np.array([sx * 8.15, -6.375, -12.625]) for sx in (-1, 1)]

# ------------------------------------------------------------------ the Mutadon's skin
_FACE_N = np.array([(0, -1, 0), (0, 1, 0), (-1, 0, 0), (0, 0, -1), (1, 0, 0), (0, 0, 1)], float)   # FACES order

def mutadon_skin(T, F, V):
    """Voxel "digital camo": the surface is cut into 1-unit cells in each part's own frame (so the squares line up
    with the faces), and every cell takes one of four flat colours from noise sampled at the cell's position on the
    body - darker over the back, paler underneath. The head is blue-black, and the dark spreads into the neck, the
    tail tip and the wing tips cell by cell. The wing membranes: rust-orange mottled with dark brown, darkest
    toward the body and the trailing edge, the arm's camo spilling onto the membrane along the leading edge."""
    L, N, reg, mat, pid = T["L"], T["N"], T["reg"], T["mat"], T["part"]
    n = len(L)
    R = lambda *r: np.isin(reg, [REGIONS.index(x) for x in r])
    Mt = lambda m: mat == MATS.index(m)
    nl = _FACE_N[T["face"]]
    cell = np.floor(L - nl * 0.05 + 1e-6)
    Lc = cell + 0.5
    Wc = np.zeros((n, 3))
    names = np.array([p["name"] for p in G.PARTS])
    for pi in np.unique(pid):
        sel = pid == pi
        Mw = M[names[pi]]
        Wc[sel] = (Mw[:3, :3] @ Lc[sel].T).T + Mw[:3, 3]
    ci = cell.astype(np.int64)
    jit = hash3(ci[:, 0] + pid * 131, ci[:, 1], ci[:, 2], 41)            # one random value per cell
    n1 = chunked(lambda P: fbm(P, 3, 31), Wc * 0.12)
    n2 = chunked(lambda P: fbm(P, 2, 37), Wc * 0.31)
    up = -N[:, 1]
    pname = names[pid]
    isp = lambda *nm: np.isin(pname, list(nm))

    # ---- the camo
    v = n1 + 0.5 * n2 + 0.07 * up + 0.07 * jit
    v = v + np.where(R("foot"), 0.22, 0.0) + np.where(R("leg"), 0.04, 0.0)
    v = v - np.where(isp("jaw", "throat"), 0.22, 0.0) - 0.12 * sstep(0.3, 0.9, N[:, 1]) * R("body", "neck", "tail")
    skin = ~(Mt("membrane"))
    q1, q2, q3 = np.quantile(v[skin], [0.30, 0.60, 0.81])
    lvl = np.where(v < q1, 0, np.where(v < q2, 1, np.where(v < q3, 2, 3)))
    pal = np.array([C(c) for c in V["camo"]])
    col = pal[lvl] * (0.95 + 0.09 * jit)[:, None]

    # ---- the blue-black head, spreading back down the neck (cell by cell), the dark tail tip and wing tips
    h0, h1, h2 = (C(c) for c in V["head"])
    navy = mix(h0[None].repeat(n, 0), h1, ((jit > 0.72) & (n2 > 0.5)) * 0.8)
    navy = mix(navy, h2, (n1 < 0.38) * 0.7) * (0.94 + 0.1 * jit)[:, None]
    dorsal = sstep(-0.35, 0.55, up)
    dark = np.zeros(n)
    dark = np.where(isp("head", "nostrilL", "nostrilR", "eyelidL", "eyelidR"), 1.0, dark)
    dark = np.where(isp("neck3"), 0.25 + 0.65 * dorsal, dark)
    dark = np.where(isp("neck2"), 0.45 * dorsal, dark)
    dark = np.where(isp("neck1"), 0.15 * dorsal, dark)
    dark = np.where(isp("tail10"), 0.95, dark)
    dark = np.where(isp("tail9"), sstep(0.0, 10.0, L[:, 2]) * 0.8, dark)
    wt = np.char.endswith(pname, "WingFinger2")
    dark = np.where(wt, sstep(28.0, 38.0, L[:, 1]), dark)
    col = np.where((jit < dark)[:, None], navy, col)
    # the eyes sit in dark rings
    ring = np.zeros(n)
    for e in EYES:
        de = np.sqrt((((L - e) * np.array([0.8, 1.0, 0.85])) ** 2).sum(1))
        ring = np.maximum(ring, 1 - sstep(1.8, 3.2, de))
    col = mix(col, h2, ring * isp("head") * 0.85)

    # ---- the wing membranes
    mb = Mt("membrane")
    if mb.any():
        s0 = {"Membrane0": 0.0, "Membrane1": G.L_UA, "Membrane2": G.L_UA + G.L_FA, "Membrane3": G.L_UA + G.L_FA + G.L_HD,
              "Membrane4": G.L_UA + G.L_FA + G.L_HD + G.L_F1}
        sb = np.zeros(n)
        for k, val in s0.items():
            sb = np.where(np.char.endswith(pname, k), val, sb)
        span = sb + L[:, 1]
        chord_at = np.maximum(1.0, G.ROOT_CHORD * np.maximum(0.0, 1.0 - span / G.S_TIP) ** 0.75)
        trail = np.clip(L[:, 2] / chord_at, 0, 1)
        inner = 1.0 - np.clip(span / G.S_TIP, 0, 1)
        mv = n1 + 0.45 * n2 + 0.3 * trail + 0.3 * inner + 0.08 * jit
        m1, m2, m3 = np.quantile(mv[mb], [0.22, 0.66, 0.85])
        ml = np.where(mv < m1, 0, np.where(mv < m2, 1, np.where(mv < m3, 2, 3)))
        mp = np.array([C(c) for c in V["membrane"]])
        mcol = mp[ml] * (0.95 + 0.08 * jit)[:, None]
        # the underside (facing down when the wing is spread) a little paler and duller
        left = np.char.startswith(pname, "left")
        below = np.where(left, T["face"] == FACES.index("west"), T["face"] == FACES.index("east"))
        grey = mcol.mean(1, keepdims=True)
        mcol = np.where(below[:, None], mix(mcol, grey, 0.18) * 1.06, mcol)
        # the arm's camo spills out onto the membrane along the leading edge
        lead = L[:, 2] < 2.75 + 2.0 * jit
        mcol = np.where(lead[:, None], col, mcol)
        col = np.where(mb[:, None], mcol, col)
    return col


def oviraptor_skin(T, F, V, skin):
    """Feathers: each brick cell of the surface is one contour feather - a dark centre, a paler shaft streak and a
    pale cream fringe toward its tip (the cell edges), with faint barring along the body; paler underneath. The head
    is feathered too except the bare face round the eyes (blue on the male) and the horn beak; the shins and feet
    keep the scaly skin. The flight feathers: dark vanes crossed by pale bars, pale at the tip, a light shaft."""
    L, W, N, reg, mat, pid = T["L"], T["W"], T["N"], T["reg"], T["mat"], T["part"]
    n = len(L)
    R = lambda *r: np.isin(reg, [REGIONS.index(x) for x in r])
    Mt = lambda m: mat == MATS.index(m)
    names = np.array([p["name"] for p in G.PARTS])
    pname = names[pid]
    c0, c1, c2, c3 = (C(c) for c in V["coat"])
    # feather-sized cells, longer along the body than across it (the scaly skin's cells are much finer)
    SC = np.array([1.6, 1.6, 2.4])
    F1, F2, ID, FP = chunked(lambda P: brick_cells(P, 3), W / SC[None])
    edge = 1.0 - sstep(0.0, 0.13, F2 - F1)                                   # cell border
    tn = F1 / np.maximum(0.5 * (F1 + F2), 1e-3)
    tone = ID
    # each feather overlaps the one behind it: the pale fringe is only on its trailing half (back and down)
    off = W / SC[None] - FP
    trail = sstep(-0.05, 0.35, off[:, 2] * 0.8 + off[:, 1] * 0.45)
    edge = edge * trail
    base_dark = 1.0 - sstep(-0.4, 0.3, off[:, 2] * 0.8 + off[:, 1] * 0.45)   # darker where it tucks under the next
    m1 = F["m1"]
    up = -N[:, 1]
    ventral = sstep(0.3, 0.95, N[:, 1]) * R("body", "neck", "tail")
    bar = 0.5 + 0.5 * np.sin(W[:, 2] * 0.55 + m1 * 4.0)                    # faint barring along the body
    core = mix(c0[None].repeat(n, 0), c1, np.clip(0.35 * tone + 0.35 * bar + 0.2 * m1, 0, 1))
    core = mix(core, c2, ventral * 0.75)
    fringe = mix(c2[None].repeat(n, 0), c3, np.clip(0.4 + 0.6 * tone, 0, 1))
    core = core * (1.0 - 0.18 * base_dark)[:, None]
    col = mix(core, fringe, np.clip(edge * (0.6 + 0.35 * sstep(0.2, 0.9, tn)), 0, 1))
    streak = (1 - sstep(0.0, 0.25, tn)) * 0.25                               # the shaft down each feather's middle
    col = mix(col, fringe, streak)
    col = col * (0.88 + 0.16 * sstep(-0.4, 0.8, up))[:, None]              # lit from above, a touch darker underneath
    # bare skin: the shins and feet stay scaly
    scaly = np.isin(pname, [f"{s}{p}" for s in ("left", "right") for p in ("Shin", "Meta", "Foot")]) | R("foot")
    col = np.where(scaly[:, None], skin, col)
    # the face: bare skin round the eyes and down the cheeks, blue on the male, grading into the head feathers
    hd = R("head") & ~Mt("beak") & ~Mt("crest")
    face = np.zeros(n)
    for e in EYES:
        de = np.sqrt((((L - np.array(e)) * np.array([0.9, 0.8, 0.7])) ** 2).sum(1))
        face = np.maximum(face, 1 - sstep(2.0, 4.6, de))
    face = np.maximum(face, sstep(-4.5, -9.5, L[:, 2]) * sstep(-6.0, -2.0, L[:, 1]) * 0.85)   # down the snout base
    f0, f1, f2 = (C(c) for c in V["face"])
    fcol = mix(f0[None].repeat(n, 0), f1, np.clip(0.5 * tone + 0.5 * F["m3"], 0, 1)) * (0.9 + 0.12 * (1 - tn))[:, None]
    fcol = mix(fcol, f2, sstep(0.75, 1.0, edge) * 0.4)
    col = np.where(hd[:, None], mix(col, fcol, face * hd), col)
    lid = Mt("lid"); col[lid] = mix(fcol[lid], C(V["ring"]), 0.35)
    # the beak: dark grey horn, paler and worn at the cutting edges and the hooked tip
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        tip = sstep(-12.0, -16.5, L[bk, 2])
        cut = sstep(0.4, 1.6, np.abs(L[bk, 1] - 0.5)) * 0.0
        col[bk] = mix(b0[None].repeat(bk.sum(), 0), b1, np.clip(0.55 * tip + 0.25 * F["m3"][bk] + cut, 0, 1)) \
            * (0.9 + 0.12 * F["px"][bk])[:, None]
    # flight feathers: dark vanes crossed by pale bars, a pale tip, the shaft light
    fl = Mt("flight") | Mt("shaft")
    if fl.any():
        d0, d1, d2 = (C(c) for c in V["flight"])
        tail = np.char.startswith(pname, "tailFan")
        along = np.where(tail, L[:, 2], L[:, 2])                            # both kinds trail along their own z
        length = np.array([max(c["d"] for c in G.BYNAME[nm]["cubes"]) for nm in pname[fl]])
        u = np.clip(along[fl] / np.maximum(length, 1.0), 0, 1)             # 0 at the root .. 1 at the tip
        barring = sstep(0.55, 0.8, 0.5 + 0.5 * np.sin(u * 22.0 + F["m3"][fl] * 2.0))
        vcol = mix(d0[None].repeat(fl.sum(), 0), d1, np.clip(0.4 * F["ID"][fl] + 0.3 * u, 0, 1))
        vcol = mix(vcol, d2, barring * 0.75)
        vcol = mix(vcol, d2, sstep(0.86, 0.98, u) * 0.9)                    # pale tip
        sh = Mt("shaft")[fl]
        vcol = np.where(sh[:, None], mix(vcol, d2, 0.55), vcol)
        col[fl] = vcol * (0.9 + 0.12 * F["px"][fl])[:, None]
    return col



def microraptor_skin(T, F, V, col):
    """The Microraptor's plumage (called last, over the generic paint): every brick cell of the body is one contour
    feather - a dark centre, a paler fringe on its trailing half - with the scheme's barring, streaks or pale spangles;
    the head is feathered except a ring of bare skin round the eye, the toes stay scaly. The flight feathers (wings,
    hind wings, tail fan) are long barred vanes. The iridescent schemes ("sheen") shimmer: a structural colour that
    shifts from one hue to the other with the angle of each surface and along the body, strongest on the upper side
    and the outer wing - so it changes as the animal turns and moves, like a starling's or a grackle's."""
    L, W, N, reg, mat, pid = T["L"], T["W"], T["N"], T["reg"], T["mat"], T["part"]
    n = len(L)
    R = lambda *r: np.isin(reg, [REGIONS.index(x) for x in r])
    Mt = lambda m: mat == MATS.index(m)
    names = np.array([p["name"] for p in G.PARTS])
    pname = names[pid]
    c0, c1, c2, c3 = (C(c) for c in V["coat"])
    SC = np.array([1.3, 1.3, 2.0])                                         # feather-sized cells, longer along the body
    F1, F2, ID, FP = chunked(lambda P: brick_cells(P, 7), W / SC[None])
    edge = 1.0 - sstep(0.0, 0.13, F2 - F1)
    tn = F1 / np.maximum(0.5 * (F1 + F2), 1e-3)
    off = W / SC[None] - FP
    trail = sstep(-0.05, 0.35, off[:, 2] * 0.8 + off[:, 1] * 0.45)
    edge = edge * trail
    base_dark = 1.0 - sstep(-0.4, 0.3, off[:, 2] * 0.8 + off[:, 1] * 0.45)
    m1 = F["m1"]
    up = -N[:, 1]
    ventral = sstep(0.3, 0.95, N[:, 1]) * R("body", "neck", "tail", "head")
    core = mix(c0[None].repeat(n, 0), c1, np.clip(0.45 * ID + 0.25 * m1, 0, 1))
    fringe = mix(c2[None].repeat(n, 0), c3, np.clip(0.3 + 0.6 * ID, 0, 1))
    if V.get("breast"):                                                   # a paler breast and belly
        b0, b1 = (C(c) for c in V["breast"])
        core = mix(core, b0 * (0.9 + 0.1 * ID)[:, None], ventral * 0.85)
        fringe = mix(fringe, b0, ventral * 0.85)
    else:
        core = mix(core, c1, ventral * 0.5)
    core = core * (1.0 - 0.18 * base_dark)[:, None]
    cc = mix(core, fringe, np.clip(edge * (0.55 + 0.35 * sstep(0.2, 0.9, tn)), 0, 1))
    if V.get("bars"):                                                     # transverse barring (cuckoo / sparrowhawk)
        bc, ba = V["bars"]
        bar = sstep(0.55, 0.8, np.sin(W[:, 2] * 1.1 + W[:, 1] * 0.5 + m1 * 3.0))
        bar_belly = sstep(0.5, 0.75, np.sin(W[:, 1] * 1.6 + W[:, 2] * 0.3 + m1 * 2.0)) * ventral
        cc = mix(cc, C(bc), np.clip(bar * (1 - ventral) * ba + bar_belly * ba * 0.8, 0, 1))
    if V.get("streaks"):                                                  # dark shaft streaks on each feather (kestrel)
        sc_, sa = V["streaks"]
        streak = (1 - sstep(0.0, 0.3, tn)) * sstep(0.35, 0.65, ID)
        cc = mix(cc, C(sc_), streak * sa)
    cc = cc * (0.88 + 0.16 * sstep(-0.4, 0.8, up))[:, None]
    # bare skin round the eye; the toes and feet stay scaly (the generic skin)
    face = np.zeros(n)
    for e in EYES:
        de = np.sqrt((((L - np.array(e)) * np.array([0.9, 0.8, 0.7])) ** 2).sum(1))
        face = np.maximum(face, 1 - sstep(1.2, 2.6, de))
    hd = R("head") & (pid == PART_INDEX["head"])
    f0, f1, f2 = (C(c) for c in V["face"])
    fcol = mix(f0[None].repeat(n, 0), f1, np.clip(0.5 * ID + 0.5 * F["m3"], 0, 1))
    cc = np.where(hd[:, None], mix(cc, fcol, (face * hd)[:, None]), cc)
    scaly = R("foot") | np.isin(pname, [f"{s}{p}" for s in ("left", "right") for p in ("Meta", "Foot")])
    snout_tip = hd & (L[:, 2] < -16.5)                                    # the bare tip of the snout, round the nostrils
    plumed = (Mt("skin") | Mt("lid")) & ~scaly & ~R("claw", "tooth")
    col = np.where(plumed[:, None], cc, col)
    tip = snout_tip & Mt("skin")                                          # finer, scalier feathers toward the nose
    col[tip] = mix(col[tip], f1 * (0.9 + 0.2 * F["ID"][tip])[:, None], 0.3 * sstep(-16.5, -20.0, L[tip, 2])[:, None])
    # contour feather tufts (the "feather" group: crest, ruff, back, thighs, coverts): the coat, darker toward the tips
    fe = Mt("feather")
    if fe.any():
        k0, k1 = (C(c) for c in V["feather"])
        tip = sstep(0.35, 1.0, T["g"][fe])
        strand = 0.85 + 0.25 * (0.5 + 0.5 * np.sin(L[fe, 0] * 9.0 + F["m3"][fe] * 6.0))
        col[fe] = mix(k0, k1, tip) * strand[:, None] * (0.9 + 0.15 * F["ID"][fe])[:, None]
    # flight feathers: long vanes, darker toward the tip; barred on the plain schemes; a light shaft
    fl = Mt("flight") | Mt("shaft")
    if fl.any():
        d0, d1, d2 = (C(c) for c in V["flight"])
        length = np.array([max(c["d"] for c in G.BYNAME[nm]["cubes"]) for nm in pname[fl]])
        u = np.clip(L[fl, 2] / np.maximum(length, 1.0), 0, 1)             # 0 at the root .. 1 at the tip
        vcol = mix(d1[None].repeat(fl.sum(), 0), d0, np.clip(0.55 * u + 0.25 * F["ID"][fl], 0, 1))
        if V.get("bars") or V.get("streaks"):
            barring = sstep(0.55, 0.8, 0.5 + 0.5 * np.sin(u * 26.0 + F["m3"][fl] * 2.0))
            vcol = mix(vcol, d2, barring * (0.45 if V.get("dark_tips") else 0.7) * (1 - sstep(0.8, 0.9, u)))
        if V.get("dark_tips"):
            vcol = mix(vcol, d0, sstep(0.78, 0.9, u))
        else:
            vcol = mix(vcol, d2, sstep(0.9, 0.99, u) * 0.5)               # a faint pale tip
        sh = Mt("shaft")[fl]
        vcol = np.where(sh[:, None], mix(vcol, d2, 0.4), vcol)
        col[fl] = vcol * (0.9 + 0.12 * F["px"][fl])[:, None]
    # pale spangles at the feather tips (a starling's winter dress)
    if V.get("spangle"):
        spc, share = V["spangle"]
        spg = plumed & (F["ID"] > 1.0 - share) & (edge > 0.35) & (tn > 0.55)
        col[spg] = mix(col[spg], C(spc), 0.75)
    # the iridescence: a structural colour over the plumage, shifting hue with the surface angle and along the body
    if V.get("sheen"):
        sa_, sb_, amt = V["sheen"]
        feathered = plumed | fe | fl
        hue = 0.5 + 0.5 * np.sin(N[:, 0] * 2.2 + N[:, 2] * 1.6 + W[:, 2] * 0.09 + W[:, 1] * 0.05 + F["m1"] * 2.5)
        tint = mix(C(sa_)[None].repeat(n, 0), C(sb_), hue)
        glint = sstep(-0.3, 0.9, up * 0.7 + 0.3 * np.abs(N[:, 0])) * (0.55 + 0.45 * sstep(0.2, 0.9, tn))
        glint = np.where(fl, 0.6 + 0.4 * sstep(0.0, 1.0, F["m3"]), glint)
        strength = amt * glint * (0.75 + 0.5 * F["ID"]) * np.where(edge > 0.4, 0.6, 1.0)
        lum = col.mean(1, keepdims=True) / 255.0
        col = np.where(feathered[:, None], col + tint * (strength * 0.55)[:, None] * (0.35 + lum), col)
    return col

def spinosaurus_sail(T, F, V, skin):
    """The Spinosaurus' sail (and the fin along its tail): from the hide's colour at the root it turns into the sail
    colour, darkening toward the top edge; dark (or pale) bars run down the membrane between the spines, some variants
    add spots; the spines are bony rods, pale at the root and darker toward the tips, proud of the membrane."""
    W, L, mat, pid = T["W"], T["L"], T["mat"], T["part"]
    col = skin.copy()
    sm = mat == MATS.index("sail")
    sr = mat == MATS.index("sailrib")
    names = np.array([p["name"] for p in G.PARTS])
    on_tail = np.char.startswith(names[pid], "tail")
    # height up the sail, 0 at the back .. 1 at the top edge, from the profile in the geometry (hips coordinates)
    Zh = W[:, 2] - 8.0
    Yh = W[:, 1] + 21.75
    H = np.array([G.sail_height(z) for z in Zh])
    root = G.sail_root(Zh) if hasattr(G, "sail_root") else G.SAIL_TOP0     # (a back that isn't level: the Suchomimus)
    frac = np.clip((root + 1.0 - Yh) / np.maximum(H, 1.0), 0, 1)
    # the tail fin: its own short run above the top of each tail segment (part space)
    half = np.zeros(len(W))
    for i, h in enumerate(G.TAIL_H):
        half = np.where(names[pid] == f"tail{i + 1}", h / 2.0, half)
    frac = np.where(on_tail, np.clip((-L[:, 1] - half) / 3.5, 0, 1), frac)
    c0, c1, c2 = (C(c) for c in V["sail"])
    m1, m3, idv = F["m1"], F["m3"], F["ID"]
    mem = mix(c0[None].repeat(len(W), 0), c1, sstep(0.08, 0.45, frac + 0.1 * (m1 - 0.5)))
    mem = mix(mem, c2, sstep(0.72, 1.0, frac + 0.12 * (m3 - 0.5)) * 0.85)
    # bars down the membrane, between the spines (spines every 4 units along the back)
    ph = (Zh - (G.SAIL_Z0 + 2.0)) / G.SPINE_STEP
    bar = sstep(0.55, 0.8, np.abs(np.cos(np.pi * ph)) + 0.25 * (F["warp"] - 0.5)) * sstep(0.12, 0.35, frac)
    mem = mix(mem, C(V["sail_bands"]), bar * 0.5)
    if V.get("sail_spots"):
        spots = sstep(0.66, 0.74, F["m2"]) * sstep(0.15, 0.4, frac)
        mem = mix(mem, c2, spots * 0.85)
    mem = mem * (0.9 + 0.14 * idv)[:, None]
    # veins: fine darker lines in the membrane
    veins = 1.0 - 0.12 * (1 - sstep(0.03, 0.12, np.abs(np.sin(Yh * 0.9 + m3 * 5.0))))
    mem = mem * veins[:, None]
    col[sm] = mem[sm]
    r0, r1 = (C(c) for c in V["rib"])
    rib = mix(r0[None].repeat(len(W), 0), r1, sstep(0.2, 1.05, frac))
    rib = mix(rib, mem * 0.92, 0.5) * (0.88 + 0.16 * idv)[:, None]          # bone showing through the membrane
    col[sr] = rib[sr]
    return col


def smilo_skin(T, F, V, col):
    """The sabre-tooth's fur coat (it replaces the scaly hide): the coat colour with a darker back, countershaded to a
    pale belly, throat and chest, the cream muzzle and chin, the dark lip line, the backs of the ears and the tail tip
    darker; stripes down the back (the Ice Age coat) or faint spots and rosettes (the natural coats); and short fur
    strands that run back along the body (fine streaks, no scale bricks)."""
    W, N, L, reg = T["W"], T["N"], T["L"], T["reg"]
    part = T["part"]
    Mt = lambda m: T["mat"] == MATS.index(m)
    fur = Mt("skin") | Mt("lid")
    pid = lambda *names: np.isin(part, [PART_INDEX[n] for n in names if n in PART_INDEX])
    n = len(W)
    # the coat: the back darker, countershaded down to the pale underside (also inside the legs)
    limb = np.isin(reg, [REGIONS.index(r) for r in ("leg", "foot", "arm")])
    # (by height on the trunk, not by the face normal alone: the voxel slabs' undersides would show as pale lines)
    trunk = np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail")])
    dors = np.where(trunk, sstep(-2.0, -12.0, W[:, 1]) * 0.8 + 0.2 * sstep(0.2, 0.9, -N[:, 1]),
                    sstep(-0.3, 0.8, -N[:, 1] + 0.25 * (F["m1"] - 0.5)))
    vent = np.where(trunk, sstep(1.0, 7.0, W[:, 1] + 1.5 * (F["m1"] - 0.5)) * (N[:, 1] > -0.3),
                    sstep(0.2, 0.9, N[:, 1]) * ~limb)
    inner = limb & (np.abs(N[:, 0]) > 0.5) & (np.sign(N[:, 0]) != np.sign(W[:, 0]))      # the inside of a leg
    c = C(V["base"])[None].repeat(n, 0)
    c = mix(c, C(V["back"]), dors * 0.75)
    c = mix(c, C(V["belly"]), np.clip(vent * 0.9 + inner * 0.45, 0, 1))
    # the throat, the chest between the fore legs and the brisket: pale
    chest = pid("neck1", "neck2") * sstep(-0.2, 0.6, N[:, 1] - 0.2 * N[:, 2])
    c = mix(c, C(V["belly"]), chest * 0.75)
    # the muzzle, the chin and the jaw: cream; the dark lip line along the mouth
    hd = pid("head")
    muzzle = hd * sstep(-12.0, -15.5, L[:, 2]) * sstep(-3.5, 0.5, L[:, 1])
    c = mix(c, C(V["belly"]), np.clip(muzzle + pid("jaw") * 0.75, 0, 1) * 0.85)
    lipl = hd * sstep(-9.5, -12.0, L[:, 2]) * (1 - sstep(0.15, 0.5, np.abs(L[:, 1] - 3.3))) * (np.abs(N[:, 1]) < 0.5)
    lipl = np.maximum(lipl, pid("jaw") * (L[:, 1] < 0.5) * (np.abs(N[:, 1]) < 0.5) * 0.7)
    c = mix(c, C(V["lip"]), lipl * 0.75)
    # the tear line: a dark streak from the inner eye down beside the nose (every cat's)
    tear = hd * (1 - sstep(0.25, 0.9, np.abs(np.abs(L[:, 0]) - 3.9 + 0.25 * (L[:, 2] + 13.0)))) * sstep(-11.0, -12.5, L[:, 2]) \
        * sstep(-16.5, -14.5, L[:, 2]) * sstep(-3.0, -1.0, L[:, 1]) * (np.abs(N[:, 0]) > 0.3)
    c = mix(c, C(V["lip"]), tear * 0.55)
    # the backs of the ears dark (with a pale spot, a big cat's signal to its cubs); the tail tip dark
    ear = pid("earL", "earR")
    back_ear = ear * (N[:, 2] > 0.3)
    spot = (1 - sstep(0.5, 0.9, np.sqrt((L[:, 0] * 0.8) ** 2 + ((L[:, 1] + 1.25) * 1.0) ** 2)))
    c = np.where(back_ear[:, None], mix(C(V["ear"])[None].repeat(n, 0), C(V["belly"]), spot * 0.7), c)
    c = mix(c, C(V["ear"]), (ear & ~back_ear) * 0.35)
    c = mix(c, C(V["tip"]), pid("tail3") * 0.85 + pid("tail2") * sstep(1.5, 3.5, L[:, 2]) * 0.6)
    # stripes over the back (the Ice Age coat): bands across the back and down the flanks, broken and wavy
    if V["stripe_amt"] > 0:
        body = np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail", "head")])
        sv = np.sin(W[:, 2] * 0.62 + F["warp"] * 7.0 + np.abs(W[:, 0]) * 0.08)
        band = sstep(0.4, 0.8, sv) * sstep(0.15, 0.55, dors) * (0.35 + 0.65 * sstep(0.3, 0.6, F["m2"] + 0.2 * sv))
        band = band * body * np.where(reg == REGIONS.index("head"), 0.6, 1.0)
        c = mix(c, C(V["stripe"]), band * V["stripe_amt"])
        # the forehead's dark marks and the stripe down the spine
        brow = hd * sstep(0.5, 0.9, -N[:, 1]) * (1 - sstep(0.3, 0.9, np.abs(np.sin(L[:, 0] * 1.3))))
        c = mix(c, C(V["stripe"]), brow * 0.45 * V["stripe_amt"])
    # spots and rosettes (the natural coats): faint, fading out on the belly
    if V["spot_amt"] > 0:
        F1, F2, _ = chunked(lambda P: cellular(P, 31), W * np.array([0.26, 0.3, 0.2]))
        dot = (1 - sstep(0.18, 0.34, F1)) * (F2 - F1 > 0.06)
        ring = sstep(0.12, 0.2, F1) * (1 - sstep(0.24, 0.34, F1))
        sp = np.where(F["m2"] > 0.5, ring, dot) * (1 - vent * 0.85) * (1 - muzzle) * ~ear
        c = mix(c, C(V["stripe"]), np.clip(sp, 0, 1) * V["spot_amt"])
    # short fur: fine strands running back along the body (down the legs), each tuft a little lighter or darker
    along = np.where(limb, W[:, 1], W[:, 2])
    strand = vnoise(np.stack([W[:, 0] * 2.6 + along * 0.15, W[:, 1] * 2.6 * ~limb + W[:, 2] * 2.6 * limb, along * 0.55], 1), 41)
    tuft = fbm(W * 0.45, 2, 43)
    sheen = 0.84 + 0.22 * strand + 0.12 * (tuft - 0.5) + 0.06 * sstep(-0.2, 0.9, -N[:, 1])
    out = col.copy()
    out[fur] = (c * sheen[:, None])[fur]
    return out

def dimetro_sail_coords(T):
    """Dimetrodon: per-texel sail coordinates -> (membrane mask, spine mask, height up the sail 0..1, phase between the
    spines: 0 on a spine .. 0.5 midway). From the rest-pose world position, in the geometry's hips coordinates."""
    W, mat = T["W"], T["mat"]
    sm = mat == MATS.index("sail")
    sr = mat == MATS.index("sailrib")
    hp = G.BYNAME["hips"]["pivot"]
    Zh = W[:, 2] - hp[2]
    Yh = W[:, 1] - (24.0 + hp[1])
    frac = np.zeros(len(W))
    on = sm | sr
    frac[on] = G.sail_frac(Zh[on], Yh[on])
    ph = (Zh - (G.SAIL_Z0 + 1.5)) / G.SPINE_STEP
    ph = np.abs(ph - np.round(ph))
    return sm, sr, frac, ph, Zh


def dimetro_sail(T, F, V, skin):
    """The Dimetrodon's sail: the hide's colour at the root turning into the sail colour, the top edge darker; the
    variant's pattern on the skin between the spines (bars down it, rings round it, rows of spots, or fire: orange to
    crimson toward the edge); fine veins; the spines are bony rods, pale at the root, darker toward the tips."""
    sm, sr, frac, ph, Zh = dimetro_sail_coords(T)
    col = skin.copy()
    if not (sm.any() or sr.any()):
        return col
    n = len(frac)
    c0, c1, c2 = (C(c) for c in V["sail"])
    m1, m2, m3, idv = F["m1"], F["m2"], F["m3"], F["ID"]
    mem = mix(c0[None].repeat(n, 0), c1, sstep(0.04, 0.3, frac + 0.08 * (m1 - 0.5)))
    mem = mix(mem, c2, sstep(0.75, 1.0, frac + 0.1 * (m3 - 0.5)) * 0.8)
    style = V.get("sail_style", "bars")
    band = C(V["sail_bands"])
    if style == "bars":          # dark bars down the skin, between every other pair of spines
        k = np.floor((Zh - G.SAIL_Z0) / (2.0 * G.SPINE_STEP))
        bar = (np.mod(k, 2) == 0) * sstep(0.12, 0.28, ph) * sstep(0.12, 0.3, frac)
        mem = mix(mem, band, bar * 0.85)
    elif style == "rings":       # concentric bands following the sail's rounded edge
        r = 0.5 + 0.5 * np.sin(frac * 18.0 + F["warp"] * 2.0)
        mem = mix(mem, band, sstep(0.55, 0.8, r) * sstep(0.15, 0.3, frac) * 0.75)
    elif style == "spots":       # rows of pale spots up the skin
        sp = (1 - sstep(0.12, 0.22, np.abs(np.mod(frac * 6.0, 1.0) - 0.5) * 0.55 + np.abs(ph - 0.5) * 0.6)) \
            * sstep(0.12, 0.25, frac) * (1 - sstep(0.85, 0.95, frac))
        mem = mix(mem, band, np.clip(sp, 0, 1) * 0.85)
    elif style == "fire":        # orange low down, crimson toward the edge, black bars
        mem = mix(mem, c2, sstep(0.4, 0.95, frac + 0.12 * (m2 - 0.5)) * 0.9)
        k = np.floor((Zh - G.SAIL_Z0) / (2.0 * G.SPINE_STEP))
        bar = (np.mod(k, 3) == 0) * sstep(0.18, 0.32, ph) * sstep(0.25, 0.5, frac)
        mem = mix(mem, band, bar * 0.75)
    veins = 1.0 - 0.12 * (1 - sstep(0.03, 0.12, np.abs(np.sin(frac * 30.0 + m3 * 5.0))))
    mem = mem * veins[:, None] * (0.9 + 0.14 * idv)[:, None]
    col[sm] = mem[sm]
    r0, r1 = (C(c) for c in V["rib"])
    rib = mix(r0[None].repeat(n, 0), r1, sstep(0.25, 1.05, frac))
    rib = mix(rib, mem * 0.95, 0.3) * (0.88 + 0.16 * idv)[:, None]
    col[sr] = rib[sr]
    return col


def dimetro_flush(T, F, V):
    """The warm flush overlay (<variant>_flush.png, drawn translucent over the hide as it basks): blood pumped through
    the sail's skin - a glowing orange-red, strongest up the middle of the sail, in the veins and along the edge, the
    spines themselves only faintly."""
    sm, sr, frac, ph, Zh = dimetro_sail_coords(T)
    out = np.zeros((len(T["L"]), 4))
    on = sm | sr
    if not on.any():
        return out
    fl = C(V.get("flush", (236, 96, 40)))
    vein = 1 - sstep(0.03, 0.14, np.abs(np.sin(frac * 30.0 + F["m3"] * 5.0)))
    c = fl[None] * (0.85 + 0.2 * F["ID"])[:, None]
    c = mix(c, fl * 0.7, np.clip(vein * 0.5, 0, 1))
    out[on, :3] = c[on]
    a = 255.0 * sstep(0.03, 0.3, frac) * (0.75 + 0.25 * np.clip(vein + sstep(0.85, 1.0, frac), 0, 1))
    a = np.where(sr, a * 0.45, a)
    out[on, 3] = a[on]
    return np.clip(out, 0, 255)


def trike_skin(T, F, V, skin):
    """Triceratops: the keratin beak (dark, worn paler at the cutting edge and the hook), a dark mask round the deep-set
    eyes (the film look) and the FRILL - the shield in its own colours, a darker rim, and the variant's pattern:
    veins (radial, branching), eyespots (two big pale display spots ringed dark), bands (concentric) or flush (crimson
    spreading from the rim). The epoccipitals round the rim are the rim colour, paler at their points."""
    L, N, reg, mat, pid = T["L"], T["N"], T["reg"], T["mat"], T["part"]
    Mt = lambda m: mat == MATS.index(m)
    col = skin.copy()
    n = len(L)
    # ---- the mask: a dark band through the eye along the face (head part only)
    if V.get("mask"):
        hd = pid == PART_INDEX["head"]
        e = EYES[0]
        band = (1 - sstep(1.75, 3.5, np.abs(L[:, 1] - (e[1] + (L[:, 2] - e[2]) * -0.05)))) * sstep(-0.1, 0.4, np.abs(N[:, 0]))
        mz0, mz1 = getattr(G, "MASK_Z", (-40.0, -30.0))
        band *= sstep(mz0, mz1, L[:, 2]) * (1 - sstep(-6.0, -2.0, L[:, 2]))
        col = np.where((hd & (band > 0))[:, None], mix(col, C(V["mask"]), band[:, None] * V.get("mask_amt", 0.7)), col)
    # ---- the beak
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        edge = sstep(1.5, 4.0, np.abs(L[bk, 1] - 1.0)) * 0.0 + sstep(*getattr(G, "BEAK_TIP_Z", (-42.0, -45.0)), L[bk, 2])
        grain = 0.92 + 0.1 * np.sin(L[bk, 1] * 3.0 + F["m3"][bk] * 4.0)
        col[bk] = mix(b0[None].repeat(bk.sum(), 0), b1, np.clip(0.55 * edge + 0.3 * F["m3"][bk], 0, 1)) * grain[:, None]
    # ---- the frill (the shield and its two side wings), patterned in the shield's own plane
    fparts = [PART_INDEX[nm] for nm in ("shield", "frillWingL", "frillWingR") if nm in PART_INDEX]
    fr = np.isin(pid, fparts) & ~Mt("scute")
    if fr.any():
        shield, rim, pat = (C(c) for c in V["frill"])
        Minv = np.linalg.inv(M["shield"])
        Lf = (Minv[:3, :3] @ T["W"][fr].T).T + Minv[:3, 3]
        H = float(getattr(G, "FRILL_H", 28.0))
        XW = max(1.0, np.abs(Lf[:, 0]).max())
        u = np.clip(-Lf[:, 1] / H, 0, 1)                            # 0 at the base .. 1 at the top edge
        v = np.clip(np.abs(Lf[:, 0]) / XW, 0, 1)                   # 0 on the midline .. 1 at the side edge
        radial = np.clip(np.sqrt(v ** 2 + (u * 1.05) ** 2), 0, 1.2)
        base = mix(shield[None].repeat(fr.sum(), 0), shield * 0.86, np.clip(0.35 * F["m1"][fr] + 0.25 * u, 0, 1))
        style = V.get("frill_style", "plain")
        if style == "veins":       # branching radial vessels, darker toward the rim
            ang = np.arctan2(-Lf[:, 1] + 2.0, Lf[:, 0])
            vein = 1 - sstep(0.05, 0.2, np.abs(np.sin(ang * 9.0 + F["warp"][fr] * 6.0 + radial * 3.0)))
            vein *= sstep(0.25, 0.6, radial) * (0.6 + 0.4 * sstep(0.4, 0.6, F["m2"][fr]))
            base = mix(base, pat, vein * 0.75)
            base = mix(base, pat, sstep(0.6, 1.0, radial) * 0.35)
        elif style == "eyespots":  # two big pale spots ringed dark, high on each side of the shield
            d = np.sqrt(((v - 0.5) / 0.24) ** 2 + ((u - 0.6) / 0.2) ** 2)
            ring = (1 - sstep(0.85, 1.15, d)) * sstep(0.55, 0.85, d)
            spot = 1 - sstep(0.55, 0.8, d)
            base = mix(base, rim * 0.9, ring * 0.55 * (0.7 + 0.3 * F["m2"][fr]))
            base = mix(base, pat, spot * 0.7 * (0.75 + 0.25 * F["m1"][fr]))
        elif style == "bands":     # concentric bands round the base
            b = sstep(0.35, 0.55, 0.5 + 0.5 * np.sin(radial * 16.0 + F["warp"][fr] * 3.0))
            base = mix(base, pat, b * sstep(0.2, 0.4, radial) * 0.8)
        elif style == "rings":     # (Sinoceratops, Fallen Kingdom) concentric rings round each fenestra: pattern / frill2
            hx = np.array(getattr(G, "HOLE", (3.0, 8.0))) / XW
            hr = getattr(G, "HOLE_ROWS", (2, 5))
            rows = [r[1] for r in getattr(G, "ROWS", [])]
            if rows:
                hu0, hu1 = sum(rows[:hr[0]]) / H, sum(rows[:hr[1] + 1]) / H
            else:
                hu0, hu1 = 0.3, 0.7
            cu, cv = 0.5 * (hu0 + hu1), 0.5 * (hx[0] + hx[1])
            d = np.sqrt(((v - cv) / (0.5 * (hx[1] - hx[0]) + 0.02)) ** 2 + ((u - cu) / (0.5 * (hu1 - hu0) + 0.02)) ** 2)
            c2 = C(V.get("frill2", (230, 230, 220)))
            orange = (1 - sstep(1.55, 1.75, d)) * sstep(1.0, 1.12, d)
            white = (1 - sstep(2.05, 2.25, d)) * sstep(1.7, 1.82, d)
            base = mix(base, pat, orange * 0.9 * (0.85 + 0.15 * F["m1"][fr]))
            base = mix(base, c2, white * 0.85)
            base = mix(base, c2 * 0.9, sstep(0.75, 0.95, v) * (1 - sstep(0.1, 0.3, u)) * 0.5)   # pale along the lower sides
        elif style == "flush":     # crimson spreading in from the rim, mottled
            fl = sstep(0.35, 0.95, radial + 0.25 * (F["m2"][fr] - 0.5))
            base = mix(base, pat, fl * 0.9)
        # the rim: a dark border round the shield's edge (top edge and sides)
        edge = np.maximum(sstep(0.86, 1.0, u + 0.1 * v * v), sstep(0.86, 0.99, v) * sstep(0.1, 0.25, u))
        base = mix(base, rim, edge * 0.8)
        base = base * (0.9 + 0.12 * F["ID"][fr])[:, None] * (0.94 + 0.08 * F["px"][fr])[:, None]
        col[fr] = base
        # epoccipitals: the rim colour, paler at the points
        ep = np.isin(pid, fparts) & Mt("scute")
        col[ep] = mix(rim[None].repeat(ep.sum(), 0), C(V["spike_l"]) * 0.8, np.clip(0.25 + 0.4 * F["ID"][ep], 0, 1))
    return col


def stego_plates(T, F, V):
    """Stegosaurus: per-texel plate coordinates -> (mask of plate texels, height 0..1, across 0..1, rim 0..1)."""
    L, mat, pid = T["L"], T["mat"], T["part"]
    pl = mat == MATS.index("plate")
    u = np.zeros(len(L)); v = np.zeros(len(L)); rim = np.zeros(len(L))
    for p in G.PARTS:
        if not p["name"].startswith("plate"):
            continue
        sel = pl & (pid == PART_INDEX[p["name"]])
        if not sel.any():
            continue
        ys = [c["y"] for c in p["cubes"]]; zs0 = [c["z"] for c in p["cubes"]]; zs1 = [c["z"] + c["d"] for c in p["cubes"]]
        h = max(1e-3, -min(ys)); z0, z1 = min(zs0), max(zs1)
        u[sel] = np.clip(-L[sel, 1] / h, 0, 1)
        v[sel] = np.clip(np.abs(L[sel, 2] - 0.5 * (z0 + z1)) / max(1e-3, 0.5 * (z1 - z0)), 0, 1)
        # the rim: the narrow faces of every slab (front, back, top) and the top of the plate
        edge = np.isin(T["face"][sel], [FACES.index("north"), FACES.index("south"), FACES.index("top")]).astype(float)
        rim[sel] = np.maximum(edge * sstep(0.15, 0.35, u[sel]), sstep(0.82, 0.98, u[sel]))
    return pl, u, v, rim


def stego_skin(T, F, V, skin):
    """Stegosaurus: the keratin beak and the PLATES - a root in the hide's colour blending into the blade colour, the
    variant's pattern (veins: branching vessels up the blade; bands: dark bands across it; rim: plain with a dark
    border; fire: orange to red toward the rim) and a darker rim."""
    L, mat = T["L"], T["mat"]
    Mt = lambda m: mat == MATS.index(m)
    col = skin.copy()
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        tip = sstep(-17.0, -22.0, L[bk, 2])
        col[bk] = mix(b0[None].repeat(bk.sum(), 0), b1, np.clip(0.5 * tip + 0.3 * F["m3"][bk], 0, 1)) \
            * (0.92 + 0.1 * np.sin(L[bk, 1] * 3.0 + F["m3"][bk] * 4.0))[:, None]
    pl, u, v, rim = stego_plates(T, F, V)
    if pl.any():
        root, blade, edge, pat = (C(c) for c in V["plate"])
        uu, vv, rr = u[pl], v[pl], rim[pl]
        base = mix(root[None].repeat(pl.sum(), 0), blade, sstep(0.05, 0.45, uu + 0.15 * (F["m1"][pl] - 0.5)))
        style = V.get("plate_style", "rim")
        if style == "veins":       # branching vessels running up the blade from the root
            vein = 1 - sstep(0.06, 0.2, np.abs(np.sin(vv * 7.0 + F["warp"][pl] * 5.0 + uu * 2.5)))
            base = mix(base, pat, vein * sstep(0.15, 0.4, uu) * 0.7)
        elif style == "bands":     # dark bands across the blade
            b = sstep(0.4, 0.6, 0.5 + 0.5 * np.sin(uu * 13.0 + F["warp"][pl] * 2.0))
            base = mix(base, pat, b * sstep(0.2, 0.35, uu) * 0.75)
        elif style == "fire":      # orange at the root, red toward the rim
            base = mix(base, pat, sstep(0.35, 0.9, uu + 0.3 * vv) * 0.85)
        base = mix(base, edge, rr * 0.75)
        col[pl] = base * (0.9 + 0.12 * F["ID"][pl])[:, None] * (0.94 + 0.08 * F["px"][pl])[:, None]
    return col


def stego_flush(T, F, V):
    """The flush overlay (<variant>_flush.png, drawn translucent over the hide when the animal is alarmed): blood
    pumped into the skin of the plates - deep crimson, darkest in the vessels and at the rim, fading out at the root."""
    pl, u, v, rim = stego_plates(T, F, V)
    out = np.zeros((len(T["L"]), 4))
    if not pl.any():
        return out
    fl = C(V.get("flush", (196, 36, 30)))
    uu, vv = u[pl], v[pl]
    vein = 1 - sstep(0.06, 0.22, np.abs(np.sin(vv * 7.0 + F["warp"][pl] * 5.0 + uu * 2.5)))
    c = fl[None] * (0.82 + 0.18 * F["ID"][pl])[:, None]
    c = mix(c, fl * 0.55, np.clip(vein * 0.6 + rim[pl] * 0.5, 0, 1))
    out[pl, :3] = c
    out[pl, 3] = 255.0 * sstep(0.04, 0.3, uu) * (0.82 + 0.18 * np.clip(vein + rim[pl], 0, 1))
    return out


def anky_skin(T, F, V, skin):
    """Ankylosaurus: the squared keratin beak and the TAIL CLUB - pale, pitted bone (the club is a mass of fused
    osteoderms), darker in the hollows and where it meets the tail, scuffed paler on the sides that strike."""
    L, N, mat = T["L"], T["N"], T["mat"]
    Mt = lambda m: mat == MATS.index(m)
    col = skin.copy()
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        tip = sstep(-14.0, -18.0, L[bk, 2])
        col[bk] = mix(b0[None].repeat(bk.sum(), 0), b1, np.clip(0.5 * tip + 0.3 * F["m3"][bk], 0, 1)) \
            * (0.92 + 0.1 * np.sin(L[bk, 0] * 3.0 + F["m3"][bk] * 4.0))[:, None]
    cl = Mt("club")
    if cl.any():
        bone, pit = (C(c) for c in V["club"])
        pits = sstep(0.62, 0.8, F["m2"][cl]) * 0.6 + (1 - sstep(0.0, 0.08, F["F2"][cl] - F["F1"][cl])) * 0.35
        scuff = sstep(0.3, 0.9, np.abs(N[cl, 0])) * 0.15
        root = sstep(2.0, -2.5, L[cl, 2]) * 0.45                       # darker where it grows out of the tail
        c = mix(bone[None].repeat(cl.sum(), 0), pit, np.clip(pits + root, 0, 1))
        col[cl] = c * (0.9 + 0.12 * F["ID"][cl] + scuff)[:, None]
    return col


def ankydoc_skin(T, F, V, skin, edge):
    """Ankylodocus (after brachio_skin and diplo_skin): an ankylosaur's armour on a diplodocid. The osteoderms (the
    keeled plates over the back, the hips, the neck's half-rings and the tail) dark at the root with a pale keel worn
    smooth on top; the skull-roof plates and brows plain and dark; the tall back spikes, the flank and tail spikes and
    the horns keratin-sheathed - the armour's colour at the root, a pale worn point - and the TAIL CLUB pale, pitted
    bone (anky_skin)."""
    L, N, mat, pid, g = T["L"], T["N"], T["mat"], T["part"], T["g"]
    Mt = lambda m: mat == MATS.index(m)
    col = skin.copy()
    sc = Mt("scute")
    hs = sc & (pid == PART_INDEX["head"])
    od = sc & ~hs
    col[od] = mix(col[od] * 0.75 + C(V["osteo"][0]) * 0.35, C(V["osteo"][1]) * (0.88 + 0.16 * F["ID"][od])[:, None],
                  sstep(0.35, 1.0, g[od])[:, None] * 0.75)
    col[hs] = mix(col[hs], C(V["scute"]) * (0.86 + 0.18 * F["ID"][hs])[:, None], 0.7)
    sp = Mt("spike") | Mt("horn")
    grain = 0.9 + 0.12 * (0.5 + 0.5 * np.sin(L[sp, 0] * 5.0 + L[sp, 2] * 4.0 + F["m3"][sp] * 5.0))
    col[sp] = mix(C(V["osteo"][0]), C(V["spike_l"]), sstep(0.1, 1.0, g[sp])) * grain[:, None] \
        * (0.88 + 0.12 * edge[sp])[:, None] * (0.94 + 0.1 * F["ID"][sp])[:, None]
    return anky_skin(T, F, V, col)


def hadrosaur_skin(T, F, V, skin):
    """Hadrosaur rig species: the keratin BILL (dark, worn paler toward the cutting edge at the front) and the CREST
    (parts crest1..N) in its display colours, by position along it (u 0 at the skull .. 1 at the tip): "bands" (dark
    bands across it), "tip" (the base colour, the end pale) or "stripe" (a pale stripe running along its length);
    the top of the crest a little lighter, its underside darker. With no crest parts only the bill is painted."""
    L, N, mat, pid = T["L"], T["N"], T["mat"], T["part"]
    col = skin.copy()
    bk = mat == MATS.index("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        front = sstep(-26.0, -33.0, L[bk, 2])
        grain = 0.92 + 0.1 * np.sin(L[bk, 0] * 2.5 + F["m3"][bk] * 4.0)
        col[bk] = mix(b0[None].repeat(bk.sum(), 0), b1, np.clip(0.6 * front + 0.25 * F["m3"][bk], 0, 1)) * grain[:, None]
    names = sorted((p["name"] for p in G.PARTS if p.get("group") == "crest"), key=lambda n: int(n[5:]) if n[5:].isdigit() else 0)
    if not names or "crest" not in V:
        return col
    base, band, tip = (C(c) for c in V["crest"])
    style = V.get("crest_style", "bands")
    if V.get("crest_shape") == "helmet":
        return helmet_skin(T, F, V, col, skin, names, base, band, tip, style)
    if V.get("crest_shape") == "hatchet":
        return hatchet_skin(T, F, V, col, skin, names, base, band, tip, style)
    lens = [max(1.0, max(c["z"] + c["d"] for c in G.BYNAME[n]["cubes"]) - 0.5) for n in names]
    for k, nm in enumerate(names):
        cm = pid == PART_INDEX[nm]
        if not cm.any():
            continue
        u = (k + np.clip(L[cm, 2] / lens[k], 0, 1)) / len(names)
        c = base[None].repeat(cm.sum(), 0) * (0.9 + 0.14 * F["m1"][cm])[:, None]
        if style == "bands":
            b = sstep(0.55, 0.75, 0.5 + 0.5 * np.sin(u * 22.0 + F["warp"][cm] * 2.0)) * sstep(0.08, 0.2, u)
            c = mix(c, band, b * 0.85)
            c = mix(c, tip, sstep(0.88, 1.0, u) * 0.6)
        elif style == "tip":
            c = mix(c, band, sstep(0.0, 0.25, 0.3 - u) * 0.6)
            c = mix(c, tip, sstep(0.72, 0.95, u))
        elif style == "stripe":
            st = 1 - sstep(0.6, 1.2, np.abs(L[cm, 0]) + 0.0 * u)
            st = st * sstep(-0.2, 0.4, -N[cm, 1])
            c = mix(c, band, st * 0.9)
            c = mix(c, tip, sstep(0.9, 1.0, u) * 0.5)
        lit = sstep(-0.3, 0.9, -N[cm, 1])
        c = c * (0.82 + 0.22 * lit)[:, None]
        col[cm] = mix(skin[cm], c, sstep(0.0, 0.08, u)[:, None])           # (blends out of the skull roof)
    return col


def helmet_geom(T, names):
    """The helmet crest's texels (a bool mask) and, for them, (angle 0 at the front .. 1 at the back over the top,
    radius 0 at the base .. 1 at the rim, height above the skull roof in units), from the part-local position about
    the crest part's pivot (the middle of the dome's base)."""
    L, pid = T["L"], T["part"]
    cm = np.isin(pid, [PART_INDEX[n] for n in names])
    R = max(1.0, max(-c["z"] for n in names for c in G.BYNAME[n]["cubes"]) - 1.0)
    Hh = max(1.0, max(-c["y"] for n in names for c in G.BYNAME[n]["cubes"]))
    y, z = -L[cm, 1], L[cm, 2]
    ang = np.arctan2(np.maximum(y, 0.0) / Hh, -z / R) / np.pi             # 0 front .. 0.5 top .. 1 back
    rad = np.clip(np.sqrt((z / R) ** 2 + (np.maximum(y, 0.0) / Hh) ** 2), 0, 1.2)
    return cm, np.clip(ang, 0, 1), rad, y


def helmet_skin(T, F, V, col, skin, names, base, band, tip, style):
    """Corythosaurus' HELMET (crest_shape "helmet"): base colour, by style "streaks" (a fan of pale streaks out from the
    root - the rosy, grey-streaked crest of the films), "rim" (a bright edge all round the plate) or "bars" (dark bars
    across it, like a casque's bands); the rim colour along the edge, the root blended into the skull."""
    N = T["N"]
    cm, ang, rad, y = helmet_geom(T, names)
    if not cm.any():
        return col
    c = base[None].repeat(cm.sum(), 0) * (0.9 + 0.14 * F["m1"][cm])[:, None]
    edge = sstep(0.72, 0.95, rad)
    if style == "streaks":
        st = sstep(0.55, 0.85, 0.5 + 0.5 * np.sin(ang * 46.0 + F["warp"][cm] * 1.5)) * sstep(0.25, 0.6, rad)
        c = mix(c, band, st * 0.7)
        c = mix(c, tip, edge * 0.45)
    elif style == "rim":
        c = mix(c, band, sstep(0.5, 0.0, rad) * 0.35)
        c = mix(c, tip, edge)
    elif style == "bars":
        b = sstep(0.55, 0.75, 0.5 + 0.5 * np.sin(ang * 26.0 + F["warp"][cm] * 1.5))
        c = mix(c, band, b * 0.8)
        c = mix(c, tip, edge * 0.5)
    lit = sstep(-0.3, 0.9, -N[cm, 1]) * 0.5 + sstep(0.0, 1.0, np.abs(N[cm, 0])) * 0.5
    c = c * (0.84 + 0.2 * lit)[:, None]
    col[cm] = mix(skin[cm], c, sstep(0.5, 2.25, y)[:, None])               # (grows out of the skull roof)
    return col


def hatchet_skin(T, F, V, col, skin, names, base, band, tip, style):
    """Lambeosaurus' HATCHET (crest_shape "hatchet"): the blade (crest1) painted like the helmet (helmet_skin, same
    styles), the solid spur (crest2..) from the blade's colour at its root out to V["spur"] at its tip, its top lit."""
    col = helmet_skin(T, F, V, col, skin, names[:1], base, band, tip, style)
    L, N, pid = T["L"], T["N"], T["part"]
    sp = C(V.get("spur", V["crest"][2]))
    for nm in names[1:]:
        cm = pid == PART_INDEX[nm]
        if not cm.any():
            continue
        ln = max(1.0, max(c["z"] + c["d"] for c in G.BYNAME[nm]["cubes"]))
        u = np.clip(L[cm, 2] / ln, 0, 1)
        c = mix(base[None].repeat(cm.sum(), 0) * (0.9 + 0.14 * F["m1"][cm])[:, None], sp, sstep(0.15, 0.7, u)[:, None])
        lit = sstep(-0.3, 0.9, -N[cm, 1])
        col[cm] = c * (0.84 + 0.2 * lit)[:, None]
    return col


def helmet_display(T, F, V):
    """The breeding display overlay (<variant>_display.png, drawn translucent over the hide by the renderer while a
    male is in breeding colours): blood flushes the skin of the helmet - its display colour, brightest at the rim and
    the top, a few darker vessels running out from the root, fading out at the root."""
    out = np.zeros((len(T["L"]), 4))
    names = [p["name"] for p in G.PARTS if p.get("group") == "crest"]
    if not names or "display" not in V:
        return out
    cm, ang, rad, y = helmet_geom(T, names)
    d = C(V["display"])
    vein = 1 - sstep(0.04, 0.16, np.abs(np.sin(ang * 19.0 + F["warp"][cm] * 3.0)))
    c = d[None] * (0.88 + 0.16 * F["ID"][cm] + 0.1 * sstep(0.6, 1.0, rad))[:, None]
    c = mix(c, d * 0.6, vein * 0.45 * sstep(0.1, 0.6, rad))
    out[cm, :3] = np.clip(c, 0, 255)
    out[cm, 3] = 255.0 * sstep(0.75, 2.75, y) * (0.85 + 0.15 * sstep(0.5, 1.0, rad))
    return out


def edmonto_skin(T, F, V, skin):
    """Edmontosaurus: the soft skin of the circumnarial sacs (the parts nostrilL / nostrilR - it bellows through them)
    a little paler and flushed with the comb's colour toward the middle, darker at the rim of the hollow."""
    L, pid, mat = T["L"], T["part"], T["mat"]
    col = skin.copy()
    sac = np.isin(pid, [PART_INDEX[n] for n in ("nostrilL", "nostrilR") if n in PART_INDEX]) & (mat == MATS.index("skin"))
    if not sac.any():
        return col
    mid = 1 - sstep(0.4, 1.0, np.sqrt((L[sac, 2] / 5.0) ** 2 + (L[sac, 1] / 1.6) ** 2))
    tint = C(V["crest"][0]) * 0.55 + C(V["belly"]) * 0.45
    col[sac] = mix(col[sac], tint * (0.85 + 0.15 * F["ID"][sac])[:, None], 0.15 + 0.3 * mid[:, None])
    col[sac] = col[sac] * (0.82 + 0.18 * mid)[:, None]
    return col


def edmonto_scars(T, F):
    """Edmontosaurus: the HEALED T. REX BITES on its tail (scars.png, drawn over the hide by the renderer once it has
    survived a bite there - the healed bite marks on fossil Edmontosaurus tails, DMNH EPV.1493): the U of a big
    theropod's tooth row across the top of the tail - two rows of puncture scars running back along each upper
    flank, converging over the spines at the front - pale, pinkish scar tissue with dark pits, in a faint band of
    healed skin; a smaller, older bite further back. Variant-independent (the same UVs in every skin)."""
    out = np.zeros((len(T["L"]), 4))
    L, pid = T["L"], T["part"]
    bites = [("tail3", 1.5, 6, 1.45), ("tail4", 0.75, 3, 1.1), ("tail5", 2.0, 5, 1.1)]     # (part, front z, teeth, size)
    for name, z0, n, size in bites:
        if name not in PART_INDEX:
            continue
        sel = pid == PART_INDEX[name]
        if not sel.any():
            continue
        cubes = G.BYNAME[name]["cubes"]
        yc = 0.5 * (min(c["y"] for c in cubes) + max(c["y"] + c["h"] for c in cubes))
        rr = 0.25 * (max(c["w"] for c in cubes) + max(c["h"] for c in cubes))
        x, y, z = L[sel, 0], L[sel, 1] - yc, L[sel, 2]
        th = np.arctan2(x, -y)                                    # 0 on top, +- down the flanks
        pit = np.zeros(sel.sum())
        band = np.zeros(sel.sum())
        for side in (-1, 1):
            for k in range(n):
                zk = z0 + k * 1.35 * size
                tk = side * (0.28 + 0.16 * k / size)
                d = np.sqrt((z - zk) ** 2 + (rr * (th - tk)) ** 2) / size
                pit = np.maximum(pit, 1 - sstep(0.35, 0.75, d))
                band = np.maximum(band, 1 - sstep(0.9, 1.9, d))
        ring = np.clip(pit * (1 - pit) * 4, 0, 1)
        c = mix(np.array([[196.0, 158.0, 146.0]]).repeat(sel.sum(), 0), np.array([86.0, 56.0, 52.0]), sstep(0.6, 0.95, pit))
        c = mix(c, np.array([224.0, 190.0, 176.0]), ring * 0.5)
        c = c * (0.9 + 0.12 * F["ID"][sel])[:, None]
        a = np.maximum(band * 0.32, pit) * 235.0
        keep = a > out[sel, 3]
        idx = np.where(sel)[0][keep]
        out[idx, :3] = np.clip(c[keep], 0, 255)
        out[idx, 3] = a[keep]
    return out


def mosasaurus_skin(T, F, V, skin):
    """Mosasaurus: the flippers and the fluke are countershaded like a whale's (dark on top, pale beneath, with a pale
    trailing edge), the belly pale right up the throat and along the underside of the tail, fine dark speckles down
    the flanks, and the hide a little glossy (wet) over the back."""
    W, N, L, reg = T["W"], T["N"], T["L"], T["reg"]
    names = np.array([p["name"] for p in G.PARTS])
    pname = names[T["part"]]
    col = skin.copy()
    skinish = T["mat"] == MATS.index("skin")
    fl = (reg == REGIONS.index("arm")) & skinish
    under = sstep(-0.1, 0.8, N[:, 1])
    belly = C(V["belly"]) * (0.86 + 0.14 * F["ID"])[:, None]
    col = np.where(fl[:, None], mix(col, belly, under * 0.85), col)
    fluke = np.isin(pname, ["flukeUpper", "flukeLower"]) & skinish
    col = np.where(fluke[:, None], mix(col, C(V.get("back", V["stripe"])) * (0.9 + 0.1 * F["ID"])[:, None], 0.45), col)
    # speckles down the flanks (sides of the body and tail, not the belly)
    flank = sstep(0.4, 0.8, np.abs(N[:, 0])) * np.isin(reg, [REGIONS.index(r) for r in ("body", "tail", "neck")]) * skinish
    speck = (F["px"] > 0.93) & (F["m3"] > 0.45) & (flank > 0.5)
    col = np.where(speck[:, None], mix(col, C(V["stripe"]), 0.55), col)
    # wet sheen on the crown of the back
    top = sstep(0.3, 0.95, -N[:, 1]) * skinish * np.isin(reg, [REGIONS.index(r) for r in ("body", "tail", "neck", "head")])
    col = col + (top * 14 * (0.5 + F["ID"]))[:, None]
    return col


def dunk_skin(T, F, V, skin):
    """Dunkleosteus: the bony armour of the head and chest shield (the scheme's armour colour, darker on top and paler
    on the flanks, pitted all over with the tubercles and pores of placoderm bone, the plates parted by darker sutures
    and worn paler at their edges and on the snout), the dark tips of the fins, the pale tail-fin edge, and a faint wet
    sheen on the soft skin of the back."""
    W, N, L, reg = T["W"], T["N"], T["L"], T["reg"]
    names = np.array([p["name"] for p in G.PARTS])
    pname = names[T["part"]]
    col = skin.copy()
    pl = T["mat"] == MATS.index("plate")
    a0, a1 = C(V["armour"][0]), C(V["armour"][1])
    top = sstep(-0.6, 0.9, -N[:, 1] + 0.3 * (F["m1"] - 0.5))
    arm = mix(a0, a1, np.clip(top * 0.75 + 0.35 * (F["m2"] - 0.5), 0, 1))
    arm = mix(arm, C(V["belly"]) * 0.92, sstep(0.4, 0.95, N[:, 1]) * 0.6)                 # the ventral plates paler
    # the scheme's pattern shows faintly through the bone
    arm = mix(arm, skin, 0.22)
    # pits and tubercles: a fine cellular grain
    pits = (F["px"] > 0.82) & (F["m3"] > 0.3)
    arm = np.where(pits[:, None], arm * 0.78, arm)
    tub = (F["px"] < 0.05)
    arm = np.where(tub[:, None], np.minimum(255, arm * 1.18), arm)
    # sutures between the plates: thin dark lines from a warped noise field
    sut = np.abs(np.sin(W[:, 0] * 0.33 + W[:, 2] * 0.21 + F["warp"] * 7.0)) * np.abs(np.sin(W[:, 2] * 0.27 - W[:, 1] * 0.2 + F["m1"] * 6.0))
    seam = (1.0 - sstep(0.02, 0.07, sut)) * sstep(0.35, 0.6, F["m2"] + 0.2)
    arm = arm * (1.0 - 0.35 * seam)[:, None]
    # worn paler at the snout and the rims
    snout = (pname == "head") & (L[:, 2] < -19.0)
    arm = np.where(snout[:, None], mix(arm, a0 * 1.08, 0.35), arm)
    arm = arm * (0.9 + 0.12 * F["ID"])[:, None]
    col[pl] = arm[pl]
    skinish = T["mat"] == MATS.index("skin")
    # fins: darker toward the tips, a pale trailing edge on the tail fin
    fins = (reg == REGIONS.index("arm")) & skinish
    col = np.where(fins[:, None], mix(col, C(V["stripe"]), sstep(2.0, 9.0, np.abs(L[:, 0])) * 0.55), col)
    tailfin = np.isin(pname, ["flukeUpper", "flukeLower"]) & skinish
    col = np.where(tailfin[:, None], mix(col, C(V["back"]) * 0.85, 0.5), col)
    edge = tailfin & (L[:, 2] > 14.0)
    col = np.where(edge[:, None], mix(col, C(V["belly"]), 0.35), col)
    dfin = np.isin(pname, ["spike0"]) & skinish
    col = np.where(dfin[:, None], mix(col, C(V["back"]) * 0.8, sstep(-3.0, -10.0, L[:, 1]) * 0.6 + 0.2), col)
    # a wet sheen on the crown of the soft back
    sheen = sstep(0.35, 0.95, -N[:, 1]) * skinish * np.isin(reg, [REGIONS.index(r) for r in ("body", "tail")])
    col = col + (sheen * 12 * (0.5 + F["ID"]))[:, None]
    return col


def diplo_skin(T, F, V, skin):
    """Diplodocus (after brachio_skin): dark crossbands ("saddles") over the back and down the whole tail, fading out
    on the flanks; small pale dapples over the back (forest light); the whiplash darkening to its tip; the keratin
    spines down the midline."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = skin.copy()
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    upper = sstep(-0.35, 0.45, -N[:, 1])                                   # the top and the upper flanks
    trunk = np.isin(reg, [REGIONS.index(r) for r in ("body", "tail", "neck")]) & skinish
    if V.get("saddles"):
        sc, amt = V["saddles"]
        z = W[:, 2] + F["warp"] * 3.0
        band = sstep(0.35, 0.7, 0.5 + 0.5 * np.sin(z * 0.33))              # a band every ~19 units along the animal
        k = band * upper * amt * trunk
        col = mix(col, C(sc) * (0.88 + 0.2 * F["ID"])[:, None], k)
    if V.get("dapple"):
        dc, amt = V["dapple"]
        sp1, sp2, sid, _ = chunked(lambda X: brick_cells(X, seed=11, jitter=0.9), F["CP"] * 0.45)
        dot = (1 - sstep(0.1, 0.22, sp1)) * (sid > 0.55)
        k = dot * upper * amt * trunk
        col = mix(col, C(dc) * (0.9 + 0.15 * F["ID"])[:, None], k)
    if V.get("tail_tip"):
        tc, amt = V["tail_tip"]
        tail_idx = [PART_INDEX[n] for n in PART_INDEX if n.startswith("tail") and n[4:].isdigit() and int(n[4:]) >= 9]
        tt = np.isin(pid, tail_idx) & skinish
        k = np.clip((W[:, 2] - 90.0) / 50.0, 0, 1) * amt
        col = np.where(tt[:, None], mix(col, C(tc) * (0.9 + 0.12 * F["ID"])[:, None], k[:, None]), col)
    return col


def dread_skin(T, F, V, skin):
    """Dreadnoughtus (after brachio_skin and diplo_skin): the male's throat sac (a loose fold of skin under the neck,
    flushed in its display colour), the lower legs caked in dried mud (it walks through floodplains and its nesting
    grounds), and the hide around the osteoderm plates a little darker (the plates are painted with the knobs)."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = skin.copy()
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    if V.get("sac") and "throatSac" in PART_INDEX:
        sc, amt = V["sac"]
        ts = (pid == PART_INDEX["throatSac"]) & skinish
        k = (0.55 + 0.45 * sstep(-0.2, 0.8, N[:, 1])) * amt
        col = np.where(ts[:, None], mix(col, C(sc) * (0.86 + 0.22 * F["ID"])[:, None], k[:, None]), col)
    if V.get("mud"):
        legs = np.isin(reg, [REGIONS.index(r) for r in ("leg", "arm", "foot")]) & skinish
        low = sstep(9.0, 20.0, W[:, 1]) * (0.75 + 0.35 * F["ID"])                 # (W y grows downward: the feet are at 24)
        mudc = C((112, 96, 74)) * (0.85 + 0.25 * F["px"])[:, None]
        col = np.where(legs[:, None], mix(col, mudc, (low * V["mud"])[:, None]), col)
    return col


def mamen_skin(T, F, V, skin):
    """Mamenchisaurus (after brachio_skin and diplo_skin): thin pale upright streaks down the long neck and the flanks
    (light through the bamboo) on some, and the small TAIL CLUB - bony and pale on top, darker in the creases round its
    knobs."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = skin.copy()
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    if V.get("streaks"):
        sc, amt = V["streaks"]
        side = np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail")]) & skinish
        isneck = reg == REGIONS.index("neck")
        along = np.where(isneck, L[:, 2] * 1.3 + pid * 2.7, W[:, 2] * 0.9) + F["warp"] * 3.0
        t = 0.5 + 0.5 * np.sin(along)
        k = sstep(0.86, 0.93, t) * (1 - sstep(0.2, 0.8, N[:, 1])) * amt * side
        col = mix(col, C(sc) * (0.9 + 0.15 * F["ID"])[:, None], k)
    if V.get("club") and "tailClub" in PART_INDEX:
        c0, c1 = V["club"]
        cl = (pid == PART_INDEX["tailClub"]) & skinish
        top = sstep(-0.3, 0.6, -N[:, 1])
        bone = mix(C(c1), C(c0), top) * (0.88 + 0.18 * F["ID"])[:, None]
        col = np.where(cl[:, None], mix(col, bone, 0.75), col)
    return col


def niger_skin(T, F, V, skin):
    """Nigersaurus (after brachio_skin and diplo_skin): the straight front edge of its wide muzzle darkened like a horny
    sheath (the keratin over the tooth row) and a darker mask down the slender face to the eyes."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = skin.copy()
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    if V.get("muzzle"):
        mc, amt = V["muzzle"]
        hd = np.isin(pid, [PART_INDEX["head"], PART_INDEX["jaw"]]) & skinish
        isjaw = pid == PART_INDEX["jaw"]
        z = np.where(isjaw, L[:, 2] - 3.0, L[:, 2])                 # the jaw's frame starts 3 units back
        edge = sstep(-12.5, -14.75, z)                                # the muzzle's front edge
        mask = sstep(-4.0, -8.0, z) * (1 - sstep(0.0, 0.6, N[:, 1])) * 0.35   # a faint mask down the face
        k = np.clip(edge + mask, 0, 1) * amt * hd
        col = mix(col, C(mc) * (0.88 + 0.2 * F["ID"])[:, None], k)
    return col


def brachio_skin(T, F, V, skin):
    """Brachiosaurus: bands down the long neck (the film look), giraffe-like reticulated patches (Tendaguru), the
    nasal arch flushed in its display colour, the throat pale right up to the jaw, and the chisel teeth."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = skin.copy()
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    neck = (reg == REGIONS.index("neck")) & skinish
    if V.get("neck_bands"):
        b = sstep(0.45, 0.75, 0.5 + 0.5 * np.sin(L[:, 2] * 0.55 + F["warp"] * 5.0)) * sstep(-0.2, 0.5, -N[:, 1] + 0.6)
        col = np.where(neck[:, None], mix(col, C(V["stripe"]) * (0.9 + 0.12 * F["ID"])[:, None], (b * V["neck_bands"])[:, None]), col)
    if V.get("patches"):
        pc, amt = V["patches"]
        P = F["CP"] * 0.16
        cell, gap = F["F1"], F["F2"] - F["F1"]
        big1, big2, bid, _ = chunked(lambda X: brick_cells(X, seed=7, jitter=0.8), P)
        patch = sstep(0.06, 0.16, big2 - big1) * (bid > 0.15)
        body = np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail", "leg", "arm", "head")]) & skinish
        under = sstep(0.3, 0.9, N[:, 1])
        k = patch * (1 - under * 0.85) * amt * body
        col = mix(col, C(pc) * (0.85 + 0.25 * bid)[:, None], k)
    if V.get("crest"):
        cc, amt = V["crest"]
        hd = (pid == PART_INDEX["head"]) & skinish
        arch = sstep(-5.5, -8.5, L[:, 1]) * sstep(-16.5, -13.0, L[:, 2]) * (1 - sstep(-6.0, -4.0, L[:, 2]))
        col = np.where(hd[:, None], mix(col, C(cc) * (0.88 + 0.2 * F["ID"])[:, None], (arch * amt)[:, None]), col)
    # the pale throat, right up under the jaw
    th = np.isin(pid, [PART_INDEX[n] for n in PART_INDEX if n.startswith("neck") or n == "jaw"]) & skinish
    col = np.where(th[:, None], mix(col, C(V["belly"]) * (0.9 + 0.1 * F["ID"])[:, None], (sstep(0.2, 0.9, N[:, 1]) * 0.6)[:, None]), col)
    return col


def apato_skin(T, F, V, skin):
    """Apatosaurus: the Brachiosaurus' sauropod layer (neck bands, the pale throat), then the thin upright stripes of
    the film look - widest low on the flank, narrowing to a point toward the back - down the body, neck and tail, dark
    saddles across the back on some, and the whip of the tail darkening to its tip."""
    W, N, L, reg, pid = T["W"], T["N"], T["L"], T["reg"], T["part"]
    col = brachio_skin(T, F, V, skin)
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    side = np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail")]) & skinish
    under = sstep(0.25, 0.85, N[:, 1])
    if V.get("flank_stripes"):
        sc, amt, freq = V["flank_stripes"]
        # along the animal: world z for the body and tail, the neck's own length for the neck (it bends)
        isneck = reg == REGIONS.index("neck")
        along = np.where(isneck, L[:, 2] * 1.15 + pid * 3.1, W[:, 2]) * freq + F["warp"] * 3.0
        t = 0.5 + 0.5 * np.sin(along)
        up = np.clip((24.0 - W[:, 1]) / 60.0, 0.0, 1.0)                       # higher on the animal: narrower
        thr = 0.74 + 0.22 * up
        k = sstep(thr, thr + 0.06, t) * (1 - under) * amt * side
        col = mix(col, C(sc) * (0.9 + 0.15 * F["ID"])[:, None], k)
    if V.get("saddles"):
        z = W[:, 2]
        b = sstep(0.5, 0.8, 0.5 + 0.5 * np.sin(z * 0.16 + F["warp"] * 4.0)) * sstep(-0.1, 0.7, -N[:, 1])
        col = mix(col, C(V["stripe"]) * (0.88 + 0.15 * F["ID"])[:, None], b * V["saddles"] * side)
    if V.get("whip"):
        tailnum = np.zeros(len(G.PARTS))
        for n, i in PART_INDEX.items():
            if n.startswith("tail") and n[4:].isdigit():
                tailnum[i] = int(n[4:])
        k = np.clip((tailnum[pid] - 9) / 7.0, 0, 1) * V["whip"] * skinish
        col = mix(col, col * 0.55, k)
    return col


# ------------------------------------------------------------------ painting
# ------------------------------------------------------------------ the Pteranodon's wings, beak, crest and saddle
PT_MEMBRANE_S0 = {"Membrane0": 0.0, "Membrane1": G.L_UA, "Membrane2": G.L_UA + G.L_FA, "Membrane3": G.L_UA + G.L_FA + G.L_HD,
                  "Membrane4": G.L_UA + G.L_FA + G.L_HD + G.L_F1} if PTERO or DIMORPH else {}

def pteranodon_skin(T, F, V, col, shade):
    """Leathery wing membranes (darker by the body, a dark trailing edge, fine stiffening fibres running out along the
    span, mottling; black tips or dark bars on some), the horn-coloured beak darkening to its point, the crest (its
    colour from the root to the tip, a dark rim), a dark crown on the Tern, and the saddle: tan leather, darker
    straps, iron buckles."""
    L, N, mat, pid = T["L"], T["N"], T["mat"], T["part"]
    Mt = lambda m: mat == MATS.index(m)
    names = np.array([p["name"] for p in G.PARTS])
    col = col.copy()
    # ---- membranes
    mem = Mt("membrane")
    if mem.any():
        pn = names[pid[mem]]
        s0 = np.array([PT_MEMBRANE_S0[n[len("left"):] if n.startswith("left") else n[len("right"):]] for n in pn])
        span = s0 + np.maximum(L[mem, 1], 0.0)
        chord = np.array([G.chord(min(v, G.S_TIP - 0.01)) for v in span])
        cpos = np.clip(L[mem, 2] / np.maximum(chord, 1.0), 0, 1)              # 0 at the bones .. 1 at the trailing edge
        sp = span / G.S_TIP
        m0, m1c, m2c = (C(c) for c in V["membrane"])
        base = mix(m0, m1c, sstep(0.05, 0.45, sp))
        base = mix(base, m2c, sstep(0.78, 1.0, cpos) * 0.75)                  # the trailing edge
        if V.get("wingtip"):
            base = mix(base, m2c, sstep(0.68, 0.8, sp) * 0.95)
        if V.get("flush"):     # Dominion: black wings, the light orange showing through mid-wing, black again at the edges
            fl = sstep(0.18, 0.4, sp) * (1 - sstep(0.62, 0.8, sp)) * (1 - sstep(0.45, 0.8, cpos)) * sstep(0.05, 0.2, cpos)
            base = mix(m0, m1c, fl * (0.75 + 0.25 * F["m1"][mem]))
            base = mix(base, m2c, sstep(0.82, 1.0, cpos) * 0.8)
        if V.get("bands"):
            bars = sstep(0.55, 0.8, np.sin(sp * 34.0 + cpos * 2.0))
            base = mix(base, C(V["bands"]), bars * 0.55 * (1 - sstep(0.8, 1.0, sp)))
        fibre = 0.93 + 0.07 * np.sin(L[mem, 2] * 3.1 - span * 0.55)            # the actinofibrils
        mottle = 0.9 + 0.18 * F["m1"][mem] + 0.06 * F["px"][mem]
        col[mem] = base * (fibre * mottle)[:, None]
    # ---- the beak: horn, darkening toward the point; the gape (mouth faces) keeps the generic gum colour
    bk = Mt("beak")
    if bk.any():
        b0, b1 = C(V["beak"][0]), C(V["beak"][1])
        blen = 62.0 if QUETZ else 48.0                                         # (the Quetzalcoatlus' beak is longer)
        t = np.clip((-L[bk, 2] - 6.0) / blen, 0, 1)
        jaw_i = PART_INDEX.get("jaw", -1)
        t = np.where(pid[bk] == jaw_i, np.clip((-L[bk, 2] - 3.0) / (blen + 6.0), 0, 1), t)
        ridges = 0.94 + 0.06 * np.sin(L[bk, 2] * 1.7 + F["m3"][bk] * 3.0)
        col[bk] = mix(b0, b1, t ** 1.6) * (ridges * (0.92 + 0.1 * F["ID"][bk]))[:, None]
    # ---- the crest
    cr = Mt("crest")
    if cr.any():
        c0, c1, rim = (C(c) for c in V["crest"])
        t = np.clip(-L[cr, 1] / 8.75, 0, 1) if QUETZ else np.clip(L[cr, 2] / 33.5, 0, 1)    # (the Quetzalcoatlus': root -> top)
        cc = mix(c0, c1, sstep(0.1, 1.0, t))
        growth = 0.92 + 0.1 * np.sin(L[cr, 2] * 1.3 - L[cr, 1] * 0.9 + F["m3"][cr] * 2.0)
        edge = sstep(0.55, 0.95, np.abs(N[cr, 1])) * 0.6 + sstep(0.85, 1.0, t) * 0.5
        col[cr] = mix(cc * growth[:, None], rim, np.clip(edge, 0, 1) * 0.7)
    # ---- the Tern's dark crown (the top of the head, down to the eyes, and the back of the head)
    if V.get("cap"):
        hd = (pid == PART_INDEX["head"]) & ~bk & ~Mt("eye") & ~Mt("mouth")
        cap = hd & (L[:, 1] < -2.75 + 0.15 * (L[:, 2] + 3.0)) & (L[:, 2] > -10.0)
        col[cap] = C(V["cap"]) * (0.9 + 0.15 * F["ID"][cap])[:, None]
        lid = Mt("lid"); col[lid] = C(V["cap"]) * 1.1
    # ---- the saddle
    sd = Mt("saddle")
    if sd.any():
        grain = 0.9 + 0.1 * F["m3"][sd] + 0.05 * F["px"][sd]
        leather = C((128, 78, 44)) * grain[:, None]
        rim = (T["s"][sd] < 0.4) | (T["t"][sd] < 0.4) | (T["s"][sd] > T["fw"][sd] - 0.4) | (T["t"][sd] > T["fh"][sd] - 0.4)
        stitch = ((T["s"][sd] % 0.75) < 0.3) & ((np.abs(T["t"][sd] - 0.55) < 0.12) | (np.abs(T["t"][sd] - (T["fh"][sd] - 0.55)) < 0.12))
        leather = np.where(rim[:, None], leather * 0.72, leather)
        leather = np.where(stitch[:, None], C((214, 196, 160)), leather)
        col[sd] = leather
    st = Mt("strap"); col[st] = C((74, 46, 28)) * (0.9 + 0.12 * F["m3"][st])[:, None]
    bu = Mt("buckle"); col[bu] = C((168, 168, 172)) * (0.75 + 0.3 * F["px"][bu])[:, None]
    return col

def quetz_skin(T, F, V, col):
    """The Quetzalcoatlus' coat of pycnofibres: fine hair-like streaks running down the body, neck and limbs (the
    skin of the face, the beak, the wings and the feet stays bare), their pale tips catching the light on the upper
    surfaces; the head tuft from the tuft colours."""
    L, N, mat, pid = T["L"], T["N"], T["mat"], T["part"]
    Mt = lambda m: mat == MATS.index(m)
    bare_parts = [i for nm, i in PART_INDEX.items() if any(k in nm for k in ("Foot", "Toe", "Hand", "Finger", "Claw", "WingFinger"))]
    bare_parts += [PART_INDEX[n] for n in ("jaw", "pouch", "eyelidL", "eyelidR", "nostrilL", "nostrilR") if n in PART_INDEX]
    coat = Mt("skin") & ~np.isin(pid, bare_parts)
    hd = pid == PART_INDEX["head"]
    coat &= ~(hd & (L[:, 2] < -9.0))                                       # the face in front of the eyes is bare
    streak = 0.82 + 0.3 * (0.5 + 0.5 * np.sin(L[:, 0] * 6.0 + L[:, 2] * 1.1 + L[:, 1] * 0.4 + F["m3"] * 7.0))
    tips = sstep(0.1, 0.8, -N[:, 1]) * (0.35 + 0.25 * F["m2"])
    c = col[coat] * streak[coat][:, None]
    col[coat] = mix(c, C(V["fibres"]) * streak[coat][:, None], np.clip(tips[coat], 0, 0.6))
    return col

def dimorphodon_skin(T, F, V, col, shade):
    """The Dimorphodon's face (a coloured snout - banded like a puffin's bill on the Puffin skin -, a flush round the eyes,
    a darker stripe down the snout, pale cheeks), the shaggy pycnofibre coat over the body, neck and thighs, the
    diamond tail vane (its colour, a dark rim) and bare feet in their own colour."""
    L, N, mat, pid = T["L"], T["N"], T["mat"], T["part"]
    Mt = lambda m: mat == MATS.index(m)
    col = col.copy()
    skinish = Mt("skin")
    hd = (pid == PART_INDEX["head"]) & skinish
    jw = (pid == PART_INDEX["jaw"]) & skinish
    snout, flush, stripe = (C(c) for c in V["face"])
    # ---- the face
    z, y = L[:, 2], L[:, 1]
    if V.get("puffin"):
        # puffin bill: grey-blue at the base, a yellow ridge band, the front orange-red
        band = sstep(-17.0, -20.0, z)
        k = (hd | jw) & (z < -11.0)                       # the bill; the crown and the back of the head stay dark
        b = mix(C((120, 130, 150)), snout, band)
        b = mix(b, flush, sstep(-29.0, -33.0, z))
        ridge = (np.abs(z + 20.5) < 1.25)
        b = np.where(ridge[:, None], stripe, b)
        col[k] = mix(col[k], b[k] * (0.9 + 0.12 * F["ID"][k])[:, None], 0.92)
        # the white cheeks round the eye and down the side of the head behind the bill
        ch = (hd & (z > -11.5) & (np.abs(N[:, 0]) > 0.5) & (y > -7.0)) | (jw & (z > -11.0))
        col[ch] = mix(col[ch], C(V["cheek"]) * shade[ch][:, None], 0.9)
    else:
        f = hd | jw
        front = sstep(-14.0, -30.0, z)
        col[f] = mix(col[f], snout * shade[f][:, None], (0.2 + 0.4 * front[f])[:, None])
        st = hd & (np.abs(L[:, 0]) < 1.5) & (N[:, 1] < -0.5) & (z < -10.0)
        col[st] = mix(col[st], stripe * shade[st][:, None], 0.7)
        for e in EYES:
            de = np.sqrt((((L - e) * np.array([0.8, 1.0, 0.85])) ** 2).sum(1))
            ring = (1 - sstep(2.4, 4.6, de)) * hd
            col = mix(col, flush * shade[:, None], (ring * 0.6)[:, None])
    # the openings in the skull: the skin over them a little darker (they read as hollows)
    win = Mt("lid") & (pid == PART_INDEX["head"])
    col[win] = mix(col[win], C(V["face"][2]) * 0.6 * shade[win][:, None], 0.75)
    # ---- the pycnofibre coat: fine streaks running back over the body, neck, hips and thighs, the coat colour on top
    furry = skinish & np.isin(pid, [PART_INDEX[n] for n in ("body", "ribcage", "ruff", "hips", "neck1", "neck2", "neck3", "throat",
                                                              "leftThigh", "rightThigh", "leftUpperArm", "rightUpperArm")])
    streak = 0.82 + 0.3 * (0.5 + 0.5 * np.sin(L[:, 0] * 6.5 + L[:, 1] * 2.1 + F["m3"] * 7.0))
    top = sstep(-0.3, 0.7, -N[:, 1])
    col[furry] = mix(col[furry], C(V["fuzz"]) * shade[furry][:, None], (0.3 + 0.35 * top[furry])[:, None]) * streak[furry][:, None]
    # ---- the tail vane: its own colour, a dark rim, fine radiating struts
    vn = pid == PART_INDEX["tailVane"]
    if vn.any():
        v0, rim = C(V["vane"][0]), C(V["vane"][1])
        h = np.abs(L[vn, 1]); zz = L[vn, 2]
        edge = sstep(0.55, 0.95, h / np.maximum(0.6, 6.5 * (1 - np.abs(zz - 5.5) / np.where(zz < 5.5, 5.5, 7.5))))
        strut = 0.9 + 0.1 * np.sin(zz * 2.4 + h * 1.5)
        col[vn] = mix(v0 * strut[:, None], rim, np.clip(edge, 0, 1) * 0.85) * (0.92 + 0.1 * F["ID"][vn])[:, None]
    # ---- bare feet
    if V.get("feet"):
        ft = skinish & np.isin(pid, [i for nm, i in PART_INDEX.items() if "Foot" in nm or "Toe" in nm or "Meta" in nm])
        col[ft] = mix(col[ft], C(V["feet"]) * shade[ft][:, None], 0.85)
    return col

def compute_fields(T):
    t0 = time.time()
    W, reg = T["W"], T["reg"]
    fine = np.isin(reg, [REGIONS.index(r) for r in ("head", "foot", "arm")])
    cell = np.where(fine, 0.85, 1.2) if VREX or GIGA or ALLO or CERATO else np.where(fine, 0.75, 1.05) if INDO or HERRERA or DILO or TEMP or OVI or RAPTOR or BARY or SUCHO or SPINO or CARNO or COMPY or MICRO or GALLI or HYPSI or PACHY or THERI or PTERO or DIMORPH or CERATOPSID or STEGO or MOSA or DUNK or HADRO or SAURO or SAUROPOD or ANKY or MICROCERA or SMILO or DIMETRO else np.where(fine, 1.15, 1.75)    # small pebbly scales
    if RAPHUS:      # (the T. rex frame: the same pebbly scales on the bare skin)
        cell = np.where(fine, 0.85, 1.2)
    F = {}
    F["F1"], F["F2"], F["ID"], FP = chunked(lambda P: brick_cells(P), W / cell[:, None])
    F["CP"] = FP * cell[:, None]                     # brick centre in model space (pattern is sampled here)
    F["m1"] = chunked(lambda P: fbm(P, 4, 3), F["CP"] * 0.085)
    F["m2"] = chunked(lambda P: fbm(P, 3, 9), F["CP"] * 0.2)
    F["warp"] = chunked(lambda P: fbm(P, 3, 17), F["CP"] * 0.06)
    F["m3"] = chunked(lambda P: fbm(P, 2, 21), W * 0.6)
    F["px"] = np.random.default_rng(5).random(len(W))
    print("  noise fields %.1fs" % (time.time() - t0)); t0 = time.time()
    F["ao"] = compute_ao(T)
    print("  ambient occlusion %.1fs" % (time.time() - t0))
    return F

def wrinkle_shade(T, F, depth=0.42):
    """Deep creases in the hide: rings round the limbs, neck and tail, vertical folds down the flanks, broken up by
    noise. Returns a brightness multiplier (dark crease, slightly lit fold beside it)."""
    W, L, reg = T["W"], T["L"], T["reg"]
    R = lambda *r: np.isin(reg, [REGIONS.index(x) for x in r])
    wp = F["warp"] * 5.0 + F["m3"] * 2.5
    ph = W[:, 2] * 0.85 + W[:, 1] * 0.3 + wp * 1.4                       # body: vertical folds
    ph = np.where(R("leg", "arm", "foot"), L[:, 1] * 1.25 + wp, ph)      # limbs: rings along the bone
    ph = np.where(R("neck"), L[:, 2] * 1.3 + L[:, 1] * 0.2 + wp, ph)
    ph = np.where(R("tail"), L[:, 2] * 1.1 + wp, ph)
    ph = np.where(R("head"), L[:, 1] * 1.2 + L[:, 2] * 0.35 + wp, ph)     # face: folds round the jaws
    sv = np.abs(np.sin(ph))
    crease = 1.0 - sstep(0.0, 0.2, sv)
    amt = sstep(0.3, 0.55, F["m1"] + 0.35 * F["m2"])
    amt = np.where(R("leg", "arm", "neck"), 0.35 + 0.65 * amt, amt)
    amt = np.where(np.isin(T["mat"], [MATS.index("skin"), MATS.index("dome"), MATS.index("lip")]), amt, 0.0)
    lit = sstep(0.55, 0.95, np.abs(np.sin(ph + 0.45)))
    return 1.0 - depth * crease * amt + 0.07 * lit * amt

def pachy_skin(T, F, V, col, shade, edge):
    """The Pachycephalosaurus' head: the bony dome (from the rim colour low on its sides to the crown colour on top,
    rugose at the rim and worn smooth and glossy on the crown, flecked on some skins), the bony knobs of the squamosal
    ring, the cheeks and the snout (root colour to a paler or darker worn tip), the small keratin beak, and the
    knobbly scales down the back."""
    L, N, mat = T["L"], T["N"], T["mat"]
    Mt = lambda m: mat == MATS.index(m)
    col = col.copy()
    dm = Mt("dome")
    if dm.any():
        rim, crown = (C(c) for c in V["dome"])
        u = np.clip((-L[dm, 1] - 3.75) / 7.0, 0, 1)                      # 0 at the rim .. 1 on the crown
        dc = mix(rim, crown, sstep(0.15, 0.95, u))
        rugose = 0.86 + 0.14 * sstep(0.35, 0.8, F["m2"][dm])               # pitted, rough bone low on the sides
        dc = dc * np.where(u < 0.45, rugose, 0.96 + 0.06 * F["m3"][dm])[:, None]
        if V.get("dome_rim"):                                              # a display crown: a duller collar at the rim
            dc = mix(dc, C(V["dome_rim"]), (1 - sstep(0.05, 0.35, u)) * 0.8)
        if V.get("dome_spots"):
            sp = sstep(0.6, 0.68, F["m2"][dm]) * (1 - sstep(0.7, 0.95, u))
            dc = mix(dc, C(V["dome_spots"]), sp * 0.8)
        gloss = sstep(0.5, 0.95, -N[dm, 1]) * sstep(0.55, 1.0, u)            # the worn, polished crown
        col[dm] = dc * (0.92 + 0.08 * F["ID"][dm])[:, None] + gloss[:, None] * 18
    kn = Mt("horn")
    if kn.any():
        k0, k1 = (C(c) for c in V["knob"])
        t = sstep(0.2, 0.9, F["ID"][kn] * 0.5 + 0.5 * F["m3"][kn])
        col[kn] = mix(k0, k1, t * 0.8) * (0.86 + 0.14 * edge[kn])[:, None]
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        jaw_i = PART_INDEX.get("jaw", -1)
        tz = np.where(T["part"][bk] == jaw_i, sstep(-8.0, -10.0, L[bk, 2]), sstep(-16.5, -19.0, L[bk, 2]))
        col[bk] = mix(b0, b1, tz) * (0.9 + 0.1 * F["ID"][bk])[:, None] * (0.92 + 0.08 * edge[bk])[:, None]
    sc = Mt("scute")
    if sc.any():
        col[sc] = mix(col[sc] * 0.85, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.3, 1.0, T["g"][sc]) * 0.5)
    return col

def microceratus_skin(T, F, V, col, shade, edge):
    """The Microceratus' head: the keratin beak (horn-coloured at the root, dark and worn at the hooked tip), a wash of
    the scheme's face colour over the head (the film animal's yellow, the ember skin's red), the cheek bosses (root
    colour to a paler worn point) and the little bony frill - its own colour, a darker thickened rim along the top and
    sides with a flush of the display colour just inside it, faint growth lines - and the small scales of the back."""
    L, N, mat, pid = T["L"], T["N"], T["mat"], T["part"]
    Mt = lambda m: mat == MATS.index(m)
    col = col.copy()
    hd = np.isin(pid, [PART_INDEX[nm] for nm in ("head", "jaw", "eyelidL", "eyelidR")]) & Mt("skin")
    if V.get("face") and hd.any():
        fc, amt = V["face"]
        w = amt * (0.6 + 0.4 * sstep(-2.0, -8.0, L[hd, 2])) * (0.85 + 0.3 * F["m2"][hd])
        col[hd] = mix(col[hd], C(fc) * shade[hd][:, None], np.clip(w, 0, 0.9)[:, None])
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        jaw_i = PART_INDEX.get("jaw", -1)
        tz = np.where(T["part"][bk] == jaw_i, sstep(-11.5, -15.5, L[bk, 2]), sstep(*G.BEAK_TIP_Z, L[bk, 2]))
        grain = 0.92 + 0.1 * np.sin(L[bk, 1] * 3.0 + F["m3"][bk] * 4.0)
        col[bk] = mix(b0, b1, np.clip(0.75 * tz + 0.2 * F["m3"][bk], 0, 1)) * grain[:, None] * (0.92 + 0.08 * edge[bk])[:, None]
    fr = Mt("frill")
    if fr.any():
        base, rim, flush = (C(c) for c in V["frill"])
        Lf = L[fr]
        u = np.clip(-Lf[:, 1] / G.FRILL_H, 0, 1)                           # 0 at the skull .. 1 at the top edge
        v = np.clip(np.abs(Lf[:, 0]) / 6.5, 0, 1)                          # 0 on the midline .. 1 at the side
        r = np.clip(np.sqrt((u * 1.05) ** 2 + (v * 0.95) ** 2), 0, 1.3)
        fcol = mix(base[None].repeat(fr.sum(), 0), base * 0.86, np.clip(0.4 * F["m1"][fr] + 0.2 * u, 0, 1))
        lines = 1.0 - 0.12 * sstep(0.6, 0.9, 0.5 + 0.5 * np.sin(r * 26.0 + F["warp"][fr] * 2.0))   # growth lines
        fcol = fcol * lines[:, None]
        fcol = mix(fcol, flush, sstep(0.55, 0.85, r) * (1 - sstep(0.9, 1.0, r)) * 0.6)
        fcol = mix(fcol, rim, sstep(0.88, 1.02, r) * 0.85)
        col[fr] = fcol * (0.9 + 0.12 * F["ID"][fr])[:, None] * (0.92 + 0.08 * edge[fr])[:, None]
    hn = Mt("horn")
    if hn.any():
        h0, h1 = (C(c) for c in V["horn"])
        col[hn] = mix(h0, h1, sstep(0.1, 1.0, T["g"][hn]) * 0.8 + 0.2 * F["ID"][hn]) * (0.88 + 0.12 * edge[hn])[:, None]
    sc = Mt("scute")
    if sc.any():
        col[sc] = mix(col[sc] * 0.88, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.3, 1.0, T["g"][sc]) * 0.45)
    return col

def raphus_skin(T, F, V, col):
    """The Raphus rex (DodoRex): the feather coat painted over the body - each cell of the surface one contour feather
    (a dark centre, a paler fringe on its trailing edge, paler underneath), with patches of "rusted gold" - over the
    back and flanks, the back and sides of the neck, the crown and nape, the thighs, the wings and the root of the tail;
    bare, wrinkled skin on the face, the front of the neck, the belly and the rest of the tail (ARK); the bare face round
    the eyes and back to the beak; the dodo's scaly legs and the little hand; the plumes and the tail tuft; the beak -
    horn at the base to the swollen, hooked tip, a fine grain along it, the cutting edge and its "fangs" paler; the wing
    quills barred, with pale tips."""
    L, W, N, reg, mat, pid = T["L"], T["W"], T["N"], T["reg"], T["mat"], T["part"]
    n = len(L)
    Mt = lambda m: mat == MATS.index(m)
    names = np.array([p["name"] for p in G.PARTS])
    pname = names[pid]
    isp = lambda *nm: np.isin(pname, list(nm))
    has = lambda frag: np.char.find(pname, frag) >= 0
    skinm = Mt("skin")
    jit = 2.5 * (F["m3"] - 0.5) + 1.2 * (F["px"] - 0.5) * 0.5
    # ---------------- where the feathers grow (0 = bare .. 1 = feathered), the borders ragged
    fw = np.zeros(n)
    trunk = isp("hips", "body")
    fw = np.where(trunk, 1.0 - sstep(0.2, 0.75, N[:, 1] + 0.15 * jit), fw)
    fw = np.where(isp("ribcage"), 1.0 - sstep(-0.15, 0.45, N[:, 1] + 0.15 * jit), fw)
    neck = isp("neck1", "neck2", "neck3")
    fw = np.where(neck, 1.0 - sstep(0.5, 5.0, L[:, 1] + jit), fw)                     # the front of the neck is bare
    hood = np.maximum(sstep(-9.5, -5.0, L[:, 2] + jit) * (1.0 - sstep(-3.0, 1.5, L[:, 1] + jit)),              # the nape and
                      sstep(-16.0, -12.5, L[:, 2] + jit) * (1.0 - sstep(-10.0, -8.0, L[:, 1] + 0.5 * jit)))      # the crown: a hood
    fw = np.where(isp("head"), hood, fw)
    fw = np.where(has("Thigh") | has("UpperArm") | has("Forearm"), 1.0, fw)
    t1 = isp("tail1"); t2 = isp("tail2")
    fw = np.where(t1, (1.0 - sstep(-0.2, 0.55, N[:, 1] + 0.1 * jit)) * (1.0 - sstep(5.0, 11.0, L[:, 2] + jit)), fw)
    fw = np.where(t2, (1.0 - sstep(-0.5, 0.2, N[:, 1] + 0.1 * jit)) * (1.0 - sstep(0.0, 6.0, L[:, 2] + jit)) * 0.9, fw)
    fw = np.clip(fw, 0.0, 1.0) * skinm
    # ---------------- the contour feathers: feather-sized cells, longer along the body than across it
    c0, c1, c2, c3 = (C(c) for c in V["coat"])
    SC = np.array([2.4, 2.4, 3.4])
    F1, F2, ID, FP = chunked(lambda P: brick_cells(P, 7), W / SC[None])
    edge = 1.0 - sstep(0.0, 0.13, F2 - F1)
    tn = F1 / np.maximum(0.5 * (F1 + F2), 1e-3)
    off = W / SC[None] - FP
    trail = sstep(-0.05, 0.35, off[:, 2] * 0.8 + off[:, 1] * 0.45)                 # each overlaps the one behind it
    edge = edge * trail
    base_dark = 1.0 - sstep(-0.4, 0.3, off[:, 2] * 0.8 + off[:, 1] * 0.45)
    ventral = sstep(0.3, 0.95, N[:, 1])
    bar = 0.5 + 0.5 * np.sin(W[:, 2] * 0.35 + F["m1"] * 4.0)
    core = mix(c0[None].repeat(n, 0), c1, np.clip(0.4 * ID + 0.3 * bar + 0.25 * F["m1"], 0, 1))
    core = mix(core, c2, ventral * 0.7)
    # "rusted gold in places": broad patches of gold-tipped feathers
    gc, gamt = C(V["rust"][0]), V["rust"][1]
    fe_any = fw > 0.3
    gfield = F["m1"] + 0.35 * F["m2"]
    thr = np.quantile(gfield[fe_any], 1.0 - gamt) if fe_any.any() else 9.0
    gold = sstep(thr - 0.02, thr + 0.05, gfield)
    core = mix(core, gc * (0.75 + 0.3 * ID)[:, None], gold * 0.55)
    fringe = mix(c3[None].repeat(n, 0), mix(c3, gc, 0.7), gold)
    core = core * (1.0 - 0.2 * base_dark)[:, None]
    coat = mix(core, fringe, np.clip(edge * (0.55 + 0.35 * sstep(0.2, 0.9, tn)), 0, 1))
    coat = mix(coat, fringe, (1 - sstep(0.0, 0.25, tn)) * 0.22)                   # the shaft down each feather
    coat = coat * (0.86 + 0.18 * sstep(-0.4, 0.8, -N[:, 1]))[:, None]
    col = mix(col, coat, fw)
    # ---------------- the bare face: round the eyes, the cheeks and forward to the beak; the jaw joint
    face = (isp("head", "jaw") & skinm) | Mt("lid")
    f0, f1 = (C(c) for c in V["face"])
    fcol = mix(f0[None].repeat(n, 0), f1, np.clip(0.5 * F["ID"] + 0.5 * F["m3"], 0, 1))
    fcol = fcol * (0.88 + 0.12 * sstep(0.0, 0.08, F["F2"] - F["F1"]))[:, None] * wrinkle_shade(T, F, 0.3)[:, None]
    around = np.zeros(n)
    for e in EYES:
        de = np.sqrt((((L - e) * np.array([0.8, 1.0, 0.85])) ** 2).sum(1))
        around = np.maximum(around, 1 - sstep(1.8, 3.4, de))
    fcol = mix(fcol, C(V["ring"]), around * 0.55)
    keep_face = face & (fw < 0.98)
    col[keep_face] = mix(col[keep_face], fcol[keep_face], (1.0 - fw[keep_face]) * 0.92)
    # ---------------- the dodo's scaly legs (shins, feet, toes) and the little hand
    legs = skinm & (has("Shin") | has("Meta") | has("Foot") | has("Toe") | has("Hand") | has("Finger"))
    lg = C(V["legs"]) * (0.78 + 0.22 * sstep(0.0, 0.07, F["F2"] - F["F1"]))[:, None] * (0.9 + 0.18 * F["ID"])[:, None]
    col[legs] = mix(col[legs], lg[legs], 0.88)
    # ---------------- the scutes down the shins and the tail: horn-coloured, worn paler on the keel
    sc = Mt("scute")
    if sc.any():
        onleg = has("legScute")
        root = np.where(onleg[:, None], C(V["legs"]) * 0.8, col * 0.95)
        keel = np.where(onleg[:, None], C(V["legs"]) * 1.12, mix(col, C(V["legs"]), 0.35) * 1.08)
        scol = mix(root, keel, sstep(0.25, 1.0, T["g"])[:, None]) * (0.9 + 0.14 * F["ID"])[:, None]
        col[sc] = scol[sc]
    # ---------------- plumes: root to tip, gold-tipped on a share of them; the tail tuft; the head tuft
    fe = Mt("feather")
    if fe.any():
        r0, r1 = (C(c) for c in V["feather"])
        u = g = T["g"]
        pc = mix(r0[None].repeat(n, 0), r1, sstep(0.25, 1.0, u) * 0.85)
        strand = 0.84 + 0.28 * (0.5 + 0.5 * np.sin(L[:, 0] * 8.0 + F["m3"] * 6.0))
        pc = pc * strand[:, None] * (0.9 + 0.14 * F["ID"])[:, None]
        pk = (pid * 0.6180339887) % 1.0                                          # one draw per plume
        gp = (pk < gamt * 1.2)[:, None] * sstep(0.45, 1.0, u)[:, None]
        pc = mix(pc, gc * (0.8 + 0.25 * F["ID"])[:, None], gp * 0.75)
        if V.get("tuft"):
            parents = np.array([G.BYNAME[nm]["parent"] or "" for nm in names])[pid]
            tf = np.isin(parents, ["tail1", "tail2"])
            t0, t1c = (C(c) for c in V["tuft"])
            pc[tf] = mix(t0[None].repeat(tf.sum(), 0), t1c, sstep(0.3, 1.0, u[tf]) * 0.6) * strand[tf][:, None]
        col[fe] = pc[fe]
    # ---------------- the wing quills: barred vanes, pale tips, a light shaft
    fl = Mt("flight") | Mt("shaft")
    if fl.any():
        d0, d1, d2 = (C(c) for c in V["flight"])
        length = np.array([max(c["d"] for c in G.BYNAME[nm]["cubes"]) for nm in pname[fl]])
        u = np.clip(L[fl, 2] / np.maximum(length, 1.0), 0, 1)
        barring = sstep(0.55, 0.8, 0.5 + 0.5 * np.sin(u * 16.0 + F["m3"][fl] * 2.0))
        vcol = mix(d0[None].repeat(fl.sum(), 0), d1, np.clip(0.4 * F["ID"][fl] + 0.3 * u, 0, 1))
        vcol = mix(vcol, d1, barring * 0.6)                                            # the barring: a wing bar on each quill
        vcol = mix(vcol, d2, sstep(0.82, 0.98, u) * 0.85)
        sh = Mt("shaft")[fl]
        vcol = np.where(sh[:, None], mix(vcol, d2, 0.5), vcol)
        col[fl] = vcol * (0.9 + 0.12 * F["px"][fl])[:, None]
    # ---------------- the beak: horn at the base, the swollen tip and the hook in the hook colour; a grain along it
    bk = Mt("beak")
    if bk.any():
        b0, b1 = (C(c) for c in V["beak"])
        zz = np.where(isp("jaw"), L[:, 2] - 14.0, L[:, 2])
        zz = np.where(has("tooth"), -30.0, zz)
        t = sstep(-33.0, -41.0, zz)                                                     # the horn base, the swollen tip
        bc = mix(b0[None].repeat(n, 0), b1, t)
        bc = bc * (1.0 - 0.2 * (1.0 - sstep(0.8, 2.2, np.abs(zz + 35.25))))[:, None]      # a darker groove where the tip swells
        hook = isp("head") & (L[:, 2] < -43.0) & (L[:, 1] > -5.5)
        bc = np.where(hook[:, None], mix(bc, b1 * 0.82, sstep(-2.0, 7.0, L[:, 1])[:, None]), bc)
        grain = 0.95 + 0.05 * np.sin(L[:, 1] * 2.6 + F["m3"] * 4.0) + 0.06 * (F["px"] - 0.5)
        bc = bc * grain[:, None]
        cere = isp("head") & (zz > -18.0)                                             # the fold where it meets the face
        bc = np.where(cere[:, None], bc * 0.82, bc)
        top = sstep(0.4, 0.95, -N[:, 1])
        bc = bc * (1.0 + 0.08 * top)[:, None]
        edge_cut = (has("tooth") | (isp("head") & (L[:, 1] > -1.0))) & ~hook
        bc = np.where(edge_cut[:, None], mix(bc, C((228, 216, 186)), 0.3), bc)
        col[bk] = bc[bk]
    return col


def paint(T, F, V):
    n = len(T["W"])
    W, N, L, reg, mat, g = T["W"], T["N"], T["L"], T["reg"], T["mat"], T["g"]
    R = lambda r: reg == REGIONS.index(r)
    Mt = lambda m: mat == MATS.index(m)
    glow = np.zeros((n, 4))
    CP, m1, m2, warp = F["CP"], F["m1"], F["m2"], F["warp"]

    # ---------------- skin pattern (sampled per brick -> whole bricks change colour, voxel style)
    ventral = sstep(0.35, 0.95, N[:, 1]) * np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail", "head")])
    # transverse stripes along the body axis (z), bent by noise; vertical on the flanks
    sv = np.sin(CP[:, 2] * 0.36 + warp * 9.0 + np.abs(CP[:, 0]) * 0.05)
    stripe = sstep(0.25, 0.7, sv) * sstep(0.35, 0.6, m2 + 0.15 * sv)
    stripe *= (1 - ventral) * np.where(reg == REGIONS.index("head"), 0.45, 1.0)
    limb = np.isin(reg, [REGIONS.index(r) for r in ("leg", "foot", "arm")])
    stripe = np.where(limb, sstep(0.6, 0.72, m2) * 0.9, stripe)
    if V.get("dorsal_stripes"):          # tiger stripes over the back and tail, fading down the flanks and limbs
        dors = sstep(-0.45, 0.55, -N[:, 1] + 0.25 * m1)
        stripe = np.where(limb, stripe * 0.45, stripe * (0.15 + 0.85 * dors))
    blotch = sstep(0.6, 0.7, m1) * (1 - ventral * 0.8)
    if V.get("spots"):                                   # juvenile: small dark rosette spots instead of bands
        blotch = sstep(0.62, 0.7, F["m2"] if "m2" in F else m2) * (1 - ventral * 0.9)
    base = C(V["base"])[None].repeat(n, 0)
    base = mix(base, C(V["accent"]), blotch * V["blotch_amt"])
    base = mix(base, C(V["stripe"]), np.clip(stripe * V["stripe_amt"], 0, 1))
    base = mix(base, C(V["belly"]), ventral * np.where(reg == REGIONS.index("neck"), 0.35, 0.8))
    if V.get("back"):        # a darker back (and flecks of colour among its scales), fading down the flanks
        dback = sstep(-0.2, 0.75, -N[:, 1] + 0.2 * (m1 - 0.5)) * np.isin(reg, [REGIONS.index(r) for r in ("body", "neck", "tail", "head")])
        dback = np.where(reg == REGIONS.index("head"), dback * 0.7, dback)
        base = mix(base, C(V["back"]), dback * V.get("back_amt", 0.7))
        if V.get("flecks"):
            fc, share = V["flecks"]
            fl = (F["ID"] > 1.0 - share) & (dback > 0.35) & (F["m3"] > 0.35)
            base = np.where(fl[:, None], mix(base, C(fc), 0.85), base)
    if V.get("mask"):        # a dark band from the snout through the eye
        hdm = (reg == REGIONS.index("head")) & (T["part"] == PART_INDEX["head"])
        band = (1 - sstep(1.0, 2.25, np.abs(L[:, 1] - (EYES[0][1] + 0.3 + (L[:, 2] - EYES[0][2]) * -0.08)))) * sstep(-0.1, 0.4, np.abs(N[:, 0]))
        base = np.where((hdm & (band > 0))[:, None], mix(base, C(V["mask"]), band[:, None] * 0.85), base)
    # brick shading: mortar lines, slight dome, per-brick tint
    edge = sstep(0.0, 0.07, F["F2"] - F["F1"])
    tn = F["F1"] / np.maximum(0.5 * (F["F1"] + F["F2"]), 1e-3)
    tint = 0.9 + 0.2 * F["ID"]
    shade = (0.72 + 0.28 * edge) * (0.94 + 0.08 * (1 - tn)) * tint
    skin = base * shade[:, None]
    # dirt toward the ground on lower legs / feet
    dirt = sstep(6, 22, W[:, 1]) * np.isin(reg, [REGIONS.index(r) for r in ("leg", "foot")])
    skin = skin * (1 - 0.25 * dirt)[:, None]
    if V.get("wrinkles"):
        skin = skin * wrinkle_shade(T, F, V.get("wrinkle_amt", 0.42))[:, None]
    # dark ring around the eyes (head-local coordinates)
    hd = R("head") | Mt("lid")
    ring = np.zeros(n)
    for e in EYES:
        de = np.sqrt((((L - e) * np.array([0.8, 1.0, 0.85])) ** 2).sum(1))
        ring = np.maximum(ring, 1 - sstep(2.2, 4.0, de))
    ring *= hd
    skin = mix(skin, C(V["ring"]) * shade[:, None], ring * 0.9)
    lid = Mt("lid"); skin[lid] = mix(skin[lid], C(V["ring"]) * shade[lid][:, None], 0.7)
    if V.get("scars"):
        skin = paint_scars(T, F, skin, shade)
    if V.get("joker"):
        skin = paint_joker(T, F, skin, shade)
    if V.get("gold"):
        skin = paint_gold_stripe(T, F, skin, shade, V)
    if V.get("gloss"):        # glossy scales: a sheen on the crown of each scale, strongest where light falls from above
        crown = (1 - tn) * sstep(-0.2, 0.9, -N[:, 1] * 0.7 + 0.3)
        skin = skin * (0.78 + 0.22 * edge)[:, None] + (crown * 30 * (0.6 + 0.8 * F["ID"]))[:, None] * np.array([0.92, 0.95, 1.06])[None]
    if V.get("glow_stripes"):
        gl = (stripe > 0.6) & (F["px"] < 0.5) & ~limb
        glow[gl, :3] = C(V["stripe"]) * 1.2; glow[gl, 3] = 70
    col = skin
    if TEMP:
        col = mutadon_skin(T, F, V)
    if OVI:
        col = oviraptor_skin(T, F, V, skin)
    if SPINO or SUCHO:
        col = spinosaurus_sail(T, F, V, col)
    if SPINOR:
        col = spinosaurus_sail(T, F, V, col)
    if SUCHO and V.get("feet"):     # Chaos Theory's glossy black feet (and toes)
        fts = np.isin(T["part"], [i for nm, i in PART_INDEX.items() if "Foot" in nm or "Toe" in nm]) & Mt("skin")
        col[fts] = mix(col[fts], C(V["feet"]) * (0.85 + 0.3 * edge[fts])[:, None] * (0.9 + 0.15 * F["ID"][fts])[:, None], 0.88)
    if PTERO or DIMORPH:
        col = pteranodon_skin(T, F, V, col, shade)
    if QUETZ:
        col = quetz_skin(T, F, V, col)
    if DIMORPH:
        col = dimorphodon_skin(T, F, V, col, shade)
    if CERATOPSID:
        col = trike_skin(T, F, V, col)
    if STEGO:
        col = stego_skin(T, F, V, col)
    if MOSA:
        col = mosasaurus_skin(T, F, V, col)
    if DUNK:
        col = dunk_skin(T, F, V, col)
    if GALLI or THERI or HYPSI:     # the keratin beak: horn-coloured at the base, darker and worn smooth at the blunt tip
        bk = Mt("beak")
        b0, b1 = (C(c) for c in V["beak"])
        col[bk] = mix(b0, b1, sstep(-13.0, -19.5, L[bk, 2]) if GALLI else sstep(-13.0, -17.0, L[bk, 2]) if HYPSI else sstep(-10.0, -18.0, L[bk, 2])) * (0.9 + 0.1 * F["ID"][bk])[:, None] * (0.92 + 0.08 * edge[bk])[:, None]
        if V.get("legs"):    # the feathered skins: bare, scaly shins and feet (an ostrich's) in their own colour
            bare = np.isin(T["part"], [i for nm, i in PART_INDEX.items() if any(k in nm for k in ("Shin", "Meta", "Foot", "Toe"))]) \
                & Mt("skin")
            col[bare] = mix(col[bare], C(V["legs"]) * shade[bare][:, None], 0.85)
        if THERI:
            # the body skin reads as a dense pelt: fine hair-like streaks running down the body; the face is bare
            # (the head and jaw in the leg colour, a little paler)
            pelt = Mt("skin") & ~bare & ~np.isin(T["part"], [PART_INDEX[n] for n in ("head", "jaw", "eyelidL", "eyelidR")])
            streak = 0.8 + 0.32 * (0.5 + 0.5 * np.sin(L[:, 0] * 5.5 + L[:, 2] * 1.3 + F["m3"] * 7.0))
            col[pelt] = col[pelt] * streak[pelt][:, None]
            for frag, (p0, _p1) in V.get("plumes", {}).items():     # the pelt under a recoloured patch of plumes too
                patch = pelt & np.isin(T["part"], [i for nm, i in PART_INDEX.items() if frag in nm])
                col[patch] = mix(col[patch], C(p0) * shade[patch][:, None] * streak[patch][:, None], 0.85)
            face = Mt("skin") & np.isin(T["part"], [PART_INDEX[n] for n in ("head", "jaw", "eyelidL", "eyelidR")])
            col[face] = mix(col[face], C(V["legs"]) * 1.08 * shade[face][:, None], 0.8)
    if HADRO:
        col = hadrosaur_skin(T, F, V, col)
    if EDMONTO:
        col = edmonto_skin(T, F, V, col)
    if SAURO:
        col = brachio_skin(T, F, V, col)
    if DIPLO or MAMEN or CAMARA or NIGER or DREAD:
        col = diplo_skin(T, F, V, col)
    if NIGER:
        col = niger_skin(T, F, V, col)
    if DREAD:
        col = dread_skin(T, F, V, col)
    if MAMEN:
        col = mamen_skin(T, F, V, col)
    if ANKYDOC:
        col = diplo_skin(T, F, V, col)
    if APATO:
        col = apato_skin(T, F, V, col)
    if ANKY:
        col = anky_skin(T, F, V, col)
    if SMILO:
        col = smilo_skin(T, F, V, col)
    if DIMETRO:
        col = dimetro_sail(T, F, V, col)

    # ---------------- banded spikes: base -> light shaft -> dark band -> light -> dark tip
    sp = Mt("spike") | Mt("horn")
    gs = g[sp]
    band = np.where(gs < 0.1, 0.25, np.where(gs < 0.55, 0.0, np.where(gs < 0.62, 0.85, np.where(gs < 0.76, 0.05, 1.0))))
    scol = mix(C(V["spike_l"]), C(V["spike_d"]), band) * (0.88 + 0.12 * edge[sp])[:, None] * (0.95 + 0.1 * F["ID"][sp])[:, None]
    col[sp] = scol
    if ANKY:         # the flank spikes: keratin-sheathed bone, the hide colour at the root, a pale worn point
        fs = Mt("spike")
        col[fs] = mix(C(V["osteo"][0]), C(V["spike_l"]), sstep(0.15, 1.0, g[fs])) \
            * (0.88 + 0.12 * edge[fs])[:, None] * (0.94 + 0.1 * F["ID"][fs])[:, None]
    if CARNO or CERATOPSID or STEGO or ANKY:        # the bull horns: pale keratin at the root darkening to the tip, a fine grain along the horn
        hn = Mt("horn")
        grain = 0.9 + 0.12 * (0.5 + 0.5 * np.sin(L[hn, 0] * 5.0 + L[hn, 2] * 4.0 + F["m3"][hn] * 5.0))
        col[hn] = mix(C(V["spike_l"]), C(V["spike_d"]), sstep(0.05, 1.0, g[hn])) * grain[:, None] \
            * (0.88 + 0.12 * edge[hn])[:, None]
    if ALLO:         # the lacrimal horns: keratin, rust-red at the root darkening to the tip, a fine grain along them
        hn = Mt("horn")
        h0, h1 = (C(c) for c in V["horn"])
        grain = 0.9 + 0.12 * (0.5 + 0.5 * np.sin(L[hn, 2] * 4.0 + L[hn, 1] * 3.0 + F["m3"][hn] * 5.0))
        col[hn] = mix(h0, h1, sstep(-11.5, -15.0, L[hn, 1])) * grain[:, None] * (0.88 + 0.12 * edge[hn])[:, None]
        # a warm wash over the face (the film's reddish snout and brow), strongest round the horns and the nose
        fc = Mt("skin") & (T["part"] == PART_INDEX["head"])
        wash = sstep(-6.0, -10.0, L[fc, 1]) * 0.55 + sstep(-30.0, -40.0, L[fc, 2]) * 0.25
        col[fc] = mix(col[fc], C(V["face"]) * shade[fc][:, None], np.clip(wash, 0, 0.7))
    if CERATO:       # the nasal horn and brow hornlets: keratin from the root colour to a darker tip, a fine grain
        hn = Mt("horn")
        h0, h1 = (C(c) for c in V["horn"])
        grain = 0.9 + 0.12 * (0.5 + 0.5 * np.sin(L[hn, 2] * 4.0 + L[hn, 1] * 3.0 + F["m3"][hn] * 5.0))
        col[hn] = mix(h0, h1, sstep(-10.5, -16.5, L[hn, 1])) * grain[:, None] * (0.88 + 0.12 * edge[hn])[:, None]
        # a wash of colour over the head: round the horns and the brow (the whole head on the Camp Cretaceous animal)
        fc = (Mt("skin") | Mt("lid")) & np.isin(T["part"], [PART_INDEX[nm] for nm in ("head", "jaw", "eyelidL", "eyelidR")])
        wash = sstep(-6.0, -10.0, L[fc, 1]) * 0.7 + sstep(-28.0, -36.0, L[fc, 2]) * 0.3
        if V.get("red_head"):
            wash = 0.75 + 0.25 * wash
        col[fc] = mix(col[fc], C(V["face"]) * shade[fc][:, None], np.clip(wash * V.get("face_amt", 0.5), 0, 0.9))
        if V.get("red_head"):     # the red fades down the neck
            nk = Mt("skin") & np.isin(T["part"], [PART_INDEX[nm] for nm in ("neck3", "neck2", "throat")])
            fade = np.where(T["part"][nk] == PART_INDEX["neck3"], 0.55, 0.25)
            col[nk] = mix(col[nk], C(V["face"]) * shade[nk][:, None], fade)
    sb = Mt("spikebase"); col[sb] = C(V["spike_l"]) * shade[sb][:, None]
    # ---------------- the Distortus' dome: smooth, sallow, faintly veined and glossy on top, blending down into
    # the wrinkled hide of the face and the neck
    dm = Mt("dome")
    if dm.any() and not PACHY:
        d0, d1 = V.get("dome", ((170, 158, 120), (128, 116, 82)))
        Ld, Wd = L[dm], W[dm]
        n1 = F["m1"][dm]; n3 = F["m3"][dm]
        flesh = mix(C(d0), C(d1), np.clip(0.2 + 0.7 * n1 + 0.15 * sstep(-14, 4, Ld[:, 1]), 0, 1))
        vein_field = np.abs(np.sin(Wd[:, 0] * 0.8 + n1 * 9.0) * np.sin(Wd[:, 2] * 0.6 + Wd[:, 1] * 0.45 + n3 * 6.0))
        veins = (1.0 - sstep(0.03, 0.12, vein_field)) * sstep(0.45, 0.6, n3)
        flesh = mix(flesh, C((118, 96, 84)), veins * 0.45)
        flush = sstep(-27, -35, Ld[:, 2]) * sstep(-8, 2, Ld[:, 1])                 # pinkish, raw-looking muzzle
        flesh = mix(flesh, C((164, 118, 98)), flush * 0.45)
        gloss = sstep(0.4, 0.95, -N[dm, 1]) * sstep(-2, -16, Ld[:, 1])                # wet sheen on the crown
        flesh = flesh * (0.94 + 0.08 * F["px"][dm])[:, None] + gloss[:, None] * 26
        into_skin = np.clip(sstep(-7, 3, Ld[:, 1]) + sstep(-5, 4, Ld[:, 2]), 0, 1)    # low on the face / at the back
        col[dm] = mix(flesh, col[dm], into_skin * 0.85)
    if PACHY:
        col = pachy_skin(T, F, V, col, shade, edge)
    if MICROCERA:
        col = microceratus_skin(T, F, V, col, shade, edge)
    li = Mt("lip")                    # lipless jaws: the gums are bared in a band along the jaw line
    if li.any():
        jaw_i = PART_INDEX.get("jaw", -1)
        band = np.where(T["part"][li] == jaw_i, L[li, 1] < 1.5, L[li, 1] > 7.5)
        gum = mix(GUM, GUM_DARK, 0.5 + 0.3 * F["m3"][li]) * (0.9 + 0.15 * F["px"][li])[:, None]
        col[li] = np.where(band[:, None], gum, col[li])
    # ---------------- the Dilophosaurus' crests and frill
    cr = Mt("crest")
    if cr.any():
        c_hi, c_lo, c_rim = (C(v) for v in V["crest"])
        gy = g[cr]                                                 # 0 at the root .. 1 at the top edge
        cc = mix(c_lo, c_hi, sstep(0.0, 0.55, gy)) * (0.88 + 0.14 * F["ID"][cr])[:, None]
        ridge = 0.5 + 0.5 * np.sin(L[cr, 2] * 2.2 + F["m3"][cr] * 3.0)      # fine growth ridges along the crest
        cc = cc * (0.9 + 0.12 * ridge)[:, None]
        col[cr] = mix(cc, c_rim, sstep(0.86, 0.97, gy) * 0.8)
    fr = (Mt("frill") | Mt("frillrib")) & (not CERATOPSID) & (not MICROCERA)   # (the Triceratops' / Styracosaurus' shield: trike_skin;
    #                                                                            the Microceratus' little frill: microceratus_skin)
    if fr.any():
        dark, light, spot = (C(v) for v in V["frill"])
        rr = np.abs(L[:, 0]) / 19.0                                # radial position along the slat
        ww = np.abs(L[:, 1])                                       # across the slat
        mem = Mt("frill")
        base_m = mix(dark, light, np.clip(sstep(0.15, 0.85, rr) * 0.8 + 0.2 * F["m3"], 0, 1))
        veins = 1.0 - 0.25 * (1 - sstep(0.04, 0.16, np.abs(np.sin(rr * 18.0 + ww * 2.0))))
        base_m = base_m * veins[:, None]
        eye = (1 - sstep(0.45, 0.75, np.sqrt(((rr - 0.72) * 9.0) ** 2 + (ww * 0.9) ** 2)))   # pale eye-spot near the edge
        pupil = (1 - sstep(0.15, 0.3, np.sqrt(((rr - 0.72) * 9.0) ** 2 + (ww * 0.9) ** 2)))
        base_m = mix(base_m, spot, eye * 0.85)
        base_m = mix(base_m, dark * 0.6, pupil * 0.8)
        base_m = base_m * (1 - 0.35 * sstep(0.9, 1.05, rr))[:, None]          # dark ragged edge
        col[mem] = base_m[mem] * (0.92 + 0.1 * F["px"][mem])[:, None]
        rb = Mt("frillrib")
        r0, r1 = (C(v) for v in V["frillrib"])
        col[rb] = mix(r0, r1, sstep(0.2, 1.05, rr[rb])) * (0.85 + 0.2 * F["ID"][rb])[:, None]
    # ---------------- osteoderm scutes: the skin pattern, a little darker and rougher
    sc = Mt("scute")
    if MOSA:     # the ridge of keeled scutes down the back: darker than the hide, a paler worn keel
        col[sc] = mix(col[sc] * 0.8, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], 0.55 + 0.3 * sstep(0.3, 1.0, g[sc])[:, None])
    elif SAUROPOD or MAMEN:   # the low knobs down the back: the hide, a little paler and worn at the crown
        col[sc] = mix(col[sc] * 0.9, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.3, 1.0, g[sc]) * 0.5)
    elif DIPLO:     # the keratin spines down the midline: the hide at the root, their own colour toward a worn point
        col[sc] = mix(col[sc] * 0.88, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.15, 0.85, g[sc]) * 0.8)
    elif ANKY:     # the osteoderms: dark at the root, a pale keel worn smooth on top; the skull armour plain and dark
        od = sc & (T["part"] != PART_INDEX["head"])
        col[od] = mix(col[od] * 0.7 + C(V["osteo"][0]) * 0.3, C(V["osteo"][1]) * (0.88 + 0.16 * F["ID"][od])[:, None],
                      sstep(0.35, 1.0, g[od])[:, None] * 0.75)
        hs = sc & (T["part"] == PART_INDEX["head"])
        col[hs] = mix(col[hs] * 0.8, C(V["scute"]) * (0.88 + 0.16 * F["ID"][hs])[:, None], 0.55)
    elif CARNO or CERATOPSID or STEGO or HADRO:    # the feature scales / tubercles: the hide at the root, a paler worn point
        if CERATOPSID: sc = sc & ~np.isin(T["part"], [PART_INDEX[nm] for nm in ("shield", "frillWingL", "frillWingR")])
        col[sc] = mix(col[sc] * 0.86, C(V["scute"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.4, 0.95, g[sc]) * 0.4)
    elif VREX:   # knobbly bony scutes: dark at the root, weathered pale grey at the keel
        col[sc] = mix(col[sc] * 0.82, C(V["spike_l"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.25, 0.95, g[sc]) * 0.75)
    elif ALLO:   # the small midline scutes: the hide at the root, a paler worn keel
        col[sc] = mix(col[sc] * 0.85, C(V["spike_l"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.35, 1.0, g[sc]) * 0.5)
    elif HERRERA:  # the faint row of keeled scales: the hide, a little darker, with paler worn keels
        col[sc] = mix(col[sc] * 0.85, C(V["spike_l"]) * (0.9 + 0.15 * F["ID"][sc])[:, None], sstep(0.4, 1.0, g[sc]) * 0.35)
    elif CERATO:  # the osteoderms: the hide at the root, a knobbly, worn top in the scheme's own colour
        col[sc] = mix(col[sc] * 0.82, C(V["scute"]) * (0.88 + 0.18 * F["ID"][sc])[:, None], sstep(0.25, 0.95, g[sc]) * 0.75)
    elif GIGA:   # the bony spikes: darker than the hide at the root (the film's brown wash), horn-coloured at the point
        root = mix(col[sc] * 0.8, C(V["spike_d"]), 0.35)
        col[sc] = mix(root, C(V["spike_l"]) * (0.88 + 0.16 * F["ID"][sc])[:, None], sstep(0.3, 1.0, g[sc]) * 0.7)
    elif not PACHY and not MICROCERA:   # (the Pachycephalosaurus' knobbly scales: pachy_skin; the Microceratus': microceratus_skin)
        col[sc] = col[sc] * (0.72 + 0.12 * F["ID"][sc])[:, None]
    if DREAD and V.get("plates"):   # the titanosaur's osteoderm plates on the flanks: a worn, bony crown in their own colour
        pl = sc & np.isin(T["part"], [i for nm, i in PART_INDEX.items() if nm.startswith("plate")])
        pc, amt = V["plates"]
        col[pl] = mix(col[pl] * 0.86, C(pc) * (0.88 + 0.18 * F["ID"][pl])[:, None], np.minimum(1.0, (0.35 + 0.65 * sstep(0.15, 0.9, g[pl])) * amt * 1.4))
    if ANKYDOC:
        col = ankydoc_skin(T, F, V, col, edge)
    # ---------------- feather tufts: light at the root, darker barred tips, fine filament streaks
    fe = Mt("feather")
    if fe.any():
        f0, f1 = V.get("feather", (V["base"], V["stripe"]))
        bar = sstep(0.5, 0.95, g[fe]) * 0.8 + 0.2 * sstep(0.45, 0.6, np.sin(g[fe] * 19.0))
        strand = 0.82 + 0.3 * (0.5 + 0.5 * np.sin(L[fe, 0] * 9.0 + F["m3"][fe] * 6.0))
        col[fe] = mix(C(f0), C(f1), bar) * strand[:, None] * (0.9 + 0.15 * F["ID"][fe])[:, None]
        if THERI and V.get("plumes"):    # per-part plume colours (the pied skin's black shoulders, arms and thighs...)
            fidx = np.where(fe)[0]
            for frag, (p0, p1) in V["plumes"].items():
                parents = [i for nm, i in PART_INDEX.items() if G.BYNAME[nm]["parent"] and frag in G.BYNAME[nm]["parent"]
                           and G.BYNAME[nm].get("group") == "feather"]
                sel = np.isin(T["part"][fidx], parents)
                if sel.any():
                    k = fidx[sel]
                    col[k] = mix(C(p0), C(p1), bar[sel]) * strand[sel][:, None] * (0.9 + 0.15 * F["ID"][k])[:, None]
    # ---------------- claws: glossy dark keratin with a pale streak
    cl = Mt("claw")
    streak = 0.85 + 0.25 * sstep(0.55, 0.9, 0.5 + 0.5 * np.sin(L[:, 0] * 7 + L[:, 2] * 5))
    col[cl] = mix(C(V["claw1"]), C(V["claw0"]), sstep(0.0, 0.7, g[cl])) * streak[cl][:, None]
    # ---------------- teeth
    tt = Mt("tooth")
    col[tt] = mix(TOOTH0, TOOTH1, sstep(0.0, 0.55, g[tt])) * (0.93 + 0.1 * F["m3"][tt])[:, None]
    gumline = tt & (g < 0.12) & (not DUNK); col[gumline] = mix(col[gumline], GUM, 0.25 if TEMP else 0.6)
    if DUNK:     # the blades and fangs are bone, not enamel: ivory going to the armour's colour at the root
        col[tt] = mix(col[tt], C(V["armour"][0]), 0.25 + 0.4 * (1 - sstep(0.0, 0.6, g[tt])))
    # ---------------- mouth & tongue
    mo = Mt("mouth")
    ridge = 0.8 + 0.2 * np.sin(L[:, 2] * 3.1)
    near_edge = sstep(3.5, 6.0, np.abs(L[:, 0]))
    col[mo] = mix(GUM, GUM_DARK, (0.55 * (1 - near_edge[mo]) + 0.25 * F["m3"][mo])) * ridge[mo][:, None]
    to = Mt("tongue")
    groove = 1 - sstep(0.0, 0.6, np.abs(L[:, 0]))
    col[to] = mix(TONGUE, TONGUE_DARK, groove[to] * 0.6 + 0.25 * F["m3"][to]) * (0.9 + 0.12 * F["px"][to])[:, None]
    no = Mt("nostril"); col[no] = C((34, 26, 26)) * (0.8 + 0.3 * F["px"][no])[:, None]
    if SMILO:        # the cat's nose leather (and the dark paw pads)
        col[no] = C(V["nose"]) * (0.85 + 0.25 * F["px"][no])[:, None]
        pads = np.isin(T["part"], [i for nm, i in PART_INDEX.items() if "Toe" in nm or "Finger" in nm or "Dewclaw" in nm]) \
            & Mt("skin") & (N[:, 1] > 0.5)
        col[pads] = C((54, 44, 42)) * (0.85 + 0.25 * F["px"][pads])[:, None]
    # ---------------- eyes: iris, slit pupil, highlight
    ey = Mt("eye")
    side = ey & np.isin(T["face"], [FACES.index("west"), FACES.index("east")])
    s, t = T["s"], T["t"]
    ex = (s - 1.625) / 1.45; eyv = (t - 1.375) / 1.25
    r = np.sqrt(ex ** 2 + eyv ** 2)
    i0, i1 = C(V["iris"][0]), C(V["iris"][1])
    iris = mix(i0, i1, np.clip(r, 0, 1)) * (0.85 + 0.25 * (0.5 + 0.5 * np.sin(np.arctan2(eyv, ex) * 18)))[:, None]
    pupil = (np.abs(ex) < 0.14 + 0.1 * (1 - np.abs(eyv))) & (np.abs(eyv) < 0.85)
    if DUNK:     # a fish's eye: a big round pupil
        pupil = r < 0.5
    ecol = np.where((r > 1.0)[:, None], C((30, 12, 12)), iris)
    ecol = np.where(pupil[:, None], C((8, 2, 2)), ecol)
    spec = (np.abs(ex + 0.45) < 0.2) & (np.abs(eyv + 0.45) < 0.2)
    ecol = np.where(spec[:, None], C((255, 240, 225)), ecol)
    col[ey] = C((30, 12, 12)); col[side] = ecol[side]
    gl = side & (r <= 1.0) & ~pupil
    # (the eyes() render type adds the colour: a faint eye-shine needs darker colours, not a lower alpha)
    glow[gl, :3] = iris[gl] * (V["eye_glow"] / 255.0 if "eye_glow" in V else 1.0); glow[gl, 3] = V.get("eye_glow", 230)
    if SPINOR and V.get("lux"):
        glow = spinor_lux_glow(T, F, V, glow)

    if MICRO:
        col = microraptor_skin(T, F, V, col)
    if RAPHUS:
        col = raphus_skin(T, F, V, col)
    # ---------------- baked occlusion + grain
    ao = F["ao"]
    if DIST or VREX or INDO or DILO or TEMP or OVI or RAPTOR or BARY or SUCHO or GIGA or SPINO or CARNO or ALLO or CERATO or HERRERA or COMPY or MICRO or GALLI or HYPSI or PACHY or THERI or PTERO or DIMORPH or CERATOPSID or STEGO or MOSA or DUNK or HADRO or SAURO or SAUROPOD or ANKY or MICROCERA or SMILO or DIMETRO:   # the voxel ellipsoids leave thin ledges between slabs: don't let them bake to black lines
        thin = (T["fw"] < 0.6) | (T["fh"] < 0.6)
        ao = np.where(thin | Mt("dome"), np.maximum(ao, np.where(thin, 0.8, 0.45)), ao)
    if RAPHUS:      # (thin plumes and quills: no black ledges baked between them)
        thin = (T["fw"] < 0.6) | (T["fh"] < 0.6)
        ao = np.where(thin, np.maximum(ao, 0.8), ao)
    keep = ey | tt | mo | to | Mt("plate") | (Mt("sail") if DIMETRO else False) | Mt("frill") | Mt("frillrib") | Mt("flight") | Mt("shaft")
    if TEMP or PTERO or DIMORPH:   # the membranes are never in the shade of the body they are baked next to at rest
        ao = np.where(Mt("membrane"), 1.0, ao)
    col = col * np.where(keep, 0.7 + 0.3 * ao, 0.55 + 0.45 * ao)[:, None] * (0.985 + 0.03 * F["px"])[:, None]
    return np.clip(col, 0, 255), glow

def spinor_sail_frac(T):
    """Spinoraptor: height up the sail (0 at the back .. 1 at the top edge) and up the tail fin, per texel - the same
    measure spinosaurus_sail paints by; zero off the sail and the fin."""
    W, L, mat, pid = T["W"], T["L"], T["mat"], T["part"]
    on = (mat == MATS.index("sail")) | (mat == MATS.index("sailrib"))
    names = np.array([p["name"] for p in G.PARTS])
    on_tail = np.char.startswith(names[pid], "tail")
    Zh = W[:, 2] - 8.0
    Yh = W[:, 1] + 21.75
    H = np.array([G.sail_height(z) for z in Zh])
    frac = np.clip((G.sail_root(Zh) + 1.0 - Yh) / np.maximum(H, 1.0), 0, 1)
    half = np.zeros(len(W))
    for i, h in enumerate(G.TAIL_H):
        half = np.where(names[pid] == f"tail{i + 1}", h / 2.0, half)
    frac = np.where(on_tail, np.clip((-L[:, 1] - half) / 3.0, 0, 1), frac)
    return np.where(on, frac, 0.0), on, on_tail

def spinor_stripe_dist(T):
    """Distance (in band widths) of each texel from the STRIPE polyline (mirrored to both flanks)."""
    W = T["W"]
    pts = np.array([wpt(pn, lp) for pn, lp in G.STRIPE])
    P = np.stack([np.abs(W[:, 0]), W[:, 1], W[:, 2]], 1)
    ws = np.array(getattr(G, "STRIPE_W", [1.0] * len(pts)), float)
    dist = np.full(len(W), 99.0)
    for i, (a, b) in enumerate(zip(pts[:-1], pts[1:])):
        ab = b - a
        t = np.clip(((P - a) @ ab) / max(1e-6, ab @ ab), 0, 1)
        d = np.linalg.norm(P - (a + t[:, None] * ab[None]), axis=1)
        dist = np.minimum(dist, d / (ws[i] + (ws[i + 1] - ws[i]) * t))
    return dist

def spinor_lux_glow(T, F, V, glow):
    """The Lux skin's bioluminescence (Evolution 2's glowing hybrids), into the glow texture (the renderer fades it in
    at night): the band along the flank, a row of spots along the sail's top edge and the spine tips, the tail fin's
    edge, and a line of dots over the brow and down the snout."""
    out = glow.copy()
    lux = C(V["lux"])
    N, L = T["N"], T["L"]
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    side = sstep(0.15, 0.5, np.abs(N[:, 0]))
    dist = spinor_stripe_dist(T)
    width = (1.55 + 0.9 * (F["m1"] - 0.5)) * V.get("band_width", 1.0)
    core = (1 - sstep(width * 0.3, width * 0.6, dist + 0.4 * (F["m2"] - 0.5))) * side * skinish
    dots = (dist < width * 1.6) & (dist > width * 0.75) & (F["ID"] > 0.86) & skinish & (side > 0.3)
    a = np.maximum(core * 210.0, dots * 170.0)
    frac, on, on_tail = spinor_sail_frac(T)
    sr = T["mat"] == MATS.index("sailrib")
    edge = on & ~on_tail & (frac > 0.72) & ((F["ID"] > 0.55) | sr)
    fin = on & on_tail & (frac > 0.55) & (F["ID"] > 0.45)
    a = np.where(edge, np.maximum(a, 200.0 * sstep(0.72, 0.95, frac)), a)
    a = np.where(fin, np.maximum(a, 150.0), a)
    hd = (T["part"] == PART_INDEX["head"]) & skinish
    brow = hd & (np.abs(np.abs(L[:, 0]) - 2.25) < 0.6) & (L[:, 1] < -4.5) & (L[:, 2] > -30.0) & (L[:, 2] < -6.0) \
        & (np.mod(L[:, 2], 2.5) < 1.0)
    a = np.where(brow, np.maximum(a, 190.0), a)
    lit = a > 1.0
    col = lux[None] * (0.75 + 0.3 * F["ID"])[:, None]
    # (the eyes() render type adds the colour, its alpha unused: the strength is in the colour; the alpha stays at the
    # level of painted markings - it only sets how strongly the pictures in the docs show it)
    keep = out[:, 3] > 0
    put = lit & ~keep
    out[put, :3] = np.clip(col[put] * np.minimum(1.0, a[put] / 210.0)[:, None], 0, 255)
    out[put, 3] = np.minimum(100.0, a[put] * 100.0 / 210.0)
    return out

def spinor_flush(T, F, V):
    """The sail display overlay (<variant>_flush.png, drawn translucent over the hide while it shows its sail): blood
    flushing the sail's skin (the Lux skin: a bright cyan pulse), strongest toward the top edge and in the veins, the
    spines only faintly; the tail fin a little."""
    frac, on, on_tail = spinor_sail_frac(T)
    out = np.zeros((len(T["L"]), 4))
    if not on.any():
        return out
    fl = C(V.get("flush", (236, 96, 40)))
    vein = 1 - sstep(0.03, 0.14, np.abs(np.sin(frac * 24.0 + F["m3"] * 5.0)))
    c = fl[None] * (0.85 + 0.2 * F["ID"])[:, None]
    c = mix(c, fl * 0.7, np.clip(vein * 0.5, 0, 1))
    out[on, :3] = c[on]
    a = 255.0 * sstep(0.05, 0.45, frac) * (0.7 + 0.3 * np.clip(vein + sstep(0.85, 1.0, frac), 0, 1))
    a = np.where(T["mat"] == MATS.index("sailrib"), a * 0.4, a)
    a = np.where(on_tail, a * 0.6, a)
    out[on, 3] = a[on]
    return np.clip(out, 0, 255)

def paint_gold_stripe(T, F, skin, shade, V):
    """The Indoraptor's broken golden stripe: within reach of the STRIPE polyline (left side; |x| for the right),
    on side-facing skin, frayed and broken by noise, with loose gold flecks around it."""
    W, N = T["W"], T["N"]
    pts = np.array([wpt(pn, lp) for pn, lp in G.STRIPE])
    P = np.stack([np.abs(W[:, 0]), W[:, 1], W[:, 2]], 1)
    ws = np.array(getattr(G, "STRIPE_W", [1.0] * len(pts)), float)
    dist = np.full(len(W), 99.0)
    for i, (a, b) in enumerate(zip(pts[:-1], pts[1:])):
        ab = b - a
        t = np.clip(((P - a) @ ab) / max(1e-6, ab @ ab), 0, 1)
        d = np.linalg.norm(P - (a + t[:, None] * ab[None]), axis=1)
        d = d / (ws[i] + (ws[i + 1] - ws[i]) * t)              # normalised by the band's width there
        dist = np.minimum(dist, d)
    side = sstep(0.15, 0.5, np.abs(N[:, 0]))
    skinish = np.isin(T["mat"], [MATS.index("skin"), MATS.index("lip")])
    wob = 0.8 * (F["m2"] - 0.5) + 0.6 * (F["warp"] - 0.5)
    width = 1.55 + 0.9 * (F["m1"] - 0.5)
    width = width * V.get("band_width", 1.0)
    core = (1 - sstep(width * 0.55, width, dist + wob)) * side * skinish
    broken = sstep(0.3, 0.45, F["m3"] + 0.25 * F["ID"])                 # gaps along the band
    if V.get("solid_band"): broken = np.ones_like(broken)                # an unbroken band (the Velociraptor's Slate / Ember)
    band = core * (0.35 + 0.65 * broken)
    flecks = (dist < 3.4) & (F["ID"] > 0.82) & skinish & (side > 0.3)    # loose gold scales round the band
    g0, g1, g2 = (C(c) for c in V["gold"])
    gold = mix(g0, g1, F["ID"]) * shade[:, None]
    gold = mix(gold, g2 * shade[:, None], sstep(0.55, 1.0, dist / np.maximum(width, 0.5)) * 0.6)
    out = mix(skin, gold, np.clip(band, 0, 1))
    out = np.where(flecks[:, None], mix(out, gold, 0.75), out)
    return out

def paint_scars(T, F, skin, shade):
    """Bite-marked: healed tooth-rake scars (pale pink-grey ridges with dark edges) on the neck, flanks, snout and
    tail. Each bite is a set of parallel rakes drawn in a plane and projected through the body along its normal axis."""
    W = T["W"]
    reg = T["reg"]
    scar = np.zeros(len(W))
    X, Y, _ = np.eye(3)
    # centre (world model space), rake direction, projection axis, rake length, count, both sides?
    bites = [((0, -33, -50), (0.15, 1.0, 0.45), X, 13, 4, False),      # neck, left side
             ((0, -30, -45), (-0.2, 1.0, -0.5), X, 10, 3, True),       # neck, right side
             ((0, -26, -20), (0.0, 1.0, 0.7), X, 16, 4, False),        # flank
             ((0, -22, -4), (0.15, 0.9, -0.6), X, 13, 3, True),        # rear flank
             ((0, -43, -80), (0.0, 0.5, 1.0), X, 8, 3, False),         # snout
             ((0, -23, 40), (0.0, 1.0, 0.35), X, 9, 3, False),         # tail
             ((0, -48, -66), (1.0, 0.0, 0.5), Y, 9, 3, False)]         # top of the skull
    for c, d, nrm, ln, cnt, right in bites:
        c = np.array(c, float); d = np.array(d, float)
        d = d - (d @ nrm) * nrm; d /= np.linalg.norm(d)
        side = np.cross(d, nrm); side /= np.linalg.norm(side)
        rel = W - c
        along = rel @ d
        across = rel @ side
        facing = (T["N"] @ nrm) * (1 if not right else -1)
        if nrm is X:
            onside = (W[:, 0] > 0) if not right else (W[:, 0] < 0)
        else:
            onside = W[:, 1] < c[1] + 6
        for k in range(cnt):
            off = (k - (cnt - 1) / 2) * 2.4
            wob = 0.35 * np.sin(along * 0.7 + k * 1.7)
            line = 1 - sstep(0.3, 0.75, np.abs(across - off - wob))
            taper = 1 - sstep(ln * 0.3 - k * 0.4, ln * 0.5, np.abs(along + k * 0.6))
            scar = np.maximum(scar, line * taper * onside * (np.abs(facing) > 0.2))
    scar *= ~np.isin(reg, [REGIONS.index(r) for r in ("tooth", "claw", "spike", "quill")])
    edge = np.clip(scar * (1 - scar) * 4, 0, 1)
    out = mix(skin, C((182, 142, 132)) * shade[:, None], sstep(0.5, 0.85, scar) * 0.9)
    return mix(out, C((40, 24, 20)) * shade[:, None], edge * 0.6)

def paint_joker(T, F, skin, shade):
    """The Dominion Giganotosaurus' battle scars down its face (the director wanted Jack Nicholson's Joker): rakes
    from the brow down across the snout, and a scar from the corner of the mouth back up the cheek, where the torn lip
    shows the gum. Head-local (z, y) segments, painted on both sides of the head."""
    L, pid = T["L"], T["part"]
    on = (pid == PART_INDEX.get("head", -1)) & np.isin(T["face"], [FACES.index("west"), FACES.index("east")])
    on &= T["mat"] == MATS.index("skin")
    segs = [((-31.5, -7.5), (-27.0, 2.25), 0.5), ((-28.5, -7.75), (-24.25, 1.75), 0.45),
            ((-34.0, -6.5), (-31.0, 0.5), 0.35), ((-23.0, 2.5), (-13.0, -2.25), 0.55)]
    P = np.stack([L[:, 2], L[:, 1]], 1)
    scar = np.zeros(len(L)); gum = np.zeros(len(L))
    for a, b, wd in segs:
        a, b = np.array(a), np.array(b)
        ab = b - a
        t = np.clip(((P - a) @ ab) / (ab @ ab), 0, 1)
        d = np.linalg.norm(P - (a + t[:, None] * ab[None]), axis=1) + 0.25 * np.sin(t * 9.0 + L[:, 0])
        line = (1 - sstep(wd * 0.5, wd, d)) * on
        scar = np.maximum(scar, line)
        gum = np.maximum(gum, line * sstep(-0.5, 1.75, L[:, 1]))     # near the lip: torn open to the gum
    edge = np.clip(scar * (1 - scar) * 4, 0, 1)
    out = mix(skin, C((176, 136, 124)) * shade[:, None], sstep(0.5, 0.85, scar) * 0.9)
    out = mix(out, GUM * shade[:, None], gum * 0.85)
    return mix(out, C((40, 24, 20)) * shade[:, None], edge * 0.6)

def to_images(T, col, glow):
    img = np.zeros((TEX_H * RES, TEX_W * RES, 4), np.uint8)
    gim = np.zeros_like(img)
    img[T["py"], T["px"], :3] = col.astype(np.uint8); img[T["py"], T["px"], 3] = 255
    gm = glow[:, 3] > 0
    gim[T["py"][gm], T["px"][gm]] = glow[gm].astype(np.uint8)
    return Image.fromarray(img, "RGBA"), Image.fromarray(gim, "RGBA")

# ------------------------------------------------------------------ z-buffer preview renderer
def render(tex, glow, path, yaw=-0.7, pitch=0.18, size=1400, pose=None, only=None, bg=(214, 216, 220), margin=40, fit=None, ground=False):
    Mp = world_mats(pose) if pose else M
    TX = np.asarray(tex.convert("RGB"), float); GL = np.asarray(glow.convert("RGBA"), float) if glow is not None else None
    cy, sy, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    V = np.array([[1, 0, 0], [0, cp, -sp], [0, sp, cp]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    light = np.array([-0.35, -0.85, -0.4]); light /= np.linalg.norm(light)
    fill = np.array([0.6, -0.2, 0.7]); fill /= np.linalg.norm(fill)
    faces = []
    for c in CUBES:
        if only and c["part"] not in only: continue
        Mw = Mp[c["part"]]
        for f in FACES:
            u0, v0, fw, fh, O, ds, dt, n = face_geom(c, f)
            Nw = Mw[:3, :3] @ np.array(n, float)
            Nc = V @ Nw
            if Nc[2] > -1e-4: continue
            Ow = Mw[:3, :3] @ np.array(O, float) + Mw[:3, 3]
            Sw = Mw[:3, :3] @ (np.array(ds, float) * fw); Tw = Mw[:3, :3] @ (np.array(dt, float) * fh)
            lam = 0.55 + 0.45 * max(0, -float(Nw @ light)) + 0.18 * max(0, -float(Nw @ fill))
            faces.append((V @ Ow, V @ Sw, V @ Tw, u0, v0, fw, fh, lam))
    pts = np.array([f[0] for f in faces] + [f[0] + f[1] + f[2] for f in faces] + [f[0] + f[1] for f in faces] + [f[0] + f[2] for f in faces])
    mn, mx = pts[:, :2].min(0), pts[:, :2].max(0)
    if fit is None:
        sc = (size - 2 * margin) / max(mx - mn)
        off = (size - (mx - mn) * sc) / 2 - mn * sc
    else:
        sc, off = fit
    img = np.zeros((size, size, 3)); img[:] = bg
    zb = np.full((size, size), np.inf)
    for O, S, Tv, u0, v0, fw, fh, lam in faces:
        o = O[:2] * sc + off; s2 = S[:2] * sc; t2 = Tv[:2] * sc
        quad = np.array([o, o + s2, o + s2 + t2, o + t2])
        x0, y0 = np.floor(quad.min(0)).astype(int); x1, y1 = np.ceil(quad.max(0)).astype(int)
        x0, y0 = max(x0, 0), max(y0, 0); x1, y1 = min(x1, size - 1), min(y1, size - 1)
        if x1 < x0 or y1 < y0: continue
        A = np.array([[s2[0], t2[0]], [s2[1], t2[1]]])
        if abs(np.linalg.det(A)) < 1e-9: continue
        Ai = np.linalg.inv(A)
        gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
        dx, dy = gx - o[0], gy - o[1]
        a = Ai[0, 0] * dx + Ai[0, 1] * dy; b = Ai[1, 0] * dx + Ai[1, 1] * dy
        ins = (a >= 0) & (a <= 1) & (b >= 0) & (b <= 1)
        if not ins.any(): continue
        a, b = a[ins], b[ins]; X = gx[ins].astype(int); Y = gy[ins].astype(int)
        z = O[2] + a * S[2] + b * Tv[2]
        nearer = z < zb[Y, X]
        if not nearer.any(): continue
        X, Y, z, a, b = X[nearer], Y[nearer], z[nearer], a[nearer], b[nearer]
        tu = np.clip(((u0 + a * fw) * RES).astype(int), 0, TX.shape[1] - 1)
        tv = np.clip(((v0 + b * fh) * RES).astype(int), 0, TX.shape[0] - 1)
        cc = TX[tv, tu] * lam
        if GL is not None:
            ga = GL[tv, tu, 3:4] / 255.0
            cc = cc * (1 - ga) + GL[tv, tu, :3] * ga
        zb[Y, X] = z; img[Y, X] = np.clip(cc, 0, 255)
    out = Image.fromarray(img.astype(np.uint8))
    if ground:
        gy = int((V @ np.array([0.0, 24.0, 0.0]))[1] * sc + off[1])
        ImageDraw.Draw(out).line([(0, gy), (size, gy)], fill=(90, 140, 70), width=3)
    out.save(path)
    return (sc, off)

# ------------------------------------------------------------------ main
if __name__ == "__main__":
    report()
    only = sys.argv[2].split(",") if len(sys.argv) > 2 and sys.argv[2] else list(VARIANTS)
    t0 = time.time()
    T = gen_texels(); print("texels:", len(T["W"]))
    F = compute_fields(T)
    pickle.dump(dict(parts=G.PARTS, tex=(TEX_W, TEX_H), res=RES, rig=getattr(G, "RIG", None)), open(f"{OUT}/parts.pkl", "wb"))
    for vn in only:
        col, glow = paint(T, F, VARIANTS[vn])
        im, gl = to_images(T, col, glow)
        im.save(f"{OUT}/{vn}.png"); gl.save(f"{OUT}/{vn}_glow.png")
        if STEGO:        # the plates' flush overlay, and a preview of the alarmed animal with it composited on
            _, fl = to_images(T, col, stego_flush(T, F, VARIANTS[vn]))
            fl.save(f"{OUT}/{vn}_flush.png")
            render(Image.alpha_composite(im, fl), gl, f"{OUT}/preview_{vn}_flushed.png", yaw=0.9)
        if DIMETRO:      # the sail's warm flush overlay (basking), and a preview with it composited on
            _, fl = to_images(T, col, dimetro_flush(T, F, VARIANTS[vn]))
            fl.save(f"{OUT}/{vn}_flush.png")
            render(Image.alpha_composite(im, fl), gl, f"{OUT}/preview_{vn}_flushed.png", yaw=0.9)
        if SPINOR:       # the sail display's flush overlay, and a preview with it composited on
            _, fl = to_images(T, col, spinor_flush(T, F, VARIANTS[vn]))
            fl.save(f"{OUT}/{vn}_flush.png")
            render(Image.alpha_composite(im, fl), gl, f"{OUT}/preview_{vn}_flushed.png", yaw=0.9)
        if CORY or EDMONTO:     # the breeding male's crest (comb) display overlay, and a preview with it composited on
            _, dp = to_images(T, col, helmet_display(T, F, VARIANTS[vn]))
            dp.save(f"{OUT}/{vn}_display.png")
            render(Image.alpha_composite(im, dp), gl, f"{OUT}/preview_{vn}_display.png", yaw=0.9)
        if EDMONTO and vn == only[0]:   # the healed tail-bite scars (the same for every skin), and a preview
            _, sc = to_images(T, col, edmonto_scars(T, F))
            sc.save(f"{OUT}/scars.png")
            render(Image.alpha_composite(im, sc), gl, f"{OUT}/preview_scars.png", yaw=2.3, pitch=0.5)
        skip_feathers = None if VARIANTS[vn].get("feather") else [p["name"] for p in G.PARTS if p.get("group") != "feather"]
        render(im, gl, f"{OUT}/preview_{vn}.png", only=skip_feathers)
        print("painted", vn, "%.1fs" % (time.time() - t0))
