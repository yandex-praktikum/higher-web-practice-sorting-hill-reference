package ru.yandex.practicum.model.types;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WagonTypeTest {

    @Test
    void testFromCodeValid() {
        assertEquals(WagonType.FREIGHT, WagonType.fromCode('Г'));
        assertEquals(WagonType.EMPTY, WagonType.fromCode('П'));
    }

    @Test
    void testFromCodeInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> WagonType.fromCode('Z'));
    }

    @Test
    void testGetCode() {
        assertEquals('Л', WagonType.PASSENGER.getCode());
    }
}
