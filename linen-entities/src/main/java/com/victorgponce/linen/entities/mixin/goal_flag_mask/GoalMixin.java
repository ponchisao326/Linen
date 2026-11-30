package com.victorgponce.linen.entities.mixin.goal_flag_mask;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.victorgponce.linen.entities.FlagMaskedGoal;
import com.victorgponce.linen.entities.GoalFlagMasks;
import net.minecraft.world.entity.ai.goal.Goal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumSet;

// Paper patch 0998 Optimize GoalSelector Goal Flag Set operations in Goal
@Mixin(Goal.class)
abstract class GoalMixin implements FlagMaskedGoal {

    @Shadow
    @Final
    private EnumSet<Goal.Flag> flags;

    @Unique
    private long linen$flagMask = GoalFlagMasks.STALE;

    @Override
    public long linen$flagMask() {
        this.linen$flagMask = GoalFlagMasks.resolve(this.linen$flagMask, this.flags);
        return this.linen$flagMask;
    }

    @Override
    public EnumSet<Goal.Flag> linen$ownFlags() {
        return this.flags;
    }

    @Inject(method = "setFlags", at = @At("HEAD"))
    private void linen$invalidateFlagMask(EnumSet<Goal.Flag> controls, CallbackInfo callback) {
        this.linen$flagMask = GoalFlagMasks.afterSet(this.linen$flagMask);
    }

    @ModifyReturnValue(method = "getFlags", at = @At("RETURN"))
    private EnumSet<Goal.Flag> linen$stopMaskingSharedFlags(EnumSet<Goal.Flag> shared) {
        this.linen$flagMask = GoalFlagMasks.UNMASKED;
        return shared;
    }
}
