package com.victorgponce.linen.limits.mixin.armor_stand_no_tick;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

// Paper patch 0217 Allow disabling armor stand ticking in LivingEntity
@Mixin(LivingEntity.class)
public interface LivingEntityAccessor {

    @Invoker("detectEquipmentUpdates")
    void linen$detectEquipmentUpdates();
}
