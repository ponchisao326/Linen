package com.victorgponce.linen.ticks;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperCooldownsTest {

    private static final int TRIALS = 4000;

    private static Method tryTakeInItemFromSlot;
    private static Method canTakeItemFromContainer;
    private static List<ItemStack> templates;

    @BeforeAll
    static void bootstrap() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        tryTakeInItemFromSlot = HopperBlockEntity.class.getDeclaredMethod("tryTakeInItemFromSlot", Hopper.class, Container.class, int.class, Direction.class);
        tryTakeInItemFromSlot.setAccessible(true);
        canTakeItemFromContainer = HopperBlockEntity.class.getDeclaredMethod("canTakeItemFromContainer", Container.class, Container.class, ItemStack.class, int.class, Direction.class);
        canTakeItemFromContainer.setAccessible(true);
        templates = List.of(new ItemStack(Items.STONE), new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COAL), new ItemStack(Items.BUCKET), new ItemStack(Items.WATER_BUCKET));
    }

    @Test
    void coolsDownAfterAPushOnlyWhileTheHopperHoldsItems() {
        HopperBlockEntity hopper = new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
        assertFalse(HopperCooldowns.coolsAfterPush(hopper));
        hopper.setItem(3, new ItemStack(Items.STONE, 2));
        assertTrue(HopperCooldowns.coolsAfterPush(hopper));
    }

    @Test
    void coolsDownExactlyWhenPaperWouldAfterAVanillaPull() throws ReflectiveOperationException {
        Random random = new Random(999L);
        int cooled = 0;
        int ineligible = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            HopperBlockEntity hopper = new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
            fill(hopper, random, 0.2);
            Container source = randomSource(random);
            fill(source, random, 0.3);
            int slot = random.nextInt(source.getContainerSize());
            ItemStack before = source.getItem(slot);
            boolean eligible = !before.isEmpty() && canTake(hopper, source, before, slot, Direction.DOWN);

            boolean moved = (boolean) tryTakeInItemFromSlot.invoke(null, hopper, source, slot, Direction.DOWN);
            boolean cools = HopperCooldowns.coolsAfterPull(moved, hopper, source, slot, Direction.DOWN, HopperCooldownsTest::canTake);

            assertEquals(eligible && !moved, cools, "trial " + trial);
            if (cools) {
                cooled++;
            }
            if (!eligible) {
                ineligible++;
            }
        }
        assertTrue(cooled > TRIALS / 10, "cooled " + cooled);
        assertTrue(ineligible > TRIALS / 10, "ineligible " + ineligible);
    }

    @Test
    void neverCoolsDownAfterASuccessfulPull() {
        HopperBlockEntity hopper = new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
        ChestBlockEntity chest = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        chest.setItem(0, new ItemStack(Items.STONE, 3));
        assertFalse(HopperCooldowns.coolsAfterPull(true, hopper, chest, 0, Direction.DOWN, HopperCooldownsTest::canTake));
        assertTrue(HopperCooldowns.coolsAfterPull(false, hopper, chest, 0, Direction.DOWN, HopperCooldownsTest::canTake));
        assertFalse(HopperCooldowns.coolsAfterPull(false, hopper, chest, 1, Direction.DOWN, HopperCooldownsTest::canTake));
    }

    private static Container randomSource(Random random) {
        return switch (random.nextInt(4)) {
            case 0 -> new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
            case 1 -> new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState());
            case 2 -> new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()), new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()));
            default -> new PickySource(3 + random.nextInt(6));
        };
    }

    private static void fill(Container container, Random random, double emptyChance) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (random.nextDouble() < emptyChance) {
                continue;
            }
            ItemStack template = templates.get(random.nextInt(templates.size()));
            int count = random.nextBoolean() ? template.getMaxStackSize() : 1 + random.nextInt(template.getMaxStackSize());
            container.setItem(slot, template.copyWithCount(count));
        }
    }

    private static final class PickySource extends SimpleContainer implements WorldlyContainer {

        private PickySource(int size) {
            super(size);
        }

        @Override
        public int[] getSlotsForFace(Direction face) {
            int[] slots = new int[this.getContainerSize()];
            for (int slot = 0; slot < slots.length; slot++) {
                slots[slot] = slot;
            }
            return slots;
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction face) {
            return true;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
            return slot % 2 == 0 || stack.is(Items.BUCKET);
        }
    }

    private static boolean canTake(Container hopper, Container source, ItemStack stack, int slot, Direction face) {
        try {
            return (boolean) canTakeItemFromContainer.invoke(null, hopper, source, stack, slot, face);
        } catch (IllegalAccessException | InvocationTargetException failure) {
            throw new IllegalStateException(failure);
        }
    }
}
