package ru.yandex.practicum.sorting;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.impl.SortingOperatorImpl;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты оператора: проверяет, что методы выполняются и не падают.
 */
class SortingOperatorImplTest {

    private SortingOperatorImpl operator;

    @BeforeEach
    void setUp() {
        operator = new SortingOperatorImpl();

        // SortingHill создаёт все внутренние структуры
        // НО его конструктор приватный => создаём его через рефлексию
        SortingHill hill = createHill(3);

        operator.init(hill);
        operator.startShift();
    }

    @Test
    void testPreparePath() {
        Integer result = operator.preparePath();
        assertNotNull(result);
        assertTrue(result >= 1);
    }

    @Test
    void testAddLocomotiveDoesNotCrash() {
        assertDoesNotThrow(() -> operator.handleLocomotive("ЭВЛ-16"));
    }

    @Test
    void testAddWagonDoesNotCrash() {
        String result = operator.handleWagon("12345678/Г");
        assertNotNull(result);
    }

    @Test
    void testAllocateTrain() {
        operator.preparePath();
        var result = operator.allocatePathForTrain();
        assertFalse(result.isEmpty());
    }

    /**
     * Utility: создаём приватный SortingHill(int) через reflection
     */
    private SortingHill createHill(int paths) {
        try {
            Constructor<SortingHill> c =
                    SortingHill.class.getDeclaredConstructor(int.class);
            c.setAccessible(true);
            return c.newInstance(paths);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать тестовый SortingHill", e);
        }
    }
}
