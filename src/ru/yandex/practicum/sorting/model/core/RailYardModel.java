package ru.yandex.practicum.sorting.model.core;

import java.util.*;

public class RailYardModel {
    private final int numberOfPaths;
    private final Map<Integer, Train> assignedPaths = new HashMap<>();
    private final Queue<Wagon> buffer = new LinkedList<>();
    private long trainCounter = 0;
    private int maxBufferSize = 0;

    public RailYardModel(int numberOfPaths) {
        if (numberOfPaths <= 0) {
            throw new IllegalArgumentException("Количество путей должно быть положительным числом");
        }
        this.numberOfPaths = numberOfPaths;
    }

    public void startShift() {
        buffer.clear();
        assignedPaths.clear();
        trainCounter = 0;
        maxBufferSize = 0;
        System.out.println("Начало смены");
    }

    public void endShift() {
        System.out.println("Конец смены");
        System.out.println("Максимальный размер буфера: " + maxBufferSize);
        System.out.println("Осталось вагонов в буфере: " + buffer.size());
    }

    public Integer preparePath() {
        for (int p = 1; p <= numberOfPaths; p++) {
            if (!assignedPaths.containsKey(p)) {
                assignedPaths.put(p, null);
                return p;
            }
        }
        throw new RuntimeException("Нет свободного пути");
    }

    public Map<Integer, String> allocatePathForTrain() {
        Integer freePath = null;
        for (Map.Entry<Integer, Train> entry : assignedPaths.entrySet()) {
            if (entry.getValue() == null) {
                freePath = entry.getKey();
                break;
            }
        }

        if (freePath == null) {
            throw new RuntimeException("Нет свободного пути для поезда");
        }

        trainCounter++;
        String trainNumber = String.format("%04d", trainCounter);
        Train train = new Train(trainNumber);
        assignedPaths.put(freePath, train);
        return Collections.singletonMap(freePath, trainNumber);
    }

    public String handleWagon(String wagonInfo) {
        if (wagonInfo == null || wagonInfo.trim().isEmpty()) {
            throw new IllegalArgumentException("Информация о вагоне не может быть пустой");
        }

        String[] parts = wagonInfo.split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException(
                    "Неверный формат информации о вагоне. Ожидается: 'номер/тип'"
            );
        }

        String wagonNumber = parts[0].trim();
        String wagonTypeCode = parts[1].trim();

        if (wagonNumber.isEmpty()) {
            throw new IllegalArgumentException("Номер вагона не может быть пустым");
        }

        Wagon wagon = Wagon.parse(wagonNumber, wagonTypeCode);

        for (Train train : assignedPaths.values()) {
            if (train != null && train.canAddWagon(wagon) && !train.isFull()) {
                train.addWagon(wagon);
                return train.getNumber();
            }
        }
        buffer.add(wagon);
        if (buffer.size() > maxBufferSize) {
            maxBufferSize = buffer.size();
        }
        return null;
    }

    public String handleLocomotive(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Информация о локомотиве не может быть пустой");
        }

        Locomotive loco = Locomotive.parse(model);
        for (Train train : assignedPaths.values()) {
            if (train != null && train.getLocomotive() == null) {
                train.setLocomotive(loco);
                attachBufferWagons(train);
                return train.getNumber();
            }
        }
        throw new RuntimeException("Нет поезда для локомотива");
    }

    public String sendTrain() {
        Integer pathToSend = null;
        Train trainToSend = null;

        for (Map.Entry<Integer, Train> entry : assignedPaths.entrySet()) {
            Train train = entry.getValue();
            if (train != null && train.isReadyToSend()) {
                pathToSend = entry.getKey();
                trainToSend = train;
                break;
            }
        }

        if (trainToSend == null) {
            throw new RuntimeException("Нет готового поезда для отправки");
        }

        assignedPaths.remove(pathToSend);
        System.out.printf("Поезд %s отправлен с пути %d%n", trainToSend.getNumber(), pathToSend);
        return trainToSend.getNumber();
    }

    private void attachBufferWagons(Train train) {
        Iterator<Wagon> it = buffer.iterator();
        while (it.hasNext()) {
            Wagon wagon = it.next();
            if (train.canAddWagon(wagon) && !train.isFull()) {
                train.addWagon(wagon);
                it.remove();
            }
        }
    }

    public int getBufferSize() {
        return buffer.size();
    }

    public int getMaxBufferSize() {
        return maxBufferSize;
    }

    public Map<Integer, Train> getAssignedPaths() {
        return Collections.unmodifiableMap(assignedPaths);
    }
}