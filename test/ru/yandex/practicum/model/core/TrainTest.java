package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.WagonType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для модели Train.
 * <p>
 * Проверяется, что логика принятия вагонов
 * полностью соответствует поведению HiddenWatchImpl,
 * но реализована через стратегию TrainRule.
 */
class TrainTest {

    private Train train;

    @BeforeEach
    void setUp() {
        train = new Train("0001");
    }

    @Test
    void testCannotAcceptWagonWithoutLocomotive() {
        Wagon w = new Wagon("11111111", WagonType.FREIGHT);

        // Без локомотива поезд не может принимать вагоны
        assertFalse(train.canAccept(w));
    }

    @Test
    void testFreightTrainAcceptsFreightAndEmpty() {
        train.setLocomotive(new Locomotive("ЭВЛ", 10));

        Wagon freight = new Wagon("11111111", WagonType.FREIGHT);
        Wagon empty = new Wagon("22222222", WagonType.EMPTY);

        assertTrue(train.canAccept(freight));
        train.addWagon(freight); // тип поезда определяется автоматически

        assertEquals(WagonType.FREIGHT, train.getTrainType());

        // Грузовой поезд принимает пустые вагоны
        assertTrue(train.canAccept(empty));
    }

    @Test
    void testPassengerTrainAcceptsOnlyPassenger() {
        train.setLocomotive(new Locomotive("ЭВЛ", 10));

        Wagon passenger = new Wagon("11111111", WagonType.PASSENGER);
        Wagon freight = new Wagon("22222222", WagonType.FREIGHT);

        assertTrue(train.canAccept(passenger));
        train.addWagon(passenger);

        assertEquals(WagonType.PASSENGER, train.getTrainType());

        // Пассажирский поезд не принимает грузовые вагоны
        assertFalse(train.canAccept(freight));
    }

    @Test
    void testPassengerWagonOnlyFirstIfTypeUndefined() {
        train.setLocomotive(new Locomotive("ЭВЛ", 10));

        Wagon firstPassenger = new Wagon("11111111", WagonType.PASSENGER);
        Wagon secondPassenger = new Wagon("22222222", WagonType.PASSENGER);

        // Первый пассажирский вагон допустим
        assertTrue(train.canAccept(firstPassenger));
        train.addWagon(firstPassenger);

        // Тип поезда определён как PASSENGER
        assertEquals(WagonType.PASSENGER, train.getTrainType());

        // Второй пассажирский тоже допустим
        assertTrue(train.canAccept(secondPassenger));
    }

    @Test
    void testCannotExceedMaxWagonsLimit() {
        train.setLocomotive(new Locomotive("ДЛ", 1));

        Wagon w1 = new Wagon("11111111", WagonType.FREIGHT);
        Wagon w2 = new Wagon("22222222", WagonType.FREIGHT);

        assertTrue(train.canAccept(w1));
        train.addWagon(w1);

        // Превышение лимита по длине состава
        assertFalse(train.canAccept(w2));
    }
}
