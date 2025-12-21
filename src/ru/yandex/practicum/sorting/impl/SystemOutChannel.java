package ru.yandex.practicum.sorting.impl;

import ru.yandex.practicum.railway.api.MessageChannel;

/**
 * Стандартная реализация канала вывода - System.out.
 */
public class SystemOutChannel implements MessageChannel {

    @Override
    public void println(String msg) {
        System.out.println(msg);
    }

    @Override
    public void printf(String format, Object... args) {
        System.out.printf(format, args);
    }
}
