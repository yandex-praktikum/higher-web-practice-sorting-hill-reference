package ru.yandex.practicum.model.core;

import ru.yandex.practicum.model.types.WagonType;
import ru.yandex.practicum.railway.api.TrainRule;

/**
 * Базовое правило принятия вагонов.
 * <p>
 * Полностью повторяет исходную логику Train.canAccept(),
 * вынесенную в отдельную стратегию согласно принципу SRP и DIP.
 */
public class BasicTrainRule implements TrainRule {

    @Override
    public boolean canAccept(Train train, Wagon wagon) {

        // Нельзя принимать вагоны без локомотива
        if (train.getLocomotive() == null) {
            return false;
        }

        // Ограничение по длине состава
        if (train.getWagons().size() >= train.getLocomotive().maxWagons()) {
            return false;
        }

        WagonType w = wagon.getType();
        WagonType t = train.getTrainType();

        // Если тип поезда уже определён - строгие правила
        if (t != null) {
            return switch (t) {
                case PASSENGER -> w == WagonType.PASSENGER;
                case FREIGHT -> w == WagonType.FREIGHT || w == WagonType.EMPTY;
                case DANGEROUS -> w == WagonType.DANGEROUS || w == WagonType.EMPTY;
                default -> false;
            };
        }

        // Тип поезда ещё не определён.
        // Пассажирский вагон можно принять только первым.
        // Все остальные типы - всегда допустимы.
        return w != WagonType.PASSENGER || train.getWagons().isEmpty();
    }

    /**
     * Поезд готов к отправке, если:
     * - есть локомотив
     * - есть хотя бы один вагон
     */
    @Override
    public boolean isReadyToSend(Train train) {
        return train.getLocomotive() != null && !train.getWagons().isEmpty();
    }
}
