"""Shared HADROSAUR rig for the model generator (Parasaurolophus first; the Corythosaurus, Lambeosaurus and Edmontosaurus
reuse it). It is the QUADRUPED rig (quadruped_rig.py - same part names, same leg / tail / neck helpers, so everything
QuadrupedModel animates is there) plus what a duck-bill needs, animated by HadrosaurModel.java.tpl:

 - FACULTATIVE BIPEDALISM: a hadrosaur grazes and walks on all fours (long hind legs, slender fore legs that end in a
   hoof-like "mitten" hand, so the back slopes down to the shoulders) and rises onto its hind legs to run, to call and
   to browse high. The template pitches the trunk up about the hips by RIG["BIPED_PITCH"] (worked out here so that the
   hands clear the ground), folds the arms and lets the hind legs alone carry the stride; the tail is held out level
   as a counterweight and the neck straightens.
 - the DUCK BILL (duck_bill): a long, flattened, broad-tipped beak of keratin over a toothless front; the cheeks behind
   hold the dental battery (the jaws grind side to side when it chews - the template animates the jaw).
 - the CREST (crest_chain): a chain of parts named crest1..crestN growing from the skull roof (group "crest"); a
   Parasaurolophus' long backswept tube, a Corythosaurus' tall helmet (build it with fins on crest1), a Lambeosaurus'
   hatchet + spur, an Edmontosaurus' fleshy comb (one short part, or none at all - the chain may be empty). Hatchlings
   show only a small bump (the template shrinks it). The crest is the animal's voice: in the CALL (the ROAR action)
   the head goes up and back so the crest points down the back, and the chest heaves.

Use it exactly like quadruped_rig (see geometry_parasaurolophus.py):

    import hadrosaur_rig as H
    from hadrosaur_rig import part, cube, bevel, ellipsoid, taper, scute, q
    PARTS, BYNAME = H.PARTS, H.BYNAME
    ... torso, neck1..N, head (H.duck_bill(head, ...), H.crest_chain(...)) ...
    H.hind_legs(...); H.fore_legs(...); H.tail_chain(...)
    EYES = [...]; H.finish(); RIG = H.rig_info()

and in build.py set the species' flag and variants; emit with HadrosaurModel.java.tpl.
"""
import math

import quadruped_rig as Q
from quadruped_rig import (PARTS, BYNAME, part, cube, bevel, ellipsoid, taper, scute, q, rng, frange, surface_top,
                           surface_x, world, hind_legs, fore_legs, tail_chain, finish)

__all__ = ["PARTS", "BYNAME", "part", "cube", "bevel", "ellipsoid", "taper", "scute", "q", "rng", "frange",
           "surface_top", "surface_x", "world", "hind_legs", "fore_legs", "tail_chain", "finish", "duck_bill",
           "crest_chain", "rig_info"]


def duck_bill(head, z0, length, width, tip_width, depth, y_top, jaw=None, jaw_y=None):
    """The upper bill on `head`: from z0 forward (-z) `length` units, `width` wide at the root flaring to `tip_width`
    at the tip (the duck's spatulate bill), `depth` deep, its top at y_top. With `jaw`, the lower bill (predentary) on
    the jaw part, its top at jaw_y. Material "beak" (keratin); the underside is mouth."""
    n = 3
    seg = length / n
    for k in range(n):
        wd = width + (tip_width - width) * (k + 0.5) / n
        cube(head, -wd / 2, y_top + 0.25 * k, z0 - seg * (k + 1), wd, depth - 0.5 * k, seg + 0.25, "beak",
             {"bottom": "mouth"})
    cube(head, -tip_width / 2 + 0.5, y_top + depth - 1.75, z0 - length - 0.5, tip_width - 1.0, 1.25, 1.0, "beak")  # the rim
    if jaw is not None:
        jl = length * 0.8
        for k in range(2):
            wd = width * 0.85 + (tip_width * 0.85 - width * 0.85) * (k + 0.5) / 2
            cube(jaw, -wd / 2, jaw_y, z0 - jl / 2 * (k + 1), wd, 2.0, jl / 2 + 0.25, "beak", {"top": "mouth"})


def crest_chain(parent, pivot, segs, rot0=0.0, region="head"):
    """A crest made of a chain of parts crest1..crestN on `parent`, from `pivot`: segs = [(length, width, height,
    xrot), ...], each segment a tapering box running back (+z) from its pivot, turned by xrot (rad, + = curving down).
    Returns the parts. The first carries rot0 as well (its angle against the skull roof)."""
    out = []
    prev, pv = parent, pivot
    for i, (ln, wd, ht, xr) in enumerate(segs):
        p = part(f"crest{i + 1}", prev, pv, ((rot0 if i == 0 else 0.0) + xr, 0, 0), field=True, region=region, group="crest")
        cube(p, -wd / 2, -ht / 2, -0.5, wd, ht, ln + 1.0, "skin")
        cube(p, -wd / 2 + 0.5, -ht / 2 - 0.5, 0.0, wd - 1.0, ht + 1.0, ln, "skin")     # rounded edges
        out.append(p)
        prev, pv = p["name"], (0, 0, ln)
    last = out[-1] if out else None
    if last is not None:                                                          # a rounded, closed end
        ln, wd, ht, _ = segs[-1]
        cube(last, -wd / 2 + 0.75, -ht / 2 + 0.5, ln + 0.75, wd - 1.5, ht - 1.0, 0.75, "skin")
    return out


def rig_info(cadence=2.0):
    """quadruped_rig.rig_info + BIPED_PITCH: how far (rad) the trunk tilts up about the hips when it rises onto its hind
    legs - enough to lift the shoulders by ~40 % of the fore leg's height, so the folded hands swing clear."""
    r = Q.rig_info(cadence)
    span = max(8.0, r["HIP_Z"] - r["SHOULDER_Z"])
    r["BIPED_PITCH"] = round(min(0.42, max(0.16, math.atan2(r["FORE_PX"] * 0.4, span))), 3)
    return r
