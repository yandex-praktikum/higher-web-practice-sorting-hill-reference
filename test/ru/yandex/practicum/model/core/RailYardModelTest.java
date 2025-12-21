package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.SpecialDestination;
import ru.yandex.practicum.model.types.WagonType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для основной логики сортировочной станции.
 */
class RailYardModelTest {

    private RailYardModel model;

    @BeforeEach
    void setUp() {
        model = new RailYardModel(3);
        model.startShift();
    }

    @Test
    void testPreparePathCreatesNewPath() {
        Integer path = model.preparePath();
        assertEquals(1, path);
    }

    @Test
    void testAllocateTrainOnPreparedPath() {
        int path = model.preparePath();
        Map<Integer, String> result = model.allocatePathForTrain();

        assertFalse(result.isEmpty());
        assertTrue(result.containsKey(path));
        assertEquals("0001", result.get(path)); // номер первого поезда
    }

    @Test
    void testWagonGoesToBufferIfNoTrains() {
        String result = model.handleWagon("12345678/Г");
        assertEquals(SpecialDestination.BUFFER.name(), result);
        assertEquals(1, model.getMaxBufferSize());
    }

    @Test
    void testWagonAttachesToTrain() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-2");

        String result = model.handleWagon("87654321/Г");

        assertEquals("0001Г", result);
        assertEquals(1, model.getWagonsByType().get(WagonType.FREIGHT));
    }

    @Test
    void testPassengerWagonNotAddedToFreightTrain() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-5");

        model.handleWagon("11111111/Г");

        String result = model.handleWagon("22222222/Л");

        assertEquals(SpecialDestination.BUFFER.name(), result);
    }

    @Test
    void testSendTrain() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleLocomotive("ЭВЛ-1");
        model.handleWagon("00000001/Г");

        String sent = model.sendTrain();
        assertEquals("0001Г", sent);
        assertEquals(1, model.getTrainsSent());
    }

    @Test
    void testTrainNotSentIfNoLoco() {
        model.preparePath();
        model.allocatePathForTrain();
        model.handleWagon("12312312/Г");

        String sent = model.sendTrain();
        assertNull(sent);
    }
}
