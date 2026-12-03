"""The Targeting Laser's 3D model (held in the hand): models/item/targeting_laser.json + textures/item/targeting_laser_model.png.

Built side-on (emitter to -x, grip down), then every element is turned -45 degrees about Z around the centre: the
emitter lies along the same diagonal as the arrow in the vanilla bow sprite (head at the top-left) and the grip along
the lower limb - so with the bow's hand transforms it points forward when you aim (it is aimed with the bow pose). usage: python3 targeting_laser_3d.py
"""
import json, os, random
from PIL import Image, ImageDraw

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), '..', '..'))
ASSETS = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'prehistoricreborn')
TEX = 'prehistoricreborn:item/targeting_laser_model'
rnd = random.Random(7)

# ---------------------------------------------------------------- texture: 32 x 32, one 8 x 8 swatch per material
SW = {  # material -> (swatch x, y) in px, base colour
    'body':   ((0, 0),   (58, 62, 70)),
    'body2':  ((8, 0),   (44, 47, 54)),
    'metal':  ((16, 0),  (112, 118, 128)),
    'grip':   ((24, 0),  (26, 27, 30)),
    'lens':   ((0, 8),   (235, 30, 26)),
    'led':    ((8, 8),   (226, 160, 40)),
    'screen': ((16, 8),  (40, 170, 120)),
    'glass':  ((24, 8),  (70, 120, 150)),
}
img = Image.new('RGBA', (32, 32), (0, 0, 0, 0))
px = img.load()
for name, ((sx, sy), (r, g, b)) in SW.items():
    for y in range(8):
        for x in range(8):
            n = rnd.randint(-6, 6)
            shade = 8 if y == 0 or x == 0 else -10 if y == 7 or x == 7 else 0      # a bevel
            if name == 'grip' and (x + y) % 3 == 0: n -= 8                            # rubber texture
            if name == 'lens':
                d = ((x - 3.5) ** 2 + (y - 3.5) ** 2) ** 0.5
                shade = int(60 - d * 18)                                              # bright centre
            if name == 'screen' and y in (2, 5) and 1 <= x <= 6: shade += 40           # read-out lines
            c = tuple(max(0, min(255, v + n + shade)) for v in (r, g, b))
            px[sx + x, sy + y] = c + (255,)
# the body's side panel (16 x 8 px at 0,16): plates, a seam, rivets and the little screen
d = ImageDraw.Draw(img)
for y in range(8):
    for x in range(16):
        n = rnd.randint(-5, 5)
        shade = 10 if y == 0 else -12 if y == 7 else 0
        r, g, b = SW['body'][1]
        px[x, 16 + y] = (r + n + shade, g + n + shade, b + n + shade, 255)
for y in range(1, 7):
    px[10, 16 + y] = (30, 32, 36, 255)                                                 # panel seam
for (x, y) in ((1, 1), (1, 6), (9, 1), (9, 6), (14, 1), (14, 6)):
    px[x, 16 + y] = (130, 136, 146, 255)                                               # rivets
for y in range(2, 6):
    for x in range(3, 8):
        px[x, 16 + y] = (40, 175, 125, 255) if not (y == 3 and x % 2) else (150, 240, 200, 255)   # the screen
img.save(os.path.join(ASSETS, 'textures', 'item', 'targeting_laser_model.png'))


def uv(mat):
    (sx, sy), _ = SW[mat]
    return [sx / 2, sy / 2, sx / 2 + 4, sy / 2 + 4]


SIDE = [0, 8, 8, 12]                       # the side panel, in UV units (16 per 32 px)
# ---------------------------------------------------------------- geometry, side-on (x: emitter at +x, y: up, z: depth)
boxes = [
    # (name, from, to, material, side material for north/south or None)
    ('body',        (3, 8, 6.5),      (13, 12, 9.5),     'body', 'side'),
    ('body_bottom', (4, 7.2, 6.8),    (12, 8, 9.2),      'body2', None),
    ('rear_cap',    (2.2, 8.4, 6.8),  (3, 11.6, 9.2),    'body2', None),
    ('emitter',     (13, 8.6, 6.9),   (15, 11.4, 9.1),   'metal', None),
    ('emitter_ring',(15, 8.9, 7.2),   (15.6, 11.1, 8.8), 'body2', None),
    ('lens',        (15.6, 9.3, 7.6), (16.0, 10.7, 8.4), 'lens', None),
    ('sight',       (7.5, 12, 7),     (11.5, 14, 9),     'body2', None),
    ('sight_glass', (11.5, 12.4, 7.4),(11.9, 13.6, 8.6), 'glass', None),
    ('sight_rear',  (7.1, 12.4, 7.4), (7.5, 13.6, 8.6),  'glass', None),
    ('rail',        (4, 12, 7.6),     (7.5, 12.6, 8.4),  'metal', None),
    ('grip_top',    (5.6, 4.8, 6.9),  (8.6, 7.2, 9.1),   'grip', None),
    ('grip_low',    (4.8, 1.8, 6.9),  (7.8, 4.8, 9.1),   'grip', None),
    ('grip_cap',    (4.6, 1.2, 6.8),  (8.0, 1.8, 9.2),   'body2', None),
    ('led',         (5.6, 2.2, 9.1),  (6.8, 3.2, 9.3),   'led', None),
    ('trigger',     (9, 6, 7.6),      (9.8, 7.2, 8.4),   'metal', None),
    ('guard',       (8.6, 5, 7.7),    (11.2, 5.5, 8.3),  'body2', None),
    ('guard_front', (10.7, 5.5, 7.7), (11.2, 7.2, 8.3),  'body2', None),
    ('screen_top',  (4.4, 12, 6.8),   (6.6, 12.25, 9.2), 'screen', None),
]
elements = []
for name, f, t, mat, side in boxes:
    f, t = (16 - t[0], f[1], f[2]), (16 - f[0], t[1], t[2])        # mirrored: the emitter to -x
    faces = {}
    for face in ('north', 'south', 'east', 'west', 'up', 'down'):
        if side and face in ('north', 'south'):
            faces[face] = {'uv': SIDE, 'texture': '#tex'}
        else:
            faces[face] = {'uv': uv(mat), 'texture': '#tex'}
    elements.append({'name': name, 'from': list(f), 'to': list(t),
                     'rotation': {'angle': -45, 'axis': 'z', 'origin': [8, 8, 8]}, 'faces': faces})

model = {
    'gui_light': 'front',
    'textures': {'tex': TEX, 'particle': 'prehistoricreborn:item/targeting_laser'},
    'elements': elements,
    'display': {  # the bow's (it is aimed like one), and the flat item's for the rest
        'thirdperson_righthand': {'rotation': [-80, 260, -40], 'translation': [-1, -2, 2.5], 'scale': [0.9, 0.9, 0.9]},
        'thirdperson_lefthand': {'rotation': [-80, -280, 40], 'translation': [-1, -2, 2.5], 'scale': [0.9, 0.9, 0.9]},
        'firstperson_righthand': {'rotation': [0, -90, 25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.68, 0.68, 0.68]},
        'firstperson_lefthand': {'rotation': [0, 90, -25], 'translation': [1.13, 3.2, 1.13], 'scale': [0.68, 0.68, 0.68]},
        'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.5, 0.5, 0.5]},
        'head': {'rotation': [0, 180, 0], 'translation': [0, 13, 7], 'scale': [1, 1, 1]},
        'fixed': {'rotation': [0, 180, 0], 'translation': [0, 0, 0], 'scale': [1, 1, 1]},
        'gui': {'rotation': [15, 160, 0], 'translation': [0, 0, 0], 'scale': [0.95, 0.95, 0.95]},
    },
}
with open(os.path.join(ASSETS, 'models', 'item', 'targeting_laser.json'), 'w') as fh:
    json.dump(model, fh, indent=2)
print(len(elements), 'elements')
