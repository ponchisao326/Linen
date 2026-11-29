package com.victorgponce.linen.entities.mixin.explosion_exposure_once;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.ExplosionExposure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0981 Moonrise optimisation patches in Explosion
@Mixin(Explosion.class)
abstract class ExplosionMixin {

    @WrapMethod(method = "explode")
    private void linen$rememberExposureForThisExplosion(Operation<Void> original) {
        ExplosionExposure.openExplosion();
        try {
            original.call();
        } finally {
            ExplosionExposure.closeExplosion();
        }
    }

    @WrapOperation(method = "explode", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Explosion;getSeenPercent(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;)F"))
    private float linen$reuseKnockbackExposure(Vec3 center, Entity entity, Operation<Float> original) {
        return ExplosionExposure.withinExplosion(center, entity, () -> original.call(center, entity));
    }
}
