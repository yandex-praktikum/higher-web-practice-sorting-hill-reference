/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.sorting.model.WagonType;
import ru.yandex.practicum.sorting.station.ShiftReport;
import ru.yandex.practicum.sorting.station.SortingStation;
import ru.yandex.practicum.sorting.station.StationConfig;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;

/**
 * Отчётный обработчик событий.
 *
 * <p>Держит собственную теневую модель станции и повторяет в ней все события,
 * поэтому отчёт не зависит от экземпляра оператора и общего статического состояния.
 * Жизненный цикл и настройки должны совпадать с оператором: оба получают один
 * {@code SortingHill} в {@link #init(SortingHill)} и оба сбрасываются {@link #startShift()}.</p>
 */
public class SortingReporterImpl implements SortingHandler {
    private final SortingStation station;
    private ShiftReport finalReport;

    public SortingReporterImpl() {
        this(StationConfig.defaults());
    }

    public SortingReporterImpl(int numberOfPaths) {
        this(new StationConfig(numberOfPaths, EnumSet.allOf(WagonType.class)));
    }

    public SortingReporterImpl(StationConfig config) {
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
            finalReport = null;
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
            finalReport = null;
        } catch (RuntimeException ignored) {
            // Смена не должна ронять демонстрационный запуск.
        }
    }

    @Override
    public void endShift() {
        try {
            station.endShift();
            finalReport = station.getReport();
        } catch (RuntimeException ignored) {
            // Завершение смены не должно ронять демонстрационный запуск.
        }
    }

    /**
     * Текущий отчёт, а после {@link #endShift()} — зафиксированный на конец смены снимок.
     */
    public ShiftReport getReport() {
        try {
            return finalReport != null ? finalReport : station.getReport();
        } catch (RuntimeException e) {
            return new ShiftReport(Collections.emptyMap(), 0, 0);
        }
    }

    public Map<WagonType, Integer> getMissedWagonsByType() {
        return getReport().getMissedWagonsByType();
    }

    public int getDispatchedTrainsCount() {
        return getReport().getDispatchedTrains();
    }

    public int getMaxBufferFill() {
        return getReport().getMaxBufferFill();
    }

    /**
     * Отчёт только цифрами: Л Г О П, отправленные поезда, максимальное заполнение буфера.
     */
    public String getNumericReport() {
        return getReport().toNumericString();
    }

    public int getBufferSize() {
        try {
            return station.getBufferSize();
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
