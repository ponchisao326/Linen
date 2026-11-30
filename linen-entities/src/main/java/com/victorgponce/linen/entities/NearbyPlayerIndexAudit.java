package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public final class NearbyPlayerIndexAudit implements RuntimeFeature {

    private static final int AUDIT_INTERVAL_TICKS = 100;
    private static final double[] PROBE_DISTANCES = {8.0, 16.0, 32.0, 64.0};

    private long checks;
    private long mismatches;

    @Override
    public Feature feature() {
        return EntitiesFeatures.NEARBY_PLAYER_INDEX;
    }

    @Override
    public void install() {
        if (!Linen.DEBUG) {
            return;
        }
        ServerTickEvents.END_SERVER_TICK.register(this::auditEveryInterval);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Linen.LOGGER.info("Linen debug nearby player index checks {} mismatches {}", this.checks, this.mismatches));
    }

    private void auditEveryInterval(MinecraftServer server) {
        if (server.getTickCount() % AUDIT_INTERVAL_TICKS != 0) {
            return;
        }
        for (ServerLevel level : server.getAllLevels()) {
            this.audit(level);
        }
    }

    private void audit(ServerLevel level) {
        List<ServerPlayer> players = level.players();
        NearbyPlayerIndex<ServerPlayer> index = ((IndexedNearbyPlayers) level).linen$nearbyPlayers();
        this.checks++;
        if (!index.mirrors(players)) {
            this.mismatches++;
            Linen.LOGGER.warn("Linen nearby player index disagrees with the player list of {}", level.dimension().location());
            return;
        }
        for (ServerPlayer center : players) {
            this.checks++;
            if (((NearbyIndexedPlayer) center).linen$nearbyIndex() != index) {
                this.mismatches++;
                Linen.LOGGER.warn("Linen nearby player index of {} is not linked from {}", level.dimension().location(), center.getUUID());
            }
            this.probe(level, index, players, center);
        }
    }

    private void probe(ServerLevel level, NearbyPlayerIndex<ServerPlayer> index, List<ServerPlayer> players, ServerPlayer center) {
        ToDoubleFunction<ServerPlayer> squaredDistance = player -> player.distanceToSqr(center.getX(), center.getY(), center.getZ());
        Predicate<ServerPlayer> others = player -> player != center;
        for (double distance : PROBE_DISTANCES) {
            this.checks++;
            ServerPlayer indexed = NearbyPlayerQueries.nearest(index, players, squaredDistance, center.getX(), center.getZ(), distance, others);
            ServerPlayer linear = NearbyPlayerQueries.linearNearest(players, squaredDistance, distance, others);
            if (indexed != linear) {
                this.mismatches++;
                Linen.LOGGER.warn("Linen nearby player index answered differently from the player list of {} around {} within {}", level.dimension().location(), center.getUUID(), distance);
            }
        }
    }
}
