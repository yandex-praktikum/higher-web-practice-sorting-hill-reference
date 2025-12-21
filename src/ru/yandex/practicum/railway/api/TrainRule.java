package ru.yandex.practicum.railway.api;

import ru.yandex.practicum.model.core.Wagon;
import ru.yandex.practicum.model.core.Train;

/**
 * Интерфейс правила, определяющего,
 * может ли данный поезд принять конкретный вагон.
 * <p>
 * Пока используется только базовая реализация
 * внутри Train, но интерфейс даёт гибкость модели.
 */
public interface TrainRule {
    boolean canAccept(Train train, Wagon wagon);

    /**
     * Определяет, готов ли поезд к отправке.
     * Позволяет реализовывать разные критерии готовности
     * для разных типов поездов.
     */
    boolean isReadyToSend(Train train);
}
