package com.victorgponce.linen.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.vehicle.Boat;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntityTrackingRangesTest {

    private static final int VANILLA_MOB_RANGE = 160;

    @Test
    void classifiesEntitiesLikePaper() {
        Map<Class<?>, EntityTrackingCategory> expected = Map.ofEntries(
                Map.entry(ServerPlayer.class, EntityTrackingCategory.PLAYER),
                Map.entry(EnderDragon.class, EntityTrackingCategory.EXEMPT),
                Map.entry(Zombie.class, EntityTrackingCategory.MONSTER),
                Map.entry(Ghast.class, EntityTrackingCategory.MONSTER),
                Map.entry(Phantom.class, EntityTrackingCategory.MONSTER),
                Map.entry(Pillager.class, EntityTrackingCategory.MONSTER),
                Map.entry(Slime.class, EntityTrackingCategory.MONSTER),
                Map.entry(Hoglin.class, EntityTrackingCategory.MONSTER),
                Map.entry(Shulker.class, EntityTrackingCategory.MONSTER),
                Map.entry(Guardian.class, EntityTrackingCategory.MONSTER),
                Map.entry(Cow.class, EntityTrackingCategory.ANIMAL),
                Map.entry(Bat.class, EntityTrackingCategory.ANIMAL),
                Map.entry(Squid.class, EntityTrackingCategory.ANIMAL),
                Map.entry(Cod.class, EntityTrackingCategory.ANIMAL),
                Map.entry(Villager.class, EntityTrackingCategory.ANIMAL),
                Map.entry(WanderingTrader.class, EntityTrackingCategory.ANIMAL),
                Map.entry(ItemFrame.class, EntityTrackingCategory.MISC),
                Map.entry(GlowItemFrame.class, EntityTrackingCategory.MISC),
                Map.entry(Painting.class, EntityTrackingCategory.MISC),
                Map.entry(ItemEntity.class, EntityTrackingCategory.MISC),
                Map.entry(ExperienceOrb.class, EntityTrackingCategory.MISC),
                Map.entry(Display.BlockDisplay.class, EntityTrackingCategory.DISPLAY),
                Map.entry(Display.TextDisplay.class, EntityTrackingCategory.DISPLAY),
                Map.entry(ArmorStand.class, EntityTrackingCategory.OTHER),
                Map.entry(Boat.class, EntityTrackingCategory.OTHER),
                Map.entry(Arrow.class, EntityTrackingCategory.OTHER),
                Map.entry(LeashFenceKnotEntity.class, EntityTrackingCategory.OTHER),
                Map.entry(Marker.class, EntityTrackingCategory.OTHER));

        expected.forEach((type, category) -> assertEquals(category, EntityTrackingCategory.of(type), type.getSimpleName()));
    }

    @Test
    void usesPaperDefaultsAndKeepsUntrackedAndExemptEntitiesVanilla() {
        assertEquals(128, EntityTrackingCategory.PLAYER.range(512));
        assertEquals(96, EntityTrackingCategory.ANIMAL.range(VANILLA_MOB_RANGE));
        assertEquals(96, EntityTrackingCategory.MONSTER.range(VANILLA_MOB_RANGE));
        assertEquals(96, EntityTrackingCategory.MISC.range(VANILLA_MOB_RANGE));
        assertEquals(128, EntityTrackingCategory.DISPLAY.range(VANILLA_MOB_RANGE));
        assertEquals(64, EntityTrackingCategory.OTHER.range(VANILLA_MOB_RANGE));
        assertEquals(VANILLA_MOB_RANGE, EntityTrackingCategory.EXEMPT.range(VANILLA_MOB_RANGE));
        for (EntityTrackingCategory category : EntityTrackingCategory.values()) {
            assertEquals(0, category.range(0), category.name());
        }
    }

    @Test
    void takesTheWidestRangeOfVehicleAndPassengers() {
        Map<String, Integer> ranges = Map.of("rider", 128, "chicken", 96, "marker", 0);

        assertEquals(64, EntityTrackingRanges.withPassengers(64, List.<String>of(), ranges::get));
        assertEquals(128, EntityTrackingRanges.withPassengers(64, List.of("chicken", "rider", "marker"), ranges::get));
        assertEquals(256, EntityTrackingRanges.withPassengers(256, List.of("chicken", "rider"), ranges::get));
    }
}
