package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.sorting.model.types.WagonType;

import java.util.HashMap;
import java.util.Map;

public class SortingReporterImpl implements SortingHandler {
    private int trainsSent = 0;
    private final Map<WagonType, Integer> wagonCount = new HashMap<>();
    private int maxBufferSize = 0;
    private int currentBufferSize = 0;

    @Override
    public String handleWagon(String  wagonInfo) {
        String typeCode = wagonInfo.split("/")[1];
        WagonType type = WagonType.fromCode(typeCode);
        wagonCount.put(type, wagonCount.getOrDefault(type, 0) + 1);
        currentBufferSize++;
        if (currentBufferSize > maxBufferSize) maxBufferSize = currentBufferSize;
        return null;
    }

    @Override
    public String handleLocomotive(String locomotive) {
        return null;
    }

    @Override
    public Integer preparePath() {
        return null;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        return null;
    }

    @Override
    public String sendTrain() {
        trainsSent++;
        currentBufferSize = 0;
        return null;
    }

    @Override
    public void startShift() {
        trainsSent = 0;
        wagonCount.clear();
        maxBufferSize = 0;
        currentBufferSize = 0;
    }

    @Override
    public void endShift() {
        System.out.println("=== Отчёт по смене ===");
        System.out.println("Отправлено поездов: " + trainsSent);
        System.out.println("Максимальный размер буфера: " + maxBufferSize);
        wagonCount.forEach((type, count) ->
                System.out.printf("Вагонов типа %s: %d%n", type.getCode(), count));
    }

    public int getWagonCount(WagonType type) {
        return wagonCount.getOrDefault(type, 0);
    }

    public int getMaxBufferSize() {
        return maxBufferSize;
    }

    public int getCurrentBufferSize() {
        return currentBufferSize;
    }

    public int getTrainsSent() {
        return trainsSent;
    }
}
