package com.victorgponce.linen.ticks.mixin.hopper_customisations;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.HopperSettings;
import com.victorgponce.linen.ticks.HopperTimings;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.BooleanSupplier;

// Spigot patch 0014 Hopper Customisations in HopperBlockEntity
@Mixin(HopperBlockEntity.class)
abstract class HopperBlockEntityMixin {

    @WrapOperation(method = "pushItemsTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryMoveItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;Ljava/util/function/BooleanSupplier;)Z"))
    private static boolean linen$coolDownAfterFailedCheck(Level level, BlockPos pos, BlockState state, HopperBlockEntity hopper, BooleanSupplier suckIn, Operation<Boolean> original) {
        boolean moved = original.call(level, pos, state, hopper, suckIn);
        int cooldown = HopperTimings.checkCooldown(moved, HopperSettings.ticksPerCheck());
        if (cooldown != HopperTimings.KEEP_COOLDOWN) {
            ((HopperBlockEntityAccessor) hopper).linen$applyCustomCooldown(cooldown);
        }
        return moved;
    }

    @ModifyArg(method = "tryMoveItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"))
    private static int linen$transferCooldown(int vanillaCooldown) {
        return HopperSettings.ticksPerTransfer();
    }

    @ModifyArg(method = "tryMoveInItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"))
    private static int linen$destinationTransferCooldown(int vanillaCooldown) {
        return HopperTimings.destinationCooldown(vanillaCooldown, HopperSettings.ticksPerTransfer());
    }
}
