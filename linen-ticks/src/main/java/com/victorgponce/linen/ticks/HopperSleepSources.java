package com.victorgponce.linen.ticks;

import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;

import java.util.Set;

public final class HopperSleepSources {

    private static final Set<Class<?>> WATCHABLE = Set.of(ChestBlockEntity.class, TrappedChestBlockEntity.class, BarrelBlockEntity.class, ShulkerBoxBlockEntity.class, DispenserBlockEntity.class, DropperBlockEntity.class, HopperBlockEntity.class);
    private static final long[] NOT_IDLE = new long[0];

    private HopperSleepSources() {
    }

    public static boolean idleHopper(HopperBlockEntity hopper) {
        return hopper.getClass() == HopperBlockEntity.class && idle(hopper);
    }

    public static long[] idlePositions(Container source, Halves halves) {
        if (source.getClass() != CompoundContainer.class) {
            return idle(source) ? new long[]{position(source)} : NOT_IDLE;
        }
        CompoundContainer compound = (CompoundContainer) source;
        Container first = halves.first(compound);
        Container second = halves.second(compound);
        return idle(first) && idle(second) ? new long[]{position(first), position(second)} : NOT_IDLE;
    }

    private static boolean idle(Container container) {
        return WATCHABLE.contains(container.getClass()) && ((RandomizableContainerBlockEntity) container).getLootTable() == null && container.isEmpty();
    }

    private static long position(Container container) {
        return ((BlockEntity) container).getBlockPos().asLong();
    }

    public interface Halves {

        Container first(CompoundContainer container);

        Container second(CompoundContainer container);
    }
}
