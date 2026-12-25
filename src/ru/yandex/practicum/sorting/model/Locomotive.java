/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import java.util.regex.Pattern;

/**
 * Локомотив: модель и максимальное число вагонов, которое он может перемещать.
 */
public final class Locomotive {
    private static final Pattern MODEL_PATTERN = Pattern.compile("[^\\s-]+(?:-[^\\s-]+)*");

    private final String model;
    private final int capacity;

    private Locomotive(String model, int capacity) {
        this.model = model;
        this.capacity = capacity;
    }

    /**
     * Разбирает строку {@code МОДЕЛЬ-ЧислоВагоновМакс}.
     * Вместимость берётся после последнего дефиса, поэтому в названии модели дефисы допустимы.
     *
     * @return локомотив или {@code null}, если строка некорректна
     */
    public static Locomotive parse(String rawLocomotive) {
        if (rawLocomotive == null) {
            return null;
        }
        String value = rawLocomotive.trim();
        int lastDash = value.lastIndexOf('-');
        if (lastDash <= 0 || lastDash == value.length() - 1) {
            return null;
        }

        String model = value.substring(0, lastDash);
        String capacityPart = value.substring(lastDash + 1);
        if (!MODEL_PATTERN.matcher(model).matches()) {
            return null;
        }
        for (int i = 0; i < capacityPart.length(); i++) {
            char c = capacityPart.charAt(i);
            if (c < '0' || c > '9') {
                return null;
            }
        }

        try {
            int capacity = Integer.parseInt(capacityPart);
            if (capacity <= 0) {
                return null;
            }
            return new Locomotive(model, capacity);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public String getModel() {
        return model;
    }

    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return model + "-" + capacity;
    }
}
