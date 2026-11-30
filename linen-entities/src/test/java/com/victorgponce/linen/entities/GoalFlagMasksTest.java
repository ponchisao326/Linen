package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoalFlagMasksTest {

    private static final Goal.Flag[] FLAGS = Goal.Flag.values();
    private static final int COMBINATIONS = 1 << FLAGS.length;
    private static final int CANDIDATE_PRIORITY = 3;
    private static final int[] LOCKED_PRIORITIES = {0, 3, 6};
    private static final Method CONTAINS_ANY = vanillaHelper("goalContainsAnyFlags", EnumSet.class);
    private static final Method CAN_REPLACE_ALL = vanillaHelper("goalCanBeReplacedForAllFlags", Map.class);
    private static final WrappedGoal NO_GOAL = noGoal();

    @Test
    void maskOrdersBitsByFlagOrdinal() {
        for (int bits = 0; bits < COMBINATIONS; bits++) {
            assertEquals(bits, GoalFlagMasks.of(subset(bits)));
        }
    }

    @Test
    void containsAnyMatchesTheEnumSetAnswerForEveryFlagCombination() throws Exception {
        for (int goalBits = 0; goalBits < COMBINATIONS; goalBits++) {
            WrappedGoal goal = new WrappedGoal(CANDIDATE_PRIORITY, new TestGoal(subset(goalBits), true, "candidate", new ArrayList<>()));
            long mask = GoalFlagMasks.of(subset(goalBits));
            for (int disabledBits = 0; disabledBits < COMBINATIONS; disabledBits++) {
                EnumSet<Goal.Flag> disabled = subset(disabledBits);
                assertEquals(vanillaContainsAny(goal, disabled), GoalFlagMasks.containsAny(mask, disabled), goalBits + " against " + disabledBits);
            }
        }
    }

    @Test
    void canReplaceAllMatchesTheEnumSetAnswerAndEvaluationOrder() throws Exception {
        int lockOptions = 1 + LOCKED_PRIORITIES.length * 2;
        int layouts = (int) Math.pow(lockOptions, FLAGS.length);
        for (int goalBits = 0; goalBits < COMBINATIONS; goalBits++) {
            for (int layout = 0; layout < layouts; layout++) {
                List<String> vanillaCalls = new ArrayList<>();
                List<String> maskCalls = new ArrayList<>();
                WrappedGoal vanillaGoal = new WrappedGoal(CANDIDATE_PRIORITY, new TestGoal(subset(goalBits), true, "candidate", vanillaCalls));
                WrappedGoal maskGoal = new WrappedGoal(CANDIDATE_PRIORITY, new TestGoal(subset(goalBits), true, "candidate", maskCalls));
                boolean expected = vanillaCanReplaceAll(vanillaGoal, lockedFlags(layout, lockOptions, vanillaCalls));
                boolean actual = GoalFlagMasks.canReplaceAll(maskGoal, GoalFlagMasks.of(subset(goalBits)), lockedFlags(layout, lockOptions, maskCalls), NO_GOAL);
                assertEquals(expected, actual, goalBits + " in layout " + layout);
                assertEquals(vanillaCalls, maskCalls, goalBits + " in layout " + layout);
            }
        }
    }

    @Test
    void disabledFlagsAreReadLiveWhenMutatedDirectly() throws Exception {
        EnumSet<Goal.Flag> goalFlags = EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK);
        WrappedGoal goal = new WrappedGoal(CANDIDATE_PRIORITY, new TestGoal(goalFlags, true, "candidate", new ArrayList<>()));
        long mask = GoalFlagMasks.of(goalFlags);
        EnumSet<Goal.Flag> disabled = EnumSet.noneOf(Goal.Flag.class);
        assertAgrees(goal, mask, disabled);
        disabled.add(Goal.Flag.MOVE);
        assertTrue(GoalFlagMasks.containsAny(mask, disabled));
        assertAgrees(goal, mask, disabled);
        disabled.remove(Goal.Flag.MOVE);
        disabled.add(Goal.Flag.JUMP);
        assertFalse(GoalFlagMasks.containsAny(mask, disabled));
        assertAgrees(goal, mask, disabled);
        disabled.add(Goal.Flag.LOOK);
        assertAgrees(goal, mask, disabled);
        disabled.clear();
        assertAgrees(goal, mask, disabled);
    }

    @Test
    void settingFlagsInvalidatesTheMask() throws Exception {
        HookedGoal hooked = new HookedGoal();
        hooked.setFlags(EnumSet.of(Goal.Flag.MOVE));
        assertTrue(GoalFlagMasks.masked(hooked.mask()));
        assertEquals(GoalFlagMasks.of(EnumSet.of(Goal.Flag.MOVE)), hooked.mask());
        hooked.setFlags(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.TARGET));
        assertEquals(GoalFlagMasks.of(EnumSet.of(Goal.Flag.LOOK, Goal.Flag.TARGET)), hooked.mask());
        for (int disabledBits = 0; disabledBits < COMBINATIONS; disabledBits++) {
            assertEquals(vanillaContainsAny(hooked.wrapped, subset(disabledBits)), hooked.containsAny(subset(disabledBits)));
        }
    }

    @Test
    void mutationOfTheReturnedSetIsSeen() throws Exception {
        HookedGoal hooked = new HookedGoal();
        hooked.setFlags(EnumSet.of(Goal.Flag.MOVE));
        assertTrue(GoalFlagMasks.masked(hooked.mask()));
        EnumSet<Goal.Flag> kept = hooked.getFlags();
        kept.add(Goal.Flag.JUMP);
        assertFalse(GoalFlagMasks.masked(hooked.mask()));
        assertTrue(hooked.containsAny(EnumSet.of(Goal.Flag.JUMP)));
        hooked.setFlags(EnumSet.of(Goal.Flag.LOOK));
        assertFalse(GoalFlagMasks.masked(hooked.mask()));
        kept.add(Goal.Flag.TARGET);
        for (int disabledBits = 0; disabledBits < COMBINATIONS; disabledBits++) {
            assertEquals(vanillaContainsAny(hooked.wrapped, subset(disabledBits)), hooked.containsAny(subset(disabledBits)));
        }
        assertTrue(hooked.containsAny(EnumSet.of(Goal.Flag.TARGET)));
    }

    private static void assertAgrees(WrappedGoal goal, long mask, EnumSet<Goal.Flag> disabled) throws Exception {
        assertEquals(vanillaContainsAny(goal, disabled), GoalFlagMasks.containsAny(mask, disabled), disabled::toString);
    }

    private static Map<Goal.Flag, WrappedGoal> lockedFlags(int layout, int lockOptions, List<String> calls) {
        Map<Goal.Flag, WrappedGoal> locked = new EnumMap<>(Goal.Flag.class);
        int remaining = layout;
        for (Goal.Flag flag : FLAGS) {
            int option = remaining % lockOptions;
            remaining /= lockOptions;
            if (option == 0) {
                continue;
            }
            int priority = LOCKED_PRIORITIES[(option - 1) / 2];
            boolean interruptable = (option - 1) % 2 == 0;
            locked.put(flag, new WrappedGoal(priority, new TestGoal(EnumSet.of(flag), interruptable, flag.name(), calls)));
        }
        return locked;
    }

    private static EnumSet<Goal.Flag> subset(int bits) {
        EnumSet<Goal.Flag> flags = EnumSet.noneOf(Goal.Flag.class);
        for (Goal.Flag flag : FLAGS) {
            if ((bits & (1 << flag.ordinal())) != 0) {
                flags.add(flag);
            }
        }
        return flags;
    }

    private static boolean vanillaContainsAny(WrappedGoal goal, EnumSet<Goal.Flag> disabled) throws Exception {
        return (boolean) CONTAINS_ANY.invoke(null, goal, disabled);
    }

    private static boolean vanillaCanReplaceAll(WrappedGoal goal, Map<Goal.Flag, WrappedGoal> locked) throws Exception {
        return (boolean) CAN_REPLACE_ALL.invoke(null, goal, locked);
    }

    private static Method vanillaHelper(String name, Class<?> flagsType) {
        try {
            Method method = GoalSelector.class.getDeclaredMethod(name, WrappedGoal.class, flagsType);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException missing) {
            throw new IllegalStateException(missing);
        }
    }

    private static WrappedGoal noGoal() {
        try {
            Field field = GoalSelector.class.getDeclaredField("NO_GOAL");
            field.setAccessible(true);
            return (WrappedGoal) field.get(null);
        } catch (ReflectiveOperationException missing) {
            throw new IllegalStateException(missing);
        }
    }

    private static final class TestGoal extends Goal {

        private final boolean interruptable;
        private final String name;
        private final List<String> calls;

        private TestGoal(EnumSet<Goal.Flag> flags, boolean interruptable, String name, List<String> calls) {
            this.interruptable = interruptable;
            this.name = name;
            this.calls = calls;
            this.setFlags(flags);
        }

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public boolean isInterruptable() {
            this.calls.add(this.name);
            return this.interruptable;
        }
    }

    private static final class HookedGoal {

        private final TestGoal goal = new TestGoal(EnumSet.noneOf(Goal.Flag.class), true, "hooked", new ArrayList<>());
        private final WrappedGoal wrapped = new WrappedGoal(CANDIDATE_PRIORITY, this.goal);
        private long state = GoalFlagMasks.STALE;

        private void setFlags(EnumSet<Goal.Flag> controls) {
            this.state = GoalFlagMasks.afterSet(this.state);
            this.goal.setFlags(controls);
        }

        private EnumSet<Goal.Flag> getFlags() {
            this.state = GoalFlagMasks.UNMASKED;
            return this.goal.getFlags();
        }

        private long mask() {
            this.state = GoalFlagMasks.resolve(this.state, this.goal.getFlags());
            return this.state;
        }

        private boolean containsAny(EnumSet<Goal.Flag> disabled) throws Exception {
            long mask = this.mask();
            return GoalFlagMasks.masked(mask) ? GoalFlagMasks.containsAny(mask, disabled) : vanillaContainsAny(this.wrapped, disabled);
        }
    }
}
