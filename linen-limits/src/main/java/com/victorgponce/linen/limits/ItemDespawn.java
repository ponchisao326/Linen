package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.feature.Setting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.IdentityHashMap;
import java.util.Map;

// Spigot patch 0010 Item Despawn Rate and Paper patch 0308 Alternative item despawn rate
public final class ItemDespawn {

    private static final Map<Item, Setting<Integer>> ITEM_RATES = resolveItems();

    private ItemDespawn() {
    }

    public static Setting<Integer> settingFor(Item item) {
        return ITEM_RATES.get(item);
    }

    public static int rate(Setting<Integer> itemRate) {
        boolean perItemRates = LimitsSettings.PER_ITEM_DESPAWN_RATES.get();
        int listed = perItemRates && itemRate != null ? itemRate.get() : ItemDespawnRates.UNSET;
        return ItemDespawnRates.effective(LimitsSettings.ITEM_DESPAWN_RATE.get(), perItemRates, listed);
    }

    private static Map<Item, Setting<Integer>> resolveItems() {
        Map<Item, Setting<Integer>> resolved = new IdentityHashMap<>();
        LimitsSettings.ITEM_DESPAWN_RATES.forEach((path, setting) -> BuiltInRegistries.ITEM.getOptional(ResourceLocation.withDefaultNamespace(path)).ifPresent(item -> resolved.put(item, setting)));
        return resolved;
    }
}
