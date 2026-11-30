package com.victorgponce.linen.ticks.mixin.hopper_cooldown_when_full;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.ticks.HopperCooldowns;
import com.victorgponce.linen.ticks.HopperSettings;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0999 Optimize Hoppers in HopperBlockEntity
@Mixin(value = HopperBlockEntity.class, priority = 1100)
abstract class HopperBlockEntityMixin {

    @ModifyReturnValue(method = "ejectItems", at = @At("TAIL"))
    private static boolean linen$coolDownAfterFailedPush(boolean moved, @Local(argsOnly = true) HopperBlockEntity hopper) {
        if (HopperCooldowns.coolsAfterPush(hopper)) {
            ((HopperBlockEntityAccessor) hopper).linen$applyFullCooldown(HopperSettings.ticksPerTransfer());
        }
        return moved;
    }

    @WrapOperation(method = "suckInItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryTakeInItemFromSlot(Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/world/Container;ILnet/minecraft/core/Direction;)Z"))
    private static boolean linen$coolDownAfterFailedPull(Hopper hopper, Container source, int slot, Direction face, Operation<Boolean> original) {
        boolean moved = original.call(hopper, source, slot, face);
        if (hopper instanceof HopperBlockEntity blockEntity && HopperCooldowns.coolsAfterPull(moved, blockEntity, source, slot, face, HopperBlockEntityAccessor::linen$canPullFrom)) {
            ((HopperBlockEntityAccessor) blockEntity).linen$applyFullCooldown(HopperSettings.ticksPerTransfer());
        }
        return moved;
    }
}
