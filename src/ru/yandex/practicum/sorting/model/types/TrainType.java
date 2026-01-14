package ru.yandex.practicum.sorting.model.types;

public enum TrainType {
    PASSENGER("Л"),
    FREIGHT("Г"),
    DANGEROUS("О"),
    UNDEFINED("");

    private final String code;

    TrainType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public static TrainType fromWagon(WagonType wagonType) {
        switch (wagonType) {
            case PASSENGER: return PASSENGER;
            case FREIGHT: return FREIGHT;
            case DANGEROUS: return DANGEROUS;
            default: return UNDEFINED;
        }
    }
}
