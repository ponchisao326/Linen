package com.victorgponce.linen.entities;

import java.util.HashMap;
import java.util.Map;

public final class ExposureMemo<K> {

    private final Map<K, Float> remembered = new HashMap<>();
    private int scopes;

    public void open() {
        this.scopes++;
    }

    public void close() {
        if (--this.scopes == 0) {
            this.remembered.clear();
        }
    }

    public void clear() {
        this.remembered.clear();
    }

    public float scoped(K key, Exposure exposure) {
        return this.scopes > 0 ? this.remember(key, exposure) : exposure.compute();
    }

    public float remember(K key, Exposure exposure) {
        Float known = this.remembered.get(key);
        if (known != null) {
            return known;
        }
        float computed = exposure.compute();
        this.remembered.put(key, computed);
        return computed;
    }

    @FunctionalInterface
    public interface Exposure {
        float compute();
    }
}
