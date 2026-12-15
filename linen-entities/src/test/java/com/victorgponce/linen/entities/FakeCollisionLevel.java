package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class FakeCollisionLevel implements CollisionGetter {

    private static final int MIN_Y = -64;
    private static final int HEIGHT = 384;

    private final Map<BlockPos, BlockState> states = new HashMap<>();
    private final Set<Long> unloaded = new HashSet<>();
    private final Set<BlockPos> reads = new HashSet<>();
    private final WorldBorder border = new WorldBorder();

    FakeCollisionLevel set(BlockPos pos, BlockState state) {
        this.states.put(pos.immutable(), state);
        return this;
    }

    FakeCollisionLevel unload(int chunkX, int chunkZ) {
        this.unloaded.add(ChunkPos.asLong(chunkX, chunkZ));
        return this;
    }

    FakeCollisionLevel load(int chunkX, int chunkZ) {
        this.unloaded.remove(ChunkPos.asLong(chunkX, chunkZ));
        return this;
    }

    Set<BlockPos> reads() {
        return this.reads;
    }

    void forgetReads() {
        this.reads.clear();
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.border;
    }

    @Override
    public BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
        return this.unloaded.contains(ChunkPos.asLong(chunkX, chunkZ)) ? null : this;
    }

    @Override
    public List<VoxelShape> getEntityCollisions(Entity entity, AABB box) {
        return List.of();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        return null;
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        this.reads.add(pos.immutable());
        return this.states.getOrDefault(pos, Blocks.AIR.defaultBlockState());
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        return this.getBlockState(pos).getFluidState();
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public int getMinBuildHeight() {
        return MIN_Y;
    }
}
