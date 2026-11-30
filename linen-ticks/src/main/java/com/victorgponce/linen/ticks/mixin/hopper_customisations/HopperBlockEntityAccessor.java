package com.victorgponce.linen.ticks.mixin.hopper_customisations;

import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HopperBlockEntity.class)
public interface HopperBlockEntityAccessor {

    @Invoker("setCooldown")
    void linen$applyCustomCooldown(int cooldown);
}
