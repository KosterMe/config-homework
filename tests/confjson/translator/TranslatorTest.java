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
        definitionErrors();
        lexicalErrors();
        duplicateKeys();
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
        Check.equal("error: empty input",
                "line 1:1: unexpected end of input, expected 'def', number, string, '[' or '^'",
                error(""));
        Check.equal("error: missing value",
                "line 1:8: unexpected ']', expected number, string, '[' or '^'",
                error("[ a => ]"));
        Check.equal("error: name as value",
                "line 1:8: unexpected 'b', expected number, string, '[' or '^'",
                error("[ a => b ]"));
        Check.equal("error: missing arrow", "line 1:5: missing '=>' before '0o1'",
                error("[ a 0o1 ]"));
        Check.equal("error: assign in dictionary", "line 1:5: unexpected '=', expected '=>'",
                error("[ a = 0o1 ]"));
        Check.equal("error: missing comma", "line 2:2: unexpected 'b', expected ',' or ']'",
                error("[ a => 0o1\n b => 0o2 ]"));
        Check.equal("error: unclosed dictionary",
                "line 1:11: unexpected end of input, expected ',' or ']'", error("[ a => 0o1"));
        Check.equal("error: double comma", "line 1:12: unexpected ',', expected name or ']'",
                error("[ a => 0o1,, ]"));
        Check.equal("error: only comma", "line 1:3: unexpected ',', expected name or ']'",
                error("[ , ]"));
        Check.equal("error: value without name",
                "line 1:13: unexpected '0o2', expected name or ']'", error("[ a => 0o1, 0o2 ]"));
        Check.equal("error: two values", "line 1:5: unexpected '0o2', expected end of input",
                error("0o1 0o2"));
        Check.equal("error: extra bracket", "line 1:3: unexpected ']', expected end of input",
                error("[]]"));
    }

    private static void definitionErrors() {
        Check.equal("error: missing semicolon", "line 2:1: missing ';' before '['",
                error("def a = 0o1\n[]"));
        Check.equal("error: missing assign", "line 1:7: missing '=' before '0o1'",
                error("def a 0o1;\n[]"));
        Check.equal("error: arrow in def", "line 1:7: unexpected '=>', expected '='",
                error("def a => 0o1;\n[]"));
        Check.equal("error: def after value", "line 2:1: unexpected 'def', expected end of input",
                error("[]\ndef a = 0o1;"));
        Check.equal("error: only definitions", "line 1:13: unexpected end of input, "
                + "expected 'def', number, string, '[' or '^'", error("def a = 0o1;"));
        Check.equal("error: def without name", "line 1:5: missing name before '='",
                error("def = 0o1;\n[]"));
        Check.equal("error: no parentheses", "line 1:2: missing '(' before 'x'", error("^x"));
        Check.equal("error: empty parentheses", "line 1:3: missing name before ')'", error("^()"));
        Check.equal("error: unclosed parentheses",
                "line 1:4: missing ')' before end of input", error("^(x"));
    }

    private static void lexicalErrors() {
        String octal = "use 0o or 0O followed by octal digits 0-7";
        Check.equal("lexer: decimal number", "line 1:8: invalid number '123': " + octal,
                error("[ a => 123 ]"));
        Check.equal("lexer: digit 8", "line 1:1: invalid number '0o18': " + octal, error("0o18"));
        Check.equal("lexer: hex number", "line 1:1: invalid number '0x1F': " + octal,
                error("0x1F"));
        Check.equal("lexer: prefix only", "line 1:1: invalid number '0o': " + octal, error("0o"));
        Check.equal("lexer: letters after number", "line 1:1: invalid number '0o17a': " + octal,
                error("0o17a"));
        String name = "use Latin letters and digits, starting with a letter";
        Check.equal("lexer: underscore", "line 1:3: invalid name 'my_key': " + name,
                error("[ my_key => 0o1 ]"));
        Check.equal("lexer: cyrillic name", "line 1:3: invalid name 'имя': " + name,
                error("[ имя => 0o1 ]"));
        Check.equal("lexer: unterminated string",
                "line 2:8: unterminated string: closing '\"' expected before end of line",
                error("[\n  a => @\"text\n]"));
        Check.equal("lexer: unexpected character", "line 1:3: unexpected character '#'",
                error("[ # comment ]"));
        Check.equal("lexer: plain quotes", "line 1:1: unexpected character '\"'",
                error("\"text\""));
        Check.equal("lexer: at without quote", "line 1:1: unexpected character '@'",
                error("@text"));
        Check.equal("lexer: control character", "line 1:2: unexpected character U+0007",
                error("[\u0007]"));
        Check.equal("lexer: error order", "line 1:5: missing '=>' before '0o1'",
                error("[ a 0o1, b => 0o9 ]"));
    }

    private static void duplicateKeys() {
        Check.equal("dict error: duplicate key",
                "line 3:3: duplicate key 'a', first defined at line 1",
                error("[ a => 0o1,\n  b => 0o2,\n  a => 0o3 ]"));
        Check.equal("dict error: duplicate in nested",
                "line 1:29: duplicate key 'x', first defined at line 1",
                error("[ a => [ x => 0o1, y => [], x => 0o2 ] ]"));
        Check.equal("dict: same key in different dictionaries",
                "{\n  \"a\": {\n    \"a\": 1\n  }\n}", json("[ a => [ a => 0o1 ] ]"));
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
