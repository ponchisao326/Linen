package com.victorgponce.linen.ticks;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

import java.util.Arrays;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public final class HopperSleepIndex<T> {

    private final Long2ObjectOpenHashMap<Object> watchers = new Long2ObjectOpenHashMap<>();
    private final Long2ObjectOpenHashMap<Object> columns = new Long2ObjectOpenHashMap<>();
    private int epoch;

    public int epoch() {
        return this.epoch;
    }

    public void sync(int current) {
        if (this.epoch != current) {
            this.watchers.clear();
            this.columns.clear();
            this.epoch = current;
        }
    }

    public boolean isEmpty() {
        return this.watchers.isEmpty();
    }

    public boolean watchesEntities() {
        return !this.columns.isEmpty();
    }

    public int watchedPositions() {
        return this.watchers.size();
    }

    public int watchedColumns() {
        return this.columns.size();
    }

    public void watch(long position, T value) {
        add(this.watchers, position, value);
    }

    public void unwatch(long position, T value) {
        remove(this.watchers, position, value);
    }

    public void watchColumn(long column, T value) {
        add(this.columns, column, value);
    }

    public void unwatchColumn(long column, T value) {
        remove(this.columns, column, value);
    }

    public void forEachAt(long position, Consumer<T> action) {
        Object found = this.watchers.get(position);
        if (found instanceof Object[] values) {
            for (Object value : values) {
                action.accept(cast(value));
            }
        } else if (found != null) {
            action.accept(cast(found));
        }
    }

    public <C> void forEachInColumn(long column, C context, BiConsumer<T, C> action) {
        Object found = this.columns.get(column);
        if (found instanceof Object[] values) {
            for (Object value : values) {
                action.accept(cast(value), context);
            }
        } else if (found != null) {
            action.accept(cast(found), context);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T cast(Object value) {
        return (T) value;
    }

    private static void add(Long2ObjectOpenHashMap<Object> map, long key, Object value) {
        Object found = map.get(key);
        if (found == null) {
            map.put(key, value);
        } else if (found instanceof Object[] values) {
            if (indexOf(values, value) < 0) {
                Object[] grown = Arrays.copyOf(values, values.length + 1);
                grown[values.length] = value;
                map.put(key, grown);
            }
        } else if (found != value) {
            map.put(key, new Object[]{found, value});
        }
    }

    private static void remove(Long2ObjectOpenHashMap<Object> map, long key, Object value) {
        Object found = map.get(key);
        if (found == value) {
            map.remove(key);
        } else if (found instanceof Object[] values) {
            removeFromGroup(map, key, values, value);
        }
    }

    private static void removeFromGroup(Long2ObjectOpenHashMap<Object> map, long key, Object[] values, Object value) {
        int index = indexOf(values, value);
        if (index < 0) {
            return;
        }
        if (values.length == 2) {
            map.put(key, values[1 - index]);
            return;
        }
        Object[] shrunk = new Object[values.length - 1];
        System.arraycopy(values, 0, shrunk, 0, index);
        System.arraycopy(values, index + 1, shrunk, index, values.length - index - 1);
        map.put(key, shrunk);
    }

    private static int indexOf(Object[] values, Object value) {
        for (int index = 0; index < values.length; index++) {
            if (values[index] == value) {
                return index;
            }
        }
        return -1;
    }
}
