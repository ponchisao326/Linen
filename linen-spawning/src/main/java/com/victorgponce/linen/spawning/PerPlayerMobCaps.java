package com.victorgponce.linen.spawning;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LocalMobCapCalculator;

import java.util.List;

// Paper patch 0991 Optional per player mob spawns in ServerChunkCache
public final class PerPlayerMobCaps extends LocalMobCapCalculator {

    private static final int CATEGORIES = MobCategory.values().length;

    private final MobCapLedger ledger;

    private PerPlayerMobCaps(ChunkMap chunkMap, MobCapLedger ledger) {
        super(chunkMap);
        this.ledger = ledger;
    }

    public static PerPlayerMobCaps create(ChunkMap chunkMap, ServerLevel level) {
        List<ServerPlayer> players = level.players();
        int[] chunkX = new int[players.size()];
        int[] chunkZ = new int[players.size()];
        int count = 0;
        for (ServerPlayer player : players) {
            if (player.isSpectator()) {
                continue;
            }
            ChunkPos pos = player.chunkPosition();
            chunkX[count] = pos.x;
            chunkZ[count] = pos.z;
            count++;
        }
        int radius = Math.min(DimensionDistances.simulationDistance(level), DimensionDistances.viewDistance(level));
        return new PerPlayerMobCaps(chunkMap, new MobCapLedger(new ChunkSquareIndex(chunkX, chunkZ, count, radius), count, CATEGORIES));
    }

    @Override
    public void addMob(ChunkPos pos, MobCategory category) {
        this.ledger.addMob(pos.x, pos.z, category.ordinal());
    }

    @Override
    public boolean canSpawn(MobCategory category, ChunkPos pos) {
        return this.room(category, pos) > 0;
    }

    public int room(MobCategory category, ChunkPos pos) {
        return this.ledger.room(pos.x, pos.z, category.ordinal(), category.getMaxInstancesPerChunk());
    }
}
