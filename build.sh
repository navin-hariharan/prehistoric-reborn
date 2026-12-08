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
#   JOBS=3 ./build.sh                            build up to 3 Minecraft versions at the same time (each in its own
#                                                Gradle, ~4 GB of memory each; logs in build/logs/build-<version>.log)
#
# Any arguments are passed to every version's Gradle build.
#
# Which Java runs a version's Gradle: see java_for / find_java_home below (found or downloaded automatically).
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

# ---- Java: the JVM Gradle runs on, per version (26.x's tools need Java 25; 1.20.1 / 1.21.1 build on Java 21).
# $JAVA_HOME / `java` if it is that version; else JAVA_<n>_HOME; else an installed JDK of that version (/usr/lib/jvm,
# ~/.jdks, Gradle's toolchains in ~/.gradle/jdks, /opt, /Library/Java, C:/Program Files/{Eclipse Adoptium,Java,...});
# else a Temurin JDK downloaded once into ~/.cache/prehistoricreborn/jdks/<n>.
java_major() {   # the major version of a java binary, or nothing
  "$1" -version 2>&1 | sed -n 's/.*version "\([0-9][0-9]*\)\(\.[^"]*\)\{0,1\}".*/\1/p' | head -n 1
}
java_for() {     # the Java major version Gradle must run on for a version: its java_version, at least 21
  local jv
  jv="$(sed -n 's/^java_version=\([0-9][0-9]*\).*/\1/p' "versions/$1/gradle.properties" 2>/dev/null | head -n 1)"
  [ -n "$jv" ] && [ "$jv" -gt 21 ] && echo "$jv" || echo 21
}
java_bin() {     # <home>: the java binary in a JDK home
  if [ -x "$1/bin/java" ]; then echo "$1/bin/java"; elif [ -x "$1/bin/java.exe" ]; then echo "$1/bin/java.exe"; fi
}
find_java_home() {   # <major>: a JDK home of that major version, or nothing
  local n="$1" h b var="JAVA_${1}_HOME" gh_x64="JAVA_HOME_${1}_X64" gh_arm="JAVA_HOME_${1}_ARM64"
  # (JAVA_HOME_<n>_X64 / _ARM64: what actions/setup-java sets for each JDK it installs on a GitHub runner)
  for h in "${!var:-}" "${!gh_x64:-}" "${!gh_arm:-}" "${JAVA_HOME:-}"; do
    [ -n "$h" ] && b="$(java_bin "$h")" && [ -n "$b" ] && [ "$(java_major "$b")" = "$n" ] && { echo "$h"; return 0; }
  done
  if command -v java >/dev/null 2>&1 && [ "$(java_major java)" = "$n" ]; then
    b="$(command -v java)"; b="$(readlink -f "$b" 2>/dev/null || echo "$b")"; echo "$(dirname "$(dirname "$b")")"; return 0
  fi
  for h in /usr/lib/jvm/* "$HOME"/.jdks/* "$HOME"/.gradle/jdks/* "${USERPROFILE:-/nonexistent}"/.gradle/jdks/* \
           "$HOME"/.cache/prehistoricreborn/jdks/"$n"/unpack/* "$HOME"/.cache/prehistoricreborn/jdks/"$n"/unpack/*/Contents/Home /opt/* /opt/*/* /Library/Java/JavaVirtualMachines/*/Contents/Home \
           "/c/Program Files/Eclipse Adoptium"/* "/c/Program Files/Java"/* "/c/Program Files/Microsoft"/jdk* \
           "/mnt/c/Program Files/Eclipse Adoptium"/* "/mnt/c/Program Files/Java"/*; do
    b="$(java_bin "$h")"
    case "$b" in *.exe) case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) ;; *) continue ;; esac ;; esac   # (no Windows JDKs in WSL/Linux)
    [ -n "$b" ] && [ "$(java_major "$b")" = "$n" ] && { echo "$h"; return 0; }
  done
  return 0   # (none found: prints nothing - not a failure, or `set -e` would end the script silently)
}
download_java() {    # <major>: download a Temurin JDK of that version (once) and print its home
  local n="$1" os arch ext dir url
  case "$(uname -s)" in Linux) os=linux ;; Darwin) os=mac ;; MINGW*|MSYS*|CYGWIN*) os=windows ;; *) return 1 ;; esac
  case "$(uname -m)" in x86_64|amd64) arch=x64 ;; aarch64|arm64) arch=aarch64 ;; *) return 1 ;; esac
  ext=tar.gz; [ "$os" = windows ] && ext=zip
  dir="$HOME/.cache/prehistoricreborn/jdks/$n"
  url="https://api.adoptium.net/v3/binary/latest/$n/ga/$os/$arch/jdk/hotspot/normal/eclipse"
  echo "    (no Java $n found: downloading Temurin $n into $dir - once)" >&2
  mkdir -p "$dir" && rm -rf "$dir"/download "$dir"/unpack && mkdir -p "$dir"/unpack
  curl -fL --retry 3 -o "$dir/download.$ext" "$url" >&2 || return 1
  if [ "$ext" = zip ]; then unzip -q "$dir/download.$ext" -d "$dir/unpack"; else tar -xzf "$dir/download.$ext" -C "$dir/unpack"; fi
  rm -f "$dir/download.$ext"
  for h in "$dir"/unpack/* "$dir"/unpack/*/Contents/Home; do
    [ -n "$(java_bin "$h")" ] && { echo "$h"; return 0; }
  done
  return 1
}

# ---- the Java of each version first (one at a time: a download is shared), then the builds
JHOME=(); NEED=()                     # (indexed like versions: macOS bash 3.2 has no associative arrays)
for v in "${versions[@]}"; do
  [ -f "versions/$v/gradlew" ] || { echo "versions/$v: no such Minecraft version build." >&2; exit 1; }
  need="$(java_for "$v")"
  jhome="$(find_java_home "$need")" || jhome=""
  [ -n "$jhome" ] || jhome="$(download_java "$need")" || true
  if [ -z "$jhome" ]; then
    echo "Minecraft $v builds on Java $need: install a JDK $need (e.g. Temurin, https://adoptium.net) and set JAVA_${need}_HOME or JAVA_HOME." >&2
    exit 1
  fi
  JHOME+=("$jhome")
  NEED+=("$need")
done

build_one() {   # <index in versions> [gradle args...]: one Minecraft version's Gradle build
  local i="$1"; shift
  local v="${versions[$i]}" jhome="${JHOME[$i]}" want gradle_cmd
  export JAVA_HOME="$jhome" PATH="$jhome/bin:$PATH"
  echo "==> Minecraft $v: Java ${NEED[$i]} ($jhome)"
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
}

jobs_max="${JOBS:-1}"
if [ "$jobs_max" -le 1 ] || [ "${#versions[@]}" -le 1 ]; then
  for i in "${!versions[@]}"; do build_one "$i" "$@"; done
else
  # several versions at once, each logging to its own file; any failure fails the whole build (after the others finish)
  mkdir -p build/logs
  PIDS=()
  running=0
  failed=()
  for i in "${!versions[@]}"; do
    v="${versions[$i]}"
    if [ "$running" -ge "$jobs_max" ]; then wait -n || true; running=$((running - 1)); fi
    echo "==> Minecraft $v: building in the background (build/logs/build-$v.log)"
    (build_one "$i" "$@") > "build/logs/build-$v.log" 2>&1 &
    PIDS+=($!)
    running=$((running + 1))
  done
  for i in "${!versions[@]}"; do
    v="${versions[$i]}"
    if wait "${PIDS[$i]}"; then
      echo "==> Minecraft $v: $(grep -E 'BUILD (SUCCESSFUL|FAILED)' "build/logs/build-$v.log" | tail -n 1)"
    else
      failed+=("$v")
      echo "==> Minecraft $v FAILED - the end of build/logs/build-$v.log:" >&2
      tail -n 40 "build/logs/build-$v.log" >&2
    fi
  done
  [ "${#failed[@]}" -eq 0 ] || { echo "Failed: ${failed[*]}" >&2; exit 1; }
fi

python3 tools/release/collect.py "${versions[@]}"
