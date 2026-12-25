/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrainTest {

    private Wagon wagon(String number, WagonType type) {
        Wagon wagon = Wagon.parse(number + "/" + type.getLetter(), EnumSet.allOf(WagonType.class));
        if (wagon == null) {
            throw new AssertionError("Тестовый вагон должен разбираться");
        }
        return wagon;
    }

    @Test
    void newTrainHasBaseNumberUntilFirstWagonArrives() {
        Train train = new Train(1);

        assertEquals("0001", train.getBaseNumber());
        assertEquals("0001", train.getNumber());
        assertNull(train.getType());
        assertFalse(train.isReadyForDispatch());
        assertFalse(train.isFull());
        assertFalse(train.canAccept(wagon("10000001", WagonType.CARGO)));
    }

    @Test
    void attachesLocomotiveOnlyOnceAndToEmptyTrain() {
        Train train = new Train(2);
        Locomotive first = Locomotive.parse("ЭВЛ-2");
        Locomotive second = Locomotive.parse("ТЭП70-3");

        assertTrue(train.attachLocomotive(first));
        assertFalse(train.attachLocomotive(second));
        assertEquals(first, train.getLocomotive());
        assertFalse(train.attachLocomotive(null));
    }

    @Test
    void rejectsWagonWithoutLocomotive() {
        Train train = new Train(1);
        Wagon cargo = wagon("10000001", WagonType.CARGO);

        assertFalse(train.canAccept(cargo));
        assertFalse(train.attachWagon(cargo));
        assertEquals(0, train.getWagonCount());
    }

    @Test
    void passengerTrainAcceptsOnlyPassengerWagonsAndStopsWhenFull() {
        Train train = new Train(3);
        assertTrue(train.attachLocomotive(Locomotive.parse("ЭВЛ-2")));

        assertTrue(train.attachWagon(wagon("10000001", WagonType.PASSENGER)));
        assertFalse(train.canAccept(wagon("10000002", WagonType.CARGO)));
        assertFalse(train.attachWagon(wagon("10000002", WagonType.CARGO)));
        assertFalse(train.attachWagon(wagon("10000003", WagonType.DANGEROUS)));
        assertFalse(train.attachWagon(wagon("10000004", WagonType.EMPTY)));

        assertEquals("0003Л", train.getNumber());
        assertFalse(train.isFull());
        assertTrue(train.isReadyForDispatch());
        assertTrue(train.attachWagon(wagon("10000005", WagonType.PASSENGER)));
        assertTrue(train.isFull());
        assertFalse(train.canAccept(wagon("10000006", WagonType.PASSENGER)));
        assertEquals(2, train.getWagonCount());
    }

    @Test
    void cargoTrainAcceptsCargoAndEmptyWagonsInArrivalOrder() {
        Train train = new Train(7);
        assertTrue(train.attachLocomotive(Locomotive.parse("Грузовой-3")));

        assertTrue(train.attachWagon(wagon("10000001", WagonType.CARGO)));
        assertTrue(train.attachWagon(wagon("10000002", WagonType.EMPTY)));
        assertTrue(train.attachWagon(wagon("10000003", WagonType.CARGO)));
        assertEquals(WagonType.CARGO, train.getType());
        assertEquals("0007Г", train.getNumber());
        assertTrue(train.isFull());

        List<Wagon> wagons = train.getWagons();
        assertEquals("10000001", wagons.get(0).getNumber());
        assertEquals("10000002", wagons.get(1).getNumber());
        assertEquals("10000003", wagons.get(2).getNumber());
        assertThrows(UnsupportedOperationException.class, () -> wagons.add(null));
    }

    @Test
    void dangerousTrainAcceptsDangerousAndEmptyWagons() {
        Train train = new Train(4);
        assertTrue(train.attachLocomotive(Locomotive.parse("Опасный-2")));

        assertTrue(train.attachWagon(wagon("10000001", WagonType.DANGEROUS)));
        assertTrue(train.attachWagon(wagon("10000002", WagonType.EMPTY)));
        assertEquals("0004О", train.getNumber());
        assertFalse(train.canAccept(wagon("10000003", WagonType.CARGO)));
        assertTrue(train.isFull());
    }

    @Test
    void emptyOnlyTrainHasEmptyTypeAndDoesNotAcceptPassengers() {
        Train train = new Train(3);
        assertTrue(train.attachLocomotive(Locomotive.parse("Пустой-3")));

        assertTrue(train.attachWagon(wagon("10000001", WagonType.EMPTY)));
        assertEquals(WagonType.EMPTY, train.getType());
        assertEquals("0003П", train.getNumber());
        assertFalse(train.attachWagon(wagon("10000002", WagonType.PASSENGER)));
        assertTrue(train.attachWagon(wagon("10000003", WagonType.CARGO)));
        assertEquals(WagonType.CARGO, train.getType());
        assertEquals("0003Г", train.getNumber());
        assertTrue(train.attachWagon(wagon("10000004", WagonType.EMPTY)));
        assertEquals(WagonType.CARGO, train.getType());
        assertEquals(3, train.getWagonCount());
    }

    @Test
    void baseNumberKeepsAtLeastFourDigitsAndGrowsBeyondThem() {
        assertEquals("0001", new Train(1).getBaseNumber());
        assertEquals("9999", new Train(9999).getBaseNumber());
        assertEquals("10000", new Train(10000).getBaseNumber());
        assertEquals("10000", new Train(10000).getNumber());
    }

    @Test
    void rejectsNonPositiveSequence() {
        assertThrows(IllegalArgumentException.class, () -> new Train(0));
        assertThrows(IllegalArgumentException.class, () -> new Train(-1));
    }
}
