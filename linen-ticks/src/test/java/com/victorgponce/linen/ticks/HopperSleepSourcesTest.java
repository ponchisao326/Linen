package com.victorgponce.linen.ticks;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperSleepSourcesTest {

    private static final BlockPos LEFT = new BlockPos(4, 70, -3);
    private static final BlockPos RIGHT = new BlockPos(5, 70, -3);

    private static HopperSleepSources.Halves halves;

    @BeforeAll
    static void bootstrap() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        Field first = CompoundContainer.class.getDeclaredField("container1");
        Field second = CompoundContainer.class.getDeclaredField("container2");
        first.setAccessible(true);
        second.setAccessible(true);
        halves = new ReflectiveHalves(first, second);
    }

    @Test
    void emptyPlainContainersAreWatchedAtTheirPosition() {
        assertArrayEquals(new long[]{LEFT.asLong()}, HopperSleepSources.idlePositions(chest(LEFT), halves));
        assertArrayEquals(new long[]{LEFT.asLong()}, HopperSleepSources.idlePositions(new BarrelBlockEntity(LEFT, Blocks.BARREL.defaultBlockState()), halves));
        assertArrayEquals(new long[]{LEFT.asLong()}, HopperSleepSources.idlePositions(hopper(LEFT), halves));
    }

    @Test
    void containersWithItemsOrLootAreNotIdle() {
        ChestBlockEntity stocked = chest(LEFT);
        stocked.setItem(26, new ItemStack(Items.STONE));
        ChestBlockEntity looted = chest(LEFT);
        looted.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace("chests/simple_dungeon")));

        assertEquals(0, HopperSleepSources.idlePositions(stocked, halves).length);
        assertEquals(0, HopperSleepSources.idlePositions(looted, halves).length);
    }

    @Test
    void containersOutsideTheWatchableSetAreNotIdle() {
        FurnaceBlockEntity furnace = new FurnaceBlockEntity(LEFT, Blocks.FURNACE.defaultBlockState());

        assertEquals(0, HopperSleepSources.idlePositions(furnace, halves).length);
    }

    @Test
    void doubleChestsAreWatchedAtBothHalvesAndOnlyWhenBothAreEmpty() {
        ChestBlockEntity left = chest(LEFT);
        ChestBlockEntity right = chest(RIGHT);
        CompoundContainer both = new CompoundContainer(left, right);

        assertArrayEquals(new long[]{LEFT.asLong(), RIGHT.asLong()}, HopperSleepSources.idlePositions(both, halves));
        right.setItem(0, new ItemStack(Items.STONE));
        assertEquals(0, HopperSleepSources.idlePositions(both, halves).length);
    }

    @Test
    void onlyEmptyPlainHoppersCanSleep() {
        HopperBlockEntity empty = hopper(LEFT);
        HopperBlockEntity stocked = hopper(LEFT);
        stocked.setItem(4, new ItemStack(Items.STONE));

        assertTrue(HopperSleepSources.idleHopper(empty));
        assertFalse(HopperSleepSources.idleHopper(stocked));
        assertFalse(HopperSleepSources.idleHopper(new HopperBlockEntity(LEFT, Blocks.HOPPER.defaultBlockState()) {
        }));
    }

    private static ChestBlockEntity chest(BlockPos pos) {
        return new ChestBlockEntity(pos, Blocks.CHEST.defaultBlockState());
    }

    private static HopperBlockEntity hopper(BlockPos pos) {
        return new HopperBlockEntity(pos, Blocks.HOPPER.defaultBlockState());
    }

    private record ReflectiveHalves(Field first, Field second) implements HopperSleepSources.Halves {

        @Override
        public Container first(CompoundContainer container) {
            return read(this.first, container);
        }

        @Override
        public Container second(CompoundContainer container) {
            return read(this.second, container);
        }

        private static Container read(Field field, CompoundContainer container) {
            try {
                return (Container) field.get(container);
            } catch (IllegalAccessException failure) {
                throw new IllegalStateException(failure);
            }
        }
    }
}
