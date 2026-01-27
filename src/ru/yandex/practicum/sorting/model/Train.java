package ru.yandex.practicum.sorting.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ru.yandex.practicum.sorting.model.WagonType.UNKNOWN;

public class Train {

    private final String number;
    private Locomotive locomotive;
    private WagonType trainType;
    private final List<Wagon> wagons = new ArrayList<>();

    public Train(String number) {
        this.number = number;
        this.trainType = UNKNOWN;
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

    public WagonType getType() {
        return trainType;
    }

    public void setTrainType(WagonType trainType) {
        this.trainType = trainType;
    }

    private void addWagon(Wagon wagon) {
        wagons.add(wagon);
    }
}
