/*
 * Грамматика учебного конфигурационного языка (вариант 1).
 *
 * Парсер и лексер генерируются ANTLR 4 при сборке (build.sh / build.bat)
 * в каталог out/generated, сгенерированный код в репозиторий не попадает.
 */
grammar ConfigLang;

/** Входной текст: объявления констант, затем значение, которое переводится в JSON. */
config
    : definition* value EOF
    ;

/** Объявление константы на этапе трансляции: def имя = значение; */
definition
    : DEF name ASSIGN value SEMICOLON
    ;

/** Значение: число, строка, словарь или вычисление константы. */
value
    : NUMBER        # numberValue
    | STRING        # stringValue
    | dictionary    # dictionaryValue
    | constant      # constantValue
    ;

/** Словарь: [ имя => значение, ... ], запятая после последней пары необязательна. */
dictionary
    : LBRACKET (entry (COMMA entry)* COMMA?)? RBRACKET
    ;

/** Пара словаря «имя => значение». */
entry
    : name ARROW value
    ;

/** Вычисление константы на этапе трансляции: ^(имя) */
constant
    : CARET LPAREN name RPAREN
    ;

/** Имя (ключ словаря или константа). Слово def тоже подходит под шаблон имени. */
name
    : NAME
    | DEF
    ;

DEF       : 'def';
ARROW     : '=>';
ASSIGN    : '=';
SEMICOLON : ';';
COMMA     : ',';
LBRACKET  : '[';
RBRACKET  : ']';
CARET     : '^';
LPAREN    : '(';
RPAREN    : ')';

/** Число в восьмеричной записи: 0o17, 0O755. */
NUMBER : '0' [oO] [0-7]+;

/** Строка @"...", кавычка внутри записывается двумя кавычками: "". */
STRING : '@"' (~["\r\n] | '""')* '"';

/** Имя: латинская буква, затем латинские буквы и цифры. */
NAME : [a-zA-Z] [a-zA-Z0-9]*;

WS : [ \t\r\n]+ -> skip;
