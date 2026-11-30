package com.victorgponce.linen.scheduler;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

public final class LinenScheduler implements ModInitializer {

    @Override
    public void onInitialize() {
        ServerThreadScheduler<Level, Entity> ticks = SchedulerRuntime.ticks();
        ServerTickEvents.END_SERVER_TICK.register(server -> ticks.tick());
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> ticks.entityLoaded(entity));
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, level) -> ticks.entityUnloaded(entity));
        ServerEntityWorldChangeEvents.AFTER_ENTITY_CHANGE_WORLD.register((original, replacement, origin, destination) -> ticks.entityReplaced(original, replacement));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> ticks.entityReplaced(oldPlayer, newPlayer));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SchedulerRuntime.close());
    }
}
