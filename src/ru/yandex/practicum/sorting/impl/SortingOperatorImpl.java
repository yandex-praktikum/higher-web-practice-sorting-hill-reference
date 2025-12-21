package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.model.core.RailYardModel;
import ru.yandex.practicum.model.types.SpecialDestination;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.model.messages.OperatorMessage;
import ru.yandex.practicum.railway.api.MessageChannel;

import java.util.Map;

/**
 * Реализация оператора сортировочной станции.
 * <p>
 * Оператор не занимается аналитикой - он просто выводит
 * человеко-читаемые сообщения о происходящих событиях.
 * <p>
 * Вся логика распределения вагонов, путей и поездов
 * находится в RailYardModel.
 * <p>
 * Я вынес вывод в абстракцию MessageChannel, чтобы операторский
 * сервис был независим от конкретного способа логирования.
 */
public class SortingOperatorImpl implements SortingHandler {

    private RailYardModel model;

    /**
     * Канал вывода сообщений.
     * По умолчанию - System.out, но может быть заменён тестовым или логгером.
     */
    private final MessageChannel out;

    /**
     * Позволяет внешнему коду (тестам, системе логирования)
     * подменить способ вывода операторских сообщений.
     */
    public SortingOperatorImpl(MessageChannel out) {
        this.out = out;
    }

    /**
     * Конструктор по умолчанию - используем стандартный System.out канал.
     */
    public SortingOperatorImpl() {
        this.out = new SystemOutChannel();
    }

    @Override
    public void init(SortingHill sortingHill) {
        this.model = new RailYardModel(sortingHill.getNumberOfPaths());
    }

    @Override
    public void startShift() {
        model.startShift();
        out.println(OperatorMessage.SHIFT_START);
    }

    @Override
    public void endShift() {
        model.endShift();
        out.println(OperatorMessage.SHIFT_END);
    }

    @Override
    public String handleWagon(String wagonInfo) {
        String result = model.handleWagon(wagonInfo);

        if (SpecialDestination.BUFFER.name().equals(result)) {
            out.printf(OperatorMessage.WAGON_TO_BUFFER + System.lineSeparator(), wagonInfo);
        } else {
            out.printf(OperatorMessage.WAGON_ATTACHED + System.lineSeparator(), wagonInfo, result);
        }

        return result;
    }

    @Override
    public String handleLocomotive(String locomotive) {
        String result = model.handleLocomotive(locomotive);

        if (result == null) {
            out.printf(OperatorMessage.LOCO_NO_TRAIN + System.lineSeparator(), locomotive);
        } else {
            out.printf(OperatorMessage.LOCO_ATTACHED + System.lineSeparator(), locomotive, result);
        }

        return result;
    }

    @Override
    public Integer preparePath() {
        Integer path = model.preparePath();

        if (path == null) {
            out.println(OperatorMessage.PATH_NO_FREE);
        } else {
            out.printf(OperatorMessage.PATH_PREPARED + System.lineSeparator(), path);
        }

        return path;
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        Map<Integer, String> allocation = model.allocatePathForTrain();

        if (allocation.isEmpty()) {
            out.println(OperatorMessage.PATH_NO_FREE);
        } else {
            allocation.forEach((p, train) ->
                    out.printf(OperatorMessage.TRAIN_ALLOCATED + System.lineSeparator(), train, p)
            );
        }

        return allocation;
    }

    @Override
    public String sendTrain() {
        String result = model.sendTrain();

        if (result == null) {
            out.println(OperatorMessage.TRAIN_NOT_READY);
        } else {
            out.printf(OperatorMessage.TRAIN_SENT + System.lineSeparator(), result);
        }

        return result;
    }
}
