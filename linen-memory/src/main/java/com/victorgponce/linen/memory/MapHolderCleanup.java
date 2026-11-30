package com.victorgponce.linen.memory;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.RuntimeFeature;
import com.victorgponce.linen.memory.mixin.map_holder_cleanup.DimensionDataStorageAccessor;
import com.victorgponce.linen.memory.mixin.map_holder_cleanup.MapItemSavedDataAccessor;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Spigot patch 0060 Plug WorldMap Memory Leak in MapItemSavedData
public final class MapHolderCleanup implements RuntimeFeature {

    private final List<ServerPlayer> unloadedPlayers = new ArrayList<>();

    @Override
    public Feature feature() {
        return MemoryFeatures.MAP_HOLDER_CLEANUP;
    }

    @Override
    public void install() {
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> {
            if (entity instanceof ServerPlayer player) {
                this.unloadedPlayers.add(player);
            }
        });
        ServerTickEvents.END_SERVER_TICK.register(this::releaseRemovedPlayers);
    }

    private void releaseRemovedPlayers(MinecraftServer server) {
        if (this.unloadedPlayers.isEmpty()) {
            return;
        }
        List<ServerPlayer> removed = this.unloadedPlayers.stream().filter(ServerPlayer::isRemoved).toList();
        this.unloadedPlayers.clear();
        if (removed.isEmpty()) {
            return;
        }
        for (SavedData data : cachedData(((DimensionDataStorageAccessor) server.overworld().getDataStorage()).linen$cache())) {
            if (data instanceof MapItemSavedData map) {
                releaseHolders((MapItemSavedDataAccessor) map, removed);
            }
        }
    }

    private static List<SavedData> cachedData(Map<String, SavedData> cache) {
        synchronized (cache) {
            return new ArrayList<>(cache.values());
        }
    }

    private static void releaseHolders(MapItemSavedDataAccessor map, List<ServerPlayer> removed) {
        for (ServerPlayer player : removed) {
            MapItemSavedData.HoldingPlayer holder = map.linen$carriedByPlayers().remove(player);
            if (holder != null) {
                map.linen$carriedBy().remove(holder);
                map.linen$removeDecoration(player.getName().getString());
            }
        }
    }
}
