package confjson.translator;

import confjson.parser.ConfigLangParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

/**
 * Трансляция текста на учебном конфигурационном языке в значение.
 *
 * <p>Текст разбирается лексером и парсером, сгенерированными ANTLR по
 * грамматике {@code ConfigLang.g4}, затем дерево разбора обходится
 * {@link Evaluator}. Результат: {@link java.math.BigInteger} для чисел,
 * {@link String} для строк и {@link java.util.Map} для словарей.
 */
public final class Translator {

    private static final String BYTE_ORDER_MARK = "\uFEFF";

    private Translator() {
    }

    /**
     * Разбирает текст и вычисляет описанное в нём значение.
     *
     * @param text входной текст
     * @return значение конфигурации
     * @throws TranslationException при синтаксической или смысловой ошибке
     */
    public static Object translate(String text) {
        ErrorListener listener = new ErrorListener();
        StrictLexer lexer = new StrictLexer(CharStreams.fromString(stripBom(text)));
        lexer.removeErrorListeners();
        lexer.addErrorListener(listener);
        ConfigLangParser parser = new ConfigLangParser(new CommonTokenStream(lexer));
        parser.setErrorHandler(new MessageStrategy());
        parser.removeErrorListeners();
        parser.addErrorListener(listener);
        return new Evaluator().visit(parser.config());
    }

    private static String stripBom(String text) {
        return text.startsWith(BYTE_ORDER_MARK) ? text.substring(BYTE_ORDER_MARK.length()) : text;
    }
}
