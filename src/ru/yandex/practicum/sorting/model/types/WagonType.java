package ru.yandex.practicum.sorting.model.types;

public enum WagonType {
    PASSENGER("Л"),
    FREIGHT("Г"),
    DANGEROUS("О"),
    EMPTY("П");

    private final String code;

    WagonType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static WagonType fromCode(String code) {
        for (WagonType type : values()) {
            if (type.code.equals(code)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Неизвестный тип вагона: " + code);
    }
}