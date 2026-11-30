package com.victorgponce.linen.ticks.mixin.hopper_ignore_occluding_blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(HopperBlockEntity.class)
public interface HopperBlockEntityAccessor {

    @Invoker("getBlockContainer")
    static Container linen$blockContainerAt(Level level, BlockPos pos, BlockState state) {
        throw new AssertionError();
    }
}
