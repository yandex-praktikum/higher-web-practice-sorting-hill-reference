/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import org.junit.jupiter.api.Test;
import ru.yandex.practicum.sorting.model.WagonType;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StationConfigTest {
    @Test
    void defaultsProvideFifteenPathsAndAllWagonTypes() {
        StationConfig config = StationConfig.defaults();

        assertEquals(15, config.getNumberOfPaths());
        assertEquals(EnumSet.allOf(WagonType.class), config.getAllowedWagonTypes());
    }

    @Test
    void copiesAllowedTypesAndValidatesArguments() {
        EnumSet<WagonType> source = EnumSet.of(WagonType.CARGO, WagonType.PASSENGER);
        StationConfig config = new StationConfig(3, source);
        source.add(WagonType.DANGEROUS);

        assertEquals(2, config.getAllowedWagonTypes().size());
        assertFalse(config.getAllowedWagonTypes().contains(WagonType.DANGEROUS));
        assertThrows(UnsupportedOperationException.class,
                () -> config.getAllowedWagonTypes().add(WagonType.DANGEROUS));

        StationConfig resized = config.withNumberOfPaths(5);
        assertEquals(5, resized.getNumberOfPaths());
        assertEquals(config.getAllowedWagonTypes(), resized.getAllowedWagonTypes());
        assertEquals(3, config.getNumberOfPaths());

        assertThrows(IllegalArgumentException.class, () -> new StationConfig(0, source));
        assertThrows(IllegalArgumentException.class, () -> new StationConfig(-1, source));
        assertThrows(IllegalArgumentException.class, () -> new StationConfig(1, null));
        Set<WagonType> withNull = new HashSet<>();
        withNull.add(null);
        assertThrows(IllegalArgumentException.class, () -> new StationConfig(1, withNull));
    }
}
