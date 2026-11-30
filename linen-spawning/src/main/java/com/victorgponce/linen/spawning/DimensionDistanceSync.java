package com.victorgponce.linen.spawning;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

public final class DimensionDistanceSync implements RuntimeFeature {

    private long applied;

    @Override
    public Feature feature() {
        return SpawningFeatures.PER_DIMENSION_DISTANCES;
    }

    @Override
    public void install() {
        DimensionDistances.enable();
        this.applied = DimensionDistances.signature();
        ServerTickEvents.END_SERVER_TICK.register(this::reapplyChangedSettings);
    }

    private void reapplyChangedSettings(MinecraftServer server) {
        long current = DimensionDistances.signature();
        if (current != this.applied) {
            this.applied = current;
            DimensionDistances.reapply(server);
        }
    }
}
