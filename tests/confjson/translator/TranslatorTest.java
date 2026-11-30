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
        constants();
        constantErrors();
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

    private static void constants() {
        Check.equal("const: number", "{\n  \"port\": 8080\n}",
                json("def port = 0o17620;\n[ port => ^(port) ]"));
        Check.equal("const: string", "\"localhost\"",
                json("def host = @\"localhost\";\n^(host)"));
        Check.equal("const: dictionary", "{\n  \"db\": {\n    \"size\": 8\n  }\n}",
                json("def db = [ size => 0o10 ];\n[ db => ^(db) ]"));
        Check.equal("const: used twice", "{\n  \"a\": 1,\n  \"b\": 1\n}",
                json("def one = 0o1; [ a => ^(one), b => ^(one) ]"));
        Check.equal("const: uses previous constant",
                "{\n  \"inner\": {\n    \"limit\": 64\n  }\n}",
                json("def max = 0o100;\ndef inner = [ limit => ^(max) ];\n[ inner => ^(inner) ]"));
        Check.equal("const: deep nesting", "{\n  \"a\": {\n    \"b\": {\n      \"c\": 7\n"
                + "    }\n  }\n}", json("def x = 0o7;\n[ a => [ b => [ c => ^(x) ] ] ]"));
        Check.equal("const: spaces inside", "7", json("def x = 0o7; ^ ( x )"));
        Check.equal("const: not in output", "{}", json("def unused = 0o1;\n[]"));
        Check.equal("const: def as name", "{\n  \"def\": 1\n}",
                json("def def = 0o1;\n[ def => ^(def) ]"));
        Check.equal("const: case sensitive", "{\n  \"a\": 1,\n  \"b\": 2\n}",
                json("def x = 0o1; def X = 0o2; [ a => ^(x), b => ^(X) ]"));
    }

    private static void constantErrors() {
        Check.equal("const error: undefined", "line 1:3: undefined constant 'x'", error("^(x)"));
        Check.equal("const error: undefined in dictionary",
                "line 2:17: undefined constant 'port'", error("[\n  a => [ b => ^(port) ]\n]"));
        Check.equal("const error: self reference", "line 1:11: undefined constant 'a'",
                error("def a = ^(a);\n[]"));
        Check.equal("const error: forward reference", "line 1:11: undefined constant 'b'",
                error("def a = ^(b);\ndef b = 0o1;\n[]"));
        Check.equal("const error: redefinition",
                "line 2:5: constant 'a' is already defined at line 1",
                error("def a = 0o1;\ndef a = 0o2;\n[]"));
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
        Check.contains("error: missing semicolon", error("def a = 0o1\n[]"), "line 2:1: ");
        Check.contains("error: missing assign", error("def a 0o1;\n[]"), "line 1:7: ");
        Check.contains("error: arrow in def", error("def a => 0o1;\n[]"), "line 1:7: ");
        Check.contains("error: def after value", error("[]\ndef a = 0o1;"), "line 2:1: ");
        Check.contains("error: only definitions", error("def a = 0o1;"), "line 1:13: ");
        Check.contains("error: no parentheses", error("^x"), "line 1:2: ");
        Check.contains("error: empty parentheses", error("^()"), "line 1:3: ");
        Check.contains("error: assign in dictionary", error("[ a = 0o1 ]"), "line 1:5: ");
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
