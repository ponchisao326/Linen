package com.victorgponce.linen.entities;

import com.victorgponce.linen.entities.mixin.activation_range.AbstractArrowAccessor;
import com.victorgponce.linen.entities.mixin.activation_range.LivingEntityAccessor;
import com.victorgponce.linen.entities.mixin.activation_range.MobAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.schedule.Activity;

// Paper patch 0990 Entity Activation Range 2.0
public final class EntityActivationFacts implements ActivationRules.Facts<Entity> {

    public static final EntityActivationFacts INSTANCE = new EntityActivationFacts();

    private static final TagKey<EntityType<?>> EXEMPT_TAG = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("linen", "activation_range_exempt"));
    private static final String VANILLA_NAMESPACE = "minecraft";
    private static final int NEW_ENTITY_TICKS = 200;
    private static final int GRAVITY_INTERVAL = 4;
    private static final double MOVING_SPEED_SQR = 9.999999747378752E-6D;
    private static final Activity[] PANIC_ACTIVITIES = {Activity.HIDE, Activity.PRE_RAID, Activity.RAID, Activity.PANIC};

    private EntityActivationFacts() {
    }

    @Override
    public ActivationType type(Entity entity) {
        return ActivationClassifier.typeOf(entity.getClass());
    }

    @Override
    public boolean exempt(Entity entity) {
        return ActivationClassifier.alwaysActive(entity.getClass()) || entity.getType().is(EXEMPT_TAG);
    }

    @Override
    public boolean nonVanilla(Entity entity) {
        return !BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals(VANILLA_NAMESPACE);
    }

    @Override
    public boolean alwaysActive(Entity entity) {
        return entity.tickCount <= NEW_ENTITY_TICKS || !entity.isAlive() || (entity.portalProcess != null && !entity.portalProcess.hasExpired()) || entity.isOnPortalCooldown() || (entity instanceof Mob mob && mob.getLeashHolder() instanceof Player);
    }

    @Override
    public boolean gravityTick(Entity entity) {
        return entity instanceof ItemEntity && (entity.tickCount + entity.getId()) % GRAVITY_INTERVAL == 0;
    }

    @Override
    public boolean has(Entity entity, ImmunityFact fact) {
        return switch (fact) {
            case ON_FIRE -> entity.getRemainingFireTicks() > 0;
            case PUSHED_BY_WATER -> entity.isInWater() && entity.isPushedByFluid();
            case ON_GROUND -> entity.onGround();
            case MOVING_HORIZONTALLY -> entity.getDeltaMovement().horizontalDistanceSqr() > MOVING_SPEED_SQR;
            case ARROW -> entity instanceof AbstractArrow;
            case ARROW_IN_GROUND -> entity instanceof AbstractArrow arrow && ((AbstractArrowAccessor) arrow).linen$inGround();
            case BUSY -> entity instanceof LivingEntity living && busy(living);
            case TARGETING -> entity instanceof Mob mob && mob.getTarget() != null;
            case ANGRY_BEE -> entity instanceof Bee bee && bee.isAngry();
            case VILLAGER_PANICKING -> entity instanceof Villager villager && panicking(villager.getBrain());
            case VILLAGER_WORKING -> entity instanceof Villager villager && villager.getBrain().isActive(Activity.WORK);
            case LLAMA_IN_CARAVAN -> entity instanceof Llama llama && llama.inCaravan();
            case BREEDING_ANIMAL -> entity instanceof Animal animal && (animal.isBaby() || animal.isInLove());
            case SHEARED_SHEEP -> entity instanceof Sheep sheep && sheep.isSheared();
            case IGNITED_CREEPER -> entity instanceof Creeper creeper && creeper.isIgnited();
            case RUNNING_TARGET_GOALS -> entity instanceof Mob mob && runsGoals(mob);
            case EXPERIENCE_ORB -> entity instanceof ExperienceOrb;
        };
    }

    private static boolean busy(LivingEntity living) {
        return living.onClimbable() || ((LivingEntityAccessor) living).linen$jumping() || living.hurtTime > 0 || !living.getActiveEffectsMap().isEmpty() || living.isFreezing();
    }

    private static boolean panicking(Brain<Villager> brain) {
        for (Activity activity : PANIC_ACTIVITIES) {
            if (brain.isActive(activity)) {
                return true;
            }
        }
        return false;
    }

    private static boolean runsGoals(Mob mob) {
        for (WrappedGoal goal : ((MobAccessor) mob).linen$targetSelector().getAvailableGoals()) {
            if (goal.isRunning()) {
                return true;
            }
        }
        return false;
    }
}
