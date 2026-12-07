# Multi-version, multi-loader build (NeoForge, Fabric, Forge)

Prehistoric Reborn builds for **NeoForge**, **Fabric** and **Forge**, one jar per loader and Minecraft version. Each
Minecraft version is its own folder under `versions/` - its own Gradle build, wrapper and plugin versions, because the
code and the tools differ between Minecraft versions (26.x moved to Java 25 and newer Gradle plugins). Inside a version
the layout follows the [MultiLoader template](https://github.com/jaredlll08/MultiLoader-Template): common code + one
small module per loader. What does not depend on the Minecraft version - textures, models, sounds, language files,
data - is kept once, in `shared/`.

## Layout

```
mod.properties                  the mod itself: id, name, licence, version (the same for every Minecraft version)
build.sh                        builds every version, then gathers all jars in build/release/ (+ manifest.json)
<loader>-build.sh               neoforge-build.sh, fabric-build.sh, forge-build.sh: build.sh for one loader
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
  26.3/                         (next: the same layout)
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

cd versions/1.21.1                                      # or work in one version directly:
./gradlew build                                         #   -> versions/1.21.1/build/release/
./gradlew :neoforge:runClient   ./gradlew :fabric:runClient   ./gradlew :forge:runClient
```

Jar names: `prehistoricreborn-mc<minecraft>-<version>-<loader>.jar`; the version is `mod_version` (`mod.properties`)
plus the release channel: `1.5.0-beta.3`, `1.5.0` for a release, `1.5.0-dev` without a channel. `build/release/manifest.json`
lists each jar with its loader, Minecraft and Java version (read by the release workflow). Versions of the loaders and
libraries: each `versions/<mc>/gradle.properties`.

IDE: open a `versions/<mc>/` folder as a Gradle project. The loader modules compile the common sources in their
`compileJava` (they are not a source folder of the module), so an IDE may show the common classes as unresolved inside
`neoforge/`, `fabric/`, `forge/` - the Gradle build and runs are not affected.

## Checks

`python3 tools/qa/check_sides.py` (Minecraft version: `PR_MC=1.21.1`, the default) checks the common code alone and each loader as shipped (common + module): no loader API
in the common code, no client-only class reachable from server code, the metadata of all three loaders.
