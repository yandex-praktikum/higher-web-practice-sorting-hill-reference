package ru.yandex.practicum.sorting.model;

public class Locomotive {
    private final String model;
    private final int maxWagons;

    public Locomotive(String model) {
        this.model = model;
        this.maxWagons = parseMaxWagons(model);
    }

    private int parseMaxWagons(String model) {

        if (model == null || model.isBlank()) {
            return 0;
        }

        String[] parts = model.split("-");

        if (parts.length < 2) {
            return 0;
        }

        try {
            return Integer.parseInt(parts[1]);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public int getMaxWagons() {
        return maxWagons;
    }

    public String getModel() {
        return model;
    }
}
