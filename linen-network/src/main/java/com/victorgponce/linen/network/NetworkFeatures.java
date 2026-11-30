package com.victorgponce.linen.network;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class NetworkFeatures implements FeatureCatalog {

    private static final int MAX_TRACKING_RANGE = 1024;
    private static final double MAX_LIMIT_INTERVAL = 60.0;
    private static final double MAX_PACKET_RATE = 100000.0;

    public static final Setting<Integer> TRACKING_RANGE_PLAYERS = Setting.integer("players", 128, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_ANIMALS = Setting.integer("animals", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_MONSTERS = Setting.integer("monsters", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_MISC = Setting.integer("misc", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_DISPLAY = Setting.integer("display", 128, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_OTHER = Setting.integer("other", 64, 1, MAX_TRACKING_RANGE);

    public static final Setting<Double> PACKET_LIMIT_INTERVAL = Setting.decimal("all-interval", 7.0, 0.0, MAX_LIMIT_INTERVAL);
    public static final Setting<Double> PACKET_LIMIT_MAX_RATE = Setting.decimal("all-max-packet-rate", 500.0, 0.0, MAX_PACKET_RATE);
    public static final Setting<Double> PLACE_RECIPE_LIMIT_INTERVAL = Setting.decimal("place-recipe-interval", 4.0, 0.0, MAX_LIMIT_INTERVAL);
    public static final Setting<Double> PLACE_RECIPE_LIMIT_MAX_RATE = Setting.decimal("place-recipe-max-packet-rate", 5.0, 0.0, MAX_PACKET_RATE);
    public static final Setting<Boolean> PLACE_RECIPE_LIMIT_KICK = Setting.flag("place-recipe-kick", false);

    public static final Setting<Boolean> LAG_COMPENSATE_BLOCK_BREAKING = Setting.flag("block-breaking", true);
    public static final Setting<Boolean> LAG_COMPENSATE_EATING = Setting.flag("eating", true);

    public static final Feature SKIP_CLOSED_CHANNEL_DECODE = Feature.parity("network.skip-closed-channel-decode", "Paper patch 0389 Optimize NetworkManager Exception Handling");
    public static final Feature CLEAR_PENDING_ACTIONS = Feature.parity("network.clear-pending-actions", "Spigot patch 0068 Clear Packet Queue on Disconnect");
    public static final Feature FAST_VARINTS = Feature.parity("network.fast-varints", "Paper patch 0896 Optimize VarInts", "krypton");
    public static final Feature AUTHENTICATOR_POOL = Feature.parity("network.authenticator-pool", "Paper patch 0110 Cache user authenticator threads");
    public static final Feature NON_BLOCKING_DISCONNECT = Feature.parity("network.non-blocking-disconnect", "Paper patch 1067 Add proper async player disconnections");
    public static final Feature QUEUED_CONNECTION_ADD = Feature.parity("network.queued-connection-add", "Paper patch 0102 Avoid blocking on Network Manager creation");
    public static final Feature MAP_DECORATION_DIRTY_CHECK = Feature.parity("network.map-decoration-dirty-check", "Paper patch 0985 Improve Maps in item frames performance and bug fixes");
    public static final Feature ENTITY_TRACKING_RANGE = Feature.behavior("network.entity-tracking-range", "Spigot patch 0013 Entity Tracking Ranges and Paper patch 0309 Tracking Range Improvements")
            .withSettings(TRACKING_RANGE_PLAYERS, TRACKING_RANGE_ANIMALS, TRACKING_RANGE_MONSTERS, TRACKING_RANGE_MISC, TRACKING_RANGE_DISPLAY, TRACKING_RANGE_OTHER);
    public static final Feature TRACKED_ITEM_FRAME_MAPS = Feature.behavior("network.tracked-item-frame-maps", "Paper patch 0827 Only tick item frames if players can see it");
    public static final Feature PACKET_LIMITER = Feature.behavior("network.packet-limiter", "Paper patch 0612 Add packet limiter config")
            .withSettings(PACKET_LIMIT_INTERVAL, PACKET_LIMIT_MAX_RATE, PLACE_RECIPE_LIMIT_INTERVAL, PLACE_RECIPE_LIMIT_MAX_RATE, PLACE_RECIPE_LIMIT_KICK);
    public static final Feature LAG_COMPENSATION = Feature.behavior("network.lag-compensation", "Paper patch 1026 Lag compensation ticks")
            .withSettings(LAG_COMPENSATE_BLOCK_BREAKING, LAG_COMPENSATE_EATING);

    @Override
    public List<Feature> features() {
        return List.of(SKIP_CLOSED_CHANNEL_DECODE, CLEAR_PENDING_ACTIONS, NON_BLOCKING_DISCONNECT, FAST_VARINTS, AUTHENTICATOR_POOL, QUEUED_CONNECTION_ADD, MAP_DECORATION_DIRTY_CHECK,
                ENTITY_TRACKING_RANGE, TRACKED_ITEM_FRAME_MAPS, PACKET_LIMITER, LAG_COMPENSATION);
    }
}
