# Adding a new animal (tools/new_species)

Every animal touches ~30 places. The **shared** ones (registries, creative tabs, handbook, formulas, reproduction,
attributes, spawn rules, layers/renderers, entity-type tags, the swim-harness and food-chain lists) are **generated**
from one JSON spec per animal, so many animals can be added in parallel branches and merged without conflicts.
Everything else is **one file (or folder) per animal**.

## The workflow for one animal `<id>` (class `<Name>`)

1. **Pick its closest relative** already in the mod (the T. rex for a tyrannosaur, the Velociraptor for a dromaeosaur,
   the Triceratops for a ceratopsian, the Patagotitan for a titanosaur, the Mosasaurus for a sea reptile...). Study the
   relative's commit (`git log --oneline | grep -i <relative>`, then `git show --stat <commit>`) - it lists every file
   that animal added. The Tarbosaurus (`git show --stat 333276de`, a T. rex cousin) and the Stygimoloch
   (`2edcb349`, a Pachycephalosaurus cousin) are the cleanest examples of "a new animal built on a relative".
2. **Spec**: `tools/new_species/specs/<id>.json` (fields: see the docstring of `apply.py`; the optional
   `"advancement_groups"`: any of small_pets, ground_mounts, flying_mounts, apex, sea_monsters, raptors, sauropods,
   tameable). `"tags"` are the ecology tags under `data/prehistoricreborn/tags/entity_type/` that classify THIS animal
   (e.g. `dino_hunters`, `apex_foes`, `dangerous`, `avoid`...) - look at which tags the relative's id is in and use the
   same. (`large_prey` / `small_prey` etc. hold vanilla mobs only.) Then run `python3 tools/new_species/apply.py`.
3. **Entity** `entity/<Name>.java` - usually `extends <Relative>` (like `Tarbosaurus extends TyrannosaurusRex`):
   `VARIANT_NAMES`, its textures, `create<Name>Attributes()`, `check<Name>SpawnRules`, its own sounds (`soundFor`,
   ambient/hurt/death/step), config overrides, its **signature behaviours** (the point of the exercise: see "Features"
   below), `jadeLines` / `jadeServerData` overrides for its Jade lines (colours + whatever it is doing). If the relative
   uses `instanceof <Relative>` for "same kind" checks (herds, mates, packs), make it use the species-aware check the
   way the batch-1 animals did, so a `<Name>` does not herd/breed with its relative.
4. **Config** `config/species/<Name>Config.java` - `public static void define(ConfigSpec.Builder b)` with
   `b.push("<id>")` ... `b.pop()`, getters through `Cfg.get / Cfg.getD / Cfg.getI` (see Cfg.java). At least
   attack/naturalBreeding/maxHealth/attackDamage/armor as the relative has, plus a switch per signature behaviour.
5. **Egg block** `block/<Name>EggBlock.java` (copy the relative's) + the assets: `blockstates/<id>_egg.json`,
   `models/block/<id>_egg{,_hatch1,_hatch2}.json`, `models/item/<id>_egg.json`, `models/item/<id>_spawn_egg.json`,
   `loot_table/blocks/<id>_egg.json`, `loot_table/entities/<id>.json`, egg textures via `tools/item_art/<id>_items.py`.
6. **Model**: `tools/model_generator/geometry_<id>.py`. Build it on the relative's geometry (exec/copy it and change
   proportions, add the crest / sail / horns / spikes / club / feathers...), keep the rig's part names so the
   relative's animation code carries over. Put `RECIPE = "geometry_<relative>"` in it (build.py then paints it with the
   relative's recipe) and `SKINS = {...}` (its own skins: name -> full scheme dict, or `("<relative skin>", {overrides})`).
   Then build, copy textures to `textures/entity/<id>/`, emit `client/model/<Name>Model.java` with emit_java.py and the
   relative's template, run `part_lists.py`, `tools/qa/fill_black_faces.py <id>` - exactly as the relative's commit did.
   Then shrink the textures: `python3 tools/qa/optimize_pngs.py` (an invisible 256-colour palette + lossless
   recompression; the jar is mostly textures). **Look at the result** (`tools/docs_images/render.py`, or the preview images build.py writes) and iterate until it
   reads as its species at a glance and matches the mod's style. A `<Name>Poser` if it has its own poses.
7. **Renderer** `client/renderer/<Name>Renderer.java` (copy the relative's; scale, eye-shine, saddle...).
8. **Sounds**: no recordings exist for these animals - derive them from the relative's / similar animals' recordings in
   `tools/sound_library` (pitch, filters, trims, layering: see the Tarbosaurus block in library_sounds.py) in
   `tools/sound_tools/species/<id>.py` (exec'd inside library_sounds.py: add to VOICE/EVENTS/NEW_EVENTS/HEAVY_STEPS
   like the others), then `python3 tools/sound_tools/library_sounds.py <id>`. Make them sound like a different animal,
   not a copy (a smaller animal higher and quicker, a bigger one lower and slower; a different character).
9. **Words**: `tools/lab_art/species/<id>.py` (exec'd inside data.py: `DINOS['<id>'] = ...`, `LANG.update({...})`
   with entity / spawn egg / egg / variant / jade / subtitle names, `HANDBOOK['<id>'] = (title, body)` - a full chapter
   like the others: the real animal, its appearances in films/series/games, its skins, its formula, every behaviour).
   Then `python3 tools/lab_art/data.py`.
10. **Harness**: `tools/anim_harness/species/<id>.src` (one line: its model/poser sources as `$M/client/model/...java`)
    and `<id>.run` (`echo '--- <Name> ...' && java -cp out harness.<Name>Harness`), plus
    `src/harness/<Name>Harness.java` (+ a SlipTest for a new gait) modelled on the relative's. The spec's `swim_case`
    adds it to SwimHarness.

## Do not commit the generated files

They are rebuilt after every merge. Before committing, restore them:

    git checkout -- $(python3 tools/new_species/apply.py --list | grep -v '/$') \
        shared/resources/data/prehistoricreborn/tags/entity_type shared/resources/assets/prehistoricreborn/lang/en_us.json \
        shared/resources/assets/prehistoricreborn/sounds.json shared/resources/data/prehistoricreborn/advancement
    git clean -f tools/anim_harness/src/harness/GenSwimCases.java tools/foodchain_check/GenFood.java \
        versions/1.21.1/common/src/main/java/com/prehistoricreborn/config/species/SpeciesConfigs.java  # (if new)

(`GenSwimCases.java`, `GenFood.java` and `SpeciesConfigs.java` ARE in git - restore them with checkout, as above.)

## Checks (all must pass before committing)

    python3 tools/new_species/apply.py && python3 tools/lab_art/data.py && python3 tools/advancements/gen.py
    W=$PWD RC=/tmp/rc_<you> bash /home/claude/tools_merge/ml/scripts/check_all.sh   # 0 errors in mod files
                                                         # (the vanilla-forge stub shows 14 known ForgePlatformHelper ones)
    sh tools/anim_harness/run.sh                         # everything passes, incl. the eye check
    sh tools/foodchain_check/run.sh
    python3 tools/qa/check_assets.py                     # 0 errors
    python3 tools/lab_art/check.py
    python3 tools/qa/optimize_pngs.py --check            # every texture shrunk
