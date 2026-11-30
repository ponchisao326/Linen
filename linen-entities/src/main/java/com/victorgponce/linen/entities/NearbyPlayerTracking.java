package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

import java.util.List;

public final class NearbyPlayerTracking {

    private NearbyPlayerTracking() {
    }

    public static NearbyPlayerIndex<ServerPlayer> newIndex() {
        return new NearbyPlayerIndex<>(NearbyPlayerTracking::chunkKey);
    }

    public static void added(ServerLevel level, ServerPlayer player) {
        NearbyPlayerIndex<ServerPlayer> index = ((IndexedNearbyPlayers) level).linen$nearbyPlayers();
        index.added(player);
        ((NearbyIndexedPlayer) player).linen$setNearbyIndex(index);
    }

    public static void removed(ServerLevel level, ServerPlayer player, List<ServerPlayer> remaining) {
        NearbyPlayerIndex<ServerPlayer> index = ((IndexedNearbyPlayers) level).linen$nearbyPlayers();
        index.removed(player, remaining);
        NearbyIndexedPlayer indexed = (NearbyIndexedPlayer) player;
        if (indexed.linen$nearbyIndex() == index && !index.contains(player)) {
            indexed.linen$setNearbyIndex(null);
        }
    }

    public static void moved(ServerPlayer player) {
        NearbyPlayerIndex<ServerPlayer> index = ((NearbyIndexedPlayer) player).linen$nearbyIndex();
        if (index != null) {
            index.moved(player, chunkKey(player));
        }
    }

    private static long chunkKey(ServerPlayer player) {
        ChunkPos chunk = player.chunkPosition();
        return NearbyPlayerIndex.chunkKey(chunk.x, chunk.z);
    }
}
