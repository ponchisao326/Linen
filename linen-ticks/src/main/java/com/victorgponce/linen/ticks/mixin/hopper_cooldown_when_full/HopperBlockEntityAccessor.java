package com.victorgponce.linen.ticks.mixin.hopper_cooldown_when_full;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HopperBlockEntity.class)
public interface HopperBlockEntityAccessor {

    @Invoker("setCooldown")
    void linen$applyFullCooldown(int cooldown);

    @Invoker("canTakeItemFromContainer")
    static boolean linen$canPullFrom(Container hopper, Container source, ItemStack stack, int slot, Direction face) {
        throw new AssertionError();
    }
}
