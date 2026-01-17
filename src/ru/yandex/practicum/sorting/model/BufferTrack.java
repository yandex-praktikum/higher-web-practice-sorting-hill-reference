package ru.yandex.practicum.sorting.model;

import java.util.ArrayDeque;
import java.util.Queue;

public class BufferTrack {

        private final Queue<Wagon> wagons = new ArrayDeque<>();

        public void add(Wagon wagon) {
            wagons.add(wagon);
        }

        public Wagon poll() {
            return wagons.poll();
        }

        public boolean isEmpty() {
            return wagons.isEmpty();
        }

        public int size() {
            return wagons.size();
        }

}
