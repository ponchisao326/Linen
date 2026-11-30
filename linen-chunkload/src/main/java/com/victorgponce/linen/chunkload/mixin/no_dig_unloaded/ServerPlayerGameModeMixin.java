package com.victorgponce.linen.chunkload.mixin.no_dig_unloaded;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.victorgponce.linen.chunkload.ChunkLoadHelper;
import com.victorgponce.linen.chunkload.UnloadedFallbacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0265 Don't allow digging into unloaded chunks in ServerPlayerGameMode
@Mixin(value = ServerPlayerGameMode.class, priority = 1100)
abstract class ServerPlayerGameModeMixin {

    @Shadow
    protected ServerLevel level;

    @Shadow
    private boolean isDestroyingBlock;

    @Inject(method = "handleBlockBreakAction", at = @At("HEAD"), cancellable = true)
    private void linen$ignoreDiggingInUnloadedChunk(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction face, int maxBuildHeight, int sequence, CallbackInfo ci) {
        if (!ChunkLoadHelper.isChunkLoaded(this.level, pos)) {
            ci.cancel();
        }
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 0))
    private BlockState linen$dropDelayedDestroyInUnloadedChunk(ServerLevel level, BlockPos pos, Operation<BlockState> original) {
        return ChunkLoadHelper.canReadWithoutLoading(level, pos) ? original.call(level, pos) : UnloadedFallbacks.absentBlock();
    }

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;", ordinal = 1))
    private BlockState linen$stopDestroyingInUnloadedChunk(ServerLevel level, BlockPos pos, Operation<BlockState> original, @Cancellable CallbackInfo ci) {
        if (ChunkLoadHelper.canReadWithoutLoading(level, pos)) {
            return original.call(level, pos);
        }
        this.isDestroyingBlock = false;
        ci.cancel();
        return UnloadedFallbacks.absentBlock();
    }
}
