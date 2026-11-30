package com.victorgponce.linen.spawning.mixin.per_dimension_distances;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.spawning.DimensionDistances;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Spigot patch 0007 View Distance in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;getViewDistance()I"))
    private int linen$dimensionViewDistance(int viewDistance, @Local(argsOnly = true) ResourceKey<Level> dimension) {
        return DimensionDistances.viewDistance(dimension, viewDistance);
    }

    @ModifyExpressionValue(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/players/PlayerList;getSimulationDistance()I"))
    private int linen$dimensionSimulationDistance(int simulationDistance, @Local(argsOnly = true) ResourceKey<Level> dimension) {
        return DimensionDistances.simulationDistance(dimension, simulationDistance);
    }
}
