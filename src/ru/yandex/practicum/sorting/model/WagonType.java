package ru.yandex.practicum.sorting.model;

public enum WagonType {
    WAGON_PASS("Л"),
    WAGON_GRUZ("Г"),
    WAGON_GRUZ_OPASN("О"),
    WAGON_EMPTY("П"),
    UNKNOWN("?");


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
        return UNKNOWN;
    }
}
