package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.victorgponce.linen.ticks.HopperSleep;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityInLevelCallback;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityMixin {

    @Shadow
    private EntityInLevelCallback levelCallback;

    @Inject(method = "setBoundingBox", at = @At("TAIL"))
    private void linen$wakeHoppersOnMove(AABB box, CallbackInfo ci) {
        if (this.levelCallback != EntityInLevelCallback.NULL) {
            HopperSleep.wakeNear((Entity) (Object) this);
        }
    }

    @Inject(method = "setLevelCallback", at = @At("TAIL"))
    private void linen$wakeHoppersOnArrival(EntityInLevelCallback callback, CallbackInfo ci) {
        if (callback != EntityInLevelCallback.NULL) {
            HopperSleep.wakeNear((Entity) (Object) this);
        }
    }
}
