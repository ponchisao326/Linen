package com.victorgponce.linen.misc;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SavedDataCacheTest {

    @Test
    void keepsTheIterationOrderAndMissingEntries() {
        Map<String, String> cache = new HashMap<>();
        for (int i = 0; i < 64; i++) {
            cache.put("map_" + i, i % 5 == 0 ? null : "data_" + i);
        }

        Map<String, String> snapshot = SavedDataCache.snapshot(cache);

        assertEquals(new ArrayList<>(cache.keySet()), new ArrayList<>(snapshot.keySet()));
        assertTrue(snapshot.containsKey("map_0"));
        assertNull(snapshot.get("map_0"));
    }

    @Test
    void ignoresEntriesAddedAfterTheSnapshot() {
        Map<String, String> cache = new HashMap<>();
        cache.put("raids", "data");

        Map<String, String> snapshot = SavedDataCache.snapshot(cache);
        cache.put("idcounts", "data");

        assertEquals(1, snapshot.size());
        assertFalse(snapshot.containsKey("idcounts"));
    }

    @Test
    void iteratesSafelyWhileOtherThreadsInsertUnderTheLock() throws Exception {
        Map<String, Integer> cache = new HashMap<>();
        int writers = 4;
        int readers = 4;
        int insertsPerWriter = 20_000;
        AtomicBoolean writing = new AtomicBoolean(true);
        CountDownLatch go = new CountDownLatch(1);
        CountDownLatch writersDone = new CountDownLatch(writers);
        ExecutorService executor = Executors.newFixedThreadPool(writers + readers);
        try {
            List<Future<?>> futures = new ArrayList<>();
            for (int w = 0; w < writers; w++) {
                int writer = w;
                futures.add(executor.submit(() -> {
                    go.await();
                    for (int i = 0; i < insertsPerWriter; i++) {
                        synchronized (cache) {
                            cache.put(writer + "_" + i, i);
                        }
                    }
                    writersDone.countDown();
                    return null;
                }));
            }
            for (int r = 0; r < readers; r++) {
                futures.add(executor.submit(() -> {
                    go.await();
                    long sum = 0;
                    while (writing.get()) {
                        for (Integer value : SavedDataCache.snapshot(cache).values()) {
                            sum += value;
                        }
                    }
                    return sum;
                }));
            }
            go.countDown();
            writersDone.await(30, TimeUnit.SECONDS);
            writing.set(false);
            for (Future<?> future : futures) {
                future.get(30, TimeUnit.SECONDS);
            }
        } finally {
            executor.shutdownNow();
        }

        assertEquals(writers * insertsPerWriter, SavedDataCache.snapshot(cache).size());
    }
}
