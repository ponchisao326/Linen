package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

import java.util.EnumSet;
import java.util.Map;

// Paper patch 0998 Optimize GoalSelector Goal Flag Set operations
public final class GoalFlagMasks {

    public static final long STALE = -1L;
    public static final long UNMASKED = -2L;

    private static final Goal.Flag[] FLAGS = Goal.Flag.values();

    private GoalFlagMasks() {
    }

    public static boolean fitsInMask() {
        return FLAGS.length <= Long.SIZE;
    }

    public static boolean masked(long mask) {
        return mask >= 0L;
    }

    public static long of(EnumSet<Goal.Flag> flags) {
        long mask = 0L;
        for (Goal.Flag flag : flags) {
            mask |= bit(flag);
        }
        return mask;
    }

    public static long afterSet(long state) {
        return state == UNMASKED ? UNMASKED : STALE;
    }

    public static long resolve(long state, EnumSet<Goal.Flag> flags) {
        return state == STALE ? of(flags) : state;
    }

    public static boolean containsAny(long mask, EnumSet<Goal.Flag> flags) {
        if (mask == 0L || flags.isEmpty()) {
            return false;
        }
        for (Goal.Flag flag : flags) {
            if ((mask & bit(flag)) != 0L) {
                return true;
            }
        }
        return false;
    }

    public static boolean canReplaceAll(WrappedGoal goal, long mask, Map<Goal.Flag, WrappedGoal> lockedFlags, WrappedGoal noGoal) {
        for (long remaining = mask; remaining != 0L; remaining &= remaining - 1L) {
            Goal.Flag flag = FLAGS[Long.numberOfTrailingZeros(remaining)];
            if (!lockedFlags.getOrDefault(flag, noGoal).canBeReplacedBy(goal)) {
                return false;
            }
        }
        return true;
    }

    private static long bit(Goal.Flag flag) {
        return 1L << flag.ordinal();
    }
}
