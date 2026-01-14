package ru.yandex.practicum.sorting.model.core;

public class Locomotive {
    private final String model;
    private final int maxWagons;

    public Locomotive(String model) {
        this.model = model;
        String[] parts = model.split("-");
        this.maxWagons = Integer.parseInt(parts[1]);
    }

    public String getModel() {
        return model;
    }

    public int getMaxWagons() {
        return maxWagons;
    }
}
