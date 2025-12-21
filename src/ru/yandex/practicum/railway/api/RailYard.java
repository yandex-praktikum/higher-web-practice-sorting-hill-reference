package ru.yandex.practicum.railway.api;

import java.util.Map;

/**
 * Интерфейс доменной модели сортировочной станции.
 * <p>
 * Нужен для:
 * - инверсии зависимостей (DIP)
 * - удобства тестирования и замены реализации
 * <p>
 * Реализуется классом RailYardModel.
 */
public interface RailYard {

    String handleWagon(String wagonInfo);

    String handleLocomotive(String locoInfo);

    Integer preparePath();

    Map<Integer, String> allocatePathForTrain();

    String sendTrain();

    void startShift();

    void endShift();
}
