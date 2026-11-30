package com.victorgponce.linen.ticks;

import net.minecraft.core.Direction;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.TrappedChestBlockEntity;

import java.util.Set;

// Paper patch 0999 Optimize Hoppers
public final class HopperTransfers {

    private static final Set<Class<?>> PLAIN_SOURCES = Set.of(ChestBlockEntity.class, TrappedChestBlockEntity.class, BarrelBlockEntity.class, ShulkerBoxBlockEntity.class, DispenserBlockEntity.class, DropperBlockEntity.class, HopperBlockEntity.class);

    private HopperTransfers() {
    }

    public static boolean skipsRejectedPush(HopperBlockEntity hopper, Container destination, ItemStack stack, Direction face, Rules rules) {
        return hopper.getClass() == HopperBlockEntity.class && rejectsOne(destination, stack, face, rules);
    }

    public static boolean emulatesRejectedPull(Container hopper, Container source, int slot, Direction face, Rules rules) {
        Container owner = slotOwner(source, slot, rules);
        return PLAIN_SOURCES.contains(owner.getClass()) && emulatePull(hopper, source, owner, slot, face, rules);
    }

    static boolean rejectsOne(Container destination, ItemStack stack, Direction face, Rules rules) {
        int count = stack.getCount();
        stack.setCount(1);
        try {
            return !accepts(destination, stack, face, rules);
        } finally {
            stack.setCount(count);
        }
    }

    static Container slotOwner(Container source, int slot, Rules rules) {
        if (source.getClass() != CompoundContainer.class) {
            return source;
        }
        CompoundContainer compound = (CompoundContainer) source;
        Container first = rules.firstHalf(compound);
        return slot < first.getContainerSize() ? first : rules.secondHalf(compound);
    }

    static boolean emulatePull(Container hopper, Container source, Container owner, int slot, Direction face, Rules rules) {
        ItemStack stack = source.getItem(slot);
        if (stack.isEmpty() || !rules.canTake(hopper, source, stack, slot, face)) {
            return true;
        }
        if (!rejectsOne(hopper, stack, null, rules)) {
            return false;
        }
        int count = stack.getCount();
        stack.shrink(1);
        if (!(owner instanceof HopperBlockEntity)) {
            owner.setChanged();
        }
        stack.setCount(count);
        if (count == 1) {
            source.setItem(slot, stack);
        }
        return true;
    }

    private static boolean accepts(Container destination, ItemStack stack, Direction face, Rules rules) {
        if (destination instanceof WorldlyContainer worldly && face != null) {
            for (int slot : worldly.getSlotsForFace(face)) {
                if (acceptsAt(destination, stack, slot, face, rules)) {
                    return true;
                }
            }
            return false;
        }
        int size = destination.getContainerSize();
        for (int slot = 0; slot < size; slot++) {
            if (acceptsAt(destination, stack, slot, face, rules)) {
                return true;
            }
        }
        return false;
    }

    private static boolean acceptsAt(Container destination, ItemStack stack, int slot, Direction face, Rules rules) {
        ItemStack existing = destination.getItem(slot);
        if (!rules.canPlace(destination, stack, slot, face)) {
            return false;
        }
        if (existing.isEmpty()) {
            return true;
        }
        return rules.canMerge(existing, stack) && Math.min(stack.getCount(), stack.getMaxStackSize() - existing.getCount()) > 0;
    }

    public interface Rules {

        boolean canPlace(Container container, ItemStack stack, int slot, Direction face);

        boolean canTake(Container hopper, Container container, ItemStack stack, int slot, Direction face);

        boolean canMerge(ItemStack existing, ItemStack incoming);

        Container firstHalf(CompoundContainer container);

        Container secondHalf(CompoundContainer container);
    }
}
