package com.victorgponce.linen.memory;

import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.nbt.Tag;

import java.util.Map;

// Paper patch 0337 Reduce memory footprint of CompoundTag
public final class CompactTagMaps {

    public static final float LOAD_FACTOR = 0.8F;
    public static final int EXPECTED_KEYS = 2;

    private CompactTagMaps() {
    }

    public static Map<String, Tag> empty() {
        return new Object2ObjectOpenHashMap<>(EXPECTED_KEYS, LOAD_FACTOR);
    }

    public static Map<String, Tag> deepCopy(Map<String, Tag> tags) {
        Object2ObjectOpenHashMap<String, Tag> copy = new Object2ObjectOpenHashMap<>(tags.size(), LOAD_FACTOR);
        if (tags instanceof Object2ObjectOpenHashMap<String, Tag> compact) {
            ObjectIterator<Object2ObjectMap.Entry<String, Tag>> entries = compact.object2ObjectEntrySet().fastIterator();
            while (entries.hasNext()) {
                Object2ObjectMap.Entry<String, Tag> entry = entries.next();
                copy.put(entry.getKey(), entry.getValue().copy());
            }
            return copy;
        }
        for (Map.Entry<String, Tag> entry : tags.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().copy());
        }
        return copy;
    }

    public static Map<String, Tag> shallowCopy(Map<String, Tag> tags) {
        Object2ObjectOpenHashMap<String, Tag> copy = new Object2ObjectOpenHashMap<>(tags.size(), LOAD_FACTOR);
        copy.putAll(tags);
        return copy;
    }
}
