package com.victorgponce.linen.worldgen;

import java.util.function.Supplier;

// Paper patch 0675 Fix swamp hut cat generation deadlock
public final class RegionScope<R, S, C> {

    private final ThreadLocal<Active<R>> current = new ThreadLocal<>();
    private final Regions<R, S, C> regions;

    public RegionScope(Regions<R, S, C> regions) {
        this.regions = regions;
    }

    public <T> T during(R region, Object reader, Supplier<T> lookup) {
        Active<R> previous = this.current.get();
        this.current.set(new Active<>(region, reader));
        try {
            return lookup.get();
        } finally {
            if (previous == null) {
                this.current.remove();
            } else {
                this.current.set(previous);
            }
        }
    }

    public C chunk(Object reader, int chunkX, int chunkZ, S status) {
        Active<R> active = this.current.get();
        if (active == null || active.reader() != reader) {
            return null;
        }
        R region = active.region();
        int distance = this.regions.distance(region, chunkX, chunkZ);
        if (distance >= this.regions.dependencyCount(region) || !this.regions.allows(region, distance, status)) {
            return null;
        }
        return this.regions.chunk(region, chunkX, chunkZ, status);
    }

    public interface Regions<R, S, C> {

        int distance(R region, int chunkX, int chunkZ);

        int dependencyCount(R region);

        boolean allows(R region, int distance, S status);

        C chunk(R region, int chunkX, int chunkZ, S status);
    }

    private record Active<R>(R region, Object reader) {
    }
}
