package com.victorgponce.linen.worldgen;

import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;

// Paper patch 0436 Significantly improve performance of the end generation in DensityFunctions
public final class EndIslandNoiseCache {

    private static final int CAPACITY = 8192;
    private static final int MASK = CAPACITY - 1;
    private static final long EMPTY_KEY = Long.MIN_VALUE;
    private static final ThreadLocal<Map<SimplexNoise, Table>> TABLES = ThreadLocal.withInitial(WeakHashMap::new);

    private EndIslandNoiseCache() {
    }

    public static double lookup(SimplexNoise noise, double x, double z) {
        Table table = TABLES.get().get(noise);
        if (table == null) {
            return Double.NaN;
        }
        long key = ChunkPos.asLong((int) x, (int) z);
        int slot = slot(key);
        return table.keys[slot] == key ? table.values[slot] : Double.NaN;
    }

    public static void store(SimplexNoise noise, double x, double z, double value) {
        Table table = TABLES.get().computeIfAbsent(noise, ignored -> new Table());
        long key = ChunkPos.asLong((int) x, (int) z);
        int slot = slot(key);
        table.keys[slot] = key;
        table.values[slot] = value;
    }

    private static int slot(long key) {
        return (int) HashCommon.mix(key) & MASK;
    }

    private static final class Table {

        private final long[] keys = new long[CAPACITY];
        private final double[] values = new double[CAPACITY];

        private Table() {
            Arrays.fill(this.keys, EMPTY_KEY);
        }
    }
}
