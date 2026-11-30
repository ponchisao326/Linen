package com.victorgponce.linen.entities.mixin.goal_flag_mask;

import com.victorgponce.linen.entities.FlagMaskedGoal;
import com.victorgponce.linen.entities.FlagMaskedWrappedGoal;
import com.victorgponce.linen.entities.GoalFlagMasks;
import com.victorgponce.linen.entities.GoalFlagPaths;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.EnumSet;

// Paper patch 0998 Optimize GoalSelector Goal Flag Set operations in WrappedGoal
@Mixin(WrappedGoal.class)
abstract class WrappedGoalMixin implements FlagMaskedWrappedGoal {

    @Shadow
    @Final
    private Goal goal;

    @Unique
    private byte linen$flagPath = GoalFlagPaths.UNDECIDED;

    @Override
    public long linen$wrappedFlagMask() {
        if (this.linen$flagPath == GoalFlagPaths.UNDECIDED) {
            this.linen$flagPath = GoalFlagPaths.runtime().decide(this.getClass(), this.goal.getClass());
        }
        return this.linen$flagPath == GoalFlagPaths.MASK ? ((FlagMaskedGoal) this.goal).linen$flagMask() : GoalFlagMasks.UNMASKED;
    }

    @Override
    public EnumSet<Goal.Flag> linen$maskedFlags() {
        return GoalFlagMasks.masked(this.linen$wrappedFlagMask()) ? ((FlagMaskedGoal) this.goal).linen$ownFlags() : null;
    }
}
