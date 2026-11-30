package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.feature.Setting;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class LimitsSettings {

    private static final int UNLIMITED = -1;
    private static final int MAX_ENTITIES_PER_CHUNK = 100000;
    private static final int MAX_COLLISIONS = 1024;
    private static final int MAX_TNT = 100000;
    private static final List<String> LIMITED_ENTITY_TYPES = List.of("experience_orb", "snowball", "ender_pearl", "arrow", "fireball", "small_fireball");

    public static final Map<String, Setting<Integer>> ENTITY_LIMITS = entityLimits();
    public static final Setting<Integer> MAX_ENTITY_COLLISIONS = Setting.integer("max-entity-collisions", 8, 0, MAX_COLLISIONS);
    public static final Setting<Integer> MAX_TNT_PER_TICK = Setting.integer("max-tnt-per-tick", 100, 0, MAX_TNT);
    public static final Setting<Integer> ITEM_DESPAWN_RATE = Setting.integer("item-despawn-rate", 6000, 0, ItemDespawnRates.MAX_RATE);
    public static final Setting<Boolean> PER_ITEM_DESPAWN_RATES = Setting.flag("per-item-rates", false);
    public static final Map<String, Setting<Integer>> ITEM_DESPAWN_RATES = itemDespawnRates();
    public static final Setting<Integer> ARROW_DESPAWN_RATE = Setting.integer("arrow-despawn-rate", 1200, 0, ArrowDespawnRates.MAX_RATE);
    public static final Setting<Integer> TRIDENT_DESPAWN_RATE = Setting.integer("trident-despawn-rate", ArrowDespawnRates.UNSET, ArrowDespawnRates.UNSET, ArrowDespawnRates.MAX_RATE);
    public static final Setting<Integer> NON_PLAYER_ARROW_DESPAWN_RATE = Setting.integer("non-player-arrow-despawn-rate", ArrowDespawnRates.UNSET, ArrowDespawnRates.UNSET, ArrowDespawnRates.MAX_RATE);
    public static final Setting<Integer> CREATIVE_ARROW_DESPAWN_RATE = Setting.integer("creative-arrow-despawn-rate", ArrowDespawnRates.UNSET, ArrowDespawnRates.UNSET, ArrowDespawnRates.MAX_RATE);

    private LimitsSettings() {
    }

    private static Map<String, Setting<Integer>> entityLimits() {
        Map<String, Setting<Integer>> limits = new LinkedHashMap<>();
        for (String type : LIMITED_ENTITY_TYPES) {
            limits.put(type, Setting.integer(SettingKeys.fromPath(type), UNLIMITED, UNLIMITED, MAX_ENTITIES_PER_CHUNK));
        }
        return Collections.unmodifiableMap(limits);
    }

    private static Map<String, Setting<Integer>> itemDespawnRates() {
        Map<String, Setting<Integer>> rates = new LinkedHashMap<>();
        ItemDespawnRates.defaultItemRates().forEach((item, rate) -> rates.put(item, Setting.integer(SettingKeys.fromPath(item), rate, ItemDespawnRates.UNSET, ItemDespawnRates.MAX_RATE)));
        return Collections.unmodifiableMap(rates);
    }
}
