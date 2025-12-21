package ru.yandex.practicum.model.messages;

/**
 * Шаблоны сообщений для итогового отчёта по смене.
 * Вынесены в единый класс, чтобы не хранить строки прямо в коде отчётчика.
 */
public final class ReportMessage {

    public static final String HEADER =
            "========= ОТЧЁТ ПО СМЕНЕ =========";

    public static final String TOTAL_WAGONS =
            "Всего уникальных вагонов обработано: %d";

    public static final String WAGON_TYPES_HEADER =
            "По типам:";

    public static final String WAGON_TYPE_ITEM =
            "  %s: %d";

    public static final String TRAINS_SENT =
            "Отправлено поездов: %d";

    public static final String MAX_BUFFER =
            "Максимальное заполнение буферного пути: %d";

    public static final String FOOTER =
            "===================================";

    private ReportMessage() {
    }
}
