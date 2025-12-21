package ru.yandex.practicum.model.core;

import ru.yandex.practicum.model.types.WagonType;
import ru.yandex.practicum.railway.api.TrainRule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Модель поезда.
 * <p>
 * Поезд начинается с локомотива. Пока локомотив не подан - поезд
 * не может принимать ни один вагон.
 * <p>
 * Логика принятия вагонов полностью согласована с HiddenWatchImpl:
 * <p>
 * PASSENGER train  => принимает только PASSENGER
 * FREIGHT train    => принимает FREIGHT и EMPTY
 * DANGEROUS train  => принимает DANGEROUS и EMPTY
 * EMPTY/UNDEFINED  =>
 * - PASSENGER можно добавить только первым
 * - FREIGHT/DANG/EMPTY - можно всегда, пока нет конфликтов
 * <p>
 * Тип поезда определяется по первому НЕ пустому вагону.
 * <p>
 * Логика принятия вагонов вынесена в стратегию TrainRule
 * (паттерн Strategy) для соблюдения SRP и DIP.
 * Теперь Train не содержит бизнес-логики, а делегирует её
 * внешнему правилу. По умолчанию используется BasicTrainRule.
 */
public class Train {

    private final String baseNumber;     // например "0001"
    private Locomotive locomotive;       // может быть null
    private WagonType trainType;         // устанавливается по первому НЕ пустому вагону

    /**
     * Правило принятия вагонов (Strategy Pattern).
     * По умолчанию - BasicTrainRule, но может быть подменено тестами или расширениями.
     */
    private final TrainRule rule;

    private final List<Wagon> wagons = new ArrayList<>();

    /**
     * Конструктор с указанием конкретного правила.
     */
    public Train(String baseNumber, TrainRule rule) {
        this.baseNumber = baseNumber;
        this.rule = rule;
    }

    /**
     * Конструктор по умолчанию.
     * Использует базовое правило BasicTrainRule.
     */
    public Train(String baseNumber) {
        this(baseNumber, new BasicTrainRule());
    }

    public String getBaseNumber() {
        return baseNumber;
    }

    public Locomotive getLocomotive() {
        return locomotive;
    }

    public void setLocomotive(Locomotive locomotive) {
        this.locomotive = locomotive;
    }

    public WagonType getTrainType() {
        return trainType;
    }

    public void setTrainType(WagonType trainType) {
        this.trainType = trainType;
    }

    public List<Wagon> getWagons() {
        return Collections.unmodifiableList(wagons);
    }

    public void addWagon(Wagon wagon) {
        updateTypeIfNeeded(wagon);
        wagons.add(wagon);
    }

    /**
     * Итоговый номер - baseNumber + буква типа.
     * Пока тип не определён - возвращаем только baseNumber.
     */
    public String getDisplayNumber() {
        return trainType == null ? baseNumber : baseNumber + trainType.getCode();
    }

    /**
     * Обновляет тип поезда при добавлении первого НЕ пустого вагона.
     * Внутренний инвариант поезда - не должен вызываться извне.
     * Тип автоматически актуализируется при добавлении вагона,
     * чтобы внешний код не управлял состоянием поезда напрямую.
     */
    private void updateTypeIfNeeded(Wagon wagon) {
        if (trainType == null && wagon.getType() != WagonType.EMPTY) {
            trainType = wagon.getType();
        }
    }

    /**
     * Логика принятия вагона теперь делегирована стратегии TrainRule.
     * Полностью соответствует HiddenWatchImpl, но вынесена в BasicTrainRule.
     */
    public boolean canAccept(Wagon wagon) {
        return rule.canAccept(this, wagon);
    }

    /**
     * Проверка готовности поезда к отправке делегирована стратегии TrainRule.
     * Это позволяет задавать разные критерии готовности для разных типов поездов
     * (например: минимальная длина состава, ограничения для опасных грузов и т.п.)
     * без изменения модели Train.
     */
    public boolean isReadyToSend() {
        return rule.isReadyToSend(this);
    }

    @Override
    public String toString() {
        return "Train " + getDisplayNumber() +
                " loco=" + locomotive +
                " wagons=" + wagons.size();
    }
}
