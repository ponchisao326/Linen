package com.victorgponce.linen.entities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiFunction;

// Paper patch 0986 Strip raytracing for EntityLiving hasLineOfSight
public final class LineOfSight implements BiFunction<ClipContext, BlockPos, Boolean> {

    private static final BlockHitResult CLEAR = BlockHitResult.miss(Vec3.ZERO, Direction.UP, BlockPos.ZERO);
    private static final BlockHitResult BLOCKED = new BlockHitResult(Vec3.ZERO, Direction.UP, BlockPos.ZERO, false);

    private final Level level;
    private LevelChunk chunk;
    private int chunkX;
    private int chunkZ;

    private LineOfSight(Level level) {
        this.level = level;
    }

    public static BlockHitResult clip(Level level, ClipContext context) {
        boolean blocked = BlockGetter.traverseBlocks(context.getFrom(), context.getTo(), context, new LineOfSight(level), ignored -> Boolean.FALSE);
        return blocked ? BLOCKED : CLEAR;
    }

    @Override
    public Boolean apply(ClipContext context, BlockPos pos) {
        if (this.level.isOutsideBuildHeight(pos)) {
            return null;
        }
        BlockState state = this.chunkAt(pos).getBlockState(pos);
        if (state.isAir()) {
            return null;
        }
        return context.getBlockShape(state, this.level, pos).clip(context.getFrom(), context.getTo(), pos) != null ? Boolean.TRUE : null;
    }

    private LevelChunk chunkAt(BlockPos pos) {
        int x = pos.getX() >> 4;
        int z = pos.getZ() >> 4;
        if (this.chunk == null || x != this.chunkX || z != this.chunkZ) {
            this.chunk = this.level.getChunk(x, z);
            this.chunkX = x;
            this.chunkZ = z;
        }
        return this.chunk;
    }
}
