package com.victorgponce.linen.limits;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Spigot patch 0010 Item Despawn Rate and Paper patch 0308 Alternative item despawn rate
public final class ItemDespawnRates {

    public static final int UNSET = -1;
    public static final int MAX_RATE = Short.MAX_VALUE;

    private static final int COBBLESTONE_RATE = 300;
    private static final List<String> LISTED_ITEMS = List.of("cobblestone", "cobbled_deepslate", "netherrack", "dirt", "gravel", "sand", "granite", "diorite", "andesite", "tuff", "rotten_flesh", "bone", "arrow", "string", "spider_eye", "gunpowder", "kelp", "bamboo", "cactus", "wheat_seeds");

    private ItemDespawnRates() {
    }

    public static Map<String, Integer> defaultItemRates() {
        Map<String, Integer> defaults = new LinkedHashMap<>();
        for (String item : LISTED_ITEMS) {
            defaults.put(item, item.equals("cobblestone") ? COBBLESTONE_RATE : UNSET);
        }
        return Collections.unmodifiableMap(defaults);
    }

    public static int effective(int globalRate, boolean perItemRates, int itemRate) {
        return perItemRates && itemRate >= 0 ? itemRate : globalRate;
    }

    public static int fakeItemAge(int rate) {
        return rate - 1;
    }
}
