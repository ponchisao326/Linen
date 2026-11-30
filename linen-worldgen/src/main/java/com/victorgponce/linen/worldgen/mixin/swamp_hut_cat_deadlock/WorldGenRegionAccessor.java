package com.victorgponce.linen.worldgen.mixin.swamp_hut_cat_deadlock;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.chunk.status.ChunkStep;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WorldGenRegion.class)
public interface WorldGenRegionAccessor {

    @Accessor("generatingStep")
    ChunkStep linen$generatingStep();
}
