#!/usr/bin/env python3
"""Converts the mod's data (written for Minecraft 1.21.1) for another Minecraft version.

    resources.py --mc 1.20.1 --loader forge OUT SRC [SRC...]       (the first SRC that has a file wins)

Writes OUT/data/** (every data file, converted), OUT/pack.mcmeta, and every file of the sources before the last
master one (the group's override trees) as they are. The group's build takes the assets from the master unchanged and
these files in front of them.

What is converted (each rule names the Minecraft version that introduced the 1.21.1 form):
  1.21    data folder names: recipe/ loot_table/ advancement/ tags/block|item|entity_type|fluid|game_event/ were plural
  1.20.5  recipe "result": {"id": ...} was {"item": ...}; advancement icon {"id"} was {"item"}; item predicates'
          "items": "a:b" (a string or a list) was always a list; match_tool's "predicates": {"minecraft:enchantments":
          [{"enchantments": "x", "levels"}]} was "enchantments": [{"enchantment": "x", "levels"}]
  all     tag entries from other mods / later Minecraft versions become optional ({"id": .., "required": false});
          common tags (c:...) get the loader's old equivalents too (Forge before 1.21: forge:..., Fabric: c:... v1)
  all     pack.mcmeta: the target's pack_format (groups.json)
  all     ids renamed or added later (ID_RENAMES: turtle_scute was scute before 1.20.5, ...)
Upward (newer than 1.21.1):
  1.21.2  recipe ingredients are ids / "#tags" (no {"item"} / {"tag"} objects)
  26.2    advancement entity predicates are maps of namespaced sub-predicates
  1.21.4  every item needs an item model definition (assets/<ns>/items/<id>.json): made from the item models
          (models/item/<id>.json): a plain model; the spawn eggs tinted with their two colours (from ModItems); the
          lab machines (builtin/entity, gone) a "minecraft:special" model of the mod's own type (LabMachineRenderer.
          ItemModel), their item models without the builtin parent
  1.21.5  no spawn egg template: the eggs' item models use the textures of tools/item_art/spawn_eggs.py
"""
from __future__ import annotations

import argparse
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from preprocess import mc_int  # noqa: E402

MOD_ID = "prehistoricreborn"

PLURAL_FOLDERS = {  # 1.21 made these singular
    "recipe": "recipes", "loot_table": "loot_tables", "advancement": "advancements",
    "predicate": "predicates", "item_modifier": "item_modifiers", "structure": "structures", "function": "functions",
}
PLURAL_TAG_FOLDERS = {"block": "blocks", "item": "items", "entity_type": "entity_types", "fluid": "fluids",
                      "game_event": "game_events"}

# 1.21 common tags -> what the same group was called before (Forge: forge:..., Fabric's conventional tags v1: c:...)
OLD_COMMON_TAGS = {
    "forge": {
        "c:glass_blocks": ["forge:glass"], "c:glass_panes": ["forge:glass_panes"], "c:fences": ["forge:fences"],
        "c:fences/wooden": ["forge:fences/wooden"], "c:fence_gates": ["forge:fence_gates"],
        "c:is_desert": ["forge:is_desert"], "c:is_snowy": ["forge:is_snowy"], "c:is_icy": ["forge:is_snowy"],
        "c:is_spooky": ["forge:is_spooky"], "c:bosses": ["forge:bosses"],
    },
    "fabric": {
        "c:glass_blocks": ["c:glass_blocks"], "c:glass_panes": ["c:glass_panes"], "c:fences": ["c:fences"],
        "c:fences/wooden": ["c:wooden_fences"], "c:fence_gates": ["c:fence_gates"], "c:is_desert": ["c:desert"],
        "c:is_snowy": ["c:snowy"], "c:is_icy": ["c:icy"], "c:is_spooky": [], "c:bosses": ["c:bosses"],
    },
}


# ids that changed or do not exist yet in older versions: (id, what the target calls it / the closest thing, below)
ID_RENAMES = [
    ("minecraft:turtle_scute", "minecraft:scute", "1.20.5"),        # renamed in 1.20.5
    ("minecraft:armadillo_scute", "minecraft:scute", "1.20.5"),     # armadillos are 1.20.5+: the turtle's scute instead
    ("minecraft:short_grass", "minecraft:grass", "1.20.3"),         # renamed in 1.20.3
]


def rename_ids(obj, mc: int):
    """Every string in the data that is exactly an id renamed for the target."""
    renames = {a: b for a, b, below in ID_RENAMES if mc < mc_int(below)}
    if not renames:
        return obj

    def walk(o):
        if isinstance(o, dict):
            return {k: walk(v) for k, v in o.items()}
        if isinstance(o, list):
            return [walk(v) for v in o]
        if isinstance(o, str):
            return renames.get(o, o)
        return o
    return walk(obj)


def convert_path(rel: str, mc: int) -> str:
    """data/<ns>/<folder>/... -> the target's folder names."""
    parts = rel.split("/")
    if mc < mc_int("1.21") and len(parts) > 3 and parts[0] == "data":
        if parts[2] in PLURAL_FOLDERS:
            parts[2] = PLURAL_FOLDERS[parts[2]]
        elif parts[2] == "tags" and parts[3] in PLURAL_TAG_FOLDERS:
            parts[3] = PLURAL_TAG_FOLDERS[parts[3]]
    return "/".join(parts)


def _items_list(v):
    return v if isinstance(v, list) else [v]


def _fix_item_predicate(p, mc: int):
    """An item predicate ({"items": ..., "predicates": ...}) in the target's form."""
    if not isinstance(p, dict) or mc >= mc_int("1.20.5"):
        return p
    p = dict(p)
    if "items" in p and isinstance(p["items"], str):
        if p["items"].startswith("#"):
            p["tag"] = p.pop("items")[1:]
        else:
            p["items"] = [p["items"]]
    preds = p.pop("predicates", None)
    if isinstance(preds, dict):
        ench = preds.pop("minecraft:enchantments", None)
        if ench is not None:
            p["enchantments"] = [{"enchantment": e.get("enchantments"), **({"levels": e["levels"]} if "levels" in e else {})}
                                 for e in ench]
        if preds:
            p["predicates"] = preds  # unknown to the old game: ignored there
    return p


def _walk(obj, fn):
    if isinstance(obj, dict):
        obj = {k: _walk(v, fn) for k, v in obj.items()}
        return fn(obj)
    if isinstance(obj, list):
        return [_walk(v, fn) for v in obj]
    return obj


def _ingredient_id(ing):
    """1.21.2: an ingredient is an item id, "#tag" or a list of ids (no {"item"} / {"tag"} objects)."""
    if isinstance(ing, dict) and set(ing) == {"item"}:
        return ing["item"]
    if isinstance(ing, dict) and set(ing) == {"tag"}:
        return "#" + ing["tag"]
    if isinstance(ing, list):
        items = [_ingredient_id(i) for i in ing]
        return items[0] if len(items) == 1 else items
    return ing


def _ingredients_as_ids(data):
    if not isinstance(data, dict):
        return data
    data = dict(data)
    if isinstance(data.get("key"), dict):
        data["key"] = {k: _ingredient_id(v) for k, v in data["key"].items()}
    if isinstance(data.get("ingredients"), list):
        data["ingredients"] = [_ingredient_id(i) for i in data["ingredients"]]
    for k in ("ingredient", "base", "addition", "template"):
        if k in data:
            data[k] = _ingredient_id(data[k])
    return data


# 26.2: an entity predicate is a map of namespaced sub-predicates ("type" -> "minecraft:entity_type"...), and a criterion's
# entity condition is a loot condition (minecraft:entity_properties wrapping that map)
_ENTITY_KEYS = {"type": "minecraft:entity_type", "vehicle": "minecraft:vehicle", "passenger": "minecraft:passenger",
                "flags": "minecraft:flags", "location": "minecraft:location", "stepping_on": "minecraft:stepping_on",
                "equipment": "minecraft:equipment", "nbt": "minecraft:nbt", "distance": "minecraft:distance"}
_CONTEXT_FIELDS = {"player", "entity", "child", "parent", "partner", "villager", "zombie", "projectile", "shooter"}


def _entity_predicate_26_2(pred):
    if not isinstance(pred, dict) or any(":" in k for k in pred):
        return pred
    out = {}
    for k, v in pred.items():
        if k in ("vehicle", "passenger", "targeted_entity"):
            v = _entity_predicate_26_2(v)
        out[_ENTITY_KEYS.get(k, "minecraft:" + k)] = v
    return out


def _criteria_26_2(data):
    for crit in (data.get("criteria") or {}).values():
        cond = crit.get("conditions")
        if not isinstance(cond, dict):
            continue
        for k, v in list(cond.items()):
            if k in _CONTEXT_FIELDS and isinstance(v, dict) and "type" not in v.keys() - {"type"} and not (
                    v.get("type") == "minecraft:entity_properties"):
                cond[k] = {"type": "minecraft:entity_properties", "entity": "this", "predicate": _entity_predicate_26_2(v)}
            elif k == "damage" and isinstance(v, dict) and isinstance(v.get("source_entity"), dict):
                v["source_entity"] = _entity_predicate_26_2(v["source_entity"])
    return data


def convert_json(kind: str, data, mc: int, loader: str):
    """kind: recipe, loot_table, advancement, tag, other."""
    data = rename_ids(data, mc)
    if kind == "advancement" and mc >= mc_int("26.2"):
        data = _criteria_26_2(json.loads(json.dumps(data)))
    if kind == "recipe" and mc >= mc_int("1.21.2"):
        data = _ingredients_as_ids(data)
    if kind == "recipe" and mc < mc_int("1.20.5"):
        res = data.get("result")
        if isinstance(res, dict) and "id" in res:
            res = dict(res)
            res["item"] = res.pop("id")
            data["result"] = res
    if kind == "advancement" and mc < mc_int("1.20.5"):
        icon = data.get("display", {}).get("icon")
        if isinstance(icon, dict) and "id" in icon:
            icon["item"] = icon.pop("id")
        for crit in data.get("criteria", {}).values():
            cond = crit.get("conditions", {})
            if "items" in cond and isinstance(cond["items"], list):
                cond["items"] = [_fix_item_predicate(p, mc) for p in cond["items"]]
            if "item" in cond:
                cond["item"] = _fix_item_predicate(cond["item"], mc)
    if kind == "loot_table" and mc < mc_int("1.20.5"):
        def fix(o):
            if o.get("condition") == "minecraft:match_tool" and "predicate" in o:
                o["predicate"] = _fix_item_predicate(o["predicate"], mc)
            return o
        data = _walk(data, fix)
    if kind == "tag":
        values = []
        for v in data.get("values", []):
            vid = v if isinstance(v, str) else v.get("id")
            required = True if isinstance(v, str) else v.get("required", True)
            own = vid.lstrip("#").startswith(MOD_ID + ":")
            if own:
                values.append(v)
                continue
            if mc < mc_int("1.21") and vid.startswith("#c:"):
                for old in OLD_COMMON_TAGS.get(loader, {}).get(vid[1:], []):
                    values.append({"id": "#" + old, "required": False})
            if mc < mc_int("1.21.1") or not required:
                # another mod's or a later Minecraft's entry: never fail the whole tag over it
                values.append({"id": vid, "required": False})
            else:
                values.append(v)
        data["values"] = values
    return data


def _kind(rel: str) -> str:
    parts = rel.split("/")
    if len(parts) < 4 or parts[0] != "data":
        return "other"
    return {"recipe": "recipe", "recipes": "recipe", "loot_table": "loot_table", "loot_tables": "loot_table",
            "advancement": "advancement", "advancements": "advancement", "tags": "tag"}.get(parts[2], "other")


# ------------------------------------------------------------------------------------------------ item models (1.21.4)

MOD_ITEMS = Path(__file__).resolve().parents[2] / "versions/1.21.1/common/src/main/java/com/prehistoricreborn/registry/ModItems.java"
SPAWN_EGG = re.compile(r'register\("(\w+_spawn_egg)",\s*\(\)\s*->\s*Services\.PLATFORM\.createSpawnEgg\(\s*ModEntities\.\w+,\s*'
                       r'0x([0-9A-Fa-f]{6}),\s*0x([0-9A-Fa-f]{6})')
LAB_ITEM_MODEL = f"{MOD_ID}:lab_machine"         # LabMachineRenderer.ItemModel.ITEM_MODEL_ID


def spawn_egg_colours() -> dict[str, tuple[int, int]]:
    text = MOD_ITEMS.read_text(encoding="utf-8")
    return {m.group(1): (int(m.group(2), 16), int(m.group(3), 16)) for m in SPAWN_EGG.finditer(text)}


def item_models(sources: list[Path], target: int) -> dict[str, bytes]:
    """1.21.4+: assets/<ns>/items/<id>.json for every item model, and the item models that must change."""
    found: dict[str, Path] = {}
    for src in sources:
        for p in sorted(src.glob("assets/*/models/item/*.json")):
            found.setdefault(p.relative_to(src).as_posix(), p)
    colours = spawn_egg_colours()
    out: dict[str, bytes] = {}

    def dump(o) -> bytes:
        return (json.dumps(o, indent=2) + "\n").encode("utf-8")

    for rel, p in sorted(found.items()):
        ns, item = rel.split("/")[1], rel.rsplit("/", 1)[1][:-5]
        model = json.loads(p.read_text(encoding="utf-8"))
        ref = f"{ns}:item/{item}"
        parent = model.get("parent", "")
        if parent == "minecraft:builtin/entity":
            # the lab machines: drawn by the mod's special model; the item model keeps the display transforms
            model.pop("parent")
            particle = f"{ns}:block/lab/{item}"
            for src in sources:                       # the block model's particle texture
                bm = src / f"assets/{ns}/models/block/lab/{item}.json"
                if bm.exists():
                    particle = json.loads(bm.read_text(encoding="utf-8")).get("textures", {}).get("particle", particle)
                    break
            model.setdefault("textures", {})["particle"] = particle
            out[rel] = dump(model)
            definition = {"type": "minecraft:special", "base": ref, "model": {"type": LAB_ITEM_MODEL}}
        elif parent == "minecraft:item/template_spawn_egg" and target >= 12105:
            out[rel] = dump({"parent": "minecraft:item/generated", "textures": {"layer0": f"{ns}:item/spawn_egg/{item}"}})
            definition = {"type": "minecraft:model", "model": ref}
        elif parent == "minecraft:item/template_spawn_egg" and item in colours:
            shell, spots = colours[item]
            definition = {"type": "minecraft:model", "model": ref,
                          "tints": [{"type": "minecraft:constant", "value": shell},
                                    {"type": "minecraft:constant", "value": spots}]}
        else:
            definition = {"type": "minecraft:model", "model": ref}
        out[f"assets/{ns}/items/{item}.json"] = dump({"model": definition})
    return out


def convert(sources: list[Path], out: Path, mc: str, loader: str, pack_format: dict | None = None) -> dict:
    target = mc_int(mc)
    files: dict[str, tuple[Path, bool]] = {}
    # every source but the last two (the master's common resources and shared/resources) is an override tree:
    # all of its files go in; from the master only data/ and pack.mcmeta
    for i, src in enumerate(sources):
        if not src.exists():
            continue
        is_override = i < len(sources) - 2
        for p in src.rglob("*"):
            if not p.is_file():
                continue
            rel = p.relative_to(src).as_posix()
            if rel.endswith(".bbmodel"):
                continue
            if not is_override and not (rel.startswith("data/") or rel == "pack.mcmeta"):
                continue
            files.setdefault(rel, (p, is_override))
    produced: dict[str, bytes] = {}
    converted = 0
    for rel, (p, _) in sorted(files.items()):
        raw = p.read_bytes()
        dest = convert_path(rel, target)
        if rel == "pack.mcmeta" and pack_format and isinstance(pack_format["data"], list):
            # 1.21.9+: [major, minor] versions, a min_format / max_format range (covering the data and resource formats)
            meta = json.loads(raw.decode("utf-8"))
            meta["pack"].pop("pack_format", None)
            meta["pack"].pop("supported_formats", None)
            lo, hi = sorted((pack_format["data"], pack_format["resource"]))
            meta["pack"]["min_format"] = lo
            meta["pack"]["max_format"] = hi
            raw = (json.dumps(meta, indent=2) + "\n").encode("utf-8")
            converted += 1
        elif rel == "pack.mcmeta" and pack_format:
            meta = json.loads(raw.decode("utf-8"))
            meta["pack"]["pack_format"] = pack_format["data"]
            meta["pack"].pop("supported_formats", None)
            if pack_format.get("resource") != pack_format["data"]:
                lo, hi = sorted((pack_format["data"], pack_format["resource"]))
                meta["pack"]["supported_formats"] = [lo, hi]
            raw = (json.dumps(meta, indent=2) + "\n").encode("utf-8")
            converted += 1
        elif rel.endswith(".json") and rel.startswith("data/"):
            kind = _kind(rel)
            if kind != "other":
                data = json.loads(raw.decode("utf-8"))
                new = convert_json(kind, data, target, loader)
                text = json.dumps(new, indent=2, ensure_ascii=False) + "\n"
                if text.encode("utf-8") != raw:
                    converted += 1
                raw = text.encode("utf-8")
        if dest != rel:
            converted += 1
        produced[dest] = raw
    if target >= 12104:
        for rel, raw in item_models(sources, target).items():
            if rel not in produced:                           # (an override tree's own file wins)
                produced[rel] = raw
                converted += 1
    if target < 12005:
        # before 1.20.5 a creative tab's background is vanilla's tab_<suffix>.png (CreativeModeTab.Builder#backgroundSuffix):
        # the mod's panel goes there under a name of its own (ModCreativeTabs)
        for src in sources:
            bg = src / f"assets/{MOD_ID}/textures/gui/creative/tab_background.png"
            if bg.is_file():
                produced.setdefault(f"assets/minecraft/textures/gui/container/creative_inventory/tab_{MOD_ID}.png", bg.read_bytes())
                converted += 1
                break
    out.mkdir(parents=True, exist_ok=True)
    written = 0
    for rel, data in produced.items():
        d = out / rel
        if d.exists() and d.read_bytes() == data:
            continue
        d.parent.mkdir(parents=True, exist_ok=True)
        d.write_bytes(data)
        written += 1
    for p in sorted(out.rglob("*"), reverse=True):
        rel = p.relative_to(out).as_posix()
        if p.is_file() and rel not in produced:
            p.unlink()
        elif p.is_dir() and not any(p.iterdir()):
            p.rmdir()
    return {"files": len(produced), "written": written, "converted": converted}


def main(argv=None) -> int:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--mc", required=True)
    ap.add_argument("--loader", required=True)
    ap.add_argument("--pack-format", type=int)
    ap.add_argument("out", type=Path)
    ap.add_argument("src", type=Path, nargs="+")
    a = ap.parse_args(argv)
    pf = {"data": a.pack_format, "resource": a.pack_format} if a.pack_format else None
    r = convert(a.src, a.out, a.mc, a.loader, pf)
    print(f"resources: {r}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
