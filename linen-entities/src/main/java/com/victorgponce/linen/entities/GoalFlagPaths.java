package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.Linen;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;

import java.lang.reflect.Method;
import java.util.Set;

public final class GoalFlagPaths {

    public static final byte UNDECIDED = 0;
    public static final byte MASK = 1;
    public static final byte ORIGINAL = 2;

    private static final String INTERMEDIARY = "intermediary";
    private static final String GOAL = "net.minecraft.class_1352";
    private static final String GET_FLAGS = "method_6271";
    private static final String GET_FLAGS_DESCRIPTOR = "()Ljava/util/EnumSet;";
    private static final String SET_FLAGS = "method_6265";
    private static final String SET_FLAGS_DESCRIPTOR = "(Ljava/util/EnumSet;)V";

    private final boolean enabled;
    private final Set<String> flagMethods;
    private final ClassValue<Boolean> goals = new ClassValue<>() {

        @Override
        protected Boolean computeValue(Class<?> type) {
            return overrides(type, Goal.class);
        }
    };
    private final ClassValue<Boolean> wrappers = new ClassValue<>() {

        @Override
        protected Boolean computeValue(Class<?> type) {
            return overrides(type, WrappedGoal.class);
        }
    };

    public GoalFlagPaths(Set<String> flagMethods) {
        this(true, flagMethods);
    }

    private GoalFlagPaths(boolean enabled, Set<String> flagMethods) {
        this.enabled = enabled;
        this.flagMethods = Set.copyOf(flagMethods);
    }

    public static GoalFlagPaths runtime() {
        return Resolved.PATHS;
    }

    public byte decide(Class<?> wrapper, Class<?> goal) {
        if (!this.enabled || this.wrappers.get(wrapper) || this.goals.get(goal)) {
            return ORIGINAL;
        }
        return MASK;
    }

    private boolean overrides(Class<?> type, Class<?> base) {
        for (Class<?> current = type; current != null && current != base; current = current.getSuperclass()) {
            if (declaresAny(current)) {
                return true;
            }
        }
        return false;
    }

    private boolean declaresAny(Class<?> owner) {
        try {
            for (Method method : owner.getDeclaredMethods()) {
                if (this.flagMethods.contains(method.getName())) {
                    return true;
                }
            }
            return false;
        } catch (LinkageError unresolvable) {
            return true;
        }
    }

    private static GoalFlagPaths resolve() {
        MappingResolver resolver = FabricLoader.getInstance().getMappingResolver();
        String getFlags = resolver.mapMethodName(INTERMEDIARY, GOAL, GET_FLAGS, GET_FLAGS_DESCRIPTOR);
        String setFlags = resolver.mapMethodName(INTERMEDIARY, GOAL, SET_FLAGS, SET_FLAGS_DESCRIPTOR);
        if (!declares(Goal.class, getFlags) || !declares(Goal.class, setFlags) || !declares(WrappedGoal.class, getFlags) || !GoalFlagMasks.fitsInMask()) {
            Linen.LOGGER.warn("Linen goal flag masks stay off because the flag methods of Goal did not resolve or Goal Flag outgrew a long mask");
            return new GoalFlagPaths(false, Set.of());
        }
        return new GoalFlagPaths(Set.of(getFlags, setFlags));
    }

    private static boolean declares(Class<?> owner, String name) {
        for (Method method : owner.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static final class Resolved {

        private static final GoalFlagPaths PATHS = resolve();
    }
}
