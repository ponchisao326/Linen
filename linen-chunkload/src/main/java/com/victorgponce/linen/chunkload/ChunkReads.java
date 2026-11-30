package com.victorgponce.linen.chunkload;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;

// Paper patch 0009 MC Utils
public final class ChunkReads {

    private static final double MOVE_EPSILON = 1.0E-7;
    private static final int MOVE_MARGIN_BLOCKS = 3;

    private ChunkReads() {
    }

    public static <L> boolean loadedAt(L level, ChunkProbe<? super L> probe, BlockPos pos) {
        return probe.isLoaded(level, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
    }

    public static <L> boolean loadedAt(L level, ChunkProbe<? super L> probe, double x, double z) {
        return probe.isLoaded(level, SectionPos.blockToSectionCoord(Mth.floor(x)), SectionPos.blockToSectionCoord(Mth.floor(z)));
    }

    public static <L extends LevelHeightAccessor> boolean readableWithoutLoading(L level, ChunkProbe<? super L> probe, BlockPos pos) {
        return level.isOutsideBuildHeight(pos) || loadedAt(level, probe, pos);
    }

    public static <L> boolean loadedAndInBounds(L level, ChunkProbe<? super L> probe, WorldBorder border, BlockPos pos) {
        return border.isWithinBounds(pos) && loadedAt(level, probe, pos);
    }

    public static <L> boolean loadedAndInBounds(L level, ChunkProbe<? super L> probe, WorldBorder border, BlockPos pos, ChunkPos held) {
        return border.isWithinBounds(pos) && loadedAt(level, probe, pos, held);
    }

    public static <L extends LevelHeightAccessor> boolean readableInBounds(L level, ChunkProbe<? super L> probe, WorldBorder border, BlockPos pos, ChunkPos held) {
        return border.isWithinBounds(pos) && (level.isOutsideBuildHeight(pos) || loadedAt(level, probe, pos, held));
    }

    private static <L> boolean loadedAt(L level, ChunkProbe<? super L> probe, BlockPos pos, ChunkPos held) {
        int chunkX = SectionPos.blockToSectionCoord(pos.getX());
        int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
        return chunkX == held.x && chunkZ == held.z || probe.isLoaded(level, chunkX, chunkZ);
    }

    public static <L> boolean loadedForMove(L level, ChunkProbe<? super L> probe, AABB box) {
        int minChunkX = SectionPos.blockToSectionCoord(Mth.floor(box.minX - MOVE_EPSILON) - MOVE_MARGIN_BLOCKS);
        int maxChunkX = SectionPos.blockToSectionCoord(Mth.floor(box.maxX + MOVE_EPSILON) + MOVE_MARGIN_BLOCKS);
        int minChunkZ = SectionPos.blockToSectionCoord(Mth.floor(box.minZ - MOVE_EPSILON) - MOVE_MARGIN_BLOCKS);
        int maxChunkZ = SectionPos.blockToSectionCoord(Mth.floor(box.maxZ + MOVE_EPSILON) + MOVE_MARGIN_BLOCKS);
        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                if (!probe.isLoaded(level, chunkX, chunkZ)) {
                    return false;
                }
            }
        }
        return true;
    }
}
