"""Part lists a generated model needs for cheap rendering, written into its constructor.

- Lit parts: the glow layer redraws the model with the *_glow.png texture, which is transparent almost everywhere.
  Only the parts with a visible texel are drawn in that pass (the model skips the rest), so the eye-shine costs a
  handful of cubes instead of the whole animal. A part counts as lit when any texel of any of its cubes is visible
  in ANY of the animal's glow textures, so every skin keeps its full glow.
- Teeth (parts named tooth*): skipped when the animal is seen from far off, where they would be a pixel or two.

emit_java.py calls fill() on the source it writes; to refresh an existing model (after repainting its glow textures):
    python tools/model_generator/part_lists.py versions/1.21.1/common/src/main/java/com/prehistoricreborn/client/model/OviraptorModel.java
"""
import os
import re
import sys

import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
TEXTURES = os.path.join(HERE, '..', '..', 'shared', 'resources', 'assets', 'prehistoricreborn', 'textures', 'entity')
PART = re.compile(r'm\.put\("(\w+)", m\.get\("(\w+)"\)\.addOrReplaceChild\("\w+", CubeListBuilder\.create\(\)(.*?), PartPose')
CUBE = re.compile(r'\.texOffs\((\d+), (\d+)\)\.addBox\([-\d.]+F, [-\d.]+F, [-\d.]+F, ([\d.]+)F, ([\d.]+)F, ([\d.]+)F\)')
GLOW_INIT = re.compile(r'this\.unlitParts = unlit\(this\.allParts(?:, [^;]*)?\);')
TEETH_INIT = re.compile(r'this\.teeth = new ModelPart\[\]\{[^;]*\};|this\.teeth = new ModelPart\[0\];')


def lit_parts(src, tex_dir):
    """Names of the parts (in model order) with a visible texel in any *_glow.png of tex_dir; None if no glow textures."""
    tw, th = map(int, re.search(r'LayerDefinition\.create\(meshDefinition, (\d+), (\d+)\)', src).groups())
    glows = [np.asarray(Image.open(os.path.join(tex_dir, f)).convert('RGBA'))[..., 3] > 0
             for f in sorted(os.listdir(tex_dir)) if f.endswith('_glow.png')]
    if not glows:
        return None
    lit = np.logical_or.reduce([g for g in glows if g.shape == glows[0].shape])
    sy, sx = lit.shape[0] / th, lit.shape[1] / tw
    names = []
    for name, _parent, cubes in PART.findall(src):
        for u, v, w, h, d in CUBE.findall(cubes):
            u, v, w, h, d = int(u), int(v), float(w), float(h), float(d)
            # a cube's UV box: (d, h) side, (w, h) front, (d, h) side, (w, h) back, with the top/bottom above
            x0, x1 = int(u * sx), int(np.ceil((u + 2 * d + 2 * w) * sx))
            y0, y1 = int(v * sy), int(np.ceil((v + d + h) * sy))
            if lit[y0:y1, x0:x1].any():
                names.append(name)
                break
    return names


def chain(src, name):
    parents = {n: p for n, p, _ in PART.findall(src)}
    path = []
    while name != '__mesh__':
        path.append(name)
        name = parents[name]
    return 'root' + ''.join(f'.getChild("{n}")' for n in reversed(path))


def fill(src, tex_dir):
    """The model source with its lit parts and teeth written into the constructor."""
    names = lit_parts(src, tex_dir)
    if names is None:            # no glow textures: nothing is skipped
        init = 'this.unlitParts = unlit(this.allParts);'
    else:
        init = 'this.unlitParts = unlit(this.allParts, ' + ', '.join(chain(src, n) for n in names) + ');'
    assert GLOW_INIT.search(src) and TEETH_INIT.search(src), 'template without the unlitParts / teeth lines'
    src = GLOW_INIT.sub(lambda _: init, src, count=1)
    teeth = [n for n, _p, _c in PART.findall(src) if n.startswith('tooth')]
    teeth_init = ('this.teeth = new ModelPart[]{' + ', '.join(chain(src, n) for n in teeth) + '};') if teeth \
        else 'this.teeth = new ModelPart[0];'
    return TEETH_INIT.sub(lambda _: teeth_init, src, count=1), names


def tex_dir_for(src):
    layer = re.search(r'fromNamespaceAndPath\(PrehistoricReborn\.MODID, "(\w+)"\), "main"', src).group(1)
    return os.path.join(TEXTURES, layer)


if __name__ == '__main__':
    for path in sys.argv[1:]:
        src = open(path).read()
        out, names = fill(src, tex_dir_for(src))
        open(path, 'w').write(out)
        print(os.path.basename(path), 'lit parts:', names)
