/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.impl;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.model.WagonType;
import ru.yandex.practicum.sorting.station.ShiftReport;

import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SortingStationSimulationTest {
    private static final int PATHS = 4;
    private static final WagonType[] TYPES = WagonType.values();

    private static String wagon(Random random) {
        String number = String.format(Locale.ROOT, "%08d", random.nextInt(100_000_000));
        String type = TYPES[random.nextInt(TYPES.length)].getLetter();
        return random.nextBoolean() ? number + "/" + type : number + type;
    }

    @Test
    void fiveThousandRandomEventsKeepHandlersAndInvariantsConsistent() {
        SortingOperatorImpl operator = new SortingOperatorImpl(PATHS);
        SortingReporterImpl reporter = new SortingReporterImpl(PATHS);
        operator.startShift();
        reporter.startShift();

        Random random = new Random(20261225L);
        Set<Integer> preparedPaths = new HashSet<>();
        Set<String> liveTrains = new HashSet<>();
        int occupiedPaths = 0;
        int nextSequence = 1;
        int dispatchedTrains = 0;
        int previousMissed = 0;

        for (int step = 0; step < 5000; step++) {
            int action = random.nextInt(100);
            if (action < 22) {
                Integer operatorPath = operator.preparePath();
                assertEquals(operatorPath, reporter.preparePath());
                assertEquals(PATHS > preparedPaths.size() + occupiedPaths, operatorPath != null);
                if (operatorPath != null) {
                    assertTrue(operatorPath >= 1 && operatorPath <= PATHS);
                    assertTrue(preparedPaths.add(operatorPath));
                }
            } else if (action < 42) {
                Map<Integer, String> operatorAllocation = operator.allocatePathForTrain();
                assertEquals(operatorAllocation, reporter.allocatePathForTrain());
                assertEquals(!preparedPaths.isEmpty(), !operatorAllocation.isEmpty());
                if (!operatorAllocation.isEmpty()) {
                    assertEquals(1, operatorAllocation.size());
                    Map.Entry<Integer, String> entry = operatorAllocation.entrySet().iterator().next();
                    assertTrue(preparedPaths.remove(entry.getKey()));
                    assertEquals(String.format(Locale.ROOT, "%04d", nextSequence++), entry.getValue());
                    assertTrue(liveTrains.add(entry.getValue()));
                    occupiedPaths++;
                }
            } else if (action < 72) {
                String wagonInfo = wagon(random);
                String operatorResult = operator.handleWagon(wagonInfo);
                assertEquals(operatorResult, reporter.handleWagon(wagonInfo));
                assertTrue(operatorResult == null || operatorResult.matches("\\d{4,}[ЛГОП]"));
            } else if (action < 76) {
                assertEquals(operator.handleWagon("не вагон"), reporter.handleWagon("не вагон"));
                assertEquals(operator.handleWagon(null), reporter.handleWagon(null));
            } else if (action < 86) {
                String locomotive = "L" + step + "-" + (1 + random.nextInt(8));
                String operatorResult = operator.handleLocomotive(locomotive);
                assertEquals(operatorResult, reporter.handleLocomotive(locomotive));
                assertTrue(operatorResult == null || operatorResult.matches("\\d{4,}(?:[ЛГОП])?"));
            } else if (action < 90) {
                assertEquals(operator.handleLocomotive("L-0"), reporter.handleLocomotive("L-0"));
                assertEquals(operator.handleLocomotive(null), reporter.handleLocomotive(null));
            } else {
                String operatorSent = operator.sendTrain();
                assertEquals(operatorSent, reporter.sendTrain());
                if (operatorSent != null) {
                    assertTrue(operatorSent.matches("\\d{4,}[ЛГОП]"));
                    assertTrue(occupiedPaths > 0);
                    String baseNumber = operatorSent.substring(0, operatorSent.length() - 1);
                    assertTrue(liveTrains.remove(baseNumber));
                    occupiedPaths--;
                    dispatchedTrains++;
                }
            }

            assertTrue(preparedPaths.size() + occupiedPaths <= PATHS);
            ShiftReport current = reporter.getReport();
            assertTrue(current.getTotalMissedWagons() >= previousMissed);
            previousMissed = current.getTotalMissedWagons();
            assertTrue(reporter.getBufferSize() <= current.getMaxBufferFill());
        }

        ShiftReport report = reporter.getReport();
        assertEquals(dispatchedTrains, report.getDispatchedTrains());
        assertTrue(dispatchedTrains > 0);
        assertTrue(report.getTotalMissedWagons() > 0);
        assertTrue(report.getMaxBufferFill() > 0);
        assertTrue(reporter.getNumericReport().matches("\\d+(?: \\d+){5}"));
        assertEquals(report.toNumericString(), reporter.getNumericReport());

        operator.endShift();
        reporter.endShift();
        assertEquals(report.toNumericString(), reporter.getNumericReport());
        assertNull(operator.preparePath());
        assertTrue(operator.allocatePathForTrain().isEmpty());
        assertNull(operator.sendTrain());
        assertNull(operator.handleWagon(wagon(random)));
        assertNull(operator.handleLocomotive("L-1"));
        assertNull(reporter.preparePath());
        assertTrue(reporter.allocatePathForTrain().isEmpty());
        assertNull(reporter.sendTrain());
    }
}
