package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class LimitsFeatures implements FeatureCatalog {

    public static final Feature CHUNK_ENTITY_LIMIT = Feature.behavior("limits.chunk-entity-limit", "Paper patch 1000 Entity load save limit per chunk").withSettings(settings(LimitsSettings.ENTITY_LIMITS.values()));
    public static final Feature ENTITY_COLLISION_CAP = Feature.behavior("limits.entity-collision-cap", "Paper patch 0126 Cap Entity Collisions").withSettings(LimitsSettings.MAX_ENTITY_COLLISIONS);
    public static final Feature TNT_TICK_LIMIT = Feature.behavior("limits.tnt-tick-limit", "Spigot patch 0063 Limit TNT Detonations per tick").withSettings(LimitsSettings.MAX_TNT_PER_TICK);
    public static final Feature ARMOR_STAND_NO_TICK = Feature.behavior("limits.armor-stand-no-tick", "Paper patch 0217 Allow disabling armor stand ticking");
    public static final Feature ITEM_DESPAWN = Feature.behavior("limits.item-despawn", "Spigot patch 0010 Item Despawn Rate and Paper patch 0308 Alternative item despawn rate").withSettings(settings(LimitsSettings.ITEM_DESPAWN_RATES.values(), LimitsSettings.ITEM_DESPAWN_RATE, LimitsSettings.PER_ITEM_DESPAWN_RATES));
    public static final Feature ARROW_DESPAWN = Feature.behavior("limits.arrow-despawn", "Spigot patch 0022 Arrow Despawn Rate").withSettings(LimitsSettings.ARROW_DESPAWN_RATE, LimitsSettings.TRIDENT_DESPAWN_RATE);
    public static final Feature PICKUP_ARROW_DESPAWN = Feature.behavior("limits.pickup-arrow-despawn", "Paper patch 0071 Configurable Non Player Arrow Despawn Rate").withSettings(LimitsSettings.NON_PLAYER_ARROW_DESPAWN_RATE, LimitsSettings.CREATIVE_ARROW_DESPAWN_RATE);

    @Override
    public List<Feature> features() {
        return List.of(CHUNK_ENTITY_LIMIT, ENTITY_COLLISION_CAP, TNT_TICK_LIMIT, ARMOR_STAND_NO_TICK, ITEM_DESPAWN, ARROW_DESPAWN, PICKUP_ARROW_DESPAWN);
    }

    private static Setting<?>[] settings(Collection<? extends Setting<?>> listed, Setting<?>... leading) {
        List<Setting<?>> all = new ArrayList<>(List.of(leading));
        all.addAll(listed);
        return all.toArray(Setting<?>[]::new);
    }
}
