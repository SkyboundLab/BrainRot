#!/usr/bin/env bash
# Offline build: compiles against the Spigot 26.3 API jar and packs BrainRot.jar.
# Usage: ./build.sh [path-to-spigot-api.jar]   (default: /tmp/deps/spigot-api.jar)
set -euo pipefail
cd "$(dirname "$0")"
API="${1:-/tmp/deps/spigot-api.jar}"
JAVAC="${JAVA_HOME:-$HOME/jdk-25}/bin/javac"
[ -x "$JAVAC" ] || JAVAC="$(command -v javac)"
[ -f "$API" ] || { echo "Spigot API jar not found: $API"; echo "Run ./gradlew build instead (needs internet)."; exit 1; }

rm -rf build/classes
mkdir -p build/classes
"$JAVAC" --release 21 -cp "$API" -d build/classes \
  $(find src/main/java -name '*.java')
cp -r src/main/resources/. build/classes/
JAR_TOOL="$(dirname "$JAVAC")/jar"
[ -x "$JAR_TOOL" ] || JAR_TOOL="$(command -v jar)"
(cd build/classes && "$JAR_TOOL" cf ../../BrainRot-1.0.0.jar .)
echo "Built BrainRot-1.0.0.jar"
ls -lh BrainRot-1.0.0.jar
