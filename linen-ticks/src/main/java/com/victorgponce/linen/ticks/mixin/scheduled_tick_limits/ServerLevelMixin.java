package com.victorgponce.linen.ticks.mixin.scheduled_tick_limits;

import com.victorgponce.linen.ticks.ScheduledTickBudgets;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

// Paper patch 0938 Configurable max block and fluid ticks in ServerLevel
@Mixin(ServerLevel.class)
abstract class ServerLevelMixin {

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/ticks/LevelTicks;tick(JILjava/util/function/BiConsumer;)V", ordinal = 0), index = 1)
    private int linen$limitBlockTicks(int vanillaLimit) {
        return ScheduledTickBudgets.blockTicks();
    }

    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/ticks/LevelTicks;tick(JILjava/util/function/BiConsumer;)V", ordinal = 1), index = 1)
    private int linen$limitFluidTicks(int vanillaLimit) {
        return ScheduledTickBudgets.fluidTicks();
    }
}
