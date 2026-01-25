package ru.yandex.practicum.sorting.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.model.WagonType;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SortingOperatorImplTest {

    private SortingOperatorImpl operator;

    @BeforeEach
    void setUp() {
        operator = new SortingOperatorImpl();
        operator.setTotalPaths(3);
        operator.startShift();
    }

    @Test
    void testPreparePath() {
        assertEquals(1, operator.preparePath());
        assertEquals(2, operator.preparePath());
        assertEquals(3, operator.preparePath());
        assertNull(operator.preparePath(), "Должно вернуться null, нет свободного пути");
    }

    @Test
    void testAllocatePathForTrain() {
        operator.preparePath();
        operator.preparePath();
        operator.preparePath();

        assertNotNull(operator.allocatePathForTrain());
        assertNotNull(operator.allocatePathForTrain());
        assertNotNull(operator.allocatePathForTrain());
        assertNull(operator.allocatePathForTrain(), "Все пути заняты, должно быть null");
    }

    @Test
    void testHandleWagon() {
        operator.preparePath();
        operator.preparePath();

        operator.allocatePathForTrain();
        operator.allocatePathForTrain();

        operator.handleLocomotive("ЭВЛ-16");
        operator.handleLocomotive("ДЛ-24");

        String wagon1 = operator.handleWagon("1001/П");
        assertNotNull(wagon1);

        String wagon2 = operator.handleWagon("1002/Г");
    }




    @Test
    void testHandleLocomotive() {
        operator.preparePath();
        operator.preparePath();

        operator.allocatePathForTrain();
        operator.allocatePathForTrain();

        assertNotNull(operator.handleLocomotive("ЭВЛ-16"));
        assertNotNull(operator.handleLocomotive("ДЛ-24"));

        assertNull(operator.handleLocomotive("ТДЛ-64"));
    }

    @Test
    void testSendTrain() {
        operator.preparePath();
        operator.preparePath();

        operator.allocatePathForTrain();
        operator.allocatePathForTrain();

        operator.handleLocomotive("ЭВЛ-16");
        operator.handleLocomotive("ДЛ-24");

        operator.handleWagon("2001/П");
        operator.handleWagon("2002/П");

        assertNotNull(operator.sendTrain());
        assertNotNull(operator.sendTrain());
        assertNull(operator.sendTrain());
    }

    @Test
    void testShiftLifecycle() {
        operator.endShift();
        assertNull(operator.preparePath(), "После окончания смены нельзя готовить пути");
        assertNull(operator.handleWagon("1234/П"), "После окончания смены вагон идёт в буфер");
        assertNull(operator.sendTrain(), "После окончания смены поезд отправить нельзя");
    }

}
