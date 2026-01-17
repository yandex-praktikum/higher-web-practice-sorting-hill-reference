package ru.yandex.practicum.sorting.model;

public class Track {

    private final int id;
    private Train train;

    public Track(int id) {
        this.id = id;
    }

    public boolean isFree() {
        return train == null;
    }

    public void assignTrain(Train train) {
        this.train = train;
    }

    public Train getTrain() {
        return train;
    }

    public void clear() {
        train = null;
    }

    public int getId() {
        return id;
    }
}
