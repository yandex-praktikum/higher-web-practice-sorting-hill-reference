package ru.yandex.practicum.sorting.model.core;

import ru.yandex.practicum.sorting.model.types.TrainType;
import ru.yandex.practicum.sorting.model.types.WagonType;

import java.util.ArrayList;
import java.util.List;

public class Train {
    private final String number;
    private Locomotive loco;
    private final List<Wagon> wagons = new ArrayList<>();
    private TrainType type = TrainType.UNDEFINED;

    public Train(String number) {
        this.number = number;
    }

    public String getNumber() {
        return number;
    }

    public TrainType getType() {
        return type;
    }

    public void setLocomotive(Locomotive loco) {
        this.loco = loco;
    }

    public Locomotive getLocomotive() {
        return loco;
    }

    public List<Wagon> getWagons() {
        return wagons;
    }

    public boolean canAddWagon(Wagon wagon) {
        WagonType wType = wagon.getType();
        if (wType == WagonType.EMPTY) return true;
        switch (type) {
            case UNDEFINED:
                return true;
            case PASSENGER:
                return wType == WagonType.PASSENGER;
            case FREIGHT:
                return wType == WagonType.FREIGHT || wType == WagonType.EMPTY;
            case DANGEROUS:
                return wType == WagonType.DANGEROUS || wType == WagonType.EMPTY;
            default:
                return false;
        }
    }

    public void addWagon(Wagon wagon) {
        if (type == TrainType.UNDEFINED && wagon.getType() != WagonType.EMPTY) {
            type = TrainType.fromWagon(wagon.getType());
        }
        wagons.add(wagon);
    }

    public boolean isReadyToSend() {
        return loco != null && !wagons.isEmpty();
    }

    public boolean isFull() {
        return loco != null && wagons.size() >= loco.getMaxWagons();
    }
}
