"""The machine menus' layout: one table that both the menu art (tools/lab_art/menus.py) and the game read.

versions/1.21.1/common/src/main/java/com/prehistoricreborn/lab/LabLayouts.java is generated from it (`python tools/lab_art/layout.py`).

Every menu is 176 x 194: a title bar, the machine's panel (its slots, progress arrows and a status screen) and the
player's inventory. Slot positions are the top-left corner of the 16 x 16 item area, as in Minecraft.

Roles: INPUT, OUTPUT, ENV (the incubator's nesting material), LANE (an incubator egg: in and out).
Mode: -1 = always shown; 0 = only in Combinator mode, 1 = only in Hybridizer mode.
Hint: the silhouette shown in the slot while it is empty (an index into HINTS), or None.
"""
import os

WIDTH, HEIGHT = 176, 194
INV_X, INV_Y, HOTBAR_Y = 8, 112, 170          # the player inventory's first slot, its hotbar
LABEL_Y = HEIGHT - 94                         # "Inventory"
TITLE_Y = 7
HEADER = (4, 4, 168, 14)                      # x, y, w, h: the title bar
STRIPES = (4, 18, 168, 4)                     # the hazard stripes under it
PANEL = (6, 24, 164, 74)                      # the machine's panel
MONITOR = (10, 83, 156, 13)                   # the status screen
MODE_BUTTON = (154, 5, 16, 12)                # the Combinator / Hybridizer switch, in the title bar

HINTS = ['blood', 'disc', 'tube', 'nucleotides', 'dna', 'petri', 'syringe', 'embryo', 'egg', 'peat']
HINT_ITEMS = {'blood': 'blood_sample', 'disc': 'storage_disc', 'tube': 'empty_test_tube', 'nucleotides': 'dna_nucleotides',
              'dna': 'dna', 'petri': 'petri_dish', 'syringe': 'empty_syringe', 'embryo': 'embryo_syringe',
              'egg': 'minecraft:egg', 'peat': 'peat_moss'}

# the incubator's eggs: an arc of five, each with a progress bar and a temperature slider under it
EGGS = [(28, 34), (54, 29), (80, 26), (106, 29), (132, 34)]
EGG_BAR = (-1, 19, 18, 4)                     # relative to the egg slot: x, y, w, h (the fill is 16 x 2 inside)
EGG_SLIDER = (-3, 25, 22, 5)                  # relative to the egg slot

SLOTS = {
    # 0 Blood Sample, 1 Storage Disc -> 2..5 (the DNA disc, the empty test tube)
    'dna_extractor': [(40, 29, 'INPUT', -1, 'blood'), (40, 53, 'INPUT', -1, 'disc'),
                      (106, 32, 'OUTPUT'), (124, 32, 'OUTPUT'), (106, 50, 'OUTPUT'), (124, 50, 'OUTPUT')],
    # three lanes: (Blood Sample, Storage Disc) -> disc;  slots 0/1, 2/3, 4/5 -> 6, 7, 8
    'dna_sequencer': [(34, 26 + 19 * (i // 2), 'INPUT', -1, 'blood') if i % 2 == 0 else (56, 26 + 19 * (i // 2), 'INPUT', -1, 'disc')
                      for i in range(6)] + [(116, 26 + 19 * i, 'OUTPUT') for i in range(3)],
    # 0..7 hybridizer discs, 8 / 9 combinator discs, 10 hybridizer output, 11 combinator output
    'dna_combinator_hybridizer': [(17 + 18 * i, 28, 'INPUT', 1, 'disc') for i in range(8)]
                                 + [(30, 46, 'INPUT', 0, 'disc'), (60, 46, 'INPUT', 0, 'disc'),
                                    (80, 63, 'OUTPUT', 1), (122, 46, 'OUTPUT', 0)],
    # 0 DNA disc (kept), 1 Empty Test Tube, 2 DNA Nucleotides -> 3..6 DNA
    'dna_synthesizer': [(40, 29, 'INPUT', -1, 'disc'), (28, 53, 'INPUT', -1, 'tube'), (52, 53, 'INPUT', -1, 'nucleotides')]
                       + [(106 + 18 * i, 32 + 18 * j, 'OUTPUT') for j in range(2) for i in range(2)],
    # 0 DNA, 1 Petri Dish, 2 Empty Syringe -> 3..6 Embryo Syringe
    'embryonic_machine': [(40, 29, 'INPUT', -1, 'dna'), (28, 53, 'INPUT', -1, 'petri'), (52, 53, 'INPUT', -1, 'syringe')]
                         + [(106 + 18 * i, 32 + 18 * j, 'OUTPUT') for j in range(2) for i in range(2)],
    # 0 Embryo Syringe, 1 Egg -> 2 the dinosaur's egg (a large output slot)
    'embryo_calcification_machine': [(40, 29, 'INPUT', -1, 'embryo'), (40, 53, 'INPUT', -1, 'egg'), (112, 41, 'OUTPUT')],
    # five eggs, then the nesting material
    'incubator': [(x, y, 'LANE', -1, 'egg') for x, y in EGGS] + [(80, 63, 'ENV', -1, 'peat')],
}
BIG_OUTPUT = {'embryo_calcification_machine': 2}       # slot drawn as a 26 x 26 frame

# the progress arrows per screen: (x, y, type, lane). Types: 0 = right arrow 24 x 17, 1 = small right arrow 20 x 13,
# 2 = down arrow 17 x 14. The combinator / hybridizer has one screen per mode.
ARROW_SIZE = {0: (24, 17), 1: (20, 13), 2: (17, 14)}
ARROWS = {
    'dna_extractor': [(70, 41, 0, 0)],
    'dna_sequencer': [(84, 27 + 19 * i, 1, i) for i in range(3)],
    'dna_combinator': [(88, 46, 0, 0)],
    'dna_hybridizer': [(80, 46, 2, 0)],
    'dna_synthesizer': [(74, 41, 0, 0)],
    'embryonic_machine': [(74, 41, 0, 0)],
    'embryo_calcification_machine': [(70, 41, 0, 0)],
    'incubator': [],
}
SCREENS = list(ARROWS)                                    # one texture each: textures/gui/lab/menu_<screen>.png


def screen_kind(screen):
    return 'dna_combinator_hybridizer' if screen in ('dna_combinator', 'dna_hybridizer') else screen


def screen_mode(screen):
    return {'dna_combinator': 0, 'dna_hybridizer': 1}.get(screen, -1)


def slots(kind):
    """(x, y, role, mode, hint) for every slot of a machine."""
    out = []
    for s in SLOTS[kind]:
        x, y, role = s[:3]
        mode = s[3] if len(s) > 3 else -1
        hint = s[4] if len(s) > 4 else None
        out.append((x, y, role, mode, hint))
    return out


ROLE_IDS = {'INPUT': 0, 'OUTPUT': 1, 'ENV': 2, 'LANE': 3}


def emit_java():
    root = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
    path = os.path.join(root, 'versions/1.21.1/common/src/main/java/com/prehistoricreborn/lab/LabLayouts.java')
    L = [
        'package com.prehistoricreborn.lab;',
        '',
        'import java.util.Map;',
        '',
        '/** GENERATED by tools/lab_art/layout.py - do not edit: the machine menus\' layout (slots, arrows, status screen). */',
        'public final class LabLayouts {',
        '    public static final int ROLE_INPUT = 0, ROLE_OUTPUT = 1, ROLE_ENV = 2, ROLE_LANE = 3;',
        f'    public static final int WIDTH = {WIDTH}, HEIGHT = {HEIGHT}, INV_X = {INV_X}, INV_Y = {INV_Y}, HOTBAR_Y = {HOTBAR_Y};',
        f'    public static final int LABEL_Y = {LABEL_Y}, TITLE_Y = {TITLE_Y};',
        '    /** x, y, w, h */',
        f'    public static final int[] MONITOR = {{{", ".join(map(str, MONITOR))}}};',
        f'    public static final int[] MODE_BUTTON = {{{", ".join(map(str, MODE_BUTTON))}}};',
        f'    public static final int[] EGG_BAR = {{{", ".join(map(str, EGG_BAR))}}};',
        f'    public static final int[] EGG_SLIDER = {{{", ".join(map(str, EGG_SLIDER))}}};',
        '    /** Arrow types: {width, height}; type 2 fills downwards. */',
        '    public static final int[][] ARROW_SIZE = {' + ', '.join('{%d, %d}' % ARROW_SIZE[k] for k in sorted(ARROW_SIZE)) + '};',
        '    /** The slot hints\' order on the sprite sheet (row at v = 64, 16 px each). */',
        '    public static final String[] HINTS = {' + ', '.join(f'"{h}"' for h in HINTS) + '};',
        '',
        '    /** Per machine, its slots in block-entity order: {x, y, role, mode, hint (-1 = none)}. */',
        '    public static final Map<String, int[][]> SLOTS = Map.ofEntries(',
    ]
    entries = []
    for kind in SLOTS:
        arr = ', '.join('{%d, %d, %d, %d, %d}' % (x, y, ROLE_IDS[role], mode, HINTS.index(hint) if hint else -1)
                        for x, y, role, mode, hint in slots(kind))
        entries.append(f'            Map.entry("{kind}", new int[][]{{{arr}}})')
    L.append(',\n'.join(entries))
    L += ['    );', '', '    /** Per screen (a machine; the combinator / hybridizer has two), its progress arrows: {x, y, type, lane}. */',
          '    public static final Map<String, int[][]> ARROWS = Map.ofEntries(']
    entries = []
    for screen, arrows in ARROWS.items():
        arr = ', '.join('{%d, %d, %d, %d}' % a for a in arrows)
        entries.append(f'            Map.entry("{screen}", new int[][]{{{arr}}})')
    L.append(',\n'.join(entries))
    L += ['    );', '', '    /** The incubator\'s egg slots, left to right. */',
          '    public static final int[][] EGGS = {' + ', '.join('{%d, %d}' % e for e in EGGS) + '};',
          '', '    private LabLayouts() {}', '}', '']
    with open(path, 'w') as f:
        f.write('\n'.join(L))
    print('wrote', path)


if __name__ == '__main__':
    emit_java()
