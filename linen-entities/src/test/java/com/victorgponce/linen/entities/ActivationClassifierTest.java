package com.victorgponce.linen.entities;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.monster.Witch;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.WanderingTrader;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.projectile.WitherSkull;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartHopper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivationClassifierTest {

    @Test
    void classifiesEntitiesInPaperOrder() {
        Map<Class<?>, ActivationType> expected = Map.ofEntries(
                Map.entry(Squid.class, ActivationType.WATER),
                Map.entry(Dolphin.class, ActivationType.WATER),
                Map.entry(Cod.class, ActivationType.WATER),
                Map.entry(Villager.class, ActivationType.VILLAGER),
                Map.entry(Ghast.class, ActivationType.FLYING_MONSTER),
                Map.entry(Phantom.class, ActivationType.FLYING_MONSTER),
                Map.entry(Pillager.class, ActivationType.RAIDER),
                Map.entry(Ravager.class, ActivationType.RAIDER),
                Map.entry(Witch.class, ActivationType.RAIDER),
                Map.entry(Zombie.class, ActivationType.MONSTER),
                Map.entry(Creeper.class, ActivationType.MONSTER),
                Map.entry(Slime.class, ActivationType.MONSTER),
                Map.entry(Shulker.class, ActivationType.MONSTER),
                Map.entry(Hoglin.class, ActivationType.MONSTER),
                Map.entry(Cow.class, ActivationType.ANIMAL),
                Map.entry(Bee.class, ActivationType.ANIMAL),
                Map.entry(Axolotl.class, ActivationType.ANIMAL),
                Map.entry(IronGolem.class, ActivationType.ANIMAL),
                Map.entry(WanderingTrader.class, ActivationType.ANIMAL),
                Map.entry(Bat.class, ActivationType.ANIMAL),
                Map.entry(ItemEntity.class, ActivationType.MISC),
                Map.entry(ExperienceOrb.class, ActivationType.MISC),
                Map.entry(Arrow.class, ActivationType.MISC),
                Map.entry(ArmorStand.class, ActivationType.MISC),
                Map.entry(Marker.class, ActivationType.MISC));

        expected.forEach((entityClass, type) -> assertEquals(type, ActivationClassifier.typeOf(entityClass), entityClass.getSimpleName()));
    }

    @Test
    void keepsPaperAlwaysActiveEntitiesTicking() {
        List<Class<?>> exempt = List.of(ServerPlayer.class, EyeOfEnder.class, Snowball.class, ThrownEnderpearl.class, EnderDragon.class, EnderDragonPart.class, WitherBoss.class, LargeFireball.class, WitherSkull.class, LightningBolt.class, PrimedTnt.class, FallingBlockEntity.class, Minecart.class, MinecartHopper.class, ChestBoat.class, EndCrystal.class, FireworkRocketEntity.class, ThrownTrident.class);
        List<Class<?>> ranged = List.of(Zombie.class, Cow.class, Villager.class, Squid.class, Ghast.class, Pillager.class, ItemEntity.class, ExperienceOrb.class, Arrow.class, ArmorStand.class);

        exempt.forEach(entityClass -> assertTrue(ActivationClassifier.alwaysActive(entityClass), entityClass.getSimpleName()));
        ranged.forEach(entityClass -> assertFalse(ActivationClassifier.alwaysActive(entityClass), entityClass.getSimpleName()));
    }
}
