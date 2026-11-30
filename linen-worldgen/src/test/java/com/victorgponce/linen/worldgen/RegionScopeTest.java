package com.victorgponce.linen.worldgen;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RegionScopeTest {

    private static final int STARTS = 1;
    private static final int REFERENCES = 2;
    private static final int CARVERS = 6;
    private static final List<Integer> FEATURES_STEP = List.of(CARVERS, CARVERS, STARTS, STARTS);

    private final Object structures = new Object();
    private final RegionScope<FakeRegion, Integer, String> scope = new RegionScope<>(new FakeRegions());

    private String readDuring(FakeRegion region, int chunkX, int chunkZ) {
        return this.scope.during(region, this.structures, () -> this.scope.chunk(this.structures, chunkX, chunkZ, REFERENCES));
    }

    @Test
    void readsFromTheOriginalWhenNoRegionIsActive() {
        assertNull(this.scope.chunk(this.structures, 0, 0, REFERENCES));
    }

    @Test
    void readsTheCenterAndItsNeighboursFromTheRegion() {
        FakeRegion region = new FakeRegion("swamp", 10, -4, FEATURES_STEP);

        assertEquals("swamp 10 -4", readDuring(region, 10, -4));
        assertEquals("swamp 11 -5", readDuring(region, 11, -5));
    }

    @Test
    void readsFromTheOriginalWhereTheStepOnlyAllowsAnEarlierStatus() {
        FakeRegion region = new FakeRegion("swamp", 10, -4, FEATURES_STEP);

        assertNull(readDuring(region, 12, -4));
        assertNull(readDuring(region, 10, -1));
    }

    @Test
    void readsFromTheOriginalBeyondTheRegionWithoutAskingForAMissingDependency() {
        FakeRegion region = new FakeRegion("swamp", 10, -4, FEATURES_STEP);

        assertNull(readDuring(region, 14, -4));
        assertNull(readDuring(region, 10, 40));
    }

    @Test
    void readsFromTheOriginalForAnotherReader() {
        FakeRegion region = new FakeRegion("swamp", 0, 0, FEATURES_STEP);

        String chunk = this.scope.during(region, this.structures, () -> this.scope.chunk(new Object(), 0, 0, REFERENCES));

        assertNull(chunk);
    }

    @Test
    void restoresTheOuterRegionAfterANestedLookup() {
        FakeRegion outer = new FakeRegion("outer", 0, 0, FEATURES_STEP);
        FakeRegion inner = new FakeRegion("inner", 0, 0, FEATURES_STEP);

        String chunks = this.scope.during(outer, this.structures, () -> readDuring(inner, 0, 0) + " then " + this.scope.chunk(this.structures, 0, 0, REFERENCES));

        assertEquals("inner 0 0 then outer 0 0", chunks);
        assertNull(this.scope.chunk(this.structures, 0, 0, REFERENCES));
    }

    @Test
    void clearsTheRegionWhenTheLookupThrows() {
        FakeRegion region = new FakeRegion("swamp", 0, 0, FEATURES_STEP);

        assertThrows(IllegalStateException.class, () -> this.scope.during(region, this.structures, () -> {
            throw new IllegalStateException("generation failed");
        }));

        assertNull(this.scope.chunk(this.structures, 0, 0, REFERENCES));
    }

    @Test
    void keepsTheRegionToTheThreadThatEnteredIt() {
        FakeRegion region = new FakeRegion("swamp", 0, 0, FEATURES_STEP);

        String other = this.scope.during(region, this.structures, () -> CompletableFuture.supplyAsync(() -> this.scope.chunk(this.structures, 0, 0, REFERENCES)).join());

        assertNull(other);
    }

    private record FakeRegion(String name, int centerX, int centerZ, List<Integer> allowedByDistance) {
    }

    private static final class FakeRegions implements RegionScope.Regions<FakeRegion, Integer, String> {

        @Override
        public int distance(FakeRegion region, int chunkX, int chunkZ) {
            return Math.max(Math.abs(chunkX - region.centerX()), Math.abs(chunkZ - region.centerZ()));
        }

        @Override
        public int dependencyCount(FakeRegion region) {
            return region.allowedByDistance().size();
        }

        @Override
        public boolean allows(FakeRegion region, int distance, Integer status) {
            return status <= region.allowedByDistance().get(distance);
        }

        @Override
        public String chunk(FakeRegion region, int chunkX, int chunkZ, Integer status) {
            return region.name() + " " + chunkX + " " + chunkZ;
        }
    }
}
