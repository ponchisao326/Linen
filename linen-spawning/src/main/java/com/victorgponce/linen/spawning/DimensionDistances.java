package com.victorgponce.linen.spawning;

import com.victorgponce.linen.common.feature.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.protocol.game.ClientboundSetChunkCacheRadiusPacket;
import net.minecraft.network.protocol.game.ClientboundSetSimulationDistancePacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.Level;

import java.util.List;

// Spigot patch 0007 View Distance in ServerLevel and PlayerList
public final class DimensionDistances {

    private static final String MOONRISE = "moonrise";
    private static final boolean CHUNK_LOADER_SENDS_DISTANCES = FabricLoader.getInstance().isModLoaded(MOONRISE);
    private static final long SIGNATURE_BASE = DistanceRule.MAX_DISTANCE + 1;
    private static final List<Setting<Integer>> SETTINGS = List.of(SpawningFeatures.OVERWORLD_VIEW_DISTANCE, SpawningFeatures.OVERWORLD_SIMULATION_DISTANCE, SpawningFeatures.NETHER_VIEW_DISTANCE, SpawningFeatures.NETHER_SIMULATION_DISTANCE, SpawningFeatures.END_VIEW_DISTANCE, SpawningFeatures.END_SIMULATION_DISTANCE);

    private static volatile boolean enabled;

    private DimensionDistances() {
    }

    public static void enable() {
        enabled = true;
    }

    public static int viewDistance(ServerLevel level) {
        int global = level.getServer().getPlayerList().getViewDistance();
        return enabled ? viewDistance(level.dimension(), global) : global;
    }

    public static int simulationDistance(ServerLevel level) {
        int global = level.getServer().getPlayerList().getSimulationDistance();
        return enabled ? simulationDistance(level.dimension(), global) : global;
    }

    public static int viewDistance(ResourceKey<Level> dimension, int global) {
        return DistanceRule.viewDistance(configured(dimension, SpawningFeatures.OVERWORLD_VIEW_DISTANCE, SpawningFeatures.NETHER_VIEW_DISTANCE, SpawningFeatures.END_VIEW_DISTANCE), global);
    }

    public static int simulationDistance(ResourceKey<Level> dimension, int global) {
        return DistanceRule.simulationDistance(configured(dimension, SpawningFeatures.OVERWORLD_SIMULATION_DISTANCE, SpawningFeatures.NETHER_SIMULATION_DISTANCE, SpawningFeatures.END_SIMULATION_DISTANCE), global);
    }

    public static long signature() {
        long signature = 0;
        for (int i = 0; i < SETTINGS.size(); i++) {
            signature = signature * SIGNATURE_BASE + SETTINGS.get(i).get();
        }
        return signature;
    }

    public static void sendDistances(ServerGamePacketListenerImpl connection, ServerLevel level) {
        if (CHUNK_LOADER_SENDS_DISTANCES) {
            return;
        }
        connection.send(new ClientboundSetChunkCacheRadiusPacket(viewDistance(level)));
        connection.send(new ClientboundSetSimulationDistancePacket(simulationDistance(level)));
    }

    public static void correctBroadcast(PlayerList players) {
        if (CHUNK_LOADER_SENDS_DISTANCES) {
            return;
        }
        for (ServerPlayer player : players.getPlayers()) {
            ResourceKey<Level> dimension = player.serverLevel().dimension();
            int view = viewDistance(dimension, players.getViewDistance());
            if (view != players.getViewDistance()) {
                player.connection.send(new ClientboundSetChunkCacheRadiusPacket(view));
            }
            int simulation = simulationDistance(dimension, players.getSimulationDistance());
            if (simulation != players.getSimulationDistance()) {
                player.connection.send(new ClientboundSetSimulationDistancePacket(simulation));
            }
        }
    }

    public static void reapply(MinecraftServer server) {
        PlayerList players = server.getPlayerList();
        for (ServerLevel level : server.getAllLevels()) {
            level.getChunkSource().setViewDistance(viewDistance(level.dimension(), players.getViewDistance()));
            level.getChunkSource().setSimulationDistance(simulationDistance(level.dimension(), players.getSimulationDistance()));
        }
        for (ServerPlayer player : players.getPlayers()) {
            sendDistances(player.connection, player.serverLevel());
        }
    }

    private static int configured(ResourceKey<Level> dimension, Setting<Integer> overworld, Setting<Integer> nether, Setting<Integer> end) {
        if (Level.OVERWORLD.equals(dimension)) {
            return overworld.get();
        }
        if (Level.NETHER.equals(dimension)) {
            return nether.get();
        }
        if (Level.END.equals(dimension)) {
            return end.get();
        }
        return DistanceRule.USE_SERVER_PROPERTIES;
    }
}
