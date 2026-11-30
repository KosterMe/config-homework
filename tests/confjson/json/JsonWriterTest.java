package confjson.json;

import confjson.Check;
import java.math.BigInteger;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Тесты записи значений в JSON.
 */
public final class JsonWriterTest {

    private JsonWriterTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        scalars();
        escaping();
        objects();
        unsupported();
    }

    private static void scalars() {
        Check.equal("json: number", "42", JsonWriter.write(BigInteger.valueOf(42)));
        Check.equal("json: big number", "18446744073709551616",
                JsonWriter.write(BigInteger.TWO.pow(64)));
        Check.equal("json: string", "\"text\"", JsonWriter.write("text"));
        Check.equal("json: unicode as is", "\"Привет\"", JsonWriter.write("Привет"));
    }

    private static void escaping() {
        Check.equal("json: quote and backslash", "\"a\\\"b\\\\c\"", JsonWriter.quote("a\"b\\c"));
        Check.equal("json: tab", "\"a\\tb\"", JsonWriter.quote("a\tb"));
        Check.equal("json: newline", "\"a\\nb\\r\"", JsonWriter.quote("a\nb\r"));
        Check.equal("json: control char", "\"\\u0001\"", JsonWriter.quote("\u0001"));
        Check.equal("json: empty string", "\"\"", JsonWriter.quote(""));
    }

    private static void objects() {
        Check.equal("json: empty object", "{}", JsonWriter.write(Map.of()));
        Map<String, Object> inner = new LinkedHashMap<>();
        inner.put("x", BigInteger.ONE);
        inner.put("empty", Map.of());
        Map<String, Object> outer = new LinkedHashMap<>();
        outer.put("b", "text");
        outer.put("a", inner);
        Check.equal("json: nested object keeps order",
                "{\n  \"b\": \"text\",\n  \"a\": {\n    \"x\": 1,\n    \"empty\": {}\n  }\n}",
                JsonWriter.write(outer));
        Check.equal("json: key escaping", "{\n  \"a\\\"b\": 1\n}",
                JsonWriter.write(Map.of("a\"b", BigInteger.ONE)));
    }

    private static void unsupported() {
        try {
            JsonWriter.write(1.5);
            Check.isTrue("json: unsupported type", false);
        } catch (IllegalArgumentException e) {
            Check.contains("json: unsupported type", e.getMessage(), "unsupported value");
        }
    }
}
