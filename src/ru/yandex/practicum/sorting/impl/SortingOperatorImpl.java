package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;

import java.util.*;

/**
 * класс реализует обработчик событий для непосредственного оператора сортировочной станции
 */
public class SortingOperatorImpl implements SortingHandler {

    private boolean isWorking;
    private Map<Integer, String> paths = new HashMap<>();
    private int totalPaths;
    private Map<String, List<String>> trains = new HashMap<>();
    private Queue<String> buffer = new LinkedList<>();
    private int trainCounter = 0;

    @Override
    public void init(SortingHill sortingHill) {
        this.totalPaths = sortingHill.getNumberOfPaths();
    }

    @Override
    public String handleWagon(String wagonInfo) {

        return null;
    }

    @Override
    public String handleLocomotive(String locomotive) {

        return null;
    }

    @Override
    public Integer preparePath() {
        Integer preparePath = null;
        for (int i = 1; i <= totalPaths; i++) {
            if (!paths.containsKey(i)) {
                preparePath = i;
                break;
            }
        }
        if (preparePath != null) {
            paths.put(preparePath, null);
            return preparePath;
        } else {
            System.out.println("Нет свободных путей");
        }
        return preparePath;

    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {

        return null;
    }

    @Override
    public String sendTrain() {

        return null;
    }

    @Override
    public void startShift() {
        this.isWorking = true;
        System.out.println("Начало смены");

    }

    @Override
    public void endShift() {
        System.out.println("Конец смены");
        this.isWorking = false;
    }
}
