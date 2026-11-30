package com.victorgponce.linen.threading.mixin.thread_checks;

import com.victorgponce.linen.threading.ThreadCheck;
import com.victorgponce.linen.threading.ThreadChecks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Folia patch 0003 Threaded Regions TickThread checks in LevelChunk
@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {

    @Shadow
    @Final
    Level level;

    @Inject(method = "setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"))
    private void linen$checkSetBlockState(CallbackInfoReturnable<BlockState> cir) {
        ThreadChecks.check(this.level, ThreadCheck.SET_BLOCK_STATE);
    }
}
