package ru.yandex.practicum.sorting;

import ru.yandex.practicum.SortingHill;

import java.util.Map;

public interface SortingHandler {
    default void init(SortingHill sortingHill) {
        throw new UnsupportedOperationException();
    }

    String handleWagon(String wagonInfo);

    String handleLocomotive(String locomotive);

    Integer preparePath();

    Map<Integer, String> allocatePathForTrain();

    String sendTrain();

    void startShift();

    void endShift();

}
