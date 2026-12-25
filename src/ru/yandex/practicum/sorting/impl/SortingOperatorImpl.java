/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.sorting.model.WagonType;
import ru.yandex.practicum.sorting.station.SortingStation;
import ru.yandex.practicum.sorting.station.StationConfig;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;

/**
 * Обработчик событий для непосредственного оператора сортировочной станции.
 *
 * <p>Граница с внешним миром: любые ошибки и некорректные строки не выходят
 * из методов исключениями, а превращаются в безопасный ответ.</p>
 */
public class SortingOperatorImpl implements SortingHandler {
    private SortingStation station;

    public SortingOperatorImpl() {
        this(StationConfig.defaults());
    }

    public SortingOperatorImpl(int numberOfPaths) {
        this(new StationConfig(numberOfPaths, EnumSet.allOf(WagonType.class)));
    }

    public SortingOperatorImpl(StationConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Конфигурация станции не задана");
        }
        this.station = new SortingStation(config);
    }

    @Override
    public void init(SortingHill sortingHill) {
        if (sortingHill == null) {
            return;
        }
        try {
            station.reconfigure(station.getConfig().withNumberOfPaths(sortingHill.getNumberOfPaths()));
        } catch (RuntimeException ignored) {
            // Инициализация не должна ронять демонстрационный запуск.
        }
    }

    @Override
    public String handleWagon(String wagonInfo) {
        try {
            return station.handleWagon(wagonInfo);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public String handleLocomotive(String locomotive) {
        try {
            return station.handleLocomotive(locomotive);
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public Integer preparePath() {
        try {
            return station.preparePath();
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        try {
            return station.allocatePathForTrain();
        } catch (RuntimeException e) {
            return Collections.emptyMap();
        }
    }

    @Override
    public String sendTrain() {
        try {
            return station.sendTrain();
        } catch (RuntimeException e) {
            return null;
        }
    }

    @Override
    public void startShift() {
        try {
            station.startShift();
        } catch (RuntimeException ignored) {
            // Смена не должна ронять демонстрационный запуск.
        }
    }

    @Override
    public void endShift() {
        try {
            station.endShift();
        } catch (RuntimeException ignored) {
            // Завершение смены не должно ронять демонстрационный запуск.
        }
    }
}
