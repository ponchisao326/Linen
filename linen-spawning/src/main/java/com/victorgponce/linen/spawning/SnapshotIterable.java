package com.victorgponce.linen.spawning;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.BooleanSupplier;

public final class SnapshotIterable<T> implements Iterable<T> {

    private final T[] items;
    private final BooleanSupplier superseded;

    public SnapshotIterable(T[] items, BooleanSupplier superseded) {
        this.items = items;
        this.superseded = superseded;
    }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {

            private int next;

            @Override
            public boolean hasNext() {
                return this.next < SnapshotIterable.this.items.length && !SnapshotIterable.this.superseded.getAsBoolean();
            }

            @Override
            public T next() {
                if (!this.hasNext()) {
                    throw new NoSuchElementException();
                }
                return SnapshotIterable.this.items[this.next++];
            }
        };
    }
}
