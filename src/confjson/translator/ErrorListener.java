package confjson.translator;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.LexerNoViableAltException;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;
import org.antlr.v4.runtime.misc.Interval;

/**
 * Обработчик ошибок лексера и парсера ANTLR: первая же ошибка прерывает
 * разбор исключением {@link TranslationException}. Столбец в сообщении
 * считается с 1.
 */
final class ErrorListener extends BaseErrorListener {

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
            int charPositionInLine, String message, RecognitionException e) {
        String reason = message;
        if (e instanceof LexerNoViableAltException lexerError) {
            reason = unexpectedCharacter(lexerError);
        }
        throw new TranslationException(line, charPositionInLine + 1, reason);
    }

    private static String unexpectedCharacter(LexerNoViableAltException e) {
        int index = e.getStartIndex();
        String character = e.getInputStream().getText(Interval.of(index, index));
        int code = character.codePointAt(0);
        if (Character.isISOControl(code)) {
            return String.format("unexpected character U+%04X", code);
        }
        return "unexpected character '" + character + "'";
    }
}
