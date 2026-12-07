"""Every position on the guidebook's 576 x 320 canvas. gen.py writes it to assets/prehistoricreborn/guidebook/
layout.json; client/guidebook/GuideLayout.java and preview.py both read that file, so the screen and the offline
preview draw from the same numbers. A rect is [x, y, w, h]; a point [x, y]."""

LAYOUT = {
    'canvas': [576, 320],
    'page_left': [58, 18, 216, 262],          # the text column of each page
    'page_right': [302, 18, 216, 262],
    'tabs': {'x': 532, 'x_on': 529, 'y': 20, 'step': 24, 'w': 46, 'h': 23, 'icon_dx': 24, 'icon_dy': 3},
    'left_tabs': {'x': 0, 'x_on': 3, 'y': 40, 'step': 26, 'w': 46, 'h': 23, 'icon_dx': 6, 'icon_dy': 3},
    'bookmarks': {'stamps': [160, 290], 'search': [186, 290], 'w': 22, 'h': 30, 'icon_dx': 6, 'icon_dy': 12},
    'arrow_prev': [62, 300, 26, 16],
    'arrow_next': [488, 300, 26, 16],
    'close': [554, 2, 16, 16],
    'ribbon': [70, 14, 196, 24],               # the big name banner on a left page
    'banner_left': [106, 16, 120, 16],         # a small heading banner, centred on a page
    'banner_right': [350, 16, 120, 16],
    'text_line': 10,                            # line height of scale-1 text
    'profile': {
        'diet': [62, 45], 'era_label': [196, 45],
        'clip': [57, 50],
        'polaroid': [60, 56, 122, 92], 'photo': [65, 61, 112, 72], 'temper': [164, 134],
        'era_card': [194, 56, 72, 62], 'era_scene': [201, 61, 58, 40], 'era_name': [230, 105], 'era_when': [230, 112],
        'where': [194, 124, 76],
        'stats': [62, 152], 'stat_step': 10, 'stat_value_x': 156,
        'drops_label': [196, 145], 'drops_card': [194, 156, 72, 44],
        'divider': [93, 202],
        'summary': [60, 214, 212, 6],            # x, y, width, max lines
        'facts': [304, 24, 208], 'fact_gap': 5,
        'sketch': [302, 122, 216, 84], 'size_caption': [410, 210],
        'flavour': [306, 226, 206, 5],
    },
    'abilities': {'top': 46, 'icon_x': 60, 'name_x': 86, 'text_w': 186, 'text_scale': 0.75, 'gap': 7, 'bottom': 278},
    'skins': {'top': 40, 'x': 306, 'step_x': 54, 'step_y': 52, 'per_row': 4, 'frame': [50, 38], 'image': [46, 32]},
    'taming': {'gap': 8, 'text_scale': 0.85, 'text_w': 212},
    'genetics': {
        'tier': [228, 42], 'intro': [60, 46, 160], 'rows': [62, 62], 'row_step': 24, 'slot': 20,
        'why': [60, 206, 212, 0.75],
        'repro': [306, 42, 208, 0.85], 'egg': [306, 76], 'egg_text': [330, 77, 186, 0.75],
        'used_label': [306, 126], 'used': [306, 138, 106, 16],     # chips: x, y, column width, row height
    },
    'notes': {'lines_top': 24, 'line': 10, 'bottom': 274, 'first_top': 44},
    'index': {'cols': [64, 134, 204], 'cols_right': [308, 378, 448], 'rows': [46, 122, 198], 'frame': [58, 54],
              'photo': [3, 3, 52, 38], 'caption_y': 45, 'counter': [512, 24]},
    'guide': {'intro': [60, 46, 212, 0.85], 'cards': [60, 92], 'card': [98, 26], 'card_step': [108, 32],
              'contents': [304, 40], 'contents_step': 22},
    'lab': {'steps': [60, 46], 'step_h': 28, 'text_x': 82, 'text_w': 190, 'text_scale': 0.75,
            'rows_top': [40, 24], 'row_h': 24},
    'stamps': {'progress': [60, 44, 212], 'top': [58, 24], 'cols': [60, 166], 'cols_right': [304, 410], 'row': 32,
               'frame': [36, 28], 'name_dx': 40, 'stamp_dy': 11},
    'search': {'box': [70, 44, 150, 18], 'rows_top': [72, 24], 'row': 20, 'bottom': 276},
    'popup': {'image': [88, 44, 400, 224], 'caption': [288, 276]},
    'sheet': {'photo': [0, 0, 112, 72], 'thumb': [112, 0, 52, 38], 'sketch': [0, 72, 216, 84], 'skin0': [0, 158], 'skin': [46, 32],
              'skin_step': [50, 34], 'skins_per_row': 5, 'size': [256, 256], 'popup': [400, 224]},
}
