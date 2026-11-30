package com.victorgponce.linen.limits;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

// Paper patch 1000 Entity load save limit per chunk
public final class ChunkEntityCounter<K> {

    private final Map<K, Integer> limits;
    private final Object2IntOpenHashMap<K> counts = new Object2IntOpenHashMap<>();
    private int dropped;

    public ChunkEntityCounter(Map<K, Integer> limits) {
        this.limits = limits;
    }

    public boolean admit(K type) {
        if (type == null) {
            return true;
        }
        Integer limit = this.limits.get(type);
        if (limit == null || limit < 0) {
            return true;
        }
        int count = this.counts.getInt(type);
        if (count >= limit) {
            this.dropped++;
            return false;
        }
        this.counts.put(type, count + 1);
        return true;
    }

    public <T> List<T> keep(List<T> entries, Function<? super T, ? extends K> typeOf) {
        List<T> kept = null;
        for (int i = 0, size = entries.size(); i < size; i++) {
            T entry = entries.get(i);
            boolean admitted = this.admit(typeOf.apply(entry));
            if (kept == null && !admitted) {
                kept = new ArrayList<>(entries.subList(0, i));
            } else if (kept != null && admitted) {
                kept.add(entry);
            }
        }
        return kept == null ? entries : kept;
    }

    public int dropped() {
        return this.dropped;
    }
}
