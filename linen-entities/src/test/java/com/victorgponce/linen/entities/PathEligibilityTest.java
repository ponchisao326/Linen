package com.victorgponce.linen.entities;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PathEligibilityTest {

    private static final String VANILLA_PREFIX = PathEligibilityTest.class.getName() + "$Vanilla";
    private static final Set<String> HOOKS = Set.of("onPathfindingStart", "onPathfindingDone", "makeBrain");

    private static class VanillaGroundNavigation {
    }

    private static class OmniPathNavigation extends VanillaGroundNavigation {
    }

    private static class VanillaPathFinder {
    }

    private static class VanillaWardenPathFinder extends VanillaPathFinder {
    }

    private static class VanillaWalkEvaluator {
    }

    private static class VanillaFrogEvaluator extends VanillaWalkEvaluator {
    }

    private static class VanillaMob {

        void onPathfindingStart() {
        }

        void onPathfindingDone() {
        }

        Object makeBrain(Object dynamic) {
            return dynamic;
        }
    }

    private static class VanillaZombie extends VanillaMob {

        void addBehaviourGoals() {
        }
    }

    private static class VanillaHusk extends VanillaZombie {
    }

    private static class VanillaSniffer extends VanillaMob {

        @Override
        void onPathfindingStart() {
        }

        @Override
        void onPathfindingDone() {
        }
    }

    private static class VanillaPiglin extends VanillaMob {

        @Override
        Object makeBrain(Object dynamic) {
            return dynamic;
        }
    }

    private static class VanillaAbstractVillager extends VanillaMob {
    }

    private static class VanillaVillager extends VanillaAbstractVillager {

        @Override
        Object makeBrain(Object dynamic) {
            return dynamic;
        }
    }

    private static class VanillaWanderingTrader extends VanillaAbstractVillager {
    }

    private static class ModdedZombie extends VanillaZombie {
    }

    private static class VanillaArmorStand {
    }

    private static PathEligibility eligibility() {
        return new PathEligibility(VanillaGroundNavigation.class, VanillaPathFinder.class, VanillaWalkEvaluator.class, VanillaMob.class, VANILLA_PREFIX, "minecraft", HOOKS, List.of(VanillaAbstractVillager.class));
    }

    private static boolean acceptsMob(Class<?> mob) {
        return eligibility().accepts(VanillaGroundNavigation.class, VanillaPathFinder.class, VanillaWalkEvaluator.class, mob, 1);
    }

    @Test
    void acceptsExactVanillaGroundSearchForASingleTarget() {
        assertTrue(acceptsMob(VanillaZombie.class));
        assertTrue(acceptsMob(VanillaHusk.class));
    }

    @Test
    void rejectsSubclassesOfTheVanillaNavigationFinderAndEvaluator() {
        PathEligibility eligibility = eligibility();
        assertFalse(eligibility.accepts(OmniPathNavigation.class, VanillaPathFinder.class, VanillaWalkEvaluator.class, VanillaZombie.class, 1));
        assertFalse(eligibility.accepts(VanillaGroundNavigation.class, VanillaWardenPathFinder.class, VanillaWalkEvaluator.class, VanillaZombie.class, 1));
        assertFalse(eligibility.accepts(VanillaGroundNavigation.class, VanillaPathFinder.class, VanillaFrogEvaluator.class, VanillaZombie.class, 1));
    }

    @Test
    void rejectsMultipleOrMissingTargets() {
        PathEligibility eligibility = eligibility();
        assertFalse(eligibility.accepts(VanillaGroundNavigation.class, VanillaPathFinder.class, VanillaWalkEvaluator.class, VanillaZombie.class, 0));
        assertFalse(eligibility.accepts(VanillaGroundNavigation.class, VanillaPathFinder.class, VanillaWalkEvaluator.class, VanillaZombie.class, 2));
    }

    @Test
    void rejectsMobsThatHookPathfindingOrRunABrain() {
        assertFalse(acceptsMob(VanillaSniffer.class));
        assertFalse(acceptsMob(VanillaPiglin.class));
    }

    @Test
    void rejectsVillagersAndWanderingTraders() {
        assertFalse(acceptsMob(VanillaVillager.class));
        assertFalse(acceptsMob(VanillaWanderingTrader.class));
        assertFalse(acceptsMob(VanillaAbstractVillager.class));
    }

    @Test
    void rejectsModdedSubclassesAndNonMobs() {
        assertFalse(acceptsMob(ModdedZombie.class));
        assertFalse(acceptsMob(VanillaArmorStand.class));
    }

    @Test
    void acceptsOnlyTheVanillaEntityNamespace() {
        PathEligibility eligibility = eligibility();
        assertTrue(eligibility.acceptsNamespace("minecraft"));
        assertFalse(eligibility.acceptsNamespace("cobblemon"));
    }
}
