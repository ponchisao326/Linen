package com.victorgponce.linen.ticks.mixin.hopper_cooldown_when_full;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.HopperCooldowns;
import com.victorgponce.linen.ticks.HopperSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Paper patch 0999 Optimize Hoppers in HopperBlockEntity
@Mixin(value = HopperBlockEntity.class, priority = 1100)
abstract class HopperBlockEntityMixin {

    @Inject(method = "ejectItems", at = @At("TAIL"))
    private static void linen$coolDownAfterFailedPush(Level level, BlockPos pos, HopperBlockEntity hopper, CallbackInfoReturnable<Boolean> cir) {
        if (HopperCooldowns.coolsAfterPush(hopper)) {
            ((HopperBlockEntityAccessor) hopper).linen$applyFullCooldown(HopperSettings.ticksPerTransfer());
        }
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
