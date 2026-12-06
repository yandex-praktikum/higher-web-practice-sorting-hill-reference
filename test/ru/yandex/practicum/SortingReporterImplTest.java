package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.impl.SortingReporterImpl;
import ru.yandex.practicum.sorting.model.types.WagonType;

import static org.junit.jupiter.api.Assertions.*;

class SortingReporterImplTest {

    @Test
    void testHandleWagonAndCount() {
        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();

        reporter.handleWagon("42314281Г/Г");
        reporter.handleWagon("42314282Г/Г");

        assertEquals(2, reporter.getWagonCount(WagonType.FREIGHT),
                "Количество грузовых вагонов должно быть 2.");
    }

    @Test
    void testMaxBufferSizeDuringShift() {
        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();

        reporter.handleWagon("42314281Г/Г");
        reporter.handleWagon("42314282Г/Г");
        reporter.handleWagon("42314283Г/Г");

        assertEquals(3, reporter.getMaxBufferSize(), "Максимальный размер буфера должен быть 3.");
    }

    @Test
    void testSendTrainAndResetBuffer() {
        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();

        reporter.handleWagon("42314281Г/Г");
        reporter.handleWagon("42314282Г/Г");

        reporter.sendTrain();
        assertEquals(0, reporter.getCurrentBufferSize(),
                "Размер буфера после отправки поезда должен быть 0.");
    }

    @Test
    void testEndShiftAndGenerateReport() {
        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();

        reporter.handleWagon("42314281Г/Г");
        reporter.handleWagon("42314282Г/Г");

        reporter.endShift();
    }

    @Test
    void testWagonCountForDifferentTypes() {
        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();

        reporter.handleWagon("42314281/Г");
        reporter.handleWagon("42314282/Л");
        reporter.handleWagon("42314283/П");

        assertEquals(1, reporter.getWagonCount(WagonType.FREIGHT),
                "Количество грузовых вагонов должно быть 1.");
        assertEquals(1, reporter.getWagonCount(WagonType.PASSENGER),
                "Количество пассажирских вагонов должно быть 1.");
        assertEquals(1, reporter.getWagonCount(WagonType.EMPTY),
                "Количество пустых вагонов должно быть 1.");
    }
}
