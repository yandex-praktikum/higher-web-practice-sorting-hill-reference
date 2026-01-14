package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.model.core.RailYardModel;

import static org.junit.jupiter.api.Assertions.*;

class RailYardModelTest {

    @Test
    void testCreateAndAddWagon() {
        RailYardModel railYardModel = new RailYardModel(4);

        Integer path = railYardModel.preparePath();
        assertNotNull(path, "Должен быть подготовлен путь");

        var allocation = railYardModel.allocatePathForTrain();
        assertNotNull(allocation, "Должен быть создан поезд");

        String result = railYardModel.handleWagon("42314281/Г");
        assertNotNull(result, "Вагон должен быть присоединен к поезду.");
        assertTrue(result.startsWith("0001"), "Вагон должен попасть в первый поезд.");
    }

    @Test
    void testCreateLocomotiveAndAttachToTrain() {
        RailYardModel railYardModel = new RailYardModel(4);

        railYardModel.preparePath();

        var allocation = railYardModel.allocatePathForTrain();
        String trainNumber = allocation.values().iterator().next();

        String wagonTrain = railYardModel.handleWagon("42314281/Г");
        assertEquals(trainNumber, wagonTrain, "Вагон должен быть в том же поезде");

        String locoTrain = railYardModel.handleLocomotive("ЭВЛ-16");
        assertNotNull(locoTrain, "Локомотив должен быть прикреплен к поезду.");
        assertEquals(trainNumber, locoTrain, "Локомотив должен быть в том же поезде");
    }

    @Test
    void testMaxBufferSize() {
        RailYardModel railYardModel = new RailYardModel(4);

        railYardModel.handleWagon("42314281/Г");
        railYardModel.handleWagon("42314282/Г");
        railYardModel.handleWagon("42314283/Г");

        assertEquals(3, railYardModel.getMaxBufferSize(),
                "Максимальный размер буфера должен быть 3.");
    }
}
