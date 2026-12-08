# Multi-version port: status and how to continue

(For the agents porting the next Minecraft versions. The design is in docs/MULTILOADER.md - read it first.)

## Done

- **Infrastructure** (tools/multiversion):
  - `preprocess.py` (+ `test_preprocess.py`): `//#if MC >= 12005` / `//#elseif` / `//#else` / `//#endif` with `//$$ `
    for inactive lines (`##if` / `#$$ ` in .cfg / .accesswidener / .toml), `MC`, `LOADER`, `FABRIC` / `FORGE` /
    `NEOFORGE`; whole-file overrides (`versions/<group>/overrides/<path>`, `<file>.remove`); `renames.json`;
    `--check versions/1.21.1` (the master must be in its 1.21.1 state; common code is checked with LOADER "common").
  - `renames.json`: ~60 rules, almost all `below 1.20.5` / `below 1.21`; each has a "why".
  - `prepare.py <group> <loader>` -> `versions/<group>/build/preprocessed/<loader>/{common-java,java,resources,templates,data-overlay}`
    (run by the group's Gradle build at configuration time).
  - `resources.py`: data conversion for older versions (folder names, 1.20.5 item formats, optional foreign tag
    entries, c: -> forge: tags, ID_RENAMES, pack_format from groups.json).
  - `groups.json`: the group table (pack formats of the planned groups are from memory - verify each when porting).
  - `gradle/group.gradle` + `gradle/loader.gradle`: shared Gradle setup of a group (versions, jar names, release
    manifest with `game_versions`, Maven Central -> Google mirror for the loader plugins' own repositories).
  - `dev_compile.sh` + `print_classpath.gradle`: javac on the preprocessed sources in ~15 s (the porting loop).
  - `wrap_members.py`: codemod wrapping members matching a regex in `//#if` blocks (used for the 1.20.3 block codecs).
  - `smoke_test.py`: dedicated server per jar (Forge / NeoForge installer, Fabric launcher + Fabric API, Jade), every
    block / item / entity of the mod, TNT + lightning, kill, /reload, stop; fails on log errors. `--manifest` = all.
  - `client_check.py`: dev client on Xvfb in the smoke world, screenshots of the animals, a lab menu, the creative tab.
  - `check_group.py`: tools/qa/check_sides.py on a group's preprocessed code.
- **Master helpers** (valid 1.21.1 code, `//#if` inside): `platform.version.VersionCompat` (item NBT / components,
  modifiers, hurtAndBreak, consume, readBlockPos, vehicle attachment, isVehicle...), `client.version.ClientCompat`
  (renderModel with ARGB, vertex), and before 1.20.5 only: `platform.version.LegacyAttributes` (STEP_HEIGHT, SCALE,
  SAFE_FALL_DISTANCE... registered by the mod; IndominusRex applies them), `platform.version.EntityTypeBuilder`
  (eye heights), `client.version.LegacyMobRenderer` (SCALE in rendering). IndominusRex has a `//#if MC < 12005` block
  that does what 1.20.5+ vanilla does for every LivingEntity (scale, dimensions, eye height, step height, fall damage,
  jump strength).
- **Minecraft 1.20.1** (versions/1.20.1, Forge 47.4.10 via ModDevGradle Legacy + reobf, Fabric Loader 0.16.14 / Fabric
  API 0.92.6, Java 17 bytecode from a JDK 21 toolchain):
  - both jars build (`VERSIONS=1.20.1 ./build.sh`), named `prehistoricreborn-<version>+mc1.20.1-<loader>.jar`;
  - server smoke test PASSED on both (with Jade): 127 entity types, 132 blocks, 274 items, the animals hunt and fight,
    explosion hearing works (Forge AT with SRG names; Fabric AW), /reload clean;
  - client checked on both (client_check.py + manual): all models render with their textures, lab machine block
    entity renderer, lab menus (Forge NetworkHooks / Fabric ExtendedScreenHandlerType), guidebook, creative tab with
    its section banners, HUD; no errors in the log;
  - check_group.py 1.20.1: 0 errors.
- **1.21.1 (master)**: all three loaders build with the new jar names; smoke test PASSED on NeoForge, Fabric, Forge (no
  1.21.1 bugs found by it); check_all.sh (0 mod errors + the 14 known Forge-stub ones), anim harness, food chain,
  check_assets, check_sides, lab_art, guidebook, release tests, check_links all pass.
- Release tooling: publish.py names / matrix / table use the group's game versions (`mc_label`, overlap check),
  collect.py unchanged, dry_run / test_release updated; CI build.yml runs the preprocessor checks, check_group and the
  smoke test of every jar.

## Known differences / limits on 1.20.1 (by design)

- DNA on items lives in NBT (`prehistoricreborn:dna` tag) instead of the 1.20.5 data component.
- The creative tab background is vanilla's `tab_prehistoricreborn.png` (1.20.1's builder only takes a suffix of vanilla's
  tab texture path): resources.py writes the mod's panel there for groups before 1.20.5.
- Explosion radius/centre read through AT/AW fields; Biome temperature approximated (dry biome = hot) for the
  Paraceratherium coat; `Items.MACE` -> AIR, armadillo scute -> turtle scute in loot.
- Vanilla 1.20.1 logs "No data fixer registered for <entity>" (ERROR) for every modded entity type - harmless,
  ignored by the smoke test.
- A world moved between loaders gives the handbook again (each loader keeps the "given" flag in its own place) - the
  same on 1.21.1.

## Minecraft 26.3 (done: all three loaders built, server smoke test and client check passed)

Setup (done): `versions/26.3` (Gradle 9.8.2 wrapper, runs on a JDK 25: `export JAVA_HOME=/opt/jdk25/jdk-25.0.5.1+2`
on this machine - install one if missing, Gradle 9.8 needs Java 25 for 26.x); ModDevGradle 2.0.149 / NeoForge
26.3.0.119, Fabric Loom 1.19 (`net.fabricmc.fabric-loom`, no remapping: `implementation`, `jar`), ForgeGradle 7 / Forge
26.3-66.1.9; Fabric API 0.169.0+26.3, JEI 31.25.0.136, Jade 26.3.5. groups.json: pack formats data [121, 0], resource
[97, 1] (1.21.9+ `min_format` / `max_format`, resources.py). `tools/multiversion/dev_compile.sh` uses `$JAVA_HOME`'s javac.

Status:
- **Fabric 26.3: server smoke test PASSED, client check PASSED** (`prehistoricreborn-3.0.0-dev+mc26.3-fabric.jar`, with
  Jade: 127 entity types, 132 blocks, 274 items, the animals hunt and fight, explosion, /reload, 0 log errors; client:
  every model with its texture, lab machine + menu, the machines' items (special model), spawn eggs (1.21.5 textures),
  guidebook, creative tab panel + banners, HUD, 0 log errors). Build:
  `cd versions/26.3 && JAVA_HOME=<jdk25> ./gradlew :fabric:build releaseManifest -Penabled_loaders=fabric`.
  Smoke: `python3 tools/multiversion/smoke_test.py --jar versions/26.3/build/release/<jar> --loader fabric --group 26.3 --keep`;
  client: `JAVA_HOME=<jdk25> python3 tools/multiversion/client_check.py --group 26.3 --loader fabric` (26.x opens its
  window with SDL 3: the script forces EGL - Xvfb's GLX has no sRGB visual).
- **NeoForge 26.3: server smoke test PASSED, client check PASSED** (same coverage as Fabric). Build:
  `./gradlew :neoforge:build -Penabled_loaders=neoforge` (jar in neoforge/build/libs). NeoForge 26 glue: transfer API
  (`Capabilities.Item.BLOCK` + `WorldlyContainerWrapper`), `RegisterSpecialModelRendererEvent`, `ScreenEvent.Render.*`
  for the creative panel, the mod's own access transformer (`neoforge/src/main/resources/META-INF/accesstransformer.cfg`,
  `##if MC >= 260100`), `iconFile` instead of the deprecated `logoFile` (a load warning screen stops the client).
- **Forge 26.3: server smoke test PASSED (no Jade for Forge 26.3), client check PASSED.** Build:
  `./gradlew :forge:build -Penabled_loaders=forge` (jar in forge/build/libs). Forge 6x glue: EventBus 7 (static
  `XEvent.BUS`, mod events through `FMLJavaModLoadingContext#getModBusGroup`, a cancelling listener is a Predicate;
  marked `MC >= 12106` - Forge 56 - unsure), `AttachCapabilitiesEvent.BlockEntities`, no `EntityInteract` (the
  `EntityInteractSpecific` one), `ModList.isLoaded` static; the special item model type through vanilla's
  `SpecialModelRenderers.ID_MAPPER` (made public by the mod's AT); FG7: `accessTransformers.from(...)`, the dev runs
  need classes + resources in one folder (forge/build.gradle).
- Assets / data for 1.21.4+ (resources.py, generated while preparing): an item model definition
  (`assets/<ns>/items/<id>.json`) for every item model; spawn eggs tinted by constant tints on 1.21.4 and drawn
  textures from 1.21.5 (`tools/item_art/spawn_eggs.py`, committed under textures/item/spawn_egg, `--check`); the lab
  machines' items a `minecraft:special` model of the mod's type (`LabMachineRenderer.ItemModel`, registered per loader:
  Fabric / Forge vanilla's `SpecialModelRenderers.ID_MAPPER`, NeoForge its event). The `small_flowers` item tag (gone
  in 26.x) is a rename to the block tag of the item's block. The data loads clean (smoke test /reload, 0 log errors).
- Client (Fabric mixins): creative panel on `extractBackground` / `extractLabels`, tooltip `extractTooltip`, the venom
  splat on `Hud#extractCameraOverlays`, the camera roll on `bobHurt(CameraRenderState, PoseStack)`, the shake on
  `Camera#alignWithEntity` (all marked 26.1, unsure).
- Fixed on the way: the Aquilops' dug-in sink and the Microraptor's shoulder seat are `getRenderOffset` overrides (their
  translation in the old render() was lost from 1.21.2 - and a null pose stack); the Microraptor ignores position
  updates on a shoulder on 26.x through a wrapping `InterpolationHandler` (1.21.5 - 1.21.11 still don't); the lab
  status display texture is 16x16 (a 4x4 sprite crashed Forge 26.3's atlas mipmaps).
- Regression (after all of the above): 1.21.1 NeoForge / Fabric / Forge and 1.20.1 Forge / Fabric build and pass the
  server smoke test; check_group 1.20.1 / 1.21.1 / 26.3: 0 errors; master: preprocess --check, test_preprocess,
  check_all (0 mod errors + the 14 known Forge-stub ones), anim harness, foodchain, check_assets, check_sides, lab_art,
  guidebook --check, test_release, check_links, new_species --check, spawn_eggs --check all pass.

Known differences / open on 26.3:
- No Jade build for Forge 26.3 (optional, the smoke test skips it). (The lab progress bar: Jade 26's ProgressView.)
- Since 1.21.9 (no compound tag data serializer) the entity data tag is server-side; the personality floats in it go to
  the client as two synced floats (IndominusRex, MC >= 12109).
- The 1.21.2 - 1.21.11 branches of the new code (special item model before 1.21.9, client mixins, EventBus 7 at
  1.21.6, NeoForge AT / transfer API at 26.1...) are marked at the best-known version and not compiled yet.
- Not playtested by a person yet (the user will): the client check covers rendering, lab, guidebook, creative tab, HUD.

How the 1.21.2+ rendering works (client.version): PrRenderState (extends LivingEntityRenderState, carries the entity
and 1.21.1 setupAnim inputs + the model switches), PrModel (EntityModel<PrRenderState> from 1.21.2; setupAnim(state)
calls the 1.21.1 setupAnim; models save / load their switches, codemods/models_render_state.py made the templates and
the 125 models do that and draw() through the layers), PrMobRenderer (bridges render / getTextureLocation / scale /
setupRotations / getFlipDegrees / culling box), PrRenderLayer (the layers' 1.21.1 render() from submit()), Buffers
(1.21.9+: records the layers' vertices and submits them as custom geometry), HeldItemRenderer (1.21.4 items), Gfx
(1.21.6 GUI + 26.1 GuiGraphicsExtractor names). Entity saving from 1.21.6: platform.version.NbtCompat (the
CompoundTag the mod writes, stored flat: old worlds load) in MultipartAnimal and LabMachineBlockEntity.

Thresholds used (the version a form came in; from NeoForge's primers): render states / EntitySpawnReason / hurtServer /
doHurtTarget(level) / considersEntityAsAlly / InteractionResult / Registry#getValue / BlockEntityType constructor /
DustParticleOptions int / updateShape / isSolidRender() / coldEnoughToSnow(pos, seaLevel) / getUnitVec3i / Profiler
1.21.2; item models (HeldItemRenderer, ItemStackRenderState, RenderShape.INVISIBLE) 1.21.4; NBT Optional getters,
UUID codecs, mob effect names, isDarkOutside, snapTo, OwnableEntity#getOwnerReference, entity reference data,
affectNeighborsAfterRemoval / preRemoveSideEffects, appendHoverText(TooltipDisplay, Consumer), inventoryTick,
SavedDataType, causeFallDamage(double), getNonEquipmentItems 1.21.5; ValueInput/ValueOutput, canBeCollidedWith(entity),
GUI rewrite (Gfx), ServerPlayer#server private 1.21.6; submit / SubmitNodeCollector (Buffers), Path final (DinoPath
wraps it), isClientSide(), killedEntity(source), input events, startRiding(e, force, events), noCollision, GameProfile
record, getMovement, COMPOUND_TAG serializer gone, getAnalogOutputSignal(dir), BlockEntity render states 1.21.9;
Identifier, class subpackages, GameRules#get, RenderTypes, ultraWarm attribute 1.21.11; GuiGraphicsExtractor,
LightCoordsUtil, getOverworldClockTime, ItemStackTemplate, TypedInstance#is, entityTags, PathType FIRE*, Fabric API
official names 26.1; EntityTypes, knockback(source), level ids, BlockPos#getCenter gone, Minecraft#gui 26.2;
hurtMarked->syncVelocity, invulnerableTime private, getVisibilityPercent(level), PoseStack#rotate, Player#drop
(Prediction), block codecs gone, SDL key codes (KeyEvent#keycode) 26.3.
Unsure (marked at the best-known version, verify when porting those groups): the Gfx / Buffers / PrMobRenderer branches
for 1.21.2-1.21.8 (written, never compiled), Camera#position (1.21.2?), GameRenderer#mainCamera and KeyEvent#keycode
(26.3?), SavedDataType taking an Identifier (26.1?), Jade's API break (26.1?), ServerPlayer respawn data (1.21.9),
Brain#addActivity (26.3), RenderTypes#entityCutout without cull (26.1).

## Next (in this order, as the user chose: 1.20.1 and the newest first, then the ones between)

1. ~~26.3~~ (done); then 26.2, 26.1-26.1.2 - after the user has playtested 26.3: Java 25, unobfuscated Minecraft (no mappings layer: Loom / MDG versions for
   26.x), NeoForge 26.x, Forge 6x, Fabric. Expect big API changes from 1.21.2+ (item models 1.21.4, entity render
   states 1.21.2, `use` returns InteractionResult 1.21.2, recipe book / recipe types 1.21.2, `ResourceKey` in
   EntityType.Builder#build 1.21.2, data-driven equipment 1.21.2, rendering pipeline 1.21.5+/1.21.6 GUI...). Mark every
   difference at the version that introduced it (`//#if MC >= 12102`, ...) so the in-between groups follow.
2. Then 1.20.2, 1.20.3-1.20.4, 1.20.5-1.20.6 (NeoForge starts at 1.20.2; Forge 1.20.6 runs with Mojang names - no
   reobf: switch the Forge build to ForgeGradle 6 / MDG like the master's), 1.21.2-1.21.3 ... 1.21.11.
3. Consider widening the master group to 1.21-1.21.1 (NeoForge 21.0.x range, Forge 51) once checked.

## How to add / continue a group (short form; details in docs/MULTILOADER.md)

```
# 1. groups.json entry; copy versions/1.20.1 -> versions/<group> (no build/), set its gradle.properties
# 2. once: classpath for dev_compile
cd versions/<group> && gradle -I ../../tools/multiversion/print_classpath.gradle :fabric:printClasspath
cd ../.. && tools/multiversion/dev_compile.sh <group> fabric     # count of errors; /tmp/javac_<group>_fabric.log
# fix in the MASTER (blocks / VersionCompat / renames.json), never in build/preprocessed; after each round:
python3 tools/multiversion/preprocess.py --check versions/1.21.1
tools/multiversion/dev_compile.sh 1.21.1 fabric                  # the master still compiles (classpath: versions/1.21.1)
# 3. real build + checks
VERSIONS=<group> ./build.sh
python3 tools/multiversion/smoke_test.py --manifest build/release/manifest.json --keep
python3 tools/multiversion/client_check.py --group <group> --loader fabric
python3 tools/multiversion/check_group.py <group>
python3 tools/qa/water_exit_test.py --jar <a jar> --loader fabric --group <group>   # every land animal out of a pond
```

Disk: the machine has little free space - delete `versions/*/*/build/libs`, `build/release`, `/tmp/prehistoricreborn-*`
after use; the smoke cache (`~/.cache/prehistoricreborn-smoke`) holds the servers and JDKs (~1.5 GB).
