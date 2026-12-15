package com.victorgponce.linen.ticks;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperSleepIndexTest {

    @Test
    void visitsEveryWatcherOfAPosition() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watch(7L, "first");
        index.watch(7L, "second");
        index.watch(7L, "third");
        index.watch(8L, "other");

        assertEquals(List.of("first", "second", "third"), visited(index, 7L));
        assertEquals(List.of("other"), visited(index, 8L));
        assertEquals(List.of(), visited(index, 9L));
    }

    @Test
    void ignoresDuplicateWatchers() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watch(7L, "first");
        index.watch(7L, "first");
        index.watch(7L, "second");
        index.watch(7L, "second");

        assertEquals(List.of("first", "second"), visited(index, 7L));
    }

    @Test
    void unwatchingLeavesTheOtherWatchers() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watch(7L, "first");
        index.watch(7L, "second");
        index.watch(7L, "third");

        index.unwatch(7L, "second");
        assertEquals(List.of("first", "third"), visited(index, 7L));
        index.unwatch(7L, "first");
        assertEquals(List.of("third"), visited(index, 7L));
        index.unwatch(7L, "missing");
        assertEquals(List.of("third"), visited(index, 7L));
        index.unwatch(7L, "third");
        assertTrue(index.isEmpty());
    }

    @Test
    void watchersRemovedWhileVisitingAreStillVisitedOnce() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watch(7L, "first");
        index.watch(7L, "second");
        index.watch(7L, "third");
        List<String> woken = new ArrayList<>();

        index.forEachAt(7L, value -> {
            woken.add(value);
            index.unwatch(7L, value);
        });

        assertEquals(List.of("first", "second", "third"), woken);
        assertTrue(index.isEmpty());
    }

    @Test
    void columnsAreIndependentOfPositions() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watchColumn(3L, "first");
        index.watchColumn(3L, "second");
        List<String> visited = new ArrayList<>();

        index.forEachInColumn(3L, "context", (value, context) -> visited.add(value + ":" + context));

        assertEquals(List.of("first:context", "second:context"), visited);
        assertTrue(index.isEmpty());
        assertTrue(index.watchesEntities());
        index.unwatchColumn(3L, "first");
        index.unwatchColumn(3L, "second");
        assertFalse(index.watchesEntities());
    }

    @Test
    void syncToANewEpochForgetsEveryWatcher() {
        HopperSleepIndex<String> index = new HopperSleepIndex<>();
        index.watch(7L, "first");
        index.watchColumn(3L, "first");

        index.sync(0);
        assertEquals(1, index.watchedPositions());
        index.sync(1);

        assertTrue(index.isEmpty());
        assertFalse(index.watchesEntities());
        assertEquals(1, index.epoch());
    }

    private static List<String> visited(HopperSleepIndex<String> index, long position) {
        List<String> visited = new ArrayList<>();
        index.forEachAt(position, visited::add);
        return visited;
    }
}
