package com.victorgponce.linen.entities.mixin.nearest_entity_distance_first;

import com.victorgponce.linen.entities.NearestCandidates;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

// Paper unapplied patch 1036 Optimise nearby player retrieval in Level
@Mixin(Level.class)
abstract class LevelMixin implements EntityGetter {

    @Override
    public <T extends LivingEntity> T getNearestEntity(List<? extends T> entities, TargetingConditions conditions, LivingEntity source, double x, double y, double z) {
        return NearestCandidates.nearest(entities, candidate -> candidate.distanceToSqr(x, y, z), candidate -> conditions.test(source, candidate));
    }
}
