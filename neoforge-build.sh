#!/usr/bin/env bash
# Builds Prehistoric Reborn for NeoForge only (every Minecraft version in versions/, or VERSIONS="1.21.1") and collects the
# jar in build/release/ with its manifest.json - the same as ./build.sh -Penabled_loaders=neoforge.
#
#   ./neoforge-build.sh
#   ./neoforge-build.sh -Prelease_channel=beta -Prelease_number=3
#   VERSIONS="1.21.1" ./neoforge-build.sh
#
# Any arguments are passed to Gradle (see build.sh). Other loaders: neoforge-build.sh, fabric-build.sh, forge-build.sh;
# all of them: build.sh.
set -euo pipefail
cd "$(dirname "$0")"
exec ./build.sh -Penabled_loaders=neoforge "$@"
