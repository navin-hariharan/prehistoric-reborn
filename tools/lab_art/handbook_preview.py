"""Renders every page of the Paleontologist's Handbook offline, exactly as client/HandbookScreen lays it out, and checks it.

    python3 tools/lab_art/handbook_preview.py                 # check only: prints problems, exit 1 if any
    python3 tools/lab_art/handbook_preview.py --out DIR       # also writes every spread as DIR/spread_NNN.png
    python3 tools/lab_art/handbook_preview.py --out DIR --scale 3 --spreads 0-3,40

Mirrors HandbookScreen's layout (keep the two in step): the chapter list and icons are read from the Java constructor,
the text from lang/en_us.json, and it is measured and wrapped with Minecraft's real font (mcfont.py, from the client
resources jar). The screen is drawn in GUI pixels and does not depend on the window size (the GUI is never smaller than
320 x 240, the book is 292 x 184), so GUI scale 2/3/4 are just this image enlarged (--scale).

Checks: characters the bitmap fonts don't have, formatting codes or markup showing literally, raw lang keys, missing
text, words broken mid-word, lines wider than the page, pages over capacity, a paragraph's lone first line at the foot
of a page or lone last line at its head, a sub-heading at the foot of a page, contents rows off their page.
"""
import argparse
import json
import os
import re
import sys

from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(__file__))
import mcfont  # noqa: E402

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '../..'))
ASSETS = os.path.join(ROOT, 'shared/resources/assets/prehistoricreborn')
JAVA = os.path.join(ROOT, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')

W, H = 292, 184
PAGE_W, TOP, LINES, LINE_H = 112, 18, 15, 9
BOTTOM = TOP + LINES * LINE_H
PAGE_X = (24, 156)
NUMBER_Y = H - 18
ICON_STEP, ICONS_PER_ROW = 19, 6
TOC_INDENT, TOC_GAP = 4, 4
INK, TITLE, MUTED, LINK = 0x3A2A18, 0x7A4A12, 0x6E5A40, 0x9A2A10
BULLET = '•'


def chapters_from_java():
    src = open(os.path.join(JAVA, 'client/HandbookScreen.java')).read()
    ctor = src[src.index('public HandbookScreen()'):src.index('private void section(')]
    out, section = [], ''
    for m in re.finditer(r'section\("(\w+)"\)|chapter\("(\w+)"(.*?)\);', ctor, re.S):
        if m.group(1):
            section = m.group(1)
            continue
        icons = []
        for tok in re.finditer(r'ModItems\.machine\([\w.]*MachineKind\.(\w+)\)|ModItems\.(\w+)\.get\(\)|Items\.(\w+)', m.group(3)):
            if tok.group(1):
                icons.append(('machine', tok.group(1).lower()))
            elif tok.group(2):
                icons.append(('mod', tok.group(2)))
            else:
                icons.append(('mc', tok.group(3).lower()))
        out.append({'id': m.group(2), 'section': section, 'icons': icons})
    return out


class Book:
    def __init__(self, font, lang, chapters):
        self.f, self.lang, self.chapters = font, lang, chapters
        self.problems = []

    def text(self, key):
        k = 'handbook.prehistoricreborn.' + key
        if k not in self.lang:
            self.problems.append(f'missing lang {k}')
        return self.lang.get(k, '')

    # --------------------------------------------------------------- layout (HandbookScreen.layout*)
    def layout(self):
        numbers = None                      # the contents are wrapped round the real page numbers: lay out until they settle
        for _ in range(4):
            self.pages, self.toc, self.first = [], [], []
            self.lone_foot = self.lone_head = 0
            self.layout_contents(numbers)
            for ch in self.chapters:
                self.layout_chapter(ch)
            if self.first == numbers:
                break
            numbers = list(self.first)
        if len(self.pages) % 2:
            self.pages.append({'lines': []})

    def contents_top(self, page):
        return TOP + (LINE_H + 6 if page == 0 else 0)

    def contents_capacity(self, page):
        return (BOTTOM - self.contents_top(0)) // LINE_H if page == 0 else LINES

    def wrap_words(self, s, width):
        out, cur = [], ''
        for w in s.split(' '):
            nxt = w if not cur else cur + ' ' + w
            if cur and self.f.width(nxt) > width:
                out.append(cur)
                cur = w
            else:
                cur = nxt
        out.append(cur)
        return out

    def toc_entry(self, c, title, numbers):
        avail = PAGE_W - TOC_INDENT - self.f.width(str(numbers[c] + 1) if numbers else '000') - TOC_GAP
        own = any(self.f.width(w) > avail for w in title.split(' '))
        lines = self.wrap_words(title, PAGE_W - TOC_INDENT if own else avail)
        return {'chapter': c, 'title': lines, 'own': own, 'h': len(lines) + (1 if own else 0)}

    def layout_contents(self, numbers):
        rows, section = [], None
        for c, ch in enumerate(self.chapters):
            if ch['section'] != section:
                section = ch['section']
                t = self.text('section.' + section)
                rows.append({'chapter': -1, 'title': [t], 'own': False, 'h': 1})
            rows.append(self.toc_entry(c, self.text(ch['id'] + '.title'), numbers))
        page, line, cap = 0, 0, self.contents_capacity(0)
        for r, row in enumerate(rows):
            need = row['h'] + (rows[r + 1]['h'] if row['chapter'] < 0 and r + 1 < len(rows) else 0)
            if line + need > cap:
                page, line, cap = page + 1, 0, self.contents_capacity(page + 1)
            self.toc.append(dict(row, page=page, line=line))
            line += row['h']
        self.toc_pages = page + 1
        self.pages += [{'lines': [], 'toc': True} for _ in range(self.toc_pages)]

    def title_bold(self, ch):
        return all(self.f.width(w, True) <= PAGE_W for w in self.text(ch['id'] + '.title').split(' '))

    def title_lines(self, ch):
        return self.f.split(self.text(ch['id'] + '.title'), PAGE_W, bold=self.title_bold(ch))

    def body_top(self, ch):
        rows = (len(ch['icons']) + ICONS_PER_ROW - 1) // ICONS_PER_ROW
        return TOP + len(self.title_lines(ch)) * LINE_H + 4 + rows * 18 + (4 if rows else 0)

    @staticmethod
    def marker(row):
        if row.startswith('- '):
            return BULLET
        m = re.match(r'(\d{1,2}\.) ', row)
        return m.group(1) if m else None

    def indent(self, mk):
        return 0 if mk is None else self.f.width(BULLET) + 2 if mk == BULLET else self.f.width(mk + ' ')

    def wrap(self, row, color):
        mk = self.marker(row)
        body = row if mk is None else row[2:] if mk == BULLET else row[len(mk) + 1:]
        indent = self.indent(mk)
        out = []
        for i, l in enumerate(self.f.split(body, PAGE_W - indent)):
            out.append({'text': l, 'indent': indent, 'marker': mk if i == 0 else None, 'color': color})
        return out

    def layout_chapter(self, ch):
        page = {'lines': [], 'chapter': ch}
        self.first.append(len(self.pages))
        self.pages.append(page)
        cap, used = (BOTTOM - self.body_top(ch)) // LINE_H, 0
        blocks, heads = [], []
        for para in self.text(ch['id'] + '.body').split('\n\n'):
            heading = '\n' not in para and para.endswith(':') and self.marker(para) is None
            block = []
            for row in para.split('\n'):
                block += self.wrap(row, TITLE if heading else INK)
            for row in para.split('\n'):                               # mid-word breaks: a split not at a space
                mk = self.marker(row)
                body = row if mk is None else row[2:] if mk == BULLET else row[len(mk) + 1:]
                pos = 0
                for l in self.f.split(body, PAGE_W - self.indent(mk)):
                    pos += len(l)
                    if pos < len(body) and body[pos] != ' ':
                        self.problems.append(f'{ch["id"]}: word broken mid-word: {l!r}')
                    elif pos < len(body):
                        pos += 1
            blocks.append(block)
            heads.append(heading)

        def new_page():
            p = {'lines': []}
            self.pages.append(p)
            return p
        for b, block in enumerate(blocks):
            if used > 0:
                if used + 1 >= cap:
                    page, used, cap = new_page(), 0, LINES
                else:
                    page['lines'].append(None)
                    used += 1
            if heads[b] and b + 1 < len(blocks) and used > 0 and used + len(block) + 1 + min(2, len(blocks[b + 1])) > cap:
                page, used, cap = new_page(), 0, LINES
            i = 0
            while i < len(block):
                rest, room = len(block) - i, cap - used
                if rest <= room:
                    page['lines'] += block[i:]
                    used += rest
                    break
                take = room
                if rest - take == 1:
                    take -= 1
                if take < 2 and used > 0:
                    take = 0
                if take <= 0 and used == 0:
                    take = room
                page['lines'] += block[i:i + take]
                self.lone_foot += take == 1
                self.lone_head += len(block) - i - take == 1
                i += take
                page, used, cap = new_page(), 0, LINES

    # --------------------------------------------------------------- checks
    def check(self):
        P = self.problems
        for k, v in self.lang.items():
            if not k.startswith('handbook.prehistoricreborn.'):
                continue
            for ch in sorted(set(v)):
                if ch != '\n' and not self.f.has(ch):
                    P.append(f'{k}: character {ch!r} (U+{ord(ch):04X}) is not in the bitmap fonts')
            for pat, what in ((r'§', 'formatting code'), (r'%(\d\$)?[sd]', 'format placeholder'), (r'\\n', 'literal \\n'),
                              (r'\*\*|__|`', 'markdown'), (r'prehistoricreborn\.', 'raw lang key'), (r'\n{3,}', 'triple newline'),
                              (r'[ \t]\n|\n[ \t]', 'space at a line end'), (r'  ', 'double space')):
                if re.search(pat, v):
                    P.append(f'{k}: {what} in the text')
            if not v.strip():
                P.append(f'{k}: empty')
        for i, p in enumerate(self.pages):
            if p.get('toc'):
                continue
            ch = p.get('chapter')
            cap = (BOTTOM - self.body_top(ch)) // LINE_H if ch else LINES
            if len(p['lines']) > cap:
                P.append(f'page {i + 1}: {len(p["lines"])} lines, room for {cap}')
            if p['lines'] and p['lines'][0] is None:
                P.append(f'page {i + 1}: starts with a blank line')
            for l in p['lines']:
                if l and l['indent'] + self.f.width(l['text']) > PAGE_W:
                    P.append(f'page {i + 1}: line wider than the page: {l["text"]!r}')
            if ch:
                tl = self.title_lines(ch)
                if ' '.join(tl) != self.text(ch['id'] + '.title') or any(self.f.width(t, self.title_bold(ch)) > PAGE_W for t in tl):
                    P.append(f'page {i + 1}: title broken mid-word or too wide: {tl}')
        for row in self.toc:
            cap = self.contents_capacity(row['page'])
            if row['line'] + row['h'] > cap:
                P.append(f'contents page {row["page"] + 1}: row {row["title"]} runs off the page')
            for t in row['title']:
                if TOC_INDENT + self.f.width(t) > PAGE_W:
                    P.append(f'contents: {t!r} wider than the page')
        return P

    def stats(self):
        """Paragraphs split over two pages leaving one line alone at the foot or at the head of a page."""
        return self.lone_foot, self.lone_head

    # --------------------------------------------------------------- drawing
    def render_spread(self, s, scale, icons):
        f = self.f
        bg = Image.open(os.path.join(ASSETS, 'textures/gui/handbook.png')).convert('RGBA').crop((0, 0, W, H))
        M = 8
        img = Image.new('RGBA', (W + 2 * M, H + 2 * M), (16, 16, 16, 255))
        img.alpha_composite(bg, (M, M))
        d = ImageDraw.Draw(img)
        L, T = M, M
        for side in (0, 1):
            idx = s * 2 + side
            if idx >= len(self.pages):
                continue
            x = L + PAGE_X[side]
            p = self.pages[idx]
            if p.get('toc'):
                if idx == 0:
                    f.draw(img, x, T + TOP, self.text('contents'), TITLE, bold=True)
                for row in self.toc:
                    if row['page'] != idx:
                        continue
                    y = T + self.contents_top(idx) + row['line'] * LINE_H
                    if row['chapter'] < 0:
                        f.draw(img, x, y, row['title'][0], MUTED)
                        d.line((x, y + LINE_H - 1, x + PAGE_W - 1, y + LINE_H - 1), fill=(0x70, 0x40, 0x20, 48))
                        continue
                    for i, t in enumerate(row['title']):
                        f.draw(img, x + TOC_INDENT, y + i * LINE_H, t, INK)
                    n = str(self.first[row['chapter']] + 1)
                    f.draw(img, x + PAGE_W - f.width(n), y + (row['h'] - 1) * LINE_H, n, MUTED)
            else:
                y = T + TOP
                ch = p.get('chapter')
                if ch:
                    for t in self.title_lines(ch):
                        f.draw(img, x, y, t, TITLE, bold=self.title_bold(ch))
                        y += LINE_H
                    d.line((x, y, x + PAGE_W - 1, y), fill=(0x70, 0x40, 0x20, 0x60))
                    y += 4
                    for i, ic in enumerate(ch['icons']):
                        ix, iy = x + (i % ICONS_PER_ROW) * ICON_STEP, y + (i // ICONS_PER_ROW) * 18
                        img.alpha_composite(icons.get(ic), (ix, iy))
                    y = T + self.body_top(ch)
                for l in p['lines']:
                    if l:
                        if l['marker']:
                            f.draw(img, x, y, l['marker'], l['color'])
                        f.draw(img, x + l['indent'], y, l['text'], l['color'])
                    y += LINE_H
            n = str(idx + 1)
            f.draw(img, x + (PAGE_W - f.width(n)) // 2, T + NUMBER_Y, n, MUTED)
        z = f.zip
        if s > 0:
            img.alpha_composite(Image.open(z.open('assets/minecraft/textures/gui/sprites/widget/page_backward.png')).convert('RGBA'), (L + 18, T + H - 22))
        if s < (len(self.pages) - 1) // 2:
            img.alpha_composite(Image.open(z.open('assets/minecraft/textures/gui/sprites/widget/page_forward.png')).convert('RGBA'), (L + W - 41, T + H - 22))
        return img.resize((img.width * scale, img.height * scale), Image.NEAREST)


class Icons:
    """16 x 16 stand-ins for the chapter icons: the real flat item texture where there is one, a tinted spawn egg, or a tile."""
    def __init__(self, font):
        self.z = font.zip
        self.cache = {}
        items = open(os.path.join(JAVA, 'registry/ModItems.java')).read()
        self.names = dict(re.findall(r'(\w+) = (?:ITEMS\.register|lab)\("([a-z0-9_]+)"', items))
        self.egg_colours = {n: (int(a, 16), int(b, 16)) for n, a, b in
                            re.findall(r'register\("([a-z_]+_spawn_egg)",\s*\(\) -> new DeferredSpawnEggItem\([\w.]+, 0x(\w+), 0x(\w+)', items)}

    def mc(self, path):
        try:
            return Image.open(self.z.open('assets/minecraft/textures/' + path)).convert('RGBA')
        except KeyError:
            return None

    def get(self, ic):
        if ic in self.cache:
            return self.cache[ic]
        kind, name = ic
        img = None
        if kind == 'mod':
            name = self.names.get(name, name.lower())
            p = os.path.join(ASSETS, 'textures/item', name + '.png')
            if os.path.exists(p):
                img = Image.open(p).convert('RGBA')
            elif name in self.egg_colours:
                img = self.egg(*self.egg_colours[name])
        elif kind == 'mc':
            img = self.mc(f'item/{name}.png') or self.mc(f'block/{name}.png')
        if img is None:                                            # a block-model item: a labelled tile
            img = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
            dd = ImageDraw.Draw(img)
            col = (196, 170, 110, 255) if name.endswith('_egg') else (120, 128, 136, 255)
            if name.endswith('_egg'):
                dd.ellipse((3, 1, 12, 15), fill=col, outline=(110, 90, 60, 255))
            else:
                dd.rectangle((1, 2, 14, 14), fill=col, outline=(60, 64, 70, 255))
                dd.rectangle((3, 4, 12, 7), fill=(90, 170, 200, 255))
        if img.size != (16, 16):
            img = img.resize((16, 16), Image.NEAREST)
        self.cache[ic] = img
        return img

    def egg(self, base, spots):
        tpl, ov = self.mc('item/spawn_egg.png'), self.mc('item/spawn_egg_overlay.png')
        out = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
        for layer, col in ((tpl, base), (ov, spots)):
            if layer is None:
                continue
            px, o = layer.load(), Image.new('RGBA', (16, 16), (0, 0, 0, 0))
            op = o.load()
            for y in range(16):
                for x in range(16):
                    r, g, b, a = px[x, y]
                    if a:
                        op[x, y] = (r * (col >> 16 & 255) // 255, g * (col >> 8 & 255) // 255, b * (col & 255) // 255, a)
            out.alpha_composite(o)
        return out


def parse_spreads(spec, n):
    if not spec:
        return range(n)
    out = []
    for part in spec.split(','):
        a, _, b = part.partition('-')
        out += range(int(a), (int(b) if b else int(a)) + 1)
    return [s for s in out if s < n]


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--out')
    ap.add_argument('--scale', type=int, default=3)
    ap.add_argument('--spreads')
    ap.add_argument('--lang', default=os.path.join(ASSETS, 'lang/en_us.json'))
    a = ap.parse_args()
    font = mcfont.Font()
    book = Book(font, json.load(open(a.lang, encoding='utf-8')), chapters_from_java())
    book.layout()
    problems = book.check()
    foot, head = book.stats()
    n = len(book.pages) // 2
    print(f'{len(book.chapters)} chapters, {book.toc_pages} contents pages, {len(book.pages)} pages ({n} spreads); '
          f'lone lines: {foot} at a page foot, {head} at a page head')
    if a.out:
        os.makedirs(a.out, exist_ok=True)
        icons = Icons(font)
        for s in parse_spreads(a.spreads, n):
            book.render_spread(s, a.scale, icons).save(os.path.join(a.out, f'spread_{s:03d}.png'))
    for p in dict.fromkeys(problems):
        print('PROBLEM', p)
    sys.exit(1 if problems else 0)


if __name__ == '__main__':
    main()
