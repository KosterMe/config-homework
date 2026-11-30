/*
 * Грамматика учебного конфигурационного языка (вариант 1).
 *
 * Парсер и лексер генерируются ANTLR 4 при сборке (build.sh / build.bat)
 * в каталог out/generated, сгенерированный код в репозиторий не попадает.
 */
grammar ConfigLang;

/** Входной текст: значение, которое переводится в JSON. */
config
    : value EOF
    ;

/** Значение: число, строка или словарь. */
value
    : NUMBER        # numberValue
    | STRING        # stringValue
    | dictionary    # dictionaryValue
    ;

/** Словарь: [ имя => значение, ... ], запятая после последней пары необязательна. */
dictionary
    : LBRACKET (entry (COMMA entry)* COMMA?)? RBRACKET
    ;

/** Пара словаря «имя => значение». */
entry
    : name ARROW value
    ;

/** Имя (ключ словаря). */
name
    : NAME
    ;

ARROW    : '=>';
COMMA    : ',';
LBRACKET : '[';
RBRACKET : ']';

/** Число в восьмеричной записи: 0o17, 0O755. */
NUMBER : '0' [oO] [0-7]+;

/** Строка @"...", кавычка внутри записывается двумя кавычками: "". */
STRING : '@"' (~["\r\n] | '""')* '"';

/** Имя: латинская буква, затем латинские буквы и цифры. */
NAME : [a-zA-Z] [a-zA-Z0-9]*;

WS : [ \t\r\n]+ -> skip;
