package com.victorgponce.linen.entities;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ExplosionExposure {

    private static final ExposureMemo<Key> CURRENT_EXPLOSION = new ExposureMemo<>();
    private static final ExposureMemo<Key> CURRENT_TICK = new ExposureMemo<>();

    private ExplosionExposure() {
    }

    public static void openExplosion() {
        CURRENT_EXPLOSION.open();
    }

    public static void closeExplosion() {
        CURRENT_EXPLOSION.close();
    }

    public static float withinExplosion(Vec3 center, Entity entity, ExposureMemo.Exposure exposure) {
        return CURRENT_EXPLOSION.scoped(Key.of(center, entity), exposure);
    }

    public static float withinTick(Vec3 center, Entity entity, ExposureMemo.Exposure exposure) {
        return CURRENT_TICK.remember(Key.of(center, entity), exposure);
    }

    public static void endTick() {
        CURRENT_TICK.clear();
    }

    private record Key(Level level, double x, double y, double z, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {

        static Key of(Vec3 center, Entity entity) {
            AABB box = entity.getBoundingBox();
            return new Key(entity.level(), center.x, center.y, center.z, box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
        }
    }
}
