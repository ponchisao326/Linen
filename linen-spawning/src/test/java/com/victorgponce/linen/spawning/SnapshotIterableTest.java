package com.victorgponce.linen.spawning;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SnapshotIterableTest {

    private static final String[] MOBS = {"zombie", "cow", "squid"};

    @Test
    void iteratesTheWholeSnapshotWhileTheJobIsCurrent() {
        List<String> seen = new ArrayList<>();

        new SnapshotIterable<>(MOBS, () -> false).forEach(seen::add);

        assertEquals(List.of(MOBS), seen);
    }

    @Test
    void stopsAsSoonAsTheJobIsSuperseded() {
        AtomicBoolean superseded = new AtomicBoolean();
        Iterator<String> mobs = new SnapshotIterable<>(MOBS, superseded::get).iterator();

        assertEquals(MOBS[0], mobs.next());
        superseded.set(true);

        assertFalse(mobs.hasNext());
        assertThrows(NoSuchElementException.class, mobs::next);
    }

    @Test
    void everyIterationStartsFromTheFirstItem() {
        SnapshotIterable<String> snapshot = new SnapshotIterable<>(MOBS, () -> false);
        snapshot.iterator().next();

        assertEquals(MOBS[0], snapshot.iterator().next());
    }
}
