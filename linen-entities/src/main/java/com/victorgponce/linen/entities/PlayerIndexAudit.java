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
import java.util.UUID;

public final class PlayerIndexAudit implements RuntimeFeature {

    private static final int AUDIT_INTERVAL_TICKS = 100;

    private long checks;
    private long mismatches;

    @Override
    public Feature feature() {
        return EntitiesFeatures.INDEXED_PLAYER_LOOKUP;
    }

    @Override
    public void install() {
        if (!Linen.DEBUG) {
            return;
        }
        ServerTickEvents.END_SERVER_TICK.register(this::auditEveryInterval);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> Linen.LOGGER.info("Linen debug player index checks {} mismatches {}", this.checks, this.mismatches));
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
        PlayerIndex<ServerPlayer> index = ((IndexedPlayers) level).linen$playerIndex();
        for (ServerPlayer player : players) {
            UUID uuid = player.getUUID();
            this.checks++;
            if (index.find(uuid) != firstWithUuid(players, uuid)) {
                this.mismatches++;
                Linen.LOGGER.warn("Linen player index disagrees with the player list of {} for {}", level.dimension().location(), uuid);
            }
        }
    }

    private static ServerPlayer firstWithUuid(List<ServerPlayer> players, UUID uuid) {
        for (ServerPlayer player : players) {
            if (uuid.equals(player.getUUID())) {
                return player;
            }
        }
        return null;
    }
}
