#!/bin/sh
# Сборка и запуск тестов.
ROOT="$(cd "$(dirname "$0")" && pwd)"
ANTLR_JAR="$ROOT/lib/antlr-4.13.2-complete.jar"
cd "$ROOT" || exit 1
"$ROOT/build.sh" || exit 1
javac -encoding UTF-8 --release 17 -d "$ROOT/out/test-classes" \
    -cp "$ROOT/out/classes:$ANTLR_JAR" \
    -sourcepath "$ROOT/tests" "$ROOT/tests/confjson/TestRunner.java" || exit 1
java -cp "$ROOT/out/classes:$ROOT/out/test-classes:$ANTLR_JAR" confjson.TestRunner
