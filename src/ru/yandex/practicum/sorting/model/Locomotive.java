package ru.yandex.practicum.sorting.model;

public class Locomotive {
    private final String model;
    private final int maxWagons;

    public Locomotive(String model) {
        this.model = model;
        this.maxWagons = parseMaxWagons(model);
    }

    private int parseMaxWagons(String model) {
        String[] parts = model.split("-");
        return Integer.parseInt(parts[1]);
    }

    public int getMaxWagons() {
        return maxWagons;
    }

    public String getModel() {
        return model;
    }
}
