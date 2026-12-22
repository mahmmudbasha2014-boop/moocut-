#!/bin/bash
# The keyframe arithmetic, with no emulator and no Android on the classpath.
# Exits non-zero if a check fails, so a broken interpolation cannot be called done.
set -e
cd "$(dirname "$0")/.."
JAVAC=${JAVAC:-javac}
JAVA=${JAVA:-java}
OUT=${OUT:-/tmp/kf-classes}
rm -rf "$OUT"
"$JAVAC" -encoding UTF-8 -d "$OUT" \
  app/src/main/java/com/mahmoud/videoeditor/Keyframes.java \
  tests/KeyframesTest.java
"$JAVA" -cp "$OUT" KeyframesTest
