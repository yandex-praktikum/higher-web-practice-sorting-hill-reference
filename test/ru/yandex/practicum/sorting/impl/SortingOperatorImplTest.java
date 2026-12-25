/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.impl;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.station.StationConfig;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingOperatorImplTest {

    private void assertAllocation(int path, String number, Map<Integer, String> allocation) {
        assertEquals(Collections.singletonMap(path, number), allocation);
    }

    @Test
    void formsNumbersReusesPathAndDrainsBuffer() {
        SortingOperatorImpl operator = new SortingOperatorImpl(2);
        operator.startShift();

        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals(2, operator.preparePath());
        assertAllocation(2, "0002", operator.allocatePathForTrain());
        assertNull(operator.preparePath());
        assertTrue(operator.allocatePathForTrain().isEmpty());

        assertNull(operator.handleWagon("10000001/Г"));
        assertNull(operator.handleWagon("10000002Л"));
        assertEquals("0001Г", operator.handleLocomotive("ЭВЛ-2"));
        assertEquals("0002Л", operator.handleLocomotive("ТЭП70-2"));

        assertEquals("0001Г", operator.sendTrain());
        assertEquals("0002Л", operator.sendTrain());
        assertNull(operator.sendTrain());

        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0003", operator.allocatePathForTrain());
    }

    @Test
    void sendsFullTrainBeforeEarlierPartialTrain() {
        SortingOperatorImpl operator = new SortingOperatorImpl(3);
        operator.startShift();

        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals(2, operator.preparePath());
        assertAllocation(2, "0002", operator.allocatePathForTrain());
        assertEquals(3, operator.preparePath());
        assertAllocation(3, "0003", operator.allocatePathForTrain());

        assertEquals("0001", operator.handleLocomotive("A-2"));
        assertEquals("0002", operator.handleLocomotive("B-1"));
        assertEquals("0003", operator.handleLocomotive("C-1"));

        assertEquals("0001Л", operator.handleWagon("10000001/Л"));
        assertEquals("0002Г", operator.handleWagon("10000002/Г"));

        assertEquals("0002Г", operator.sendTrain());
        assertEquals(2, operator.preparePath());
        assertAllocation(2, "0004", operator.allocatePathForTrain());

        assertEquals("0001Л", operator.handleWagon("10000003Л"));
        assertEquals("0001Л", operator.sendTrain());
        assertNull(operator.sendTrain());

        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0005", operator.allocatePathForTrain());
    }

    @Test
    void emptyWagonsAreNeutralAndPassengerCannotJoinEmptyOnlyTrain() {
        SortingOperatorImpl operator = new SortingOperatorImpl(2);
        operator.startShift();

        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals("0001", operator.handleLocomotive("L-2"));

        assertEquals("0001П", operator.handleWagon("30000001/П"));
        assertNull(operator.handleWagon("30000002/Л"));

        assertEquals(2, operator.preparePath());
        assertAllocation(2, "0002", operator.allocatePathForTrain());
        assertEquals("0002Л", operator.handleLocomotive("M-1"));

        assertEquals("0002Л", operator.sendTrain());
        assertEquals("0001П", operator.sendTrain());
        assertNull(operator.sendTrain());
    }

    @Test
    void cargoAfterEmptyChangesTrainNumber() {
        SortingOperatorImpl operator = new SortingOperatorImpl(1);
        operator.startShift();
        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals("0001", operator.handleLocomotive("L-2"));

        assertEquals("0001П", operator.handleWagon("40000001/П"));
        assertEquals("0001Г", operator.handleWagon("40000002/Г"));
        assertEquals("0001Г", operator.sendTrain());
    }

    @Test
    void handlesInvalidInputsAndMissingTrainsWithoutExceptions() {
        SortingOperatorImpl operator = new SortingOperatorImpl(2);
        operator.startShift();

        assertDoesNotThrow(() -> {
            assertNull(operator.handleLocomotive("ЭВЛ-2"));
            assertNull(operator.handleLocomotive("bad"));
            assertNull(operator.handleWagon(null));
            assertNull(operator.handleWagon(""));
            assertNull(operator.handleWagon("123/Г"));
            assertNull(operator.handleWagon("10000001/Я"));
        });

        assertTrue(operator.allocatePathForTrain().isEmpty());
        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertNull(operator.handleLocomotive("bad"));
        assertEquals("0001", operator.handleLocomotive("ЭВЛ-2"));
        assertNull(operator.handleLocomotive("ТЭП70-2"));
        assertNull(operator.sendTrain());

        assertNull(operator.handleWagon("123/Г"));
        assertEquals("0001Г", operator.handleWagon("10000001/Г"));
        assertEquals("0001Г", operator.sendTrain());
    }

    @Test
    void assignsOneLocomotiveToFirstPlannedTrainWithoutOne() {
        SortingOperatorImpl operator = new SortingOperatorImpl(3);
        operator.startShift();
        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals(2, operator.preparePath());
        assertAllocation(2, "0002", operator.allocatePathForTrain());
        assertEquals(3, operator.preparePath());
        assertAllocation(3, "0003", operator.allocatePathForTrain());

        assertEquals("0001", operator.handleLocomotive("A-1"));
        assertEquals("0002", operator.handleLocomotive("B-1"));
        assertEquals("0003", operator.handleLocomotive("C-1"));
        assertNull(operator.handleLocomotive("D-1"));
    }

    @Test
    void endShiftStopsProcessingAndStartShiftResetsState() {
        SortingOperatorImpl operator = new SortingOperatorImpl(2);
        operator.startShift();
        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals("0001", operator.handleLocomotive("A-1"));

        operator.endShift();
        operator.endShift();

        assertNull(operator.handleWagon("10000001/Г"));
        assertNull(operator.handleLocomotive("B-1"));
        assertNull(operator.preparePath());
        assertTrue(operator.allocatePathForTrain().isEmpty());
        assertNull(operator.sendTrain());

        operator.startShift();
        assertEquals(1, operator.preparePath());
        assertAllocation(1, "0001", operator.allocatePathForTrain());
        assertEquals("0001", operator.handleLocomotive("A-1"));
        assertEquals("0001Г", operator.handleWagon("10000001/Г"));
        assertEquals("0001Г", operator.sendTrain());
    }

    @Test
    void initTakesPathCountFromSortingHillAndResetsState() throws Exception {
        SortingOperatorImpl operator = new SortingOperatorImpl(1);
        operator.startShift();
        assertEquals(1, operator.preparePath());

        Constructor<SortingHill> constructor = SortingHill.class.getDeclaredConstructor(int.class);
        constructor.setAccessible(true);
        SortingHill hill = constructor.newInstance(3);

        operator.init(hill);

        assertEquals(1, operator.preparePath());
        assertEquals(2, operator.preparePath());
        assertEquals(3, operator.preparePath());
        assertNull(operator.preparePath());
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new SortingOperatorImpl(0));
        assertThrows(IllegalArgumentException.class, () -> new SortingOperatorImpl((StationConfig) null));
        assertNotNull(new SortingOperatorImpl());
    }
}
