package com.victorgponce.linen.ticks.mixin.hopper_amount;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.victorgponce.linen.ticks.HopperAmounts;
import com.victorgponce.linen.ticks.HopperSettings;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Spigot patch 0014 Hopper Customisations in HopperBlockEntity
@Mixin(HopperBlockEntity.class)
abstract class HopperBlockEntityMixin {

    @ModifyArg(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;removeItem(II)Lnet/minecraft/world/item/ItemStack;"), index = 1)
    private static int linen$pushAmount(int vanillaAmount) {
        return HopperSettings.itemsPerTransfer();
    }

    @ModifyArg(method = "tryTakeInItemFromSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;removeItem(II)Lnet/minecraft/world/item/ItemStack;"), index = 1)
    private static int linen$pullAmount(int vanillaAmount) {
        return HopperSettings.itemsPerTransfer();
    }

    @WrapOperation(method = {"ejectItems", "tryTakeInItemFromSlot"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;"), require = 2)
    private static ItemStack linen$settlePartialTransfer(Container source, Container destination, ItemStack moved, Direction face, Operation<ItemStack> original, @Local(ordinal = 0) ItemStack slotStack, @Local(ordinal = 0) int slot, @Local(ordinal = 1) int count) {
        int taken = moved.getCount();
        return HopperAmounts.settle(source, slot, slotStack, count, HopperSettings.itemsPerTransfer(), taken, original.call(source, destination, moved, face));
    }

    @WrapOperation(method = "addItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryMoveInItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/core/Direction;)Lnet/minecraft/world/item/ItemStack;"), require = 2)
    private static ItemStack linen$moveWithinStackLimit(Container from, Container to, ItemStack stack, int slot, Direction face, Operation<ItemStack> original) {
        if (!HopperAmounts.splitsAt(to, stack, slot, face, HopperSettings.itemsPerTransfer(), HopperBlockEntityAccessor::linen$canPlaceAmount)) {
            return original.call(from, to, stack, slot, face);
        }
        ItemStack part = HopperAmounts.splitToLimit(to, stack);
        return HopperAmounts.rejoin(stack, original.call(from, to, part, slot, face));
    }
}
