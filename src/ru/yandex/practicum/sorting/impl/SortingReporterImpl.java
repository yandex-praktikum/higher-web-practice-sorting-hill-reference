package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.sorting.model.*;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import static ru.yandex.practicum.sorting.model.WagonType.UNKNOWN;
import static ru.yandex.practicum.sorting.model.WagonType.WAGON_EMPTY;

/**
 * класс реализует отчётный обработчик событий, подсчитывает вагоны, поезда и т.д.
 */
public class SortingReporterImpl implements SortingHandler {
    private boolean isWorking;

    private Map<Integer, Train> paths = new HashMap<>();
    private BufferTrack buffer = new BufferTrack();
    private int trainCounter = 0;
    private int totalPaths;

    private int sentTrains = 0;
    private Map<WagonType, Integer> missedWagons = new HashMap<>();
    private int maxBufferSize = 0;

    @Override
    public void init(SortingHill sortingHill) {
        this.totalPaths = sortingHill.getNumberOfPaths();
        for (WagonType type : WagonType.values()) {
            missedWagons.put(type, 0);
        }
    }

    @Override
    public void startShift() {
        isWorking = true;
        buffer = new BufferTrack();
        paths.clear();
        trainCounter = 0;
        sentTrains = 0;
        maxBufferSize = 0;
        for (WagonType type : WagonType.values()) {
            missedWagons.put(type, 0);
        }
        System.out.println("[Reporter] startShift(): смена начата");
    }

    @Override
    public void endShift() {
        isWorking = false;
        System.out.println("[Reporter] endShift(): смена завершена");
        System.out.println("[Reporter] Отчет по смене:");
        System.out.println("  Пропущенные вагоны:");
        for (WagonType type : WagonType.values()) {
            System.out.println("    " + type + ": " + missedWagons.get(type));
        }
        System.out.println("  Отправлено поездов (готовых к отправке): " + sentTrains);
        System.out.println("  Максимальное заполнение буфера: " + maxBufferSize);
    }

    @Override
    public String handleWagon(String wagonInfo) {
        if (!isWorking) return null;

        Wagon wagon = new Wagon(wagonInfo);
        Train trainCandidate = null;

        for (Train train : paths.values()) {
            if (train == null) continue;
            if (train.canAddWagon()) {
                WagonType trainType = train.getType();
                switch (trainType) {
                    case WAGON_GRUZ_OPASN:
                    case WAGON_GRUZ:
                        if (wagon.getType().equals(trainType) || wagon.getType().equals(WAGON_EMPTY)) {
                            trainCandidate = train;
                        }
                        break;
                    case WAGON_PASS:
                        if (wagon.getType().equals(trainType)) {
                            trainCandidate = train;
                        }
                        break;
                    default:
                        trainCandidate = train;
                        break;
                }
            }
            if (trainCandidate != null) break;
        }

        if (trainCandidate == null) {
            buffer.add(wagon);
            missedWagons.put(wagon.getType(), missedWagons.get(wagon.getType()) + 1);
            if (buffer.size() > maxBufferSize) {
                maxBufferSize = buffer.size();
            }
        } else {
            if (trainCandidate.getType() == UNKNOWN && wagon.getType() != WAGON_EMPTY) {
                trainCandidate.setTrainType(wagon.getType());
            }
            trainCandidate.attachWagon(wagon);
        }

        return null;
    }

    @Override
    public String handleLocomotive(String locomotiveNumber) {
        if (!isWorking) return null;

        for (Train train : paths.values()) {
            if (train == null) continue;
            if (train.getLocomotive() == null) {
                train.attachLocomotive(new Locomotive(locomotiveNumber));
                break;
            }
        }

        return null;
    }

    @Override
    public Integer preparePath() {
        if (!isWorking) return null;

        for (int i = 1; i <= totalPaths; i++) {
            if (!paths.containsKey(i)) {
                paths.put(i, null);
                return i;
            }
        }
        return null;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        if (!isWorking) return null;

        for (Integer path : paths.keySet()) {
            if (paths.get(path) == null) {
                String trainNumber = String.format("%04d", ++trainCounter);
                Train train = new Train(trainNumber);
                paths.put(path, train);
                Map<Integer, String> result = new HashMap<>();
                result.put(path, trainNumber);
                return result;
            }
        }
        return null;
    }

    @Override
    public String sendTrain() {
        if (!isWorking) return null;

        for (Train train : paths.values()) {
            if (train == null) continue;
            if (train.getLocomotive() != null && (!train.canAddWagon() || buffer.isEmpty())) {
                sentTrains++;
            }
        }

        return null;
    }
}
