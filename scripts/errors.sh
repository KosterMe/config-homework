#!/bin/sh
# Демонстрация сообщений об ошибках на файлах из examples/errors.
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
"$ROOT/build.sh" || exit 1
for file in "$ROOT"/examples/errors/*.conf; do
    echo "=== examples/errors/$(basename "$file") ==="
    java -cp "$ROOT/out/classes:$ROOT/lib/antlr-4.13.2-complete.jar" confjson.Main \
        < "$file" 2>&1
    echo "exit code: $?"
done
