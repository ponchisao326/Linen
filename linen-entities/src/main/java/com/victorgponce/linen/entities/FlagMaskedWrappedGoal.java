package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public interface FlagMaskedWrappedGoal {

    long linen$wrappedFlagMask();

    EnumSet<Goal.Flag> linen$maskedFlags();
}
