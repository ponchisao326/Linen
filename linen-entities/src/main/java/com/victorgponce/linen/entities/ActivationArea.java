package com.victorgponce.linen.entities;

import net.minecraft.world.phys.AABB;

// Spigot patch 0011 Entity Activation Range
public final class ActivationArea {

    private static final ActivationType[] TYPES = ActivationType.values();

    private final AABB[] byType;
    private final AABB reach;

    private ActivationArea(AABB[] byType, AABB reach) {
        this.byType = byType;
        this.reach = reach;
    }

    public static ActivationArea around(AABB player, ActivationRanges ranges, int simulationDistance, int height) {
        AABB[] byType = new AABB[TYPES.length];
        for (ActivationType type : TYPES) {
            int range = ranges.of(type);
            byType[type.ordinal()] = player.inflate(range, height, range);
        }
        int reach = ranges.reach(simulationDistance);
        return new ActivationArea(byType, player.inflate(reach, height, reach));
    }

    public AABB reach() {
        return this.reach;
    }

    public boolean covers(ActivationType type, AABB box) {
        return this.byType[type.ordinal()].intersects(box);
    }
}
