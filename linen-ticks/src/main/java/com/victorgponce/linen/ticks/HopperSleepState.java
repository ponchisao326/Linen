package com.victorgponce.linen.ticks;

import net.minecraft.world.level.block.entity.HopperBlockEntity;

public record HopperSleepState(HopperSleepIndex<HopperBlockEntity> index, int epoch, HopperWatch watch) {
}
