package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Интеграционные тесты жизненного цикла поезда.
 */
class RailYardModelLifecycleTest {

    private RailYardModel model;

    @BeforeEach
    void init() {
        model = new RailYardModel(4);
        model.startShift();
    }

    @Test
    void testFullTrainLifecycle() {
        // Подготовка пути
        Integer path = model.preparePath();
        assertEquals(1, path);

        // Создание поезда
        Map<Integer, String> allocated = model.allocatePathForTrain();
        assertTrue(allocated.containsKey(path));
        String trainNumber = allocated.get(path);
        assertEquals("0001", trainNumber);

        // Подача локомотива
        String withLoco = model.handleLocomotive("ЭВЛ-2");
        assertEquals("0001", withLoco);

        // Приём вагонов
        assertEquals("0001Г", model.handleWagon("12345678/Г"));
        assertEquals("0001Г", model.handleWagon("87654321/Г"));

        // Поезд готов к отправке
        String sent = model.sendTrain();
        assertEquals("0001Г", sent);
    }

    @Test
    void testTrainNotSentIfOnlyLoco() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-5");

        assertNull(model.sendTrain());
    }

    @Test
    void testTrainNotSentIfOnlyWagon() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleWagon("12345678/Г");

        assertNull(model.sendTrain());
    }
}
