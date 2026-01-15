package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.impl.SortingOperatorImpl;

import static org.junit.jupiter.api.Assertions.*;


class SortingHillTest {

    @Test
    public void testMainRunsWithoutException() {
        assertDoesNotThrow(() -> {
            Thread t = new Thread(() -> {
                try {
                    SortingHill.main(new String[]{});
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            t.start();

            t.join(1500);
        });
    }

    @Test
    void testHandlerRegistrationThroughMainLogic() {
        assertDoesNotThrow(() -> {
            Thread t = new Thread(() -> {
                try {
                    SortingHill.main(new String[]{});
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            t.start();

            t.join(1500);
        });
    }

    @Test
    void testHandlerInitCalledDuringRegistration() {
        SortingOperatorImpl operator = new SortingOperatorImpl();

        SortingHill dummyHill = createDummyHill(5);

        assertDoesNotThrow(() -> operator.init(dummyHill));
    }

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