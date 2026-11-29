package com.victorgponce.linen.io;

import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
}
