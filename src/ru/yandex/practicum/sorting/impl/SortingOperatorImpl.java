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

    @Override
    public void init(SortingHill sortingHill) {
        this.sortingHill = sortingHill;
    }



    private boolean canAttach(Train train, WagonType wagonType) {
        if (wagonType == WagonType.П) {
            return true;
        }

        if (train.wagonType == null) {
            return true;
        }

        if (train.wagonType == WagonType.Л) {
            return wagonType == WagonType.Л;
        }

        return train.wagonType == wagonType;
    }

    @Override
    public String handleWagon(String wagonInfo) {
        if ((wagonInfo != null) && (!wagonInfo.isEmpty())) {
            String wagonTypeString = wagonInfo.substring(wagonInfo.length() - 1);
            WagonType wagonType = WagonType.valueOf(wagonTypeString);
            for (Train train : paths.values()) {
                if (train.number == null) continue;
                if (train.locomotive == null) continue;
                if (train.wagons.size() >= train.maxWagons) continue;
                if (!canAttach(train, wagonType)) continue;
                if (train.wagonType == null && wagonType != WagonType.П) {
                    train.wagonType = wagonType;
                }
                train.wagons.add(wagonInfo);
                return train.number;
            }

            wagonBuffer.add(wagonInfo);
        }
        return null;
    }


    @Override
    public String handleLocomotive(String locomotive) {
        if ((locomotive != null) && (!locomotive.isEmpty())) {
            for (Train train : paths.values()) {
                if (train.number != null && train.locomotive == null) {
                    train.locomotive = locomotive;
                    train.maxWagons = Integer.parseInt(locomotive.split("-")[1]);
                    return train.number;
                }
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
