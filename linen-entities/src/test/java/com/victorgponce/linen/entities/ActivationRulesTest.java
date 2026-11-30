package com.victorgponce.linen.entities;

import net.minecraft.world.phys.AABB;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivationRulesTest {

    private static final int SIMULATION_DISTANCE = 10;
    private static final int HEIGHT = 384;
    private static final double FEET = 64.0;
    private static final AABB PLAYER = new AABB(0.0, FEET, 0.0, 0.6, FEET + 1.8, 0.6);

    @Test
    void activatesEachTypeOnlyWithinItsOwnRange() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationArea area = ActivationArea.around(PLAYER, settings.ranges(), SIMULATION_DISTANCE, HEIGHT);
        Map<ActivationType, Integer> paperRanges = Map.of(ActivationType.ANIMAL, 32, ActivationType.MONSTER, 32, ActivationType.RAIDER, 64, ActivationType.MISC, 16, ActivationType.WATER, 16, ActivationType.VILLAGER, 32, ActivationType.FLYING_MONSTER, 32);

        paperRanges.forEach((type, range) -> {
            FakeEntity inside = FakeEntity.of(type).at(range - 0.5);
            FakeEntity outside = FakeEntity.of(type).at(range + 0.5);
            activate(inside, area, 100, settings);
            activate(outside, area, 100, settings);
            assertEquals(100, inside.state.activatedTick(), type.name());
            assertEquals(ActivationState.NEVER, outside.state.activatedTick(), type.name());
            assertTrue(isActive(inside, startedAt(100, settings)), type.name());
            assertFalse(isActive(outside, startedAt(100, settings)), type.name());
        });
    }

    @Test
    void reachesTheWholeWorldHeightAndClampsToTheSimulationDistance() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationArea area = ActivationArea.around(PLAYER, settings.ranges(), SIMULATION_DISTANCE, HEIGHT);
        FakeEntity above = FakeEntity.of(ActivationType.MISC).at(0).raised(300);

        activate(above, area, 7, settings);

        assertEquals(7, above.state.activatedTick());
        assertEquals(64, settings.ranges().reach(SIMULATION_DISTANCE));
        assertEquals(24, settings.ranges().reach(2));
        assertEquals(0.6 + 24, ActivationArea.around(PLAYER, settings.ranges(), 2, HEIGHT).reach().maxX, 1.0E-9);
    }

    @Test
    void neverMovesAnActivationBackwards() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationArea area = ActivationArea.around(PLAYER, settings.ranges(), SIMULATION_DISTANCE, HEIGHT);
        FakeEntity pushed = FakeEntity.of(ActivationType.MONSTER).at(1);
        pushed.state.immunizeUntil(200);

        activate(pushed, area, 150, settings);
        pushed.state.immunizeUntil(120);

        assertEquals(200, pushed.state.activatedTick());
        assertEquals(200, pushed.state.immunityTick());
    }

    @Test
    void keepsExemptZeroRangeYoungAndModdedEntitiesActive() {
        ActivationSettings zeroMisc = withRanges(new ActivationRanges(32, 32, 64, 0, 16, 32, 32), true);
        ActivationSettings ranged = withRanges(ActivationRangeSettings.snapshot().ranges(), false);
        FakeEntity exempt = FakeEntity.of(ActivationType.MONSTER);
        exempt.exempt = true;
        FakeEntity misc = FakeEntity.of(ActivationType.MISC);
        FakeEntity young = FakeEntity.of(ActivationType.ANIMAL);
        young.alwaysActive = true;
        FakeEntity modded = FakeEntity.of(ActivationType.MONSTER);
        modded.nonVanilla = true;

        for (long now = 1; now <= 40; now++) {
            LevelActivation level = startedAt(now, zeroMisc);
            assertTrue(isActive(exempt, level));
            assertTrue(isActive(misc, level));
            assertTrue(isActive(young, level));
            assertTrue(isActive(modded, level));
        }
        assertFalse(isActive(modded, startedAt(2, ranged)));
        assertTrue(isActive(FakeEntity.of(ActivationType.MONSTER), new LevelActivation()));
    }

    @Test
    void ticksAnOutOfRangeEntityOnceEveryTwentyTicksAndHoldsItsOwnMovement() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        FakeEntity zombie = FakeEntity.of(ActivationType.MONSTER);
        zombie.state.setActivatedTick(100);
        LevelActivation level = new LevelActivation();
        List<Long> activeTicks = new ArrayList<>();
        List<Long> heldTicks = new ArrayList<>();

        for (long now = 100; now <= 160; now++) {
            level.begin(now, settings);
            if (isActive(zombie, level)) {
                activeTicks.add(now);
            }
            if (zombie.state.temporarilyActive()) {
                heldTicks.add(now);
            }
        }

        assertEquals(List.of(100L, 101L, 121L, 141L), activeTicks);
        assertEquals(List.of(101L, 121L, 141L), heldTicks);
    }

    @Test
    void givesItemsTheirGravityTicksWhileInactive() {
        LevelActivation level = startedAt(105, ActivationRangeSettings.snapshot());
        FakeEntity item = FakeEntity.of(ActivationType.MISC);
        item.state.setActivatedTick(100);
        item.gravityTick = true;

        assertTrue(isActive(item, level));
        assertFalse(item.state.temporarilyActive());
        item.gravityTick = false;
        assertFalse(isActive(item, level));
    }

    @Test
    void keepsAnImmuneEntityActiveForItsImmunityAndChecksAgainRightAfter() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        FakeEntity hunter = FakeEntity.of(ActivationType.MONSTER).with(ImmunityFact.ON_GROUND, ImmunityFact.TARGETING);
        hunter.state.setActivatedTick(100);
        LevelActivation level = new LevelActivation();
        List<Long> activeTicks = new ArrayList<>();
        List<Long> heldTicks = new ArrayList<>();

        for (long now = 101; now <= 130; now++) {
            level.begin(now, settings);
            if (now == 122) {
                hunter.facts.remove(ImmunityFact.TARGETING);
            }
            if (isActive(hunter, level)) {
                activeTicks.add(now);
            }
            if (hunter.state.temporarilyActive()) {
                heldTicks.add(now);
            }
        }

        assertEquals(LongStream.rangeClosed(101, 122).boxed().toList(), activeTicks);
        assertEquals(List.of(122L), heldTicks);
    }

    @Test
    void ranksImmunitiesInPaperOrder() {
        assertImmunity(2, ActivationType.MONSTER, ImmunityFact.ON_FIRE, ImmunityFact.TARGETING);
        assertImmunity(100, ActivationType.MONSTER, ImmunityFact.PUSHED_BY_WATER, ImmunityFact.ON_GROUND, ImmunityFact.TARGETING);
        assertImmunity(-1, ActivationType.WATER, ImmunityFact.PUSHED_BY_WATER, ImmunityFact.ON_GROUND);
        assertImmunity(100, ActivationType.MONSTER);
        assertImmunity(100, ActivationType.MONSTER, ImmunityFact.ON_GROUND, ImmunityFact.MOVING_HORIZONTALLY);
        assertImmunity(1, ActivationType.MISC, ImmunityFact.ON_GROUND, ImmunityFact.ARROW);
        assertImmunity(-1, ActivationType.MISC, ImmunityFact.ON_GROUND, ImmunityFact.ARROW, ImmunityFact.ARROW_IN_GROUND);
        assertImmunity(1, ActivationType.MONSTER, ImmunityFact.ON_GROUND, ImmunityFact.BUSY, ImmunityFact.TARGETING);
        assertImmunity(20, ActivationType.MONSTER, ImmunityFact.ON_GROUND, ImmunityFact.TARGETING, ImmunityFact.BREEDING_ANIMAL);
        assertImmunity(20, ActivationType.ANIMAL, ImmunityFact.ON_GROUND, ImmunityFact.ANGRY_BEE);
        assertImmunity(100, ActivationType.VILLAGER, ImmunityFact.ON_GROUND, ImmunityFact.VILLAGER_PANICKING, ImmunityFact.VILLAGER_WORKING);
        assertImmunity(1, ActivationType.ANIMAL, ImmunityFact.ON_GROUND, ImmunityFact.LLAMA_IN_CARAVAN, ImmunityFact.BREEDING_ANIMAL);
        assertImmunity(5, ActivationType.ANIMAL, ImmunityFact.ON_GROUND, ImmunityFact.BREEDING_ANIMAL, ImmunityFact.SHEARED_SHEEP);
        assertImmunity(1, ActivationType.ANIMAL, ImmunityFact.ON_GROUND, ImmunityFact.SHEARED_SHEEP);
        assertImmunity(20, ActivationType.MONSTER, ImmunityFact.ON_GROUND, ImmunityFact.IGNITED_CREEPER, ImmunityFact.RUNNING_TARGET_GOALS);
        assertImmunity(0, ActivationType.MONSTER, ImmunityFact.ON_GROUND, ImmunityFact.RUNNING_TARGET_GOALS);
        assertImmunity(20, ActivationType.MISC, ImmunityFact.ON_GROUND, ImmunityFact.EXPERIENCE_ORB);
        assertImmunity(-1, ActivationType.MONSTER, ImmunityFact.ON_GROUND);
    }

    @Test
    void appliesPushAndVillagerImmunitiesOnlyWhenTheyAreDue() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationSettings calmVillagers = new ActivationSettings(settings.ranges(), settings.animalWakeUp(), settings.monsterWakeUp(), settings.villagerWakeUp(), settings.flyingMonsterWakeUp(), settings.villagerWorkImmunityAfter(), settings.villagerWorkImmunityFor(), false, true, false, true);
        FakeEntity pushed = FakeEntity.of(ActivationType.MONSTER);
        pushed.state.setActivatedTick(1000);
        pushed.state.immunizeUntil(1050);
        FakeEntity freshWorker = FakeEntity.of(ActivationType.VILLAGER).with(ImmunityFact.ON_GROUND, ImmunityFact.VILLAGER_WORKING);
        freshWorker.state.setActivatedTick(950);
        FakeEntity idleWorker = FakeEntity.of(ActivationType.VILLAGER).with(ImmunityFact.ON_GROUND, ImmunityFact.VILLAGER_WORKING);
        idleWorker.state.setActivatedTick(900);
        FakeEntity panicking = FakeEntity.of(ActivationType.VILLAGER).with(ImmunityFact.ON_GROUND, ImmunityFact.VILLAGER_PANICKING);
        panicking.state.setActivatedTick(990);

        assertEquals(1050, pushed.state.activatedTick());
        assertEquals(1, immunity(pushed, startedAt(1050, settings)));
        assertEquals(-1, immunity(pushed, startedAt(1051, settings)));
        assertEquals(-1, immunity(freshWorker, startedAt(1000, settings)));
        assertEquals(20, immunity(idleWorker, startedAt(1000, settings)));
        assertEquals(-1, immunity(panicking, startedAt(1000, calmVillagers)));
    }

    @Test
    void wakesUpLongInactiveEntitiesWithinTheBudget() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        WakeUpBudget budget = new WakeUpBudget();

        budget.refill(settings);
        assertEquals(-1, budget.wake(ActivationType.ANIMAL, 1200, settings));
        assertEquals(100, budget.wake(ActivationType.ANIMAL, 1201, settings));
        assertEquals(-1, budget.wake(ActivationType.ANIMAL, 1201, settings));
        for (int tick = 0; tick < 10; tick++) {
            budget.refill(settings);
        }
        int woken = 0;
        while (budget.wake(ActivationType.ANIMAL, 5000, settings) == 100) {
            woken++;
        }
        assertEquals(4, woken);
        assertEquals(100, budget.wake(ActivationType.RAIDER, 401, settings));
        assertEquals(100, budget.wake(ActivationType.MONSTER, 401, settings));
        assertEquals(100, budget.wake(ActivationType.VILLAGER, 601, settings));
        assertEquals(100, budget.wake(ActivationType.FLYING_MONSTER, 201, settings));
        assertEquals(-1, budget.wake(ActivationType.WATER, Long.MAX_VALUE, settings));
        assertEquals(-1, budget.wake(ActivationType.MISC, Long.MAX_VALUE, settings));
    }

    @Test
    void sharesTheMonsterPoolWithRaidersAndHonoursAZeroCap() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationSettings.WakeUp none = new ActivationSettings.WakeUp(0, 0, 100);
        ActivationSettings noWakeUps = new ActivationSettings(settings.ranges(), none, none, none, none, 100, 20, true, true, false, true);
        WakeUpBudget budget = new WakeUpBudget();

        budget.refill(settings);
        assertEquals(100, budget.wake(ActivationType.RAIDER, 401, settings));
        assertEquals(-1, budget.wake(ActivationType.MONSTER, 401, settings));
        budget.refill(noWakeUps);
        assertEquals(-1, budget.wake(ActivationType.ANIMAL, Long.MAX_VALUE, noWakeUps));
        assertEquals(-1, budget.wake(ActivationType.MONSTER, Long.MAX_VALUE, noWakeUps));
    }

    @Test
    void wakeUpSchedulesTheEntityAheadOfOtherImmunities() {
        ActivationSettings.WakeUp quick = new ActivationSettings.WakeUp(1, 10, 100);
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        ActivationSettings eager = new ActivationSettings(settings.ranges(), quick, quick, quick, quick, 100, 20, true, true, false, true);
        FakeEntity first = FakeEntity.of(ActivationType.ANIMAL).with(ImmunityFact.ON_GROUND, ImmunityFact.ON_FIRE);
        FakeEntity second = FakeEntity.of(ActivationType.ANIMAL);
        first.state.setActivatedTick(100);
        second.state.setActivatedTick(100);
        LevelActivation level = startedAt(121, eager);

        assertTrue(isActive(first, level));
        assertTrue(isActive(second, level));
        assertEquals(221, first.state.activatedTick());
        assertEquals(100, second.state.activatedTick());
        assertTrue(second.state.temporarilyActive());
    }

    @Test
    void clearsTemporaryActivityOnEveryDecision() {
        ActivationSettings settings = ActivationRangeSettings.snapshot();
        FakeEntity cow = FakeEntity.of(ActivationType.ANIMAL);
        cow.state.setActivatedTick(100);

        assertTrue(isActive(cow, startedAt(101, settings)));
        assertTrue(cow.state.temporarilyActive());
        assertFalse(isActive(cow, startedAt(102, settings)));
        assertFalse(cow.state.temporarilyActive());
        assertTrue(isActive(cow, startedAt(121, settings)));
        cow.alwaysActive = true;
        assertTrue(isActive(cow, startedAt(122, settings)));
        assertFalse(cow.state.temporarilyActive());
    }

    private static void assertImmunity(int expected, ActivationType type, ImmunityFact... facts) {
        FakeEntity entity = FakeEntity.of(type).with(facts);
        entity.state.setActivatedTick(990);
        assertEquals(expected, immunity(entity, startedAt(1000, ActivationRangeSettings.snapshot())), type + " " + entity.facts);
    }

    private static int immunity(FakeEntity entity, LevelActivation level) {
        entity.state.classify(entity.type, entity.exempt, entity.nonVanilla);
        return ActivationRules.immunityTicks(entity, entity.state, FakeFacts.INSTANCE, level);
    }

    private static boolean isActive(FakeEntity entity, LevelActivation level) {
        return ActivationRules.isActive(entity, entity.state, FakeFacts.INSTANCE, level);
    }

    private static void activate(FakeEntity entity, ActivationArea area, long now, ActivationSettings settings) {
        ActivationRules.activate(entity, entity.state, FakeFacts.INSTANCE, area, entity.box, now, settings);
    }

    private static LevelActivation startedAt(long now, ActivationSettings settings) {
        LevelActivation level = new LevelActivation();
        level.begin(now, settings);
        return level;
    }

    private static ActivationSettings withRanges(ActivationRanges ranges, boolean exemptNonVanilla) {
        ActivationSettings defaults = ActivationRangeSettings.snapshot();
        return new ActivationSettings(ranges, defaults.animalWakeUp(), defaults.monsterWakeUp(), defaults.villagerWakeUp(), defaults.flyingMonsterWakeUp(), defaults.villagerWorkImmunityAfter(), defaults.villagerWorkImmunityFor(), defaults.villagersActiveForPanic(), defaults.tickInactiveVillagers(), defaults.ignoreSpectators(), exemptNonVanilla);
    }

    private static final class FakeEntity {

        private final ActivationState state = new ActivationState();
        private final EnumSet<ImmunityFact> facts = EnumSet.of(ImmunityFact.ON_GROUND);
        private final ActivationType type;
        private AABB box = PLAYER;
        private boolean exempt;
        private boolean nonVanilla;
        private boolean alwaysActive;
        private boolean gravityTick;

        private FakeEntity(ActivationType type) {
            this.type = type;
        }

        static FakeEntity of(ActivationType type) {
            return new FakeEntity(type);
        }

        FakeEntity at(double gap) {
            this.box = PLAYER.move(PLAYER.getXsize() + gap, 0.0, 0.0);
            return this;
        }

        FakeEntity raised(double blocks) {
            this.box = this.box.move(0.0, blocks, 0.0);
            return this;
        }

        FakeEntity with(ImmunityFact... only) {
            this.facts.clear();
            this.facts.addAll(Set.of(only));
            return this;
        }
    }

    private enum FakeFacts implements ActivationRules.Facts<FakeEntity> {
        INSTANCE;

        @Override
        public ActivationType type(FakeEntity entity) {
            return entity.type;
        }

        @Override
        public boolean exempt(FakeEntity entity) {
            return entity.exempt;
        }

        @Override
        public boolean nonVanilla(FakeEntity entity) {
            return entity.nonVanilla;
        }

        @Override
        public boolean alwaysActive(FakeEntity entity) {
            return entity.alwaysActive;
        }

        @Override
        public boolean gravityTick(FakeEntity entity) {
            return entity.gravityTick;
        }

        @Override
        public boolean has(FakeEntity entity, ImmunityFact fact) {
            return entity.facts.contains(fact);
        }
    }
}
