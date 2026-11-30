# Транслятор учебного конфигурационного языка в JSON

Домашняя работа по дисциплине «Конфигурационное управление», вариант №1.

## Общее описание

Инструмент командной строки на Java, который переводит текст на учебном
конфигурационном языке в JSON. Входной текст читается из стандартного
ввода, результат выводится в стандартный вывод. Синтаксические и смысловые
ошибки выявляются с выдачей сообщений: в каждом сообщении указаны строка и
столбец, где найдена ошибка.

Лексический и синтаксический анализ выполняют лексер и парсер,
сгенерированные [ANTLR 4](https://www.antlr.org/) по грамматике
[`ConfigLang.g4`](src/confjson/parser/ConfigLang.g4). Дерево разбора
обходится визитором: на этапе трансляции вычисляются константы, затем
результат записывается в JSON.

## Требования

- JDK 17 или новее (`javac` и `java` должны быть доступны в `PATH`).
- `curl` и доступ в интернет при первой сборке: скрипт сборки скачивает
  `antlr4-4.13.2-complete.jar` (инструмент и среда выполнения ANTLR) из
  Maven Central в папку `lib/`. Без интернета этот файл можно скачать
  вручную и положить в `lib/antlr-4.13.2-complete.jar`.

## Сборка, запуск и тесты

| Действие | Linux / macOS | Windows |
|---|---|---|
| Сборка | `./build.sh` | `build.bat` |
| Сборка и запуск | `./run.sh < input.conf > output.json` | `run.bat < input.conf > output.json` |
| Сборка и запуск тестов | `./test.sh` | `test.bat` |
| Перевод всех примеров | `./scripts/examples.sh` | `scripts\examples.bat` |
| Демонстрация ошибок | `./scripts/errors.sh` | `scripts\errors.bat` |

Сборка (`build.sh` / `build.bat`, её вызывают все остальные скрипты):

1. если в `lib/` нет ANTLR — скачивает его;
2. генерирует лексер, парсер и базовый визитор по грамматике в
   `out/generated/confjson/parser`;
3. компилирует исходники из `src/` вместе со сгенерированными в
   `out/classes`.

Папки `lib/` и `out/` указаны в `.gitignore`: ни сгенерированный код, ни
скачанный архив в репозиторий не попадают. Тесты написаны без внешних
библиотек и запускаются классом `TestRunner`: он печатает число успешных и
проваленных проверок, при провале код завершения — 1.

## Запуск и настройки

```
confjson < input.conf > output.json
```

| Параметр | Описание |
|---|---|
| стандартный ввод | текст на учебном конфигурационном языке в UTF-8 (BOM допускается) |
| стандартный вывод | результат в формате JSON в UTF-8 |
| поток ошибок | сообщения об ошибках с префиксом `confjson:` |
| `-h`, `--help` | вывести краткую справку |

Других аргументов нет. Коды завершения:

| Код | Значение |
|---|---|
| 0 | текст переведён в JSON |
| 1 | ошибка во входном тексте (или не удалось прочитать ввод), JSON не выводится |
| 2 | неверные аргументы командной строки |

В консоли Windows для правильного отображения кириллицы перед запуском
можно выполнить `chcp 65001`; при перенаправлении вывода в файл это не
нужно.

## Учебный конфигурационный язык

Грамматика в форме EBNF (точное описание — в `ConfigLang.g4`):

```
config     = { definition } value ;
definition = "def" name "=" value ";" ;
value      = NUMBER | STRING | dictionary | constant ;
dictionary = "[" [ entry { "," entry } [ "," ] ] "]" ;
entry      = name "=>" value ;
constant   = "^" "(" name ")" ;
name       = NAME | "def" ;

NUMBER = 0[oO][0-7]+ ;
STRING = @"..." ;
NAME   = [a-zA-Z][a-zA-Z0-9]* ;
```

Входной текст — это объявления констант (их может не быть), за которыми
следует ровно одно значение. Это значение и переводится в JSON. Пробелы,
табуляции и переводы строк между лексемами игнорируются.

### Числа

Восьмеричные целые числа: `0o` или `0O`, затем цифры `0-7`. В JSON число
выводится в десятичной записи. Размер числа не ограничен.

| Учебный язык | JSON |
|---|---|
| `0o0` | `0` |
| `0o17` | `15` |
| `0O755` | `493` |
| `0o17620` | `8080` |

### Строки

Строка записывается как `@"текст"`. Внутри допускаются любые символы,
кроме перевода строки; кавычка записывается двумя кавычками `""` (как в
строках `@"..."` языка C#). Обратная косая черта — обычный символ. В JSON
строка выводится с экранированием `"`, `\` и управляющих символов,
остальные символы (в том числе кириллица) — как есть.

| Учебный язык | JSON |
|---|---|
| `@"Это строка"` | `"Это строка"` |
| `@""` | `""` |
| `@"Режим ""Ночь"""` | `"Режим \"Ночь\""` |
| `@"C:\temp"` | `"C:\\temp"` |

### Имена

Имена ключей словарей и констант: латинская буква, затем латинские буквы и
цифры (`[a-zA-Z][a-zA-Z0-9]*`). Регистр различается. Слово `def`
подходит под это правило, поэтому тоже может быть именем.

### Словари

```
[
  имя => значение,
  имя => значение,
  имя => значение,
]
```

Пары разделяются запятыми, запятая после последней пары необязательна.
Словарь может быть пустым (`[]`), значения могут быть любыми, в том числе
вложенными словарями. Словарь переводится в объект JSON, порядок ключей
сохраняется. Ключи одного словаря не должны повторяться.

### Константы

Объявление константы на этапе трансляции:

```
def имя = значение;
```

Вычисление константы на этапе трансляции:

```
^(имя)
```

Результатом вычисления является значение константы: число, строка или
словарь. `^(имя)` можно использовать везде, где допускается значение: как
основное значение, как значение пары словаря на любой глубине и в
объявлении другой константы.

- Объявления записываются перед основным значением и вычисляются по
  порядку, поэтому константа может использовать только объявленные выше
  константы (циклические определения невозможны).
- Повторное объявление константы с тем же именем — ошибка.
- Сами константы в JSON не выводятся.

```
def size = 0o20;
[ width => ^(size), height => ^(size) ]
```

```json
{
  "width": 16,
  "height": 16
}
```

## Функции

| Класс | Назначение |
|---|---|
| `Main` | точка входа: аргументы, чтение stdin, вывод JSON и ошибок, коды завершения |
| `parser/ConfigLang.g4` | грамматика ANTLR: лексемы и правила языка |
| `translator/Translator` | связывает лексер, парсер и вычисление значения |
| `translator/StrictLexer` | лексер, сообщающий о неверных числах, именах и незакрытых строках |
| `translator/MessageStrategy` | стратегия ошибок парсера с понятными сообщениями |
| `translator/ErrorListener` | прерывает разбор на первой ошибке, переводит её в исключение |
| `translator/Evaluator` | визитор дерева разбора: константы, словари, проверки |
| `translator/Literals` | значения чисел и строк по тексту лексем |
| `translator/TranslationException` | ошибка трансляции со строкой и столбцом |
| `json/JsonWriter` | запись значения в JSON с отступом в два пробела |

### Трансляция

1. `StrictLexer` разбивает текст на лексемы. Лексемы запрашиваются
   парсером по мере разбора, поэтому ошибки сообщаются в порядке их
   появления в тексте.
2. Парсер ANTLR строит дерево разбора по правилу `config`. Правило словаря
   записано так, что каждый выбор делается по одной лексеме (LL(1)), и в
   сообщении об ошибке перечисляется всё, что ожидалось на этом месте.
3. `Evaluator` обходит дерево: вычисляет константы в порядке объявления,
   переводит числа из восьмеричной записи, собирает словари и проверяет
   повторные ключи.
4. `JsonWriter` записывает результат: числа — `BigInteger`, строки —
   `String`, словари — `Map` с сохранением порядка ключей.

Разбор и запись рекурсивны, поэтому выполняются в отдельном потоке с
большим стеком: обрабатываются словари из сотен тысяч пар и вложенность в
тысячи уровней. При переполнении стека выводится сообщение
`input is nested too deeply`.

## Обработка ошибок

Трансляция останавливается на первой ошибке. Сообщение выводится в поток
ошибок в виде `confjson: line СТРОКА:СТОЛБЕЦ: описание` (строки и столбцы
считаются с 1), код завершения — 1, JSON не выводится.

Лексические ошибки:

| Ситуация | Сообщение |
|---|---|
| Число не в восьмеричной записи | `invalid number '8080': use 0o or 0O followed by octal digits 0-7` |
| Имя с `_` или не латинскими буквами | `invalid name 'max_connections': use Latin letters and digits, starting with a letter` |
| Нет закрывающей кавычки строки | `unterminated string: closing '"' expected before end of line` |
| Символ вне языка | `unexpected character '#'` (управляющие символы — `U+0007`) |

Синтаксические ошибки (в сообщении перечислено, что ожидалось):

| Ситуация | Сообщение |
|---|---|
| Нет значения после `=>` | `unexpected ',', expected number, string, '[' or '^'` |
| Нет запятой между парами | `unexpected 'port', expected ',' or ']'` |
| Лишняя запятая | `unexpected ',', expected name or ']'` |
| Нет `=>` | `missing '=>' before '0o1'` |
| Нет `;` после объявления | `missing ';' before '['` |
| Пустой текст или только объявления | `unexpected end of input, expected 'def', number, string, '[' or '^'` |
| Незакрытый словарь | `unexpected end of input, expected ',' or ']'` |
| Больше одного значения | `unexpected '[', expected end of input` |

Смысловые ошибки:

| Ситуация | Сообщение |
|---|---|
| Константа не объявлена выше | `undefined constant 'httpPort'` |
| Повторное объявление константы | `constant 'port' is already defined at line 1` |
| Повторный ключ в словаре | `duplicate key 'port', first defined at line 2` |

Файлы с каждой из этих ошибок лежат в `examples/errors/`.

## Тесты

| Класс | Что проверяется |
|---|---|
| `TranslatorTest` | числа, строки, имена, словари и их вложенность, константы во всех позициях, все сообщения об ошибках с позициями |
| `JsonWriterTest` | запись чисел, строк, объектов, экранирование, отступы |
| `MainTest` | вывод в stdout, сообщения в stderr, коды завершения, аргументы |
| `ExamplesTest` | примеры из `examples/` дают сохранённый JSON, файлы из `examples/errors/` — ожидаемые ошибки |

## Структура проекта

```
src/confjson/                   исходный код
  Main.java                     точка входа
  parser/ConfigLang.g4          грамматика ANTLR
  translator/                   разбор и вычисление значений
  json/JsonWriter.java          запись JSON
tests/confjson/                 тесты (запуск через TestRunner)
examples/                       примеры конфигураций и ожидаемый JSON
examples/errors/                примеры ошибок
scripts/                        демонстрационные скрипты
build.sh, build.bat             сборка (ANTLR, генерация парсера, javac)
run.sh, run.bat                 сборка и запуск
test.sh, test.bat               сборка и запуск тестов
```

## Примеры использования

### Веб-сервер

Порты, права доступа к файлам (восьмеричная запись здесь естественна) и
общие настройки серверов приложений, вынесенные в константы.

```
$ ./run.sh < examples/webserver.conf
```

<details>
<summary>examples/webserver.conf</summary>

```
def httpPort = 0o17620;
def httpsPort = 0o673;
def admin = @"admin@shop.example.com";
def publicFiles = [
  owner => @"www-data",
  mode => 0o644,
];
def secretFiles = [
  owner => @"root",
  mode => 0o600,
];
def appServer = [
  port => 0o13710,
  weight => 0o1,
];

[
  server => [
    name => @"shop.example.com",
    admin => ^(admin),
    listen => [
      http => ^(httpPort),
      https => ^(httpsPort),
    ],
    workers => 0o10,
    timeoutSeconds => 0o36,
    maxBodyBytes => 0o100000000,
  ],
  tls => [
    certificate => @"/etc/ssl/shop.crt",
    privateKey => @"/etc/ssl/shop.key",
    keyFile => ^(secretFiles),
    protocols => @"TLSv1.2 TLSv1.3",
  ],
  static => [
    root => @"/srv/shop/public",
    files => ^(publicFiles),
    directories => [
      owner => @"www-data",
      mode => 0o755,
    ],
    cacheSeconds => 0o250600,
  ],
  upstream => [
    app1 => [
      host => @"10.0.0.11",
      server => ^(appServer),
    ],
    app2 => [
      host => @"10.0.0.12",
      server => ^(appServer),
    ],
  ],
  logging => [
    access => @"/var/log/shop/access.log",
    error => @"/var/log/shop/error.log",
    format => @"$remote_addr ""$request"" $status",
    rotateDays => 0o16,
  ],
]
```

</details>

<details>
<summary>Результат (examples/webserver.json)</summary>

```json
{
  "server": {
    "name": "shop.example.com",
    "admin": "admin@shop.example.com",
    "listen": {
      "http": 8080,
      "https": 443
    },
    "workers": 8,
    "timeoutSeconds": 30,
    "maxBodyBytes": 16777216
  },
  "tls": {
    "certificate": "/etc/ssl/shop.crt",
    "privateKey": "/etc/ssl/shop.key",
    "keyFile": {
      "owner": "root",
      "mode": 384
    },
    "protocols": "TLSv1.2 TLSv1.3"
  },
  "static": {
    "root": "/srv/shop/public",
    "files": {
      "owner": "www-data",
      "mode": 420
    },
    "directories": {
      "owner": "www-data",
      "mode": 493
    },
    "cacheSeconds": 86400
  },
  "upstream": {
    "app1": {
      "host": "10.0.0.11",
      "server": {
        "port": 6088,
        "weight": 1
      }
    },
    "app2": {
      "host": "10.0.0.12",
      "server": {
        "port": 6088,
        "weight": 1
      }
    }
  },
  "logging": {
    "access": "/var/log/shop/access.log",
    "error": "/var/log/shop/error.log",
    "format": "$remote_addr \"$request\" $status",
    "rotateDays": 14
  }
}
```

</details>

### Умный дом

Комнаты, устройства и сценарии; шаблоны устройств и температуры заданы
константами, строки на русском языке.

```
$ ./run.sh < examples/smarthome.conf
```

<details>
<summary>examples/smarthome.conf</summary>

```
def comfort = 0o26;
def night = 0o22;
def lamp = [
  type => @"lamp",
  powerWatts => 0o12,
  brightness => 0o120,
];
def motionSensor = [
  type => @"sensor",
  kind => @"motion",
  delaySeconds => 0o74,
];

[
  home => [
    name => @"Загородный дом",
    timezone => @"Europe/Moscow",
    floors => 0o2,
  ],
  rooms => [
    kitchen => [
      floor => 0o1,
      temperature => ^(comfort),
      devices => [
        light => ^(lamp),
        kettle => [
          type => @"socket",
          maxPowerWatts => 0o3720,
        ],
        motion => ^(motionSensor),
      ],
    ],
    bedroom => [
      floor => 0o2,
      temperature => ^(night),
      devices => [
        light => ^(lamp),
        curtains => [
          type => @"motor",
          openPercent => 0o0,
        ],
      ],
    ],
    garage => [
      floor => 0o1,
      temperature => 0o5,
      devices => [],
    ],
  ],
  scenarios => [
    morning => [
      time => @"07:00",
      temperature => ^(comfort),
      say => @"Доброе утро!",
    ],
    night => [
      time => @"23:30",
      temperature => ^(night),
      say => @"Включён режим ""Ночь""",
    ],
  ],
]
```

</details>

<details>
<summary>Результат (examples/smarthome.json)</summary>

```json
{
  "home": {
    "name": "Загородный дом",
    "timezone": "Europe/Moscow",
    "floors": 2
  },
  "rooms": {
    "kitchen": {
      "floor": 1,
      "temperature": 22,
      "devices": {
        "light": {
          "type": "lamp",
          "powerWatts": 10,
          "brightness": 80
        },
        "kettle": {
          "type": "socket",
          "maxPowerWatts": 2000
        },
        "motion": {
          "type": "sensor",
          "kind": "motion",
          "delaySeconds": 60
        }
      }
    },
    "bedroom": {
      "floor": 2,
      "temperature": 18,
      "devices": {
        "light": {
          "type": "lamp",
          "powerWatts": 10,
          "brightness": 80
        },
        "curtains": {
          "type": "motor",
          "openPercent": 0
        }
      }
    },
    "garage": {
      "floor": 1,
      "temperature": 5,
      "devices": {}
    }
  },
  "scenarios": {
    "morning": {
      "time": "07:00",
      "temperature": 22,
      "say": "Доброе утро!"
    },
    "night": {
      "time": "23:30",
      "temperature": 18,
      "say": "Включён режим \"Ночь\""
    }
  }
}
```

</details>

### Ошибки

Вывод `./scripts/errors.sh` (фрагмент):

```
=== examples/errors/bad_number.conf ===
confjson: line 2:11: invalid number '8080': use 0o or 0O followed by octal digits 0-7
exit code: 1
=== examples/errors/missing_comma.conf ===
confjson: line 3:3: unexpected 'port', expected ',' or ']'
exit code: 1
=== examples/errors/undefined_constant.conf ===
confjson: line 2:13: undefined constant 'httpPort'
exit code: 1
=== examples/errors/duplicate_key.conf ===
confjson: line 4:3: duplicate key 'port', first defined at line 2
exit code: 1
```

Неверный аргумент:

```
$ ./run.sh input.conf
confjson: unexpected argument 'input.conf'
usage: confjson < input.conf > output.json
```
