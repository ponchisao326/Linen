package com.victorgponce.linen.io;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoalescedSaveTest {

    @Test
    void collapsesRequestsUntilTheQueuedSaveStarts() {
        Queue<Runnable> queued = new ArrayDeque<>();
        CoalescedSave saves = new CoalescedSave(queued::add);
        AtomicInteger written = new AtomicInteger();

        saves.request(written::incrementAndGet);
        saves.request(written::incrementAndGet);
        saves.request(written::incrementAndGet);
        assertEquals(1, queued.size());

        queued.poll().run();
        assertEquals(1, written.get());

        saves.request(written::incrementAndGet);
        assertEquals(1, queued.size());
        queued.poll().run();
        assertEquals(2, written.get());
    }

    @Test
    void aRequestMadeWhileSavingQueuesAnotherSave() {
        Queue<Runnable> queued = new ArrayDeque<>();
        CoalescedSave saves = new CoalescedSave(queued::add);
        AtomicInteger written = new AtomicInteger();

        saves.request(() -> {
            written.incrementAndGet();
            saves.request(written::incrementAndGet);
        });
        queued.poll().run();

        assertEquals(1, queued.size());
        queued.poll().run();
        assertEquals(2, written.get());
    }

    @Test
    void heldRequestsWriteOnceWhenReleased() {
        Queue<Runnable> queued = new ArrayDeque<>();
        CoalescedSave saves = new CoalescedSave(queued::add);
        AtomicInteger written = new AtomicInteger();
        saves.holdUntilReleased();

        saves.request(written::incrementAndGet);
        saves.request(written::incrementAndGet);
        assertEquals(0, queued.size());

        assertTrue(saves.releaseHeld(written::incrementAndGet));
        assertEquals(1, queued.size());
        queued.poll().run();
        assertEquals(1, written.get());
        assertFalse(saves.releaseHeld(written::incrementAndGet));
        assertEquals(0, queued.size());
    }

    @Test
    void releasingWithNothingHeldWritesNothing() {
        Queue<Runnable> queued = new ArrayDeque<>();
        CoalescedSave saves = new CoalescedSave(queued::add);
        saves.holdUntilReleased();

        assertFalse(saves.releaseHeld(() -> { }));
        assertEquals(0, queued.size());
    }

    @Test
    void stackedSaveWrapsDeferTheSameWayInEitherOrder() {
        for (boolean asyncOutside : new boolean[] {true, false}) {
            Queue<Runnable> queued = new ArrayDeque<>();
            CoalescedSave saves = new CoalescedSave(queued::add);
            AtomicInteger written = new AtomicInteger();
            Runnable vanillaSave = written::incrementAndGet;
            saves.holdUntilReleased();
            Runnable callSite = asyncOutside ? asyncWrap(saves, stopOnlyWrap(saves)) : stopOnlyWrap(saves);

            callSite.run();
            callSite.run();
            assertEquals(0, queued.size());
            assertEquals(0, written.get());

            assertTrue(saves.releaseHeld(vanillaSave));
            while (!queued.isEmpty()) {
                queued.poll().run();
            }
            assertEquals(1, written.get());
        }
    }

    @Test
    void asyncSavesKeepCoalescingWhenNothingIsHeld() {
        Queue<Runnable> queued = new ArrayDeque<>();
        CoalescedSave saves = new CoalescedSave(queued::add);
        AtomicInteger written = new AtomicInteger();
        Runnable callSite = asyncWrap(saves, written::incrementAndGet);

        callSite.run();
        callSite.run();
        assertEquals(1, queued.size());
        queued.poll().run();
        assertEquals(1, written.get());
        assertFalse(saves.releaseHeld(written::incrementAndGet));
    }

    private static Runnable asyncWrap(CoalescedSave saves, Runnable inner) {
        return () -> saves.request(inner);
    }

    private static Runnable stopOnlyWrap(CoalescedSave saves) {
        return saves::defer;
    }
}
