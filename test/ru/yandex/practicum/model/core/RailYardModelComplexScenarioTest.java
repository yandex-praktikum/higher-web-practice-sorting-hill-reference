package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.SpecialDestination;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Сложные сценарии: много путей, разные типы вагонов,
 * проверка распределения между поездами.
 */
class RailYardModelComplexScenarioTest {

    private RailYardModel model;

    @BeforeEach
    void setUp() {
        model = new RailYardModel(3);
        model.startShift();
    }

    @Test
    void testDangerousCargoOnlyToDangerousTrain() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-5");

        // Первый вагон - определит тип состава
        assertEquals("0001О", model.handleWagon("11111111/О"));

        // Грузовой вагон сюда нельзя
        assertEquals(SpecialDestination.BUFFER.name(), model.handleWagon("22222222/Г"));
    }
}
