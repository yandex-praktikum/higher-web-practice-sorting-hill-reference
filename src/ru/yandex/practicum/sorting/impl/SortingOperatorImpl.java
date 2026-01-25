package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.sorting.model.*;

import java.util.*;

import static ru.yandex.practicum.sorting.model.WagonType.UNKNOWN;
import static ru.yandex.practicum.sorting.model.WagonType.WAGON_EMPTY;

/**
 * класс реализует обработчик событий для непосредственного оператора сортировочной станции
 */
public class SortingOperatorImpl implements SortingHandler {


    private boolean isWorking;
    private Map<Integer, Train> paths = new HashMap<>();
    private BufferTrack buffer = new BufferTrack();
    private int trainCounter = 0;

    public int getTotalPaths() {
        return totalPaths;
    }

    public void setTotalPaths(int totalPaths) {
        this.totalPaths = totalPaths;
    }

    private int totalPaths;


    @Override
    public void init(SortingHill sortingHill) {
        this.totalPaths = sortingHill.getNumberOfPaths();
    }

    @Override
    public void startShift() {
        isWorking = true;
        buffer = new BufferTrack();
        paths.clear();
        trainCounter = 0;
        System.out.println("[Operator] startShift(): смена начата");
    }

    @Override
    public void endShift() {
        isWorking = false;
        System.out.println("[Operator] endShift(): смена завершена");
    }

    @Override
    public String handleWagon(String wagonInfo) {
        System.out.println("[Operator] handleWagon(): получен вагон " + wagonInfo);
        if (!isWorking) {
            System.out.println("[Operator] handleWagon(): оператор не работает, вагон в буфер");
            buffer.add(new Wagon(wagonInfo));
            return null;
        }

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
                }
            }
            if (trainCandidate != null) {
                if (trainCandidate.getType().equals(UNKNOWN) && !wagon.getType().equals(WAGON_EMPTY)) {
                    trainCandidate.setTrainType(wagon.getType());
                    System.out.println("[Operator] handleWagon(): определен тип поезда " + trainCandidate.getNumber() + trainCandidate.getType());
                }
                trainCandidate.attachWagon(wagon);
                System.out.println("[Operator] handleWagon(): вагон " + wagonInfo + " добавлен к поезду " + trainCandidate.getNumber());
                return trainCandidate.getNumber() + trainCandidate.getType();
            }
        }

        buffer.add(wagon);
        System.out.println("[Operator] handleWagon(): вагон " + wagonInfo + " помещен в буфер, нет подходящего поезда");
        return null;
    }

    @Override
    public String handleLocomotive(String locomotiveNumber) {
        System.out.println("[Operator] handleLocomotive(): получен локомотив " + locomotiveNumber);
        if (!isWorking) {
            System.out.println("[Operator] handleLocomotive(): оператор не работает");
            return null;
        }

        Train trainCandidate = null;
        for (Train train : paths.values()) {
            if (train == null) continue;
            if (train.getLocomotive() == null) {
                Locomotive loco = new Locomotive(locomotiveNumber);
                train.attachLocomotive(loco);
                trainCandidate = train;
                System.out.println("[Operator] handleLocomotive(): локомотив " + locomotiveNumber + " прикреплен к поезду " + train.getNumber());
                break;
            }
        }
        if (trainCandidate == null) {
            System.out.println("[Operator] handleLocomotive(): нет поезда для локомотива");
        }
        return trainCandidate != null ? trainCandidate.getNumber() : null;
    }

    @Override
    public Integer preparePath() {
        System.out.println("[Operator] preparePath(): подготовка пути");
        if (!isWorking) return null;

        for (int i = 1; i <= totalPaths; i++) {
            if (!paths.containsKey(i)) {
                paths.put(i, null);
                System.out.println("[Operator] preparePath(): путь " + i + " подготовлен");
                return i;
            }
        }
        System.out.println("[Operator] preparePath(): нет свободного пути");
        return null;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        System.out.println("[Operator] allocatePathForTrain(): планирование поезда");
        if (!isWorking) return null;

        for (Integer path : paths.keySet()) {
            if (paths.get(path) == null) {
                String trainNumber = String.format("%04d", ++trainCounter);
                Train train = new Train(trainNumber);
                paths.put(path, train);
                System.out.println("[Operator] allocatePathForTrain(): поезд " + trainNumber + " назначен на путь " + path);
                return Collections.singletonMap(path, trainNumber);
            }
        }
        System.out.println("[Operator] allocatePathForTrain(): нет свободного пути для поезда");
        return null;
    }

    @Override
    public String sendTrain() {
        System.out.println("[Operator] sendTrain(): проверка поездов на отправку");
        if (!isWorking) return null;

        Integer trainPath = null;
        Train trainToSend = null;

        for (Map.Entry<Integer, Train> entry : paths.entrySet()) {
            Train train = entry.getValue();
            if (train == null) continue;

            if (train.getLocomotive() != null && (!train.canAddWagon() || buffer.isEmpty())) {
                trainToSend = train;
                trainPath = entry.getKey();
                break;
            }
        }

        if (trainToSend != null) {
            paths.remove(trainPath);
            System.out.println("[Operator] sendTrain(): поезд " + trainToSend.getNumber() + trainToSend.getType().getCode() + " отправлен с пути " + trainPath);
            return trainToSend.getNumber();
        }

        System.out.println("[Operator] sendTrain(): нет готового поезда для отправки");
        return null;

    }
}
