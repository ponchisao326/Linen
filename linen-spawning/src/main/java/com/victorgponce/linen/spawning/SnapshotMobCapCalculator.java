package com.victorgponce.linen.spawning;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LocalMobCapCalculator;

import java.util.List;

public final class SnapshotMobCapCalculator extends LocalMobCapCalculator {

    private static final int CATEGORIES = MobCategory.values().length;

    private final NearbyPlayerCaps caps;

    private SnapshotMobCapCalculator(ChunkMap chunkMap, NearbyPlayerCaps caps) {
        super(chunkMap);
        this.caps = caps;
    }

    public static SnapshotMobCapCalculator create(ChunkMap chunkMap, ServerLevel level) {
        List<ServerPlayer> players = level.players();
        int count = players.size();
        double[] x = new double[count];
        double[] z = new double[count];
        boolean[] spectator = new boolean[count];
        for (int i = 0; i < count; i++) {
            ServerPlayer player = players.get(i);
            x[i] = player.getX();
            z[i] = player.getZ();
            spectator[i] = player.isSpectator();
        }
        return new SnapshotMobCapCalculator(chunkMap, new NearbyPlayerCaps(x, z, spectator, count, CATEGORIES));
    }

    @Override
    public void addMob(ChunkPos pos, MobCategory category) {
        this.caps.addMob(pos.x, pos.z, category.ordinal());
    }

    @Override
    public boolean canSpawn(MobCategory category, ChunkPos pos) {
        return this.caps.canSpawn(pos.x, pos.z, category.ordinal(), category.getMaxInstancesPerChunk());
    }
}
