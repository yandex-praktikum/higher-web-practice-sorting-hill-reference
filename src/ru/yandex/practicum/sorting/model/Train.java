/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;

/**
 * Формируемый поезд: сквозной номер, локомотив и упорядоченный состав вагонов.
 *
 * <p>Буква типа в номере не хранится отдельно, а определяется составом:
 * у поезда без вагонов остаётся базовый номер, первый непустой вагон задаёт тип,
 * а состав только из пустых вагонов имеет тип {@code П}.</p>
 */
public final class Train {
    private final int sequence;
    private final String baseNumber;
    private Locomotive locomotive;
    private final LinkedList<Wagon> wagons = new LinkedList<>();

    public Train(int sequence) {
        if (sequence <= 0) {
            throw new IllegalArgumentException("Номер поезда должен быть положительным");
        }
        this.sequence = sequence;
        this.baseNumber = String.format(Locale.ROOT, "%04d", sequence);
    }

    public int getSequence() {
        return sequence;
    }

    public String getBaseNumber() {
        return baseNumber;
    }

    public Locomotive getLocomotive() {
        return locomotive;
    }

    public boolean hasLocomotive() {
        return locomotive != null;
    }

    /**
     * Прикрепляет локомотив к пустому поезду. Повторное прикрепление отклоняется.
     */
    public boolean attachLocomotive(Locomotive candidate) {
        if (candidate == null || locomotive != null || !wagons.isEmpty()) {
            return false;
        }
        this.locomotive = candidate;
        return true;
    }

    /**
     * Тип поезда по составу или {@code null}, пока в поезде нет вагонов.
     */
    public WagonType getType() {
        if (wagons.isEmpty()) {
            return null;
        }
        for (Wagon wagon : wagons) {
            if (wagon.getType() != WagonType.EMPTY) {
                return wagon.getType();
            }
        }
        return WagonType.EMPTY;
    }

    /**
     * Полный номер поезда: базовый номер и буква типа, если состав уже определён.
     */
    public String getNumber() {
        WagonType type = getType();
        if (type == null) {
            return baseNumber;
        }
        return baseNumber + type.getLetter();
    }

    public boolean isFull() {
        return locomotive != null && wagons.size() >= locomotive.getCapacity();
    }

    /**
     * Проверяет, можно ли принять вагон: локомотив есть, место не исчерпано, типы совместимы.
     */
    public boolean canAccept(Wagon wagon) {
        if (wagon == null || locomotive == null || isFull()) {
            return false;
        }
        WagonType currentType = getType();
        if (currentType == null) {
            return true;
        }
        WagonType incomingType = wagon.getType();
        switch (currentType) {
            case PASSENGER:
                return incomingType == WagonType.PASSENGER;
            case CARGO:
                return incomingType == WagonType.CARGO || incomingType == WagonType.EMPTY;
            case DANGEROUS:
                return incomingType == WagonType.DANGEROUS || incomingType == WagonType.EMPTY;
            case EMPTY:
                // Пустые вагоны нейтральны: их можно дополнить грузовыми или опасными,
                // но пассажирский состав из пустых вагонов не формируется.
                return incomingType != WagonType.PASSENGER;
            default:
                return false;
        }
    }

    /**
     * Добавляет вагон в конец состава, если он совместим с поездом.
     */
    public boolean attachWagon(Wagon wagon) {
        if (!canAccept(wagon)) {
            return false;
        }
        wagons.addLast(wagon);
        return true;
    }

    /**
     * Поезд готов к явной отправке, когда в нём есть локомотив и хотя бы один вагон.
     */
    public boolean isReadyForDispatch() {
        return locomotive != null && !wagons.isEmpty();
    }

    public int getWagonCount() {
        return wagons.size();
    }

    /**
     * Снимок состава в порядке прицепки.
     */
    public List<Wagon> getWagons() {
        return Collections.unmodifiableList(new ArrayList<>(wagons));
    }

    @Override
    public String toString() {
        return getNumber();
    }
}
