package confjson.translator;

import confjson.parser.ConfigLangLexer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.antlr.v4.runtime.DefaultErrorStrategy;
import org.antlr.v4.runtime.InputMismatchException;
import org.antlr.v4.runtime.NoViableAltException;
import org.antlr.v4.runtime.Parser;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.IntervalSet;

/**
 * Стратегия ошибок парсера с понятными сообщениями вида
 * {@code unexpected ']', expected number, string, '[' or '^'}.
 *
 * <p>Восстановление после ошибки не требуется: {@link ErrorListener}
 * прерывает разбор на первой ошибке.
 */
final class MessageStrategy extends DefaultErrorStrategy {

    private static final Map<Integer, String> TOKEN_NAMES = Map.of(
            Token.EOF, "end of input",
            ConfigLangLexer.NUMBER, "number",
            ConfigLangLexer.STRING, "string",
            ConfigLangLexer.NAME, "name");

    @Override
    protected void reportNoViableAlternative(Parser parser, NoViableAltException e) {
        Token token = e.getOffendingToken();
        parser.notifyErrorListeners(token, unexpected(token, e.getExpectedTokens()), e);
    }

    @Override
    protected void reportInputMismatch(Parser parser, InputMismatchException e) {
        Token token = e.getOffendingToken();
        parser.notifyErrorListeners(token, unexpected(token, e.getExpectedTokens()), e);
    }

    @Override
    protected void reportUnwantedToken(Parser parser) {
        if (inErrorRecoveryMode(parser)) {
            return;
        }
        beginErrorCondition(parser);
        Token token = parser.getCurrentToken();
        parser.notifyErrorListeners(token, unexpected(token, getExpectedTokens(parser)), null);
    }

    @Override
    protected void reportMissingToken(Parser parser) {
        if (inErrorRecoveryMode(parser)) {
            return;
        }
        beginErrorCondition(parser);
        Token token = parser.getCurrentToken();
        parser.notifyErrorListeners(token, "missing " + describe(getExpectedTokens(parser))
                + " before " + describe(token), null);
    }

    private static String unexpected(Token token, IntervalSet expected) {
        return "unexpected " + describe(token) + ", expected " + describe(expected);
    }

    /**
     * Описывает лексему для сообщения: конец ввода или её текст в кавычках.
     *
     * @param token лексема
     * @return описание лексемы
     */
    static String describe(Token token) {
        if (token.getType() == Token.EOF) {
            return TOKEN_NAMES.get(Token.EOF);
        }
        return "'" + token.getText() + "'";
    }

    /**
     * Описывает множество ожидаемых лексем: {@code number, string or '['}.
     * Ключевое слово {@code def} подходит под шаблон имени, поэтому рядом с
     * именем отдельно не упоминается.
     *
     * @param expected ожидаемые типы лексем
     * @return перечисление лексем через запятую и «or»
     */
    static String describe(IntervalSet expected) {
        List<String> names = new ArrayList<>();
        for (int type : expected.toList()) {
            boolean coveredByName = type == ConfigLangLexer.DEF
                    && expected.contains(ConfigLangLexer.NAME);
            if (!coveredByName) {
                names.add(tokenName(type));
            }
        }
        if (names.size() == 1) {
            return names.get(0);
        }
        int last = names.size() - 1;
        return String.join(", ", names.subList(0, last)) + " or " + names.get(last);
    }

    private static String tokenName(int type) {
        String name = TOKEN_NAMES.get(type);
        return name != null ? name : ConfigLangLexer.VOCABULARY.getLiteralName(type);
    }
}
