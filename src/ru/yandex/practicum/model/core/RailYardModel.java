package ru.yandex.practicum.model.core;

import ru.yandex.practicum.model.util.Constants;
import ru.yandex.practicum.model.types.SpecialDestination;
import ru.yandex.practicum.model.types.WagonType;
import ru.yandex.practicum.railway.api.RailYard;


import java.util.*;

/**
 * Основная модель сортировочной станции.
 * Работает как "доменная логика":
 * - распределяет вагоны по поездам
 * - принимает локомотивы
 * - формирует составы
 * - учитывает буферный путь
 * - определяет тип поезда
 * - отправляет готовые поезда
 */
public class RailYardModel implements RailYard {

    private final int numberOfPaths;

    /**
     * Подготовленные пути (где ожидают создания поезда).
     */
    private final Set<Integer> preparedPaths = new LinkedHashSet<>();

    /**
     * Активные поезда на путях.
     */
    private final Map<Integer, Train> pathToTrain = new LinkedHashMap<>();

    /**
     * Кольцевой буферный путь.
     */
    private final List<Wagon> bufferPath = new LinkedList<>();

    /**
     * Учёт статистики по типам (только уникальные номера).
     */
    private final Map<WagonType, Integer> wagonsByType = new EnumMap<>(WagonType.class);

    private final Set<String> uniqueWagonNumbers = new HashSet<>();

    private long nextTrainIndex = 0;
    private int maxBufferSize = 0;
    private int trainsSent = 0;

    public RailYardModel(int numberOfPaths) {
        if (numberOfPaths < 1) {
            throw new IllegalArgumentException("Количество путей должно быть >= 1");
        }
        this.numberOfPaths = numberOfPaths;

        for (WagonType type : WagonType.values()) {
            wagonsByType.put(type, 0);
        }
    }

    /**
     * Обрабатывает вагон:
     * - добавляет в статистику
     * - пытается пристроить к поезду (по правилам HiddenWatchImpl)
     * - при невозможности - отправляет в буфер
     */
    public String handleWagon(String wagonInfo) {

        Wagon wagon = Wagon.parse(wagonInfo);

        // статистика - только уникальные номера
        if (uniqueWagonNumbers.add(wagon.getNumber())) {
            wagonsByType.put(wagon.getType(), wagonsByType.get(wagon.getType()) + 1);
        }

        Train train = findTrainForWagon(wagon);

        if (train != null) {
            train.addWagon(wagon);

            // если вагон лежал в буфере - убираем
            bufferPath.removeIf(w -> w.getNumber().equals(wagon.getNumber()));

            // maxBufferSize отражает МАКСИМАЛЬНОЕ заполнение буфера за смену,
            // а не текущее количество вагонов, поэтому при удалении вагонов
            // из буфера значение намеренно не уменьшается

            return train.getDisplayNumber();
        }

        // иначе - кольцевой путь
        bufferPath.add(wagon);
        maxBufferSize = Math.max(maxBufferSize, bufferPath.size());

        return SpecialDestination.BUFFER.name();
    }

    /**
     * Локомотив можно поставить в любой поезд,
     * который пока без локомотива.
     */
    public String handleLocomotive(String locoInfo) {
        Locomotive loco = Locomotive.parse(locoInfo);

        for (Train train : pathToTrain.values()) {
            if (train.getLocomotive() == null) {
                train.setLocomotive(loco);
                return train.getDisplayNumber();
            }
        }

        return null;
    }

    /**
     * Подготавливает первый свободный путь.
     */
    public Integer preparePath() {
        for (int p = 1; p <= numberOfPaths; p++) {
            if (!preparedPaths.contains(p) && !pathToTrain.containsKey(p)) {
                preparedPaths.add(p);
                return p;
            }
        }
        return null;
    }

    /**
     * Выделяет подготовленный путь под создание нового поезда.
     * Поезд пока без локомотива и без типа.
     */
    public Map<Integer, String> allocatePathForTrain() {

        for (Integer path : preparedPaths) {
            if (!pathToTrain.containsKey(path)) {

                String trainNumber = String.format(Constants.TRAIN_NUM_FORMAT, ++nextTrainIndex);
                Train train = new Train(trainNumber);

                pathToTrain.put(path, train);

                return Collections.singletonMap(path, train.getDisplayNumber());
            }
        }

        return Collections.emptyMap();
    }

    /**
     * Поезд готов к отправке, если:
     * - есть локомотив
     * - есть хотя бы один вагон
     * - длина состава не превышает maxWagons
     */
    public String sendTrain() {

        for (Map.Entry<Integer, Train> entry : pathToTrain.entrySet()) {
            Train train = entry.getValue();
            if (train != null && train.isReadyToSend()) {

                String trainNum = train.getDisplayNumber();

                pathToTrain.remove(entry.getKey());
                preparedPaths.remove(entry.getKey());
                trainsSent++;

                return trainNum;
            }
        }

        return null;
    }

    public void startShift() {
        preparedPaths.clear();
        pathToTrain.clear();
        bufferPath.clear();
        uniqueWagonNumbers.clear();

        for (WagonType t : WagonType.values()) {
            wagonsByType.put(t, 0);
        }

        maxBufferSize = 0;
        trainsSent = 0;
        nextTrainIndex = 0;
    }

    public void endShift() {
        // ничего не делаем (отчёт выводят вызывающие обработчики)
    }

    /**
     * Это - ключевой метод модели.
     * Он полностью повторяет алгоритм HiddenWatchImpl:
     * 1) Перебираем поезда в порядке путей
     * 2) Поезд может принять вагон только если
     * - есть локомотив
     * - не превышен maxWagons
     * - вагон подходит по типу
     * 3) Если тип поезда пока не определён,
     * пассажирский вагон можно ставить только первым.
     */
    private Train findTrainForWagon(Wagon wagon) {

        for (Train train : pathToTrain.values()) {
            if (train == null) continue;

            if (train.canAccept(wagon)) {
                return train;
            }
        }
        return null;
    }

    public Map<WagonType, Integer> getWagonsByType() {
        return Collections.unmodifiableMap(wagonsByType);
    }

    public int getMaxBufferSize() {
        return maxBufferSize;
    }

    public int getTrainsSent() {
        return trainsSent;
    }
}
