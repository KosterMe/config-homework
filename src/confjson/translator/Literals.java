package confjson.translator;

import java.math.BigInteger;

/**
 * Преобразование текста лексем-литералов в значения.
 */
final class Literals {

    private static final int OCTAL_RADIX = 8;
    private static final String NUMBER_PREFIX = "0o";
    private static final String STRING_START = "@\"";
    private static final String STRING_END = "\"";
    private static final String ESCAPED_QUOTE = "\"\"";
    private static final String QUOTE = "\"";

    private Literals() {
    }

    /**
     * Переводит восьмеричное число вида {@code 0o17} в целое значение.
     * Размер числа не ограничен.
     *
     * @param text текст лексемы числа
     * @return значение числа
     */
    static BigInteger number(String text) {
        return new BigInteger(text.substring(NUMBER_PREFIX.length()), OCTAL_RADIX);
    }

    /**
     * Переводит строку вида {@code @"текст"} в её содержимое: убирает
     * ограничители и заменяет удвоенные кавычки одной.
     *
     * @param text текст лексемы строки
     * @return содержимое строки
     */
    static String string(String text) {
        String body = text.substring(STRING_START.length(), text.length() - STRING_END.length());
        return body.replace(ESCAPED_QUOTE, QUOTE);
    }
}
