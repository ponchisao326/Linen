package com.victorgponce.linen.memory.mixin.bell_entity_release;

import com.victorgponce.linen.memory.BellEntityRelease;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BellBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0422 Fix bell block entity memory leak in BellBlockEntity
@Mixin(BellBlockEntity.class)
abstract class BellBlockEntityMixin {

    @Inject(method = "serverTick", at = @At("TAIL"))
    private static void linen$releaseStaleEntities(Level level, BlockPos pos, BlockState state, BellBlockEntity bell, CallbackInfo callback) {
        BellEntityRelease.releaseWhenStale(level, bell);
    }
}
