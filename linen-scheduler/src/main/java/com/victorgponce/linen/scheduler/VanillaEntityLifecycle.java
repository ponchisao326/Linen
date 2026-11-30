package com.victorgponce.linen.scheduler;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

final class VanillaEntityLifecycle implements EntityLifecycle<Level, Entity> {

    @Override
    public boolean isRemoved(Entity entity) {
        return entity.isRemoved();
    }

    @Override
    public Level levelOf(Entity entity) {
        return entity.level();
    }

    @Override
    public boolean isLoaded(Level level) {
        return level instanceof ServerLevel serverLevel && serverLevel.getServer().getLevel(serverLevel.dimension()) == serverLevel;
    }
}
