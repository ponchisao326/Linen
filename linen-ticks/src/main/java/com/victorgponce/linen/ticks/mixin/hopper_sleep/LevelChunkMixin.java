package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.victorgponce.linen.ticks.HopperSleep;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
abstract class LevelChunkMixin {

    @Shadow
    @Final
    Level level;

    @Shadow
    private boolean loaded;

    @Inject(method = "setBlockState(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Z)Lnet/minecraft/world/level/block/state/BlockState;", at = @At("HEAD"))
    private void linen$wakeHoppersOnBlockChange(BlockPos pos, BlockState state, boolean moved, CallbackInfoReturnable<BlockState> cir) {
        if (this.loaded) {
            HopperSleep.wakeAt(this.level, pos);
        }
    }

    @Inject(method = "setBlockEntity", at = @At("HEAD"))
    private void linen$wakeHoppersOnBlockEntity(BlockEntity blockEntity, CallbackInfo ci) {
        if (this.loaded) {
            HopperSleep.wakeAt(this.level, blockEntity.getBlockPos());
        }
    }

    @Inject(method = "removeBlockEntity", at = @At("HEAD"))
    private void linen$wakeHoppersOnBlockEntityRemoval(BlockPos pos, CallbackInfo ci) {
        if (this.loaded) {
            HopperSleep.wakeAt(this.level, pos);
        }
    }
}
