#!/usr/bin/env bash
# Builds Prehistoric Reborn for every Minecraft version in versions/ (each is its own Gradle build, with its own wrapper)
# and collects every jar in build/release/ with one manifest.json (what the release workflow publishes).
#
#   ./build.sh                                   every version, every loader (a -dev build)
#   ./build.sh -Prelease_channel=beta -Prelease_number=3
#   VERSIONS="1.21.1" ./build.sh                 only some Minecraft versions (space- or comma-separated)
#   ./build.sh -Penabled_loaders=neoforge,fabric only some loaders
#   ./neoforge-build.sh, ./fabric-build.sh, ./forge-build.sh   one loader (they call this script)
#
#   GRADLE=/path/to/gradle ./build.sh            use this Gradle for every version
#
# Any arguments are passed to every version's Gradle build.
#
# Which Gradle runs a version: $GRADLE if set; else an already-unpacked copy of the version its wrapper asks for
# (gradle-wrapper.properties) from the Gradle cache - whatever URL it was downloaded from (the wrapper only looks in the
# cache folder named after its own URL's hash, so it would download it again); else `gradle` on the PATH if it is that
# version; else the version's own wrapper (./gradlew), which downloads it.
set -euo pipefail
cd "$(dirname "$0")"

if [ -n "${VERSIONS:-}" ]; then
  read -r -a versions <<< "${VERSIONS//,/ }"
else
  versions=()
  for d in versions/*/; do [ -f "$d/gradlew" ] && versions+=("$(basename "$d")"); done
fi
[ ${#versions[@]} -gt 0 ] || { echo "No Minecraft versions to build (versions/<version>/gradlew)." >&2; exit 1; }

# The Gradle version a version's wrapper asks for (8.14.3 from .../gradle-8.14.3-bin.zip), or nothing.
wrapper_gradle_version() {
  local props="versions/$1/gradle/wrapper/gradle-wrapper.properties"
  [ -f "$props" ] || return 0
  sed -n 's/^distributionUrl=.*gradle-\([0-9][0-9.]*[0-9]\(-[a-z0-9-]*\)\{0,1\}\)-\(bin\|all\)\.zip.*$/\1/p' "$props" | head -n 1
}

# A Gradle to run a version with (see the top of this file); prints its command, or nothing to use the wrapper.
find_gradle() {
  local want="$1" home candidate
  if [ -n "${GRADLE:-}" ]; then echo "$GRADLE"; return 0; fi
  [ -n "$want" ] || return 0
  # an unpacked copy of that version in the Gradle cache, under any URL hash (-bin or -all), finished unpacking
  for home in "${GRADLE_USER_HOME:-}" "$HOME/.gradle" "${USERPROFILE:-}/.gradle"; do
    [ -n "$home" ] && [ -d "$home/wrapper/dists" ] || continue
    for candidate in "$home"/wrapper/dists/gradle-"$want"-bin/*/gradle-"$want"/bin/gradle \
                     "$home"/wrapper/dists/gradle-"$want"-all/*/gradle-"$want"/bin/gradle; do
      [ -f "$candidate" ] || continue
      # the wrapper writes <zip>.ok next to the zip once a download is unpacked; a copy without it may be half-done
      ls "$(dirname "$(dirname "$(dirname "$candidate")")")"/*.ok >/dev/null 2>&1 || continue
      echo "$candidate"; return 0
    done
  done
  # gradle on the PATH, if it is the same version
  if command -v gradle >/dev/null 2>&1 \
      && gradle --version 2>/dev/null | grep -q "^Gradle $want\$"; then
    echo gradle; return 0
  fi
}

for v in "${versions[@]}"; do
  [ -f "versions/$v/gradlew" ] || { echo "versions/$v: no such Minecraft version build." >&2; exit 1; }
  want="$(wrapper_gradle_version "$v")"
  gradle_cmd="$(find_gradle "$want")"
  if [ -n "$gradle_cmd" ]; then
    echo "==> Minecraft $v (Gradle ${want:-?}: $gradle_cmd)"
    [ -f "$gradle_cmd" ] && chmod +x "$gradle_cmd" 2>/dev/null || true
    (cd "versions/$v" && "$gradle_cmd" build --no-daemon --stacktrace "$@")
  else
    echo "==> Minecraft $v (Gradle ${want:-?}: the version's wrapper)"
    (cd "versions/$v" && chmod +x gradlew && ./gradlew build --no-daemon --stacktrace "$@")
  fi
done

python3 tools/release/collect.py "${versions[@]}"
