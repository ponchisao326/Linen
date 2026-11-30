package com.victorgponce.linen.ticks.mixin.hopper_transfer_prediction;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.ticks.HopperAccessRules;
import com.victorgponce.linen.ticks.HopperTransfers;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0999 Optimize Hoppers in HopperBlockEntity
@Mixin(HopperBlockEntity.class)
abstract class HopperBlockEntityMixin {

    @WrapOperation(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private static boolean linen$skipRejectedPush(ItemStack stack, Operation<Boolean> original, @Local(argsOnly = true) HopperBlockEntity hopper, @Local Container destination, @Local Direction face) {
        return original.call(stack) || HopperTransfers.skipsRejectedPush(hopper, destination, stack, face, HopperAccessRules.INSTANCE);
    }

    @WrapOperation(method = "suckInItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryTakeInItemFromSlot(Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/world/Container;ILnet/minecraft/core/Direction;)Z"))
    private static boolean linen$emulateRejectedPull(Hopper hopper, Container source, int slot, Direction face, Operation<Boolean> original) {
        return !HopperTransfers.emulatesRejectedPull(hopper, source, slot, face, HopperAccessRules.INSTANCE) && original.call(hopper, source, slot, face);
    }
}
