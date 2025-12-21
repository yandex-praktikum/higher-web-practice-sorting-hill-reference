package ru.yandex.practicum.model.types;

import java.util.Arrays;

/**
 * Типы вагонов, используемые на сортировочной станции.
 * Код типа - это буква, которой заканчивается номер вагона.
 * <p>
 * П - пустой
 * Г - грузовой
 * Л - пассажирский
 * О - опасные грузы
 */
public enum WagonType {
    EMPTY('П'),
    FREIGHT('Г'),
    PASSENGER('Л'),
    DANGEROUS('О');

    private final char code;

    WagonType(char code) {
        this.code = code;
    }

    public char getCode() {
        return code;
    }

    /**
     * Преобразует букву типа вагона в соответствующее значение enum.
     * <p>
     * Используется Stream API для поиска соответствия.
     */
    public static WagonType fromCode(char code) {
        return Arrays.stream(values())
                .filter(type -> type.code == code)
                .findFirst()
                .orElseThrow(() ->
                        new IllegalArgumentException("Неизвестный тип вагона: " + code)
                );
    }
}
