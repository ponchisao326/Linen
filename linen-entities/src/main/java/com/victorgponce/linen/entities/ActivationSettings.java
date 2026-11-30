package com.victorgponce.linen.entities;

public record ActivationSettings(ActivationRanges ranges, WakeUp animalWakeUp, WakeUp monsterWakeUp, WakeUp villagerWakeUp, WakeUp flyingMonsterWakeUp, int villagerWorkImmunityAfter, int villagerWorkImmunityFor, boolean villagersActiveForPanic, boolean tickInactiveVillagers, boolean ignoreSpectators, boolean exemptNonVanillaEntities) {

    public record WakeUp(int maxPerTick, int every, int duration) {
    }
}
