package com.victorgponce.linen.memory.mixin.bell_entity_release;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(BellBlockEntity.class)
public interface BellBlockEntityAccessor {

    @Accessor("lastRingTimestamp")
    long linen$lastRingTimestamp();

    @Accessor("resonating")
    boolean linen$resonating();

    @Accessor("nearbyEntities")
    void linen$setNearbyEntities(List<LivingEntity> nearbyEntities);
}
