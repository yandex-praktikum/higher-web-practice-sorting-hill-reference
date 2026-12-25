/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.model.WagonType;

import java.util.Collections;
import java.util.EnumSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SortingStationTest {

    private SortingStation stationWithPaths(int numberOfPaths) {
        SortingStation station = new SortingStation(
                new StationConfig(numberOfPaths, EnumSet.allOf(WagonType.class)));
        station.startShift();
        return station;
    }

    private void assertAllocation(SortingStation station, int path, String baseNumber) {
        assertEquals(path, station.preparePath());
        assertEquals(Collections.singletonMap(path, baseNumber), station.allocatePathForTrain());
    }

    @Test
    void drainsBufferAcrossTrainsByNumberAndKeepsUnmatchedWagons() {
        SortingStation station = stationWithPaths(3);
        assertAllocation(station, 1, "0001");
        assertAllocation(station, 2, "0002");
        assertAllocation(station, 3, "0003");

        assertNull(station.handleWagon("10000001/Г"));
        assertNull(station.handleWagon("20000001/Л"));
        assertNull(station.handleWagon("30000001/О"));
        assertNull(station.handleWagon("10000002/Г"));
        assertNull(station.handleWagon("40000001/П"));
        assertNull(station.handleWagon("20000002/Л"));
        assertNull(station.handleWagon("40000002/П"));
        assertEquals(7, station.getBufferSize());

        assertEquals("0001Г", station.handleLocomotive("A-1"));
        assertEquals("0002Л", station.handleLocomotive("B-2"));
        assertEquals("0003О", station.handleLocomotive("C-2"));
        assertEquals(2, station.getBufferSize());

        assertEquals("0001Г", station.sendTrain());
        assertEquals("0002Л", station.sendTrain());
        assertEquals("0003О", station.sendTrain());
        assertNull(station.sendTrain());

        assertAllocation(station, 1, "0004");
        assertEquals("0004Г", station.handleLocomotive("D-2"));
        assertEquals(0, station.getBufferSize());
        assertEquals("0004Г", station.sendTrain());

        ShiftReport report = station.getReport();
        assertEquals(2, report.getMissedWagons(WagonType.CARGO));
        assertEquals(2, report.getMissedWagons(WagonType.PASSENGER));
        assertEquals(1, report.getMissedWagons(WagonType.DANGEROUS));
        assertEquals(2, report.getMissedWagons(WagonType.EMPTY));
        assertEquals(7, report.getMaxBufferFill());
        assertEquals(4, report.getDispatchedTrains());
    }

    @Test
    void preservesResidualBufferOrderForNextTrain() {
        SortingStation station = stationWithPaths(2);
        assertAllocation(station, 1, "0001");

        assertNull(station.handleWagon("10000001/Г"));
        assertNull(station.handleWagon("20000001/Л"));
        assertNull(station.handleWagon("10000002/Г"));
        assertEquals("0001Г", station.handleLocomotive("A-1"));
        assertEquals(2, station.getBufferSize());
        assertEquals("0001Г", station.sendTrain());

        assertAllocation(station, 1, "0002");
        assertAllocation(station, 2, "0003");
        assertEquals("0002Л", station.handleLocomotive("B-1"));
        assertEquals("0003Г", station.handleLocomotive("C-1"));
        assertEquals(0, station.getBufferSize());
    }

    @Test
    void treatsEveryHandlerCallAsSeparateArrival() {
        SortingStation station = stationWithPaths(1);
        assertAllocation(station, 1, "0001");

        assertNull(station.handleWagon("12345678/Г"));
        assertNull(station.handleWagon("12345678/Г"));
        assertEquals(2, station.getBufferSize());
        assertEquals(2, station.getReport().getMissedWagons(WagonType.CARGO));

        assertEquals("0001Г", station.handleLocomotive("L-2"));
        assertEquals(0, station.getBufferSize());
        assertEquals(2, station.getReport().getMissedWagons(WagonType.CARGO));
    }
}
