package ru.yandex.practicum.sorting.model.core;

public class Locomotive {
    private final String model;
    private final int maxWagons;

    private Locomotive(String model, int maxWagons) {
        this.model = model;
        this.maxWagons = maxWagons;
    }

    public static Locomotive parse(String locomotiveInfo) {
        if (locomotiveInfo == null || locomotiveInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("Информация о локомотиве не может быть пустой");
        }

        String[] parts = locomotiveInfo.split("-");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Неверный формат информации о локомотиве. Ожидается: 'модель-количество_вагонов'"
            );
        }

        String model = parts[0].trim();
        String wagonsStr = parts[1].trim();

        if (model.isEmpty()) {
            throw new IllegalArgumentException("Модель локомотива не может быть пустой");
        }

        try {
            int maxWagons = Integer.parseInt(wagonsStr);
            if (maxWagons <= 0) {
                throw new IllegalArgumentException("Количество вагонов должно быть положительным числом");
            }
            return new Locomotive(model, maxWagons);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Некорректное количество вагонов: '" + wagonsStr + "'. Ожидается целое число"
            );
        }
    }

    public String getModel() {
        return model;
    }

    public int getMaxWagons() {
        return maxWagons;
    }
}
