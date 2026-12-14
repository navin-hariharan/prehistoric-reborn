#!/usr/bin/env bash
# The full check, on your own PC (WSL, Linux or macOS), using its cores and memory:
#   1. builds every Minecraft version and loader - several versions at once if there is memory for it (build.sh JOBS);
#   2. smoke-tests every jar on a dedicated server - several at once (smoke_test.py --jobs): every block, item and
#      animal, fights, an explosion, /reload, errors in the log;
#   2b. the same with the performance mods most packs ship (smoke_test.py --modpack: Lithium / Canary, ModernFix,
#      FerriteCore, Krypton);
#   3. the water test on every jar (tools/qa/water_all.py): every land animal must get out of a pond whose banks stand
#      a block above the water - several servers at once.
# The jars go to build/release/, the report and every log to build/pc-check/ (REPORT.md first) in this folder.
#
#   ./pc-check.sh              everything (about 30-60 minutes on an 8-core PC with 16 GB)
#   ./pc-check.sh --quick      build and smoke tests only
#   VERSIONS="26.3" ./pc-check.sh   only some Minecraft versions
#
# Needs python3 and curl (and rsync under WSL: sudo apt install rsync). Java and the Minecraft servers are downloaded
# once into ~/.cache. Under WSL the work is done on WSL's own disk (much faster than /mnt/c), then copied back.
set -uo pipefail
SRC="$(cd "$(dirname "$0")" && pwd)"
QUICK=0
[ "${1:-}" = "--quick" ] && QUICK=1
START=$(date +%s)

for t in python3 curl; do
  command -v "$t" >/dev/null 2>&1 || { echo "pc-check: $t is missing (sudo apt install $t)" >&2; exit 2; }
done

# ---- what this machine has
CORES=$(nproc 2>/dev/null || sysctl -n hw.ncpu 2>/dev/null || echo 4)
MEM_GB=$(awk '/MemTotal/ {print int($2 / 1048576)}' /proc/meminfo 2>/dev/null)
[ -n "$MEM_GB" ] || MEM_GB=$(( $(sysctl -n hw.memsize 2>/dev/null || echo 8589934592) / 1073741824 ))
clamp() { local v=$1 lo=$2 hi=$3; [ "$v" -lt "$lo" ] && v=$lo; [ "$v" -gt "$hi" ] && v=$hi; echo "$v"; }
# a version's Gradle build: ~4-5 GB and a few cores; a test server: ~2.5 GB and a core or two
BUILD_JOBS=$(clamp $(( MEM_GB / 6 )) 1 3)
BUILD_JOBS=$(clamp "$BUILD_JOBS" 1 $(( CORES / 2 > 0 ? CORES / 2 : 1 )))
TEST_JOBS=$(clamp $(( MEM_GB / 3 )) 1 8)
TEST_JOBS=$(clamp "$TEST_JOBS" 1 "$CORES")
echo "pc-check: $CORES cores, ${MEM_GB} GB - $BUILD_JOBS Minecraft version(s) built at once, $TEST_JOBS test server(s) at once"

# ---- where to work: WSL's own disk rather than the Windows drive (Gradle on /mnt/c is several times slower)
WORK="$SRC"
if [[ "$SRC" == /mnt/* ]]; then
  command -v rsync >/dev/null 2>&1 || { echo "pc-check: rsync is missing (sudo apt install rsync)" >&2; exit 2; }
  WORK="$HOME/.cache/prehistoricreborn/pc-check/src"
  mkdir -p "$WORK"
  echo "pc-check: copying the sources to $WORK (WSL's disk)"
  rsync -a --delete --exclude '.git/' --exclude 'build/' --exclude '.gradle/' --exclude 'run/' --exclude '__pycache__/' \
    --exclude 'versions/*/build/' --exclude 'versions/*/*/build/' "$SRC/" "$WORK/"
fi
cd "$WORK" || exit 2
chmod +x build.sh versions/*/gradlew 2>/dev/null || true
OUT="$WORK/build/pc-check"
rm -rf "$OUT"
mkdir -p "$OUT"
REPORT="$OUT/REPORT.md"
{
  echo "# Prehistoric Reborn - PC check"
  echo
  echo "$(date) - $CORES cores, ${MEM_GB} GB; versions: ${VERSIONS:-all}"
  echo
} > "$REPORT"
phase() { echo; echo "==== $* ($(( ($(date +%s) - START) / 60 )) min)"; }
status=0

# ---- 1. build
phase "1. building"
t0=$(date +%s)
JOBS=$BUILD_JOBS ./build.sh > "$OUT/build.log" 2>&1
rc=$?
cp build/logs/build-*.log "$OUT/" 2>/dev/null || true
{
  echo "## Build: $([ $rc -eq 0 ] && echo OK || echo FAILED) ($(( ($(date +%s) - t0) / 60 )) min)"
  echo
  grep -h "BUILD SUCCESSFUL\|BUILD FAILED\|==> Minecraft" "$OUT/build.log" | sed 's/^/    /'
  ls build/release/*.jar 2>/dev/null | sed 's#.*/#    #'
  echo
} >> "$REPORT"
if [ $rc -ne 0 ]; then
  echo "pc-check: the build FAILED - see $OUT/build.log" >&2
  { echo '```'; grep -B2 -A12 "error:\|FAILURE\|What went wrong" "$OUT/build.log" | head -80; echo '```'; } >> "$REPORT"
  status=1
else
  # ---- 2. smoke tests
  phase "2. smoke tests ($TEST_JOBS at once)"
  t0=$(date +%s)
  rm -f /tmp/smoke-*.out
  python3 tools/multiversion/smoke_test.py --manifest build/release/manifest.json --jobs "$TEST_JOBS" > "$OUT/smoke.log" 2>&1
  rc=$?
  [ $rc -eq 0 ] || status=1
  for f in /tmp/smoke-*.out; do [ -f "$f" ] && cp "$f" "$OUT/"; done
  for d in /tmp/prehistoricreborn-smoke-*; do [ -f "$d/smoke.log" ] && cp "$d/smoke.log" "$OUT/server-$(basename "$d" | sed 's/prehistoricreborn-smoke-//').log"; done
  {
    echo "## Smoke tests: $([ $rc -eq 0 ] && echo 'all passed' || echo FAILED) ($(( ($(date +%s) - t0) / 60 )) min)"
    echo
    grep -h "smoke test:" "$OUT/smoke.log" | sed 's/^/    /'
    echo
    # the errors of a failed one
    for f in "$OUT"/smoke-*.out; do
      grep -q "FAILED" "$f" 2>/dev/null && { echo "### $(basename "$f")"; echo '```'; grep -A3 "log:[0-9]\|problem" "$f" | head -40; echo '```'; }
    done
  } >> "$REPORT"

  # ---- 2b. the modpack test: the smoke test with the performance mods most packs ship
  if [ $QUICK -eq 0 ]; then
    phase "2b. modpack test ($TEST_JOBS at once)"
    t0=$(date +%s)
    rm -f /tmp/modpack-*.out
    python3 tools/multiversion/smoke_test.py --manifest build/release/manifest.json --jobs "$TEST_JOBS" --modpack \
      > "$OUT/modpack.log" 2>&1
    rc=$?
    [ $rc -eq 0 ] || status=1
    for f in /tmp/modpack-*.out; do [ -f "$f" ] && cp "$f" "$OUT/"; done
    { echo "## Modpack test (Lithium / Canary, ModernFix, FerriteCore, Krypton): $([ $rc -eq 0 ] && echo 'all passed' || echo FAILED) ($(( ($(date +%s) - t0) / 60 )) min)"
      echo
      grep -h "smoke test:" "$OUT/modpack.log" | sed 's/^/    /'
      echo
      for f in "$OUT"/modpack-*.out; do
        grep -q "FAILED" "$f" 2>/dev/null && { echo "### $(basename "$f")"; echo '```'; grep -A3 "log:[0-9]\\|problem\\|modpack:" "$f" | head -40; echo '```'; }
      done
    } >> "$REPORT"
  fi

  # ---- 3. the water test, every jar (several at once)
  if [ $QUICK -eq 0 ]; then
    phase "3. water test"
    t0=$(date +%s)
    python3 tools/qa/water_all.py --manifest build/release/manifest.json --jobs "$TEST_JOBS" --logs "$OUT" \
      --summary "$OUT/water-summary.md" > "$OUT/water-all.log" 2>&1 || status=1
    { echo "## Water test (every jar: land animals out of a pond with banks a block above the water)"; echo
      cat "$OUT/water-summary.md" 2>/dev/null; } >> "$REPORT"
    for d in /tmp/water_exit-*/; do
      [ -f "$d/water.log" ] && cp "$d/water.log" "$OUT/water-server-$(basename "$d" | sed 's/^water_exit-//').log"
    done
    echo "($(( ($(date +%s) - t0) / 60 )) min)" >> "$REPORT"
  fi
fi

echo >> "$REPORT"
echo "Total: $(( ($(date +%s) - START) / 60 )) min - $([ $status -eq 0 ] && echo 'everything passed' || echo 'SOMETHING FAILED (see above)')" >> "$REPORT"

# ---- back to the Windows folder
if [ "$WORK" != "$SRC" ]; then
  rm -rf "$SRC/build/pc-check"
  mkdir -p "$SRC/build/release" "$SRC/build/pc-check"
  cp -r "$OUT/." "$SRC/build/pc-check/"
  cp build/release/* "$SRC/build/release/" 2>/dev/null || true
fi
echo
cat "$REPORT"
echo
echo "pc-check: report and logs in $SRC/build/pc-check/ (REPORT.md), jars in $SRC/build/release/"
exit $status
