/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.station;

import ru.yandex.practicum.sorting.model.Locomotive;
import ru.yandex.practicum.sorting.model.Track;
import ru.yandex.practicum.sorting.model.TrackState;
import ru.yandex.practicum.sorting.model.Train;
import ru.yandex.practicum.sorting.model.Wagon;
import ru.yandex.practicum.sorting.model.WagonType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;

/**
 * Доменная модель сортировочной станции. Не зависит от {@code SortingHill}
 * и не читает консоль; настройки приходят через {@link StationConfig}.
 *
 * <p>Главные пути хранятся в {@link HashMap} (номер пути -> {@link Track}),
 * допустимые типы — в {@link java.util.Set} из конфигурации, состав поезда —
 * в {@link LinkedList}, вагоны кольцевого пути — в очереди {@link LinkedList},
 * счётчики пропущенных вагонов — в {@link EnumMap}.</p>
 */
public class SortingStation {
    private final Map<Integer, Track> tracks = new HashMap<>();
    private final Map<Integer, Train> trains = new LinkedHashMap<>();
    private final LinkedList<Wagon> ringPath = new LinkedList<>();
    private final EnumMap<WagonType, Integer> missedWagons = new EnumMap<>(WagonType.class);

    private StationConfig config;
    private int nextTrainSequence;
    private int dispatchedTrains;
    private int maxBufferFill;
    private boolean shiftEnded;

    public SortingStation() {
        this(StationConfig.defaults());
    }

    public SortingStation(StationConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Конфигурация станции не задана");
        }
        this.config = config;
        resetState();
    }

    /**
     * Меняет настройки и сбрасывает состояние, как при новом запуске.
     */
    public void reconfigure(StationConfig newConfig) {
        if (newConfig == null) {
            throw new IllegalArgumentException("Конфигурация станции не задана");
        }
        this.config = newConfig;
        resetState();
    }

    public void setNumberOfPaths(int numberOfPaths) {
        reconfigure(config.withNumberOfPaths(numberOfPaths));
    }

    private void resetState() {
        tracks.clear();
        for (int path = 1; path <= config.getNumberOfPaths(); path++) {
            tracks.put(path, new Track(path));
        }
        trains.clear();
        ringPath.clear();
        missedWagons.clear();
        for (WagonType type : WagonType.values()) {
            missedWagons.put(type, 0);
        }
        nextTrainSequence = 1;
        dispatchedTrains = 0;
        maxBufferFill = 0;
        shiftEnded = false;
    }

    public StationConfig getConfig() {
        return config;
    }

    public int getBufferSize() {
        return ringPath.size();
    }

    public boolean isShiftEnded() {
        return shiftEnded;
    }

    /**
     * Начинает новую смену: очищает пути, поезда, кольцевой путь и показатели.
     */
    public void startShift() {
        resetState();
    }

    /**
     * Завершает смену. Незавершённые поезда не отправляются автоматически,
     * а последующие события игнорируются до нового {@link #startShift()}.
     */
    public void endShift() {
        shiftEnded = true;
    }

    /**
     * Подбирает первый по номеру поезд, готовый принять вагон.
     */
    private Train findTrainFor(Wagon wagon) {
        for (Train train : trains.values()) {
            if (train.canAccept(wagon)) {
                return train;
            }
        }
        return null;
    }

    /**
     * Обрабатывает один вагон.
     *
     * @return полный номер поезда, в который встал вагон, или {@code null},
     *         если вагон отправлен на кольцевой путь либо строка некорректна
     */
    public String handleWagon(String wagonInfo) {
        if (shiftEnded) {
            return null;
        }
        Wagon wagon = Wagon.parse(wagonInfo, config.getAllowedWagonTypes());
        if (wagon == null) {
            return null;
        }

        Train target = findTrainFor(wagon);
        if (target != null && target.attachWagon(wagon)) {
            return target.getNumber();
        }

        ringPath.addLast(wagon);
        WagonType type = wagon.getType();
        missedWagons.put(type, missedWagons.get(type) + 1);
        maxBufferFill = Math.max(maxBufferFill, ringPath.size());
        return null;
    }

    /**
     * Назначает локомотив первому по номеру поезду без локомотива и загружает
     * в образовавшиеся места подходящие вагоны с кольцевого пути.
     *
     * @return полный номер поезда, получившего локомотив, или {@code null},
     *         если подходящего поезда нет либо строка некорректна
     */
    public String handleLocomotive(String locomotiveInfo) {
        if (shiftEnded) {
            return null;
        }
        Locomotive locomotive = Locomotive.parse(locomotiveInfo);
        if (locomotive == null) {
            return null;
        }

        Train target = null;
        for (Train train : trains.values()) {
            if (!train.hasLocomotive()) {
                target = train;
                break;
            }
        }
        if (target == null || !target.attachLocomotive(locomotive)) {
            return null;
        }

        drainRingBuffer();
        return target.getNumber();
    }

    /**
     * Разбирает кольцевой путь: для каждого поезда в порядке номера забирает
     * совместимые вагоны в порядке их поступления, пока есть место.
     */
    private void drainRingBuffer() {
        boolean moved = true;
        while (moved) {
            moved = false;
            for (Train train : trains.values()) {
                if (!train.hasLocomotive() || train.isFull()) {
                    continue;
                }
                Iterator<Wagon> iterator = ringPath.iterator();
                while (iterator.hasNext() && !train.isFull()) {
                    Wagon wagon = iterator.next();
                    if (train.canAccept(wagon) && train.attachWagon(wagon)) {
                        iterator.remove();
                        moved = true;
                    }
                }
            }
        }
    }

    /**
     * Готовит первый свободный главный путь.
     *
     * @return номер пути или {@code null}, если свободных путей нет
     */
    public Integer preparePath() {
        if (shiftEnded) {
            return null;
        }
        for (int path = 1; path <= config.getNumberOfPaths(); path++) {
            Track track = tracks.get(path);
            if (track.prepare()) {
                return path;
            }
        }
        return null;
    }

    /**
     * Назначает очередной поезд на первый подготовленный путь.
     *
     * @return неизменяемая пара «номер пути -> базовый номер поезда»
     *         или пустая карта, если подготовленных путей нет
     */
    public Map<Integer, String> allocatePathForTrain() {
        if (shiftEnded) {
            return Collections.emptyMap();
        }
        Track selected = null;
        for (int path = 1; path <= config.getNumberOfPaths(); path++) {
            Track track = tracks.get(path);
            if (track.isPrepared()) {
                selected = track;
                break;
            }
        }
        if (selected == null) {
            return Collections.emptyMap();
        }

        Train train = new Train(nextTrainSequence);
        if (!selected.assignTrain(train)) {
            return Collections.emptyMap();
        }
        nextTrainSequence++;
        trains.put(train.getSequence(), train);
        return Collections.singletonMap(selected.getNumber(), train.getNumber());
    }

    /**
     * Отправляет готовый поезд и освобождает его путь.
     * Первым выбирается заполненный поезд с наименьшим номером;
     * если заполненных нет — первый по номеру поезд с локомотивом и хотя бы одним вагоном.
     *
     * @return полный номер отправленного поезда или {@code null}, если готовых нет
     */
    public String sendTrain() {
        if (shiftEnded) {
            return null;
        }
        Train ready = null;
        for (Train train : trains.values()) {
            if (train.isFull() && train.isReadyForDispatch()) {
                ready = train;
                break;
            }
        }
        if (ready == null) {
            for (Train train : trains.values()) {
                if (train.isReadyForDispatch()) {
                    ready = train;
                    break;
                }
            }
        }
        if (ready == null) {
            return null;
        }

        Track home = null;
        for (Track track : tracks.values()) {
            if (track.getState() == TrackState.OCCUPIED && track.getTrain() == ready) {
                home = track;
                break;
            }
        }
        if (home == null) {
            return null;
        }

        home.releaseTrain();
        trains.remove(ready.getSequence());
        dispatchedTrains++;
        return ready.getNumber();
    }

    /**
     * Текущий снимок показателей смены.
     */
    public ShiftReport getReport() {
        return new ShiftReport(missedWagons, dispatchedTrains, maxBufferFill);
    }
}
