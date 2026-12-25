/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.impl;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.model.WagonType;
import ru.yandex.practicum.sorting.station.StationConfig;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingReporterImplTest {

    private void assertAllocation(int path, String number, Map<Integer, String> allocation) {
        assertEquals(Collections.singletonMap(path, number), allocation);
    }

    @Test
    void buildsFullReportAndTakesWagonsFromBuffer() {
        SortingReporterImpl reporter = new SortingReporterImpl(2);
        reporter.startShift();

        assertEquals(1, reporter.preparePath());
        assertAllocation(1, "0001", reporter.allocatePathForTrain());
        assertEquals(2, reporter.preparePath());
        assertAllocation(2, "0002", reporter.allocatePathForTrain());
        assertNull(reporter.preparePath());

        assertNull(reporter.handleWagon("42314281/Г"));
        assertNull(reporter.handleWagon("42314282Л"));
        assertNull(reporter.handleWagon("42314283/П"));
        assertEquals(3, reporter.getBufferSize());
        assertEquals(3, reporter.getMaxBufferFill());
        assertEquals("1 1 0 1 0 3", reporter.getNumericReport());

        assertEquals("0001Г", reporter.handleLocomotive("ЭВЛ-2"));
        assertEquals(1, reporter.getBufferSize());
        assertEquals(3, reporter.getMaxBufferFill());

        assertEquals("0001Г", reporter.sendTrain());
        assertEquals("0002Л", reporter.handleLocomotive("ТЭП70-2"));
        assertEquals(0, reporter.getBufferSize());
        assertEquals("0002Л", reporter.sendTrain());
        assertNull(reporter.sendTrain());

        assertEquals(1, reporter.getMissedWagonsByType().get(WagonType.PASSENGER));
        assertEquals(1, reporter.getMissedWagonsByType().get(WagonType.CARGO));
        assertEquals(0, reporter.getMissedWagonsByType().get(WagonType.DANGEROUS));
        assertEquals(1, reporter.getMissedWagonsByType().get(WagonType.EMPTY));
        assertEquals(2, reporter.getDispatchedTrainsCount());
        assertEquals(3, reporter.getMaxBufferFill());
        assertEquals("1 1 0 1 2 3", reporter.getNumericReport());
        assertEquals("1 1 0 1 2 3", reporter.getReport().toString());
    }

    @Test
    void maxFillKeepsPeakAfterDrainingAndAppliesOnPartialSend() {
        SortingReporterImpl reporter = new SortingReporterImpl(1);
        reporter.startShift();

        assertNull(reporter.handleWagon("10000001/Г"));
        assertNull(reporter.handleWagon("10000002/Г"));
        assertNull(reporter.handleWagon("10000003/Г"));
        assertEquals(3, reporter.getBufferSize());
        assertEquals(3, reporter.getMaxBufferFill());

        assertEquals(1, reporter.preparePath());
        assertAllocation(1, "0001", reporter.allocatePathForTrain());
        assertEquals("0001Г", reporter.handleLocomotive("Big-5"));
        assertEquals(0, reporter.getBufferSize());
        assertEquals(3, reporter.getMaxBufferFill());

        assertEquals("0001Г", reporter.sendTrain());
        assertEquals("0 3 0 0 1 3", reporter.getNumericReport());
        reporter.endShift();
        assertEquals("0 3 0 0 1 3", reporter.getNumericReport());
    }

    @Test
    void endShiftFreezesReportAndStartShiftResetsIt() {
        SortingReporterImpl reporter = new SortingReporterImpl(1);
        reporter.startShift();
        assertEquals(1, reporter.preparePath());
        assertAllocation(1, "0001", reporter.allocatePathForTrain());
        assertEquals("0001", reporter.handleLocomotive("L-1"));
        assertEquals("0001Г", reporter.handleWagon("10000001/Г"));
        assertEquals("0001Г", reporter.sendTrain());

        reporter.endShift();
        assertEquals("0 0 0 0 1 0", reporter.getNumericReport());

        assertNull(reporter.handleWagon("10000002/Г"));
        assertNull(reporter.handleLocomotive("M-1"));
        assertNull(reporter.preparePath());
        assertTrue(reporter.allocatePathForTrain().isEmpty());
        assertNull(reporter.sendTrain());
        reporter.endShift();
        assertEquals("0 0 0 0 1 0", reporter.getNumericReport());

        reporter.startShift();
        assertEquals("0 0 0 0 0 0", reporter.getNumericReport());
        assertEquals(0, reporter.getBufferSize());
        assertEquals(0, reporter.getDispatchedTrainsCount());
        assertEquals(1, reporter.preparePath());
        assertAllocation(1, "0001", reporter.allocatePathForTrain());
    }

    @Test
    void reportersDoNotShareState() {
        SortingReporterImpl first = new SortingReporterImpl(1);
        SortingReporterImpl second = new SortingReporterImpl(1);
        first.startShift();
        second.startShift();

        assertEquals(1, first.preparePath());
        first.allocatePathForTrain();
        assertEquals("0001", first.handleLocomotive("L-1"));
        assertEquals("0001Г", first.handleWagon("10000001/Г"));
        assertEquals("0001Г", first.sendTrain());

        assertEquals("0 0 0 0 1 0", first.getNumericReport());
        assertEquals("0 0 0 0 0 0", second.getNumericReport());
        assertEquals(0, second.getBufferSize());
        assertEquals(1, second.preparePath());
        assertAllocation(1, "0001", second.allocatePathForTrain());
    }

    @Test
    void respectsWagonTypesFromConfiguration() {
        SortingReporterImpl reporter = new SortingReporterImpl(
                new StationConfig(1, EnumSet.of(WagonType.PASSENGER)));
        reporter.startShift();

        assertNull(reporter.handleWagon("10000001/Г"));
        assertEquals(0, reporter.getBufferSize());
        assertEquals("0 0 0 0 0 0", reporter.getNumericReport());

        assertNull(reporter.handleWagon("10000002/Л"));
        assertEquals(1, reporter.getMaxBufferFill());
        assertEquals("1 0 0 0 0 1", reporter.getNumericReport());
    }

    @Test
    void initTakesPathCountFromSortingHillAndResetsState() throws Exception {
        SortingReporterImpl reporter = new SortingReporterImpl(1);
        reporter.startShift();
        assertEquals(1, reporter.preparePath());

        Constructor<SortingHill> constructor = SortingHill.class.getDeclaredConstructor(int.class);
        constructor.setAccessible(true);
        SortingHill hill = constructor.newInstance(3);

        reporter.init(hill);

        assertEquals(1, reporter.preparePath());
        assertEquals(2, reporter.preparePath());
        assertEquals(3, reporter.preparePath());
        assertNull(reporter.preparePath());
    }

    @Test
    void rejectsInvalidConstructorArguments() {
        assertThrows(IllegalArgumentException.class, () -> new SortingReporterImpl(0));
        assertThrows(IllegalArgumentException.class, () -> new SortingReporterImpl((StationConfig) null));
    }
}
