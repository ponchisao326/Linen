package com.victorgponce.linen.entities;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;

public record PathMobSnapshot(float[] malus, float maxUpStep, int maxFallDistance, AABB boundingBox, double x, double y, double z) {

    private static final PathType[] TYPES = PathType.values();

    public static PathMobSnapshot of(Mob mob) {
        float[] malus = new float[TYPES.length];
        for (PathType type : TYPES) {
            malus[type.ordinal()] = mob.getPathfindingMalus(type);
        }
        return new PathMobSnapshot(malus, mob.maxUpStep(), mob.getMaxFallDistance(), mob.getBoundingBox(), mob.getX(), mob.getY(), mob.getZ());
    }

    public float malus(PathType type) {
        return this.malus[type.ordinal()];
    }
}
