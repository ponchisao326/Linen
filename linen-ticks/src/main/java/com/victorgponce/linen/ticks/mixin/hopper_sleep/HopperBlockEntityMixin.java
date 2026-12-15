package com.victorgponce.linen.ticks.mixin.hopper_sleep;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.HopperSleep;
import com.victorgponce.linen.ticks.HopperSleepState;
import com.victorgponce.linen.ticks.SleepingHopper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BooleanSupplier;

@Mixin(value = HopperBlockEntity.class, priority = 900)
abstract class HopperBlockEntityMixin implements SleepingHopper {

    @Unique
    private HopperSleepState linen$sleepState;

    @Unique
    private long linen$retryAt;

    @WrapOperation(method = "pushItemsTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryMoveItems(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/HopperBlockEntity;Ljava/util/function/BooleanSupplier;)Z"))
    private static boolean linen$skipWhileAsleep(Level level, BlockPos pos, BlockState state, HopperBlockEntity hopper, BooleanSupplier suckIn, Operation<Boolean> original) {
        if (HopperSleep.asleep(hopper)) {
            return false;
        }
        boolean moved = original.call(level, pos, state, hopper, suckIn);
        if (!moved) {
            HopperSleep.afterFailedPass(level, pos, state, hopper);
        }
        return moved;
    }

    @Inject(method = "setItem", at = @At("TAIL"))
    private void linen$wakeOnInsert(int slot, ItemStack stack, CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        HopperSleep.wakeAt(self.getLevel(), self.getBlockPos());
    }

    @Override
    public HopperSleepState linen$sleepState() {
        return this.linen$sleepState;
    }

    @Override
    public void linen$setSleepState(HopperSleepState state) {
        this.linen$sleepState = state;
    }

    @Override
    public long linen$retryAt() {
        return this.linen$retryAt;
    }

    @Override
    public void linen$setRetryAt(long gameTime) {
        this.linen$retryAt = gameTime;
    }
}
