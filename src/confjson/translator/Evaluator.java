package confjson.translator;

import confjson.parser.ConfigLangBaseVisitor;
import confjson.parser.ConfigLangParser.ConfigContext;
import confjson.parser.ConfigLangParser.DictionaryContext;
import confjson.parser.ConfigLangParser.DictionaryValueContext;
import confjson.parser.ConfigLangParser.EntryContext;
import confjson.parser.ConfigLangParser.NumberValueContext;
import confjson.parser.ConfigLangParser.StringValueContext;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Обход дерева разбора и вычисление значений.
 *
 * <p>Числа становятся {@link java.math.BigInteger}, строки — {@link String},
 * словари — неизменяемыми {@link Map} с сохранением порядка ключей.
 */
final class Evaluator extends ConfigLangBaseVisitor<Object> {

    @Override
    public Object visitConfig(ConfigContext ctx) {
        return visit(ctx.value());
    }

    @Override
    public Object visitNumberValue(NumberValueContext ctx) {
        return Literals.number(ctx.NUMBER().getText());
    }

    @Override
    public Object visitStringValue(StringValueContext ctx) {
        return Literals.string(ctx.STRING().getText());
    }

    @Override
    public Object visitDictionaryValue(DictionaryValueContext ctx) {
        return visit(ctx.dictionary());
    }

    @Override
    public Object visitDictionary(DictionaryContext ctx) {
        Map<String, Object> result = new LinkedHashMap<>();
        for (EntryContext entry : ctx.entry()) {
            result.put(entry.name().getText(), visit(entry.value()));
        }
        return Collections.unmodifiableMap(result);
    }
}
