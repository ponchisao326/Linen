package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoalFlagPathsTest {

    private static final String GET_FLAGS = "getFlags";
    private static final String SET_FLAGS = "setFlags";
    private static final GoalFlagPaths PATHS = new GoalFlagPaths(Set.of(GET_FLAGS, SET_FLAGS));

    @Test
    void developmentNamesMatchTheGoalMethods() {
        assertTrue(declares(Goal.class, GET_FLAGS));
        assertTrue(declares(Goal.class, SET_FLAGS));
        assertTrue(declares(WrappedGoal.class, GET_FLAGS));
    }

    @Test
    void plainAndVanillaGoalsUseTheMask() throws Exception {
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, PlainGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, ChildOfPlainGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, FloatGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, LookAtPlayerGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, MeleeAttackGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, NearestAttackableTargetGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(noGoal().getClass(), PlainGoal.class));
    }

    @Test
    void goalsThatOverrideFlagMethodsTakeTheOriginalPath() {
        assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(WrappedGoal.class, DynamicFlagsGoal.class));
        assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(WrappedGoal.class, ChildOfDynamicFlagsGoal.class));
        assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(WrappedGoal.class, FilteringSetterGoal.class));
        assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(WrappedGoal.class, WrappedGoal.class));
    }

    @Test
    void wrappersThatOverrideFlagMethodsTakeTheOriginalPath() {
        assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(FlagRewritingWrapper.class, PlainGoal.class));
        assertEquals(GoalFlagPaths.MASK, PATHS.decide(PriorityOnlyWrapper.class, PlainGoal.class));
    }

    @Test
    void overridingGoalsAreDecidedOnceAndStayStable() {
        for (int round = 0; round < 3; round++) {
            assertEquals(GoalFlagPaths.ORIGINAL, PATHS.decide(WrappedGoal.class, DynamicFlagsGoal.class));
            assertEquals(GoalFlagPaths.MASK, PATHS.decide(WrappedGoal.class, PlainGoal.class));
        }
    }

    private static boolean declares(Class<?> owner, String name) {
        for (Method method : owner.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static WrappedGoal noGoal() throws ReflectiveOperationException {
        Field field = GoalSelector.class.getDeclaredField("NO_GOAL");
        field.setAccessible(true);
        return (WrappedGoal) field.get(null);
    }

    private static class PlainGoal extends Goal {

        PlainGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return true;
        }
    }

    private static class ChildOfPlainGoal extends PlainGoal {

        @Override
        public boolean isInterruptable() {
            return false;
        }
    }

    private static class DynamicFlagsGoal extends Goal {

        private boolean looking;

        @Override
        public boolean canUse() {
            this.looking = !this.looking;
            return true;
        }

        @Override
        public EnumSet<Goal.Flag> getFlags() {
            return this.looking ? EnumSet.of(Goal.Flag.LOOK) : EnumSet.of(Goal.Flag.MOVE);
        }
    }

    private static class ChildOfDynamicFlagsGoal extends DynamicFlagsGoal {
    }

    private static class FilteringSetterGoal extends Goal {

        @Override
        public boolean canUse() {
            return true;
        }

        @Override
        public void setFlags(EnumSet<Goal.Flag> controls) {
            EnumSet<Goal.Flag> kept = EnumSet.copyOf(controls);
            kept.remove(Goal.Flag.JUMP);
            super.setFlags(kept);
        }
    }

    private static class FlagRewritingWrapper extends WrappedGoal {

        FlagRewritingWrapper(int priority, Goal goal) {
            super(priority, goal);
        }

        @Override
        public EnumSet<Goal.Flag> getFlags() {
            return EnumSet.noneOf(Goal.Flag.class);
        }
    }

    private static class PriorityOnlyWrapper extends WrappedGoal {

        PriorityOnlyWrapper(int priority, Goal goal) {
            super(priority, goal);
        }

        @Override
        public int getPriority() {
            return 0;
        }
    }
}
