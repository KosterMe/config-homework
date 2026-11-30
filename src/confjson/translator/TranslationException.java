package confjson.translator;

/**
 * Ошибка трансляции: синтаксическая ошибка во входном тексте или ошибка
 * в значениях. Хранит позицию ошибки (строка и столбец начинаются с 1).
 */
public final class TranslationException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int line;
    private final int column;
    private final String reason;

    /**
     * Создаёт ошибку с позицией во входном тексте.
     *
     * @param line номер строки (с 1)
     * @param column номер столбца (с 1)
     * @param reason описание ошибки без позиции
     */
    public TranslationException(int line, int column, String reason) {
        super("line " + line + ":" + column + ": " + reason);
        this.line = line;
        this.column = column;
        this.reason = reason;
    }

    /**
     * Возвращает номер строки, в которой найдена ошибка.
     *
     * @return номер строки (с 1)
     */
    public int line() {
        return line;
    }

    /**
     * Возвращает номер столбца, в котором найдена ошибка.
     *
     * @return номер столбца (с 1)
     */
    public int column() {
        return column;
    }

    /**
     * Возвращает описание ошибки без позиции.
     *
     * @return описание ошибки
     */
    public String reason() {
        return reason;
    }
}
