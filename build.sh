#!/usr/bin/env bash
# Builds Prehistoric Reborn for every Minecraft version in versions/ (each is its own Gradle build, with its own wrapper)
# and collects every jar in build/release/ with one manifest.json (what the release workflow publishes).
#
#   ./build.sh                                   every version, every loader (a -dev build)
#   ./build.sh -Prelease_channel=beta -Prelease_number=3
#   VERSIONS="1.21.1" ./build.sh                 only some Minecraft versions (space- or comma-separated)
#   ./build.sh -Penabled_loaders=neoforge,fabric only some loaders
#
# Any arguments are passed to every version's `./gradlew build`.
set -euo pipefail
cd "$(dirname "$0")"

if [ -n "${VERSIONS:-}" ]; then
  read -r -a versions <<< "${VERSIONS//,/ }"
else
  versions=()
  for d in versions/*/; do [ -f "$d/gradlew" ] && versions+=("$(basename "$d")"); done
fi
[ ${#versions[@]} -gt 0 ] || { echo "No Minecraft versions to build (versions/<version>/gradlew)." >&2; exit 1; }

for v in "${versions[@]}"; do
  [ -f "versions/$v/gradlew" ] || { echo "versions/$v: no such Minecraft version build." >&2; exit 1; }
  echo "==> Minecraft $v"
  (cd "versions/$v" && chmod +x gradlew && ./gradlew build --no-daemon --stacktrace "$@")
done

python3 tools/release/collect.py "${versions[@]}"
