package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.SortingHill;
import ru.yandex.practicum.model.core.RailYardModel;
import ru.yandex.practicum.model.types.WagonType;
import ru.yandex.practicum.sorting.SortingHandler;
import ru.yandex.practicum.model.messages.ReportMessage;
import ru.yandex.practicum.railway.api.MessageChannel;


import java.util.Map;

/**
 * Отчётный обработчик.
 * <p>
 * Его задача - собрать статистику за смену:
 * - количество обработанных вагонов (по типам)
 * - количество отправленных поездов
 * - максимальная загрузка буферного пути
 * <p>
 * В отличие от оператора, отчётчик не выводит операционные логи -
 * он работает "тихо" и готовит итоговый отчёт в endShift().
 */
public class SortingReporterImpl implements SortingHandler {

    private RailYardModel model;

    private final MessageChannel out;

    public SortingReporterImpl(MessageChannel out) {
        this.out = out;
    }

    public SortingReporterImpl() {
        this(new SystemOutChannel());
    }

    @Override
    public void init(SortingHill sortingHill) {
        this.model = new RailYardModel(sortingHill.getNumberOfPaths());
    }

    @Override
    public void startShift() {
        model.startShift();
    }

    @Override
    public void endShift() {
        model.endShift();
        printReport();
    }

    @Override
    public String handleWagon(String wagonInfo) {
        return model.handleWagon(wagonInfo);
    }

    @Override
    public String handleLocomotive(String locomotive) {
        return model.handleLocomotive(locomotive);
    }

    @Override
    public Integer preparePath() {
        return model.preparePath();
    }

    @Override
    public Map<Integer, String> allocatePathForTrain() {
        return model.allocatePathForTrain();
    }

    @Override
    public String sendTrain() {
        return model.sendTrain();
    }

    private void printReport() {
        out.println("");
        out.println(ReportMessage.HEADER);

        int total = model.getWagonsByType()
                .values()
                .stream()
                .mapToInt(Integer::intValue)
                .sum();

        out.printf(ReportMessage.TOTAL_WAGONS + System.lineSeparator(), total);
        out.println(ReportMessage.WAGON_TYPES_HEADER);

        for (Map.Entry<WagonType, Integer> entry : model.getWagonsByType().entrySet()) {
            out.printf(
                    ReportMessage.WAGON_TYPE_ITEM + System.lineSeparator(),
                    entry.getKey(),
                    entry.getValue()
            );
        }

        out.printf(ReportMessage.TRAINS_SENT + System.lineSeparator(), model.getTrainsSent());
        out.printf(ReportMessage.MAX_BUFFER + System.lineSeparator(), model.getMaxBufferSize());

        out.println(ReportMessage.FOOTER);
        out.println("");
    }

}
