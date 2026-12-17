#!/usr/bin/env bash
# Builds the zero-dependency Java Graphing Library, runs the component test
# suite and renders the demo charts headless into samples/.
#
# Requirements: a JDK (javac) - nothing else. No Maven, no Gradle, no
# external libraries.
set -euo pipefail
cd "$(dirname "$0")"

OUT=out
rm -rf "$OUT"
mkdir -p "$OUT/classes"

echo "== [1/4] Compiling main sources =="
find src/main -name '*.java' | sort > "$OUT/main.sources"
javac -encoding UTF-8 -d "$OUT/classes" @"$OUT/main.sources"

echo "== [2/4] Compiling test sources =="
find src/test -name '*.java' | sort > "$OUT/test.sources"
javac -encoding UTF-8 -cp "$OUT/classes" -d "$OUT/classes" @"$OUT/test.sources"

echo "== [3/4] Running component tests (headless) =="
java -Djava.awt.headless=true -cp "$OUT/classes" graphing.test.TestRunner

echo "== [4/4] Rendering demo charts (headless) =="
rm -rf samples
mkdir -p samples
java -Djava.awt.headless=true -cp "$OUT/classes" graphing.demo.HeadlessDemo samples

echo "BUILD OK - see samples/ for the rendered charts"
