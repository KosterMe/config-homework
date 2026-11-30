package confjson.json;

import java.math.BigInteger;
import java.util.Iterator;
import java.util.Map;

/**
 * Запись значений в формате JSON с отступами.
 *
 * <p>Поддерживаются {@link BigInteger} (число), {@link String} (строка) и
 * {@link Map} со строковыми ключами (объект). Ключи объекта выводятся в
 * порядке обхода словаря, вложенность обозначается отступом в два пробела.
 */
public final class JsonWriter {

    private static final String INDENT = "  ";
    private static final String NEWLINE = "\n";
    private static final char FIRST_PRINTABLE = ' ';
    private static final Map<Character, String> ESCAPES = Map.of(
            '"', "\\\"",
            '\\', "\\\\",
            '\n', "\\n",
            '\r', "\\r",
            '\t', "\\t",
            '\b', "\\b",
            '\f', "\\f");

    private JsonWriter() {
    }

    /**
     * Записывает значение в текст JSON (без перевода строки в конце).
     *
     * @param value число, строка или словарь
     * @return текст JSON
     * @throws IllegalArgumentException если значение неподдерживаемого типа
     */
    public static String write(Object value) {
        StringBuilder out = new StringBuilder();
        append(out, value, 0);
        return out.toString();
    }

    /**
     * Записывает строку в виде строкового литерала JSON с экранированием.
     *
     * @param text строка
     * @return литерал JSON в кавычках
     */
    public static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            String escape = ESCAPES.get(c);
            if (escape != null) {
                out.append(escape);
            } else if (c < FIRST_PRINTABLE) {
                out.append(String.format("\\u%04x", (int) c));
            } else {
                out.append(c);
            }
        }
        return out.append('"').toString();
    }

    private static void append(StringBuilder out, Object value, int depth) {
        if (value instanceof BigInteger number) {
            out.append(number);
        } else if (value instanceof String text) {
            out.append(quote(text));
        } else if (value instanceof Map<?, ?> map) {
            appendObject(out, map, depth);
        } else {
            throw new IllegalArgumentException("unsupported value: " + value);
        }
    }

    private static void appendObject(StringBuilder out, Map<?, ?> map, int depth) {
        if (map.isEmpty()) {
            out.append("{}");
            return;
        }
        out.append('{').append(NEWLINE);
        Iterator<? extends Map.Entry<?, ?>> entries = map.entrySet().iterator();
        while (entries.hasNext()) {
            Map.Entry<?, ?> entry = entries.next();
            out.append(INDENT.repeat(depth + 1)).append(quote(String.valueOf(entry.getKey())));
            out.append(": ");
            append(out, entry.getValue(), depth + 1);
            out.append(entries.hasNext() ? "," : "").append(NEWLINE);
        }
        out.append(INDENT.repeat(depth)).append('}');
    }
}
