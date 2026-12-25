/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class WagonTest {

    private final Set<WagonType> allTypes = EnumSet.allOf(WagonType.class);

    @Test
    void parsesContractFormatWithSlash() {
        Wagon wagon = Wagon.parse("42314281/Г", allTypes);

        assertNotNull(wagon);
        assertEquals("42314281", wagon.getNumber());
        assertEquals(WagonType.CARGO, wagon.getType());
        assertEquals("42314281/Г", wagon.getInfo());
    }

    @Test
    void parsesCompactFormatFromTaskPage() {
        Wagon wagon = Wagon.parse("42314281Г", allTypes);

        assertNotNull(wagon);
        assertEquals("42314281", wagon.getNumber());
        assertEquals(WagonType.CARGO, wagon.getType());
        assertEquals("42314281/Г", wagon.getInfo());
    }

    @Test
    void supportsAllFourTypesInBothFormats() {
        for (WagonType type : WagonType.values()) {
            Wagon withSlash = Wagon.parse("12345678/" + type.getLetter(), allTypes);
            Wagon compact = Wagon.parse("12345678" + type.getLetter(), allTypes);

            assertNotNull(withSlash);
            assertNotNull(compact);
            assertEquals(type, withSlash.getType());
            assertEquals(type, compact.getType());
            assertEquals(withSlash.getInfo(), compact.getInfo());
        }
    }

    @Test
    void trimsOuterWhitespace() {
        Wagon wagon = Wagon.parse("  00000001/П \t", allTypes);

        assertNotNull(wagon);
        assertEquals("00000001", wagon.getNumber());
        assertEquals(WagonType.EMPTY, wagon.getType());
    }

    @Test
    void rejectsMalformedWagons() {
        String[] malformed = {
                null,
                "",
                "   ",
                "4231428/Г",
                "423142810/Г",
                "4231428А/Г",
                "42314281/",
                "/Г",
                "42314281/Г/Г",
                "42314281/г",
                "42314281/GG",
                "42314281/1",
                "42314281 Г",
                "42314281-Г",
                "4231428Г",
                "423142810Г",
                "4231428A"
        };

        for (String value : malformed) {
            assertNull(Wagon.parse(value, allTypes), "Должно отклоняться: " + value);
        }
    }

    @Test
    void respectsAllowedTypesFromConfiguration() {
        Set<WagonType> onlyPassenger = EnumSet.of(WagonType.PASSENGER);

        assertNotNull(Wagon.parse("12345678/Л", onlyPassenger));
        assertNull(Wagon.parse("12345678/Г", onlyPassenger));
        assertNull(Wagon.parse("12345678/О", onlyPassenger));
        assertNull(Wagon.parse("12345678/П", onlyPassenger));
        assertNull(Wagon.parse("12345678/Л", null));
    }
}
