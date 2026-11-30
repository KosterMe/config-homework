package confjson.translator;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

/**
 * Обработчик ошибок лексера и парсера ANTLR: первая же ошибка прерывает
 * разбор исключением {@link TranslationException}.
 */
final class ErrorListener extends BaseErrorListener {

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol, int line,
            int charPositionInLine, String message, RecognitionException e) {
        throw new TranslationException(line, charPositionInLine + 1, message);
    }
}
