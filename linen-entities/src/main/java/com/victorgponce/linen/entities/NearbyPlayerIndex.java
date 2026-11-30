package com.victorgponce.linen.entities;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToLongFunction;

public final class NearbyPlayerIndex<P> {

    private static final double CHUNK_SIZE = 16.0;
    private static final double EDGE_MARGIN = 1.0;
    private static final double MAX_COORDINATE = 33554432.0;
    private static final long CHUNK_COORDINATE_MASK = 0xFFFFFFFFL;
    private static final int CHUNK_Z_SHIFT = 32;

    private final ToLongFunction<? super P> chunkOf;
    private final Long2ObjectOpenHashMap<List<Entry<P>>> byChunk = new Long2ObjectOpenHashMap<>();
    private final Reference2ObjectOpenHashMap<P, Entry<P>> byPlayer = new Reference2ObjectOpenHashMap<>();
    private long nextSeq;
    private int duplicates;

    public NearbyPlayerIndex(ToLongFunction<? super P> chunkOf) {
        this.chunkOf = chunkOf;
    }

    public static long chunkKey(int chunkX, int chunkZ) {
        return ((long) chunkX & CHUNK_COORDINATE_MASK) | (((long) chunkZ & CHUNK_COORDINATE_MASK) << CHUNK_Z_SHIFT);
    }

    public boolean contains(P player) {
        return this.byPlayer.containsKey(player);
    }

    public void added(P player) {
        if (this.byPlayer.containsKey(player)) {
            this.duplicates++;
            return;
        }
        Entry<P> entry = new Entry<>(player, this.chunkOf.applyAsLong(player), this.nextSeq++);
        this.byPlayer.put(player, entry);
        this.link(entry);
    }

    public void removed(P player, List<? extends P> remaining) {
        if (this.duplicates > 0) {
            this.rebuild(remaining);
            return;
        }
        Entry<P> entry = this.byPlayer.remove(player);
        if (entry != null) {
            this.unlink(entry);
        }
    }

    public void moved(P player, long chunk) {
        Entry<P> entry = this.byPlayer.get(player);
        if (entry == null || entry.chunk == chunk) {
            return;
        }
        this.unlink(entry);
        entry.chunk = chunk;
        this.link(entry);
    }

    public List<Entry<P>> near(double x, double z, double radius) {
        return this.near(x, z, radius, this.byPlayer.size());
    }

    public List<Entry<P>> near(double x, double z, double radius, int maxCells) {
        if (this.duplicates > 0 || !(Math.abs(x) <= MAX_COORDINATE) || !(Math.abs(z) <= MAX_COORDINATE)) {
            return null;
        }
        double reach = radius + EDGE_MARGIN;
        double minX = Math.floor((x - reach) / CHUNK_SIZE);
        double maxX = Math.floor((x + reach) / CHUNK_SIZE);
        double minZ = Math.floor((z - reach) / CHUNK_SIZE);
        double maxZ = Math.floor((z + reach) / CHUNK_SIZE);
        double cells = (maxX - minX + 1.0) * (maxZ - minZ + 1.0);
        if (!(cells <= maxCells)) {
            return null;
        }
        List<Entry<P>> found = null;
        for (int chunkZ = (int) minZ; chunkZ <= (int) maxZ; chunkZ++) {
            for (int chunkX = (int) minX; chunkX <= (int) maxX; chunkX++) {
                List<Entry<P>> inChunk = this.byChunk.get(chunkKey(chunkX, chunkZ));
                if (inChunk == null) {
                    continue;
                }
                if (found == null) {
                    found = new ArrayList<>(inChunk);
                } else {
                    found.addAll(inChunk);
                }
            }
        }
        return found == null ? List.of() : found;
    }

    public boolean mirrors(List<? extends P> players) {
        if (this.duplicates > 0) {
            return false;
        }
        if (players.size() != this.byPlayer.size() || this.linkedCount() != players.size()) {
            return false;
        }
        long previousSeq = Long.MIN_VALUE;
        for (P player : players) {
            Entry<P> entry = this.byPlayer.get(player);
            if (entry == null || entry.seq <= previousSeq || entry.chunk != this.chunkOf.applyAsLong(player)) {
                return false;
            }
            List<Entry<P>> inChunk = this.byChunk.get(entry.chunk);
            if (inChunk == null || !inChunk.contains(entry)) {
                return false;
            }
            previousSeq = entry.seq;
        }
        return true;
    }

    private int linkedCount() {
        int count = 0;
        for (List<Entry<P>> inChunk : this.byChunk.values()) {
            count += inChunk.size();
        }
        return count;
    }

    private void rebuild(List<? extends P> remaining) {
        this.byChunk.clear();
        this.byPlayer.clear();
        this.duplicates = 0;
        for (P player : remaining) {
            this.added(player);
        }
    }

    private void link(Entry<P> entry) {
        List<Entry<P>> inChunk = this.byChunk.get(entry.chunk);
        if (inChunk == null) {
            inChunk = new ArrayList<>(1);
            this.byChunk.put(entry.chunk, inChunk);
        }
        inChunk.add(entry);
    }

    private void unlink(Entry<P> entry) {
        List<Entry<P>> inChunk = this.byChunk.get(entry.chunk);
        if (inChunk == null) {
            return;
        }
        inChunk.remove(entry);
        if (inChunk.isEmpty()) {
            this.byChunk.remove(entry.chunk);
        }
    }

    public static final class Entry<P> {

        private final P player;
        private final long seq;
        private long chunk;

        private Entry(P player, long chunk, long seq) {
            this.player = player;
            this.chunk = chunk;
            this.seq = seq;
        }

        public P player() {
            return this.player;
        }

        public long seq() {
            return this.seq;
        }
    }
}
