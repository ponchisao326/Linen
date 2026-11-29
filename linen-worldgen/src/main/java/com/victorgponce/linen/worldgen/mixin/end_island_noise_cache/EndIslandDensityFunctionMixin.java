package com.victorgponce.linen.worldgen.mixin.end_island_noise_cache;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.worldgen.EndIslandNoiseCache;
import net.minecraft.world.level.levelgen.synth.SimplexNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0436 Significantly improve performance of the end generation in DensityFunctions
@Mixin(targets = "net.minecraft.world.level.levelgen.DensityFunctions$EndIslandDensityFunction")
abstract class EndIslandDensityFunctionMixin {

    @WrapOperation(method = "getHeightValue", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/synth/SimplexNoise;getValue(DD)D"))
    private static double linen$cachedNoise(SimplexNoise noise, double x, double z, Operation<Double> original) {
        double cached = EndIslandNoiseCache.lookup(noise, x, z);
        if (!Double.isNaN(cached)) {
            return cached;
        }
        double value = original.call(noise, x, z);
        EndIslandNoiseCache.store(noise, x, z, value);
        return value;
    }
}
