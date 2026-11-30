package com.victorgponce.linen.entities;

import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

public interface FlagMaskedGoal {

    long linen$flagMask();

    EnumSet<Goal.Flag> linen$ownFlags();
}
