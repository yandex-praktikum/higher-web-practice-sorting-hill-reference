package ru.yandex.practicum.model.core;

/**
 * Локомотив.
 * <p>
 * Модель локомотива содержит:
 * - строковое имя модели (например "ЭВЛ", "ДЛ", "ТДЛ")
 * - максимальное количество вагонов, которое он способен тянуть
 * <p>
 * Входные данные приходят в формате:
 * ЭВЛ-16
 * ДЛ-24
 * ЭВЛС-32
 * <p>
 * Где второе число - максимальная длина состава.
 */
public record Locomotive(String model, int maxWagons) {

    public Locomotive {
        if (maxWagons <= 0) {
            throw new IllegalArgumentException("Количество вагонов должно быть > 0");
        }
    }

    /**
     * Парсит строку формата "XXX-Число".
     */
    public static Locomotive parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Пустая строка локомотива");
        }

        String[] parts = raw.trim().split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Некорректный формат локомотива: " + raw);
        }

        String model = parts[0];
        int max;

        try {
            max = Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректное количество вагонов у локомотива: " + raw,
                    e
            );
        }

        return new Locomotive(model, max);
    }

    @Override
    public String toString() {
        return model + "-" + maxWagons;
    }
}
