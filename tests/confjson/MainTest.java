package confjson;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Тесты запуска из командной строки: ввод, вывод, коды завершения.
 */
public final class MainTest {

    private MainTest() {
    }

    /**
     * Запускает все тесты класса.
     */
    public static void run() {
        translation();
        syntaxError();
        arguments();
    }

    private static void translation() {
        Result result = execute("[ name => @\"Привет\", port => 0o17620 ]");
        Check.equal("main: exit code", Main.EXIT_OK, result.code);
        Check.equal("main: json output",
                "{\n  \"name\": \"Привет\",\n  \"port\": 8080\n}\n", result.out);
        Check.equal("main: no errors", "", result.err);
    }

    private static void syntaxError() {
        Result result = execute("[ name => ]");
        Check.equal("main: error exit code", Main.EXIT_ERROR, result.code);
        Check.equal("main: no output on error", "", result.out);
        Check.contains("main: error message", result.err, "confjson: line 1:11: ");
    }

    private static void arguments() {
        Result help = execute("", "--help");
        Check.equal("main: help exit code", Main.EXIT_OK, help.code);
        Check.contains("main: help", help.out, "usage: confjson");
        Result extra = execute("0o1", "input.conf");
        Check.equal("main: argument exit code", Main.EXIT_USAGE, extra.code);
        Check.contains("main: argument error", extra.err,
                "confjson: unexpected argument 'input.conf'");
    }

    private static Result execute(String input, String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = Main.run(args,
                new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(out, true, StandardCharsets.UTF_8),
                new PrintStream(err, true, StandardCharsets.UTF_8));
        return new Result(code, out.toString(StandardCharsets.UTF_8),
                err.toString(StandardCharsets.UTF_8));
    }

    /**
     * Результат запуска: код завершения и содержимое потоков вывода.
     *
     * @param code код завершения
     * @param out стандартный вывод
     * @param err поток ошибок
     */
    private record Result(int code, String out, String err) {
    }
}
