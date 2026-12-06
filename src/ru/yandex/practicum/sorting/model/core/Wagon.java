package ru.yandex.practicum.sorting.model.core;

import ru.yandex.practicum.sorting.model.types.WagonType;

public class Wagon {
    private final String number;
    private final WagonType type;

    private Wagon(String number, WagonType type) {
        this.number = number;
        this.type = type;
    }

    public static Wagon parse(String number, String typeCode) {
        if (number == null || number.trim().isEmpty()) {
            throw new IllegalArgumentException("Номер вагона не может быть пустым");
        }

        if (typeCode == null || typeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип вагона не может быть пустым");
        }

        try {
            WagonType type = WagonType.fromCode(typeCode.trim());
            return new Wagon(number.trim(), type);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестный тип вагона: " + typeCode);
        }
    }

    public String getNumber() {
        return number;
    }

    public WagonType getType() {
        return type;
    }
}
