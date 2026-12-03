"""Builds the art of the Prehistoric Reborn creative tab (see client/CreativeTabSections.java) from the design image
source/panel_design.png: the frame, title plaque, corner ornaments, slot cells and section banners are cut straight out
of it, so the tab looks like the design.

usage (from the repository root):  python tools/creative_tab_art/make_art.py

Minecraft's creative window has a fixed size (195 x 136 GUI px: a 9 x 5 item grid, a scroll bar and the hotbar row),
so the design's frame is fitted around that window: its borders, plaque and ornaments are kept as they are, only
slimmer (FRAME_SCALE), and the scroll bar and hotbar row are added in the design's own slot style. The banners and the
slot cells are used at the design's own size (one banner = one row of 9 slots).

Writes to src/main/resources/assets/prehistoricreborn/textures/gui/creative/ :
  frame.png               the panel, drawn over the tab background at 4x (transparent where the vanilla scroller shows
                          through)
  tab_background.png      the same panel at 1x on a 256 x 256 sheet (the tab's vanilla background)
  banner_<key>.png        a section banner without its count and arrow (drawn at runtime), 162 x 18 GUI px at 4x
  glyphs.png              white digits 0-9 and the arrows (tinted per section at runtime)
"""
import os
import numpy as np
import cv2
from PIL import Image, ImageDraw, ImageFont

import motifs

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, '..', '..'))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn', 'textures', 'gui', 'creative')
SRC = Image.open(os.path.join(HERE, 'source', 'panel_design.png')).convert('RGB')
DIGIT_FONT = '/usr/share/fonts/truetype/google-fonts/ofl/firasans/FiraSans-Black.ttf'
TITLE_FONT = '/usr/share/fonts/truetype/google-fonts/ofl/firasans/FiraSans-ExtraBold.ttf'
os.makedirs(OUT, exist_ok=True)

HD = 4                                   # texture px per GUI px
GW, GH = 195, 136                        # the vanilla creative window
BW, BH = 162, 18                         # a banner: one row of 9 slots
# --- where things are in the design image (pixels)
BANNER_X0, BANNER_X1, BANNER_H = 55, 830, 85
BANNERS = {'lab': 134, 'carnivores': 299, 'herbivores': 465, 'omnivores': 550, 'prehistoric': 635, 'eggs': 720}
LETTERED = ('herbivores', 'omnivores', 'prehistoric')   # the design shows "COMING SOON" on these: it's painted out
COUNT_BOX = (641, 18, 758, 68)           # count + arrow area inside a banner crop
LETTERING_BOX = (566, 18, 758, 66)       # that lettering's area inside a banner crop
ARROW_BOX = (704, 28, 756, 60)           # the arrow of the Lab-Made Hybrids banner (crop coords)
CELL = (404, 219, 490, 299)              # an empty slot cell
INNER = (55, 125, 838, 1153)             # the frame's inner panel (everything outside it is frame)
INNER_FILL = (400, 1000)                 # a pixel of the plain inner panel
PLAQUE_FILL_L, PLAQUE_FILL_R = (150, 158), (738, 745)   # plain plaque columns beside the title text
FRAME_SCALE = 0.464                      # design px -> texture px for the frame (borders ~55% of the design's)
# --- added banners, in the design's style (the design has no Tools / Items banners)
EXTRA = {'tools': ('Tools & Weapons', (110, 115, 120), 'pick'), 'items': ('Items', (46, 138, 132), 'bone')}


def banner_crop(key):
    t = BANNERS[key]
    return SRC.crop((BANNER_X0, t, BANNER_X1, t + BANNER_H))


def to_banner_texture(img):
    return img.resize((BW * HD, BH * HD), Image.LANCZOS)


def erase_rows(img, box, sample_x=(751, 758)):
    """Fills a box of a banner crop with the banner body's colour, row by row (the body shades from top to bottom)."""
    a = np.asarray(img).copy()
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        a[y, x0:x1] = np.median(a[y, sample_x[0]:sample_x[1]], axis=0)
    return Image.fromarray(a)


def inpaint(img, box):
    a = np.asarray(img).copy()
    mask = np.zeros(a.shape[:2], np.uint8)
    x0, y0, x1, y1 = box
    mask[y0:y1, x0:x1] = 255
    return Image.fromarray(cv2.inpaint(a, mask, 9, cv2.INPAINT_TELEA))


def text_color(img, box):
    """The colour of the dark lettering inside a box of a banner crop."""
    a = np.asarray(img).astype(int)
    x0, y0, x1, y1 = box
    reg = a[y0:y1, x0:x1].reshape(-1, 3)
    lum = reg.mean(1)
    body = np.median(lum)
    ink = reg[lum < body - 70]
    return tuple(int(v * 0.85) for v in np.median(ink, 0))           # (the median includes the anti-aliased edge)


# ------------------------------------------------------------------ banners
def banners():
    colors = {}
    for key in BANNERS:
        crop = banner_crop(key)
        if key in LETTERED:
            colors[key] = text_color(crop, (100, 20, 560, 66))
            plain = inpaint(crop, LETTERING_BOX)
        else:
            colors[key] = text_color(crop, (704, 28, 756, 60))            # the arrow
            plain = erase_rows(crop, COUNT_BOX)
        to_banner_texture(plain).save(os.path.join(OUT, f'banner_{key}.png'))
    for key, (title, rgb, icon) in EXTRA.items():
        img, col = extra_banner(title, rgb, icon)
        colors[key] = col
        if key == 'tools':
            import banner_tools                                  # its own design: the riveted bronze gears
            colors[key] = banner_tools.make(OUT)
            continue
        to_banner_texture(img).save(os.path.join(OUT, f'banner_{key}.png'))
    return colors


def recolor(img, target):
    """Moves an image's hue to the target colour's hue and saturation, keeping its light and shade."""
    hsv = np.asarray(img.convert('HSV')).astype(float)
    t = np.asarray(Image.new('RGB', (1, 1), target).convert('HSV')).astype(float)[0, 0]
    src_sat = np.median(hsv[..., 1][hsv[..., 1] > 30]) if (hsv[..., 1] > 30).any() else 1
    hsv[..., 0] = t[0]
    hsv[..., 1] = np.clip(hsv[..., 1] * (t[1] / max(src_sat, 1)), 0, 255)
    return Image.fromarray(hsv.astype(np.uint8), 'HSV').convert('RGB')


def extra_banner(title, rgb, icon):
    """A banner the design doesn't have, built on the Lab-Made Hybrids banner: same frame, bevels and shading."""
    base = banner_crop('lab')
    a = np.asarray(base).copy()
    for y in range(12, 73):                                            # clear the body (title, motif, count)
        a[y, 98:758] = np.median(a[y, 751:758], axis=0)
    box = a[12:73, 12:80].reshape(-1, 3)                               # clear the icon box
    bg = np.median(box[box.mean(1) < np.percentile(box.mean(1), 35)], 0)
    a[13:72, 13:79] = bg
    img = recolor(Image.fromarray(a), rgb)
    pale = tuple(min(255, int(v * 0.45 + 255 * 0.55)) for v in rgb)
    dark = tuple(int(v * 0.42) for v in rgb)
    ss = 3
    big = img.resize((img.width * ss, img.height * ss), Image.LANCZOS).convert('RGBA')
    d = ImageDraw.Draw(big)
    draw = {'pick': motifs.m_pick, 'bone': motifs.m_bone}[icon]
    draw(d, 18 * ss, 16 * ss, 56 * ss, 54 * ss, pale + (255,))
    mot = Image.new('RGBA', big.size, (0, 0, 0, 0))
    draw(ImageDraw.Draw(mot), 530 * ss, 8 * ss, 80 * ss, 70 * ss, tuple(int(v * 0.7 + 255 * 0.3) for v in rgb) + (255,))
    mot.putalpha(mot.split()[3].point(lambda v: int(v * 0.45)))
    big = Image.alpha_composite(big, mot)
    d = ImageDraw.Draw(big)
    font = ImageFont.truetype(TITLE_FONT, 44 * ss)
    bb = font.getbbox(title)
    ty = (85 * ss - (bb[3] - bb[1])) / 2 - bb[1]
    d.text((104 * ss, ty), title, font=font, fill=dark + (255,), stroke_width=int(1.5 * ss), stroke_fill=tuple(int(v * 0.6) for v in dark) + (255,))
    return big.resize(img.size, Image.LANCZOS).convert('RGB'), dark


# ------------------------------------------------------------------ glyphs
# digits: 10 cells of 6 x 8 GUI px; then the down arrow (10 x 6) and the right arrow (6 x 10)
def glyphs():
    W, H = (60 + 10 + 6) * HD, 10 * HD
    sheet = Image.new('RGBA', (W, H), (0, 0, 0, 0))
    ss = 4
    font = ImageFont.truetype(DIGIT_FONT, 10)
    cap = font.getbbox('4')[3] - font.getbbox('4')[1]
    font = ImageFont.truetype(DIGIT_FONT, int(10 * (7.5 * HD * ss) / cap))      # ~7 GUI px tall, like the design
    for i in range(10):
        cell = Image.new('L', (6 * HD * ss, 8 * HD * ss), 0)
        d = ImageDraw.Draw(cell)
        bb = font.getbbox(str(i))
        d.text(((cell.width - (bb[2] - bb[0])) / 2 - bb[0], -bb[1]), str(i), font=font, fill=255)
        cell = cell.resize((6 * HD, 8 * HD), Image.LANCZOS)
        sheet.paste(Image.new('RGBA', cell.size, (255, 255, 255, 255)), (i * 6 * HD, 0), cell)
    # the arrow, cut from the design (its darkness becomes the alpha)
    crop = banner_crop('lab').crop(ARROW_BOX)
    a = np.asarray(crop).astype(float).mean(2)
    body = np.percentile(a, 90)
    alpha = np.clip((body - a) / (body - a.min()) * 1.25, 0, 1)
    alpha[alpha < 0.12] = 0
    m = Image.fromarray((alpha * 255).astype(np.uint8))
    m = m.crop(m.getbbox()).resize((10 * HD, 6 * HD), Image.LANCZOS)
    white = Image.new('RGBA', m.size, (255, 255, 255, 255))
    sheet.paste(white, (60 * HD, 0), m)
    r = m.rotate(90, expand=True)                                       # pointing right (collapsed)
    sheet.paste(Image.new('RGBA', r.size, (255, 255, 255, 255)), (70 * HD, 0), r)
    sheet.save(os.path.join(OUT, 'glyphs.png'))


# ------------------------------------------------------------------ the panel
def frame():
    W, H = GW * HD, GH * HD
    g = FRAME_SCALE
    S = lambda box: SRC.crop(box)
    fit = lambda img, w, h: img.resize((max(1, int(round(w))), max(1, int(round(h)))), Image.LANCZOS)
    canvas = Image.new('RGB', (W, H), SRC.getpixel(INNER_FILL))
    ix0, iy0, ix1, iy1 = INNER
    sw, sh = SRC.size
    top = int(round(iy0 * g))                       # frame band heights in texture px
    bot = int(round((sh - iy1) * g))
    left = int(round(ix0 * g))
    right = int(round((sw - ix1) * g))
    mid_h = H - top - bot
    # left / right borders (rivets, wood, stone)
    canvas.paste(fit(S((0, iy0, ix0, iy1)), left, mid_h), (0, top))
    canvas.paste(fit(S((ix1, iy0, sw, iy1)), right, mid_h), (W - right, top))
    # top band: left ornament | plain plaque | the title | plain plaque | right ornament
    lb = fit(S((0, 0, PLAQUE_FILL_L[0], iy0)), PLAQUE_FILL_L[0] * g, top)
    rb = fit(S((PLAQUE_FILL_R[1], 0, sw, iy0)), (sw - PLAQUE_FILL_R[1]) * g, top)
    title = fit(S((PLAQUE_FILL_L[1], 0, PLAQUE_FILL_R[0], iy0)), (PLAQUE_FILL_R[0] - PLAQUE_FILL_L[1]) * g, top)
    fill_w = W - lb.width - rb.width - title.width
    fl = fit(S((PLAQUE_FILL_L[0], 0, PLAQUE_FILL_L[1], iy0)), fill_w // 2, top)
    fr = fit(S((PLAQUE_FILL_R[0], 0, PLAQUE_FILL_R[1], iy0)), fill_w - fill_w // 2, top)
    x = 0
    for part in (lb, fl, title, fr, rb):
        canvas.paste(part, (x, 0))
        x += part.width
    # bottom band: corners (rivets, acorns) and the plain wood strip between them
    cw = 175
    bl = fit(S((0, iy1, cw, sh)), cw * g, bot)
    br = fit(S((sw - cw, iy1, sw, sh)), cw * g, bot)
    bm = fit(S((330, iy1, 570, sh)), W - bl.width - br.width, bot)
    canvas.paste(bl, (0, H - bot))
    canvas.paste(bm, (bl.width, H - bot))
    canvas.paste(br, (W - br.width, H - bot))
    # the parts of the corner ornaments that hang over the side borders (the leaf tips, the acorns) are already in the
    # side strips, which were cut at the same scale
    # slot cells: the 9 x 5 grid and the hotbar row
    cell = fit(S(CELL), 18 * HD, 18 * HD)
    for r in range(5):
        for c in range(9):
            canvas.paste(cell, ((8 + c * 18) * HD, (17 + r * 18) * HD))
    # the hotbar row is plain Minecraft: grey slots with the vanilla bevel, on the vanilla panel grey
    canvas.paste(Image.new('RGB', (164 * HD, 20 * HD), (198, 198, 198)), (7 * HD, 110 * HD))
    vanilla = Image.new('RGB', (18 * HD, 18 * HD), (139, 139, 139))
    vp = vanilla.load()
    for i in range(18 * HD):
        for j in range(HD):
            vp[i, j] = vp[j, i] = (55, 55, 55)                        # dark top and left edges
            vp[i, 18 * HD - 1 - j] = vp[18 * HD - 1 - j, i] = (255, 255, 255)   # light bottom and right edges
    for j in range(HD):
        vp[18 * HD - 1 - j, j] = vp[j, 18 * HD - 1 - j] = (139, 139, 139)
    for c in range(9):
        canvas.paste(vanilla, ((8 + c * 18) * HD, 111 * HD))
    # the scroll bar's track, in the slot style (9-slice of the cell: its dark top/left and light bottom/right edges)
    cimg = S(CELL)
    e = 8
    tw, th = 14 * HD, 114 * HD
    track = Image.new('RGB', (tw, th))
    ce = int(e * HD * 18 / 86)
    track.paste(fit(cimg.crop((e, e, 86 - e, 80 - e)), tw - 2 * ce, th - 2 * ce), (ce, ce))
    track.paste(fit(cimg.crop((0, 0, 86, e)), tw, ce), (0, 0))
    track.paste(fit(cimg.crop((0, 80 - e, 86, 80)), tw, ce), (0, th - ce))
    track.paste(fit(cimg.crop((0, e, e, 80 - e)), ce, th - 2 * ce), (0, ce))
    track.paste(fit(cimg.crop((86 - e, e, 86, 80 - e)), ce, th - 2 * ce), (tw - ce, ce))
    canvas.paste(track, (174 * HD, 17 * HD))
    rgba = canvas.convert('RGBA')
    # the 1x background (vanilla blits the tab background as a 256 x 256 sheet)
    bg = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    bg.paste(rgba.resize((GW, GH), Image.LANCZOS), (0, 0))
    bg.save(os.path.join(OUT, 'tab_background.png'))
    # a hole for the vanilla scroller. (No hole for the selected tab's 4 px overlap at the top: the frame is drawn whole,
    # over the bottom of the tab, so the tab sits on the frame instead of covering its border and corner ornament.)
    a = np.asarray(rgba).copy()
    a[18 * HD:130 * HD, 175 * HD:187 * HD, 3] = 0
    Image.fromarray(a).save(os.path.join(OUT, 'frame.png'))


if __name__ == '__main__':
    for stale in ('ornaments.png',):
        p = os.path.join(OUT, stale)
        if os.path.exists(p):
            os.remove(p)
    cols = banners()
    glyphs()
    frame()
    print('art written to', OUT)
    print('text colours (ModCreativeTabs.Section):')
    for k, c in cols.items():
        print(f'  {k:12s} 0xFF{c[0]:02X}{c[1]:02X}{c[2]:02X}')
