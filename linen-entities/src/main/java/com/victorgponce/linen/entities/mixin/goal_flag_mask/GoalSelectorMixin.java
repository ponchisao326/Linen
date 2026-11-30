package com.victorgponce.linen.entities.mixin.goal_flag_mask;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.FlagMaskedWrappedGoal;
import com.victorgponce.linen.entities.GoalFlagMasks;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.EnumSet;
import java.util.Map;

// Paper patch 0998 Optimize GoalSelector Goal Flag Set operations in GoalSelector
@Mixin(GoalSelector.class)
abstract class GoalSelectorMixin {

    @Shadow
    @Final
    private static WrappedGoal NO_GOAL;

    @WrapMethod(method = "goalContainsAnyFlags")
    private static boolean linen$containsAnyByMask(WrappedGoal goal, EnumSet<Goal.Flag> controls, Operation<Boolean> original) {
        long mask = ((FlagMaskedWrappedGoal) goal).linen$wrappedFlagMask();
        return GoalFlagMasks.masked(mask) ? GoalFlagMasks.containsAny(mask, controls) : original.call(goal, controls);
    }

    @WrapMethod(method = "goalCanBeReplacedForAllFlags")
    private static boolean linen$canReplaceAllByMask(WrappedGoal goal, Map<Goal.Flag, WrappedGoal> lockedFlags, Operation<Boolean> original) {
        long mask = ((FlagMaskedWrappedGoal) goal).linen$wrappedFlagMask();
        return GoalFlagMasks.masked(mask) ? GoalFlagMasks.canReplaceAll(goal, mask, lockedFlags, NO_GOAL) : original.call(goal, lockedFlags);
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/WrappedGoal;getFlags()Ljava/util/EnumSet;"))
    private EnumSet<Goal.Flag> linen$lockWithoutSharingFlags(WrappedGoal goal, Operation<EnumSet<Goal.Flag>> original) {
        EnumSet<Goal.Flag> flags = ((FlagMaskedWrappedGoal) goal).linen$maskedFlags();
        return flags != null ? flags : original.call(goal);
    }
}
