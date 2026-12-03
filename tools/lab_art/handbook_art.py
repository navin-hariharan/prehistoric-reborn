"""Textures of the Paleontologist's Handbook item (models/item/paleontologists_handbook.json, built in items3d.py).

The book is the user's own pixel-art reference, ref/handbook_reference.png (a 3/4 view of the book): its cover, spine,
bands, page edges and board edges are taken straight from it - each face is unwarped out of the picture with a
perspective (homography) transform, box-filtered down to the face's texel size and quantized to a small palette
(opaque, at most 48 colours, so tools/release/optimize_textures.py keeps it exact). The cover carries the whole look:
the raised T. rex skeleton and footprint, the orange border, the moss and the corner caps. The few parts the picture
can't give (the ribbon and the moss hanging over the tail) are painted here.

    python3 tools/lab_art/handbook_art.py [sheet.png]     # every texture side by side, for a look
"""
import os
import random

import numpy as np
from PIL import Image, ImageEnhance

S = 64
REF = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'ref', 'handbook_reference.png')
MOSS = [(46, 72, 8), (78, 112, 14), (112, 150, 22), (146, 182, 36), (186, 212, 70)]
RED = [(70, 12, 10), (116, 22, 16), (160, 36, 24), (196, 58, 36), (220, 92, 60)]

# the faces in the reference (1536 x 1024), corners in order: the texture's top-left, top-right, bottom-right,
# bottom-left (texture u runs spine -> fore-edge on the cover, along the book on the spine and the page edge)
COVER_QUAD = [(322, 88), (1083, 6), (1310, 662), (548, 800)]       # x: spine -> fore-edge, y: head -> tail
SPINE_QUAD = [(205, 115), (322, 88), (470, 830), (335, 860)]       # x: outside -> cover, y: head -> tail
PAGES_QUAD = [(462, 812), (1226, 718), (1236, 838), (472, 935)]    # x: spine -> fore-edge, y: cover -> back board
_ref = None


def reference():
    global _ref
    if _ref is None:
        _ref = Image.open(REF).convert('RGB')
    return _ref


def homography(dst, src):
    """PIL PERSPECTIVE coefficients mapping output points dst to input points src."""
    a, b = [], []
    for (x, y), (u, v) in zip(dst, src):
        a.append([x, y, 1, 0, 0, 0, -u * x, -u * y])
        b.append(u)
        a.append([0, 0, 0, x, y, 1, -v * x, -v * y])
        b.append(v)
    return np.linalg.solve(np.array(a, float), np.array(b, float)).tolist()


def unwarp(quad, w, h):
    """The quadrilateral `quad` of the reference, flattened to a w x h image."""
    return reference().transform((w, h), Image.PERSPECTIVE, homography([(0, 0), (w, 0), (w, h), (0, h)], quad),
                                 Image.BICUBIC)


def finish(img, size=(S, S), colours=48):
    """Box-filter down to the texture size and quantize to a small opaque palette."""
    img = img.resize(size, Image.BOX)
    q = img.quantize(colours, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
    return q.convert('RGBA')


def cover():
    """The front cover, the whole face: border, relief, moss and corner caps (uv 0..16 over the cover)."""
    img = unwarp(COVER_QUAD, 512, 512)
    img = ImageEnhance.Contrast(ImageEnhance.Color(img).enhance(1.12)).enhance(1.12)   # box-filtering softens it
    return finish(img)


def spine_strip():
    """The visible spine turned so the book's length runs left to right (head on the left, the cover's side at the
    top, the middle of the spine at the bottom): 512 x 76."""
    return unwarp(SPINE_QUAD, 128, 512).crop((52, 0, 128, 512)).transpose(Image.Transpose.ROTATE_90)


# where the two bands sit along the spine strip (fractions of its length, head = 0)
BANDS = ((0.165, 0.29), (0.665, 0.815))


def leather():
    """The spine: the reference's spine strip with its bands painted out (the bands are their own raised elements),
    along the book (u) by round the spine (v)."""
    strip = spine_strip()
    w = strip.width
    plain = strip.crop((int(w * 0.36), 0, int(w * 0.6), strip.height))            # a stretch between the bands
    out = strip.copy()
    for a, b in BANDS:
        x0, x1 = int(w * a) - 6, int(w * b) + 6
        out.paste(plain.resize((x1 - x0, strip.height)), (x0, 0))
    return finish(out)


def band():
    """The orange leather of the bands, cut from the reference's spine bands."""
    strip = spine_strip()
    w = strip.width
    a, b = BANDS[0]
    return finish(strip.crop((int(w * a) + 4, 0, int(w * b) - 4, strip.height)), colours=24)


def board_edge():
    """The boards' edges: the plain leather of the spine, darker and smaller in grain."""
    strip = spine_strip()
    w = strip.width
    return finish(strip.crop((int(w * 0.36), 10, int(w * 0.6), strip.height - 10)), colours=24)


def pages():
    """The page edges: the reference's page block, the ribbon and moss masked out by the clean part of it."""
    block = unwarp(PAGES_QUAD, 512, 96).crop((0, 22, 512, 92))
    clean = block.crop((200, 0, 500, block.height))
    out = Image.new('RGB', (512, block.height))
    out.paste(clean, (0, 0))
    out.paste(clean.crop((0, 0, 212, block.height)), (300, 0))
    out = out.point(lambda v: min(255, int(v * 1.18)))       # it faces away from the GUI's lights: lift it back
    return finish(out, colours=24)


def new(fill=(0, 0, 0, 0)):
    return Image.new('RGBA', (S, S), fill)


def ribbon():
    """The bookmark: red silk with a light sheen down one side; the bottom 8 rows are the forked end (cut out)."""
    img = new()
    px = img.load()
    for y in range(S):
        for x in range(S):
            k = 2 if x % 8 < 5 else 1
            if x % 8 == 1:
                k = 3
            if y % 9 == 4 and x % 8 < 5:
                k = 3
            px[x, y] = RED[k] + (255,)
    # fork: the hanging piece uses v 14..16 (rows 56..63) for its end: a notch in the middle of every 8-px strip
    for y in range(56, 64):
        for x in range(S):
            c = x % 8
            depth = y - 56
            if 3 - depth // 3 <= c <= 4 + depth // 3 and depth >= 2:
                px[x, y] = (0, 0, 0, 0)
    return img


def moss_hanging():
    """A sprig hanging over an edge, on a thin plate: leaves at the top, a strand and a leaf below (alpha cut)."""
    img = new()
    px = img.load()
    rng = random.Random(61)
    shape = [   # 16 x 16, scaled x4 onto the sheet
        "..#.##.###.#.##.",
        ".##############.",
        "################",
        ".####.####.####.",
        "..##...##...##..",
        "..#....##....#..",
        "..#.....#....#..",
        "........#.......",
        ".......##.......",
        ".......#........",
        "......###.......",
        ".......#........",
        "................",
        "................",
        "................",
        "................",
    ]
    for y, row in enumerate(shape):
        for x, ch in enumerate(row):
            if ch == '#':
                below = y + 1 < 16 and shape[y + 1][x] == '#'
                above = y > 0 and shape[y - 1][x] == '#'
                for yy in range(4):
                    for xx in range(4):
                        k = 3 if not above and yy < 2 else 1 if not below and yy > 1 else 2
                        if rng.random() < 0.2:
                            k += rng.choice((-1, 1))
                        px[x * 4 + xx, y * 4 + yy] = MOSS[max(0, min(4, k))] + (255,)
    return img


def all_textures():
    return {'handbook_cover': cover(), 'handbook_leather': leather(), 'handbook_edge': board_edge(),
            'handbook_pages': pages(), 'handbook_gold': band(),
            'handbook_ribbon': ribbon(), 'handbook_moss_hanging': moss_hanging()}


if __name__ == '__main__':
    import sys
    out = sys.argv[1] if len(sys.argv) > 1 else '/tmp/handbook_textures.png'
    tex = all_textures()
    sheet = Image.new('RGBA', (len(tex) * 264, 256), (20, 20, 20, 255))
    for i, (k, im) in enumerate(tex.items()):
        sheet.alpha_composite(im.resize((256, 256), Image.NEAREST), (i * 264, 0))
    sheet.save(out)
