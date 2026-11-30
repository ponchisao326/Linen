package com.victorgponce.linen.entities;

import net.minecraft.world.phys.AABB;

// Paper patch 0990 Entity Activation Range 2.0
public final class ActivationRules {

    static final int NO_IMMUNITY = -1;

    private static final int CHECK_INTERVAL = 20;
    private static final int FIRE_IMMUNITY = 2;
    private static final int PUSH_IMMUNITY = 1;
    private static final int WATER_IMMUNITY = 100;
    private static final int AIRBORNE_IMMUNITY = 100;
    private static final int ARROW_FLIGHT_IMMUNITY = 1;
    private static final int BUSY_IMMUNITY = 1;
    private static final int TARGET_IMMUNITY = 20;
    private static final int ANGRY_BEE_IMMUNITY = 20;
    private static final int VILLAGER_PANIC_IMMUNITY = 100;
    private static final int CARAVAN_IMMUNITY = 1;
    private static final int BREEDING_IMMUNITY = 5;
    private static final int SHEARED_IMMUNITY = 1;
    private static final int IGNITED_IMMUNITY = 20;
    private static final int TARGET_GOALS_IMMUNITY = 0;
    private static final int EXPERIENCE_ORB_IMMUNITY = 20;

    private ActivationRules() {
    }

    public static <E> void activate(E entity, ActivationState state, Facts<E> facts, ActivationArea area, AABB box, long now, ActivationSettings settings) {
        if (now <= state.activatedTick()) {
            return;
        }
        classify(entity, state, facts);
        if (activeByDefault(state, settings) || area.covers(state.type(), box)) {
            state.setActivatedTick(now);
        }
    }

    public static <E> boolean isActive(E entity, ActivationState state, Facts<E> facts, LevelActivation level) {
        state.setTemporarilyActive(false);
        if (!level.started()) {
            return true;
        }
        classify(entity, state, facts);
        if (activeByDefault(state, level.settings()) || facts.alwaysActive(entity)) {
            return true;
        }
        long now = level.now();
        if (state.activatedTick() >= now) {
            return true;
        }
        if ((now - state.activatedTick() - 1) % CHECK_INTERVAL == 0) {
            int immunity = immunityTicks(entity, state, facts, level);
            if (immunity > NO_IMMUNITY) {
                state.setActivatedTick(now + immunity);
            } else {
                state.setTemporarilyActive(true);
            }
            return true;
        }
        return facts.gravityTick(entity);
    }

    static <E> int immunityTicks(E entity, ActivationState state, Facts<E> facts, LevelActivation level) {
        ActivationSettings settings = level.settings();
        long now = level.now();
        long inactiveFor = now - state.activatedTick();
        int wakeUp = level.wakeUps().wake(state.type(), inactiveFor, settings);
        if (wakeUp > NO_IMMUNITY) {
            return wakeUp;
        }
        if (facts.has(entity, ImmunityFact.ON_FIRE)) {
            return FIRE_IMMUNITY;
        }
        if (state.immunityTick() >= now) {
            return PUSH_IMMUNITY;
        }
        if (state.type() != ActivationType.WATER && facts.has(entity, ImmunityFact.PUSHED_BY_WATER)) {
            return WATER_IMMUNITY;
        }
        if (!facts.has(entity, ImmunityFact.ON_GROUND) || facts.has(entity, ImmunityFact.MOVING_HORIZONTALLY)) {
            return AIRBORNE_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.ARROW) && !facts.has(entity, ImmunityFact.ARROW_IN_GROUND)) {
            return ARROW_FLIGHT_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.BUSY)) {
            return BUSY_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.TARGETING)) {
            return TARGET_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.ANGRY_BEE)) {
            return ANGRY_BEE_IMMUNITY;
        }
        if (settings.villagersActiveForPanic() && facts.has(entity, ImmunityFact.VILLAGER_PANICKING)) {
            return VILLAGER_PANIC_IMMUNITY;
        }
        if (settings.villagerWorkImmunityAfter() > 0 && inactiveFor >= settings.villagerWorkImmunityAfter() && facts.has(entity, ImmunityFact.VILLAGER_WORKING)) {
            return settings.villagerWorkImmunityFor();
        }
        if (facts.has(entity, ImmunityFact.LLAMA_IN_CARAVAN)) {
            return CARAVAN_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.BREEDING_ANIMAL)) {
            return BREEDING_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.SHEARED_SHEEP)) {
            return SHEARED_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.IGNITED_CREEPER)) {
            return IGNITED_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.RUNNING_TARGET_GOALS)) {
            return TARGET_GOALS_IMMUNITY;
        }
        if (facts.has(entity, ImmunityFact.EXPERIENCE_ORB)) {
            return EXPERIENCE_ORB_IMMUNITY;
        }
        return NO_IMMUNITY;
    }

    private static <E> void classify(E entity, ActivationState state, Facts<E> facts) {
        if (!state.classified()) {
            state.classify(facts.type(entity), facts.exempt(entity), facts.nonVanilla(entity));
        }
    }

    private static boolean activeByDefault(ActivationState state, ActivationSettings settings) {
        return state.exempt() || (state.nonVanilla() && settings.exemptNonVanillaEntities()) || settings.ranges().of(state.type()) <= 0;
    }

    public interface Facts<E> {

        ActivationType type(E entity);

        boolean exempt(E entity);

        boolean nonVanilla(E entity);

        boolean alwaysActive(E entity);

        boolean gravityTick(E entity);

        boolean has(E entity, ImmunityFact fact);
    }
}
