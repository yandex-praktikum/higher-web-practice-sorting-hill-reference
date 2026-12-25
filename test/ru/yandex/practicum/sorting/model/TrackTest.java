/*
 * Автор: D.Belousov (Ckomopox80).
 */
package ru.yandex.practicum.sorting.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TrackTest {

    @Test
    void newTrackIsFreeAndCannotAcceptTrainBeforePreparation() {
        Track track = new Track(1);
        Train train = new Train(1);

        assertEquals(TrackState.FREE, track.getState());
        assertTrue(track.isFree());
        assertFalse(track.assignTrain(train));
        assertNull(track.releaseTrain());
        assertEquals(TrackState.FREE, track.getState());
    }

    @Test
    void preparedTrackAcceptsExactlyOneTrain() {
        Track track = new Track(2);
        Train first = new Train(1);
        Train second = new Train(2);

        assertTrue(track.prepare());
        assertTrue(track.isPrepared());
        assertFalse(track.prepare());
        assertTrue(track.assignTrain(first));
        assertTrue(track.isOccupied());
        assertSame(first, track.getTrain());
        assertFalse(track.prepare());
        assertFalse(track.assignTrain(second));
        assertSame(first, track.getTrain());
    }

    @Test
    void releasingOccupiedTrackReturnsTrainAndFreesTrack() {
        Track track = new Track(3);
        Train train = new Train(5);
        assertTrue(track.prepare());
        assertTrue(track.assignTrain(train));

        assertSame(train, track.releaseTrain());
        assertTrue(track.isFree());
        assertNull(track.getTrain());
        assertNull(track.releaseTrain());
    }

    @Test
    void rejectsNonPositiveNumber() {
        assertThrows(IllegalArgumentException.class, () -> new Track(0));
        assertThrows(IllegalArgumentException.class, () -> new Track(-3));
    }
}
