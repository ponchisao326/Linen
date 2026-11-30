package com.victorgponce.linen.network;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureCatalog;
import com.victorgponce.linen.common.feature.Setting;

import java.util.List;

public final class NetworkFeatures implements FeatureCatalog {

    private static final int MAX_TRACKING_RANGE = 1024;

    public static final Setting<Integer> TRACKING_RANGE_PLAYERS = Setting.integer("players", 128, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_ANIMALS = Setting.integer("animals", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_MONSTERS = Setting.integer("monsters", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_MISC = Setting.integer("misc", 96, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_DISPLAY = Setting.integer("display", 128, 1, MAX_TRACKING_RANGE);
    public static final Setting<Integer> TRACKING_RANGE_OTHER = Setting.integer("other", 64, 1, MAX_TRACKING_RANGE);

    public static final Feature SKIP_CLOSED_CHANNEL_DECODE = Feature.parity("network.skip-closed-channel-decode", "Paper patch 0389 Optimize NetworkManager Exception Handling");
    public static final Feature CLEAR_PENDING_ACTIONS = Feature.parity("network.clear-pending-actions", "Spigot patch 0068 Clear Packet Queue on Disconnect");
    public static final Feature FAST_VARINTS = Feature.parity("network.fast-varints", "Paper patch 0896 Optimize VarInts");
    public static final Feature AUTHENTICATOR_POOL = Feature.parity("network.authenticator-pool", "Paper patch 0110 Cache user authenticator threads");
    public static final Feature NON_BLOCKING_DISCONNECT = Feature.parity("network.non-blocking-disconnect", "Paper patch 1067 Add proper async player disconnections");
    public static final Feature QUEUED_CONNECTION_ADD = Feature.parity("network.queued-connection-add", "Paper patch 0102 Avoid blocking on Network Manager creation");
    public static final Feature MAP_DECORATION_DIRTY_CHECK = Feature.parity("network.map-decoration-dirty-check", "Paper patch 0985 Improve Maps in item frames performance and bug fixes");
    public static final Feature ENTITY_TRACKING_RANGE = Feature.behavior("network.entity-tracking-range", "Spigot patch 0013 Entity Tracking Ranges and Paper patch 0309 Tracking Range Improvements")
            .withSettings(TRACKING_RANGE_PLAYERS, TRACKING_RANGE_ANIMALS, TRACKING_RANGE_MONSTERS, TRACKING_RANGE_MISC, TRACKING_RANGE_DISPLAY, TRACKING_RANGE_OTHER);
    public static final Feature TRACKED_ITEM_FRAME_MAPS = Feature.behavior("network.tracked-item-frame-maps", "Paper patch 0827 Only tick item frames if players can see it");

    @Override
    public List<Feature> features() {
        return List.of(SKIP_CLOSED_CHANNEL_DECODE, CLEAR_PENDING_ACTIONS, NON_BLOCKING_DISCONNECT, FAST_VARINTS, AUTHENTICATOR_POOL, QUEUED_CONNECTION_ADD, MAP_DECORATION_DIRTY_CHECK,
                ENTITY_TRACKING_RANGE, TRACKED_ITEM_FRAME_MAPS);
    }
}
