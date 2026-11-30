package com.victorgponce.linen.entities;

import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;

import java.util.List;

// Paper patch 0990 Entity Activation Range 2.0
public final class ActivationClassifier {

    private static final List<Class<?>> ALWAYS_ACTIVE = List.of(EyeOfEnder.class, Player.class, ThrowableProjectile.class, EnderDragon.class, EnderDragonPart.class, WitherBoss.class, AbstractHurtingProjectile.class, LightningBolt.class, PrimedTnt.class, FallingBlockEntity.class, AbstractMinecart.class, Boat.class, EndCrystal.class, FireworkRocketEntity.class, ThrownTrident.class);

    private ActivationClassifier() {
    }

    public static ActivationType typeOf(Class<?> entityClass) {
        if (WaterAnimal.class.isAssignableFrom(entityClass)) {
            return ActivationType.WATER;
        }
        if (Villager.class.isAssignableFrom(entityClass)) {
            return ActivationType.VILLAGER;
        }
        if (FlyingMob.class.isAssignableFrom(entityClass) && Enemy.class.isAssignableFrom(entityClass)) {
            return ActivationType.FLYING_MONSTER;
        }
        if (Raider.class.isAssignableFrom(entityClass)) {
            return ActivationType.RAIDER;
        }
        if (Enemy.class.isAssignableFrom(entityClass)) {
            return ActivationType.MONSTER;
        }
        if (PathfinderMob.class.isAssignableFrom(entityClass) || AmbientCreature.class.isAssignableFrom(entityClass)) {
            return ActivationType.ANIMAL;
        }
        return ActivationType.MISC;
    }

    public static boolean alwaysActive(Class<?> entityClass) {
        for (Class<?> exempt : ALWAYS_ACTIVE) {
            if (exempt.isAssignableFrom(entityClass)) {
                return true;
            }
        }
        return false;
    }
}
