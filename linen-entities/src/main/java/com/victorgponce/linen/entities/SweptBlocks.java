package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class SweptBlocks {

    private static final double COLLISION_MARGIN = 1.0E-7;
    private static final double SUPPORT_DEPTH = 1.0E-6;

    private final BlockPos.MutableBlockPos cell = new BlockPos.MutableBlockPos();
    private final BlockPos.MutableBlockPos blockedCell = new BlockPos.MutableBlockPos();
    private BlockState blockedState;
    private BlockState[] states = new BlockState[0];
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;
    private BlockGetter chunk;
    private long chunkKey;

    public boolean capture(CollisionGetter level, AABB box, AABB sweep) {
        this.minX = Math.min(lowCell(box.minX), lowCell(sweep.minX));
        this.minY = Math.min(lowCell(box.minY - SUPPORT_DEPTH), lowCell(sweep.minY));
        this.minZ = Math.min(lowCell(box.minZ), lowCell(sweep.minZ));
        this.maxX = Math.max(highCell(box.maxX), highCell(sweep.maxX));
        this.maxY = Math.max(highCell(box.minY), highCell(sweep.maxY));
        this.maxZ = Math.max(highCell(box.maxZ), highCell(sweep.maxZ));
        int size = (this.maxX - this.minX + 1) * (this.maxY - this.minY + 1) * (this.maxZ - this.minZ + 1);
        if (this.states.length != size) {
            this.states = new BlockState[size];
        }
        boolean fixedShapes = true;
        int index = 0;
        this.chunk = null;
        this.blockedState = null;
        scan:
        for (int x = this.minX; x <= this.maxX; x++) {
            for (int z = this.minZ; z <= this.maxZ; z++) {
                BlockGetter column = this.chunkAt(level, x, z);
                for (int y = this.minY; y <= this.maxY; y++) {
                    BlockState state = column == null ? null : column.getBlockState(this.cell.set(x, y, z));
                    if (!hasFixedShape(state)) {
                        this.blockedCell.set(x, y, z);
                        this.blockedState = state;
                        fixedShapes = false;
                        break scan;
                    }
                    this.states[index++] = state;
                }
            }
        }
        this.chunk = null;
        return fixedShapes;
    }

    public boolean isUnchanged(CollisionGetter level) {
        boolean unchanged = true;
        int index = 0;
        this.chunk = null;
        scan:
        for (int x = this.minX; x <= this.maxX; x++) {
            for (int z = this.minZ; z <= this.maxZ; z++) {
                BlockGetter column = this.chunkAt(level, x, z);
                for (int y = this.minY; y <= this.maxY; y++) {
                    BlockState state = column == null ? null : column.getBlockState(this.cell.set(x, y, z));
                    if (state != this.states[index++]) {
                        unchanged = false;
                        break scan;
                    }
                }
            }
        }
        this.chunk = null;
        return unchanged;
    }

    public boolean isStillBlocked(CollisionGetter level) {
        if (this.blockedState == null) {
            return false;
        }
        BlockGetter column = level.getChunkForCollisions(this.blockedCell.getX() >> 4, this.blockedCell.getZ() >> 4);
        return column != null && column.getBlockState(this.blockedCell) == this.blockedState;
    }

    private BlockGetter chunkAt(CollisionGetter level, int x, int z) {
        int chunkX = x >> 4;
        int chunkZ = z >> 4;
        long key = ChunkPos.asLong(chunkX, chunkZ);
        if (this.chunk == null || this.chunkKey != key) {
            this.chunk = level.getChunkForCollisions(chunkX, chunkZ);
            this.chunkKey = key;
        }
        return this.chunk;
    }

    private static boolean hasFixedShape(BlockState state) {
        if (state == null) {
            return true;
        }
        Block block = state.getBlock();
        return !block.hasDynamicShape() && BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE);
    }

    private static int lowCell(double min) {
        return Mth.floor(min - COLLISION_MARGIN) - 1;
    }

    private static int highCell(double max) {
        return Mth.floor(max + COLLISION_MARGIN) + 1;
    }
}
