package com.victorgponce.linen.entities;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.Vec3;

// Spigot patch 0011 Entity Activation Range
public final class EntityActivation {

    public static final int PISTON_MOVE_IMMUNITY = 20;
    public static final int STICKY_PUSH_IMMUNITY = 10;

    private EntityActivation() {
    }

    public static void activateEntities(ServerLevel level, LevelEntityGetter<Entity> entities, LevelActivation activation) {
        MinecraftServer server = level.getServer();
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        long now = server.getTickCount();
        activation.begin(now, settings);
        int simulationDistance = server.getPlayerList().getSimulationDistance();
        int height = level.getHeight();
        for (ServerPlayer player : level.players()) {
            state(player).setActivatedTick(now);
            if (settings.ignoreSpectators() && player.isSpectator()) {
                continue;
            }
            ActivationArea area = ActivationArea.around(player.getBoundingBox(), settings.ranges(), simulationDistance, height);
            entities.get(area.reach(), entity -> ActivationRules.activate(entity, state(entity), EntityActivationFacts.INSTANCE, area, entity.getBoundingBox(), now, settings));
        }
    }

    public static boolean isActive(Entity entity, LevelActivation activation) {
        return ActivationRules.isActive(entity, state(entity), EntityActivationFacts.INSTANCE, activation);
    }

    public static void inactiveTick(Entity entity, LevelActivation activation) {
        InactiveTicks.tick(entity, state(entity), activation.settings());
    }

    public static void inactiveRide(Entity vehicle, Entity passenger, LevelActivation activation) {
        passenger.setDeltaMovement(Vec3.ZERO);
        inactiveTick(passenger, activation);
        vehicle.positionRider(passenger);
    }

    public static void pushed(Entity entity, int ticks) {
        if (entity.level() instanceof ServerLevel level) {
            state(entity).immunizeUntil(level.getServer().getTickCount() + (long) ticks);
        }
    }

    public static boolean holdsSelfMovement(Entity entity, MoverType type, Vec3 movement) {
        if (!state(entity).temporarilyActive() || entity instanceof ItemEntity || movement != entity.getDeltaMovement() || type != MoverType.SELF) {
            return false;
        }
        entity.setDeltaMovement(Vec3.ZERO);
        entity.level().getProfiler().pop();
        return true;
    }

    private static ActivationState state(Entity entity) {
        return ((ActivatedEntity) entity).linen$activationState();
    }
}
