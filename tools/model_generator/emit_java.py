"""Emits IndominusRexModel.java from parts.pkl (geometry + UVs) and the template."""
import pickle, sys
d = pickle.load(open(sys.argv[1], "rb"))
parts, (TW, TH) = d["parts"], d["tex"]
out, tpl_path = sys.argv[2], sys.argv[3]
byname = {p["name"]: p for p in parts}

def f(v): return f"{float(v):.4f}F".replace("-0.0000F", "0.0000F")
def cubes_expr(p):
    s = "CubeListBuilder.create()"
    for c in p["cubes"]:
        s += f".texOffs({c['u']}, {c['v']}).addBox({f(c['x'])}, {f(c['y'])}, {f(c['z'])}, {f(c['w'])}, {f(c['h'])}, {f(c['d'])})"
    return s
def pose(p):
    (x, y, z), (rx, ry, rz) = p["pivot"], p["rot"]
    return f"PartPose.offsetAndRotation({f(x)}, {f(y)}, {f(z)}, {f(rx)}, {f(ry)}, {f(rz)})"

lines = []
for p in parts:
    par = '"__mesh__"' if p["parent"] is None else f'"{p["parent"]}"'
    lines.append(f'        m.put("{p["name"]}", m.get({par}).addOrReplaceChild("{p["name"]}", {cubes_expr(p)}, {pose(p)}));')
CH = 40
chunks = [lines[i:i + CH] for i in range(0, len(lines), CH)]
methods = "\n\n".join(f"    private static void build{i}(Map<String, PartDefinition> m) {{\n" + "\n".join(c) + "\n    }"
                      for i, c in enumerate(chunks))
calls = "\n".join(f"        build{i}(m);" for i in range(len(chunks)))

def path(name):
    chain = []
    while name is not None:
        chain.append(name); name = byname[name]["parent"]
    return "".join(f'.getChild("{n}")' for n in reversed(chain))
fields = [p["name"] for p in parts if p["field"]]
groups = {"neck": [], "back": [], "tail": [], "feather": [], "frill": [], "wingP": [], "wingS": []}
for p in parts:
    if p.get("group") in groups:
        assert byname[p["parent"]]["field"], p["parent"]
        groups[p["group"]].append(f'{p["parent"]}.getChild("{p["name"]}")')
def arr(name, items):
    body = ",\n                ".join(items)
    return f"        this.{name} = new ModelPart[]{{\n                {body}}};"
spikes = "\n".join([arr("neckSpikes", groups["neck"]), arr("backSpikes", groups["back"]), arr("tailSpikes", groups["tail"]),
                    arr("feathers", groups["feather"]) if groups["feather"] else "        this.feathers = new ModelPart[0];",
                    arr("frill", groups["frill"]) if groups["frill"] else "        this.frill = new ModelPart[0];",
                    arr("wingPrimaries", groups["wingP"]) if groups["wingP"] else "        this.wingPrimaries = new ModelPart[0];",
                    arr("wingSecondaries", groups["wingS"]) if groups["wingS"] else "        this.wingSecondaries = new ModelPart[0];"])
src = open(tpl_path).read()
src = (src.replace("%%FIELDS%%", "\n".join(f"    public final ModelPart {n};" for n in fields))
          .replace("%%INIT%%", "\n".join(f"        this.{n} = root{path(n)};" for n in fields))
          .replace("%%CALLS%%", calls).replace("%%SPIKES%%", spikes).replace("%%METHODS%%", methods)
          .replace("%%TW%%", str(TW)).replace("%%TH%%", str(TH)).replace("%%NPARTS%%", str(len(parts)))
          .replace("%%NCUBES%%", str(sum(len(p["cubes"]) for p in parts))))
# optional: class name and model layer id for another creature built on the same rig (e.g. the T. rex)
if len(sys.argv) > 5:
    src = src.replace("IndominusRexModel", sys.argv[4]).replace('"indominus_rex"), "main"', f'"{sys.argv[5]}"), "main"')
    src = src.replace("%%CLASS%%", sys.argv[4]).replace("%%LAYER%%", sys.argv[5])
# generic placeholders (the quadruped template, QuadrupedModel.java.tpl):
#   %%CHAIN:neck%% -> new ModelPart[]{neck1, neck2, ...} (every field named neck<N>, in order; same for tail)
#   %%GROUP:horn%% -> new ModelPart[]{root.getChild(..)...} (every part with that "group", any parent)
#   %%RIG:HIND_PX%% -> the geometry's RIG values (leg heights for the gait calibration), as float literals
import re as _re
def _chain(m):
    pre = m.group(1)
    names = sorted((p["name"] for p in parts if p["field"] and _re.fullmatch(pre + r"\d+", p["name"])),
                   key=lambda n: int(n[len(pre):]))
    return "new ModelPart[]{" + ", ".join(names) + "}"
def _group(m):
    names = [p["name"] for p in parts if p.get("group") == m.group(1)]
    return "new ModelPart[]{" + ", ".join("root" + path(n) for n in names) + "}"
rig = d.get("rig") or {}
src = _re.sub(r"%%CHAIN:(\w+)%%", _chain, src)
src = _re.sub(r"%%GROUP:(\w+)%%", _group, src)
src = _re.sub(r"%%RIG:(\w+)%%", lambda m: f(rig[m.group(1)]), src)
# %%MOUTH%% -> "mouthY, mouthZ, chinY, chinZ" in the head's frame (the feeding layer, client/model/FeedingAnimator, puts
# this point on the plant): the front of the lower jaw at the gape, and the underside of its tip
def _mouth():
    jaw = byname["jaw"]
    jx, jy, jz = jaw["pivot"]
    cs = jaw["cubes"]
    zmin = min(c["z"] for c in cs)
    front = [c for c in cs if c["z"] <= zmin + 3.0]
    top = min(c["y"] for c in front)
    bot = max(c["y"] + c["h"] for c in front)
    return ", ".join(f(v) for v in (jy + top, jz + zmin + 0.75, jy + bot, jz + zmin + 0.75))
if "%%MOUTH%%" in src:
    # (a geometry may give its own feeding point in the head's frame in RIG["MOUTH"]: the mammoth's and the
    # Deinotherium's trunk tips)
    _own = rig.get("MOUTH") if isinstance(rig, dict) else None
    src = src.replace("%%MOUTH%%", ", ".join(f(v) for v in _own) if _own else _mouth())
# %%LIDS%% -> the LID_* constants: the eyelids fitted to the eyes (slide or fold; see eyelids.py)
import eyelids
if "%%LIDS%%" in src:
    src = eyelids.fill(src, parts)
# the glow pass draws only the parts with glowing texels (the eyes); far off, the teeth are skipped: see part_lists.py
import part_lists
src, lit = part_lists.fill(src, part_lists.tex_dir_for(src))
open(out, "w").write(src)
print("lit parts (glow pass):", lit)
print("fields", fields); print("methods", len(chunks), "parts", len(parts), "spikes", {k: len(v) for k, v in groups.items()})
