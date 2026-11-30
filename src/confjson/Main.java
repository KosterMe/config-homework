package confjson;

import confjson.json.JsonWriter;
import confjson.translator.TranslationException;
import confjson.translator.Translator;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Set;

/**
 * Точка входа: транслятор учебного конфигурационного языка в JSON.
 *
 * <p>Текст на учебном языке читается из стандартного ввода (UTF-8),
 * результат в формате JSON выводится в стандартный вывод (UTF-8).
 */
public final class Main {

    static final int EXIT_OK = 0;
    static final int EXIT_ERROR = 1;
    static final int EXIT_USAGE = 2;

    private static final String PREFIX = "confjson: ";
    private static final String USAGE = "usage: confjson < input.conf > output.json";
    private static final Set<String> HELP_OPTIONS = Set.of("-h", "--help");

    private Main() {
    }

    /**
     * Запускает трансляцию стандартного ввода и завершает процесс с кодом
     * результата.
     *
     * @param args {@code -h} или {@code --help} для вывода справки
     */
    public static void main(String[] args) {
        PrintStream out = utf8(FileDescriptor.out);
        PrintStream err = utf8(FileDescriptor.err);
        int code = run(args, System.in, out, err);
        out.flush();
        err.flush();
        System.exit(code);
    }

    /**
     * Выполняет трансляцию: читает текст из {@code in}, пишет JSON в
     * {@code out}, сообщения об ошибках — в {@code err}.
     *
     * @param args аргументы командной строки
     * @param in входной поток с текстом на учебном языке
     * @param out поток для результата
     * @param err поток для сообщений об ошибках
     * @return код завершения: 0 — успех, 1 — ошибка во входном тексте,
     *     2 — неверные аргументы
     */
    public static int run(String[] args, InputStream in, PrintStream out, PrintStream err) {
        if (args.length == 1 && HELP_OPTIONS.contains(args[0])) {
            out.println(USAGE);
            return EXIT_OK;
        }
        if (args.length > 0) {
            err.println(PREFIX + "unexpected argument '" + args[0] + "'");
            err.println(USAGE);
            return EXIT_USAGE;
        }
        try {
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            out.print(JsonWriter.write(Translator.translate(text)) + "\n");
            return EXIT_OK;
        } catch (IOException e) {
            err.println(PREFIX + "cannot read standard input: " + e.getMessage());
        } catch (TranslationException e) {
            err.println(PREFIX + e.getMessage());
        }
        return EXIT_ERROR;
    }

    private static PrintStream utf8(FileDescriptor descriptor) {
        return new PrintStream(new FileOutputStream(descriptor), true, StandardCharsets.UTF_8);
    }
}
