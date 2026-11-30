package com.victorgponce.linen.threading.mixin.thread_checks;

import com.victorgponce.linen.threading.ThreadCheck;
import com.victorgponce.linen.threading.ThreadChecks;
import net.minecraft.world.ticks.LevelTicks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Folia patch 0003 Threaded Regions TickThread checks in LevelTicks
@Mixin(LevelTicks.class)
abstract class LevelTicksMixin {

    @Inject(method = "schedule(Lnet/minecraft/world/ticks/ScheduledTick;)V", at = @At("HEAD"))
    private void linen$checkScheduleTick(CallbackInfo ci) {
        ThreadChecks.check(ThreadCheck.SCHEDULE_TICK);
    }
}
