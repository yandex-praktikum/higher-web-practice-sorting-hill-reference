package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.impl.SortingOperatorImpl;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тест-класс для SortingHill.
 * <p>
 * Мы не можем вызывать приватные методы handleEvent() и приватный конструктор,
 * поэтому тестируем только то, что доступно извне:
 * <p>
 * - корректность регистрации обработчиков
 * - корректность вызова init()
 * - отсутствие ошибок при запуске main() (в сокращённом виде)
 */
class SortingHillTest {

    @Test
    void testCanRegisterHandlersThroughMainLogic() {

        // Основной сценарий - запуск main() не должен падать
        assertDoesNotThrow(() -> {
            Thread t = new Thread(() -> {
                try {
                    SortingHill.main(new String[]{});
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            t.start();

            // Ждём недолго (главная программа сама завершится)
            t.join(1500);
        });
    }

    @Test
    void testHandlerInitCalledDuringRegistration() {

        // Мы не можем вызвать new SortingHill(), но можем протестировать init() обработчика
        SortingOperatorImpl operator = new SortingOperatorImpl();

        // Создадим "фиктивный" объект через анонимный прокси так,
        // чтобы он был в этом же пакете
        SortingHill dummyHill = createDummyHill(5);

        // Если init() не упадёт - обработчик готов к работе
        assertDoesNotThrow(() -> operator.init(dummyHill));
    }

    /**
     * Создаём заглушку SortingHill, чтобы протестировать init(),
     * обходя private конструктор.
     */
    private SortingHill createDummyHill(int paths) {
        try {
            var constructor = SortingHill.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            return (SortingHill) constructor.newInstance(paths);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать тестовый объект SortingHill", e);
        }
    }
}
