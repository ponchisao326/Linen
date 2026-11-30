package com.victorgponce.linen.ticks.mixin.mob_spawner_tick_rate;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.victorgponce.linen.ticks.SpawnerTickRate;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BaseSpawner;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Paper patch 0047 Configurable mob spawner tick rate in BaseSpawner
@Mixin(BaseSpawner.class)
abstract class BaseSpawnerMixin {

    @Shadow
    private int spawnDelay;

    @Unique
    private int linen$countdown;

    @Inject(method = "serverTick", at = @At("HEAD"), cancellable = true)
    private void linen$throttleByRate(ServerLevel level, BlockPos pos, CallbackInfo ci) {
        int rate = SpawnerTickRate.rate();
        if (SpawnerTickRate.disabled(rate)) {
            ci.cancel();
            return;
        }
        int countdown = SpawnerTickRate.countdown(this.linen$countdown, this.spawnDelay, rate);
        if (countdown != SpawnerTickRate.EVALUATE) {
            this.linen$countdown = countdown;
            ci.cancel();
            return;
        }
        this.linen$countdown = rate;
    }

    @WrapOperation(method = "serverTick", at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/BaseSpawner;spawnDelay:I", opcode = Opcodes.PUTFIELD))
    private void linen$countDownByRate(BaseSpawner spawner, int vanillaDelay, Operation<Void> original) {
        original.call(spawner, SpawnerTickRate.decrement(this.spawnDelay, this.linen$countdown));
    }
}
