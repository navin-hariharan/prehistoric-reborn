"""Paints the chromatophore CAMOUFLAGE skin (camouflage.png) on the same UV layout as the variant skins.

usage: python camo.py OUTDIR
(the Carnotaurus: PR_GEOM=geometry_carnotaurus PR_CAMO_BASE=out_carno/toro.png python camo.py out_carno)

What it paints, in model space (so the pattern runs continuously across every cube, like real skin):
  * a dense layer of overlapping leaf shapes (cellular noise, each cell an elongated leaf with a dark gap around it),
    each leaf a slightly different value / hue (fresh, sun-lit, yellowed, a few brown dead leaves and twigs)
  * large dappled light / shade patches (sun through a canopy)
  * the scale relief of the normal skin (brick mortar lines) and the baked ambient occlusion, so the animal still
    reads as a body of scales - but no stripes, no variant colours
  * near-neutral colours: in game the texture is MULTIPLIED by the colour of whatever surrounds the animal (foliage,
    bark, stone...), sampled live, so one texture fits jungle, forest, desert walls or snow
  * teeth, eyes, mouth, tongue, nostrils and claws are left transparent: the normal skin shows there (in the film the
    teeth and eyes give it away)
"""
import sys, os, time
import numpy as np
from PIL import Image

OUT = sys.argv[1] if len(sys.argv) > 1 else "out"
sys.argv = [sys.argv[0], OUT]                 # build.py reads OUT from argv
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import build as B

def leaves(W, N, seed=0, scale=1.5):
    """Overlapping leaves: per-cell value + hue, leaf-shaped falloff, dark gaps between leaves."""
    # stretch space so the cells (leaves) come out elongated and differently oriented per region of the body
    ang = B.chunked(lambda P: B.fbm(P, 2, seed + 40), W * 0.05) * np.pi * 2.0
    ca, sa = np.cos(ang), np.sin(ang)
    P = W.copy()
    P[:, 0] = W[:, 0] * ca - W[:, 2] * sa
    P[:, 2] = W[:, 0] * sa + W[:, 2] * ca
    P[:, 1] *= 1.6                                         # leaves longer than wide
    F1, F2, ID = B.chunked(lambda Q: B.cellular(Q, seed), P / scale)
    edge = B.sstep(0.02, 0.16, F2 - F1)                    # 0 at the gap between two leaves
    body = 1.0 - B.sstep(0.35, 0.85, F1)                   # bright in the leaf centre
    vein = 1.0 - 0.18 * (1.0 - B.sstep(0.0, 0.06, np.abs(F2 - F1 - 0.35)))
    return F1, F2, ID, edge, body, vein

def paint_camo(T, F):
    t0 = time.time()
    n = len(T["W"])
    W, N, mat = T["W"], T["N"], T["mat"]
    Mt = lambda m: mat == B.MATS.index(m)

    # two leaf layers (big + small) so it reads as dense foliage, not a regular grid
    _, _, id1, e1, b1, v1 = leaves(W, N, 11, 1.7)
    _, _, id2, e2, b2, v2 = leaves(W + 31.7, N, 23, 0.95)
    top = id2 > 0.45                                       # small leaves cover about half of the big ones
    ID = np.where(top, id2, id1)
    edge = np.where(top, e2, e1 * 0.9 + 0.1)
    body = np.where(top, b2, b1)
    vein = np.where(top, v2, v1)

    # value per leaf: 0.55 .. 1.0, gaps dark
    val = (0.55 + 0.45 * ID) * (0.78 + 0.22 * body) * vein
    val = val * (0.28 + 0.72 * edge)

    # hue per leaf (multipliers around 1 - the in-game surroundings colour supplies the actual colour)
    h = B.hash3((ID * 1e6).astype(np.int64), np.zeros(n, np.int64), np.zeros(n, np.int64), 77)
    fresh = np.array([0.92, 1.0, 0.86])
    sunlit = np.array([1.05, 1.06, 0.80])
    blue = np.array([0.84, 0.98, 1.0])
    dead = np.array([1.18, 0.92, 0.62])
    hue = np.where((h < 0.55)[:, None], fresh, np.where((h < 0.78)[:, None], sunlit, np.where((h < 0.93)[:, None], blue, dead)))
    col = hue * val[:, None]

    # twigs / vines: thin dark-brown streaks
    tw = B.chunked(lambda P: B.fbm(P, 3, 91), W * np.array([0.09, 0.32, 0.09]))
    twig = 1.0 - B.sstep(0.0, 0.035, np.abs(tw - 0.5))
    col = B.mix(col, np.array([0.55, 0.42, 0.30]), twig * 0.75)

    # dappled canopy light: big soft patches of light and shade
    dap = B.chunked(lambda P: B.fbm(P, 3, 57), W * 0.045)
    col *= (0.72 + 0.55 * B.sstep(0.35, 0.7, dap))[:, None]

    # keep the scales: mortar lines of the normal skin + its baked occlusion
    scale_edge = B.sstep(0.0, 0.07, F["F2"] - F["F1"])
    col *= (0.82 + 0.18 * scale_edge)[:, None]
    col *= (0.5 + 0.5 * F["ao"])[:, None]

    rgb = np.clip(col * 330.0, 0, 255)                   # mean about 0.47, like a vanilla leaves texture
    alpha = np.full(n, 255.0)
    for m in ("tooth", "eye", "mouth", "tongue", "nostril", "claw"):
        alpha[Mt(m)] = 0.0
    print("  camo paint %.1fs" % (time.time() - t0))
    return rgb, alpha

if __name__ == "__main__":
    t0 = time.time()
    T = B.gen_texels(); print("texels:", len(T["W"]))
    F = B.compute_fields(T)
    rgb, alpha = paint_camo(T, F)
    img = np.zeros((B.TEX_H * B.RES, B.TEX_W * B.RES, 4), np.uint8)
    img[T["py"], T["px"], :3] = rgb.astype(np.uint8)
    img[T["py"], T["px"], 3] = alpha.astype(np.uint8)
    B.texscale.ship(Image.fromarray(img, "RGBA"), B.RES, True).save(f"{OUT}/camouflage.png")   # (shipped size, as the skins)
    # previews: the camo skin tinted like jungle foliage, over the normal skin (teeth / eyes show through)
    # (another creature on its own UV layout: PR_CAMO_BASE=path/to/one/of/its/skins.png)
    base = Image.open(os.environ.get("PR_CAMO_BASE") or os.path.join(os.path.dirname(os.path.abspath(__file__)),
                      "../../src/main/resources/assets/prehistoricreborn/textures/entity/indominus_rex/classic_white.png")).convert("RGBA")
    for name, tint in (("jungle", (0x30, 0xBB, 0x0B)), ("forest", (0x59, 0xAE, 0x30)), ("stone", (0x8a, 0x8a, 0x8a))):
        cam = np.asarray(Image.open(f"{OUT}/camouflage.png")).astype(float)
        bas = np.asarray(base).astype(float)
        tinted = cam[..., :3] * (np.array(tint) / 255.0)
        a = cam[..., 3:4] / 255.0
        out = bas.copy()
        out[..., :3] = bas[..., :3] * (1 - a) + tinted * a
        im = Image.fromarray(np.clip(out, 0, 255).astype(np.uint8), "RGBA")
        glow = Image.new("RGBA", im.size)
        B.render(im, glow, f"{OUT}/preview_camo_{name}.png", bg=(40, 56, 30) if name != "stone" else (120, 120, 120))
    print("done %.1fs" % (time.time() - t0))
