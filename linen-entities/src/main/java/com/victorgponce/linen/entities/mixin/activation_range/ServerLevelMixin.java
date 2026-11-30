package com.victorgponce.linen.entities.mixin.activation_range;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.entities.ActivationLevel;
import com.victorgponce.linen.entities.EntityActivation;
import com.victorgponce.linen.entities.LevelActivation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.LevelEntityGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

// Spigot patch 0011 Entity Activation Range in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin implements ActivationLevel {

    @Unique
    private final LevelActivation linen$levelActivation = new LevelActivation();

    @Shadow
    protected abstract LevelEntityGetter<Entity> getEntities();

    @Override
    public LevelActivation linen$levelActivation() {
        return this.linen$levelActivation;
    }

    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/entity/EntityTickList;forEach(Ljava/util/function/Consumer;)V"))
    private void linen$activateEntities(BooleanSupplier hasTimeLeft, CallbackInfo callback) {
        EntityActivation.activateEntities((ServerLevel) (Object) this, this.getEntities(), this.linen$levelActivation);
    }

    @WrapOperation(method = "tickNonPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;tick()V"))
    private void linen$tickWhenActive(Entity entity, Operation<Void> original) {
        if (EntityActivation.isActive(entity, this.linen$levelActivation)) {
            original.call(entity);
        } else {
            EntityActivation.inactiveTick(entity, this.linen$levelActivation);
        }
    }

    @WrapOperation(method = "tickPassenger", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;rideTick()V"))
    private void linen$rideWhenActive(Entity passenger, Operation<Void> original, @Local(argsOnly = true, ordinal = 0) Entity vehicle) {
        if (EntityActivation.isActive(passenger, this.linen$levelActivation)) {
            original.call(passenger);
        } else {
            EntityActivation.inactiveRide(vehicle, passenger, this.linen$levelActivation);
        }
    }
}
