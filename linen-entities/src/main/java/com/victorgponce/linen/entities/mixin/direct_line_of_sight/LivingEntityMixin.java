package com.victorgponce.linen.entities.mixin.direct_line_of_sight;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.entities.LineOfSight;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

// Paper patch 0986 Strip raytracing for EntityLiving hasLineOfSight in LivingEntity
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

    @WrapOperation(method = "hasLineOfSight(Lnet/minecraft/world/entity/Entity;)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult linen$clipBlocksOnly(Level level, ClipContext context, Operation<BlockHitResult> original) {
        return LineOfSight.clip(level, context);
    }
}
