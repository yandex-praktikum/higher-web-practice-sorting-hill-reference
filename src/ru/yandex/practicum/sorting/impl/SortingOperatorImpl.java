package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.model.core.RailYardModel;
import ru.yandex.practicum.sorting.SortingHandler;

import java.util.Map;

public class SortingOperatorImpl implements SortingHandler {
    private RailYardModel model;

    @Override
    public void init(SortingHill hill) {
        if (hill != null) {
            model = new RailYardModel(hill.getNumberOfPaths());
        }
    }

    @Override
    public String handleWagon(String wagonInfo) {
        try {
            String trainNumber = model.handleWagon(wagonInfo);
            if (trainNumber != null) {
                System.out.printf("Вагон %s присоединён к поезду %s%n", wagonInfo, trainNumber);
            } else {
                System.out.printf("Вагон %s помещён в буфер%n", wagonInfo);
            }
            return trainNumber;
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при обработке вагона: " + e.getMessage());
            return null;
        } catch (RuntimeException e) {
            System.out.println("Ошибка при обработке вагона: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String handleLocomotive(String locomotive) {
        try {
            String trainNumber = model.handleLocomotive(locomotive);
            System.out.printf("Локомотив %s установлен на поезд %s%n", locomotive, trainNumber);
            return trainNumber;
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка при подаче локомотива: " + e.getMessage());
            return null;
        } catch (RuntimeException e) {
            System.out.println("Ошибка при подаче локомотива: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Integer preparePath() {
        try {
            Integer path = model.preparePath();
            System.out.printf("Путь %d подготовлен%n", path);
            return path;
        } catch (RuntimeException e) {
            System.out.println("Ошибка при подготовке пути: " + e.getMessage());
            return null;
        }
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        try {
            Map<Integer, String> allocation = model.allocatePathForTrain();
            allocation.forEach((path, train) ->
                    System.out.printf("Поезду %s назначен путь %d%n", train, path));
            return allocation;
        } catch (RuntimeException e) {
            System.out.println("Ошибка при назначении пути для поезда: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String sendTrain() {
        try {
            String trainNumber = model.sendTrain();
            if (trainNumber != null) {
                System.out.printf("Поезд %s отправлен%n", trainNumber);
            }
            return trainNumber;
        } catch (RuntimeException e) {
            System.out.println("Ошибка при отправке поезда: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void startShift() {
        model.startShift();
    }

    @Override
    public void endShift() {
        model.endShift();
    }
}
