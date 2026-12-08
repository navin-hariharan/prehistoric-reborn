#!/usr/bin/env bash
# CI: ./build.sh, retried when it fails because a repository refused or dropped a download (GitHub's shared runners
# get "429 Too Many Requests" from Maven Central now and then) - not when the code fails to compile.
#
#   tools/release/build_with_retry.sh [build.sh arguments...]
set -uo pipefail
cd "$(dirname "$0")/../.."
tries=3
for attempt in $(seq 1 $tries); do
  rm -rf build/logs
  ./build.sh "$@" 2>&1 | tee build.log
  status=${PIPESTATUS[0]}
  [ "$status" -eq 0 ] && exit 0
  # (with JOBS > 1 each version's Gradle output is in build/logs/build-<version>.log)
  if [ "$attempt" -eq "$tries" ] || ! cat build.log build/logs/build-*.log 2>/dev/null | grep -qE "status code (408|429|5[0-9][0-9])|Too Many Requests|Could not (GET|HEAD) '|Connection reset|Read timed out|connect timed out|Remote host terminated"; then
    exit "$status"
  fi
  wait=$((attempt * 120))
  echo "::warning::A dependency download failed (network / rate limit), not the code. Retrying in ${wait}s (try $((attempt + 1)) of $tries)."
  sleep "$wait"
done
