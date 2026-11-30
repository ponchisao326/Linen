package com.victorgponce.linen.ticks;

import com.victorgponce.linen.ticks.mixin.hopper_transfer_prediction.CompoundContainerAccessor;
import com.victorgponce.linen.ticks.mixin.hopper_transfer_prediction.HopperBlockEntityAccessor;
import net.minecraft.core.Direction;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public final class HopperAccessRules implements HopperTransfers.Rules {

    public static final HopperAccessRules INSTANCE = new HopperAccessRules();

    private HopperAccessRules() {
    }

    @Override
    public boolean canPlace(Container container, ItemStack stack, int slot, Direction face) {
        return HopperBlockEntityAccessor.linen$canPlaceItemInContainer(container, stack, slot, face);
    }

    @Override
    public boolean canTake(Container hopper, Container container, ItemStack stack, int slot, Direction face) {
        return HopperBlockEntityAccessor.linen$canTakeItemFromContainer(hopper, container, stack, slot, face);
    }

    @Override
    public boolean canMerge(ItemStack existing, ItemStack incoming) {
        return HopperBlockEntityAccessor.linen$canMergeItems(existing, incoming);
    }

    @Override
    public int transferAmount() {
        return HopperSettings.itemsPerTransfer();
    }

    @Override
    public Container firstHalf(CompoundContainer container) {
        return ((CompoundContainerAccessor) container).linen$container1();
    }

    @Override
    public Container secondHalf(CompoundContainer container) {
        return ((CompoundContainerAccessor) container).linen$container2();
    }
}
