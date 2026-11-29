package com.victorgponce.linen.io;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class IncrementalPlayerSaves implements RuntimeFeature {

    @Override
    public Feature feature() {
        return IoFeatures.INCREMENTAL_PLAYER_AUTOSAVE;
    }

    @Override
    public void install() {
        ServerTickEvents.END_SERVER_TICK.register(IncrementalPlayerSaves::saveDuePlayers);
    }

    private static void saveDuePlayers(MinecraftServer server) {
        long now = server.getTickCount();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            SaveTracked tracked = (SaveTracked) player;
            if (tracked.linen$lastSaveTick() < 0) {
                tracked.linen$markSaved(now);
            }
        }
        for (ServerPlayer player : PlayerSaveSchedule.due(server.getPlayerList().getPlayers(), player -> ((SaveTracked) player).linen$lastSaveTick(), now)) {
            ((PlayerSaver) server.getPlayerList()).linen$save(player);
        }
    }
}
