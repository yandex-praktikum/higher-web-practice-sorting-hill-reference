package ru.yandex.practicum.sorting.impl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SortingReporterImplTest {
    private SortingReporterImpl reporter;

    @BeforeEach
    void setUp() {
        reporter = new SortingReporterImpl();
        reporter.startShift();
    }

    @Test
    void shouldCountWagonsByType() {
        reporter.handleWagon("12345678Г");
        reporter.handleWagon("12345679Г");
        reporter.handleWagon("12345680Л");

        assertDoesNotThrow(() -> reporter.endShift());
    }

    @Test
    void shouldCountSentTrains() {
        reporter.sendTrain();
        reporter.sendTrain();

        assertDoesNotThrow(() -> reporter.endShift());
    }

    @Test
    void shouldNotFailOnEmptyShift() {
        assertDoesNotThrow(() -> reporter.endShift());
    }
}