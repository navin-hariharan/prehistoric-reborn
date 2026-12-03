"""Minecraft's default font, measured and drawn the way the 1.21 client does it (for offline previews of GUI text).

Reads the bitmap providers from the client resources jar (font/include/default.json + textures/font/*.png):
a glyph's advance is round(rightmost non-transparent column + 1) * scale) + 1, a space is 4, bold adds 1.
`split` is vanilla StringSplitter.LineBreakFinder: a line ends at the last space once the running width (spaces
included) exceeds the limit, or mid-word when a single word is wider than the line.
"""
import glob
import io
import json
import os
import zipfile

from PIL import Image

ARTIFACTS = os.path.join(os.path.dirname(__file__), '../../build/moddev/artifacts')
FALLBACK_JARS = ['/mnt/user-data/uploads/PrehistoricReborn/build/moddev/artifacts']


def resources_jar():
    for d in [ARTIFACTS] + FALLBACK_JARS:
        hits = glob.glob(os.path.join(d, '*client-extra*minecraft-resources.jar'))
        if hits:
            return hits[0]
    raise SystemExit('no Minecraft client resources jar found (run a Gradle build once)')


class Font:
    def __init__(self, jar=None):
        self.zip = zipfile.ZipFile(jar or resources_jar())
        self.glyphs = {}                                       # char -> (advance, image or None, top offset, scale)
        for ch, adv in json.loads(self.zip.read('assets/minecraft/font/include/space.json'))['providers'][0]['advances'].items():
            self.glyphs[ch] = (adv, None, 0, 1)
        for p in json.loads(self.zip.read('assets/minecraft/font/include/default.json'))['providers']:
            sheet = Image.open(io.BytesIO(self.zip.read('assets/minecraft/textures/' + p['file'].split(':')[1]))).convert('RGBA')
            rows = p['chars']
            cw, chh = sheet.width // len(rows[0]), sheet.height // len(rows)
            scale = p.get('height', 8) / chh
            alpha = sheet.getchannel('A').load()
            for r, row in enumerate(rows):
                for c, ch in enumerate(row):
                    if ch in ('\0', ' ') or ch in self.glyphs:
                        continue
                    w = 0
                    for i in range(cw - 1, -1, -1):
                        if any(alpha[c * cw + i, r * chh + k] for k in range(chh)):
                            w = i + 1
                            break
                    cell = sheet.crop((c * cw, r * chh, c * cw + cw, r * chh + chh))
                    self.glyphs[ch] = (int(0.5 + w * scale) + 1, cell, 7 - p['ascent'], scale)

    def has(self, ch):
        return ch in self.glyphs

    def advance(self, ch, bold=False):
        g = self.glyphs.get(ch)
        a = g[0] if g else 8                                   # unifont fallback, roughly
        return a + (1 if bold else 0)                          # GlyphInfo.getBoldOffset() is 1 for every glyph

    def width(self, s, bold=False):
        return sum(self.advance(c, bold) for c in s)

    def split(self, text, max_w, bold=False):
        """Vanilla Font.split for one plain-styled string (newlines included)."""
        out, i, n = [], 0, len(text)
        max_w = max(max_w, 1)
        while i < n:
            width, last_space, nonzero, brk = 0.0, -1, False, -1
            j = i
            while j < n:
                c = text[j]
                if c == '\n':
                    brk = j
                    break
                if c == ' ':
                    last_space = j
                f = self.advance(c, bold)
                width += f
                if nonzero and width > max_w:
                    brk = last_space if last_space != -1 else j
                    break
                nonzero |= f != 0
                j += 1
            if brk == -1:
                out.append(text[i:])
                break
            out.append(text[i:brk])
            i = brk + 1 if text[brk] in ' \n' else brk
        return out

    def draw(self, img, x, y, text, color, bold=False, scale=1):
        """Draw text with its top-left at GUI pixel (x, y) onto img (which is `scale` real pixels per GUI pixel)."""
        px = img.load()
        rgb = ((color >> 16) & 255, (color >> 8) & 255, color & 255, 255)
        for ch in text:
            g = self.glyphs.get(ch)
            if g is None:                                      # not in the bitmap fonts: a magenta box marks it
                for yy in range(8 * scale):
                    for xx in range(7 * scale):
                        if xx in (0, 7 * scale - 1) or yy in (0, 8 * scale - 1):
                            self._put(px, img, x * scale + xx, y * scale + yy, (255, 0, 255, 255))
                x += 8
                continue
            adv, cell, top, s = g
            if cell is not None:
                a = cell.getchannel('A').load()
                for cy in range(cell.height):
                    for cx in range(cell.width):
                        if a[cx, cy]:
                            for b in ((0, 1) if bold else (0,)):
                                gx0 = (x + cx * s + b) * scale
                                gy0 = (y + top + cy * s) * scale
                                for yy in range(max(1, round(s * scale))):
                                    for xx in range(max(1, round(s * scale))):
                                        self._put(px, img, int(gx0 + xx), int(gy0 + yy), rgb)
            x += adv + (1 if bold else 0)
        return x

    @staticmethod
    def _put(px, img, x, y, c):
        if 0 <= x < img.width and 0 <= y < img.height:
            px[x, y] = c
