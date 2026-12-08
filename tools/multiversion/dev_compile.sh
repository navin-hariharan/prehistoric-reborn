#!/usr/bin/env bash
# Porting aid: compiles one group's preprocessed sources with javac directly (seconds instead of a Gradle build).
#   tools/multiversion/dev_compile.sh <group> <loader> [classpath file]
# The classpath file (default /tmp/cp_<group>_<loader>.txt) is written once by
#   cd versions/<group> && gradle -I tools/multiversion/print_classpath.gradle :<loader>:printClasspath
# Errors go to /tmp/javac_<group>_<loader>.log; prints the number of errors.
set -uo pipefail
cd "$(dirname "$0")/../.."
g="$1"; l="$2"; cp="${3:-/tmp/cp_${g}_${l}.txt}"
python3 tools/multiversion/prepare.py "$g" "$l" >/dev/null || exit 2
pre="versions/$g/build/preprocessed/$l"
rel=$(sed -n 's/^java_version=//p' "versions/$g/gradle.properties")
out=/tmp/javac_out_${g}_${l}; rm -rf "$out"; mkdir -p "$out"
find "$pre/java" "$pre/common-java" -name '*.java' > /tmp/javac_files_${g}_${l}.txt
# javac of $JAVA_HOME if set (26.x needs a JDK 25), else the one on the PATH
"${JAVA_HOME:+$JAVA_HOME/bin/}javac" -J-Xmx2500m -proc:none --release "$rel" -encoding UTF-8 -nowarn -Xmaxerrs 100000 -d "$out" \
  -cp "$(cat "$cp")" @/tmp/javac_files_${g}_${l}.txt > /tmp/javac_${g}_${l}.log 2>&1
grep -c ": error:" /tmp/javac_${g}_${l}.log
