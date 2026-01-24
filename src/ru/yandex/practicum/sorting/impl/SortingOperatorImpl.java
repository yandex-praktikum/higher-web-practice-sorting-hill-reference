package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;

import java.util.*;

/**
 * класс реализует обработчик событий для непосредственного оператора сортировочной станции
 */
public class SortingOperatorImpl implements SortingHandler {
    private SortingHill sortingHill;
    private final Map<Integer, Train> paths = new HashMap<>();
    private final Queue<String> wagonBuffer = new LinkedList<>();
    private int trainCounter = 0;

    private static class Train {
        String number;
        String type;
        String locomotive;
        int maxWagons;
        List<String> wagons = new ArrayList<>();
    }

    @Override
    public void init(SortingHill sortingHill) {
        this.sortingHill = sortingHill;
    }

    private String getWagonType(String wagonInfo) {
        return wagonInfo.substring(wagonInfo.length() - 1);
    }

    private boolean canAttach(Train train, String wagonType) {
        if (wagonType.equals("П")) {
            return true;
        }

        if (train.type == null) {
            return true;
        }

        if (train.type.equals("Л")) {
            return wagonType.equals("Л");
        }

        return train.type.equals(wagonType);
    }

    @Override
    public String handleWagon(String wagonInfo) {
        String wagonType = wagonInfo.substring(wagonInfo.length() - 1);

        for (Train train : paths.values()) {
            if (train.number == null) continue;
            if (train.locomotive == null) continue;
            if (train.wagons.size() >= train.maxWagons) continue;
            if (!canAttach(train, wagonType)) continue;
            if (train.type == null && !wagonType.equals("П")) {
                train.type = wagonType;
            }
            train.wagons.add(wagonInfo);
            return train.number;
        }

        wagonBuffer.add(wagonInfo);
        return null;
    }


    @Override
    public String handleLocomotive(String locomotive) {
        for (Train train : paths.values()) {
            if (train.number != null && train.locomotive == null) {
                train.locomotive = locomotive;
                train.maxWagons = Integer.parseInt(locomotive.split("-")[1]);
                return train.number;
            }
        }
        return null;
    }

    @Override
    public Integer preparePath() {
        int numberOfPaths = sortingHill.getNumberOfPaths();
        for (int i = 1; i <= numberOfPaths; i++) {
            if (!paths.containsKey(i)) {
                paths.put(i, new Train());
                return i;
            }
        }
        return null;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        for (Map.Entry<Integer, Train> entry : paths.entrySet()) {
            Train train = entry.getValue();
            if (train.number == null) {
                train.number = String.format("%04d", ++trainCounter);
                return Map.of(entry.getKey(), train.number);
            }
        }
        return Map.of();
    }

    @Override
    public String sendTrain() {
        for (Iterator<Map.Entry<Integer, Train>> it = paths.entrySet().iterator(); it.hasNext(); ) {

            Map.Entry<Integer, Train> entry = it.next();
            Train train = entry.getValue();

            if (train.number == null) continue;
            if (train.locomotive == null) continue;
            if (train.wagons.isEmpty()) continue;

            if (train.wagons.size() == train.maxWagons) {
                it.remove();
                return train.number;
            }
        }
        return null;
    }


    @Override
    public void startShift() {
        paths.clear();
        wagonBuffer.clear();
        trainCounter = 0;
    }

    @Override
    public void endShift() {
        // оператор не формирует отчёт
    }
}
