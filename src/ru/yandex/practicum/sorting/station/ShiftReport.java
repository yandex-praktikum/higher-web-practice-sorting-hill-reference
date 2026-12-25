/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import ru.yandex.practicum.sorting.model.WagonType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/**
 * Неизменяемый отчёт о работе станции за смену.
 *
 * <p>Пропущенным считается корректный вагон, который не удалось сразу поставить
 * в подходящий поезд и который был отправлен на кольцевой путь.</p>
 */
public final class ShiftReport {
    private final Map<WagonType, Integer> missedWagonsByType;
    private final int dispatchedTrains;
    private final int maxBufferFill;

    public ShiftReport(Map<WagonType, Integer> missedWagonsByType, int dispatchedTrains, int maxBufferFill) {
        if (dispatchedTrains < 0 || maxBufferFill < 0) {
            throw new IllegalArgumentException("Показатели отчёта не могут быть отрицательными");
        }
        EnumMap<WagonType, Integer> copy = new EnumMap<>(WagonType.class);
        for (WagonType type : WagonType.values()) {
            Integer count = missedWagonsByType == null ? null : missedWagonsByType.get(type);
            if (count == null) {
                copy.put(type, 0);
            } else {
                if (count < 0) {
                    throw new IllegalArgumentException("Количество пропущенных вагонов не может быть отрицательным");
                }
                copy.put(type, count);
            }
        }
        this.missedWagonsByType = Collections.unmodifiableMap(copy);
        this.dispatchedTrains = dispatchedTrains;
        this.maxBufferFill = maxBufferFill;
    }

    public Map<WagonType, Integer> getMissedWagonsByType() {
        return missedWagonsByType;
    }

    public int getMissedWagons(WagonType type) {
        if (type == null) {
            return 0;
        }
        Integer count = missedWagonsByType.get(type);
        return count == null ? 0 : count;
    }

    public int getTotalMissedWagons() {
        int total = 0;
        for (Integer count : missedWagonsByType.values()) {
            total += count;
        }
        return total;
    }

    public int getDispatchedTrains() {
        return dispatchedTrains;
    }

    public int getMaxBufferFill() {
        return maxBufferFill;
    }

    /**
     * Числовая строка отчёта без подписей: пропущенные вагоны типов Л, Г, О, П,
     * затем число отправленных поездов и максимальное заполнение кольцевого пути.
     */
    public String toNumericString() {
        StringBuilder result = new StringBuilder();
        for (WagonType type : WagonType.values()) {
            result.append(missedWagonsByType.get(type)).append(' ');
        }
        result.append(dispatchedTrains).append(' ').append(maxBufferFill);
        return result.toString();
    }

    @Override
    public String toString() {
        return toNumericString();
    }
}
