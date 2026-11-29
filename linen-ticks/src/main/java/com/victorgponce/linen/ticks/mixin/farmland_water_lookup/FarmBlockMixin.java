package com.victorgponce.linen.ticks.mixin.farmland_water_lookup;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.ticks.FarmlandWater;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.FarmBlock;
import org.spongepowered.asm.mixin.Mixin;

// Paper patch 0608 Optimise BlockSoil nearby water lookup in FarmBlock
@Mixin(FarmBlock.class)
abstract class FarmBlockMixin {

    @WrapMethod(method = "isNearWater")
    private static boolean linen$scanChunksDirectly(LevelReader level, BlockPos pos, Operation<Boolean> original) {
        if (level instanceof Level loaded) {
            return FarmlandWater.isNearWater(loaded, pos);
        }
        return original.call(level, pos);
    }
}
