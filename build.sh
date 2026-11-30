#!/bin/sh
# Сборка: загрузка ANTLR (один раз), генерация парсера по грамматике
# и компиляция исходников в out/classes.
ROOT="$(cd "$(dirname "$0")" && pwd)"
ANTLR_VERSION=4.13.2
ANTLR_JAR="$ROOT/lib/antlr-$ANTLR_VERSION-complete.jar"
ANTLR_URL="https://repo1.maven.org/maven2/org/antlr/antlr4/$ANTLR_VERSION/antlr4-$ANTLR_VERSION-complete.jar"
GENERATED="$ROOT/out/generated"

if [ ! -f "$ANTLR_JAR" ]; then
    echo "Downloading ANTLR $ANTLR_VERSION to lib/ ..." >&2
    mkdir -p "$ROOT/lib" || exit 1
    curl -fsSL -o "$ANTLR_JAR.part" "$ANTLR_URL" || exit 1
    mv "$ANTLR_JAR.part" "$ANTLR_JAR" || exit 1
fi

java -jar "$ANTLR_JAR" -Dlanguage=Java -visitor -no-listener \
    -package confjson.parser -Xexact-output-dir \
    -o "$GENERATED/confjson/parser" "$ROOT/src/confjson/parser/ConfigLang.g4" || exit 1
javac -encoding UTF-8 --release 17 -cp "$ANTLR_JAR" -d "$ROOT/out/classes" \
    -sourcepath "$ROOT/src:$GENERATED" "$ROOT/src/confjson/Main.java" || exit 1
