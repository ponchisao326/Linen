package com.victorgponce.linen.ticks;

import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

// Paper patch 0999 Optimize Hoppers
public final class HopperCooldowns {

    private HopperCooldowns() {
    }

    public static boolean coolsAfterPush(Container hopper) {
        return !hopper.isEmpty();
    }

    public static boolean coolsAfterPull(boolean moved, Container hopper, Container source, int slot, Direction face, PullCheck check) {
        if (moved) {
            return false;
        }
        ItemStack stack = source.getItem(slot);
        return !stack.isEmpty() && check.canTake(hopper, source, stack, slot, face);
    }

    @FunctionalInterface
    public interface PullCheck {

        boolean canTake(Container hopper, Container source, ItemStack stack, int slot, Direction face);
    }
}
