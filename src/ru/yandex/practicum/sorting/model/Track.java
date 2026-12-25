/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

/**
 * Главный путь станции с явными состояниями: свободен, подготовлен, занят поездом.
 */
public final class Track {
    private final int number;
    private TrackState state = TrackState.FREE;
    private Train train;

    public Track(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Номер пути должен быть положительным");
        }
        this.number = number;
    }

    public int getNumber() {
        return number;
    }

    public TrackState getState() {
        return state;
    }

    public Train getTrain() {
        return train;
    }

    public boolean isFree() {
        return state == TrackState.FREE;
    }

    public boolean isPrepared() {
        return state == TrackState.PREPARED;
    }

    public boolean isOccupied() {
        return state == TrackState.OCCUPIED;
    }

    /**
     * Переводит свободный путь в подготовленный.
     */
    public boolean prepare() {
        if (state != TrackState.FREE) {
            return false;
        }
        state = TrackState.PREPARED;
        return true;
    }

    /**
     * Назначает поезд только на подготовленный путь.
     */
    public boolean assignTrain(Train candidate) {
        if (state != TrackState.PREPARED || candidate == null) {
            return false;
        }
        this.train = candidate;
        this.state = TrackState.OCCUPIED;
        return true;
    }

    /**
     * Освобождает занятый путь и возвращает отправленный с него поезд.
     */
    public Train releaseTrain() {
        if (state != TrackState.OCCUPIED) {
            return null;
        }
        Train released = train;
        train = null;
        state = TrackState.FREE;
        return released;
    }
}
