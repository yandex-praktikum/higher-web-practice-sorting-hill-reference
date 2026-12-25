/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import ru.yandex.practicum.sorting.model.WagonType;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Настройки станции: число главных путей и допустимые типы вагонов.
 */
public final class StationConfig {
    /**
     * Значение по умолчанию для обработчика, который ещё не получил {@code SortingHill}.
     * Совпадает с максимальным числом путей демо-сценария.
     */
    public static final int DEFAULT_NUMBER_OF_PATHS = 15;

    private final int numberOfPaths;
    private final Set<WagonType> allowedWagonTypes;

    public StationConfig(int numberOfPaths, Set<WagonType> allowedWagonTypes) {
        if (numberOfPaths <= 0) {
            throw new IllegalArgumentException("Число путей должно быть положительным");
        }
        if (allowedWagonTypes == null) {
            throw new IllegalArgumentException("Множество допустимых типов вагонов не задано");
        }
        EnumSet<WagonType> copy = EnumSet.noneOf(WagonType.class);
        for (WagonType type : allowedWagonTypes) {
            if (type == null) {
                throw new IllegalArgumentException("Допустимый тип вагона не может быть null");
            }
            copy.add(type);
        }
        this.numberOfPaths = numberOfPaths;
        this.allowedWagonTypes = Collections.unmodifiableSet(copy);
    }

    public static StationConfig defaults() {
        return new StationConfig(DEFAULT_NUMBER_OF_PATHS, EnumSet.allOf(WagonType.class));
    }

    public StationConfig withNumberOfPaths(int newNumberOfPaths) {
        return new StationConfig(newNumberOfPaths, allowedWagonTypes);
    }

    public int getNumberOfPaths() {
        return numberOfPaths;
    }

    public Set<WagonType> getAllowedWagonTypes() {
        return allowedWagonTypes;
    }
}
