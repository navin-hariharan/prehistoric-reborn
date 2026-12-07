"""Jade tooltip audit: every line the Prehistoric Reborn Jade plugin can show, per animal and per block, how wide it gets
(Minecraft's real font, tools/lab_art/mcfont.py) and how many lines the tooltip has in compact and detailed mode.

usage (from the repository root):
    python3 tools/qa/jade_audit.py                 # summary: worst offenders first, exit 1 if any problem
    python3 tools/qa/jade_audit.py -v              # every animal's every line
    python3 tools/qa/jade_audit.py --animal mammoth
    python3 tools/qa/jade_audit.py --png DIR       # also draw sample tooltips (a Jade-like dark box) to DIR
    python3 tools/qa/jade_audit.py --root PATH     # audit another checkout (e.g. the code before a change)

What it reads (no game needed):
  * compat/jade/PrehistoricJadePlugin.java - the per-species blocks of DinosaurProvider's client part (an
    `if (rex instanceof X ...)` block applies to X and every subclass of X; `rex.getClass() == X.class` only to X), the
    lines every animal gets, petLines, the egg and machine providers; and the line tiers (Jade.OWNER / ORDERS /
    DETAIL key lists, when present - without them every line shows all the time, as before the compact layout).
  * entity/**/*.java - the class tree and every jadeLines override (inherited by subclasses).
  * lang/en_us.json - the templates; placeholders are filled with the longest plausible values: the species' longest
    colour scheme, a 16-character player name, the longest animal name, big numbers, 19:59 timers.

Limits: the block / key matching is textual - lines behind conditions that can never be true together are all
counted (the "max" counts are an upper bound); keys built at run time are expanded by prefix from the lang file.
"""
import argparse
import glob
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
TOOLS = os.path.abspath(os.path.join(HERE, '..'))
sys.path.insert(0, os.path.join(TOOLS, 'lab_art'))
import mcfont  # noqa: E402

WRAP = 180          # the plugin wraps at this width (JadeLines.WRAP)
WIDE = 200          # a line wider than this is a problem
COMPACT_MAX = 4     # own lines (under Jade's name + health) in compact mode (JadeLines.COMPACT_MAX)
DETAIL_MAX = 8      # own lines in detailed mode (JadeLines.DETAIL_MAX)
PLAYER = 'MinecraftPlayer1'          # 16 characters, the longest name a player can have
P = 'jade.prehistoricreborn.'
PLAYER_KEYS = ('owner', 'friend', 'tamed', 'tamed_by', 'tamed_staying', 'imprinted', 'trust')
NAME_KEYS = ('owner', 'friend', 'tamed', 'tamed_by', 'tamed_staying', 'imprinted', 'grudge', 'mark', 'mobbing', 'avenging',
             'trust', 'mate', 'smells', 'holding', 'stealing', 'spotted', 'stalking', 'tactic', 'searching', 'chasing', 'hunting')


def strip_java(src):
    """Comments out (string literals kept: the keys are in them)."""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith('//', i):
            j = src.find('\n', i)
            i = n if j < 0 else j
        elif src.startswith('/*', i):
            j = src.find('*/', i + 2)
            i = n if j < 0 else j + 2
        elif c in '"\'':
            j = i + 1
            while j < n and src[j] != c:
                j += 2 if src[j] == '\\' else 1
            out.append(src[i:j + 1])
            i = j + 1
        else:
            out.append(c)
            i += 1
    return ''.join(out)


def match(src, i, open_c, close_c):
    """Index just past the bracket matching src[i] (string literals skipped)."""
    depth, n = 0, len(src)
    while i < n:
        c = src[i]
        if c in '"\'':
            j = i + 1
            while j < n and src[j] != c:
                j += 2 if src[j] == '\\' else 1
            i = j + 1
            continue
        if c == open_c:
            depth += 1
        elif c == close_c:
            depth -= 1
            if depth == 0:
                return i + 1
        i += 1
    return n


def method_body(src, signature_re):
    m = re.search(signature_re, src)
    if not m:
        return None
    b = src.index('{', m.end() - 1)
    return src[b:match(src, b, '{', '}')]


class Code:
    def __init__(self, root):
        self.root = root
        java = os.path.join(root, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn')
        self.lang = json.load(open(os.path.join(root, 'shared/resources/assets/prehistoricreborn/lang/en_us.json')))
        self.animals = list(json.load(open(os.path.join(root, 'tools/guidebook/sizes.json'))))
        # entity classes: simple name -> super simple name, jadeLines body
        self.parent, self.own, self.herb = {}, {}, {}
        for f in glob.glob(os.path.join(java, 'entity/**/*.java'), recursive=True):
            src = strip_java(open(f).read())
            for m in re.finditer(r'\bclass\s+(\w+)(?:<[^>{]*>)?\s+extends\s+([\w.]+)', src):
                self.parent.setdefault(m.group(1), m.group(2).split('.')[-1].split('<')[0])
            name = os.path.basename(f)[:-5]
            h = re.search(r'boolean\s+isHerbivore\s*\(\s*\)\s*\{\s*return\s+(true|false)\s*;', src)
            if h:
                self.herb[name] = h.group(1) == 'true'
            body = method_body(src, r'public\s+void\s+jadeLines\s*\(')
            if body:
                self.own[name] = body
        reg = strip_java(open(os.path.join(java, 'registry/ModEntities.java')).read())
        self.cls = {m.group(1): m.group(2).split('.')[-1] for m in
                    re.finditer(r'register\("(\w+)",\s*\(\)\s*->\s*EntityType\.Builder\.of\(([\w.]+)::new', reg)}
        self.plugin = strip_java(open(os.path.join(java, 'compat/jade/PrehistoricJadePlugin.java')).read())
        lines_java = os.path.join(java, 'compat/jade/JadeLines.java')
        self.layout = strip_java(open(lines_java).read()) if os.path.exists(lines_java) else None
        self.font = mcfont.Font()
        self.tiers = self._tiers()
        self._blocks()

    # ------------------------------------------------------------------------------------------- the code
    def ancestors(self, c):
        out = []
        while c and c not in out:
            out.append(c)
            c = self.parent.get(c)
        return out

    def _tiers(self):
        if not self.layout:
            return None
        t = {}
        for name in ('OWNER', 'ORDERS', 'DETAIL'):
            m = re.search(r'\b' + name + r'\s*=\s*\{([^}]*)\}', self.layout)
            t[name] = re.findall(r'"([^"]+)"', m.group(1)) if m else []
        return t

    def _blocks(self):
        """The client body of DinosaurProvider: (class, exact, block text) per species block, and the rest."""
        body = method_body(self.plugin, r'static\s+void\s+collect\s*\(') or method_body(
            self.plugin, r'public\s+void\s+appendTooltip\s*\(\s*ITooltip\s+\w+\s*,\s*EntityAccessor')
        self.pet = method_body(self.plugin, r'void\s+petLines\s*\(') or ''
        self.blocks, rest, pos = [], [], 0
        for m in re.finditer(r'\bif\s*\(\s*rex\s+instanceof\s+([\w.]+)', body):
            if m.start() < pos:
                continue                                     # nested in a block already taken
            cond_end = match(body, body.index('(', m.start()), '(', ')')
            cond = body[m.start():cond_end]
            k = cond_end
            while body[k].isspace():
                k += 1
            end = match(body, k, '{', '}') if body[k] == '{' else body.index(';', k) + 1
            exact = re.search(r'rex\.getClass\(\)\s*==\s*([\w.]+)\.class', cond)
            text = cond + body[k:end]
            if 'petLines(' in text:
                text += self.pet
            self.blocks.append((m.group(1).split('.')[-1], exact.group(1).split('.')[-1] if exact else None, text))
            rest.append(body[pos:m.start()])
            pos = end
        rest.append(body[pos:])
        self.common = ''.join(rest)

    def keys_in(self, text, animal, full=False):
        """The lang keys a piece of code can show (literals; prefixes expanded from the lang file)."""
        out = []
        for lit in re.findall(r'"([^"\\]*)"', text):
            if full:
                if not lit.startswith(P):
                    continue
                k = lit
            else:
                if lit.startswith('variant.') or lit.startswith(P) or not re.fullmatch(r'[a-z0-9_.]+', lit):
                    continue
                if '.' not in lit and P + lit not in self.lang:
                    continue
                k = P + (animal + lit if lit.startswith('.') else lit)
            if k in self.lang:
                out.append(k)
            elif k.endswith(('_', '.')):
                out += sorted(x for x in self.lang if x.startswith(k))
        return out

    def sites(self, text, animal, full=False):
        """Each `.add(...)` call of a piece of code: one tooltip line, with the keys it can be (alternatives)."""
        out = []
        for m in re.finditer(r'\.add\(', text):
            arg = text[m.end() - 1:match(text, m.end() - 1, '(', ')')]
            keys = [k for k in self.keys_in(arg, animal, full) if not k.startswith(P + 'tactic.')]
            if keys:
                out.append(keys)
        return out

    def gate(self, text, c):
        """Drops the parts of a block guarded by `rex.getClass() == Y.class` for another class Y."""
        while True:
            m = re.search(r'if\s*\(\s*rex\.getClass\(\)\s*==\s*([\w.]+)\.class\s*\)\s*\{', text)
            if not m:
                return text
            end = match(text, m.end() - 1, '{', '}')
            keep = m.group(1).split('.')[-1] == c
            text = text[:m.start()] + (text[m.end():end - 1] if keep else '') + text[end:]

    def lines_of(self, animal):
        """[(keys, origin)]: every line the animal's tooltip can show (besides the sex / age head); keys = the
        alternatives one line can be."""
        c = self.cls.get(animal)
        anc = self.ancestors(c)
        out = []
        for cls, exact, text in self.blocks:
            if (exact and exact == c) or (not exact and cls in anc):
                out += [(k, 'plugin:' + cls) for k in self.sites(self.gate(text, c), animal)]
        for a in anc:                                         # the nearest jadeLines override
            if a in self.own:
                out += [(k, a + '.jadeLines') for k in self.sites(self.own[a], animal, full=True)]
                break
        herbivore = next((self.herb[a] for a in anc if a in self.herb), False)
        out += [(k, 'common') for k in self.sites(self.common, animal)
                if not any(x.startswith((P + 'sex.', P + 'age.', P + 'more')) for x in k)
                and not (herbivore and any(x.startswith(P + 'hunt.') for x in k))]      # (a plant-eater never hunts)
        return out

    def widest(self, keys, animal):
        return max(keys, key=lambda k: self.width(self.render(k, animal)))

    # ------------------------------------------------------------------------------------------- the text
    def longest(self, prefix):
        vals = [v for k, v in self.lang.items() if k.startswith(prefix)]
        return max(vals, key=self.font.width) if vals else None

    def render(self, key, animal):
        tpl = self.lang[key]
        short = key[len(P):]
        sp, _, suf = short.partition('.')
        n = tpl.count('%s') - tpl.count('%%s')
        args = []
        if suf in ('colours', 'coat', 'skin', 'hide', 'plumage'):
            v = self.longest(f'variant.prehistoricreborn.{animal}.') or self.longest(f'variant.prehistoricreborn.{sp}.') or 'Default'
            if self.layout:                                   # the plugin drops the "(...)" of a colour scheme
                v = re.sub(r'\s*\([^)]*\)', '', v)
            args = [v]
        elif short == 'hunt.tactic':
            args = ([self.longest('entity.prehistoricreborn.')] if n == 2 else []) + [self.longest(P + 'tactic.')]
        elif short == 'genes':
            args = ['+12%', '-12%', '+12%', '-12%']
        elif short == 'pet.wild_likes':
            args = ['Raw Chicken, Sweet Berries, Glow Berries']
        elif short == 'machine.progress':
            args = ['100', '19:59']
        elif short in ('pet.carrying',):
            args = ['Enchanted Golden Apple']
        elif suf in ('trust',):
            args = [PLAYER, '12', '12']
        elif suf in NAME_KEYS or short.startswith('hunt.'):
            # a player (owner, friend...) or, for a hunt, a mob or a kill, also the longest animal name
            who = PLAYER if suf in PLAYER_KEYS else max((PLAYER, self.longest('entity.prehistoricreborn.') or ''), key=self.font.width)
            args = [who] + ['12'] * (n - 1)
        args += ['100' if '%s%%' in tpl else '12'] * (n - len(args))
        s = tpl.replace('%%', '\0')
        for a in args[:n]:
            s = s.replace('%s', a, 1)
        return s.replace('\0', '%')

    def width(self, s):
        return self.font.width(s)

    def wrap(self, s):
        return self.font.split(s, WRAP) or ['']

    # ------------------------------------------------------------------------------------------- the layout
    def tier(self, key):
        if self.tiers is None:
            return 'ALL'
        rest = key[len(P):]
        for name in ('OWNER', 'ORDERS', 'DETAIL'):
            for e in self.tiers[name]:
                if e.endswith('*'):
                    last = rest.rsplit('.', 1)[-1]
                    if rest.startswith(e[:-1]) or last.startswith(e[:-1]):
                        return name
                elif rest == e or rest.endswith('.' + e):
                    return name
        return 'STATUS'

    def head(self, animal, compact):
        """The sex / age line, at its widest."""
        sexes = ['♀ ' + self.lang[P + 'sex.female'], '♂ ' + self.lang[P + 'sex.male'], self.lang[P + 'sex.none']]
        ages = [self.lang[P + 'age.adult'], self.lang[P + 'age.baby_grows'].replace('%s', '19:59')]
        s = max(sexes, key=self.width) + ' · ' + max(ages, key=self.width)
        if compact and self.tiers is not None and P + 'more' in self.lang:
            s += ' · ' + self.lang[P + 'more'].replace('%s', '12')
        return s

    def layout_rows(self, animal, compact):
        """Worst-case rows (texts) of the animal's own part of the tooltip."""
        lines = [(self.render(w, animal), self.tier(w)) for w in (self.widest(ks, animal) for ks, _ in self.lines_of(animal))]
        if self.tiers is None:                               # before: every line, one row each, never wrapped
            return [self.head(animal, compact)] + [t for t, _ in lines]
        rows = [self.head(animal, compact)]
        owner = [t for t, tr in lines if tr == 'OWNER']
        orders = [t for t, tr in lines if tr == 'ORDERS']
        status = [t for t, tr in lines if tr == 'STATUS']
        detail = [t for t, tr in lines if tr == 'DETAIL']
        worst = lambda xs, n: sorted(xs, key=self.width, reverse=True)[:n]  # noqa: E731
        owner_rows = []
        if owner:                                            # (JadeLines.emit)
            joined = ' · '.join(worst(owner, 1) + worst(orders, 2))
            if not orders or self.width(joined) <= WRAP:
                owner_rows = self.wrap(joined)
            else:
                owner_rows = self.wrap(worst(owner, 1)[0]) + self.wrap(' · '.join(worst(orders, 2)))
        elif orders:
            status = [' · '.join(worst(orders, 2))] + status
        rows += owner_rows
        if compact:
            top = worst(status, 1 if owner else 2)
            while True:
                srows = [r for t in pack(top, self.width) for r in self.wrap(t)]
                if len(top) <= 1 or 1 + len(owner_rows) + len(srows) <= COMPACT_MAX:
                    break
                top = top[:-1]
            return rows + srows
        drows = [r for t in pack(detail, self.width) for r in self.wrap(t)]
        kept = sorted(status, key=self.width, reverse=True)
        while True:
            srows = [r for t in kept for r in self.wrap(t)]
            if len(kept) <= 2 or 1 + len(owner_rows) + len(srows) + len(drows) <= DETAIL_MAX:
                break
            kept = kept[:-1]
        rows += srows + drows
        return rows[:DETAIL_MAX - 1] + ['…'] if len(rows) > DETAIL_MAX else rows


def pack(texts, width):
    """Short lines joined with " · " while the row stays within WRAP (JadeLines.pack)."""
    rows = []
    for t in texts:
        if rows and width(rows[-1] + ' · ' + t) <= WRAP:
            rows[-1] += ' · ' + t
        else:
            rows.append(t)
    return rows


def blocks_report(code):
    """The egg and lab machine tooltips at their widest: (compact rows, detailed rows)."""
    lang, out = code.lang, {}
    egg = code.render(P + 'egg.stage', 'egg').replace('12', '2', 1) + ' · ' + code.render(P + 'egg.time', 'egg')
    out['egg (any)'] = ([egg], [egg, lang[P + 'egg.sex_random']])
    status = max((lang[k] for k in lang if k.startswith('gui.prehistoricreborn.lab.status.')), key=code.width)
    egg_name = max((v for k, v in lang.items() if k.startswith('block.prehistoricreborn.') and k.endswith('_egg')), key=code.width)
    bar = '[icon] ♀ ' + lang[P + 'machine.progress'].replace('%s%%', '100%').replace('%s', '19:59')
    compact = code.wrap(status) + [bar] * 5 + ['Out: [icons]']
    detail = code.wrap(status) + [r for _ in range(5) for r in code.wrap('5. ' + egg_name) + [bar]] + ['In: [icons]', 'Out: [icons]']
    out['incubator, 5 eggs (worst)'] = (compact, detail)
    lane = lang[P + 'machine.lane'].replace('%s', '3') + ' [icon][icon] ' + lang[P + 'machine.progress'].replace('%s%%', '100%').replace('%s', '19:59')
    out['sequencer, 3 lanes (worst)'] = (code.wrap(status) + [lane] * 3 + ['Out: [icons]'], code.wrap(status) + [lane] * 3 + ['In: [icons]', 'Out: [icons]'])
    return out


def draw(code, title, rows, path):
    """A Jade-like box: dark translucent fill, a thin border, the name in white, a health row, then the rows."""
    from PIL import Image, ImageDraw
    S = 3
    f = code.font
    texts = [title, '♥♥♥♥♥♥♥♥♥♥ 100/100'] + rows
    w = max(f.width(t) for t in texts) + 8
    h = len(texts) * 10 + 6
    img = Image.new('RGBA', ((w + 16) * S, (h + 16) * S), (90, 110, 70, 255))
    d = ImageDraw.Draw(img)
    x0, y0 = 8 * S, 8 * S
    d.rectangle([x0, y0, x0 + w * S, y0 + h * S], fill=(16, 0, 16, 235), outline=(60, 20, 110, 255), width=S)
    col = [0xFFFFFF, 0xFF5555] + [0xAAAAAA] * len(rows)
    for i, t in enumerate(texts):
        f.draw(img, 8 + 4 + 1, 8 + 4 + i * 10 + 1, t, 0x3F3F3F, scale=S)    # the text shadow
        f.draw(img, 8 + 4, 8 + 4 + i * 10, t, col[i], scale=S)
    img.convert('RGB').save(path)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--root', default=os.path.abspath(os.path.join(HERE, '..', '..')))
    ap.add_argument('-v', action='store_true')
    ap.add_argument('--animal')
    ap.add_argument('--png')
    ap.add_argument('--top', type=int, default=15)
    a = ap.parse_args()
    code = Code(a.root)
    rows_all, problems = [], []
    for animal in code.animals:
        if a.animal and animal != a.animal:
            continue
        lines = code.lines_of(animal)
        rendered = [(k, code.render(k, animal), code.tier(k), o) for ks, o in lines for k in [code.widest(ks, animal)]]
        compact = code.layout_rows(animal, True)
        detail = code.layout_rows(animal, False)
        widest = max([code.width(t) for t in compact + detail] + [0])
        rows_all.append((animal, len(compact), len(detail), widest, len(lines)))
        if code.tiers is not None:
            if widest > WIDE:
                problems.append(f'{animal}: a row is {widest} px wide')
            if len(compact) > COMPACT_MAX:
                problems.append(f'{animal}: {len(compact)} lines in compact mode')
        if a.v or a.animal:
            print(f'== {animal} ({code.cls.get(animal)}): compact {len(compact)}, detailed {len(detail)}, widest {widest} px')
            for k, t, tr, o in rendered:
                print(f'   {code.width(t):4d} px {tr:7s} {k[len(P):]:38s} {t!r}  [{o}]')
            print('   compact :', compact)
            print('   detailed:', detail)
    lw = sorted(((code.width(code.render(k, a2)), k, code.render(k, a2)) for a2 in code.animals for ks, _ in code.lines_of(a2) for k in ks),
                reverse=True)
    seen, wide = set(), []
    for w, k, t in lw:
        if k not in seen:
            seen.add(k)
            wide.append((w, k, t))
    mode = 'before (no compact mode: every line always shown)' if code.tiers is None else 'compact by default, Shift for details'
    print(f'Jade audit of {a.root}: {mode}')
    print(f'{len(rows_all)} animals; lines wider than {WIDE} px as one row: {sum(1 for w, _, _ in wide if w > WIDE)} of {len(wide)} keys'
          + ('' if code.tiers is None else f' (all wrapped at {WRAP} px)'))
    print(f'\nworst animals (rows under Jade\'s name + health; upper bounds):')
    print(f'  {"animal":22s} compact detailed widest-row  lines-it-can-show')
    for animal, c, d, w, n in sorted(rows_all, key=lambda r: (-r[1], -r[2], -r[3]))[:a.top]:
        print(f'  {animal:22s} {c:7d} {d:8d} {w:7d} px {n:6d}')
    print(f'\nwidest lines (as rendered, one row each):')
    for w, k, t in wide[:a.top]:
        print(f'  {w:4d} px  {k[len(P):]:36s} {t}')
    print('\nblocks:')
    if code.tiers is None:
        print('  (the old egg / machine layout: see the code; not modelled)')
    else:
        for name, (crows, drows) in blocks_report(code).items():
            print(f'  {name}: compact {len(crows)} rows, detailed {len(drows)}, widest {max(code.width(r) for r in crows + drows)} px')
            if a.v:
                for r in drows:
                    print(f'     {code.width(r):4d} {r}')
    if a.png:
        os.makedirs(a.png, exist_ok=True)
        for animal in (a.animal.split(',') if a.animal else ['mammoth', 'titanis', 'elasmotherium', 'velociraptor', 'beelzebufo']):
            name = code.lang.get('entity.prehistoricreborn.' + animal, animal)
            draw(code, name, code.layout_rows(animal, True), os.path.join(a.png, f'{animal}_compact.png'))
            draw(code, name, code.layout_rows(animal, False), os.path.join(a.png, f'{animal}_detailed.png'))
        print(f'pictures in {a.png}')
    if problems:
        print('\nPROBLEMS:')
        for p in problems:
            print('  ' + p)
    print(f'\n{len(problems)} problems')
    sys.exit(1 if problems else 0)


if __name__ == '__main__':
    main()
