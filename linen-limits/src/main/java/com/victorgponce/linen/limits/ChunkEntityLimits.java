package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.Linen;
import com.victorgponce.linen.common.feature.Setting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

// Paper patch 1000 Entity load save limit per chunk
public final class ChunkEntityLimits {

    private static final String ID_TAG = "id";
    private static final Map<EntityType<?>, Setting<Integer>> LIMITS = resolveTypes();

    private ChunkEntityLimits() {
    }

    public static Stream<Entity> limitSaved(Stream<Entity> entities) {
        Map<EntityType<?>, Integer> limits = activeLimits();
        if (limits.isEmpty()) {
            return entities;
        }
        ChunkEntityCounter<EntityType<?>> counter = new ChunkEntityCounter<>(limits);
        return entities.filter(entity -> counter.admit(entity.getType()));
    }

    public static List<Entity> limitSaved(List<Entity> entities) {
        Map<EntityType<?>, Integer> limits = activeLimits();
        return limits.isEmpty() ? entities : new ChunkEntityCounter<>(limits).keep(entities, Entity::getType);
    }

    public static <T extends Tag> List<T> limitLoaded(List<T> tags) {
        Map<EntityType<?>, Integer> limits = activeLimits();
        if (limits.isEmpty() || tags.isEmpty()) {
            return tags;
        }
        ChunkEntityCounter<EntityType<?>> counter = new ChunkEntityCounter<>(limits);
        List<T> kept = counter.keep(tags, ChunkEntityLimits::typeOf);
        if (counter.dropped() > 0) {
            Linen.LOGGER.warn("Dropped {} entities over the per chunk limit while loading a chunk", counter.dropped());
        }
        return kept;
    }

    private static EntityType<?> typeOf(Tag tag) {
        if (!(tag instanceof CompoundTag compound)) {
            return null;
        }
        ResourceLocation id = ResourceLocation.tryParse(compound.getString(ID_TAG));
        return id == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
    }

    private static Map<EntityType<?>, Integer> activeLimits() {
        Map<EntityType<?>, Integer> active = null;
        for (Map.Entry<EntityType<?>, Setting<Integer>> entry : LIMITS.entrySet()) {
            int limit = entry.getValue().get();
            if (limit >= 0) {
                if (active == null) {
                    active = new IdentityHashMap<>();
                }
                active.put(entry.getKey(), limit);
            }
        }
        return active == null ? Map.of() : active;
    }

    private static Map<EntityType<?>, Setting<Integer>> resolveTypes() {
        Map<EntityType<?>, Setting<Integer>> resolved = new IdentityHashMap<>();
        LimitsSettings.ENTITY_LIMITS.forEach((path, setting) -> BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.withDefaultNamespace(path)).ifPresent(type -> resolved.put(type, setting)));
        return resolved;
    }
}
