#!/bin/sh
# Перевод в JSON всех примеров конфигураций из каталога examples.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
"$ROOT/build.sh" || exit 1
for file in "$ROOT"/examples/*.conf; do
    echo "=== examples/$(basename "$file") ==="
    java -cp "$ROOT/out/classes:$ROOT/lib/antlr-4.13.2-complete.jar" confjson.Main < "$file"
done
