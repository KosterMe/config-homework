package confjson.translator;

import confjson.Check;
import confjson.json.JsonWriter;

/**
 * Тесты трансляции конструкций учебного языка в JSON.
 */
public final class TranslatorTest {

    private TranslatorTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        numbers();
        strings();
        dictionaries();
        names();
        nesting();
        whitespace();
        syntaxErrors();
    }

    private static void numbers() {
        Check.equal("number: zero", "0", json("0o0"));
        Check.equal("number: octal", "15", json("0o17"));
        Check.equal("number: capital O", "493", json("0O755"));
        Check.equal("number: leading zeros", "8", json("0o0010"));
        Check.equal("number: 64-bit overflow", "18446744073709551616",
                json("0o2000000000000000000000"));
    }

    private static void strings() {
        Check.equal("string: simple", "\"Это строка\"", json("@\"Это строка\""));
        Check.equal("string: empty", "\"\"", json("@\"\""));
        Check.equal("string: doubled quote", "\"say \\\"hi\\\"\"", json("@\"say \"\"hi\"\"\""));
        Check.equal("string: only quote", "\"\\\"\"", json("@\"\"\"\""));
        Check.equal("string: backslash", "\"C:\\\\temp\"", json("@\"C:\\temp\""));
        Check.equal("string: tab", "\"a\\tb\"", json("@\"a\tb\""));
        Check.equal("string: symbols", "\"[a => 0o1, ^(b)];\"", json("@\"[a => 0o1, ^(b)];\""));
    }

    private static void dictionaries() {
        Check.equal("dict: empty", "{}", json("[]"));
        Check.equal("dict: empty with spaces", "{}", json("[ \n ]"));
        Check.equal("dict: one pair", "{\n  \"a\": 1\n}", json("[ a => 0o1 ]"));
        Check.equal("dict: trailing comma", "{\n  \"a\": 1\n}", json("[ a => 0o1, ]"));
        Check.equal("dict: order kept", "{\n  \"b\": 1,\n  \"a\": \"x\"\n}",
                json("[\n  b => 0o1,\n  a => @\"x\",\n]"));
        Check.equal("dict: no spaces", "{\n  \"a\": 1,\n  \"b\": 2\n}", json("[a=>0o1,b=>0o2]"));
    }

    private static void names() {
        Check.equal("name: letters and digits", "{\n  \"server2Port\": 1\n}",
                json("[ server2Port => 0o1 ]"));
        Check.equal("name: one letter", "{\n  \"X\": 1\n}", json("[ X => 0o1 ]"));
    }

    private static void nesting() {
        String text = "[ a => [ b => [ c => [ d => @\"deep\" ], n => 0o12 ], e => [] ] ]";
        String expected = "{\n  \"a\": {\n    \"b\": {\n      \"c\": {\n"
                + "        \"d\": \"deep\"\n      },\n      \"n\": 10\n    },\n"
                + "    \"e\": {}\n  }\n}";
        Check.equal("nesting: dictionaries in dictionaries", expected, json(text));
    }

    private static void whitespace() {
        Check.equal("whitespace: tabs and crlf", "{\n  \"a\": 1\n}",
                json("\t[\r\n\ta\t=>\t0o1\r\n]\r\n"));
        Check.equal("whitespace: byte order mark", "1", json("\uFEFF0o1"));
    }

    private static void syntaxErrors() {
        Check.contains("error: empty input", error(""), "line 1:1: ");
        Check.contains("error: missing value", error("[ a => ]"), "line 1:8: ");
        Check.contains("error: missing arrow", error("[ a 0o1 ]"), "line 1:5: ");
        Check.contains("error: missing comma", error("[ a => 0o1\n b => 0o2 ]"), "line 2:2: ");
        Check.contains("error: unclosed dictionary", error("[ a => 0o1"), "line 1:11: ");
        Check.contains("error: two values", error("0o1 0o2"), "line 1:5: ");
        Check.contains("error: double comma", error("[ a => 0o1,, ]"), "line 1:12: ");
        Check.contains("error: name as value", error("[ a => b ]"), "line 1:8: ");
    }

    private static String json(String text) {
        try {
            return JsonWriter.write(Translator.translate(text));
        } catch (TranslationException e) {
            return "unexpected error: " + e.getMessage();
        }
    }

    private static String error(String text) {
        try {
            Translator.translate(text);
            return "no error";
        } catch (TranslationException e) {
            return e.getMessage();
        }
    }
}
