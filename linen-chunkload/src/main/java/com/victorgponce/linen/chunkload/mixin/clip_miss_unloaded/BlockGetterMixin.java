package com.victorgponce.linen.chunkload.mixin.clip_miss_unloaded;

import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.RaycastMiss;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Paper patch 0245 Prevent various interactions from causing chunk loads in BlockGetter
@Mixin(BlockGetter.class)
interface BlockGetterMixin {

    @Inject(method = "method_17743", at = @At("HEAD"), cancellable = true)
    private void linen$missUnloadedBlock(ClipContext context, BlockPos pos, CallbackInfoReturnable<BlockHitResult> cir) {
        if (!ChunkLoadHelper.canReadWithoutLoading((BlockGetter) this, pos)) {
            cir.setReturnValue(RaycastMiss.of(context));
        }
    }
}
