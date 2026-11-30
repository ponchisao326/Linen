package com.victorgponce.linen.spawning;

import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public final class ChunkSquareIndex {

    private static final long COORDINATE_MASK = 0xFFFFFFFFL;
    private static final int Z_SHIFT = 32;

    private final int[] chunkX;
    private final int[] chunkZ;
    private final int radius;
    private final int cellSize;
    private final Long2ObjectOpenHashMap<IntArrayList> cells = new Long2ObjectOpenHashMap<>();

    public ChunkSquareIndex(int[] chunkX, int[] chunkZ, int count, int radius) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.radius = Math.max(0, radius);
        this.cellSize = 2 * this.radius + 1;
        for (int index = 0; index < count; index++) {
            long key = cellKey(Math.floorDiv(chunkX[index], this.cellSize), Math.floorDiv(chunkZ[index], this.cellSize));
            IntArrayList cell = this.cells.get(key);
            if (cell == null) {
                cell = new IntArrayList(1);
                this.cells.put(key, cell);
            }
            cell.add(index);
        }
    }

    public int radius() {
        return this.radius;
    }

    public void collect(int x, int z, IntArrayList into) {
        into.clear();
        int minCellX = Math.floorDiv(x - this.radius, this.cellSize);
        int maxCellX = Math.floorDiv(x + this.radius, this.cellSize);
        int minCellZ = Math.floorDiv(z - this.radius, this.cellSize);
        int maxCellZ = Math.floorDiv(z + this.radius, this.cellSize);
        for (int cellZ = minCellZ; cellZ <= maxCellZ; cellZ++) {
            for (int cellX = minCellX; cellX <= maxCellX; cellX++) {
                IntArrayList cell = this.cells.get(cellKey(cellX, cellZ));
                if (cell == null) {
                    continue;
                }
                for (int i = 0, size = cell.size(); i < size; i++) {
                    int index = cell.getInt(i);
                    if (Math.abs(this.chunkX[index] - x) <= this.radius && Math.abs(this.chunkZ[index] - z) <= this.radius) {
                        into.add(index);
                    }
                }
            }
        }
    }

    private static long cellKey(int cellX, int cellZ) {
        return ((long) cellX & COORDINATE_MASK) | (((long) cellZ & COORDINATE_MASK) << Z_SHIFT);
    }
}
