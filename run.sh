#!/bin/sh
# Сборка и запуск инструмента: текст на учебном языке читается из
# стандартного ввода, JSON выводится в стандартный вывод.
ROOT="$(cd "$(dirname "$0")" && pwd)"
"$ROOT/build.sh" || exit 1
java -cp "$ROOT/out/classes:$ROOT/lib/antlr-4.13.2-complete.jar" confjson.Main "$@"
