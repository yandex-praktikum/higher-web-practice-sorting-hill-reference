package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * класс реализует отчётный обработчик событий, подсчитывает вагоны, поезда и т.д.
 */
public class SortingReporterImpl implements SortingHandler {
    private final Map<String, Integer> wagonsByType = new HashMap<>();
    private int trainsSent = 0;
    private int curBufferSize = 0;
    private int maxBufferSize = 0;

    @Override
    public void init(SortingHill sortingHill) {
        // не требуется
    }

    @Override
    public String handleWagon(String wagonInfo) {
        if ((wagonInfo != null) && (!wagonInfo.isEmpty())) {
            String type = wagonInfo.substring(wagonInfo.length() - 1);
            wagonsByType.merge(type, 1, Integer::sum);

            curBufferSize++;
            maxBufferSize = Math.max(maxBufferSize, curBufferSize);
        }
        return null;
    }


    @Override
    public String handleLocomotive(String locomotive) {
        if ((locomotive != null) && (!locomotive.isEmpty())) {
            if (curBufferSize > 0) {
                curBufferSize--;
            }
        }
        return null;
    }

    @Override
    public Integer preparePath() {

        return null;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        return Map.of();
    }

    @Override
    public String sendTrain() {
        trainsSent++;
        return null;
    }

    @Override
    public void startShift() {
        wagonsByType.clear();
        trainsSent = 0;
        curBufferSize = 0;
        maxBufferSize = 0;
    }

    @Override
    public void endShift() {
        System.out.println("===== ОТЧЁТ ЗА СМЕНУ =======");
        System.out.println("Вагоны по типам:");
        wagonsByType.forEach((k, v) -> System.out.println(k + ": " + v));
        System.out.println("Отправлено поездов: " + trainsSent);
        System.out.println("Максимальное заполнение буфера: " + maxBufferSize);
    }
}
