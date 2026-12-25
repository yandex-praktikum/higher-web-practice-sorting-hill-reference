/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class LocomotiveTest {

    @Test
    void parsesModelAndCapacity() {
        Locomotive locomotive = Locomotive.parse("ЭВЛ-2");

        assertNotNull(locomotive);
        assertEquals("ЭВЛ", locomotive.getModel());
        assertEquals(2, locomotive.getCapacity());
        assertEquals("ЭВЛ-2", locomotive.toString());
    }

    @Test
    void keepsHyphensInsideModelAndSplitsByLastOne() {
        Locomotive locomotive = Locomotive.parse("ТЭП70-БС-3");

        assertNotNull(locomotive);
        assertEquals("ТЭП70-БС", locomotive.getModel());
        assertEquals(3, locomotive.getCapacity());
    }

    @Test
    void trimsOuterWhitespaceAndAcceptsLeadingZerosInCapacity() {
        Locomotive locomotive = Locomotive.parse("  ЭВЛ-015  ");

        assertNotNull(locomotive);
        assertEquals("ЭВЛ", locomotive.getModel());
        assertEquals(15, locomotive.getCapacity());
    }

    @Test
    void rejectsMalformedLocomotives() {
        String[] malformed = {
                null,
                "",
                "ЭВЛ",
                "-2",
                "ЭВЛ-",
                "ЭВЛ-0",
                "ЭВЛ--2",
                "ЭВЛ-2-",
                "ЭВЛ-2.5",
                "ЭВЛ-+2",
                "ЭВЛ- 2",
                "ЭВЛ 2",
                "ЭВЛ-2 вагона",
                "ЭВЛ-999999999999999999999"
        };

        for (String value : malformed) {
            assertNull(Locomotive.parse(value), "Должен отклоняться: " + value);
        }
    }
}
