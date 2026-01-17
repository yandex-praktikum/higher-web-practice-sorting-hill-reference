package ru.yandex.practicum.sorting.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Train {

    private final String number;
    private Locomotive locomotive;
    private final List<Wagon> wagons = new ArrayList<>();

    public Train(String number) {
        this.number = number;
    }

    public String getNumber() {
        return number;
    }

    public Locomotive getLocomotive() {
        return locomotive;
    }

    public void attachLocomotive(Locomotive locomotive) {
        this.locomotive = locomotive;
    }

    public List<Wagon> getWagons() {
        return Collections.unmodifiableList(wagons);
    }

    public boolean canAddWagon() {
        return locomotive != null && wagons.size() < locomotive.getMaxWagons();
    }

    public boolean attachWagon(Wagon wagon) {
        if (canAddWagon()) {
            addWagon(wagon);
            return true;
        }
        return false;
    }

    private void addWagon(Wagon wagon) {
        wagons.add(wagon);
    }
}
