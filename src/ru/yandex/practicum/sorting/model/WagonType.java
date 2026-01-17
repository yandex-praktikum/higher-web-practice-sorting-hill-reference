package ru.yandex.practicum.sorting.model;

public enum WagonType {
    PASSENGER("Л"),      // пассажирский вагон
    CARGO("Г"),          // грузовой вагон
    DANGEROUS("О"),      // вагон с опасным грузом
    EMPTY("П"),          // пустой вагон
    UNKNOWN("?");        // неизвестный тип вагона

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
