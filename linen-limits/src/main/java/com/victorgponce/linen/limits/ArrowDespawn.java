package com.victorgponce.linen.limits;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureBootstrap;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;

// Spigot patch 0022 Arrow Despawn Rate and Paper patch 0071 Configurable Non Player Arrow Despawn Rate
public final class ArrowDespawn {

    private static final boolean BY_TYPE = applied(LimitsFeatures.ARROW_DESPAWN);
    private static final boolean BY_PICKUP = applied(LimitsFeatures.PICKUP_ARROW_DESPAWN);

    private ArrowDespawn() {
    }

    public static int threshold(AbstractArrow arrow, int vanilla) {
        int typeRate = BY_TYPE ? ArrowDespawnRates.byType(arrow instanceof ThrownTrident, LimitsSettings.ARROW_DESPAWN_RATE.get(), LimitsSettings.TRIDENT_DESPAWN_RATE.get()) : ArrowDespawnRates.UNSET;
        int pickupRate = BY_PICKUP ? ArrowDespawnRates.byPickup(arrow.pickup == AbstractArrow.Pickup.DISALLOWED, arrow.pickup == AbstractArrow.Pickup.CREATIVE_ONLY, LimitsSettings.NON_PLAYER_ARROW_DESPAWN_RATE.get(), LimitsSettings.CREATIVE_ARROW_DESPAWN_RATE.get()) : ArrowDespawnRates.UNSET;
        return ArrowDespawnRates.threshold(vanilla, pickupRate, typeRate);
    }

    private static boolean applied(Feature feature) {
        return FeatureBootstrap.activeRegistry().isApplied(feature.id());
    }
}
