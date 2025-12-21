package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.WagonType;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты правила BasicTrainRule.
 * Проверяются все ветки алгоритма:
 * - отсутствие локомотива
 * - ограничение по длине состава
 * - принятие по типу установленного поезда
 * - принятие в поезд с неопределённым типом
 */
class BasicTrainRuleTest {

    private Train train;
    private BasicTrainRule rule;

    @BeforeEach
    void setUp() {
        rule = new BasicTrainRule();
        train = new Train("0001"); // создаётся с BasicTrainRule внутри
        train.setLocomotive(new Locomotive("ЭВЛ", 2)); // max 2 вагона
    }

    @Test
    void testRejectWhenNoLocomotive() {
        Train t = new Train("0002");
        Wagon w = new Wagon("11111111", WagonType.FREIGHT);
        assertFalse(rule.canAccept(t, w));
    }

    @Test
    void testRejectWhenTrainIsFull() {
        train.addWagon(new Wagon("11111111", WagonType.FREIGHT));
        train.addWagon(new Wagon("22222222", WagonType.FREIGHT));

        Wagon extra = new Wagon("33333333", WagonType.FREIGHT);
        assertFalse(rule.canAccept(train, extra));
    }

    @Test
    void testPassengerTrainAcceptsOnlyPassenger() {
        train.setTrainType(WagonType.PASSENGER);

        assertTrue(rule.canAccept(train, new Wagon("11111111", WagonType.PASSENGER)));
        assertFalse(rule.canAccept(train, new Wagon("22222222", WagonType.FREIGHT)));
        assertFalse(rule.canAccept(train, new Wagon("33333333", WagonType.EMPTY)));
    }

    @Test
    void testFreightTrainRules() {
        train.setTrainType(WagonType.FREIGHT);

        assertTrue(rule.canAccept(train, new Wagon("11111111", WagonType.FREIGHT)));
        assertTrue(rule.canAccept(train, new Wagon("22222222", WagonType.EMPTY)));
        assertFalse(rule.canAccept(train, new Wagon("33333333", WagonType.PASSENGER)));
        assertFalse(rule.canAccept(train, new Wagon("44444444", WagonType.DANGEROUS)));
    }

    @Test
    void testDangerousTrainRules() {
        train.setTrainType(WagonType.DANGEROUS);

        assertTrue(rule.canAccept(train, new Wagon("11111111", WagonType.DANGEROUS)));
        assertTrue(rule.canAccept(train, new Wagon("22222222", WagonType.EMPTY)));
        assertFalse(rule.canAccept(train, new Wagon("33333333", WagonType.FREIGHT)));
        assertFalse(rule.canAccept(train, new Wagon("44444444", WagonType.PASSENGER)));
    }

    @Test
    void testUndefinedTrainAllowsAnyExceptPassengerNotFirst() {
        // поезд без типа, но уже есть вагон
        train.addWagon(new Wagon("11111111", WagonType.EMPTY));

        // PASSENGER вторым нельзя
        assertFalse(rule.canAccept(train, new Wagon("22222222", WagonType.PASSENGER)));

        // FREIGHT можно
        assertTrue(rule.canAccept(train, new Wagon("33333333", WagonType.FREIGHT)));

        // DANGEROUS можно
        assertTrue(rule.canAccept(train, new Wagon("44444444", WagonType.DANGEROUS)));

        // EMPTY можно
        assertTrue(rule.canAccept(train, new Wagon("55555555", WagonType.EMPTY)));
    }

    @Test
    void testUndefinedTrainPassengerOnlyFirst() {
        Train t = new Train("0099");
        t.setLocomotive(new Locomotive("ЭВЛ", 5));

        // Пассажирский может быть первым
        assertTrue(rule.canAccept(t, new Wagon("11111111", WagonType.PASSENGER)));
    }
}
