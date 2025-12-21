package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.SpecialDestination;
import ru.yandex.practicum.model.types.WagonType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты поведения буферного пути.
 */
class RailYardModelBufferTest {

    private RailYardModel model;

    @BeforeEach
    void setup() {
        model = new RailYardModel(2);
        model.startShift();
    }

    @Test
    void testWagonGoesToBufferWhenNoPaths() {
        String result = model.handleWagon("12345678/Л");
        assertEquals(SpecialDestination.BUFFER.name(), result);
        assertEquals(1, model.getMaxBufferSize());
    }

    @Test
    void testBufferStoresManyWagons() {
        for (int i = 0; i < 10; i++) {
            model.handleWagon(String.format("1111111%d/Г", i));
        }
        assertEquals(10, model.getMaxBufferSize());
    }

    @Test
    void testWagonLeavesBufferOnceTrainAppears() {
        // В буфере появится пассажирский вагон
        model.handleWagon("12345678/Л");

        // Создаём поезд
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-5");

        // Теперь снова пробуем подать пассажирский вагон с тем же номером
        String result = model.handleWagon("12345678/Л");

        assertEquals("0001Л", result);
        assertEquals(1, model.getWagonsByType().get(WagonType.PASSENGER));
    }
}
