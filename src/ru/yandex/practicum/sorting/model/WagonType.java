/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import java.util.Set;

/**
 * Тип вагона и буква, которой он обозначается в сообщениях станции.
 */
public enum WagonType {
    PASSENGER("Л"),
    CARGO("Г"),
    DANGEROUS("О"),
    EMPTY("П");

    private final String letter;

    WagonType(String letter) {
        this.letter = letter;
    }

    public String getLetter() {
        return letter;
    }

    /**
     * Возвращает тип по букве только в том случае, если он входит в разрешённое множество.
     */
    public static WagonType fromLetter(String letter, Set<WagonType> allowedTypes) {
        if (letter == null || allowedTypes == null) {
            return null;
        }
        for (WagonType type : values()) {
            if (type.letter.equals(letter)) {
                if (allowedTypes.contains(type)) {
                    return type;
                }
                return null;
            }
        }
        return null;
    }
}
