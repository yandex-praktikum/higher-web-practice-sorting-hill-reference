package ru.yandex.practicum.model.core;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.types.WagonType;

import static org.junit.jupiter.api.Assertions.*;

class WagonTest {

    @Test
    void testParseSimpleFormat() {
        Wagon w = Wagon.parse("12345678Г");
        assertEquals("12345678", w.getNumber());
        assertEquals(WagonType.FREIGHT, w.getType());
    }

    @Test
    void testParseSlashFormat() {
        Wagon w = Wagon.parse("87654321/Л");
        assertEquals("87654321", w.getNumber());
        assertEquals(WagonType.PASSENGER, w.getType());
    }

    @Test
    void testParseInvalidFormatThrows() {
        assertThrows(IllegalArgumentException.class, () -> Wagon.parse("bad_string"));
    }

    @Test
    void testToStringMatchesOriginalFormat() {
        Wagon w = new Wagon("11112222", WagonType.EMPTY);
        assertEquals("11112222П", w.toString());
    }
}
