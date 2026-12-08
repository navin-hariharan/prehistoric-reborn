# Multi-version, multi-loader build (NeoForge, Fabric, Forge)

Prehistoric Reborn builds for **NeoForge**, **Fabric** and **Forge**, one jar per loader and Minecraft version. Each
Minecraft version is its own folder under `versions/` - its own Gradle build, wrapper and plugin versions, because the
code and the tools differ between Minecraft versions (26.x moved to Java 25 and newer Gradle plugins). `build.sh` runs
each version's Gradle on the Java it needs - found on the machine or downloaded once (Temurin) into
`~/.cache/prehistoricreborn/jdks/`; running `./gradlew` in `versions/26.x` yourself works from any Java 17+ as well: `gradle/gradle-daemon-jvm.properties`
(written by `./gradlew updateDaemonJvm --jvm-version=25`) has Gradle run the build on Java 25, downloading it if needed. Inside a version
the layout follows the [MultiLoader template](https://github.com/jaredlll08/MultiLoader-Template): common code + one
small module per loader. What does not depend on the Minecraft version - textures, models, sounds, language files,
data - is kept once, in `shared/`.

## Layout

```
mod.properties                  the mod itself: id, name, licence, version (the same for every Minecraft version)
build.sh                        builds every version, then gathers all jars in build/release/ (+ manifest.json)
<loader>-build.sh               neoforge-build.sh, fabric-build.sh, forge-build.sh: build.sh for one loader
pc-check.sh                     the full check on your own PC: build (several versions at once), smoke-test every jar
                                (several servers at once), the water test; report in build/pc-check/REPORT.md
shared/resources/               assets/ and data/ every version ships (a version can override or add files)
versions/
  1.21.1/                       Minecraft 1.21.1 - Java 21 - its own Gradle build (gradlew, settings.gradle)
    gradle.properties           loader / mapping / library versions for this Minecraft version
    common/                     the code the loaders share: compiled against vanilla Minecraft only
      src/main/java
      src/main/accesstransformer.cfg   vanilla members the common code needs opened (compiling only)
      src/main/resources        this version's own resources (additions / overrides of shared/resources)
    neoforge/  fabric/  forge/  each loader's entry points, event wiring, metadata (src/main/templates)
    gradle/loader.gradle        what the loader modules share: common sources + resources into the jar, jar name
  26.3/                         a version group (Java 25, Gradle 9.8, unobfuscated: Loom without remapping, ModDevGradle 2,
                                ForgeGradle 7 - Forge 6x's EventBus 7: one bus per event type, XEvent.BUS)
tools/  docs/  .github/
```

A new Minecraft version starts as a copy of the nearest existing `versions/<mc>/` folder: change its
`gradle.properties` and plugin versions, then port its `common/` and loader code to that version's Minecraft.

## How loader differences are handled

* **Platform services** - `com.prehistoricreborn.platform.Services.PLATFORM` (an `IPlatformHelper` found with
  `ServiceLoader`; each module lists its implementation in `META-INF/services`): spawn eggs, the creative tab builder,
  menus with extra data, taming event, persistent entity data, flammability / sound type, body parts -> animal, ...
* **Registration** - the registry classes (`registry/Mod*.java`) use `platform.registry.DeferredRegister` /
  `DeferredHolder` (same API as NeoForge's). NeoForge and Forge fill the registries in their `RegisterEvent`; Fabric
  registers them during mod init, in registry order (entity types before items). Pass `DeferredHolder.delegate()` where
  vanilla keeps a `Holder` (mob effects): on Fabric / Forge vanilla compares holders by identity.
* **Game events** - common handlers register on `platform.event.CommonEvents`; each loader fires them from its own
  events. Fabric uses Fabric API callbacks and, where Fabric API has no event, small mixins (`fabric/.../mixin`, each one
  documented): dismounting, damage, sounds, entity ticks, explosions, projectile impacts, multipart body parts, and on
  the client the creative tab panel, the camera shake and the riding pose.
* **Registrations handed to the loader** - attributes, spawn placements, creative tab entries (`PrehistoricReborn`),
  renderers, model layers, menu screens (`client.PrehistoricRebornClient`, `client.lab.LabClientEvents`, through
  `client.platform.ClientRegistrars`).
* **Per-loader classes** - `platform.PartEntityBase` and `platform.MultipartAnimal` exist once per module (NeoForge /
  Forge: their `PartEntity`; Fabric: plain entity + mixins). The copies in `versions/1.21.1/common/src/main/java` only let the common code
  compile; the loader builds leave them out (`versions/1.21.1/gradle/loader.gradle`).
* **Config** - the mod's own config code (`config.ConfigSpec` / `config.ConfigFile`), the same on every loader: TOML
  files `config/prehistoricreborn-common.toml` and `-client.toml` in NeoForge's layout (existing files keep working),
  reloaded when edited. Nothing to install for it on any loader.
* **Automation** - the lab machines are a `WorldlyContainer` (vanilla hoppers on every loader, Fabric's transfer API)
  and an item-handler capability on NeoForge / Forge (pipes).
* **JEI / Jade** - optional on all loaders: `@JeiPlugin` / `@WailaPlugin` on NeoForge / Forge, the `jei_mod_plugin` /
  `jade` entrypoints in `fabric.mod.json`.

## Building

```
./build.sh                                              # every Minecraft version and loader -> build/release/
VERSIONS=1.21.1 ./build.sh                              # one Minecraft version
./build.sh -Penabled_loaders=fabric                     # one loader (any -P is passed to every version's build)
./fabric-build.sh                                       # the same: neoforge-build.sh, fabric-build.sh, forge-build.sh
./build.sh -Prelease_channel=beta -Prelease_number=3
JOBS=3 ./build.sh                                       # 3 Minecraft versions at once (~4-5 GB of memory each)
./pc-check.sh                                           # build + smoke tests + water test with all your cores

cd versions/1.21.1                                      # or work in one version directly:
./gradlew build                                         #   -> versions/1.21.1/build/release/
./gradlew :neoforge:runClient   ./gradlew :fabric:runClient   ./gradlew :forge:runClient
```

Jar names: `prehistoricreborn-<version>+mc<minecraft>-<loader>.jar`, or for a version group
`prehistoricreborn-<version>+mc<lowest>-<highest>-<loader>.jar` (e.g. `prehistoricreborn-3.1.0+mc1.21.2-1.21.3-neoforge.jar`);
the version is `mod_version` (`mod.properties`)
plus the release channel: `1.5.0-beta.3`, `1.5.0` for a release, `1.5.0-dev` without a channel. `build/release/manifest.json`
lists each jar with its loader, Minecraft and Java version (read by the release workflow). Versions of the loaders and
libraries: each `versions/<mc>/gradle.properties`.

IDE: open a `versions/<mc>/` folder as a Gradle project. The loader modules compile the common sources in their
`compileJava` (they are not a source folder of the module), so an IDE may show the common classes as unresolved inside
`neoforge/`, `fabric/`, `forge/` - the Gradle build and runs are not affected.

## Minecraft versions: one master source, version groups

The mod supports Minecraft 1.20.1 to 26.x from **one** source tree. `versions/1.21.1` is the **master**: plain, valid
Minecraft 1.21.1 Java that every tool reads (anim harness, check_sides, perf audit...). Every other Minecraft version
is a **version group** - one Gradle build in `versions/<group>/` making one jar per loader for one or more Minecraft
versions that share an API (`1.20.3-1.20.4`, `1.21.6-1.21.8`...). The groups, their Minecraft versions, Java and
loaders are listed in `tools/multiversion/groups.json`; the jars declare the whole range in their metadata, and the
release uploads each jar with all its Minecraft versions.

A group's build does not have sources of its own. While Gradle configures it, `tools/multiversion/prepare.py <group>
<loader>` writes `versions/<group>/build/preprocessed/<loader>/`: the master's common and loader sources run through
the **preprocessor** for that Minecraft version and loader, plus the converted data (below). Only changed files are
rewritten. Version differences live IN the master, in three forms (use the lightest that works):

1. **`//#if` blocks** (`tools/multiversion/preprocess.py`, in the style of ReplayMod's preprocessor). The master keeps
   the 1.21.1 code active and the other branches commented out with `//$$ `; for another version the preprocessor
   swaps them. Blocks nest and have `//#elseif` / `//#else`:

   ```java
   //#if MC >= 12005
   stack.set(ModDataComponents.DNA.get(), dna);
   //#else
   //$$ CODEC.encodeStart(NbtOps.INSTANCE, dna).result().ifPresent(t -> stack.getOrCreateTag().put(NBT_KEY, t));
   //#endif
   ```

   `MC` is the target as `major*10000 + minor*100 + patch`: 1.20.1 = `12001`, 1.21 = `12100`, 1.21.1 = `12101`,
   1.21.11 = `12111`, 26.1 = `260100`, 26.3 = `260300`. Mark each difference at the version that introduced the new
   form, so the groups in between get it right without more work. Other names: `LOADER == "forge"`, `FABRIC`, `FORGE`,
   `NEOFORGE` (in the common code they are all false on the master: loader differences belong in the platform
   services). `.cfg` / `.accesswidener` / `.toml` files use `##if` ... `##endif` and `#$$ `. A whole file that only
   exists for some versions is wrapped in one block (e.g. `platform/version/LegacyAttributes.java`).
2. **Helpers** in `com.prehistoricreborn.platform.version.VersionCompat` (and the client's
   `client.version.ClientCompat`): one `//#if` instead of one per call site (item NBT vs data components, modifiers by
   id or UUID, `hurtAndBreak`, vertices...). On the master each helper is a one-line call of the 1.21.1 API.
3. **Renames** (`tools/multiversion/renames.json`): textual replacements applied to the active lines of every Java
   file for versions below a given one - API renames and mechanical call-site rewrites that would otherwise need
   hundreds of blocks (`ResourceLocation.fromNamespaceAndPath(` -> `new ResourceLocation(` before 1.21,
   `PathType` -> `BlockPathTypes` before 1.20.5, ...). Keep each rule narrow; say why in its `"why"`.

Rarely, a whole file is too different: `versions/<group>/overrides/<path as in versions/1.21.1>` replaces the master's
file for that group (still preprocessed); `<file>.remove` drops it.

`python3 tools/multiversion/preprocess.py --check versions/1.21.1` verifies the master is in its 1.21.1 state (and
every block balanced); `python3 tools/multiversion/test_preprocess.py` tests the preprocessor;
`python3 tools/multiversion/check_group.py [group]` runs `tools/qa/check_sides.py` on a group's preprocessed code.

**Data** (`tools/multiversion/resources.py`): `shared/resources/data` is written for 1.21.1. For an older target the
data is converted while preparing: the folder names (`loot_table` -> `loot_tables` ... before 1.21), the 1.20.5 item
formats (recipe results, advancement icons and item predicates, `match_tool` enchantments), tag entries from other
mods / later versions made optional, the `c:` tags mapped to Forge's `forge:` / Fabric's old names, ids renamed or
missing in old versions, and `pack.mcmeta`'s `pack_format` (groups.json; 1.21.9+: `min_format` / `max_format`). For a
newer target it converts upward (1.21.2 recipe ingredients, 26.2 advancement entity predicates) and, from 1.21.4,
generates the item model definitions (`assets/<ns>/items/<id>.json`, one per item model: spawn eggs tinted on 1.21.4,
drawn textures from 1.21.5 - `tools/item_art/spawn_eggs.py` -, the lab machines a `minecraft:special` model of the
mod's own type). Other assets go in unchanged. Templates (mods.toml) may use `##if` blocks: their inactive lines are
dropped before Gradle expands them.

### Adding a version group

1. Add it to `tools/multiversion/groups.json` (dir, the Minecraft versions, the one compiled against, Java, loaders,
   pack formats).
2. Copy `versions/1.20.1/` (settings.gradle, build.gradle, gradle.properties, the loader `build.gradle`s and the
   wrapper; not `build/`) to `versions/<group>/` and set the loader / mapping / library versions, `group_dir`,
   `minecraft_version` and `minecraft_versions`. `settings.gradle` lists the loaders that exist for it (`available`).
   The loader `build.gradle`s apply `tools/multiversion/gradle/loader.gradle`; the root applies `group.gradle`.
3. Compile and fix. For fast rounds, write the classpath once
   (`gradle -I ../../tools/multiversion/print_classpath.gradle :fabric:printClasspath` in the group's folder), then
   `tools/multiversion/dev_compile.sh <group> <loader>` runs javac directly (seconds; errors in
   `/tmp/javac_<group>_<loader>.log`). Fix each error in the master with a block, a helper or a rename - never in
   `build/preprocessed` - and keep `preprocess.py --check` and the 1.21.1 build passing.
4. Smoke-test each jar on a dedicated server (`tools/multiversion/smoke_test.py`, below).

### Smoke test

`python3 tools/multiversion/smoke_test.py --jar <jar> --loader <loader> --group <group>` installs the loader's
dedicated server (cached in `~/.cache/prehistoricreborn-smoke`; Fabric also gets Fabric API), starts it on a flat
world and, through the console, places every block of the mod, drops every item, summons every entity, lets the
world run, kills them all, reloads the data packs, saves and stops. It fails on an id the game doesn't know, a crash,
or any error / exception / mixin failure / data that failed to load in the log (known harmless lines: `IGNORED`).
`--keep` keeps the server folder (`/tmp/prehistoricreborn-smoke-<group>-<loader>`) to look at;
`--manifest build/release/manifest.json` tests every jar a build made (CI does).

`python3 tools/multiversion/client_check.py --group <group> --loader <loader>` (after a `--keep` smoke test) is the
client side: the group's dev client (`runClient`) on a virtual display with software rendering, straight into the
smoke test's world with every animal standing in front of the player, then a lab machine opened and the creative
inventory on the mod's tab page, the lab machine and its items in hand, the guidebook - screenshots of each step in
`/tmp` (look at them) and the log checked for errors. It takes the entity ids from the loader's jar (build it first).
Needs Xvfb, ImageMagick, `pip install python-xlib nbtlib`; 26.x (SDL 3) runs through Mesa's EGL (the script sets
`SDL_VIDEO_FORCE_EGL`: Xvfb's GLX has no sRGB visual) and needs `JAVA_HOME` on a JDK 25.

## Checks

`python3 tools/qa/check_sides.py` (Minecraft version: `PR_MC=1.21.1`, the default) checks the common code alone and each loader as shipped (common + module): no loader API
in the common code, no client-only class reachable from server code, the metadata of all three loaders.
