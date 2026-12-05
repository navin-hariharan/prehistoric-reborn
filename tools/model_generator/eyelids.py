"""Fits each animal's upper eyelids to its eyes: the LID_* constants of a generated model (the shared rigs' lids()).

The shared rigs shut an eye by sliding the upper lid down 2.25 units (the Indominus' lid, modelled resting on the brow
just above its eye). Many later heads model the lid over the eye instead (a big eye in a small head: the pterosaurs,
the penguin, the small ornithopods, the mammals...), so a slide-only lid left those eyes half or wholly covered all the
time - the animal walked about with its eyes shut. Here each lid is measured against its eye (the head's cubes
painted "eye") and, when the open lid would cover more than FOLD_OVER of the eye, it FOLDS instead of sliding: it hangs
from its top edge under the brow and is scaled to a thin fold (LID_OPEN of its height, its lower edge OPEN_OVER of the
eye's height below the eye's top) when open, stretched down to the eye's lower edge (LID_SHUT) to shut, and pulled up
to the eye's top edge when wide (LID_WIDE). A lid that slides slides at least far enough to reach the eye's lower edge
(LID_SLIDE; 2.25 left some eyes a third open asleep; a lid shorter than its eye stretches to LID_SHUT as it shuts),
and a lid lying inside the eye's surface is set out over it
(LID_OUT: those never blinked). A lid with parts on it (the Beelzebufo's horns: the slide), or a cover tucked in behind
the eye (the Leaellynasaura's, slid out by its poser), is left alone.

emit_java.py fills %%LIDS%% from the parts it writes; to refit an existing model in place:
    python tools/model_generator/eyelids.py versions/1.21.1/common/src/main/java/.../PteranodonModel.java geometry_pteranodon
"""
import os
import re
import sys

FOLD_OVER = 0.2     # an open lid covering more of the eye than this folds
OPEN_OVER = 0.1     # how far an open (folded) lid comes down over the eye, of the eye's height
LIDS = re.compile(r"    private static final boolean LID_FOLD = [^\n]*\n(?:    private static final float LID_[^\n]*\n)*")


def f(v):
    return f"{float(v):.4f}F".replace("-0.0000F", "0.0000F")


def fit(parts):
    """The LID_* values (dict) for the model's parts (geometry dicts: name, parent, pivot, rot, cubes[mat]); None: the
    defaults (the shared rig's 2.25 slide)."""
    byname = {p["name"]: p for p in parts}
    lid = byname.get("eyelidL")
    if lid is None or not lid["cubes"] or lid["parent"] != "head" or any(abs(r) > 1e-6 for r in lid["rot"]):
        return None
    if any(p["parent"] == "eyelidL" for p in parts):                         # parts on the lid (horns): keep the slide
        return None
    eyes = []                                                                  # the left eye's cubes, in the head's frame
    for p in parts:
        if p["name"] == "head":
            o = (0.0, 0.0, 0.0)
        elif p["parent"] == "head" and not any(abs(r) > 1e-6 for r in p["rot"]):
            o = p["pivot"]
        else:
            continue
        for c in p["cubes"]:
            if c["mat"] == "eye" and o[0] + c["x"] + c["w"] / 2 > 0:
                eyes.append((o[0] + c["x"], o[1] + c["y"], o[2] + c["z"], c["w"], c["h"], c["d"]))
    if not eyes:
        return None
    ex, ey, ez, ew, eh, ed = max(eyes, key=lambda e: e[4] * e[5])        # the eye's side (the biggest face)
    c = lid["cubes"][0]
    px, py, pz = lid["pivot"]
    if len(lid["cubes"]) != 1 or abs(c["y"]) > 1e-6:
        return None
    outer = px + c["x"] + c["w"]
    if outer <= ex + 0.01:                    # a cover tucked in behind the eye (slid out by a poser): left alone
        return None
    out = max(0.0, ex + ew + 0.05 - outer)    # a lid that lay inside the eye's face never showed: set out over it
    top, h = py + c["y"], c["h"]
    over = (top + h - ey) / eh                # how much of the eye the open lid covers
    if over <= FOLD_OVER:
        slide = max(2.25, ey + eh - (top + h))   # the slide: at least far enough to reach the eye's lower edge ...
        shut = 1.0
        if top + slide > ey + 0.05:              # ... but a lid shorter than its eye would bare the eye's top: it stops
            slide = max(0.0, ey - top)           # at the eye's top edge and stretches down to the lower one
            shut = (ey + eh - (top + slide)) / h
        return dict(fold=False, rise=0.0, open=1.0, shut=shut, wide=0.0, slide=slide, out=out)
    rise = min(0.0, ey - top)                 # (a lid whose top is below the eye's)
    top += rise
    opn = max(0.05, (ey + OPEN_OVER * eh - top) / h)
    shut = (ey + eh - top) / h
    wide = max(0.0, opn - max(0.05, (ey - top) / h))
    return dict(fold=True, rise=rise, open=opn, shut=shut, wide=wide, slide=0.0, out=out)


DEFAULT = dict(fold=False, rise=0.0, open=1.0, shut=1.0, wide=0.0, slide=2.25, out=0.0)


def constants(parts):
    k = fit(parts) or DEFAULT
    return ("    private static final boolean LID_FOLD = %s;   // the eyelids (eyelids.py): fold (true) or slide (false)\n"
            "    private static final float LID_SLIDE = %s, LID_OUT = %s;\n"
            "    private static final float LID_RAISE = %s, LID_OPEN = %s, LID_SHUT = %s, LID_WIDE = %s;\n"
            % ("true" if k["fold"] else "false", f(k["slide"]), f(k["out"]), f(k["rise"]), f(k["open"]), f(k["shut"]), f(k["wide"])))


def fill(src, parts):
    """The source with its LID_* constants (re)written."""
    text = constants(parts)
    if "%%LIDS%%\n" in src:
        return src.replace("%%LIDS%%\n", text)
    if LIDS.search(src):
        return LIDS.sub(lambda m: text, src, count=1)
    raise SystemExit("no %%LIDS%% / LID_FOLD in the source")


if __name__ == "__main__":
    import importlib, io, contextlib
    java, geom = sys.argv[1], sys.argv[2]
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    with contextlib.redirect_stdout(io.StringIO()):
        G = importlib.import_module(geom)
    src = open(java).read()
    out = fill(src, G.PARTS)
    open(java, "w").write(out)
    print(os.path.basename(java), geom, fit(G.PARTS))
