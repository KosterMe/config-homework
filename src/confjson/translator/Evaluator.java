package confjson.translator;

import confjson.parser.ConfigLangBaseVisitor;
import confjson.parser.ConfigLangParser.ConfigContext;
import confjson.parser.ConfigLangParser.ConstantContext;
import confjson.parser.ConfigLangParser.ConstantValueContext;
import confjson.parser.ConfigLangParser.DefinitionContext;
import confjson.parser.ConfigLangParser.DictionaryContext;
import confjson.parser.ConfigLangParser.DictionaryValueContext;
import confjson.parser.ConfigLangParser.EntriesContext;
import confjson.parser.ConfigLangParser.EntryContext;
import confjson.parser.ConfigLangParser.NameContext;
import confjson.parser.ConfigLangParser.NumberValueContext;
import confjson.parser.ConfigLangParser.StringValueContext;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.antlr.v4.runtime.Token;

/**
 * Обход дерева разбора и вычисление значений.
 *
 * <p>Числа становятся {@link java.math.BigInteger}, строки — {@link String},
 * словари — неизменяемыми {@link Map} с сохранением порядка ключей.
 * Константы вычисляются на этапе трансляции в порядке объявления: значение
 * константы может ссылаться только на объявленные выше константы. Ключи
 * одного словаря не должны повторяться.
 */
final class Evaluator extends ConfigLangBaseVisitor<Object> {

    private final Map<String, Object> constants = new HashMap<>();
    private final Map<String, Token> declarations = new HashMap<>();

    @Override
    public Object visitConfig(ConfigContext ctx) {
        for (DefinitionContext definition : ctx.definition()) {
            visit(definition);
        }
        return visit(ctx.value());
    }

    @Override
    public Object visitDefinition(DefinitionContext ctx) {
        Token name = ctx.name().getStart();
        Token previous = declarations.get(name.getText());
        if (previous != null) {
            throw error(name, "constant '" + name.getText() + "' is already defined at line "
                    + previous.getLine());
        }
        Object value = visit(ctx.value());
        declarations.put(name.getText(), name);
        constants.put(name.getText(), value);
        return value;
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
    public Object visitConstantValue(ConstantValueContext ctx) {
        return visit(ctx.constant());
    }

    @Override
    public Object visitDictionary(DictionaryContext ctx) {
        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Token> keys = new HashMap<>();
        for (EntriesContext list = ctx.entries(); list != null; list = list.entries()) {
            EntryContext entry = list.entry();
            if (entry == null) {
                break;
            }
            Token key = entry.name().getStart();
            Token first = keys.putIfAbsent(key.getText(), key);
            if (first != null) {
                throw error(key, "duplicate key '" + key.getText() + "', first defined at line "
                        + first.getLine());
            }
            result.put(key.getText(), visit(entry.value()));
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Object visitConstant(ConstantContext ctx) {
        NameContext name = ctx.name();
        Object value = constants.get(name.getText());
        if (value == null) {
            throw error(name.getStart(), "undefined constant '" + name.getText() + "'");
        }
        return value;
    }

    private static TranslationException error(Token token, String reason) {
        return new TranslationException(token.getLine(), token.getCharPositionInLine() + 1, reason);
    }
}
