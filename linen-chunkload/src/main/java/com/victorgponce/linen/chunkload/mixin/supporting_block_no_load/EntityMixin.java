package com.victorgponce.linen.chunkload.mixin.supporting_block_no_load;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

// Paper patch 0831 Don't load chunks for supporting block checks in Entity
@Mixin(Entity.class)
abstract class EntityMixin {

    @Shadow
    public abstract Level level();

    @WrapOperation(method = "getOnPos(F)Lnet/minecraft/core/BlockPos;", at = @At(value = "INVOKE", target = "Ljava/util/Optional;isPresent()Z"))
    private boolean linen$supportOnlyInLoadedChunk(Optional<BlockPos> support, Operation<Boolean> original) {
        return original.call(support) && ChunkLoadHelper.isChunkLoaded(this.level(), support.get());
    }
}
