package com.victorgponce.linen.entities.mixin.activation_range;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.EntityActivation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0990 Entity Activation Range 2.0 in PistonMovingBlockEntity
@Mixin(PistonMovingBlockEntity.class)
abstract class PistonMovingBlockEntityMixin {

    @WrapOperation(method = "moveCollidedEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(DDD)V"))
    private static void linen$immunizeBouncedEntity(Entity entity, double x, double y, double z, Operation<Void> original) {
        original.call(entity, x, y, z);
        EntityActivation.pushed(entity, EntityActivation.STICKY_PUSH_IMMUNITY);
    }
}
