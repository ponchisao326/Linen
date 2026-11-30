package com.victorgponce.linen.entities.mixin.nearby_player_index;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.entities.NearbyPlayerSensing;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.sensing.PlayerSensor;
import org.spongepowered.asm.mixin.Mixin;

// Paper unapplied patch 1036 Optimise nearby player retrieval in PlayerSensor
@Mixin(PlayerSensor.class)
abstract class PlayerSensorMixin {

    @WrapMethod(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;)V")
    private void linen$senseIndexedPlayers(ServerLevel level, LivingEntity entity, Operation<Void> original) {
        if (!NearbyPlayerSensing.sense(level, entity)) {
            original.call(level, entity);
        }
    }
}
