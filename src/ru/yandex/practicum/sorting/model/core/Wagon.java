package ru.yandex.practicum.sorting.model.core;

import ru.yandex.practicum.sorting.model.types.WagonType;

public class Wagon {
    private final String number;
    private final WagonType type;

    public Wagon(String number, WagonType type) {
        this.number = number;
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public WagonType getType() {
        return type;
    }
}
