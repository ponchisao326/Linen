package com.victorgponce.linen.limits.mixin.entity_collision_cap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.victorgponce.linen.limits.CollisionBudget;
import com.victorgponce.linen.limits.CollisionCounter;
import com.victorgponce.linen.limits.LimitsSettings;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0126 Cap Entity Collisions in LivingEntity
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin implements CollisionCounter {

    @Unique
    private int linen$collisions;

    @Override
    public int linen$collisions() {
        return this.linen$collisions;
    }

    @Override
    public void linen$setCollisions(int collisions) {
        this.linen$collisions = collisions;
    }

    @WrapOperation(method = "pushEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;doPush(Lnet/minecraft/world/entity/Entity;)V"))
    private void linen$capCollisions(LivingEntity pusher, Entity pushed, Operation<Void> original, @Share("started") LocalBooleanRef started, @Share("max") LocalIntRef max) {
        if (!started.get()) {
            started.set(true);
            max.set(LimitsSettings.MAX_ENTITY_COLLISIONS.get());
            CollisionBudget.begin(this, max.get());
        }
        if (CollisionBudget.tryPush(this, pushed, max.get())) {
            original.call(pusher, pushed);
        }
    }
}
