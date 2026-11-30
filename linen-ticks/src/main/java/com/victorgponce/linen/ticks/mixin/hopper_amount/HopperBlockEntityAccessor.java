package com.victorgponce.linen.ticks.mixin.hopper_amount;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HopperBlockEntity.class)
public interface HopperBlockEntityAccessor {

    @Invoker("canPlaceItemInContainer")
    static boolean linen$canPlaceAmount(Container destination, ItemStack stack, int slot, Direction face) {
        throw new AssertionError();
    }
}
