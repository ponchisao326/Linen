package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.entity.ItemDespawnAge;
import com.victorgponce.linen.entities.mixin.activation_range.AbstractArrowAccessor;
import com.victorgponce.linen.entities.mixin.activation_range.ItemEntityAccessor;
import com.victorgponce.linen.entities.mixin.activation_range.MobAccessor;
import com.victorgponce.linen.entities.mixin.activation_range.VillagerAccessor;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.projectile.AbstractArrow;

// Spigot patch 0011 Entity Activation Range
public final class InactiveTicks {

    private static final int GOAL_INTERVAL = 3;
    private static final int ITEM_LIFETIME = 6000;
    private static final int INFINITE_PICKUP_DELAY = 32767;
    private static final int INFINITE_LIFETIME = -32768;

    private InactiveTicks() {
    }

    public static void tick(Entity entity, ActivationState state, ActivationSettings settings) {
        if (entity instanceof Villager villager) {
            villager(villager, state, settings.tickInactiveVillagers());
        }
        if (entity instanceof LivingEntity living) {
            living.setNoActionTime(living.getNoActionTime() + 1);
            if (living instanceof Mob mob) {
                goals(mob, state);
                if (mob instanceof AgeableMob ageable) {
                    age(ageable);
                }
            }
        } else if (entity instanceof ItemEntity item) {
            item(item);
        } else if (entity instanceof AbstractArrow arrow) {
            arrow((AbstractArrowAccessor) arrow);
        } else if (entity instanceof AreaEffectCloud cloud && cloud.tickCount >= cloud.getWaitTime() + cloud.getDuration()) {
            cloud.discard();
        }
    }

    public static boolean inInactiveAiStep(Entity villager) {
        return ((ActivatedEntity) villager).linen$activationState().inactiveAiStep();
    }

    private static void villager(Villager villager, ActivationState state, boolean fullAi) {
        if (villager.getUnhappyCounter() > 0) {
            villager.setUnhappyCounter(villager.getUnhappyCounter() - 1);
        }
        VillagerAccessor accessor = (VillagerAccessor) villager;
        if (villager.isEffectiveAi()) {
            if (fullAi) {
                accessor.linen$customServerAiStep();
            } else {
                state.setInactiveAiStep(true);
                try {
                    accessor.linen$customServerAiStep();
                } finally {
                    state.setInactiveAiStep(false);
                }
            }
        }
        accessor.linen$maybeDecayGossip();
    }

    private static void goals(Mob mob, ActivationState state) {
        if (state.nextInactiveGoalTick() % GOAL_INTERVAL == 0) {
            MobAccessor accessor = (MobAccessor) mob;
            accessor.linen$goalSelector().tick();
            accessor.linen$targetSelector().tick();
        }
    }

    private static void age(AgeableMob ageable) {
        int age = ageable.getAge();
        if (age < 0) {
            ageable.setAge(age + 1);
        } else if (age > 0) {
            ageable.setAge(age - 1);
        }
    }

    private static void item(ItemEntity item) {
        ItemEntityAccessor accessor = (ItemEntityAccessor) item;
        int pickupDelay = accessor.linen$pickupDelay();
        if (pickupDelay > 0 && pickupDelay != INFINITE_PICKUP_DELAY) {
            item.setPickUpDelay(pickupDelay - 1);
        }
        if (item.getAge() != INFINITE_LIFETIME) {
            accessor.linen$setAge(item.getAge() + 1);
        }
        int lifetime = item instanceof ItemDespawnAge configured ? configured.linen$despawnAge() : ITEM_LIFETIME;
        if (item.getAge() >= lifetime) {
            item.discard();
        }
    }

    private static void arrow(AbstractArrowAccessor arrow) {
        if (arrow.linen$inGround()) {
            arrow.linen$setLife(arrow.linen$life() + 1);
        }
    }
}
