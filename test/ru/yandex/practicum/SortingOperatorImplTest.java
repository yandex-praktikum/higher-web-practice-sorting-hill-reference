package ru.yandex.practicum;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.impl.SortingOperatorImpl;
import ru.yandex.practicum.sorting.impl.SortingReporterImpl;

import static org.junit.jupiter.api.Assertions.*;

class SortingOperatorImplTest {

    @Test
    void testAddWagonToTrain() {
        SortingOperatorImpl operator = new SortingOperatorImpl();
        SortingHill dummyHill = createDummyHill(5);

        operator.init(dummyHill);

        Integer path = operator.preparePath();
        assertNotNull(path, "Путь должен быть подготовлен");

        var allocation = operator.allocatePathForTrain();
        assertNotNull(allocation, "Поезд должен быть создан");
        assertTrue(allocation.containsKey(path), "Поезд должен быть на подготовленном пути");

        String wagon = "42314281/Г";
        String train = operator.handleWagon(wagon);
        assertNotNull(train, "Вагон должен быть присоединен к поезду.");
    }

    @Test
    void testAttachLocomotiveToTrain() {
        SortingOperatorImpl operator = new SortingOperatorImpl();
        SortingHill dummyHill = createDummyHill(5);

        operator.init(dummyHill);

        operator.preparePath();

        var allocation = operator.allocatePathForTrain();
        String trainNumber = allocation.values().iterator().next();

        String wagonTrain = operator.handleWagon("42314281/Г");
        assertEquals(trainNumber, wagonTrain, "Вагон должен быть в созданном поезде");

        String loco = "ЭВЛ-16";
        String assignedTrain = operator.handleLocomotive(loco);

        assertEquals(trainNumber, assignedTrain, "Локомотив должен быть назначен к поезду.");
    }

    @Test
    void testSendTrain() {
        SortingOperatorImpl operator = new SortingOperatorImpl();
        SortingHill dummyHill = createDummyHill(5);

        operator.init(dummyHill);

        Integer path = operator.preparePath();
        assertNotNull(path, "Путь должен быть подготовлен");

        var allocation = operator.allocatePathForTrain();
        assertNotNull(allocation, "Поезд должен быть создан");

        String train = operator.handleWagon("42314281/Г");
        assertNotNull(train, "Вагон должен быть в поезде");

        operator.handleLocomotive("ЭВЛ-16");

        String sentTrain = operator.sendTrain();
        assertNotNull(sentTrain, "Поезд должен быть отправлен");
        assertEquals(train, sentTrain, "Отправленный поезд должен быть тем же поездом");

        SortingReporterImpl reporter = new SortingReporterImpl();
        reporter.startShift();
        reporter.handleWagon("42314281/Г");
        reporter.handleLocomotive("ЭВЛ-16");
        assertEquals(0, reporter.getTrainsSent(), "Поездов еще не отправлено");

        reporter.sendTrain();
        assertEquals(1, reporter.getTrainsSent(), "Должен быть отправлен 1 поезд");

        reporter.endShift();
    }

    private SortingHill createDummyHill(int paths) {
        try {
            var constructor = SortingHill.class.getDeclaredConstructors()[0];
            constructor.setAccessible(true);
            return (SortingHill) constructor.newInstance(paths);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось создать тестовый объект SortingHill", e);
        }
    }
}
