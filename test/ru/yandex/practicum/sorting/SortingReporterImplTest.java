package ru.yandex.practicum.sorting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.impl.SortingReporterImpl;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты отчётчика.
 * Проверяется корректность логики RailYardModel и отсутствие исключений.
 * <p>
 * В отличие от оператора, отчётчик не выводит операционные логи -
 * он работает "тихо" и формирует итоговый отчёт в endShift().
 */
class SortingReporterImplTest {

    private SortingReporterImpl reporter;

    @BeforeEach
    void setUp() {
        reporter = new SortingReporterImpl();

        // SortingHill создаёт все внутренние структуры
        // но конструктор приватный => создаём его через reflection
        SortingHill hill = createHill(3);

        reporter.init(hill);
        reporter.startShift();
    }

    @Test
    void testWagonAccounting() {
        reporter.handleWagon("11111111/Г");
        reporter.handleWagon("22222222/Л");
        reporter.handleWagon("33333333/Г");

        // Дубликаты не должны засчитываться
        reporter.handleWagon("11111111/Г");

        // Принудительное завершение для формирования отчёта
        // Если здесь нет исключений - тест проходит
        assertDoesNotThrow(() -> reporter.endShift());
    }

    @Test
    void testLocomotiveHandledCorrectly() {
        reporter.preparePath();
        reporter.allocatePathForTrain();

        assertDoesNotThrow(() -> reporter.handleLocomotive("ЭВЛ-3"));
    }

    /**
     * Utility: создаёт приватный SortingHill(int) через reflection
     */
    private SortingHill createHill(int paths) {
        try {
            Constructor<SortingHill> c =
                    SortingHill.class.getDeclaredConstructor(int.class);
            c.setAccessible(true);
            return c.newInstance(paths);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать тестовый объект SortingHill", e);
        }
    }
}
