package com.victorgponce.linen.spawning;

import com.victorgponce.linen.common.concurrent.LinenExecutors;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class AsyncSpawnSlotTest {

    private static final long SNAPSHOT_TICK = 40;
    private static final long NEXT_TICK = SNAPSHOT_TICK + 1;
    private static final List<String> LIVE = List.of("zombie", "cow", "squid");
    private static final String SYNC_FROM_LIVE = "sync zombie,cow,squid";
    private static final String SYNC_FROM_NOTHING = "sync ";
    private static final String CUT_SHORT = "cut short";
    private static final String COMPLETE = "complete";
    private static final String TEST_WORKER = "mob-spawning-test";
    private static final long SEED = 7_331L;
    private static final int MOBS = 300;
    private static final int AREA_CHUNKS = 20;
    private static final int PLAYERS = 6;
    private static final double PLAYER_AREA_BLOCKS = 320.0;
    private static final int[] LIMITS = {15, 10, 5};

    private final ManualExecutor executor = new ManualExecutor();
    private final List<Throwable> reported = new ArrayList<>();
    private final AsyncSpawnSlot<String> slot = new AsyncSpawnSlot<>(this.executor, this.reported::add);

    @Test
    void onlyAResultFromThePreviousTickIsFresh() {
        assertTrue(AsyncSpawnSlot.isFresh(SNAPSHOT_TICK, NEXT_TICK));
        assertFalse(AsyncSpawnSlot.isFresh(SNAPSHOT_TICK, SNAPSHOT_TICK));
        assertFalse(AsyncSpawnSlot.isFresh(SNAPSHOT_TICK, NEXT_TICK + 1));
    }

    @Test
    void aFreshResultIsAdoptedWithoutReadingLiveEntities() {
        assertTrue(this.slot.submit(SNAPSHOT_TICK, superseded -> COMPLETE));
        this.executor.runAll();

        Iterable<String> passed = this.slot.entities(NEXT_TICK, () -> fail("live entities were read"));

        assertEquals(List.of(), passed);
        assertEquals("adopted complete", consume(this.slot, passed));
        assertTrue(this.slot.canSubmit());
    }

    @Test
    void aStaleResultFallsBackToLiveEntities() {
        this.slot.submit(SNAPSHOT_TICK, superseded -> COMPLETE);
        this.executor.runAll();

        Iterable<String> passed = this.slot.entities(NEXT_TICK + 1, () -> LIVE);

        assertEquals(LIVE, passed);
        assertEquals(SYNC_FROM_LIVE, consume(this.slot, passed));
        assertTrue(this.slot.canSubmit());
        assertEquals(List.of(), this.reported);
    }

    @Test
    void aResultStillInFlightIsSupersededWithoutBlockingAndHoldsBackTheNextSnapshot() {
        AtomicReference<String> computed = new AtomicReference<>();
        this.slot.submit(SNAPSHOT_TICK, superseded -> record(computed, superseded));

        Iterable<String> passed = this.slot.entities(NEXT_TICK, () -> LIVE);

        assertEquals(LIVE, passed);
        assertEquals(SYNC_FROM_LIVE, consume(this.slot, passed));
        assertFalse(this.slot.canSubmit());
        assertFalse(this.slot.submit(NEXT_TICK, superseded -> "second"));
        assertEquals(1, this.executor.queued());

        this.executor.runAll();

        assertEquals(CUT_SHORT, computed.get());
        assertTrue(this.slot.canSubmit());
        Iterable<String> later = this.slot.entities(NEXT_TICK + 1, () -> LIVE);
        assertEquals(LIVE, later);
        assertEquals(SYNC_FROM_LIVE, consume(this.slot, later));
    }

    @Test
    void aSupersededJobStopsReadingItsSnapshot() throws Exception {
        ExecutorService worker = LinenExecutors.fixed(TEST_WORKER, 1);
        AsyncSpawnSlot<Integer> counting = new AsyncSpawnSlot<>(worker, this.reported::add);
        CountDownLatch firstRead = new CountDownLatch(1);
        CountDownLatch superseding = new CountDownLatch(1);
        AtomicInteger read = new AtomicInteger();
        counting.submit(SNAPSHOT_TICK, superseded -> {
            Iterator<String> mobs = new SnapshotIterable<>(new String[] {"zombie", "cow", "squid", "bat"}, superseded).iterator();
            while (mobs.hasNext()) {
                mobs.next();
                if (read.incrementAndGet() == 1) {
                    firstRead.countDown();
                    awaitQuietly(superseding);
                }
            }
            return read.get();
        });

        firstRead.await();
        assertEquals(LIVE, counting.entities(NEXT_TICK, () -> LIVE));
        superseding.countDown();
        worker.submit(() -> { }).get();

        assertEquals(1, read.get());
        assertTrue(counting.canSubmit());
    }

    @Test
    void aWorkerFailureFallsBackIsReportedOnceAndNeverStopsLaterSnapshots() {
        IllegalStateException first = new IllegalStateException("first");
        this.slot.submit(SNAPSHOT_TICK, superseded -> {
            throw first;
        });
        this.executor.runAll();

        assertEquals(SYNC_FROM_LIVE, consume(this.slot, this.slot.entities(NEXT_TICK, () -> LIVE)));
        assertEquals(List.of(first), this.reported);

        assertTrue(this.slot.submit(NEXT_TICK, superseded -> {
            throw new LinkageError("second");
        }));
        this.executor.runAll();

        assertEquals(SYNC_FROM_LIVE, consume(this.slot, this.slot.entities(NEXT_TICK + 1, () -> LIVE)));
        assertEquals(List.of(first), this.reported);

        assertTrue(this.slot.submit(NEXT_TICK + 1, superseded -> "recovered"));
        this.executor.runAll();

        assertEquals("adopted recovered", consume(this.slot, this.slot.entities(NEXT_TICK + 2, () -> LIVE)));
    }

    @Test
    void aRejectedSubmitFallsBackAndLeavesTheSlotFree() {
        AsyncSpawnSlot<String> stopped = new AsyncSpawnSlot<>(command -> {
            throw new RejectedExecutionException("stopped");
        }, this.reported::add);

        assertFalse(stopped.submit(SNAPSHOT_TICK, superseded -> COMPLETE));

        assertTrue(stopped.canSubmit());
        assertEquals(1, this.reported.size());
        assertEquals(SYNC_FROM_LIVE, consume(stopped, stopped.entities(NEXT_TICK, () -> LIVE)));
    }

    @Test
    void anUnsupportedCalculatorCountsLiveEntitiesInsteadOfTheSkippedOnes() {
        this.slot.submit(SNAPSHOT_TICK, superseded -> COMPLETE);
        this.executor.runAll();
        Iterable<String> passed = this.slot.entities(NEXT_TICK, () -> LIVE);
        assertEquals(List.of(), passed);

        assertTrue(this.slot.latchUnsupported());

        assertEquals(SYNC_FROM_LIVE, consume(this.slot, passed));
        assertFalse(this.slot.latchUnsupported());
        assertFalse(this.slot.canSubmit());
        assertFalse(this.slot.submit(NEXT_TICK, superseded -> COMPLETE));
        assertEquals(0, this.executor.queued());
        Iterable<String> later = this.slot.entities(NEXT_TICK + 1, () -> LIVE);
        assertEquals(LIVE, later);
        assertEquals(SYNC_FROM_LIVE, consume(this.slot, later));
    }

    @Test
    void latchingWhileAJobRunsSupersedesIt() {
        AtomicReference<String> computed = new AtomicReference<>();
        this.slot.submit(SNAPSHOT_TICK, superseded -> record(computed, superseded));

        this.slot.latchUnsupported();
        this.executor.runAll();

        assertEquals(CUT_SHORT, computed.get());
        assertEquals(LIVE, this.slot.entities(NEXT_TICK, () -> LIVE));
    }

    @Test
    void withoutAClaimTheVanillaArgumentsArePassedThrough() {
        assertEquals(SYNC_FROM_NOTHING, consume(this.slot, List.of()));
        assertEquals(SYNC_FROM_LIVE, consume(this.slot, LIVE));
    }

    @Test
    void theFirstTickAfterAFreezeCountsSynchronously() {
        this.slot.submit(SNAPSHOT_TICK, superseded -> "before freeze");
        this.executor.runAll();
        long unfrozen = SNAPSHOT_TICK + 20;

        assertEquals(SYNC_FROM_LIVE, consume(this.slot, this.slot.entities(unfrozen, () -> LIVE)));

        assertTrue(this.slot.submit(unfrozen, superseded -> "after freeze"));
        this.executor.runAll();
        assertEquals("adopted after freeze", consume(this.slot, this.slot.entities(unfrozen + 1, () -> LIVE)));
    }

    @Test
    void twoLevelsNeverShareAJob() {
        AsyncSpawnSlot<String> overworld = new AsyncSpawnSlot<>(this.executor, this.reported::add);
        AsyncSpawnSlot<String> nether = new AsyncSpawnSlot<>(this.executor, this.reported::add);

        assertTrue(overworld.submit(SNAPSHOT_TICK, superseded -> "overworld"));
        assertTrue(nether.submit(SNAPSHOT_TICK, superseded -> "nether"));
        assertFalse(overworld.submit(SNAPSHOT_TICK, superseded -> "overworld again"));
        assertEquals(2, this.executor.queued());

        this.executor.runNext();

        assertEquals("adopted overworld", consume(overworld, overworld.entities(NEXT_TICK, () -> LIVE)));
        assertEquals(SYNC_FROM_LIVE, consume(nether, nether.entities(NEXT_TICK, () -> LIVE)));
        assertTrue(overworld.canSubmit());
        assertFalse(nether.canSubmit());
        assertTrue(overworld.submit(NEXT_TICK, superseded -> "overworld next"));

        this.executor.runAll();

        assertEquals("adopted overworld next", consume(overworld, overworld.entities(NEXT_TICK + 1, () -> LIVE)));
        assertEquals(SYNC_FROM_LIVE, consume(nether, nether.entities(NEXT_TICK + 1, () -> LIVE)));
        assertTrue(nether.canSubmit());
    }

    @Test
    void theAsyncCountEqualsTheSyncCountOfTheSameSnapshot() throws Exception {
        Random random = new Random(SEED);
        FakeMob[] snapshot = new FakeMob[MOBS];
        for (int i = 0; i < MOBS; i++) {
            snapshot[i] = new FakeMob(random.nextInt(-AREA_CHUNKS, AREA_CHUNKS + 1), random.nextInt(-AREA_CHUNKS, AREA_CHUNKS + 1), random.nextInt(LIMITS.length));
        }
        double[] x = new double[PLAYERS];
        double[] z = new double[PLAYERS];
        boolean[] spectator = new boolean[PLAYERS];
        for (int i = 0; i < PLAYERS; i++) {
            x[i] = random.nextDouble(-PLAYER_AREA_BLOCKS, PLAYER_AREA_BLOCKS);
            z[i] = random.nextDouble(-PLAYER_AREA_BLOCKS, PLAYER_AREA_BLOCKS);
            spectator[i] = i == 0;
        }
        ExecutorService worker = LinenExecutors.fixed(TEST_WORKER, 1);
        AsyncSpawnSlot<Census> async = new AsyncSpawnSlot<>(worker, this.reported::add);

        assertTrue(async.submit(SNAPSHOT_TICK, superseded -> Census.of(new SnapshotIterable<>(snapshot, superseded), new NearbyPlayerCaps(x, z, spectator, PLAYERS, LIMITS.length))));
        worker.submit(() -> { }).get();
        assertEquals(List.of(), async.entities(NEXT_TICK, List::of));
        Census adopted = async.state(List.of(), List::of, source -> fail("counted on the server thread"), computed -> computed);

        Census sync = Census.of(Arrays.asList(snapshot), new NearbyPlayerCaps(x, z, spectator, PLAYERS, LIMITS.length));
        assertEquals(sync, adopted);
        assertTrue(sync.room().contains(true));
        assertTrue(sync.room().contains(false));
        assertEquals(List.of(), this.reported);
    }

    private static String consume(AsyncSpawnSlot<String> slot, Iterable<String> passed) {
        return slot.state(passed, () -> LIVE, source -> "sync " + String.join(",", source), computed -> "adopted " + computed);
    }

    private static String record(AtomicReference<String> computed, BooleanSupplier superseded) {
        computed.set(superseded.getAsBoolean() ? CUT_SHORT : COMPLETE);
        return computed.get();
    }

    private static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    private record FakeMob(int chunkX, int chunkZ, int category) {
    }

    private record Census(List<Integer> categories, List<Boolean> room) {

        static Census of(Iterable<FakeMob> mobs, NearbyPlayerCaps caps) {
            int[] counts = new int[LIMITS.length];
            for (FakeMob mob : mobs) {
                counts[mob.category()]++;
                caps.addMob(mob.chunkX(), mob.chunkZ(), mob.category());
            }
            List<Boolean> room = new ArrayList<>();
            for (int chunkX = -AREA_CHUNKS; chunkX <= AREA_CHUNKS; chunkX++) {
                for (int chunkZ = -AREA_CHUNKS; chunkZ <= AREA_CHUNKS; chunkZ++) {
                    for (int category = 0; category < LIMITS.length; category++) {
                        room.add(caps.canSpawn(chunkX, chunkZ, category, LIMITS[category]));
                    }
                }
            }
            return new Census(Arrays.stream(counts).boxed().toList(), room);
        }
    }
}
