package ru.yandex.practicum.model.messages;

/**
 * Шаблоны текстовых сообщений, используемых оператором сортировочной станции.
 * Вынесены в единый класс, чтобы избежать дублирования строк в коде
 * и облегчить поддержку.
 */
public final class OperatorMessage {

    public static final String PREFIX = "[ОПЕРАТОР] ";

    public static final String SHIFT_START =
            PREFIX + "Начало смены";

    public static final String SHIFT_END =
            PREFIX + "Окончание смены";

    public static final String WAGON_TO_BUFFER =
            PREFIX + "Вагон %s направлен на кольцевой путь";

    public static final String WAGON_ATTACHED =
            PREFIX + "Вагон %s прицеплен к поезду %s";

    public static final String LOCO_ATTACHED =
            PREFIX + "Локомотив %s поставлен к поезду %s";

    public static final String LOCO_NO_TRAIN =
            PREFIX + "Локомотив %s некуда подать - нет свободных поездов";

    public static final String PATH_PREPARED =
            PREFIX + "Подготовлен путь %d";

    public static final String PATH_NO_FREE =
            PREFIX + "Нет свободных путей для подготовки";

    public static final String TRAIN_ALLOCATED =
            PREFIX + "Поезду %s выделен путь %d";

    public static final String TRAIN_SENT =
            PREFIX + "Поезд %s отправлен со станции";

    public static final String TRAIN_NOT_READY =
            PREFIX + "Нет готовых поездов для отправки";

    private OperatorMessage() {
    }
}
