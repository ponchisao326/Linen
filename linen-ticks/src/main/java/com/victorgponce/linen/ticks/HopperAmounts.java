package com.victorgponce.linen.ticks;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

// Spigot patch 0014 Hopper Customisations
public final class HopperAmounts {

    public static final int SINGLE_ITEM = 1;

    private HopperAmounts() {
    }

    public static ItemStack settle(Container source, int slot, ItemStack slotStack, int count, int amount, int taken, ItemStack remainder) {
        int left = remainder.getCount();
        if (amount <= SINGLE_ITEM || left == 0) {
            return remainder;
        }
        if (left == taken) {
            if (count > SINGLE_ITEM && count <= taken) {
                slotStack.setCount(count);
                source.setItem(slot, slotStack);
            }
            return remainder;
        }
        slotStack.setCount(count - taken + left);
        if (count <= taken) {
            source.setItem(slot, slotStack);
        }
        return ItemStack.EMPTY;
    }

    public static boolean splitsAt(Container destination, ItemStack stack, int slot, Direction face, int amount, PlaceCheck check) {
        return amount > SINGLE_ITEM && !stack.isEmpty() && stack.getCount() > destination.getMaxStackSize() && destination.getItem(slot).isEmpty() && check.canPlace(destination, stack, slot, face);
    }

    public static ItemStack splitToLimit(Container destination, ItemStack stack) {
        return stack.split(destination.getMaxStackSize());
    }

    public static ItemStack rejoin(ItemStack leftover, ItemStack unplaced) {
        leftover.grow(unplaced.getCount());
        return leftover;
    }

    @FunctionalInterface
    public interface PlaceCheck {

        boolean canPlace(Container destination, ItemStack stack, int slot, Direction face);
    }
}
