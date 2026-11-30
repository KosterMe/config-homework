package confjson.translator;

import confjson.parser.ConfigLangLexer;
import java.util.Map;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.Token;

/**
 * Лексер, который сразу сообщает об ошибочных лексемах: числах не в
 * восьмеричной записи, недопустимых именах и незакрытых строках.
 *
 * <p>Лексемы запрашиваются парсером по мере разбора, поэтому ошибки
 * сообщаются в порядке их появления в тексте.
 */
final class StrictLexer extends ConfigLangLexer {

    private static final Map<Integer, String> PROBLEMS = Map.of(
            BAD_NUMBER, "invalid number '%s': use 0o or 0O followed by octal digits 0-7",
            BAD_NAME, "invalid name '%s': use Latin letters and digits, starting with a letter",
            UNTERMINATED_STRING, "unterminated string: closing '\"' expected before end of line");

    /**
     * Создаёт лексер для входного текста.
     *
     * @param input входной текст
     */
    StrictLexer(CharStream input) {
        super(input);
    }

    @Override
    public Token nextToken() {
        Token token = super.nextToken();
        String problem = PROBLEMS.get(token.getType());
        if (problem != null) {
            throw new TranslationException(token.getLine(), token.getCharPositionInLine() + 1,
                    String.format(problem, token.getText()));
        }
        return token;
    }
}
