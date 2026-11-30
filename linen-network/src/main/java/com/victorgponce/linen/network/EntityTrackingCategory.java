package com.victorgponce.linen.network;

import com.victorgponce.linen.common.feature.Setting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;

// Spigot patch 0013 Entity Tracking Ranges and Paper patch 0309 Tracking Range Improvements in TrackingRange
public enum EntityTrackingCategory {

    PLAYER(NetworkFeatures.TRACKING_RANGE_PLAYERS),
    ANIMAL(NetworkFeatures.TRACKING_RANGE_ANIMALS),
    MONSTER(NetworkFeatures.TRACKING_RANGE_MONSTERS),
    MISC(NetworkFeatures.TRACKING_RANGE_MISC),
    DISPLAY(NetworkFeatures.TRACKING_RANGE_DISPLAY),
    OTHER(NetworkFeatures.TRACKING_RANGE_OTHER),
    EXEMPT(null);

    private static final ClassValue<EntityTrackingCategory> BY_CLASS = new ClassValue<>() {
        @Override
        protected EntityTrackingCategory computeValue(Class<?> type) {
            return classify(type);
        }
    };

    private final Setting<Integer> range;

    EntityTrackingCategory(Setting<Integer> range) {
        this.range = range;
    }

    public static EntityTrackingCategory of(Class<?> entityClass) {
        return BY_CLASS.get(entityClass);
    }

    public int range(int vanillaRange) {
        if (vanillaRange == 0 || this.range == null) {
            return vanillaRange;
        }
        return this.range.get();
    }

    private static EntityTrackingCategory classify(Class<?> type) {
        if (ServerPlayer.class.isAssignableFrom(type)) {
            return PLAYER;
        }
        if (EnderDragon.class.isAssignableFrom(type)) {
            return EXEMPT;
        }
        if (WaterAnimal.class.isAssignableFrom(type) || Villager.class.isAssignableFrom(type)) {
            return ANIMAL;
        }
        if (Enemy.class.isAssignableFrom(type)) {
            return MONSTER;
        }
        if (PathfinderMob.class.isAssignableFrom(type) || AmbientCreature.class.isAssignableFrom(type)) {
            return ANIMAL;
        }
        if (ItemFrame.class.isAssignableFrom(type) || Painting.class.isAssignableFrom(type) || ItemEntity.class.isAssignableFrom(type) || ExperienceOrb.class.isAssignableFrom(type)) {
            return MISC;
        }
        if (Display.class.isAssignableFrom(type)) {
            return DISPLAY;
        }
        return OTHER;
    }
}
