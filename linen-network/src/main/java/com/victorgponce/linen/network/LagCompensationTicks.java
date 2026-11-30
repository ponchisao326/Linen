package com.victorgponce.linen.network;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;

// Paper patch 1026 Lag compensation ticks in MinecraftServer
public final class LagCompensationTicks implements RuntimeFeature {

    private static final LagTickClock CLOCK = new LagTickClock();

    public static long current() {
        return CLOCK.tick();
    }

    @Override
    public Feature feature() {
        return NetworkFeatures.LAG_COMPENSATION;
    }

    @Override
    public void install() {
        ServerTickEvents.START_SERVER_TICK.register(LagCompensationTicks::advance);
    }

    private static void advance(MinecraftServer server) {
        ServerTickRateManager rates = server.tickRateManager();
        CLOCK.advance(System.nanoTime(), rates.nanosecondsPerTick(), !rates.isFrozen() && !rates.isSprinting());
    }
}
