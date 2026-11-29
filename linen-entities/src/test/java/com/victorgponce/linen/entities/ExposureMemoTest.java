package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExposureMemoTest {

    @Test
    void remembersOnlyInsideTheOutermostScope() {
        ExposureMemo<String> memo = new ExposureMemo<>();
        AtomicInteger computed = new AtomicInteger();
        ExposureMemo.Exposure exposure = () -> computed.incrementAndGet() * 0.25f;

        memo.scoped("zombie", exposure);
        memo.scoped("zombie", exposure);
        assertEquals(2, computed.get());

        memo.open();
        memo.open();
        assertEquals(0.75f, memo.scoped("zombie", exposure));
        memo.close();
        assertEquals(0.75f, memo.scoped("zombie", exposure));
        assertEquals(1.0f, memo.scoped("creeper", exposure));
        memo.close();
        assertEquals(1.25f, memo.scoped("zombie", exposure));
        assertEquals(5, computed.get());
    }

    @Test
    void tickMemoryLastsUntilCleared() {
        ExposureMemo<String> memo = new ExposureMemo<>();
        AtomicInteger computed = new AtomicInteger();

        memo.remember("zombie", computed::incrementAndGet);
        memo.remember("zombie", computed::incrementAndGet);
        memo.clear();
        memo.remember("zombie", computed::incrementAndGet);

        assertEquals(2, computed.get());
    }
}
