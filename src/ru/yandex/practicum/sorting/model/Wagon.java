package ru.yandex.practicum.sorting.model;

public class Wagon {

    private final String number;
    private final WagonType type;

    public Wagon(String number) {
        if (number == null || number.isBlank()) {
            this.number = "";
            this.type = WagonType.UNKNOWN;
            return;
        }

        if (number.length() < 3) {
            this.number = number;
            this.type = WagonType.UNKNOWN;
            return;
        }

        this.number = number.substring(0, number.length() - 2);
        String typeCode = number.substring(number.length() - 1);
        this.type = WagonType.fromCode(typeCode);
    }

    public String getNumber() {
        return number;
    }

    public WagonType getType() {
        return type;
    }

}
