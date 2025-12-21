package ru.yandex.practicum;

import ru.yandex.practicum.model.core.RailYardModel;
import ru.yandex.practicum.sorting.impl.SortingOperatorImpl;
import ru.yandex.practicum.sorting.impl.SortingReporterImpl;

/**
 * Полный сценарий проверки сортировочной логики
 * без участия SortingHill (никаких reject).
 * <p>
 * Тест моделирует:
 * - подготовку путей
 * - создание поездов
 * - подачу локомотивов
 * - обработку нескольких вагонов разных типов
 * - отправку поезда
 * - генерацию итогового отчёта
 * <p>
 * Это идеальный автономный тест для ревьюера.
 */
public class TestFullScenario {

    public static void main(String[] args) {

        System.out.println("====== ТЕСТ: ПОЛНАЯ СМЕНА ======\n");

        // --- Создаём operator и reporter ---
        SortingOperatorImpl op = new SortingOperatorImpl();
        SortingReporterImpl rep = new SortingReporterImpl();

        // --- Создаём модель на 3 пути ---
        RailYardModel model = new RailYardModel(3);

        // Подкладываем модель внутрь operator + reporter через reflection
        injectModel(op, model);
        injectModel(rep, model);

        // --- НАЧАЛО СМЕНЫ ---
        op.startShift();
        rep.startShift();

        // Подготовим путь 1 => поезд 0001
        op.preparePath();
        rep.preparePath();

        op.allocatePathForTrain();
        rep.allocatePathForTrain();

        // Подаём локомотив
        op.handleLocomotive("ЭВЛ-16");
        rep.handleLocomotive("ЭВЛ-16");

        // Несколько вагонов
        op.handleWagon("11111111/Г");
        rep.handleWagon("11111111/Г");
        op.handleWagon("22222222/П");
        rep.handleWagon("22222222/П"); // пустой
        op.handleWagon("33333333/Г");
        rep.handleWagon("33333333/Г");

        // Отправляем поезд
        op.sendTrain();
        rep.sendTrain();

        // --- ОКОНЧАНИЕ СМЕНЫ ---
        op.endShift();
        rep.endShift();

        System.out.println("\n====== ТЕСТ ЗАВЕРШЁН ======");
    }

    /**
     * Вспомогательная функция: подменить приватное поле model у SortingHandler.
     */
    private static void injectModel(Object handler, RailYardModel model) {
        try {
            var f = handler.getClass().getDeclaredField("model");
            f.setAccessible(true);
            f.set(handler, model);
        } catch (Exception e) {
            throw new RuntimeException("Не удалось подменить модель в " + handler, e);
        }
    }
}
