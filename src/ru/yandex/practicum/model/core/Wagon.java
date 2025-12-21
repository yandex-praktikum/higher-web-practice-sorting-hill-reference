package ru.yandex.practicum.model.core;

import ru.yandex.practicum.model.types.WagonType;

/**
 * Класс-описание вагона.
 * В нашей модели важно только два параметра:
 * - номер (строка из 8 цифр)
 * - тип вагона (грузовой, пассажирский, пустой, опасный)
 * <p>
 * Форматы входящих строк могут быть разными:
 * "42314281Г"
 * "42314281/Г"
 * <p>
 * Станция исторически использует оба варианта.
 */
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

    /**
     * Универсальный парсер входных строк.
     * Он поддерживает оба "человеческих" формата.
     */
    public static Wagon parse(String rawInfo) {
        if (rawInfo == null || rawInfo.isBlank()) {
            throw new IllegalArgumentException("Пустая строка вагона");
        }

        String info = rawInfo.trim();
        String numberPart;
        char typeChar;

        // Формат №1: "12345678/Г"
        if (info.contains("/")) {
            String[] parts = info.split("/");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Некорректный формат вагона: " + rawInfo);
            }
            numberPart = parts[0];
            typeChar = parts[1].charAt(0);

        } else {
            // Формат №2: "12345678Г"
            typeChar = info.charAt(info.length() - 1);
            numberPart = info.substring(0, info.length() - 1);
        }

        WagonType type = WagonType.fromCode(typeChar);
        return new Wagon(numberPart, type);
    }

    @Override
    public String toString() {
        return number + type.getCode();
    }
}
