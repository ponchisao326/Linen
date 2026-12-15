package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.victorgponce.linen.ticks.HopperSleep;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntity.class)
abstract class BlockEntityMixin {

    @Shadow
    protected Level level;

    @Shadow
    @Final
    protected BlockPos worldPosition;

    @Inject(method = "setChanged(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("HEAD"))
    private static void linen$wakeHoppersOnChange(Level level, BlockPos pos, BlockState state, CallbackInfo ci) {
        HopperSleep.wakeAt(level, pos);
    }

    @Inject(method = {"loadWithComponents", "loadCustomOnly", "applyComponents"}, at = @At("TAIL"), require = 3)
    private void linen$wakeHoppersOnReload(CallbackInfo ci) {
        HopperSleep.wakeAt(this.level, this.worldPosition);
    }

    @Inject(method = "setRemoved", at = @At("HEAD"))
    private void linen$forgetRemovedHopper(CallbackInfo ci) {
        if ((Object) this instanceof HopperBlockEntity hopper) {
            HopperSleep.forget(hopper);
        }
    }
}
