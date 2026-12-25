/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import java.util.Set;

/**
 * Вагон: восьмизначный номер и тип.
 */
public final class Wagon {
    private final String number;
    private final WagonType type;

    private Wagon(String number, WagonType type) {
        this.number = number;
        this.type = type;
    }

    /**
     * Разбирает вагон в формате {@code НОМЕР/ТИП} (как в контракте {@code SortingHandler})
     * или {@code НОМЕРТИП} (как в примерах на странице задания).
     *
     * @return вагон или {@code null}, если строка некорректна
     */
    public static Wagon parse(String rawWagonInfo, Set<WagonType> allowedTypes) {
        if (rawWagonInfo == null || allowedTypes == null) {
            return null;
        }
        String value = rawWagonInfo.trim();
        if (value.isEmpty()) {
            return null;
        }

        String numberPart;
        String typePart;
        int slashIndex = value.indexOf('/');
        if (slashIndex >= 0) {
            if (value.indexOf('/', slashIndex + 1) >= 0) {
                return null;
            }
            numberPart = value.substring(0, slashIndex);
            typePart = value.substring(slashIndex + 1);
        } else {
            if (value.length() != 9) {
                return null;
            }
            numberPart = value.substring(0, 8);
            typePart = value.substring(8);
        }

        if (numberPart.length() != 8 || typePart.length() != 1) {
            return null;
        }
        for (int i = 0; i < numberPart.length(); i++) {
            char c = numberPart.charAt(i);
            if (c < '0' || c > '9') {
                return null;
            }
        }

        WagonType type = WagonType.fromLetter(typePart, allowedTypes);
        if (type == null) {
            return null;
        }
        return new Wagon(numberPart, type);
    }

    public String getNumber() {
        return number;
    }

    public WagonType getType() {
        return type;
    }

    /**
     * Каноническое представление, принятое контрактом обработчика.
     */
    public String getInfo() {
        return number + "/" + type.getLetter();
    }

    @Override
    public String toString() {
        return getInfo();
    }
}
