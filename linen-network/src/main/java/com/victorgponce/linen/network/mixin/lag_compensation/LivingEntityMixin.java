package com.victorgponce.linen.network.mixin.lag_compensation;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.network.LagCompensation;
import com.victorgponce.linen.network.NetworkFeatures;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 1026 Lag compensation ticks in LivingEntity
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

    @Shadow
    protected ItemStack useItem;

    @Shadow
    protected int useItemRemaining;

    @Unique
    private long linen$useStartNanos;

    @Unique
    private int linen$useTotalTicks = LagCompensation.NOT_TIMED;

    @Inject(method = "startUsingItem", at = @At("TAIL"))
    private void linen$timeItemUse(InteractionHand hand, CallbackInfo callback) {
        this.linen$useStartNanos = System.nanoTime();
        this.linen$useTotalTicks = this.useItemRemaining;
    }

    @Inject(method = "stopUsingItem", at = @At("TAIL"))
    private void linen$forgetItemUse(CallbackInfo callback) {
        this.linen$useTotalTicks = LagCompensation.NOT_TIMED;
    }

    @ModifyExpressionValue(method = "updateUsingItem", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/LivingEntity;useItemRemaining:I", opcode = Opcodes.GETFIELD))
    private int linen$finishOverdueEating(int remaining, @Local(argsOnly = true) ItemStack stack) {
        if (stack.useOnRelease() || !this.useItem.has(DataComponents.FOOD) || !NetworkFeatures.LAG_COMPENSATE_EATING.get()) {
            return remaining;
        }
        long nanosPerTick = ((LivingEntity) (Object) this).level().tickRateManager().nanosecondsPerTick();
        return LagCompensation.remainingUseTicks(remaining, this.linen$useStartNanos, this.linen$useTotalTicks, System.nanoTime(), nanosPerTick);
    }
}
