package com.victorgponce.linen.entities;

import java.util.function.LongPredicate;

public final class BlockChangeNotes {

    private static final int CAPACITY = 8;

    private final long[] positions = new long[CAPACITY];
    private int size;
    private boolean overflowed;

    public void note(long position) {
        if (this.overflowed) {
            return;
        }
        for (int i = 0; i < this.size; i++) {
            if (this.positions[i] == position) {
                return;
            }
        }
        if (this.size == CAPACITY) {
            this.overflowed = true;
            return;
        }
        this.positions[this.size++] = position;
    }

    public boolean isEmpty() {
        return this.size == 0 && !this.overflowed;
    }

    public boolean drain(LongPredicate affectsPath) {
        boolean affected = this.overflowed;
        for (int i = 0; i < this.size && !affected; i++) {
            affected = affectsPath.test(this.positions[i]);
        }
        this.size = 0;
        this.overflowed = false;
        return affected;
    }
}
