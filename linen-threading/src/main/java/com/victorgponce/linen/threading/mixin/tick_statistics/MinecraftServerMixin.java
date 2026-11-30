package com.victorgponce.linen.threading.mixin.tick_statistics;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.victorgponce.linen.threading.TickStatistics;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;

import java.util.function.BooleanSupplier;

// Folia patch 0003 Threaded Regions TickRegionScheduler tick time measurement in MinecraftServer
@Mixin(MinecraftServer.class)
abstract class MinecraftServerMixin {

    @WrapMethod(method = "tickServer(Ljava/util/function/BooleanSupplier;)V")
    private void linen$measureTick(BooleanSupplier hasTimeLeft, Operation<Void> original) {
        TickStatistics.tickStarted();
        original.call(hasTimeLeft);
        TickStatistics.tickFinished();
    }
}
