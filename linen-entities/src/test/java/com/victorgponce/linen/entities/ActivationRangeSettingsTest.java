package com.victorgponce.linen.entities;

import com.victorgponce.linen.common.feature.Feature;
import com.victorgponce.linen.common.feature.FeatureKind;
import com.victorgponce.linen.common.feature.Setting;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivationRangeSettingsTest {

    @Test
    void defaultsMirrorPaper() {
        ActivationSettings defaults = ActivationRangeSettings.snapshot();

        assertEquals(new ActivationRanges(32, 32, 64, 16, 16, 32, 32), defaults.ranges());
        assertEquals(new ActivationSettings.WakeUp(4, 1200, 100), defaults.animalWakeUp());
        assertEquals(new ActivationSettings.WakeUp(8, 400, 100), defaults.monsterWakeUp());
        assertEquals(new ActivationSettings.WakeUp(4, 600, 100), defaults.villagerWakeUp());
        assertEquals(new ActivationSettings.WakeUp(8, 200, 100), defaults.flyingMonsterWakeUp());
        assertEquals(100, defaults.villagerWorkImmunityAfter());
        assertEquals(20, defaults.villagerWorkImmunityFor());
        assertTrue(defaults.villagersActiveForPanic());
        assertTrue(defaults.tickInactiveVillagers());
        assertFalse(defaults.ignoreSpectators());
        assertTrue(defaults.exemptNonVanillaEntities());
    }

    @Test
    void declaresAnOptInFeatureWithEverySetting() {
        Feature feature = EntitiesFeatures.ACTIVATION_RANGE;
        Set<String> keys = Arrays.stream(ActivationRangeSettings.all()).map(Setting::key).collect(Collectors.toSet());

        assertEquals("entities.activation-range", feature.id().toString());
        assertEquals(FeatureKind.BEHAVIOR, feature.kind());
        assertTrue(feature.conflictingMods().contains("servercore"));
        assertEquals(25, keys.size());
        assertEquals(keys, feature.settings().stream().map(Setting::key).collect(Collectors.toSet()));
        assertTrue(new EntitiesFeatures().features().contains(feature));
    }
}
