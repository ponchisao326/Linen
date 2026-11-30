package com.victorgponce.linen.ticks;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperTransfersTest {

    private static final int TRIALS = 6000;
    private static final Direction[] FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};

    private static ReflectiveRules rules;
    private static Method tryTakeInItemFromSlot;
    private static List<ItemStack> templates;

    @BeforeAll
    static void bootstrap() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        rules = new ReflectiveRules();
        tryTakeInItemFromSlot = HopperBlockEntity.class.getDeclaredMethod("tryTakeInItemFromSlot", Hopper.class, Container.class, int.class, Direction.class);
        tryTakeInItemFromSlot.setAccessible(true);
        ItemStack named = new ItemStack(Items.STONE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Sorted"));
        ItemStack shortStone = new ItemStack(Items.STONE);
        shortStone.set(DataComponents.MAX_STACK_SIZE, 8);
        templates = List.of(new ItemStack(Items.STONE), named, shortStone, new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COAL), new ItemStack(Items.BUCKET), new ItemStack(Items.SHULKER_BOX));
    }

    @Test
    void predictsTheVanillaInsertionOutcomeOnRandomDestinations() {
        Random random = new Random(999L);
        int rejected = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            Container destination = randomDestination(random);
            Direction face = FACES[random.nextInt(FACES.length)];
            ItemStack stack = randomStack(random, 1);
            int count = stack.getCount();
            Snapshot before = Snapshot.of(destination);

            boolean rejects = HopperTransfers.rejectsOne(destination, stack, face, rules);

            assertEquals(count, stack.getCount());
            before.assertUnchanged(destination);
            ItemStack remainder = HopperBlockEntity.addItem(hopper(), destination, stack.copyWithCount(1), face);
            assertEquals(!remainder.isEmpty(), rejects, "trial " + trial + " into " + destination.getClass().getSimpleName() + " through " + face);
            if (rejects) {
                rejected++;
            }
        }
        assertTrue(rejected > TRIALS / 5, "rejected " + rejected);
        assertTrue(rejected < TRIALS * 4 / 5, "rejected " + rejected);
    }

    @Test
    void predictsTheVanillaInsertionOutcomeOfSeveralItemsOnRandomDestinations() {
        Random random = new Random(14L);
        int rejected = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            Container destination = randomDestination(random);
            Direction face = FACES[random.nextInt(FACES.length)];
            ItemStack stack = randomStack(random, 1);
            int moved = 1 + random.nextInt(stack.getCount());
            int count = stack.getCount();
            Snapshot before = Snapshot.of(destination);

            boolean rejects = HopperTransfers.rejects(destination, stack, face, moved, rules);

            assertEquals(count, stack.getCount());
            before.assertUnchanged(destination);
            ItemStack remainder = HopperBlockEntity.addItem(hopper(), destination, stack.copyWithCount(moved), face);
            assertEquals(remainder.getCount() == moved, rejects, "trial " + trial + " moving " + moved + " into " + destination.getClass().getSimpleName() + " through " + face);
            if (rejects) {
                rejected++;
            }
        }
        assertTrue(rejected > TRIALS / 5, "rejected " + rejected);
        assertTrue(rejected < TRIALS * 4 / 5, "rejected " + rejected);
    }

    @Test
    void leavesPullsToVanillaWhenHoppersMoveSeveralItems() throws ReflectiveOperationException {
        ReflectiveRules several = new ReflectiveRules(4);
        HopperBlockEntity full = hopper();
        for (int slot = 0; slot < full.getContainerSize(); slot++) {
            full.setItem(slot, new ItemStack(Items.ENDER_PEARL, 16));
        }
        ChestBlockEntity chest = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        chest.setItem(1, new ItemStack(Items.STONE, 7));

        assertFalse(HopperTransfers.emulatesRejectedPull(full, chest, 1, Direction.DOWN, several));
        assertTrue(HopperTransfers.emulatesRejectedPull(full, chest, 1, Direction.DOWN, rules));
        assertEquals(7, chest.getItem(1).getCount());
    }

    @Test
    void leavesARejectedPullCooledDownAfterTheEmulation() {
        HopperBlockEntity full = hopper();
        for (int slot = 0; slot < full.getContainerSize(); slot++) {
            full.setItem(slot, new ItemStack(Items.ENDER_PEARL, 16));
        }
        ChestBlockEntity chest = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        chest.setItem(1, new ItemStack(Items.STONE, 7));

        assertTrue(HopperTransfers.emulatesRejectedPull(full, chest, 1, Direction.DOWN, rules));
        assertTrue(HopperCooldowns.coolsAfterPull(false, full, chest, 1, Direction.DOWN, rules::canTake));
        assertTrue(HopperTransfers.emulatesRejectedPull(full, chest, 2, Direction.DOWN, rules));
        assertFalse(HopperCooldowns.coolsAfterPull(false, full, chest, 2, Direction.DOWN, rules::canTake));
    }

    @Test
    void replaysTheVanillaFailedPullSideEffectsInOrder() throws ReflectiveOperationException {
        Random random = new Random(1999L);
        int emulated = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            long seed = random.nextLong();
            PullSetup ours = new PullSetup(seed);
            PullSetup vanilla = new PullSetup(seed);
            String untouched = ours.state();

            Container owner = HopperTransfers.slotOwner(ours.source, ours.slot, rules);
            boolean handled = HopperTransfers.emulatePull(ours.hopper, ours.source, owner, ours.slot, Direction.DOWN, rules);
            boolean moved = (boolean) tryTakeInItemFromSlot.invoke(null, vanilla.hopper, vanilla.source, vanilla.slot, Direction.DOWN);

            if (handled) {
                emulated++;
                assertFalse(moved, "trial " + trial);
                assertEquals(vanilla.state(), ours.state(), "trial " + trial);
                assertEquals(vanilla.trace, ours.trace, "trial " + trial);
            } else {
                assertTrue(moved, "trial " + trial);
                assertEquals(untouched, ours.state(), "trial " + trial);
                assertEquals(List.of(), ours.trace, "trial " + trial);
            }
        }
        assertTrue(emulated > TRIALS / 5, "emulated " + emulated);
        assertTrue(emulated < TRIALS * 4 / 5, "emulated " + emulated);
    }

    @Test
    void resolvesTheChestHalfThatOwnsTheSlot() {
        ChestBlockEntity first = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        ChestBlockEntity second = new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
        CompoundContainer compound = new CompoundContainer(first, second);

        assertSame(first, HopperTransfers.slotOwner(compound, 26, rules));
        assertSame(second, HopperTransfers.slotOwner(compound, 27, rules));
        assertSame(first, HopperTransfers.slotOwner(first, 3, rules));
    }

    @Test
    void emulatesOnlyPlainVanillaSources() {
        assertTrue(rejectedPullFrom(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState())));
        assertTrue(rejectedPullFrom(new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()), new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState()))));
        assertTrue(rejectedPullFrom(new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState())));
        assertFalse(rejectedPullFrom(new SimpleContainer(27)));
        assertFalse(rejectedPullFrom(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()) {
        }));
        assertFalse(rejectedPullFrom(new CompoundContainer(new SimpleContainer(27), new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()))));
    }

    @Test
    void skipsPushesOnlyFromPlainHoppers() {
        SimpleContainer destination = new SimpleContainer(new ItemStack(Items.ENDER_PEARL, 16));
        ItemStack stone = new ItemStack(Items.STONE, 5);
        HopperBlockEntity custom = new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState()) {
        };

        assertTrue(HopperTransfers.skipsRejectedPush(hopper(), destination, stone, Direction.UP, rules));
        assertFalse(HopperTransfers.skipsRejectedPush(custom, destination, stone, Direction.UP, rules));
        assertFalse(HopperTransfers.skipsRejectedPush(hopper(), new SimpleContainer(1), stone, Direction.UP, rules));
    }

    private static boolean rejectedPullFrom(Container source) {
        HopperBlockEntity full = hopper();
        for (int slot = 0; slot < full.getContainerSize(); slot++) {
            full.setItem(slot, new ItemStack(Items.ENDER_PEARL, 16));
        }
        ItemStack stone = new ItemStack(Items.STONE, 7);
        source.setItem(1, stone);
        boolean handled = HopperTransfers.emulatesRejectedPull(full, source, 1, Direction.DOWN, rules);
        assertSame(stone, source.getItem(1));
        assertEquals(7, stone.getCount());
        return handled;
    }

    private static HopperBlockEntity hopper() {
        return new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
    }

    private static Container randomDestination(Random random) {
        Container destination = switch (random.nextInt(8)) {
            case 0 -> new SimpleContainer(1 + random.nextInt(9));
            case 1 -> new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
            case 2 -> new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState());
            case 3 -> new CrafterBlockEntity(BlockPos.ZERO, Blocks.CRAFTER.defaultBlockState());
            case 4 -> new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()), new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()));
            case 5 -> hopper();
            case 6 -> new SingleItemShelf(1 + random.nextInt(6));
            default -> new SidedContainer(1 + random.nextInt(9));
        };
        fill(destination, random, random.nextInt(4) == 0 ? 0.35 : 0.0, 6);
        if (destination instanceof CrafterBlockEntity crafter) {
            for (int slot = 0; slot < crafter.getContainerSize(); slot++) {
                if (random.nextInt(3) == 0) {
                    crafter.setSlotState(slot, false);
                }
            }
        }
        return destination;
    }

    private static void fill(Container container, Random random, double emptyChance, int fullBias) {
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (random.nextDouble() < emptyChance) {
                continue;
            }
            ItemStack stack = randomStack(random, fullBias);
            container.setItem(slot, stack);
            if (random.nextInt(20) == 0) {
                container.getItem(slot).setCount(stack.getMaxStackSize() + 1);
            }
        }
    }

    private static ItemStack randomStack(Random random, int fullBias) {
        ItemStack template = templates.get(random.nextInt(templates.size()));
        int max = template.getMaxStackSize();
        int roll = random.nextInt(2 + fullBias);
        int count = roll == 0 ? 1 : roll == 1 ? 1 + random.nextInt(max) : max;
        return template.copyWithCount(count);
    }

    private static String describe(Container container, List<ItemStack> initial) {
        StringBuilder state = new StringBuilder();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            state.append(stack.getCount()).append(' ').append(stack.getItem()).append(stack.getComponentsPatch()).append(stack == initial.get(slot) ? " same" : " other").append(';');
        }
        return state.toString();
    }

    private static List<ItemStack> contents(Container container) {
        List<ItemStack> contents = new ArrayList<>();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            contents.add(container.getItem(slot));
        }
        return contents;
    }

    private static String counts(Container container) {
        StringBuilder counts = new StringBuilder();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            counts.append(container.getItem(slot).getCount()).append(',');
        }
        return counts.toString();
    }

    private record Snapshot(List<ItemStack> stacks, List<Integer> counts) {

        static Snapshot of(Container container) {
            List<ItemStack> stacks = contents(container);
            return new Snapshot(stacks, stacks.stream().map(ItemStack::getCount).toList());
        }

        void assertUnchanged(Container container) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                assertSame(this.stacks.get(slot), container.getItem(slot));
                assertEquals(this.counts.get(slot), container.getItem(slot).getCount());
            }
        }
    }

    private static final class PullSetup {

        private final List<String> trace = new ArrayList<>();
        private final HopperBlockEntity hopper;
        private final Container source;
        private final int slot;
        private final List<ItemStack> initialHopper;
        private final List<ItemStack> initialSource;

        private PullSetup(long seed) {
            Random random = new Random(seed);
            this.hopper = hopper();
            fill(this.hopper, random, 0.08, 2);
            this.source = switch (random.nextInt(5)) {
                case 0 -> new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("chest", this);
                    }
                };
                case 1 -> new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("shulker", this);
                    }
                };
                case 2 -> new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("hopper", this);
                    }
                };
                case 3 -> new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("first", this);
                    }
                }, new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("second", this);
                    }
                });
                default -> new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState()) {
                    @Override
                    public void setChanged() {
                        PullSetup.this.record("barrel", this);
                    }
                };
            };
            fill(this.source, random, 0.15, 2);
            this.slot = random.nextInt(this.source.getContainerSize());
            if (random.nextInt(4) == 0 && !this.source.getItem(this.slot).isEmpty()) {
                this.source.getItem(this.slot).setCount(1);
            }
            this.trace.clear();
            this.initialHopper = contents(this.hopper);
            this.initialSource = contents(this.source);
        }

        private void record(String label, Container container) {
            this.trace.add(label + " " + counts(container));
        }

        String state() {
            return describe(this.source, this.initialSource) + " | " + describe(this.hopper, this.initialHopper);
        }
    }

    private static final class SingleItemShelf extends SimpleContainer {

        private SingleItemShelf(int size) {
            super(size);
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return stack.getCount() == 1 && slot % 2 == 0;
        }
    }

    private static final class SidedContainer extends SimpleContainer implements WorldlyContainer {

        private SidedContainer(int size) {
            super(size);
        }

        @Override
        public int[] getSlotsForFace(Direction face) {
            List<Integer> slots = new ArrayList<>();
            for (int slot = this.getContainerSize() - 1; slot >= 0; slot--) {
                if ((slot + face.ordinal()) % 3 != 0) {
                    slots.add(slot);
                }
            }
            return slots.stream().mapToInt(Integer::intValue).toArray();
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction face) {
            return face != Direction.NORTH || stack.getMaxStackSize() > 1;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
            return true;
        }
    }

    private static final class ReflectiveRules implements HopperTransfers.Rules {

        private final Method canPlace;
        private final Method canTake;
        private final Method canMerge;
        private final Field first;
        private final Field second;
        private final int amount;

        private ReflectiveRules() throws ReflectiveOperationException {
            this(1);
        }

        private ReflectiveRules(int amount) throws ReflectiveOperationException {
            this.amount = amount;
            this.canPlace = HopperBlockEntity.class.getDeclaredMethod("canPlaceItemInContainer", Container.class, ItemStack.class, int.class, Direction.class);
            this.canTake = HopperBlockEntity.class.getDeclaredMethod("canTakeItemFromContainer", Container.class, Container.class, ItemStack.class, int.class, Direction.class);
            this.canMerge = HopperBlockEntity.class.getDeclaredMethod("canMergeItems", ItemStack.class, ItemStack.class);
            this.first = CompoundContainer.class.getDeclaredField("container1");
            this.second = CompoundContainer.class.getDeclaredField("container2");
            this.canPlace.setAccessible(true);
            this.canTake.setAccessible(true);
            this.canMerge.setAccessible(true);
            this.first.setAccessible(true);
            this.second.setAccessible(true);
        }

        @Override
        public boolean canPlace(Container container, ItemStack stack, int slot, Direction face) {
            return (boolean) invoke(this.canPlace, container, stack, slot, face);
        }

        @Override
        public boolean canTake(Container hopper, Container container, ItemStack stack, int slot, Direction face) {
            return (boolean) invoke(this.canTake, hopper, container, stack, slot, face);
        }

        @Override
        public boolean canMerge(ItemStack existing, ItemStack incoming) {
            return (boolean) invoke(this.canMerge, existing, incoming);
        }

        @Override
        public int transferAmount() {
            return this.amount;
        }

        @Override
        public Container firstHalf(CompoundContainer container) {
            return read(this.first, container);
        }

        @Override
        public Container secondHalf(CompoundContainer container) {
            return read(this.second, container);
        }

        private static Object invoke(Method method, Object... arguments) {
            try {
                return method.invoke(null, arguments);
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException(exception);
            }
        }

        private static Container read(Field field, CompoundContainer container) {
            try {
                return (Container) field.get(container);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException(exception);
            }
        }
    }
}
