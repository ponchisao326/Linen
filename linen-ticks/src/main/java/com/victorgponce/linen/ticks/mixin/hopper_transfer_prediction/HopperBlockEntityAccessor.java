package com.victorgponce.linen.ticks.mixin.hopper_transfer_prediction;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HopperBlockEntity.class)
public interface HopperBlockEntityAccessor {

    @Invoker("canPlaceItemInContainer")
    static boolean linen$canPlaceItemInContainer(Container container, ItemStack stack, int slot, Direction face) {
        throw new AssertionError();
    }

    @Invoker("canTakeItemFromContainer")
    static boolean linen$canTakeItemFromContainer(Container hopper, Container container, ItemStack stack, int slot, Direction face) {
        throw new AssertionError();
    }

    @Invoker("canMergeItems")
    static boolean linen$canMergeItems(ItemStack existing, ItemStack incoming) {
        throw new AssertionError();
    }
}
