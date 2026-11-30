package com.victorgponce.linen.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

// Paper patch 0363 Use seed based lookup for Treasure Maps
public final class SeedBiomes {

    private SeedBiomes() {
    }

    public static Holder<Biome> at(LevelReader level, BlockPos pos) {
        return level.getUncachedNoiseBiome(QuartPos.fromBlock(pos.getX()), QuartPos.fromBlock(pos.getY()), QuartPos.fromBlock(pos.getZ()));
    }
}
