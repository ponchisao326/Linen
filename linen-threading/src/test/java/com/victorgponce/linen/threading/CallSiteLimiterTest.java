package com.victorgponce.linen.threading;

import com.victorgponce.linen.common.concurrent.LinenExecutors;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalLong;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CallSiteLimiterTest {

    private static final long INTERVAL = TimeUnit.SECONDS.toNanos(60L);

    private final AtomicLong clock = new AtomicLong(-INTERVAL / 2L);

    @Test
    void reportsTheFirstHitAndSuppressesTheRestOfTheInterval() {
        CallSiteLimiter limiter = new CallSiteLimiter(16, this.clock::get);
        assertEquals(OptionalLong.of(0L), limiter.admit("mod.Worker.run:12", INTERVAL));
        assertTrue(limiter.admit("mod.Worker.run:12", INTERVAL).isEmpty());
        this.clock.addAndGet(INTERVAL - 1L);
        assertTrue(limiter.admit("mod.Worker.run:12", INTERVAL).isEmpty());
        this.clock.addAndGet(1L);
        assertEquals(OptionalLong.of(2L), limiter.admit("mod.Worker.run:12", INTERVAL));
        assertTrue(limiter.admit("mod.Worker.run:12", INTERVAL).isEmpty());
        this.clock.addAndGet(INTERVAL);
        assertEquals(OptionalLong.of(1L), limiter.admit("mod.Worker.run:12", INTERVAL));
    }

    @Test
    void limitsEveryCallSiteOnItsOwn() {
        CallSiteLimiter limiter = new CallSiteLimiter(16, this.clock::get);
        assertTrue(limiter.admit("mod.A.run:1", INTERVAL).isPresent());
        assertTrue(limiter.admit("mod.B.run:1", INTERVAL).isPresent());
        assertTrue(limiter.admit("mod.A.run:1", INTERVAL).isEmpty());
        assertTrue(limiter.admit("mod.A.run:2", INTERVAL).isPresent());
        assertTrue(limiter.admit("mod.B.run:1", INTERVAL).isEmpty());
    }

    @Test
    void appliesAShorterIntervalRightAway() {
        CallSiteLimiter limiter = new CallSiteLimiter(16, this.clock::get);
        assertTrue(limiter.admit("mod.A.run:1", INTERVAL).isPresent());
        this.clock.addAndGet(TimeUnit.SECONDS.toNanos(2L));
        assertTrue(limiter.admit("mod.A.run:1", INTERVAL).isEmpty());
        assertEquals(OptionalLong.of(1L), limiter.admit("mod.A.run:1", TimeUnit.SECONDS.toNanos(1L)));
    }

    @Test
    void forgetsSitesInsteadOfGrowingPastTheCap() {
        CallSiteLimiter limiter = new CallSiteLimiter(2, this.clock::get);
        for (int site = 0; site < 100; site++) {
            assertTrue(limiter.admit("mod.Site.run:" + site, INTERVAL).isPresent());
            assertTrue(limiter.trackedSites() <= 2);
        }
    }

    @Test
    void admitsExactlyOneReportUnderContentionAndCountsEverySuppressedHit() throws Exception {
        CallSiteLimiter limiter = new CallSiteLimiter(16, this.clock::get);
        int threads = 8;
        int hitsPerThread = 2000;
        AtomicInteger admitted = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);
        ExecutorService executor = LinenExecutors.fixed("call-site-limiter-test", threads);
        List<Future<?>> workers = new ArrayList<>();
        for (int worker = 0; worker < threads; worker++) {
            workers.add(executor.submit(() -> {
                awaitQuietly(start);
                for (int hit = 0; hit < hitsPerThread; hit++) {
                    if (limiter.admit("mod.Async.run:7", INTERVAL).isPresent()) {
                        admitted.incrementAndGet();
                    }
                }
            }));
        }
        start.countDown();
        for (Future<?> worker : workers) {
            worker.get();
        }
        assertEquals(1, admitted.get());
        this.clock.addAndGet(INTERVAL);
        assertEquals(OptionalLong.of((long) threads * hitsPerThread - 1L), limiter.admit("mod.Async.run:7", INTERVAL));
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
