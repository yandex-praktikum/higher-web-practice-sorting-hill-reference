package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocomotiveTest {

    @Test
    void testParseValid() {
        Locomotive l = Locomotive.parse("ЭВЛ-16");
        assertEquals("ЭВЛ", l.model());
        assertEquals(16, l.maxWagons());
    }

    @Test
    void testParseInvalidFormatThrows() {
        assertThrows(IllegalArgumentException.class, () -> Locomotive.parse("wrong"));
    }

    @Test
    void testToString() {
        Locomotive l = new Locomotive("ДЛ", 24);
        assertEquals("ДЛ-24", l.toString());
    }

    @Test
    void testNegativeCapacityThrows() {
        assertThrows(IllegalArgumentException.class, () -> new Locomotive("ТЕСТ", 0));
    }
}
