package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.Optional;

// Paper unapplied patch 1036 Optimise nearby player retrieval in PlayerSensor
public final class NearbyPlayerSensing {

    private NearbyPlayerSensing() {
    }

    public static boolean sense(ServerLevel level, LivingEntity entity) {
        NearbyPlayerIndex<ServerPlayer> index = ((IndexedNearbyPlayers) level).linen$nearbyPlayers();
        List<Player> nearest = NearbyPlayerQueries.sensed(index, entity.getX(), entity.getZ(), player -> EntitySelector.NO_SPECTATORS.test(player) && entity.closerThan(player, NearbyPlayerQueries.SENSOR_RANGE), entity::distanceToSqr);
        if (nearest == null) {
            return false;
        }
        Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, nearest);
        Player visible = null;
        Player attackable = null;
        for (Player player : nearest) {
            if (!Sensor.isEntityTargetable(entity, player)) {
                continue;
            }
            if (visible == null) {
                visible = player;
            }
            if (attackable == null && Sensor.isEntityAttackable(entity, player)) {
                attackable = player;
            }
        }
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, visible);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, Optional.ofNullable(attackable));
        return true;
    }
}
