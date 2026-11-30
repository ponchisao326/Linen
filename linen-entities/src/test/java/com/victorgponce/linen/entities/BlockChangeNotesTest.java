package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockChangeNotesTest {

    @Test
    void drainTestsEveryDistinctPositionUntilOneAffectsThePath() {
        BlockChangeNotes notes = new BlockChangeNotes();
        notes.note(1);
        notes.note(2);
        notes.note(1);
        notes.note(3);
        List<Long> tested = new ArrayList<>();
        assertTrue(notes.drain(position -> {
            tested.add(position);
            return position == 2;
        }));
        assertEquals(List.of(1L, 2L), tested);
        assertTrue(notes.isEmpty());
    }

    @Test
    void drainWithoutAffectedPositionsDoesNotAskForARecompute() {
        BlockChangeNotes notes = new BlockChangeNotes();
        notes.note(7);
        assertFalse(notes.isEmpty());
        assertFalse(notes.drain(position -> false));
        assertTrue(notes.isEmpty());
    }

    @Test
    void overflowAsksForARecomputeWithoutTestingPositions() {
        BlockChangeNotes notes = new BlockChangeNotes();
        for (long position = 0; position < 100; position++) {
            notes.note(position);
        }
        assertTrue(notes.drain(position -> {
            throw new AssertionError("overflowed notes must not be tested");
        }));
        assertTrue(notes.isEmpty());
        assertFalse(notes.drain(position -> true));
    }
}
