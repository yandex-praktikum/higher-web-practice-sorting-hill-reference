package ru.yandex.practicum.railway.api;

/**
 * Интерфейс абстракции над выводом сообщений.
 * Позволяет легко заменить System.out на файл или логгер.
 */
public interface MessageChannel {

    void println(String msg);

    void printf(String format, Object... args);
}
