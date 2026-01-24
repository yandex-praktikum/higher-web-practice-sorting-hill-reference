package ru.yandex.practicum.sorting.impl;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;

import static org.junit.jupiter.api.Assertions.*;

class SortingOperatorImplTest {

    private SortingOperatorImpl operator;
    private SortingHill hill;

    @BeforeEach
    void setUp() {
        operator = new SortingOperatorImpl();
        hill = new SortingHill(2);
        operator.init(hill);
        operator.startShift();
    }

    @Test
    void shouldPreparePathAndAllocateTrain() {
        Integer path = operator.preparePath();
        assertNotNull(path);

        Map<Integer, String> allocation = operator.allocatePathForTrain();
        assertEquals(1, allocation.size());
    }

    @Test
    void shouldAttachLocomotiveToTrain() {
        operator.preparePath();
        operator.allocatePathForTrain();

        String train = operator.handleLocomotive("ЭВЛ-16");
        assertNotNull(train);
    }

    @Test
    void shouldAddWagonToTrain() {
        operator.preparePath();
        operator.allocatePathForTrain();
        operator.handleLocomotive("ЭВЛ-16");

        String train = operator.handleWagon("12345678Г");
        assertNotNull(train);
    }

    @Test
    void shouldSendTrainWhenFull() {
        operator.preparePath();
        operator.allocatePathForTrain();
        operator.handleLocomotive("ЭВЛ-1");

        operator.handleWagon("00000001Г");

        String sentTrain = operator.sendTrain();
        assertNotNull(sentTrain);
    }

    @Test
    void shouldNotFailWhenSendingNothing() {
        assertDoesNotThrow(() -> operator.sendTrain());
    }
}