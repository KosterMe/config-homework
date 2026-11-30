package confjson;

import confjson.json.JsonWriter;
import confjson.translator.TranslationException;
import confjson.translator.Translator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Тесты примеров из каталога {@code examples}: конфигурации переводятся в
 * сохранённый рядом JSON, а файлы из {@code examples/errors} дают ожидаемые
 * сообщения об ошибках.
 */
public final class ExamplesTest {

    private static final Path EXAMPLES = Path.of("examples");
    private static final Path ERRORS = EXAMPLES.resolve("errors");
    private static final List<String> CONFIGS = List.of("webserver", "smarthome");
    private static final Map<String, String> ERROR_MESSAGES = Map.ofEntries(
            Map.entry("bad_name.conf", "line 2:3: invalid name 'max_connections'"),
            Map.entry("bad_number.conf", "line 2:11: invalid number '8080'"),
            Map.entry("duplicate_constant.conf",
                    "line 2:5: constant 'port' is already defined at line 1"),
            Map.entry("duplicate_key.conf",
                    "line 4:3: duplicate key 'port', first defined at line 2"),
            Map.entry("missing_comma.conf", "line 3:3: unexpected 'port', expected ',' or ']'"),
            Map.entry("missing_semicolon.conf", "line 2:1: missing ';' before '['"),
            Map.entry("missing_value.conf", "line 2:11: unexpected ',', expected number"),
            Map.entry("no_value.conf", "line 2:1: unexpected end of input"),
            Map.entry("two_values.conf", "line 4:1: unexpected '[', expected end of input"),
            Map.entry("undefined_constant.conf", "line 2:13: undefined constant 'httpPort'"),
            Map.entry("unexpected_character.conf", "line 1:1: unexpected character '#'"),
            Map.entry("unterminated_string.conf", "line 2:11: unterminated string"));

    private ExamplesTest() {
    }

    /**
     * Запускает все тесты класса. Запускать из корня репозитория.
     */
    public static void run() {
        configs();
        errors();
        allErrorsCovered();
    }

    private static void configs() {
        for (String name : CONFIGS) {
            String expected = read(EXAMPLES.resolve(name + ".json"));
            try {
                String actual = JsonWriter.write(Translator.translate(
                        read(EXAMPLES.resolve(name + ".conf")))) + "\n";
                Check.equal("example: " + name, expected, actual);
            } catch (TranslationException e) {
                Check.isTrue("example: " + name + ": " + e.getMessage(), false);
            }
        }
    }

    private static void errors() {
        for (Map.Entry<String, String> example : ERROR_MESSAGES.entrySet()) {
            String message = "no error";
            try {
                Translator.translate(read(ERRORS.resolve(example.getKey())));
            } catch (TranslationException e) {
                message = e.getMessage();
            }
            Check.contains("error example: " + example.getKey(), message, example.getValue());
        }
    }

    private static void allErrorsCovered() {
        try (Stream<Path> files = Files.list(ERRORS)) {
            Set<String> names = files.map(file -> file.getFileName().toString())
                    .collect(Collectors.toCollection(TreeSet::new));
            Check.equal("error examples: all tested", new TreeSet<>(ERROR_MESSAGES.keySet()), names);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String read(Path path) {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
