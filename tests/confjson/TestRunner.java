package confjson;

import confjson.json.JsonWriterTest;
import confjson.translator.TranslatorTest;

/**
 * Запуск всех тестов проекта.
 */
public final class TestRunner {

    private TestRunner() {
    }

    /**
     * Выполняет тесты и печатает итог. Запускать из корня репозитория.
     *
     * @param args не используются
     */
    public static void main(String[] args) {
        TranslatorTest.run();
        JsonWriterTest.run();
        MainTest.run();
        ExamplesTest.run();
        System.out.println("Tests passed: " + Check.passed() + ", failed: " + Check.failed());
        if (Check.failed() > 0) {
            System.exit(1);
        }
    }
}
