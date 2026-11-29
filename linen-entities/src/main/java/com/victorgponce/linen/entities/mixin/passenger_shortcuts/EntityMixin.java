package com.victorgponce.linen.entities.mixin.passenger_shortcuts;

import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

// Paper patch 0575 Optimize indirect passenger iteration in Entity
@Mixin(Entity.class)
abstract class EntityMixin {

    @Shadow
    private ImmutableList<Entity> passengers;

    @Inject(method = "getIndirectPassengersStream", at = @At("HEAD"), cancellable = true)
    private void linen$noIndirectPassengers(CallbackInfoReturnable<Stream<Entity>> callback) {
        if (this.passengers.isEmpty()) {
            callback.setReturnValue(Stream.empty());
        }
    }

    @Inject(method = "getIndirectPassengers", at = @At("HEAD"), cancellable = true)
    private void linen$noIndirectPassengerList(CallbackInfoReturnable<Iterable<Entity>> callback) {
        if (this.passengers.isEmpty()) {
            callback.setReturnValue(ImmutableList.of());
        }
    }

    @Inject(method = "getSelfAndPassengers", at = @At("HEAD"), cancellable = true)
    private void linen$onlySelf(CallbackInfoReturnable<Stream<Entity>> callback) {
        if (this.passengers.isEmpty()) {
            callback.setReturnValue(Stream.of((Entity) (Object) this));
        }
    }

    @Inject(method = "getPassengersAndSelf", at = @At("HEAD"), cancellable = true)
    private void linen$selfOnly(CallbackInfoReturnable<Stream<Entity>> callback) {
        if (this.passengers.isEmpty()) {
            callback.setReturnValue(Stream.of((Entity) (Object) this));
        }
    }

    @Inject(method = "hasExactlyOnePlayerPassenger", at = @At("HEAD"), cancellable = true)
    private void linen$noPlayerPassenger(CallbackInfoReturnable<Boolean> callback) {
        if (this.passengers.isEmpty()) {
            callback.setReturnValue(false);
        }
    }
}
