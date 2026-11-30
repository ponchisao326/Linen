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
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HopperAmountsTest {

    private static final int TRIALS = 4000;
    private static final int[] AMOUNTS = {2, 3, 5, 8, 16, 64};
    private static final Direction[] FACES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.EAST, null};

    private static Method tryMoveInItem;
    private static Method canPlaceItemInContainer;
    private static Method canTakeItemFromContainer;
    private static Method tryTakeInItemFromSlot;
    private static List<ItemStack> templates;

    @BeforeAll
    static void bootstrap() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        tryMoveInItem = HopperBlockEntity.class.getDeclaredMethod("tryMoveInItem", Container.class, Container.class, ItemStack.class, int.class, Direction.class);
        canPlaceItemInContainer = HopperBlockEntity.class.getDeclaredMethod("canPlaceItemInContainer", Container.class, ItemStack.class, int.class, Direction.class);
        canTakeItemFromContainer = HopperBlockEntity.class.getDeclaredMethod("canTakeItemFromContainer", Container.class, Container.class, ItemStack.class, int.class, Direction.class);
        tryTakeInItemFromSlot = HopperBlockEntity.class.getDeclaredMethod("tryTakeInItemFromSlot", Hopper.class, Container.class, int.class, Direction.class);
        tryMoveInItem.setAccessible(true);
        canPlaceItemInContainer.setAccessible(true);
        canTakeItemFromContainer.setAccessible(true);
        tryTakeInItemFromSlot.setAccessible(true);
        ItemStack named = new ItemStack(Items.STONE);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Sorted"));
        ItemStack shortStone = new ItemStack(Items.STONE);
        shortStone.set(DataComponents.MAX_STACK_SIZE, 8);
        templates = List.of(new ItemStack(Items.STONE), named, shortStone, new ItemStack(Items.ENDER_PEARL), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.COAL));
    }

    @Test
    void pullsOneItemExactlyLikeVanilla() throws ReflectiveOperationException {
        Random random = new Random(14L);
        for (int trial = 0; trial < TRIALS; trial++) {
            long seed = random.nextLong();
            PullSetup ours = new PullSetup(seed);
            PullSetup vanilla = new PullSetup(seed);

            boolean oursMoved = hookedPull(ours.hopper, ours.source, ours.slot, 1);
            boolean vanillaMoved = (boolean) tryTakeInItemFromSlot.invoke(null, vanilla.hopper, vanilla.source, vanilla.slot, Direction.DOWN);

            assertEquals(vanillaMoved, oursMoved, "trial " + trial);
            assertEquals(vanilla.state(), ours.state(), "trial " + trial);
        }
    }

    @Test
    void pullsSeveralItemsAsOneBatchWithoutLosingAny() {
        Random random = new Random(140L);
        int partial = 0;
        int whole = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            int amount = AMOUNTS[random.nextInt(AMOUNTS.length)];
            PullSetup setup = new PullSetup(random.nextLong());
            ItemStack stack = setup.source.getItem(setup.slot);
            int count = stack.getCount();
            boolean eligible = !stack.isEmpty() && canTake(setup.hopper, setup.source, stack, setup.slot, Direction.DOWN);
            int batch = setup.source instanceof TakeAllContainer ? count : Math.min(amount, count);
            int expected = eligible ? batch - hookedAddItem(setup.source, copy(setup.hopper), stack.copyWithCount(batch), null).getCount() : 0;
            Map<String, Integer> before = totals(setup.source, setup.hopper);
            int hopperBefore = total(setup.hopper);

            boolean moved = hookedPull(setup.hopper, setup.source, setup.slot, amount);

            int transferred = total(setup.hopper) - hopperBefore;
            assertEquals(before, totals(setup.source, setup.hopper), "trial " + trial);
            assertEquals(expected, transferred, "trial " + trial);
            assertEquals(transferred > 0, moved, "trial " + trial);
            if (transferred > 0 && transferred < batch) {
                partial++;
            }
            if (transferred > 1 && transferred == batch) {
                whole++;
            }
        }
        assertTrue(partial > TRIALS / 50, "partial " + partial);
        assertTrue(whole > TRIALS / 20, "whole " + whole);
    }

    @Test
    void pushesSeveralItemsAsOneBatchWithoutLosingAny() {
        Random random = new Random(1400L);
        int partial = 0;
        int split = 0;
        for (int trial = 0; trial < TRIALS; trial++) {
            int amount = AMOUNTS[random.nextInt(AMOUNTS.length)];
            HopperBlockEntity hopper = hopper();
            fill(hopper, random, 0.25);
            Kind kind = Kind.values()[random.nextInt(Kind.values().length)];
            Container destination = kind.create();
            fill(destination, random, 0.15);
            Direction face = FACES[random.nextInt(FACES.length)];
            int slot = random.nextInt(hopper.getContainerSize());
            ItemStack stack = hopper.getItem(slot);
            int batch = Math.min(amount, stack.getCount());
            int expected = stack.isEmpty() ? 0 : batch - hookedAddItem(hopper, copy(kind, destination), stack.copyWithCount(batch), face, amount).getCount();
            Map<String, Integer> before = totals(hopper, destination);
            int destinationBefore = total(destination);

            boolean moved = hookedPushSlot(hopper, destination, slot, face, amount);

            int transferred = total(destination) - destinationBefore;
            assertEquals(before, totals(hopper, destination), "trial " + trial + " into " + kind);
            assertEquals(expected, transferred, "trial " + trial + " into " + kind);
            assertEquals(transferred > 0, moved, "trial " + trial + " into " + kind);
            if (transferred > 0 && transferred < batch) {
                partial++;
            }
            if (kind == Kind.SMALL_STACKS && transferred > SmallStackContainer.LIMIT) {
                split++;
            }
        }
        assertTrue(partial > TRIALS / 50, "partial " + partial);
        assertTrue(split > 0, "split " + split);
    }

    @Test
    void keepsTheItemsThatVanillaWouldTruncateInSmallSlots() {
        SmallStackContainer vanilla = new SmallStackContainer();
        SmallStackContainer ours = new SmallStackContainer();

        ItemStack vanillaLeft = HopperBlockEntity.addItem(hopper(), vanilla, new ItemStack(Items.STONE, 10), Direction.UP);
        ItemStack oursLeft = hookedAddItem(hopper(), ours, new ItemStack(Items.STONE, 10), Direction.UP, 16);

        assertEquals(0, vanillaLeft.getCount());
        assertEquals(4, total(vanilla));
        assertEquals(0, oursLeft.getCount());
        assertEquals(10, total(ours));
        assertEquals(4, ours.getItem(0).getCount());
        assertEquals(4, ours.getItem(1).getCount());
        assertEquals(2, ours.getItem(2).getCount());
    }

    @Test
    void neverSplitsWhileHoppersMoveSingleItems() {
        SmallStackContainer small = new SmallStackContainer();
        assertTrue(HopperAmounts.splitsAt(small, new ItemStack(Items.STONE, 10), 0, Direction.UP, 2, HopperAmountsTest::canPlace));
        assertEquals(false, HopperAmounts.splitsAt(small, new ItemStack(Items.STONE, 10), 0, Direction.UP, 1, HopperAmountsTest::canPlace));
        assertEquals(false, HopperAmounts.splitsAt(small, new ItemStack(Items.STONE, 4), 0, Direction.UP, 2, HopperAmountsTest::canPlace));
    }

    private static boolean hookedPull(Container hopper, Container source, int slot, int amount) {
        ItemStack stack = source.getItem(slot);
        if (stack.isEmpty() || !canTake(hopper, source, stack, slot, Direction.DOWN)) {
            return false;
        }
        int count = stack.getCount();
        ItemStack moved = source.removeItem(slot, amount);
        int taken = moved.getCount();
        ItemStack remainder = HopperAmounts.settle(source, slot, stack, count, amount, taken, hookedAddItem(source, hopper, moved, null, amount));
        if (remainder.isEmpty()) {
            source.setChanged();
            return true;
        }
        stack.setCount(count);
        if (count == 1) {
            source.setItem(slot, stack);
        }
        return false;
    }

    private static boolean hookedPushSlot(HopperBlockEntity hopper, Container destination, int slot, Direction face, int amount) {
        ItemStack stack = hopper.getItem(slot);
        if (stack.isEmpty()) {
            return false;
        }
        int count = stack.getCount();
        ItemStack moved = hopper.removeItem(slot, amount);
        int taken = moved.getCount();
        ItemStack remainder = HopperAmounts.settle(hopper, slot, stack, count, amount, taken, hookedAddItem(hopper, destination, moved, face, amount));
        if (remainder.isEmpty()) {
            destination.setChanged();
            return true;
        }
        stack.setCount(count);
        if (count == 1) {
            hopper.setItem(slot, stack);
        }
        return false;
    }

    private static ItemStack hookedAddItem(Container from, Container to, ItemStack stack, Direction face) {
        return hookedAddItem(from, to, stack, face, 2);
    }

    private static ItemStack hookedAddItem(Container from, Container to, ItemStack stack, Direction face, int amount) {
        if (to instanceof WorldlyContainer worldly && face != null) {
            int[] slots = worldly.getSlotsForFace(face);
            for (int index = 0; index < slots.length && !stack.isEmpty(); index++) {
                stack = hookedMove(from, to, stack, slots[index], face, amount);
            }
            return stack;
        }
        int size = to.getContainerSize();
        for (int slot = 0; slot < size && !stack.isEmpty(); slot++) {
            stack = hookedMove(from, to, stack, slot, face, amount);
        }
        return stack;
    }

    private static ItemStack hookedMove(Container from, Container to, ItemStack stack, int slot, Direction face, int amount) {
        if (!HopperAmounts.splitsAt(to, stack, slot, face, amount, HopperAmountsTest::canPlace)) {
            return move(from, to, stack, slot, face);
        }
        ItemStack part = HopperAmounts.splitToLimit(to, stack);
        return HopperAmounts.rejoin(stack, move(from, to, part, slot, face));
    }

    private static ItemStack move(Container from, Container to, ItemStack stack, int slot, Direction face) {
        return (ItemStack) invoke(tryMoveInItem, from, to, stack, slot, face);
    }

    private static boolean canPlace(Container destination, ItemStack stack, int slot, Direction face) {
        return (boolean) invoke(canPlaceItemInContainer, destination, stack, slot, face);
    }

    private static boolean canTake(Container hopper, Container source, ItemStack stack, int slot, Direction face) {
        return (boolean) invoke(canTakeItemFromContainer, hopper, source, stack, slot, face);
    }

    private static Object invoke(Method method, Object... arguments) {
        try {
            return method.invoke(null, arguments);
        } catch (IllegalAccessException | InvocationTargetException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static HopperBlockEntity hopper() {
        return new HopperBlockEntity(BlockPos.ZERO, Blocks.HOPPER.defaultBlockState());
    }

    private static HopperBlockEntity copy(HopperBlockEntity hopper) {
        HopperBlockEntity copy = hopper();
        for (int slot = 0; slot < hopper.getContainerSize(); slot++) {
            copy.setItem(slot, hopper.getItem(slot).copy());
        }
        return copy;
    }

    private static Container copy(Kind kind, Container container) {
        Container copy = kind.create();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            copy.setItem(slot, container.getItem(slot).copy());
        }
        return copy;
    }

    private static void fill(Container container, Random random, double emptyChance) {
        int limit = container.getMaxStackSize();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            if (random.nextDouble() < emptyChance) {
                continue;
            }
            ItemStack template = templates.get(random.nextInt(templates.size()));
            int max = Math.min(limit, template.getMaxStackSize());
            int roll = random.nextInt(5);
            int count = switch (roll) {
                case 0 -> 1;
                case 1 -> max;
                case 2 -> Math.max(1, max - 1 - random.nextInt(3));
                default -> 1 + random.nextInt(max);
            };
            container.setItem(slot, template.copyWithCount(count));
        }
    }

    private static int total(Container container) {
        int total = 0;
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            total += container.getItem(slot).getCount();
        }
        return total;
    }

    private static Map<String, Integer> totals(Container first, Container second) {
        Map<String, Integer> totals = new TreeMap<>();
        for (Container container : List.of(first, second)) {
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                ItemStack stack = container.getItem(slot);
                if (!stack.isEmpty()) {
                    totals.merge(stack.getItem() + " " + stack.getComponentsPatch(), stack.getCount(), Integer::sum);
                }
            }
        }
        return totals;
    }

    private static String describe(Container container) {
        StringBuilder state = new StringBuilder();
        for (int slot = 0; slot < container.getContainerSize(); slot++) {
            ItemStack stack = container.getItem(slot);
            state.append(stack.getCount()).append(' ').append(stack.getItem()).append(stack.getComponentsPatch()).append(';');
        }
        return state.toString();
    }

    private enum Kind {
        CHEST {
            @Override
            Container create() {
                return new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
            }
        },
        DOUBLE_CHEST {
            @Override
            Container create() {
                return new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()), new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()));
            }
        },
        SHULKER {
            @Override
            Container create() {
                return new ShulkerBoxBlockEntity(BlockPos.ZERO, Blocks.SHULKER_BOX.defaultBlockState());
            }
        },
        HOPPER {
            @Override
            Container create() {
                return hopper();
            }
        },
        SMALL_STACKS {
            @Override
            Container create() {
                return new SmallStackContainer();
            }
        },
        SIDED {
            @Override
            Container create() {
                return new SidedContainer();
            }
        };

        abstract Container create();
    }

    private static final class PullSetup {

        private final HopperBlockEntity hopper;
        private final Container source;
        private final int slot;

        private PullSetup(long seed) {
            Random random = new Random(seed);
            this.hopper = hopper();
            fill(this.hopper, random, 0.1);
            this.source = switch (random.nextInt(6)) {
                case 0 -> new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState());
                case 1 -> new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState());
                case 2 -> new CompoundContainer(new ChestBlockEntity(BlockPos.ZERO, Blocks.CHEST.defaultBlockState()), new BarrelBlockEntity(BlockPos.ZERO, Blocks.BARREL.defaultBlockState()));
                case 3 -> hopper();
                case 4 -> new SidedContainer();
                default -> new TakeAllContainer();
            };
            fill(this.source, random, 0.3);
            this.slot = random.nextInt(this.source.getContainerSize());
        }

        String state() {
            return describe(this.source) + " | " + describe(this.hopper);
        }
    }

    private static final class SmallStackContainer extends SimpleContainer {

        private static final int LIMIT = 4;

        private SmallStackContainer() {
            super(5);
        }

        @Override
        public int getMaxStackSize() {
            return LIMIT;
        }
    }

    private static final class TakeAllContainer extends SimpleContainer {

        private TakeAllContainer() {
            super(7);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            ItemStack stack = this.getItem(slot);
            this.setItem(slot, ItemStack.EMPTY);
            return stack;
        }
    }

    private static final class SidedContainer extends SimpleContainer implements WorldlyContainer {

        private SidedContainer() {
            super(6);
        }

        @Override
        public int[] getSlotsForFace(Direction face) {
            return face == Direction.UP ? new int[] {5, 3, 1} : new int[] {0, 1, 2, 3, 4, 5};
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction face) {
            return face != Direction.NORTH || stack.getMaxStackSize() > 1;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction face) {
            return slot != 2;
        }
    }
}
