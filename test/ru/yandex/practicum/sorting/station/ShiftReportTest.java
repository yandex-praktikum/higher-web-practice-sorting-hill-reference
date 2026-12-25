/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.model.WagonType;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShiftReportTest {

    @Test
    void fillsMissingTypesWithZero() {
        Map<WagonType, Integer> missed = new EnumMap<>(WagonType.class);
        missed.put(WagonType.CARGO, 2);

        ShiftReport report = new ShiftReport(missed, 3, 4);

        assertEquals(2, report.getMissedWagons(WagonType.CARGO));
        assertEquals(0, report.getMissedWagons(WagonType.PASSENGER));
        assertEquals(0, report.getMissedWagons(WagonType.DANGEROUS));
        assertEquals(0, report.getMissedWagons(WagonType.EMPTY));
        assertEquals(2, report.getTotalMissedWagons());
        assertEquals(3, report.getDispatchedTrains());
        assertEquals(4, report.getMaxBufferFill());
        assertEquals(4, report.getMissedWagonsByType().size());
    }

    @Test
    void acceptsNullMapAsAllZeros() {
        ShiftReport report = new ShiftReport(null, 0, 0);

        assertEquals("0 0 0 0 0 0", report.toString());
        assertEquals(0, report.getTotalMissedWagons());
    }

    @Test
    void formatsNumericReportInTypeOrderThenTrainsAndBuffer() {
        Map<WagonType, Integer> missed = new EnumMap<>(WagonType.class);
        missed.put(WagonType.PASSENGER, 1);
        missed.put(WagonType.CARGO, 2);
        missed.put(WagonType.DANGEROUS, 3);
        missed.put(WagonType.EMPTY, 4);

        ShiftReport report = new ShiftReport(missed, 5, 6);

        assertEquals("1 2 3 4 5 6", report.toNumericString());
        assertEquals("1 2 3 4 5 6", report.toString());
    }

    @Test
    void mapIsReadOnlyAndDoesNotDependOnSourceMap() {
        Map<WagonType, Integer> missed = new EnumMap<>(WagonType.class);
        missed.put(WagonType.CARGO, 1);
        ShiftReport report = new ShiftReport(missed, 0, 1);

        missed.put(WagonType.CARGO, 99);

        assertEquals(1, report.getMissedWagons(WagonType.CARGO));
        assertThrows(UnsupportedOperationException.class, () -> report.getMissedWagonsByType().put(WagonType.CARGO, 2));
    }

    @Test
    void rejectsNegativeValues() {
        Map<WagonType, Integer> missed = new EnumMap<>(WagonType.class);
        missed.put(WagonType.CARGO, -1);

        assertThrows(IllegalArgumentException.class, () -> new ShiftReport(missed, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new ShiftReport(null, -1, 0));
        assertThrows(IllegalArgumentException.class, () -> new ShiftReport(null, 0, -1));
    }

    @Test
    void nullTypeQueriesAsZero() {
        ShiftReport report = new ShiftReport(null, 0, 0);

        assertEquals(0, report.getMissedWagons(null));
        assertTrue(report.getMissedWagonsByType().containsKey(WagonType.EMPTY));
    }
}
