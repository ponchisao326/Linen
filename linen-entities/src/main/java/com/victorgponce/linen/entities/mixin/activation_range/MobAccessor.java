package com.victorgponce.linen.entities.mixin.activation_range;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobAccessor {

    @Accessor("goalSelector")
    GoalSelector linen$goalSelector();

    @Accessor("targetSelector")
    GoalSelector linen$targetSelector();
}
