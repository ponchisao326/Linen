package com.victorgponce.linen.entities.mixin.wanted_item_sensor;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.entities.WantedItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.NearestItemSensor;
import org.spongepowered.asm.mixin.Mixin;

// Paper patch 1003 Remove streams from hot code in NearestItemSensor
@Mixin(NearestItemSensor.class)
abstract class NearestItemSensorMixin {

    @WrapMethod(method = "doTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Mob;)V")
    private void linen$filterBeforeSorting(ServerLevel level, Mob mob, Operation<Void> original) {
        mob.getBrain().setMemory(MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM, WantedItems.nearestVisible(level, mob));
    }
}
